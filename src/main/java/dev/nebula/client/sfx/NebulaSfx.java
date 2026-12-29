package dev.nebula.client.sfx;

import com.soundify.config.SoundifyUiSettings;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Sound pack asli Nebula (suara disintesis sendiri, assets/nebulasfx).
 * Diam saat Soundify ON supaya suaranya tidak dobel.
 */
public final class NebulaSfx {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nebula-sfx.txt");
    private static boolean enabled = true;

    private static LivingEntity target;
    private static float targetHealth;
    private static long targetUntil, lastKill;
    private static int streak;
    private static boolean heavy;

    private static LocalPlayer lastPlayer;
    private static boolean dead, tabDown;
    private static double lastX, lastZ, walked;
    private static int heartTimer, stepIndex;

    private NebulaSfx() {}

    public static boolean enabled() { return enabled; }

    public static void setEnabled(boolean value) {
        enabled = value;
        try {
            Files.writeString(FILE, Boolean.toString(value));
        } catch (IOException e) {
            System.getLogger("Nebula SFX").log(System.Logger.Level.WARNING, "Gagal menyimpan setting", e);
        }
    }

    public static void play(String id, float volume) {
        if (!enabled || SoundifyUiSettings.enabled()) return;
        SoundEvent event = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("nebulasfx", id));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(event, 1.0F, volume));
    }

    public static void init() {
        try {
            if (Files.isRegularFile(FILE)) enabled = Boolean.parseBoolean(Files.readString(FILE).trim());
        } catch (IOException ignored) { }
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player && entity instanceof LivingEntity living) {
                target = living;
                targetHealth = living.getHealth();
                targetUntil = System.currentTimeMillis() + 1500;
                var held = player.getMainHandItem();
                heavy = held.is(ItemTags.AXES) || held.is(Items.MACE);
            }
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(NebulaSfx::tick);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> watch(screen));
    }

    private static void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.level == null) {
            target = null;
            lastPlayer = null;
            dead = false;
            return;
        }
        if (client.isPaused()) return;
        combat(client);

        boolean nowDead = player.isDeadOrDying();
        if (nowDead && !dead) play("death", 0.9F);
        else if (!nowDead && dead) play("respawn", 0.8F);
        dead = nowDead;

        // Detak jantung: makin cepat saat darah makin tipis (3 hati ke bawah).
        float health = player.getHealth();
        if (!nowDead && health <= 6.0F && !player.isCreative() && !player.isSpectator()) {
            if (--heartTimer <= 0) {
                play("heartbeat", 0.9F);
                heartTimer = 12 + (int) (health * 3);
            }
        } else {
            heartTimer = 0;
        }

        double x = player.getX(), z = player.getZ();
        boolean armor = !player.getItemBySlot(EquipmentSlot.FEET).isEmpty() || !player.getItemBySlot(EquipmentSlot.LEGS).isEmpty();
        if (lastPlayer == player && armor && player.onGround() && !player.isPassenger() && !player.isInWater()) {
            double moved = Math.hypot(x - lastX, z - lastZ);
            if (moved < 2.0) walked += moved;
            if (walked >= 1.8) {
                walked = 0;
                play("armor_step", player.isShiftKeyDown() ? 0.12F : 0.3F);
            }
        }
        lastPlayer = player;
        lastX = x;
        lastZ = z;

        boolean tab = client.options.keyPlayerList.isDown() && client.screen == null;
        if (tab && !tabDown) play("tab", 0.6F);
        tabDown = tab;
    }

    private static void combat(Minecraft client) {
        LivingEntity living = target;
        if (living == null) return;
        long now = System.currentTimeMillis();
        if (living.level() != client.level || now > targetUntil) {
            target = null;
            return;
        }
        float health = living.isDeadOrDying() ? 0.0F : living.getHealth();
        if (health >= targetHealth) {
            targetHealth = health;
            return;
        }
        target = null;
        if (health > 0) {
            play(heavy ? "hit_heavy" : "hit", 0.8F);
            return;
        }
        streak = now - lastKill > 10_000 ? 1 : Math.min(5, streak + 1);
        lastKill = now;
        play(streak > 1 ? "killstreak_" + streak : "kill", 0.9F);
    }

    /** Hover, klik, ketik, serta buka/tutup layar untuk menu yang memakai widget vanilla. */
    private static void watch(net.minecraft.client.gui.screens.Screen screen) {
        AbstractWidget[] hovered = {null};
        boolean[] pressed = {true};
        String[] typed = {null};
        Object[] focused = {null};
        ScreenEvents.afterRender(screen).register((current, graphics, mouseX, mouseY, delta) -> {
            AbstractWidget over = null;
            for (var child : current.children()) {
                if (child instanceof AbstractWidget widget && widget.visible && widget.active && widget.isMouseOver(mouseX, mouseY)) {
                    over = widget;
                }
            }
            if (over != null && over != hovered[0]) play("ui_hover", 0.5F);
            hovered[0] = over;

            boolean down = Minecraft.getInstance().mouseHandler.isLeftPressed();
            if (down && !pressed[0] && over != null) play("ui_click", 0.7F);
            pressed[0] = down;

            if (current.getFocused() instanceof EditBox box) {
                String value = box.getValue();
                if (box == focused[0] && !value.equals(typed[0])) play("ui_type", 0.6F);
                focused[0] = box;
                typed[0] = value;
            } else {
                focused[0] = null;
            }
        });
        if (screen instanceof AbstractContainerScreen<?>) {
            play("screen_open", 0.6F);
            ScreenEvents.remove(screen).register(removed -> play("screen_close", 0.6F));
        }
    }
}
