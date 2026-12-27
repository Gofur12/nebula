package dev.nebula.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.nebula.client.ui.NebulaScreen;
import dev.nebula.client.ui.UiMode;

/**
 * Optional Mod Menu entrypoint. Mod Menu is NOT a dependency: this class is only loaded
 * when Mod Menu is installed. The "configure" button opens the landscape Mod Menu mode.
 */
public final class NebulaModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new NebulaScreen(UiMode.MOD_MENU, parent);
    }
}
