package net.satisfy.bloomingnature;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.hooks.item.tool.AxeItemHooks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ItemLike;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.satisfy.bloomingnature.core.registry.WoodSet;
import net.satisfy.bloomingnature.core.spawn.GardenerSpawner;
import net.satisfy.bloomingnature.core.world.CragstoneRepair;
import net.satisfy.bloomingnature.core.registry.*;
import net.satisfy.foundation.rarity.FoundationRarities;
import net.satisfy.foundation.rarity.FoundationRarity;

import java.util.ArrayList;
import java.util.List;

public class BloomingNature {
    public static final String MOD_ID = "bloomingnature";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static ResourceLocation identifier(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
    }

    public static void init() {
        CompostableRegistry.init();
        EntityTypeRegistry.init();
        ObjectRegistry.init();
        FloraRegistry.init();
        TabRegistry.init();
        PlacerTypeRegistry.init();
        ParticleRegistry.init();
        LifecycleEvent.SETUP.register(BloomingNature::registerRarities);
    }

    private static void registerRarities() {
        List<ItemStack> items = new ArrayList<>();
        CreativeModeTab.Output collect = (stack, visibility) -> items.add(stack);
        TabRegistry.acceptTimber(collect);
        TabRegistry.acceptStone(collect);
        TabRegistry.acceptMeadow(collect);
        for (ItemStack stack : items) {
            if (!(stack.getItem() instanceof SpawnEggItem)) {
                FoundationRarities.register(stack.getItem(), FoundationRarity.COMMON);
            }
        }
        for (ItemLike item : List.of(ObjectRegistry.BLOOMING_OAK_SAPLING.get(), ObjectRegistry.BLOOMING_OAK_LEAVES.get(), ObjectRegistry.QUICKSAND.get(),
                ObjectRegistry.MOUNTAIN_SNOWBELL.get(), ObjectRegistry.WHITE_ORCHID.get(), ObjectRegistry.BIRD_OF_PARADISE.get(), ObjectRegistry.DESERT_LILY.get(),
                FloraRegistry.FLOWERING_LILY_PAD_ITEM.get())) {
            FoundationRarities.register(item, FoundationRarity.UNCOMMON);
        }
        FoundationRarities.register(ObjectRegistry.BLOOMINGNATURE_BANNER.get(), FoundationRarity.LEGENDARY);
    }

    public static void commonInit() {
        WorldgenRegistry.init();
        CragstoneRepair.init();
        FlammableBlockRegistry.init();
        GardenerSpawner.init();
        for (WoodSet set : WoodSet.all()) {
            if (set.log != null) {
                AxeItemHooks.addStrippable(set.log.get(), set.strippedLog.get());
                AxeItemHooks.addStrippable(set.wood.get(), set.strippedWood.get());
            }
        }
    }
}

