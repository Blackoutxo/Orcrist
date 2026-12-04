/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.utils.render;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public class Renderer3D {
    private record Box(double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a) {}

    private static final List<Box> queue = new ArrayList<>();
    private static List<Box> frame = new ArrayList<>();

    private Renderer3D() {}

    public static void box(BlockPos pos, int color) {
        box(new AABB(pos), color);
    }

    public static void box(AABB b, int color) {
        queue.add(new Box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ,
                ((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f,
                (color & 0xFF) / 255f, ((color >>> 24) & 0xFF) / 255f));
    }
}
