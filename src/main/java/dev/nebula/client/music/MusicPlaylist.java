package dev.nebula.client.music;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Persistable user playlist. */
public final class MusicPlaylist {
    public String id;
    public String name;
    public long createdAt;
    public List<MusicPlaylist.Entry> tracks = new ArrayList<>();

    public MusicPlaylist() {
        this(UUID.randomUUID().toString(), "New playlist");
    }

    public MusicPlaylist(String id, String name) {
        this.id = id == null || id.isBlank() ? UUID.randomUUID().toString() : id;
        this.name = name == null || name.isBlank() ? "New playlist" : name.trim();
        this.createdAt = System.currentTimeMillis();
        this.tracks = new ArrayList<>();
    }

    public static final class Entry {
        public String title = "";
        public String artist = "";
        public String album = "";
        public String source = "";
        public String externalId = "";

        public Entry() {}

        public Entry(MusicTrack track) {
            if (track != null) {
                title = track.title;
                artist = track.artist;
                album = track.album;
                source = track.source;
            }
        }
    }
}
