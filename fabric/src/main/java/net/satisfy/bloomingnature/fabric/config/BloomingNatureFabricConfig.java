package net.satisfy.bloomingnature.fabric.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "bloomingnature")
@Config.Gui.Background("minecraft:textures/block/moss_block.png")
public class BloomingNatureFabricConfig implements ConfigData {
    @ConfigEntry.Gui.CollapsibleObject
    public GardenerSettings gardener = new GardenerSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public FogSettings fog = new FogSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public BiomesSettings biomes = new BiomesSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public SurfaceSettings surface = new SurfaceSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public EffectsSettings effects = new EffectsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public MiscSettings misc = new MiscSettings();

    public static class GardenerSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableGardener = true;

        @ConfigEntry.Gui.Tooltip
        public boolean gardenerBringsCamel = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1200, max = 240000)
        public int gardenerMinDelay = 24000;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1200, max = 480000)
        public int gardenerMaxDelay = 60000;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1200, max = 240000)
        public int gardenerVisitDuration = 48000;
    }

    public static class FogSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableFog = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int startPercent = 0;

        @ConfigEntry.Gui.Tooltip
        public boolean enableMorningFog = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
        public int morningEndPercent = 45;

        @ConfigEntry.Gui.Tooltip
        public boolean enableRainFog = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
        public int rainEndPercent = 30;

        @ConfigEntry.Gui.Tooltip
        public boolean enableHollowFog = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 100)
        public int hollowEndPercent = 20;

        @ConfigEntry.Gui.Tooltip
        public boolean fogFen = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogMarshland = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogSwamp = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogMangroveSwamp = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogFrozenRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogColdRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogJungleRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogFlowerForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogBirchForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogOldGrowthBirchForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogDarkForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogCherryGrove = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogTaiga = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogOldGrowthSpruceTaiga = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogOldGrowthPineTaiga = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogAspenForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogLarchForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogHighlandWoods = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogFlowerGlade = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogGoldenGlade = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fogForestEdge = true;
    }

    public static class BiomesSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean forestEdge = true;

        @ConfigEntry.Gui.Tooltip
        public boolean flowerGlade = true;

        @ConfigEntry.Gui.Tooltip
        public boolean brushland = true;

        @ConfigEntry.Gui.Tooltip
        public boolean cypressFields = true;

        @ConfigEntry.Gui.Tooltip
        public boolean goldenGlade = true;

        @ConfigEntry.Gui.Tooltip
        public boolean baobabSavanna = true;

        @ConfigEntry.Gui.Tooltip
        public boolean desertOasis = true;

        @ConfigEntry.Gui.Tooltip
        public boolean desertRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean jungleRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean coldRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean coldGrassland = true;

        @ConfigEntry.Gui.Tooltip
        public boolean larchForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean marshland = true;

        @ConfigEntry.Gui.Tooltip
        public boolean aspenForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean fen = true;

        @ConfigEntry.Gui.Tooltip
        public boolean highlandWoods = true;
    }

    public static class SurfaceSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean surfacePlains = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceSunflowerPlains = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceBirchForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceOldGrowthBirchForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceDarkForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceStonyShore = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceTaiga = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceOldGrowthSpruceTaiga = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceOldGrowthPineTaiga = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceDesert = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceJungle = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceSparseJungle = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceSwamp = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceAspenForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceLarchForest = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceHighlandWoods = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceColdGrassland = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceColdRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceFen = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceCypressFields = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceBrushland = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceBaobabSavanna = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceDesertOasis = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceDesertRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceJungleRiver = true;

        @ConfigEntry.Gui.Tooltip
        public boolean surfaceMarshland = true;
    }

    public static class EffectsSettings {
        @ConfigEntry.Gui.CollapsibleObject
        public CompletionistBannerEffectSettings completionistBannerEffect = new CompletionistBannerEffectSettings();

        public static class CompletionistBannerEffectSettings {
            @ConfigEntry.Gui.Tooltip
            public boolean bannerGiveEffect = true;

            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.BoundedDiscrete(min = 1, max = 32)
            public int bannerEffectRadius = 8;

            @ConfigEntry.Gui.Tooltip
            @ConfigEntry.BoundedDiscrete(min = 0, max = 4)
            public int bannerEffectAmplifier = 1;
        }
    }

    public static class MiscSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableFireflies = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableFallingLeaves = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 10, max = 300)
        public int fallingLeavesDensity = 100;

        @ConfigEntry.Gui.Tooltip
        public boolean enableBiomeColors = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableWaterColors = true;
    }

    @Override
    public void validatePostLoad() {
        gardener.gardenerMaxDelay = Math.max(gardener.gardenerMaxDelay, gardener.gardenerMinDelay);
        fog.morningEndPercent = Math.max(fog.morningEndPercent, fog.startPercent + 1);
        fog.rainEndPercent = Math.max(fog.rainEndPercent, fog.startPercent + 1);
        fog.hollowEndPercent = Math.max(fog.hollowEndPercent, fog.startPercent + 1);
    }
}
