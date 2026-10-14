package net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class LarchTrunkPlacer extends TrunkPlacer {
    public static final int SMALL_BRANCH = 0;
    public static final int LARGE_BRANCH = 1;
    public static final int CROWN = 2;
    public static final int HUGE_BRANCH = 3;
    public static final int SPIRE = 4;
    public static final MapCodec<LarchTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i)
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("branch_start").forGetter(p -> p.branchStart))
            .apply(i, LarchTrunkPlacer::new));

    private final float branchStart;

    public LarchTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, float branchStart) {
        super(baseHeight, heightRandA, heightRandB);
        this.branchStart = branchStart;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return PlacerTypeRegistry.LARCH_TRUNK_PLACER.get();
    }

    @Override
    public @NotNull List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        setDirtAt(level, blockSetter, random, pos.below(), config);
        TreeShape shape = TreeShape.current();
        int leanY = shape.leanY(freeTreeHeight);
        for (int y = 0; y < freeTreeHeight; y++) {
            placeLog(level, blockSetter, random, shape.column(pos, y, freeTreeHeight), config);
            if (y == leanY) {
                placeLog(level, blockSetter, random, pos.above(y), config);
            }
        }
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(shape.column(pos, freeTreeHeight, freeTreeHeight), CROWN, false));
        if (shape.secondTop() != null && freeTreeHeight > 6) {
            BlockPos fork = shape.column(pos, freeTreeHeight - 3, freeTreeHeight).relative(shape.secondTop());
            placeLog(level, blockSetter, random, fork, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, shape.secondTop().getAxis()));
            placeLog(level, blockSetter, random, fork.above(), config);
            attachments.add(new FoliagePlacer.FoliageAttachment(fork.above(2), SPIRE, false));
        }
        int maxLength = shape.radiusDelta() < 0 ? 2 : 3;
        int minY = Math.max(2, Math.round(freeTreeHeight * shape.crown(branchStart)));
        int maxY = freeTreeHeight - 3;
        if (maxY < minY) {
            return attachments;
        }
        Direction previous = null;
        for (int y = minY; y <= maxY; y++) {
            int count = shape.chance(random, 0.33F) ? 3 : 2;
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            if (direction == previous) {
                direction = direction.getClockWise();
            }
            for (int n = 0; n < count; n++) {
                float height = (y - minY) / (float) Math.max(1, maxY - minY);
                int rawLength = Math.max(1, Math.min(maxLength, Math.round(maxLength - shape.curve(height) * (maxLength - 0.8F) + (random.nextFloat() - 0.5F) * 0.8F)));
                int length = shape.sideLength(direction, rawLength, 1, 3);
                BlockPos.MutableBlockPos cursor = shape.column(pos, y, freeTreeHeight).mutable();
                Direction branch = direction;
                for (int step = 0; step < length; step++) {
                    cursor.move(branch);
                    placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, branch.getAxis()));
                }
                attachments.add(new FoliagePlacer.FoliageAttachment(cursor.immutable(), length >= 3 ? HUGE_BRANCH : length == 2 ? LARGE_BRANCH : SMALL_BRANCH, false));
                if (n == 0) {
                    previous = direction;
                }
                direction = count == 2 ? direction.getOpposite() : direction.getClockWise();
            }
            if (random.nextFloat() < 0.33F / shape.density()) {
                y++;
            }
        }
        return attachments;
    }

}
