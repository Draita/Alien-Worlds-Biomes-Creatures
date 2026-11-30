package xenoworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Glass Sea (alien ocean) features. All writes stay within origin +-14 blocks. */
public final class XenoOcean {
    private XenoOcean() {}

    static int floorY(WorldGenLevel l, int x, int z) { return l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1; }

    static BlockState wl(BlockState s, int y, int sea) {
        return s.hasProperty(BlockStateProperties.WATERLOGGED) ? s.setValue(BlockStateProperties.WATERLOGGED, y < sea) : s;
    }

    /** Sets st at (x,y,z) if inside clamp and target is air/water/replaceable (or any non-bedrock if force). */
    static boolean put(WorldGenLevel l, BlockPos o, int x, int y, int z, BlockState st, int sea, boolean force) {
        if (Math.abs(x - o.getX()) > 14 || Math.abs(z - o.getZ()) > 14) return false;
        if (y < l.getMinBuildHeight() + 1 || y >= l.getMaxBuildHeight()) return false;
        BlockPos p = new BlockPos(x, y, z);
        BlockState cur = l.getBlockState(p);
        if (force ? cur.is(Blocks.BEDROCK) : !(cur.isAir() || cur.canBeReplaced())) return false;
        l.setBlock(p, wl(st, y, sea), 2);
        return true;
    }

    public static class Reef extends Feature<NoneFeatureConfiguration> {
        public Reef() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel l = c.level();
            RandomSource r = c.random();
            BlockPos o = c.origin();
            int sea = c.chunkGenerator().getSeaLevel();
            int fy = floorY(l, o.getX(), o.getZ());
            if (fy >= sea - 3) return false;

            // floor patch
            int pr = 3 + r.nextInt(3);
            for (int dx = -pr; dx <= pr; dx++) for (int dz = -pr; dz <= pr; dz++) {
                if (dx * dx + dz * dz > pr * pr || r.nextInt(5) == 0) continue;
                int x = o.getX() + dx, z = o.getZ() + dz;
                int y = floorY(l, x, z);
                if (y >= sea - 1) continue;
                put(l, o, x, y, z, (r.nextInt(3) == 0 ? Xeno.UMBRAL_STONE : Blocks.CALCITE).defaultBlockState(), sea, true);
            }

            Block[] mats = { Xeno.CHIME_CRYSTAL, Blocks.AMETHYST_BLOCK, Blocks.PURPLE_STAINED_GLASS, Blocks.BONE_BLOCK };
            int n = 3 + r.nextInt(5);
            for (int b = 0; b < n; b++) {
                int len = 5 + r.nextInt(12);
                double ang = r.nextDouble() * Math.PI * 2;
                double dx = Math.cos(ang), dz = Math.sin(ang);
                double x = o.getX() + dx * 0.5, y = fy + 1, z = o.getZ() + dz * 0.5;
                int lx = (int) Math.floor(x), ly = (int) y, lz = (int) Math.floor(z);
                for (int i = 0; i < len; i++) {
                    x += dx * 0.55 + (r.nextDouble() - 0.5) * 0.6;
                    z += dz * 0.55 + (r.nextDouble() - 0.5) * 0.6;
                    y += 0.5 + r.nextDouble() * 0.5;
                    if (y >= sea - 1) break;
                    lx = (int) Math.floor(x); ly = (int) Math.floor(y); lz = (int) Math.floor(z);
                    put(l, o, lx, ly, lz, mats[r.nextInt(mats.length)].defaultBlockState(), sea, false);
                    if (r.nextInt(4) == 0) dx = Math.cos(ang += (r.nextDouble() - 0.5) * 1.2);
                    if (r.nextInt(4) == 0) dz = Math.sin(ang);
                }
                put(l, o, lx, ly + 1, lz, Xeno.CHIME_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), sea, false);
            }
            return true;
        }
    }

    public static class GlowKelp extends Feature<NoneFeatureConfiguration> {
        public GlowKelp() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel l = c.level();
            RandomSource r = c.random();
            BlockPos o = c.origin();
            int sea = c.chunkGenerator().getSeaLevel();
            if (floorY(l, o.getX(), o.getZ()) >= sea - 3) return false;

            BlockState stalk = Blocks.BONE_BLOCK.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y);
            BlockState leaf = Xeno.BLOOM_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true);
            int n = 3 + r.nextInt(6);
            boolean any = false;
            for (int s = 0; s < n; s++) {
                int x = o.getX() + r.nextInt(11) - 5, z = o.getZ() + r.nextInt(11) - 5;
                int fy = floorY(l, x, z);
                int top = sea - 1 - (1 + r.nextInt(3));
                if (fy + 3 >= top || fy >= sea - 3) continue;
                int next = fy + 2 + r.nextInt(3);
                for (int y = fy + 1; y <= top; y++) {
                    put(l, o, x, y, z, stalk, sea, false);
                    if (y == next && y < top) {
                        for (Direction d : Direction.Plane.HORIZONTAL)
                            put(l, o, x + d.getStepX(), y, z + d.getStepZ(), leaf, sea, false);
                        next = y + 3 + r.nextInt(3);
                    }
                }
                put(l, o, x, top + 1, z, Xeno.GLOWBULB.defaultBlockState(), sea, false);
                any = true;
            }
            return any;
        }
    }

    public static class SeaArch extends Feature<NoneFeatureConfiguration> {
        public SeaArch() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel l = c.level();
            RandomSource r = c.random();
            BlockPos o = c.origin();
            int sea = c.chunkGenerator().getSeaLevel();
            if (floorY(l, o.getX(), o.getZ()) >= sea - 3) return false;

            double a = (16 + r.nextInt(11)) / 2.0;
            int H = 10 + r.nextInt(21);
            double ang = r.nextDouble() * Math.PI;
            double ax = Math.cos(ang), az = Math.sin(ang);
            double rad = 1.0 + r.nextDouble() * 0.5;
            int ir = (int) Math.ceil(rad);
            java.util.List<int[]> top = new java.util.ArrayList<>();

            for (double t = 0; t <= Math.PI + 1e-6; t += 0.02) {
                double u = a * Math.cos(t);
                int cx = o.getX() + (int) Math.round(u * ax), cz = o.getZ() + (int) Math.round(u * az);
                int cy = sea + (int) Math.round(H * Math.sin(t)) - 2;
                boolean leg = t < 0.3 || t > Math.PI - 0.3;
                for (int dx = -ir; dx <= ir; dx++) for (int dz = -ir; dz <= ir; dz++) for (int dy = -ir; dy <= ir; dy++) {
                    if (dx * dx + dz * dz + dy * dy > rad * rad + 0.3) continue;
                    int x = cx + dx, z = cz + dz, y = cy + dy;
                    put(l, o, x, y, z, pick(r), sea, true);
                    if (leg && y <= sea + 2) {
                        for (int yy = y - 1, f = floorY(l, x, z); yy > f - 1 && yy >= l.getMinBuildHeight() + 1; yy--)
                            put(l, o, x, yy, z, pick(r), sea, false);
                    }
                }
                if (!leg && cy - ir > sea + 2 && r.nextInt(7) == 0) top.add(new int[]{cx, cy - ir, cz});
            }

            for (int[] p : top) {
                int x = p[0], z = p[2], y = p[1];
                for (int k = 0; k < 4 && y > sea && !l.getBlockState(new BlockPos(x, y, z)).isAir(); k++) y--;
                if (y <= sea) continue;
                int len = 3 + r.nextInt(7);
                for (int i = 0; i < len; i++) {
                    int yy = y - i;
                    if (yy <= sea + 1) break;
                    boolean head = i == len - 1 || yy - 1 <= sea + 1;
                    BlockState st = head
                            ? Xeno.LUMEN_VINE.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25)
                            : Xeno.LUMEN_VINE_PLANT.defaultBlockState();
                    if (!put(l, o, x, yy, z, st, sea, false) || head) break;
                }
            }
            return true;
        }

        private static BlockState pick(RandomSource r) {
            int k = r.nextInt(100);
            return (k < 8 ? Xeno.UMBRAL_STONE : k < 20 ? Blocks.CALCITE : Blocks.BONE_BLOCK).defaultBlockState();
        }
    }
}
