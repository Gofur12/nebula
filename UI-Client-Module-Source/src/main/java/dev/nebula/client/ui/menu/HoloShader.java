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

/** Cahaya, bingkai, dan proyektor hologram monitor title screen (core/holo). */
public final class HoloShader {
    private static RenderPipeline pipeline;
    private static GpuBuffer uniforms;
    private static boolean broken;

    private HoloShader() {}

    /** Kotak dalam satuan GUI layar. */
    public static void draw(float x, float y, float w, float h, float hover, float zoom) {
        if (broken) return;
        try {
            if (pipeline == null) {
                pipeline = RenderPipelines.register(RenderPipeline.builder()
                        .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/holo"))
                        .withVertexShader("core/screenquad")
                        .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/holo"))
                        .withUniform("Holo", UniformType.UNIFORM_BUFFER)
                        .withBlend(BlendFunction.TRANSLUCENT)
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                        .build());
            }
            Minecraft mc = Minecraft.getInstance();
            RenderTarget main = mc.getMainRenderTarget();
            float s = main.width / (float) Math.max(1, mc.getWindow().getGuiScaledWidth());
            GpuDevice device = RenderSystem.getDevice();
            CommandEncoder encoder = device.createCommandEncoder();
            if (uniforms == null) {
                uniforms = device.createBuffer(() -> "nebula holo ubo",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, 48);
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, 48)
                        .putVec4(main.width, main.height, (System.currentTimeMillis() % 600_000L) / 1000f, hover)
                        .putVec4(x * s, main.height - (y + h) * s, w * s, h * s)
                        .putVec4(zoom, 0f, 0f, 0f)
                        .get());
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula holo",
                    main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline);
                pass.setUniform("Holo", uniforms);
                pass.draw(0, 3);
            }
        } catch (Exception e) {
            broken = true;
            NebulaClient.LOGGER.error("Shader hologram gagal", e);
        }
    }
}
