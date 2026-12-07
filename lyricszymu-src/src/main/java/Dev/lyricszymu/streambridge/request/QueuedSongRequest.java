package Dev.lyricszymu.streambridge.request;

import Dev.lyricszymu.media.NativeAudioPlayer;
import Dev.lyricszymu.streambridge.pipeline.PlatformRoleKind;
import Dev.lyricszymu.streambridge.pipeline.StreamPlatform;

public final class QueuedSongRequest {
   public final String requestId;
   public final String query;
   public final NativeAudioPlayer.NativeTrack track;
   public final String requesterUsername;
   public final String requesterDisplayName;
   public final StreamPlatform platform;
   public final PlatformRoleKind role;
   public final double donationAmount;
   public final long requestedAtMs;

   public QueuedSongRequest(
      String var1,
      String var2,
      NativeAudioPlayer.NativeTrack var3,
      String var4,
      String var5,
      StreamPlatform var6,
      PlatformRoleKind var7,
      double var8,
      long var10
   ) {
      this.requestId = var1 == null ? "" : var1;
      this.query = var2 == null ? "" : var2;
      this.track = var3;
      this.requesterUsername = var4 == null ? "" : var4;
      this.requesterDisplayName = var5 != null && !var5.isEmpty() ? var5 : this.requesterUsername;
      this.platform = var6 == null ? StreamPlatform.YOUTUBE : var6;
      this.role = var7 == null ? PlatformRoleKind.VIEWER : var7;
      this.donationAmount = Math.max(0.0, var8);
      this.requestedAtMs = var10 > 0L ? var10 : System.currentTimeMillis();
   }

   public String requesterHandle() {
      String var1 = this.requesterDisplayName.isEmpty() ? this.requesterUsername : this.requesterDisplayName;
      if (var1.isEmpty()) {
         return "@viewer";
      } else {
         return var1.startsWith("@") ? var1 : "@" + var1;
      }
   }

   public String trackKey() {
      return this.track == null ? "" : this.track.key();
   }
}
