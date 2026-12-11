# Music HTTP Transport Caller Audit

Target: `Gofur12/nebula` / `combat-migration-next`
Reference: `Gofur12/Lyrics-nebula` / `main`

This audit compares the source HTTP call paths with the isolated
`dev.nebula.client.music.net.HttpTransport` scaffold. It is a compatibility
review only: no source caller is rewired in this batch.

## Caller matrix

| Source caller | Current transport path | Observed requirements | Migration decision |
| --- | --- | --- | --- |
| `lyrics/LyricsFetcher.java` | Shared `Dev.lyricszymu.util.Http.get` | UTF-8 text, per-thread absolute deadline (6.5 s search window), per-request timeout capped at 8 s, provider-specific headers, non-2xx status/body inspection | Candidate for the shared transport after deadline, status, redirect and header behavior is matched. Do not wire yet. |
| `media/SpotifyWeb.java` standard API calls | Shared `Http.get` and `Http.send` | Bearer authorization, form-urlencoded token exchange, UTF-8 response, status/body inspection | Candidate after secure redirect handling and request content-type behavior are verified. |
| `media/SpotifyWeb.java` `sendJson` | Dedicated Java `HttpClient` | JSON body, Bearer authorization, JSON content type, 8 s request timeout, 5 s connect timeout, HTTP client redirect policy | Separate path today. Could be adapted later, but must explicitly pass JSON content type and preserve its timeout/redirect semantics. |
| `media/NativeMusicHub.java` provider helpers | Dedicated Java `HttpClient` plus one `HttpURLConnection` path | HTTP/2 preference, custom executor, 6.5 s calls, browser-like/provider-specific headers, gzip decoding, 2 MiB decoded text cap, Range probe with streaming input, response-body streaming | **Do not replace with the current shared transport.** Its buffered UTF-8 response API cannot preserve streaming, Range probing, gzip handling and executor ownership. Keep isolated until a dedicated streaming transport exists. |
| `media/NativeMusicHub.java` stream probe | Dedicated client with `BodyHandlers.ofInputStream` | 4.5 s timeout, `Range: bytes=0-63`, `Accept: */*`, browser User-Agent, reads only a small prefix | Must remain a streaming/range-specific API. |
| `media/NativeMusicHub.java` NetEase/YouTube helpers | Dedicated client with gzip-aware bounded reader | Referer/Origin, custom User-Agent, Accept and Accept-Encoding headers, JSON POST, gzip decompression | Must retain provider headers and decompression behavior; not interchangeable with generic `get`/`send`. |

## Compatibility findings

1. Source `Http.get` computes a request timeout from `DEADLINE` and rejects
   calls with less than 300 ms remaining. The scaffold applies that deadline
   to GET and caps connect/read timeouts by the remaining budget at each
   redirect hop. Source `getBytes` and `send` use fixed 10 s timeouts without
   consulting `DEADLINE`; the scaffold deliberately preserves those semantics.
   This is not yet verified as a strict total wall-clock bound for slow
   streaming responses.
2. Source `HttpClient` uses `Redirect.NORMAL`. The scaffold implements
   redirects manually and changes POST-like methods to GET for 301/302 and 303.
   The current hardening strips credential/cookie headers when the origin
   changes and rejects HTTPS-to-HTTP downgrade redirects. Redirect method
   behavior still needs explicit compatibility tests before wiring.
3. Cross-origin redirects now remove `Authorization`,
   `Proxy-Authorization`, `Cookie` and `Cookie2`; HTTPS-to-HTTP downgrade
   redirects are rejected. Same-origin redirects retain request headers.
   This security change has been reviewed in the diff but has not yet been
   exercised against a local redirect test server.
4. `HttpTransport.send` defaults a non-null body to
   `application/x-www-form-urlencoded`. Spotify JSON calls must explicitly
   supply `Content-Type: application/json`; the current scaffold does not
   provide a dedicated JSON convenience method.
5. The scaffold buffers each response and enforces 2 MiB text / 16 MiB binary
   caps. Source generic text requests used `BodyHandlers.ofString` without
   this exact cap; the new limits are intentional hardening but must be
   checked against real lyric/provider response sizes before rollout.
6. The scaffold's read timeout is an inactivity timeout, not necessarily the
   same total request deadline enforced by Java `HttpRequest.timeout`.
7. The source Spotify JSON client prefers HTTP/2 and has its own 5 s connect
   timeout. The scaffold uses `HttpURLConnection` with a 4 s connect timeout;
   do not claim protocol or timeout equivalence.
8. `NativeMusicHub` is intentionally excluded from this transport migration.
   A later Android-compatible streaming transport must support bounded stream
   reads, gzip decoding, Range requests, response headers, custom executors or
   caller-owned scheduling, and provider-specific timeouts.

## Safe integration order

- [x] Enumerate shared helper callers in LyricsFetcher and SpotifyWeb.
- [x] Identify independent Spotify JSON and NativeMusicHub HTTP paths.
- [x] Record provider-specific requirements and incompatibilities.
- [x] Strip Authorization, Proxy-Authorization, Cookie and Cookie2 on cross-origin redirects; reject HTTPS-to-HTTP downgrade redirects.
- [x] Preserve source timeout semantics: apply the thread deadline to GET only; retain fixed 10 s timeouts for binary GET and send. GET connect/read timeouts are capped by the remaining budget at each redirect hop. This is not yet verified as a strict total wall-clock bound under a continuously streaming response.
- [x] Add dependency-free local-server tests for same-origin/cross-origin credential redirects, 301/302/303 POST-to-GET, 307/308 method/body preservation, GET deadline expiry, defensive response-byte copies, form content-type, JSON content-type/body, non-2xx error-body preservation, and rejection of text responses above 2 MiB.
- [x] Attach `httpTransportContractTest` to Gradle `check`, so the normal `build` lifecycle invokes the contract suite and CI cannot skip it.
- [x] Isolate contract compilation from the Minecraft main source set and add a dedicated CI step before the full build.
- [ ] Add HTTPS-downgrade integration test with a certificate-backed TLS fixture; current local HTTP fixtures do not exercise TLS downgrade behavior.
- [ ] Compare all redirect, JSON and timeout semantics against source callers.
- [ ] Measure actual response sizes before enabling the new caps for callers.
- [ ] Wire only compatible LyricsFetcher / SpotifyWeb call paths after tests.
- [ ] Design a separate streaming transport for NativeMusicHub; do not force it
      through the buffered helper.

## Scope protection

No feature implementation, UI, keybind, lifecycle callback, mixin, or source
caller was changed by this audit. Lyrics and Style Lyrics remain protected.

A dependency-free contract test harness now lives at
`src/test/java/dev/nebula/client/music/net/HttpTransportContractTest.java` and
is exposed through the Gradle task `httpTransportContractTest`. The task compiles only `HttpTransport.java` and its JDK-only test harness into
an isolated output directory, so it does not require compiling the full
Minecraft source set. CI now invokes it in a dedicated step before the full
build, and Gradle `check` also depends on it. The first full workflow run
reached `:compileJava` and failed on seven unresolved music UI types
(`MusicArtworkRef`, `SpotifyApiClient.Device/Playlist/Track`, and
`LyricsStyleHudRenderer`); therefore the contract test itself has not yet been
confirmed as passing. Those missing integration types are deliberately not
replaced with placeholders in this transport-only batch.
