package net.satisfy.bloomingnature.core.world.feature.configured.tree;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.jetbrains.annotations.Nullable;

public record TreeShape(float crownShift, int radiusDelta, float density, float taper, @Nullable Direction heavySide, @Nullable Direction lean, float leanAt, @Nullable Direction secondTop) {
    public static final TreeShape NEUTRAL = new TreeShape(0.0F, 0, 1.0F, 1.0F, null, null, 1.0F, null);
    private static final ThreadLocal<TreeShape> CURRENT = ThreadLocal.withInitial(() -> NEUTRAL);

    public static TreeShape roll(RandomSource random) {
        int delta = random.nextInt(4) == 0 ? -1 : random.nextInt(3) == 0 ? 1 : 0;
        Direction heavySide = random.nextInt(3) == 0 ? Direction.Plane.HORIZONTAL.getRandomDirection(random) : null;
        Direction lean = random.nextInt(5) == 0 ? Direction.Plane.HORIZONTAL.getRandomDirection(random) : null;
        Direction secondTop = random.nextInt(12) == 0 ? Direction.Plane.HORIZONTAL.getRandomDirection(random) : null;
        TreeShape shape = new TreeShape((random.nextFloat() - 0.5F) * 0.3F, delta, 0.7F + random.nextFloat() * 0.6F, 0.75F + random.nextFloat() * 0.5F, heavySide, lean, 0.55F + random.nextFloat() * 0.2F, secondTop);
        CURRENT.set(shape);
        return shape;
    }

    public static TreeShape current() {
        return CURRENT.get();
    }

    public int radius(int base, int min, int max) {
        return Mth.clamp(base + radiusDelta, min, max);
    }

    public float crown(float base) {
        return Mth.clamp(base + crownShift, 0.05F, 0.9F);
    }

    public float curve(float progress) {
        return (float) Math.pow(Mth.clamp(progress, 0.0F, 1.0F), taper);
    }

    public boolean chance(RandomSource random, float base) {
        return random.nextFloat() < base * density;
    }

    public int sideLength(Direction direction, int length, int min, int max) {
        if (heavySide == null) {
            return length;
        }
        if (direction == heavySide) {
            return Math.min(max, length + 1);
        }
        if (direction == heavySide.getOpposite()) {
            return Math.max(min, length - 1);
        }
        return length;
    }

    public int leanY(int height) {
        return lean == null ? Integer.MAX_VALUE : Math.round(height * leanAt);
    }

    public BlockPos column(BlockPos base, int y, int height) {
        BlockPos pos = base.above(y);
        return y >= leanY(height) ? pos.relative(lean) : pos;
    }
}
