package dev.nebula.client.mixin;

import dev.nebula.client.NebulaClient;
import dev.nebula.client.config.NebulaConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adds the bundled Anime Sky pack on top of the client's resources while its toggle is on.
 * The pack is never registered in the repository, so it does not show in the Resource Packs menu.
 */
@Mixin(PackRepository.class)
public abstract class PackRepositoryMixin {
    @Inject(method = "openAllSelected", at = @At("RETURN"), cancellable = true)
    private void nebula$addAnimeSky(CallbackInfoReturnable<List<PackResources>> cir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || (Object) this != mc.getResourcePackRepository()) return;
        if (NebulaConfig.get().animeSkyEnabled) {

        FabricLoader loader = FabricLoader.getInstance();
        loader.getModContainer(NebulaClient.MOD_ID)
                .or(() -> loader.getModContainer("nebula"))
                .flatMap(mod -> mod.findPath("resourcepacks/animesky"))
                .ifPresent(root -> {
                    PackLocationInfo info = new PackLocationInfo("nebula_animesky",
                            Component.literal("Nebula Anime Sky"), PackSource.BUILT_IN, Optional.empty());
                    List<PackResources> packs = new ArrayList<>(cir.getReturnValue());
                    packs.add(new PathPackResources(info, root));
                    cir.setReturnValue(packs);
                });
        }
        if (NebulaConfig.get().faPlayerEnabled) {
            FabricLoader loader = FabricLoader.getInstance();
            loader.getModContainer("nebula")
                    .flatMap(mod -> mod.findPath("resourcepacks/fa_player"))
                    .ifPresent(root -> {
                        PackLocationInfo info = new PackLocationInfo("nebula_fa_player",
                                Component.literal("FA+ Player by FreshLX"), PackSource.BUILT_IN, Optional.empty());
                        List<PackResources> packs = new ArrayList<>(cir.getReturnValue());
                        packs.add(new PathPackResources(info, root));
                        cir.setReturnValue(packs);
                    });
        }
    }
}
