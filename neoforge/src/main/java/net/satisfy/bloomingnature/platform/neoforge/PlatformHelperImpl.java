package net.satisfy.bloomingnature.platform.neoforge;

import net.satisfy.bloomingnature.neoforge.config.BloomingNatureNeoForgeConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.satisfy.bloomingnature.BloomingNature;

import java.util.function.Supplier;

public class PlatformHelperImpl {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, BloomingNature.MOD_ID);

    public static <T extends Entity> Supplier<EntityType<T>> registerBoatType(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int clientTrackingRange) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.of(factory, category).sized(width, height).build(name));
    }

    public static boolean enableGardener() {
        return BloomingNatureNeoForgeConfig.enableGardener;
    }

    public static boolean gardenerBringsCamel() {
        return BloomingNatureNeoForgeConfig.gardenerBringsCamel;
    }

    public static int gardenerMinDelay() {
        return BloomingNatureNeoForgeConfig.gardenerMinDelay;
    }

    public static int gardenerMaxDelay() {
        return BloomingNatureNeoForgeConfig.gardenerMaxDelay;
    }

    public static int gardenerVisitDuration() {
        return BloomingNatureNeoForgeConfig.gardenerVisitDuration;
    }

    public static boolean enableFog() {
        return BloomingNatureNeoForgeConfig.enableFog;
    }

    public static int startPercent() {
        return BloomingNatureNeoForgeConfig.startPercent;
    }

    public static boolean enableMorningFog() {
        return BloomingNatureNeoForgeConfig.enableMorningFog;
    }

    public static int morningEndPercent() {
        return BloomingNatureNeoForgeConfig.morningEndPercent;
    }

    public static boolean enableRainFog() {
        return BloomingNatureNeoForgeConfig.enableRainFog;
    }

    public static int rainEndPercent() {
        return BloomingNatureNeoForgeConfig.rainEndPercent;
    }

    public static boolean enableHollowFog() {
        return BloomingNatureNeoForgeConfig.enableHollowFog;
    }

    public static int hollowEndPercent() {
        return BloomingNatureNeoForgeConfig.hollowEndPercent;
    }

    public static boolean bannerGiveEffect() {
        return BloomingNatureNeoForgeConfig.bannerGiveEffect;
    }

    public static int bannerEffectRadius() {
        return BloomingNatureNeoForgeConfig.bannerEffectRadius;
    }

    public static int bannerEffectAmplifier() {
        return BloomingNatureNeoForgeConfig.bannerEffectAmplifier;
    }

    public static boolean enableFireflies() {
        return BloomingNatureNeoForgeConfig.enableFireflies;
    }

    public static boolean enableFallingLeaves() {
        return BloomingNatureNeoForgeConfig.enableFallingLeaves;
    }

    public static int fallingLeavesDensity() {
        return BloomingNatureNeoForgeConfig.fallingLeavesDensity;
    }

    public static boolean enableBiomeColors() {
        return BloomingNatureNeoForgeConfig.enableBiomeColors;
    }

    public static boolean enableWaterColors() {
        return BloomingNatureNeoForgeConfig.enableWaterColors;
    }

    public static boolean hasBiomeFog(String biome) {
        return BloomingNatureNeoForgeConfig.fogBiomes.getOrDefault(biome, false);
    }

    public static boolean isBiomeEnabled(String biome) {
        return BloomingNatureNeoForgeConfig.isBiomeEnabled(biome);
    }

    public static boolean hasCustomSurface(String biome) {
        return BloomingNatureNeoForgeConfig.hasCustomSurface(biome);
    }
}
