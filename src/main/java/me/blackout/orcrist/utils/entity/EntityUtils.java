/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.utils.entity;

import me.blackout.orcrist.utils.player.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static me.blackout.orcrist.Orcrist.mc;

public class EntityUtils {
    private static final Direction[] HORIZONTAL = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    public static boolean isInLava(LivingEntity entity) {
        return entity.isInLava();
    }

    public static boolean isOnFire(LivingEntity entity) {
        return entity.isOnFire();
    }

    public static double getTotalHealth(LivingEntity entity) {
        return (entity.getHealth() + entity.getAbsorptionAmount());
    }

    public static boolean isLowHealth(LivingEntity entity, double threshold) {
        return (getTotalHealth(entity) <= threshold);
    }

    // City block
    public static boolean isSurrounded(Player target, boolean doubles) {
        BlockPos blockPos = target.blockPosition();
        int air = 0;

        for (Direction direction : Direction.values()) {
            if (direction == Direction.UP) continue;

            BlockState state = mc.level.getBlockState(blockPos.relative(direction));

            if (state.getBlock().getExplosionResistance() < 600) {
                if (!doubles || direction == Direction.DOWN) return false;
                air++;

                for (Direction dir : Direction.values()) {
                    if (dir == direction.getOpposite()|| dir == Direction.UP) continue;

                    BlockState state1 = mc.level.getBlockState(blockPos.relative(direction).relative(dir));

                    if (state1.getBlock().getExplosionResistance() < 600) {
                        return false;
                    }
                }
            }
        }

        return air < 2;
    }

    public static List<BlockPos> getCityBlocks(Player player) {
        List<BlockPos> cityPos = new ArrayList<>();
        BlockPos leg = player.blockPosition();

        for (Direction dir : HORIZONTAL) {
            BlockPos pos = leg.relative(dir);

            if (!BlockUtils.isBreakable(pos)) continue;
            if (!BlockUtils.hasAirNeighbour(pos, leg)) continue;

            cityPos.add(pos);
        }

        return cityPos;
    }

    public static BlockPos getCity(Player player, double range, boolean throughWalls) {
        BlockPos feet = player.blockPosition();
        List<BlockPos> sides = new ArrayList<>();

        for (Direction dir : HORIZONTAL) {
            BlockPos pos = feet.relative(dir);
            if (!BlockUtils.hasAirNeighbour(pos, feet)) continue;
            if (BlockUtils.getBreakHit(pos, range, throughWalls).isPresent()) sides.add(pos);
        }

        if (!sides.isEmpty()) {
            sides.sort(Comparator.comparingDouble(BlockUtils::reach));
            return sides.get(0);
        }

        return null;
    }
}
