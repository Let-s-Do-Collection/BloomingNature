package net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer.FoliageAttachment;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class OakTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<OakTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance).and(instance.group(
                    IntProvider.codec(0, 8).fieldOf("branch_count").forGetter(placer -> placer.branchCount),
                    IntProvider.codec(1, 8).fieldOf("branch_length").forGetter(placer -> placer.branchLength)
            )).apply(instance, OakTrunkPlacer::new)
    );

    private static final float BRANCH_START = 0.45F;
    private static final float BEND_START = 0.5F;
    private static final float BEND_END = 0.8F;
    private static final float BEND_CHANCE = 1.0F / 3.0F;
    private static final int TOP_RADIUS_BONUS = 1;

    private final IntProvider branchCount;
    private final IntProvider branchLength;

    public OakTrunkPlacer(int baseHeight, int heightRandA, int heightRandB, IntProvider branchCount, IntProvider branchLength) {
        super(baseHeight, heightRandA, heightRandB);
        this.branchCount = branchCount;
        this.branchLength = branchLength;
    }

    @Override
    protected @NotNull TrunkPlacerType<?> type() {
        return PlacerTypeRegistry.OAK_TRUNK_PLACER.get();
    }

    @Override
    public @NotNull List<FoliageAttachment> placeTrunk(@NotNull LevelSimulatedReader level, @NotNull BiConsumer<BlockPos, BlockState> setter, @NotNull RandomSource random, int height, @NotNull BlockPos origin, @NotNull TreeConfiguration config) {
        setDirtAt(level, setter, random, origin.below(), config);

        BlockPos[] column = placeColumn(level, setter, random, height, origin, config);

        List<FoliageAttachment> attachments = new ArrayList<>();
        placeBranches(level, setter, random, height, column, config, attachments);
        attachments.add(new FoliageAttachment(column[height - 1], TOP_RADIUS_BONUS, false));
        return attachments;
    }

    private BlockPos[] placeColumn(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, int height, BlockPos origin, TreeConfiguration config) {
        BlockPos[] column = new BlockPos[height];
        int bendAt = random.nextFloat() < BEND_CHANCE ? Math.round(height * Mth.lerp(random.nextFloat(), BEND_START, BEND_END)) : -1;
        Direction bendDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);

        BlockPos cursor = origin;
        for (int i = 0; i < height; i++) {
            if (i == bendAt) {
                cursor = cursor.relative(bendDirection);
                placeLog(level, setter, random, cursor.above(i - 1), config);
            }
            BlockPos logPos = cursor.above(i);
            placeLog(level, setter, random, logPos, config);
            column[i] = logPos;
        }
        return column;
    }

    private void placeBranches(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, int height, BlockPos[] column, TreeConfiguration config, List<FoliageAttachment> attachments) {
        int count = branchCount.sample(random);
        int firstBranch = Math.round(height * BRANCH_START);
        int lastBranch = height - 3;
        if (count == 0 || lastBranch <= firstBranch) {
            return;
        }

        List<Direction> directions = Util.shuffledCopy(Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new), random);
        for (int i = 0; i < count; i++) {
            float progress = count == 1 ? random.nextFloat() : (i + random.nextFloat() * 0.6F) / count;
            int index = firstBranch + Math.min(lastBranch - firstBranch, Math.round(progress * (lastBranch - firstBranch)));
            placeBranch(level, setter, random, column[index], directions.get(i % directions.size()), config, attachments);
        }
    }

    private void placeBranch(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> setter, RandomSource random, BlockPos start, Direction direction, TreeConfiguration config, List<FoliageAttachment> attachments) {
        int length = branchLength.sample(random);
        BlockPos cursor = start;
        boolean placedAny = false;

        for (int step = 1; step <= length; step++) {
            BlockPos next = cursor.relative(direction);
            if (step % 2 == 0) {
                next = next.above();
            }
            boolean placed = placeLog(level, setter, random, next, config, state -> state.trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
            if (!placed) {
                break;
            }
            cursor = next;
            placedAny = true;
        }

        if (placedAny) {
            attachments.add(new FoliageAttachment(cursor, 0, false));
        }
    }
}
