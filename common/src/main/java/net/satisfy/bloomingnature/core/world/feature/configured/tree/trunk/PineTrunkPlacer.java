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
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class PineTrunkPlacer extends TrunkPlacer {
    public static final int BRANCH = 0;
    public static final int CROWN = 1;
    public static final MapCodec<PineTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i)
            .and(Codec.floatRange(0.0F, 1.0F).fieldOf("crown_start").forGetter(p -> p.crownStart))
            .and(Codec.intRange(1, 4).fieldOf("max_branch_length").forGetter(p -> p.maxBranchLength))
            .apply(i, PineTrunkPlacer::new));

    private final float crownStart;
    private final int maxBranchLength;

    public PineTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, float crownStart, int maxBranchLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.crownStart = crownStart;
        this.maxBranchLength = maxBranchLength;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return PlacerTypeRegistry.PINE_TRUNK_PLACER.get();
    }

    @Override
    public @NotNull List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        TreeShape shape = TreeShape.current();
        setDirtAt(level, blockSetter, random, pos.below(), config);
        int leanY = shape.leanY(freeTreeHeight);
        for (int y = 0; y < freeTreeHeight; y++) {
            placeLog(level, blockSetter, random, shape.column(pos, y, freeTreeHeight), config);
            if (y == leanY) {
                placeLog(level, blockSetter, random, pos.above(y), config);
            }
        }
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(shape.column(pos, freeTreeHeight, freeTreeHeight), CROWN, false));
        int minY = Math.round(freeTreeHeight * shape.crown(crownStart));
        int maxY = freeTreeHeight - 3;
        Direction previous = null;
        for (int y = minY; y <= maxY; y++) {
            if (!shape.chance(random, 0.55F)) {
                continue;
            }
            int count = random.nextInt(5) == 0 ? 2 : 1;
            Direction direction = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            for (int n = 0; n < count; n++) {
                if (direction == previous) {
                    direction = direction.getClockWise();
                }
                int length = shape.sideLength(direction, 2 + random.nextInt(Math.max(1, maxBranchLength - 1)), 1, maxBranchLength + 1);
                BlockPos.MutableBlockPos cursor = shape.column(pos, y, freeTreeHeight).mutable();
                Direction branch = direction;
                for (int step = 0; step < length; step++) {
                    cursor.move(branch);
                    placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, branch.getAxis()));
                }
                if (length >= 2 && random.nextBoolean()) {
                    cursor.move(Direction.UP);
                    placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, branch.getAxis()));
                }
                attachments.add(new FoliagePlacer.FoliageAttachment(cursor.immutable(), BRANCH, false));
                previous = direction;
                direction = direction.getOpposite();
            }
            y++;
        }
        return attachments;
    }
}
