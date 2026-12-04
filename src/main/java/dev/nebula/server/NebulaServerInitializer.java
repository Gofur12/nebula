package dev.nebula.server;

import net.fabricmc.api.ModInitializer;

/** Server entrypoint retained for Fabric compatibility; visual gameplay effects were removed. */
public final class NebulaServerInitializer implements ModInitializer {
    @Override
    public void onInitialize() {
        // No server-side visual modules are registered.
    }
}
