package net.satisfy.bloomingnature.core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

public final class WorldgenBlocks {
    private WorldgenBlocks() {
    }

    public static void set(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockState old = level.getBlockState(pos);
        level.setBlock(pos, state, 2);
        if (old.is(state.getBlock()) || !old.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return;
        }
        BlockPos other = old.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        BlockState otherState = level.getBlockState(other);
        if (otherState.is(old.getBlock())) {
            level.setBlock(other, otherState.getFluidState().createLegacyBlock(), 2);
        }
    }
}
