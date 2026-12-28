package dev.nebula.client;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.input.NebulaKeybinds;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.pages.PerformancePage;
import dev.nebula.client.visual.sky.CustomSkyAssets;
import dev.nebula.client.visual.sky.CustomSkyTextureCache;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceSkyRenderer;
import dev.nebula.client.visual.cyberspace.CyberspaceAtmosphereRenderer;
import dev.nebula.client.visual.mining.OreScannerRenderer;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import dev.nebula.client.runtime.PremiumLicense;
import dev.nebula.client.runtime.NebulaServerFeatures;
import dev.nebula.client.runtime.NebulaPacketRuntime;
import dev.nebula.client.ui.UiMode;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NebulaClient implements ClientModInitializer {
    public static final String MOD_ID = "nebulaclient";
    public static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");
    private static void registerInternalGuiPack() {
        FabricLoader.getInstance().getModContainer("nebula").ifPresent(container -> {
            boolean registered = ResourceLoader.registerBuiltinPack(
                    Identifier.fromNamespaceAndPath("nebula", "complete_gui"),
                    container,
                    Component.literal("Nebula Complete GUI"),
                    PackActivationType.ALWAYS_ENABLED
            );
            if (registered) {
                LOGGER.info("Registered hidden, always-enabled Nebula Complete GUI resource pack");
            } else {
                LOGGER.error("Failed to register Nebula Complete GUI resource pack");
            }
        });
    }

    @Override
    public void onInitializeClient() {
        NebulaConfig.load();
        dev.nebula.client.ai.NebulaAi.initialize();
        dev.nebula.client.ai.NebulaAiBridge.initialize();
        registerInternalGuiPack();
        PremiumLicense.initialize();

        NebulaKeybinds.register();
        dev.nebula.client.ui.SpatialFx.register();
        NebulaFeatureRuntime.initialize();
        NebulaServerFeatures.initialize();
        NebulaPacketRuntime.initialize();
        CustomSkyAssets.initialize();
        dev.nebula.client.visual.WorldOutlineRenderer.initialize();
        CyberspaceRenderer.initialize();
        CyberspaceSkyRenderer.initialize();
        CyberspaceAtmosphereRenderer.initialize();
        OreScannerRenderer.initialize();
        dev.nebula.client.cosmetic.CosmeticManager.initialize();

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            CustomSkyTextureCache.close(client);
            dev.nebula.client.visual.sky.CustomSkyPreview.close();
            CustomSkyRenderer.close();
            OreScannerRenderer.close();
            dev.nebula.client.cosmetic.CosmeticManager.close();
        });

        // Observe local hotbar selection without modifying inventory or vanilla audio.
        int[] lastSoundifySlot = {-1};
        Object[] lastSoundifyPlayer = {null};
        boolean[] firstOptionsSync = {false};
        net.minecraft.world.item.ItemStack[][] lastArmor = {null};
        int[] lastInventoryCount = {-1};
        boolean[] wasSprinting = {false};
        boolean[] sprintBaseline = {false};
        boolean[] movementBaseline = {false};
        boolean[] wasGrounded = {false};
        boolean[] wasSneaking = {false};
        boolean[] airborneRise = {false};
        boolean[] wasSwimming = {false};
        boolean[] wasGliding = {false};
        boolean[] wasUsingItem = {false};
        boolean[] wasInWater = {false};
        boolean[] itemBaseline = {false};
        int[] useTicks = {0};
        net.minecraft.world.item.ItemStack[] usedStack = {net.minecraft.world.item.ItemStack.EMPTY};
        double[] stepX = {0}, stepZ = {0}, stepDistance = {0};
        boolean[] stepBaseline = {false};
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                lastSoundifySlot[0] = -1;
                lastSoundifyPlayer[0] = null;
                lastArmor[0] = null;
                lastInventoryCount[0] = -1;
                sprintBaseline[0] = false;
                movementBaseline[0] = false;
                itemBaseline[0] = false;
                useTicks[0] = 0;
                usedStack[0] = net.minecraft.world.item.ItemStack.EMPTY;
                stepBaseline[0] = false;
                stepDistance[0] = 0;
                airborneRise[0] = false;
            } else {
                // Distance-based local footsteps; reset across teleports, menus and player changes.
                double x = client.player.getX(), z = client.player.getZ();
                boolean stepping = NebulaConfig.get().soundifyFootstepFeedback
                        && client.screen == null && client.player.onGround()
                        && !client.player.isSwimming() && !client.player.isFallFlying()
                        && !client.player.isPassenger();
                if (!stepping || !stepBaseline[0] || lastSoundifyPlayer[0] != client.player) {
                    stepDistance[0] = 0;
                } else {
                    double distance = Math.hypot(x - stepX[0], z - stepZ[0]);
                    if (distance > 1.5) {
                        stepDistance[0] = 0;
                    } else {
                        stepDistance[0] += distance;
                        double stride = client.player.isShiftKeyDown() ? 1.95 : client.player.isSprinting() ? 1.5 : 1.8;
                        if (stepDistance[0] >= stride) {
                            stepDistance[0] %= stride;
                            dev.nebula.client.sound.NebulaSounds.playPitched(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple", client.player.isShiftKeyDown() ? 0.85f : client.player.isSprinting() ? 1.12f : 1.0f);
                        }
                    }
                }
                stepX[0] = x;
                stepZ[0] = z;
                stepBaseline[0] = stepping;
                boolean usingItem = client.player.isUsingItem();
                boolean inWater = client.player.isInWater();
                if (itemBaseline[0] && lastSoundifyPlayer[0] == client.player && client.screen == null) {
                    if (usingItem && !wasUsingItem[0] && NebulaConfig.get().soundifyItemUseFeedback)
                        dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.CLICK, "nebula_purple");
                    if (wasInWater[0] && !inWater && NebulaConfig.get().soundifyWaterExitFeedback)
                        dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
                }
                // Classify release by elapsed use time; server corrections may affect the result.
                if (itemBaseline[0] && lastSoundifyPlayer[0] == client.player && wasUsingItem[0] && !usingItem && client.screen == null) {
                    boolean finished = !usedStack[0].isEmpty() && useTicks[0] >= usedStack[0].getUseDuration(client.player) - 1;
                    if ((finished && NebulaConfig.get().soundifyItemFinishFeedback)
                            || (!finished && NebulaConfig.get().soundifyItemCancelFeedback))
                        dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
                }
                if (usingItem) {
                    if (!wasUsingItem[0] || lastSoundifyPlayer[0] != client.player) {
                        usedStack[0] = client.player.getUseItem().copy();
                        useTicks[0] = 0;
                    }
                    useTicks[0]++;
                } else {
                    useTicks[0] = 0;
                }
                wasUsingItem[0] = usingItem;
                wasInWater[0] = inWater;
                itemBaseline[0] = true;
                boolean swimming = client.player.isSwimming();
                boolean gliding = client.player.isFallFlying();
                if (movementBaseline[0] && lastSoundifyPlayer[0] == client.player && client.screen == null) {
                    if (swimming && !wasSwimming[0] && NebulaConfig.get().soundifySwimFeedback)
                        dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
                    if (gliding && !wasGliding[0] && NebulaConfig.get().soundifyElytraFeedback)
                        dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
                }
                wasSwimming[0] = swimming;
                wasGliding[0] = gliding;
                boolean grounded = client.player.onGround();
                boolean sneaking = client.player.isShiftKeyDown();
                if (!movementBaseline[0] || lastSoundifyPlayer[0] != client.player) {
                    airborneRise[0] = false;
                } else {
                    if (wasGrounded[0] && !grounded && client.player.getDeltaMovement().y > 0.0) {
                        airborneRise[0] = true;
                        if (NebulaConfig.get().soundifyJumpFeedback && client.screen == null)
                            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
                    }
                    if (!wasGrounded[0] && grounded) {
                        if (airborneRise[0] && NebulaConfig.get().soundifyLandingFeedback && client.screen == null)
                            dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
                        airborneRise[0] = false;
                    }
                    if (sneaking != wasSneaking[0] && NebulaConfig.get().soundifySneakFeedback && client.screen == null)
                        dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
                }
                wasGrounded[0] = grounded;
                wasSneaking[0] = sneaking;
                movementBaseline[0] = true;
                boolean sprinting = client.player.isSprinting();
                if (!NebulaConfig.get().soundifySprintFeedback || lastSoundifyPlayer[0] != client.player) {
                    sprintBaseline[0] = false;
                } else {
                    if (sprintBaseline[0] && sprinting && !wasSprinting[0] && client.screen == null) {
                        dev.nebula.client.sound.NebulaSounds.play(
                                dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
                    }
                    sprintBaseline[0] = true;
                }
                wasSprinting[0] = sprinting;
                if (!NebulaConfig.get().soundifyInventoryGainFeedback) {
                    lastInventoryCount[0] = -1;
                } else {
                    int count = 0;
                    var inventory = client.player.getInventory();
                    for (int i = 0; i < inventory.getContainerSize(); i++) {
                        count += inventory.getItem(i).getCount();
                    }
                    if (lastInventoryCount[0] >= 0 && lastSoundifyPlayer[0] == client.player
                            && count > lastInventoryCount[0] && client.screen == null) {
                        dev.nebula.client.sound.NebulaSounds.play(
                                dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
                    }
                    lastInventoryCount[0] = count;
                }
                net.minecraft.world.entity.EquipmentSlot[] armorSlots = {
                        net.minecraft.world.entity.EquipmentSlot.HEAD,
                        net.minecraft.world.entity.EquipmentSlot.CHEST,
                        net.minecraft.world.entity.EquipmentSlot.LEGS,
                        net.minecraft.world.entity.EquipmentSlot.FEET
                };
                if (!NebulaConfig.get().soundifyArmorFeedback) {
                    lastArmor[0] = null;
                } else {
                    net.minecraft.world.item.ItemStack[] current = new net.minecraft.world.item.ItemStack[4];
                    boolean changed = false;
                    for (int i = 0; i < 4; i++) {
                        current[i] = client.player.getItemBySlot(armorSlots[i]).copy();
                        if (lastArmor[0] != null && !net.minecraft.world.item.ItemStack.isSameItemSameComponents(current[i], lastArmor[0][i])) changed = true;
                    }
                    if (changed && lastSoundifyPlayer[0] == client.player) {
                        dev.nebula.client.sound.NebulaSounds.play(dev.nebula.client.sound.NebulaSounds.Kind.TICK, "nebula_purple");
                    }
                    lastArmor[0] = current;
                }
                int slot = client.player.getInventory().getSelectedSlot();
                if (lastSoundifyPlayer[0] != client.player) {
                    lastSoundifyPlayer[0] = client.player;
                    lastSoundifySlot[0] = slot;
                } else if (slot != lastSoundifySlot[0]) {
                    lastSoundifySlot[0] = slot;
                    if (NebulaConfig.get().soundifyHotbarFeedback && client.screen == null) {
                        dev.nebula.client.sound.NebulaSounds.play(
                                dev.nebula.client.sound.NebulaSounds.Kind.SWITCH, "nebula_purple");
                    }
                }
            }
            if (!firstOptionsSync[0] && client.options != null) {
                PerformancePage.applyDistances(NebulaConfig.get());
                firstOptionsSync[0] = true;
            }
            dev.nebula.client.visual.sky.SkyboxifyBridge.sync();
            boolean pressed = false;
            // Drain every queued press so that a press made while a screen was open
            // can never re-open the menu afterwards.
            while (NebulaKeybinds.open().consumeClick()) {
                pressed = true;
            }
            if (pressed && client.screen == null && client.player != null) {
                client.setScreen(new NebulaScreen(UiMode.IN_GAME, null));
            }
        });
        LOGGER.info("Nebula Client initialised");
    }
}
