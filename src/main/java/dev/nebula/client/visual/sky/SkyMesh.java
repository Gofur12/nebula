package dev.nebula.client.visual.sky;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds sky geometry as plain triangles.
 *
 * <p>{@code RenderPass.draw(first, count)} issues a non-indexed draw. For a QUADS pipeline the
 * backend maps that to GL_TRIANGLES, so raw quad vertices (4 per face) would be consumed three at
 * a time and produce scrambled triangles. Expanding every quad to two triangles up front makes
 * the non-indexed draw correct without needing an index buffer or a backend-specific path.</p>
 */
final class SkyMesh {
    record Vertex(float x, float y, float z, float u, float v, int argb) {}

    /** {@code singleSidedCount} vertices are counter-clockwise; the remainder are the reversed copy. */
    record Built(GpuBuffer buffer, int vertexCount, int singleSidedCount) {}

    static final class Quads {
        private final List<Vertex> vertices = new ArrayList<>();

        /** Counter-clockwise when viewed from the side the camera is on. */
        void add(Vertex a, Vertex b, Vertex c, Vertex d) {
            vertices.add(a);
            vertices.add(b);
            vertices.add(c);
            vertices.add(d);
        }

        int quadCount() { return vertices.size() / 4; }
    }

    private SkyMesh() {}

    /**
     * Uploads the quads. When {@code doubleSided} the reversed windings are appended after the
     * front-facing set, so a pipeline that culls back faces still shows the mesh whichever way
     * the winding turns out; draw only {@code singleSidedCount} vertices for one-sided use.
     */
    static Built upload(String label, Quads quads, boolean doubleSided) {
        int single = quads.quadCount() * 6;
        int total = doubleSided ? single * 2 : single;
        if (total == 0) return new Built(null, 0, 0);
        int bytes = total * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize();
        try (ByteBufferBuilder allocator = ByteBufferBuilder.exactlySized(bytes)) {
            BufferBuilder builder = new BufferBuilder(allocator, VertexFormat.Mode.TRIANGLES,
                    DefaultVertexFormat.POSITION_TEX_COLOR);
            List<Vertex> v = quads.vertices;
            for (int q = 0; q < quads.quadCount(); q++) {
                Vertex a = v.get(q * 4), b = v.get(q * 4 + 1), c = v.get(q * 4 + 2), d = v.get(q * 4 + 3);
                put(builder, a); put(builder, b); put(builder, c);
                put(builder, a); put(builder, c); put(builder, d);
            }
            if (doubleSided) {
                for (int q = 0; q < quads.quadCount(); q++) {
                    Vertex a = v.get(q * 4), b = v.get(q * 4 + 1), c = v.get(q * 4 + 2), d = v.get(q * 4 + 3);
                    put(builder, a); put(builder, c); put(builder, b);
                    put(builder, a); put(builder, d); put(builder, c);
                }
            }
            try (MeshData mesh = builder.buildOrThrow()) {
                GpuBuffer buffer = RenderSystem.getDevice().createBuffer(
                        () -> label, GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
                return new Built(buffer, mesh.drawState().vertexCount(), single);
            }
        }
    }

    private static void put(BufferBuilder builder, Vertex vertex) {
        builder.addVertex(vertex.x(), vertex.y(), vertex.z()).setUv(vertex.u(), vertex.v()).setColor(vertex.argb());
    }

    static int lerpColor(int from, int to, float t) {
        int r = Math.round(((from >> 16) & 255) * (1 - t) + ((to >> 16) & 255) * t);
        int g = Math.round(((from >> 8) & 255) * (1 - t) + ((to >> 8) & 255) * t);
        int b = Math.round((from & 255) * (1 - t) + (to & 255) * t);
        return (r << 16) | (g << 8) | b;
    }

    /**
     * Sky dome around the camera. Quads are wound counter-clockwise as seen from inside, and the
     * texture U axis is mirrored (u = 1 - azimuth) so an image reads left-to-right from inside
     * instead of appearing flipped. {@code vScale} is 0.5 for 2:1 equirectangular panoramas
     * (the visible hemisphere is the top half of the image) and 1.0 for ordinary images.
     */
    static Quads dome(float radius, int longitudes, int latitudes, float latStart, float vScale,
                      int topRgb, int bottomRgb, boolean white) {
        Quads quads = new Quads();
        float latEnd = (float) (Math.PI / 2.0);
        for (int lat = 0; lat < latitudes; lat++) {
            float lat0 = latStart + (latEnd - latStart) * lat / latitudes;
            float lat1 = latStart + (latEnd - latStart) * (lat + 1) / latitudes;
            for (int lon = 0; lon < longitudes; lon++) {
                float f0 = (float) lon / longitudes;
                float f1 = (float) (lon + 1) / longitudes;
                Vertex bottomLeft = domeVertex(radius, lat0, f1, vScale, topRgb, bottomRgb, white);
                Vertex bottomRight = domeVertex(radius, lat0, f0, vScale, topRgb, bottomRgb, white);
                Vertex topRight = domeVertex(radius, lat1, f0, vScale, topRgb, bottomRgb, white);
                Vertex topLeft = domeVertex(radius, lat1, f1, vScale, topRgb, bottomRgb, white);
                quads.add(bottomLeft, bottomRight, topRight, topLeft);
            }
        }
        return quads;
    }

    private static Vertex domeVertex(float radius, float latitude, float azimuthFraction, float vScale,
                                     int topRgb, int bottomRgb, boolean white) {
        float cosLat = (float) Math.cos(latitude);
        float sinLat = (float) Math.sin(latitude);
        float angle = azimuthFraction * (float) (Math.PI * 2.0);
        float x = (float) Math.sin(angle) * cosLat * radius;
        float y = sinLat * radius;
        float z = (float) Math.cos(angle) * cosLat * radius;
        float u = 1.0F - azimuthFraction;
        float v = Math.min(1.0F, (1.0F - sinLat) * vScale);
        int color = white ? 0xFFFFFFFF
                : 0xFF000000 | lerpColor(bottomRgb, topRgb, Math.max(0.0F, Math.min(1.0F, sinLat)));
        return new Vertex(x, y, z, u, v, color);
    }
}
