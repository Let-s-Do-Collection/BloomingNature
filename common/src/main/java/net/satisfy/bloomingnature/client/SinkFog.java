package net.satisfy.bloomingnature.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.core.registry.ObjectRegistry;
import net.satisfy.foundation.client.fog.BiomeFog;

public final class SinkFog {
    private static final BiomeFog.Fog FOG = new BiomeFog.Fog(0.0F, 1.5F);

    private SinkFog() {
    }

    public static void init() {
        BiomeFog.register(BloomingNature.identifier("sink_blocks"), SinkFog::fog);
    }

    private static BiomeFog.Fog fog(ClientLevel level, BlockPos cameraPos, float renderDistance) {
        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        BlockState state = level.getBlockState(BlockPos.containing(camera.getPosition()));
        return state.is(ObjectRegistry.QUICKSAND.get()) || state.is(ObjectRegistry.MARSH_BLOCK.get()) ? FOG : null;
    }
}
