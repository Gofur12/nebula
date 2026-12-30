package dev.nebula.client.visual;

import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.visual.sky.CustomSkyRenderer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

/**
 * Nebula Sky 3D controller. All geometry and texture submission is delegated to
 * CustomSkyRenderer so this feature uses the Minecraft 1.21.11 RenderPass pipeline.
 */
@Environment(EnvType.CLIENT)
public final class NebulaSky {
    private NebulaSky() {}

    /** Premium entitlement is checked at render time, including after expiry. */
    public static boolean enabled() {
        return NebulaConfig.get().customSky3dLayersEnabled
                && dev.nebula.client.runtime.PremiumLicense.isActive();
    }

    /** Returns true when vanilla celestial rendering should be cancelled. */
    public static boolean render(Minecraft minecraft) {
        NebulaConfig config = NebulaConfig.get();
        if (!enabled()) return false;
        return CustomSkyRenderer.renderNebulaLayers(minecraft);
    }
}
