package xenoworld.client;

import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;
import xenoworld.Xeno;

/**
 * Biome colour gradients on the greyscale ground and foliage blocks. Each biome has two stops in its JSON: grass_color (A)
 * and foliage_color (B), both blended across biome borders by vanilla (that blend gives the ecotone). Within a biome, A and B
 * mix through smooth patch noise (drifts of colour instead of one flat tint), and value follows height: lowland and cave floors
 * darken and go wetter, ridges lighten and desaturate toward the air (atmospheric perspective). Glow blocks stay untinted:
 * they are the 10% accent.
 */
public final class XenoTint {
    private XenoTint() {}

    static final int ITEM_GROUND = 0x7A58A8, ITEM_LEAF = 0x5E4A9A;

    public static void init() {
        ColorProviderRegistry.BLOCK.register((s, l, p, i) -> tint(l, p, true), Xeno.VIOLET_MOSS);
        ColorProviderRegistry.BLOCK.register((s, l, p, i) -> tint(l, p, false), Xeno.DUSKWOOD_LEAVES, Xeno.CRYSTAL_LEAVES, Xeno.LILAC_FERN, Xeno.SPIRAL_FERN);
        ColorProviderRegistry.ITEM.register((st, i) -> ITEM_GROUND, Xeno.VIOLET_MOSS);
        ColorProviderRegistry.ITEM.register((st, i) -> ITEM_LEAF, Xeno.DUSKWOOD_LEAVES, Xeno.CRYSTAL_LEAVES, Xeno.LILAC_FERN, Xeno.SPIRAL_FERN);
    }

    static int tint(BlockAndTintGetter l, BlockPos p, boolean ground) {
        if (l == null || p == null) return ground ? ITEM_GROUND : ITEM_LEAF;
        int a = BiomeColors.getAverageGrassColor(l, p), b = BiomeColors.getAverageFoliageColor(l, p);
        double n = 0.65 * noise(p.getX() / 28.0, p.getZ() / 28.0) + 0.35 * noise(p.getX() / 9.0 + 31, p.getZ() / 9.0 - 17);
        float t = (float) Mth.smoothstep(Mth.clamp((n - 0.25) / 0.5, 0, 1));
        int c = ground ? mix(a, b, t * 0.8f) : mix(b, a, t * 0.45f); // ground leans A with B drifts, foliage leans B
        float h = Mth.clamp((p.getY() - 64) / 56f, -1, 1);
        float v = 1 + 0.16f * h + 0.05f * (hash(p.getX(), p.getY(), p.getZ()) - 0.5f); // height value ramp plus per-block grain
        float sat = h > 0 ? 1 - 0.3f * h : 1; // high ground fades toward grey air
        return shade(c, v, sat);
    }

    static int mix(int x, int y, float t) {
        int r = (int) Mth.lerp(t, x >> 16 & 255, y >> 16 & 255), g = (int) Mth.lerp(t, x >> 8 & 255, y >> 8 & 255), b = (int) Mth.lerp(t, x & 255, y & 255);
        return r << 16 | g << 8 | b;
    }

    static int shade(int c, float v, float sat) {
        float r = (c >> 16 & 255), g = (c >> 8 & 255), b = (c & 255), y = 0.3f * r + 0.59f * g + 0.11f * b;
        r = (y + (r - y) * sat) * v; g = (y + (g - y) * sat) * v; b = (y + (b - y) * sat) * v;
        return (int) Mth.clamp(r, 0, 255) << 16 | (int) Mth.clamp(g, 0, 255) << 8 | (int) Mth.clamp(b, 0, 255);
    }

    static float hash(int x, int y, int z) {
        long h = (long) x * 0x2545F491L ^ (long) y * 0x9E3779B9L ^ (long) z * 0x6C8E9CF5L;
        h = (h ^ h >>> 29) * 0xBF58476D1CE4E5B9L;
        return ((h ^ h >>> 32) & 0xFFFFFF) / (float) 0xFFFFFF;
    }

    static double noise(double x, double z) { // smooth value noise, 0..1
        int x0 = Mth.floor(x), z0 = Mth.floor(z);
        double fx = Mth.smoothstep(x - x0), fz = Mth.smoothstep(z - z0);
        return Mth.lerp(fz, Mth.lerp(fx, hash(x0, 0, z0), hash(x0 + 1, 0, z0)), Mth.lerp(fx, hash(x0, 0, z0 + 1), hash(x0 + 1, 0, z0 + 1)));
    }
}
