package dev.nebulamusicmusic.streambridge.pipeline;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.config.ConfigManager;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public final class StreamNotchFeedCache {
   private static final int MAX_FEED_ITEMS = 64;
   private static final int MAX_DONATION_ITEMS = 32;
   private static final long CHAT_RATE_WINDOW_MS = 60000L;
   private static final StreamNotchFeedCache INSTANCE = new StreamNotchFeedCache();
   private final Object lock = new Object();
   private final Deque<StreamNotchFeedCache.FeedEntry> feed = new ArrayDeque<>(66);
   private final Deque<StreamNotchFeedCache.FeedEntry> donations = new ArrayDeque<>(34);
   private final Deque<Long> chatTimestamps = new ArrayDeque<>(256);
   private volatile ChatMessagePipeline attachedPipeline;
   private volatile boolean ttsEnabled = false;
   private volatile boolean pinned = false;
   private volatile boolean prefsLoaded = false;
   private volatile String latestNotchSummary = "";
   private volatile long latestNotchAtMs = 0L;
   private final ExecutorService ttsPool = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1 = new Thread(var0, "LyricsZymu-NotchTTS");
      var1.setDaemon(true);
      return var1;
   });

   private StreamNotchFeedCache() {
   }

   public static StreamNotchFeedCache get() {
      return INSTANCE;
   }

   public synchronized void attachPipeline(ChatMessagePipeline var1) {
      this.ensurePrefsLoaded();
      if (var1 != null && this.attachedPipeline != var1) {
         this.attachedPipeline = var1;
         var1.addChatListener(this::onChat);
         var1.addAlertListener(this::onAlert);
         var1.addFollowListener(this::onFollow);
      }
   }

   private void onChat(IncomingChatMessage var1) {
      if (var1 != null && !var1.isLikeEvent()) {
         long var2 = var1.timestampMs > 0L ? var1.timestampMs : System.currentTimeMillis();
         String var4 = var1.displayName != null && !var1.displayName.isBlank() ? var1.displayName : var1.username;
         String var5 = var1.filteredMessage != null && !var1.filteredMessage.isBlank() ? var1.filteredMessage : var1.rawMessage;
         boolean var6 = var1.isDonationOrPaid();
         String var7 = var1.badgeLabel != null ? var1.badgeLabel : "";
         String var8 = var1.amountLabel != null ? var1.amountLabel : "";
         String var9 = var1.avatarUrl != null ? var1.avatarUrl.trim() : "";
         StreamNotchFeedCache.FeedEntry var10 = new StreamNotchFeedCache.FeedEntry(var2, var1.platform, var4, var5 == null ? "" : var5, var6, var7, var8, var9);
         synchronized (this.lock) {
            this.pushFeedLocked(var10);
            if (var6) {
               this.pushDonationLocked(var10);
            }

            this.chatTimestamps.addLast(var2);
            this.pruneChatRateLocked(System.currentTimeMillis());
         }
      }
   }

   private void onFollow(StreamFollowEvent var1) {
      if (var1 != null) {
         long var2 = var1.timestampMs > 0L ? var1.timestampMs : System.currentTimeMillis();
         String var4 = var1.preferredName();
         String var5 = var1.avatarUrl != null ? var1.avatarUrl.trim() : "";
         if (var1.isLike()) {
            int var18 = Math.max(1, var1.count);
            synchronized (this.lock) {
               StreamNotchFeedCache.FeedEntry var8 = this.feed.peekFirst();
               if (var8 != null && "LIKE".equals(var8.badgeText()) && var4.equalsIgnoreCase(var8.author()) && var2 - var8.timestampMs() <= 4500L) {
                  int var9 = 1;
                  String var10 = var8.amountText();
                  if (var10 != null && var10.startsWith("x")) {
                     try {
                        var9 = Math.max(1, Integer.parseInt(var10.substring(1).trim()));
                     } catch (NumberFormatException var15) {
                     }
                  }

                  int var11 = var9 + var18;
                  String var12 = !var5.isEmpty() ? var5 : var8.avatarUrl();
                  this.feed.pollFirst();
                  this.pushFeedLocked(
                     new StreamNotchFeedCache.FeedEntry(var2, var1.platform, var4, "Menyukai live ♥ x" + var11, false, "LIKE", "x" + var11, var12)
                  );
               } else {
                  this.pushFeedLocked(
                     new StreamNotchFeedCache.FeedEntry(var2, var1.platform, var4, "Menyukai live ♥ x" + var18, false, "LIKE", "x" + var18, var5)
                  );
               }
            }
         } else {
            StreamNotchFeedCache.FeedEntry var6 = new StreamNotchFeedCache.FeedEntry(
               var2, var1.platform, var4, "Mulai mengikuti live!", false, "FOLLOW", "", var5
            );
            synchronized (this.lock) {
               this.pushFeedLocked(var6);
            }
         }
      }
   }

   private void onAlert(StreamAlertEvent var1) {
      if (var1 != null) {
         long var2 = var1.timestampMs > 0L ? var1.timestampMs : System.currentTimeMillis();
         String var4 = var1.amountFormatted != null ? var1.amountFormatted.trim() : "";
         String var5;
         if (var1.kind == StreamAlertEvent.AlertKind.TIKTOK_GIFT && !var1.giftName.isEmpty()) {
            var5 = var1.giftCount > 1 ? var1.giftName + " x" + var1.giftCount : var1.giftName;
            if (!var4.isEmpty()) {
               var5 = var5 + " (" + var4 + ")";
            }
         } else {
            var5 = !var4.isEmpty() ? var4 : var1.kind.label;
         }

         String var6 = var1.message == null ? "" : var1.message.trim();
         String var7 = var6.isEmpty() ? var5 : var5 + " - " + var6;
         StreamNotchFeedCache.FeedEntry var8 = new StreamNotchFeedCache.FeedEntry(var2, var1.platform, var1.senderName, var7, true, var1.kind.label, var4);
         synchronized (this.lock) {
            this.pushFeedLocked(var8);
            this.pushDonationLocked(var8);
            this.latestNotchSummary = var1.senderName + ": " + var5;
            this.latestNotchAtMs = var2;
         }

         if (this.ttsEnabled) {
            String var12 = var6.isEmpty() ? var1.senderName + " mengirim " + var5 : var1.senderName + " mengirim " + var5 + ". " + var6;
            this.speakAsync(var12);
         }
      }
   }

   private void pushFeedLocked(StreamNotchFeedCache.FeedEntry var1) {
      this.feed.addFirst(var1);

      while (this.feed.size() > 64) {
         this.feed.removeLast();
      }
   }

   private void pushDonationLocked(StreamNotchFeedCache.FeedEntry var1) {
      this.donations.addFirst(var1);

      while (this.donations.size() > 32) {
         this.donations.removeLast();
      }
   }

   private void pruneChatRateLocked(long var1) {
      long var3 = var1 - 60000L;

      while (!this.chatTimestamps.isEmpty() && this.chatTimestamps.peekFirst() < var3) {
         this.chatTimestamps.removeFirst();
      }
   }

   public List<StreamNotchFeedCache.FeedEntry> feedSnapshot(int var1) {
      synchronized (this.lock) {
         int var3 = Math.min(var1, this.feed.size());
         ArrayList var4 = new ArrayList(var3);
         int var5 = 0;

         for (StreamNotchFeedCache.FeedEntry var7 : this.feed) {
            if (var5++ >= var3) {
               break;
            }

            var4.add(var7);
         }

         return var4;
      }
   }

   public List<StreamNotchFeedCache.FeedEntry> donationSnapshot(int var1) {
      synchronized (this.lock) {
         int var3 = Math.min(var1, this.donations.size());
         ArrayList var4 = new ArrayList(var3);
         int var5 = 0;

         for (StreamNotchFeedCache.FeedEntry var7 : this.donations) {
            if (var5++ >= var3) {
               break;
            }

            var4.add(var7);
         }

         return var4;
      }
   }

   public int chatPerMinute() {
      long var1 = System.currentTimeMillis();
      synchronized (this.lock) {
         this.pruneChatRateLocked(var1);
         return this.chatTimestamps.size();
      }
   }

   public String latestNotchSummaryIfRecent(long var1) {
      long var3 = System.currentTimeMillis();
      synchronized (this.lock) {
         return !this.latestNotchSummary.isEmpty() && var3 - this.latestNotchAtMs <= var1 ? this.latestNotchSummary : "";
      }
   }

   public boolean isTtsEnabled() {
      this.ensurePrefsLoaded();
      return this.ttsEnabled;
   }

   public void setTtsEnabled(boolean var1) {
      this.ensurePrefsLoaded();
      this.ttsEnabled = var1;
      this.savePrefs();
   }

   public boolean isPinned() {
      this.ensurePrefsLoaded();
      return this.pinned;
   }

   public void setPinned(boolean var1) {
      this.ensurePrefsLoaded();
      this.pinned = var1;
      this.savePrefs();
   }

   public void testTtsVoice() {
      this.speakAsync("Tes suara alert donasi LyricsZymu Streamer Hub aktif.");
   }

   public void speakAsync(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.replaceAll("[\\r\\n\"'`$;|&<>\\\\]", " ").replaceAll("\\s+", " ").trim();
         if (!var2.isEmpty()) {
            if (var2.length() > 180) {
               var2 = var2.substring(0, 180);
            }

            String var3 = var2;
            this.ttsPool.submit(() -> runPlatformTts(var3));
         }
      }
   }

   private static void runPlatformTts(String var0) {
      try {
         String var1 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
         ProcessBuilder var2 = null;
         if (var1.contains("win")) {
            String var3 = "Add-Type -AssemblyName System.Speech; $s = New-Object System.Speech.Synthesis.SpeechSynthesizer; $s.Rate = 1; $s.Speak('"
               + var0.replace("'", " ")
               + "')";
            var2 = new ProcessBuilder("powershell", "-NoProfile", "-WindowStyle", "Hidden", "-Command", var3);
         } else if (var1.contains("mac")) {
            var2 = new ProcessBuilder("say", var0);
         } else if (!Files.exists(Path.of("/system/build.prop"))) {
            var2 = new ProcessBuilder("spd-say", var0);
         }

         if (var2 == null) {
            return;
         }

         var2.redirectErrorStream(true);
         Process var11 = var2.start();

         try (InputStream var4 = var11.getInputStream()) {
            var4.readAllBytes();
         } catch (Throwable var9) {
         }

         var11.waitFor(8L, TimeUnit.SECONDS);
         if (var11.isAlive()) {
            var11.destroyForcibly();
         }
      } catch (Throwable var10) {
         Nebula.LOG.debug("[LyricsZymu-TTS] Platform TTS unavailable: {}", new Object[]{var10.toString()});
      }
   }

   private void ensurePrefsLoaded() {
      if (!this.prefsLoaded) {
         synchronized (this) {
            if (!this.prefsLoaded) {
               this.prefsLoaded = true;

               try {
                  Path var2 = ConfigManager.dir().resolve("notch_prefs.properties");
                  if (Files.isRegularFile(var2)) {
                     Properties var3 = new Properties();

                     try (BufferedReader var4 = Files.newBufferedReader(var2, StandardCharsets.UTF_8)) {
                        var3.load(var4);
                     }

                     this.ttsEnabled = Boolean.parseBoolean(var3.getProperty("ttsEnabled", "false"));
                     this.pinned = Boolean.parseBoolean(var3.getProperty("pinned", "false"));
                  }
               } catch (Throwable var10) {
               }
            }
         }
      }
   }

   private synchronized void savePrefs() {
      try {
         Path var1 = ConfigManager.dir();
         if (var1 != null) {
            Files.createDirectories(var1);
            Path var2 = var1.resolve("notch_prefs.properties");
            Properties var3 = new Properties();
            var3.setProperty("ttsEnabled", Boolean.toString(this.ttsEnabled));
            var3.setProperty("pinned", Boolean.toString(this.pinned));

            try (BufferedWriter var4 = Files.newBufferedWriter(var2, StandardCharsets.UTF_8)) {
               var3.store(var4, "LyricsZymu Notch Hub Preferences");
            }
         }
      } catch (Throwable var9) {
      }
   }

   public record FeedEntry(
      long timestampMs, StreamPlatform platform, String author, String message, boolean donationOrAlert, String badgeText, String amountText, String avatarUrl
   ) {
      public FeedEntry(long var1, StreamPlatform var3, String var4, String var5, boolean var6, String var7, String var8) {
         this(var1, var3, var4, var5, var6, var7, var8, "");
      }
   }
}
