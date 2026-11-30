package xenoworld;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.Fluids;

public final class XenoFeatures {
    private XenoFeatures() {}

    // Grows one crystal needle. b = base (surface y), anchor = clamp centre (writes stay within 14 blocks horizontally).
    static void grow(WorldGenLevel level, BlockPos b, BlockPos anchor, int h, double r0, double tx, double tz) {
        for (int y = -4; y <= h; y++) {
            double t = Math.max(0, y) / (double) h;
            double rad = r0 * Math.pow(1 - t, 1.3) + 0.4;
            int cx = b.getX() + (int) Math.round(tx * Math.max(0, y));
            int cz = b.getZ() + (int) Math.round(tz * Math.max(0, y));
            int r = (int) Math.ceil(rad);
            for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > rad) continue;
                int x = cx + dx, z = cz + dz;
                if (Math.abs(x - anchor.getX()) > 14 || Math.abs(z - anchor.getZ()) > 14) continue;
                BlockPos p = new BlockPos(x, b.getY() + y, z);
                BlockState st = d > rad - 1.2
                        ? (y % 5 == 0 ? Blocks.AMETHYST_BLOCK : Xeno.CHIME_CRYSTAL).defaultBlockState()
                        : Blocks.OBSIDIAN.defaultBlockState();
                if (y < 0) {
                    if (!level.getBlockState(p).is(Blocks.BEDROCK)) level.setBlock(p, st, 2);
                } else {
                    BlockState cur = level.getBlockState(p);
                    if (cur.isAir() || cur.canBeReplaced()) level.setBlock(p, st, 2);
                }
            }
        }
        // Tip cluster above top block
        int tipX = b.getX() + (int) Math.round(tx * h), tipZ = b.getZ() + (int) Math.round(tz * h);
        BlockPos tip = new BlockPos(tipX, b.getY() + h + 1, tipZ);
        if (Math.abs(tipX - anchor.getX()) <= 14 && Math.abs(tipZ - anchor.getZ()) <= 14) {
            BlockState cur = level.getBlockState(tip);
            if (cur.isAir() || cur.canBeReplaced())
                level.setBlock(tip, Xeno.CHIME_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP), 2);
        }
    }

    public static class Spire extends Feature<NoneFeatureConfiguration> {
        public Spire() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel level = c.level();
            RandomSource rand = c.random();
            BlockPos o = c.origin();
            BlockPos base = new BlockPos(o.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX(), o.getZ()), o.getZ());

            int h = 14 + rand.nextInt(27);
            double r0 = 2.5 + rand.nextDouble() * 2.5;
            double tx = rand.nextDouble() * 0.4 - 0.2, tz = rand.nextDouble() * 0.4 - 0.2;
            grow(level, base, base, h, r0, tx, tz);

            int n = 2 + rand.nextInt(3);
            for (int i = 0; i < n; i++) {
                int x = base.getX() + rand.nextInt(13) - 6, z = base.getZ() + rand.nextInt(13) - 6;
                BlockPos sb = new BlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), z);
                double stx = rand.nextDouble() * 0.4 - 0.2, stz = rand.nextDouble() * 0.4 - 0.2;
                grow(level, sb, base, 4 + rand.nextInt(7), 1 + rand.nextDouble() * 0.8, stx, stz);
            }
            return true;
        }
    }

    public static class GiantLily extends Feature<NoneFeatureConfiguration> {
        public GiantLily() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel level = c.level();
            RandomSource rand = c.random();
            BlockPos o = c.origin();
            o = new BlockPos(o.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o.getX(), o.getZ()), o.getZ());
            if (!level.getFluidState(o.below()).is(Fluids.WATER) || !level.getBlockState(o).isAir()) return false;

            int R = 2 + rand.nextInt(3);
            for (int dx = -R; dx <= R; dx++) for (int dz = -R; dz <= R; dz++) {
                if (dx * dx + dz * dz > R * R + 1) continue;
                BlockPos p = o.offset(dx, 0, dz);
                if (level.getBlockState(p).isAir() && level.getFluidState(p.below()).is(Fluids.WATER) && level.getFluidState(p.below()).isSource())
                    level.setBlock(p, Xeno.GLOW_LILY.defaultBlockState(), 2);
            }
            return true;
        }
    }
}
