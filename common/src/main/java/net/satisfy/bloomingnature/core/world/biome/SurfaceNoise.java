package net.satisfy.bloomingnature.core.world.biome;

import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;

import java.util.Arrays;

public final class SurfaceNoise {
    private static final int OCTAVES = 3;
    private static final double PATCH_SCALE = 0.18;
    private static final int PATCH_JITTER = 4;
    private static final int TABLE_SIZE = 1024;
    private static final int SAMPLES = 1 << 18;

    private static final ImprovedNoise[] LAYERS = new ImprovedNoise[OCTAVES];
    private static final float[] RAW_QUANTILES;
    private static final float[] SMOOTH_QUANTILES;

    static {
        XoroshiroRandomSource random = new XoroshiroRandomSource(0x5EEDB10057L);
        for (int i = 0; i < OCTAVES; i++) {
            LAYERS[i] = new ImprovedNoise(random);
        }
        float[] raw = new float[SAMPLES];
        float[] legacy = new float[SAMPLES];
        for (int i = 0; i < SAMPLES; i++) {
            double sx = (i & 511) * 0.37 + 0.13;
            double sz = (i >>> 9) * 0.37 + 0.29;
            raw[i] = (float) fbm(sx, sz);
            legacy[i] = legacySmooth(sx, sz);
        }
        RAW_QUANTILES = quantiles(raw);
        SMOOTH_QUANTILES = quantiles(legacy);
    }

    private SurfaceNoise() {
    }

    public static int patchIndex(int x, int y, int z) {
        float rank = rank(fbm((x + 1031) * PATCH_SCALE, (z - 977) * PATCH_SCALE));
        int jitter = (int) Long.remainderUnsigned(hash(x, 0, z), PATCH_JITTER * 2 + 1) - PATCH_JITTER;
        return Math.clamp(Math.round(rank * 100.0F) + jitter, 0, 99);
    }

    public static float smooth(int x, int z, float scale) {
        float rank = rank(fbm(x * (double) scale, z * (double) scale));
        return lookup(SMOOTH_QUANTILES, rank);
    }

    private static double fbm(double x, double z) {
        double sum = 0.0;
        double amplitude = 1.0;
        double frequency = 1.0;
        double norm = 0.0;
        for (ImprovedNoise layer : LAYERS) {
            sum += layer.noise(x * frequency, 0.0, z * frequency) * amplitude;
            norm += amplitude;
            amplitude *= 0.5;
            frequency *= 2.03;
        }
        return sum / norm;
    }

    private static float rank(double value) {
        int index = Arrays.binarySearch(RAW_QUANTILES, (float) value);
        if (index < 0) index = -index - 1;
        return Math.min(index, TABLE_SIZE - 1) / (float) (TABLE_SIZE - 1);
    }

    private static float lookup(float[] table, float t) {
        float position = t * (TABLE_SIZE - 1);
        int i = Math.min((int) position, TABLE_SIZE - 2);
        return lerp(table[i], table[i + 1], position - i);
    }

    private static float[] quantiles(float[] values) {
        float[] sorted = values.clone();
        Arrays.sort(sorted);
        float[] table = new float[TABLE_SIZE];
        for (int i = 0; i < TABLE_SIZE; i++) {
            table[i] = sorted[(int) ((long) i * (sorted.length - 1) / (TABLE_SIZE - 1))];
        }
        return table;
    }

    private static float legacySmooth(double x, double z) {
        int xi = (int) Math.floor(x);
        int zi = (int) Math.floor(z);
        float tx = fade((float) (x - xi));
        float tz = fade((float) (z - zi));
        float top = lerp(unit(xi, zi), unit(xi + 1, zi), tx);
        float bottom = lerp(unit(xi, zi + 1), unit(xi + 1, zi + 1), tx);
        return lerp(top, bottom, tz);
    }

    private static float unit(int x, int z) {
        return (hash(x, 0, z) >>> 40) / (float) (1L << 24);
    }

    private static float fade(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static long hash(int x, int y, int z) {
        long h = x * 0x9E3779B97F4A7C15L ^ y * 0xC2B2AE3D27D4EB4FL ^ z * 0x165667B19E3779F9L;
        h ^= h >>> 33;
        h *= 0xFF51AFD7ED558CCDL;
        h ^= h >>> 33;
        h *= 0xC4CEB9FE1A85EC53L;
        h ^= h >>> 33;
        return h;
    }
}
