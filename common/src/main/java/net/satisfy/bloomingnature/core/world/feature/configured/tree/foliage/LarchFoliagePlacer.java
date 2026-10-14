package net.satisfy.bloomingnature.core.world.feature.configured.tree.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.LarchTrunkPlacer;
import org.jetbrains.annotations.NotNull;

public class LarchFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<LarchFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i)
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("drip_chance").forGetter(p -> p.dripChance))
            .apply(i, LarchFoliagePlacer::new));

    private final float dripChance;

    public LarchFoliagePlacer(IntProvider radius, IntProvider offset, float dripChance) {
        super(radius, offset);
        this.dripChance = dripChance;
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.LARCH_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        BlockPos center = attachment.pos();
        switch (attachment.radiusOffset()) {
            case LarchTrunkPlacer.CROWN -> {
                placeLayer(level, setter, random, config, center, 2, 0, false);
                placeLayer(level, setter, random, config, center, 1, 1, false);
                TreeShape shape = TreeShape.current();
                int maxMantle = shape.radius(3, 2, 3);
                for (int y = 0; y > -foliageHeight; y--) {
                    float progress = -y / (float) foliageHeight;
                    int mantle = Math.min(maxMantle, Math.round(0.8F + shape.curve(progress) * (maxMantle - 0.4F)));
                    if ((y & 1) != 0 && mantle > 1) {
                        mantle--;
                    }
                    placeMantle(level, setter, random, config, center, y, mantle, progress < 0.66F);
                }
            }
            case LarchTrunkPlacer.SPIRE -> {
                placeLayer(level, setter, random, config, center, 1, 0, false);
                placeLayer(level, setter, random, config, center, 0, 1, false);
                placeLayer(level, setter, random, config, center, -1, 1, true);
            }
            case LarchTrunkPlacer.HUGE_BRANCH -> {
                placeLayer(level, setter, random, config, center, -1, 1, false);
                placeLayer(level, setter, random, config, center, 0, 1, true);
                placeLayer(level, setter, random, config, center, 1, 1, false);
            }
            case LarchTrunkPlacer.LARGE_BRANCH -> {
                placeLayer(level, setter, random, config, center, 0, 1, true);
                placeLayer(level, setter, random, config, center, 1, 1, false);
            }
            default -> {
                placeLayer(level, setter, random, config, center, 0, 1, false);
                placeLayer(level, setter, random, config, center, 1, 0, false);
            }
        }
    }

    private void placeMantle(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, int y, int layerRadius, boolean ragged) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -layerRadius; dx <= layerRadius; dx++) {
            for (int dz = -layerRadius; dz <= layerRadius; dz++) {
                int distance = dx * dx + dz * dz;
                if (distance > layerRadius * layerRadius + (layerRadius == 1 ? 0 : 1)) {
                    continue;
                }
                if (distance >= layerRadius * layerRadius && layerRadius > 1 && random.nextInt(ragged ? 4 : 6) == 0) {
                    continue;
                }
                pos.setWithOffset(center, dx, y, dz);
                tryPlaceLeaf(level, setter, random, config, pos);
            }
        }
    }

    private void placeLayer(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, int y, int layerRadius, boolean square) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -layerRadius; dx <= layerRadius; dx++) {
            for (int dz = -layerRadius; dz <= layerRadius; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if (square ? ax == layerRadius && az == layerRadius && layerRadius > 0 : ax + az > layerRadius) {
                    continue;
                }
                if ((dx != 0 || dz != 0) && random.nextInt(6) == 0) {
                    continue;
                }
                pos.setWithOffset(center, dx, y, dz);
                if (tryPlaceLeaf(level, setter, random, config, pos) && random.nextFloat() < dripChance) {
                    BlockPos below = pos.below();
                    if (TreeFeature.isAirOrLeaves(level, below) && level.isStateAtPosition(below.below(), state -> state.isAir())) {
                        tryPlaceLeaf(level, setter, random, config, below.mutable());
                    }
                }
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        TreeShape shape = TreeShape.roll(random);
        return Math.max(3, Math.round(height * (1.0F - shape.crown(0.15F))));
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
