package dev.nebulamusicmusic.streambridge;

import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.bridge.SociaBuzzBridge;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.render.StreamHudRenderer;
import dev.nebulamusicmusic.streambridge.filtering.BanwordManager;
import dev.nebulamusicmusic.streambridge.filtering.BlockedUsernameManager;
import dev.nebulamusicmusic.streambridge.filtering.RequestBlacklistManager;
import dev.nebulamusicmusic.streambridge.integration.BridgeStatus;
import dev.nebulamusicmusic.streambridge.integration.SaweriaBridge;
import dev.nebulamusicmusic.streambridge.integration.TikTokLiveBridge;
import dev.nebulamusicmusic.streambridge.integration.YouTubeLiveBridge;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;
import dev.nebulamusicmusic.streambridge.pipeline.StreamLiveMetrics;
import dev.nebulamusicmusic.streambridge.pipeline.StreamNotchFeedCache;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.streambridge.request.StreamRequestManager;
import java.util.Locale;
import java.util.UUID;

public final class StreamBridgeManager {
   private static volatile StreamBridgeManager instance;
   private final BanwordManager banwords;
   private final BlockedUsernameManager blockedUsers;
   private final RequestBlacklistManager requestBlacklist;
   private final ChatMessagePipeline pipeline;
   private final StreamRequestManager requestManager;
   private final YouTubeLiveBridge youtubeBridge;
   private final TikTokLiveBridge tiktokBridge;
   private final SaweriaBridge saweriaBridge;
   private final SociaBuzzBridge sociaBuzzBridge;
   private final dev.nebula.client.streamruntime.YouTubeLiveBridge nativeYoutube = new dev.nebula.client.streamruntime.YouTubeLiveBridge();
   private final dev.nebula.client.streamruntime.TikTokLiveBridge nativeTiktok = new dev.nebula.client.streamruntime.TikTokLiveBridge();
   private final dev.nebula.client.streamruntime.SaweriaBridge nativeSaweria = new dev.nebula.client.streamruntime.SaweriaBridge();
   private final dev.nebula.client.streamruntime.SociaBuzzBridge nativeSociaBuzz = new dev.nebula.client.streamruntime.SociaBuzzBridge();
   private volatile String lastConnectionError = "";

   private StreamBridgeManager() {
      this.banwords = new BanwordManager();
      this.blockedUsers = new BlockedUsernameManager();
      this.requestBlacklist = new RequestBlacklistManager();
      this.pipeline = new ChatMessagePipeline(this.banwords, this.blockedUsers);
      this.requestManager = new StreamRequestManager(this.pipeline, this.requestBlacklist);
      this.pipeline.attachRequestManager(this.requestManager);
      this.youtubeBridge = new YouTubeLiveBridge(this.pipeline);
      this.tiktokBridge = new TikTokLiveBridge(this.pipeline);
      this.saweriaBridge = new SaweriaBridge(this.pipeline);
      this.sociaBuzzBridge = new SociaBuzzBridge(this.pipeline);
      LiveTimerManager.get().attachPipeline(this.pipeline);
      StreamNotchFeedCache.get().attachPipeline(this.pipeline);
      this.syncFromConfig();
   }

   /** Experimental switch, off by default. */
   public static boolean nativeConnectors() {
      NebulaConfig config = ConfigManager.get();
      return config != null && config.streamNativeConnectors;
   }

   public static StreamBridgeManager get() {
      StreamBridgeManager var0 = instance;
      if (var0 == null) {
         synchronized (StreamBridgeManager.class) {
            var0 = instance;
            if (var0 == null) {
               var0 = new StreamBridgeManager();
               instance = var0;
            }
         }
      }

      return var0;
   }

   public void syncFromConfig() {
      this.banwords.reloadFromConfig();
      this.blockedUsers.reloadFromConfig();
      this.requestBlacklist.reloadFromConfig();
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null) {
         this.youtubeBridge.setTarget(var1.streamYoutubeTarget);
         String var2 = resolveTikTokTarget(var1);
         this.tiktokBridge.setTarget(var2);
         this.tiktokBridge.setSignConfig(var1.streamTiktokSignKey);
         this.saweriaBridge.setPort(var1.streamSaweriaPort);
         this.saweriaBridge.setStreamKey(var1.streamSaweriaKey);
         this.sociaBuzzBridge.setOverlayUrl(var1.sociaBuzzOverlayUrl);
         this.nativeYoutube.setTarget(var1.streamYoutubeTarget);
         this.nativeYoutube.setCoinRateIdr(var1.streamTimerCoinRateIdr);
         this.nativeTiktok.setTarget(var2);
         this.nativeTiktok.setSignConfig(var1.streamTiktokSignKey);
         this.nativeSaweria.setPort(var1.streamSaweriaPort);
         this.nativeSaweria.setStreamKey(var1.streamSaweriaKey);
         this.nativeSociaBuzz.setOverlayUrl(var1.sociaBuzzOverlayUrl);
      }

      LiveTimerManager.get().syncFromConfig();
   }

   public static boolean isLocalBridgeTarget(String var0) {
      if (var0 == null) {
         return false;
      }

      String var1 = var0.trim().toLowerCase(Locale.ROOT);
      return var1.startsWith("ws://")
         || var1.startsWith("wss://")
         || var1.startsWith("http://") && !var1.contains("tiktok.com")
         || var1.startsWith("https://") && (var1.contains("127.0.0.1") || var1.contains("localhost"))
         || var1.startsWith("127.0.0.1")
         || var1.startsWith("localhost");
   }

   public static String normalizeLocalBridgeUrl(String var0) {
      String var1 = var0 == null ? "" : var0.trim();
      if (var1.isEmpty()) {
         return "ws://127.0.0.1:21213";
      }

      String var2 = var1.toLowerCase(Locale.ROOT);
      return !var2.startsWith("ws://") && !var2.startsWith("wss://") && !var2.startsWith("http://") && !var2.startsWith("https://") ? "ws://" + var1 : var1;
   }

   public static String resolveTikTokTarget(NebulaConfig var0) {
      if (var0 == null) {
         return "";
      } else if (var0.streamTiktokLocalMode) {
         return normalizeLocalBridgeUrl(var0.streamTiktokLocalUrl);
      } else if (var0.streamTiktokUsername != null && !var0.streamTiktokUsername.isBlank()) {
         return var0.streamTiktokUsername.trim();
      } else {
         return var0.streamTiktokTarget == null ? "" : var0.streamTiktokTarget.trim();
      }
   }

   public boolean isActivated() {
      return StreamBridgeLicenseManager.isActivated();
   }

   public String lastConnectionError() {
      return this.lastConnectionError == null ? "" : this.lastConnectionError;
   }

   private boolean ensureLicenseReadyForConnect() {
      if (this.isActivated()) {
         this.lastConnectionError = "";
         return true;
      } else {
         this.lastConnectionError = "Nebula Stream siap digunakan";
         StreamHudRenderer.pushSystemWarning(this.lastConnectionError);
         return false;
      }
   }

   public StreamBridgeLicenseManager.LicenseResult activateLicense(String var1) {
      StreamBridgeLicenseManager.LicenseResult var2 = StreamBridgeLicenseManager.activateKey(var1);
      if (var2.valid) {
         this.lastConnectionError = "";
      }

      return var2;
   }

   public StreamBridgeLicenseManager.LicenseResult activateLicense(String var1, String var2) {
      StreamBridgeLicenseManager.LicenseResult var3 = StreamBridgeLicenseManager.activateKey(var1, var2);
      if (var3.valid) {
         this.lastConnectionError = "";
      }

      return var3;
   }

   public boolean connectYouTube(String var1) {
      if (!this.ensureLicenseReadyForConnect()) {
         Nebula.LOG.warn("[Nebula-Stream] YouTube connect blocked: lisensi belum aktif");
         return false;
      }

      this.lastConnectionError = "";
      String var2 = var1 == null ? "" : var1.trim();
      NebulaConfig var3 = ConfigManager.get();
      if (var3 != null) {
         var3.streamYoutubeTarget = var2;
         var3.streamBridgeEnabled = true;
         ConfigManager.save();
      }

      Nebula.LOG.info("[Nebula-Stream-Bridge] Connecting YouTube Live target='{}'", var2);
      if (nativeConnectors()) {
         this.nativeYoutube.setTarget(var2);
         this.nativeYoutube.start();
      } else {
         this.youtubeBridge.setTarget(var2);
         this.youtubeBridge.start();
      }
      return true;
   }

   public void disconnectYouTube() {
      Nebula.LOG.info("[Nebula-Stream-Bridge] Disconnecting YouTube Live");
      this.youtubeBridge.stop();
      this.nativeYoutube.stop();
   }

   public boolean connectTikTok(String var1) {
      String var2 = var1 == null ? "" : var1.trim();
      boolean var3 = isLocalBridgeTarget(var2);
      return this.connectTikTokByMode(var3, var2);
   }

   public boolean connectTikTokByMode(boolean var1, String var2) {
      String var3 = var2 == null ? "" : var2.trim();
      NebulaConfig var4 = ConfigManager.get();
      String var5 = var4 != null && var4.streamTiktokSignKey != null ? var4.streamTiktokSignKey.trim() : "";
      if (!var1 && isLocalBridgeTarget(var5)) {
         var1 = true;
         var3 = var5;
      } else if (!var1 && isLocalBridgeTarget(var3)) {
         var1 = true;
      }

      if (var1) {
         var3 = normalizeLocalBridgeUrl(var3);
      }

      this.lastConnectionError = "";
      if (var4 != null) {
         var4.streamTiktokLocalMode = var1;
         if (var1) {
            var4.streamTiktokLocalUrl = var3;
            var4.streamTiktokTarget = var3;
         } else {
            var4.streamTiktokUsername = var3;
            var4.streamTiktokTarget = var3;
         }

         var4.streamBridgeEnabled = true;
         ConfigManager.save();
      }

      Nebula.LOG.info("[Nebula-Stream-Bridge] Connecting TikTok Live (localMode={}) target='{}'", var1, var3);
      if (var4 != null) {
         this.tiktokBridge.setSignConfig(var4.streamTiktokSignKey);
      }

      if (nativeConnectors()) {
         if (var4 != null) this.nativeTiktok.setSignConfig(var4.streamTiktokSignKey);
         this.nativeTiktok.setTarget(var3);
         this.nativeTiktok.start();
      } else {
         this.tiktokBridge.setTarget(var3);
         this.tiktokBridge.start();
      }
      return true;
   }

   public void disconnectTikTok() {
      Nebula.LOG.info("[Nebula-Stream-Bridge] Disconnecting TikTok Live");
      this.tiktokBridge.stop();
      this.nativeTiktok.stop();
   }

   public boolean startSaweria(int var1) {
      NebulaConfig var2 = ConfigManager.get();
      return this.startSaweria(var1, var2 != null ? var2.streamSaweriaKey : "");
   }

   public boolean startSaweria(int var1, String var2) {
      if (!this.ensureLicenseReadyForConnect()) {
         Nebula.LOG.warn("[Nebula-Stream-Bridge] Saweria start blocked: lisensi belum aktif");
         return false;
      }

      this.lastConnectionError = "";
      int var3 = parseSaweriaPort(var2, var1);
      String var4 = var2 == null ? "" : var2.trim();
      NebulaConfig var5 = ConfigManager.get();
      if (var5 != null) {
         var5.streamSaweriaPort = var3;
         var5.streamSaweriaKey = var4;
         var5.streamSaweriaEnabled = true;
         var5.streamBridgeEnabled = true;
         ConfigManager.save();
      }

      Nebula.LOG.info("[Nebula-Stream-Bridge] Starting Saweria webhook on port {}", var3);
      if (nativeConnectors()) {
         this.nativeSaweria.setPort(var3);
         this.nativeSaweria.setStreamKey(var4);
         this.nativeSaweria.start();
      } else {
         this.saweriaBridge.setPort(var3);
         this.saweriaBridge.setStreamKey(var4);
         this.saweriaBridge.start();
      }
      return true;
   }

   private static int parseSaweriaPort(String var0, int var1) {
      int var2 = var1 >= 1024 && var1 <= 65535 ? var1 : 21214;
      if (var0 != null && !var0.isBlank()) {
         String var3 = var0.trim();
         if (var3.matches("\\d{4,5}")) {
            try {
               int var4 = Integer.parseInt(var3);
               if (var4 >= 1024 && var4 <= 65535) {
                  return var4;
               }
            } catch (NumberFormatException var9) {
            }
         }

         int var10 = var3.lastIndexOf(58);
         if (var10 > 0 && var10 + 1 < var3.length()) {
            int var5 = var3.indexOf(47, var10);
            String var6 = var5 > var10 ? var3.substring(var10 + 1, var5) : var3.substring(var10 + 1);
            if (var6.matches("\\d{4,5}")) {
               try {
                  int var7 = Integer.parseInt(var6);
                  if (var7 >= 1024 && var7 <= 65535) {
                     return var7;
                  }
               } catch (NumberFormatException var8) {
               }
            }
         }

         return var2;
      } else {
         return var2;
      }
   }

   public void stopSaweria() {
      Nebula.LOG.info("[Nebula-Stream-Bridge] Stopping Saweria webhook");
      NebulaConfig var1 = ConfigManager.get();
      if (var1 != null) {
         var1.streamSaweriaEnabled = false;
         ConfigManager.save();
      }

      this.saweriaBridge.stop();
      this.nativeSaweria.stop();
   }

   public boolean connectSociaBuzz(String var1) {
      if (!this.ensureLicenseReadyForConnect()) {
         Nebula.LOG.warn("[Nebula-Stream-Bridge] SociaBuzz connect blocked: lisensi belum aktif");
         return false;
      }

      this.lastConnectionError = "";
      String var2 = var1 == null ? "" : var1.trim();
      NebulaConfig var3 = ConfigManager.get();
      if (var3 != null) {
         var3.sociaBuzzOverlayUrl = var2;
         var3.streamBridgeEnabled = true;
         ConfigManager.save();
      }

      Nebula.LOG.info("[Nebula-Stream-Bridge] Connecting SociaBuzz overlay={}", SociaBuzzBridge.maskSecret(var2));
      if (nativeConnectors()) {
         this.nativeSociaBuzz.setOverlayUrl(var2);
         this.nativeSociaBuzz.start();
      } else {
         this.sociaBuzzBridge.setOverlayUrl(var2);
         this.sociaBuzzBridge.start();
      }
      return true;
   }

   public void disconnectSociaBuzz() {
      Nebula.LOG.info("[Nebula-Stream-Bridge] Disconnecting SociaBuzz");
      this.sociaBuzzBridge.stop();
      this.nativeSociaBuzz.stop();
   }

   public boolean triggerSociaBuzzTestDonation() {
      return nativeConnectors() ? this.nativeSociaBuzz.triggerTestDonation() : this.sociaBuzzBridge.triggerTestDonation();
   }

   public void disconnectAll() {
      this.youtubeBridge.stop();
      this.nativeYoutube.stop();
      this.tiktokBridge.stop();
      this.nativeTiktok.stop();
      this.saweriaBridge.stop();
      this.nativeSaweria.stop();
      this.sociaBuzzBridge.stop();
      this.nativeSociaBuzz.stop();
   }

   public boolean isAnyConnected() {
      return this.youtube().status() == BridgeStatus.CONNECTED
         || this.tiktok().status() == BridgeStatus.CONNECTED
         || this.saweria().status() == BridgeStatus.CONNECTED
         || this.sociaBuzz().status() == BridgeStatus.CONNECTED;
   }

   public boolean isAnyRunning() {
      return this.youtube().isRunning() || this.tiktok().isRunning() || this.saweria().isRunning() || this.sociaBuzz().isRunning();
   }

   public ChatMessagePipeline pipeline() {
      return this.pipeline;
   }

   public StreamLiveMetrics metrics() {
      return this.pipeline.metrics();
   }

   public BanwordManager banwords() {
      return this.banwords;
   }

   public BlockedUsernameManager blockedUsers() {
      return this.blockedUsers;
   }

   public RequestBlacklistManager requestBlacklist() {
      return this.requestBlacklist;
   }

   public dev.nebulamusicmusic.streambridge.integration.BridgeView youtube() {
      return nativeConnectors() ? this.nativeYoutube : this.youtubeBridge;
   }

   public dev.nebulamusicmusic.streambridge.integration.BridgeView tiktok() {
      return nativeConnectors() ? this.nativeTiktok : this.tiktokBridge;
   }

   public dev.nebulamusicmusic.streambridge.integration.BridgeView saweria() {
      return nativeConnectors() ? this.nativeSaweria : this.saweriaBridge;
   }

   public dev.nebulamusicmusic.streambridge.integration.BridgeView sociaBuzz() {
      return nativeConnectors() ? this.nativeSociaBuzz : this.sociaBuzzBridge;
   }

   public boolean processChatCommand(String var1, String var2) {
      return this.processChatCommand(var1, var2, StreamPlatform.TIKTOK, PlatformRoleKind.VIEWER, 0.0, "");
   }

   public boolean processChatCommand(String var1, String var2, StreamPlatform var3, PlatformRoleKind var4, double var5, String var7) {
      return this.processChatCommand(var1, var2, var3, var4, var5, var7, "");
   }

   public boolean processChatCommand(String var1, String var2, StreamPlatform var3, PlatformRoleKind var4, double var5, String var7, String var8) {
      if (var2 != null && !var2.trim().isEmpty()) {
         String var9 = var1 == null ? "" : var1.trim();
         if (var9.isEmpty()) {
            var9 = "Viewer";
         }

         String var10 = var7 != null && !var7.isEmpty() ? var7 : "cmd-" + UUID.randomUUID();
         IncomingChatMessage var11 = new IncomingChatMessage(
            var10,
            var3 != null ? var3 : StreamPlatform.TIKTOK,
            var9,
            var9,
            var2.trim(),
            var2.trim(),
            var4 != null ? var4 : PlatformRoleKind.VIEWER,
            var4 != null ? var4.badgeText : "",
            System.currentTimeMillis(),
            "",
            var5,
            "",
            var8
         );
         return this.processChatCommand(var11);
      } else {
         return false;
      }
   }

   public void triggerOfflineSimulation() {
      long var1 = System.currentTimeMillis();
      IncomingChatMessage var3 = IncomingChatMessage.chat(
         "sim-chat-" + var1,
         StreamPlatform.TIKTOK,
         "surya_craft",
         "surya_craft",
         "!sr Night Dancer - imase (keren banget streamnya!)",
         PlatformRoleKind.SUB,
         "CHAT",
         ""
      );
      StreamHudRenderer.pushSimulatedChat(var3);
      if (this.requestManager != null) {
         this.requestManager.enqueueSimulatedRequest();
      }
   }

   public boolean processChatCommand(IncomingChatMessage var1) {
      if (var1 == null) {
         return false;
      }

      if (this.blockedUsers != null && this.blockedUsers.isBlocked(var1.username, var1.displayName)) {
         return false;
      }

      IncomingChatMessage var2 = var1;
      if (this.banwords != null && var1.rawMessage != null && !var1.rawMessage.isEmpty()) {
         if (this.banwords.containsBanword(var1.rawMessage)) {
            return false;
         }

         BanwordManager.FilterResult var3 = this.banwords.filterMessage(var1.rawMessage);
         if (var3.blocked) {
            return false;
         }

         if (var3.modified) {
            var2 = var1.withFilteredMessage(var3.filteredText);
         }
      }

      return this.requestManager.handleFilteredMessage(var2);
   }

   public StreamRequestManager requests() {
      return this.requestManager;
   }

   public void shutdown() {
      LiveTimerManager.get().shutdown();
      this.disconnectAll();
      this.requestManager.shutdown();
      this.pipeline.shutdown();
   }
}
