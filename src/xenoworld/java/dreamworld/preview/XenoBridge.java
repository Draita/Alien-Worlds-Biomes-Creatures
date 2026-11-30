package dreamworld.preview;

import net.minecraft.world.level.block.state.BlockState;

/** Public window onto the package-private cathedral generator, for Xenoworld. Same package, separate jar. */
public final class XenoBridge {
    private XenoBridge() {}

    /** {width, height, length} of the cathedral for this salt. */
    public static int[] size(long salt) {
        var f = CathedralRuin.footprint(salt);
        return new int[]{f.width(), f.height(), f.length()};
    }

    public static Object plan(long salt) { return CathedralRuin.plan(salt); }

    public static BlockState state(Object ruin, int x, int y, int z) { return CathedralRuin.state((CathedralRuin.Ruin) ruin, x, y, z); }

    public static BlockState ground(Object ruin, int x, int z) { return CathedralRuin.ground((CathedralRuin.Ruin) ruin, x, z); }

    /** Dreamworld tree as {int[] xs, int[] ys, int[] zs, BlockState[] states, Integer reach, Integer height}. */
    public static Object[] tree(long salt, int size) {
        var t = DreamTrees.tree(salt, size);
        var st = new BlockState[t.kinds().length];
        for (int i = 0; i < st.length; i++) st[i] = DreamTrees.state(t.kinds()[i], 0);
        return new Object[]{t.xs(), t.ys(), t.zs(), st, t.reach(), t.height()};
    }
}
