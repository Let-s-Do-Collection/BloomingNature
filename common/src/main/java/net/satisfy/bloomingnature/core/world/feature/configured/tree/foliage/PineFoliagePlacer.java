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
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.PineTrunkPlacer;
import org.jetbrains.annotations.NotNull;

public class PineFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<PineFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i)
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("crown_start").forGetter(p -> p.crownStart))
            .apply(i, PineFoliagePlacer::new));

    private final float crownStart;

    public PineFoliagePlacer(IntProvider radius, IntProvider offset, float crownStart) {
        super(radius, offset);
        this.crownStart = crownStart;
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.PINE_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        BlockPos center = attachment.pos();
        if (attachment.radiusOffset() == PineTrunkPlacer.CROWN) {
            int crown = TreeShape.current().radius(radius, 2, 3);
            placeLayer(level, setter, random, config, center, -3, crown - 1, true);
            placeLayer(level, setter, random, config, center, -2, crown, true);
            placeLayer(level, setter, random, config, center, -1, crown, false);
            placeLayer(level, setter, random, config, center, 0, crown, true);
            placeLayer(level, setter, random, config, center, 1, crown - 1, true);
            return;
        }
        placeLayer(level, setter, random, config, center, -1, 1, true);
        placeLayer(level, setter, random, config, center, 0, 2, true);
        placeLayer(level, setter, random, config, center, 1, 1, true);
    }

    private void placeLayer(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, int y, int layerRadius, boolean ragged) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -layerRadius; dx <= layerRadius; dx++) {
            for (int dz = -layerRadius; dz <= layerRadius; dz++) {
                int distance = dx * dx + dz * dz;
                boolean inside = layerRadius <= 1 ? Math.abs(dx) + Math.abs(dz) <= layerRadius || distance == 2 && random.nextBoolean() : distance <= layerRadius * layerRadius + 1;
                if (!inside) {
                    continue;
                }
                if (ragged && layerRadius > 1 && distance >= layerRadius * layerRadius && random.nextInt(3) == 0) {
                    continue;
                }
                pos.setWithOffset(center, dx, y, dz);
                tryPlaceLeaf(level, setter, random, config, pos);
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        TreeShape shape = TreeShape.roll(random);
        return Math.max(3, Math.round(height * (1.0F - shape.crown(crownStart))));
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
