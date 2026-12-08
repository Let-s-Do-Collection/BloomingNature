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

public class CypressFoliagePlacer extends FoliagePlacer {

    public static final MapCodec<CypressFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i).and(IntProvider.codec(0, 24).fieldOf("trunk_height").forGetter(p -> p.trunkDrop)).apply(i, CypressFoliagePlacer::new));

    private final IntProvider trunkDrop;

    public CypressFoliagePlacer(IntProvider layerRadius, IntProvider layerOffset, IntProvider trunkHeight) {
        super(layerRadius, layerOffset);
        this.trunkDrop = trunkHeight;
    }

    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.CYPRESS_FOLIAGE_PLACER.get();
    }

    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int trunkHeight, FoliageAttachment attachment, int foliageHeight, int radius, int topOffset) {
        BlockPos top = attachment.pos();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int spire = 1 + random.nextInt(3);
        int columnTop = topOffset - spire;
        for (int y = topOffset; y > columnTop; y--) {
            place(level, setter, random, config, top, pos, 0, y, 0);
        }
        int bottom = -foliageHeight;
        int span = Math.max(1, columnTop - bottom);
        int belly = Math.max(1, radius);
        for (int y = columnTop; y >= bottom; y--) {
            float progress = (columnTop - y) / (float) span;
            place(level, setter, random, config, top, pos, 0, y, 0);
            placeCross(level, setter, random, config, top, pos, y, 1);
            if (progress < 0.15F) {
                continue;
            }
            if (progress > 0.62F && progress < 0.93F && belly >= 2) {
                for (int dx = -1; dx <= 1; dx += 2) {
                    for (int dz = -1; dz <= 1; dz += 2) {
                        place(level, setter, random, config, top, pos, dx, y, dz);
                    }
                }
                placeCross(level, setter, random, config, top, pos, y, 2);
                for (int side = -1; side <= 1; side += 2) {
                    for (int across = -1; across <= 1; across += 2) {
                        if (random.nextInt(3) == 0) {
                            place(level, setter, random, config, top, pos, 2 * side, y, across);
                        }
                        if (random.nextInt(3) == 0) {
                            place(level, setter, random, config, top, pos, across, y, 2 * side);
                        }
                    }
                }
                continue;
            }
            for (int dx = -1; dx <= 1; dx += 2) {
                for (int dz = -1; dz <= 1; dz += 2) {
                    if (random.nextBoolean()) {
                        place(level, setter, random, config, top, pos, dx, y, dz);
                    }
                }
            }
            if (random.nextInt(5) == 0) {
                place(level, setter, random, config, top, pos, random.nextBoolean() ? 1 : -1, y + 1, random.nextBoolean() ? 1 : -1);
            }
        }
    }

    private void placeCross(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, BlockPos.MutableBlockPos pos, int y, int distance) {
        place(level, setter, random, config, top, pos, distance, y, 0);
        place(level, setter, random, config, top, pos, -distance, y, 0);
        place(level, setter, random, config, top, pos, 0, y, distance);
        place(level, setter, random, config, top, pos, 0, y, -distance);
    }

    private void place(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, BlockPos.MutableBlockPos pos, int dx, int dy, int dz) {
        pos.setWithOffset(top, dx, dy, dz);
        tryPlaceLeaf(level, setter, random, config, pos);
    }

    public int foliageHeight(RandomSource random, int trunkHeight, TreeConfiguration config) {
        return Math.max(6, Math.round(trunkHeight * 0.72F));
    }

    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
