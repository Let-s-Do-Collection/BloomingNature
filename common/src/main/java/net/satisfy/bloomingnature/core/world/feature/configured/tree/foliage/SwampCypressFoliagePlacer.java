package net.satisfy.bloomingnature.core.world.feature.configured.tree.foliage;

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
import net.satisfy.bloomingnature.core.registry.PlacerTypeRegistry;
import org.jetbrains.annotations.NotNull;

public class SwampCypressFoliagePlacer extends FoliagePlacer {
    public static final MapCodec<SwampCypressFoliagePlacer> CODEC = RecordCodecBuilder.mapCodec(i -> foliagePlacerParts(i)
            .and(IntProvider.codec(4, 24).fieldOf("crown_height").forGetter(p -> p.crownHeight))
            .and(IntProvider.codec(2, 5).fieldOf("tier_spacing").forGetter(p -> p.tierSpacing))
            .apply(i, SwampCypressFoliagePlacer::new));
    private static final int MAX_REACH = 5;
    private static final int MAX_STEPS = 6;

    private final IntProvider crownHeight;
    private final IntProvider tierSpacing;

    public SwampCypressFoliagePlacer(IntProvider radius, IntProvider offset, IntProvider crownHeight, IntProvider tierSpacing) {
        super(radius, offset);
        this.crownHeight = crownHeight;
        this.tierSpacing = tierSpacing;
    }

    @Override
    protected @NotNull FoliagePlacerType<?> type() {
        return PlacerTypeRegistry.SWAMP_CYPRESS_FOLIAGE_PLACER.get();
    }

    @Override
    protected void createFoliage(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, int maxFreeTreeHeight, FoliageAttachment attachment, int foliageHeight, int radius, int offset) {
        BlockPos top = attachment.pos().above(offset);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int topRadius = Math.max(2, radius - 1);
        placeTier(level, setter, random, config, top, 0, topRadius, pos);
        placeTier(level, setter, random, config, top, -1, radius, pos);
        int y = -1 - tierSpacing.sample(random);
        while (y > -foliageHeight) {
            float progress = -y / (float) foliageHeight;
            float shape = progress < 0.45F ? 1.0F : 1.0F - (progress - 0.45F) / 0.55F * 0.7F;
            int tierRadius = Math.max(1, Math.round(radius * shape + random.nextInt(2)));
            placeTier(level, setter, random, config, top, y, tierRadius, pos);
            if (tierRadius >= 3 && random.nextInt(3) == 0) {
                placeTier(level, setter, random, config, top, y + 1, tierRadius - 2, pos);
            }
            y -= tierSpacing.sample(random);
        }
    }

    private void placeTier(LevelSimulatedReader level, FoliageSetter setter, RandomSource random, TreeConfiguration config, BlockPos top, int y, int tierRadius, BlockPos.MutableBlockPos pos) {
        int lobes = 3 + random.nextInt(3);
        float[] lobeAngles = new float[lobes];
        for (int i = 0; i < lobes; i++) {
            lobeAngles[i] = random.nextFloat() * Mth.TWO_PI;
        }
        int reach = Math.min(MAX_REACH, tierRadius + 2);
        int maxSteps = y >= 0 ? MAX_STEPS - 1 - y : MAX_STEPS;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                int steps = Math.abs(dx) + Math.abs(dz);
                if (steps > maxSteps) {
                    continue;
                }
                float distance = Mth.sqrt(dx * dx + dz * dz);
                float limit = tierRadius * 0.7F + lobeBonus(lobeAngles, (float) Mth.atan2(dz, dx)) * (tierRadius * 0.3F + 1.5F);
                if (distance > Math.min(limit, MAX_REACH) || distance > limit - 0.8F && random.nextInt(3) == 0) {
                    continue;
                }
                pos.setWithOffset(top, dx, y, dz);
                if (!tryPlaceLeaf(level, setter, random, config, pos)) {
                    continue;
                }
                if (steps < maxSteps && distance > limit - 1.2F && random.nextInt(4) == 0) {
                    pos.setWithOffset(top, dx, y - 1, dz);
                    tryPlaceLeaf(level, setter, random, config, pos);
                }
            }
        }
    }

    private static float lobeBonus(float[] lobeAngles, float angle) {
        float best = 0.0F;
        for (float lobe : lobeAngles) {
            float diff = Math.abs(Mth.wrapDegrees((angle - lobe) * Mth.RAD_TO_DEG));
            best = Math.max(best, 1.0F - Math.min(1.0F, diff / 50.0F));
        }
        return best;
    }

    @Override
    public int foliageHeight(RandomSource random, int height, TreeConfiguration config) {
        return Math.min(height - 3, crownHeight.sample(random));
    }

    @Override
    protected boolean shouldSkipLocation(RandomSource random, int dx, int y, int dz, int radius, boolean doubleTrunk) {
        return false;
    }
}
