package dev.nebula.client.streamruntime;

import dev.nebulamusicmusic.config.NebulaConfig;
import java.util.ArrayList;

/**
 * Read-only migration boundary for existing persisted settings. Does not start
 * transports or change the legacy configuration. Compiled with Music Hub.
 */
public final class StreamSettingsMigration {
    private StreamSettingsMigration() {}

    public static StreamSettingsSnapshot snapshot(NebulaConfig config) {
        if (config == null) throw new IllegalArgumentException("config");
        var tiers = new ArrayList<StreamLiveTimer.Tier>();
        if (config.streamTimerTiers != null) {
            for (var tier : config.streamTimerTiers) {
                if (tier != null && tier.amountIdr > 0 && tier.addSeconds > 0)
                    tiers.add(new StreamLiveTimer.Tier(tier.amountIdr, Math.min(86400, tier.addSeconds)));
            }
        }
        StreamRequestAccess access = config.streamRequestAccess == null ? StreamRequestAccess.ALL
                : switch (config.streamRequestAccess.name()) {
                    case "SUB_AND_VIP" -> StreamRequestAccess.SUB_AND_VIP;
                    case "DONOR_ONLY" -> StreamRequestAccess.DONOR_ONLY;
                    default -> StreamRequestAccess.ALL;
                };
        return new StreamSettingsSnapshot(
                new StreamChatRules(config.streamBlockedUsers, config.streamBanwords,
                        config.streamFilterBlockWholeMessage),
                new StreamRequestBlacklist(config.requestBlacklist), access,
                config.streamRequestEnabled, config.streamRequestRequireApproval,
                config.streamRequestDonorPriority, config.streamRequestMinDonationIdr,
                config.streamRequestMaxQueue, config.streamRequestMaxPerUser,
                config.streamRequestGlobalCooldownSec, config.streamRequestUserCooldownSec,
                config.streamRequestMaxDurationSec, config.streamRequestDonorMaxDurationSec,
                config.streamRequestVoteSkipThreshold, config.streamRequestAutoPlay,
                config.streamRequestAutoBgmFallback, config.streamRequestBgmPlaylistId,
                new StreamRuntime.TimerPolicy(config.streamTimerEnabled, tiers,
                        config.streamTimerAutoMultiple, config.streamTimerCoinRateIdr,
                        config.streamTimerPer1kSec),
                config.streamTimerRemainingMs, config.streamTimerRunning);
    }
}
