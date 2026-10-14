package net.satisfy.bloomingnature.core.world.biome;

import com.terraformersmc.biolith.api.biome.BiomePlacement;
import com.terraformersmc.biolith.api.biome.sub.Criterion;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.platform.PlatformHelper;

public final class ConfiguredBiomePlacement {
    private ConfiguredBiomePlacement() {
    }

    public static void replaceOverworld(ResourceKey<Biome> target, ResourceKey<Biome> biome, double proportion) {
        if (isEnabled(biome)) {
            BiomePlacement.replaceOverworld(target, biome, proportion);
        }
    }

    public static void addSubOverworld(ResourceKey<Biome> target, ResourceKey<Biome> biome, Criterion criterion) {
        if (isEnabled(target) && isEnabled(biome)) {
            BiomePlacement.addSubOverworld(target, biome, criterion);
        }
    }

    private static boolean isEnabled(ResourceKey<Biome> biome) {
        return !BloomingNature.MOD_ID.equals(biome.location().getNamespace()) || PlatformHelper.isBiomeEnabled(biome.location().getPath());
    }
}
