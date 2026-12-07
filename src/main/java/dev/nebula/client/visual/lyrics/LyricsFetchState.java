package dev.nebula.client.visual.lyrics;

/** Lifecycle state for asynchronous lyric lookup. */
public enum LyricsFetchState {
    IDLE,
    SEARCHING,
    FOUND_SYNCED,
    FOUND_PLAIN,
    NOT_FOUND,
    ERROR
}
