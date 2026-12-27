package dev.nebulamusicmusic.media.lyscraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** The yt-dlp related subset of Lyscraft's ModConfig. Edit config/nebula-music/yt.json to override. */
public final class Settings {
   public String backend = "auto";
   public String ytDlpPath = "";
   public String ffmpegPath = "ffmpeg";
   public String denoPath = "";
   public boolean autoDownloadYtDlp = true;
   public boolean autoDownloadFfmpeg = true;
   public boolean autoDownloadDeno = true;
   public boolean autoUpdateYtDlp = true;
   public boolean autoplay = true;
   public int autoplayMaxMinutes = 12;
   public String cookiesFromBrowser = "";
   public List<String> extraYtDlpArgs = new ArrayList<>();

   private static volatile Settings instance;

   public static synchronized Settings get() {
      if (instance == null) {
         Gson gson = new GsonBuilder().setPrettyPrinting().create();
         Path file = YtDlp.dir().resolve("yt.json");
         try {
            if (Files.exists(file)) {
               instance = gson.fromJson(Files.readString(file, StandardCharsets.UTF_8), Settings.class);
            } else {
               Files.createDirectories(file.getParent());
               Files.writeString(file, gson.toJson(new Settings()), StandardCharsets.UTF_8);
            }
         } catch (Exception ignored) {
         }
         if (instance == null) {
            instance = new Settings();
         }
      }
      return instance;
   }
}
