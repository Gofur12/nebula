package dev.nebula.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

/** The "open / close" key, registered through Fabric's KeyBindingHelper. Default: F12. */
public final class NebulaKeybinds {
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "main"));

    private static KeyMapping open;

    private NebulaKeybinds() {}

    public static void register() {
        open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.nebulaclient.open",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F12,
                CATEGORY));

        // Restore the key stored in our own config (options.txt normally already did this).
        String saved = NebulaConfig.get().openKey;
        try {
            InputConstants.Key key = InputConstants.getKey(saved);
            if (key != null && !key.equals(InputConstants.UNKNOWN)
                    && !key.getName().equals(open.saveString())) {
                open.setKey(key);
                KeyMapping.resetMapping();
            }
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Ignoring invalid stored key '{}'", saved);
        }
    }

    public static KeyMapping open() {
        return open;
    }

    public static boolean matches(int keyCode) {
        return open != null && InputConstants.Type.KEYSYM.getOrCreate(keyCode).getName().equals(open.saveString());
    }

    public static String displayName() {
        return open == null ? "?" : open.getTranslatedKeyMessage().getString();
    }

    public static boolean isDefault() {
        return open != null && open.isDefault();
    }

    /** @return name of the first other key mapping that uses the same key, or null. */
    public static String findConflict(int keyCode) {
        String name = InputConstants.Type.KEYSYM.getOrCreate(keyCode).getName();
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return null;
        for (KeyMapping other : mc.options.keyMappings) {
            if (other == open) continue;
            if (other.saveString().equals(name)) {
                return net.minecraft.client.resources.language.I18n.get(other.getName());
            }
        }
        return null;
    }

    public static void bind(int keyCode) {
        apply(InputConstants.Type.KEYSYM.getOrCreate(keyCode));
    }

    /** Applies the open key from the currently loaded profile without re-writing the profile. */
    public static void restoreFromConfig() {
        if (open == null) return;
        try {
            InputConstants.Key key = InputConstants.getKey(NebulaConfig.get().openKey);
            if (key != null && !key.equals(InputConstants.UNKNOWN)) {
                open.setKey(key);
                KeyMapping.resetMapping();
                Minecraft mc = Minecraft.getInstance();
                if (mc.options != null) mc.options.save();
            }
        } catch (Exception e) {
            NebulaClient.LOGGER.warn("Ignoring invalid profile key '{}'", NebulaConfig.get().openKey, e);
        }
    }

    public static void resetToDefault() {
        apply(open.getDefaultKey());
    }

    private static void apply(InputConstants.Key key) {
        open.setKey(key);
        KeyMapping.resetMapping();
        NebulaConfig.get().openKey = key.getName();
        NebulaConfig.save();
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) mc.options.save();
    }
}
