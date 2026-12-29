package dev.nebula.client.ai;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.nebula.client.NebulaClient;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** Pintu masuk asisten: tombol bicara, chat "nebula ...", dan perintah /nebulaai. */
public final class NebulaAiBridge {
    private NebulaAiBridge() {}

    public static void initialize() {
        NebulaVoice.initialize();
        KeyMapping talk = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.nebula.talk", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            while (talk.consumeClick()) if (c.screen == null) NebulaVoice.startTalk();
            NebulaSurvivalFeatures.tick(c);
            NebulaDeathWaypoint.tick(c);
            NebulaMusicControl.tick();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> NebulaVoice.shutdown());
        // Mengetik "nebula putar lagu ..." di chat tidak dikirim ke server.
        ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
            if (!NebulaAi.isEnabled() || !message.toLowerCase(Locale.ROOT).matches("^nebula[ ,]+\\S.*")) return true;
            submit(message.substring(6).replaceFirst("^[ ,]+", ""), false);
            return false;
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal("nebulaaudioreload").executes(ctx -> { show(NebulaVoice.reload()); return 1; }));
            dispatcher.register(literal("nebulaaudio").executes(ctx -> { show(NebulaVoice.diagnostics()); return 1; }));
            dispatcher.register(literal("nebulaai")
                .executes(ctx -> { show(NebulaVoice.diagnostics()); return 1; })
                .then(literal("reset").executes(ctx -> {
                    NebulaAi.resetConversation();
                    show("Riwayat percakapan AI direset.");
                    return 1;
                }))
                .then(argument("message", StringArgumentType.greedyString()).executes(ctx -> {
                    submit(StringArgumentType.getString(ctx, "message"), false);
                    return 1;
                })));
        });
    }

    public static void submit(String input) { submit(input, true); }

    public static void submit(String input, boolean voiceInput) {
        if (input == null || input.isBlank()) return;
        Minecraft.getInstance().execute(() -> handle(input.trim(), voiceInput));
    }

    private static void handle(String input, boolean voiceInput) {
        String villageQuery = NebulaIntent.clean(input);
        if (villageQuery.matches("(?:cari(?:kan)?|temukan|temuin|locate|find|tunjukkan|tunjukin|kasih(?: tahu)?) (?:aku |gua |gue |saya )?(?:struktur |structure )?(?:village|desa)(?: (?:terdekat|paling dekat|nearest|dekat))?")) {
            if (!NebulaAi.isEnabled()) { show("AI sedang OFF. Aktifkan dulu di Settings."); return; }
            say(NebulaTools.findVillage(), !voiceInput);
            return;
        }
        var waypointMatch = java.util.regex.Pattern.compile(
            "^(?:tampilkan|tunjukkan|tunjukin|lihat|show|buka|arah ke|navigasi ke) (?:lagi )?(?:waypoint|titik|point) (.+)$").matcher(villageQuery);
        if (waypointMatch.matches()) {
            if (!NebulaAi.isEnabled()) { show("AI sedang OFF. Aktifkan dulu di Settings."); return; }
            var args = new com.google.gson.JsonObject();
            args.addProperty("action", "show");
            args.addProperty("name", waypointMatch.group(1).trim());
            say(NebulaTools.run("waypoint", args), !voiceInput);
            return;
        }
        NebulaIntent.Music music = NebulaIntent.parse(input);
        if (music != null && !music.action().equals("play")) {
            say(NebulaMusicControl.control(music.action(), music.value()), !voiceInput);
            return;
        }
        if (music == null && !NebulaAi.isEnabled()) {
            show("AI sedang OFF. Aktifkan dulu di Settings.");
            return;
        }
        long session = NebulaAi.sessionId();
        NebulaVoice.requestStarted();
        NebulaExpression.update("");
        CompletableFuture<String> reply = music != null
            ? CompletableFuture.supplyAsync(() -> NebulaMusicControl.play(music.query()))
            : NebulaAi.ask(input);
        reply.whenComplete((answer, error) -> {
            NebulaVoice.requestFinished();
            if (session != NebulaAi.sessionId()) return;
            Minecraft.getInstance().execute(() -> {
                if (error == null) {
                    say(answer, !voiceInput);
                    return;
                }
                NebulaClient.LOGGER.warn("Nebula AI request failed", error);
                Throwable cause = error;
                while (cause.getCause() != null) cause = cause.getCause();
                say(cause instanceof IllegalStateException ? cause.getMessage() : "Permintaan gagal, lihat log game.", true);
            });
        });
    }

    /** Menampilkan dan membacakan satu jawaban. */
    static void say(String text, boolean inChat) {
        if (text == null || text.isBlank()) return;
        if (inChat || !NebulaAi.isEnabled()) show(text);
        NebulaVoice.showSubtitle(text);
        NebulaVoice.speak(text);
    }

    private static void show(String message) {
        Minecraft client = Minecraft.getInstance();
        client.execute(() -> {
            if (client.player != null) client.player.displayClientMessage(Component.literal("[Nebula] " + message), false);
        });
    }
}
