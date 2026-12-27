package dev.nebulamusicmusic.streambridge.request;

import dev.nebulamusicmusic.streambridge.pipeline.PlatformRoleKind;

public enum RequestAccessMode {
   ALL("Semua Penonton"),
   SUB_AND_VIP("Khusus Follower"),
   DONOR_ONLY("Khusus Gifter / Donatur");

   public final String label;

   RequestAccessMode(String nullxx) {
      this.label = nullxx;
   }

   public boolean isAllowed(PlatformRoleKind var1, double var2) {
      return this.isAllowed(var1, var2, false, false);
   }

   public boolean isAllowed(PlatformRoleKind var1, double var2, boolean var4, boolean var5) {
      return this.isAllowed(var1, var2, var4, var5, 0L, Math.round(Math.max(0.0, var2)), 0L);
   }

   public boolean isAllowed(PlatformRoleKind var1, double var2, boolean var4, boolean var5, long var6, long var8, long var10) {
      if (var1 != PlatformRoleKind.HOST && var1 != PlatformRoleKind.MOD) {
         boolean var12 = StreamRequestRules.meetsMinDonation(var1, Math.max(var8, Math.round(Math.max(0.0, var2))), var5 ? Math.max(var10, 1L) : var10, var6);

         return switch (this) {
            case ALL -> true;
            case SUB_AND_VIP -> var1 == PlatformRoleKind.SUB || var1 == PlatformRoleKind.VIP || var4 || var12;
            case DONOR_ONLY -> var12;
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
