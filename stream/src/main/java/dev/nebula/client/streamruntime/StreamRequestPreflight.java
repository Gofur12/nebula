package dev.nebula.client.streamruntime;

/**
 * Pure request admission checks for the native request pipeline. The caller must
 * hold its reservation lock while reading counts/cooldowns and committing a result.
 * This class does not search, play, mutate queues or consume cooldowns.
 */
public final class StreamRequestPreflight {
    private StreamRequestPreflight() {}

    public record Decision(StreamFeedbackQueue.Kind rejection, String detail) {
        public boolean allowed() { return rejection == null; }
    }

    public static Decision check(StreamSettingsSnapshot settings, StreamEventBus.Event event,
            String query, StreamKnownUsers users, long currentDonationIdr,
            StreamRequestCooldowns cooldowns, String userKey, long nowMs,
            int ownPending, int totalPendingAndInFlight) {
        java.util.Objects.requireNonNull(settings);
        java.util.Objects.requireNonNull(event);
        java.util.Objects.requireNonNull(users);
        java.util.Objects.requireNonNull(cooldowns);
        if (!settings.requestsEnabled()) return reject(StreamFeedbackQueue.Kind.REJECTED_PERMISSION, "disabled");
        var role = event.role();
        boolean staff = role == PlatformRoleKind.HOST || role == PlatformRoleKind.MOD;
        String platform = event.platform().name();
        boolean follower = users.isFollower(platform, event.user(), event.displayName());
        boolean gifter = users.isGifter(platform, event.user(), event.displayName());
        long known = users.maxGift(platform, event.user(), event.displayName());
        if (!settings.access().allows(role, follower, gifter, currentDonationIdr, known,
                settings.minimumDonationIdr())) {
            boolean min = settings.access() == StreamRequestAccess.DONOR_ONLY
                    && settings.minimumDonationIdr() > 0
                    && (currentDonationIdr > 0 || gifter || known > 0 || role == PlatformRoleKind.DONOR);
            return reject(min ? StreamFeedbackQueue.Kind.REJECTED_MIN_DONATION
                    : StreamFeedbackQueue.Kind.REJECTED_PERMISSION, "");
        }
        String match = settings.blacklist().match(query);
        if (match != null) return reject(StreamFeedbackQueue.Kind.REJECTED_BLACKLIST, match);
        if (!staff && settings.globalCooldownSeconds() > 0 && cooldowns.globalUntil() > nowMs)
            return reject(StreamFeedbackQueue.Kind.REJECTED_COOLDOWN_GLOBAL,
                    Long.toString(cooldowns.globalUntil() - nowMs));
        Long until = cooldowns.userUntil(userKey);
        if (!staff && settings.userCooldownSeconds() > 0 && until != null && until > nowMs)
            return reject(StreamFeedbackQueue.Kind.REJECTED_COOLDOWN_USER, Long.toString(until - nowMs));
        if ((!staff && ownPending >= settings.maxPerUser())
                || totalPendingAndInFlight >= settings.maxQueue())
            return reject(StreamFeedbackQueue.Kind.REJECTED_QUEUE_FULL, "");
        return new Decision(null, "");
    }

    private static Decision reject(StreamFeedbackQueue.Kind kind, String detail) {
        return new Decision(kind, detail);
    }
}
