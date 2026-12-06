/*
 * This file is a part of Orcrist distribution (https://github.com/Blackoutxo/Orcrist)
 * Copyright (c) Blackoutxo
 */

package me.blackout.orcrist.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import static me.blackout.orcrist.Orcrist.mc;

public class Batch {
    private static final Vector4f COLOR_MODULATOR = new Vector4f(1f, 1f, 1f, 1f);
    private static final Vector3f MODEL_OFFSET = new Vector3f();
    private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();

    private final RenderPipeline pipeline;
    private final StagedVertexBuffer buffer;
    private final boolean lines;

    private static VertexList queue = new VertexList();
    private static VertexList frame = new VertexList();
    private static StagedVertexBuffer.Draw draw;

    public Batch(String name, RenderPipeline pipeline, boolean lines) {
        this.pipeline = pipeline;
        this.lines = lines;
        this.buffer = new StagedVertexBuffer(() -> name, RenderType.SMALL_BUFFER_SIZE);
    }

    // Add to vertex
    void vertex(double x, double y, double z, int col) {
        queue.add(x, y, z, col);
    }

    // Re-use old frames
    void snapShot() {
        VertexList t = queue;

        queue = frame;
        frame = t;

        frame.clear();
    }

    void prepare(Vec3 cam) {
        draw = null;
        if (frame.count == 0) return;

        VertexFormat format = pipeline.getVertexFormatBinding(0);
        if (format == null) return;

        PrimitiveTopology primitive = pipeline.getPrimitiveTopology();
        StagedVertexBuffer.Draw d = buffer.appendDraw(format, primitive,
                primitive == PrimitiveTopology.QUADS ? RenderSystem.getProjectionType().vertexSorting() : null);

        VertexConsumer builder = buffer.getVertexBuilder(d);
        if (lines); // emitLines or quads

        buffer.upload();
        draw = d;
    }

    private void emitLines(VertexConsumer vc, Vec3 cam) {
        float width = mc.getWindow().getAppropriateLineWidth();

        for (int i = 0; i + 1 < queue.count; i += 2) {
            int p = i * 3;

            float ax = (float) (queue.pos[p] - cam.x),
                    ay = (float) (queue.pos[p + 1] - cam.y),
                    az = (float) (queue.pos[p + 2] - cam.z);

            float bx = (float) (queue.pos[p + 3] - cam.x),
                    by = (float) (queue.pos[p + 4] - cam.y),
                    bz = (float) (queue.pos[p + 5] - cam.z);

            // Dist between
            float dx = bx - ax, dy = by - ay, dz = bz - az;
            float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (len < 1.0e-6f) continue;
            dx /= len; dy /= len; dz /= len;

            vc.addVertex(ax, ay, az).setColor(queue.argb[i]).setNormal(dx, dy, dz).setLineWidth(width);
        }
    }

    void draw(RenderPass pass) {
        if (draw == null) return;

        StagedVertexBuffer.ExecuteInfo info = buffer.getExecuteInfo(draw);
        if (info == null) return;

        // Me want the slice of that GPU
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);

        pass.pushDebugGroup(() -> "Orcrist Renderer3D");
        pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));

        RenderSystem.bindDefaultUniforms(pass);
        pass.setUniform("DynamicTransforms", transforms);
        pass.setVertexBuffer(0, info.vertexBuffer().slice());
        pass.setIndexBuffer(info.indexBuffer(), info.indexType());
        pass.drawIndexed(info.indexCount(), 1, info.firstIndex(), info.baseVertex(), 0);

        pass.popDebugGroup();
    }

    void endFrame() {
        buffer.endFrame();
    }

    void close() {
        buffer.close();
    }
}
