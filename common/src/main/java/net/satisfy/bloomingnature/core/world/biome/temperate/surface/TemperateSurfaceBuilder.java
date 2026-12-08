package net.satisfy.bloomingnature.core.world.biome.temperate.surface;

import net.satisfy.bloomingnature.core.world.biome.CliffFace;
import net.satisfy.bloomingnature.core.world.biome.SupportedColumn;
import net.satisfy.bloomingnature.core.world.biome.SurfaceNoise;
import net.satisfy.bloomingnature.core.world.biome.SurfaceSlope;
import com.terraformersmc.biolith.api.surface.BiolithSurfaceBuilder;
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

public final class TemperateSurfaceBuilder extends BiolithSurfaceBuilder {
    public enum Profile {RIVER, FOREST, PLAINS, BIRCH_FOREST, OLD_GROWTH_BIRCH_FOREST, STONY_SHORE, DARK_FOREST}

    private static final SurfaceSlope.Cover FOREST_SLOPE = SurfaceSlope.Cover.of(0.4f, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.PODZOL}, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.ROOTED_DIRT});
    private static final SurfaceSlope.Cover BIRCH_FOREST_SLOPE = SurfaceSlope.Cover.of(0.4f, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT}, new Block[]{Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.ROOTED_DIRT});
    private static final SurfaceSlope.Cover OLD_GROWTH_BIRCH_FOREST_SLOPE = SurfaceSlope.Cover.of(0.35f, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.ROOTED_DIRT, Blocks.PACKED_MUD}, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.PACKED_MUD, Blocks.GRAVEL, Blocks.ROOTED_DIRT});
    private static final SurfaceSlope.Cover DARK_FOREST_SLOPE = SurfaceSlope.Cover.of(0.4f, new Block[]{Blocks.PODZOL, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.ROOTED_DIRT}, new Block[]{Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.GRAVEL, Blocks.ROOTED_DIRT});
    private static final SurfaceSlope.Cover PLAINS_SLOPE = SurfaceSlope.Cover.of(0.5f, new Block[]{Blocks.COARSE_DIRT, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT}, new Block[]{Blocks.COARSE_DIRT, Blocks.GRAVEL, Blocks.COARSE_DIRT});

    private final Profile profile;

    public TemperateSurfaceBuilder(Profile profile) {
        this.profile = profile;
    }

    @Override
    public void generate(BiomeManager biomeManager, BlockColumn rawColumn, RandomSource random, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        generateSurface(biomeManager, rawColumn, random, chunk, biome, x, z, vHeight, seaLevel);
        CliffFace.paint(chunk, SupportedColumn.wrap(rawColumn), x, z, cliffPalette());
    }

    private CliffFace.Palette cliffPalette() {
        return switch (profile) {
            case RIVER -> null;
            case STONY_SHORE -> CliffFace.Palette.of(Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState());
            case FOREST, PLAINS, BIRCH_FOREST, OLD_GROWTH_BIRCH_FOREST, DARK_FOREST -> CliffFace.Palette.of(Blocks.STONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        };
    }

    private void generateSurface(BiomeManager biomeManager, BlockColumn rawColumn, RandomSource random, ChunkAccess chunk, Biome biome, int x, int z, int vHeight, int seaLevel) {
        BlockColumn column = SupportedColumn.wrap(rawColumn);
        int localX = x & 15;
        int localZ = z & 15;
        int topY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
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

        if (profile == Profile.FOREST) {
            for (int d = 0; d <= 4 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) return;
            }

            float soilNoise = smoothNoise(x, z, 0.1f);
            float mossNoise = smoothNoise(x + 17, z - 43, 0.15f);
            float podzolNoise = smoothNoise(x - 23, z + 61, 0.09f);

            for (int y = 0; y <= topY; y++) {
                if (y != topY) continue;
                BlockState state = column.getBlock(y);

                if (slope >= 3 && state.is(Blocks.STONE)) {
                    column.setBlock(y, smoothNoise(x + 211, z - 97, 0.09f) > 0.68f ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    continue;
                }

                if (SurfaceSlope.paint(column, x, y, z, rise, FOREST_SLOPE)) continue;

                if (soilNoise > 0.9f) {
                    column.setBlock(y, Blocks.MOSS_BLOCK.defaultBlockState());
                    continue;
                }
                if (podzolNoise > 0.8f) {
                    column.setBlock(y, Blocks.PODZOL.defaultBlockState());
                    continue;
                }
                if (soilNoise > 0.7f) {
                    column.setBlock(y, Blocks.ROOTED_DIRT.defaultBlockState());
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    continue;
                }
                if (mossNoise < 0.25f && slope >= 3) {
                    column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                    continue;
                }

                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            }
            return;
        }

        if (profile == Profile.BIRCH_FOREST) {
            for (int d = 0; d <= 4 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) return;
            }

            float soilNoise = smoothNoise(x, z, 0.04f);
            float lightSoilNoise = smoothNoise(x + 31, z - 17, 0.05f);

            for (int y = 0; y <= topY; y++) {
                if (y != topY) continue;
                BlockState state = column.getBlock(y);

                if (slope >= 3 && state.is(Blocks.STONE)) {
                    column.setBlock(y, smoothNoise(x + 211, z - 97, 0.09f) > 0.68f ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    continue;
                }

                if (SurfaceSlope.paint(column, x, y, z, rise, BIRCH_FOREST_SLOPE)) continue;

                if (soilNoise > 0.82f) {
                    column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    continue;
                }

                if (lightSoilNoise > 0.75f) {
                    column.setBlock(y, Blocks.ROOTED_DIRT.defaultBlockState());
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    continue;
                }

                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            }
            return;
        }

        if (profile == Profile.OLD_GROWTH_BIRCH_FOREST) {
            for (int d = 0; d <= 4 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) return;
            }

            int period = 10;
            int bandA = Math.floorMod((x >> 1) + (z >> 1) * 2, period);
            int bandB = Math.floorMod(((x + z) >> 1), period);
            int bandC = Math.floorMod(((x - z) >> 1), period);
            boolean longBand = bandA <= 2 || bandB <= 1 || bandC <= 1;

            float gate = smoothNoise(x - 37, z + 19, 0.030f);
            float breakUp = smoothNoise(x + 11, z - 23, 0.085f);
            float packedMudNoise = smoothNoise(x - 7, z + 5, 0.050f);
            float patchAmplify = smoothNoise(x + 83, z - 41, 0.028f);
            boolean enabled = gate > 0.76f && breakUp > 0.34f;

            for (int y = 0; y <= topY; y++) {
                if (y != topY) continue;

                if (SurfaceSlope.paint(column, x, y, z, rise, OLD_GROWTH_BIRCH_FOREST_SLOPE)) continue;

                boolean inPatch = (longBand && enabled && packedMudNoise + patchAmplify * 0.5f > 0.64f) || packedMudNoise > 0.88f;

                if (inPatch) {
                    int mix = mixIndex(x, y, z);
                    if (packedMudNoise > 0.76f && mix >= 65) {
                        column.setBlock(y, Blocks.PACKED_MUD.defaultBlockState());
                        if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    } else if (mix < 72) {
                        column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                        if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    } else {
                        column.setBlock(y, Blocks.ROOTED_DIRT.defaultBlockState());
                        if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    }
                    continue;
                }

                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            }
            return;
        }

        if (profile == Profile.STONY_SHORE) {
            int bedrockY = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ);
            int topSurfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);
            int waterTopY = topSurfaceY;
            while (waterTopY > bedrockY && column.getBlock(waterTopY).getFluidState().is(FluidTags.WATER)) waterTopY--;
            boolean hasWater = waterTopY < topSurfaceY && column.getBlock(waterTopY + 1).getFluidState().is(FluidTags.WATER);

            int underwaterTop = hasWater ? Math.min(waterTopY, bedrockY + 3) : bedrockY - 1;
            int landTopY = hasWater ? waterTopY : topSurfaceY;

            float soilMask = smoothNoise(x - 21, z + 7, 0.035f);
            float soilDetail = smoothNoise(x + 9, z - 13, 0.11f);
            boolean sparseSoil = soilMask > 0.83f && soilDetail > 0.56f;

            for (int y = bedrockY; y <= underwaterTop; y++) {
                BlockState state = column.getBlock(y);
                boolean belowWater = column.getBlock(y + 1).getFluidState().is(FluidTags.WATER) || column.getBlock(y).getFluidState().is(FluidTags.WATER);
                boolean replaceable = state.is(Blocks.STONE) || state.is(Blocks.DIRT) || state.is(Blocks.GRAVEL) || state.is(Blocks.SAND) || state.is(Blocks.CLAY);
                if (!belowWater || !replaceable) continue;
                int mix = mixIndex(x, y, z);
                if (mix < 40) {
                    column.setBlock(y, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                } else if (mix < 52) {
                    column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.STONE.defaultBlockState());
                }
            }

            for (int y = 0; y <= landTopY; y++) {
                if (y != landTopY) continue;

                if (slope >= 3) {
                    int mix = mixIndex(x, y, z);
                    if (mix < 8) column.setBlock(y, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                    else if (mix < 30) column.setBlock(y, Blocks.COBBLESTONE.defaultBlockState());
                    else column.setBlock(y, Blocks.STONE.defaultBlockState());
                    continue;
                }

                if (sparseSoil) {
                    int soilMix = mixIndex(x, y, z);
                    if (soilMix < 65) {
                        column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                        if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    } else {
                        column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                    }
                    continue;
                }

                int surfaceMix = mixIndex(x, y, z);
                if (surfaceMix < 6) column.setBlock(y, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                else if (surfaceMix < 26) column.setBlock(y, Blocks.COBBLESTONE.defaultBlockState());
                else if (surfaceMix < 34) column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                else column.setBlock(y, Blocks.STONE.defaultBlockState());
            }
            return;
        }

        if (profile == Profile.RIVER) {
            int bedrockY = chunk.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, localX, localZ);
            int topSurfaceY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, localX, localZ);

            int waterTopY = topSurfaceY;
            while (waterTopY > bedrockY && column.getBlock(waterTopY).getFluidState().is(FluidTags.WATER)) {
                waterTopY--;
            }

            boolean hasWater = waterTopY < topSurfaceY
                    && column.getBlock(waterTopY + 1).getFluidState().is(FluidTags.WATER);

            int maxDepth = hasWater ? 3 : 0;

            float bedNoise = smoothNoise(x, z, 0.11f);
            float pocketNoise = smoothNoise(x + 41, z - 33, 0.12f);

            int waterFloorY = hasWater ? bedrockY : topSurfaceY;
            int underwaterTop = hasWater ? Math.min(waterTopY - 1, bedrockY + maxDepth) : bedrockY - 1;

            for (int y = waterFloorY; y <= underwaterTop; y++) {
                BlockState state = column.getBlock(y);

                boolean belowWater =
                        state.getFluidState().is(FluidTags.WATER)
                                || column.getBlock(y + 1).getFluidState().is(FluidTags.WATER);

                boolean replaceable =
                        state.is(Blocks.STONE)
                                || state.is(Blocks.DIRT)
                                || state.is(Blocks.GRAVEL)
                                || state.is(Blocks.SAND)
                                || state.is(Blocks.GRASS_BLOCK)
                                || state.is(Blocks.COARSE_DIRT);

                if (!replaceable || !belowWater) continue;
                if (y - 1 < 0 || column.getBlock(y - 1).isAir()) continue;

                boolean steep = slope >= 3;

                if (state.is(Blocks.STONE)) {
                    int chance = Math.floorMod(mixIndex(x, y, z), 100);
                    if (chance < 30) {
                        int mix = Math.floorMod(mixIndex(x, y + 11, z - 7), 100);
                        if (mix < 20) column.setBlock(y, ObjectRegistry.MOSSY_TRAVERTIN.get().defaultBlockState());
                        else if (mix < 60) column.setBlock(y, ObjectRegistry.TRAVERTIN.get().defaultBlockState());
                        else column.setBlock(y, ObjectRegistry.COBBLED_TRAVERTIN.get().defaultBlockState());
                    } else if (bedNoise > 0.75f && y <= bedrockY + 1) {
                        column.setBlock(y, Blocks.CLAY.defaultBlockState());
                    } else if (bedNoise > 0.70f && y <= bedrockY + 1) {
                        column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                    } else if (steep && bedNoise > 0.55f) {
                        column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                    }
                } else if (bedNoise > 0.75f && y <= bedrockY + 1) {
                    column.setBlock(y, Blocks.CLAY.defaultBlockState());
                } else if (bedNoise > 0.70f && y <= bedrockY + 1) {
                    column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                }

                if (column.getBlock(y).is(Blocks.SAND)) {
                    column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                }
            }

            int bankTopY = hasWater ? waterTopY : topSurfaceY;
            int bankStartY = Math.max(bedrockY, bankTopY - 2);
            int bankEndY = Math.min(topSurfaceY, bankTopY + 1);
            boolean warmBiome = biome.getBaseTemperature() > 0.8f;

            for (int y = bankStartY; y <= bankEndY; y++) {
                BlockState state = column.getBlock(y);

                boolean nearWater =
                        state.getFluidState().is(FluidTags.WATER)
                                || column.getBlock(y + 1).getFluidState().is(FluidTags.WATER);

                boolean replaceable =
                        state.is(Blocks.GRASS_BLOCK)
                                || state.is(Blocks.DIRT)
                                || state.is(Blocks.COARSE_DIRT)
                                || state.is(Blocks.GRAVEL)
                                || state.is(Blocks.SAND);

                if (!nearWater || !replaceable) continue;

                int choice = Math.floorMod(mixIndex(x, y, z), 100);

                if (warmBiome && choice < 6) {
                    column.setBlock(y, Blocks.SAND.defaultBlockState());
                } else if (choice < 58) {
                    column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                } else {
                    column.setBlock(y, Blocks.GRAVEL.defaultBlockState());
                }
            }

            if (!hasWater) {
                BlockState ground = column.getBlock(topSurfaceY);
                boolean groundOk =
                        ground.is(Blocks.GRASS_BLOCK)
                                || ground.is(Blocks.DIRT)
                                || ground.is(Blocks.SAND)
                                || ground.is(Blocks.GRAVEL);

                if (groundOk && pocketNoise > 0.82f && slope >= 2) {
                    column.setBlock(topSurfaceY, Blocks.GRAVEL.defaultBlockState());
                    if (topSurfaceY - 1 >= 0
                            && !column.getBlock(topSurfaceY - 1).getFluidState().is(FluidTags.WATER)) {
                        column.setBlock(topSurfaceY - 1, Blocks.DIRT.defaultBlockState());
                    }
                }
            }

            return;
        }

        if (profile == Profile.DARK_FOREST) {
            for (int d = 0; d <= 4 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) return;
            }

            float mudGate = smoothNoise(x - 31, z + 77, 0.030f);
            float mudShapeA = smoothNoise(x + 9, z - 13, 0.065f);
            float mudShapeB = smoothNoise(x - 47, z + 21, 0.055f);
            boolean mudEnabled = mudGate > 0.82f && (mudShapeA + mudShapeB) * 0.5f > 0.58f;

            float podzolNoise = smoothNoise(x + 33, z - 11, 0.045f);
            float darkSoilNoise = smoothNoise(x - 19, z + 27, 0.060f);
            float mycelNoise = smoothNoise(x + 61, z + 5, 0.045f);

            for (int y = 0; y <= topY; y++) {
                if (y != topY) continue;
                BlockState state = column.getBlock(y);

                if (slope >= 3 && state.is(Blocks.STONE)) {
                    column.setBlock(y, smoothNoise(x + 211, z - 97, 0.09f) > 0.68f ? Blocks.MOSSY_COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
                    continue;
                }

                if (SurfaceSlope.paint(column, x, y, z, rise, DARK_FOREST_SLOPE)) continue;

                if (mudEnabled) {
                    column.setBlock(y, Blocks.MUD.defaultBlockState());
                    int h = 1 + Math.floorMod(mixIndex(x, y, z), 3);
                    for (int d = 1; d <= 3; d++) {
                        if (y - d < 0) break;
                        int gate = mixIndex(x, y - d, z);
                        if (d <= h && gate > 18) {
                            column.setBlock(y - d, ObjectRegistry.MARSH_BLOCK.get().defaultBlockState());
                        } else {
                            column.setBlock(y - d, Blocks.DIRT.defaultBlockState());
                        }
                    }
                    continue;
                }

                if (podzolNoise > 0.78f) {
                    column.setBlock(y, Blocks.PODZOL.defaultBlockState());
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    continue;
                }

                if (darkSoilNoise > 0.72f) {
                    int soilMix = mixIndex(x, y, z);
                    if (soilMix < 60) {
                        column.setBlock(y, Blocks.PODZOL.defaultBlockState());
                    } else {
                        column.setBlock(y, Blocks.ROOTED_DIRT.defaultBlockState());
                    }
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    continue;
                }

                if (mycelNoise > 0.88f) {
                    column.setBlock(y, Blocks.MYCELIUM.defaultBlockState());
                    continue;
                }

                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            }
            return;
        }

        if (profile == Profile.PLAINS) {
            for (int d = 0; d <= 4 && topY - d >= 0; d++) {
                if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) return;
            }

            float mask = smoothNoise(x - 113, z + 271, 0.02f);
            float n1 = smoothNoise(x, z, 0.04f);
            float warpA = smoothNoise(x - 113, z + 271, 0.03f) * 6.0f;
            float warpB = smoothNoise(x + 47, z - 31, 0.07f) * 2.5f;
            float patchNoise = smoothNoise(x + (int) warpA, z + (int) warpB, 0.028f);
            float detailNoise = smoothNoise(x, z, 0.045f);
            boolean inPatch = patchNoise > 0.74f && detailNoise > 0.45f;

            for (int y = 0; y <= topY; y++) {
                if (y != topY) continue;

                if (SurfaceSlope.paint(column, x, y, z, rise, PLAINS_SLOPE)) continue;

                if (inPatch) {
                    int mix = mixIndex(x, y, z);
                    if (mix < 90) {
                        column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                        if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    } else {
                        column.setBlock(y, Blocks.ROOTED_DIRT.defaultBlockState());
                        if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    }
                    continue;
                }

                if (mask <= 0.70f) {
                    column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
                    continue;
                }

                if (n1 > 0.85f) {
                    column.setBlock(y, Blocks.ROOTED_DIRT.defaultBlockState());
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    continue;
                }

                if (n1 > 0.70f) {
                    column.setBlock(y, Blocks.COARSE_DIRT.defaultBlockState());
                    if (y - 1 >= 0 && !column.getBlock(y - 1).isAir()) column.setBlock(y - 1, Blocks.DIRT.defaultBlockState());
                    continue;
                }

                column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
            }
            return;
        }

        for (int d = 0; d <= 4 && topY - d >= 0; d++) {
            if (column.getBlock(topY - d).getFluidState().is(FluidTags.WATER)) {
                return;
            }
        }

        for (int y = 0; y <= topY; y++) {
            if (y != topY) continue;
            column.setBlock(y, Blocks.GRASS_BLOCK.defaultBlockState());
        }
    }

    private int mixIndex(int x, int y, int z) {
        return SurfaceNoise.patchIndex(x, y, z);
    }

    private float smoothNoise(int x, int z, float scale) {
        return SurfaceNoise.smooth(x, z, scale);
    }

    private float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public static void registerSurfaceRules() {
        BiomeSurfaces.add("river", Biomes.RIVER, new TemperateSurfaceBuilder(Profile.RIVER));
        BiomeSurfaces.add("forest", Biomes.FOREST, new TemperateSurfaceBuilder(Profile.FOREST));
        BiomeSurfaces.add("plains", Biomes.PLAINS, new TemperateSurfaceBuilder(Profile.PLAINS));
        BiomeSurfaces.add("sunflower_plains", Biomes.SUNFLOWER_PLAINS, new TemperateSurfaceBuilder(Profile.PLAINS));
        BiomeSurfaces.add("birch_forest", Biomes.BIRCH_FOREST, new TemperateSurfaceBuilder(Profile.BIRCH_FOREST));
        BiomeSurfaces.add("old_growth_birch_forest", Biomes.OLD_GROWTH_BIRCH_FOREST, new TemperateSurfaceBuilder(Profile.OLD_GROWTH_BIRCH_FOREST));
        BiomeSurfaces.add("stony_shore", Biomes.STONY_SHORE, new TemperateSurfaceBuilder(Profile.STONY_SHORE));
        BiomeSurfaces.add("dark_forest", Biomes.DARK_FOREST, new TemperateSurfaceBuilder(Profile.DARK_FOREST));
        BiomeSurfaces.add("aspen_forest", BloomingNatureBiomeKeys.ASPEN_FOREST, new TemperateSurfaceBuilder(Profile.OLD_GROWTH_BIRCH_FOREST));
    }
}