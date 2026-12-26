package dev.nebula.client.ui.menu;

import com.mojang.blaze3d.pipeline.RenderPipeline;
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

import java.util.OptionalInt;

/** Menggambar frame video langsung ke framebuffer, supaya liquid glass client bisa membiaskannya. */
final class VideoBackdrop {
    private static RenderPipeline pipeline;
    private static boolean broken;

    private VideoBackdrop() {}

    static void draw(GuiGraphics g, int w, int h, Identifier frame) {
        if (!broken) {
            try {
                if (pipeline == null) {
                    pipeline = RenderPipelines.register(RenderPipeline.builder()
                            .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/menu_video"))
                            .withVertexShader("core/screenquad")
                            .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/menu_video"))
                            .withSampler("Video")
                            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                            .withDepthWrite(false)
                            .withCull(false)
                            .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                            .build());
                }
                Minecraft mc = Minecraft.getInstance();
                RenderTarget main = mc.getMainRenderTarget();
                var view = mc.getTextureManager().getTexture(frame).getTextureView();
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "nebula menu video", main.getColorTextureView(), OptionalInt.empty())) {
                    pass.setPipeline(pipeline);
                    pass.bindTexture("Video", view,
                            RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                    pass.draw(0, 3);
                }
                return;
            } catch (Exception e) {
                broken = true;
                NebulaClient.LOGGER.warn("Menu video shader failed, using plain GUI blit", e);
            }
        }
        // cadangan: tetap tampil, tetapi kaca tidak membiaskan video
        g.blit(RenderPipelines.GUI_TEXTURED, frame, 0, 0, 0f, 0f, w, h, 640, 288, 640, 288);
    }
}
