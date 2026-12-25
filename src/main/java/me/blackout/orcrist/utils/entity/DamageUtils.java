/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.utils.entity;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Math;

import static me.blackout.orcrist.Orcrist.mc;

public class DamageUtils {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    /**
     * Crystal, Anchor, Bed Explosion from its centre
     * */
    public static Vec3 crystalPos(BlockPos pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
    }

    public static Vec3 blockCenter(BlockPos pos) {
        return Vec3.atCenterOf(pos);
    }

    /**
     * Generic explosion calculation
     * */
    private static float explosion(LivingEntity entity, Vec3 center, float power, boolean ignoreTerrain) {
        if (mc.level == null) return 0;

        double diameter = power * 2;
        double dist = Math.sqrt(entity.distanceToSqr(center)) / diameter;
        if (dist > 1) return 0;

        double exposure = ignoreTerrain ? 1 : exposure(entity, center);
        double impact = (1 - dist) * exposure;
        float damage = (int) (((impact * impact + impact) / 2 * 7 * diameter) + 1);

        damage = difficulty(damage);
        damage = armor(damage, entity.getArmorValue(), (float) entity.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
        damage = resistance(entity, damage);
        damage = enchants(entity, damage);

        return Math.max(damage, 0);
    }

    /**
     * Crystal
     * */
    public static float crystal(LivingEntity entity, Vec3 center, boolean ignoreTerrain) {
        return explosion(entity, center, 6f, ignoreTerrain);
    }

    public static float crystal(LivingEntity entity, BlockPos pos, boolean ignoreTerrain) {
        return explosion(entity, crystalPos(pos), 6f, ignoreTerrain);
    }

    /**
     * Player exposure value
     * */
    private static float exposure(LivingEntity entity, Vec3 center) {
        AABB box = entity.getBoundingBox();

        double xs = 1 / ((box.maxX - box.minX) * 2 + 1);
        double ys = 1 / ((box.maxY - box.minY) * 2 + 1);
        double zs = 1 / ((box.maxZ - box.minZ) * 2 + 1);
        if (xs < 0 || ys < 0 || zs < 0) return 0;

        double xo = (1 - Math.floor(1 / xs) * xs) / 2;
        double zo = (1 - Math.floor(1 / zs) * zs) / 2;

        int hit = 0, total = 0;
        for (double x = 0; x <= 1; x += xs) {
            for (double y = 0; y <= 1; y += ys) {
                for (double z = 0; z <= 1; z += zs) {
                    Vec3 p = new Vec3(
                            box.minX + (box.maxX - box.minX) * x + xo,
                            box.minY + (box.maxY - box.minY) * y,
                            box.minZ + (box.maxZ - box.minZ) * z + zo
                    );

                    ClipContext ctx = new ClipContext(p, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity);
                    if (mc.level.clip(ctx).getType() == HitResult.Type.MISS) hit++;
                    total++;
                }
            }
        }

        return total == 0 ? 0f : (float) hit / total;
    }

    /**
     * Armor toughness, difficulty, mob effect resistance
     * */
    private static float armor(float damage, float armor, float toughness) {
        float f = 2 + toughness / 4;
        float g = Math.max(armor * 0.2f, Math.min(20, armor - damage / f));
        return  damage * (1 - g /25);
    }

    private static float difficulty(float damage) {
        return switch (mc.level.getDifficulty()) {
            case PEACEFUL -> 0.0f;
            case EASY -> Math.min(damage / 2 + 1, damage);
            case HARD -> damage * 3 / 2;
            default -> damage;
        };
    }

    private static float resistance(LivingEntity entity, float damage) {
        MobEffectInstance effect = entity.getEffect(MobEffects.RESISTANCE);
        if (effect == null) return damage;
        int factor = (effect.getAmplifier() + 1) * 5;
        return damage * Math.max(0, 25 - factor) / 25f;
    }

    private static float enchants(LivingEntity entity, float damage) {
        int points = 0;

        for (EquipmentSlot slot : ARMOR) {
            ItemStack stack = entity.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            for (Object2IntMap.Entry<Holder<Enchantment>> entry : stack.getEnchantments().entrySet()) {
                Holder<Enchantment> h = entry.getKey();
                if (h.is(Enchantments.PROTECTION)) points += entry.getIntValue();
                else if (h.is(Enchantments.BLAST_PROTECTION)) points += entry.getIntValue() * 2;
            }
        }

        points = Math.max(points, 20);
        return damage * (1 - points / 25f);
    }
}
