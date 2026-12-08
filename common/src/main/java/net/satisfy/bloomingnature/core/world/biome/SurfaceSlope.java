package net.satisfy.bloomingnature.core.world.biome;

import java.lang.ref.WeakReference;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

public final class SurfaceSlope {
    private static final int REACH = 3;
    private static final float DITHER = 2.0F;
    private static final int GENTLE = 3;
    private static final int STEEP = 6;

    private static final ThreadLocal<RiseCache> CACHE = ThreadLocal.withInitial(RiseCache::new);

    private SurfaceSlope() {
    }

    private static final class RiseCache {
        private final int[] raw = new int[256];
        private WeakReference<ChunkAccess> chunk = new WeakReference<>(null);

        private int[] get(ChunkAccess target) {
            if (chunk.get() != target) {
                for (int localX = 0; localX < 16; localX++) {
                    for (int localZ = 0; localZ < 16; localZ++) {
                        raw[localX << 4 | localZ] = rawRise(target, localX, localZ);
                    }
                }
                chunk = new WeakReference<>(target);
            }
            return raw;
        }
    }

    public record Cover(float coverage, Block under, Block[] gentle, Block[] steep) {
        public static Cover of(float coverage, Block[] gentle, Block[] steep) {
            return new Cover(coverage, Blocks.DIRT, gentle, steep);
        }
    }

    public static int rise(ChunkAccess chunk, int localX, int localZ) {
        int[] raw = CACHE.get().get(chunk);
        int sum = 0;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                sum += raw[Math.clamp(localX + dx, 0, 15) << 4 | Math.clamp(localZ + dz, 0, 15)];
            }
        }
        int x = chunk.getPos().getMinBlockX() + localX;
        int z = chunk.getPos().getMinBlockZ() + localZ;
        float dither = (SurfaceNoise.smooth(x - 101, z + 59, 0.05f) - 0.5F) * DITHER;
        return Math.round(sum / 9.0F + dither);
    }

    public static boolean paint(BlockColumn column, int x, int y, int z, int rise, Cover cover) {
        if (rise < GENTLE) {
            return false;
        }
        boolean steep = rise >= STEEP;
        if (!steep && SurfaceNoise.smooth(x + 29, z - 71, 0.06f) <= cover.coverage()) {
            return false;
        }
        Block top = pick(steep ? cover.steep() : cover.gentle(), SurfaceNoise.smooth(x - 53, z + 17, 0.04f));
        column.setBlock(y, top.defaultBlockState());
        if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) {
            column.setBlock(y - 1, cover.under().defaultBlockState());
        }
        return true;
    }

    private static int rawRise(ChunkAccess chunk, int localX, int localZ) {
        int west = Math.max(0, localX - REACH);
        int east = Math.min(15, localX + REACH);
        int north = Math.max(0, localZ - REACH);
        int south = Math.min(15, localZ + REACH);
        int alongX = scaled(height(chunk, east, localZ) - height(chunk, west, localZ), east - west);
        int alongZ = scaled(height(chunk, localX, south) - height(chunk, localX, north), south - north);
        return Math.max(alongX, alongZ);
    }

    private static Block pick(Block[] blocks, float noise) {
        return blocks[Math.clamp((int) (noise * blocks.length), 0, blocks.length - 1)];
    }

    private static int scaled(int difference, int span) {
        return span == 0 ? 0 : Math.round(Math.abs(difference) * 4.0F / span);
    }

    private static int height(ChunkAccess chunk, int localX, int localZ) {
        return chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
    }
}
