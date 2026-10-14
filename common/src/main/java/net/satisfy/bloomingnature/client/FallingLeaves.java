package net.satisfy.bloomingnature.client;

import dev.architectury.event.events.client.ClientTickEvent;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.client.particle.FallingLeafParticle;
import net.satisfy.bloomingnature.platform.PlatformHelper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

public final class FallingLeaves {
    public static final TagKey<Block> DROPS_LEAVES = TagKey.create(Registries.BLOCK, BloomingNature.identifier("drops_falling_leaves"));
    public static final TagKey<Block> DROPS_NEEDLES = TagKey.create(Registries.BLOCK, BloomingNature.identifier("drops_falling_needles"));
    private static final Map<SpriteContents, Integer> TEXTURE_COLORS = new WeakHashMap<>();
    private static final int RANGE = 20;
    private static final int VERTICAL_RANGE = 14;
    private static final int SAMPLES = 500;
    private static final float BASE_CHANCE = 0.2F;
    private static boolean warned;

    private FallingLeaves() {
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(FallingLeaves::tick);
    }

    private static void tick(Minecraft minecraft) {
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        Wind.tick(level);
        if (!PlatformHelper.enableFallingLeaves()) {
            return;
        }
        SpriteSet leafSprites = FallingLeafParticle.Provider.sprites(false);
        SpriteSet needleSprites = FallingLeafParticle.Provider.sprites(true);
        if (leafSprites == null || needleSprites == null) {
            if (!warned) {
                warned = true;
                BloomingNature.LOGGER.warn("Falling leaf particle provider was never created, falling leaves are disabled");
            }
            return;
        }
        RandomSource random = level.random;
        float gust = Wind.strength();
        float chance = BASE_CHANCE * (0.5F + gust * 0.5F) * PlatformHelper.fallingLeavesDensity() / 100.0F;
        BlockPos center = minecraft.player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos below = new BlockPos.MutableBlockPos();
        for (int i = 0; i < SAMPLES; i++) {
            pos.set(center.getX() + random.nextInt(RANGE * 2 + 1) - RANGE, center.getY() + random.nextInt(VERTICAL_RANGE * 2 + 1) - VERTICAL_RANGE, center.getZ() + random.nextInt(RANGE * 2 + 1) - RANGE);
            BlockState state = level.getBlockState(pos);
            boolean needle = state.is(DROPS_NEEDLES);
            if (!needle && !state.is(DROPS_LEAVES) || state.hasProperty(LeavesBlock.PERSISTENT) && state.getValue(LeavesBlock.PERSISTENT) || !level.getBlockState(below.setWithOffset(pos, 0, -1, 0)).isAir() || random.nextFloat() >= chance) {
                continue;
            }
            float exposure = level.canSeeSky(below) ? 1.0F : 0.3F;
            FallingLeafParticle particle = new FallingLeafParticle(level, pos.getX() + 0.1D + random.nextDouble() * 0.8D, pos.getY() - 0.08D, pos.getZ() + 0.1D + random.nextDouble() * 0.8D, leafColor(minecraft, level, state, pos), exposure, needle);
            particle.pickSprite(needle ? needleSprites : leafSprites);
            minecraft.particleEngine.add(particle);
        }
    }

    private static int leafColor(Minecraft minecraft, ClientLevel level, BlockState state, BlockPos pos) {
        int texture = textureColor(minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(state).contents());
        int tint = minecraft.getBlockColors().getColor(state, level, pos, 0);
        if (tint == -1) {
            return texture;
        }
        int r = (texture >> 16 & 255) * (tint >> 16 & 255) / 255;
        int g = (texture >> 8 & 255) * (tint >> 8 & 255) / 255;
        int b = (texture & 255) * (tint & 255) / 255;
        return r << 16 | g << 8 | b;
    }

    private static int textureColor(SpriteContents contents) {
        return TEXTURE_COLORS.computeIfAbsent(contents, FallingLeaves::averageColor);
    }

    private static int averageColor(SpriteContents contents) {
        ResourceLocation name = contents.name();
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "textures/" + name.getPath() + ".png");
        Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(file);
        if (resource.isEmpty()) {
            return 0xFFFFFF;
        }
        try (InputStream stream = resource.get().open(); NativeImage image = NativeImage.read(stream)) {
            long r = 0;
            long g = 0;
            long b = 0;
            long count = 0;
            int width = Math.min(image.getWidth(), contents.width());
            int height = Math.min(image.getHeight(), contents.height());
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int pixel = image.getPixelRGBA(x, y);
                    if (FastColor.ABGR32.alpha(pixel) < 128) {
                        continue;
                    }
                    r += FastColor.ABGR32.red(pixel);
                    g += FastColor.ABGR32.green(pixel);
                    b += FastColor.ABGR32.blue(pixel);
                    count++;
                }
            }
            if (count == 0) {
                return 0xFFFFFF;
            }
            return (int) (r / count) << 16 | (int) (g / count) << 8 | (int) (b / count);
        } catch (IOException e) {
            return 0xFFFFFF;
        }
    }
}
