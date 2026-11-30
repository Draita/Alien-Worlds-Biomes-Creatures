package xenoworld;

import dreamworld.preview.XenoBridge;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;

/** Regrowable alien trees: leaves that decay at Dreamworld scale (BFS to any log, not vanilla's 6 steps) and saplings. */
public final class XenoTrees {
    private XenoTrees() {}

    /** Leaves anchored by any log/bone block reachable through connected leaves; cut off -> distance 7 -> vanilla decay + drops. */
    public static class Leaves extends LeavesBlock {
        static final int CAP = 6000, RANGE = 48;

        public Leaves(Properties p) { super(p); }

        static boolean anchor(BlockState b) { return b.is(BlockTags.LOGS) || b.is(Blocks.BONE_BLOCK); }

        @Override
        protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
            if (s.getValue(WATERLOGGED)) l.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l));
            if (!s.getValue(PERSISTENT) && s.getValue(DISTANCE) < 7 && !(n.getBlock() instanceof Leaves) && !anchor(n)) l.scheduleTick(p, this, 1);
            return s;
        }

        @Override
        protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
            if (s.getValue(PERSISTENT) || s.getValue(DISTANCE) == 7) return;
            List<BlockPos> seen = new ArrayList<>();
            if (anchored(l, p, seen)) return;
            for (BlockPos q : seen) { // whole cut-off cluster at once, no shape updates -> one BFS per cut
                BlockState b = l.getBlockState(q);
                if (b.getBlock() instanceof Leaves && !b.getValue(PERSISTENT)) l.setBlock(q, b.setValue(DISTANCE, 7), 18);
            }
        }

        /** true if a log is reachable, or the search is too big / leaves loaded chunks (fail safe: keep the canopy). */
        static boolean anchored(ServerLevel l, BlockPos p, List<BlockPos> seen) {
            ArrayDeque<BlockPos> q = new ArrayDeque<>(List.of(p));
            HashSet<Long> v = new HashSet<>(List.of(p.asLong()));
            while (!q.isEmpty()) {
                BlockPos c = q.poll();
                seen.add(c);
                for (Direction d : Direction.values()) {
                    BlockPos n = c.relative(d);
                    if (!v.add(n.asLong())) continue;
                    if (v.size() > CAP || n.distManhattan(p) > RANGE * 2 || !l.isLoaded(n)) return true;
                    BlockState b = l.getBlockState(n);
                    if (anchor(b)) return true;
                    if (b.getBlock() instanceof Leaves) q.add(n);
                }
            }
            return false;
        }
    }

    /** Sapling that grows a Dreamworld-shape tree with an alien palette (random size from sizes). */
    public static class Sapling extends SaplingBlock {
        final String palette;
        final List<Integer> sizes;

        public Sapling(String palette, List<Integer> sizes, Properties p) { super(TreeGrower.OAK, p); this.palette = palette; this.sizes = sizes; }

        @Override
        public void advanceTree(ServerLevel l, BlockPos pos, BlockState s, RandomSource r) {
            if (s.getValue(STAGE) == 0) { l.setBlock(pos, s.cycle(STAGE), 4); return; }
            for (int y = 1; y <= 6; y++) if (!DreamTree.free(l.getBlockState(pos.above(y)))) return; // needs headroom
            long salt = r.nextLong();
            l.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
            DreamTree.place(l, XenoBridge.tree(salt, sizes.get(r.nextInt(sizes.size()))), pos, DreamTree.Pal.of(palette), salt,
                    new BoundingBox(pos.getX() - 32, l.getMinBuildHeight(), pos.getZ() - 32, pos.getX() + 32, l.getMaxBuildHeight() - 1, pos.getZ() + 32), true);
        }
    }
}
