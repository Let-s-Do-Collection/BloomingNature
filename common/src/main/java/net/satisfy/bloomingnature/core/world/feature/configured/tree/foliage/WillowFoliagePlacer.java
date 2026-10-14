package net.satisfy.bloomingnature.core.world.feature.configured.tree.foliage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.TreeShape;
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.WillowTrunkPlacer;
import org.jetbrains.annotations.NotNull;

public class WillowFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<WillowFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i)
            .and(Codec.intRange(1, 16).fieldOf("crown_start").forGetter(p -> p.crownStart))
            .and(IntProvider.codec(1, 6).fieldOf("strand_length").forGetter(p -> p.strandLength))
            .apply(i, WillowFoliagePlacer::new));
    private static final int MAX_DISTANCE = 6;
    private static final float SHELL = 1.8F;

    private final int crownStart;
    private final IntProvider strandLength;

    public WillowFoliagePlacer(IntProvider radius, IntProvider offset, int crownStart, IntProvider strandLength) {
        super(radius, offset);
        this.crownStart = crownStart;
        this.strandLength = strandLength;
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.WILLOW_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        BlockPos top = attachment.pos();
        radius = TreeShape.current().radius(radius, 3, 8);
        int crownHeight = foliageHeight;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int dy = 0; dy >= -crownHeight; dy--) {
            float ringRadius = dy == 0 ? Math.max(1.5F, radius * 0.45F) : WillowTrunkPlacer.crownRadius(radius, 0, crownHeight, crownHeight + dy);
            float inner = dy >= -1 ? -1.0F : ringRadius - SHELL;
            int reach = Mth.ceil(ringRadius);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    float distance = Mth.sqrt(dx * dx + dz * dz);
                    if (distance > ringRadius || distance < inner || distance > ringRadius - 0.6F && random.nextInt(4) == 0) {
                        continue;
                    }
                    pos.setWithOffset(top, dx, dy, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                }
            }
        }
        float rim = radius;
        int reach = Mth.ceil(rim);
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                float distance = Mth.sqrt(dx * dx + dz * dz);
                if (distance < rim - 1.0F || distance > rim || random.nextInt(4) == 0) {
                    continue;
                }
                hangStrand(level, setter, random, config, top.below(crownHeight), dx, dz, distance, pos);
            }
        }
    }

    private void hangStrand(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos base, int dx, int dz, float distance, BlockPos.MutableBlockPos pos) {
        int outX = Math.round(dx / distance);
        int outZ = Math.round(dz / distance);
        int x = dx;
        int z = dz;
        int y = 0;
        int leafDistance = 2;
        int length = strandLength.sample(random);
        for (int step = 1; step <= length && leafDistance < MAX_DISTANCE; step++) {
            if (step % 3 == 0) {
                x += outX;
                z += outZ;
                pos.setWithOffset(base, x, y, z);
                if (!tryPlaceLeaf(level, setter, random, config, pos)) {
                    return;
                }
                if (++leafDistance >= MAX_DISTANCE) {
                    return;
                }
            }
            y--;
            pos.setWithOffset(base, x, y, z);
            if (!tryPlaceLeaf(level, setter, random, config, pos)) {
                return;
            }
            leafDistance++;
        }
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        TreeShape shape = TreeShape.roll(random);
        return Math.max(2, height - crownStart - Math.round(shape.crownShift() * 10.0F));
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
