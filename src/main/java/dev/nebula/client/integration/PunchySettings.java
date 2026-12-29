package dev.nebula.client.integration;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Bridge to the bundled Punchy configuration. */
public final class PunchySettings {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("punchy/punchy_config.json");
    private PunchySettings() {}
    private static JsonObject read() throws Exception {
        if (!Files.exists(FILE)) return new JsonObject();
        return JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
    }
    public static boolean enabled() {
        try { return (boolean) Class.forName("punchy.config.PunchyConfig").getMethod("isModEnabled").invoke(null); }
        catch (Exception e) {
            try { JsonObject o = read(); return !o.has("enableMod") || o.get("enableMod").getAsBoolean(); }
            catch (Exception ignored) { return true; }
        }
    }
    public static int speed() {
        try { return Math.round((float) Class.forName("punchy.config.PunchyConfig").getMethod("getAnimationSpeed").invoke(null) * 10); }
        catch (Exception e) {
            try { JsonObject o = read(); return o.has("animationSpeed") ? Math.round(o.get("animationSpeed").getAsFloat()*10) : 55; }
            catch (Exception ignored) { return 55; }
        }
    }
    public static void setEnabled(boolean value) { update("enableMod", value); }
    public static void setSpeed(int value) { update("animationSpeed", Math.max(5, Math.min(70, value))/10f); }
    private static void update(String key, Object value) {
        try {
            JsonObject o = read();
            if (value instanceof Boolean b) o.addProperty(key, b);
            else if (value instanceof Number n) o.addProperty(key, n);
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, new GsonBuilder().setPrettyPrinting().create().toJson(o));
            Class.forName("punchy.config.PunchyConfig").getMethod("load").invoke(null);
        } catch (Exception e) {
            System.getLogger("Nebula Punchy").log(System.Logger.Level.WARNING, "Could not update Punchy settings", e);
        }
    }
}
