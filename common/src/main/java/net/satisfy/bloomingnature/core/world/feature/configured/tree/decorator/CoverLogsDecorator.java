package net.satisfy.bloomingnature.core.world.feature.configured.tree.decorator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import org.jetbrains.annotations.NotNull;

public final class CoverLogsDecorator extends TreeDecorator {
    public static final MapCodec<CoverLogsDecorator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BlockStateProvider.CODEC.fieldOf("block_provider").forGetter(d -> d.provider),
            Codec.floatRange(0.0F, 1.0F).fieldOf("from_height").forGetter(d -> d.fromHeight),
            Codec.BOOL.fieldOf("branches_only").orElse(false).forGetter(d -> d.branchesOnly)
    ).apply(i, CoverLogsDecorator::new));

    private final BlockStateProvider provider;
    private final float fromHeight;
    private final boolean branchesOnly;

    public CoverLogsDecorator(BlockStateProvider provider, float fromHeight, boolean branchesOnly) {
        this.provider = provider;
        this.fromHeight = fromHeight;
        this.branchesOnly = branchesOnly;
    }

    @Override
    protected @NotNull TreeDecoratorType<?> type() {
        return PlacerTypeRegistry.COVER_LOGS_DECORATOR.get();
    }

    @Override
    public void place(Context context) {
        if (context.logs().isEmpty()) {
            return;
        }
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (BlockPos log : context.logs()) {
            minY = Math.min(minY, log.getY());
            maxY = Math.max(maxY, log.getY());
        }
        int startY = minY + Math.round((maxY - minY) * fromHeight);
        for (BlockPos log : context.logs()) {
            boolean vertical = context.level().isStateAtPosition(log, state -> !state.hasProperty(BlockStateProperties.AXIS) || state.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y);
            if (branchesOnly && vertical) {
                continue;
            }
            if (log.getY() < startY && context.level().isStateAtPosition(log, state -> !state.hasProperty(BlockStateProperties.AXIS) || state.getValue(BlockStateProperties.AXIS) == Direction.Axis.Y)) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                if (direction == Direction.DOWN && log.getY() <= startY) {
                    continue;
                }
                BlockPos target = log.relative(direction);
                if (!context.isAir(target)) {
                    continue;
                }
                BlockState state = provider.getState(context.random(), target);
                if (state.hasProperty(BlockStateProperties.DISTANCE)) {
                    state = state.setValue(BlockStateProperties.DISTANCE, 1);
                }
                context.setBlock(target, state);
            }
        }
    }
}
