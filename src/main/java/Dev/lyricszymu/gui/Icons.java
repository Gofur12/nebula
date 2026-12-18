package Dev.lyricszymu.gui;

import Dev.lyricszymu.LyricsZymu;
import Dev.lyricszymu.gui.theme.ThemeRenderer;
import Dev.lyricszymu.render.Gfx;
import Dev.lyricszymu.util.Col;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

public final class Icons {
   private static final Map<String, class_2960> CACHE = new HashMap<>();

   private Icons() {
   }

   private static class_2960 tex(String var0) {
      return CACHE.computeIfAbsent(var0, var0x -> LyricsZymu.id("textures/gui/icons/" + var0x + ".png"));
   }

   public static void draw(class_332 var0, String var1, float var2, float var3, float var4, int var5) {
      if (Col.a(var5) >= 4) {
         float var6 = Gfx.scale();
         int var7 = Math.max(1, Math.round(var4 * var6));
         class_2960 var8 = tex(var1);
         if (!Gfx.isUltraPerf() && ThemeRenderer.isLiquidGlass()) {
            int var9 = (var5 >> 16 & 0xFF) + (var5 >> 8 & 0xFF) + (var5 & 0xFF);
            if (var9 > 270) {
               int var10 = Col.alpha(1426063360, Col.a(var5) / 255.0F);
               if (Col.a(var10) >= 4) {
                  var0.method_51448().pushMatrix();
                  var0.method_51448().translate(var2 + 0.45F, var3 + 0.55F);
                  var0.method_51448().scale(1.0F / var6, 1.0F / var6);
                  var0.method_25293(class_10799.field_56883, var8, -var7 / 2, -var7 / 2, 0.0F, 0.0F, var7, var7, 64, 64, 64, 64, var10);
                  var0.method_51448().popMatrix();
               }
            }
         }

         var0.method_51448().pushMatrix();
         var0.method_51448().translate(var2, var3);
         var0.method_51448().scale(1.0F / var6, 1.0F / var6);
         var0.method_25293(class_10799.field_56883, var8, -var7 / 2, -var7 / 2, 0.0F, 0.0F, var7, var7, 64, 64, 64, 64, var5);
         var0.method_51448().popMatrix();
      }
   }
}
