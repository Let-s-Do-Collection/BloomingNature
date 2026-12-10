package net.satisfy.bloomingnature.core.world;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.phys.AABB;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.core.registry.ObjectRegistry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;

public final class CragstoneRepair {
    private static final int BOTTOM = 100;
    private static final int TOP = 116;
    private static final int CELL = 6;
    private static final int COBBLED_PERCENT = 30;
    private static final int MAX_RADIUS = 32;
    private static final int CARVER_RANGE = 8;
    private static final double MAX_CRAGSTONE = 0.05;
    private static final double MAX_STONE = 0.1;
    private static final double MIN_GAPS = 0.4;
    private static final long TICK_BUDGET_NANOS = 25_000_000L;
    private static final String KEY = "command.bloomingnature.repair_cragstone.";

    private static Job job;

    private record Repair(ChunkPos pos, LongList blocks) {
    }

    private static final class Job {
        private final CommandSourceStack source;
        private final ServerLevel level;
        private final NoiseBasedChunkGenerator generator;
        private final Queue<ChunkPos> chunks = new ArrayDeque<>();
        private final List<Repair> repairs = new ArrayList<>();
        private ProtoChunk proto;
        private CompletableFuture<?> noise;
        private boolean placing;
        private int next;
        private int checked;
        private int placed;
        private int skipped;

        private Job(CommandSourceStack source, ServerLevel level, NoiseBasedChunkGenerator generator) {
            this.source = source;
            this.level = level;
            this.generator = generator;
        }

        private boolean isScanning() {
            return noise != null || !chunks.isEmpty();
        }
    }

    private CragstoneRepair() {
    }

    public static void init() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> dispatcher.register(Commands.literal(BloomingNature.MOD_ID)
                .then(Commands.literal("repair_cragstone")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("confirm").executes(CragstoneRepair::confirm))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(0, MAX_RADIUS)).executes(CragstoneRepair::scan)))));
        TickEvent.SERVER_POST.register(CragstoneRepair::tick);
        LifecycleEvent.SERVER_STOPPING.register(server -> job = null);
    }

    private static Component message(String key, Object... args) {
        return Component.translatable(KEY + key, args);
    }

    private static int scan(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        if (level.dimension() != Level.OVERWORLD || !(level.getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator generator)) {
            source.sendFailure(message("wrong_dimension"));
            return 0;
        }
        if (job != null && (job.placing || job.isScanning())) {
            source.sendFailure(message("busy"));
            return 0;
        }
        Job started = new Job(source, level, generator);
        ChunkPos center = new ChunkPos(BlockPos.containing(source.getPosition()));
        ChunkPos.rangeClosed(center, IntegerArgumentType.getInteger(context, "radius"))
                .filter(pos -> level.getChunkSource().getChunkNow(pos.x, pos.z) != null)
                .forEach(started.chunks::add);
        job = started;
        int count = started.chunks.size();
        source.sendSuccess(() -> message("started", count), true);
        return count;
    }

    private static int confirm(CommandContext<CommandSourceStack> context) {
        if (job != null && (job.placing || job.isScanning())) {
            context.getSource().sendFailure(message("busy"));
            return 0;
        }
        if (job == null || job.repairs.isEmpty()) {
            context.getSource().sendFailure(message("no_scan"));
            return 0;
        }
        job.placing = true;
        return job.repairs.size();
    }

    private static void tick(MinecraftServer server) {
        if (job == null) {
            return;
        }
        if (job.placing) {
            place(job);
        } else if (job.isScanning()) {
            advance(job);
        }
    }

    private static void advance(Job job) {
        ServerLevel level = job.level;
        if (job.noise == null) {
            ChunkPos pos = job.chunks.poll();
            job.proto = new ProtoChunk(pos, UpgradeData.EMPTY, level, level.registryAccess().registryOrThrow(Registries.BIOME), null);
            job.noise = job.generator.fillFromNoise(Blender.empty(), level.getChunkSource().randomState(), level.structureManager(), job.proto);
            return;
        }
        if (!job.noise.isDone()) {
            return;
        }
        boolean failed = job.noise.isCompletedExceptionally();
        ProtoChunk proto = job.proto;
        job.noise = null;
        job.proto = null;
        LevelChunk chunk = level.getChunkSource().getChunkNow(proto.getPos().x, proto.getPos().z);
        if (!failed && chunk != null) {
            job.checked++;
            LongList missing = findMissing(level, chunk, findExpected(level, job.generator, proto));
            if (!missing.isEmpty()) {
                job.repairs.add(new Repair(chunk.getPos(), missing));
            }
        }
        if (job.chunks.isEmpty()) {
            int total = job.repairs.stream().mapToInt(repair -> repair.blocks.size()).sum();
            Component result = total == 0 ? message("nothing", job.checked) : message("found", total, job.repairs.size(), job.checked);
            job.source.sendSuccess(() -> result, true);
        }
    }

    private static LongList findExpected(ServerLevel level, NoiseBasedChunkGenerator generator, ProtoChunk proto) {
        RandomState random = level.getChunkSource().randomState();
        BiomeManager biomes = level.getBiomeManager();
        Registry<Biome> registry = level.registryAccess().registryOrThrow(Registries.BIOME);
        ChunkPos pos = proto.getPos();
        int[] heights = new int[256];
        for (int i = 0; i < heights.length; i++) {
            heights[i] = proto.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i & 15, i >> 4) + 1;
        }
        generator.buildSurface(proto, new WorldGenerationContext(generator, level), random, level.structureManager(), biomes, registry, Blender.empty());
        carve(level, generator, proto, random, biomes);
        LongList expected = new LongArrayList();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int i = 0; i < heights.length; i++) {
            if (heights[i] < BOTTOM) {
                continue;
            }
            int x = pos.getBlockX(i & 15);
            int z = pos.getBlockZ(i >> 4);
            Holder<Biome> biome = biomes.getBiome(cursor.set(x, heights[i], z));
            if (!biome.is(BiomeTags.IS_OVERWORLD) || biome.is(Biomes.STONY_PEAKS)) {
                continue;
            }
            for (int y = heights[i]; y >= BOTTOM; y--) {
                if (proto.getBlockState(cursor.set(x, y, z)).is(Blocks.STONE) && isHigh(x, y, z)) {
                    expected.add(cursor.asLong());
                }
            }
        }
        return expected;
    }

    private static void carve(ServerLevel level, NoiseBasedChunkGenerator generator, ProtoChunk proto, RandomState randomState, BiomeManager biomes) {
        NoiseChunk noise = proto.getOrCreateNoiseChunk(chunk -> {
            throw new IllegalStateException("Missing noise for " + chunk.getPos());
        });
        Aquifer aquifer = noise.aquifer();
        CarvingContext context = new CarvingContext(generator, level.registryAccess(), proto.getHeightAccessorForGeneration(), noise, randomState, generator.generatorSettings().value().surfaceRule());
        CarvingMask mask = proto.getOrCreateCarvingMask(GenerationStep.Carving.AIR);
        BiomeSource source = generator.getBiomeSource();
        BiomeManager carverBiomes = biomes.withDifferentSource((x, y, z) -> source.getNoiseBiome(x, y, z, randomState.sampler()));
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        for (int dx = -CARVER_RANGE; dx <= CARVER_RANGE; dx++) {
            for (int dz = -CARVER_RANGE; dz <= CARVER_RANGE; dz++) {
                ChunkPos start = new ChunkPos(proto.getPos().x + dx, proto.getPos().z + dz);
                Holder<Biome> biome = source.getNoiseBiome(QuartPos.fromBlock(start.getMinBlockX()), 0, QuartPos.fromBlock(start.getMinBlockZ()), randomState.sampler());
                int index = 0;
                for (Holder<ConfiguredWorldCarver<?>> holder : generator.getBiomeGenerationSettings(biome).getCarvers(GenerationStep.Carving.AIR)) {
                    ConfiguredWorldCarver<?> carver = holder.value();
                    random.setLargeFeatureSeed(level.getSeed() + index, start.x, start.z);
                    if (carver.isStartChunk(random)) {
                        carver.carve(context, proto, carverBiomes::getBiome, random, aquifer, start, mask);
                    }
                    index++;
                }
            }
        }
    }

    private static LongList findMissing(ServerLevel level, LevelChunk chunk, LongList expected) {
        LongList missing = new LongArrayList();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int cragstone = 0;
        int stone = 0;
        int gaps = 0;
        for (int i = 0; i < expected.size(); i++) {
            BlockState state = chunk.getBlockState(cursor.set(expected.getLong(i)));
            if (state.is(ObjectRegistry.CRAGSTONE.get()) || state.is(ObjectRegistry.COBBLED_CRAGSTONE.get())) {
                cragstone++;
            } else if (state.is(Blocks.STONE)) {
                stone++;
            } else if (isGap(state)) {
                gaps++;
                if (level.getBrightness(LightLayer.BLOCK, cursor) == 0) {
                    missing.add(cursor.asLong());
                }
            }
        }
        int total = expected.size();
        if (cragstone > total * MAX_CRAGSTONE || stone > total * MAX_STONE || gaps < total * MIN_GAPS) {
            return LongList.of();
        }
        return missing;
    }

    private static boolean isGap(BlockState state) {
        return state.is(Blocks.AIR) || state.getBlock() instanceof LiquidBlock && !state.getFluidState().isSource();
    }

    private static void place(Job job) {
        long end = System.nanoTime() + TICK_BUDGET_NANOS;
        while (job.next < job.repairs.size() && System.nanoTime() < end) {
            Repair repair = job.repairs.get(job.next++);
            if (job.level.getChunkSource().getChunkNow(repair.pos.x, repair.pos.z) == null) {
                job.skipped++;
            } else {
                job.placed += restore(job.level, repair);
            }
        }
        if (job.next >= job.repairs.size()) {
            CragstoneRepair.job = null;
            job.source.sendSuccess(() -> message("done", job.placed, job.skipped), true);
        }
    }

    private static int restore(ServerLevel level, Repair repair) {
        ChunkPos pos = repair.pos;
        AABB area = new AABB(pos.getMinBlockX(), level.getMinBuildHeight(), pos.getMinBlockZ(), pos.getMaxBlockX() + 1, level.getMaxBuildHeight(), pos.getMaxBlockZ() + 1);
        List<AABB> occupied = level.getEntitiesOfClass(LivingEntity.class, area).stream().map(LivingEntity::getBoundingBox).toList();
        BlockState cragstone = ObjectRegistry.CRAGSTONE.get().defaultBlockState();
        BlockState cobbled = ObjectRegistry.COBBLED_CRAGSTONE.get().defaultBlockState();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int placed = 0;
        for (int i = 0; i < repair.blocks.size(); i++) {
            cursor.set(repair.blocks.getLong(i));
            AABB block = new AABB(cursor);
            if (!isGap(level.getBlockState(cursor)) || occupied.stream().anyMatch(block::intersects)) {
                continue;
            }
            BlockState state = isCobbled(cursor.getX(), cursor.getY(), cursor.getZ()) ? cobbled : cragstone;
            if (level.setBlock(cursor, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE)) {
                placed++;
            }
        }
        return placed;
    }

    private static boolean isHigh(int x, int y, int z) {
        if (y >= TOP) {
            return true;
        }
        double chance = (double) (y - BOTTOM) / (TOP - BOTTOM);
        return (Mth.getSeed(x, y, z) >>> 11 & 0xFFFF) / 65536.0 < chance;
    }

    private static boolean isCobbled(int x, int y, int z) {
        int cx = Math.floorDiv(x, CELL);
        int cy = Math.floorDiv(y, CELL);
        int cz = Math.floorDiv(z, CELL);
        long best = Long.MAX_VALUE;
        long nearest = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    long h = Mth.getSeed(cx + dx, cy + dy, cz + dz);
                    long px = (cx + dx) * CELL + Math.floorMod(h >>> 8, CELL);
                    long py = (cy + dy) * CELL + Math.floorMod(h >>> 16, CELL);
                    long pz = (cz + dz) * CELL + Math.floorMod(h >>> 24, CELL);
                    long d = (x - px) * (x - px) + (y - py) * (y - py) + (z - pz) * (z - pz);
                    if (d < best) {
                        best = d;
                        nearest = h;
                    }
                }
            }
        }
        return Math.floorMod(nearest >>> 32, 100) < COBBLED_PERCENT;
    }
}
