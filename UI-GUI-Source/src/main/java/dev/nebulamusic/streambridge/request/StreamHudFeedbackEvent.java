package dev.nebulamusicmusic.streambridge.request;

import dev.nebulamusicmusic.streambridge.pipeline.StreamPlatform;

public final class StreamHudFeedbackEvent {
   public final StreamHudFeedbackEvent.FeedbackKind kind;
   public final StreamPlatform platform;
   public final String requester;
   public final String trackTitle;
   public final String message;
   public final long timestampMs;

   public StreamHudFeedbackEvent(StreamHudFeedbackEvent.FeedbackKind var1, StreamPlatform var2, String var3, String var4, String var5, long var6) {
      this.kind = var1 == null ? StreamHudFeedbackEvent.FeedbackKind.INFO : var1;
      this.platform = var2 == null ? StreamPlatform.YOUTUBE : var2;
      this.requester = var3 == null ? "" : var3;
      this.trackTitle = var4 == null ? "" : var4;
      this.message = var5 == null ? "" : var5;
      this.timestampMs = var6 > 0L ? var6 : System.currentTimeMillis();
   }

   public boolean isAccepted() {
      return this.kind == StreamHudFeedbackEvent.FeedbackKind.NOW_PLAYING || this.kind == StreamHudFeedbackEvent.FeedbackKind.QUEUED;
   }

   public boolean isRejected() {
      return !this.isAccepted() && this.kind != StreamHudFeedbackEvent.FeedbackKind.INFO && this.kind != StreamHudFeedbackEvent.FeedbackKind.PENDING_APPROVAL;
   }

   public enum FeedbackKind {
      NOW_PLAYING,
      QUEUED,
      REJECTED_COOLDOWN_USER,
      REJECTED_COOLDOWN_GLOBAL,
      REJECTED_QUEUE_FULL,
      REJECTED_DUPLICATE,
      REJECTED_PERMISSION,
      REJECTED_BLACKLIST,
      REJECTED_DURATION,
      REJECTED_MIN_DONATION,
      PENDING_APPROVAL,
      NOT_FOUND,
      INFO;
   }
}
