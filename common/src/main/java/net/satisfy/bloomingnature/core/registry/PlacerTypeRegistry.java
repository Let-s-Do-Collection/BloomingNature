package net.satisfy.bloomingnature.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.decorator.CoverLogsDecorator;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.decorator.MushroomDecorator;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.foliage.*;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.BaobabTrunkPlacer;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.CrookedTrunkPlacer;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.TallGiantTrunkPlacer;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.WillowTrunkPlacer;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.LarchTrunkPlacer;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.FirTrunkPlacer;
import net.satisfy.bloomingnature.core.world.feature.configured.tree.trunk.BirchTrunkPlacer;

import static net.satisfy.bloomingnature.core.world.feature.configured.ConfiguredFeatures.FEATURES;

public class PlacerTypeRegistry {
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACER_TYPES = DeferredRegister.create(BloomingNature.MOD_ID, Registries.FOLIAGE_PLACER_TYPE);
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACER_TYPES = DeferredRegister.create(BloomingNature.MOD_ID, Registries.TRUNK_PLACER_TYPE);
    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATOR_TYPES = DeferredRegister.create(BloomingNature.MOD_ID, Registries.TREE_DECORATOR_TYPE);

    public static final RegistrySupplier<FoliagePlacerType<AspenFoliagePlacer>> ASPEN_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("aspen_foliage_placer", () -> new FoliagePlacerType<>(AspenFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<CypressFoliagePlacer>> CYPRESS_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("cypress_foliage_placer", () -> new FoliagePlacerType<>(CypressFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<PalmFoliagePlacer>> PALM_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("palm_foliage_placer", () -> new FoliagePlacerType<>(PalmFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<TaigaFoliagePlacer>> TAIGA_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("taiga_foliage_placer", () -> new FoliagePlacerType<>(TaigaFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<SwampCypressFoliagePlacer>> SWAMP_CYPRESS_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("swamp_cypress_foliage_placer", () -> new FoliagePlacerType<>(SwampCypressFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<WillowFoliagePlacer>> WILLOW_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("willow_foliage_placer", () -> new FoliagePlacerType<>(WillowFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<LarchFoliagePlacer>> LARCH_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("larch_foliage_placer", () -> new FoliagePlacerType<>(LarchFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<FirFoliagePlacer>> FIR_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("fir_foliage_placer", () -> new FoliagePlacerType<>(FirFoliagePlacer.CODEC));
    public static final RegistrySupplier<FoliagePlacerType<BirchFoliagePlacer>> BIRCH_FOLIAGE_PLACER = FOLIAGE_PLACER_TYPES.register("birch_foliage_placer", () -> new FoliagePlacerType<>(BirchFoliagePlacer.CODEC));

    public static final RegistrySupplier<TrunkPlacerType<CrookedTrunkPlacer>> CROOKED_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("crooked_trunk_placer", () -> new TrunkPlacerType<>(CrookedTrunkPlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<BaobabTrunkPlacer>> BAOBAB_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("baobab_trunk_placer", () -> new TrunkPlacerType<>(BaobabTrunkPlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<TallGiantTrunkPlacer>> TALL_GIANT_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("tall_giant_trunk_placer", () -> new TrunkPlacerType<>(TallGiantTrunkPlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<WillowTrunkPlacer>> WILLOW_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("willow_trunk_placer", () -> new TrunkPlacerType<>(WillowTrunkPlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<LarchTrunkPlacer>> LARCH_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("larch_trunk_placer", () -> new TrunkPlacerType<>(LarchTrunkPlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<FirTrunkPlacer>> FIR_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("fir_trunk_placer", () -> new TrunkPlacerType<>(FirTrunkPlacer.CODEC));
    public static final RegistrySupplier<TrunkPlacerType<BirchTrunkPlacer>> BIRCH_TRUNK_PLACER = TRUNK_PLACER_TYPES.register("birch_trunk_placer", () -> new TrunkPlacerType<>(BirchTrunkPlacer.CODEC));

    public static final RegistrySupplier<TreeDecoratorType<MushroomDecorator>> MUSHROOM_DECORATOR = TREE_DECORATOR_TYPES.register("mushroom_decorator", () -> new TreeDecoratorType<>(MushroomDecorator.CODEC));
    public static final RegistrySupplier<TreeDecoratorType<CoverLogsDecorator>> COVER_LOGS_DECORATOR = TREE_DECORATOR_TYPES.register("cover_logs", () -> new TreeDecoratorType<>(CoverLogsDecorator.CODEC));


    public static void init() {
        FOLIAGE_PLACER_TYPES.register();
        TRUNK_PLACER_TYPES.register();
        TREE_DECORATOR_TYPES.register();
        FEATURES.register();
    }
}