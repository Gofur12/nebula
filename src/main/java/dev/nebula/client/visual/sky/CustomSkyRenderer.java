package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/** Draws the configured PNG as a textured upper-hemisphere sky dome. */
public final class CustomSkyRenderer {
    private static final int LONGITUDE_SEGMENTS = 96;
    private static final int LATITUDE_SEGMENTS = 32;
    private static final float SKY_RADIUS = 480.0F;
    private static GpuBuffer domeBuffer;
    private static int domeVertexCount;
    private static int cachedTop = -1, cachedBottom = -1;
    /** Which mode built the cached dome; Cyberspace toggling must not reuse the other mode's gradient. */
    private static boolean cachedCyberspace;

    private CustomSkyRenderer() {}

    public static boolean render() {
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSkyEnabled && !config.cyberspaceEnabled) return false;
        DynamicTexture texture = config.cyberspaceEnabled
                ? CyberspaceRenderer.skyTexture() : CustomSkyAssets.texture();
        Minecraft client = Minecraft.getInstance();
        if (texture == null || client.level == null) return false;

        // Build the dome before any render pass is opened. Creating a GpuBuffer or
        // decoding/uploading a DynamicTexture inside an active pass is what made the
        // sky unreliable and could corrupt the GLUES backend on Android.
        ensureDome();
        if (domeBuffer == null || domeVertexCount == 0) return false;

        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F),
                new Vector3f(), new Matrix4f());
        GpuTextureView color = client.getMainRenderTarget().getColorTextureView();
        GpuTextureView depth = client.getMainRenderTarget().getDepthTextureView();

        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder()
                .createRenderPass(() -> "Nebula custom sky", color, OptionalInt.empty(),
                        depth, OptionalDouble.empty())) {
            pass.setPipeline(RenderPipelines.END_SKY);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.bindTexture("Sampler0", texture.getTextureView(), texture.getSampler());
            pass.setVertexBuffer(0, domeBuffer);
            pass.draw(0, domeVertexCount);

            if (NebulaConfig.get().cyberspaceEnabled) {
                // No tick()/upload() here: CyberspaceRenderer.tick() and
                // uploadPending() run on the client tick (see NebulaClient). Only
                // binding and drawing belong inside this pass.
                DynamicTexture floor = CyberspaceRenderer.floorTexture();
                GpuBuffer floorBuffer = CyberspaceRenderer.floorBuffer();
                int floorVertices = CyberspaceRenderer.floorVertexCount();
                if (floor != null && floorBuffer != null && floorVertices > 0) {
                    pass.bindTexture("Sampler0", floor.getTextureView(), floor.getSampler());
                    pass.setVertexBuffer(0, floorBuffer);
                    pass.draw(0, floorVertices);
                }
            }

            if (NebulaConfig.get().fallingStarsEnabled && !NebulaConfig.get().cyberspaceEnabled) {
                // FallingStarsOverlay.tick() also uploads pixels; it is advanced from the
                // client tick instead of from inside this render pass.
                DynamicTexture overlay = FallingStarsOverlay.texture();
                if (overlay != null) {
                    pass.bindTexture("Sampler0", overlay.getTextureView(), overlay.getSampler());
                    pass.draw(0, domeVertexCount);
                }
            }
        }
        return true;
    }

    private static void ensureDome() {
        int top = NebulaConfig.get().cyberspaceEnabled
                ? NebulaConfig.get().cyberspaceGradientTop : NebulaConfig.get().customSkyGradientTop;
        int bottom = NebulaConfig.get().cyberspaceEnabled
                ? NebulaConfig.get().cyberspaceGradientBottom : NebulaConfig.get().customSkyGradientBottom;
        boolean cyberspace = NebulaConfig.get().cyberspaceEnabled;
        if (domeBuffer != null && !domeBuffer.isClosed()
                && top == cachedTop && bottom == cachedBottom && cyberspace == cachedCyberspace) return;
        if (domeBuffer != null) domeBuffer.close();
        domeBuffer = null;
        domeVertexCount = 0;
        cachedTop = top;
        cachedBottom = bottom;
        cachedCyberspace = cyberspace;

        int vertices = LONGITUDE_SEGMENTS * LATITUDE_SEGMENTS * 4;
        int bytes = vertices * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize();
        try (ByteBufferBuilder allocator = ByteBufferBuilder.exactlySized(bytes)) {
            BufferBuilder builder = new BufferBuilder(allocator, VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.POSITION_TEX_COLOR);
            for (int lat = 0; lat < LATITUDE_SEGMENTS; lat++) {
                float lat0 = (float) lat / LATITUDE_SEGMENTS * ((float) Math.PI / 2.0F);
                float lat1 = (float) (lat + 1) / LATITUDE_SEGMENTS * ((float) Math.PI / 2.0F);
                for (int lon = 0; lon < LONGITUDE_SEGMENTS; lon++) {
                    float u0 = (float) lon / LONGITUDE_SEGMENTS;
                    float u1 = (float) (lon + 1) / LONGITUDE_SEGMENTS;
                    addVertex(builder, lat0, u0);
                    addVertex(builder, lat0, u1);
                    addVertex(builder, lat1, u1);
                    addVertex(builder, lat1, u0);
                }
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                domeVertexCount = mesh.drawState().vertexCount();
                domeBuffer = RenderSystem.getDevice().createBuffer(
                        () -> "Nebula custom sky dome", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
            }
        }
    }

    private static void addVertex(BufferBuilder builder, float latitude, float longitude) {
        float cosLat = (float) Math.cos(latitude);
        float sinLat = (float) Math.sin(latitude);
        float angle = longitude * ((float) Math.PI * 2.0F);
        float x = (float) Math.sin(angle) * cosLat * SKY_RADIUS;
        float y = sinLat * SKY_RADIUS;
        float z = (float) Math.cos(angle) * cosLat * SKY_RADIUS;
        float v = (1.0F - sinLat) * 0.5F;
        float blend = Math.max(0.0F, Math.min(1.0F, sinLat));
        int tint = gradientColor(cachedBottom, cachedTop, blend);
        builder.addVertex(x, y, z).setUv(longitude, v).setColor(0xFF000000 | tint);
    }

    private static int gradientColor(int bottom, int top, float t) {
        int r = Math.round(((bottom >> 16) & 255) * (1 - t) + ((top >> 16) & 255) * t);
        int g = Math.round(((bottom >> 8) & 255) * (1 - t) + ((top >> 8) & 255) * t);
        int b = Math.round((bottom & 255) * (1 - t) + (top & 255) * t);
        return (r << 16) | (g << 8) | b;
    }

    public static void close() {
        if (domeBuffer != null) {
            domeBuffer.close();
            domeBuffer = null;
            domeVertexCount = 0;
            cachedTop = cachedBottom = -1;
            cachedCyberspace = false;
        }
    }
}
