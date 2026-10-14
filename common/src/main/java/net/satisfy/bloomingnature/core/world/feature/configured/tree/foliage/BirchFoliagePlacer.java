package net.satisfy.bloomingnature.core.world.feature.configured.tree.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.BirchTrunkPlacer;
import org.jetbrains.annotations.NotNull;

public class BirchFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<BirchFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i)
            .and(IntProvider.codec(0, 4).fieldOf("strand_length").forGetter(p -> p.strandLength))
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("crown_start").forGetter(p -> p.crownStart))
            .and(Codec.intRange(1, 3).fieldOf("mantle_radius").forGetter(p -> p.mantleRadius))
            .apply(i, BirchFoliagePlacer::new));
    private static final int MAX_DISTANCE = 6;
    private static final int MIN_GROUND_CLEARANCE = 3;

    private final IntProvider strandLength;
    private final float crownStart;
    private final int mantleRadius;

    public BirchFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider strandLength, float crownStart, int mantleRadius) {
        super(radius, offset);
        this.strandLength = strandLength;
        this.crownStart = crownStart;
        this.mantleRadius = mantleRadius;
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.BIRCH_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        BlockPos center = attachment.pos();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        if (attachment.radiusOffset() == BirchTrunkPlacer.CROWN) {
            place(level, setter, random, config, center, pos, 0, 1, 0);
            place(level, setter, random, config, center, pos, 0, 0, 0);
            placeCross(level, setter, random, config, center, pos, -1);
            placeCross(level, setter, random, config, center, pos, -2);
            hangStrands(level, setter, random, config, center.below(2), pos, Integer.MAX_VALUE);
            TreeShape shape = TreeShape.current();
            int mantle = shape.radius(mantleRadius, 1, 2);
            for (int y = -3; y > -foliageHeight; y--) {
                float progress = 1.0F + y / (float) foliageHeight;
                int layer = Math.max(1, Math.round(mantle * Mth.sin(Mth.PI * (0.15F + 0.85F * shape.curve(progress)))));
                placeMantle(level, setter, random, config, center, pos, y, layer, y <= -foliageHeight + 2);
            }
            return;
        }
        place(level, setter, random, config, center, pos, 0, 1, 0);
        placeCross(level, setter, random, config, center, pos, 0);
        placeCross(level, setter, random, config, center, pos, 1);
        int clearance = attachment.radiusOffset() - BirchTrunkPlacer.BRANCH_BASE - MIN_GROUND_CLEARANCE;
        hangStrands(level, setter, random, config, center, pos, clearance);
    }

    private void placeCross(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, BlockPos.MutableBlockPos pos, int y) {
        place(level, setter, random, config, center, pos, 0, y, 0);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                boolean corner = dx != 0 && dz != 0;
                if (corner ? random.nextInt(2) == 0 : random.nextInt(8) == 0) {
                    continue;
                }
                place(level, setter, random, config, center, pos, dx, y, dz);
            }
        }
    }

    private void placeMantle(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, BlockPos.MutableBlockPos pos, int y, int layerRadius, boolean frayed) {
        for (int dx = -layerRadius; dx <= layerRadius; dx++) {
            for (int dz = -layerRadius; dz <= layerRadius; dz++) {
                int distance = dx * dx + dz * dz;
                if (distance > layerRadius * layerRadius + (layerRadius == 1 ? 0 : 1)) {
                    continue;
                }
                if (distance >= layerRadius * layerRadius && random.nextInt(frayed ? 2 : 4) == 0) {
                    continue;
                }
                place(level, setter, random, config, center, pos, dx, y, dz);
            }
        }
    }

    private void hangStrands(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, BlockPos.MutableBlockPos pos, int maxLength) {
        int strands = 1 + random.nextInt(3);
        for (int i = 0; i < strands; i++) {
            int dx = random.nextInt(3) - 1;
            int dz = random.nextInt(3) - 1;
            if (dx == 0 && dz == 0) {
                dx = random.nextBoolean() ? 1 : -1;
            }
            int distance = Math.abs(dx) + Math.abs(dz);
            int length = Math.min(Math.min(strandLength.sample(random), MAX_DISTANCE - distance), maxLength);
            place(level, setter, random, config, center, pos, dx, 0, dz);
            for (int dy = 1; dy <= length; dy++) {
                pos.setWithOffset(center, dx, -dy, dz);
                if (!tryPlaceLeaf(level, setter, random, config, pos)) {
                    break;
                }
            }
        }
    }

    private void place(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, BlockPos.MutableBlockPos pos, int dx, int dy, int dz) {
        pos.setWithOffset(center, dx, dy, dz);
        tryPlaceLeaf(level, setter, random, config, pos);
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        TreeShape shape = TreeShape.roll(random);
        return Math.max(3, height - Math.max(2, Math.round(height * shape.crown(crownStart))) + 1);
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
