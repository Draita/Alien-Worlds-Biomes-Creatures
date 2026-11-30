package xenoworld;

import highlands.Landscape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Features for the underground glowroot_hollows biome. All writes stay within origin chunk +-8. */
public final class XenoCaves {
    private XenoCaves() {}

    static final BlockState UMBRAL = Xeno.UMBRAL_STONE.defaultBlockState(), MOSS = Xeno.VIOLET_MOSS.defaultBlockState(),
            CALCITE = Blocks.CALCITE.defaultBlockState(), CRYSTAL = Xeno.CHIME_CRYSTAL.defaultBlockState(),
            AMETHYST = Blocks.AMETHYST_BLOCK.defaultBlockState(), GLASS = Blocks.PURPLE_STAINED_GLASS.defaultBlockState(),
            BONE = Blocks.BONE_BLOCK.defaultBlockState(), BULB = Xeno.GLOWBULB.defaultBlockState();

    static boolean rock(BlockState s) {
        return s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(Blocks.TUFF) || s.is(Blocks.DEEPSLATE);
    }

    static boolean clampOk(BlockPos o, int x, int z) {
        return Math.abs(x - o.getX()) <= 8 && Math.abs(z - o.getZ()) <= 8;
    }

    public static class Skin extends Feature<NoneFeatureConfiguration> {
        public Skin() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel lvl = c.level();
            long seed = lvl.getSeed();
            int x0 = c.origin().getX() & ~15, z0 = c.origin().getZ() & ~15;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), n = new BlockPos.MutableBlockPos();
            int yMin = lvl.getMinBuildHeight() + 8;
            for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
                int yMax = Math.min(40, lvl.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 6);
                for (int y = yMin; y < yMax; y++) {
                    p.set(x, y, z);
                    if (!rock(lvl.getBlockState(p))) continue;
                    boolean up = lvl.getBlockState(n.set(x, y + 1, z)).isAir();
                    boolean down = lvl.getBlockState(n.set(x, y - 1, z)).isAir();
                    boolean side = lvl.getBlockState(n.set(x + 1, y, z)).isAir() || lvl.getBlockState(n.set(x - 1, y, z)).isAir()
                            || lvl.getBlockState(n.set(x, y, z + 1)).isAir() || lvl.getBlockState(n.set(x, y, z - 1)).isAir();
                    if (!up && !down && !side) continue;
                    double r = Cathedral.Piece.roll(seed, x, y, z, 0xCA7E5L);
                    double patch = Landscape.noise(seed ^ 0xB0551L, x / 5.0 + y * 0.13, z / 5.0 - y * 0.13);
                    BlockState put;
                    if (up && patch > 0.1) put = MOSS;
                    else if (down && r < 0.12) put = CALCITE;
                    else if (r > 0.995) put = CRYSTAL;
                    else if (r < 0.85) put = UMBRAL;
                    else continue;
                    lvl.setBlock(p, put, 2);
                }
            }
            return true;
        }
    }

    public static class Stalactite extends Feature<NoneFeatureConfiguration> {
        public Stalactite() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel lvl = c.level();
            RandomSource r = c.random();
            BlockPos o = c.origin();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(o.getX(), o.getY(), o.getZ());
            if (!lvl.getBlockState(p).isAir()) return false;
            int up = 0;
            while (lvl.getBlockState(p).isAir()) {
                if (++up > 24) return false;
                p.move(Direction.UP);
            }
            if (!lvl.getBlockState(p).canOcclude()) return false;
            int topY = p.getY() - 1, len = 4 + r.nextInt(11), rad = 1 + r.nextInt(2);
            for (int i = 0; i < len; i++) {
                int y = topY - i;
                double t = i / (double) len;
                int rr = t < 0.4 ? rad : t < 0.75 ? Math.max(rad - 1, 0) : 0;
                for (int dx = -rr; dx <= rr; dx++) for (int dz = -rr; dz <= rr; dz++) {
                    if (dx * dx + dz * dz > rr * rr + (rr > 0 ? 1 : 0)) continue;
                    int x = o.getX() + dx, z = o.getZ() + dz;
                    if (!clampOk(o, x, z)) continue;
                    p.set(x, y, z);
                    if (!lvl.getBlockState(p).isAir()) continue;
                    float f = r.nextFloat();
                    lvl.setBlock(p, f < 0.5 ? CRYSTAL : f < 0.85 ? AMETHYST : GLASS, 2);
                }
            }
            p.set(o.getX(), topY - len, o.getZ());
            if (lvl.getBlockState(p).isAir())
                lvl.setBlock(p, Xeno.CHIME_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN), 2);
            return true;
        }
    }

    public static class Pillar extends Feature<NoneFeatureConfiguration> {
        public Pillar() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel lvl = c.level();
            RandomSource r = c.random();
            BlockPos o = c.origin();
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(o.getX(), o.getY(), o.getZ());
            if (!lvl.getBlockState(p).isAir()) return false;
            int down = 0;
            while (lvl.getBlockState(p).isAir()) {
                if (++down > 30) return false;
                p.move(Direction.DOWN);
            }
            if (!lvl.getBlockState(p).canOcclude()) return false;
            int floor = p.getY() + 1;
            p.set(o.getX(), floor, o.getZ());
            int ceil = floor;
            while (lvl.getBlockState(p).isAir()) {
                if (++ceil - floor > 30) return false;
                p.setY(ceil);
            }
            int h = ceil - floor;
            if (h < 6) return false;
            int rad = 1 + r.nextInt(2), nextShelf = floor + 3 + r.nextInt(3);
            for (int y = floor; y < ceil; y++) {
                for (int dx = -rad; dx <= rad; dx++) for (int dz = -rad; dz <= rad; dz++) {
                    if (dx * dx + dz * dz > rad * rad + 1) continue;
                    p.set(o.getX() + dx, y, o.getZ() + dz);
                    if (lvl.getBlockState(p).isAir()) lvl.setBlock(p, BONE, 2);
                }
                if (y >= nextShelf && y < ceil - 1) {
                    int sr = 2 + r.nextInt(3);
                    for (int dx = -sr; dx <= sr; dx++) for (int dz = -sr; dz <= sr; dz++) {
                        if (dx * dx + dz * dz > sr * sr) continue;
                        int x = o.getX() + dx, z = o.getZ() + dz;
                        if (!clampOk(o, x, z)) continue;
                        p.set(x, y, z);
                        if (lvl.getBlockState(p).isAir()) lvl.setBlock(p, BULB, 2);
                    }
                    nextShelf = y + 4 + r.nextInt(3);
                }
            }
            int br = rad + 1;
            for (int dx = -br; dx <= br; dx++) for (int dz = -br; dz <= br; dz++) {
                if (dx * dx + dz * dz > br * br) continue;
                p.set(o.getX() + dx, floor - 1, o.getZ() + dz);
                if (rock(lvl.getBlockState(p))) lvl.setBlock(p, MOSS, 2);
            }
            return true;
        }
    }
}
