package Dev.lyricszymu.streambridge.pipeline;

public final class StreamAlertEvent {
   public final String id;
   public final StreamAlertEvent.AlertKind kind;
   public final StreamPlatform platform;
   public final String senderName;
   public final String amountFormatted;
   public final double amountNumeric;
   public final String currency;
   public final String giftName;
   public final int giftCount;
   public final String message;
   public final long timestampMs;

   public StreamAlertEvent(
      String var1,
      StreamAlertEvent.AlertKind var2,
      StreamPlatform var3,
      String var4,
      String var5,
      double var6,
      String var8,
      String var9,
      int var10,
      String var11,
      long var12
   ) {
      this.id = var1 == null ? "" : var1;
      this.kind = var2 == null ? StreamAlertEvent.AlertKind.SAWERIA_DONATION : var2;
      this.platform = var3 == null ? StreamPlatform.SYSTEM : var3;
      this.senderName = var4 != null && !var4.isEmpty() ? var4 : "Anonymous";
      this.amountFormatted = var5 == null ? "" : var5;
      this.amountNumeric = var6;
      this.currency = var8 == null ? "" : var8;
      this.giftName = var9 == null ? "" : var9;
      this.giftCount = Math.max(1, var10);
      this.message = var11 == null ? "" : var11;
      this.timestampMs = var12 > 0L ? var12 : System.currentTimeMillis();
   }

   public static enum AlertKind {
      SUPERCHAT("SuperChat"),
      TIKTOK_GIFT("Gift"),
      SAWERIA_DONATION("Saweria"),
      SOCIABUZZ_DONATION("SociaBuzz"),
      MEMBERSHIP("Member");

      public final String label;

      private AlertKind(String nullxx) {
         this.label = nullxx;
      }
   }
}
