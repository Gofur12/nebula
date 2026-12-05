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
    private static final int STAR_COUNT = 560;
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
    private static GpuBuffer starBuffer;
    private static boolean warnedRenderFailure;

    private CustomSkyRenderer() {}

    /** Draws the custom sky. False means the caller should retain vanilla's sky disc. */
    public static boolean render(Minecraft minecraft) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSkyEnabled) return false;

        DynamicTexture texture = CustomSkyTextureCache.getOrLoad(minecraft);
        if (texture == null) return false;

        try {
            if (sphereBuffer == null) sphereBuffer = createSphere();
            if (starBuffer == null) starBuffer = createStarfield();

            float brightness = config.customSkyBrightness / 100.0F;
            float opacity = config.customSkyOpacity / 100.0F;
            float rotationDegrees = config.customSkyRotation
                    + (System.currentTimeMillis() % 3_600_000L)
                    * config.customSkySpeed * 0.00004F;
            float radius = BASE_RADIUS * config.customSkyScale / 100.0F;

            // Presets tint the panorama itself instead of only changing a UI label.
            // Values are deliberately restrained so user artwork remains recognizable.
            float tintRed;
            float tintGreen;
            float tintBlue;
            switch (config.customSkyPreset == null ? "cosmic_sunset" : config.customSkyPreset.toLowerCase(java.util.Locale.ROOT)) {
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
            float starPulse = 0.94F + 0.06F * (float) Math.sin(System.nanoTime() * 0.0000000017D);

            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            modelView.pushMatrix();
            try {
                modelView.rotateY((float) Math.toRadians(rotationDegrees));
                modelView.scale(radius / BASE_RADIUS, radius / BASE_RADIUS, radius / BASE_RADIUS);

                GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed, brightness * tintGreen, brightness * tintBlue, opacity),
                        new Vector3f(),
                        new Matrix4f()
                );

                GpuTextureView color = minecraft.getMainRenderTarget().getColorTextureView();
                GpuTextureView depth = minecraft.getMainRenderTarget().getDepthTextureView();

                // Base panorama: a denser sphere reduces visible faceting at high resolutions.
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Custom Sky Panorama", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(TEXTURE_PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", transforms);
                    pass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
                    pass.setVertexBuffer(0, sphereBuffer);
                    var quadIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
                    int indexCount = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
                }

                // Procedural stars are independent of the supplied PNG, so even a
                // simple panorama gains depth and a consistent Nebula identity.
                GpuBufferSlice starTransforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness * tintRed * 1.18F * starPulse,
                                brightness * tintGreen * 1.12F * starPulse,
                                brightness * tintBlue * 1.30F * starPulse,
                                Math.min(1.0F, opacity * 1.15F)),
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
                    int indexCount = STAR_COUNT * 6;
                    pass.setIndexBuffer(quadIndices.getBuffer(indexCount), quadIndices.type());
                    pass.drawIndexed(0, 0, indexCount, 1);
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

    private static GpuBuffer createSphere() {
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

                    addTextureVertex(builder, lat0, lon0, u0, v0);
                    addTextureVertex(builder, lat1, lon0, u0, v1);
                    addTextureVertex(builder, lat1, lon1, u1, v1);
                    addTextureVertex(builder, lat0, lon1, u1, v0);
                }
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Custom Sky Sphere", 32, mesh.vertexBuffer());
            }
        }
    }

    private static GpuBuffer createStarfield() {
        int vertexCount = STAR_COUNT * 4;
        int byteSize = vertexCount * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        Random random = new Random(0x4E4542554C41L);

        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(byteSize)) {
            BufferBuilder builder = new BufferBuilder(
                    bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

            for (int i = 0; i < STAR_COUNT; i++) {
                // Uniform spherical distribution avoids the equatorial clustering
                // produced by choosing latitude and longitude independently.
                double y = random.nextDouble() * 2.0D - 1.0D;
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
                int red = tint == 0 ? 210 : (tint == 1 ? 165 : 225);
                int green = tint == 2 ? 205 : (tint == 1 ? 175 : 215);
                int blue = tint == 1 ? 255 : (tint == 2 ? 255 : 245);
                int alpha = 125 + random.nextInt(111);

                Vector3f r = new Vector3f(right).mul(size);
                Vector3f u = new Vector3f(up).mul(size);
                addStarVertex(builder, center, r, u, -1.0F, -1.0F, red, green, blue, alpha);
                addStarVertex(builder, center, r, u, -1.0F,  1.0F, red, green, blue, alpha);
                addStarVertex(builder, center, r, u,  1.0F,  1.0F, red, green, blue, alpha);
                addStarVertex(builder, center, r, u,  1.0F, -1.0F, red, green, blue, alpha);
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Custom Sky Starfield", 32, mesh.vertexBuffer());
            }
        }
    }

    private static void addStarVertex(BufferBuilder builder, Vector3f center,
                                      Vector3f right, Vector3f up, float rightScale, float upScale,
                                      int red, int green, int blue, int alpha) {
        float x = center.x + right.x * rightScale + up.x * upScale;
        float y = center.y + right.y * rightScale + up.y * upScale;
        float z = center.z + right.z * rightScale + up.z * upScale;
        builder.addVertex(x, y, z).setColor(red, green, blue, alpha);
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
        if (starBuffer != null) {
            starBuffer.close();
            starBuffer = null;
        }
        warnedRenderFailure = false;
    }
}
