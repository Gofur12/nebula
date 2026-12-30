package dev.nebula.client.integration;

import java.lang.System.Logger.Level;

/** Uses the bundled mod's public camera settings API; not a global animation toggle. */
public final class PunchyMovesSettings {
    private PunchyMovesSettings() {}
    private static final String SETTINGS = "punchymoves.client.camera.ShoulderCameraSettings";
    private static final String CONTROLLER = "punchymoves.client.camera.ShoulderCameraController";
    public static boolean available() {
        try {
            Class.forName(SETTINGS).getMethod("enabled");
            Class.forName(CONTROLLER).getMethod("setEnabledFromEditor", boolean.class);
            return true;
        } catch (ReflectiveOperationException | LinkageError e) { return false; }
    }
    public static boolean cameraEnabled() {
        try { return (boolean) Class.forName(SETTINGS).getMethod("enabled").invoke(null); }
        catch (ReflectiveOperationException | LinkageError e) { return false; }
    }
    public static void setCameraEnabled(boolean enabled) {
        try {
            Class.forName(CONTROLLER).getMethod("setEnabledFromEditor", boolean.class).invoke(null, enabled);
            Class.forName(SETTINGS).getMethod("save").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            System.getLogger("Nebula Punchy Moves").log(Level.WARNING, "Could not update camera", e);
        }
    }
}
