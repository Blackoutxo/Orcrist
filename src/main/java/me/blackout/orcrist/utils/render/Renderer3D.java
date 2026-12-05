/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.utils.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import me.blackout.orcrist.Orcrist;
import me.blackout.orcrist.events.Renderer3DEvent;
import net.fabricmc.fabric.api.client.rendering.v1.level.*;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Renderer3D {
    private record Box(double x1, double y1, double z1, double x2, double y2, double z2, float r, float g, float b, float a) {}

    private static final RenderPipeline FILLED = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath("orcrist", "pipeline/filled_through_walls"))
                    .withDepthStencilState(Optional.empty())
                    .build()
    );

    private static final Vector4f COLOR_MODULATOR = new Vector4f(1f, 1f, 1f, 1f);
    private static final Vector3f MODEL_OFFSET = new Vector3f();
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();

    private static final Matrix4f ID = new Matrix4f();
    private static final StagedVertexBuffer BUFFER = new StagedVertexBuffer(() -> "Orcrist Renderer3D", RenderType.SMALL_BUFFER_SIZE);

    private static final List<Box> queue = new ArrayList<>();
    private static List<Box> frame = new ArrayList<>();
    private static StagedVertexBuffer.Draw draw;

    private static long lastError;

    private Renderer3D() {}

    public static void init() {
        LevelExtractionEvents.END_EXTRACTION.register(Renderer3D::extract);
        LevelRenderEvents.BEFORE_GIZMOS.register(Renderer3D::prepare);
        LevelRenderEvents.END_MAIN.register(ctx -> BUFFER.endFrame());
    }

    public static void box(BlockPos pos, int color) {
        box(new AABB(pos), color);
    }

    public static void box(AABB b, int color) {
        queue.add(new Box(b.minX, b.minY, b.minZ, b.maxX, b.maxY, b.maxZ,
                ((color >> 16) & 0xFF) / 255f, ((color >> 8) & 0xFF) / 255f,
                (color & 0xFF) / 255f, ((color >>> 24) & 0xFF) / 255f));
    }

    // Extraction
    private static void extract(LevelExtractionContext ctx) {
        queue.clear();

        try {
            Orcrist.EVENT_BUS.post(Renderer3DEvent.get());
        } catch(RuntimeException e) {
            long now = System.currentTimeMillis();
            if (now - lastError > 5000) { // one print per 5s instead of one per frame
                lastError = now;
                e.printStackTrace();
            }
        }

        frame = List.copyOf(queue);
    }

    // Prep the renderer
    private static void prepare(LevelTerrainRenderContext ctx) {
        draw = null;
        if (frame.isEmpty()) return;

        VertexFormat format = FILLED.getVertexFormatBinding(0);
        if (format == null) return;

        PrimitiveTopology primitive = FILLED.getPrimitiveTopology();
        StagedVertexBuffer.Draw d = BUFFER.appendDraw(format, primitive,
                primitive == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);

        Vec3 cam = ctx.levelState().cameraRenderState.pos;
        VertexConsumer builder = BUFFER.getVertexBuilder(d);
        for (Box b : frame) addBox(builder, cam, b);

        BUFFER.upload();
        draw = d;
    }

    private static void addBox(VertexConsumer consumer, Vec3 cam, Box b) {
        float x1 = (float) (b.x1 - cam.x), y1 = (float) (b.y1 - cam.y), z1 = (float) (b.z1 - cam.z);
        float x2 = (float) (b.x2 - cam.x), y2 = (float) (b.y2 - cam.y), z2 = (float) (b.z2 - cam.z);

        quad(consumer, b, x1,y1,z2, x2,y1,z2, x2,y2,z2, x1,y2,z2);
        quad(consumer, b, x2,y1,z1, x1,y1,z1, x1,y2,z1, x2,y2,z1);
        quad(consumer, b, x1,y1,z1, x1,y1,z2, x1,y2,z2, x1,y2,z1);
        quad(consumer, b, x2,y1,z2, x2,y1,z1, x2,y2,z1, x2,y2,z2);
        quad(consumer, b, x1,y2,z2, x2,y2,z2, x2,y2,z1, x1,y2,z1);
        quad(consumer, b, x1,y1,z1, x2,y1,z1, x2,y1,z2, x1,y1,z2);
    }

    private static void quad(VertexConsumer consumer, Box b,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {

        consumer.addVertex(ID, ax, ay, az).setColor(b.r, b.g, b.b, b.a);
        consumer.addVertex(ID, bx, by, bz).setColor(b.r, b.g, b.b, b.a);
        consumer.addVertex(ID, cx, cy, cz).setColor(b.r, b.g, b.b, b.a);
        consumer.addVertex(ID, dx, dy, dz).setColor(b.r, b.g, b.b, b.a);
    }

    // Mixin call
    public static void draw(RenderPass pass) {
        if (draw == null) return;

        StagedVertexBuffer.ExecuteInfo info = BUFFER.getExecuteInfo(draw);
        if (info == null) return;

        // Me want the slice of that GPU
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);

        pass.pushDebugGroup(() -> "Orcrist Renderer3D");
        pass.setPipeline(RenderSystem.getCompiledPipeline(FILLED));

        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("DynamicTransforms", transforms);
        pass.setVertexBuffer(0, info.vertexBuffer().slice());
        pass.setIndexBuffer(info.indexBuffer(), info.indexType());
        pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);

        pass.popDebugGroup();
    }

    public static void close() {
        BUFFER.close();
    }
}
