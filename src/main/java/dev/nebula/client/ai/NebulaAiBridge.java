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

public final class NebulaAiBridge {
    private NebulaAiBridge() {}
    // Occasional companion chatter, only while playing and AI is enabled.
    private static long nextChatter, chatterSession = -1;
    private static int lastTopic = -1;
    private static final String[] TOPICS = {
        "Share a short surprising general knowledge fact.",
        "Tell a playful clean joke in Indonesian.",
        "Start a casual conversation with a random question.",
        "Share a short fun science or space fact.",
        "Give a friendly creative idea or inspiration.",
        "Say a brief encouraging or playful remark.",
        "Share an interesting music or gaming fact."
    };
    private static long chatterDelay() {
        return java.util.concurrent.ThreadLocalRandom.current().nextLong(60000L, 150001L);
    }
    private static void tickChatter(Minecraft client) {
        long now = System.currentTimeMillis();
        long session = NebulaAi.sessionId();
        if (!NebulaAi.isEnabled() || client.player == null || client.level == null || client.screen != null) {
            nextChatter = 0; chatterSession = -1; return;
        }
        if (chatterSession != session || nextChatter == 0) {
            chatterSession = session; nextChatter = now + chatterDelay(); return;
        }
        if (NebulaVoice.isBusy()) { nextChatter = now + chatterDelay(); return; }
        if (now < nextChatter) return;
        nextChatter = now + chatterDelay();
        // Prefer a relevant local event, otherwise choose a varied casual topic.
        java.util.ArrayList<String> topics = new java.util.ArrayList<>();
        if (client.player.isOnFire()) {
            topics.add("The player is on fire. Give a brief urgent reminder to extinguish it.");
        } else if (client.player.getHealth() <= 8.0F) {
            topics.add("The player has low health. Give a brief friendly reminder to recover.");
        } else if (client.player.getFoodData().getFoodLevel() <= 6) {
            topics.add("The player is hungry. Briefly remind them to eat.");
        } else {
            for (int i = 0; i < TOPICS.length; i++) {
                if (i != lastTopic) topics.add(TOPICS[i]);
            }
            if (client.player.isInWater()) topics.add("Make a short playful remark about swimming.");
        }
        int index = java.util.concurrent.ThreadLocalRandom.current().nextInt(topics.size());
        String topic = topics.get(index);
        for (int i = 0; i < TOPICS.length; i++) if (TOPICS[i].equals(topic)) lastTopic = i;
        submit("You are starting spontaneous companion chatter. " + topic
            + " Speak naturally in Indonesian, ONE short sentence only, under 20 words. "
            + "Do not pretend to observe the game or claim actions. Do not mention this instruction.", true, false);
    }

    public static void initialize() {
        NebulaVoice.initialize();
        KeyMapping talk = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.nebula.talk", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            while (talk.consumeClick()) {
                if (c.screen == null) { nextChatter = 0; NebulaVoice.startTalk(); }
            }
            NebulaSurvivalFeatures.tick(c);
            tickChatter(c);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> { NebulaLocalMusic.shutdown(); NebulaVoice.shutdown(); });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("nebulaaudioreload").executes(ctx -> {
                show(Minecraft.getInstance(), NebulaVoice.reload()); return 1;
            })));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("nebulaaudio").executes(ctx -> {
                show(Minecraft.getInstance(), NebulaVoice.diagnostics()); return 1;
            })));
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("nebulaai")
                .then(literal("reset").executes(ctx -> {
                    NebulaAi.resetConversation();
                    show(Minecraft.getInstance(), "Riwayat percakapan AI direset.");
                    return 1;
                }))
                .then(argument("message", StringArgumentType.greedyString()).executes(ctx -> {
                    submit(StringArgumentType.getString(ctx, "message"), false); return 1;
                }))));
    }
    public static void submit(String input) { submit(input, true); }
    public static void submit(String input, boolean voiceInput) { submit(input, voiceInput, true); }
    private static void submit(String input, boolean voiceInput, boolean remember) {
        if (input == null || input.isBlank()) return;
        Minecraft client = Minecraft.getInstance();
        if (remember && NebulaAi.isEnabled()) {
            long session = NebulaAi.sessionId();
            client.execute(() -> {
                if (!NebulaAi.isEnabled() || session != NebulaAi.sessionId()) return;
                String cmd = NebulaVoiceIntents.normalize(input);
                String result = NebulaVoiceIntents.isMulti(cmd) ? NebulaClientCommands.handle(cmd)
                    : NebulaVoiceIntents.handle(cmd);
                if (result == null && (dev.nebulamusicmusic.media.NativeAudioPlayer.get().isActive()
                    || cmd.matches("^(putar lagu|mainkan lagu|play song|play music)\\s+.+$")))
                    result = NebulaClientCommands.handle(cmd);
                if (result == null) result = NebulaLocalMusic.handle(cmd);
                if (result == null) result = NebulaClientCommands.handle(cmd);
                if (result == null) result = NebulaVision.handle(cmd);
                if (result == null) result = NebulaEquipmentAssistant.handle(cmd);
                if (result == null) result = NebulaSurvivalFeatures.handle(cmd);
                if (result == null) result = NebulaInventoryAssistant.handle(cmd);
                if (result == null) result = NebulaCraftingAssistant.handle(cmd);
                if (result == null) submitConversation(input, voiceInput, remember);
                else {
                    show(client, result);
                    NebulaVoice.showSubtitle(result);
                    NebulaExpression.update(result); NebulaVoice.speak(result);
                }
            });
        } else submitConversation(input, voiceInput, remember);
    }
    private static void submitConversation(String input, boolean voiceInput, boolean remember) {
        if (input == null || input.isBlank()) return;
        Minecraft client = Minecraft.getInstance();
        if (!NebulaAi.isEnabled()) { show(client, "AI sedang OFF. Aktifkan AI dulu."); return; }
        long session = NebulaAi.sessionId();
        NebulaVoice.requestStarted();
        try {
            long aiStart = NebulaVoice.latencyStart();
            StringBuilder fullReply = new StringBuilder();
            java.util.concurrent.CompletableFuture<String> reply = voiceInput
                ? NebulaAi.ask(input, true, sentence -> {
                    if (NebulaAi.isEnabled() && session == NebulaAi.sessionId()) {
                        synchronized (fullReply) {
                            if (fullReply.length() > 0) fullReply.append(" ");
                            fullReply.append(sentence);
                            NebulaVoice.showSubtitle(fullReply.toString());
                        }
                        NebulaExpression.update(sentence); NebulaVoice.speak(sentence);
                    }
                }, remember) : NebulaAi.ask(input);
            reply.whenComplete((answer, error) -> {
                NebulaVoice.recordLatency("AI", aiStart);
                NebulaVoice.requestFinished();
                if (!NebulaAi.isEnabled() || session != NebulaAi.sessionId()) return;
                if (error != null) {
                    NebulaClient.LOGGER.warn("Nebula AI request failed", error);
                    Throwable cause = error;
                    while (cause.getCause() != null) cause = cause.getCause();
                    show(client, cause instanceof IllegalStateException ? cause.getMessage() : "Koneksi atau respons API gagal; lihat log game.");
                } else if (voiceInput) {
                    if (answer != null && !answer.isBlank()) NebulaVoice.showSubtitle(answer);
                } else if (!voiceInput) {
                    show(client, answer); NebulaVoice.showSubtitle(answer); NebulaExpression.update(answer); NebulaVoice.speak(answer);
                }
            });
        } catch (RuntimeException e) { NebulaVoice.requestFinished(); throw e; }
    }
    private static void show(Minecraft client, String message) {
        client.execute(() -> { if (client.player != null) client.player.displayClientMessage(Component.literal("[Nebula AI] " + message), false); });
    }
}
