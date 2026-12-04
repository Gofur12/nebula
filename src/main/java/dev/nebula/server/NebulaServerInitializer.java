package dev.nebula.server;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NebulaServerInitializer implements ModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("NebulaClient");

    @Override
    public void onInitialize() {
        ShockwaveLanding.register();
        LOGGER.info("Nebula server-side landing shockwave initialised");
    }
}
