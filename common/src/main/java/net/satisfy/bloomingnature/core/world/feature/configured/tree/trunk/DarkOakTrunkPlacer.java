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
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class DarkOakTrunkPlacer extends TrunkPlacer {
    public static final int CROWN = 0;
    public static final int BRANCH = 1;
    public static final MapCodec<DarkOakTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i)
            .and(Codec.intRange(1, 8).fieldOf("branch_count").forGetter(p -> p.branchCount))
            .and(Codec.intRange(2, 8).fieldOf("branch_length").forGetter(p -> p.branchLength))
            .apply(i, DarkOakTrunkPlacer::new));

    private final int branchCount;
    private final int branchLength;

    public DarkOakTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int branchCount, int branchLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.branchCount = branchCount;
        this.branchLength = branchLength;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return PlacerTypeRegistry.DARK_OAK_TRUNK_PLACER.get();
    }

    @Override
    public @NotNull List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        TreeShape shape = TreeShape.current();
        for (int dx = 0; dx < 2; dx++) {
            for (int dz = 0; dz < 2; dz++) {
                setDirtAt(level, blockSetter, random, pos.offset(dx, -1, dz), config);
                for (int y = 0; y < freeTreeHeight; y++) {
                    placeLog(level, blockSetter, random, pos.offset(dx, y, dz), config);
                }
            }
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int side = 0; side < 2; side++) {
                if (random.nextInt(3) != 0) {
                    continue;
                }
                BlockPos root = corner(pos, direction, side).relative(direction);
                placeLog(level, blockSetter, random, root, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
            }
        }
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(pos.above(freeTreeHeight), CROWN, true));
        int count = Math.max(2, branchCount + (shape.density() > 1.15F ? 1 : shape.density() < 0.85F ? -1 : 0));
        float start = random.nextFloat() * Mth.TWO_PI;
        for (int n = 0; n < count; n++) {
            float angle = start + n * Mth.TWO_PI / count + (random.nextFloat() - 0.5F) * 0.6F;
            Direction facing = Direction.fromYRot(angle * Mth.RAD_TO_DEG - 90.0F);
            int reach = shape.sideLength(facing, branchLength - random.nextInt(2), 2, branchLength + 1);
            int y = freeTreeHeight - 2 - random.nextInt(5);
            BlockPos origin = pos.offset(Mth.cos(angle) > 0 ? 1 : 0, y, Mth.sin(angle) > 0 ? 1 : 0);
            BlockPos tip = placeBranch(level, blockSetter, random, config, origin, angle, reach, 1 + random.nextInt(3));
            attachments.add(new FoliagePlacer.FoliageAttachment(tip, BRANCH, false));
        }
        return attachments;
    }

    private static BlockPos corner(BlockPos pos, Direction direction, int side) {
        int x = direction.getAxis() == Direction.Axis.X ? (direction.getStepX() > 0 ? 1 : 0) : side;
        int z = direction.getAxis() == Direction.Axis.Z ? (direction.getStepZ() > 0 ? 1 : 0) : side;
        return pos.offset(x, 0, z);
    }

    private BlockPos placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, TreeConfiguration config, BlockPos origin, float angle, int reach, int rise) {
        float dirX = Mth.cos(angle);
        float dirZ = Mth.sin(angle);
        BlockPos.MutableBlockPos cursor = origin.mutable();
        int lastX = 0;
        int lastY = 0;
        int lastZ = 0;
        for (int step = 1; step <= reach; step++) {
            float t = step / (float) reach;
            int x = Math.round(dirX * step);
            int y = Math.round(rise * t);
            int z = Math.round(dirZ * step);
            while (lastX != x || lastY != y || lastZ != z) {
                Direction.Axis axis;
                if (lastX != x) {
                    lastX += Integer.signum(x - lastX);
                    axis = Direction.Axis.X;
                } else if (lastZ != z) {
                    lastZ += Integer.signum(z - lastZ);
                    axis = Direction.Axis.Z;
                } else {
                    lastY += Integer.signum(y - lastY);
                    axis = Direction.Axis.Y;
                }
                cursor.setWithOffset(origin, lastX, lastY, lastZ);
                Direction.Axis logAxis = axis;
                placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, logAxis));
            }
        }
        return cursor.immutable();
    }
}
