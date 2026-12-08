package net.satisfy.bloomingnature.platform.fabric;

import net.satisfy.bloomingnature.fabric.config.BloomingNatureFabricConfig;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.platform.PlatformHelper;

import java.util.function.Supplier;

public class PlatformHelperImpl extends PlatformHelper {

    @SuppressWarnings("deprecation")
    public static <T extends Entity> Supplier<EntityType<T>> registerBoatType(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int clientTrackingRange) {
        EntityType<T> registry = Registry.register(BuiltInRegistries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(BloomingNature.MOD_ID, name), FabricEntityTypeBuilder.create(category, factory).dimensions(EntityDimensions.scalable(width, height)).trackRangeChunks(clientTrackingRange).build());
        return () -> registry;
    }

    private static BloomingNatureFabricConfig bloomingNatureConfig() {
        return AutoConfig.getConfigHolder(BloomingNatureFabricConfig.class).getConfig();
    }

    public static boolean enableGardener() {
        return bloomingNatureConfig().gardener.enableGardener;
    }

    public static boolean gardenerBringsCamel() {
        return bloomingNatureConfig().gardener.gardenerBringsCamel;
    }

    public static int gardenerMinDelay() {
        return bloomingNatureConfig().gardener.gardenerMinDelay;
    }

    public static int gardenerMaxDelay() {
        return bloomingNatureConfig().gardener.gardenerMaxDelay;
    }

    public static int gardenerVisitDuration() {
        return bloomingNatureConfig().gardener.gardenerVisitDuration;
    }

    public static boolean enableFog() {
        return bloomingNatureConfig().fog.enableFog;
    }

    public static int startPercent() {
        return bloomingNatureConfig().fog.startPercent;
    }

    public static boolean enableMorningFog() {
        return bloomingNatureConfig().fog.enableMorningFog;
    }

    public static int morningEndPercent() {
        return bloomingNatureConfig().fog.morningEndPercent;
    }

    public static boolean enableRainFog() {
        return bloomingNatureConfig().fog.enableRainFog;
    }

    public static int rainEndPercent() {
        return bloomingNatureConfig().fog.rainEndPercent;
    }

    public static boolean enableHollowFog() {
        return bloomingNatureConfig().fog.enableHollowFog;
    }

    public static int hollowEndPercent() {
        return bloomingNatureConfig().fog.hollowEndPercent;
    }

    public static boolean bannerGiveEffect() {
        return bloomingNatureConfig().effects.completionistBannerEffect.bannerGiveEffect;
    }

    public static int bannerEffectRadius() {
        return bloomingNatureConfig().effects.completionistBannerEffect.bannerEffectRadius;
    }

    public static int bannerEffectAmplifier() {
        return bloomingNatureConfig().effects.completionistBannerEffect.bannerEffectAmplifier;
    }

    public static boolean enableFireflies() {
        return bloomingNatureConfig().misc.enableFireflies;
    }

    public static boolean enableFallingLeaves() {
        return bloomingNatureConfig().misc.enableFallingLeaves;
    }

    public static int fallingLeavesDensity() {
        return bloomingNatureConfig().misc.fallingLeavesDensity;
    }

    public static boolean enableBiomeColors() {
        return bloomingNatureConfig().misc.enableBiomeColors;
    }

    public static boolean enableWaterColors() {
        return bloomingNatureConfig().misc.enableWaterColors;
    }

    public static boolean hasBiomeFog(String biome) {
        BloomingNatureFabricConfig.FogSettings fog = bloomingNatureConfig().fog;
        return switch (biome) {
            case "bloomingnature:fen" -> fog.fogFen;
            case "bloomingnature:marshland" -> fog.fogMarshland;
            case "minecraft:swamp" -> fog.fogSwamp;
            case "minecraft:mangrove_swamp" -> fog.fogMangroveSwamp;
            case "minecraft:river" -> fog.fogRiver;
            case "minecraft:frozen_river" -> fog.fogFrozenRiver;
            case "bloomingnature:cold_river" -> fog.fogColdRiver;
            case "bloomingnature:jungle_river" -> fog.fogJungleRiver;
            case "minecraft:forest" -> fog.fogForest;
            case "minecraft:flower_forest" -> fog.fogFlowerForest;
            case "minecraft:birch_forest" -> fog.fogBirchForest;
            case "minecraft:old_growth_birch_forest" -> fog.fogOldGrowthBirchForest;
            case "minecraft:dark_forest" -> fog.fogDarkForest;
            case "minecraft:cherry_grove" -> fog.fogCherryGrove;
            case "minecraft:taiga" -> fog.fogTaiga;
            case "minecraft:old_growth_spruce_taiga" -> fog.fogOldGrowthSpruceTaiga;
            case "minecraft:old_growth_pine_taiga" -> fog.fogOldGrowthPineTaiga;
            case "bloomingnature:aspen_forest" -> fog.fogAspenForest;
            case "bloomingnature:larch_forest" -> fog.fogLarchForest;
            case "bloomingnature:highland_woods" -> fog.fogHighlandWoods;
            case "bloomingnature:flower_glade" -> fog.fogFlowerGlade;
            case "bloomingnature:golden_glade" -> fog.fogGoldenGlade;
            case "bloomingnature:forest_edge" -> fog.fogForestEdge;
            default -> false;
        };
    }

    public static boolean isBiomeEnabled(String biome) {
        BloomingNatureFabricConfig.BiomesSettings biomes = bloomingNatureConfig().biomes;
        return switch (biome) {
            case "forest_edge" -> biomes.forestEdge;
            case "flower_glade" -> biomes.flowerGlade;
            case "brushland" -> biomes.brushland;
            case "cypress_fields" -> biomes.cypressFields;
            case "golden_glade" -> biomes.goldenGlade;
            case "baobab_savanna" -> biomes.baobabSavanna;
            case "desert_oasis" -> biomes.desertOasis;
            case "desert_river" -> biomes.desertRiver;
            case "jungle_river" -> biomes.jungleRiver;
            case "cold_river" -> biomes.coldRiver;
            case "cold_grassland" -> biomes.coldGrassland;
            case "larch_forest" -> biomes.larchForest;
            case "marshland" -> biomes.marshland;
            case "aspen_forest" -> biomes.aspenForest;
            case "fen" -> biomes.fen;
            case "highland_woods" -> biomes.highlandWoods;
            default -> true;
        };
    }

    public static boolean hasCustomSurface(String biome) {
        BloomingNatureFabricConfig.SurfaceSettings surface = bloomingNatureConfig().surface;
        return switch (biome) {
            case "minecraft:plains" -> surface.surfacePlains;
            case "minecraft:sunflower_plains" -> surface.surfaceSunflowerPlains;
            case "minecraft:forest" -> surface.surfaceForest;
            case "minecraft:birch_forest" -> surface.surfaceBirchForest;
            case "minecraft:old_growth_birch_forest" -> surface.surfaceOldGrowthBirchForest;
            case "minecraft:dark_forest" -> surface.surfaceDarkForest;
            case "minecraft:river" -> surface.surfaceRiver;
            case "minecraft:stony_shore" -> surface.surfaceStonyShore;
            case "minecraft:taiga" -> surface.surfaceTaiga;
            case "minecraft:old_growth_spruce_taiga" -> surface.surfaceOldGrowthSpruceTaiga;
            case "minecraft:old_growth_pine_taiga" -> surface.surfaceOldGrowthPineTaiga;
            case "minecraft:desert" -> surface.surfaceDesert;
            case "minecraft:jungle" -> surface.surfaceJungle;
            case "minecraft:sparse_jungle" -> surface.surfaceSparseJungle;
            case "minecraft:swamp" -> surface.surfaceSwamp;
            case "bloomingnature:aspen_forest" -> surface.surfaceAspenForest;
            case "bloomingnature:larch_forest" -> surface.surfaceLarchForest;
            case "bloomingnature:highland_woods" -> surface.surfaceHighlandWoods;
            case "bloomingnature:cold_grassland" -> surface.surfaceColdGrassland;
            case "bloomingnature:cold_river" -> surface.surfaceColdRiver;
            case "bloomingnature:fen" -> surface.surfaceFen;
            case "bloomingnature:cypress_fields" -> surface.surfaceCypressFields;
            case "bloomingnature:brushland" -> surface.surfaceBrushland;
            case "bloomingnature:baobab_savanna" -> surface.surfaceBaobabSavanna;
            case "bloomingnature:desert_oasis" -> surface.surfaceDesertOasis;
            case "bloomingnature:desert_river" -> surface.surfaceDesertRiver;
            case "bloomingnature:jungle_river" -> surface.surfaceJungleRiver;
            case "bloomingnature:marshland" -> surface.surfaceMarshland;
            default -> true;
        };
    }
}
