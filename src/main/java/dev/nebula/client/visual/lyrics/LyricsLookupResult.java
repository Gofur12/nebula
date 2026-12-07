package dev.nebula.client.visual.lyrics;

/** Result of resolving lyrics for one media track. */
public record LyricsLookupResult(
        String trackKey,
        LyricsDocument document,
        LyricsFetchState state,
        String message
) {
    public LyricsLookupResult {
        trackKey = trackKey == null ? "" : trackKey;
        document = document == null ? new LyricsDocument(java.util.List.of(), "", false) : document;
        state = state == null ? LyricsFetchState.IDLE : state;
        message = message == null ? "" : message;
    }
}
