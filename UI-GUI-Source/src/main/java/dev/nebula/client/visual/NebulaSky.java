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

    /** Returns true when vanilla celestial rendering should be cancelled. */
    public static boolean render(Minecraft minecraft) {
        NebulaConfig config = NebulaConfig.get();
        if (!config.customSky3dLayersEnabled) return false;
        return CustomSkyRenderer.renderNebulaLayers(minecraft);
    }
}
