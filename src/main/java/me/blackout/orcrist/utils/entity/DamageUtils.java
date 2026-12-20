/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.utils.entity;

import net.fabricmc.loader.impl.lib.sat4j.core.Vec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Math;

import static me.blackout.orcrist.Orcrist.mc;

public class DamageUtils {

    /**
     * Crystal Explosion from its centre
     * */
    public static Vec3 crystalPos(BlockPos pos) {
        return new Vec3(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
    }

    private static float exposure(Vec3 centre, LivingEntity entity) {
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
                }
            }
        }

        return 0;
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
}
