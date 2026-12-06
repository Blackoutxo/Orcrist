/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.renderer;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.blackout.orcrist.Orcrist;
import me.blackout.orcrist.events.Renderer3DEvent;
import net.fabricmc.fabric.api.client.rendering.v1.level.*;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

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
                    .withLocation(Identifier.fromNamespaceAndPath("orcrist", "pipeline/filled_through_walls"))
                    .withDepthStencilState(Optional.empty())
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
    private static void quad(float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, int color) {
        SIDES.vertex(ax, ay, az, color);
        SIDES.vertex(bx, by, bz, color);
        SIDES.vertex(cx, cy, cz, color);
        SIDES.vertex(dx, dy, dz, color);
    }

    private static void line(float x1, float y1, float z1, float x2, float y2, float z2, int color) {
        LINES.vertex(x1, y1, z1, color);
        LINES.vertex(x2, y2, z2, color);
    }

    // Extraction
    private static void extract(LevelExtractionContext ctx) {
        try {
            Orcrist.EVENT_BUS.post(Renderer3DEvent.get());
        } catch(RuntimeException e) {
            long now = System.currentTimeMillis();
            if (now - lastError > 5000) { // one print per 5s instead of one per frame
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
