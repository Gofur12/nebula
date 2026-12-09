package Dev.lyricszymu.streambridge.request;

import Dev.lyricszymu.streambridge.pipeline.PlatformRoleKind;

public enum RequestAccessMode {
   ALL("Semua Penonton"),
   SUB_AND_VIP("Khusus Follower"),
   DONOR_ONLY("Khusus Gifter / Donatur");

   public final String label;

   private RequestAccessMode(String nullxx) {
      this.label = nullxx;
   }

   public boolean isAllowed(PlatformRoleKind var1, double var2) {
      return this.isAllowed(var1, var2, false, false);
   }

   public boolean isAllowed(PlatformRoleKind var1, double var2, boolean var4, boolean var5) {
      if (var1 != PlatformRoleKind.HOST && var1 != PlatformRoleKind.MOD) {
         return switch (this) {
            case ALL -> true;
            case SUB_AND_VIP -> var1 == PlatformRoleKind.SUB || var1 == PlatformRoleKind.VIP || var1 == PlatformRoleKind.DONOR || var4 || var5 || var2 > 0.0;
            case DONOR_ONLY -> var1 == PlatformRoleKind.DONOR || var5 || var2 > 0.0;
         };
      } else {
         return true;
      }
   }

   public RequestAccessMode next() {
      RequestAccessMode[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }
}
