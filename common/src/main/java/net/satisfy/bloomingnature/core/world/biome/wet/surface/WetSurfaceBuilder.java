package net.satisfy.bloomingnature.core.world.biome.wet.surface;

import net.satisfy.bloomingnature.core.world.biome.CliffFace;
import net.satisfy.bloomingnature.core.world.biome.SupportedColumn;
import net.satisfy.bloomingnature.core.world.biome.SurfaceNoise;
import net.satisfy.bloomingnature.core.world.biome.SurfaceSlope;
import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.core.registry.ObjectRegistry;
import net.satisfy.bloomingnature.core.world.biome.BiomeSurfaces;
import net.satisfy.bloomingnature.core.world.biome.BloomingNatureBiomeKeys;

public final class WetSurfaceBuilder extends BiolithSurfaceBuilder {
    public enum Profile {JUNGLE, JUNGLE_RIVER, SPARSE_JUNGLE, SWAMP}

    private static final SurfaceSlope.Cover SWAMP_SLOPE = SurfaceSlope.Cover.of(0.45f, new Block[]{Blocks.COARSE_DIRT, Blocks.MUD, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT}, new Block[]{Blocks.COARSE_DIRT, Blocks.MUD, Blocks.GRAVEL, Blocks.COARSE_DIRT});
    private static final SurfaceSlope.Cover SPARSE_JUNGLE_SLOPE = SurfaceSlope.Cover.of(0.4f, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT}, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.ROOTED_DIRT});
    private static final SurfaceSlope.Cover JUNGLE_SLOPE = SurfaceSlope.Cover.of(0.4f, new Block[]{Blocks.COARSE_DIRT, Blocks.MOSS_BLOCK, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT}, new Block[]{Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.COARSE_DIRT, Blocks.MOSS_BLOCK});

    private final Profile profile;

    public WetSurfaceBuilder(Profile profile) {
        this.profile = profile;
    }

    @Override
    public void generate(BiomeManager biomeManager, BlockColumn rawColumn, RandomSource random, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        generateSurface(biomeManager, rawColumn, random, chunk, biome, x, z, vHeight, seaLevel);
        CliffFace.paint(chunk, SupportedColumn.wrap(rawColumn), x, z, cliffPalette());
    }

    private CliffFace.Palette cliffPalette() {
        return switch (profile) {
            case JUNGLE, SPARSE_JUNGLE -> CliffFace.Palette.of(ObjectRegistry.LATERIT.get().defaultBlockState(), ObjectRegistry.LATERIT.get().defaultBlockState(), ObjectRegistry.MOSSY_COBBLED_LATERIT.get().defaultBlockState());
            case JUNGLE_RIVER, SWAMP -> null;
        };
    }

    private void generateSurface(BiomeManager biomeManager, BlockColumn rawColumn, RandomSource random, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        BlockColumn column = SupportedColumn.wrap(rawColumn);
        int localX = x & 15;
        int localZ = z & 15;
        int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
        int floorY = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ);
        int westX = localX > 0 ? localX - 1 : localX;
        int eastX = localX < 15 ? localX + 1 : localX;
        int northZ = localZ > 0 ? localZ - 1 : localZ;
        int southZ = localZ < 15 ? localZ + 1 : localZ;
        int heightNorth = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, northZ);
        int heightSouth = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, southZ);
        int heightWest = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, westX, localZ);
        int heightEast = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, eastX, localZ);
        int slope = Math.max(Math.max(Math.abs(topY - heightNorth), Math.abs(topY - heightSouth)), Math.max(Math.abs(topY - heightWest), Math.abs(topY - heightEast)));
        int rise = SurfaceSlope.rise(chunk, localX, localZ);

        if (profile == Profile.SWAMP) {
            for (int d = 0; d <= 3 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) {
                    return;
                }
            }

            float baseNoise = smoothNoise(x + 17, z - 29, 0.032f);
            float bandNoise = smoothNoise(x - 41, z + 63, 0.085f);
            float dryness = saturate((baseNoise - 0.40f) / 0.40f);
            float band = saturate((bandNoise - 0.35f) / 0.45f);
            boolean isSteep = slope >= 4;

            int y = topY;
            if (!isSteep && SurfaceSlope.paint(column, x, y, z, rise, SWAMP_SLOPE)) {
                return;
            }
            if (isSteep) {
                column.setBlock(y, band < 0.35f ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.MUD.defaultBlockState());
                if (y - 1 >= 0) {
                    column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                }
            } else if (dryness < 0.35f) {
                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            } else if (dryness < 0.7f) {
                if (band < 0.5f) {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.MUD.defaultBlockState());
                    if (y - 1 >= 0) {
                        column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    }
                }
            } else {
                column.setBlock(y, Blocks.MUD.defaultBlockState());
                if (y - 1 >= 0) {
                    column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                }
            }

            return;
        }


        if (profile == Profile.SPARSE_JUNGLE) {
            for (int d = 0; d <= 3 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) {
                    return;
                }
            }

            float baseNoise = smoothNoise(x + 17, z - 29, 0.032f);
            float bandNoise = smoothNoise(x - 41, z + 63, 0.085f);
            float dryness = saturate((baseNoise - 0.40f) / 0.40f);
            float band = saturate((bandNoise - 0.35f) / 0.45f);
            boolean isSteep = slope >= 4;

            int y = topY;
            if (!isSteep && SurfaceSlope.paint(column, x, y, z, rise, SPARSE_JUNGLE_SLOPE)) {
                lateritSubsoil(chunk, column, localX, localZ, topY);
                return;
            }
            if (isSteep) {
                if (band < 0.55f) {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                }
                if (y - 1 >= 0) {
                    column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                }
            } else if (dryness < 0.35f) {
                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            } else if (dryness < 0.7f) {
                if (band < 0.5f) {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                    if (y - 1 >= 0) {
                        column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    }
                }
            } else {
                if (band < 0.5f) {
                    column.setBlock(y, Blocks.MUD.defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                }
                if (y - 1 >= 0) {
                    column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                }
            }

            lateritSubsoil(chunk, column, localX, localZ, topY);
            return;
        }

        if (profile == Profile.JUNGLE) {
            for (int d = 0; d <= 4 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) {
                    return;
                }
            }

            float maskLow = smoothNoise(x - 113, z + 271, 0.018f);
            float maskHigh = smoothNoise(x + 31, z - 47, 0.045f);
            float detail = smoothNoise(x, z, 0.095f);

            float bandBase = saturate((maskLow - 0.50f) / 0.28f);
            float bandDetail = saturate((maskHigh - 0.40f) / 0.35f);
            float wetFactor = bandBase * 0.65f + bandDetail * 0.35f;
            wetFactor *= saturate((detail - 0.35f) / 0.40f);

            boolean isSteep = slope >= 3;
            boolean isFoot = isSteep && topY <= seaLevel + 2;

            int y = topY;
            if (!isSteep && SurfaceSlope.paint(column, x, y, z, rise, JUNGLE_SLOPE)) {
                lateritSubsoil(chunk, column, localX, localZ, topY);
                return;
            }
            if (isSteep) {
                if (isFoot) {
                    float footNoise = smoothNoise(x, z, 0.12f);
                    if (footNoise < 0.5f) {
                        column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                    } else {
                        column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                    }
                } else {
                    column.setBlock(y, ObjectRegistry.LATERIT.get().defaultBlockState());
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) {
                        column.setBlock(y - 1, ObjectRegistry.LATERIT.get().defaultBlockState());
                    }
                }
            } else if (wetFactor <= 0.18f) {
                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            } else if (wetFactor <= 0.45f) {
                column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                if (y - 1 >= 0) {
                    column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                }
            } else if (wetFactor <= 0.78f) {
                column.setBlock(y, Blocks.MOSS_BLOCK.defaultBlockState());
                if (y - 1 >= 0) {
                    column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                }
            } else {
                column.setBlock(y, Blocks.MUD.defaultBlockState());
                if (y - 1 >= 0) {
                    column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                }
            }

            if (wetFactor > 0.72f && slope <= 2) {
                int chance = (x * 734287 + z * 912931) & 15;
                if (chance < 7) {
                    int depthRange = 2 + chance % 6;
                    for (int d = 0; d < depthRange; d++) {
                        int marshY = topY - d;
                        if (marshY < floorY) {
                            break;
                        }
                        if (!(column.getBlock(marshY).is(Blocks.MUD)
                                || column.getBlock(marshY).is(Blocks.DIRT)
                                || column.getBlock(marshY).is(Blocks.COARSE_DIRT)
                                || column.getBlock(marshY).is(Blocks.GRASS_BLOCK)
                                || column.getBlock(marshY).is(Blocks.MOSS_BLOCK)
                                || column.getBlock(marshY).is(ObjectRegistry.MARSH_BLOCK.get()))) {
                            break;
                        }
                        column.setBlock(marshY, ObjectRegistry.MARSH_BLOCK.get().defaultBlockState());
                    }
                }
            }

            lateritSubsoil(chunk, column, localX, localZ, topY);

            return;
        }

        int waterTop = topY;
        while (waterTop > floorY && column.getBlock(waterTop).getFluidState().is(FluidTags.WATER)) {
            waterTop--;
        }
        boolean hasWater = waterTop < topY && column.getBlock(waterTop + 1).getFluidState().is(FluidTags.WATER);
        int ramp = Math.max(1, Math.min(4, slope / 2));

        if (topY <= floorY) {
            return;
        }

        float noise = smoothNoise(x, z, 0.08f);
        boolean isSteepRiver = slope >= 3;
        boolean isShore = hasWater && topY <= seaLevel + ramp;

        int depth = 0;
        for (int y = topY; y >= floorY; y--) {
            if (column.getBlock(y).isAir()) {
                if (depth > 0) {
                    break;
                }
                continue;
            }

            if (column.getBlock(y).is(Blocks.WATER)) {
                depth = 0;
                continue;
            }

            if (depth == 0) {
                if (isShore) {
                    if (isSteepRiver) {
                        column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                    } else {
                        column.setBlock(y, Blocks.MUD.defaultBlockState());
                    }
                } else {
                    if (isSteepRiver) {
                        column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                    } else {
                        if (noise > 0.6f) {
                            column.setBlock(y, Blocks.MOSS_BLOCK.defaultBlockState());
                        } else if (noise < 0.3f) {
                            column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                        } else {
                            column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                        }
                    }
                }
            } else if (depth < 3) {
                column.setBlock(y, Blocks.DIRT.defaultBlockState());
            } else {
                break;
            }

            depth++;
        }
    }

    private void lateritSubsoil(ChunkAccess chunk, BlockColumn column, int localX, int localZ, int topY) {
        int lowest = Math.min(
                Math.min(neighborHeight(chunk, localX - 1, localZ, topY - 8), neighborHeight(chunk, localX + 1, localZ, topY - 8)),
                Math.min(neighborHeight(chunk, localX, localZ - 1, topY - 8), neighborHeight(chunk, localX, localZ + 1, topY - 8)));
        int bottom = Math.min(topY - 4, lowest - 1);
        int worldX = chunk.getPos().getMinBlockX() + localX;
        int worldZ = chunk.getPos().getMinBlockZ() + localZ;
        boolean band = smoothNoise(worldX - 59, worldZ + 83, 0.05f) > 0.68f;
        BlockState fill = band ? ObjectRegistry.LATERIT.get().defaultBlockState() : Blocks.DIRT.defaultBlockState();
        for (int y = topY - 1; y >= bottom && y >= 0; y--) {
            BlockState state = column.getBlock(y);
            if (state.isAir()) break;
            if (state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.GRAVEL) || state.is(Blocks.MUD)
                    || state.is(Blocks.STONE) || state.is(Blocks.TUFF) || state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE) || state.is(Blocks.GRANITE)) {
                column.setBlock(y, fill);
            }
        }
    }

    private int neighborHeight(ChunkAccess chunk, int localX, int localZ, int fallback) {
        if (localX < 0 || localX > 15 || localZ < 0 || localZ > 15) return fallback;
        return chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
    }

    private float smoothNoise(int x, int z, float scale) {
        return SurfaceNoise.smooth(x, z, scale);
    }

    private float saturate(float value) {
        if (value < 0.0f) {
            return 0.0f;
        }
        return Math.min(value, 1.0f);
    }

    private float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static void registerSurfaceRules() {
        BiomeSurfaces.add("jungle", Biomes.JUNGLE, new WetSurfaceBuilder(Profile.JUNGLE));
        BiomeSurfaces.add("sparse_jungle", Biomes.SPARSE_JUNGLE, new WetSurfaceBuilder(Profile.SPARSE_JUNGLE));
        BiomeSurfaces.add("jungle_river", BloomingNatureBiomeKeys.JUNGLE_RIVER, new WetSurfaceBuilder(Profile.JUNGLE_RIVER));
        BiomeSurfaces.add("swamp", Biomes.SWAMP, new WetSurfaceBuilder(Profile.JUNGLE_RIVER));
        BiomeSurfaces.add("marshland_river", BloomingNatureBiomeKeys.MARSHLAND, new WetSurfaceBuilder(Profile.JUNGLE_RIVER));
        BiomeSurfaces.add("marshland_sparse", BloomingNatureBiomeKeys.MARSHLAND, new WetSurfaceBuilder(Profile.SWAMP));
    }
}