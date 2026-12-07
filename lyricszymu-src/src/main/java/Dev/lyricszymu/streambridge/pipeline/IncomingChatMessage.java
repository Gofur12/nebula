package Dev.lyricszymu.streambridge.pipeline;

import java.util.Objects;

public final class IncomingChatMessage {
   public final String id;
   public final StreamPlatform platform;
   public final String username;
   public final String displayName;
   public final String rawMessage;
   public final String filteredMessage;
   public final PlatformRoleKind role;
   public final String badgeLabel;
   public final long timestampMs;
   public final String amountLabel;
   public final double amountNumeric;
   public final String currency;

   public IncomingChatMessage(
      String var1,
      StreamPlatform var2,
      String var3,
      String var4,
      String var5,
      String var6,
      PlatformRoleKind var7,
      String var8,
      long var9,
      String var11,
      double var12,
      String var14
   ) {
      this.id = var1 == null ? "" : var1;
      this.platform = var2 == null ? StreamPlatform.SYSTEM : var2;
      this.username = var3 == null ? "" : var3;
      this.displayName = var4 != null && !var4.isEmpty() ? var4 : this.username;
      this.rawMessage = var5 == null ? "" : var5;
      this.filteredMessage = var6 == null ? this.rawMessage : var6;
      this.role = var7 == null ? PlatformRoleKind.VIEWER : var7;
      this.badgeLabel = var8 == null ? this.role.badgeText : var8;
      this.timestampMs = var9 > 0L ? var9 : System.currentTimeMillis();
      this.amountLabel = var11 == null ? "" : var11;
      this.amountNumeric = var12;
      this.currency = var14 == null ? "" : var14;
   }

   public static IncomingChatMessage chat(String var0, StreamPlatform var1, String var2, String var3, String var4, PlatformRoleKind var5, String var6) {
      return new IncomingChatMessage(var0, var1, var2, var3, var4, var4, var5, var6, System.currentTimeMillis(), "", 0.0, "");
   }

   public IncomingChatMessage withFilteredMessage(String var1) {
      return Objects.equals(this.filteredMessage, var1)
         ? this
         : new IncomingChatMessage(
            this.id,
            this.platform,
            this.username,
            this.displayName,
            this.rawMessage,
            var1,
            this.role,
            this.badgeLabel,
            this.timestampMs,
            this.amountLabel,
            this.amountNumeric,
            this.currency
         );
   }

   public boolean isDonationOrPaid() {
      return this.role == PlatformRoleKind.DONOR || !this.amountLabel.isEmpty() || this.amountNumeric > 0.0;
   }
}
