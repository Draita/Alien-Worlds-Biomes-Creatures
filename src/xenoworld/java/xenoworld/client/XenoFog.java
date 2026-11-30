package xenoworld.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;

/**
 * Per-biome fog (idea from Dreamworld's DeepAtmosphere): {start, end} as a fraction of render distance by day and
 * by night, eased between biomes. Nights pull the fog in and let it swell and recede slowly, for dread.
 */
public final class XenoFog {
    private XenoFog() {}

    // biome path -> {dayStart, dayEnd, nightStart, nightEnd, swell}; fractions of render distance
    static final Map<String, float[]> FOG = Map.of(
            "lantern_weald", new float[]{0.10f, 0.70f, 0.02f, 0.28f, 0.35f},     // violet haze, close dark woods at night
            "resonant_spires", new float[]{0.30f, 1.00f, 0.08f, 0.55f, 0.15f},   // clear: spires stand as far silhouettes
            "mirror_lakes", new float[]{0.00f, 0.32f, 0.00f, 0.14f, 0.45f},      // mist on black water, it breathes at night
            "glass_sea", new float[]{0.15f, 0.85f, 0.04f, 0.40f, 0.30f},         // open sea, closes in at night
            "glowroot_hollows", new float[]{0.00f, 0.30f, 0.00f, 0.30f, 0.25f}); // close cave murk
    static float s = 1, e = 1, w; // current eased start, end, xeno weight

    // fog colour scheme: biome -> {day, dusk, night, low mist, mist strength %}. Day is the 30% mid tone that frames the scene;
    // night keeps one dark anchor; dusk is a warm complement for the sunset minutes; mist is the light anchor that pools in
    // lowlands (below ~sea+28) and pulls the fog in there, so valleys and lakes read pale and soft and ridges read clear and dark.
    // Caves use one colour for everything (no sky).
    static final Map<String, int[]> COL = Map.of(
            "lantern_weald", new int[]{0x7C62B4, 0xA0609A, 0x1C1230, 0xB9A6E0, 45},   // plum haze, lilac valley mist
            "resonant_spires", new int[]{0x9C98B8, 0xB89AB8, 0x141222, 0xC8C8DC, 15}, // pale cold air: dark spires silhouette against it
            "mirror_lakes", new int[]{0xDDD6E6, 0xE0C8D0, 0x3A3448, 0xF0ECF4, 80},    // bone-white mist over black water
            "glass_sea", new int[]{0x50487A, 0x7A5A80, 0x100C1C, 0x6A7A9A, 30},       // dusky sea, teal-grey sea fog
            "glowroot_hollows", new int[]{0x2A1C44, 0x2A1C44, 0x2A1C44, 0x4A3070, 30}); // cave murk with violet glow haze
    static float cr, cg, cb, cw, low, mist; // eased colour, its weight, lowland factor, mist strength of current biome

    static int[] col(net.minecraft.client.multiplayer.ClientLevel lvl, Camera cam) {
        return lvl.getBiome(BlockPos.containing(cam.getPosition())).unwrapKey()
                .filter(k -> k.location().getNamespace().equals("xenoworld")).map(k -> COL.get(k.location().getPath())).orElse(null);
    }

    static float ch(int c, int sh) { return (c >> sh & 255) / 255f; }
    static int mix(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        return (int) (ch(a, 16) * 255 + (ch(b, 16) - ch(a, 16)) * 255 * t) << 16 | (int) (ch(a, 8) * 255 + (ch(b, 8) - ch(a, 8)) * 255 * t) << 8 | (int) (ch(a, 0) * 255 + (ch(b, 0) - ch(a, 0)) * 255 * t);
    }

    /** Fog/horizon colour for Xenoworld biomes, eased in over ~2 s; null leaves vanilla's. Called before the clear colour is set. */
    public static float[] color(Camera cam, net.minecraft.client.multiplayer.ClientLevel lvl, float pt, float vr, float vg, float vb) {
        var mc = Minecraft.getInstance();
        if (lvl == null || mc.player == null || cam.getFluidInCamera() != FogType.NONE || mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS)) return null;
        int[] c = col(lvl, cam);
        float k = 0.02f;
        if (c != null) {
            boolean cave = c[0] == c[2];
            float night = cave ? 0 : Math.min(1, lvl.getStarBrightness(pt) * 2);
            float dusk = cave ? 0 : Math.max(0, 1 - Math.abs((float) Math.cos(lvl.getTimeOfDay(pt) * Math.PI * 2)) * 3);
            float lw = cave ? 1 : Math.max(0, Math.min(1, 1 - ((float) cam.getPosition().y - 63) / 28));
            int t = mix(mix(c[0], c[2], night), c[1], dusk * 0.7f);
            t = mix(t, mix(c[3], c[2], night * 0.7f), c[4] / 100f * lw);                  // mist pools low; dimmer under the night sky
            t = mix(t, 0x000000, (lvl.getRainLevel(pt) * 0.25f + lvl.getThunderLevel(pt) * 0.2f) * (cave ? 0 : 1));
            cr += (ch(t, 16) - cr) * k; cg += (ch(t, 8) - cg) * k; cb += (ch(t, 0) - cb) * k;
            low += (lw - low) * k; mist += (c[4] / 100f - mist) * k;
        } else { low -= low * k; mist -= mist * k; }
        cw += ((c != null ? 1 : 0) - cw) * k;
        if (cw < 0.01f) return null;
        return new float[]{vr + (cr - vr) * cw, vg + (cg - vg) * cw, vb + (cb - vb) * cw};
    }

    public static void apply(Camera cam, FogRenderer.FogMode mode, float far, float pt) {
        var mc = Minecraft.getInstance();
        var lvl = mc.level;
        if (lvl == null || mc.player == null || cam.getFluidInCamera() != FogType.NONE
                || mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.hasEffect(MobEffects.DARKNESS)) return;
        if (mode == FogRenderer.FogMode.FOG_SKY) { // fog the sky the same way, so whatever lies past the mist (incl. chunks
            if (w < 0.01f) return;                 // Sodium culls beyond the fog end) melts into the mist colour, not the night sky
            float ve = RenderSystem.getShaderFogEnd(), ne = Math.max(10f, Math.min(ve, e * far));
            RenderSystem.setShaderFogStart(RenderSystem.getShaderFogStart() * (1 - w));
            RenderSystem.setShaderFogEnd(ve + (ne - ve) * w);
            return;
        }
        if (mode != FogRenderer.FogMode.FOG_TERRAIN) return;
        float[] f = lvl.getBiome(BlockPos.containing(cam.getPosition())).unwrapKey()
                .filter(k -> k.location().getNamespace().equals("xenoworld")).map(k -> FOG.get(k.location().getPath())).orElse(null);
        float night = Math.min(1, lvl.getStarBrightness(pt) * 2), t = (lvl.getGameTime() + pt) / 900f;
        float ts = 1, te = 1;
        if (f != null) {
            float swell = 1 - f[4] * night * (0.5f + 0.5f * (float) Math.sin(t) * (float) Math.sin(t * 0.37f + 1));
            ts = f[0] + (f[2] - f[0]) * night;
            te = (f[1] + (f[3] - f[1]) * night) * swell * (1 - 0.55f * mist * low); // lowland mist pulls the fog in
        }
        float k = 0.02f; // eases fog over ~2 s when crossing biomes
        s += (ts - s) * k; e += (te - e) * k; w += ((f != null ? 1 : 0) - w) * k;
        if (w < 0.01f) return;
        float vs = RenderSystem.getShaderFogStart(), ve = RenderSystem.getShaderFogEnd();
        float ne = Math.max(10f, Math.min(ve, e * far)), ns = Math.min(s * far, ne - 4);
        RenderSystem.setShaderFogStart(vs + (ns - vs) * w);
        RenderSystem.setShaderFogEnd(ve + (ne - ve) * w);
    }
}
