package dev.nebula.client.ui.menu;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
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

/** Ruang kapal nebula yang digambar penuh oleh shader, tanpa video maupun tekstur. */
final class NebulaRoom {
    private static RenderPipeline pipeline;
    private static GpuBuffer uniforms;
    private static boolean broken;

    private NebulaRoom() {}

    static void draw(long now, float alpha) {
        draw(now, alpha, 0f);
    }

    /** Hanya bagian layar mulai dari pecahan lebar {@code from} ke kanan. */
    static void drawRight(long now, float from) {
        draw(now, 1f, from);
    }

    private static void draw(long now, float alpha, float from) {
        if (broken || alpha <= 0f) return;
        try {
            if (pipeline == null) {
                pipeline = RenderPipelines.register(RenderPipeline.builder()
                        .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/menu_room"))
                        .withVertexShader("core/screenquad")
                        .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/menu_room"))
                        .withUniform("Room", UniformType.UNIFORM_BUFFER)
                        .withBlend(BlendFunction.TRANSLUCENT)
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                        .build());
            }
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            GpuDevice device = RenderSystem.getDevice();
            CommandEncoder encoder = device.createCommandEncoder();
            if (uniforms == null) {
                uniforms = device.createBuffer(() -> "nebula room ubo",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, 16);
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, 16)
                        .putVec4(main.width, main.height, (now % 600_000L) / 1000f, Math.min(1f, alpha))
                        .get());
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula room",
                    main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline);
                pass.setUniform("Room", uniforms);
                if (from > 0f) {
                    int x = Math.min(main.width - 1, Math.round(main.width * from));
                    pass.enableScissor(x, 0, main.width - x, main.height);
                }
                pass.draw(0, 3);
            }
        } catch (Exception e) {
            broken = true;
            NebulaClient.LOGGER.error("Latar ruang nebula gagal", e);
        }
    }
}
