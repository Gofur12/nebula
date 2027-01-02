package dev.nebula.client.visual;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import dev.nebula.client.config.NebulaConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class VisualEffects {
    public enum Kill {
        BLACK_HOLE("Black Hole", 60), ABDUCTION("Alien Abduction", 80), SUPERNOVA("Supernova", 45),
        GALAXY("Galaxy Spiral", 70), DARK_PORTAL("Tentacle Portal", 90),
        THUNDER("Petir Kosmik", 50), METEOR("Meteor Strike", 55), CRYSTAL("Penjara Kristal", 70),
        SERPENT("Naga Void", 75),
        ZEUS("Petir Zeus", 50);

        public final String label, id;
        final int life;

        Kill(String label, int life) {
            this.label = label;
            this.life = life;
            this.id = "kill_" + name().toLowerCase(Locale.ROOT);
        }
    }

    public enum Crit {
        STAR("Crit: Ledakan Bintang", 0xFFFFD860), BOLT("Crit: Petir", 0xFFA890FF),
        SHARD("Crit: Pecahan Kristal", 0xFF50E0E8), VOID("Crit: Lubang Void", 0xFFE04090),
        ALIEN("Crit: Cincin Alien", 0xFF8CFF50);

        public final String label, id;
        final int color;

        Crit(String label, int color) {
            this.label = label;
            this.color = color;
            this.id = "crit_" + name().toLowerCase(Locale.ROOT);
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

    private record KillFx(Kill type, Vec3 pos, Vec3 dir, int start, EntityRenderState body) {}
    private record Body(Vec3 pos, double spin, double tilt, double scale, double stretch, double flail) {}

    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("nebulaclient", "textures/fx/white.png");
    private static Pen skin, stone, metal, plasma, streak;
    private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
    private static final Map<LivingEntity, Integer> targets = new HashMap<>();
    private static final List<KillFx> kills = new ArrayList<>();
    private static int ticks;
    private static final int CRIT_LIFE = 16, COMBO_WINDOW = 60;
    private record CritFx(Vec3 pos, int combo, int start) {}
    private static final List<CritFx> crits = new ArrayList<>();
    private static int combo, lastCrit = -COMBO_WINDOW;
    private static boolean punchy;

    // Panggil sekali dari onInitializeClient()
    public static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player == Minecraft.getInstance().player && entity instanceof LivingEntity living) {
                targets.put(living, 100);
                attackedId = living.getId();
                attackedTick = ticks;
                if (enabled(EVERY_HIT)) spawnCrit(living);
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(VisualEffects::tick);
        WorldRenderEvents.BEFORE_ENTITIES.register(VisualEffects::submitBodies);
        WorldRenderEvents.AFTER_ENTITIES.register(VisualEffects::render);
        punchy = FabricLoader.getInstance().isModLoaded("punchy") && PunchyTrail.register();
    }

    /** Toggle: efek crit Nebula muncul di setiap pukulan. Damage dan crit vanilla tidak berubah. */
    public static final String EVERY_HIT = "crit_every_hit";
    private static int attackedId = -1, attackedTick;

    /**
     * Dipanggil saat server mengumumkan pukulan kritikal (sama dengan partikel crit vanilla),
     * jadi tidak perlu menebak syarat jatuh di client.
     */
    public static void onCrit(int entityId) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null || entityId != attackedId || ticks - attackedTick > 40) return;
        if (client.level.getEntity(entityId) instanceof LivingEntity living) spawnCrit(living);
    }

    private static void spawnCrit(LivingEntity living) {
        // jeda pendek: spam klik dan crit dari server tidak memunculkan efek dobel
        if (ticks - lastCrit < 5) return;
        combo = ticks - lastCrit <= COMBO_WINDOW ? combo + 1 : 1;
        lastCrit = ticks;
        Vec3 at = living.position().add(0, living.getBbHeight() * 0.65, 0);
        crits.add(new CritFx(at, combo, ticks));
        for (Crit style : Crit.values()) {
            if (!enabled(style.id)) continue;
            play(at, style.name().toLowerCase(Locale.ROOT) + "_" + Math.min(combo, 10), 0.85f);
        }
    }

    private static void play(Vec3 p, String name, float volume) {
        Minecraft client = Minecraft.getInstance();
        if (client.level == null) return;
        SoundEvent event = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("nebulafx", name));
        client.level.playLocalSound(p.x, p.y, p.z, event, SoundSource.PLAYERS, volume, 1.0f, false);
    }

    private static boolean enabled(String id) {
        return NebulaConfig.get().moduleStates.getOrDefault(id, false);
    }

    private static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            targets.clear();
            kills.clear();
            crits.clear();
            combo = 0;
            return;
        }
        ticks++;
        crits.removeIf(c -> ticks - c.start >= CRIT_LIFE);
        kills.removeIf(k -> ticks - k.start >= k.type.life);
        // petir asli Minecraft, hanya visual di client: kilat langit dan cahaya ikut vanilla / shader
        for (KillFx k : kills) {
            int age = ticks - k.start;
            if (k.type == Kill.ZEUS && (age == 1 || age == 9 || age == 22)) strike(client, k.pos);
        }

        targets.entrySet().removeIf(entry -> {
            LivingEntity target = entry.getKey();
            if (target.isDeadOrDying()) {
                EntityRenderState body = null;
                for (Kill kill : Kill.values()) {
                    if (!enabled(kill.id)) continue;
                    if (body == null) {
                        body = capture(client, target);
                        // sembunyikan mayat asli di client supaya tidak dobel
                        client.level.removeEntity(target.getId(), Entity.RemovalReason.DISCARDED);
                    }
                    kills.add(new KillFx(kill, target.position(),
                            target.position().subtract(client.player.position()).multiply(1, 0, 1).normalize(), ticks, body));
                    sound(client, target.position(), kill);
                }
                return true;
            }
            entry.setValue(entry.getValue() - 1);
            return entry.getValue() <= 0 || target.isRemoved();
        });
    }

    private static EntityRenderState capture(Minecraft client, LivingEntity target) {
        EntityRenderState state = client.getEntityRenderDispatcher().extractEntity(target, 1.0f);
        if (state instanceof LivingEntityRenderState living) {
            living.deathTime = 0;
            living.hasRedOverlay = false;
        }
        state.nameTag = null;
        return state;
    }

    /** Gerakan korban per efek: posisi, putaran, kemiringan, ukuran, dan rontaan tangan/kaki. */
    private static Body pose(KillFx k, double age) {
        Vec3 p = k.pos;
        switch (k.type) {
            case BLACK_HOLE -> {
                if (age >= 45) return null;
                double in = age / 45.0, far = 1 - in * in, a = age * 0.12 + in * in * 9;
                Vec3 at = p.add(Math.cos(a) * 1.5 * far, in * in * 1.1, Math.sin(a) * 1.5 * far);
                return new Body(at, a * 60, in * 100, 1 - 0.9 * in * in, 1 + in * 1.5, 1);
            }
            case ABDUCTION -> {
                if (age >= 58) return null;
                double lift = Math.max(0, Math.min(1, (age - 10) / 48.0));
                return new Body(p.add(0, lift * 2.6, 0), age * 5 * lift, Math.sin(age * 0.18) * 35 * lift,
                        1 - 0.65 * lift, 1, lift);
            }
            case SUPERNOVA -> {
                if (age >= 14) return null;
                double c = age / 14.0;
                return new Body(p.add(Math.sin(age * 4) * 0.08 * c, c * 0.8, 0), age * age * 4, -30 * c,
                        1 + 0.15 * c, 1, 1);
            }
            case GALAXY -> {
                if (age >= 35) return null;
                double in = age / 35.0, a = age * 0.25;
                return new Body(p.add(Math.cos(a) * (1 - in) * 1.6, in * 0.8, Math.sin(a) * (1 - in) * 1.6),
                        age * 25, in * 220, 1 - 0.85 * in, 1, 1);
            }
            case DARK_PORTAL -> {
                if (age >= 70) return null;
                double coil = Math.max(0, Math.min(1, (age - 28) / 17.0));
                double drag = Math.max(0, Math.min(1, (age - 45) / 25.0));
                double pull = drag * drag, shake = Math.sin(age * 1.3) * 12 * coil;
                return new Body(p.add(k.dir.scale(2.6 * pull)).add(0, 0.6 * coil + 0.3 * pull, 0), shake,
                        -70 * pull + shake, 1 - 0.5 * pull, 1, coil);
            }
        }
        double a = Math.min(1, age / 20.0);
        switch (k.type) {
            case THUNDER -> {
                if (age >= 38) return null;
                return new Body(p.add(Math.sin(age * 9) * 0.07, a * 0.7, Math.cos(age * 7) * 0.07),
                        Math.sin(age * 5) * 25, Math.sin(age * 6) * 15, 1, 1, 1);
            }
            case METEOR -> {
                if (age >= 45) return null;
                double f = Math.max(0, age - 20) / 25.0;
                return new Body(p.add(-f * 1.5, Math.sin(f * Math.PI) * 2.4, 0), f * 500, f * 400, 1, 1,
                        age < 20 ? 0.4 : 1);
            }
            case CRYSTAL -> {
                if (age >= 55) return null;
                double still = Math.min(1, age / 30.0);
                return new Body(p.add(0, still * 0.5, 0), still * 40, 0, 1, 1, 1 - still);
            }
            case SERPENT -> {
                if (age >= 65) return null;
                double down = Math.max(0, (age - 45) / 20.0);
                return new Body(p.add(0, Math.min(1, age / 30.0) * 0.8 - down * down * 2.4, 0), age * 6,
                        down * 50, 1 - 0.6 * down, 1, 1 - down);
            }
            case ZEUS -> {
                if (age >= 34) return null;
                double shock = age < 24 ? 1 : (34 - age) / 10.0;
                return new Body(p.add(Math.sin(age * 11) * 0.09 * shock, Math.sin(Math.min(1, age / 24.0) * Math.PI) * 0.8,
                        Math.cos(age * 13) * 0.09 * shock), Math.sin(age * 8) * 20 * shock,
                        age < 24 ? Math.sin(age * 10) * 12 : (age - 24) * 9, 1, 1 + Math.sin(age * 12) * 0.06, shock);
            }
            default -> { }
        }
        return null;
    }

    /** Menggambar ulang mob/player asli yang dibunuh, dengan gerakan dari pose(). */
    private static void submitBodies(WorldRenderContext ctx) {
        if (kills.isEmpty()) return;
        Minecraft client = Minecraft.getInstance();
        float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 cam = ctx.worldState().cameraRenderState.pos;
        PoseStack stack = ctx.matrices();
        for (KillFx k : kills) {
            float age = ticks - k.start + partial;
            Body body = k.body == null ? null : pose(k, age);
            if (body == null) continue;
            if (k.body instanceof LivingEntityRenderState living) {
                living.walkAnimationPos = age * 1.6f;
                living.walkAnimationSpeed = (float) body.flail;
                living.xRot = (float) (-40 * body.flail + Math.sin(age * 0.8) * 15 * body.flail);
                living.ageInTicks = age * 3;
            }
            double half = k.body.boundingBoxHeight * 0.5;
            stack.pushPose();
            stack.translate(body.pos.x - cam.x, body.pos.y - cam.y + half, body.pos.z - cam.z);
            stack.mulPose(Axis.YP.rotationDegrees((float) body.spin));
            stack.mulPose(Axis.XP.rotationDegrees((float) body.tilt));
            stack.scale((float) body.scale, (float) (body.scale * body.stretch), (float) body.scale);
            stack.translate(0, -half, 0);
            client.getEntityRenderDispatcher().submit(k.body, ctx.worldState().cameraRenderState, 0, 0, 0,
                    stack, ctx.commandQueue());
            stack.popPose();
        }
    }

    private static boolean holdsWeapon(Minecraft client) {
        ItemStack stack = client.player.getMainHandItem();
        return stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)
                || stack.is(Items.MACE) || stack.is(Items.TRIDENT);
    }

    private static int boltId = -20000;

    private static void strike(Minecraft client, Vec3 p) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(client.level, EntitySpawnReason.TRIGGERED);
        if (bolt == null) return;
        bolt.setVisualOnly(true);
        bolt.setId(boltId--);
        bolt.snapTo(p.x, p.y, p.z);
        client.level.addEntity(bolt);
    }

    private static void sound(Minecraft client, Vec3 p, Kill kill) {
        SoundEvent event = switch (kill) {
            case BLACK_HOLE, DARK_PORTAL -> SoundEvents.PORTAL_TRAVEL;
            case ABDUCTION, GALAXY -> SoundEvents.BEACON_ACTIVATE;
            case SUPERNOVA, THUNDER, METEOR -> SoundEvents.LIGHTNING_BOLT_THUNDER;
            case CRYSTAL, SERPENT -> SoundEvents.BEACON_ACTIVATE;
            case ZEUS -> SoundEvents.LIGHTNING_BOLT_IMPACT;
        };
        float volume = event == SoundEvents.PORTAL_TRAVEL ? 0.15f : 0.5f;
        client.level.playLocalSound(p.x, p.y, p.z, event, SoundSource.PLAYERS, volume, 1.5f, false);
    }

    private static void render(WorldRenderContext ctx) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;
        float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 cam = ctx.worldState().cameraRenderState.pos;
        Pen glow = new Pen(ctx, cam, RenderTypes.entityTranslucentEmissive(WHITE));
        Pen solid = new Pen(ctx, cam, RenderTypes.entityTranslucent(WHITE));

        skin = new Pen(ctx, cam, RenderTypes.entityTranslucent(texture("skin")));
        stone = new Pen(ctx, cam, RenderTypes.entityTranslucent(texture("stone")));
        metal = new Pen(ctx, cam, RenderTypes.entityTranslucent(texture("metal")));
        plasma = new Pen(ctx, cam, RenderTypes.entityTranslucentEmissive(texture("plasma")));
        streak = new Pen(ctx, cam, RenderTypes.entityTranslucentEmissive(texture("streak")));
        for (KillFx k : kills) {
            float age = ticks - k.start + partial;
            float t = Math.min(1, age / k.type.life);
            float fade = Math.min(1, (1 - t) * 3);
            drawKill(k, age, t, fade, cam, glow, solid);
        }

        for (CritFx c : crits) {
            float age = ticks - c.start + partial;
            for (Crit style : Crit.values()) {
                if (enabled(style.id)) drawCrit(style, c, Math.min(1, age / CRIT_LIFE), cam, glow, solid);
            }
        }
        boolean punchyHand = punchy && PunchyTrail.drawsHand();
        for (Swing swing : Swing.values()) {
            if (!enabled(swing.id) || !holdsWeapon(client)) continue;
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
                solid.flesh(t0, t1, 0.02 * fade, 0.02 * fade, type.edge);
                decorate(type, t1, (int) (s.time() / 1_000_000 % 997), fade * 0.7f, cam, glow, solid);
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
            // punggung tebasan: tabung tebal berbayang, meruncing ke ekor
            Vec3 p0 = c.add(u.scale(Math.cos(from) * 1.24)).add(v.scale(Math.sin(from) * 1.24));
            Vec3 p1 = c.add(u.scale(Math.cos(to) * 1.24)).add(v.scale(Math.sin(to) * 1.24));
            solid.flesh(p0, p1, 0.075 * a * fade, 0.075 * b * fade, type.edge);
            if (i % 3 == 0) {
                solid.flesh(p1, p1.add(p1.subtract(c).normalize().scale(0.3 * a)), 0.05 * a * fade, 0, type.edge);
            }
            // bilah punya ketebalan: dua lapisan di atas dan bawah bidang utama
            for (int layer = -1; layer <= 1; layer += 2) {
                Vec3 lifted = c.add(u.cross(v).normalize().scale(layer * 0.06 * a));
                glow.ring(lifted, u, v, 1.18 - 0.22 * a, 1.24, from, to, 1,
                        alpha(type.tail, fade * a * 0.5f), alpha(type.edge, fade * a * 0.5f));
            }
            if (i % 2 == 0) {
                double d = 1.27 + Math.sin(i * 5.3) * 0.08;
                Vec3 at = c.add(u.scale(Math.cos(to) * d)).add(v.scale(Math.sin(to) * d));
                decorate(type, at, i, fade * a, cam, glow, solid);
            }
        }
    }

    /** Objek 3D kecil di sepanjang tebasan, beda tiap tema. */
    private static void decorate(Swing type, Vec3 p, int seed, float fade, Vec3 cam, Pen glow, Pen solid) {
        double spin = seed * 1.7 + (System.nanoTime() / 100_000_000.0) % (Math.PI * 2);
        double size = (0.025 + 0.025 * Math.abs(Math.sin(seed * 12.9))) * fade;
        Vec3 drift = new Vec3(Math.sin(seed * 3.1), Math.cos(seed * 2.3), Math.sin(seed * 4.7))
                .scale(0.12 * (1 - fade));
        Vec3 at = p.add(drift);

        switch (type) {
            case NEBULA -> {
                glow.ball(at, size * 3.5, 5, 8, spin, alpha(0x309B4DFF, fade));
                glow.star(at, cam, size * 2.2, alpha(0xFFE0C0FF, fade));
            }
            case ALIEN -> {
                solid.ball(at, size * 1.4, 6, 8, spin, 0xFF6FE03A);
                glow.ball(at, size * 2.4, 6, 8, 0, alpha(0x503AFFC0, fade));
            }
            case DARK_MATTER -> {
                solid.ball(at, size * 1.6, 2, 5, spin, 0xFF140820);
                glow.ring(at, X, Z.add(0, 0.5, 0).normalize(), size * 2.2, size * 2.8, 0, Math.PI * 2, 12,
                        alpha(0xFFB040FF, fade), 0x00B040FF);
            }
            case COSMOS -> {
                if (seed % 3 == 0) {
                    solid.ball(at, size * 1.5, 6, 10, spin, 0xFF4A90E0);
                    glow.ring(at, X, Z.add(0, 0.4, 0).normalize(), size * 2, size * 2.7, 0, Math.PI * 2, 14,
                            alpha(0xC0FFE0A0, fade), alpha(0x40C09060, fade));
                } else {
                    solid.ball(at, size, 2, 4, spin, 0xFFE8F4FF);
                    glow.star(at, cam, size * 3, alpha(0xFFFFFFFF, fade));
                }
            }
        }
    }

    private static void drawCrit(Crit style, CritFx fx, float t, Vec3 cam, Pen glow, Pen solid) {
        double power = 1 + 0.22 * (Math.min(fx.combo, 6) - 1), out = (1 - Math.pow(1 - t, 3)) * power * 0.5;
        float fade = 1 - t * t;
        Vec3 p = fx.pos;
        Vec3 face = cam.subtract(p).normalize(), side = face.cross(Y).normalize(), top = side.cross(face);
        int count = 6 + 3 * Math.min(fx.combo, 6);

        switch (style) {
            case STAR -> {
                // bintang lima sudut 3D yang terlontar berputar, dengan ekor cahaya
                star3d(p.add(face.scale(0.2)), side, top, face, 0.34 * power * Math.sin(Math.PI * Math.min(1, t * 1.4)),
                        t * 3, 0xFFFFE070, plasma);
                for (int i = 0; i < count; i++) {
                    double a = i * 2.39996;
                    Vec3 dir = side.scale(Math.cos(a)).add(top.scale(Math.sin(a))).add(face.scale(Math.sin(i * 7) * 0.4));
                    Vec3 at = p.add(dir.scale(out * 1.5));
                    star3d(at, side, top, face, 0.11 * fade, t * 9 + i, i % 2 == 0 ? style.color : 0xFFFFA030, plasma);
                    glow.tube(p.add(dir.scale(out * 0.7)), at, 0.002, 0.03 * fade, 0x00FFD860, alpha(0xC0FFD860, fade));
                }
                glow.ring(p, side, top, out * 1.5, out * 1.65, 0, Math.PI * 2, 32, alpha(style.color, fade), 0x00FFD860);
            }
            case BOLT -> {
                // sambaran dari atas dengan cabang, lalu listrik merambat di sekitar target
                if (t < 0.7 && (int) (t * 16) % 3 != 2) {
                    Vec3 sky = p.add(0, 1.8, 0), prev = sky;
                    for (int j = 1; j <= 8; j++) {
                        double jag = j == 8 ? 0 : Math.sin(j * 29 + (int) (t * 16) * 7 + fx.start) * 0.22;
                        Vec3 next = sky.lerp(p, j / 8.0).add(side.scale(jag));
                        solid.flesh(prev, next, 0.03, 0.022, 0xFFFFFFFF);
                        glow.tube(prev, next, 0.1, 0.08, 0x909060FF, 0x909060FF);
                        if (j % 2 == 0) {
                            Vec3 fork = next.add(side.scale(j % 4 == 0 ? 0.35 : -0.35)).add(0, -0.25, 0);
                            solid.flesh(next, fork, 0.015, 0.001, 0xFFD0C0FF);
                        }
                        prev = next;
                    }
                }
                for (int i = 0; i < count; i++) {
                    double a = i * 2.39996 + t * 5;
                    Vec3 prev = p.add(Math.cos(a) * 0.35, Math.sin(i * 3) * 0.5, Math.sin(a) * 0.35);
                    for (int j = 1; j <= 3; j++) {
                        Vec3 next = prev.add(Math.sin(i * 13 + j * 5 + (int) (t * 20)) * 0.13 * power,
                                Math.cos(i * 7 + j * 11 + (int) (t * 20)) * 0.13 * power,
                                Math.sin(i * 5 + j * 17) * 0.1);
                        solid.flesh(prev, next, 0.012 * fade, 0.008 * fade, 0xFFC8B0FF);
                        prev = next;
                    }
                }
                glow.ball(p, 0.3 * power * fade, 8, 12, 0, alpha(0x80A890FF, fade));
            }
            case SHARD -> {
                // kristal bersegi enam pecah dan jatuh berputar
                for (int i = 0; i < count + 4; i++) {
                    double a = i * 2.39996, h = Math.sin(i * 5.7);
                    Vec3 dir = new Vec3(Math.cos(a), h, Math.sin(a)).normalize();
                    Vec3 at = p.add(dir.scale(out * (0.8 + (i % 3) * 0.35))).add(0, -t * t * 0.7, 0);
                    Vec3 axis = new Vec3(Math.cos(t * 7 + i), Math.sin(t * 5 + i * 2), Math.sin(t * 6 + i)).normalize();
                    double len = (0.08 + (i % 4) * 0.035) * power * fade;
                    gem(at, axis, len, len * 0.38, i % 2 == 0 ? style.color : 0xFFB080FF, solid);
                }
                gem(p, Y, 0.45 * power * Math.max(0, 1 - t * 3), 0.17 * Math.max(0, 1 - t * 3), style.color, solid);
            }
            case VOID -> {
                // lubang hitam mini: inti gelap, cincin foton, piringan gas, serpihan tersedot
                double r = 0.23 * power * Math.sin(Math.PI * t);
                solid.ball(p, r, 12, 18, 0, 0xFF000000);
                streak.torus(p, side, top, r * 1.12, 0.018 * fade, 0xFFFFE8F0);
                Vec3 tilt = top.scale(0.3).add(face.scale(0.95)).normalize();
                int[] gas = {0xFFFFD0A0, 0xFFFF60A0, 0xE0A040E0, 0x905030C0};
                for (int i = 0; i < 4; i++) {
                    streak.torus(p, side, tilt, r * (1.6 + i * 0.45), 0.05 * fade * (1 - i * 0.18), gas[i]);
                }
                for (int i = 0; i < count * 2; i++) {
                    double life = (t * 1.6 + i * 0.137) % 1, d = (1 - life) * power * 0.9, a = i * 2.4 + life * 8;
                    Vec3 at = p.add(side.scale(Math.cos(a) * d)).add(tilt.scale(Math.sin(a) * d));
                    gem(at, p.subtract(at).normalize(), 0.06 * fade * (0.4 + life), 0.012, 0xFFFF80C0, plasma);
                }
            }
            case ALIEN -> {
                // piring terbang mini menembakkan sinar, cincin bernode, kepala alien
                Vec3 ufo = p.add(0, 0.95 + t * 0.2, 0);
                metal.lathe(ufo, new double[][] {{0.02, -0.06}, {0.17, -0.04}, {0.36 * power, 0}, {0.16, 0.06},
                        {0.02, 0.07}}, 20, t * 4, 0xFFC0CCE0);
                solid.ball(ufo.add(0, 0.11, 0), 0.085, 7, 10, 0, 0xFF7CDB5A);
                for (int e = -1; e <= 1; e += 2) {
                    solid.ball(ufo.add(0, 0.12, 0).add(face.scale(0.075)).add(side.scale(e * 0.035)),
                            0.028, 5, 8, 0, 0xFF050508);
                }
                glow.tube(p.add(0, -0.4, 0), ufo, 0.3 * power * fade, 0.08, alpha(0x308CFF50, fade), alpha(0xB0C8FF90, fade));
                for (int i = 0; i < Math.min(fx.combo, 4) + 2; i++) {
                    double h = (t * 1.5 + i * 0.22) % 1, r = (0.5 - h * 0.25) * power;
                    Vec3 c = p.add(0, -0.4 + h * 1.2, 0);
                    solid.torus(c, X, Z, r, 0.012 * fade, style.color);
                    for (int n = 0; n < 6; n++) {
                        double a = n * Math.PI / 3 + t * 6 + i;
                        gem(c.add(Math.cos(a) * r, 0, Math.sin(a) * r), Y, 0.05 * fade, 0.022 * fade, 0xFF40FFD0, plasma);
                    }
                }
            }
        }
        // di samping target (kanan layar), meloncat lalu melayang naik seperti angka damage MMORPG
        Vec3 right = side.scale(-1);
        double pop = Math.max(0, 1 - t * 5), hop = Math.sin(Math.min(1, t * 2.5) * Math.PI) * 0.18;
        double size = 0.15 * (1 + 0.8 * pop) * Math.min(power, 1.7);
        Vec3 at = p.add(right.scale(0.9 + 0.2 * out)).add(0, 0.1 + hop + t * 0.35, 0).add(face.scale(0.35));
        int level = Math.min(fx.combo, 10) - 1;
        String[] words = {"GOOD", "GREAT", "TRIPLE", "SUPER", "PERFECT", "AMAZING", "EPIC", "INSANE", "LEGEND", "GODLIKE"};
        int[] tones = {0xFFFFA020, 0xFFFFD830, 0xFF40FF50, 0xFF30FFC0, 0xFF30D8FF, 0xFF5080FF, 0xFF9060FF, 0xFFD050FF, 0xFFFF40A0, 0xFFFF3040};
        Vec3 lean = top.add(right.scale(0.18));
        // makin tinggi tahap: tulisan membesar, bergetar, dan ada semburan di belakangnya
        size *= 1 + level * 0.045;
        if (level >= 6) at = at.add(right.scale(Math.sin(t * 90) * 0.025 * (1 - t)));
        Vec3 behind = at.subtract(face.scale(0.12)).add(top.scale(size * 0.6));
        for (int i = 0; i < (level < 2 ? 0 : level * 2); i++) {
            double a = i * Math.PI / level + t * (i % 2 == 0 ? 2 : -2);
            Vec3 dir = right.scale(Math.cos(a) * 1.5).add(top.scale(Math.sin(a)));
            glow.tube(behind.add(dir.scale(size * 2.6)), behind.add(dir.scale(size * (3.4 + (i % 3) + level * 0.15))),
                    size * 0.16 * fade, 0.001, alpha(tones[level], fade), alpha(tones[level], 0));
        }
        text(words[level], at.add(top.scale(size * 1.7)), right, lean, face, size * (0.62 + level * 0.015), fade, tones[level], solid, glow);
        text("x" + Math.min(fx.combo, 99), at.add(top.scale(-size * 0.5)), right, lean, face, size, fade,
                tones[level], solid, glow);
        for (int i = 0; i < 5; i++) {
            double ang = i * 1.256 + t * 4;
            Vec3 spark = at.add(right.scale(Math.cos(ang) * size * 4)).add(top.scale(Math.sin(ang) * size * 2.4));
            plasma.ball(spark, size * 0.22 * fade, 2, 4, ang, style.color);
        }
    }

    /** Bintang lima sudut bervolume: muka depan-belakang mengerucut ke tengah. */
    private static void star3d(Vec3 c, Vec3 right, Vec3 up, Vec3 face, double size, double rot, int color, Pen pen) {
        Vec3[] rim = new Vec3[10];
        for (int i = 0; i < 10; i++) {
            double a = rot + i * Math.PI / 5, r = i % 2 == 0 ? size : size * 0.42;
            rim[i] = c.add(right.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r));
        }
        for (int side = -1; side <= 1; side += 2) {
            Vec3 tip = c.add(face.scale(side * size * 0.35));
            for (int i = 0; i < 10; i++) {
                // warna selang-seling supaya seginya terlihat
                int lit = i % 2 == 0 ? color : 0xFF000000 | ((color & 0x00FEFEFE) >> 1);
                pen.quad(tip, tip, rim[(i + 1) % 10], rim[i], lit, lit);
            }
        }
    }

    /** Kristal bersegi enam dengan dua ujung runcing. */
    private static void gem(Vec3 c, Vec3 axis, double len, double radius, int color, Pen pen) {
        if (len < 0.004) return;
        Vec3 u = axis.cross(Math.abs(axis.y) > 0.9 ? X : Y).normalize(), v = axis.cross(u);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3, b = (i + 1) * Math.PI / 3;
            Vec3 p = c.add(u.scale(Math.cos(a) * radius)).add(v.scale(Math.sin(a) * radius));
            Vec3 q = c.add(u.scale(Math.cos(b) * radius)).add(v.scale(Math.sin(b) * radius));
            int dark = 0xFF000000 | ((color & 0x00FEFEFE) >> 1);
            Vec3 top = c.add(axis.scale(len)), bottom = c.subtract(axis.scale(len));
            pen.quad(top, top, q, p, i % 2 == 0 ? 0xFFFFFFFF : color, i % 2 == 0 ? color : dark);
            pen.quad(bottom, bottom, p, q, dark, i % 2 == 0 ? dark : color);
        }
    }

    /** Tulisan combo ber-ekstrusi: garis luar gelap, badan tebal berlapis, muka berwarna, dan kilap. */
    private static void text(String value, Vec3 center, Vec3 right, Vec3 up, Vec3 face, double size, float fade,
            int color, Pen solid, Pen glow) {
        // tiap goresan: x,y pada kisi lebar 1, tinggi -1..1
        Map<Character, String> glyphs = new HashMap<>();
        glyphs.put('0', ".25,1 .75,1 1,.7 1,-.7 .75,-1 .25,-1 0,-.7 0,.7 .25,1");
        glyphs.put('1', ".15,.6 .6,1 .6,-1");
        glyphs.put('2', "0,1 .75,1 1,.7 1,.25 .75,0 .25,0 0,-.25 0,-1 1,-1");
        glyphs.put('3', "0,1 .75,1 1,.7 1,.25 .75,0 1,-.25 1,-.7 .75,-1 0,-1");
        glyphs.put('4', "0,1 0,0 1,0|1,1 1,-1");
        glyphs.put('5', "1,1 0,1 0,0 .75,0 1,-.3 1,-.7 .75,-1 0,-1");
        glyphs.put('6', "1,1 .25,1 0,.7 0,-.7 .25,-1 .75,-1 1,-.7 1,-.25 .75,0 0,0");
        glyphs.put('7', "0,1 1,1 1,.6 .35,-1");
        glyphs.put('8', ".25,1 .75,1 1,.7 .75,0 1,-.7 .75,-1 .25,-1 0,-.7 .25,0 0,.7 .25,1|.25,0 .75,0");
        glyphs.put('9', "1,0 .25,0 0,.25 0,.7 .25,1 .75,1 1,.7 1,-.7 .75,-1 0,-1");
        glyphs.put('x', "0,-1 .9,.1|.16,.1 .74,-1");
        glyphs.put('B', "0,-1 0,1 .75,1 1,.7 1,.25 .75,0 0,0|.75,0 1,-.25 1,-.7 .75,-1 0,-1");
        glyphs.put('C', "1,1 .25,1 0,.7 0,-.7 .25,-1 1,-1");
        glyphs.put('D', "0,-1 0,1 .65,1 1,.6 1,-.6 .65,-1 0,-1");
        glyphs.put('E', "1,1 0,1 0,-1 1,-1|0,0 .75,0");
        glyphs.put('F', "1,1 0,1 0,-1|0,0 .75,0");
        glyphs.put('G', "1,1 .25,1 0,.7 0,-.7 .25,-1 1,-1 1,0 .55,0");
        glyphs.put('I', ".5,1 .5,-1|.2,1 .8,1|.2,-1 .8,-1");
        glyphs.put('K', "0,1 0,-1|1,1 0,0 1,-1");
        glyphs.put('L', "0,1 0,-1 1,-1");
        glyphs.put('O', ".25,1 .75,1 1,.7 1,-.7 .75,-1 .25,-1 0,-.7 0,.7 .25,1");
        glyphs.put('P', "0,-1 0,1 .75,1 1,.7 1,.25 .75,0 0,0");
        glyphs.put('R', "0,-1 0,1 .75,1 1,.7 1,.25 .75,0 0,0|.5,0 1,-1");
        glyphs.put('T', "0,1 1,1|.5,1 .5,-1");
        glyphs.put('U', "0,1 0,-.7 .25,-1 .75,-1 1,-.7 1,1");
        glyphs.put('N', "0,-1 0,1 1,-1 1,1");
        glyphs.put('A', "0,-1 0,.6 .35,1 .65,1 1,.6 1,-1|0,0 1,0");
        glyphs.put('M', "0,-1 0,1 .5,.1 1,1 1,-1");
        glyphs.put('S', "1,1 .25,1 0,.7 0,.25 .25,0 .75,0 1,-.25 1,-.7 .75,-1 0,-1");
        glyphs.put('Z', "0,1 1,1 0,-1 1,-1");
        List<double[]> strokes = new ArrayList<>();
        double x = -value.length() * 0.75;
        for (char letter : value.toCharArray()) {
            for (String line : glyphs.get(letter).split("\\|")) {
                String[] points = line.split(" ");
                for (int i = 0; i + 1 < points.length; i++) {
                    String[] from = points[i].split(","), to = points[i + 1].split(",");
                    double y1 = Double.parseDouble(from[1]), y2 = Double.parseDouble(to[1]);
                    // 0.18 = kemiringan huruf
                    strokes.add(new double[] {x + Double.parseDouble(from[0]) + y1 * 0.18, y1,
                            x + Double.parseDouble(to[0]) + y2 * 0.18, y2});
                }
            }
            x += 1.5;
        }
        double thick = size * 0.13 * fade;
        int dark = 0xFF000000 | ((color & 0x00FEFEFE) >> 1);
        for (double[] k : strokes) {
            Vec3 from = center.add(right.scale(k[0] * size)).add(up.scale(k[1] * size));
            Vec3 to = center.add(right.scale(k[2] * size)).add(up.scale(k[3] * size));
            Vec3 back = face.scale(-thick * 4);
            solid.flesh(from.add(back), to.add(back), thick * 1.7, thick * 1.7, 0xFF160820);
            for (int layer = 3; layer >= 1; layer--) {
                Vec3 depth = face.scale(-thick * layer * 0.9);
                solid.flesh(from.add(depth), to.add(depth), thick * 1.15, thick * 1.15, dark);
            }
            plasma.flesh(from, to, thick, thick, color);
            solid.box(from, thick * 1.7, thick * 1.7, thick * 1.7, color);
            solid.box(to, thick * 1.7, thick * 1.7, thick * 1.7, color);
            Vec3 shine = face.scale(thick * 1.05).add(up.scale(thick * 0.35));
            glow.tube(from.add(shine), to.add(shine), thick * 0.22, thick * 0.22, 0xD0FFFFFF, 0xD0FFFFFF);
        }
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("nebulaclient", "textures/fx/" + name + ".png");
    }

    private static void drawKill(KillFx k, float age, float t, float fade, Vec3 cam, Pen glow, Pen solid) {
        Vec3 base = k.pos.add(0, 0.05, 0), mid = k.pos.add(0, 1.1, 0);
        double grow = Math.min(1, age / 8.0), spin = age * 0.18, full = Math.PI * 2;
        Vec3 side = cam.subtract(mid).normalize().cross(Y).normalize();
        Vec3 top = side.cross(cam.subtract(mid).normalize());

        switch (k.type) {
            case BLACK_HOLE -> {
                double suck = Math.min(1, age / 45.0), far = 1 - suck * suck;
                if (age < 45) {
                    double a = age * 0.12 + suck * suck * 9;
                    Vec3 at = mid.add(Math.cos(a) * 1.5 * far, -0.6 * far, Math.sin(a) * 1.5 * far);
                    Vec3 toHole = mid.subtract(at).normalize();
                    Vec3 up = Y.lerp(toHole, suck).normalize();
                    // spageti: badan memanjang ke arah lubang hitam
                }
                int[] gas = {0xFFFFE0B0, 0xFFFF9050, 0xE0E0508A, 0xC0A040E0, 0x906040D0};
                for (int i = 0; i < 5; i++) {
                    streak.torus(mid, X, Z.add(0, 0.28, 0).normalize(), (0.85 + i * 0.3) * grow * fade,
                            0.15 - i * 0.02, gas[i]);
                }
                streak.torus(mid, side, top, 0.62 * grow * fade, 0.04, 0xFFFFE8C0);
                double r = 0.5 * grow * fade;
                solid.ring(mid, side, top, 0, r, 0, full, 40, 0xFF000000, 0xFF000000);
                glow.ring(mid, side, top, r, r * 1.08, 0, full, 48, alpha(0xFFFFF4E0, fade), alpha(0xFFFFB060, fade));
                glow.ring(mid, side, top, r * 1.08, r * 1.7, 0, full, 48, alpha(0x90C060FF, fade), 0x004020A0);
                Vec3 tilt = Z.add(0, 0.28, 0).normalize();
                int[] band = {0xFFFFE8C0, 0xE0FF9A50, 0xC0FF4FA0, 0x90A040FF, 0x605030FF, 0x303040C0};
                for (int i = 0; i < 5; i++) {
                    double from = spin * (6 - i) * 0.5 + i * 1.7;
                    glow.ring(mid, X, tilt, r * (1.25 + i * 0.4), r * (1.65 + i * 0.4), 0, full, 48,
                            alpha(band[i], fade * 0.5f), alpha(band[i + 1], fade * 0.5f));
                    glow.ring(mid, X, tilt, r * (1.4 + i * 0.4), r * (1.5 + i * 0.4), from, from + 2.2, 20,
                            alpha(0xFFFFFFFF, fade), alpha(band[i], fade));
                }
                for (int side2 = -1; side2 <= 1; side2 += 2) {
                    glow.tube(mid.add(0, side2 * r, 0), mid.add(0, side2 * (r + 2.2 * grow), 0), 0.05, 0.28,
                            alpha(0xD0B0D0FF, fade), 0x004060FF);
                }
                for (int i = 0; i < 18; i++) {
                    double life = (age * 0.025 + i * 0.137) % 1, d = 2.6 * (1 - life), a = i * 2.4 + life * 7;
                    Vec3 rock = mid.add(Math.cos(a) * d, Math.sin(i * 5) * d * 0.3, Math.sin(a) * d);
                    stone.ball(rock, 0.15 * (1 - life * 0.6) * fade, 4, 5, a * 2, 0xFF8A6A9A);
                }
            }
            case ABDUCTION -> {
                double fly = Math.max(0, (age - 62) / 18.0), lift = Math.max(0, Math.min(1, (age - 10) / 48.0));
                Vec3 u = k.pos.add(0, 3.6 + Math.sin(age * 0.2) * 0.1 + (1 - grow) * 3 + fly * fly * 9, 0);
                if (age < 58) {
                    Vec3 right = new Vec3(Math.cos(age * 0.08), 0, Math.sin(age * 0.08));
                    Vec3 up = Y.add(right.scale(Math.sin(age * 0.15) * 0.35 * lift)).normalize();
                }
                solid.torus(u, X, Z, 1.52, 0.08, 0xFF5A6488);
                glow.tube(base, u, 1.15 * grow, 0.45, alpha(0x208CFF6A, fade), alpha(0x90C8FFB0, fade));
                glow.tube(base, u, 0.6 * grow, 0.2, alpha(0x188CFF6A, fade), alpha(0x70FFFFFF, fade));
                // lambung piring: profil {radius, tinggi} diputar
                metal.lathe(u, new double[][] {{0.05, -0.28}, {0.45, -0.24}, {0.6, -0.14}, {1.5, -0.04},
                        {1.55, 0.03}, {1.45, 0.08}, {0.75, 0.24}, {0.55, 0.3}}, 28, spin * 0.3, 0xFF9AA8C0);
                solid.ring(u.add(0, 0.085, 0), X, Z, 1.0, 1.15, 0, full, 28, 0xFF3A4260, 0xFF3A4260);
                // alien di dalam kubah
                solid.ball(u.add(0, 0.38, 0), 0.13, 6, 10, 0, 0xFF5FBF4A);
                solid.ball(u.add(0, 0.6, 0), 0.22, 8, 12, 0, 0xFF7CDB5A);
                Vec3 front = cam.subtract(u).multiply(1, 0, 1).normalize(), lr = front.cross(Y);
                for (int e = -1; e <= 1; e += 2) {
                    solid.ball(u.add(0, 0.62, 0).add(front.scale(0.19)).add(lr.scale(e * 0.09)), 0.065, 5, 8, 0, 0xFF050508);
                }
                glow.lathe(u.add(0, 0.28, 0), new double[][] {{0.6, 0}, {0.54, 0.25}, {0.38, 0.46}, {0.18, 0.57},
                        {0.01, 0.6}}, 24, 0, alpha(0x5060E0FF, fade));
                glow.ball(u.add(0, -0.28, 0), 0.22, 6, 10, 0, alpha(0xD0D0FFB0, fade));
                for (int i = 0; i < 12; i++) {
                    double a = spin + i * full / 12;
                    glow.ball(u.add(Math.cos(a) * 1.5, 0.02, Math.sin(a) * 1.5), 0.075, 4, 6, 0,
                            alpha((i + (int) (age / 3)) % 2 == 0 ? 0xFFB6FF3A : 0xFF3AFFE0, fade));
                }
                for (int i = 0; i < 5; i++) {
                    double h = (age * 0.04 + i * 0.2) % 1;
                    glow.ring(k.pos.add(0, h * 3.3, 0), X, Z, 0.95 - h * 0.55, 1.02 - h * 0.55, 0, full, 32,
                            alpha(0xFF8CFF6A, fade), 0x008CFF6A);
                    solid.ball(k.pos.add(Math.cos(i * 2.5 + spin) * 0.5, h * 3.1, Math.sin(i * 2.5 + spin) * 0.5),
                            0.07, 4, 5, h * 9, 0xFF8B6A48);
                }
            }
            case SUPERNOVA -> {
                double boom = Math.max(0, (age - 14) / 31.0);
                if (age < 14) {
                    double charge = age / 14.0;
                    Vec3 right = new Vec3(Math.cos(age * 0.6), 0, Math.sin(age * 0.6));
                    glow.ball(mid, 1.2 * (1 - charge), 10, 16, spin, alpha(0x90FFD080, (float) charge));
                } else {
                    solid.torus(mid, X, Z, 3.2 * (1 - Math.pow(1 - boom, 3)), 0.14 * (1 - boom), 0xFFFF8A40);
                double r = 4 * (1 - Math.pow(1 - boom, 3));
                plasma.ball(mid, 0.75 * (1 - boom), 10, 16, spin, 0xFFFFB040);
                    solid.torus(mid, X, Y, 2.5 * (1 - Math.pow(1 - boom, 3)), 0.09 * (1 - boom), 0xFFFFD090);
                    glow.ball(mid, 3.0 * boom, 10, 16, -spin * 0.1, alpha(0x30A040E0, (float) (1 - boom)));
                glow.ball(mid, 0.8 * (1 - boom), 10, 16, 0, alpha(0x90FFB040, (float) (1 - boom)));
                glow.ball(mid, r * 0.55, 10, 18, spin * 0.2, alpha(0x40FF5A2F, (float) (1 - boom)));
                for (Vec3[] p : new Vec3[][] {{X, Z}, {X, Y}, {Z, Y}}) {
                    glow.ring(mid, p[0], p[1], r * 0.82, r, 0, full, 48, 0x00FF7A2F, alpha(0xFFFFE9B0, (float) (1 - boom)));
                }
                for (int i = 0; i < 26; i++) {
                    double y = 1 - 2 * (i + 0.5) / 26, h = Math.sqrt(1 - y * y), a = i * 2.39996;
                    Vec3 dir = new Vec3(Math.cos(a) * h, y, Math.sin(a) * h);
                    Vec3 rock = mid.add(dir.scale(r * (0.6 + (i % 5) * 0.1)));
                    stone.ball(rock, 0.19 * (1 - boom), 4, 5, age * 0.4 + i, i % 3 == 0 ? 0xFFFF8A40 : 0xFF6A5060);
                    glow.tube(rock.subtract(dir.scale(0.8 * (1 - boom))), rock, 0.005, 0.07,
                            0x00FF6020, alpha(0xC0FFC060, (float) (1 - boom)));
                }
            }
            }
            case GALAXY -> {
                double inward = Math.min(1, age / 35.0);
                if (age < 35) {
                    double a = age * 0.25;
                    Vec3 right = new Vec3(Math.cos(a * 2), 0, Math.sin(a * 2));
                }
                for (int i = 0; i < 3; i++) {
                    solid.torus(mid, X, Z.add(0, Math.sin(spin * 0.3 + i * 2.1) * 0.6, 0).normalize(),
                            (0.9 + i * 0.65) * grow * fade, 0.018, 0xFF6050A0);
                }
                plasma.ball(mid, 0.3 * grow * fade, 10, 14, spin, 0xFFFFF2C0);
                glow.ball(mid, 0.38 * grow * fade, 10, 14, 0, alpha(0x70FFC070, fade));
                for (int arm = 0; arm < 4; arm++) {
                    for (int i = 0; i < 110; i++) {
                        double d = i / 110.0, a = arm * full / 4 + d * 4.5 - spin * 0.7 + Math.sin(i * 7.3) * 0.18;
                        Vec3 p = mid.add(Math.cos(a) * d * 2.5 * grow, Math.sin(i * 3.7) * 0.14 * (1 - d),
                                Math.sin(a) * d * 2.5 * grow);
                        glow.star(p, cam, 0.03 + 0.07 * Math.abs(Math.sin(i * 12.9)) * (1 - d * 0.5),
                                alpha(i < 36 ? 0xFFFFD0F0 : i < 72 ? 0xFFB070FF : 0xFF40B8FF, fade));
                    }
                }
                int[] planet = {0xFFD0785A, 0xFF4A90E0, 0xFFE0C080};
                for (int i = 0; i < 3; i++) {
                    double a = spin * (0.9 - i * 0.2) + i * 2.1, d = (0.9 + i * 0.65) * grow;
                    Vec3 p = mid.add(Math.cos(a) * d, Math.sin(a + i) * 0.35, Math.sin(a) * d);
                    stone.ball(p, (0.17 + i * 0.05) * fade, 8, 12, spin, planet[i]);
                    if (i == 2) {
                        glow.ring(p, X, Z.add(0, 0.4, 0).normalize(), 0.27, 0.4, 0, full, 24,
                                alpha(0xC0FFE0A0, fade), alpha(0x40C09060, fade));
                    }
                }
            }
            case THUNDER -> {
                Vec3 sky = k.pos.add(0, 4.6, 0);
                for (int i = 0; i < 16; i++) {
                    double a = i * 2.4 + spin * 0.1, d = (i % 4) * 0.42;
                    solid.ball(sky.add(Math.cos(a) * d, Math.sin(i * 7) * 0.18, Math.sin(a) * d),
                            (0.55 - d * 0.18) * grow * fade, 6, 10, i, i % 2 == 0 ? 0xFF2A2048 : 0xFF463868);
                }
                if (age > 8 && age < 42 && (int) (age / 3) % 3 != 2) {
                    int seed = (int) (age / 3);
                    for (int n = 0; n < 3; n++) {
                        Vec3 prev = sky.add((n - 1) * 0.6, -0.2, 0);
                        for (int j = 1; j <= 9; j++) {
                            double d = j / 9.0, jag = j == 9 ? 0 : 0.35;
                            Vec3 next = sky.lerp(mid, d).add(Math.sin(seed * 31 + j * 13 + n * 7) * jag, 0,
                                    Math.cos(seed * 17 + j * 29 + n * 3) * jag);
                            solid.flesh(prev, next, 0.045, 0.035, 0xFFF4F0FF);
                            glow.tube(prev, next, 0.16, 0.14, 0x708A60FF, 0x708A60FF);
                            if (j % 3 == 0) {
                                glow.tube(next, next.add(Math.sin(j + seed) * 0.8, -0.5, Math.cos(j * n) * 0.8),
                                        0.05, 0.002, 0xC0B0A0FF, 0x00B0A0FF);
                            }
                            prev = next;
                        }
                    }
                    glow.ball(mid, 0.55, 8, 12, spin, 0x508AC0FF);
                    for (int i = 0; i < 2; i++) {
                        double r = (age % 3 + i * 1.5) * 0.5;
                        solid.torus(base, X, Z, r, 0.035, 0xFFA890FF);
                    }
                }
            }
            case METEOR -> {
                if (age < 20) {
                    double f = age / 20.0;
                    Vec3 rock = k.pos.add(new Vec3(4, 7, 0).scale(1 - f * f)).add(0, 0.5, 0);
                    solid.ball(rock, 0.65, 5, 8, age * 0.4, 0xFF6A4038);
                    for (int i = 0; i < 14; i++) {
                        Vec3 tail = rock.add(0.16 * i, 0.28 * i, Math.sin(i + age) * 0.08);
                        glow.ball(tail, 0.75 - i * 0.045, 6, 9, i, alpha(i < 5 ? 0xC0FFD060 : 0x80FF5020, 1 - i / 14f));
                    }
                } else {
                    double f = Math.min(1, (age - 20) / 25.0), out = 1 - Math.pow(1 - f, 3);
                    solid.torus(base, X, Z, 1.3, 0.22 * fade, 0xFF4A3028);
                    glow.torus(base, X, Z, 0.4 + out * 3.5, 0.12 * (1 - f), 0xC0FF8030);
                    glow.ball(mid, out * 1.8, 10, 16, 0, alpha(0x90FFA040, (float) (1 - f)));
                    for (int i = 0; i < 30; i++) {
                        double a = i * 2.4, d = out * (1 + (i % 5) * 0.5);
                        Vec3 bit = k.pos.add(Math.cos(a) * d, Math.sin(f * Math.PI) * (0.5 + i % 4 * 0.5), Math.sin(a) * d);
                        solid.box(bit, 0.18 * fade, 0.14 * fade, 0.18 * fade, i % 3 == 0 ? 0xFFFF8030 : 0xFF5A4038);
                    }
                }
            }
            case CRYSTAL -> {
                double rise = Math.min(1, age / 22.0), boom = Math.max(0, (age - 55) / 15.0);
                for (int i = 0; i < 18; i++) {
                    double a = i * full / 9 + (i / 9) * 0.35, far = i < 9 ? 1.15 : 0.75;
                    Vec3 foot = k.pos.add(Math.cos(a) * far, 0, Math.sin(a) * far);
                    double high = (i < 9 ? 2.3 : 1.2) * rise * (0.75 + 0.25 * Math.sin(i * 5));
                    Vec3 tip = foot.add(-Math.cos(a) * far * 0.65, high, -Math.sin(a) * far * 0.65);
                    Vec3 fly = new Vec3(Math.cos(a), 0.8, Math.sin(a)).scale(boom * 3);
                    Vec3 waist = foot.lerp(tip, 0.65);
                    int color = i % 2 == 0 ? 0xFF8A4AE0 : 0xFF40C0D8;
                    solid.flesh(foot.add(fly), waist.add(fly), 0.12 * (1 - boom), 0.2 * (1 - boom), color);
                    solid.flesh(waist.add(fly), tip.add(fly), 0.2 * (1 - boom), 0.001, color);
                }
                solid.torus(base, X, Z, 1.35 * rise, 0.04 * fade, 0xFFB070FF);
                glow.ball(mid, 0.9 * rise * (1 - boom), 10, 16, spin * 0.2, 0x3070E0FF);
            }
            case SERPENT -> {
                double rise = Math.min(1, age / 40.0), down = Math.max(0, (age - 45) / 20.0);
                Vec3 prev = null;
                for (int j = 0; j <= 60; j++) {
                    double d = j / 60.0 * rise, a = d * full * 3 + spin * 0.6;
                    double r = (1.25 - 0.55 * d) * (1 - 0.5 * down);
                    Vec3 next = k.pos.add(Math.cos(a) * r, d * 2.8 * (1 - down * down), Math.sin(a) * r);
                    if (prev != null) {
                        double thick = (0.06 + 0.2 * j / 60.0) * fade;
                        solid.flesh(prev, next, thick, thick, j % 4 < 2 ? 0xFF3A2080 : 0xFF6030B0);
                        if (j % 3 == 0) {
                            solid.flesh(next, next.add(0, thick * 2.6, 0), thick * 0.4, 0.001, 0xFF40E0D0);
                        }
                    }
                    prev = next;
                }
                if (prev != null) {
                    Vec3 ahead = k.pos.add(0, prev.y - k.pos.y, 0).subtract(prev).normalize();
                    Vec3 across = ahead.cross(Y).normalize();
                    solid.ball(prev, 0.34 * fade, 8, 12, 0, 0xFF5028A0);
                    solid.flesh(prev, prev.add(ahead.scale(0.6)).add(0, 0.14, 0), 0.24 * fade, 0.07 * fade, 0xFF6030B0);
                    solid.flesh(prev, prev.add(ahead.scale(0.5)).add(0, -0.3, 0), 0.16 * fade, 0.04 * fade, 0xFF281458);
                    for (int e = -1; e <= 1; e += 2) {
                        Vec3 eye = prev.add(ahead.scale(0.22)).add(across.scale(e * 0.24)).add(0, 0.16, 0);
                        solid.ball(eye, 0.09 * fade, 6, 8, 0, 0xFF60FFE0);
                        solid.flesh(eye, eye.subtract(ahead.scale(0.5)).add(0, 0.45, 0), 0.07 * fade, 0.001, 0xFFE8E0FF);
                    }
                }
                glow.torus(base, X, Z, 1.4 * grow, 0.06 * fade, 0xB08050FF);
            }
            case ZEUS -> {
                Vec3 sky = k.pos.add(0, 14, 0);
                boolean flash = age < 6 || (age >= 9 && age < 15) || (age >= 22 && age < 30);
                if (flash) {
                    int seed = (int) (age / 2);
                    Vec3 prev = sky;
                    for (int j = 1; j <= 18; j++) {
                        double d = j / 18.0, jag = j == 18 ? 0 : 0.75 * (1 - d * 0.5);
                        Vec3 next = sky.lerp(k.pos, d).add(Math.sin(seed * 31 + j * 13) * jag, 0,
                                Math.cos(seed * 17 + j * 29) * jag);
                        glow.tube(prev, next, 0.07, 0.06, 0xFFFFFFFF, 0xFFFFFFFF);
                        glow.tube(prev, next, 0.2, 0.18, 0x90A8D0FF, 0x90A8D0FF);
                        glow.tube(prev, next, 0.48, 0.44, 0x306080FF, 0x306080FF);
                        if (j % 3 == 0) {
                            Vec3 fork = next;
                            for (int f = 1; f <= 4; f++) {
                                Vec3 tip = fork.add(Math.sin(j + f * 7 + seed) * 0.6, -0.45, Math.cos(j * 3 + f * 5) * 0.6);
                                glow.tube(fork, tip, 0.04 / f, 0.03 / f, 0xFFD8E8FF, 0xC090B0FF);
                                fork = tip;
                            }
                        }
                        prev = next;
                    }
                    glow.ball(mid, 0.9, 10, 16, spin, 0x60B0D0FF);
                }
                // arus di tanah dan bekas hangus
                solid.ring(base, X, Z, 0, 1.2 * grow, 0, full, 32, alpha(0xF0080608, fade), 0x00080608);
                for (int i = 0; i < 12; i++) {
                    Vec3 prev = base;
                    for (int j = 1; j <= 7; j++) {
                        double a = i * full / 12 + Math.sin(i * 9 + j * 5 + (int) (age / 3)) * 0.45;
                        Vec3 next = base.add(Math.cos(a) * j * 0.42 * grow, 0.02, Math.sin(a) * j * 0.42 * grow);
                        glow.tube(prev, next, 0.03 * fade, 0.018 * fade, 0xFFC8E0FF, 0x808090FF);
                        prev = next;
                    }
                }
                for (int i = 0; i < 24; i++) {
                    double life = (age * 0.06 + i * 0.137) % 1, a = i * 2.4;
                    Vec3 bit = k.pos.add(Math.cos(a) * life * 2.2, Math.sin(life * Math.PI) * (0.6 + i % 3 * 0.5),
                            Math.sin(a) * life * 2.2);
                    solid.box(bit, 0.09 * fade, 0.09 * fade, 0.09 * fade, i % 3 == 0 ? 0xFFB0D8FF : 0xFF282020);
                }
            }
            case DARK_PORTAL -> {
                // tahap: buka (0-15), tentakel keluar (12-28), melilit (28-45), seret (45-70), pecah (70-90)
                double open = Math.max(0, Math.min(1, Math.min(age / 15.0, (90 - age) / 10.0)));
                double peek = Math.max(0, Math.min(1, (age - 8) / 14.0)), strike = Math.max(0, Math.min(1, (age - 24) / 5.0));
                double reach = peek * (0.6 + 0.4 * strike);
                double coil = Math.max(0, Math.min(1, (age - 28) / 17.0));
                double drag = Math.max(0, Math.min(1, (age - 45) / 25.0));
                double pull = drag * drag;
                Vec3 across = k.dir.cross(Y);
                Vec3 gate = k.pos.add(k.dir.scale(2.6)).add(0, 1.5, 0);
                double r = 1.4 * open;
                solid.ring(gate, across, Y, 0, r, 0, full, 40, 0xFF000000, 0xF0300008);
                glow.ring(gate, across, Y, r, r * 1.15, 0, full, 48, alpha(0xFFFF2040, (float) open), 0x00FF0040);
                for (int i = 0; i < 22; i++) {
                    double a = i * full / 22 + spin * 0.2;
                    Vec3 out = across.scale(Math.cos(a)).add(Y.scale(Math.sin(a)));
                    stone.box(gate.add(out.scale(r * 1.05)), 0.24 * open, 0.24 * open, 0.24 * open,
                            i % 2 == 0 ? 0xFF3A1020 : 0xFF801830);
                    Vec3 bolt = gate.add(out.scale(r * (1.5 + 0.25 * Math.sin(age * 1.9 + i * 5))));
                    glow.tube(gate.add(out.scale(r)), bolt, 0.035, 0.002, 0xFFFF3050, 0x00FF0040);
                }
                // retakan tanah di bawah portal
                Vec3 floor = k.pos.add(k.dir.scale(2.4)).add(0, 0.03, 0);
                for (int i = 0; i < 9; i++) {
                    Vec3 prev = floor;
                    for (int j = 1; j <= 5; j++) {
                        double a = i * 0.7 + Math.sin(i * 9 + j * 5) * 0.5;
                        Vec3 next = floor.add(Math.cos(a) * j * 0.38 * open, 0, Math.sin(a) * j * 0.38 * open);
                        glow.tube(prev, next, 0.04 * (1 - j / 7.0), 0.03 * (1 - j / 7.0), 0xFFFF2858, 0xC0FF2858);
                        prev = next;
                    }
                }
                // dua tentakel samping menggeliat
                for (int e = -1; e <= 1; e += 2) {
                    Vec3 prev = gate.add(across.scale(e * 0.6)).add(0, -0.6, 0);
                    for (int j = 1; j <= 18; j++) {
                        double d = j / 18.0;
                        Vec3 next = gate.add(across.scale(e * (0.6 + Math.sin(d * 2.6) * 1.3)))
                                .add(k.dir.scale(-d * 1.8 * peek))
                                .add(0, -0.6 + d * 1.6 + Math.sin(age * 0.2 + d * 6 + e) * 0.35 * d, 0);
                        double thick = 0.17 * (1.1 - d) * open;
                        skin.flesh(prev, next, thick * 1.08, thick, 0xFF902048);
                        prev = next;
                    }
                }
                Vec3 victim = k.pos.add(k.dir.scale(2.6 * pull)).add(0, 0.6 * coil + 0.3 * pull, 0);
                if (age < 70) {
                    double size = 1 - 0.5 * pull;
                    // tentakel utama: dari portal ke pinggang korban
                    Vec3 waist = victim.add(0, 0.9 * size, 0);
                    Vec3 prev = gate;
                    for (int j = 1; j <= 28; j++) {
                        double d = j / 28.0 * reach;
                        Vec3 idle = gate.add(k.dir.scale(-1.5)).add(across.scale(Math.sin(age * 0.18) * 0.8)).add(0, 0.9, 0);
                        Vec3 next = gate.lerp(idle.lerp(waist.add(k.dir.scale(0.45)), strike), d)
                                .add(across.scale(Math.sin(d * 7 - age * 0.25) * 0.45 * Math.sin(d * Math.PI)))
                                .add(0, Math.sin(d * Math.PI) * 0.7, 0);
                        double thick = 0.24 - 0.15 * d;
                        skin.flesh(prev, next, thick * 1.06, thick, j % 3 == 0 ? 0xFF7A1430 : 0xFFA82042);
                        solid.ball(next.add(0, -thick, 0), thick * 0.38, 4, 7, 0, 0xFFF090A0);
                        prev = next;
                    }
                    // lilitan di badan korban
                    for (int j = 1; j <= (int) (48 * coil); j++) {
                        double d = j / 48.0, a = d * full * 3 + spin * 0.3;
                        double wide = (0.48 - 0.08 * Math.sin(d * Math.PI)) * size;
                        Vec3 next = victim.add(Math.cos(a) * wide, (0.25 + d * 1.15) * size, Math.sin(a) * wide);
                        if (j > 1) skin.flesh(prev, next, 0.085 * size, 0.08 * size, j % 4 == 0 ? 0xFF7A1430 : 0xFFB82848);
                        prev = next;
                    }
                } else {
                    double boom = (age - 70) / 20.0;
                    for (int i = 0; i < 50; i++) {
                        double y = 1 - 2 * (i + 0.5) / 50, h = Math.sqrt(1 - y * y), a = i * 2.39996;
                        Vec3 p = gate.add(new Vec3(Math.cos(a) * h, y, Math.sin(a) * h).scale(boom * 2.6));
                        double c = 0.16 * (1 - boom);
                        solid.box(p, c, c, c, i % 3 == 0 ? 0xFF301020 : 0xFFE02848);
                    }
                }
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
            vertex(a, c1, 0, 0); vertex(b, c1, 1, 0); vertex(c, c2, 1, 1); vertex(d, c2, 0, 1);
            vertex(d, c2, 0, 1); vertex(c, c2, 1, 1); vertex(b, c1, 1, 0); vertex(a, c1, 0, 0);
        }

        void vertex(Vec3 p, int color, float texU, float texV) {
            ctx.consumers().getBuffer(type)
                    .addVertex(ctx.matrices().last().pose(),
                            (float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z))
                    .setColor(color)
                    .setUv(texU, texV)
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(0xF000F0)
                    .setNormal(ctx.matrices().last(), 0, 1, 0);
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

        /** Permukaan putar dari profil {radius, tinggi}, diberi bayangan per sisi. */
        void lathe(Vec3 c, double[][] profile, int segments, double rot, int color) {
            for (int i = 0; i + 1 < profile.length; i++) {
                for (int j = 0; j < segments; j++) {
                    double p = rot + j * Math.PI * 2 / segments, q = rot + (j + 1) * Math.PI * 2 / segments;
                    Vec3 a = turn(c, profile[i], p), b = turn(c, profile[i], q);
                    Vec3 d = turn(c, profile[i + 1], p), e = turn(c, profile[i + 1], q);
                    Vec3 n = b.subtract(a).add(e.subtract(d)).cross(d.subtract(a).add(e.subtract(b))).normalize();
                    // normal dihadapkan keluar dari pusat
                    Vec3 away = a.add(e).scale(0.5).subtract(c);
                    if (n.dot(away) < 0) n = n.scale(-1);
                    int lit = shade(color, n);
                    quad(a, b, e, d, lit, lit);
                }
            }
        }

        /** Bola; segmen sedikit menghasilkan bongkahan batu / kristal. */
        void ball(Vec3 c, double r, int rings, int segments, double rot, int color) {
            double[][] profile = new double[rings + 1][];
            for (int i = 0; i <= rings; i++) {
                double a = -Math.PI / 2 + Math.PI * i / rings;
                profile[i] = new double[] {Math.cos(a) * r, Math.sin(a) * r};
            }
            lathe(c, profile, segments, rot, color);
        }

        private static Vec3 turn(Vec3 c, double[] point, double angle) {
            return c.add(Math.cos(angle) * point[0], point[1], Math.sin(angle) * point[0]);
        }

        private static int shade(int argb, Vec3 n) {
            double d = Math.max(0, n.x * 0.45 + n.y * 0.8 + n.z * 0.4);
            double light = 0.35 + 0.65 * d, shine = Math.pow(Math.min(1, d), 12) * 90;
            int r = (int) Math.min(255, ((argb >> 16) & 255) * light + shine);
            int g = (int) Math.min(255, ((argb >> 8) & 255) * light + shine);
            int b = (int) Math.min(255, (argb & 255) * light + shine);
            return (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
        }

        /** Balok berbayang. */
        void box(Vec3 c, double w, double h, double d, int color) {
            Vec3[] axis = {new Vec3(w / 2, 0, 0), new Vec3(0, h / 2, 0), new Vec3(0, 0, d / 2)};
            for (int i = 0; i < 3; i++) {
                for (int sign = -1; sign <= 1; sign += 2) {
                    Vec3 n = axis[i].scale(sign), u = axis[(i + 1) % 3], v = axis[(i + 2) % 3];
                    Vec3 mid = c.add(n);
                    int lit = shade(color, n.normalize());
                    quad(mid.subtract(u).subtract(v), mid.add(u).subtract(v), mid.add(u).add(v),
                            mid.subtract(u).add(v), lit, lit);
                }
            }
        }

        /** Ruas tentakel berbayang. */
        void flesh(Vec3 a, Vec3 b, double ra, double rb, int color) {
            Vec3 dir = b.subtract(a).normalize();
            Vec3 u = dir.cross(Math.abs(dir.y) > 0.9 ? X : Y).normalize(), v = dir.cross(u);
            for (int i = 0; i < 10; i++) {
                double p = i * Math.PI / 5, q = (i + 1) * Math.PI / 5;
                Vec3 dp = u.scale(Math.cos(p)).add(v.scale(Math.sin(p)));
                Vec3 dq = u.scale(Math.cos(q)).add(v.scale(Math.sin(q)));
                int lit = shade(color, dp.add(dq).normalize());
                quad(a.add(dp.scale(ra)), a.add(dq.scale(ra)), b.add(dq.scale(rb)), b.add(dp.scale(rb)), lit, lit);
            }
        }

        /** Cincin tebal (torus) berbayang. */
        void torus(Vec3 c, Vec3 u, Vec3 v, double radius, double thick, int color) {
            if (radius < 0.05 || thick < 0.003) return;
            Vec3 prev = c.add(u.scale(radius));
            for (int i = 1; i <= 36; i++) {
                double a = i * Math.PI / 18;
                Vec3 next = c.add(u.scale(Math.cos(a) * radius)).add(v.scale(Math.sin(a) * radius));
                flesh(prev, next, thick, thick, color);
                prev = next;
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
