package xenoworld;

import com.mojang.serialization.Codec;
import highlands.Landscape;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Top-layer re-skin: replaces vanilla grass, sand and exposed stone (top 4 blocks plus any cliff face down to the
 * lowest neighbour) with the biome's alien ground. Runs once per chunk, only in columns of its own biome.
 */
public class XenoGround extends Feature<XenoGround.Cfg> {
    public record Cfg(String biome) implements FeatureConfiguration {
        static final Codec<Cfg> CODEC = Codec.STRING.fieldOf("biome").xmap(Cfg::new, Cfg::biome).codec();
    }

    public XenoGround() { super(Cfg.CODEC); }

    static final BlockState UMBRAL = Xeno.UMBRAL_STONE.defaultBlockState(), MOSS = Xeno.VIOLET_MOSS.defaultBlockState(),
            CALCITE = Blocks.CALCITE.defaultBlockState(), MUD = Blocks.MUD.defaultBlockState(),
            DEEP = Blocks.COBBLED_DEEPSLATE.defaultBlockState();

    static final Heightmap.Types HM = Heightmap.Types.OCEAN_FLOOR_WG;

    @Override
    public boolean place(FeaturePlaceContext<Cfg> c) {
        WorldGenLevel lvl = c.level();
        String biome = c.config().biome();
        long seed = lvl.getSeed();
        int x0 = c.origin().getX() & ~15, z0 = c.origin().getZ() & ~15, sea = c.chunkGenerator().getSeaLevel();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
            int top = lvl.getHeight(HM, x, z) - 1;
            if (!lvl.getBiome(p.set(x, top, z)).unwrapKey().map(k -> k.location().getPath().equals(biome)).orElse(false)) continue;
            int low = Math.min(Math.min(lvl.getHeight(HM, x + 1, z), lvl.getHeight(HM, x - 1, z)),
                    Math.min(lvl.getHeight(HM, x, z + 1), lvl.getHeight(HM, x, z - 1))) - 1;
            double n = Landscape.noise(seed ^ 0x6E0L, x / 24.0, z / 24.0);
            for (int y = top; y >= Math.max(top - 32, Math.min(top - 3, low)); y--) {
                BlockState b = lvl.getBlockState(p.set(x, y, z)), r = map(biome, b, x, y, z, y == top, y > low, sea, n, seed);
                if (r != null && y == top && r != MOSS && plant(lvl.getBlockState(p.above()))) r = MOSS; // keep plants rooted
                if (r != null) lvl.setBlock(p, r, 2);
            }
        }
        return true;
    }

    static boolean plant(BlockState a) { return !a.isAir() && a.getFluidState().isEmpty() && !a.isSolid(); }

    /** null = keep. top = surface block, side = exposed on a cliff face. */
    static BlockState map(String biome, BlockState b, int x, int y, int z, boolean top, boolean side, int sea, double n, long seed) {
        boolean rock = b.is(BlockTags.BASE_STONE_OVERWORLD) || b.is(Blocks.GRAVEL) || (side && !top && b.is(BlockTags.DIRT));
        boolean grass = top && (b.is(Blocks.GRASS_BLOCK) || b.is(Blocks.PODZOL) || b.is(Blocks.DIRT) || b.is(Blocks.COARSE_DIRT));
        boolean sand = b.is(BlockTags.SAND) || b.is(Blocks.CLAY) || (b.is(Blocks.GRAVEL) && y < sea);
        double k = Cathedral.Piece.roll(seed, x, y, z, 0x9A0DL);
        return switch (biome) {
            case "resonant_spires" -> grass ? (n < -0.25 ? CALCITE : n > 0.3 ? MOSS : UMBRAL)
                    : rock ? (Math.floorMod(y + (int) (n * 3), 9) == 0 ? CALCITE : UMBRAL) : null;
            case "mirror_lakes" -> grass ? MOSS : sand ? (y >= sea - 1 ? CALCITE : MUD) : rock ? (k < 0.2 ? DEEP : UMBRAL) : null;
            case "glass_sea" -> sand || rock || grass ? (n < -0.3 ? CALCITE : k < 0.25 ? DEEP : n > 0.35 ? MUD : UMBRAL) : null; // dark seabed, pale calcite flats
            default -> grass ? MOSS : rock ? (k < 0.15 ? DEEP : UMBRAL) : null; // lantern_weald
        };
    }
}
