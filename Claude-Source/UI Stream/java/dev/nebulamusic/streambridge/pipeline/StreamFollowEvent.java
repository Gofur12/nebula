package dev.nebulamusicmusic.streambridge.pipeline;

import java.util.Locale;

public final class StreamFollowEvent {
   public final StreamFollowEvent.Kind kind;
   public final String id;
   public final StreamPlatform platform;
   public final String username;
   public final String displayName;
   public final int count;
   public final long timestampMs;
   public final String avatarUrl;

   public StreamFollowEvent(String var1, StreamPlatform var2, String var3, String var4, long var5) {
      this(StreamFollowEvent.Kind.FOLLOW, var1, var2, var3, var4, 1, var5, "");
   }

   public StreamFollowEvent(String var1, StreamPlatform var2, String var3, String var4, long var5, String var7) {
      this(StreamFollowEvent.Kind.FOLLOW, var1, var2, var3, var4, 1, var5, var7);
   }

   public StreamFollowEvent(StreamFollowEvent.Kind var1, String var2, StreamPlatform var3, String var4, String var5, int var6, long var7) {
      this(var1, var2, var3, var4, var5, var6, var7, "");
   }

   public StreamFollowEvent(StreamFollowEvent.Kind var1, String var2, StreamPlatform var3, String var4, String var5, int var6, long var7, String var9) {
      this.kind = var1 != null ? var1 : StreamFollowEvent.Kind.FOLLOW;
      this.id = var2 == null ? "" : var2.trim();
      this.platform = var3 != null ? var3 : StreamPlatform.TIKTOK;
      String var10 = var4 == null ? "" : var4.trim();
      String var11 = var5 == null ? "" : var5.trim();
      this.username = var10.isEmpty() ? (var11.isEmpty() ? "Penonton" : var11) : var10;
      this.displayName = var11.isEmpty() ? this.username : var11;
      this.count = Math.max(1, var6);
      this.timestampMs = var7 > 0L ? var7 : System.currentTimeMillis();
      this.avatarUrl = var9 == null ? "" : var9.trim();
   }

   public static StreamFollowEvent like(String var0, StreamPlatform var1, String var2, String var3, int var4, long var5) {
      return new StreamFollowEvent(StreamFollowEvent.Kind.LIKE, var0, var1, var2, var3, var4, var5, "");
   }

   public static StreamFollowEvent like(String var0, StreamPlatform var1, String var2, String var3, int var4, long var5, String var7) {
      return new StreamFollowEvent(StreamFollowEvent.Kind.LIKE, var0, var1, var2, var3, var4, var5, var7);
   }

   public StreamFollowEvent withAvatarUrl(String var1) {
      String var2 = var1 == null ? "" : var1.trim();
      return !var2.isEmpty() && !var2.equals(this.avatarUrl)
         ? new StreamFollowEvent(this.kind, this.id, this.platform, this.username, this.displayName, this.count, this.timestampMs, var2)
         : this;
   }

   public boolean isLike() {
      return this.kind == StreamFollowEvent.Kind.LIKE;
   }

   public String preferredName() {
      return !this.displayName.isEmpty() ? this.displayName : this.username;
   }

   public String viewerKey() {
      String var1 = this.username != null && !this.username.isEmpty() ? this.username : this.displayName;
      String var2 = var1 == null ? "penonton" : var1.trim().toLowerCase(Locale.ROOT);

      while (var2.startsWith("@")) {
         var2 = var2.substring(1);
      }

      if (var2.isEmpty()) {
         var2 = "penonton";
      }

      String var3 = this.platform != null ? this.platform.name() : "TIKTOK";
      return var3 + "|" + var2;
   }

   public enum Kind {
      FOLLOW,
      LIKE;
   }
}
