package net.satisfy.bloomingnature.core.world.feature.configured.tree.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.FirTrunkPlacer;
import org.jetbrains.annotations.NotNull;

public class FirFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<FirFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i)
            .and(Codec.intRange(0, 8).fieldOf("bare_height").forGetter(p -> p.bareHeight))
            .and(Codec.intRange(2, 6).fieldOf("max_radius").forGetter(p -> p.maxRadius))
            .and(Codec.BOOL.fieldOf("young").orElse(false).forGetter(p -> p.young))
            .and(Codec.BOOL.fieldOf("droop").orElse(false).forGetter(p -> p.droop))
            .apply(i, FirFoliagePlacer::new));

    private final int bareHeight;
    private final int maxRadius;
    private final boolean young;
    private final boolean droop;

    public FirFoliagePlacer(IntProvider radius, IntProvider offset, int bareHeight, int maxRadius, boolean young, boolean droop) {
        super(radius, offset);
        this.bareHeight = bareHeight;
        this.maxRadius = maxRadius;
        this.young = young;
        this.droop = droop;
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.FIR_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        BlockPos top = attachment.pos();
        if (attachment.radiusOffset() == FirTrunkPlacer.SPIRE) {
            placeLayer(level, setter, random, config, top, 1, 0, false, false);
            placeLayer(level, setter, random, config, top, 0, 0, false, false);
            placeLayer(level, setter, random, config, top, -1, 1, false, false);
            placeLayer(level, setter, random, config, top, -2, 1, false, false);
            return;
        }
        if (attachment.radiusOffset() == FirTrunkPlacer.BRANCH_TIP) {
            placeDroop(level, setter, random, config, top);
            return;
        }
        TreeShape shape = TreeShape.current();
        int bare = FirTrunkPlacer.bare(shape, bareHeight);
        if (young) {
            placeYoung(level, setter, random, config, top, foliageHeight);
            return;
        }
        boolean thick = attachment.doubleTrunk();
        int radius2 = shape.radius(maxRadius, 2, 6);
        int trunkHeight = foliageHeight + bare;
        placeLayer(level, setter, random, config, top, 2, 0, thick, false);
        placeLayer(level, setter, random, config, top, 1, 0, thick, false);
        placeLayer(level, setter, random, config, top, 0, 1, thick, false);
        int tiers = FirTrunkPlacer.tierCount(trunkHeight, bare);
        for (int tier = 0; tier < tiers; tier++) {
            int widest = FirTrunkPlacer.widestRadius(shape, tier, tiers, radius2);
            int bottom = FirTrunkPlacer.widestLayer(tier);
            for (int layer = 0; layer < FirTrunkPlacer.TIER_HEIGHT; layer++) {
                int y = bottom + layer;
                if (trunkHeight + y < bare) {
                    continue;
                }
                placeLayer(level, setter, random, config, top, y, Math.max(1, widest - layer), thick, droop && layer == 0 && widest >= 3);
            }
        }
    }

    private void placeYoung(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, int foliageHeight) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int spire = 1 + random.nextInt(3);
        for (int y = 0; y < spire; y++) {
            place(level, setter, random, config, top, pos, 0, y, 0);
        }
        int bottom = -foliageHeight + 1;
        int wideStart = Math.round(bottom * 0.7F);
        for (int y = -1; y >= bottom; y--) {
            if (y == bottom) {
                placeCorners(level, setter, random, config, top, pos, y);
                placeCross(level, setter, random, config, top, pos, y, 1);
                continue;
            }
            if (y > wideStart) {
                placeCross(level, setter, random, config, top, pos, y, 1);
                placeCorners(level, setter, random, config, top, pos, y);
                if (random.nextInt(4) == 0) {
                    place(level, setter, random, config, top, pos, random.nextBoolean() ? 1 : -1, y + 1, random.nextBoolean() ? 1 : -1);
                }
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    place(level, setter, random, config, top, pos, dx, y, dz);
                }
            }
            placeCross(level, setter, random, config, top, pos, y, 2);
            for (int side = -1; side <= 1; side += 2) {
                for (int offsetSide = -1; offsetSide <= 1; offsetSide += 2) {
                    if (random.nextBoolean()) {
                        place(level, setter, random, config, top, pos, 2 * side, y, offsetSide);
                    }
                    if (random.nextBoolean()) {
                        place(level, setter, random, config, top, pos, offsetSide, y, 2 * side);
                    }
                }
            }
        }
    }

    private void placeCross(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, BlockPos.MutableBlockPos pos, int y, int distance) {
        place(level, setter, random, config, top, pos, distance, y, 0);
        place(level, setter, random, config, top, pos, -distance, y, 0);
        place(level, setter, random, config, top, pos, 0, y, distance);
        place(level, setter, random, config, top, pos, 0, y, -distance);
    }

    private void placeCorners(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, BlockPos.MutableBlockPos pos, int y) {
        for (int dx = -1; dx <= 1; dx += 2) {
            for (int dz = -1; dz <= 1; dz += 2) {
                if (random.nextBoolean()) {
                    place(level, setter, random, config, top, pos, dx, y, dz);
                }
            }
        }
    }

    private void place(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, BlockPos.MutableBlockPos pos, int dx, int dy, int dz) {
        pos.setWithOffset(top, dx, dy, dz);
        tryPlaceLeaf(level, setter, random, config, pos);
    }

    private void placeDroop(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos tip) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        pos.setWithOffset(tip, 0, -1, 0);
        if (!tryPlaceLeaf(level, setter, random, config, pos)) {
            return;
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) + Math.abs(dz) == 1 && random.nextInt(3) != 0) {
                    pos.setWithOffset(tip, dx, -1, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                }
            }
        }
        if (random.nextInt(3) != 0) {
            pos.setWithOffset(tip, 0, -2, 0);
            tryPlaceLeaf(level, setter, random, config, pos);
        }
    }

    private void placeLayer(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, int y, int layerRadius, boolean thick, boolean hanging) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int extra = thick ? 1 : 0;
        for (int dx = -layerRadius; dx <= layerRadius + extra; dx++) {
            for (int dz = -layerRadius; dz <= layerRadius + extra; dz++) {
                int ax = thick ? Math.min(Math.abs(dx), Math.abs(dx - 1)) : Math.abs(dx);
                int az = thick ? Math.min(Math.abs(dz), Math.abs(dz - 1)) : Math.abs(dz);
                boolean inside = layerRadius <= 1 ? ax + az <= layerRadius : ax * ax + az * az <= layerRadius * layerRadius + 1;
                if (!inside) {
                    continue;
                }
                if (layerRadius >= 2 && ax * ax + az * az >= (layerRadius - 1) * (layerRadius - 1) + 1 && random.nextInt(6) == 0) {
                    continue;
                }
                int drop = 0;
                if (hanging && ax * ax + az * az > (layerRadius - 1) * (layerRadius - 1)) {
                    drop = 1;
                }
                pos.setWithOffset(top, dx, y - drop, dz);
                tryPlaceLeaf(level, setter, random, config, pos);
                if (hanging && drop == 1 && (ax == 0 || az == 0) && random.nextBoolean()) {
                    pos.setWithOffset(top, dx, y - 2, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                }
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        TreeShape shape = TreeShape.roll(random);
        return Math.max(1, height - FirTrunkPlacer.bare(shape, bareHeight));
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
