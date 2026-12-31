package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PremiumLicense;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Random;

/**
 * Textured, camera-centred equirectangular sky sphere with a procedural star layer.
 * All GPU work is performed on the render thread.
 */
public final class CustomSkyRenderer {
    private static final int LONGITUDE_SEGMENTS = 96;
    private static final int LATITUDE_SEGMENTS = 48;
    private static final int STAR_COUNT = 900;
    private static final int STAR_CLUSTER_COUNT = 5;
    private static final int STARS_PER_CLUSTER = 44;
    private static final int TOTAL_STAR_COUNT = STAR_COUNT + STAR_CLUSTER_COUNT * STARS_PER_CLUSTER;
    private static final int DUST_COUNT = 960;
    private static final int DUST_LANE_COUNT = 3;
    private static final int DUST_LANE_SEGMENTS = 72;
    private static final int GALACTIC_ARM_COUNT = 2;
    private static final int GALACTIC_ARM_SEGMENTS = 96;
    private static final int AURORA_CURTAIN_COUNT = 6;
    private static final int AURORA_CURTAIN_SEGMENTS = 96;
    private static final int AURORA_RAY_COUNT = 64;
    private static final int AURORA_RAY_SEGMENTS = 16;
    private static final int COMET_COUNT = 7;
    private static final int CORE_GLOW_SEGMENTS = 48;
    private static final int CORE_GLOW_RINGS = 6;
    private static final int NEBULA_COUNT = 28;
    private static final int NEBULA_SEGMENTS = 32;
    private static final int NEBULA_RINGS = 5;
    private static final int NEBULA_FILAMENTS = 3;
    private static final int FILAMENT_SEGMENTS = 28;
    private static final int NEBULA_WISPS = 4;
    private static final int WISP_SEGMENTS = 36;
    private static final float BASE_RADIUS = 100.0F;

    private static final RenderPipeline TEXTURE_PIPELINE = RenderPipelines.register(RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/custom_sky"))
            .withVertexShader("core/position_tex")
            .withFragmentShader("core/position_tex")
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withSampler("Sampler0")
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS)
            .build());

    private static final RenderPipeline STAR_PIPELINE = RenderPipelines.register(RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/custom_sky_stars"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false)
            .withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
            .build());

    private static GpuBuffer sphereBuffer;
    private static GpuBuffer secretSphereBuffer;
    private static GpuBuffer animeSkyGradientBuffer;
    private static GpuBuffer customSkyGradientBuffer;
    private static int customSkyGradientKey;
    private static GpuBuffer starBuffer;
    private static GpuBuffer dustBuffer;
    private static GpuBuffer coreGlowBuffer;
    private static GpuBuffer coreHaloBuffer;
    private static GpuBuffer auroraBuffer;
    private static GpuBuffer cometBuffer;
    private static GpuBuffer nebulaBuffer;
    private static GpuBuffer filamentBuffer;
    private static String nebulaPreset;
    private static String starPreset;
    private static boolean warnedRenderFailure;

    private CustomSkyRenderer() {}

    /** True only when the premium Secret Sky panorama is actually loadable. */
    public static boolean isPlainSecretSkyActive(Minecraft minecraft) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSkyEnabled || config.customSky3dLayersEnabled
                || !config.customSkyPngEnabled || !PremiumLicense.isActive()
                || !"nebula_secret".equalsIgnoreCase(config.customSkyPreset)) {
            return false;
        }
        return CustomSkyTextureCache.getOrLoad(minecraft) != null;
    }

    /**
     * Smoothly colors the world background across Minecraft's day cycle.
     * Daylight keeps a readable blue-violet atmosphere, twilight adds a
     * magenta horizon tint, and night returns to deep cosmic purple.
     */
    public static Vector4f getDaylightClearColor(Minecraft minecraft) {
        long time = minecraft.level == null ? 18_000L : minecraft.level.getDayTime();
        float phase = (time % 24_000L) / 24_000.0F;
        float solar = (float) Math.sin(phase * Math.PI * 2.0D);
        // This value is used only for LevelRenderer's color/depth clear.
        // Keep daytime luminance healthy: do not turn the world lighting down.
        float daylight = smoothstep(-0.18F, 0.35F, solar);
        float twilight = (float) Math.pow(
                1.0F - Math.min(1.0F, Math.abs(solar)), 7.0D);
        float red = lerp(0.010F, 0.245F, daylight) + twilight * 0.205F;
        float green = lerp(0.006F, 0.125F, daylight) + twilight * 0.045F;
        float blue = lerp(0.028F, 0.405F, daylight) + twilight * 0.135F;
        return new Vector4f(red, green, blue, 1.0F);
    }

    private static float smoothstep(float edge0, float edge1, float value) {
        float t = Math.max(0.0F, Math.min(1.0F, (value - edge0) / (edge1 - edge0)));
        return t * t * (3.0F - 2.0F * t);
    }

    private static float lerp(float start, float end, float amount) {
        return start + (end - start) * amount;
    }

    private static float getNightFactor(Minecraft minecraft) {
        if (minecraft.level == null) return 1.0F;
        long time = minecraft.level.getDayTime();
        float solar = (float) Math.sin((time % 24_000L) / 24_000.0F * Math.PI * 2.0D);
        return 1.0F - smoothstep(-0.08F, 0.30F, solar);
    }

    /**
     * Five-layer Nebula Sky rendered through Minecraft's 1.21.11 RenderPass pipeline.
     * This deliberately shares the same GPU pipeline and sphere mesh as the legacy sky renderer.
     */
    public static boolean renderNebulaLayers(Minecraft minecraft) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSky3dLayersEnabled) return false;
        try {
            if (sphereBuffer == null) sphereBuffer = createSphere(1.0F);
            float speed = Math.max(0.0F, config.customSky3dSpeed / 100.0F);
            float brightness = Math.max(0.0F, Math.min(1.5F, config.customSky3dBrightness / 100.0F));
            double t = System.nanoTime() * 0.000000001D * speed;
            float globalYaw = (float) (t * 0.25D);
            float cloudYaw = globalYaw + 2.0F * (float) Math.sin(t * 0.05D);
            float gasYaw = globalYaw - 2.5F * (float) Math.sin(t * 0.05D + 0.6D);
            float gasPulse = 0.88F + 0.12F * (float) Math.sin(t * 0.6D);
            float corePulse = 0.85F + 0.15F * (float) Math.sin(t * 1.7D);
            float starsAPulse = 0.65F + 0.35F * (float) Math.sin(t * 2.3D);
            float starsBPulse = 0.65F + 0.35F * (float) Math.sin(t * 1.9D + 2.0D);
            Identifier[] layers = {
                    Identifier.fromNamespaceAndPath("nebula", "textures/sky/cloud.png"),
                    Identifier.fromNamespaceAndPath("nebula", "textures/sky/gas.png"),
                    Identifier.fromNamespaceAndPath("nebula", "textures/sky/core.png"),
                    Identifier.fromNamespaceAndPath("nebula", "textures/sky/stars_a.png"),
                    Identifier.fromNamespaceAndPath("nebula", "textures/sky/stars_b.png")
            };
            float[] yaw = {cloudYaw, gasYaw, globalYaw, globalYaw, globalYaw};
            float[] pitch = {
                    1.5F * (float) Math.sin(t * 0.037D),
                    1.2F * (float) Math.sin(t * 0.041D + 1.0D), 0.0F, 0.0F, 0.0F
            };
            float[] alpha = {1.0F, gasPulse, corePulse, starsAPulse, starsBPulse};

            GpuTextureView color = minecraft.getMainRenderTarget().getColorTextureView();
            GpuTextureView depth = minecraft.getMainRenderTarget().getDepthTextureView();
            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            int indexCount = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 6;
            var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            int renderedLayers = 0;
            String[] layerKeys = {"sky3d_cloud", "sky3d_gas", "sky3d_core", "sky3d_stars_a", "sky3d_stars_b"};
            for (int i = 0; i < layers.length; i++) {
                if (!config.moduleStates.getOrDefault(layerKeys[i], true)) continue;
                var texture = minecraft.getTextureManager().getTexture(layers[i]);
                if (texture == null || texture.getTextureView() == null) continue;
                modelView.pushMatrix();
                modelView.rotateY((float) Math.toRadians(yaw[i]));
                modelView.rotateX((float) Math.toRadians(pitch[i]));
                GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness, brightness, brightness,
                                Math.max(0.0F, Math.min(1.0F, alpha[i]))),
                        new Vector3f(), new Matrix4f());
                modelView.popMatrix();
                String layerName = "Nebula 3D Sky Layer " + i;
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> layerName, color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(TEXTURE_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", transforms);
                    pass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
                    pass.setVertexBuffer(0, sphereBuffer);
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                    renderedLayers++;
                }
            }
            // Do not cancel vanilla sky when every custom texture failed to load.
            // This prevents a black sky after resource-pack reloads or missing assets.
            return renderedLayers > 0;
        } catch (Throwable throwable) {
            if (!warnedRenderFailure) {
                warnedRenderFailure = true;
                NebulaClient.LOGGER.error("Failed to render Nebula 3D sky layers", throwable);
            }
            return false;
        }
    }

    /** Draws the custom sky. False means the caller should retain vanilla's sky disc. */
    public static boolean render(Minecraft minecraft) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSkyEnabled) return false;

        // A user panorama is optional: the procedural sky must still render
        // when no PNG has been placed in config/nebula/sky/.
        DynamicTexture texture = config.customSkyPngEnabled && PremiumLicense.isActive()
                ? CustomSkyTextureCache.getOrLoad(minecraft) : null;

        try {
            String requestedPreset = config.customSkyPreset == null
                    ? "cosmic_sunset" : config.customSkyPreset.toLowerCase(java.util.Locale.ROOT);
            boolean secretPreset = "nebula_secret".equals(requestedPreset) && PremiumLicense.isActive() && texture != null;
            String selectedPreset = secretPreset ? "custom"
                    : "nebula_secret".equals(requestedPreset) ? "cosmic_sunset" : requestedPreset;
            if ("custom".equals(selectedPreset) && !PremiumLicense.isActive()) selectedPreset = "cosmic_sunset";
            if (texture != null) {
                if (secretPreset) {
                    if (secretSphereBuffer == null) secretSphereBuffer = createSphere(0.75F);
                } else if (sphereBuffer == null) {
                    sphereBuffer = createSphere(1.0F);
                }
            }
            if ("anime_cumulus".equals(selectedPreset) && animeSkyGradientBuffer == null) {
                animeSkyGradientBuffer = createAnimeSkyGradient();
            }
            if ("custom".equals(selectedPreset)) {
                // Quantize the world clock to avoid rebuilding a GPU buffer every tick.
                int skyTime = minecraft.level == null ? Math.floorMod(config.customSkyTime, 24000)
                        : Math.floorMod(minecraft.level.getDayTime() + 6000L, 24000) / 200 * 200;
                int gradientKey = gradientKey(config, skyTime);
                if (customSkyGradientBuffer == null || gradientKey != customSkyGradientKey) {
                    if (customSkyGradientBuffer != null) customSkyGradientBuffer.close();
                    customSkyGradientBuffer = createCustomSkyGradient(config, skyTime);
                    customSkyGradientKey = gradientKey;
                }
            }
            boolean customMix = "custom".equals(selectedPreset);
            String cloudPreset = customMix && config.customSkyClouds ? "anime_cumulus" : selectedPreset;
            if (starBuffer == null || !selectedPreset.equals(starPreset)) {
                if (starBuffer != null) starBuffer.close();
                starBuffer = createStarfield(selectedPreset);
                starPreset = selectedPreset;
            }
            if (dustBuffer == null) dustBuffer = createCosmicDust();
            if (coreGlowBuffer == null) coreGlowBuffer = createCoreGlow();
            if (coreHaloBuffer == null) coreHaloBuffer = createCoreHalo();
            if (auroraBuffer == null) auroraBuffer = createAuroraCurtains();
            if (cometBuffer == null) cometBuffer = createCometField();
            if (nebulaBuffer == null || !cloudPreset.equals(nebulaPreset)) {
                if (nebulaBuffer != null) nebulaBuffer.close();
                nebulaBuffer = createNebulaClouds(cloudPreset);
                if (filamentBuffer != null) filamentBuffer.close();
                filamentBuffer = createNebulaFilaments(cloudPreset);
                nebulaPreset = cloudPreset;
            }

            float brightness = secretPreset ? 1.0F : config.customSkyBrightness / 100.0F
                    * (config.customSky3dLayersEnabled ? config.customSky3dBrightness / 100.0F : 1.0F);
            float opacity = secretPreset ? 1.0F : config.customSkyOpacity / 100.0F;
            float nightFactor = getNightFactor(minecraft);
            float rotationDegrees = secretPreset ? 0.0F : config.customSkyRotation
                    + (System.currentTimeMillis() % 3_600_000L)
                    * config.customSkySpeed * (config.customSky3dLayersEnabled ? config.customSky3dSpeed / 100.0F : 1.0F) * 0.00004F;
            float radius = BASE_RADIUS * config.customSkyScale / 100.0F;

            // Presets tint the panorama itself instead of only changing a UI label.
            // Values are deliberately restrained so user artwork remains recognizable.
            float tintRed;
            float tintGreen;
            float tintBlue;
            switch (secretPreset ? "nebula_secret"
                    : config.customSkyPreset == null ? "cosmic_sunset"
                    : config.customSkyPreset.toLowerCase(java.util.Locale.ROOT)) {
                case "nebula_secret" -> {
                    tintRed = 1.08F;
                    tintGreen = 0.62F;
                    tintBlue = 1.34F;
                }
                case "milky_way" -> {
                    tintRed = 0.78F;
                    tintGreen = 0.86F;
                    tintBlue = 1.12F;
                }
                case "blue_nebula" -> {
                    tintRed = 0.56F;
                    tintGreen = 0.78F;
                    tintBlue = 1.18F;
                }
                default -> {
                    tintRed = 1.16F;
                    tintGreen = 0.72F;
                    tintBlue = 0.92F;
                }
            }
            double animationTime = System.nanoTime() * 0.000000001D;
            float starPulse = (secretPreset ? 0.97F : 0.94F)
                    + (secretPreset ? 0.09F : 0.06F) * (float) Math.sin(animationTime * (secretPreset ? 2.1D : 1.7D));
            float cloudDrift = (float) Math.sin(animationTime * (secretPreset ? 0.11D : 0.075D))
                    * (secretPreset ? 0.026F : 0.018F);
            float cloudTilt = (float) Math.cos(animationTime * 0.052D) * 0.009F;
            float corePulse = 1.0F + (secretPreset ? 0.065F : 0.035F)
                    * (float) Math.sin(animationTime * (secretPreset ? 1.15D : 0.82D));

            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            modelView.pushMatrix();
            try {
                modelView.rotateY((float) Math.toRadians(rotationDegrees));
                modelView.scale(radius / BASE_RADIUS, radius / BASE_RADIUS, radius / BASE_RADIUS);

                GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(secretPreset ? 1.0F : brightness * tintRed,
                        secretPreset ? 1.0F : brightness * tintGreen,
                        secretPreset ? 1.0F : brightness * tintBlue, opacity),
                        new Vector3f(),
                        new Matrix4f()
                );

                GpuTextureView color = minecraft.getMainRenderTarget().getColorTextureView();
                GpuTextureView depth = minecraft.getMainRenderTarget().getDepthTextureView();

                // Base panorama is optional. Without a PNG, keep the procedural
                // nebula, stars, dust and core layers active and still suppress vanilla.
                if (texture != null) {
                    try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                            () -> "Nebula Custom Sky Panorama", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                        pass.setPipeline(TEXTURE_PIPELINE);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms", transforms);
                        pass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
                        pass.setVertexBuffer(0, secretPreset ? secretSphereBuffer : sphereBuffer);
                        var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                        int indexCount = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 6;
                        pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                        pass.drawIndexed(0, 0, indexCount, 1);
                    }
                }

                // Secret Sky is a plain panorama: no gradients, stars, clouds, aurora, or overlays.
                if (!secretPreset) {
                // Draw the procedural atmosphere AFTER the optional panorama so
                // its gradient cannot be hidden by the larger texture sphere.
                if ("anime_cumulus".equals(selectedPreset) || customMix && config.customSkyGradientEnabled) {
                    GpuBuffer gradientBuffer = customMix ? customSkyGradientBuffer : animeSkyGradientBuffer;
                    float gradientAlpha = customMix
                            ? Math.max(0.0F, Math.min(1.0F, config.customSkyGradientStrength / 100.0F))
                            : 1.0F;
                    GpuBufferSlice skyGradientTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                            modelView, new Vector4f(1.0F, 1.0F, 1.0F, gradientAlpha),
                            new Vector3f(), new Matrix4f());
                    try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                            () -> "Nebula Procedural Sky Gradient", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                        pass.setPipeline(STAR_PIPELINE);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms", skyGradientTransforms);
                        pass.setVertexBuffer(0, gradientBuffer);
                        var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                        int indexCount = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 6;
                        pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                        pass.drawIndexed(0, 0, indexCount, 1);
                    }
                }

                // Custom mix toggles each visual family independently. Legacy presets
                // retain their original complete composition.
                if (!customMix || config.customSkyMilkyWay) {
                // A broad radial core glow gives the nebula a luminous focal point.
                modelView.pushMatrix();
                modelView.scale(corePulse, corePulse, 1.0F);
                GpuBufferSlice coreTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed * 1.08F,
                                brightness * tintGreen * 1.04F,
                                brightness * tintBlue * 1.16F, opacity * 0.72F),
                        new Vector3f(), new Matrix4f());
                modelView.popMatrix();
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Cosmic Core Glow", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(STAR_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", coreTransforms);
                    pass.setVertexBuffer(0, coreGlowBuffer);
                    var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                    int indexCount = CORE_GLOW_RINGS * CORE_GLOW_SEGMENTS * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                }

                // A wider, dimmer halo sits slightly behind the central glow,
                // adding a second depth cue without a texture or extra shader.
                modelView.pushMatrix();
                modelView.scale(1.035F + (corePulse - 1.0F) * 0.45F,
                        1.035F + (corePulse - 1.0F) * 0.45F, 1.0F);
                GpuBufferSlice haloTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed * 0.78F,
                                brightness * tintGreen * 0.82F,
                                brightness * tintBlue * 1.08F, opacity * 0.38F),
                        new Vector3f(), new Matrix4f());
                modelView.popMatrix();
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Diffuse Core Halo", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(STAR_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", haloTransforms);
                    pass.setVertexBuffer(0, coreHaloBuffer);
                    var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                    int indexCount = CORE_GLOW_RINGS * CORE_GLOW_SEGMENTS * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                }

                }

                if (!customMix || config.customSkyClouds || secretPreset) {
                // Slowly drifting cloud layers animate through matrix transforms;
                // meshes remain static, avoiding per-frame CPU rebuilds and GPU uploads.
                modelView.pushMatrix();
                modelView.rotateY(cloudDrift);
                modelView.rotateX(cloudTilt);
                GpuBufferSlice nebulaTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed, brightness * tintGreen,
                                brightness * tintBlue, opacity * 0.82F),
                        new Vector3f(),
                        new Matrix4f()
                );
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Cosmic Cloud Layer", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(STAR_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", nebulaTransforms);
                    pass.setVertexBuffer(0, nebulaBuffer);
                    var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                    int indexCount = NEBULA_COUNT * 3 * NEBULA_RINGS * NEBULA_SEGMENTS * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                }
                modelView.popMatrix();

                }

                if (!customMix || config.customSkyAurora || secretPreset) {
                    // The aurora is anchored independently of the user sky rotation.
                    // Its static mesh is animated only by a restrained local breathing motion.
                    modelView.pushMatrix();
                    modelView.rotateY((float) -Math.toRadians(rotationDegrees));
                    float auroraSway = (float) Math.sin(animationTime * 0.17D) * 0.008F
                            + (float) Math.sin(animationTime * 0.31D) * 0.004F;
                    float auroraBreath = 0.88F + 0.12F * (float) Math.sin(animationTime * 0.42D);
                    modelView.rotateZ(auroraSway);
                    GpuBufferSlice auroraTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                            modelView,
                            new Vector4f(brightness * 0.94F, brightness * 0.72F,
                                    brightness * 1.18F, opacity * nightFactor * auroraBreath),
                            new Vector3f(), new Matrix4f());
                    modelView.popMatrix();
                    try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                            () -> "Nebula Aurora Curtains v2", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                        pass.setPipeline(STAR_PIPELINE);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms", auroraTransforms);
                        pass.setVertexBuffer(0, auroraBuffer);
                        var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                        int indexCount = (AURORA_CURTAIN_COUNT * AURORA_CURTAIN_SEGMENTS
                                + AURORA_RAY_COUNT * AURORA_RAY_SEGMENTS) * 6;
                        pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                        pass.drawIndexed(0, 0, indexCount, 1);
                    }
                }

                if (!customMix || config.customSkyComets || secretPreset) {
                    modelView.pushMatrix();
                    float cometDrift = (float) (animationTime * 0.012D);
                    modelView.rotateY(cometDrift);
                    modelView.rotateX((float) Math.sin(animationTime * 0.18D) * 0.012F);
                    float cometPulse = 0.72F + 0.28F * (float) Math.sin(animationTime * 1.7D);
                    GpuBufferSlice cometTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                            modelView,
                            new Vector4f(brightness * 1.08F, brightness * 1.12F,
                                    brightness * 1.22F, opacity * cometPulse),
                            new Vector3f(), new Matrix4f());
                    try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                            () -> "Nebula Comets and Falling Stars", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                        pass.setPipeline(STAR_PIPELINE);
                        RenderSystem.bindDefaultUniforms(pass);
                        pass.setUniform("DynamicTransforms", cometTransforms);
                        pass.setVertexBuffer(0, cometBuffer);
                        var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                        int indexCount = COMET_COUNT * 2 * 6;
                        pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                        pass.drawIndexed(0, 0, indexCount, 1);
                    }
                    modelView.popMatrix();
                }

                if (!customMix || config.customSkyClouds) {
                // Filaments follow the cloud drift with a tiny phase offset.
                modelView.pushMatrix();
                modelView.rotateY(cloudDrift * 1.12F);
                modelView.rotateX(cloudTilt * 0.85F);

                // Fine luminous filaments add structure inside the broad cloud masses.
                // Tapered ribbons create wisps without hard-edged line primitives.
                GpuBufferSlice filamentTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed * 1.12F,
                                brightness * tintGreen * 1.12F,
                                brightness * tintBlue * 1.18F,
                                opacity * 0.72F),
                        new Vector3f(),
                        new Matrix4f()
                );
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Luminous Filaments", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(STAR_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", filamentTransforms);
                    pass.setVertexBuffer(0, filamentBuffer);
                    var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                    int indexCount = NEBULA_COUNT * (NEBULA_FILAMENTS * FILAMENT_SEGMENTS
                            + NEBULA_WISPS * WISP_SEGMENTS) * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                }
                modelView.popMatrix();

                }
                if (!customMix || config.customSkyMilkyWay) {
                // Fine dust motes add a quiet depth layer behind the brighter stars.
                GpuBufferSlice dustTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed, brightness * tintGreen,
                                brightness * tintBlue, opacity * 0.52F),
                        new Vector3f(),
                        new Matrix4f()
                );
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Cosmic Dust", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(STAR_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", dustTransforms);
                    pass.setVertexBuffer(0, dustBuffer);
                    var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                    int indexCount = (DUST_COUNT + DUST_LANE_COUNT * DUST_LANE_SEGMENTS
                            + GALACTIC_ARM_COUNT * GALACTIC_ARM_SEGMENTS) * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                }

                }
                if (!customMix || config.customSkyStars) {
                // Procedural stars are independent of the supplied PNG, so even a
                // simple panorama gains depth and a consistent Nebula identity.
                GpuBufferSlice starTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed * 1.18F * starPulse,
                                brightness * tintGreen * 1.12F * starPulse,
                                brightness * tintBlue * 1.30F * starPulse,
                                Math.min(1.0F, opacity * (0.035F + nightFactor * 1.115F))),
                        new Vector3f(),
                        new Matrix4f()
                );
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Custom Sky Stars", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(STAR_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", starTransforms);
                    pass.setVertexBuffer(0, starBuffer);
                    var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                    int indexCount = TOTAL_STAR_COUNT * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                }
                }
                }
            } finally {
                modelView.popMatrix();
            }

            warnedRenderFailure = false;
            return true;
        } catch (RuntimeException exception) {
            if (!warnedRenderFailure) {
                NebulaClient.LOGGER.warn("Custom Sky renderer failed; vanilla sky disc will be used", exception);
                warnedRenderFailure = true;
            }
            return false;
        }
    }

    private static int gradientKey(NebulaConfig config, int skyTime) {
        int key = config.customSkyDawnColor;
        key = 31 * key + config.customSkyDayColor;
        key = 31 * key + config.customSkyDuskColor;
        key = 31 * key + config.customSkyNightColor;
        key = 31 * key + skyTime;
        return 31 * key + config.customSkyGradientStrength;
    }

    private static GpuBuffer createCustomSkyGradient(NebulaConfig config, int skyTime) {
        int vertexCount = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        int time = skyTime;
        int timeColor = colorAtTime(config, time);
        int night = config.customSkyNightColor & 0xFFFFFF;
        int zenith = blendColor(timeColor, night, 0.58F);
        int strength = Math.max(0, Math.min(100, config.customSkyGradientStrength));
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int latitude = 0; latitude < LATITUDE_SEGMENTS; latitude++) {
                double lat0 = -Math.PI * 0.5D + Math.PI * latitude / LATITUDE_SEGMENTS;
                double lat1 = -Math.PI * 0.5D + Math.PI * (latitude + 1) / LATITUDE_SEGMENTS;
                for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
                    double lon0 = Math.PI * 2.0D * longitude / LONGITUDE_SEGMENTS;
                    double lon1 = Math.PI * 2.0D * (longitude + 1) / LONGITUDE_SEGMENTS;
                    addCustomSkyVertex(builder, lon0, lat0, timeColor, zenith, strength);
                    addCustomSkyVertex(builder, lon0, lat1, timeColor, zenith, strength);
                    addCustomSkyVertex(builder, lon1, lat1, timeColor, zenith, strength);
                    addCustomSkyVertex(builder, lon1, lat0, timeColor, zenith, strength);
                }
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula User Gradient Sky", 32, mesh.vertexBuffer());
            }
        }
    }

    private static int colorAtTime(NebulaConfig config, int time) {
        int[] colors = {config.customSkyNightColor, config.customSkyDawnColor,
                config.customSkyDayColor, config.customSkyDuskColor, config.customSkyNightColor};
        int segment = Math.min(3, time / 6_000);
        float blend = smoothstep(0.0F, 1.0F, (time - segment * 6_000) / 6_000.0F);
        return blendColor(colors[segment], colors[segment + 1], blend);
    }

    private static int blendColor(int first, int second, float amount) {
        int r = Math.round(lerp((first >> 16) & 255, (second >> 16) & 255, amount));
        int g = Math.round(lerp((first >> 8) & 255, (second >> 8) & 255, amount));
        int b = Math.round(lerp(first & 255, second & 255, amount));
        return (r << 16) | (g << 8) | b;
    }

    private static void addCustomSkyVertex(BufferBuilder builder, double longitude, double latitude,
                                           int horizonColor, int zenithColor, int strength) {
        float y = (float) Math.sin(latitude);
        float vertical = smoothstep(-0.12F, 0.88F, y);
        int color = blendColor(horizonColor, zenithColor, vertical);
        float radius = BASE_RADIUS * 1.012F;
        float cosLat = (float) Math.cos(latitude);
        int alpha = 255; // Gradient strength is applied once by the render transform.
        builder.addVertex((float) Math.cos(longitude) * cosLat * radius,
                y * radius, (float) Math.sin(longitude) * cosLat * radius)
                .setColor((color >> 16) & 255, (color >> 8) & 255, color & 255, alpha);
    }

    private static GpuBuffer createAnimeSkyGradient() {
        int vertexCount = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int latitude = 0; latitude < LATITUDE_SEGMENTS; latitude++) {
                float v0 = (float) latitude / LATITUDE_SEGMENTS;
                float v1 = (float) (latitude + 1) / LATITUDE_SEGMENTS;
                double lat0 = -Math.PI * 0.5D + Math.PI * v0;
                double lat1 = -Math.PI * 0.5D + Math.PI * v1;
                for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
                    double lon0 = Math.PI * 2.0D * longitude / LONGITUDE_SEGMENTS;
                    double lon1 = Math.PI * 2.0D * (longitude + 1) / LONGITUDE_SEGMENTS;
                    addAnimeSkyVertex(builder, lon0, lat0);
                    addAnimeSkyVertex(builder, lon0, lat1);
                    addAnimeSkyVertex(builder, lon1, lat1);
                    addAnimeSkyVertex(builder, lon1, lat0);
                }
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Anime Painted Sky Gradient", 32, mesh.vertexBuffer());
            }
        }
    }

    private static void addAnimeSkyVertex(BufferBuilder builder, double longitude, double latitude) {
        float y = (float) Math.sin(latitude);
        float t = Math.max(0.0F, Math.min(1.0F, (y + 0.08F) / 0.92F));
        // Three broad painted bands blended smoothly: warm luminous horizon,
        // pale cyan atmosphere, then a deeper clean blue overhead.
        float red;
        float green;
        float blue;
        if (t < 0.42F) {
            float blend = smoothstep(0.0F, 0.42F, t);
            red = lerp(0.91F, 0.43F, blend);
            green = lerp(0.73F, 0.72F, blend);
            blue = lerp(0.72F, 0.91F, blend);
        } else {
            float blend = smoothstep(0.42F, 1.0F, t);
            red = lerp(0.43F, 0.12F, blend);
            green = lerp(0.72F, 0.39F, blend);
            blue = lerp(0.91F, 0.78F, blend);
        }
        float sunGlow = (float) Math.pow(Math.max(0.0D, Math.cos(longitude - 1.2D)), 10.0D)
                * (1.0F - smoothstep(0.02F, 0.48F, t)) * 0.10F;
        red = Math.min(1.0F, red + sunGlow);
        green = Math.min(1.0F, green + sunGlow * 0.62F);
        blue = Math.min(1.0F, blue + sunGlow * 0.48F);
        float radius = BASE_RADIUS * 0.995F;
        float cosLat = (float) Math.cos(latitude);
        float x = (float) Math.cos(longitude) * cosLat * radius;
        float z = (float) Math.sin(longitude) * cosLat * radius;
        builder.addVertex(x, y * radius, z).setColor(
                Math.round(red * 255.0F), Math.round(green * 255.0F),
                Math.round(blue * 255.0F), 255);
    }

    private static GpuBuffer createSphere(float verticalContentHeight) {
        int vertexCount = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_TEX.getVertexSize();

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

            for (int latitude = 0; latitude < LATITUDE_SEGMENTS; latitude++) {
                float v0 = (float) latitude / LATITUDE_SEGMENTS;
                float v1 = (float) (latitude + 1) / LATITUDE_SEGMENTS;
                double lat0 = -Math.PI * 0.5D + Math.PI * v0;
                double lat1 = -Math.PI * 0.5D + Math.PI * v1;

                for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
                    float u0 = (float) longitude / LONGITUDE_SEGMENTS;
                    float u1 = (float) (longitude + 1) / LONGITUDE_SEGMENTS;
                    double lon0 = Math.PI * 2.0D * u0;
                    double lon1 = Math.PI * 2.0D * u1;

                    // NativeImage UV origin is top-left. Flip latitude so the PNG top edge
                    // stays at the sky zenith instead of being mapped to the south pole.
                    // Secret artwork is 8:3 rather than the 2:1 ratio expected by
                    // an equirectangular sphere. Letterbox it vertically by extending
                    // the polar edge pixels instead of stretching the whole image.
                    float topV0 = panoramaLetterboxV(1.0F - v0, verticalContentHeight);
                    float topV1 = panoramaLetterboxV(1.0F - v1, verticalContentHeight);
                    addTextureVertex(builder, lat0, lon0, u0, topV0);
                    addTextureVertex(builder, lat1, lon0, u0, topV1);
                    addTextureVertex(builder, lat1, lon1, u1, topV1);
                    addTextureVertex(builder, lat0, lon1, u1, topV0);
                }
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Custom Sky Sphere", 32, mesh.vertexBuffer());
            }
        }
    }

    /**
     * Builds broad, overlapping violet aurora curtains with soft vertical falloff
     * and a sparse field of tapered field-aligned rays. Geometry is uploaded once.
     */
    private static GpuBuffer createAuroraCurtains() {
        int quadCount = AURORA_CURTAIN_COUNT * AURORA_CURTAIN_SEGMENTS
                + AURORA_RAY_COUNT * AURORA_RAY_SEGMENTS;
        int vertexCount = quadCount * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        Vector3f center = new Vector3f(0.0F, 0.0F, BASE_RADIUS * 0.972F);
        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            int[][] palette = {
                    {112, 72, 226}, {151, 82, 244}, {190, 105, 255},
                    {224, 126, 246}, {120, 94, 255}, {238, 112, 208}
            };
            for (int curtain = 0; curtain < AURORA_CURTAIN_COUNT; curtain++) {
                float phase = curtain * 1.31F + 0.45F;
                float baseY = 4.0F + curtain * 1.35F;
                float width = 122.0F - curtain * 3.0F;
                int[] color = palette[curtain];
                for (int segment = 0; segment < AURORA_CURTAIN_SEGMENTS; segment++) {
                    float t0 = (float) segment / AURORA_CURTAIN_SEGMENTS;
                    float t1 = (float) (segment + 1) / AURORA_CURTAIN_SEGMENTS;
                    float x0 = (t0 - 0.5F) * width;
                    float x1 = (t1 - 0.5F) * width;
                    float fold0 = (float) Math.sin(t0 * Math.PI * 2.35D + phase)
                            + 0.34F * (float) Math.sin(t0 * Math.PI * 6.2D + phase * 1.7F);
                    float fold1 = (float) Math.sin(t1 * Math.PI * 2.35D + phase)
                            + 0.34F * (float) Math.sin(t1 * Math.PI * 6.2D + phase * 1.7F);
                    float lower0 = baseY + fold0 * 5.6F;
                    float lower1 = baseY + fold1 * 5.6F;
                    float height0 = 29.0F + 9.0F * (float) Math.sin(t0 * Math.PI * 1.8D + phase);
                    float height1 = 29.0F + 9.0F * (float) Math.sin(t1 * Math.PI * 1.8D + phase);
                    float envelope0 = (float) Math.pow(Math.max(0.0D, Math.sin(Math.PI * t0)), 0.62D);
                    float envelope1 = (float) Math.pow(Math.max(0.0D, Math.sin(Math.PI * t1)), 0.62D);
                    int lowerAlpha0 = Math.round(94.0F * envelope0);
                    int lowerAlpha1 = Math.round(94.0F * envelope1);
                    int upperAlpha0 = Math.round(9.0F * envelope0);
                    int upperAlpha1 = Math.round(9.0F * envelope1);
                    addNebulaVertex(builder, center, right, up,
                            x0, lower0, color[0], color[1], color[2], lowerAlpha0);
                    addNebulaVertex(builder, center, right, up,
                            x0 - fold0 * 0.7F, lower0 + height0, color[0], color[1], color[2], upperAlpha0);
                    addNebulaVertex(builder, center, right, up,
                            x1 - fold1 * 0.7F, lower1 + height1, color[0], color[1], color[2], upperAlpha1);
                    addNebulaVertex(builder, center, right, up,
                            x1, lower1, color[0], color[1], color[2], lowerAlpha1);
                }
            }

            // Sparse, softly tapered rays create the characteristic folded light shafts.
            for (int ray = 0; ray < AURORA_RAY_COUNT; ray++) {
                float xBase = -59.0F + ray * (118.0F / (AURORA_RAY_COUNT - 1));
                float phase = ray * 2.399F + 0.8F;
                float rayWidth = 0.10F + (ray % 4) * 0.045F;
                int red = ray % 5 == 0 ? 220 : 164;
                int green = ray % 5 == 0 ? 142 : 112;
                int blue = 255;
                for (int segment = 0; segment < AURORA_RAY_SEGMENTS; segment++) {
                    float t0 = (float) segment / AURORA_RAY_SEGMENTS;
                    float t1 = (float) (segment + 1) / AURORA_RAY_SEGMENTS;
                    float bend0 = (float) Math.sin(phase + t0 * 2.8F) * (0.8F + t0 * 1.8F);
                    float bend1 = (float) Math.sin(phase + t1 * 2.8F) * (0.8F + t1 * 1.8F);
                    float x0 = xBase + bend0;
                    float x1 = xBase + bend1;
                    float y0 = 5.0F + t0 * 34.0F;
                    float y1 = 5.0F + t1 * 34.0F;
                    float w0 = rayWidth * (1.0F - t0 * 0.78F);
                    float w1 = rayWidth * (1.0F - t1 * 0.78F);
                    int a0 = Math.round(42.0F * (1.0F - t0 * 0.72F));
                    int a1 = Math.round(42.0F * (1.0F - t1 * 0.72F));
                    addNebulaVertex(builder, center, right, up, x0 - w0, y0, red, green, blue, a0);
                    addNebulaVertex(builder, center, right, up, x0 + w0, y0, red, green, blue, a0);
                    addNebulaVertex(builder, center, right, up, x1 + w1, y1, red, green, blue, a1);
                    addNebulaVertex(builder, center, right, up, x1 - w1, y1, red, green, blue, a1);
                }
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Aurora Curtains v2", 32, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer createCoreGlow() {
        int vertexCount = CORE_GLOW_RINGS * CORE_GLOW_SEGMENTS * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        float[] radii = {0.0F, 0.12F, 0.28F, 0.48F, 0.72F, 1.0F, 1.18F};
        int[] alpha = {42, 38, 29, 18, 8, 2, 0};
        Vector3f center = new Vector3f(0.0F, 0.0F, BASE_RADIUS * 0.978F);
        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int ring = 0; ring < CORE_GLOW_RINGS; ring++) {
                float inner = radii[ring] * 11.5F;
                float outer = radii[ring + 1] * 11.5F;
                for (int segment = 0; segment < CORE_GLOW_SEGMENTS; segment++) {
                    double a0 = Math.PI * 2.0D * segment / CORE_GLOW_SEGMENTS;
                    double a1 = Math.PI * 2.0D * (segment + 1) / CORE_GLOW_SEGMENTS;
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a0) * inner, (float) Math.sin(a0) * inner,
                            192, 145, 255, alpha[ring]);
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a0) * outer, (float) Math.sin(a0) * outer,
                            192, 145, 255, alpha[ring + 1]);
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a1) * outer, (float) Math.sin(a1) * outer,
                            192, 145, 255, alpha[ring + 1]);
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a1) * inner, (float) Math.sin(a1) * inner,
                            192, 145, 255, alpha[ring]);
                }
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Cosmic Core Glow", 32, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer createCoreHalo() {
        int vertexCount = CORE_GLOW_RINGS * CORE_GLOW_SEGMENTS * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        float[] radii = {0.0F, 0.16F, 0.34F, 0.56F, 0.78F, 1.0F, 1.22F};
        int[] alpha = {15, 17, 14, 9, 4, 1, 0};
        Vector3f center = new Vector3f(0.0F, 0.0F, BASE_RADIUS * 0.974F);
        Vector3f right = new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int ring = 0; ring < CORE_GLOW_RINGS; ring++) {
                float inner = radii[ring] * 15.0F;
                float outer = radii[ring + 1] * 15.0F;
                for (int segment = 0; segment < CORE_GLOW_SEGMENTS; segment++) {
                    double a0 = Math.PI * 2.0D * segment / CORE_GLOW_SEGMENTS;
                    double a1 = Math.PI * 2.0D * (segment + 1) / CORE_GLOW_SEGMENTS;
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a0) * inner, (float) Math.sin(a0) * inner,
                            130, 105, 235, alpha[ring]);
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a0) * outer, (float) Math.sin(a0) * outer,
                            130, 105, 235, alpha[ring + 1]);
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a1) * outer, (float) Math.sin(a1) * outer,
                            130, 105, 235, alpha[ring + 1]);
                    addNebulaVertex(builder, center, right, up,
                            (float) Math.cos(a1) * inner, (float) Math.sin(a1) * inner,
                            130, 105, 235, alpha[ring]);
                }
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Diffuse Core Halo", 32, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer createCometField() {
        int vertexCount = COMET_COUNT * 2 * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        Random random = new Random(0x434F4D4554464945L);
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int i = 0; i < COMET_COUNT; i++) {
                double y = -0.48D + random.nextDouble() * 0.96D;
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double ring = Math.sqrt(1.0D - y * y);
                Vector3f normal = new Vector3f((float) (ring * Math.cos(angle)),
                        (float) y, (float) (ring * Math.sin(angle))).normalize();
                Vector3f axis = Math.abs(normal.y) > 0.92F
                        ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
                Vector3f right = axis.cross(normal, new Vector3f()).normalize();
                Vector3f up = normal.cross(right, new Vector3f()).normalize();
                Vector3f center = new Vector3f(normal).mul(BASE_RADIUS * 0.979F);
                float angleTail = random.nextFloat() * 6.2831853F;
                float tx = (float) Math.cos(angleTail);
                float ty = (float) Math.sin(angleTail);
                float sx = -ty, sy = tx;
                float length = 2.8F + random.nextFloat() * 3.8F;
                float width = 0.045F + random.nextFloat() * 0.045F;
                // Long tapered ion tail: nearly white at the nucleus, fading to cyan.
                addNebulaVertex(builder, center, right, up,
                        -sx * width, -sy * width, 180, 225, 255, 8);
                addNebulaVertex(builder, center, right, up,
                        sx * width, sy * width, 180, 225, 255, 8);
                addNebulaVertex(builder, center, right, up,
                        -tx * length - sx * width * 0.08F,
                        -ty * length - sy * width * 0.08F, 95, 175, 255, 0);
                addNebulaVertex(builder, center, right, up,
                        -tx * length + sx * width * 0.08F,
                        -ty * length + sy * width * 0.08F, 95, 175, 255, 0);
                // Compact bright head and soft halo, kept separate from the tail.
                float head = 0.12F;
                addNebulaVertex(builder, center, right, up, -head, -head, 215, 239, 255, 90);
                addNebulaVertex(builder, center, right, up, -head, head, 215, 239, 255, 90);
                addNebulaVertex(builder, center, right, up, head, head, 255, 255, 255, 210);
                addNebulaVertex(builder, center, right, up, head, -head, 255, 255, 255, 210);
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Comet and Falling Star Field", 32, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer createCosmicDust() {
        int vertexCount = (DUST_COUNT + DUST_LANE_COUNT * DUST_LANE_SEGMENTS) * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        Random random = new Random(0x44555354434C4F55L);

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            for (int i = 0; i < DUST_COUNT; i++) {
                double y = random.nextDouble() * 2.0D - 1.0D;
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double ring = Math.sqrt(Math.max(0.0D, 1.0D - y * y));
                Vector3f normal = new Vector3f(
                        (float) (ring * Math.cos(angle)), (float) y,
                        (float) (ring * Math.sin(angle))).normalize();
                Vector3f axis = Math.abs(normal.y) > 0.94F
                        ? new Vector3f(1.0F, 0.0F, 0.0F)
                        : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f right = axis.cross(normal, new Vector3f()).normalize();
                Vector3f up = normal.cross(right, new Vector3f()).normalize();
                Vector3f center = new Vector3f(normal).mul(BASE_RADIUS * 0.990F);
                float size = 0.025F + random.nextFloat() * 0.065F;
                float half = size * 0.5F;
                int shade = 165 + random.nextInt(76);
                int alpha = 18 + random.nextInt(48);
                int red = shade - random.nextInt(12);
                int green = shade + random.nextInt(8);
                int blue = Math.min(255, shade + random.nextInt(30));
                addStarVertex(builder, center, right, up, -half, -half, red, green, blue, alpha);
                addStarVertex(builder, center, right, up, -half, half, red, green, blue, alpha);
                addStarVertex(builder, center, right, up, half, half, red, green, blue, alpha);
                addStarVertex(builder, center, right, up, half, -half, red, green, blue, alpha);
            }
            // Three broad, softly broken galactic dust lanes arc across the
            // celestial sphere. Each is a tapered ribbon with a low-opacity core.
            for (int lane = 0; lane < DUST_LANE_COUNT; lane++) {
                double anchorY = -0.48D + lane * 0.48D;
                double anchorAngle = lane * 2.0943951023931953D + 1.1D;
                double anchorRing = Math.sqrt(1.0D - anchorY * anchorY);
                Vector3f normal = new Vector3f(
                        (float) (anchorRing * Math.cos(anchorAngle)),
                        (float) anchorY,
                        (float) (anchorRing * Math.sin(anchorAngle))).normalize();
                Vector3f axis = Math.abs(normal.y) > 0.92F
                        ? new Vector3f(1.0F, 0.0F, 0.0F)
                        : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f tangent = axis.cross(normal, new Vector3f()).normalize();
                Vector3f side = normal.cross(tangent, new Vector3f()).normalize();
                float phase = lane * 1.73F;
                float arc = 0.62F + lane * 0.12F;
                for (int segment = 0; segment < DUST_LANE_SEGMENTS; segment++) {
                    float t0 = (float) segment / DUST_LANE_SEGMENTS;
                    float t1 = (float) (segment + 1) / DUST_LANE_SEGMENTS;
                    float a0 = (t0 - 0.5F) * arc;
                    float a1 = (t1 - 0.5F) * arc;
                    float bend0 = (float) Math.sin(t0 * Math.PI * 2.0F + phase) * 0.035F;
                    float bend1 = (float) Math.sin(t1 * Math.PI * 2.0F + phase) * 0.035F;
                    Vector3f p0 = new Vector3f(normal).mul((float) Math.cos(a0))
                            .fma((float) Math.sin(a0), tangent).fma(bend0, side).normalize()
                            .mul(BASE_RADIUS * 0.988F);
                    Vector3f p1 = new Vector3f(normal).mul((float) Math.cos(a1))
                            .fma((float) Math.sin(a1), tangent).fma(bend1, side).normalize()
                            .mul(BASE_RADIUS * 0.988F);
                    float envelope0 = (float) Math.pow(Math.sin(Math.PI * t0), 0.65D);
                    float envelope1 = (float) Math.pow(Math.sin(Math.PI * t1), 0.65D);
                    float width0 = (0.18F + 0.20F * (float) Math.sin(t0 * Math.PI)) * envelope0;
                    float width1 = (0.18F + 0.20F * (float) Math.sin(t1 * Math.PI)) * envelope1;
                    int alpha0 = Math.round(10.0F + 22.0F * envelope0);
                    int alpha1 = Math.round(10.0F + 22.0F * envelope1);
                    int shade = lane == 1 ? 150 : 175;
                    addStarVertex(builder, p0, side, side, 0.0F, -width0, shade - 12, shade, 220, alpha0);
                    addStarVertex(builder, p0, side, side, 0.0F, width0, shade - 12, shade, 220, alpha0);
                    addStarVertex(builder, p1, side, side, 0.0F, width1, shade - 12, shade, 220, alpha1);
                    addStarVertex(builder, p1, side, side, 0.0F, -width1, shade - 12, shade, 220, alpha1);
                }
            }

            // Face-on spiral arms are intentionally not part of the shared
            // dust layer: they looked like a generic galaxy decal in every preset.
            // The Milky Way preset now builds its edge-on galactic structure from
            // a preset-specific stellar disk and clustered central bulge.

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Cosmic Dust, Lanes and Spiral Arms", 32, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer createStarfield(String preset) {
        int vertexCount = TOTAL_STAR_COUNT * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        Random random = new Random(0x4E4542554C41L);

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (int i = 0; i < STAR_COUNT; i++) {
                // The Milky Way is seen from inside its own disk: most visible
                // stars therefore concentrate into a narrow galactic belt, while
                // a smaller spherical population preserves depth outside the band.
                double y = "milky_way".equals(preset) && random.nextFloat() < 0.82F
                        ? Math.max(-0.24D, Math.min(0.24D, random.nextGaussian() * 0.072D))
                        : random.nextDouble() * 2.0D - 1.0D;
                double azimuth = random.nextDouble() * Math.PI * 2.0D;
                double ring = Math.sqrt(Math.max(0.0D, 1.0D - y * y));
                Vector3f normal = new Vector3f(
                        (float) (ring * Math.cos(azimuth)),
                        (float) y,
                        (float) (ring * Math.sin(azimuth))
                ).normalize();

                Vector3f referenceUp = Math.abs(normal.y) > 0.92F
                        ? new Vector3f(1.0F, 0.0F, 0.0F)
                        : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f right = referenceUp.cross(normal, new Vector3f()).normalize();
                Vector3f up = normal.cross(right, new Vector3f()).normalize();
                Vector3f center = new Vector3f(normal).mul(BASE_RADIUS * 0.992F);

                float size = 0.10F + random.nextFloat() * 0.23F;
                if (random.nextFloat() > 0.94F) size *= 1.8F;
                int tint = random.nextInt(3);
                int red = "milky_way".equals(preset)
                        ? (tint == 0 ? 255 : (tint == 1 ? 218 : 238))
                        : (tint == 0 ? 210 : (tint == 1 ? 165 : 225));
                int green = "milky_way".equals(preset)
                        ? (tint == 0 ? 244 : (tint == 1 ? 226 : 238))
                        : (tint == 2 ? 205 : (tint == 1 ? 175 : 215));
                int blue = "milky_way".equals(preset)
                        ? (tint == 1 ? 218 : 202)
                        : (tint == 1 ? 255 : (tint == 2 ? 255 : 245));
                int alpha = 125 + random.nextInt(111);

                Vector3f r = new Vector3f(right).mul(size);
                Vector3f u = new Vector3f(up).mul(size);
                addStarVertex(builder, center, r, u, -1.0F, -1.0F, red, green, blue, alpha);
                addStarVertex(builder, center, r, u, -1.0F,  1.0F, red, green, blue, alpha);
                addStarVertex(builder, center, r, u,  1.0F,  1.0F, red, green, blue, alpha);
                addStarVertex(builder, center, r, u,  1.0F, -1.0F, red, green, blue, alpha);
            }

            // Compact stellar clusters use a spherical Gaussian-like spread
            // around five deterministic anchor directions, complementing the
            // uniform background without forming obvious latitude bands.
            for (int cluster = 0; cluster < STAR_CLUSTER_COUNT; cluster++) {
                double anchorY = "milky_way".equals(preset)
                        ? random.nextGaussian() * 0.045D : -0.72D + cluster * 0.36D;
                double anchorAngle = cluster * 2.399963229728653D + 0.4D;
                double anchorRing = Math.sqrt(1.0D - anchorY * anchorY);
                Vector3f anchor = new Vector3f(
                        (float) (anchorRing * Math.cos(anchorAngle)),
                        (float) anchorY,
                        (float) (anchorRing * Math.sin(anchorAngle))).normalize();
                Vector3f axis = Math.abs(anchor.y) > 0.92F
                        ? new Vector3f(1.0F, 0.0F, 0.0F)
                        : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f clusterRight = axis.cross(anchor, new Vector3f()).normalize();
                Vector3f clusterUp = anchor.cross(clusterRight, new Vector3f()).normalize();
                for (int star = 0; star < STARS_PER_CLUSTER; star++) {
                    float spread = "milky_way".equals(preset)
                            ? 0.025F + random.nextFloat() * 0.075F
                            : 0.055F + random.nextFloat() * 0.16F;
                    float dx = (float) random.nextGaussian() * spread;
                    float dy = (float) random.nextGaussian() * spread * 0.72F;
                    Vector3f normal = new Vector3f(anchor)
                            .fma(dx, clusterRight).fma(dy, clusterUp).normalize();
                    Vector3f localAxis = Math.abs(normal.y) > 0.92F
                            ? new Vector3f(1.0F, 0.0F, 0.0F)
                            : new Vector3f(0.0F, 1.0F, 0.0F);
                    Vector3f right = localAxis.cross(normal, new Vector3f()).normalize();
                    Vector3f up = normal.cross(right, new Vector3f()).normalize();
                    Vector3f center = new Vector3f(normal).mul(BASE_RADIUS * 0.991F);
                    float size = 0.075F + random.nextFloat() * 0.19F;
                    int warmth = random.nextInt(3);
                    int red = warmth == 0 ? 255 : (warmth == 1 ? 190 : 220);
                    int green = warmth == 0 ? 228 : 205;
                    int blue = warmth == 2 ? 255 : 238;
                    int alpha = 145 + random.nextInt(100);
                    Vector3f r = new Vector3f(right).mul(size);
                    Vector3f u = new Vector3f(up).mul(size);
                    addStarVertex(builder, center, r, u, -1.0F, -1.0F, red, green, blue, alpha);
                    addStarVertex(builder, center, r, u, -1.0F, 1.0F, red, green, blue, alpha);
                    addStarVertex(builder, center, r, u, 1.0F, 1.0F, red, green, blue, alpha);
                    addStarVertex(builder, center, r, u, 1.0F, -1.0F, red, green, blue, alpha);
                }
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Custom Sky Starfield", 32, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer createNebulaClouds(String preset) {
        int vertexCount = NEBULA_COUNT * 3 * NEBULA_RINGS * NEBULA_SEGMENTS * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        Random random = new Random(0x4E4542554C414CL);
        float[] radii = {0.0F, 0.16F, 0.36F, 0.60F, 0.82F, 1.0F};
        int[] alpha = "anime_cumulus".equals(preset)
                ? new int[]{158, 194, 164, 92, 28, 0}
                : new int[]{34, 42, 36, 23, 8, 0};

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (int cloud = 0; cloud < NEBULA_COUNT; cloud++) {
                double azimuth = random.nextDouble() * Math.PI * 2.0D;
                double y;
                if ("milky_way".equals(preset)) {
                    // Edge-on galaxy: a narrow galactic plane with a thicker central bulge.
                    double latitude = random.nextGaussian() * 0.105D;
                    double centreWeight = Math.pow(Math.max(0.0D, Math.cos(azimuth)), 5.0D);
                    y = Math.max(-0.34D, Math.min(0.34D,
                            latitude * (1.0D - centreWeight * 0.38D)));
                } else if ("blue_nebula".equals(preset)) {
                    y = Math.max(-0.82D, Math.min(0.82D,
                            0.24D + random.nextGaussian() * 0.34D));
                } else if ("anime_cumulus".equals(preset)) {
                    // Keep the painted cumulus belt near the horizon, with a few
                    // higher towers so the sky feels expansive rather than crowded.
                    y = Math.max(-0.12D, Math.min(0.58D,
                            0.16D + random.nextGaussian() * 0.19D));
                } else {
                    y = Math.max(-0.88D, Math.min(0.88D,
                            -0.18D + random.nextGaussian() * 0.38D));
                }
                double ring = Math.sqrt(Math.max(0.0D, 1.0D - y * y));
                Vector3f normal = new Vector3f(
                        (float) (ring * Math.cos(azimuth)),
                        (float) y,
                        (float) (ring * Math.sin(azimuth))
                ).normalize();
                Vector3f referenceUp = Math.abs(normal.y) > 0.92F
                        ? new Vector3f(1.0F, 0.0F, 0.0F)
                        : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f right = referenceUp.cross(normal, new Vector3f()).normalize();
                Vector3f up = normal.cross(right, new Vector3f()).normalize();
                Vector3f center = new Vector3f(normal).mul(BASE_RADIUS * 0.985F);
                float cloudRadius = 5.5F + random.nextFloat() * 9.5F;
                if ("milky_way".equals(preset)) {
                    float centreWeight = (float) Math.pow(Math.max(0.0D, Math.cos(azimuth)), 4.0D);
                    cloudRadius *= 1.05F + centreWeight * 1.35F;
                } else if ("blue_nebula".equals(preset)) {
                    cloudRadius *= 1.35F + random.nextFloat() * 0.55F;
                } else if ("anime_cumulus".equals(preset)) {
                    cloudRadius *= 1.22F + random.nextFloat() * 0.72F;
                } else {
                    cloudRadius *= 0.92F + random.nextFloat() * 0.28F;
                }
                float phaseA = random.nextFloat() * (float) (Math.PI * 2.0D);
                float phaseB = random.nextFloat() * (float) (Math.PI * 2.0D);
                float orientation = random.nextFloat() * (float) (Math.PI * 2.0D);
                float aspectX;
                float aspectY;
                if ("milky_way".equals(preset)) {
                    aspectX = 1.65F + random.nextFloat() * 0.85F;
                    aspectY = 0.24F + random.nextFloat() * 0.22F;
                } else if ("blue_nebula".equals(preset)) {
                    aspectX = 1.05F + random.nextFloat() * 0.90F;
                    aspectY = 0.72F + random.nextFloat() * 0.62F;
                } else if ("anime_cumulus".equals(preset)) {
                    // Narrow footprint + taller lobes gives a restrained cumulus
                    // silhouette, not giant fantasy storm towers.
                    aspectX = 0.82F + random.nextFloat() * 0.62F;
                    aspectY = 1.12F + random.nextFloat() * 0.62F;
                } else {
                    aspectX = 1.25F + random.nextFloat() * 0.85F;
                    aspectY = 0.42F + random.nextFloat() * 0.38F;
                }

                int red;
                int green;
                int blue;
                switch (preset) {
                    case "milky_way" -> {
                        red = 178 + random.nextInt(55);
                        green = 184 + random.nextInt(54);
                        blue = 190 + random.nextInt(55);
                    }
                    case "blue_nebula" -> {
                        red = 75 + random.nextInt(65);
                        green = 105 + random.nextInt(75);
                        blue = 220 + random.nextInt(35);
                    }
                    case "anime_cumulus" -> {
                        red = 206 + random.nextInt(32);
                        green = 222 + random.nextInt(28);
                        blue = 242 + random.nextInt(14);
                    }
                    default -> {
                        red = 165 + random.nextInt(75);
                        green = 90 + random.nextInt(65);
                        blue = 175 + random.nextInt(70);
                    }
                }

                float lobeOffsetX = (random.nextFloat() - 0.5F) * cloudRadius * 0.60F;
                float lobeOffsetY = (random.nextFloat() - 0.5F) * cloudRadius * 0.60F;
                Vector3f cloudCenter = new Vector3f(center)
                        .fma(lobeOffsetX, right).fma(lobeOffsetY, up);

                for (int layer = 0; layer < 3; layer++) {
                    // Three differently scaled shells create overlapping cloud masses:
                    // a dense core, a broken inner lobe, and a broad translucent outer veil.
                    float layerScale = layer == 0 ? 1.0F : (layer == 1 ? 0.64F : 1.28F);
                    float offsetX = layer == 0 ? 0.0F
                            : (layer == 1 ? -lobeOffsetX * 0.72F : lobeOffsetX * 0.38F);
                    float offsetY = layer == 0 ? 0.0F
                            : (layer == 1 ? -lobeOffsetY * 0.72F : lobeOffsetY * 0.42F);
                    Vector3f layerCenter = new Vector3f(cloudCenter)
                            .fma(offsetX, right).fma(offsetY, up);
                    // Separate shell planes along the cloud normal to create
                    // real parallax depth instead of perfectly coplanar discs.
                    if (layer == 1) layerCenter.fma(0.42F, normal);
                    if (layer == 2) layerCenter.fma(-0.82F, normal);
                    float layerRadius = cloudRadius * layerScale;
                    float layerAspectX = aspectX * (layer == 0 ? 1.0F : (layer == 1 ? 0.82F : 1.52F));
                    float layerAspectY = aspectY * (layer == 0 ? 1.0F : (layer == 1 ? 1.18F : 0.72F));
                    float layerAlphaScale = layer == 0 ? 1.0F : (layer == 1 ? 0.54F : 0.24F);
                    if ("anime_cumulus".equals(preset)) {
                        layerAspectX *= layer == 2 ? 1.34F : 1.0F;
                        layerAspectY *= layer == 2 ? 0.82F : (layer == 1 ? 1.10F : 1.0F);
                        layerAlphaScale *= layer == 0 ? 1.0F : (layer == 1 ? 0.70F : 0.32F);
                    }
                    // Give each shell its own color temperature instead of tinting
                    // the entire cloud uniformly. Outer veils lean cooler; inner
                    // lobes carry a restrained magenta highlight.
                    int hueShift = layer == 1 ? 17 : (layer == 2 ? -20 : 0);
                    int layerRed = Math.max(0, Math.min(255, red + hueShift));
                    int layerGreen = Math.max(0, Math.min(255,
                            green + (layer == 1 ? -5 : (layer == 2 ? 12 : 0))));
                    int layerBlue = Math.max(0, Math.min(255,
                            blue + (layer == 1 ? 8 : (layer == 2 ? 22 : 0))));
                    if ("anime_cumulus".equals(preset)) {
                        // Bright sunlit crowns and cool blue-violet undersides.
                        layerRed = Math.max(0, Math.min(255, red + (layer == 0 ? 12 : -8)));
                        layerGreen = Math.max(0, Math.min(255, green + (layer == 0 ? 12 : -12)));
                        layerBlue = Math.max(0, Math.min(255, blue + (layer == 0 ? 8 : 8)));
                    }
                    float rotationCos = (float) Math.cos(orientation + layer * 0.42F);
                    float rotationSin = (float) Math.sin(orientation + layer * 0.42F);

                    for (int radial = 0; radial < NEBULA_RINGS; radial++) {
                        float innerRadius = radii[radial] * layerRadius;
                        float outerRadius = radii[radial + 1] * layerRadius;
                        int innerAlpha = Math.round(alpha[radial] * layerAlphaScale);
                        int outerAlpha = Math.round(alpha[radial + 1] * layerAlphaScale);
                        // Ionized edge tint: the inner gas keeps a warmer core,
                        // while the brighter middle shell shifts toward violet/cyan.
                        int edgeShift = radial == 0 ? 8 : (radial >= 3 ? 24 : 0);
                        int radialRed = Math.max(0, Math.min(255, layerRed - edgeShift));
                        int radialGreen = Math.max(0, Math.min(255, layerGreen + (radial >= 1 && radial <= 3 ? 9 : 0)));
                        int radialBlue = Math.max(0, Math.min(255, layerBlue + edgeShift));

                        for (int segment = 0; segment < NEBULA_SEGMENTS; segment++) {
                            double angle0 = Math.PI * 2.0D * segment / NEBULA_SEGMENTS;
                            double angle1 = Math.PI * 2.0D * (segment + 1) / NEBULA_SEGMENTS;
                            float organic = "anime_cumulus".equals(preset) ? 1.0F : 0.0F;
                            float warp0 = 1.0F + (0.17F + organic * 0.13F) * (float) Math.sin(angle0 * 3.0D + phaseA)
                                    + (0.085F + organic * 0.075F) * (float) Math.sin(angle0 * 7.0D + phaseB)
                                    + 0.045F * (float) Math.sin(angle0 * 11.0D + phaseA * 0.63D + layer);
                            float warp1 = 1.0F + (0.17F + organic * 0.075F) * (float) Math.sin(angle1 * 3.0D + phaseA)
                                    + (0.085F + organic * 0.035F) * (float) Math.sin(angle1 * 7.0D + phaseB)
                                    + 0.045F * (float) Math.sin(angle1 * 11.0D + phaseA * 0.63D + layer);

                            float[] p0 = nebulaPoint(angle0, innerRadius * warp0,
                                    layerAspectX, layerAspectY, rotationCos, rotationSin);
                            float[] p1 = nebulaPoint(angle0, outerRadius * warp0,
                                    layerAspectX, layerAspectY, rotationCos, rotationSin);
                            float[] p2 = nebulaPoint(angle1, outerRadius * warp1,
                                    layerAspectX, layerAspectY, rotationCos, rotationSin);
                            float[] p3 = nebulaPoint(angle1, innerRadius * warp1,
                                    layerAspectX, layerAspectY, rotationCos, rotationSin);

                            if ("anime_cumulus".equals(preset)) {
                                // Film-like painted lighting: one consistent upper-left sun,
                                // pearly white crowns, and cool periwinkle undersides.
                                addAnimeCumulusVertex(builder, layerCenter, right, up,
                                        p0, radialRed, radialGreen, radialBlue, innerAlpha,
                                        layerRadius, layerAspectX, layerAspectY);
                                addAnimeCumulusVertex(builder, layerCenter, right, up,
                                        p1, radialRed, radialGreen, radialBlue, outerAlpha,
                                        layerRadius, layerAspectX, layerAspectY);
                                addAnimeCumulusVertex(builder, layerCenter, right, up,
                                        p2, radialRed, radialGreen, radialBlue, outerAlpha,
                                        layerRadius, layerAspectX, layerAspectY);
                                addAnimeCumulusVertex(builder, layerCenter, right, up,
                                        p3, radialRed, radialGreen, radialBlue, innerAlpha,
                                        layerRadius, layerAspectX, layerAspectY);
                            } else {
                                addNebulaVertex(builder, layerCenter, right, up, p0[0], p0[1], radialRed, radialGreen, radialBlue, innerAlpha);
                                addNebulaVertex(builder, layerCenter, right, up, p1[0], p1[1], radialRed, radialGreen, radialBlue, outerAlpha);
                                addNebulaVertex(builder, layerCenter, right, up, p2[0], p2[1], radialRed, radialGreen, radialBlue, outerAlpha);
                                addNebulaVertex(builder, layerCenter, right, up, p3[0], p3[1], radialRed, radialGreen, radialBlue, innerAlpha);
                            }
                        }
                    }
                }
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Procedural Cosmic Clouds", 32, mesh.vertexBuffer());
            }
        }
    }

    private static void addAnimeCumulusVertex(
            BufferBuilder builder, Vector3f center, Vector3f right, Vector3f up,
            float[] point, int red, int green, int blue, int alpha,
            float radius, float aspectX, float aspectY) {
        float nx = point[0] / Math.max(0.001F, radius * aspectX);
        float ny = point[1] / Math.max(0.001F, radius * aspectY);

        // A fixed upper-left light direction keeps the shading coherent across
        // every lobe; vertical position controls the broad sunlit/shadow split.
        float directional = Math.max(0.0F, Math.min(1.0F,
                0.68F + ny * 0.27F - nx * 0.10F));
        float underside = Math.max(0.0F, Math.min(1.0F, (0.18F - ny) * 0.72F));
        float crown = Math.max(0.0F, Math.min(1.0F, (ny - 0.12F) * 0.62F));

        int shadedRed = Math.max(0, Math.min(255,
                Math.round(red * directional + crown * 12.0F - underside * 18.0F)));
        int shadedGreen = Math.max(0, Math.min(255,
                Math.round(green * directional + crown * 13.0F - underside * 10.0F)));
        int shadedBlue = Math.max(0, Math.min(255,
                Math.round(blue * directional + crown * 10.0F + underside * 20.0F)));

        addNebulaVertex(builder, center, right, up, point[0], point[1],
                shadedRed, shadedGreen, shadedBlue, alpha);
    }

    private static GpuBuffer createNebulaFilaments(String preset) {
        int vertexCount = NEBULA_COUNT * (NEBULA_FILAMENTS * FILAMENT_SEGMENTS
                + NEBULA_WISPS * WISP_SEGMENTS) * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        Random random = new Random(0x46494C414D454E54L);

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (int cloud = 0; cloud < NEBULA_COUNT; cloud++) {
                double azimuth = random.nextDouble() * Math.PI * 2.0D;
                double y = "milky_way".equals(preset)
                        ? Math.max(-0.34D, Math.min(0.34D, random.nextGaussian() * 0.105D))
                        : Math.max(-0.88D, Math.min(0.88D,
                                ("blue_nebula".equals(preset) ? 0.24D : -0.18D)
                                        + random.nextGaussian() * ("blue_nebula".equals(preset) ? 0.34D : 0.38D)));
                double ring = Math.sqrt(Math.max(0.0D, 1.0D - y * y));
                Vector3f normal = new Vector3f(
                        (float) (ring * Math.cos(azimuth)),
                        (float) y,
                        (float) (ring * Math.sin(azimuth))).normalize();
                Vector3f referenceUp = Math.abs(normal.y) > 0.92F
                        ? new Vector3f(1.0F, 0.0F, 0.0F)
                        : new Vector3f(0.0F, 1.0F, 0.0F);
                Vector3f right = referenceUp.cross(normal, new Vector3f()).normalize();
                Vector3f up = normal.cross(right, new Vector3f()).normalize();
                Vector3f center = new Vector3f(normal).mul(BASE_RADIUS * 0.982F);
                float extent = 5.0F + random.nextFloat() * 8.0F;
                if ("milky_way".equals(preset)) extent *= 1.45F;
                else if ("blue_nebula".equals(preset)) extent *= 1.25F;
                float phase = random.nextFloat() * (float) (Math.PI * 2.0D);
                float twist = random.nextFloat() * (float) (Math.PI * 2.0D);

                int red;
                int green;
                int blue;
                switch (preset) {
                    case "milky_way" -> { red = 175; green = 205; blue = 255; }
                    case "blue_nebula" -> { red = 115; green = 175; blue = 255; }
                    default -> { red = 255; green = 165; blue = 225; }
                }

                for (int filament = 0; filament < NEBULA_FILAMENTS; filament++) {
                    float angle = twist + filament * 2.0943951F;
                    float axisX = (float) Math.cos(angle);
                    float axisY = (float) Math.sin(angle);
                    float crossX = -axisY;
                    float crossY = axisX;
                    float bend = 0.18F + random.nextFloat() * 0.24F;
                    float wave = 0.22F + random.nextFloat() * 0.20F;

                    for (int segment = 0; segment < FILAMENT_SEGMENTS; segment++) {
                        float t0 = (float) segment / FILAMENT_SEGMENTS;
                        float t1 = (float) (segment + 1) / FILAMENT_SEGMENTS;
                        float[] p0 = filamentPoint(t0, extent, axisX, axisY, crossX, crossY, bend, wave, phase);
                        float[] p1 = filamentPoint(t1, extent, axisX, axisY, crossX, crossY, bend, wave, phase);
                        float width0 = (0.075F + 0.15F * (float) Math.sin(Math.PI * t0))
                                * (0.72F + 0.28F * (float) Math.sin(phase + t0 * 11.0F));
                        float width1 = (0.075F + 0.15F * (float) Math.sin(Math.PI * t1))
                                * (0.72F + 0.28F * (float) Math.sin(phase + t1 * 11.0F));
                        float shimmer0 = 0.88F + 0.12F * (float) Math.sin(phase + t0 * 17.0F);
                        float shimmer1 = 0.88F + 0.12F * (float) Math.sin(phase + t1 * 17.0F);
                        int alpha0 = Math.round((12.0F + 76.0F * (float) Math.pow(Math.sin(Math.PI * t0), 1.25D)) * shimmer0);
                        int alpha1 = Math.round((12.0F + 76.0F * (float) Math.pow(Math.sin(Math.PI * t1), 1.25D)) * shimmer1);
                        int edgeRed = Math.max(0, red - 10);
                        int edgeGreen = Math.min(255, green + 5);
                        int edgeBlue = Math.min(255, blue + 12);

                        addNebulaVertex(builder, center, right, up, p0[0] - crossX * width0,
                                p0[1] - crossY * width0, edgeRed, edgeGreen, edgeBlue, alpha0);
                        addNebulaVertex(builder, center, right, up, p0[0] + crossX * width0,
                                p0[1] + crossY * width0, edgeRed, edgeGreen, edgeBlue, alpha0);
                        addNebulaVertex(builder, center, right, up, p1[0] + crossX * width1,
                                p1[1] + crossY * width1, edgeRed, edgeGreen, edgeBlue, alpha1);
                        addNebulaVertex(builder, center, right, up, p1[0] - crossX * width1,
                                p1[1] - crossY * width1, edgeRed, edgeGreen, edgeBlue, alpha1);
                    }
                }

                // Narrow secondary wisps branch away from the main ribbons.
                // Their offset, curvature and alpha vary per cloud for a gaseous,
                // thread-like silhouette rather than evenly spaced spokes.
                for (int wisp = 0; wisp < NEBULA_WISPS; wisp++) {
                    float angle = twist + random.nextFloat() * 2.0F * (float) Math.PI;
                    float axisX = (float) Math.cos(angle);
                    float axisY = (float) Math.sin(angle);
                    float crossX = -axisY;
                    float crossY = axisX;
                    float wispExtent = extent * (0.34F + random.nextFloat() * 0.34F);
                    float offsetX = (random.nextFloat() - 0.5F) * extent * 0.72F;
                    float offsetY = (random.nextFloat() - 0.5F) * extent * 0.72F;
                    float bend = 0.28F + random.nextFloat() * 0.42F;
                    float wave = 0.30F + random.nextFloat() * 0.36F;
                    float wispPhase = phase + random.nextFloat() * 6.2831853F;

                    for (int segment = 0; segment < WISP_SEGMENTS; segment++) {
                        float t0 = (float) segment / WISP_SEGMENTS;
                        float t1 = (float) (segment + 1) / WISP_SEGMENTS;
                        float[] p0 = filamentPoint(t0, wispExtent, axisX, axisY,
                                crossX, crossY, bend, wave, wispPhase);
                        float[] p1 = filamentPoint(t1, wispExtent, axisX, axisY,
                                crossX, crossY, bend, wave, wispPhase);
                        float width0 = 0.018F + 0.035F * (float) Math.sin(Math.PI * t0);
                        float width1 = 0.018F + 0.035F * (float) Math.sin(Math.PI * t1);
                        int alpha0 = Math.round(3.0F + 23.0F
                                * (float) Math.pow(Math.sin(Math.PI * t0), 1.25D));
                        int alpha1 = Math.round(3.0F + 23.0F
                                * (float) Math.pow(Math.sin(Math.PI * t1), 1.25D));
                        Vector3f wispCenter = new Vector3f(center)
                                .fma(offsetX, right).fma(offsetY, up);
                        addNebulaVertex(builder, wispCenter, right, up,
                                p0[0] - crossX * width0, p0[1] - crossY * width0,
                                red, green, blue, alpha0);
                        addNebulaVertex(builder, wispCenter, right, up,
                                p0[0] + crossX * width0, p0[1] + crossY * width0,
                                red, green, blue, alpha0);
                        addNebulaVertex(builder, wispCenter, right, up,
                                p1[0] + crossX * width1, p1[1] + crossY * width1,
                                red, green, blue, alpha1);
                        addNebulaVertex(builder, wispCenter, right, up,
                                p1[0] - crossX * width1, p1[1] - crossY * width1,
                                red, green, blue, alpha1);
                    }
                }
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Luminous Filaments", 32, mesh.vertexBuffer());
            }
        }
    }

    private static float[] filamentPoint(float t, float extent,
                                         float axisX, float axisY,
                                         float crossX, float crossY,
                                         float bend, float wave, float phase) {
        float along = (t - 0.5F) * extent * 2.0F;
        float curve = (float) Math.sin(t * Math.PI * 2.0F + phase) * extent * bend;
        float ripple = (float) Math.sin(t * Math.PI * 5.0F + phase * 0.7F) * extent * wave * 0.16F;
        return new float[] {
                axisX * along + crossX * (curve + ripple),
                axisY * along + crossY * (curve + ripple)
        };
    }

    private static float[] nebulaPoint(double angle, float radius,
                                       float aspectX, float aspectY,
                                       float rotationCos, float rotationSin) {
        float x = (float) Math.cos(angle) * radius * aspectX;
        float y = (float) Math.sin(angle) * radius * aspectY;
        return new float[]{
                x * rotationCos - y * rotationSin,
                x * rotationSin + y * rotationCos
        };
    }

    private static void addNebulaVertex(BufferBuilder builder, Vector3f center,
                                        Vector3f right, Vector3f up, float x, float y,
                                        int red, int green, int blue, int alpha) {
        float px = center.x + right.x * x + up.x * y;
        float py = center.y + right.y * x + up.y * y;
        float pz = center.z + right.z * x + up.z * y;
        builder.addVertex(px, py, pz).setColor(red, green, blue, alpha);
    }

    private static void addStarVertex(BufferBuilder builder, Vector3f center,
                                      Vector3f right, Vector3f up, float rightScale, float upScale,
                                      int red, int green, int blue, int alpha) {
        float x = center.x + right.x * rightScale + up.x * upScale;
        float y = center.y + right.y * rightScale + up.y * upScale;
        float z = center.z + right.z * rightScale + up.z * upScale;
        builder.addVertex(x, y, z).setColor(red, green, blue, alpha);
    }

    private static float panoramaLetterboxV(float v, float contentHeight) {
        if (contentHeight >= 0.999F) return v;
        float padding = (1.0F - contentHeight) * 0.5F;
        return Math.max(0.0F, Math.min(1.0F, (v - padding) / contentHeight));
    }

    private static void addTextureVertex(BufferBuilder builder, double latitude, double longitude,
                                         float u, float v) {
        float cosLatitude = (float) Math.cos(latitude);
        float x = -cosLatitude * (float) Math.sin(longitude);
        float y = (float) Math.sin(latitude);
        float z = cosLatitude * (float) Math.cos(longitude);
        builder.addVertex(x * BASE_RADIUS, y * BASE_RADIUS, z * BASE_RADIUS).setUv(u, v);
    }

    /** Releases static GPU buffers during client shutdown. */
    public static void close() {
        if (sphereBuffer != null) {
            sphereBuffer.close();
            sphereBuffer = null;
        }
        if (secretSphereBuffer != null) {
            secretSphereBuffer.close();
            secretSphereBuffer = null;
        }
        if (animeSkyGradientBuffer != null) {
            animeSkyGradientBuffer.close();
            animeSkyGradientBuffer = null;
        }
        if (customSkyGradientBuffer != null) {
            customSkyGradientBuffer.close();
            customSkyGradientBuffer = null;
        }
        if (starBuffer != null) {
            starBuffer.close();
            starBuffer = null;
        }
        if (coreGlowBuffer != null) {
            coreGlowBuffer.close();
            coreGlowBuffer = null;
        }
        if (auroraBuffer != null) {
            auroraBuffer.close();
            auroraBuffer = null;
        }
        if (cometBuffer != null) {
            cometBuffer.close();
            cometBuffer = null;
        }
        if (coreHaloBuffer != null) {
            coreHaloBuffer.close();
            coreHaloBuffer = null;
        }
        if (dustBuffer != null) {
            dustBuffer.close();
            dustBuffer = null;
        }
        if (nebulaBuffer != null) {
            nebulaBuffer.close();
            nebulaBuffer = null;
        }
        if (filamentBuffer != null) {
            filamentBuffer.close();
            filamentBuffer = null;
        }
        nebulaPreset = null;
        warnedRenderFailure = false;
    }
}
