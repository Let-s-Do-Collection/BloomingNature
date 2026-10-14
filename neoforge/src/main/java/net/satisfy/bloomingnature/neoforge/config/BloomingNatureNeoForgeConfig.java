package net.satisfy.bloomingnature.neoforge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class BloomingNatureNeoForgeConfig {
    public static final ModConfigSpec COMMON;
    public static final ModConfigSpec STARTUP;
    private static final ModConfigSpec.BooleanValue ENABLE_GARDENER;
    private static final ModConfigSpec.BooleanValue GARDENER_BRINGS_CAMEL;
    private static final ModConfigSpec.IntValue GARDENER_MIN_DELAY;
    private static final ModConfigSpec.IntValue GARDENER_MAX_DELAY;
    private static final ModConfigSpec.IntValue GARDENER_VISIT_DURATION;
    private static final ModConfigSpec.BooleanValue ENABLE_FOG;
    private static final ModConfigSpec.IntValue START_PERCENT;
    private static final ModConfigSpec.BooleanValue ENABLE_MORNING_FOG;
    private static final ModConfigSpec.IntValue MORNING_END_PERCENT;
    private static final ModConfigSpec.BooleanValue ENABLE_RAIN_FOG;
    private static final ModConfigSpec.IntValue RAIN_END_PERCENT;
    private static final ModConfigSpec.BooleanValue ENABLE_HOLLOW_FOG;
    private static final ModConfigSpec.IntValue HOLLOW_END_PERCENT;
    private static final ModConfigSpec.BooleanValue BANNER_GIVE_EFFECT;
    private static final ModConfigSpec.IntValue BANNER_EFFECT_RADIUS;
    private static final ModConfigSpec.IntValue BANNER_EFFECT_AMPLIFIER;
    private static final ModConfigSpec.BooleanValue ENABLE_FIREFLIES;
    private static final ModConfigSpec.BooleanValue ENABLE_FALLING_LEAVES;
    private static final ModConfigSpec.IntValue FALLING_LEAVES_DENSITY;
    private static final ModConfigSpec.BooleanValue ENABLE_BIOME_COLORS;
    private static final Map<String, ModConfigSpec.BooleanValue> FOG_BIOMES = new LinkedHashMap<>();
    private static final Map<String, ModConfigSpec.BooleanValue> BIOMES = new LinkedHashMap<>();

    public static boolean enableGardener = true;
    public static boolean gardenerBringsCamel = true;
    public static int gardenerMinDelay = 24000;
    public static int gardenerMaxDelay = 60000;
    public static int gardenerVisitDuration = 48000;
    public static boolean enableFog = true;
    public static int startPercent = 0;
    public static boolean enableMorningFog = true;
    public static int morningEndPercent = 45;
    public static boolean enableRainFog = true;
    public static int rainEndPercent = 30;
    public static boolean enableHollowFog = true;
    public static int hollowEndPercent = 20;
    public static boolean bannerGiveEffect = true;
    public static int bannerEffectRadius = 8;
    public static int bannerEffectAmplifier = 1;
    public static boolean enableFireflies = true;
    public static boolean enableFallingLeaves = true;
    public static int fallingLeavesDensity = 100;
    public static boolean enableBiomeColors = true;
    public static final Map<String, Boolean> fogBiomes = new HashMap<>();

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("The Wandering Gardener and her visits.").push("Gardener");
        ENABLE_GARDENER = builder.comment("The Wandering Gardener visits players now and then.").define("enableGardener", true);
        GARDENER_BRINGS_CAMEL = builder.comment("The Wandering Gardener arrives with a leashed camel.").define("gardenerBringsCamel", true);
        GARDENER_MIN_DELAY = builder.comment("Shortest time between two visits in ticks. 24000 ticks = 1 day.").defineInRange("gardenerMinDelay", 24000, 1200, 240000);
        GARDENER_MAX_DELAY = builder.comment("Longest time between two visits in ticks. 24000 ticks = 1 day.").defineInRange("gardenerMaxDelay", 60000, 1200, 480000);
        GARDENER_VISIT_DURATION = builder.comment("How long the Wandering Gardener stays, in ticks. 24000 ticks = 1 day.").defineInRange("gardenerVisitDuration", 48000, 1200, 240000);
        builder.pop();

        builder.comment("Mist in damp and cold biomes. Only affects your own screen.").push("Fog");
        ENABLE_FOG = builder.comment("Mist in damp and cold biomes, in the morning and when it rains.").define("enableFog", true);
        START_PERCENT = builder.comment("Where the mist starts, in percent of your render distance. 0 = right in front of you.").defineInRange("startPercent", 0, 0, 100);
        ENABLE_MORNING_FOG = builder.comment("Mist from late night until shortly after sunrise.").define("enableMorningFog", true);
        MORNING_END_PERCENT = builder.comment("How far you can see in morning mist, in percent of your render distance. Lower is thicker.").defineInRange("morningEndPercent", 45, 1, 100);
        ENABLE_RAIN_FOG = builder.comment("Mist while it rains.").define("enableRainFog", true);
        RAIN_END_PERCENT = builder.comment("How far you can see in rain mist, in percent of your render distance. Lower is thicker.").defineInRange("rainEndPercent", 30, 1, 100);
        ENABLE_HOLLOW_FOG = builder.comment("Thick mist gathers in hollows and low ground at night and in the morning.").define("enableHollowFog", true);
        HOLLOW_END_PERCENT = builder.comment("How far you can see in a misty hollow, in percent of your render distance. Lower is thicker.").defineInRange("hollowEndPercent", 20, 1, 100);
        FOG_BIOMES.put("bloomingnature:fen", builder.comment("Thick mist over the cold peat bogs.").define("fogFen", true));
        FOG_BIOMES.put("bloomingnature:marshland", builder.comment("Mist rising from the reeds and pools.").define("fogMarshland", true));
        FOG_BIOMES.put("minecraft:swamp", builder.comment("Mist hanging over the murky water.").define("fogSwamp", true));
        FOG_BIOMES.put("minecraft:mangrove_swamp", builder.comment("Humid haze between the mangrove roots.").define("fogMangroveSwamp", true));
        FOG_BIOMES.put("minecraft:river", builder.comment("Mist rising from the water at dawn.").define("fogRiver", true));
        FOG_BIOMES.put("minecraft:frozen_river", builder.comment("Cold mist over the frozen river.").define("fogFrozenRiver", true));
        FOG_BIOMES.put("bloomingnature:cold_river", builder.comment("Mist over the cold rivers of snowy regions.").define("fogColdRiver", true));
        FOG_BIOMES.put("bloomingnature:jungle_river", builder.comment("Steamy haze over the jungle rivers.").define("fogJungleRiver", true));
        FOG_BIOMES.put("minecraft:forest", builder.comment("Light morning mist between the trees.").define("fogForest", true));
        FOG_BIOMES.put("minecraft:flower_forest", builder.comment("Soft mist over the flower meadows.").define("fogFlowerForest", true));
        FOG_BIOMES.put("minecraft:birch_forest", builder.comment("Pale mist between the birch trunks.").define("fogBirchForest", true));
        FOG_BIOMES.put("minecraft:old_growth_birch_forest", builder.comment("Mist between the tall birches.").define("fogOldGrowthBirchForest", true));
        FOG_BIOMES.put("minecraft:dark_forest", builder.comment("Gloomy mist under the dense canopy.").define("fogDarkForest", true));
        FOG_BIOMES.put("minecraft:cherry_grove", builder.comment("Pink-tinted haze among the blossoms.").define("fogCherryGrove", true));
        FOG_BIOMES.put("minecraft:taiga", builder.comment("Cool mist between the spruces.").define("fogTaiga", true));
        FOG_BIOMES.put("minecraft:old_growth_spruce_taiga", builder.comment("Thick mist in the ancient spruce forest.").define("fogOldGrowthSpruceTaiga", true));
        FOG_BIOMES.put("minecraft:old_growth_pine_taiga", builder.comment("Thick mist in the ancient pine forest.").define("fogOldGrowthPineTaiga", true));
        FOG_BIOMES.put("bloomingnature:aspen_forest", builder.comment("Light mist between the aspens.").define("fogAspenForest", true));
        FOG_BIOMES.put("bloomingnature:larch_forest", builder.comment("Cold mist between the larches.").define("fogLarchForest", true));
        FOG_BIOMES.put("bloomingnature:highland_woods", builder.comment("Low clouds drifting through the woods.").define("fogHighlandWoods", true));
        FOG_BIOMES.put("bloomingnature:flower_glade", builder.comment("Soft mist over the glade.").define("fogFlowerGlade", true));
        FOG_BIOMES.put("bloomingnature:golden_glade", builder.comment("Golden morning haze over the glade.").define("fogGoldenGlade", true));
        FOG_BIOMES.put("bloomingnature:forest_edge", builder.comment("Mist creeping out of the forest.").define("fogForestEdge", true));
        builder.pop();

        builder.comment("Fine-tuning of the effects.").push("Effects");
        builder.push("Completionist Banner Effect");
        BANNER_GIVE_EFFECT = builder.comment("Players near a placed Completionist Banner get Luck.").define("bannerGiveEffect", true);
        BANNER_EFFECT_RADIUS = builder.comment("Radius in blocks of the Completionist Banner effect.").defineInRange("bannerEffectRadius", 8, 1, 32);
        BANNER_EFFECT_AMPLIFIER = builder.comment("Level of the Luck effect. 0 = Luck I.").defineInRange("bannerEffectAmplifier", 1, 0, 4);
        builder.pop();
        builder.pop();

        builder.comment("Fireflies, falling leaves and biome colors.").push("Misc");
        ENABLE_FIREFLIES = builder.comment("Fireflies appear at night around lanterns, Wild Vines, Cattail, Reed and Flowering Lily Pads.").define("enableFireflies", true);
        ENABLE_FALLING_LEAVES = builder.comment("Leaves drift down from the trees.").define("enableFallingLeaves", true);
        FALLING_LEAVES_DENSITY = builder.comment("How many leaves fall, in percent.").defineInRange("fallingLeavesDensity", 100, 10, 300);
        ENABLE_BIOME_COLORS = builder.comment("Blooming Nature tints grass and foliage in vanilla biomes. Turn it off to use the colormap of your resource pack.").define("enableBiomeColors", true);
        builder.pop();
        COMMON = builder.build();

        ModConfigSpec.Builder startup = new ModConfigSpec.Builder();
        startup.comment("Biomes placed in new chunks. Changes need a game restart and only affect new chunks.").push("Biomes");
        BIOMES.put("forest_edge", startup.comment("Generates the Forest Edge biome in new chunks. Needs a game restart.").define("forestEdge", true));
        BIOMES.put("flower_glade", startup.comment("Generates the Flower Glade biome in new chunks. Needs a game restart.").define("flowerGlade", true));
        BIOMES.put("brushland", startup.comment("Generates the Brushlands biome in new chunks. Needs a game restart.").define("brushland", true));
        BIOMES.put("cypress_fields", startup.comment("Generates the Cypress Fields biome in new chunks. Needs a game restart.").define("cypressFields", true));
        BIOMES.put("golden_glade", startup.comment("Generates the Golden Glade biome in new chunks. Needs a game restart.").define("goldenGlade", true));
        BIOMES.put("baobab_savanna", startup.comment("Generates the Baobab Savanna biome in new chunks. Needs a game restart.").define("baobabSavanna", true));
        BIOMES.put("desert_oasis", startup.comment("Generates the Desert Oasis biome in new chunks. Needs a game restart.").define("desertOasis", true));
        BIOMES.put("desert_river", startup.comment("Generates the Desert River biome in new chunks. Needs a game restart.").define("desertRiver", true));
        BIOMES.put("jungle_river", startup.comment("Generates the Jungle River biome in new chunks. Needs a game restart.").define("jungleRiver", true));
        BIOMES.put("cold_river", startup.comment("Generates the Cold River biome in new chunks. Needs a game restart.").define("coldRiver", true));
        BIOMES.put("cold_grassland", startup.comment("Generates the Cold Grassland biome in new chunks. Needs a game restart.").define("coldGrassland", true));
        BIOMES.put("larch_forest", startup.comment("Generates the Larch Forest biome in new chunks. Needs a game restart.").define("larchForest", true));
        BIOMES.put("marshland", startup.comment("Generates the Marshland biome in new chunks. Needs a game restart.").define("marshland", true));
        BIOMES.put("aspen_forest", startup.comment("Generates the Aspen Forest biome in new chunks. Needs a game restart.").define("aspenForest", true));
        BIOMES.put("fen", startup.comment("Generates the Fen biome in new chunks. Needs a game restart.").define("fen", true));
        BIOMES.put("highland_woods", startup.comment("Generates the Highland Woods biome in new chunks. Needs a game restart.").define("highlandWoods", true));
        startup.pop();
        STARTUP = startup.build();
    }

    private BloomingNatureNeoForgeConfig() {
    }

    public static boolean isBiomeEnabled(String biome) {
        ModConfigSpec.BooleanValue value = BIOMES.get(biome);
        return value == null || !STARTUP.isLoaded() || value.get();
    }

    public static void sync() {
        enableGardener = ENABLE_GARDENER.get();
        gardenerBringsCamel = GARDENER_BRINGS_CAMEL.get();
        gardenerMinDelay = GARDENER_MIN_DELAY.get();
        gardenerMaxDelay = Math.max(GARDENER_MAX_DELAY.get(), GARDENER_MIN_DELAY.get());
        gardenerVisitDuration = GARDENER_VISIT_DURATION.get();
        enableFog = ENABLE_FOG.get();
        startPercent = START_PERCENT.get();
        enableMorningFog = ENABLE_MORNING_FOG.get();
        morningEndPercent = Math.max(MORNING_END_PERCENT.get(), START_PERCENT.get() + 1);
        enableRainFog = ENABLE_RAIN_FOG.get();
        rainEndPercent = Math.max(RAIN_END_PERCENT.get(), START_PERCENT.get() + 1);
        enableHollowFog = ENABLE_HOLLOW_FOG.get();
        hollowEndPercent = Math.max(HOLLOW_END_PERCENT.get(), START_PERCENT.get() + 1);
        bannerGiveEffect = BANNER_GIVE_EFFECT.get();
        bannerEffectRadius = BANNER_EFFECT_RADIUS.get();
        bannerEffectAmplifier = BANNER_EFFECT_AMPLIFIER.get();
        enableFireflies = ENABLE_FIREFLIES.get();
        enableFallingLeaves = ENABLE_FALLING_LEAVES.get();
        fallingLeavesDensity = FALLING_LEAVES_DENSITY.get();
        enableBiomeColors = ENABLE_BIOME_COLORS.get();
        FOG_BIOMES.forEach((biome, value) -> fogBiomes.put(biome, value.get()));
    }
}
