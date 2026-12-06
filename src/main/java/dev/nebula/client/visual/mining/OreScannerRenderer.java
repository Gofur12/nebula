package dev.nebula.client.visual.mining;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.runtime.NebulaAutomation;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/** Low-cost, target-only ore scanner. Its dedicated pipeline ignores depth, not block state. */
public final class OreScannerRenderer {
    private static final RenderPipeline THROUGH_WALL_LINES = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
                    .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/ore_scan_lines"))
                    .withVertexShader("core/rendertype_lines")
                    .withFragmentShader("core/rendertype_lines")
                    .withBlend(com.mojang.blaze3d.pipeline.BlendFunction.TRANSLUCENT)
                    .withCull(false)
                    .withVertexFormat(DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH, VertexFormat.Mode.LINES)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());
    private static final ByteBufferBuilder ALLOCATOR = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);
    private static MappableRingBuffer vertexBuffer;
    private static boolean registered;

    private OreScannerRenderer() {}

    public static void initialize() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(OreScannerRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos target = NebulaAutomation.oreScanTarget();
        if (target == null || mc.player == null || mc.level == null || context.matrices() == null) return;
        if (!mc.level.hasChunkAt(target)) return;

        PoseStack matrices = context.matrices();
        Vec3 camera = context.worldState().cameraRenderState.pos;
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        BufferBuilder builder = new BufferBuilder(ALLOCATOR,
                THROUGH_WALL_LINES.getVertexFormatMode(), THROUGH_WALL_LINES.getVertexFormat());
        double time = (System.nanoTime() % 4_000_000_000L) / 1_000_000_000.0;
        float pulse = (float) (0.5 + 0.5 * Math.sin(time * 5.0));
        int core = 0xFF00DFFF;
        int scan = ((int) (100 + pulse * 110) << 24) | 0x65DFFF;
        float x0 = target.getX() + 0.035F, y0 = target.getY() + 0.035F, z0 = target.getZ() + 0.035F;
        float x1 = target.getX() + 0.965F, y1 = target.getY() + 0.965F, z1 = target.getZ() + 0.965F;
        PoseStack.Pose pose = matrices.last();
        edge(builder, pose, x0,y0,z0, x1,y0,z0, core);
        edge(builder, pose, x1,y0,z0, x1,y0,z1, core);
        edge(builder, pose, x1,y0,z1, x0,y0,z1, core);
        edge(builder, pose, x0,y0,z1, x0,y0,z0, core);
        edge(builder, pose, x0,y1,z0, x1,y1,z0, core);
        edge(builder, pose, x1,y1,z0, x1,y1,z1, core);
        edge(builder, pose, x1,y1,z1, x0,y1,z1, core);
        edge(builder, pose, x0,y1,z1, x0,y1,z0, core);
        edge(builder, pose, x0,y0,z0, x0,y1,z0, core);
        edge(builder, pose, x1,y0,z0, x1,y1,z0, core);
        edge(builder, pose, x1,y0,z1, x1,y1,z1, core);
        edge(builder, pose, x0,y0,z1, x0,y1,z1, core);

        // One animated scan plane and a short center crosshair; no particles or block-wide X-ray.
        float scanY = y0 + (y1 - y0) * (float) ((time * 0.65) % 1.0);
        edge(builder, pose, x0,scanY,z0, x1,scanY,z0, scan);
        edge(builder, pose, x1,scanY,z0, x1,scanY,z1, scan);
        edge(builder, pose, x1,scanY,z1, x0,scanY,z1, scan);
        edge(builder, pose, x0,scanY,z1, x0,scanY,z0, scan);
        matrices.popPose();

        MeshData mesh = builder.build();
        if (mesh == null) return;
        try {
            draw(mc, mesh);
        } catch (Throwable error) {
            NebulaClient.LOGGER.warn("Ore scanner overlay render failed", error);
        }
    }

    private static void edge(BufferBuilder out, PoseStack.Pose pose,
                             float ax,float ay,float az,float bx,float by,float bz,int color) {
        out.addVertex(pose, ax, ay, az).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
        out.addVertex(pose, bx, by, bz).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static void draw(Minecraft mc, MeshData mesh) {
        MeshData.DrawState state = mesh.drawState();
        int bytes = state.vertexCount() * state.format().getVertexSize();
        if (vertexBuffer == null || vertexBuffer.size() < bytes) {
            if (vertexBuffer != null) vertexBuffer.close();
            vertexBuffer = new MappableRingBuffer(() -> "Nebula ore scanner",
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE, bytes);
        }
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (GpuBuffer.MappedView mapped = encoder.mapBuffer(
                vertexBuffer.currentBuffer().slice(0, mesh.vertexBuffer().remaining()), false, true)) {
            MemoryUtil.memCopy(mesh.vertexBuffer(), mapped.data());
        }

        GpuBuffer vertices = vertexBuffer.currentBuffer();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(THROUGH_WALL_LINES.getVertexFormatMode());
        GpuBuffer indexBuffer = indices.getBuffer(state.indexCount());
        VertexFormat.IndexType indexType = indices.type();
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(), new Vector4f(1,1,1,1), new Vector3f(), new Matrix4f());
        try (RenderPass pass = encoder.createRenderPass(() -> "Nebula ore scanner",
                mc.getMainRenderTarget().getColorTextureView(), OptionalInt.empty(),
                mc.getMainRenderTarget().getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(THROUGH_WALL_LINES);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setVertexBuffer(0, vertices);
            pass.setIndexBuffer(indexBuffer, indexType);
            pass.drawIndexed(0, 0, state.indexCount(), 1);
        } finally {
            mesh.close();
            vertexBuffer.rotate();
        }
    }
}
