package net.satisfy.bloomingnature.core.world.feature.configured.tree.foliage;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import org.jetbrains.annotations.NotNull;

public class SlimFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<SlimFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance)
                    .and(IntProvider.codec(0, 24).fieldOf("trunk_height").forGetter(placer -> placer.trunkHeight))
                    .apply(instance, SlimFoliagePlacer::new)
    );

    private final IntProvider trunkHeight;

    public SlimFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider height) {
        super(radius, offset);
        this.trunkHeight = height;
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.SLIM_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter foliageSetter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int foliageRadius, int offset) {
        BlockPos blockPos = attachment.pos();
        int maxRadius = foliageRadius + attachment.radiusOffset();
        placeLeavesRow(level, foliageSetter, random, config, blockPos, 0, offset + 1, attachment.doubleTrunk());
        for (int i = 0; i < foliageHeight; i++) {
            placeLeavesRow(level, foliageSetter, random, config, blockPos, layerRadius(random, i, foliageHeight, maxRadius), offset - i, attachment.doubleTrunk());
        }
    }

    private static int layerRadius(RandomSource random, int layer, int foliageHeight, int maxRadius) {
        int narrow = Math.min(1, maxRadius);
        if (layer == 0 || layer == foliageHeight - 1 || layer == 1 && foliageHeight >= 7) {
            return narrow;
        }
        boolean shoulder = layer == 2 || layer == foliageHeight - 2;
        if (shoulder && foliageHeight >= 8 && random.nextBoolean()) {
            return Math.max(narrow, maxRadius - 1);
        }
        return maxRadius;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        if (range <= 0) {
            return false;
        }
        if (localX == range && localZ == range) {
            return true;
        }
        return range > 1 && (localX == range || localZ == range) && random.nextInt(3) == 0;
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return Math.max(5, height - this.trunkHeight.sample(random));
    }
}
