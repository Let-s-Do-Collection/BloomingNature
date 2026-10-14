package net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.function.BiConsumer;

public class WillowTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<WillowTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i)
            .and(Codec.intRange(1, 16).fieldOf("crown_start").forGetter(p -> p.crownStart))
            .and(Codec.intRange(2, 10).fieldOf("crown_radius").forGetter(p -> p.crownRadius))
            .apply(i, WillowTrunkPlacer::new));

    private final int crownStart;
    private final int crownRadius;

    public WillowTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int crownStart, int crownRadius) {
        super(baseHeight, heightRandA, heightRandB);
        this.crownStart = crownStart;
        this.crownRadius = crownRadius;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return PlacerTypeRegistry.WILLOW_TRUNK_PLACER.get();
    }

    @Override
    public @NotNull List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
        for (int y = 0; y < freeTreeHeight; y++) {
            placeLog(level, blockSetter, random, pos.above(y), config);
        }
        TreeShape shape = TreeShape.current();
        int crownStart = this.crownStart + Math.round(shape.crownShift() * 10.0F);
        int crownRadius = shape.radius(this.crownRadius, 3, 8);
        int crownHeight = freeTreeHeight - crownStart;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = crownStart; y < freeTreeHeight - 1; y += 2) {
            float radius = crownRadius(crownRadius, crownStart, crownHeight, y);
            int length = Math.max(1, Math.round(radius - 1.5F));
            int count = y == crownStart ? 6 : 3 + random.nextInt(2);
            float start = random.nextFloat() * Mth.TWO_PI;
            for (int i = 0; i < count; i++) {
                float angle = start + i * Mth.TWO_PI / count + (random.nextFloat() - 0.5F) * 0.5F;
                placeBranch(level, blockSetter, random, config, pos.above(y), angle, length, cursor, y, crownHeight, crownRadius, crownStart);
            }
        }
        return List.of(new FoliagePlacer.FoliageAttachment(pos.above(freeTreeHeight), 0, false));
    }

    private void placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, TreeConfiguration config, BlockPos origin, float angle, int length, BlockPos.MutableBlockPos cursor, int baseY, int crownHeight, int crownRadius, int crownStart) {
        float dirX = Mth.cos(angle);
        float dirZ = Mth.sin(angle);
        Direction.Axis axis = Math.abs(dirX) > Math.abs(dirZ) ? Direction.Axis.X : Direction.Axis.Z;
        int lastX = 0;
        int lastZ = 0;
        for (int step = 1; step <= length; step++) {
            int x = Math.round(dirX * step);
            int z = Math.round(dirZ * step);
            int y = step == length && length > 2 ? 1 : 0;
            if (!inside(x, baseY + y, z, crownHeight, crownRadius, crownStart) || !inside(x, baseY, z, crownHeight, crownRadius, crownStart) || !inside(x, baseY, lastZ, crownHeight, crownRadius, crownStart)) {
                return;
            }
            if (x != lastX && z != lastZ) {
                cursor.setWithOffset(origin, x, 0, lastZ);
                placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis));
            }
            if (y > 0) {
                cursor.setWithOffset(origin, x, 0, z);
                placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, axis));
            }
            cursor.setWithOffset(origin, x, y, z);
            placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, y > 0 ? Direction.Axis.Y : axis));
            lastX = x;
            lastZ = z;
        }
    }

    private static boolean inside(int x, int y, int z, int crownHeight, int crownRadius, int crownStart) {
        return Mth.sqrt(x * x + z * z) <= crownRadius(crownRadius, crownStart, crownHeight, y) - 1.2F;
    }

    public static float crownRadius(int maxRadius, int crownStart, int crownHeight, int y) {
        float t = (y - crownStart) / (float) (crownHeight + 1);
        return maxRadius * Mth.sqrt(Math.max(0.0F, 1.0F - t * t));
    }
}
