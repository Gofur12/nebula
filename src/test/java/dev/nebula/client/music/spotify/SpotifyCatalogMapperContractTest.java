package dev.nebula.client.music.spotify;

import dev.nebula.client.music.model.CatalogItem;

import java.util.ArrayList;
import java.util.List;

/** Dependency-free checks for Spotify-to-Nebula catalog mapping. */
public final class SpotifyCatalogMapperContractTest {
    private SpotifyCatalogMapperContractTest() {
    }

    public static void main(String[] args) {
        CatalogItem track = SpotifyCatalogMapper.from(new SpotifyModels.Item(
                "track", "spotify:track:abc", "abc", "Song", "Artist", 187_000L));
        check("Spotify".equals(track.platform()), "platform mapping");
        check("abc".equals(track.id()), "provider ID mapping");
        check(track.type() == CatalogItem.Type.TRACK, "track type mapping");
        check(track.isPlayableTrack(), "track remains single-track playable");
        check("Song".equals(track.title()), "title mapping");
        check("Artist".equals(track.subtitle()), "subtitle mapping");
        check(track.durationMs() == 187_000L, "duration mapping");
        check("spotify:track:abc".equals(track.providerUri()), "Spotify URI retained");
        check(track.externalUri().isEmpty(), "provider URI is not mislabeled as web URL");
        check(track.artworkUri().isEmpty(), "missing artwork is not fabricated");
        check(!track.preview(), "missing preview metadata defaults false");

        CatalogItem album = SpotifyCatalogMapper.from(new SpotifyModels.Item(
                "album", "spotify:album:def", "def", "Album", "Artist", 0L));
        check(album.type() == CatalogItem.Type.ALBUM, "album type mapping");
        check(!album.isPlayableTrack(), "album cannot be treated as a track");

        CatalogItem playlist = SpotifyCatalogMapper.from(new SpotifyModels.Item(
                "playlist", "spotify:playlist:ghi", "ghi", "Playlist", "Owner", 0L));
        check(playlist.type() == CatalogItem.Type.PLAYLIST, "playlist type mapping");
        check(!playlist.isPlayableTrack(), "playlist cannot be treated as a track");

        check(SpotifyCatalogMapper.mapType(" TRACK ") == CatalogItem.Type.TRACK,
                "type matching is trimmed and case-insensitive");
        check(SpotifyCatalogMapper.mapType("episode") == CatalogItem.Type.OTHER,
                "unknown provider type fails closed");
        check(SpotifyCatalogMapper.mapType(null) == CatalogItem.Type.OTHER,
                "null provider type fails closed");

        boolean rejectedNull = false;
        try {
            SpotifyCatalogMapper.from(null);
        } catch (NullPointerException expected) {
            rejectedNull = true;
        }
        check(rejectedNull, "null source item rejected explicitly");

        List<SpotifyModels.Item> providerItems = new ArrayList<>();
        providerItems.add(new SpotifyModels.Item(
                "track", "spotify:track:first", "first", "First", "Artist", 1L));
        providerItems.add(new SpotifyModels.Item(
                "playlist", "spotify:playlist:second", "second", "Second", "Owner", 0L));
        List<CatalogItem> snapshot = SpotifyCatalogMapper.snapshot(providerItems);
        check(snapshot.size() == 2, "provider collection is copied");
        check("first".equals(snapshot.get(0).id())
                && "second".equals(snapshot.get(1).id()), "provider order is preserved");
        providerItems.clear();
        check(snapshot.size() == 2, "snapshot is independent from provider collection mutation");
        boolean immutable = false;
        try {
            snapshot.add(track);
        } catch (UnsupportedOperationException expected) {
            immutable = true;
        }
        check(immutable, "published catalog snapshot is immutable");

        boolean rejectedNullCollection = false;
        try {
            SpotifyCatalogMapper.snapshot(null);
        } catch (NullPointerException expected) {
            rejectedNullCollection = true;
        }
        check(rejectedNullCollection, "null provider collection is rejected");

        System.out.println("Spotify catalog mapper contract checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
