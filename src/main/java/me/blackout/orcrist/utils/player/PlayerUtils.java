/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.utils.player;

import me.blackout.orcrist.utils.Utils;
import me.blackout.orcrist.utils.entity.DamageUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import static me.blackout.orcrist.Orcrist.mc;

public class PlayerUtils {

    // Render
    public static void swing(InteractionHand hand) {
        swing(hand, true);
    }

    public static void swing(InteractionHand hand, boolean interact) {
        ItemStack held = mc.player.getItemInHand(hand);

        SwingAnimation anim;

        // Interaction type
        if (interact) anim = held.getInteractAnimation();
        else anim = held.getAttackAnimation();

        mc.player.swing(InteractionHand.MAIN_HAND, anim, false);
        mc.player.connection.send(new ServerboundPunchPacket());
    }

    // Health & survival
    public static float healthDeduction() {
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof EndCrystal) return DamageUtils.crystal(mc.player, entity.position(), false);
        }

        return 0;
    }

    public static boolean shouldPause(boolean mine, boolean eat, boolean drink) {
        if (eat && (mc.player.isUsingItem() && ( mc.player.getMainHandItem().getItem().components().has(DataComponents.FOOD) || mc.player.getOffhandItem().getItem().components().has(DataComponents.FOOD)))) return true;
        if (mine && mc.gameMode.isDestroying()) return true;
        return drink && (mc.player.isUsingItem() && ( mc.player.getMainHandItem().getItem() instanceof PotionItem || mc.player.getOffhandItem().getItem() instanceof PotionItem ));
    }

    public static boolean inLava() {
        return mc.player.isInLava();
    }

    public static boolean onFire() {
        return mc.player.isOnFire();
    }

    public static double getTotalHealth() {
        return (mc.player.getHealth() + mc.player.getAbsorptionAmount());
    }

    public static boolean isLowHealth(double threshold) {
        return getTotalHealth() <= threshold;
    }

    // Movement
    public static boolean isMoving() {
        return mc.player.getDeltaMovement().horizontalDistanceSqr() > 1.0E-6;
    }

    public static boolean isOnGround() {
        return mc.player.onGround();
    }

//    public static double speed() {
//
//    }

    public static boolean isSprinting() {
        return mc.player.isSprinting();
    }

    // Distance and visibility
    public static boolean inRange(LivingEntity entity, double range, boolean throughWall) {
        return throughWall ? distanceTo(entity) <= range : ((distanceTo(entity) <= range) && canSee(entity));
    }

    public static double distanceTo(LivingEntity entity) {
        if (mc.player == null || entity == null) return 0;

        AABB box = entity.getBoundingBox();
        double dx = mc.player.getX() - Mth.clamp(mc.player.getX(), box.minX, box.maxX);
        double dy = mc.player.getY() - Mth.clamp(mc.player.getEyeY(), box.minY, box.maxY);
        double dz = mc.player.getZ() - Mth.clamp(mc.player.getZ(), box.minZ, box.maxZ);

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static double distanceToPos(BlockPos pos) {
        if (mc.player == null) return 0;

        double xd = mc.player.getX() - pos.getX();
        double yd = mc.player.getY() - pos.getY();
        double zd = mc.player.getZ() - pos.getZ();
        return Math.sqrt(xd * xd + yd * yd + zd * zd);
    }

    public static boolean canSee(Entity entity) {
        if (mc.player == null || entity == null || mc.level == null) return false;

        Vec3 from = mc.player.getEyePosition();
        AABB box = entity.getBoundingBox();

        double cx = (box.minX + box.maxX) / 2.0;
        double cz = (box.minZ + box.maxZ) / 2.0;

        return clear(from, new Vec3(cx, entity.getEyeY(), cz))
                || clear(from, new Vec3(cx, (box.minY + box.maxY) / 2.0, cz))
                || clear(from, new Vec3(cx, box.minY + 0.1, cz));
    }

    private static boolean clear(Vec3 from, Vec3 to) {
        return mc.level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
    }

    public static void center(boolean smooth) {
        if (mc.player == null) return;
        Vec3 pos = new Vec3(mc.player.getBlockX() + 0.5, mc.player.getBlockY(), mc.player.getBlockZ() + 0.5);

        if (smooth) {
            double deltaX = Mth.clamp(pos.x() - mc.player.getX(), -0.05, 0.05);
            double deltaZ = Mth.clamp(pos.z() - mc.player.getZ(), -0.05, 0.05);

            double speed = 1.0;

            double x = deltaX * speed;
            double z = deltaZ * speed;

            mc.player.setDeltaMovement(x, mc.player.getDeltaMovement().y, z);

            return;
        }

        // Packet
        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(
                mc.player.getX() + (pos.x() - mc.player.getX()) / 2,
                mc.player.getY(),
                mc.player.getZ() + (pos.z() - mc.player.getZ()) / 2,
                isOnGround(), mc.player.horizontalCollision
        ));

        mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(
                pos.x(),
                mc.player.getY(),
                pos.z(),
                isOnGround(), mc.player.horizontalCollision
        ));

        mc.player.setPos(pos.x(), mc.player.getY(), pos.z());
    }

    public static boolean centered() {
        if (mc.player == null) return false;
        return mc.player.position().equals(new Vec3(mc.player.getBlockX() + 0.5, mc.player.getBlockY(), mc.player.getBlockZ() + 0.5));
    }
}
