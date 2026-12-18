package dev.nebula.client.visual.mining;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.nebula.client.NebulaClient;
import dev.nebula.client.runtime.NebulaAutomation;
import dev.nebula.client.runtime.NebulaFeatureRuntime;
import dev.nebula.client.mixin.RenderPipelinesAccessor;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.PriorityQueue;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.textures.FilterMode;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/** Cached ore/container ESP and active-target renderer. The overlay ignores depth, not block state. */
public final class OreScannerRenderer {
    private static final RenderPipeline THROUGH_WALL_LINES = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelinesAccessor.nebula$getLinesSnippet())
                    .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/ore_scan_lines"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .build());
    private static final ByteBufferBuilder ALLOCATOR = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);
    private static final RenderPipeline THROUGH_WALL_BLOCKS = RenderPipelines.register(
            RenderPipeline.builder(RenderPipelinesAccessor.nebula$getBlockSnippet())
                    .withLocation(Identifier.fromNamespaceAndPath(NebulaClient.MOD_ID, "pipeline/ore_scan_blocks"))
                    .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
                    .withDepthWrite(false)
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .build());
    private static final ByteBufferBuilder BLOCK_ALLOCATOR = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);
    private static MappableRingBuffer vertexBuffer;
    private static MappableRingBuffer blockVertexBuffer;
    private static boolean registered;
    private static final List<BlockPos> cachedEspBlocks = new ArrayList<>();
    private static final List<BlockPos> cachedBaseCandidates = new ArrayList<>();
    private static Level cachedLevel;
    private static long lastEspScan = Long.MIN_VALUE;
    private static boolean cachedChestEsp;
    private static boolean cachedXray;
    private static boolean cachedBaseEsp;
    private static int cachedRenderDistance = -1;
    private static BlockPos cachedScanOrigin;

    private OreScannerRenderer() {}

    public static void close() {
        ALLOCATOR.close();
        cachedEspBlocks.clear();
        cachedBaseCandidates.clear();
        cachedLevel = null;
        lastEspScan = Long.MIN_VALUE;
        cachedChestEsp = false;
        cachedXray = false;
        cachedBaseEsp = false;
        cachedRenderDistance = -1;
        cachedScanOrigin = null;
        BLOCK_ALLOCATOR.close();
        if (vertexBuffer != null) {
            vertexBuffer.close();
            vertexBuffer = null;
        }
        if (blockVertexBuffer != null) {
            blockVertexBuffer.close();
            blockVertexBuffer = null;
        }
    }

    public static void initialize() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.BEFORE_TRANSLUCENT.register(OreScannerRenderer::render);
    }

    private static void render(WorldRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        BlockPos target = NebulaAutomation.oreScanTarget();
        boolean chestEsp = NebulaFeatureRuntime.enabled("esp_chest");
        boolean xray = NebulaFeatureRuntime.enabled("xray");
        boolean baseEsp = NebulaFeatureRuntime.enabled("esp_base");
        if (mc.player == null || mc.level == null || context.matrices() == null
                || (target == null && !chestEsp && !xray && !baseEsp)) return;
        if (target != null && !mc.level.hasChunkAt(target)) target = null;
        if (chestEsp || xray || baseEsp) refreshEspCache(mc, chestEsp, xray, baseEsp);
        if (target == null && cachedEspBlocks.isEmpty() && cachedBaseCandidates.isEmpty()) return;

        PoseStack matrices = context.matrices();
        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);

        BufferBuilder builder = new BufferBuilder(ALLOCATOR,
                THROUGH_WALL_LINES.getVertexFormatMode(), THROUGH_WALL_LINES.getVertexFormat());
        double time = (System.nanoTime() % 4_000_000_000L) / 1_000_000_000.0;
        float pulse = (float) (0.5 + 0.5 * Math.sin(time * 5.0));
        int core = 0xFF00DFFF;
        int scan = ((int) (100 + pulse * 110) << 24) | 0x65DFFF;
        PoseStack.Pose pose = matrices.last();
        if (target != null) {
        float x0 = target.getX() + 0.035F, y0 = target.getY() + 0.035F, z0 = target.getZ() + 0.035F;
        float x1 = target.getX() + 0.965F, y1 = target.getY() + 0.965F, z1 = target.getZ() + 0.965F;
        edge(builder, pose, x0,y0,z0, x1,y0,z0, core);
        edge(builder, pose, x1,y0,z0, x1,y0,z1, core);
        edge(builder, pose, x1,y0,z1, x0,y0,z1, core);
        edge(builder, pose, x0,y0,z1, x0,y0,z0, core);
        edge(builder, pose, x0,y1,z0, x1,y1,z0, core);
        edge(builder, pose, x1,y1,z0, x1,y1,z1, core);
        edge(builder, pose, x1,y1,z1, x0,y1,z1, core);
        edge(builder, pose, x0,y1,z1, x0,y1,z0, core);
        edge(builder, pose, x0,y0,z0, x0,y1,z0, core);
        edge(builder, pose, x1,y0,z0, x1,y1,z0, core);
        edge(builder, pose, x1,y0,z1, x1,y1,z1, core);
        edge(builder, pose, x0,y0,z1, x0,y1,z1, core);

        // One animated scan plane and a short center crosshair; no particles or block-wide X-ray.
        float scanY = y0 + (y1 - y0) * (float) ((time * 0.65) % 1.0);
        edge(builder, pose, x0,scanY,z0, x1,scanY,z0, scan);
        edge(builder, pose, x1,scanY,z0, x1,scanY,z1, scan);
        edge(builder, pose, x1,scanY,z1, x0,scanY,z1, scan);
        edge(builder, pose, x0,scanY,z1, x0,scanY,z0, scan);
        }
        for (BlockPos espPos : cachedEspBlocks) {
            BlockState espState = mc.level.getBlockState(espPos);
            if (isChest(espState)) {
                drawChestMarker(builder, pose, espPos, containerColor(espState));
            } else {
                // Xray ore markers are outlines only. Never redraw the opaque block model
                // through walls: that produced large solid magenta slabs over the view.
                drawBox(builder, pose, espPos, oreColor(espState));
            }
        }
        for (BlockPos basePos : cachedBaseCandidates) drawBox(builder, pose, basePos, 0xFF65DFFF);
        matrices.popPose();

        MeshData mesh = builder.build();

        // Render atlas-textured block models first so the colored ESP/Xray edge accents
        // remain visible on top. ESP Base is intentionally excluded from this pass.
        if (chestEsp || xray || target != null) {
            try {
                if (chestEsp || xray) renderCachedBlockModelsThroughWalls(mc, context, target);
                // The active mining target is rendered separately because it may not
                // be part of the ESP/Xray cache. Only replay it when terrain occludes it.
                if (target != null) renderTargetOreThroughWalls(mc, context, target);
            } catch (Throwable error) {
                NebulaClient.LOGGER.warn("Textured ESP/target block render failed", error);
            }
        }
        if (mesh == null) return;
        try {
            draw(mc, mesh);
        } catch (Throwable error) {
            NebulaClient.LOGGER.warn("Ore scanner overlay render failed", error);
        }
    }


    private static void refreshEspCache(Minecraft mc, boolean chestEsp, boolean xray, boolean baseEsp) {
        long now = mc.level.getGameTime();
        // ESP/Xray are informational overlays; scan at a lower cadence to avoid
        // repeatedly walking a 25x17x25 volume on mobile devices.
        // A feature toggle must invalidate the shared cache immediately. Otherwise
        // turning Chest ESP off and Xray on within the 15-tick scan window can leave
        // chest positions in the ore marker list (or vice versa).
        int renderChunks = Math.max(2, Math.min(32, mc.options.renderDistance().get()));
        BlockPos origin = mc.player.blockPosition();
        // Re-anchor the scan as soon as the player travels a meaningful distance.
        // The old time-only cache could leave markers behind the player for up to 15 ticks.
        boolean playerMoved = cachedScanOrigin == null || cachedScanOrigin.distSqr(origin) >= 64.0;
        boolean featureSetChanged = cachedChestEsp != chestEsp
                || cachedXray != xray || cachedBaseEsp != baseEsp
                || cachedRenderDistance != renderChunks;
        if (!featureSetChanged && !playerMoved && cachedLevel == mc.level && now - lastEspScan < 15) return;
        cachedLevel = mc.level;
        cachedScanOrigin = origin.immutable();
        lastEspScan = now;
        cachedChestEsp = chestEsp;
        cachedXray = xray;
        cachedBaseEsp = baseEsp;
        cachedRenderDistance = renderChunks;
        cachedEspBlocks.clear();
        cachedBaseCandidates.clear();
        // Bound retained candidates while scanning dense ore fields.
        PriorityQueue<BlockPos> espFound = new PriorityQueue<>(
                Comparator.comparingDouble((BlockPos pos) -> pos.distSqr(origin)).reversed());
        PriorityQueue<BlockPos> baseUtilities = new PriorityQueue<>(
                Comparator.comparingDouble((BlockPos pos) -> pos.distSqr(origin)).reversed());
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // Match the player's configured render distance instead of the old fixed
        // 12-block radius. Minecraft reports render distance in chunks; convert it
        // to blocks so ESP reaches the edge of the currently visible chunk area.
        // Keep a small lower bound for unusual/custom option values.
        int radius = renderChunks * 16;
        int minChunkX = Math.floorDiv(origin.getX() - radius, 16);
        int maxChunkX = Math.floorDiv(origin.getX() + radius, 16);
        int minChunkZ = Math.floorDiv(origin.getZ() - radius, 16);
        int maxChunkZ = Math.floorDiv(origin.getZ() + radius, 16);

        // Test availability once per chunk, not once per block column. The scan
        // remains restricted to chunks already present on the client and never
        // requests chunk loads. This removes up to 256 redundant checks per chunk.
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            int chunkStartX = chunkX << 4;
            int fromX = Math.max(origin.getX() - radius, chunkStartX);
            int toX = Math.min(origin.getX() + radius, chunkStartX + 15);
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                int chunkStartZ = chunkZ << 4;
                int fromZ = Math.max(origin.getZ() - radius, chunkStartZ);
                int toZ = Math.min(origin.getZ() + radius, chunkStartZ + 15);
                cursor.set(chunkStartX, origin.getY(), chunkStartZ);
                if (!mc.level.hasChunkAt(cursor)) continue;

                for (int x = fromX; x <= toX; x++) {
                    int dx = x - origin.getX();
                    for (int z = fromZ; z <= toZ; z++) {
                        int dz = z - origin.getZ();
                        // Minecraft's visible area is radial around the player; skip
                        // square-corner columns that cannot contribute useful markers.
                        if ((long) dx * dx + (long) dz * dz > (long) radius * radius) continue;
                        for (int y = -8; y <= 8; y++) {
                            cursor.set(x, origin.getY() + y, z);
                            BlockState state = mc.level.getBlockState(cursor);
                            if ((chestEsp && isChest(state)) || (xray && isOre(state))) {
                                addNearest(espFound, cursor.immutable(), 256, origin);
                            }
                            if (baseEsp && isBaseUtility(state)) {
                                addNearest(baseUtilities, cursor.immutable(), 320, origin);
                            }
                        }
                    }
                }
            }
        }

        // Sort only the bounded nearest-candidate sets for deterministic rendering.
        List<BlockPos> nearestEsp = new ArrayList<>(espFound);
        nearestEsp.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin)));
        cachedEspBlocks.addAll(nearestEsp);
        List<BlockPos> nearestBaseUtilities = new ArrayList<>(baseUtilities);
        nearestBaseUtilities.sort(Comparator.comparingDouble(pos -> pos.distSqr(origin)));
        if (baseEsp) {
            // Collapse a group of nearby utility blocks into one estimated base marker.
            // Without clustering, every furnace/chest in one base produced overlapping
            // cyan boxes and made a single base look like dozens of separate detections.
            java.util.Set<BlockPos> assigned = new java.util.HashSet<>();
            for (BlockPos candidate : nearestBaseUtilities) {
                if (assigned.contains(candidate)) continue;
                List<BlockPos> cluster = new ArrayList<>();
                int workstations = 0;
                int automationBlocks = 0;
                int sumX = 0, sumY = 0, sumZ = 0;
                for (BlockPos utility : nearestBaseUtilities) {
                    // A utility block can belong to only one detected cluster. Excluding
                    // already-assigned blocks prevents nearby clusters from counting the
                    // same workstation/storage twice and producing duplicate base markers.
                    if (assigned.contains(utility)) continue;
                    if (Math.abs(candidate.getX() - utility.getX()) > 7
                            || Math.abs(candidate.getY() - utility.getY()) > 5
                            || Math.abs(candidate.getZ() - utility.getZ()) > 7) continue;
                    cluster.add(utility);
                    BlockState nearbyState = mc.level.getBlockState(utility);
                    if (isBaseWorkstation(nearbyState)) workstations++;
                    if (isBaseAutomationBlock(nearbyState)) automationBlocks++;
                    sumX += utility.getX();
                    sumY += utility.getY();
                    sumZ += utility.getZ();
                }
                // Storage is optional: workstation clusters or workstation +
                // automation infrastructure can identify a candidate without chests.
                boolean likelyBase = cluster.size() >= 4
                        && (workstations >= 2 || (workstations >= 1 && automationBlocks >= 2));
                if (likelyBase) {
                    int count = cluster.size();
                    cachedBaseCandidates.add(new BlockPos(
                            Math.floorDiv(sumX, count), Math.floorDiv(sumY, count), Math.floorDiv(sumZ, count)));
                    assigned.addAll(cluster);
                } else {
                    assigned.add(candidate);
                }
                if (cachedBaseCandidates.size() >= 24) break;
            }
        }
    }

    private static void addNearest(PriorityQueue<BlockPos> nearest, BlockPos candidate, int limit, BlockPos origin) {
        if (nearest.size() < limit) { nearest.add(candidate); return; }
        BlockPos farthest = nearest.peek();
        if (farthest != null && candidate.distSqr(origin) < farthest.distSqr(origin)) {
            nearest.poll();
            nearest.add(candidate);
        }
    }

    private static boolean isBaseWorkstation(BlockState state) {
        return state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE)
                || state.is(Blocks.SMOKER) || state.is(Blocks.CRAFTING_TABLE)
                || state.is(Blocks.ANVIL) || state.is(Blocks.CHIPPED_ANVIL)
                || state.is(Blocks.DAMAGED_ANVIL) || state.is(Blocks.BREWING_STAND)
                || state.is(Blocks.ENCHANTING_TABLE) || state.is(Blocks.LOOM)
                || state.is(Blocks.CARTOGRAPHY_TABLE) || state.is(Blocks.SMITHING_TABLE)
                || state.is(Blocks.STONECUTTER) || state.is(Blocks.GRINDSTONE)
                || state.is(Blocks.FLETCHING_TABLE) || state.is(Blocks.COMPOSTER);
    }

    private static boolean isBaseAutomationBlock(BlockState state) {
        return state.is(Blocks.HOPPER) || state.is(Blocks.DISPENSER)
                || state.is(Blocks.DROPPER) || state.is(Blocks.OBSERVER);
    }

    private static boolean isBaseUtility(BlockState state) {
        return isChest(state) || state.is(Blocks.FURNACE) || state.is(Blocks.BLAST_FURNACE)
                || state.is(Blocks.SMOKER) || state.is(Blocks.CRAFTING_TABLE)
                || state.is(Blocks.ANVIL) || state.is(Blocks.CHIPPED_ANVIL)
                || state.is(Blocks.DAMAGED_ANVIL) || state.is(Blocks.BREWING_STAND)
                || state.is(Blocks.ENCHANTING_TABLE) || state.is(Blocks.LOOM)
                || state.is(Blocks.CARTOGRAPHY_TABLE) || state.is(Blocks.SMITHING_TABLE)
                || state.is(Blocks.STONECUTTER) || state.is(Blocks.GRINDSTONE)
                || state.is(Blocks.FLETCHING_TABLE) || state.is(Blocks.COMPOSTER)
                || isBaseAutomationBlock(state);
    }

    private static boolean isChest(BlockState state) {
        return state.getBlock() instanceof ChestBlock
                || state.getBlock() instanceof EnderChestBlock
                || state.getBlock() instanceof BarrelBlock
                || state.getBlock() instanceof ShulkerBoxBlock;
    }

    /**
     * Stable, high-contrast palette so visually similar storage blocks are never
     * represented by the same ESP color. Trapped chests are deliberately red;
     * ordinary chests are gold, ender chests violet, and barrels cyan.
     */
    private static int containerColor(BlockState state) {
        if (state.is(Blocks.TRAPPED_CHEST)) return 0xFFFF3B30;
        if (state.getBlock() instanceof EnderChestBlock) return 0xFFB56BFF;
        if (state.getBlock() instanceof BarrelBlock) return 0xFF45D9FF;
        if (state.is(Blocks.WHITE_SHULKER_BOX)) return 0xFFF2F2F2;
        if (state.is(Blocks.ORANGE_SHULKER_BOX)) return 0xFFFF9B45;
        if (state.is(Blocks.MAGENTA_SHULKER_BOX)) return 0xFFE85BCE;
        if (state.is(Blocks.LIGHT_BLUE_SHULKER_BOX)) return 0xFF65CFFF;
        if (state.is(Blocks.YELLOW_SHULKER_BOX)) return 0xFFFFE05A;
        if (state.is(Blocks.LIME_SHULKER_BOX)) return 0xFF9BEB55;
        if (state.is(Blocks.PINK_SHULKER_BOX)) return 0xFFFF91C8;
        if (state.is(Blocks.GRAY_SHULKER_BOX)) return 0xFF858B98;
        if (state.is(Blocks.LIGHT_GRAY_SHULKER_BOX)) return 0xFFC7CDD6;
        if (state.is(Blocks.CYAN_SHULKER_BOX)) return 0xFF35D5C5;
        if (state.is(Blocks.PURPLE_SHULKER_BOX)) return 0xFF9B6BFF;
        if (state.is(Blocks.BLUE_SHULKER_BOX)) return 0xFF477BFF;
        if (state.is(Blocks.BROWN_SHULKER_BOX)) return 0xFFAA754E;
        if (state.is(Blocks.GREEN_SHULKER_BOX)) return 0xFF45B96B;
        if (state.is(Blocks.RED_SHULKER_BOX)) return 0xFFEF476F;
        if (state.is(Blocks.BLACK_SHULKER_BOX)) return 0xFF55515F;
        return 0xFFFFC56E; // ordinary chest
    }

    /** Distinct, readable outline colors for each supported ore family. */
    private static int oreColor(BlockState state) {
        if (state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE)) return 0xFF9299A8;
        if (state.is(Blocks.IRON_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE)) return 0xFFE5D5C2;
        if (state.is(Blocks.COPPER_ORE) || state.is(Blocks.DEEPSLATE_COPPER_ORE)) return 0xFFE58A55;
        if (state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE) || state.is(Blocks.NETHER_GOLD_ORE)) return 0xFFFFD34E;
        if (state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE)) return 0xFFFF555D;
        if (state.is(Blocks.LAPIS_ORE) || state.is(Blocks.DEEPSLATE_LAPIS_ORE)) return 0xFF568DFF;
        if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)) return 0xFF55E8E8;
        if (state.is(Blocks.EMERALD_ORE) || state.is(Blocks.DEEPSLATE_EMERALD_ORE)) return 0xFF55E58B;
        if (state.is(Blocks.NETHER_QUARTZ_ORE)) return 0xFFF1E2D1;
        if (state.is(Blocks.ANCIENT_DEBRIS)) return 0xFFB97855;
        return 0xFFB58CFF;
    }

    private static boolean isOre(BlockState state) {
        return state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE)
                || state.is(Blocks.IRON_ORE) || state.is(Blocks.DEEPSLATE_IRON_ORE)
                || state.is(Blocks.COPPER_ORE) || state.is(Blocks.DEEPSLATE_COPPER_ORE)
                || state.is(Blocks.GOLD_ORE) || state.is(Blocks.DEEPSLATE_GOLD_ORE)
                || state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE)
                || state.is(Blocks.LAPIS_ORE) || state.is(Blocks.DEEPSLATE_LAPIS_ORE)
                || state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE)
                || state.is(Blocks.EMERALD_ORE) || state.is(Blocks.DEEPSLATE_EMERALD_ORE)
                || state.is(Blocks.NETHER_QUARTZ_ORE) || state.is(Blocks.NETHER_GOLD_ORE)
                || state.is(Blocks.ANCIENT_DEBRIS);
    }

    private static void drawBox(BufferBuilder out, PoseStack.Pose pose, BlockPos pos, int color) {
        float x0 = pos.getX() + 0.04F, y0 = pos.getY() + 0.04F, z0 = pos.getZ() + 0.04F;
        float x1 = pos.getX() + 0.96F, y1 = pos.getY() + 0.96F, z1 = pos.getZ() + 0.96F;
        edge(out, pose, x0,y0,z0, x1,y0,z0,color); edge(out, pose, x1,y0,z0, x1,y0,z1,color);
        edge(out, pose, x1,y0,z1, x0,y0,z1,color); edge(out, pose, x0,y0,z1, x0,y0,z0,color);
        edge(out, pose, x0,y1,z0, x1,y1,z0,color); edge(out, pose, x1,y1,z0, x1,y1,z1,color);
        edge(out, pose, x1,y1,z1, x0,y1,z1,color); edge(out, pose, x0,y1,z1, x0,y1,z0,color);
        edge(out, pose, x0,y0,z0, x0,y1,z0,color); edge(out, pose, x1,y0,z0, x1,y1,z0,color);
        edge(out, pose, x1,y0,z1, x1,y1,z1,color); edge(out, pose, x0,y0,z1, x0,y1,z1,color);
    }

    /**
     * Distinct compact chest silhouette for containers whose animated block-entity
     * renderer cannot be replayed through the vanilla block-model path. The marker
     * remains a lightweight line mesh and is visible through walls like the ESP box.
     */
    private static void drawChestMarker(BufferBuilder out, PoseStack.Pose pose,
                                        BlockPos pos, int color) {
        float x0 = pos.getX() + 0.09F, x1 = pos.getX() + 0.91F;
        float y0 = pos.getY() + 0.08F, seam = pos.getY() + 0.66F;
        float y1 = pos.getY() + 0.91F;
        float z0 = pos.getZ() + 0.09F, z1 = pos.getZ() + 0.91F;
        // Lower container body.
        edge(out, pose, x0,y0,z0, x1,y0,z0,color);
        edge(out, pose, x1,y0,z0, x1,y0,z1,color);
        edge(out, pose, x1,y0,z1, x0,y0,z1,color);
        edge(out, pose, x0,y0,z1, x0,y0,z0,color);
        edge(out, pose, x0,seam,z0, x1,seam,z0,color);
        edge(out, pose, x1,seam,z0, x1,seam,z1,color);
        edge(out, pose, x1,seam,z1, x0,seam,z1,color);
        edge(out, pose, x0,seam,z1, x0,seam,z0,color);
        edge(out, pose, x0,y0,z0, x0,seam,z0,color);
        edge(out, pose, x1,y0,z0, x1,seam,z0,color);
        edge(out, pose, x1,y0,z1, x1,seam,z1,color);
        edge(out, pose, x0,y0,z1, x0,seam,z1,color);
        // Raised lid and center latch make it read as a chest, not a generic cube.
        edge(out, pose, x0,seam,z0, x0,y1,z0,color);
        edge(out, pose, x1,seam,z0, x1,y1,z0,color);
        edge(out, pose, x1,seam,z1, x1,y1,z1,color);
        edge(out, pose, x0,seam,z1, x0,y1,z1,color);
        edge(out, pose, x0,y1,z0, x1,y1,z0,color);
        edge(out, pose, x1,y1,z0, x1,y1,z1,color);
        edge(out, pose, x1,y1,z1, x0,y1,z1,color);
        edge(out, pose, x0,y1,z1, x0,y1,z0,color);
        float latchX = (x0 + x1) * 0.5F;
        float latchZ = z0 - 0.012F;
        edge(out, pose, latchX - 0.07F, seam - 0.08F, latchZ,
                latchX + 0.07F, seam - 0.08F, latchZ, brighten(color));
        edge(out, pose, latchX - 0.07F, seam - 0.08F, latchZ,
                latchX - 0.07F, seam + 0.10F, latchZ, brighten(color));
        edge(out, pose, latchX + 0.07F, seam - 0.08F, latchZ,
                latchX + 0.07F, seam + 0.10F, latchZ, brighten(color));
    }

    private static int brighten(int color) {
        int r = Math.min(255, ((color >>> 16) & 0xFF) + 55);
        int g = Math.min(255, ((color >>> 8) & 0xFF) + 55);
        int b = Math.min(255, (color & 0xFF) + 55);
        return (color & 0xFF000000) | (r << 16) | (g << 8) | b;
    }

    /**
     * Re-renders cached vanilla block models with the block atlas and depth testing disabled.
     * This gives ore Xray a real textured 3D model instead of only a wireframe cube.
     * Entity-animated containers (such as chests) are left to their dedicated renderer.
     */
    private static void renderCachedBlockModelsThroughWalls(Minecraft mc, WorldRenderContext context,
                                                                  BlockPos activeTarget) {
        if (cachedEspBlocks.isEmpty()) return;
        PoseStack matrices = context.matrices();
        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        BufferBuilder blockBuilder = new BufferBuilder(BLOCK_ALLOCATOR,
                VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        MultiBufferSource buffers = renderType -> blockBuilder;
        int rendered = 0;
        try {
            for (BlockPos pos : cachedEspBlocks) {
                // The active mining target has its own occlusion-aware render pass below.
                // Skip it here to avoid drawing the same textured model twice.
                if (activeTarget != null && activeTarget.equals(pos)) continue;
                if (!mc.level.hasChunkAt(pos)) continue;
                BlockState state = mc.level.getBlockState(pos);
                if (state.isAir() || state.getRenderShape() != RenderShape.MODEL) continue;
                matrices.pushPose();
                matrices.translate(pos.getX(), pos.getY(), pos.getZ());
                mc.getBlockRenderer().renderSingleBlock(state, matrices, buffers,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
                matrices.popPose();
                if (++rendered >= 128) break;
            }
            MeshData mesh = blockBuilder.build();
            if (mesh != null) drawBlock(mc, mesh);
        } finally {
            matrices.popPose();
        }
    }

    /**
     * Re-renders only the active target's vanilla block model when a solid block
     * occludes it. All other world geometry keeps the normal depth test.
     */
    private static void renderTargetOreThroughWalls(Minecraft mc, WorldRenderContext context, BlockPos target) {
        BlockState state = mc.level.getBlockState(target);
        if (state.isAir() || state.getRenderShape() != RenderShape.MODEL) return;

        Vec3 eye = mc.player.getEyePosition();
        Vec3 center = Vec3.atCenterOf(target);
        BlockHitResult hit = mc.level.clip(new ClipContext(
                eye, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS
                || hit.getBlockPos().equals(target)) return;

        PoseStack matrices = context.matrices();
        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        matrices.translate(target.getX(), target.getY(), target.getZ());
        BufferBuilder blockBuilder = new BufferBuilder(BLOCK_ALLOCATOR,
                VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        MultiBufferSource buffers = renderType -> blockBuilder;
        try {
            mc.getBlockRenderer().renderSingleBlock(state, matrices, buffers,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            MeshData mesh = blockBuilder.build();
            if (mesh != null) drawBlock(mc, mesh);
        } finally {
            matrices.popPose();
        }
    }

    private static void drawBlock(Minecraft mc, MeshData mesh) {
        MeshData.DrawState state = mesh.drawState();
        int bytes = state.vertexCount() * state.format().getVertexSize();
        if (blockVertexBuffer == null || blockVertexBuffer.size() < bytes) {
            if (blockVertexBuffer != null) blockVertexBuffer.close();
            blockVertexBuffer = new MappableRingBuffer(() -> "Nebula ore scanner block",
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE, bytes);
        }
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (GpuBuffer.MappedView mapped = encoder.mapBuffer(
                blockVertexBuffer.currentBuffer().slice(0, mesh.vertexBuffer().remaining()), false, true)) {
            MemoryUtil.memCopy(mesh.vertexBuffer(), mapped.data());
        }

        AbstractTexture atlas = mc.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
        GpuBuffer vertices = blockVertexBuffer.currentBuffer();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(THROUGH_WALL_BLOCKS.getVertexFormatMode());
        GpuBuffer indexBuffer = indices.getBuffer(state.indexCount());
        VertexFormat.IndexType indexType = indices.type();
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(), new Vector4f(1,1,1,1), new Vector3f(), new Matrix4f());
        try (RenderPass pass = encoder.createRenderPass(() -> "Nebula ore scanner block",
                mc.getMainRenderTarget().getColorTextureView(), OptionalInt.empty(),
                mc.getMainRenderTarget().getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(THROUGH_WALL_BLOCKS);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.bindTexture("Sampler0", atlas.getTextureView(), atlas.getSampler());
            pass.bindTexture("Sampler2", mc.gameRenderer.lightTexture().getTextureView(),
                    RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
            pass.setVertexBuffer(0, vertices);
            pass.setIndexBuffer(indexBuffer, indexType);
            pass.drawIndexed(0, 0, state.indexCount(), 1);
        } finally {
            mesh.close();
            blockVertexBuffer.rotate();
        }
    }

    private static void edge(BufferBuilder out, PoseStack.Pose pose,
                             float ax,float ay,float az,float bx,float by,float bz,int color) {
        out.addVertex(pose, ax, ay, az).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
        out.addVertex(pose, bx, by, bz).setColor(color).setNormal(pose, 0.0F, 1.0F, 0.0F).setLineWidth(2.0F);
    }

    private static void draw(Minecraft mc, MeshData mesh) {
        MeshData.DrawState state = mesh.drawState();
        int bytes = state.vertexCount() * state.format().getVertexSize();
        if (vertexBuffer == null || vertexBuffer.size() < bytes) {
            if (vertexBuffer != null) vertexBuffer.close();
            vertexBuffer = new MappableRingBuffer(() -> "Nebula ore scanner",
                    GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE, bytes);
        }
        CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
        try (GpuBuffer.MappedView mapped = encoder.mapBuffer(
                vertexBuffer.currentBuffer().slice(0, mesh.vertexBuffer().remaining()), false, true)) {
            MemoryUtil.memCopy(mesh.vertexBuffer(), mapped.data());
        }

        GpuBuffer vertices = vertexBuffer.currentBuffer();
        RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(THROUGH_WALL_LINES.getVertexFormatMode());
        GpuBuffer indexBuffer = indices.getBuffer(state.indexCount());
        VertexFormat.IndexType indexType = indices.type();
        GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(), new Vector4f(1,1,1,1), new Vector3f(), new Matrix4f());
        try (RenderPass pass = encoder.createRenderPass(() -> "Nebula ore scanner",
                mc.getMainRenderTarget().getColorTextureView(), OptionalInt.empty(),
                mc.getMainRenderTarget().getDepthTextureView(), OptionalDouble.empty())) {
            pass.setPipeline(THROUGH_WALL_LINES);
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.setVertexBuffer(0, vertices);
            pass.setIndexBuffer(indexBuffer, indexType);
            pass.drawIndexed(0, 0, state.indexCount(), 1);
        } finally {
            mesh.close();
            vertexBuffer.rotate();
        }
    }
}
