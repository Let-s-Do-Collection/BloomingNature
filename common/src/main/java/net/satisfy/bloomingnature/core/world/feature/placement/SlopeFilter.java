package net.satisfy.bloomingnature.core.world.feature.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import org.jetbrains.annotations.NotNull;

public class SlopeFilter extends PlacementFilter {
    public static final MapCodec<SlopeFilter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(0, 64).fieldOf("min_rise").forGetter(filter -> filter.minRise),
            Codec.intRange(0, 64).fieldOf("max_rise").forGetter(filter -> filter.maxRise)
    ).apply(instance, SlopeFilter::new));
    private static final int REACH = 3;

    private final int minRise;
    private final int maxRise;

    public SlopeFilter(int minRise, int maxRise) {
        this.minRise = minRise;
        this.maxRise = maxRise;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        int alongX = Math.abs(height(context, pos.getX() + REACH, pos.getZ()) - height(context, pos.getX() - REACH, pos.getZ()));
        int alongZ = Math.abs(height(context, pos.getX(), pos.getZ() + REACH) - height(context, pos.getX(), pos.getZ() - REACH));
        int rise = Math.round(Math.max(alongX, alongZ) * 4.0F / (REACH * 2));
        return rise >= minRise && rise <= maxRise;
    }

    private static int height(PlacementContext context, int x, int z) {
        return context.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
    }

    @Override
    public @NotNull PlacementModifierType<?> type() {
        return PlacerTypeRegistry.SLOPE_FILTER.get();
    }
}
