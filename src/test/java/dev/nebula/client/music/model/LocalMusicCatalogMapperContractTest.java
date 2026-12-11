package dev.nebula.client.music.model;

/** Dependency-free contract checks for local-library catalog mapping. */
public final class LocalMusicCatalogMapperContractTest {
    public static void main(String[] args) {
        mapsSourceLocalTrackMetadata();
        handlesMissingMetadataSafely();
        keepsLocalPlaybackLocatorsOutOfCatalog();
        System.out.println("Local music catalog mapper contract checks passed.");
    }

    private static void mapsSourceLocalTrackMetadata() {
        CatalogItem item = LocalMusicCatalogMapper.fromFields(
                "loc-abc123", "Midnight City", "M83", "Hurry Up, We're Dreaming",
                243000L, "content://artwork/album");

        check("Musik HP".equals(item.platform()), "source platform identity must be retained");
        check("loc-abc123".equals(item.id()), "source local ID must be retained");
        check(item.type() == CatalogItem.Type.TRACK, "local library entries are tracks");
        check("Midnight City".equals(item.title()), "title must be retained");
        check("M83 • Hurry Up, We're Dreaming".equals(item.subtitle()),
                "artist and parent-folder album label must be combined");
        check(item.durationMs() == 243000L, "duration must be retained");
        check("content://artwork/album".equals(item.artworkUri()), "artwork must be retained");
        check(item.externalUri().isEmpty(), "local files must not invent an external URL");
        check(item.providerUri().isEmpty(), "local files must not invent a provider URI");
        check(!item.preview(), "local library entries are not marked as previews");
        check(item.isPlayableTrack(), "local entry remains a track catalog item");

        CatalogItem sameLabel = LocalMusicCatalogMapper.fromFields(
                "loc-same", "Song", "Artist", " artist ", 1L, "");
        check("Artist".equals(sameLabel.subtitle()),
                "duplicate artist and parent-folder labels must not be repeated");

        CatalogItem folderOnly = LocalMusicCatalogMapper.fromFields(
                "loc-folder", "Song", null, "  Folder  ", 1L, "");
        check("Folder".equals(folderOnly.subtitle()),
                "parent-folder label remains visible when artist is missing");

        CatalogItem whitespaceOnly = LocalMusicCatalogMapper.fromFields(
                "loc-empty", "Song", "  ", "  ", 1L, "");
        check(whitespaceOnly.subtitle().isEmpty(),
                "whitespace-only artist and folder labels produce an empty subtitle");
    }

    private static void handlesMissingMetadataSafely() {
        CatalogItem item = LocalMusicCatalogMapper.fromFields(
                null, null, null, null, -10L, null);

        check(item.platform().equals("Musik HP"), "platform must be stable");
        check(item.id().isEmpty(), "missing ID must normalize to empty");
        check(item.title().isEmpty(), "missing title must normalize to empty");
        check(item.subtitle().isEmpty(), "missing subtitle must normalize to empty");
        check(item.durationMs() == 0L, "negative duration must clamp to zero");
        check(item.artworkUri().isEmpty(), "missing artwork must normalize to empty");
    }

    private static void keepsLocalPlaybackLocatorsOutOfCatalog() {
        // The mapper API intentionally accepts metadata only: no Path,
        // localPath, streamUrl, or resolved playback URI can be supplied.
        CatalogItem item = LocalMusicCatalogMapper.fromFields(
                "loc-file", "Track", "Artist", "Folder", 0L, "");
        check(item.externalUri().isEmpty(), "catalog must not expose local file URI");
        check(item.providerUri().isEmpty(), "catalog must not expose a playback locator");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
