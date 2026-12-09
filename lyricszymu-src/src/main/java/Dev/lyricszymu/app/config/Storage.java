package Dev.lyricszymu.app.config;

import Dev.lyricszymu.app.Core;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;

public final class Storage {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

   private Storage() {
   }

   public static Path dir() {
      return FabricLoader.getInstance().getConfigDir().resolve("lyricszymu");
   }

   public static void migrateFromAuction() {
   }

   public static <T> T load(String file, Type type, Supplier<T> fallback) {
      Path p = dir().resolve(file);
      if (!Files.exists(p)) {
         return fallback.get();
      } else {
         try {
            Object var6;
            try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
               T t = (T)GSON.fromJson(r, type);
               var6 = t != null ? t : fallback.get();
            }

            return (T)var6;
         } catch (Exception var10) {
            Core.LOG.warn("Konnte {} nicht laden, nutze Standardwerte", file, var10);
            return fallback.get();
         }
      }
   }

   public static void save(String file, Object data) {
      try {
         Files.createDirectories(dir());
         Path p = dir().resolve(file);
         Path tmp = dir().resolve(file + ".tmp");

         try (Writer w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
            GSON.toJson(data, w);
         }

         Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
      } catch (Exception var91) {
         Core.LOG.warn("Konnte {} nicht speichern", file, var91);
      }
   }
}
