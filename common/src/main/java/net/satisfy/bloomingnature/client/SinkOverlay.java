package net.satisfy.bloomingnature.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.architectury.event.events.client.ClientTickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.bloomingnature.BloomingNature;
import net.satisfy.bloomingnature.core.registry.ObjectRegistry;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;

public final class SinkOverlay {
    private static final float FADE_IN = 0.25F;
    private static final float FADE_OUT = 0.1F;
    private static final int ROWS = 40;
    private static final int DARK_STEPS = 6;
    private static final float CENTER_LIGHT = 0.3F;

    private static float strength;
    private static float previousStrength;
    private static Kind kind = Kind.QUICKSAND;

    private SinkOverlay() {
    }

    public static void init() {
        ClientTickEvent.CLIENT_POST.register(SinkOverlay::tick);
    }

    private static void tick(Minecraft minecraft) {
        previousStrength = strength;
        Kind current = current(minecraft);
        if (current != null) {
            kind = current;
            strength = Math.min(1.0F, strength + FADE_IN);
        } else {
            strength = Math.max(0.0F, strength - FADE_OUT);
        }
    }

    private static @Nullable Kind current(Minecraft minecraft) {
        if (minecraft.level == null || minecraft.player == null || minecraft.player.isSpectator()) {
            return null;
        }
        BlockState state = minecraft.level.getBlockState(BlockPos.containing(minecraft.gameRenderer.getMainCamera().getPosition()));
        if (state.is(ObjectRegistry.QUICKSAND.get())) {
            return Kind.QUICKSAND;
        }
        if (state.is(ObjectRegistry.MARSH_BLOCK.get())) {
            return Kind.MARSH;
        }
        return null;
    }

    public static void render(GuiGraphics graphics, float partialTick) {
        float alpha = Mth.lerp(partialTick, previousStrength, strength);
        if (alpha <= 0.0F) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        int columns = Math.max(1, Math.round(ROWS * (float) width / height));
        ResourceLocation texture = kind.texture(columns);
        if (texture == null) {
            return;
        }
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        graphics.blit(texture, 0, 0, -90, 0.0F, 0.0F, width, height, width, height);
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static NativeImage build(NativeImage source, int columns, int seed) {
        int tile = source.getWidth();
        NativeImage image = new NativeImage(columns, ROWS, false);
        float half = ROWS / 2.0F;
        for (int y = 0; y < ROWS; y++) {
            for (int x = 0; x < columns; x++) {
                float edge = Math.min(Math.min(x + 0.5F, columns - x - 0.5F), Math.min(y + 0.5F, ROWS - y - 0.5F)) / half;
                float wobble = (noise(x, y, 6.0F, seed) - 0.5F) * 0.34F + (noise(x, y, 2.5F, seed + 7) - 0.5F) * 0.16F;
                float dark = Mth.clamp((edge + wobble - 0.1F) / 0.62F, 0.0F, 1.0F);
                dark = Math.round(dark * dark * (3.0F - 2.0F * dark) * DARK_STEPS) / (float) DARK_STEPS;
                float light = (1.0F - dark * (1.0F - CENTER_LIGHT)) * (0.82F + 0.18F * noise(x, y, 3.0F, seed + 13));
                int color = source.getPixelRGBA(x % tile, y % tile);
                int r = (int) ((color & 0xFF) * light);
                int g = (int) ((color >> 8 & 0xFF) * light);
                int b = (int) ((color >> 16 & 0xFF) * light);
                image.setPixelRGBA(x, y, 0xFF000000 | b << 16 | g << 8 | r);
            }
        }
        return image;
    }

    private static float noise(int x, int y, float scale, int seed) {
        float fx = x / scale;
        float fy = y / scale;
        int x0 = Mth.floor(fx);
        int y0 = Mth.floor(fy);
        float tx = fx - x0;
        float ty = fy - y0;
        tx = tx * tx * (3.0F - 2.0F * tx);
        ty = ty * ty * (3.0F - 2.0F * ty);
        float top = Mth.lerp(tx, hash(x0, y0, seed), hash(x0 + 1, y0, seed));
        float bottom = Mth.lerp(tx, hash(x0, y0 + 1, seed), hash(x0 + 1, y0 + 1, seed));
        return Mth.lerp(ty, top, bottom);
    }

    private static float hash(int x, int y, int seed) {
        int h = x * 374761393 + y * 668265263 + seed * 1442695041;
        h = (h ^ h >>> 13) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (float) 0xFFFFFF;
    }

    private enum Kind {
        QUICKSAND("quicksand", 11),
        MARSH("marsh", 23);

        private final ResourceLocation block;
        private final ResourceLocation id;
        private final int seed;
        private int columns = -1;
        private boolean failed;

        Kind(String name, int seed) {
            this.block = BloomingNature.identifier("textures/block/" + name + ".png");
            this.id = BloomingNature.identifier("sink_overlay/" + name);
            this.seed = seed;
        }

        private @Nullable ResourceLocation texture(int columns) {
            if (failed) {
                return null;
            }
            if (this.columns != columns) {
                Minecraft minecraft = Minecraft.getInstance();
                try (InputStream stream = minecraft.getResourceManager().open(block); NativeImage source = NativeImage.read(stream)) {
                    minecraft.getTextureManager().register(id, new DynamicTexture(build(source, columns, seed)));
                    this.columns = columns;
                } catch (Exception e) {
                    failed = true;
                    BloomingNature.LOGGER.warn("Could not build the sink overlay for {}", block, e);
                    return null;
                }
            }
            return id;
        }
    }
}
