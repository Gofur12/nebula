package dev.nebula.client.ui.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

import java.util.OptionalInt;

/** Menu utama 3D: dek, kristal, planet, dan drone dihitung per piksel dengan perspektif asli. */
public final class SpaceRenderer {
    private SpaceRenderer() {}

    private static final int UBO_SIZE = 64; // empat vec4
    private static final float DIST = 6f, HEIGHT = 1.6f;
    private static RenderPipeline pipeline;
    private static GpuBuffer uniforms;
    private static boolean broken;

    private static RenderPipeline pipeline() {
        if (pipeline == null) {
            pipeline = RenderPipelines.register(RenderPipeline.builder()
                    .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/space_scene"))
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "core/space_scene"))
                    .withUniform("Space", UniformType.UNIFORM_BUFFER)
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withCull(false)
                    .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                    .build());
        }
        return pipeline;
    }

    /**
     * Koordinat dalam satuan GUI. Mengembalikan false kalau shader gagal, supaya dipakai adegan 2D.
     * petSince: milidetik sejak drone disentuh.
     */
    public static boolean draw(float feetX, float feetY, float scale, float mx, float my,
                               long now, boolean animate, int look, long petSince) {
        if (broken) return false;
        try {
            Minecraft mc = Minecraft.getInstance();
            RenderTarget main = mc.getMainRenderTarget();
            GpuDevice device = RenderSystem.getDevice();
            CommandEncoder encoder = device.createCommandEncoder();
            float gs = (float) mc.getWindow().getGuiScale();
            float t = animate ? (now % 600_000L) / 1000f : 0f;

            float camX = mx * 1.1f, camY = HEIGHT - my * 0.6f;
            float focal = 190f * scale * gs * DIST / 1.8f;
            float ax = feetX * gs, ay = main.height - feetY * gs;

            boolean happy = petSince < 1400;
            float spin = happy ? petSince / 1400f : 0f;
            float dx = -0.72f + (float) Math.sin(t * 0.9) * 0.07f + (float) Math.sin(spin * Math.PI * 4) * 0.3f;
            float dy = 1.55f + (float) Math.sin(t * 1.7) * 0.08f + (float) Math.sin(spin * Math.PI) * 0.35f;
            float dz = 0.2f;

            // Proyeksi yang sama dengan shader, dipakai untuk mendeteksi sentuhan pada drone.
            float depth = DIST - dz;
            float centerX = ax + focal * camX / DIST, centerY = ay + focal * camY / DIST;
            SpaceScene.placeDrone((centerX + focal * (dx - camX) / depth) / gs,
                    (main.height - (centerY + focal * (dy - camY) / depth)) / gs,
                    focal * 0.17f / depth / gs);

            if (uniforms == null) {
                uniforms = device.createBuffer(() -> "nebula space ubo",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, UBO_SIZE);
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, UBO_SIZE)
                        .putVec4(main.width, main.height, t, look)
                        .putVec4(ax, ay, focal, happy ? 1f : 0f)
                        .putVec4(camX, camY, DIST, 0f)
                        .putVec4(dx, dy, dz, 0f)
                        .get());
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula space scene",
                    main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline());
                pass.setUniform("Space", uniforms);
                pass.draw(0, 3);
            }
            return true;
        } catch (Exception e) {
            broken = true;
            NebulaClient.LOGGER.error("Adegan 3D tidak bisa dipakai, memakai adegan 2D", e);
            return false;
        }
    }
}
