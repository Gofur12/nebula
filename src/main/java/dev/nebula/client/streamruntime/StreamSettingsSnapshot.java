package dev.nebula.client.streamruntime;

import java.util.List;
import java.util.Objects;

/** Immutable settings for the future native runtime session; no UI or transport dependencies. */
public record StreamSettingsSnapshot(StreamChatRules chatRules, StreamRequestBlacklist blacklist,
        StreamRequestAccess access, boolean requestsEnabled, boolean requireApproval,
        boolean donorPriority, long minimumDonationIdr, int maxQueue, int maxPerUser,
        int globalCooldownSeconds, int userCooldownSeconds, int maxDurationSeconds,
        int donorMaxDurationSeconds, int voteSkipThreshold, boolean autoPlay,
        boolean autoBgmFallback, String bgmPlaylistId, StreamRuntime.TimerPolicy timerPolicy,
        long timerRemainingMs, boolean timerRunning) {
    public StreamSettingsSnapshot {
        chatRules = Objects.requireNonNull(chatRules);
        blacklist = Objects.requireNonNull(blacklist);
        access = Objects.requireNonNull(access);
        timerPolicy = Objects.requireNonNull(timerPolicy);
        minimumDonationIdr = StreamRequestRules.clampMinDonationIdr(minimumDonationIdr);
        maxQueue = Math.max(1, Math.min(200, maxQueue));
        maxPerUser = Math.max(1, Math.min(200, maxPerUser));
        globalCooldownSeconds = Math.max(0, globalCooldownSeconds);
        userCooldownSeconds = Math.max(0, userCooldownSeconds);
        maxDurationSeconds = (int) StreamRequestRules.clampMaxDurationSec(maxDurationSeconds);
        donorMaxDurationSeconds = (int) StreamRequestRules.clampMaxDurationSec(donorMaxDurationSeconds);
        voteSkipThreshold = StreamRequestRules.clampVoteSkipThreshold(voteSkipThreshold);
        bgmPlaylistId = bgmPlaylistId == null ? "" : bgmPlaylistId.trim();
        timerRemainingMs = Math.max(0, Math.min(359999000L, timerRemainingMs));
    }
}
