/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.renderer;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.blackout.orcrist.Orcrist;
import me.blackout.orcrist.events.Renderer3DEvent;
import net.fabricmc.fabric.api.client.rendering.v1.level.*;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.awt.*;
import java.util.List;
import java.util.Optional;

public class Renderer3D {
    private static final RenderPipeline SIDE_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("orcrist", "pipeline/filled_through_walls"))
                    .withDepthStencilState(Optional.empty())
                    .build()
    );

    private static final RenderPipeline LINE_PIPELINE = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("orcrist", "pipeline/lines_through_walls"))
                    .withDepthStencilState(Optional.empty())
                    .withColorTargetState(0, new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .build()
    );

    private static final Batch SIDES = new Batch("Orcrist Sides", SIDE_PIPELINE, false);
    private static final Batch LINES = new Batch("Orcrist Lines", LINE_PIPELINE, true);
    private static final List<Batch> BATCHES = List.of(SIDES, LINES);

    private static long lastError;

    private Renderer3D() {}

    public static void init() {
        LevelExtractionEvents.END_EXTRACTION.register(Renderer3D::extract);
        LevelRenderEvents.BEFORE_GIZMOS.register(Renderer3D::prepare);
        LevelRenderEvents.END_MAIN.register(ctx -> BATCHES.forEach(Batch::endFrame));
    }

    // Quad draw
    private static void quad(double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double dx, double dy, double dz, int c1, int c2, int c3, int c4) {
        SIDES.vertex(ax, ay, az, c1);
        SIDES.vertex(bx, by, bz, c2);
        SIDES.vertex(cx, cy, cz, c3);
        SIDES.vertex(dx, dy, dz, c4);
    }

    private static void quad(double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double dx, double dy, double dz, int color) {
        quad(ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, color, color, color, color);
    }

    private static void line(double x1, double y1, double z1, double x2, double y2, double z2, int c1, int c2) {
        LINES.vertex(x1, y1, z1, c1);
        LINES.vertex(x2, y2, z2, c2);
    }

    private static void line(double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        line(x1, y1, z1, x2, y2, z2, color, color);
    }

    // Derivatives of primitives
    private static void side(double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, int sideColor, int lineColor, ShapeMode mode) {
        if (mode.sides()) quad(x1, y1, z1, x2, y2, z2, x3, y3, z3, x4, y4, z4, sideColor);

        if (mode.line()) {
            line(x1, y1, z1, x2, y2, z2, lineColor);
            line(x2, y2, z2, x3, y3, z3, lineColor);
            line(x3, y3, z3, x4, y4, z4, lineColor);
            line(x4, y4, z4, x1, y1, z1, lineColor);
        }
    }

    private static void boxSides(double x1, double y1, double z1, double x2, double y2, double z2, int color, int exclude) {
        if (Dir.isNot(exclude, Dir.SOUTH)) quad(x1,y1,z2, x2,y1,z2, x2,y2,z2, x1,y2,z2, color);
        if (Dir.isNot(exclude, Dir.NORTH)) quad(x2,y1,z1, x1,y1,z1, x1,y2,z1, x2,y2,z1, color);
        if (Dir.isNot(exclude, Dir.WEST))  quad(x1,y1,z1, x1,y1,z2, x1,y2,z2, x1,y2,z1, color);
        if (Dir.isNot(exclude, Dir.EAST))  quad(x2,y1,z2, x2,y1,z1, x2,y2,z1, x2,y2,z2, color);
        if (Dir.isNot(exclude, Dir.UP))    quad(x1,y2,z2, x2,y2,z2, x2,y2,z1, x1,y2,z1, color);
        if (Dir.isNot(exclude, Dir.DOWN))  quad(x1,y1,z1, x2,y1,z1, x2,y1,z2, x1,y1,z2, color);
    }

    // Such a brain fuck
    public static void boxLines(double x1, double y1, double z1, double x2, double y2, double z2, int color, int exclude) {
        edge(exclude, Dir.DOWN, Dir.NORTH, x1,y1,z1, x2,y1,z1, color);
        edge(exclude, Dir.UP,   Dir.NORTH, x1,y2,z1, x2,y2,z1, color);
        edge(exclude, Dir.DOWN, Dir.SOUTH, x1,y1,z2, x2,y1,z2, color);
        edge(exclude, Dir.UP, Dir.SOUTH, x1,y2,z2, x2,y2,z2, color);

        edge(exclude, Dir.EAST, Dir.NORTH, x2,y1,z1, x2,y2,z1, color);
        edge(exclude, Dir.WEST, Dir.NORTH, x1,y1,z1, x1,y2,z1, color);
        edge(exclude, Dir.EAST, Dir.SOUTH, x2,y1,z2, x2,y2,z2, color);
        edge(exclude, Dir.WEST, Dir.SOUTH, x1,y1,z2, x1,y2,z2, color);

        edge(exclude, Dir.WEST, Dir.DOWN, x1,y1,z1, x1,y1,z2, color);
        edge(exclude, Dir.EAST, Dir.DOWN, x2,y1,z1, x2,y1,z2, color);
        edge(exclude, Dir.WEST, Dir.UP, x1,y2,z1, x1,y2,z2, color);
        edge(exclude, Dir.EAST, Dir.UP, x2,y2,z1, x2,y2,z2, color);
    }

    private static void edge(int exclude, int faceA, int faceB, double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        if (Dir.isNot(exclude, faceA) && Dir.isNot(exclude, faceB)) line(x1, y1, z1, x2, y2, z2, color);
    }

    // Accessables
    public static void box(double x1, double y1, double z1, double x2, double y2, double z2, int sideColor, int lineColor, ShapeMode mode, int exclude) {
        if (mode.line()) boxLines(x1, y1, z1, x2, y2, z2, lineColor, exclude);
        if (mode.sides()) boxSides(x1, y1, z1, x2, y2, z2, sideColor, exclude);
    }

    public static void box(AABB b, int sideColor, int lineColor, ShapeMode mode, int exclude) {
        box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ, sideColor, lineColor, mode, exclude);
    }

    public static void box(AABB b, int sideColor, int lineColor, ShapeMode mode) {
        box(b, sideColor, lineColor, mode, Dir.NONE);
    }

    public static void box(BlockPos pos, int sideColor, int lineColor, ShapeMode mode, int exclude) {
        box(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1, sideColor, lineColor, mode, exclude);
    }

    public static void box(BlockPos pos, Color sideColor, Color lineColor, ShapeMode mode) {
        box(pos, sideColor.getRGB(), lineColor.getRGB(), mode, Dir.NONE);
    }

    // Extraction
    private static void extract(LevelExtractionContext ctx) {
        try {
            Orcrist.EVENT_BUS.post(Renderer3DEvent.get());
        } catch(RuntimeException e) {
            long now = System.currentTimeMillis();
            if (now - lastError > 5000) {
                lastError = now;
                e.printStackTrace();
            }
        }
        BATCHES.forEach(Batch::snapShot);
    }

    // Prep the renderer
    private static void prepare(LevelTerrainRenderContext ctx) {
        Vec3 cam = ctx.levelState().cameraRenderState.pos;
        for (Batch b : BATCHES) b.prepare(cam);
    }

    // Mixin call
    public static void draw(RenderPass pass) {
        for (Batch batch : BATCHES) batch.draw(pass);
    }

    public static void close() {
        BATCHES.forEach(Batch::close);
    }
}
