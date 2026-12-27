package dev.nebula.client.journey;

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

/** Menggambar core/journey.fsh langsung ke layar; GUI yang dikumpulkan frame ini tampil di atasnya. */
final class JourneyShader {
    private static RenderPipeline pipeline;
    private static GpuBuffer uniforms;
    private static boolean broken;

    private JourneyShader() {}

    static boolean broken() {
        return broken;
    }

    /** time: detik linimasa, negatif berarti latar nebula saja. */
    static void draw(float time, float wall) {
        if (broken) return;
        try {
            if (pipeline == null) {
                pipeline = RenderPipelines.register(RenderPipeline.builder()
                        .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/journey"))
                        .withVertexShader("core/screenquad")
                        .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/journey"))
                        .withUniform("Journey", UniformType.UNIFORM_BUFFER)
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
                uniforms = device.createBuffer(() -> "nebula journey ubo",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, 16);
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, 16)
                        .putVec4(main.width, main.height, time, wall)
                        .get());
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula journey",
                    main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline);
                pass.setUniform("Journey", uniforms);
                pass.draw(0, 3);
            }
        } catch (Exception e) {
            broken = true;
            NebulaClient.LOGGER.error("Shader perjalanan gagal, memakai layar loading bawaan", e);
        }
    }
}
