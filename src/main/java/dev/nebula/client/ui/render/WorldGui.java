package dev.nebula.client.ui.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

import java.util.OptionalInt;

/**
 * Menaruh seluruh layar GUI sebagai bidang datar di dunia game.
 * Urutan per frame: salin dunia, kosongkan framebuffer, biarkan vanilla menggambar GUI,
 * salin GUI, lalu gabungkan keduanya dengan homografi (perspektif).
 */
public final class WorldGui {
    private WorldGui() {}

    private static final int UBO_SIZE = 128; // delapan vec4
    private static final float DISTANCE = 2.0f;

    private static RenderPipeline pipeline;
    private static GpuTexture world, gui;
    private static GpuTextureView worldView, guiView;
    private static GpuBuffer uniforms;
    private static boolean broken;

    // Jangkar panel di dunia; tetap selama pemain masih berada di dalam menu.
    private static Vec3 center;
    private static final Vector3f right = new Vector3f();
    private static final Vector3f up = new Vector3f();
    private static float halfW, halfH;
    private static long openedAt;
    private static boolean anchoredContainer;
    private static boolean anchoredThirdPerson;

    /** Layar (0..1, asal kiri atas) ke UV panel. */
    private static final Matrix3f screenToPanel = new Matrix3f();
    /** Sama, untuk sisi belakang panel (memberi ketebalan). */
    private static final Matrix3f screenToBack = new Matrix3f();
    private static boolean captured;
    private static boolean mapping;

    public static boolean wanted() {
        Minecraft mc = Minecraft.getInstance();
        Screen s = mc.screen;
        return !broken && NebulaConfig.get().spatialGui && mc.level != null && s != null
                && !(s instanceof ChatScreen)
                && !s.getClass().getSimpleName().contains("HudEditor");
    }

    private static float shoulder; // 0..1, supaya geseran kamera halus

    /** Posisi kamera over-shoulder untuk third person, atau null kalau tidak perlu digeser. */
    public static Vec3 shoulderPosition(Camera camera) {
        Minecraft mc = Minecraft.getInstance();
        boolean thirdPerson = mc.player != null && !mc.options.getCameraType().isFirstPerson();
        if (!thirdPerson) {
            shoulder = 0;
            return null;
        }
        shoulder += ((wanted() ? 1f : 0f) - shoulder) * 0.2f;
        if (shoulder < 0.01f) return null;

        Window window = mc.getWindow();
        double aspect = window.getWidth() / (double) Math.max(1, window.getHeight());
        double tan = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
        Vec3 body = bodyCenter(mc);
        Vector3f f = camera.rotation().transform(new Vector3f(0, 0, -1));
        Vector3f r = camera.rotation().transform(new Vector3f(1, 0, 0));
        Vector3f u = camera.rotation().transform(new Vector3f(0, 1, 0));
        // Tinggi player 73% layar, pusat badan di x=23% dan y=56,5% (diukur dari video referensi).
        double depth = 1.8 / (2 * tan * 0.73);
        double side = depth * tan * aspect * 0.54;
        double lift = depth * tan * 0.13;
        Vec3 target = body.add(
                -f.x * depth + r.x * side + u.x * lift,
                -f.y * depth + r.y * side + u.y * lift,
                -f.z * depth + r.z * side + u.z * lift);
        // Jangan sampai kamera masuk ke dalam block.
        HitResult hit = mc.level.clip(new ClipContext(body, target,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() != HitResult.Type.MISS) target = body.lerp(hit.getLocation(), 0.85);
        return camera.position().lerp(target, shoulder);
    }

    private static Vec3 bodyCenter(Minecraft mc) {
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        return mc.player.getEyePosition(partial).add(0, -0.72, 0);
    }

    /** Hotbar dan darah tetap datar di layar, hanya kalau tidak bertabrakan dengan container. */
    public static boolean hudVisible() {
        Minecraft mc = Minecraft.getInstance();
        return wanted() && mc.screen instanceof AbstractContainerScreen<?>
                && mc.getWindow().getGuiScaledHeight() >= 266;
    }

    private static GpuTexture glass;
    private static GpuTextureView glassView;
    private static boolean glassUsed;

    /** Lapisan liquid glass untuk frame ini; dikosongkan saat pertama dipakai. */
    static GpuTextureView glassTarget(int w, int h) {
        ensureGlass(w, h);
        if (!glassUsed) {
            RenderSystem.getDevice().createCommandEncoder().clearColorTexture(glass, 0);
            glassUsed = true;
        }
        return glassView;
    }

    private static void ensureGlass(int w, int h) {
        if (glass != null && glass.getWidth(0) == w && glass.getHeight(0) == h) return;
        if (glass != null) {
            glassView.close();
            glass.close();
        }
        GpuDevice device = RenderSystem.getDevice();
        glass = device.createTexture("nebula glass layer", GpuTexture.USAGE_COPY_DST
                | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_RENDER_ATTACHMENT,
                TextureFormat.RGBA8, w, h, 1, 1);
        glassView = device.createTextureView(glass);
        glassUsed = false;
    }

    /** Dipanggil tepat sebelum GUI dirasterisasi. */
    public static void beforeGui() {
        captured = false;
        if (!wanted()) {
            mapping = false;
            if (Minecraft.getInstance().screen == null) center = null;
            return;
        }
        try {
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            ensureTextures(main.width, main.height);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(main.getColorTexture(), world, 0, 0, 0, 0, 0, main.width, main.height);
            encoder.clearColorTexture(main.getColorTexture(), 0);
            captured = true;
        } catch (Exception e) {
            fail(e);
        }
    }

    /** Dipanggil tepat setelah GUI dirasterisasi. */
    public static void afterGui() {
        if (!captured) return;
        captured = false;
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        try {
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.copyTextureToTexture(main.getColorTexture(), gui, 0, 0, 0, 0, 0, main.width, main.height);
            boolean visible = updatePlane(mc);
            ensureGlass(main.width, main.height);
            if (!glassUsed) encoder.clearColorTexture(glass, 0);
            glassUsed = false;
            float dim = visible ? 1f : 0f;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                Matrix3f m = screenToPanel;
                encoder.writeToBuffer(uniforms.slice(), Std140Builder.onStack(stack, UBO_SIZE)
                        .putVec4(m.m00(), m.m01(), m.m02(), 0f)
                        .putVec4(m.m10(), m.m11(), m.m12(), 0f)
                        .putVec4(m.m20(), m.m21(), m.m22(), 0f)
                        .putVec4(main.width, main.height, dim,
                                NebulaConfig.get().liquidGlass ? 1f : 0f)
                        .putVec4(screenToBack.m00(), screenToBack.m01(), screenToBack.m02(), 0f)
                        .putVec4(screenToBack.m10(), screenToBack.m11(), screenToBack.m12(), 0f)
                        .putVec4(screenToBack.m20(), screenToBack.m21(), screenToBack.m22(), 0f)
                        // HUD: setengah lebar, tinggi, setengah lebar area panel, aktif
                        .putVec4(120f / mc.getWindow().getGuiScaledWidth(),
                                50f / mc.getWindow().getGuiScaledHeight(),
                                170f / mc.getWindow().getGuiScaledWidth(),
                                hudVisible() ? 1f : 0f)
                        .get());
            }
            try (RenderPass pass = encoder.createRenderPass(() -> "nebula world gui",
                    main.getColorTextureView(), OptionalInt.empty())) {
                pass.setPipeline(pipeline());
                pass.setUniform("Panel", uniforms);
                pass.bindTexture("World", worldView,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.bindTexture("Gui", guiView,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.bindTexture("GlassLayer", glassView,
                        RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
                pass.draw(0, 3);
            }
            mapping = visible;
        } catch (Exception e) {
            fail(e);
        }
    }

    private static boolean updatePlane(Minecraft mc) {
        Camera camera = mc.gameRenderer.getMainCamera();
        Vec3 eye = camera.position();
        Vector3f f = camera.rotation().transform(new Vector3f(0, 0, -1));
        Vector3f r = camera.rotation().transform(new Vector3f(1, 0, 0));
        Vector3f u = camera.rotation().transform(new Vector3f(0, 1, 0));

        Window window = mc.getWindow();
        float aspect = window.getWidth() / (float) Math.max(1, window.getHeight());
        float tan = (float) Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);

        // Buat jangkar baru saat menu dibuka, atau kalau panel sudah jauh / di belakang kamera.
        boolean lost = center != null && (center.distanceTo(eye) > DISTANCE * 5
                || center.subtract(eye).dot(new Vec3(f.x, f.y, f.z)) < 0.5);
        boolean container = mc.screen instanceof AbstractContainerScreen<?>;
        boolean thirdPerson = !mc.options.getCameraType().isFirstPerson();
        if (center == null || lost || container != anchoredContainer || thirdPerson != anchoredThirdPerson) {
            anchoredThirdPerson = thirdPerson;
            anchoredContainer = container;
            center = eye.add(f.x * DISTANCE, f.y * DISTANCE, f.z * DISTANCE);
            right.set(r);
            up.set(u);
            halfH = DISTANCE * tan * 0.92f;
            if (container) {
                Vec3 block = blockAnchor(mc, eye, f, r, u, tan, aspect);
                if (block != null) center = block;
                // Ukuran panel: tinggi GUI 200 px menempati sekitar 62% layar saat dibuka.
                float depth = (float) Math.max(0.8, center.subtract(eye).dot(new Vec3(f.x, f.y, f.z)));
                halfH = window.getGuiScaledHeight() / 200f * 0.62f * depth * tan;
            }
            halfW = halfH * aspect;
            openedAt = System.currentTimeMillis();
        }

        if (thirdPerson && mc.player != null) {
            // Dihitung tiap frame karena kamera masih bergeser saat menu baru dibuka.
            right.set(r);
            up.set(u);
            Vec3 body = bodyCenter(mc);
            float depth = (float) Math.max(0.8, body.subtract(eye).dot(new Vec3(f.x, f.y, f.z)));
            // Pusat panel di x=58,5% dan y=48% layar.
            float px = depth * tan * aspect * 0.17f;
            float py = depth * tan * 0.04f;
            center = eye.add(f.x * depth + r.x * px + u.x * py,
                    f.y * depth + r.y * px + u.y * py,
                    f.z * depth + r.z * px + u.z * py);
            halfH = container
                    ? window.getGuiScaledHeight() / 166f * 0.43f * depth * tan
                    : depth * tan * 0.55f;
            halfW = halfH * aspect;
        }

        NebulaConfig cfg = NebulaConfig.get();
        float t = cfg.animations ? Math.min(1f, (System.currentTimeMillis() - openedAt) / 280f) : 1f;
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);

        // Panel sedikit mengikuti kursor supaya terasa punya kedalaman.
        float mx = (float) (mc.mouseHandler.xpos() / Math.max(1, window.getScreenWidth())) - 0.5f;
        float my = (float) (mc.mouseHandler.ypos() / Math.max(1, window.getScreenHeight())) - 0.5f;
        float yaw = (float) Math.toRadians(-22 + (cfg.animations ? mx * 14 : 0) - (1 - ease) * 35);
        float pitch = (float) Math.toRadians(-7 + (cfg.animations ? my * 10 : 0));

        Vector3f a = new Vector3f(right).rotateAxis(yaw, up.x, up.y, up.z);
        Vector3f b = new Vector3f(up).rotateAxis(pitch, a.x, a.y, a.z);
        float scale = (0.35f + 0.65f * ease) * cfg.spatialScale / 100f;
        a.mul(halfW * 2 * scale);
        b.mul(-halfH * 2 * scale); // v bertambah ke bawah

        Vector3f origin = new Vector3f(
                (float) (center.x - eye.x), (float) (center.y - eye.y), (float) (center.z - eye.z))
                .sub(a.x / 2 + b.x / 2, a.y / 2 + b.y / 2, a.z / 2 + b.z / 2);
        // Saat dibuka, panel naik keluar dari bawah (dari block-nya).
        origin.sub(new Vector3f(up).mul((1 - ease) * halfH * 0.8f));

        Vector3f normal = new Vector3f(a).cross(b).normalize(); // menjauhi pemain
        if (normal.dot(origin) < 0) normal.negate();
        Vector3f backOrigin = new Vector3f(origin).add(normal.mul(halfH * 0.11f));

        float kx = 1f / (2 * tan * aspect), ky = 1f / (2 * tan);
        boolean front = project(a, b, origin, r, u, f, kx, ky, screenToPanel);
        if (!project(a, b, backOrigin, r, u, f, kx, ky, screenToBack)) screenToBack.set(screenToPanel);
        return front;
    }

    /** Kolom matriks: homogen (sx*z, sy*z, z) untuk sumbu u, v, dan titik awal; lalu dibalik. */
    private static boolean project(Vector3f a, Vector3f b, Vector3f origin, Vector3f r, Vector3f u, Vector3f f,
                                   float kx, float ky, Matrix3f out) {
        Matrix3f panelToScreen = new Matrix3f();
        Vector3f[] columns = {a, b, origin};
        for (int i = 0; i < 3; i++) {
            float x = columns[i].dot(r), y = columns[i].dot(u), z = columns[i].dot(f);
            panelToScreen.setColumn(i, new Vector3f(x * kx + 0.5f * z, -y * ky + 0.5f * z, z));
        }
        if (Math.abs(panelToScreen.determinant()) < 1e-6f) return false;
        panelToScreen.invert(out);
        return true;
    }

    /** Titik sedikit di atas block yang sedang dibuka, hanya kalau titik itu terlihat di layar. */
    private static Vec3 blockAnchor(Minecraft mc, Vec3 eye, Vector3f f, Vector3f r, Vector3f u,
                                    float tan, float aspect) {
        if (mc.screen instanceof InventoryScreen || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        Vec3 above = Vec3.atCenterOf(hit.getBlockPos()).add(0, 1.0, 0);
        Vector3f d = new Vector3f((float) (above.x - eye.x), (float) (above.y - eye.y), (float) (above.z - eye.z));
        float z = d.dot(f);
        if (z < 0.8f || Math.abs(d.dot(r)) > z * tan * aspect * 0.55f || Math.abs(d.dot(u)) > z * tan * 0.45f) {
            return null;
        }
        return above;
    }

    /** Posisi kursor di koordinat GUI setelah diproyeksikan ke panel. */
    public static double mapMouse(Window window, double original, boolean horizontal) {
        Minecraft mc = Minecraft.getInstance();
        if (!mapping || !wanted()) return original;
        float sx = (float) (mc.mouseHandler.xpos() / Math.max(1, window.getScreenWidth()));
        float sy = (float) (mc.mouseHandler.ypos() / Math.max(1, window.getScreenHeight()));
        Vector3f q = screenToPanel.transform(new Vector3f(sx, sy, 1f));
        if (q.z <= 0) return -1;
        return horizontal
                ? q.x / q.z * window.getGuiScaledWidth()
                : q.y / q.z * window.getGuiScaledHeight();
    }

    private static void ensureTextures(int w, int h) {
        GpuDevice device = RenderSystem.getDevice();
        if (uniforms == null) {
            uniforms = device.createBuffer(() -> "nebula world gui ubo",
                    GpuBuffer.USAGE_UNIFORM | GpuBuffer.USAGE_COPY_DST, UBO_SIZE);
        }
        if (world != null && world.getWidth(0) == w && world.getHeight(0) == h) return;
        if (world != null) {
            worldView.close();
            world.close();
            guiView.close();
            gui.close();
        }
        int usage = GpuTexture.USAGE_COPY_DST | GpuTexture.USAGE_TEXTURE_BINDING;
        world = device.createTexture("nebula world copy", usage, TextureFormat.RGBA8, w, h, 1, 1);
        gui = device.createTexture("nebula gui copy", usage, TextureFormat.RGBA8, w, h, 1, 1);
        worldView = device.createTextureView(world);
        guiView = device.createTextureView(gui);
    }

    private static RenderPipeline pipeline() {
        if (pipeline == null) {
            pipeline = RenderPipeline.builder()
                    .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/world_gui"))
                    .withVertexShader("core/screenquad")
                    .withFragmentShader(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "core/world_gui"))
                    .withSampler("World")
                    .withSampler("Gui")
                    .withSampler("GlassLayer")
                    .withUniform("Panel", UniformType.UNIFORM_BUFFER)
                    .withoutBlend()
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withCull(false)
                    .withVertexFormat(DefaultVertexFormat.EMPTY, VertexFormat.Mode.TRIANGLES)
                    .build();
        }
        return pipeline;
    }

    private static void fail(Exception e) {
        broken = true;
        mapping = false;
        captured = false;
        NebulaClient.LOGGER.error("Spatial GUI dimatikan, GUI kembali datar", e);
    }
}
