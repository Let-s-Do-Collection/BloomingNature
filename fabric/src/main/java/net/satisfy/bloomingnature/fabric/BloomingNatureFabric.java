package net.satisfy.bloomingnature.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.satisfy.bloomingnature.fabric.config.BloomingNatureFabricConfig;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.fabric.core.world.BloomingNatureFabricWorldgen;

import java.util.Optional;

public class BloomingNatureFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AutoConfig.register(BloomingNatureFabricConfig.class, GsonConfigSerializer::new);
        BloomingNature.init();
        BloomingNature.commonInit();
        BloomingNatureFabricWorldgen.init();

        Optional<ModContainer> modContainer = FabricLoader.getInstance().getModContainer(BloomingNature.MOD_ID);
        modContainer.ifPresent(container -> ResourceManagerHelper.registerBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath(BloomingNature.MOD_ID, "bushy_leaves"), container, ResourcePackActivationType.NORMAL
        ));
    }
}
