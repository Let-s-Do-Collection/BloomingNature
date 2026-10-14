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

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class BirchTrunkPlacer extends TrunkPlacer {
    public static final int CROWN = 1;
    public static final int BRANCH_BASE = 16;
    private static final int MIN_LOW_BRANCH = 4;
    public static final MapCodec<BirchTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i)
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("crown_start").forGetter(p -> p.crownStart))
            .and(Codec.intRange(1, 4).fieldOf("max_branch_length").forGetter(p -> p.maxBranchLength))
            .apply(i, BirchTrunkPlacer::new));

    private final float crownStart;
    private final int maxBranchLength;

    public BirchTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, float crownStart, int maxBranchLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.crownStart = crownStart;
        this.maxBranchLength = maxBranchLength;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return PlacerTypeRegistry.BIRCH_TRUNK_PLACER.get();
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
        int maxLength = shape.radius(maxBranchLength, 1, 3);
        int minY = Math.max(2, Math.round(freeTreeHeight * shape.crown(crownStart)));
        int maxY = freeTreeHeight - 3;
        Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int y = minY; y <= maxY; y++) {
            float progress = (y - minY) / (float) Math.max(1, maxY - minY);
            int length = Math.max(1, Math.round(maxLength * Mth.sin(Mth.PI * (0.15F + 0.85F * shape.curve(progress)))));
            int count = shape.chance(random, 0.33F) ? 2 : 1;
            for (int n = 0; n < count; n++) {
                direction = random.nextBoolean() ? direction.getClockWise() : direction.getOpposite();
                BlockPos tip = placeBranch(level, blockSetter, random, config, shape.column(pos, y, freeTreeHeight), direction, shape.sideLength(direction, length, 1, 3));
                attachments.add(new FoliagePlacer.FoliageAttachment(tip, BRANCH_BASE + tip.getY() - pos.getY(), false));
            }
            if (random.nextFloat() < 0.33F / shape.density()) {
                y++;
            }
        }
        int low = 1 + random.nextInt(3);
        for (int n = 0; n < low; n++) {
            int y = minY - 1 - random.nextInt(3);
            if (y < MIN_LOW_BRANCH) {
                continue;
            }
            direction = random.nextBoolean() ? direction.getClockWise() : direction.getOpposite();
            BlockPos tip = placeBranch(level, blockSetter, random, config, shape.column(pos, y, freeTreeHeight), direction, 1);
            attachments.add(new FoliagePlacer.FoliageAttachment(tip, BRANCH_BASE + tip.getY() - pos.getY(), false));
        }
        return attachments;
    }

    private BlockPos placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, TreeConfiguration config, BlockPos origin, Direction direction, int length) {
        BlockPos.MutableBlockPos cursor = origin.mutable();
        for (int step = 0; step < length; step++) {
            if (step > 0) {
                cursor.move(Direction.UP);
                placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, Direction.Axis.Y));
            }
            cursor.move(direction);
            placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
        }
        return cursor.immutable();
    }
}
