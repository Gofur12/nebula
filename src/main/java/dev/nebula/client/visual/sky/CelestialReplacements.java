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
import com.mojang.blaze3d.vertex.*;
import dev.nebula.client.NebulaClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import java.util.OptionalDouble;
import java.util.OptionalInt;

/** Procedural, animated replacements for the vanilla sun and moon. */
public final class CelestialReplacements {
    private static final int SEGMENTS = 96;
    private static final float Z = -99.0F;
    private static final RenderPipeline PIPELINE = RenderPipelines.register(RenderPipeline.builder()
            .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/celestial_replacements"))
            .withVertexShader("core/position_color").withFragmentShader("core/position_color")
            .withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER)
            .withUniform("Projection", UniformType.UNIFORM_BUFFER)
            .withBlend(BlendFunction.TRANSLUCENT).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withDepthWrite(false).withCull(false)
            .withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS).build());
    private static GpuBuffer blackHole, andromeda;
    private CelestialReplacements() {}

    public static void renderBlackHole(PoseStack pose, float alpha) { render(pose, alpha, true); }
    public static void renderAndromeda(PoseStack pose, float alpha) { render(pose, alpha, false); }

    private static void render(PoseStack pose, float alpha, boolean hole) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (hole && blackHole == null) blackHole = createBlackHole();
        if (!hole && andromeda == null) andromeda = createAndromeda();
        double t = System.nanoTime() * 1.0E-9D;
        float spin = (float)(t * (hole ? 0.24D : 0.032D));
        float pulse = 0.94F + 0.06F * (float)Math.sin(t * (hole ? 1.8D : 0.75D));
        Matrix4f matrix = new Matrix4f(pose.last().pose()).rotateZ(spin);
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                matrix, new Vector4f(1, 1, 1, Math.max(0, Math.min(1, alpha)) * pulse),
                new Vector3f(), new Matrix4f());
        GpuTextureView color = mc.getMainRenderTarget().getColorTextureView();
        GpuTextureView depth = mc.getMainRenderTarget().getDepthTextureView();
        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                () -> hole ? "Nebula Animated Black Hole" : "Nebula Animated Andromeda",
                color, OptionalInt.empty(), depth, OptionalDouble.empty())) {
            pass.setPipeline(PIPELINE);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setVertexBuffer(0, hole ? blackHole : andromeda);
            var indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
            int count = SEGMENTS * 6 * (hole ? 4 : 5);
            pass.setIndexBuffer(indices.getBuffer(count), indices.type());
            pass.drawIndexed(0, 0, count, 1);
        }
    }

    private static GpuBuffer createBlackHole() {
        return build("Nebula Purple Black Hole", 4, b -> {
            ring(b, 16, 18, 0x553A0878, 0xB45F20D8);
            ring(b, 12, 15.5F, 0xFFB75CFF, 0xFF5A13C9);
            ring(b, 10.2F, 12.2F, 0xFF3D0B68, 0xFFE0A0FF);
            disc(b, 10, 0xFF030108);
        });
    }

    private static GpuBuffer createAndromeda() {
        return build("Nebula Andromeda Galaxy", 5, b -> {
            ring(b, 3, 18, 0x003E2B8F, 0x995E8DFF);
            spiral(b, 0, 0xCCB6D7FF);
            spiral(b, (float)Math.PI, 0xCC8E75E8);
            ring(b, 0, 5, 0xFFFFE6FF, 0xAA9C72FF);
            disc(b, 2.5F, 0xFFFFF2FF);
        });
    }

    @FunctionalInterface private interface Geometry { void emit(BufferBuilder b); }
    private static GpuBuffer build(String name, int layers, Geometry geometry) {
        int size = SEGMENTS * layers * 4 * DefaultVertexFormat.POSITION_COLOR.getVertexSize();
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(size)) {
            BufferBuilder b = new BufferBuilder(bytes, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            geometry.emit(b);
            try (MeshData mesh = b.buildOrThrow()) {
                return RenderSystem.getDevice().createBuffer(() -> name, 32, mesh.vertexBuffer());
            }
        }
    }
    private static void ring(BufferBuilder b, float inner, float outer, int c0, int c1) {
        for (int i=0;i<SEGMENTS;i++) {
            double a=i*Math.PI*2/SEGMENTS, n=(i+1)*Math.PI*2/SEGMENTS;
            v(b,(float)Math.cos(a)*inner,(float)Math.sin(a)*inner,c0);
            v(b,(float)Math.cos(a)*outer,(float)Math.sin(a)*outer,c1);
            v(b,(float)Math.cos(n)*outer,(float)Math.sin(n)*outer,c1);
            v(b,(float)Math.cos(n)*inner,(float)Math.sin(n)*inner,c0);
        }
    }
    private static void spiral(BufferBuilder b, float phase, int color) {
        for(int i=0;i<SEGMENTS;i++) {
            double a=phase+i*Math.PI*3.4/SEGMENTS, n=phase+(i+1)*Math.PI*3.4/SEGMENTS;
            float r=2.5F+13F*i/SEGMENTS, rn=2.5F+13F*(i+1)/SEGMENTS;
            v(b,(float)Math.cos(a)*r,(float)Math.sin(a)*r,color);
            v(b,(float)Math.cos(a)*r*1.16F,(float)Math.sin(a)*r*1.16F,0x008E75E8);
            v(b,(float)Math.cos(n)*rn*1.16F,(float)Math.sin(n)*rn*1.16F,0x008E75E8);
            v(b,(float)Math.cos(n)*rn,(float)Math.sin(n)*rn,color);
        }
    }
    private static void disc(BufferBuilder b, float r, int color) {
        for(int i=0;i<SEGMENTS;i++) {
            double a=i*Math.PI*2/SEGMENTS,n=(i+1)*Math.PI*2/SEGMENTS;
            v(b,0,0,color); v(b,(float)Math.cos(a)*r,(float)Math.sin(a)*r,color);
            v(b,(float)Math.cos(n)*r,(float)Math.sin(n)*r,color); v(b,0,0,color);
        }
    }
    private static void v(BufferBuilder b,float x,float y,int argb) {
        b.addVertex(x,y,Z).setColor(((argb>>16)&255)/255F,((argb>>8)&255)/255F,
                (argb&255)/255F,((argb>>>24)&255)/255F);
    }
    public static void cleanup() {
        if(blackHole!=null){blackHole.close();blackHole=null;}
        if(andromeda!=null){andromeda.close();andromeda=null;}
    }
}