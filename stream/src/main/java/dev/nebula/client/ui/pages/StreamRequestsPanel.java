package dev.nebula.client.ui.pages;

import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import dev.nebulamusicmusic.streambridge.StreamBridgeManager;
import dev.nebulamusicmusic.streambridge.request.QueuedSongRequest;
import dev.nebulamusicmusic.streambridge.request.StreamRequestManager;

/** Antrean request lagu di halaman Live Stream. */
final class StreamRequestsPanel {
    private StreamRequestsPanel() {}

    static int render(Ui ui, UiState st, int x, int y, int w) {
        StreamRequestManager requests = StreamBridgeManager.get().requests();
        int half = Math.max(1, (w - 5) / 2);

        y = ui.section("Now playing", x, y, w);
        QueuedSongRequest current = requests.currentRequest();
        y = line(ui, x, y, w, current == null ? "Tidak ada request yang diputar" : describe(current));
        if (ui.button("req:skip", x, y, half, 22, "Skip", true)) requests.skipCurrentRequest();
        if (ui.button("req:test", x + half + 5, y, half, 22, "Tes request", false)) {
            requests.enqueueSimulatedRequest();
            st.toast("Request percobaan dikirim", false);
        }
        y += 28;

        y = ui.section("Menunggu persetujuan", x, y, w);
        for (QueuedSongRequest item : requests.pendingApprovalsSnapshot()) {
            y = line(ui, x, y, w, describe(item));
            if (ui.button("req:ok:" + item.requestId, x, y, half, 20, "Terima", true)) {
                requests.approveRequest(item.requestId);
            }
            if (ui.button("req:no:" + item.requestId, x + half + 5, y, half, 20, "Tolak", false)) {
                requests.rejectApprovalRequest(item.requestId, false);
            }
            y += 26;
        }

        y = ui.section("Antrean", x, y, w);
        for (QueuedSongRequest item : requests.queuedRequestsSnapshot()) {
            y = line(ui, x, y, w, describe(item));
            if (ui.button("req:top:" + item.requestId, x, y, half, 20, "Ke depan", false)) {
                requests.moveQueuedRequestToFront(item.requestId);
            }
            if (ui.button("req:del:" + item.requestId, x + half + 5, y, half, 20, "Hapus", false)) {
                requests.removeQueuedRequest(item.requestId);
            }
            y += 26;
        }
        if (ui.button("req:clear", x, y, w, 22, "Kosongkan antrean", false)) requests.clearQueue();
        y += 28;

        y = ui.section("Riwayat", x, y, w);
        int row = 0;
        for (QueuedSongRequest item : requests.requestHistorySnapshot()) {
            if (row >= 20) break;
            y = line(ui, x, y, w, describe(item));
            if (ui.button("req:replay:" + row++, x, y, w, 20, "Putar lagi", false)) {
                requests.replayHistoryRequest(item.requestId);
            }
            y += 26;
        }
        if (ui.button("req:history", x, y, w, 22, "Hapus riwayat", false)) requests.clearHistory();
        return y + 28;
    }

    private static int line(Ui ui, int x, int y, int w, String text) {
        ui.text(ui.fit(text, w - 12), x + 6, y + 2, Ui.TEXT);
        return y + 14;
    }

    private static String describe(QueuedSongRequest item) {
        String title = item.track != null && item.track.title != null ? item.track.title : item.query;
        return title + " - " + item.requesterDisplayName;
    }
}
