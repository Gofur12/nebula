package dev.nebula.client.streamruntime;

/** Request metadata independent of the legacy music bridge. */
public record QueueEntry(String requestId, String query, String requesterUsername,
                         String requesterDisplayName, StreamEventBus.Platform platform,
                         PlatformRoleKind role, double donationAmount, long requestedAtMs,
                         String requesterAvatarUrl) {
    public QueueEntry {
        requestId = requestId == null ? "" : requestId;
        query = query == null ? "" : query;
        requesterUsername = requesterUsername == null ? "" : requesterUsername;
        requesterDisplayName = requesterDisplayName == null || requesterDisplayName.isEmpty()
                ? requesterUsername : requesterDisplayName;
        platform = platform == null ? StreamEventBus.Platform.YOUTUBE : platform;
        role = role == null ? PlatformRoleKind.VIEWER : role;
        donationAmount = Double.isFinite(donationAmount) ? Math.max(0, donationAmount) : 0;
        requestedAtMs = requestedAtMs > 0 ? requestedAtMs : System.currentTimeMillis();
        requesterAvatarUrl = requesterAvatarUrl == null ? "" : requesterAvatarUrl.trim();
    }
}
