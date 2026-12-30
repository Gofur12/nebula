package dev.nebula.client.streamruntime;

import java.util.List;
import java.util.function.Function;

/** Operations on pending approvals. Caller must hold the owning queue lock. */
public final class StreamApprovalQueue {
    private StreamApprovalQueue() {}

    public static <T> T take(List<T> pending, String requestId, Function<T, String> id) {
        if (requestId == null || requestId.isBlank()) return null;
        for (int i = 0; i < pending.size(); i++) {
            T entry = pending.get(i);
            if (entry != null && requestId.equals(id.apply(entry))) {
                pending.remove(i);
                return entry;
            }
        }
        return null;
    }
}
