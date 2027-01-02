package dev.nebulamusicmusic.streambridge.request;

import dev.nebula.client.streamruntime.PlatformRoleKind;
import dev.nebula.client.streamruntime.StreamBgmPolicy;
import dev.nebula.client.streamruntime.StreamEventBus;
import dev.nebula.client.streamruntime.StreamNativeRequests;
import dev.nebula.client.streamruntime.StreamRuntime;
import dev.nebula.client.streamruntime.StreamTrackIdentity;
import dev.nebulamusicmusic.Nebula;
import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;
import dev.nebulamusicmusic.config.ConfigManager;
import dev.nebulamusicmusic.config.NebulaConfig;
import dev.nebulamusicmusic.media.NativeAudioPlayer;
import dev.nebulamusicmusic.media.PlaylistManager;
import dev.nebulamusicmusic.render.TopBar;
import dev.nebulamusicmusic.streambridge.filtering.RequestBlacklistManager;
import dev.nebulamusicmusic.streambridge.pipeline.ChatMessagePipeline;
import dev.nebulamusicmusic.streambridge.pipeline.IncomingChatMessage;
import java.util.List;

/** What the screens call for song requests. The work happens in the native stream runtime. */
public final class StreamRequestManager {
   private final RequestBlacklistManager requestBlacklist;
   private String lastBlacklistStatus = "";
   private long lastBlacklistStatusMs;
   private int bgmTrackCursor;
   private boolean autoBgmPlaying;

   public StreamRequestManager(ChatMessagePipeline pipeline) {
      this(pipeline, new RequestBlacklistManager());
   }

   public StreamRequestManager(ChatMessagePipeline pipeline, RequestBlacklistManager blacklist) {
      this.requestBlacklist = blacklist != null ? blacklist : new RequestBlacklistManager();
   }

   /** Chat commands reach the runtime straight from the connectors. */
   public boolean handleFilteredMessage(IncomingChatMessage message) {
      return false;
   }

   /** Nothing to start by hand: the native driver picks up the queue on its next tick. */
   public void startNextPendingIfIdle() {
   }

   public StreamPlatform currentRequesterPlatform() {
      QueuedSongRequest current = StreamNativeRequests.current();
      return current == null ? null : current.platform;
   }

   public void recordFollower(StreamPlatform platform, String user, String display) {
      if (platform != null) StreamRuntime.get().knownUsers().follower(platform.name(), user, display);
   }

   public void recordGifter(StreamPlatform platform, String user, String display, long amountIdr) {
      if (platform != null) StreamRuntime.get().knownUsers().gifter(platform.name(), user, display, amountIdr);
   }

   public boolean tryStartAutoBgmFallback() {
      NebulaConfig config = ConfigManager.get();
      if (config == null || !config.streamRequestAutoBgmFallback || !config.streamRequestAutoPlay) return false;
      try {
         PlaylistManager playlists = PlaylistManager.get();
         var all = playlists.playlists();
         if (all == null || all.isEmpty()) return false;
         PlaylistManager.Playlist selected = StreamBgmPolicy.select(all, config.streamRequestBgmPlaylistId,
               playlists.selectedPlaylist(), playlist -> playlist.id,
               playlist -> playlist.tracks != null && !playlist.tracks.isEmpty());
         if (selected == null) return false;
         int index = StreamBgmPolicy.nextIndex(this.bgmTrackCursor++, selected.tracks.size());
         this.autoBgmPlaying = true;
         playlists.playPlaylist(selected.id, index);
         TopBar.pushStreamNotice("Auto-BGM: " + selected.name, false);
         return true;
      } catch (Throwable error) {
         this.autoBgmPlaying = false;
         Nebula.LOG.warn("[StreamRequest] Auto-BGM fallback failed", error);
         return false;
      }
   }

   public boolean isAutoBgmPlaying() {
      return this.autoBgmPlaying && StreamNativeRequests.current() == null;
   }

   public List<QueuedSongRequest> pendingApprovalsSnapshot() { return StreamNativeRequests.pending(); }
   public int pendingApprovalCount() { return StreamNativeRequests.pending().size(); }
   public boolean approveRequest(String id) { return StreamNativeRequests.approve(id); }
   public boolean rejectApprovalRequest(String id, boolean blacklist) { return StreamNativeRequests.reject(id, blacklist); }

   public int approveAllPending() {
      int approved = 0;
      for (QueuedSongRequest request : StreamNativeRequests.pending()) {
         if (StreamNativeRequests.approve(request.requestId)) approved++;
      }
      return approved;
   }

   public List<QueuedSongRequest> requestHistorySnapshot() { return StreamNativeRequests.history(); }
   public void clearHistory() { StreamNativeRequests.clearHistory(); }
   public boolean replayHistoryRequest(String id) { return StreamNativeRequests.replay(id); }

   public String skipAndBlacklistCurrentRequest() {
      QueuedSongRequest current = StreamNativeRequests.current();
      NativeAudioPlayer.NativeTrack track = current != null && current.track != null
            ? current.track : NativeAudioPlayer.get().activeTrack();
      String keyword = "";
      if (track != null && track.title != null && !track.title.isBlank()) {
         keyword = track.title.trim();
      } else if (current != null && current.query != null) {
         keyword = current.query.trim();
      }
      if (!keyword.isEmpty()) {
         this.requestBlacklist.addKeyword(keyword);
         this.lastBlacklistStatus = "Skip & Blacklist: " + keyword;
         this.lastBlacklistStatusMs = System.currentTimeMillis();
         TopBar.pushStreamNotice("Skip + Blacklist: " + keyword, true);
      }
      this.skipCurrentRequest();
      return keyword;
   }

   public String lastBlacklistStatus() { return this.lastBlacklistStatus; }
   public long lastBlacklistStatusMs() { return this.lastBlacklistStatusMs; }

   public QueuedSongRequest currentRequest() { return StreamNativeRequests.current(); }

   public String currentRequesterName() {
      QueuedSongRequest current = StreamNativeRequests.current();
      return current == null ? "" : current.requesterDisplayName;
   }

   public boolean hasActiveRequest() { return StreamNativeRequests.current() != null; }
   public List<QueuedSongRequest> queuedRequestsSnapshot() { return StreamNativeRequests.queued(); }
   public int queuedCount() { return StreamNativeRequests.queued().size(); }
   public boolean removeQueuedRequest(String id) { return StreamNativeRequests.remove(id); }
   public boolean moveQueuedRequestToFront(String id) { return StreamNativeRequests.moveToFront(id); }

   /** The screen's test button: send a request through the same path as real chat. */
   public QueuedSongRequest enqueueSimulatedRequest() {
      long now = System.currentTimeMillis();
      StreamRuntime.get().publish(new StreamEventBus.Event(StreamEventBus.Platform.TIKTOK,
            StreamEventBus.Kind.CHAT, "sim-" + now, "surya_craft", "!play Night Dancer imase", "", now,
            PlatformRoleKind.SUB, "surya_craft", ""));
      return null;
   }

   public void skipCurrentRequest() { StreamNativeRequests.skip(); }

   public void clearQueue() {
      StreamNativeRequests.clearQueue();
      this.autoBgmPlaying = false;
   }

   public void resetCooldowns() {
      StreamNativeRequests.resetCooldowns();
   }

   public void shutdown() {
      this.clearQueue();
      this.resetCooldowns();
   }

   public static boolean isSameTrack(NativeAudioPlayer.NativeTrack a, NativeAudioPlayer.NativeTrack b) {
      if (a == null || b == null) return false;
      return StreamTrackIdentity.same(a.ytVideoId, a.title, a.artist, b.ytVideoId, b.title, b.artist);
   }
}
