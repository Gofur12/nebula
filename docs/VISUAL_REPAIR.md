# Visual module repair (combat-migration-next)

Status of this change set. **Nothing here has been built with Gradle or run in Minecraft.** The
sandbox that produced it had no network, no Minecraft/Fabric jars and no Android device. What was
verified, and what was not, is listed at the bottom; please treat every rendering item as
"needs an in-game check" until you have run it.

## Root causes found

These come from reading the code against vanilla behaviour. Items marked *(likely)* are inferences
about symptoms I could not reproduce; the others are plain defects visible in the source.

### Cosmetics
| Bug | Cause |
|---|---|
| Wrong textures on several faces | `south` UV started at `u+d+w` instead of `u+2d+w` (overlapped the side region); top/bottom regions were attached to the opposite planes; every face was vertically flipped (top vertex took the bottom V). |
| Size/position drifts when scaled or rotated | The per-item transform was applied *after* the Bedrock-origin shift, so scale/rotation pivoted around the feet origin, not the cosmetic. Per-item x/y/z were also used as blocks, not model pixels. |
| Multi-axis rotations wrong | `Matrix4f.rotateXYZ` composes Rx*Ry*Rz (Z applied first); Bedrock and `ModelPart` use Rz*Ry*Rx (X first). |
| `mirror` / bone `inflate` ignored | Not parsed. |
| Per-frame cost | Hash maps, matrices and a `Matrix3f` inverse-transpose per face, every frame. |
| Menu preview empty *(likely)* | The GUI entity renderer queues the player and draws it later in the frame; the preview override was a `ThreadLocal` already cleared by then. |
| Desktop dependency | `javax.imageio` (needs `java.desktop`) read the PNG size; `java.awt.Color` in Trail and the Visual page. |

### Custom Sky / Cyberspace
| Bug | Cause |
|---|---|
| Sky geometry scrambled *(likely)* | Dome vertices were QUADS drawn with a non-indexed `RenderPass.draw`, which the GL backend runs as `GL_TRIANGLES` (quads read three vertices at a time). Winding was also clockwise from inside. |
| Dome clipped on Android *(likely)* | Radius 480 can exceed the far plane at low render distances; the new radius is 100. |
| Texture/buffer work inside a render pass | `CyberspaceRenderer.tick()`, `FallingStarsOverlay.tick()` (texture `upload()`) and floor-buffer creation ran inside the open `RenderPass`. |
| Falling stars painted the sky black *(likely)* | Overlay drawn with the opaque `END_SKY` pipeline, so transparent pixels were drawn as black. |
| PNG not found | Only `default_nebula.png` was ever selected; any other file name left "No PNG selected". PNG always used the top half only. |
| Cyberspace floor | Relied on texture wrap mode and was a single quad with a hard edge. |
| Mixin could fail silently | `defaultRequire: 0` in a non-required config. |

### Shockwave
| Bug | Cause |
|---|---|
| Blocks lost | Lifted blocks were moved up and never returned, leaving holes and floating blocks. |
| Unsafe moves | No entity/collision check, fluids, falling blocks and partial blocks were movable. |
| Formula | `liftMax` used `+1`; spec is `min(4, (int)(d/4))`. |
| Wave cut short | Wave was dropped after `radius*2+4` ticks even though the front takes `radius*speed`. |
| Particles on canopies | Height map put fracture dust on leaves/roofs. |
| Leaks | Cooldown map and active waves were never cleared (waves survived world changes). |

## What changed

* `visual/cosmetic/CosmeticMesh` (new): bakes Bedrock geometry once into Minecraft model space.
  Y is flipped, X/Z keep their sign, X/Z rotation signs are negated, order Z*Y*X; cubes are built
  exactly like `ModelPart.Cube`, including box-UV net, per-face UV, `mirror`, `inflate`.
* `CosmeticAttachment` (new): rest pivots of the vanilla parts; Bedrock origin relative to the live
  part pivot is `(-pivot.x, 24 - pivot.y, -pivot.z)`.
* `CosmeticTransform` / `CosmeticTransformStore` (new): per-item position (px), rotation (deg), axis
  and uniform scale, clamped, saved in `config/nebula/cosmetic-transforms.json`, debounced writes.
* `CosmeticRenderLayer`: part pose -> origin offset + item offset -> rotate/scale about the asset's
  own centre. The menu preview uses the same method (timestamped override, valid ~0.4 s).
* `VisualPage`: Placement sliders per item (uniform, X/Y/Z scale, position, rotation, reset), sky
  style (Image / Gradient / Nebula), comet speed/size/density/lifetime, Landing Impact toggle.
* `visual/sky/*`: `SkyMesh` (triangle dome, double-sided, radius 100), `CustomSkyRenderer`
  (prepare on tick, draw-only in the hook), `CyberspaceRenderer`, `FallingStarsOverlay`,
  `CustomSkyAssets` (any PNG name, panorama/aspect handling, leak-safe reload).
* `nebulaclient.visual.mixins.json` (new, `required: true`, `defaultRequire: 1`) now holds
  `SkyRendererMixin` and `LivingEntityShockwaveMixin`; the old config no longer lists them.
  `VisualDiagnostics` logs the first execution of the sky hook and warns in chat/log if it never runs.
* `ShockwaveLanding` / `ShockwaveMath`: formulas `radius = min(5, (int)(d/3f))`,
  `liftMax = min(4, (int)(d/4f))` capped by the user's settings; temporary reversible lift
  (rise, hold 6 ticks, lower), restore on server stop, entity/collision/fluid/block-entity/
  falling-block/unbreakable checks, locked positions, per-wave and global limits.

## Behaviour notes

* A fall of 3 to 3.99 blocks gives `liftMax = 0`: fractures, particles and sound still play but no
  block rises. That follows the formula in the task.
* Blocks with a plant above them (flowers, short grass) do not lift: moving into a non-air cell would
  delete the plant.
* The cyberspace floor sits at a fixed height relative to the camera (it is drawn in the sky pass).
* Rotation direction/order for Bedrock bones was derived from vanilla conventions, not verified against
  a rendered asset. The `allcosmet` asset folder was not in the uploaded zip.

## Verified here

* `scripts/verify/run_cosmetic_checks.sh` (needs a gson jar): 61 checks, 0 failures. They compare baked
  geometry with the vanilla head/arm/leg/body boxes and the skin atlas; a deliberately broken UV
  variant fails 8 of them, so the checks are not vacuous.
* `scripts/verify/run_shockwave_checks.sh`: 22 checks, 0 failures (formulas, caps, threshold).
* Every changed source file parses; `javac` reports only unresolved Minecraft/Fabric symbols (no jars
  were available). Mixin config JSON is valid and registered in `fabric.mod.json`.

## Not verified (needs your build and a device)

1. `./gradlew clean build` on JDK 21 (new API calls not used by the old code: `PoseStack.Pose.normal()`
   with `Matrix3f.transform`, `LevelReader.isUnobstructed`, `isOutsideBuildHeight`, `hasChunkAt`,
   `BlockState.isCollisionShapeFullBlock`, `ServerLifecycleEvents.SERVER_STOPPING`,
   `MinecraftServer.getTickCount`, `BlockParticleOption`, `RenderSystem.isOnRenderThread`).
2. Mixin targets: `SkyRenderer#renderSkyDisc` (handler takes only `CallbackInfo`) and
   `LivingEntity#causeFallDamage(double, float, DamageSource)`. They are now strict: a wrong target stops
   the game with a Mixin error naming it. If that happens, send the log.
3. `RenderPipelines.GUI_TEXTURED` as the blended pipeline for comets, and the non-indexed triangle draw
   on a QUADS pipeline under Mobile GLUES.
4. Cosmetic look in game: side/back textures, mirrored assets, slim-arm 0.5 px offset, preview.
5. Sky and Cyberspace look, falling stars, shockwave behaviour on real terrain.

If the strict mixin config is in your way during development, set `"required": false` and
`"defaultRequire": 0` in `nebulaclient.visual.mixins.json`.
