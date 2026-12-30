package dev.nebulamusicmusic.render;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.util.Col;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.util.Iterator;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1060;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

/** Stream-only static image overlay. Texture creation and release occur on the render thread. */
public final class StreamCustomOverlay {
   private static String loadedPath = "";
   private static int loadedKey = -1;
   private static float loadedTolerance = -1;
   private static long loadedModified = -1;
   private static class_2960 texture;
   private static int width, height;
   public static final float[] BOX = new float[4];
   private static volatile String loadStatus = "";
   public static String loadStatus(String path) { return path != null && path.trim().equals(loadedPath) ? loadStatus : ""; }
   private StreamCustomOverlay() {}
   private static void release(class_1060 manager) {
      if (texture != null) {
         manager.method_4615(texture);
         texture = null;
      }
   }
   // Inspect dimensions before allocating a decoded bitmap.
   private static BufferedImage readImage(File file) throws java.io.IOException {
      try (ImageInputStream input = ImageIO.createImageInputStream(file)) {
         if (input == null) return null;
         Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
         if (!readers.hasNext()) return null;
         ImageReader reader = readers.next();
         try {
            reader.setInput(input, true, true);
            int w = reader.getWidth(0), h = reader.getHeight(0);
            if (w <= 0 || h <= 0 || w > 4096 || h > 4096 || (long)w * h > 8_388_608L) return null;
            return reader.read(0);
         } finally {
            reader.dispose();
         }
      }
   }
   private static void ensureLoaded(NebulaConfig cfg, class_1060 manager, String path) {
      int key = cfg.streamCustomOverlayChroma ? cfg.streamCustomOverlayKey & 0xffffff : -1;
      float tolerance = key < 0 ? 0 : Math.max(0, Math.min(1, cfg.streamCustomOverlayTolerance));
      File file = new File(path);
      long modified = file.lastModified();
      if (!path.equals(loadedPath) || key != loadedKey || tolerance != loadedTolerance || modified != loadedModified) {
         release(manager);
         loadStatus = "Memuat gambar";
         loadedPath = path; loadedKey = key; loadedTolerance = tolerance; loadedModified = modified;
         class_1011 image = null;
         try {
            if (!file.isFile() || !file.canRead() || file.length() == 0 || file.length() > 32L * 1024 * 1024) { loadStatus = "File tidak valid"; return; }
            String name = file.getName().toLowerCase(java.util.Locale.ROOT);
            if (!(name.endsWith(".png") || name.endsWith(".jpg") || name.endsWith(".jpeg"))) { loadStatus = "Format harus PNG/JPG/JPEG"; return; }
            BufferedImage source = readImage(file);
            if (source == null || source.getWidth() > 4096 || source.getHeight() > 4096) { loadStatus = "Gambar tidak didukung / terlalu besar"; return; }
            width = source.getWidth(); height = source.getHeight();
            image = new class_1011(width, height, false);
            int kr=(key>>16)&255, kg=(key>>8)&255, kb=key&255;
            float threshold = tolerance * 441.7F;
            for (int y=0;y<height;y++) for (int x=0;x<width;x++) {
               int argb=source.getRGB(x,y), a=(argb>>>24)&255, r=(argb>>16)&255, green=(argb>>8)&255, b=argb&255;
               if (key >= 0) {
                  float distance=(float)Math.sqrt((r-kr)*(r-kr)+(green-kg)*(green-kg)+(b-kb)*(b-kb));
                  if (distance <= threshold) a=0;
                  else {
                     float feather=Math.max(1.0F, threshold*0.20F);
                     if (distance < threshold+feather)
                        a=Math.round(a*(distance-threshold)/feather);
                  }
               }
               image.method_61941(x,y,(a<<24)|(b<<16)|(green<<8)|r);
            }
            class_2960 id=Nebula.id("dynamic/stream_custom_overlay");
            class_1043 dynamic=new class_1043(()->"Nebula stream overlay",image);
            manager.method_4616(id,dynamic);
            texture=id; image=null; loadStatus = "Overlay siap";
         } catch (Exception | LinkageError ignored) {
            loadStatus = "Gagal memuat overlay";
            if (image != null) image.close();
         }
      }
   }
   /** Draw the already-loaded stream texture in a bounded preview area. */
   public static boolean preview(class_332 g, float x, float y, float w, float h, NebulaConfig cfg) {
      if (cfg == null || !cfg.streamCustomOverlayEnabled || cfg.streamCustomOverlayPath == null) return false;
      String path = cfg.streamCustomOverlayPath.trim();
      class_310 mc = class_310.method_1551();
      if (mc == null || mc.method_1531() == null || path.isEmpty()) return false;
      ensureLoaded(cfg, mc.method_1531(), path);
      if (texture == null || width <= 0 || height <= 0 || path == null || !path.trim().equals(loadedPath)) return false;
      float ratio = Math.min(w / width, h / height);
      if (ratio <= 0) return false;
      float dw = width * ratio, dh = height * ratio;
      float scale = Math.max(.01F, Gfx.scale());
      int pw = Math.max(1, Math.round(dw * scale)), ph = Math.max(1, Math.round(dh * scale));
      g.method_51448().pushMatrix();
      try {
         g.method_51448().translate(x + (w-dw)*.5F, y + (h-dh)*.5F);
         g.method_51448().scale(1/scale, 1/scale);
         g.method_25293(class_10799.field_56883, texture, 0, 0, 0, 0, pw, ph, width, height, width, height, Col.alpha(-1, Math.max(0, Math.min(1, cfg.streamCustomOverlayOpacity))));
      } finally { g.method_51448().popMatrix(); }
      return true;
   }
   public static void render(class_332 g, NebulaConfig cfg, boolean editor) {
      BOX[0]=BOX[1]=BOX[2]=BOX[3]=0;
      class_310 mc = class_310.method_1551();
      if (mc == null) return;
      class_1060 manager = mc.method_1531();
      if (manager == null) return;
      String path = cfg == null || cfg.streamCustomOverlayPath == null ? "" : cfg.streamCustomOverlayPath.trim();
      if (cfg == null || !cfg.streamCustomOverlayEnabled || path.isEmpty()) {
         if (texture != null) release(manager);
         loadedPath = ""; loadedModified = -1; loadedKey = -1; loadedTolerance = -1; loadStatus = "";
         return;
      }
      ensureLoaded(cfg, manager, path);
      if (texture == null || width <= 0 || height <= 0) return;
      float sw=g.method_51421(), sh=g.method_51443();
      float w=sw*Math.max(.05F,Math.min(1,cfg.streamCustomOverlayWidth));
      float h=w*height/width;
      // Preserve aspect ratio and keep portrait overlays within the viewport.
      float maxHeight=sh*Math.max(.05F,Math.min(1,cfg.streamCustomOverlayMaxHeight));
      if (h > maxHeight) { w *= maxHeight/h; h=maxHeight; }
      float x=Math.max(0,Math.min(sw-w,sw*cfg.streamCustomOverlayX));
      float y=Math.max(0,Math.min(sh-h,sh*cfg.streamCustomOverlayY));
      BOX[0]=x; BOX[1]=y; BOX[2]=w; BOX[3]=h;
      float scale=Math.max(.01F,Gfx.scale());
      int dw=Math.max(1,Math.round(w*scale)), dh=Math.max(1,Math.round(h*scale));
      g.method_51448().pushMatrix();
      try {
         g.method_51448().translate(x,y);
         g.method_51448().scale(1/scale,1/scale);
         g.method_25293(class_10799.field_56883,texture,0,0,0,0,dw,dh,width,height,width,height,
            Col.alpha(-1,Math.max(0,Math.min(1,cfg.streamCustomOverlayOpacity))));
      } finally { g.method_51448().popMatrix(); }
   }
}
