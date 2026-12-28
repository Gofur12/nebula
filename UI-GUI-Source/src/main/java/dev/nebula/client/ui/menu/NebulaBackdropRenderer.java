package dev.nebula.client.ui.menu;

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
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.theme.ThemeManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.lwjgl.system.MemoryStack;

import java.util.OptionalInt;

/** Latar nebula interaktif. Warnanya mengikuti tema client, digambar di bawah liquid glass. */
public final class NebulaBackdropRenderer {
    private static final int UBO_SIZE = 80; // lima vec4
    private static RenderPipeline pipeline;
    private static GpuBuffer uniforms;
    private static boolean broken;
    private static float tapX = -10000f, tapY = -10000f;
    private static long tapAt;

    private NebulaBackdropRenderer() {}

    /** Ketukan dalam koordinat GUI: memunculkan gelombang kejut. */
    public static void tap(double guiX, double guiY) {
        var window = Minecraft.getInstance().getWindow();
        float gs = (float) window.getGuiScale();
        tapX = (float) guiX * gs;
        tapY = Minecraft.getInstance().getMainRenderTarget().height - (float) guiY * gs;
        tapAt = System.currentTimeMillis();
    }

    static boolean draw(int mode, long now) {
        if (broken) return false;
        try {
            if (pipeline == null) {
                pipeline = RenderPipelines.register(RenderPipeline.builder()
                        .withLocation(Identifier.fromNamespaceAndPath("nebula", "pipeline/menu_nebula"))
                        .withVertexShader("core/screenquad")
                        .withFragmentShader(Identifier.fromNamespaceAndPath("nebula", "core/menu_nebula"))
                        .withUniform("Nebula", UniformType.UNIFORM_BUFFER)
                        .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                        .withDepthWrite(false)
                        .withCull(false)
                        .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                        .build());
            }
            Minecraft mc = Minecraft.getInstance();
            RenderTarget main = mc.getMainRenderTarget();
            GpuDevice device = RenderSystem.getDevice();
            CommandEncoder encoder = device.createCommandEncoder();
            if (uniforms == null) {
                uniforms = device.createBuffer(() -> "nebula menu ubo",
                        GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, UBO_SIZE);
            }
            float time = NebulaConfig.get().animations ? (now % 600_000L) / 1000f : 0f;
            float gs = (float) mc.getWindow().getGuiScale();
            float mx = (float) mc.mouseHandler.getScaledXPos(mc.getWindow()) * gs;
            float my = main.height - (float) mc.mouseHandler.getScaledYPos(mc.getWindow()) * gs;
            int a = ThemeManager.current().accent(), b = ThemeManager.current().accent2();
            try (MemoryStack stack = MemoryStack.stackPush()) {
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, UBO_SIZE)
                        .putVec4(main.width, main.height, time, mode)
                        .putVec4(mx, my, tapX, tapY)
                        .putVec4(Math.min(60f, (now - tapAt) / 1000f), 0f, 0f, 0f)
                        .putVec4(((a >> 16) & 255) / 255f, ((a >> 8) & 255) / 255f, (a & 255) / 255f, 1f)
                        .putVec4(((b >> 16) & 255) / 255f, ((b >> 8) & 255) / 255f, (b & 255) / 255f, 1f)
                        .get());
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula menu backdrop",
                    main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline);
                pass.setUniform("Nebula", uniforms);
                pass.draw(0, 3);
            }
            return true;
        } catch (Exception e) {
            broken = true;
            NebulaClient.LOGGER.error("Latar nebula interaktif gagal", e);
            return false;
        }
    }
}
