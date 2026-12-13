package dev.nebula.client.music;

/** Dependency-free checks for stale asynchronous catalog callback rejection. */
public final class CatalogRequestGateContractTest {
    private CatalogRequestGateContractTest() {
    }

    public static void main(String[] args) {
        CatalogRequestGate gate = new CatalogRequestGate();
        long first = gate.begin();
        check(gate.isCurrent(first), "first request is current");

        long second = gate.begin();
        check(!gate.isCurrent(first), "new request invalidates older callback");
        check(gate.isCurrent(second), "new request becomes current");

        long disconnectedSearch = gate.begin();
        check(!gate.isCurrent(second),
                "locally rejected search still invalidates previous in-flight callback");

        gate.invalidate();
        check(!gate.isCurrent(disconnectedSearch), "close invalidates pending callback");
        System.out.println("Catalog request gate contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
