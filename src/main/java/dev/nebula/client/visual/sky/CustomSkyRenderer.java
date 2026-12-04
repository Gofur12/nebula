package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.visual.VisualDiagnostics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * Replaces the vanilla overworld sky disc with a textured dome.
 *
 * <p>Lifecycle (this is what keeps it valid on Minecraft 1.21.11 and Mobile GLUES):</p>
 * <ul>
 *   <li>{@link #prepare} runs from the client tick, outside any render pass. It creates and
 *       replaces every GPU buffer and texture (dome, floor, comet overlay, procedural textures)
 *       and uploads pixel changes.</li>
 *   <li>{@link #render} runs from the SkyRenderer mixin. It only records one render pass and
 *       draws buffers that already exist; it never allocates, uploads or ticks anything, and it
 *       never nests another render pass.</li>
 * </ul>
 */
public final class CustomSkyRenderer {
    /** Must stay below the far plane at the lowest render distance (2 chunks -> 128 blocks). */
    private static final float DOME_RADIUS = 100.0F;
    private static final float STAR_RADIUS = 99.0F;
    private static final int LONGITUDES = 64;
    private static final int LATITUDES = 24;
    /** Slightly below the horizon so the floor/terrain edge never exposes the clear colour. */
    private static final float DOME_LAT_START = -0.12F;

    private static final int NEBULA_TOP = 0x1A0B4F;
    private static final int NEBULA_BOTTOM = 0xA855F7;
    private static final float COLOR_EASE = 0.22F;

    private static SkyMesh.Built dome;
    private static SkyMesh.Built starDome;
    private static final float[] shownTop = new float[3];
    private static final float[] shownBottom = new float[3];
    private static boolean colorsInitialised;
    private static int builtTop = -1, builtBottom = -1;
    private static float builtVScale = -1.0F;
    private static int ticksSinceBuild;
    private static volatile boolean drewThisFrame;

    private CustomSkyRenderer() {}

    // ------------------------------------------------------------------ client tick

    /** Creates, updates and releases every sky GPU resource. Never call from a render pass. */
    public static void prepare(Minecraft client) {
        NebulaConfig config = NebulaConfig.get();
        boolean active = (config.customSkyEnabled || config.cyberspaceEnabled) && client.level != null;
        if (!active) {
            releaseDome();
            drewThisFrame = false;
            CyberspaceRenderer.prepare(client);
            FallingStarsOverlay.prepare(client);
            return;
        }

        CyberspaceRenderer.prepare(client);
        FallingStarsOverlay.prepare(client);

        int[] target = targetColors(config);
        easeColors(target[0], target[1]);
        int top = pack(shownTop), bottom = pack(shownBottom);
        float vScale = vScale(config);
        boolean stale = dome == null || dome.buffer() == null || dome.buffer().isClosed()
                || vScale != builtVScale || top != builtTop || bottom != builtBottom;
        if (stale && (dome == null || ++ticksSinceBuild >= 2 || vScale != builtVScale)) {
            rebuildDome(top, bottom, vScale);
        }

        if (config.fallingStarsEnabled && !config.cyberspaceEnabled
                && (starDome == null || starDome.buffer() == null || starDome.buffer().isClosed())) {
            buildStarDome();
        } else if ((!config.fallingStarsEnabled || config.cyberspaceEnabled) && starDome != null) {
            releaseStarDome();
        }

        if (!config.cyberspaceEnabled && !"IMAGE".equals(config.customSkyStyle)) {
            CustomSkyAssets.whiteTexture();
        }
    }

    private static int[] targetColors(NebulaConfig config) {
        if (config.cyberspaceEnabled) {
            return new int[]{config.cyberspaceGradientTop, config.cyberspaceGradientBottom};
        }
        if ("NEBULA".equals(config.customSkyStyle)) return new int[]{NEBULA_TOP, NEBULA_BOTTOM};
        return new int[]{config.customSkyGradientTop, config.customSkyGradientBottom};
    }

    /** Eases the displayed gradient toward the target so colour edits fade instead of snapping. */
    private static void easeColors(int targetTop, int targetBottom) {
        if (!colorsInitialised) {
            unpack(targetTop, shownTop);
            unpack(targetBottom, shownBottom);
            colorsInitialised = true;
            return;
        }
        ease(shownTop, targetTop);
        ease(shownBottom, targetBottom);
    }

    private static void ease(float[] shown, int target) {
        float[] goal = new float[3];
        unpack(target, goal);
        for (int i = 0; i < 3; i++) {
            float delta = goal[i] - shown[i];
            shown[i] = Math.abs(delta) < 0.6F ? goal[i] : shown[i] + delta * COLOR_EASE;
        }
    }

    private static void unpack(int rgb, float[] out) {
        out[0] = (rgb >> 16) & 255;
        out[1] = (rgb >> 8) & 255;
        out[2] = rgb & 255;
    }

    private static int pack(float[] rgb) {
        return (Math.round(rgb[0]) << 16) | (Math.round(rgb[1]) << 8) | Math.round(rgb[2]);
    }

    private static float vScale(NebulaConfig config) {
        if (config.cyberspaceEnabled) return 0.5F;
        return "IMAGE".equals(config.customSkyStyle) && CustomSkyAssets.isPanorama() ? 0.5F : 1.0F;
    }

    private static void rebuildDome(int top, int bottom, float vScale) {
        releaseDome();
        try {
            dome = SkyMesh.upload("Nebula sky dome", SkyMesh.dome(DOME_RADIUS, LONGITUDES, LATITUDES,
                    DOME_LAT_START, vScale, top, bottom, false), true);
            builtTop = top;
            builtBottom = bottom;
            builtVScale = vScale;
            ticksSinceBuild = 0;
        } catch (RuntimeException exception) {
            dome = null;
            NebulaClient.LOGGER.error("Could not build the sky dome", exception);
        }
    }

    private static void buildStarDome() {
        releaseStarDome();
        try {
            // Comets use the whole overlay texture, one-sided, plain white so the gradient never dims them.
            starDome = SkyMesh.upload("Nebula falling stars dome", SkyMesh.dome(STAR_RADIUS, LONGITUDES, LATITUDES,
                    0.0F, 1.0F, 0xFFFFFF, 0xFFFFFF, true), false);
        } catch (RuntimeException exception) {
            starDome = null;
            NebulaClient.LOGGER.error("Could not build the falling stars dome", exception);
        }
    }

    // ------------------------------------------------------------------ render (mixin hook)

    /**
     * Draws the custom sky. Returns true when the vanilla sky disc should be cancelled. Returns
     * false, leaving vanilla untouched, whenever anything needed is not ready.
     */
    public static boolean render() {
        drewThisFrame = false;
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSkyEnabled && !config.cyberspaceEnabled) return false;
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || !RenderSystem.isOnRenderThread()) return false;
        if (dome == null || dome.buffer() == null || dome.buffer().isClosed() || dome.vertexCount() == 0) return false;

        DynamicTexture base = config.cyberspaceEnabled ? CyberspaceRenderer.skyTexture()
                : "IMAGE".equals(config.customSkyStyle) ? CustomSkyAssets.texture() : CustomSkyAssets.whiteTexture();
        if (base == null) return false;

        GpuBuffer floorBuffer = null;
        int floorVertices = 0;
        DynamicTexture floor = null;
        if (config.cyberspaceEnabled) {
            floor = CyberspaceRenderer.floorTexture();
            floorBuffer = CyberspaceRenderer.floorBuffer();
            floorVertices = CyberspaceRenderer.floorVertexCount();
        }
        DynamicTexture comets = null;
        if (config.fallingStarsEnabled && !config.cyberspaceEnabled && starDome != null
                && starDome.buffer() != null && !starDome.buffer().isClosed()) {
            comets = FallingStarsOverlay.texture();
        }

        float pulse = config.cyberspaceEnabled ? CyberspaceRenderer.horizonPulse() : 1.0F;
        GpuBufferSlice baseTransform = RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(), new Vector4f(pulse, pulse, pulse, 1.0F),
                new Vector3f(), new Matrix4f());
        GpuBufferSlice plainTransform = RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                new Vector3f(), new Matrix4f());
        GpuTextureView color = client.getMainRenderTarget().getColorTextureView();
        GpuTextureView depth = client.getMainRenderTarget().getDepthTextureView();

        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Nebula custom sky", color, OptionalInt.empty(),
                        depth, OptionalDouble.empty())) {
            pass.setPipeline(RenderPipelines.END_SKY);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", baseTransform);
            pass.bindTexture("Sampler0", base.getTextureView(), base.getSampler());
            pass.setVertexBuffer(0, dome.buffer());
            pass.draw(0, dome.vertexCount());

            if (floor != null && floorBuffer != null && floorVertices > 0) {
                pass.setUniform("DynamicTransforms", plainTransform);
                pass.bindTexture("Sampler0", floor.getTextureView(), floor.getSampler());
                pass.setVertexBuffer(0, floorBuffer);
                pass.draw(0, floorVertices);
            }

            if (comets != null) {
                // GUI_TEXTURED is a position/uv/colour pipeline with alpha blending, which the
                // opaque sky pipeline does not have; transparent comet pixels must not paint black.
                pass.setPipeline(RenderPipelines.GUI_TEXTURED);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", plainTransform);
                pass.bindTexture("Sampler0", comets.getTextureView(), comets.getSampler());
                pass.setVertexBuffer(0, starDome.buffer());
                pass.draw(0, starDome.singleSidedCount());
            }
        }
        drewThisFrame = true;
        VisualDiagnostics.skyDrawn();
        return true;
    }

    /** True when the custom sky replaced the vanilla disc this frame, so sun/moon/stars should not draw over it. */
    public static boolean hidesVanillaCelestials() {
        return drewThisFrame;
    }

    // ------------------------------------------------------------------ cleanup

    private static void releaseDome() {
        if (dome != null && dome.buffer() != null) dome.buffer().close();
        dome = null;
        builtTop = builtBottom = -1;
        builtVScale = -1.0F;
        colorsInitialised = false;
        releaseStarDome();
    }

    private static void releaseStarDome() {
        if (starDome != null && starDome.buffer() != null) starDome.buffer().close();
        starDome = null;
    }

    public static void close() {
        releaseDome();
        drewThisFrame = false;
    }
}
