package dev.nebula.client.visual;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class VisualEffects {
    public enum Kill {
        BLACK_HOLE("Black Hole", 40), ABDUCTION("Alien Abduction", 50), SUPERNOVA("Supernova", 25),
        GALAXY("Galaxy Spiral", 45), DARK_PORTAL("Dark Matter Portal", 45);

        public final String label, id;
        final int life;

        Kill(String label, int life) {
            this.label = label;
            this.life = life;
            this.id = "kill_" + name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Swing {
        NEBULA("Nebula Slash", 0xFFB44CFF, 0x0037D6FF), ALIEN("Alien Plasma", 0xFF8CFF3A, 0x0000FFC8),
        DARK_MATTER("Dark Matter", 0xFF7A1FFF, 0x00FF2E88), COSMOS("Cosmos Edge", 0xFFFFFFFF, 0x002F6BFF);

        public final String label, id;
        final int edge, tail;

        Swing(String label, int edge, int tail) {
            this.label = label;
            this.edge = edge;
            this.tail = tail;
            this.id = "swing_" + name().toLowerCase(Locale.ROOT);
        }
    }

    private record KillFx(Kill type, Vec3 pos, int start) {}

    private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
    private static final Map<LivingEntity, Integer> targets = new HashMap<>();
    private static final List<KillFx> kills = new ArrayList<>();
    private static int ticks;
    private static boolean punchy;

    // Panggil sekali dari onInitializeClient()
    public static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player == Minecraft.getInstance().player && entity instanceof LivingEntity living) {
                targets.put(living, 100);
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(VisualEffects::tick);
        WorldRenderEvents.AFTER_ENTITIES.register(VisualEffects::render);
        punchy = FabricLoader.getInstance().isModLoaded("punchy") && PunchyTrail.register();
    }

    private static boolean enabled(String id) {
        return NebulaConfig.get().moduleStates.getOrDefault(id, false);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            targets.clear();
            kills.clear();
            return;
        }
        ticks++;
        kills.removeIf(k -> ticks - k.start >= k.type.life);

        targets.entrySet().removeIf(entry -> {
            LivingEntity target = entry.getKey();
            if (target.isDeadOrDying()) {
                for (Kill kill : Kill.values()) {
                    if (!enabled(kill.id)) continue;
                    kills.add(new KillFx(kill, target.position(), ticks));
                    sound(client, target.position(), kill);
                }
                return true;
            }
            entry.setValue(entry.getValue() - 1);
            return entry.getValue() <= 0 || target.isRemoved();
        });
    }

    private static void sound(Minecraft client, Vec3 p, Kill kill) {
        SoundEvent event = switch (kill) {
            case BLACK_HOLE, DARK_PORTAL -> SoundEvents.PORTAL_TRAVEL;
            case ABDUCTION, GALAXY -> SoundEvents.BEACON_ACTIVATE;
            case SUPERNOVA -> SoundEvents.LIGHTNING_BOLT_THUNDER;
        };
        float volume = event == SoundEvents.PORTAL_TRAVEL ? 0.15f : 0.5f;
        client.level.playLocalSound(p.x, p.y, p.z, event, SoundSource.PLAYERS, volume, 1.5f, false);
    }

    private static void render(WorldRenderContext ctx) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 cam = ctx.worldState().cameraRenderState.pos;
        Pen glow = new Pen(ctx, cam, RenderTypes.lightning());
        Pen solid = new Pen(ctx, cam, RenderTypes.debugQuads());

        for (KillFx k : kills) {
            float age = ticks - k.start + partial;
            float t = Math.min(1, age / k.type.life);
            float fade = Math.min(1, (1 - t) * 3);
            drawKill(k, age, t, fade, cam, glow, solid);
        }

        boolean punchyHand = punchy && PunchyTrail.drawsHand();
        for (Swing swing : Swing.values()) {
            if (!enabled(swing.id)) continue;
            if (punchyHand) {
                drawTrail(swing, cam, glow, solid);
            } else if (client.player.swinging) {
                drawArc(client, swing, partial, cam, glow, solid);
            }
        }
    }

    /** Jejak mengikuti bilah pedang Punchy, sesuai timing clip yang sedang main. */
    private static void drawTrail(Swing type, Vec3 cam, Pen glow, Pen solid) {
        long now = System.nanoTime();
        PunchyTrail.Sample prev = null;
        for (PunchyTrail.Sample s : PunchyTrail.samples) {
            if (prev != null && s.moving()) {
                float fade = Math.max(0, 1 - (now - s.time()) / (float) PunchyTrail.LIFE);
                Pen body = type == Swing.DARK_MATTER ? solid : glow;
                Vec3 b0 = PunchyTrail.toWorld(prev.base(), cam), b1 = PunchyTrail.toWorld(s.base(), cam);
                Vec3 t0 = PunchyTrail.toWorld(prev.tip(), cam), t1 = PunchyTrail.toWorld(s.tip(), cam);
                body.quad(b0, b1, t1, t0,
                        alpha(type == Swing.DARK_MATTER ? 0xFF05000D : type.tail, fade * 0.4f),
                        alpha(type.edge, fade * 0.8f));
                glow.quad(t0, t1, t1.lerp(b1, -0.08), t0.lerp(b0, -0.08),
                        alpha(type.edge, fade), alpha(type.tail, fade));
            }
            prev = s;
        }
    }

    /** Vanilla dan third person: busur mengikuti progres ayunan asli (termasuk Haste / Mining Fatigue). */
    private static void drawArc(Minecraft client, Swing type, float partial, Vec3 cam, Pen glow, Pen solid) {
        float t = client.player.getAttackAnim(partial);
        if (t <= 0) return;
        float fade = 1 - t * t;
        Vec3 look = client.player.getViewVector(partial);
        double yaw = Math.toRadians(client.player.getViewYRot(partial));
        Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw)), up = right.cross(look);
        Vec3 c = client.player.getEyePosition(partial).add(look.scale(1.2)).add(up.scale(-0.45));
        Vec3 u = right.scale(0.94).add(up.scale(0.34)), v = look.scale(0.8).add(up.scale(0.2));
        double head = Math.min(1, t * 1.6) * Math.PI, tail = Math.max(0, head - 2.0);
        for (int i = 0; i < 20; i++) {
            float a = i / 20f, b = (i + 1) / 20f;
            double from = tail + (head - tail) * a, to = tail + (head - tail) * b;
            Pen body = type == Swing.DARK_MATTER ? solid : glow;
            body.ring(c, u, v, 1.1 - 0.35 * a, 1.25, from, to, 1,
                    alpha(type == Swing.DARK_MATTER ? 0xFF05000D : type.tail, fade * a),
                    alpha(type.edge, fade * a));
            glow.ring(c, u, v, 1.25, 1.31, from, to, 1,
                    alpha(type.edge, fade * a), alpha(type.tail, 0.8f * fade * a));
            if (i % 4 == 0) {
                Vec3 star = c.add(u.scale(Math.cos(from) * 1.35)).add(v.scale(Math.sin(from) * 1.35));
                glow.star(star, cam, 0.05 * fade, alpha(type.edge, fade));
            }
        }
    }

    private static void drawKill(KillFx k, float age, float t, float fade, Vec3 cam, Pen glow, Pen solid) {
        Vec3 base = k.pos.add(0, 0.05, 0), mid = k.pos.add(0, 1.1, 0);
        double grow = Math.min(1, age / 8.0), spin = age * 0.18;
        Vec3 face = cam.subtract(mid).normalize();
        Vec3 side = face.cross(Y).normalize(), top = side.cross(face);

        switch (k.type) {
            case BLACK_HOLE -> {
                double r = 0.55 * grow * fade;
                solid.ring(mid, side, top, 0, r, 0, Math.PI * 2, 32, 0xFF000000, 0xFF000000);
                glow.ring(mid, side, top, r, r * 1.35, 0, Math.PI * 2, 32,
                        alpha(0xFFFFFFFF, fade), alpha(0x007A2BFF, 0));
                Vec3 tilt = Z.add(0, 0.35, 0);
                for (int i = 0; i < 3; i++) {
                    double from = spin * (3 - i) + i * 2;
                    glow.ring(mid, X, tilt, r * (1.5 + i * 0.5), r * (1.9 + i * 0.5), from, from + 4.5, 32,
                            alpha(0xFFFF6AD5, fade), alpha(0x005A1EFF, 0));
                }
                for (int i = 0; i < 40; i++) {
                    double life = (age * 0.04 + i * 0.137) % 1, d = 2.4 * (1 - life), a = i * 2.4 + life * 6;
                    glow.star(mid.add(Math.cos(a) * d, Math.sin(i) * d * 0.4, Math.sin(a) * d), cam,
                            0.04, alpha(0xFFC9A0FF, fade * (float) life));
                }
            }
            case ABDUCTION -> {
                Vec3 ufo = k.pos.add(0, 3.6 + Math.sin(age * 0.2) * 0.1, 0);
                glow.tube(base, ufo, 1.1 * grow, 0.4, alpha(0x308CFF6A, fade), alpha(0xB0C8FFB0, fade));
                solid.ring(ufo, X, Z, 0, 1.3, 0, Math.PI * 2, 32, 0xFF6E7A92, 0xFF343A52);
                glow.tube(ufo, ufo.add(0, 0.45, 0), 0.55, 0.1, alpha(0xC050FFC0, fade), alpha(0x4050FFC0, fade));
                for (int i = 0; i < 8; i++) {
                    double a = spin + i * Math.PI / 4;
                    glow.star(ufo.add(Math.cos(a) * 1.15, -0.06, Math.sin(a) * 1.15), cam, 0.09, 0xFFB6FF3A);
                }
                for (int i = 0; i < 4; i++) {
                    double h = (age * 0.05 + i * 0.25) % 1;
                    glow.ring(k.pos.add(0, h * 3.4, 0), X, Z, 0.9 - h * 0.5, 1.0 - h * 0.5, 0, Math.PI * 2, 32,
                            alpha(0xFF8CFF6A, fade), alpha(0x008CFF6A, 0));
                }
            }
            case SUPERNOVA -> {
                double r = 4 * (1 - Math.pow(1 - t, 3));
                for (Vec3[] p : new Vec3[][] {{X, Z}, {X, Y}, {Z, Y}}) {
                    glow.ring(mid, p[0], p[1], r * 0.75, r, 0, Math.PI * 2, 48,
                            alpha(0x00FF7A2F, 0), alpha(0xFFFFE9B0, 1 - t));
                }
                glow.ring(mid, side, top, 0, 1.8 * (1 - t), 0, Math.PI * 2, 32, alpha(0xFFFFFFFF, 1 - t), 0x00FFB347);
            }
            case GALAXY -> {
                glow.ring(mid, X, Z, 0, 0.5 * grow, 0, Math.PI * 2, 32, alpha(0xFFFFF2C0, fade), 0x00FF9A5A);
                for (int arm = 0; arm < 3; arm++) {
                    for (int i = 0; i < 40; i++) {
                        double d = i / 40.0, a = arm * 2.094 + d * 4.5 - spin;
                        Vec3 p = mid.add(Math.cos(a) * d * 2.2 * grow, Math.sin(d * 9 + spin) * 0.08,
                                Math.sin(a) * d * 2.2 * grow);
                        glow.star(p, cam, 0.11 * (1 - d * 0.6), alpha(i < 20 ? 0xFFB88CFF : 0xFF4FC8FF, fade));
                    }
                }
            }
            case DARK_PORTAL -> {
                double r = 1.3 * grow * fade;
                solid.ring(mid, side, top, 0, r, 0, Math.PI * 2, 32, 0xFF000000, 0xE01A0033);
                glow.ring(mid, side, top, r, r + 0.18, 0, Math.PI * 2, 48,
                        alpha(0xFFFF3EA5, fade), alpha(0x006A00FF, 0));
                for (int i = 0; i < 10; i++) {
                    double a = i * Math.PI / 5 + spin * 0.4;
                    double bend = a + Math.sin(age * 1.7 + i * 3) * 0.25;
                    Vec3 from = mid.add(side.scale(Math.cos(a) * r)).add(top.scale(Math.sin(a) * r));
                    Vec3 to = mid.add(side.scale(Math.cos(bend) * r * 1.6)).add(top.scale(Math.sin(bend) * r * 1.6));
                    glow.tube(from, to, 0.04, 0.005, alpha(0xFFD07CFF, fade), alpha(0x00D07CFF, 0));
                }
                glow.ring(base, X, Z, r * 0.9, r, spin, spin + 5, 40, alpha(0xFF9B4DFF, fade), 0x009B4DFF);
            }
        }
    }

    private static int alpha(int argb, float mul) {
        int a = (int) ((argb >>> 24) * Math.max(0, Math.min(1, mul)));
        return (argb & 0x00FFFFFF) | (a << 24);
    }

    private record Pen(WorldRenderContext ctx, Vec3 cam, RenderType type) {
        /** Quad dua sisi; a-b memakai c1, c-d memakai c2. */
        void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int c1, int c2) {
            vertex(a, c1); vertex(b, c1); vertex(c, c2); vertex(d, c2);
            vertex(d, c2); vertex(c, c2); vertex(b, c1); vertex(a, c1);
        }

        void vertex(Vec3 p, int color) {
            ctx.consumers().getBuffer(type)
                    .addVertex(ctx.matrices().last().pose(),
                            (float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z))
                    .setColor(color);
        }

        void ring(Vec3 c, Vec3 u, Vec3 v, double in, double out, double from, double to, int steps,
                int cIn, int cOut) {
            for (int i = 0; i < steps; i++) {
                double a = from + (to - from) * i / steps, b = from + (to - from) * (i + 1) / steps;
                Vec3 da = u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
                Vec3 db = u.scale(Math.cos(b)).add(v.scale(Math.sin(b)));
                quad(c.add(da.scale(in)), c.add(db.scale(in)), c.add(db.scale(out)), c.add(da.scale(out)), cIn, cOut);
            }
        }

        void tube(Vec3 a, Vec3 b, double ra, double rb, int ca, int cb) {
            Vec3 dir = b.subtract(a).normalize();
            Vec3 u = dir.cross(Math.abs(dir.y) > 0.9 ? X : Y).normalize(), v = dir.cross(u);
            for (int i = 0; i < 16; i++) {
                double p = i * Math.PI / 8, q = (i + 1) * Math.PI / 8;
                Vec3 dp = u.scale(Math.cos(p)).add(v.scale(Math.sin(p)));
                Vec3 dq = u.scale(Math.cos(q)).add(v.scale(Math.sin(q)));
                quad(a.add(dp.scale(ra)), a.add(dq.scale(ra)), b.add(dq.scale(rb)), b.add(dp.scale(rb)), ca, cb);
            }
        }

        /** Bintang empat ujung yang selalu menghadap kamera. */
        void star(Vec3 c, Vec3 eye, double size, int color) {
            Vec3 face = eye.subtract(c).normalize();
            Vec3 u = face.cross(Y).normalize(), v = u.cross(face);
            ring(c, u, v, 0, size, 0, Math.PI * 2, 4, color, color);
        }
    }
}
