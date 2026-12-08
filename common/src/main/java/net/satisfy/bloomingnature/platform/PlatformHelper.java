package net.satisfy.bloomingnature.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

public class PlatformHelper {
    @ExpectPlatform
    public static <T extends Entity> Supplier<EntityType<T>> registerBoatType(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int clientTrackingRange) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableGardener() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean gardenerBringsCamel() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int gardenerMinDelay() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int gardenerMaxDelay() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int gardenerVisitDuration() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableFog() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int startPercent() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableMorningFog() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int morningEndPercent() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableRainFog() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int rainEndPercent() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableHollowFog() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int hollowEndPercent() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean bannerGiveEffect() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int bannerEffectRadius() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int bannerEffectAmplifier() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableFireflies() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableFallingLeaves() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int fallingLeavesDensity() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableBiomeColors() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableWaterColors() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean hasBiomeFog(String biome) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean isBiomeEnabled(String biome) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean hasCustomSurface(String biome) {
        throw new AssertionError();
    }
}
