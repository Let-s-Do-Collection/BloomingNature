package net.satisfy.bloomingnature.core.world.biome;

import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
import com.terraformersmc.biolith.api.surface.SurfaceGeneration;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.platform.PlatformHelper;

public final class BiomeSurfaces {
    private BiomeSurfaces() {
    }

    public static void add(String name, ResourceKey<Biome> biome, BiolithSurfaceBuilder builder) {
        if (PlatformHelper.hasCustomSurface(biome.location().toString())) {
            SurfaceGeneration.addSurfaceBuilder(BloomingNature.identifier(name), builder.setBiomeKey(biome));
        }
    }
}
