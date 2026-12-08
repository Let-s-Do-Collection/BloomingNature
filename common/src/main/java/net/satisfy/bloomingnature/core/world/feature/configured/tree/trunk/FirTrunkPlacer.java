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

public class FirTrunkPlacer extends TrunkPlacer {
    public static final int TIER_HEIGHT = 3;
    public static final int BRANCH_TIP = 1;
    public static final int SPIRE = 2;
    public static final MapCodec<FirTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(i -> trunkPlacerParts(i)
            .and(Codec.intRange(0, 8).fieldOf("bare_height").forGetter(p -> p.bareHeight))
            .and(Codec.intRange(2, 6).fieldOf("max_radius").forGetter(p -> p.maxRadius))
            .and(Codec.BOOL.fieldOf("thick").orElse(false).forGetter(p -> p.thick))
            .apply(i, FirTrunkPlacer::new));

    private final int bareHeight;
    private final int maxRadius;
    private final boolean thick;

    public FirTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, int bareHeight, int maxRadius, boolean thick) {
        super(baseHeight, heightRandA, heightRandB);
        this.bareHeight = bareHeight;
        this.maxRadius = maxRadius;
        this.thick = thick;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return PlacerTypeRegistry.FIR_TRUNK_PLACER.get();
    }

    @Override
    public @NotNull List<FoliagePlacer.FoliageAttachment> placeTrunk(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, RandomSource random, int freeTreeHeight, BlockPos pos, TreeConfiguration config) {
        int width = thick ? 2 : 1;
        for (int dx = 0; dx < width; dx++) {
            for (int dz = 0; dz < width; dz++) {
                setDirtAt(level, blockSetter, random, pos.offset(dx, -1, dz), config);
                for (int y = 0; y < freeTreeHeight; y++) {
                    placeLog(level, blockSetter, random, pos.offset(dx, y, dz), config);
                }
            }
        }
        List<FoliagePlacer.FoliageAttachment> attachments = new ArrayList<>();
        attachments.add(new FoliagePlacer.FoliageAttachment(pos.above(freeTreeHeight), 0, thick));
        TreeShape shape = TreeShape.current();
        if (!thick && shape.secondTop() != null && freeTreeHeight > 8 && maxRadius > 2) {
            BlockPos fork = pos.above(freeTreeHeight - 3).relative(shape.secondTop());
            placeLog(level, blockSetter, random, fork, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, shape.secondTop().getAxis()));
            placeLog(level, blockSetter, random, fork.above(), config);
            attachments.add(new FoliagePlacer.FoliageAttachment(fork.above(2), SPIRE, false));
        }
        int bare = bare(shape, bareHeight);
        int radius = shape.radius(maxRadius, 2, 6);
        int tiers = tierCount(freeTreeHeight, bare);
        for (int tier = 0; tier < tiers; tier++) {
            int widest = widestRadius(shape, tier, tiers, radius);
            int length = widest - 2;
            if (length <= 0 || maxRadius <= 2) {
                continue;
            }
            int y = freeTreeHeight + widestLayer(tier);
            if (y < bare) {
                continue;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                BlockPos.MutableBlockPos cursor = origin(pos.above(y), direction, random).mutable();
                int branchLength = shape.sideLength(direction, Math.max(1, length - (random.nextInt(3) == 0 ? 1 : 0)), 1, length);
                for (int step = 0; step < branchLength; step++) {
                    cursor.move(direction);
                    placeLog(level, blockSetter, random, cursor, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
                }
                attachments.add(new FoliagePlacer.FoliageAttachment(cursor.immutable(), BRANCH_TIP, false));
            }
        }
        return attachments;
    }

    private BlockPos origin(BlockPos base, Direction direction, RandomSource random) {
        if (!thick) {
            return base;
        }
        int side = random.nextInt(2);
        int x = direction.getAxis() == Direction.Axis.X ? (direction.getStepX() > 0 ? 1 : 0) : side;
        int z = direction.getAxis() == Direction.Axis.Z ? (direction.getStepZ() > 0 ? 1 : 0) : side;
        return base.offset(x, 0, z);
    }

    public static int tierCount(int trunkHeight, int bareHeight) {
        return Math.max(1, (trunkHeight - bareHeight) / TIER_HEIGHT);
    }

    public static int widestRadius(TreeShape shape, int tier, int tiers, int maxRadius) {
        if (tiers <= 1) {
            return 2;
        }
        return 2 + Math.round((maxRadius - 2) * shape.curve(tier / (float) (tiers - 1)));
    }

    public static int bare(TreeShape shape, int bareHeight) {
        return Math.max(1, bareHeight + Math.round(shape.crownShift() * 10.0F));
    }

    public static int widestLayer(int tier) {
        return -1 - tier * TIER_HEIGHT - (TIER_HEIGHT - 1);
    }
}
