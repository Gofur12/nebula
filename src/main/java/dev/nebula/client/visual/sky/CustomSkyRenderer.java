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
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * Textured, camera-centred equirectangular sky sphere rendered in Minecraft's sky pass.
 * All GPU work is performed on the render thread.
 */
public final class CustomSkyRenderer {
    private static final int LONGITUDE_SEGMENTS = 64;
    private static final int LATITUDE_SEGMENTS = 32;
    private static final float BASE_RADIUS = 100.0F;

    private static final RenderPipeline PIPELINE = RenderPipeline.builder()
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
            .build();

    private static GpuBuffer sphereBuffer;
    private static boolean warnedRenderFailure;

    private CustomSkyRenderer() {}

    /**
     * Draws the custom sky. False means the caller should retain vanilla's sky disc.
     */
    public static boolean render(Minecraft minecraft) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSkyEnabled) {
            return false;
        }

        DynamicTexture texture = CustomSkyTextureCache.getOrLoad(minecraft);
        if (texture == null) {
            return false;
        }

        try {
            if (sphereBuffer == null) {
                sphereBuffer = createSphere();
            }

            float brightness = config.customSkyBrightness / 100.0F;
            float opacity = config.customSkyOpacity / 100.0F;
            float rotationDegrees = config.customSkyRotation
                    + (System.currentTimeMillis() % 3_600_000L)
                    * config.customSkySpeed * 0.00004F;
            float radius = BASE_RADIUS * config.customSkyScale / 100.0F;

            Matrix4fStack modelView = RenderSystem.getModelViewStack();
            modelView.pushMatrix();
            try {
                modelView.rotateY((float) Math.toRadians(rotationDegrees));
                modelView.scale(radius / BASE_RADIUS, radius / BASE_RADIUS, radius / BASE_RADIUS);

                GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                        modelView,
                        new Vector4f(brightness, brightness, brightness, opacity),
                        new Vector3f(),
                        new Matrix4f()
                );

                GpuTextureView color = minecraft.getMainRenderTarget().getColorTextureView();
                GpuTextureView depth = minecraft.getMainRenderTarget().getDepthTextureView();
                try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                        () -> "Nebula Custom Sky", color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
                    pass.setPipeline(PIPELINE);
                    RenderSystem.bindDefaultUniforms(pass);
                    pass.setUniform("DynamicTransforms", transforms);
                    pass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
                    pass.setVertexBuffer(0, sphereBuffer);
                    pass.draw(0, LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 4);
                }
            } finally {
                // Always restore the shared model-view stack, even if uniform or
                // render-pass creation fails and vanilla sky fallback takes over.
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

                    addVertex(builder, lat0, lon0, u0, v0);
                    addVertex(builder, lat1, lon0, u0, v1);
                    addVertex(builder, lat1, lon1, u1, v1);
                    addVertex(builder, lat0, lon1, u1, v0);
                }
            }

            try (MeshData mesh = builder.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(
                        () -> "Nebula Custom Sky Sphere", 32, mesh.vertexBuffer());
            }
        }
    }

    private static void addVertex(BufferBuilder builder, double latitude, double longitude,
                                  float u, float v) {
        float cosLatitude = (float) Math.cos(latitude);
        float x = -cosLatitude * (float) Math.sin(longitude);
        float y = (float) Math.sin(latitude);
        float z = cosLatitude * (float) Math.cos(longitude);
        builder.addVertex(x * BASE_RADIUS, y * BASE_RADIUS, z * BASE_RADIUS).setUv(u, v);
    }

    /** Releases the static sphere buffer during client shutdown. */
    public static void close() {
        if (sphereBuffer != null) {
            sphereBuffer.close();
            sphereBuffer = null;
        }
        warnedRenderFailure = false;
    }
}
