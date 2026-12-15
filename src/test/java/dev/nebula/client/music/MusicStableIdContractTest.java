package dev.nebula.client.music;

/** Contract checks for stable, collision-resistant music resource identifiers. */
public final class MusicStableIdContractTest {
    private MusicStableIdContractTest() {
    }

    public static void main(String[] args) {
        String first = MusicStableId.sha256("Aa");
        String second = MusicStableId.sha256("BB");
        check(first.length() == 64, "SHA-256 identifiers use 256 bits");
        check(!first.equals(second), "known String.hashCode collision stays distinct");
        check(first.equals(MusicStableId.sha256("Aa")), "same source value stays stable");
        check(first.matches("[0-9a-f]{64}"), "identifier is lowercase hexadecimal");
        System.out.println("Music stable ID contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
