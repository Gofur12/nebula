# Music Subsystem Integration Contract

Target branch: `combat-migration-next`

This document defines the destination-side boundary for integrating the
LyricsZymu music features into Nebula Client. It is intentionally a contract,
not a second Fabric entrypoint and not an active subsystem implementation.

## Destination ownership

- `dev.nebula.client.NebulaClient` remains the only client initializer.
- The music subsystem must be initialized from that initializer exactly once,
  after Nebula's configuration is available.
- The source `LyricsZymuClient` must not be added to
  `fabric.mod.json`. Its initializer currently owns source-specific
  registrations and must be decomposed before its code is reused.
- No music UI page, keybinding, tick callback, render callback, or lifecycle
  callback is registered by merely loading classes.

## Source responsibilities to migrate

The source initializer currently performs these operations:

1. Loads `ConfigManager`.
2. Registers eight music keybindings through `Keys.register()`.
3. Calls `Core.init()`.
4. Adds two HUD elements through `HudElementRegistry`.
5. Registers `Keys::tick` on `END_CLIENT_TICK`.
6. Registers world lyrics rendering on `AFTER_ENTITIES`.
7. Starts and stops `MediaManager` on client lifecycle events.

These responsibilities must be moved individually behind one Nebula-owned
music subsystem entry point. Do not copy the initializer wholesale.

## Important side effects and conflicts

- `Core.init()` also replaces the vanilla HOTBAR renderer with
  `GlassHotbar::wrap` and registers its own tick callback for Spotify and
  app performance logic. These effects must be separated or explicitly
  reconciled before calling it from Nebula.
- Source configuration currently writes under
  `config/lyricszymu/config.json` and `config/lyricszymu/settings.json`.
  Integration must define a Nebula-owned path and an explicit migration policy;
  it must not silently overwrite either source file.
- Source keybindings must be registered once and must not collide with
  `NebulaKeybinds`. The key processing callback must also be registered once.
- Nebula already owns client start/stop and end-tick registrations. Add music
  callbacks to the existing lifecycle ownership rather than adding another
  Fabric entrypoint.
- Source and destination mixin configurations overlap in renderer/network
  areas. Mixin entries must be compared by target, injection point, and
  signature before any merge.

## Required migration order

1. Introduce a Nebula-owned facade with explicit initialize/shutdown methods
   and no static registration side effects.
2. Extract configuration loading and migration without changing feature
   defaults or saved user settings.
3. Extract key registration and tick processing, with duplicate-registration
   protection and conflict checks against Nebula keybinds.
4. Migrate playback/media lifecycle ownership.
5. Migrate lyrics HUD/world rendering and reconcile overlapping mixins.
6. Add the retained music screens into Nebula's existing navigation only after
   the subsystem compiles; do not create parallel menu systems.
7. Verify Java 21 compilation and Minecraft 1.21.11 Fabric runtime, then test
   Android/Zalith and Mobile GLUES separately.

## Preservation rules

Keep Lyrics, Style Lyrics, YouTube Music, Spotify, Music Player, Local Music,
Queue, and Playlist. Do not redesign their behavior during the integration
boundary work. Do not remove supporting decoders, native audio code, runtime
dependencies, or configuration fields based only on name/reference searches.

## Current destination status

- Nebula has one client entrypoint: `dev.nebula.client.NebulaClient`.
- The destination build currently declares JLayer as a nested implementation
  dependency. This does not establish that every source runtime dependency
  has been migrated.
- `dev.nebula.client.music.MusicSubsystem` now provides an explicit backend lifecycle boundary with idempotent initialize/shutdown calls and failed-initialization cleanup.
- The facade is not wired into `NebulaClient` yet and has no concrete music backend; it adds no Fabric registrations, UI, mixins, or feature behavior.

## Source callback and rendering collision matrix

The source initializer and both mixin manifests were re-read against the current
source and destination branches. The following are concrete integration hazards,
not permission to register or merge them:

| Source responsibility | Existing Nebula ownership | Required treatment |
| --- | --- | --- |
| `ClientTickEvents.END_CLIENT_TICK` via `Keys::tick` | Nebula already owns an END_CLIENT_TICK callback | Extract key processing behind the single Nebula lifecycle owner; do not register the source initializer |
| `ClientTickEvents.END_CLIENT_TICK` via `Core::tick` | Same existing Nebula tick lifecycle | Fold only the needed behavior into the one owner after source config/API extraction |
| `HudElementRegistry.replaceElement(VanillaHudElements.HOTBAR, GlassHotbar::wrap)` | Nebula has its own HUD/render mixins and vanilla rendering behavior | Do not call `Core.init()` wholesale; this would replace the vanilla hotbar |
| Source HUD IDs `world_lyrics` and `top_bar` | Nebula has an existing HUD and screen system | Reconcile element IDs, render order, and ownership before registration |
| Source `WorldRenderEvents.AFTER_ENTITIES` for lyrics | Nebula already owns world rendering mixins, including `LevelRendererMixin` | Keep a single render owner and explicitly reconcile render stage/shader ordering |
| Source `LevelRendererMixin` | Nebula also declares `LevelRendererMixin` | Same target class: compare injection points, descriptors, priority, and cancellation behavior before merging |
| Source `ClientPacketListenerAccessor` | Nebula declares `ClientPacketListenerMixin` | Same Minecraft target area: inspect accessor/injection requirements and avoid duplicate or conflicting target declarations |

The source manifest is `required: true`; Nebula's manifest is
`required: false`. Do not simply add the source mixin config alongside
Nebula's and assume compatibility. The source client initializer also owns
configuration loading, eight key registrations, HUD/render registrations, and
MediaManager lifecycle. It must remain excluded from Nebula's
`fabric.mod.json`; only decomposed source responsibilities may be adopted.

The source's `Core.init()` additionally loads/saves its own settings and
replaces the vanilla hotbar renderer. This is an explicit reason not to invoke
the source initializer or `Core.init()` as a shortcut. No source mixin,
initializer, HUD element, keybind, or tick callback was registered in this
batch.

## Client-thread callback bridge

- Nebula now has a small host-injected `ClientThreadDispatcher` in the music
  integration boundary. It executes callbacks inline when the supplied thread
  predicate confirms the client thread, and otherwise submits the callback
  exactly once to the supplied client executor.
- The dispatcher owns no thread, Fabric registration, queue, or shutdown
  lifecycle. The eventual host adapter can supply Minecraft's client executor
  and thread predicate; this class does not guess or discover an Android
  Activity, context, or runtime.
- Its isolated Java 21 contract harness covers inline execution, deferred
  worker dispatch, exactly-once queueing, and executor rejection. The harness
  is included in Gradle `check`.
- This is a reusable adapter primitive only. It is not yet wired to
  `NativeMusicHub`, source callbacks, Spotify UI, or `NebulaClient`; source
  packaging/remapping and verified runtime ownership remain prerequisites.

## Spotify credential storage boundary

- `SpotifyAuthState` remains an immutable in-memory value and is not part of
  `NebulaConfig` or profile serialization.
- `SpotifyCredentialStore` defines the narrow load/save/clear contract.
- `InMemorySpotifyCredentialStore` remains the test/session-only implementation.
- `EncryptedFileSpotifyCredentialStore` now provides authenticated AES-GCM
  ciphertext storage with atomic replacement, bounded reads, best-effort
  owner-only file permissions, and explicit deletion on logout.
- `AndroidKeystoreSpotifyCredentialKeyProvider` supplies a device-bound AES
  key through Android Keystore. It resolves Android APIs reflectively so the
  common source remains Java 21 compilable, and it fails closed when Android
  Keystore is unavailable; there is no plaintext or hard-coded-key fallback.
- The reference mod's plaintext `config/lyricszymu/spotify.json` is not
  migrated automatically, and credentials are never copied into
  `nebulaclient.json`.
- The Android Keystore + encrypted-file combination is implemented and has
  isolated contract coverage, but is not yet selected by a runtime factory.
  Desktop Java still needs its own verified secure key provider before
  persistent Spotify login can be enabled there. Android/Zalith still needs
  on-device verification of app-private path, backup behavior, key survival
  across jar updates, and logout deletion.
- The credential-store contract and Android Keystore adapter contract have
  dedicated Java 21 tasks attached to `check`.

## Spotify OAuth provider boundary

- `SpotifyTokenService` now owns authorization-code exchange, PKCE form
  construction, access-token reuse, refresh-token exchange, and expired-token
  handling. It depends on injected transport and response-decoder contracts.
- `SpotifyHttpTokenTransport` adapts token requests to the Android-compatible
  `HttpTransport` and explicitly sends form URL-encoded content.
- `SpotifyTokenResponseJsonDecoder` maps Spotify token JSON into the portable
  token response model, including the distinction between an omitted refresh
  token and a present refresh-token field.
- A successful refresh response that omits `refresh_token` retains the
  existing credential. HTTP 400/401 during refresh clears the credential
  store; other non-200 statuses leave credentials intact and return an HTTP
  error result.
- The service does not log tokens or provider response bodies. Error bodies
  are not included in result objects.
- The OAuth service has an isolated Java 21 contract harness covering
  authorization-code/PKCE fields, refresh fields, omitted refresh-token
  retention, transient errors, valid-token reuse, expired credentials, and
  blank input validation.
- The token service and adapters are not yet wired to the Spotify UI,
  authorization callback server, or `NebulaClient`. No duplicate Fabric
  callbacks or registrations have been added.

## Spotify OAuth coordinator boundary

- `SpotifyOAuthCoordinator` composes the PKCE flow, callback listener,
  browser-launch injection, and token exchange without depending on AWT,
  Android, or Fabric APIs.
- It permits only one active authorization attempt, captures the callback
  future once, rejects invalid listener/future factories, closes the listener
  after completion, and releases its active guard on setup and callback
  failures.
- Browser launching remains a platform responsibility. No desktop AWT
  launcher or unverified Android/Zalith browser launcher is selected.
- The loopback callback server and coordinator each have isolated contract
  tests. The coordinator contract test is included in the Java 21 workflow.
- The coordinator is not yet wired to a concrete Spotify runtime or
  `NebulaClient`; this avoids registering an unusable or partially configured
  music subsystem.

## Spotify Web API boundary

- `SpotifyTokenService.resolveAccessToken` returns the access-token outcome
  without collapsing missing credentials, expired credentials, and transient
  token-endpoint failures into one nullable value. The existing convenience
  `accessToken` method remains available.
- `SpotifyApiClient` adds bearer authentication to requests and accepts only
  HTTPS URLs on `api.spotify.com` under `/v1/`. Absolute/external URLs,
  fragments, path traversal outside the API namespace, unsupported methods,
  and GET/DELETE JSON bodies are rejected before transport.
- Successful 2xx response bodies are returned for provider-specific decoding.
  Non-2xx response bodies are discarded so provider error payloads cannot
  accidentally surface through UI or logs. HTTP and transport failures are
  represented by typed statuses.
- `SpotifyApiHttpTransport` adapts requests to the existing bounded,
  redirect-aware `HttpTransport`; bearer credentials are supplied as an
  Authorization header and JSON requests explicitly set their content type.
- Contract tests cover missing credentials, bearer header attachment,
  successful responses, HTTP 401 redaction, credential retention after API
  errors, invalid/external endpoints, invalid method/body combinations,
  transport exceptions, and logout.
- The Web API client is a provider boundary only. It is not yet wired to
  Spotify search/playback screens, polling, device selection, or Fabric
  lifecycle callbacks.

## Source Spotify operation mapping

`SpotifyWebApi` maps the existing source provider's fixed Web API operations
onto the authenticated `SpotifyApiClient` boundary:

- Account profile, track/playlist search, saved tracks, playlists, recently
  played items, available devices, and current player state.
- Device transfer, track/context playback, track queueing, pause/resume,
  next/previous, repeat, shuffle, and volume.
- Search terms, item URIs, and device IDs are URL-encoded. Playback JSON values
  are escaped before request construction. Context items cannot be sent to the
  track queue endpoint, and volume is restricted to 0–100.
- Successful JSON remains raw for the later provider decoder. This mapping
  intentionally does not parse provider payloads, add polling threads, mutate
  UI state, launch Spotify externally, or register Fabric callbacks.
- `SpotifyWebApiContractTest` covers source endpoint paths, HTTP verbs,
  query/body encoding, track versus context playback, invalid queue items,
  player controls, and volume validation.
- The adapter remains unconnected to the current Spotify UI and runtime until
  credential persistence and callback/lifecycle ownership are settled.


## Spotify response decoding

- `SpotifyResponseJsonDecoder` converts successful Web API JSON into portable
  Nebula models for the account profile, mixed track/playlist search, saved
  tracks, playlists, recently played tracks, available devices, and current
  player snapshot.
- It follows the source response envelopes: library/history entries unwrap
  their nested `track`, search combines `tracks.items` and
  `playlists.items`, and restricted Connect devices are excluded.
- Missing optional fields receive safe defaults; invalid or non-object JSON
  fails with a sanitized `IllegalArgumentException`. An empty player response
  maps to an idle snapshot. No response data is written to config or logs.
- Fixture tests cover account fields, track and playlist mapping, nested
  library/history entries, restricted devices, player state, artwork, empty
  responses, and malformed JSON. The Java 21 Gradle contract task is attached
  to `check` and CI.
- The decoder is still a pure provider adapter. It does not initiate network
  requests, poll Spotify, mutate the UI, or register Fabric callbacks; the
  Spotify UI and runtime remain unconnected pending the storage and OAuth
  callback integration decisions.


## Spotify OAuth PKCE and callback boundary

- `SpotifyOAuthFlow` creates a fresh high-entropy PKCE verifier and OAuth
  state for each authorization attempt, derives the S256 challenge, and builds
  the Spotify authorization URL with the same loopback redirect and scopes as
  the source provider.
- Callback validation accepts only the exact HTTP loopback origin
  `127.0.0.1:8789` and `/callback` path. It requires a matching state,
  rejects duplicate query parameters, fragments, user-info, unexpected
  schemes/hosts/ports/paths, and distinguishes provider denial from a valid
  authorization code.
- The verifier remains in the returned in-memory session and is never
  embedded in the callback URL. `SpotifyTokenService.exchangeCallback` now
  validates the callback state before forwarding the code, matching verifier,
  fixed redirect URI, and client ID into authorization-code exchange. Invalid
  and denied callbacks return distinct statuses without a token request.
- This batch deliberately does not bind a socket, launch a browser, read the
  clipboard, or add a Fabric callback. Those actions must be owned by one
  Nebula runtime component and need Android/Zalith validation before enabling
  the flow in the UI.
- Fixture checks cover S256 derivation, query encoding, accepted callbacks,
  state mismatch, duplicate parameters, malformed origins, denial, and blank
  client IDs. Token-service tests additionally prove invalid callbacks never
  reach the token endpoint and valid callbacks forward the matching verifier.
  The Java 21 contract task is attached to `check` and CI.


## Spotify encrypted credential vault contract

- `SpotifyCredentialVault` provides a versioned AES-256-compatible AES-GCM
  codec with a fresh 96-bit nonce per record and authenticated format header.
  It encrypts the access token, refresh token, and expiry snapshot together.
- The codec rejects malformed framing, unsupported versions, wrong keys, and
  tampered ciphertext. Its contract harness checks round trips, token
  confidentiality in the stored record, nonce uniqueness, tamper detection,
  wrong-key rejection, and empty-state handling.
- `SpotifyCredentialKeyProvider` is only a platform key-supply contract.
  No desktop keychain or Android Keystore adapter is claimed or wired yet.
  The codec does not write files and does not persist keys; no default key or
  plaintext fallback exists.
- Therefore persistent Spotify login remains incomplete until secure key
  providers and storage lifecycle are implemented and tested on desktop and
  Android/Zalith. The isolated Java 21 vault contract task is attached to
  Gradle `check` and CI.


## Encrypted file-backed Spotify credential store

- `EncryptedFileSpotifyCredentialStore` connects the credential-store interface
  to the AES-GCM vault. It writes only authenticated ciphertext, uses a temporary
  sibling file and atomic replacement where supported, and applies owner-only
  POSIX permissions where the filesystem supports them.
- Existing vaults fail closed when the key provider is unavailable, returns a
  non-AES key, or authentication fails. There is no fallback to an empty state
  or plaintext. Missing vaults load as disconnected; clearing removes the vault.
- The store requires an explicit `SpotifyCredentialKeyProvider`. The current
  implementation is a storage adapter, not proof that Android Keystore or a
  desktop OS keychain is available. Production wiring remains blocked until
  platform-specific secure key providers are implemented and tested.
- A dedicated Java 21 contract harness checks encrypted persistence, reload,
  wrong-key rejection, tamper rejection, missing-file behavior, key-provider
  failure, and clearing.


## Android Spotify browser adapter

- `AndroidSpotifyBrowserLauncher` now implements the coordinator's injected
  browser-launch contract without compile-time Android SDK dependencies.
- The host must supply an Android `Context`; the adapter creates an
  `ACTION_VIEW` intent, adds `FLAG_ACTIVITY_NEW_TASK`, and invokes
  `startActivity` through a narrow reflective bridge.
- The destination is allowlisted to the exact HTTPS Spotify authorization
  host and path. Invalid schemes, hosts, user-info, fragments, or missing
  query strings are rejected before Android intent creation.
- A desktop contract harness exercises URL allowlisting, injected-context use,
  intent flagging, and launch behavior. It is attached to Gradle `check` and
  GitHub Actions.
- This is a host-injected adapter, not automatic Android Activity discovery.
  Nebula's current Fabric initializer does not expose a verified Zalith
  Activity/context contract, so this class is intentionally not wired into
  `NebulaClient` yet. Device-level browser launch and OAuth redirect behavior
  still require Android/Zalith testing.


## Spotify Android runtime composition

- `SpotifyAndroidRuntimeFactory` is the explicit composition root for the
  Android/Zalith Spotify provider. The host supplies its Android Context,
  app-private files directory, and registered Spotify client ID.
- The factory composes the Android Keystore key provider, AES-GCM encrypted
  credential file store, OAuth token transport/decoder, PKCE coordinator,
  injected Android browser launcher, authenticated Spotify API transport,
  Web API operations, and response decoder.
- The credential vault is placed beneath the injected private directory at
  `nebula/spotify-credentials.vault`. No plaintext or config-file fallback is
  provided. Keystore access is deferred until credentials are read or written.
- Creating the runtime does not start a callback socket or launch a browser.
  The loopback listener is opened only when authorization is requested.
- This factory does not register Fabric callbacks or modify `NebulaClient`.
  The host must still supply a verified Zalith Context and own lifecycle
  shutdown before production initialization is enabled.
- The Java 21 runtime composition contract verifies required components,
  private-directory containment, required host inputs, and lazy resource
  behavior. It is wired into Gradle `check` and GitHub Actions. Device-level
  Android Keystore and OAuth redirect behavior remain to be tested on Zalith.

## Spotify OAuth cancellation and shutdown

- `SpotifyOAuthCoordinator` now implements `AutoCloseable` and owns the currently active callback listener and completion future.
- Closing the coordinator is terminal: an in-flight authorization completes exceptionally with cancellation, the listener is closed, and new authorization attempts are rejected.
- Late callback delivery after cancellation cannot exchange an authorization code or persist credentials.
- Cleanup failures do not replace the original setup failure or escape as an unobserved callback-thread exception.
- The coordinator contract harness covers pending-flow cancellation, late callbacks, idempotent close, and rejection after close. The existing CI task compiles and runs these checks.
- This lifecycle primitive is ready for a future Nebula-owned runtime owner, but remains intentionally unwired until Zalith Context acquisition and the music backend lifecycle are verified.


## Source keybind, configuration, and media-manager ownership audit

The source client initializer was inspected together with `Keys`,
`ConfigManager`, `Core`, `Storage`, and `MediaManager`. The following
constraints are based on their current source implementations:

- `Keys.register()` registers eight source mappings in the distinct
  `lyricszymu:main` category: menu (K), play/pause (key code 264), next
  (262), player (J), toggle (O), previous (263), lyrics earlier (93), and
  lyrics later (91). Nebula currently registers its own open mapping in
  `nebulaclient:main`; the category identifiers do not collide, but key
  values can still conflict with vanilla or other module mappings.
- Source `Keys.all()` returns only six mappings and omits the two lyrics
  offset controls even though `register()` creates them. Do not use that
  helper as a complete inventory when building a future keybind UI.
- Source `Keys.tick()` consumes its own six action groups plus both offset
  actions, mutates source configuration, displays source-owned toasts, and
  opens source screens. Calling it wholesale would import source UI behavior
  and key handling into Nebula. The integration should instead preserve the
  eight feature actions behind an explicit Nebula-owned input adapter, without
  registering the source mappings or screens a second time.
- Source configuration is stored beneath `config/lyricszymu/`: the main
  config is `config.json`, and `Core` app settings are in `settings.json`.
  Nebula's `config/nebulaclient.json` is a separate file. Keep these stores
  separate; never deserialize either schema into the other or copy source
  preferences into Nebula's module/profile maps implicitly.
- `ConfigManager.snapshot()` additionally embeds `Core.cfg()` under
  `_sky`, while `applySnapshot()` calls `Core.applyJson()` before applying
  the lyrics config. This is a source-owned combined profile contract. Do not
  route Nebula profile import/export through it until an explicit adapter
  defines which source-owned fields are included and how conflicts are handled.
- `ConfigManager.load()` ends by saving its config, and `Core.init()`
  independently loads, clamps, and saves `settings.json`. `Core.init()`
  also replaces the vanilla hotbar and registers another client tick callback.
  It must not be called as a shortcut to initialize only the media features.
- `MediaManager` is a process-wide singleton. Its `start()` creates the
  polling thread, while `stop()` interrupts that thread and permanently calls
  `shutdownNow()` on its final `lyricsPool` executor. The executor is not
  recreated by a later `start()`; therefore stop/start reuse of this singleton
  is not a supported restart cycle. A Nebula lifecycle owner must treat this
  backend as one-shot unless the source lifecycle is deliberately adapted and
  separately tested.
- The source initializer starts and stops `MediaManager` from
  `CLIENT_STARTED` and `CLIENT_STOPPING`. Do not register that initializer
  or duplicate those callbacks. A single Nebula-owned owner must eventually
  select the start/stop point and guarantee exactly-once shutdown.

No source keybind, source config, source initializer, or source media manager
was changed or registered in this audit. The eight locked feature
implementations remain untouched.

## Native music hub and media-manager adapter boundary

A follow-up inspection of the current source implementations of
`NativeMusicHub`, `NativeAudioPlayer`, and `MediaManager` establishes
these adapter constraints:

- `NativeMusicHub` exposes channel-based search, initial-load, load-more,
  track-list, status, and playback entry points. Its Spotify and YouTube Music
  result lists and search sessions are source-owned static state. Nebula must
  consume those lists and generation-guarded updates rather than maintain a
  competing catalog/cache or write results back into them.
- `search(..., callback)` and `loadMore(..., callback)` execute their
  completion callbacks from their respective source worker executors. The
  callback is not a client-thread callback. Every callback that touches
  Minecraft UI or client-owned state must be wrapped with the injected
  `ClientThreadDispatcher`.
- Local-library search performs filesystem scanning in the hub worker. It
  must be initiated from an action/background boundary, never from a render
  method or per-tick UI path.
- `NativeMusicHub.play(...)` delegates to the singleton audio player and may
  also invoke Spotify Web playback when connected. Do not duplicate the play
  operation through a second backend when adapting this method.
- `NativeAudioPlayer` exposes the existing playback state, queue, volume,
  repeat, shuffle, seek, and transport controls. It owns its playback thread
  and track objects. Nebula adapters should translate read-only snapshots and
  forward user commands; they must not create a parallel queue or mutate
  source track fields as a synchronization shortcut.
- `MediaManager` exposes read-side track/lyrics/status/position/cover state,
  plus a pollable event queue. Transport and seek methods enqueue commands
  for its polling loop rather than executing the backend operation inline.
  Consumers should drain events at a controlled client lifecycle point and
  dispatch UI-facing work to the client thread.
- `MediaManager.position()` includes configured global and per-song offsets,
  while `positionRaw()` excludes those lyric synchronization offsets.
  An adapter must choose the correct semantic value for display versus lyric
  timing; it must not add the same offsets a second time.
- The source `MediaManager` remains one-shot after `stop()` because its
  lyrics executor is shut down and is not recreated. The source audio player
  and hub also own process-wide threads/executors. Shutdown must therefore be
  centralized and terminal, not tied to a screen closing or a temporary UI
  page transition.
- The public source API still depends on source-owned model types
  (`Track`, `Lyrics`, `NativeTrack`) and implementation classes. This
  audit does not establish a safe binary/source remapping path; it only
  records the runtime boundary after those types are made available to
  Nebula's compile classpath.

No source classes, callbacks, executors, audio controls, or runtime
initializers were imported or registered by this audit. The eight locked
feature implementations remain unchanged.

## Dependency closure audit: media playback and platform backends

The source import graph was checked against the source repository's current
`build.gradle` and the Nebula compile/runtime assumptions:

| Source dependency | Actual use | Integration finding |
|---|---|---|
| Gson | Hub JSON, media config/cache, playlist data | Already available on the Minecraft/Fabric compile classpath in Nebula; keep using the host-provided version rather than shading a second Gson. |
| Fabric Loader API | Source config paths and loader environment | Host-provided; source calls must be adapted to Nebula's own config boundary rather than initializing the source mod. |
| LWJGL OpenAL / STB / MemoryUtil | Native audio decode and playback | Minecraft runtime supplies LWJGL modules, but that does not establish that source OpenAL context ownership is compatible. Keep native audio disabled until context/thread ownership is proven on Android and desktop. |
| JLayer `javazoom:jlayer:1.0.1` | MP3 decoding in `NativeAudioPlayer` | Nebula currently declares and includes JLayer. |
| JAAD `net.sourceforge.jaad` | ADTS/AAC and MP4 audio decode in `NativeAudioPlayer` | Source build comments acknowledge JAAD but do not declare a resolvable dependency or include it. The prebuilt source JAR inspected earlier had no nested dependency JAR. This is a concrete unresolved compile/runtime dependency, not something to guess a version for. |
| JNA `com.sun.jna` | Windows SMTC/app-volume COM interop through `Com` and `AppVolume` | Source imports JNA but its build file does not declare it. This is platform-specific Windows code and should be excluded from the Android adapter path; desktop support needs an explicit, versioned dependency and packaging decision. |
| JDK HTTP / crypto / filesystem APIs | Search, OAuth/web access, cache and local library | JDK 21 APIs; no extra Maven artifact indicated by these imports. |

Additional source-level observations:

- `MediaManager` eagerly constructs `SmtcBackend`, while Windows COM volume
  support is exposed through `AppVolume`. The latter references JNA types at
  class level, so merely assuming its Windows branches are not executed is not
  a sufficient Android packaging strategy.
- `NativeAudioPlayer` directly invokes LWJGL OpenAL APIs and allocates native
  buffers through LWJGL MemoryUtil. Adding JLayer alone does not make native
  audio safe or complete on Zalith/Android.
- `NativeMusicHub` and `SpotifyWeb` import intermediary Minecraft
  `net.minecraft.class_156`; those references remain a separate remapping /
  source-compatibility blocker even though most of their other dependencies
  are JDK, Gson, and Fabric APIs.
- The source `build.gradle` currently declares only Minecraft, official
  Mojang mappings, Fabric Loader, and Fabric API. Its comments mention JLayer
  and JAAD but neither is declared there; JNA is also not declared. The
  prebuilt standalone JAR cannot be treated as a complete dependency bundle.

Safe integration scope from this audit: the portable model/provider and
HTTP-facing pieces can be evaluated independently, but the source native audio,
JAAD decode path, Windows COM path, and source Minecraft intermediary calls
must not be pulled into Nebula's Android runtime until their dependency and
platform boundaries are resolved. No dependency versions, source build files,
or runtime classes were changed in this audit.

## Native catalog-track model boundary

The source `NativeAudioPlayer.NativeTrack` was compared with Nebula's
portable `music.model.Track` and `SpotifyModels.Item`. They represent
three different concepts and must not be collapsed into one model:

- `NativeTrack` is a catalog/playable-item record: source ID, platform,
  title, artist, album, duration, cover URL, external URL, Spotify URI,
  YouTube video ID, preview flag, plus mutable stream URL and local path.
  Its `key()` includes platform, artist, and title.
- Nebula `music.model.Track` is a now-playing clock snapshot. It carries
  current and raw playback positions, playing state, source app, and sample
  time. It has no catalog identity, artwork, provider URI, or local-file
  locator. It is not a substitute for a search-result item.
- Nebula `SpotifyModels.Item` is a Spotify API result for a track, album,
  or playlist. Its type/URI distinction is provider-specific and must remain
  intact; it is not the source's cross-provider catalog model.

Adapter implications:

- A future cross-provider catalog model should be introduced only at the
  Nebula boundary and preserve the source platform identity and provider
  identifiers. Do not repurpose the now-playing `Track` snapshot or
  coerce albums/playlists into playable tracks.
- Treat `streamUrl` and `localPath` as execution-sensitive source fields:
  do not expose them in UI-facing snapshots, logs, config, or diagnostics.
  Resolve them only inside the playback boundary when the source owner
  requests playback.
- Source `NativeTrack` contains mutable `durationMs`, `streamUrl`,
  `localPath`, and `preview`; Nebula should copy stable metadata into an
  immutable view rather than retain and mutate source objects.
- The inspected source model has no public copy/snapshot method. Since the
  source class is not yet safely available on Nebula's mapped compile
  classpath, this batch does not add a speculative converter or duplicate
  the source model. The existing eight feature implementations remain
  untouched.

## Nebula catalog boundary implementation

Added `music.model.CatalogItem` as the immutable Nebula-owned display/identity
snapshot for provider catalog results. It intentionally does not replace
`music.model.Track` (now-playing clock state) or `SpotifyModels.Item`
(Spotify API response shape).

The model preserves provider/platform, provider item ID, item type, title,
subtitle, duration, artwork URI, external URI, provider URI, and preview flag.
Its stable key is scoped by platform and item type; album and playlist entries
cannot accidentally collide with a track or be passed as a single-track play
target through `isPlayableTrack()`.

Resolved stream URLs and local filesystem paths are deliberately absent. The
model normalizes nullable display fields and clamps negative duration. A
dependency-free Java 21 contract harness covers normalization, provider/type
identity, and the track-vs-context distinction; `catalogItemContractTest` is
wired into Gradle `check`.

This is the first safe adapter-side value boundary, not yet a live converter
from source `NativeTrack`: that conversion remains blocked until the source
classes have a verified mapped compile path. No source implementation,
existing feature behavior, UI, keybind, or runtime registration was changed.


## Spotify catalog mapper boundary

Added `SpotifyCatalogMapper` as a pure Java conversion from the existing
`SpotifyModels.Item` response shape into the Nebula-owned `CatalogItem`.
It preserves the Spotify item ID, display metadata, duration, and Spotify URI.
The Spotify URI stays in `providerUri`; it is not represented as a browser
`externalUri`. The current Spotify item response shape does not expose
artwork or preview metadata, so the mapper does not invent either value.

Only explicit `track`, `album`, and `playlist` values map to those catalog
types. Null or unrecognized provider types map to `OTHER`, and only
`TRACK` is accepted by the single-track playability predicate. A missing
`CatalogItem` type also fails closed as `OTHER`.

The Java 21 mapper contract checks track/context separation, URI semantics,
metadata preservation, case/whitespace normalization, unknown-type handling,
and null input rejection. The contract task is included in Gradle `check`.
This remains an adapter-side mapping primitive; it does not call Spotify
playback, alter source-owned result lists, or wire UI/runtime lifecycle.


## YouTube Music catalog mapper boundary

Added `YouTubeMusicCatalogMapper` as a pure Java field mapper for the
YouTube Music search-result shape emitted by the source parser. It preserves
the source catalog ID, video ID, title, artist, optional album label,
duration, thumbnail URL, external YouTube Music watch URL, and preview flag.
Artist and album are represented together in the existing subtitle field;
duplicate artist/album labels are not repeated.

The mapper does not import or instantiate source `NativeTrack`. The source
class still has no verified Mojang-mapped compile path in Nebula, so a direct
typed adapter would be speculative. Instead, the mapper accepts the stable
fields that the inspected YouTube Music parser already extracts. The video
ID is retained in `providerUri` as provider identity; the watch URL remains
in `externalUri`. Stream URL and local path are not accepted.

The Java 21 contract harness checks platform/type identity, metadata and URL
preservation, album subtitle behavior, null normalization, duration clamping,
and preview preservation. Its Gradle task is included in `check`. This is
still a mapping primitive, not a live source callback or playback connection;
the source-owned search sessions and result lists remain untouched.

## NativeTrack field extraction map

The source `NativeAudioPlayer.NativeTrack` declaration and constructor were
inspected directly. Its constructor field order is:

| Source field | Catalog boundary treatment |
| --- | --- |
| `id` | Copy to `CatalogItem.id` |
| `platform` | Preserve as provider/platform identity |
| `title`, `artist`, `album` | Copy as display metadata; artist/album may be combined in subtitle |
| `durationMs` | Copy as non-negative duration |
| `coverUrl` | Copy to `artworkUri` |
| `externalUrl` | Copy to `externalUri` |
| `spotifyUri` | Copy to `providerUri` for Spotify items |
| `ytVideoId` | Copy to `providerUri` for YouTube Music items |
| `preview` | Copy as the preview flag |
| `streamUrl` | Never copy into the catalog snapshot; playback-only |
| `localPath` | Never copy into the catalog snapshot; local playback-only locator |

The inspected source constructor order is
`id, platform, title, artist, album, durationMs, streamUrl, localPath,
coverUrl, externalUrl, spotifyUri, ytVideoId, preview`. The source hub
uses the platform labels `Spotify`, `YT Music`, and `Musik HP` and
owns separate static result lists for Spotify, YouTube Music, and local music.

This confirms the field-level mapping contract, but it does not remove the
typed integration blocker: `NativeTrack` is nested inside
`NativeAudioPlayer`, and the source playback class still carries native
audio/runtime dependencies. A direct method signature accepting
`NativeAudioPlayer.NativeTrack` would pull that dependency closure into
Nebula's compile graph. Keep the current provider field mappers independent
until a small source-owned interface/value bridge or a verified remapped
artifact is available. Do not solve this by copying the source class,
including its mutable playback fields, or importing the standalone source
mod JAR.

## Local music catalog mapper boundary

Added `LocalMusicCatalogMapper` for the source local-library scanner's\nmetadata shape. The inspected scanner emits IDs prefixed with `loc-`,\nplatform `Musik HP`, a title and artist parsed from the filename, the\nparent-folder label as album context, zero duration until decoded, and a\nlocal filesystem path owned by `NativeTrack`.\n\nThe mapper copies only ID, title, artist, album label, known duration, and\noptional artwork into `CatalogItem`. It deliberately has no `Path`,\n`localPath`, `streamUrl`, or playback-URI parameter; local playback\nresolution remains inside the source playback owner. No local library\nscan, file permission, playback, or source feature behavior was changed.\n\nA Java 21 contract harness checks source identity, metadata composition,\nempty/negative values, and the absence of local playback locators from the\ncatalog boundary. `localMusicCatalogMapperContractTest` is included in\nGradle `check`.\n

## Immutable now-playing snapshot boundary

The Nebula `NowPlaying` model now copies its line collection and exposes it as
an unmodifiable list. Each lyric `Line` copies its incoming word and word-time
arrays and returns defensive copies from its accessors. Null word tokens are
normalized to empty strings so malformed optional tokens cannot crash timing
derivation.

`LyricTiming` keeps its derived word-start matrix private and exposes only a
deep-copy accessor. This prevents render or adapter consumers from mutating
cached timing data shared by a published lyric snapshot. The
`NowPlayingSnapshotContractTest` covers collection immutability, input/output
array isolation, derived timing isolation, and null-token handling; its task is
wired into Gradle `check`.

These changes harden Nebula's read-only adapter boundary. They do not change
the source-owned lyric parser, rendering behavior, playback, keybinds, or UI.

The YouTube Music mapper retains its provider-specific video-ID
normalization; only artist/album subtitle composition is shared with the
local-library mapper.

## Spotify OAuth shutdown ordering

The OAuth coordinator uses the authorization completion future as a shared
ownership gate between callback processing and shutdown. If a callback claims
the gate first, token exchange and completion finish before shutdown returns.
If shutdown claims it first, cancellation completes the attempt and a late
callback cannot exchange or persist tokens. The contract harness includes a
blocked token-exchange race to verify this ordering.

## Shared catalog subtitle formatting

YouTube Music and local-library catalog snapshots now use the same
`CatalogSubtitle` formatter for artist and album/folder labels. It trims
nullable fragments, omits blank labels, avoids repeating an album label that
matches the artist without regard to case, and preserves the artist's original
display casing. Both mapper contract harnesses cover missing labels, blank
labels, and case-insensitive duplicate suppression. This is a presentation
normalization boundary only: provider IDs, playback ownership, source search
lists, and the eight source feature implementations remain unchanged.

## Native catalog search completion handoff

The current source `NativeMusicHub.search(Channel, String, Runnable)` and
`loadMore(Channel, Runnable)` APIs use a no-argument completion callback.
The source executes that callback from its hub/worker executor in the
`finally` path, including when a search fails. The callback is therefore a
completion signal, not a success signal and not a result payload.

Adapter contract:

- Wrap the completion callback with `ClientThreadDispatcher.wrap(...)`
  before passing it to the source API. Never let a source completion callback
  read Minecraft state or update a Nebula screen directly from the worker.
- After the wrapped callback reaches the client thread, read the relevant
  source-owned channel list through `NativeMusicHub.tracks(channel)` and copy
  the stable metadata into Nebula catalog snapshots. Do not read or retain the
  live `CopyOnWriteArrayList` as UI state.
- Treat the callback as notification only. Inspect source loading/status state
  separately; callback invocation alone does not mean the request succeeded.
- Preserve source generation checks for Spotify and YouTube Music. Do not add
  a second result cache or overwrite the source lists from Nebula.
- Keep local-library search off the client/render thread: the source scan
  performs filesystem work on its hub executor.
- A completion callback may be invoked after an error, so adapter refresh
  logic must tolerate an unchanged or empty source list and report source
  status rather than assuming results exist.

The dispatcher contract harness now simulates this exact no-argument source
callback shape and asserts that provider state is not read until the callback
has been handed back to the client thread. This verifies the thread boundary
only; the source API is still not registered or invoked by Nebula, and the
feature remains not live-connected.


## Immutable provider-list snapshot copier

Added `music.model.CatalogSnapshot.copyOf(...)` as the small collection
boundary needed after a source completion callback reaches the client thread.
It iterates the provider-owned collection once, maps each entry into a
Nebula-owned immutable `CatalogItem`, preserves iteration order, and returns
an unmodifiable list. The resulting list does not retain the source collection
or its mutable entry objects.

The helper deliberately does not schedule work or decide thread ownership:
the caller must first use `ClientThreadDispatcher` to reach the client thread,
then read the source channel list and pass that list to the copier. It does not
cache results, mutate provider lists, or start local-library scans. A dedicated
Java 21 contract harness checks order, independence from later source-list
mutation, list immutability, and fail-fast handling of null inputs/results;
`catalogSnapshotContractTest` is part of Gradle `check`.

This closes the generic list-copying seam only. No typed
`NativeAudioPlayer.NativeTrack` bridge or live source connection has been
introduced, because the source class still has unresolved mapped-classpath and
native dependency constraints. The eight source features and Nebula UI remain
unchanged.


## No-argument catalog refresh bridge

`CatalogRefreshBridge.wrapCompletion(...)` now packages the source callback
contract into one reusable boundary. Pass it to a provider operation that
accepts a no-argument completion callback. When that callback fires, the bridge
uses `ClientThreadDispatcher` first; only on the client thread does it evaluate
the source-list supplier, copy entries through the metadata mapper, and publish
the immutable Nebula snapshot.

This keeps three operations in the same client-thread task: reading the
provider-owned list, copying provider metadata, and publishing UI-facing state.
If completion fires on the client thread already, the dispatcher preserves its
inline behavior. The bridge intentionally does not invoke search/load-more,
inspect success status, add a cache, or own a provider list. Callers must still
read provider loading/error state separately because source completion callbacks
also run on failure.

The dedicated contract harness verifies worker-thread deferral, client-thread
source reads and publication, exactly-once publication, source-list mutation
isolation, immutable output, inline completion, and null dependency rejection.
It is wired into Gradle `check`. This is a generic callback adapter seam, not
a live NativeMusicHub connection; typed source models and platform dependencies
remain gated by the previously documented compatibility audit.


## Spotify catalog collection snapshot

`SpotifyCatalogMapper.snapshot(...)` now converts an ordered collection of decoded
`SpotifyModels.Item` entries into an immutable Nebula `List<CatalogItem>`.
The operation reuses the same single-item mapper and `CatalogSnapshot`
copy boundary as other providers. It preserves provider iteration order,
does not retain the mutable provider collection, and rejects null collections
or null mapped entries.

This is a data-boundary integration step only. It does not issue Spotify
requests, decode HTTP responses, schedule work, publish UI state, or claim
that Spotify is live-connected to the source Lyrics Zymu feature. Callers
must perform network work off the client/render thread, inspect the API
result status before decoding, and publish the returned snapshot through
the client-thread lifecycle boundary. The eight feature checklist remains
0/8 live-connected until the source feature behavior is actually connected
and runtime-tested.


## Spotify current-player clock snapshot

`SpotifyNowPlayingMapper.from(state, sampledAtNanos)` maps the Spotify
current-player response into Nebula's immutable `Track` clock snapshot.
It preserves title, artist, album, provider progress, playing state, and the
monotonic sample timestamp. The provider's current progress is also retained
as `rawPositionMs` so lyric-offset-adjusted positions are not added a
second time. Player duration takes precedence when present; otherwise the
track item's duration is used. An empty player response maps to a non-playing,
zeroed snapshot.

This mapper does not start playback, poll Spotify, issue transport commands,
or attach lyric lines. It is a read-side model adapter only. The host must
sample the response off the render path and publish it through the existing
client-thread lifecycle boundary. Contract coverage is included in Gradle
`check`; runtime integration remains unverified.


## Source lyric line and word timing snapshot

`LyricsSnapshotMapper.copyOf(...)` copies source-owned lyric lines into
Nebula's immutable `NowPlaying.Line` snapshots using caller-supplied accessors.
It preserves source line order, line timestamps, text, word order, and each
word's source start timestamp. The returned list and nested line arrays are
defensively copied by the snapshot model; later source mutation cannot change
published lyric timing.

The generic accessor boundary intentionally avoids importing the source
`Lyrics` classes, whose dependency graph includes intermediary Minecraft
references. The host must invoke the mapper only after the source state has
been handed to the client thread. This is a tested adapter seam, not a live
source connection: no source lyric fetch, style renderer, offset policy, or
event lifecycle is invoked by this mapper. The Lyrics feature remains
not-live-connected until those source-owned operations are wired and runtime
verified. The contract runs as part of Gradle `check`.


## Style Lyrics renderer ownership and dispatch audit

The source style selector is `LZConfig.LyricsStyle` and currently exposes
`SKY`, `FLOATING`, `SCREEN`, `WALL`, `WORLD_3D`, and `KINETIC`.
The existing source render pipeline dispatches from `Hud`: world-layer
rendering selects the Kinetic renderer or the shared WorldLyrics dispatcher;
Kinetic 3D uses its world render callback, while the other Kinetic dimension
uses the HUD layer. The shared WorldLyrics path delegates SKY behavior to
AirLyrics and WORLD_3D behavior to World3DLyrics. The source HUD frame also
drains media events and clears renderer state when the selected style changes.

Integration must preserve that single dispatch and state ownership. Do not
register another `AFTER_ENTITIES` callback, another HUD element, or a second
style tick/render loop in Nebula. The source initializer currently registers
both the HUD elements and world callback; these registrations must be moved
behind Nebula's one lifecycle owner only after their existing render hooks,
mixin targets, and ordering are reconciled. In particular, `Hud.frame()`
also updates projection, drains source media events, tracks word-beat pulses,
and clears style-specific state, so importing only a renderer class would
not preserve behavior.

The style renderer implementation is not imported into Nebula in this batch.
Its source classes depend on intermediary Minecraft symbols and a broad
render/config/media graph; the prebuilt source artifact is a standalone mod,
not a passive renderer library. The safe next step is a narrow host-owned
render adapter that delegates to the existing source dispatcher after the
binary/remapping and lifecycle blockers are resolved. Until then, the six
source styles remain source-owned and are not marked as integrated.


## Explicit lyric-adjusted and raw playback clocks

Nebula's `Track` snapshot now exposes two named read-side clocks:

- `lyricPositionNow()` advances the sampled `positionMs` clock. When the source value comes from `MediaManager.position()`, it already includes global and per-song lyric offsets. Do not apply those offsets again.
- `rawPositionNow()` advances `rawPositionMs` independently and returns `-1` when the provider did not supply a raw clock. A raw value of zero is valid and distinct from unavailable.
- Both clocks use the same monotonic `sampledAtNanos` timestamp, stop advancing while paused, and are capped at the known track duration.

The Spotify clock contract harness now verifies the two timelines remain separate, the offset is represented once, paused clocks remain fixed, unavailable raw data remains explicit, and duration caps apply to both. This does not yet invoke source `MediaManager.position()` or `positionRaw()`; it formalizes the destination adapter contract before the live source bridge exists.


## Queue and Playlist read-side snapshot boundaries

The source queue is owned by `NativeAudioPlayer`. Its read-side API exposes a defensive unmodifiable copy from `queue()`, plus `queueIndex()`, `repeatMode()`, and `shuffle()`. Nebula's new `QueueSnapshot` is a value-only destination boundary for these fields. It preserves source order and the repeat-mode integer without guessing the meaning of each numeric mode. A future host adapter must read the related values at one client-thread lifecycle point and must send queue mutations back to the same source player; it must not own a second queue or audio thread.

The source `PlaylistManager` is the only playlist store. Its `playlists()` accessor returns immutable copies, and each playlist contains ordered track metadata. Nebula's `PlaylistSnapshot` copies only playlist identity, display name, creation time, and catalog-safe track metadata. It intentionally excludes the source playlist track's `streamUrl` and `localPath` fields.

Playlist mutations schedule JSON persistence on a singleton IO executor. The inspected source API does not expose an awaitable flush or close operation, so a host shutdown callback cannot yet prove the final save reached disk. Do not reflectively stop that executor, create a parallel store, or mark Playlist persistence integrated until a source-owned durability contract is available.

Both new snapshot models have isolated Java 21 contract harnesses attached to Gradle `check`. They do not invoke source APIs, mutate source state, or change the 0/8 live-connected feature count.


## Queue and Playlist client-thread bridge

Nebula now has two generic read-side bridges for the inspected source APIs. `QueueSnapshotBridge` accepts a source queue supplier, a metadata-only entry mapper, and suppliers for current index, repeat mode, and shuffle. It evaluates all five values in one dispatched client-thread task, constructs one immutable `QueueSnapshot`, and publishes it once. This prevents the queue list and its selection/repeat/shuffle metadata from being sampled across unrelated client ticks.

`PlaylistSnapshotBridge` reads the source playlist collection, converts each entry to a `PlaylistSnapshot`, and publishes an immutable ordered list in one client-thread task. Neither bridge owns provider state, starts a worker, invokes source operations, or adds playback/persistence commands.

The contract harnesses verify worker callback deferral, client-thread-only source reads, ordering/state preservation, and immutable publication. They are included in Gradle `check`. These are generic host-side bridges only: no typed source classes are imported and no Fabric lifecycle callback is registered yet. The source's intermediary Minecraft references and native dependency closure still block safe direct binding. Playlist save durability remains unresolved because the source API exposes no awaitable flush/close operation. Therefore Queue and Playlist are still not live-connected and the total remains 0/8.


## Lyrics Zymu source metadata adapters

The source audit identified a common safe metadata shape shared by `NativeAudioPlayer.NativeTrack` and `PlaylistManager.PlaylistTrack`: provider ID/platform, title, artist, duration, artwork, external URI, Spotify URI or YouTube video ID, and preview flag. Nebula now exposes `LyricsZymuTrackMapper` with host-supplied accessors for exactly these metadata fields. It deliberately does not request `streamUrl` or `localPath`; those remain source playback internals and must not enter catalog snapshots.

`LyricsZymuPlaylistMapper` converts the source playlist's ID, name, creation timestamp, and ordered track collection into an immutable `PlaylistSnapshot`. It delegates each track to the same metadata mapper, keeping queue and playlist catalog identity consistent.

Both adapters have isolated Java 21 contract harnesses wired into Gradle `check`. They are not yet connected to concrete source classes: importing those classes would pull the intermediary Minecraft symbol/dependency graph into Nebula's mapped runtime. A future host binding can implement the accessor interfaces at a verified remapping boundary. No source repo code, source player, playlist manager, UI, or persistence behavior has been changed; live-connected remains 0/8.


## Lyrics Zymu now-playing metadata and clock adapter

`LyricsZymuNowPlayingMapper` is the metadata/clock boundary for a future host binding to the source media manager. The host supplies read-only accessors for title, artist, album, duration, and update timestamp, and samples the adjusted/raw playback clocks separately. Both clock values and the monotonic sample timestamp are passed into one immutable `Track` snapshot.

The mapper intentionally does not add lyric offsets, poll the source, or call source APIs. In particular, a host that reads `MediaManager.position()` must pass that adjusted value unchanged, while `positionRaw()` remains the independent raw value. Sampling and publication still need to occur through the eventual client-thread lifecycle owner. Contract tests cover paused and playing clocks, unavailable raw values, duration caps, and metadata mapping. This is a tested adapter seam only; it does not change the live-connected count.
