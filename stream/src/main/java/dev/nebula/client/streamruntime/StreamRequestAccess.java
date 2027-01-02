package dev.nebula.client.streamruntime;

/** Native request access policy. The caller supplies platform-scoped role hints. */
public enum StreamRequestAccess {
    ALL, SUB_AND_VIP, DONOR_ONLY;

    public boolean allows(PlatformRoleKind role, boolean follower, boolean gifter,
                          long currentDonationIdr, long knownDonationIdr, long minimumIdr) {
        if (role == PlatformRoleKind.HOST || role == PlatformRoleKind.MOD) return true;
        boolean donor = StreamRequestRules.meetsMinDonation(role,
                Math.max(0L, currentDonationIdr), gifter ? Math.max(1L, knownDonationIdr)
                        : Math.max(0L, knownDonationIdr), minimumIdr);
        return switch (this) {
            case ALL -> true;
            case SUB_AND_VIP -> role == PlatformRoleKind.SUB || role == PlatformRoleKind.VIP
                    || follower || donor;
            case DONOR_ONLY -> donor;
        };
    }
}
