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

public class OakFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<OakFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            foliagePlacerParts(instance).apply(instance, OakFoliagePlacer::new)
    );

    private static final int FOLIAGE_HEIGHT = 3;
    private static final int TOP_CLUSTER_RADIUS = 3;

    private static final Layer[] LAYERS = {
            new Layer(1, -1, 0.1F),
            new Layer(0, 0, 0.25F),
            new Layer(-1, 0, 0.3F),
            new Layer(-2, -1, 0.5F)
    };

    public OakFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.OAK_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(@NotNull LevelSimulatedReader level, @NotNull FoliageSetter setter, @NotNull RandomSource random, @NotNull TreeConfiguration config, int treeHeight, @NotNull FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        int clusterRadius = Math.max(1, radius + attachment.radiusOffset());
        BlockPos center = attachment.pos().above(offset);

        for (Layer layer : LAYERS) {
            placeDisc(level, setter, random, config, center, layer.dy(), clusterRadius + layer.radiusDelta(), layer.dropChance());
        }

        if (clusterRadius >= TOP_CLUSTER_RADIUS) {
            placeDisc(level, setter, random, config, center, 2, clusterRadius - 2, 0.0F);
        }
    }

    private void placeDisc(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, int dy, int radius, float dropChance) {
        if (radius < 0) {
            return;
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        float outer = (radius + 0.5F) * (radius + 0.5F);
        float inner = (radius - 0.5F) * (radius - 0.5F);

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                float distance = dx * dx + dz * dz;
                if (distance > outer) {
                    continue;
                }
                if (distance > inner && random.nextFloat() < dropChance) {
                    continue;
                }
                pos.setWithOffset(center, dx, dy, dz);
                tryPlaceLeaf(level, setter, random, config, pos);
            }
        }
    }

    @Override
    public int foliageHeight(@NotNull RandomSource random, int height, @NotNull TreeConfiguration config) {
        return FOLIAGE_HEIGHT;
    }

    @Override
    protected boolean shouldSkipLocation(@NotNull RandomSource random, int localX, int localY, int localZ, int range, boolean large) {
        return false;
    }

    private record Layer(int dy, int radiusDelta, float dropChance) {
    }
}
