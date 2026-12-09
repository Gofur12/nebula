package Dev.lyricszymu.mixin;

import Dev.lyricszymu.render.CustomFonts;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PackRepository.class})
public abstract class PackRepositoryMixin {
   @Shadow
   @Final
   @Mutable
   private Set<RepositorySource> field_14227;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      require = 0
   )
   private void lyricszymu$addFonts(RepositorySource[] given, CallbackInfo ci) {
      boolean client = false;

      for (RepositorySource s : this.field_14227) {
         if (s instanceof ClientPackSource) {
            client = true;
         }
      }

      if (client) {
         Set<RepositorySource> set = new LinkedHashSet<>(this.field_14227);
         set.add(CustomFonts.source());
         this.field_14227 = set;
      }
   }
}
