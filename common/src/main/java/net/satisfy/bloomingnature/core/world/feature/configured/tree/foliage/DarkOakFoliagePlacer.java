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
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.DarkOakTrunkPlacer;
import org.jetbrains.annotations.NotNull;

public class DarkOakFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<DarkOakFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i).apply(i, DarkOakFoliagePlacer::new));
    private static final int MAX_DISTANCE = 6;

    public DarkOakFoliagePlacer(IntProvider radius, IntProvider offset) {
        super(radius, offset);
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.DARK_OAK_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        BlockPos center = attachment.pos();
        boolean crown = attachment.radiusOffset() == DarkOakTrunkPlacer.CROWN;
        int plate = TreeShape.current().radius(radius, 2, 4);
        if (crown) {
            plate = Math.min(4, plate + 1);
            placePlate(level, setter, random, config, center, -2, plate - 1, true);
            placePlate(level, setter, random, config, center, -1, plate, true);
            placePlate(level, setter, random, config, center, 0, plate, false);
            placePlate(level, setter, random, config, center, 1, plate, false);
            placePlate(level, setter, random, config, center, 2, plate - 1, true);
            placePlate(level, setter, random, config, center, 3, plate - 2, true);
            return;
        }
        placePlate(level, setter, random, config, center, -1, plate - 1, true);
        placePlate(level, setter, random, config, center, 0, plate, false);
        placePlate(level, setter, random, config, center, 1, plate, false);
        placePlate(level, setter, random, config, center, 2, plate - 1, true);
        placePlate(level, setter, random, config, center, 3, plate - 2, true);
    }

    private void placePlate(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos center, int y, int plateRadius, boolean ragged) {
        if (plateRadius < 1) {
            return;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dx = -plateRadius; dx <= plateRadius; dx++) {
            for (int dz = -plateRadius; dz <= plateRadius; dz++) {
                int distance = dx * dx + dz * dz;
                if (distance > plateRadius * plateRadius + 1) {
                    continue;
                }
                if (Math.abs(dx) + Math.abs(dz) + Math.abs(y) > MAX_DISTANCE) {
                    continue;
                }
                boolean edge = distance >= plateRadius * plateRadius;
                if (edge && random.nextInt(ragged ? 2 : 4) == 0) {
                    continue;
                }
                pos.setWithOffset(center, dx, y, dz);
                if (tryPlaceLeaf(level, setter, random, config, pos) && y < 0 && edge && random.nextInt(8) == 0) {
                    pos.setWithOffset(center, dx, y - 1, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                }
            }
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        TreeShape.roll(random);
        return 4;
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
