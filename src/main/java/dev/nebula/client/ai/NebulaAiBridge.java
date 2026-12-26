package dev.nebula.client.ai;

import dev.nebula.client.NebulaClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import org.lwjgl.glfw.GLFW;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.network.chat.Component;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import com.mojang.brigadier.arguments.StringArgumentType;

/** Shared entry point for future voice input and a manual chat test. */
public final class NebulaAiBridge {
    private NebulaAiBridge() {}

    public static void initialize() {
        NebulaVoice.initialize();
        KeyMapping talk = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.nebula.talk", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(c ->
            NebulaVoice.setTalking(talk.isDown() && c.screen == null));
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> NebulaVoice.shutdown());
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("nebulaaudioreload").executes(ctx -> {
                show(Minecraft.getInstance(), NebulaVoice.reload());
                return 1;
            })));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("nebulaaudio").executes(ctx -> {
                show(Minecraft.getInstance(), NebulaVoice.diagnostics());
                return 1;
            })));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("nebulaai")
                .then(argument("message", StringArgumentType.greedyString())
                    .executes(ctx -> {
                        submit(StringArgumentType.getString(ctx, "message"), false);
                        return 1;
                    }))));
    }

    public static void submit(String input) {
        submit(input, true);
    }

    /** Voice replies use the HUD subtitle instead of duplicating chat. */
    public static void submit(String input, boolean voiceInput) {
        if (input == null || input.isBlank()) return;
        Minecraft client = Minecraft.getInstance();
        if (!NebulaAi.isEnabled()) {
            show(client, "AI sedang OFF. Aktifkan AI dulu.");
            return;
        }
        long session = NebulaAi.sessionId();
        NebulaVoice.requestStarted();
        try {
        long aiStart=NebulaVoice.latencyStart();
        java.util.concurrent.CompletableFuture<String> reply = voiceInput
            ? NebulaAi.ask(input, true, sentence -> {
                if (NebulaAi.isEnabled() && session == NebulaAi.sessionId()) {
                    NebulaVoice.showSubtitle(sentence);
                    NebulaVoice.speak(sentence);
                }
            })
            : NebulaAi.ask(input);
        reply.whenComplete((answer, error) -> {
            NebulaVoice.recordLatency("AI",aiStart);
            NebulaVoice.requestFinished();
            if (!NebulaAi.isEnabled() || session != NebulaAi.sessionId()) return;
            if (error != null) {
                NebulaClient.LOGGER.warn("Nebula AI request failed", error);
                Throwable cause = error;
                while (cause.getCause() != null) cause = cause.getCause();
                String detail = cause instanceof IllegalStateException ? cause.getMessage() : "Koneksi atau respons API gagal; lihat log game.";
                show(client, detail);
            } else {
                if (!voiceInput) {
                    show(client, answer);
                    NebulaVoice.showSubtitle(answer);
                    NebulaVoice.speak(answer);
                }
            }
        });
        } catch (RuntimeException e) {
            NebulaVoice.requestFinished();
            throw e;
        }
    }

    private static void show(Minecraft client, String message) {
        client.execute(() -> {
            if (client.player != null) {
                client.player.displayClientMessage(Component.literal("[Nebula AI] " + message), false);
            }
        });
    }
}
