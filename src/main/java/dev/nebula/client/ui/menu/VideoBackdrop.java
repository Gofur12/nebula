package dev.nebula.client.ui.menu;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

import java.util.OptionalInt;

/** Menggambar frame video langsung ke framebuffer, supaya liquid glass client bisa membiaskannya. */
final class VideoBackdrop {
    private static RenderPipeline pipeline;
    private static boolean broken;
    private static GpuBuffer uniforms;

    private VideoBackdrop() {}


    /** Memulai dekode lebih awal supaya video langsung jalan saat menu dibuka. */
    static void preload() {
        VideoStream.sample(System.currentTimeMillis());
    }

    /** Video 24 fps yang dibaurkan antar frame, jadi mengalir mulus di 60 fps. */
    static void drawVideo(GuiGraphics g, int w, int h, long now) {
        VideoStream.Sample frame = VideoStream.sample(now);
        draw(g, w, h, frame.current(), frame.next(), frame.blend());
    }

    static void draw(GuiGraphics g, int w, int h, Identifier frame) {
        draw(g, w, h, frame, frame, 0f);
    }

    private static void draw(GuiGraphics g, int w, int h, Identifier frame, Identifier next, float blend) {
        if (!broken) {
            try {
                if (pipeline == null) {
                    pipeline = RenderPipelines.register(RenderPipeline.builder()
                            .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/menu_video"))
                            .withVertexShader("core/screenquad")
                            .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/menu_video"))
                            .withSampler("Video")
                            .withSampler("NextFrame")
                            .withUniform("Blend", UniformType.UNIFORM_BUFFER)
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                            .build());
                }
                Minecraft mc = Minecraft.getInstance();
                RenderTarget main = mc.getMainRenderTarget();
                var view = mc.getTextureManager().getTexture(frame).getTextureView();
                var nextView = mc.getTextureManager().getTexture(next).getTextureView();
                if (uniforms == null) {
                    uniforms = RenderSystem.getDevice().createBuffer(() -> "nebula video ubo",
                            GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, 16);
                }
                try (MemoryStack stack = MemoryStack.stackPush()) {
                    RenderSystem.getDevice().createCommandEncoder().writeToBuffer(uniforms.slice(),
                            Std140Builder.onStack(stack, 16).putVec4(blend, 0f, 0f, 0f).get());
                }
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "nebula menu video", main.getColorTextureView(), OptionalInt.empty())) {
                    pass.setPipeline(pipeline);
                    pass.bindTexture("Video", view,
                            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                    pass.bindTexture("NextFrame", nextView,
                            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                    pass.setUniform("Blend", uniforms);
                    pass.draw(0, 3);
                }
                return;
            } catch (Exception e) {
                broken = true;
                NebulaClient.LOGGER.warn("Menu video shader failed, using plain GUI blit", e);
            }
        }
        // cadangan: tetap tampil, tetapi kaca tidak membiaskan video
        g.blit(RenderPipelines.GUI_TEXTURED, frame, 0, 0, 0f, 0f, w, h, w, h);
    }
}
