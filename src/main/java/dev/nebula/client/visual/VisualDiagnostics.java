package dev.nebula.client.visual;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Proves that the visual mixins actually run. A mixin that applies but is never invoked
 * (wrong render path, renamed method) is otherwise indistinguishable from a feature that
 * simply "does nothing", so each hook records its first execution and the client reports
 * loudly when an enabled module's hook has not fired.
 */
public final class VisualDiagnostics {
    private static final AtomicInteger SKY_HOOK_CALLS = new AtomicInteger();
    private static final AtomicInteger SKY_DRAWS = new AtomicInteger();
    private static final int WATCHDOG_TICKS = 300;

    private static int skyWatchTicks;
    private static boolean skyWarned;

    private VisualDiagnostics() {}

    /** Called from SkyRendererMixin every time the vanilla sky-disc hook runs. */
    public static void skyHookRan() {
        if (SKY_HOOK_CALLS.getAndIncrement() == 0) {
            NebulaClient.LOGGER.info("[Visual] Sky hook executed for the first time (SkyRenderer mixin is live)");
        }
    }

    /** Called when the custom sky/cyberspace actually replaced the vanilla sky for a frame. */
    public static void skyDrawn() {
        if (SKY_DRAWS.getAndIncrement() == 0) {
            NebulaClient.LOGGER.info("[Visual] First custom sky frame drawn");
        }
    }

    public static int skyHookCalls() { return SKY_HOOK_CALLS.get(); }

    /** Client tick: warns once if the sky is enabled in the overworld but the hook never ran. */
    public static void tick(Minecraft client) {
        NebulaConfig config = NebulaConfig.get();
        boolean wanted = (config.customSkyEnabled || config.cyberspaceEnabled)
                && client.level != null && client.player != null
                && client.level.dimension() == Level.OVERWORLD && !client.player.isUnderWater();
        if (!wanted) { skyWatchTicks = 0; return; }
        if (SKY_HOOK_CALLS.get() > 0 || skyWarned) return;
        if (++skyWatchTicks < WATCHDOG_TICKS) return;
        skyWarned = true;
        NebulaClient.LOGGER.error("[Visual] Custom Sky/Cyberspace is enabled but SkyRenderer#renderSkyDisc has "
                + "not run for {} ticks in the overworld. The sky hook is not executing; the vanilla sky is "
                + "still being drawn.", WATCHDOG_TICKS);
        client.player.displayClientMessage(Component.literal(
                "[Nebula] Custom sky hook is not running. Check latest.log for \"[Visual]\" entries."), false);
    }
}
