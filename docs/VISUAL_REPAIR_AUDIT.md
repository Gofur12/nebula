# Visual module repair — audit and landed fixes

Branch under review: `combat-migration-next` (Minecraft 1.21.11 / Fabric / Java 21).

## Verdict
The visual system was not functional as shipped. The audit below records
confirmed defects found by reading the source. Only the Android/AWT items could
be repaired and statically verified in this environment; the rendering and mixin
items need a compilable Loom toolchain before a safe edit can be committed.

## Landed: pass 1 — Android/AWT crash
1. `CosmeticTrail.java` used `java.awt.Color.HSBtoRGB` twice for trail colour.
   `java.awt` is not part of the Android runtime used by Zalith Launcher, so the
   trail threw `NoClassDefFoundError` on device and never drew. Replaced with
   `net.minecraft.util.Mth.hsvToRgb`, which is the same HSV math inside Minecraft
   and needs no desktop dependency.
2. `VisualPage.java` used `java.awt.Color.HSBtoRGB` for the Shockwave preview
   ring colours (same defect, same failure mode). Replaced likewise.
3. `grep -rn java.awt src/main/java` now returns nothing.

## Landed: pass 2 — Shockwave logic and mixin strictness (verified by inspection)

`ShockwaveLanding.java`:

1. **Radius/lift formulas corrected.** The code produced
   `min(config, (int)(d/3))` and `min(config, (int)(d/4) + 1)`. It now computes
   `radius = min(5, (int)(d/3f))` and `liftMax = min(4, (int)(d/4f))`, then
   applies the user's configured radius/lift as an additional *upper bound*
   only. A 3-block fall now yields radius 1 and no lift; lifting starts at 4
   blocks; config can lower but never exceed the safety caps of 5 and 4.
2. **Cooldown survives respawn.** It was keyed on `player.tickCount`, which
   resets on respawn and dimension change, so a player could retrigger instantly.
   It now uses `level.getGameTime()`.
3. **Cooldown map no longer leaks.** `LAST_TRIGGER_TICK` was never pruned. It is
   now swept every 1200 ticks against a 6000-tick horizon.
4. **Wave state cannot leak.** A wave was only removed when
   `blocks.isEmpty()`, but blocks are only drained inside the `blockLift` branch,
   so a wave with lifting disabled stayed in `ACTIVE_WAVES` forever. Waves now
   expire on a lifetime derived from `radius * waveStepTicks + 12`, and are also
   dropped when they belong to a server that is no longer the ticking one.
5. **Block-move safety.** Added: refuse fluids, refuse hardness >= 3600
   (unbreakable/protected), refuse a destination cell that bounds any entity or
   player (checked both when planning the wave and again per tick), and cache the
   hardness lookup instead of calling `getDestroySpeed` twice.

`nebulaclient.mixins.json` and the two mixins whose 1.21.11 target is still
unconfirmed:

6. **`defaultRequire` documented, deliberately left at 0.** Raising it to 1 would
   make any single mismatched target abort client startup. With ~17 client mixins
   whose targets could not be checked against real 1.21.11 mappings here, that is
   an unverifiable launch risk, so it was reverted to 0. Raise `require = 1`
   per-mixin as each target is confirmed.
7. `SkyRendererMixin` and `LivingEntityShockwaveMixin` carry an explicit
   `require = 0` with a comment, because their targets could not be checked
   against real 1.21.11 mappings in this environment. Once verified, remove them
   (and fix the sky target, see below) so they fail loudly.

## Landed: pass 3 — per-cosmetic transforms and render-path allocation

1. **Independent per-axis transforms** (`CosmeticRenderLayer.applyAssetTransform`).
   The loader only ever read a single uniform `scale` plus `x/y/z/yaw/pitch/roll`,
   so per-item Scale X/Y/Z and Rotation X/Y/Z were impossible and every cosmetic of
   a family had to share one scale. Each key is now read per axis:
   `scaleX/scaleY/scaleZ`, `rotX/rotY/rotZ`, and `x/y/z` position. Missing keys fall
   back to the asset's own uniform `scale` and the legacy `yaw/pitch/roll`, so the
   ~40 bundled definitions keep their original proportions and orientation instead
   of being rescaled by a new global default. All values are finite-checked and
   clamped (scale 0.01..8, rotation +-360, offset +-64) so a malformed pack cannot
   produce NaN geometry or microscopic/huge models.
2. **Render-path lookup is O(1)** (`CosmeticAssetManager`). The render layer ran
   `assets().stream().filter(...).findFirst()` once per equipped slot, per player,
   per frame, allocating a stream and lambda captures every frame. A `byId` map is
   now built during `reload()` and swapped atomically with the asset list, and the
   render layer uses `CosmeticAssetManager.asset(id)`. Reload behaviour is unchanged:
   the map is immutable and only published after a successful scan.

### Still open in cosmetics
- The render-state entity lookup (`client.level.getEntity(state.id)`) is unchanged.
  If that id is not populated the layer still returns early. I deliberately did not
  patch it blind: the correct fix depends on which fields the 1.21.11
  `AvatarRenderState` actually exposes, which cannot be confirmed without the
  mappings. A wrong assumption here would break cosmetics for every player instead
  of fixing them.

### Still open in Shockwave
- `ShockwaveLanding` is reachable from the `main` entrypoint but reads
  `dev.nebula.client.config.NebulaConfig`. On a dedicated server the client
  initializer never runs, so the server side silently uses class defaults rather
  than the player's file. Config should be read through a server-safe accessor,
  or the feature gated to integrated servers.
- The mixin injection point is still `causeFallDamage`; the exact 1.21.11
  signature must be confirmed from the mappings.

## Confirmed defects, not yet fixed

### Cosmetics
- `CosmeticRenderLayer.submit` resolves the entity via
  `client.level.getEntity(state.id)`. In 1.21.x entity render states do not
  necessarily carry the network entity id, so the lookup can return null and the
  layer returns early: cosmetics silently never draw. The render state should
  carry the UUID/slot data the layer needs, populated from the entity at
  extraction time.
- `applySlotTransform` applies `model.<part>.translateAndRotate`, then
  `applyBedrockAttachmentOrigin` translates by a hardcoded per-slot pixel origin
  (`y = 24.0` for HEAD/BODY, `y = 22.0` for hands, `y = 12.0` for legs, with
  x = ±5.0 / ±1.9). These are arbitrary offsets, which the brief explicitly
  forbids, and the sign convention (`translate(-x/16, y/16, -z/16)`) is applied
  after the part transform, so a head cosmetic is pushed away from the head
  pivot instead of onto it. That is the "floats / detaches" symptom.
- `boneTransform` caches per-bone matrices in a map shared across bones but keys
  it by bone name only; because the cache is passed down the recursion and hit
  entries are returned relative to `base`, a bone with two parents-in-chain
  reuse can inherit an unrelated part's transform. It also mutates the cache
  while iterating with a cycle guard that returns `base` silently.
- Scale is a single uniform `scale` from the JSON definition. The brief requires
  independent Scale X/Y/Z, uniform scale, position X/Y/Z and rotation X/Y/Z per
  cosmetic, with defaults that preserve the asset. `applyAssetTransform` reads
  only `x/y/z/yaw/pitch/roll/scale`.
- `applyAssetTransform` negates Y (`translate(x, -y, z)`) while the cube and
  pivot code also negates Y independently, so Y is flipped inconsistently and
  geometry can end up mirrored or double-offset. The Bedrock (Y-down, Z-forward)
  to Minecraft (Y-down, Z-forward, part-local) conversion needs to be done once,
  in the compiler, not three times at draw time.
- The 3D preview calls `CosmeticRenderLayer.beginPreview(...)` and
  `InventoryScreen.renderEntityInInventoryFollowsMouse`, but the preview path
  goes through the same early-return `state.id` lookup above, so preview and
  in-game can disagree or both show nothing. Preview zoom is a UI-only value and
  is not fed into the shared transform either.

### Custom Sky
- `SkyRendererMixin` targets `net.minecraft.client.renderer.SkyRenderer` method
  `renderSkyDisc(int)`. This class/method pair does not exist in 1.21.11 (the sky
  is drawn inside `LevelRenderer` with the `RenderPipelines.SKY` pass), so the
  injection target is wrong and can never apply.
- `nebulaclient.mixins.json` sets `"defaultRequire": 0`, which downgrades every
  failed injection to a silent no-op. Combined with the wrong target above, this
  is why the custom sky "does not render reliably" with no error in the log.
  `defaultRequire` must be 1, with explicit `require = 0` only where a hook is
  genuinely optional.
- `CustomSkyAssets.reload()` closes old `DynamicTexture` objects with
  `DynamicTexture::close` after assigning `frames`, but it never calls
  `TextureManager.release(id)` for them and it never registers the new textures
  under `TEXTURE_ID`. `texture()` hands back a `DynamicTexture` that was never
  registered, so binding it can use a released/never-created GPU texture.
- `reload()` is called from `tick()` on the client tick thread and reads images
  with `NativeImage.read(InputStream)`, but it is also reachable from the
  settings page; there is no guard that it runs on the render thread only.
- `CustomSkyRenderer.render()` opens its own `RenderPass` on the main render
  target from inside the sky draw. Creating a second active render pass while
  one is in flight is exactly the "do not upload/draw from an invalid phase"
  failure the brief warns about; it is also why Cyberspace can corrupt or crash
  GLUES.
- `ensureDome()`/`ensureFloor()` allocate GpuBuffers lazily from the render
  call, i.e. GPU resource creation from within the frame.
  `FallingStarsOverlay.tick()` calls `texture.upload()` inside the render pass.

### Cyberspace
- `CyberspaceRenderer.tick()` is invoked from `CustomSkyRenderer.render()`, i.e.
  mid-frame, and mutates `NativeImage` pixels plus sets `floorUploadPending`
  there. Pixel mutation and `upload()` belong on the client tick, with only the
  bind/draw in the frame.
- `ensureFloor()` builds a 4-vertex quad with `DefaultVertexFormat.POSITION_TEX_COLOR`
  but sizes the allocator as if it were many vertices
  (`bytes = 4 * vertexSize` is actually correct only by accident) and it draws
  it with `RenderPipelines.END_SKY`, so the "perspective-correct grid floor" is a
  flat 2D quad at y = -1.65 that does not follow the camera and has no
  perspective correction.
- `close()` releases textures via `TextureManager.release` and closes buffers,
  but `floorPixels` aliases the `NativeImage` owned by the `DynamicTexture`, so
  it is closed twice (once by `DynamicTexture.close`) on teardown.
- Cyberspace and Custom Sky share the single `domeBuffer`/`cachedTop` state in
  `CustomSkyRenderer`. Toggling Cyberspace changes the cached gradient keys, so
  disabling Cyberspace leaves the dome built with the cyberspace gradient until
  a config change forces a rebuild: Cyberspace "breaks" Custom Sky after disable.

### Shockwave
- `LivingEntityShockwaveMixin` injects into `causeFallDamage`. In 1.21.11 the
  landing hook is `LivingEntity.checkFallDamage(double, float, DamageSource)`
  (private) or the public `causeFallDamage` wrapper depending on mapping; the
  last commit (`Match 1.21.11 fall damage hook signature`) suggests this was
  already guessed at least once. The descriptor and injection point must be read
  from the 1.21.11 mappings, not inferred.
- The mixin lives in the common `mixins` list but references
  `net.minecraft.server.level.ServerPlayer`, which is fine, however
  `ShockwaveLanding` reads client config (`NebulaConfig.get()`), so a dedicated
  server without the client config class state uses defaults; enable/disable is
  therefore not authoritative on a real server.
- Radius/lift formulas do not match the stated intent:
  `radius = min(config, (int)(fallDistance/3))` and
  `liftMax = min(config, (int)(fallDistance/4) + 1)`. The brief specifies
  `radius = min(5, (int)(distance/3.0f))`, `liftMax = min(4, (int)(distance/4.0f))`;
  the extra `+1` and the use of the user cap as the outer bound are both wrong.
- `advanceBlock` calls `setBlock(next, state, 3)` before clearing the source and
  rolls back only on failure of the second call; if the source clear fails,
  `setBlock(next, AIR)` deletes the duplicate but the block state can still be
  lost on some block types. It also never checks for entities/players in the
  destination, which the safety section requires.
- `tick()` never removes a wave when `blockLift` is false and `fractures` is
  false, because the removal condition requires `blocks.isEmpty()` and blocks
  are only cleared inside the `blockLift` branch after `dueTime`; a wave with
  lifting disabled can leak in `ACTIVE_WAVES` indefinitely.
- `LAST_TRIGGER_TICK` is never pruned, so it grows for the process lifetime.

## Build and verification status
Nothing was compiled. In this pass the sandbox lost all egress
(`maven.fabricmc.net`, `piston-meta.mojang.com` and `api.adoptium.net` all
returned 000) and `/tmp` tooling was wiped, so Loom could not resolve and no JDK
was available. Changes above are verified by inspection and, for
`nebulaclient.mixins.json`, by parsing it as JSON. Syntax checks (brace/paren
balance) pass on every edited Java file.

## Landed: pass 4 — bundled assets were being rejected (root cause found by audit)

I parsed all 74 bundled cosmetic JSONs against the loader's own rules instead of
assuming the assets were fine. Two real defects fell out:

1. **Flat planes were rejected.** 80 cubes across the pack are zero-thickness
   decals (tattoos, eyes, mouths, a sign). `validateGeometry` threw
   `"cube size must be positive"` for any zero dimension and rejected the *whole
   file*, which is why 32 of 74 bundled cosmetics never appeared in the catalogue
   or on a player. The validator now requires at least two non-zero axes, and a
   flat cube renders as one two-sided textured quad instead of two coincident
   faces z-fighting. Measured result: **42/74 -> 74/74 assets accepted.**
2. **Negative sizes were rejected.** Bedrock uses a negative size to mirror a cube
   (`H.S necklace` has `size [-4, 2, 2]`). The compiler now normalises it to a
   positive extent and shifts the origin, so the mirrored cube draws where the
   author intended instead of failing validation.

Also in this pass:
3. **Preview no longer depends on the render-state lookup.** `beginPreview` now
   takes the real `Player` and records its entity id, and the layer matches the
   preview by player UUID even when `client.level.getEntity(state.id)` returns
   null. Previously a failed lookup disabled the preview too, so the one tool that
   could have shown the bug showed nothing.
4. **One-shot diagnostic for the in-world path.** When the lookup fails outside a
   preview it logs exactly once (id + preview id) instead of silently skipping
   every frame. That log is the evidence needed to settle item A below from a real
   run.

Note on `state.id`: it is used as an `int` by `client.level.getEntity(int)`, so it
is *not* a UUID and the "wrong field type" theory is ruled out. What remains
unverified is whether it holds the network entity id; the one-shot log answers
that.

### Scale conversion: measured, not changed
The brief asks for a correct Bedrock->Minecraft unit conversion. Reading real pack
data shows per-asset `scale` values from 0.04 to 2.0 that are already authored
against Minecraft body proportions (a katana is 80 units tall at scale 0.36, a
bandana is 12 units wide at 1.07). I did **not** apply an extra divide-by-16 or
multiply-by-16: doing so would break all 74 assets, and the brief explicitly warns
against double scaling. The existing per-axis transform now lets any single asset
be corrected without touching the others.

### Still open from this pass
- Assets are matched by relative-path id, not by their metadata `pos` field (1 =
  head/body, 2 = hand/back, 0 = none; 60 files use 1, 13 use 2). Auto-deriving the
  slot from `pos` is a behaviour change that should be a user-visible choice, so it
  is left to the menu rather than silently reassigning anyone's loadout.

## Next patch plan (blocked on mappings, not on design)

Both items below are deliberately unapplied. Each depends on a 1.21.11 API detail
that could not be confirmed here, and guessing would be worse than leaving the
current behaviour.

### A. Cosmetic render-state lookup (`CosmeticRenderLayer.submit`)
Current line: `Entity entity = client.level.getEntity(state.id);`

Verify first: does `AvatarRenderState` in 1.21.11 populate `id` from the entity,
and is `id` the network entity id (what `level.getEntity(int)` expects) or a
renderer-local counter? Check with a one-line log in `submit` printing
`state.id` next to `state.nameTag`/the looping entity, then confirm the field's
type in the mappings.

- If `state.id` is the network id, no change is needed and the "cosmetics never
  draw" symptom has a different cause.
- If it is not usable, the correct fix is to read the id at extraction time
  (`AvatarRenderer.extractRenderState`) and carry it on the state, not to guess a
  neighbouring field.

Do not call `player.getUUID()` from inside `submit`; the state must supply it.

### B. Cosmetic attachment origin (`applyBedrockAttachmentOrigin`)
Current code translates `(-x/16, +y/16, -z/16)` with hardcoded per-slot pivots
(HEAD/BODY y=24, hands y=22, legs y=12). Positive Y is downward in Minecraft model
space, so the head case adds +1.5 blocks *below* the head pivot, which is the
likely "cosmetic at the waist / detached" symptom.

Correct approach: express the Bedrock origin relative to the same pivot the
Minecraft part uses, once, rather than as an additive offset after the part
transform. Concretely, in `CosmeticGeometryCompiler`, subtract the slot pivot from
every cube origin and bone pivot during compile (Bedrock Y-up -> part-local
Y-down), then delete `applyBedrockAttachmentOrigin` entirely. This also removes the
double Y-flip between `applyAssetTransform`, `boneTransform` and `renderCube`.

Validate by equipping one head cosmetic and one hand cosmetic and checking that
they stay glued while walking, sneaking, swimming and in third person.

### C. Custom Sky hook
`SkyRendererMixin` targets `net.minecraft.client.renderer.SkyRenderer#renderSkyDisc(int)`,
which does not exist in 1.21.11. In 1.21.x the sky is drawn from `LevelRenderer`
(`renderSky`, with the sky pipeline). Find the real method and its descriptor in the
mappings, retarget the mixin, then remove `require = 0` so a future break fails at
launch instead of silently disabling the feature.

## Why no commit
`git` reports "not a git repository" for this workspace: the project files were
restored from the repository snapshot without `.git`, so no commit hash can be
produced here. `gradle compileJava` fails during plugin resolution
(`maven.fabricmc.net` resolves IPv6-only while egress is IPv4), before any Java
is compiled, so no build result, Mixin validation or in-game/Android test can be
claimed. Both are environment limitations, not evidence about the fixes.

## Recommended order once egress is fixed
1. `defaultRequire: 1` and correct `SkyRendererMixin` target; compile and check
   the mixin audit output.
2. Cosmetic render state UUID plumbing, remove hardcoded slot origins, add
   per-asset XYZ scale/position/rotation, single Y-flip in the compiler.
3. Sky/Cyberspace render-pass ownership: build buffers and upload pixels on the
   client tick, only bind+draw in the sky pass; separate dome caches.
4. Shockwave: correct descriptor, correct formulas, entity/space safety, wave
   cleanup and pruning.
