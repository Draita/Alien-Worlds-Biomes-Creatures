package xenoworld;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dreamworld.preview.XenoBridge;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Dreamworld's procedural trees (wobbly trunks, forks, cloud discs, umbrella giants) re-skinned as alien flora. */
public final class DreamTree {
    private DreamTree() {}

    /** leaves[] picked per block, accent replaces Dreamworld's pink/azalea leaves, vine null = no vines. */
    record Pal(BlockState log, BlockState[] leaves, BlockState accent, BlockState vine, BlockState tip,
               BlockState orb, double orbs, BlockState moss, BlockState[] plants) {
        static Pal of(String n) {
            BlockState duskLeaf = leaf(Xeno.DUSKWOOD_LEAVES), bloom = leaf(Xeno.BLOOM_LEAVES), bulb = leaf(Xeno.BULB_LEAVES),
                    moss = Xeno.VIOLET_MOSS.defaultBlockState(), fern = Xeno.LILAC_FERN.defaultBlockState(), flower = Xeno.LANTERN_BLOOM.defaultBlockState(),
                    vine = Xeno.LUMEN_VINE_PLANT.defaultBlockState(),
                    tip = Xeno.LUMEN_VINE.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25),
                    log = Xeno.DUSKWOOD_LOG.defaultBlockState();
            return switch (n) {
                case "crystal" -> new Pal(log, new BlockState[]{leaf(Xeno.CRYSTAL_LEAVES), leaf(Xeno.CRYSTAL_LEAVES), leaf(Xeno.PRISM_LEAVES)}, bulb, null, null, bulb, 0.08, moss,
                        new BlockState[]{Xeno.CHIME_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), fern});
                case "pale" -> new Pal(Blocks.BONE_BLOCK.defaultBlockState(), new BlockState[]{bloom, bloom, duskLeaf}, duskLeaf, vine, tip,
                        bulb, 0.15, moss, new BlockState[]{Xeno.WHITE_REED.defaultBlockState(), Xeno.WHITE_REED.defaultBlockState(), flower});
                default -> new Pal(log, new BlockState[]{duskLeaf}, bloom, vine, tip, bulb, 0.09, moss, new BlockState[]{fern, Xeno.SPIRAL_FERN.defaultBlockState(), Xeno.ORB_STALK.defaultBlockState(), flower, Xeno.STAR_BLOOM.defaultBlockState()});
            };
        }

        static BlockState leaf(Block b) { return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, false).setValue(LeavesBlock.DISTANCE, 1); }

        /** Dreamworld block -> alien block; null = skip. */
        /** r = per-block roll, cell = roll of the 5-block cell around it: glow only in clustered cells (share orbs). */
        BlockState map(BlockState s, double r, double cell) {
            Block b = s.getBlock();
            if (b instanceof LeavesBlock) return cell < orbs ? (r < 0.25 ? orb : accent) : leaves[(int) (r * 997) % leaves.length];
            if (b == Blocks.CAVE_VINES_PLANT) return vine;
            if (b == Blocks.CAVE_VINES) return tip;
            return s.hasProperty(BlockStateProperties.AXIS) && log.hasProperty(BlockStateProperties.AXIS)
                    ? log.setValue(BlockStateProperties.AXIS, s.getValue(BlockStateProperties.AXIS)) : log;
        }
    }

    static boolean free(BlockState b) { return b.isAir() || b.canBeReplaced() || b.is(BlockTags.LEAVES) || !b.getFluidState().isEmpty(); }

    /** Writes the tree at base o, only inside clip; trunk roots sink into the ground, moss and plants ring the base. */
    static void place(WorldGenLevel lvl, Object[] t, BlockPos o, Pal p, long salt, BoundingBox clip) { place(lvl, t, o, p, salt, clip, false); }

    /** grow = sapling in a live world: wood never overwrites solid blocks. */
    static void place(WorldGenLevel lvl, Object[] t, BlockPos o, Pal p, long salt, BoundingBox clip, boolean grow) {
        int[] xs = (int[]) t[0], ys = (int[]) t[1], zs = (int[]) t[2];
        BlockState[] st = (BlockState[]) t[3];
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int i = 0; i < st.length; i++) {
            q.set(o.getX() + xs[i], o.getY() + ys[i], o.getZ() + zs[i]);
            if (!clip.isInside(q)) continue;
            BlockState s = p.map(st[i], Cathedral.Piece.roll(salt, q.getX(), q.getY(), q.getZ(), 0xD5EEL),
                    Cathedral.Piece.roll(salt, Math.floorDiv(q.getX(), 5), Math.floorDiv(q.getY(), 5), Math.floorDiv(q.getZ(), 5), 0xC1A5L));
            if (s == null) continue;
            boolean wood = s.getBlock() == p.log().getBlock();
            if ((!wood || grow) && !free(lvl.getBlockState(q))) continue;
            if (wood && lvl.getBlockState(q).is(Blocks.BEDROCK)) continue;
            lvl.setBlock(q, s, 18);
            if (wood && ys[i] == 0) for (int d = 1; d < 14 && free(lvl.getBlockState(q.move(Direction.DOWN))); d++) lvl.setBlock(q, p.log(), 18);
        }
        int r = Math.min((int) t[4], 7);
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if (dx * dx + dz * dz > r * r) continue;
            int x = o.getX() + dx, z = o.getZ() + dz;
            q.set(x, lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
            double k = Cathedral.Piece.roll(salt, x, 0, z, 0x6A0DL);
            if (!clip.isInside(q) || k > 0.75 || !lvl.getBlockState(q).is(BlockTags.DIRT)) continue;
            lvl.setBlock(q, p.moss(), 2);
            if (k < 0.45 && lvl.getBlockState(q.move(Direction.UP)).isAir()) lvl.setBlock(q, p.plants()[(int) (k * 1000) % p.plants().length], 2);
        }
    }

    // ---- feature: normal trees (sizes 0-2, 5-7 stay inside the 3x3 chunk write area) ----
    public record Cfg(List<Integer> sizes, String palette) implements FeatureConfiguration {
        static final Codec<Cfg> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.listOf().fieldOf("sizes").forGetter(Cfg::sizes), Codec.STRING.fieldOf("palette").forGetter(Cfg::palette)).apply(i, Cfg::new));
    }

    public static class Tree extends Feature<Cfg> {
        public Tree() { super(Cfg.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<Cfg> c) {
            BlockPos o = c.origin();
            WorldGenLevel lvl = c.level();
            if (!lvl.getBlockState(o.below()).is(BlockTags.DIRT)) return false;
            long salt = lvl.getSeed() ^ o.asLong() * 0x9E3779B97F4A7C15L;
            List<Integer> s = c.config().sizes();
            ChunkPos cp = new ChunkPos(o);
            BoundingBox clip = new BoundingBox(cp.getMinBlockX() - 16, lvl.getMinBuildHeight(), cp.getMinBlockZ() - 16,
                    cp.getMaxBlockX() + 16, lvl.getMaxBuildHeight() - 1, cp.getMaxBlockZ() + 16);
            DreamTree.place(lvl, XenoBridge.tree(salt, s.get(c.random().nextInt(s.size()))), o, Pal.of(c.config().palette()), salt, clip);
            return true;
        }
    }

    // ---- structure: umbrella giants (size 3, or 4 = 90-120 tall, 40-54 canopy radius) ----
    public static class Giant extends Structure {
        public static final MapCodec<Giant> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i),
                Codec.INT.fieldOf("size").forGetter(g -> g.size), Codec.STRING.fieldOf("palette").forGetter(g -> g.palette)).apply(i, Giant::new));
        final int size;
        final String palette;

        public Giant(StructureSettings s, int size, String palette) { super(s); this.size = size; this.palette = palette; }

        @Override public StructureType<?> type() { return Xeno.GIANT_TREE; }

        @Override
        protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
            int x = c.chunkPos().getMiddleBlockX(), z = c.chunkPos().getMiddleBlockZ();
            int y = c.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
            if (y <= c.chunkGenerator().getSeaLevel() + 1) return Optional.empty();
            long salt = c.seed() ^ c.chunkPos().toLong() * 0x9E3779B97F4A7C15L;
            Object[] t = XenoBridge.tree(salt, size);
            BlockPos o = new BlockPos(x, y, z);
            return Optional.of(new GenerationStub(o, b -> b.addPiece(new Piece(salt, size, palette, o, (int) t[4], (int) t[5]))));
        }
    }

    public static class Piece extends StructurePiece {
        final long salt;
        final int size;
        final String pal;
        final BlockPos o;

        Piece(long salt, int size, String pal, BlockPos o, int reach, int height) {
            super(Xeno.GIANT_PIECE, 0, new BoundingBox(o.getX() - reach, o.getY() - 14, o.getZ() - reach,
                    o.getX() + reach, o.getY() + height, o.getZ() + reach));
            this.salt = salt; this.size = size; this.pal = pal; this.o = o;
        }

        public Piece(CompoundTag t) {
            super(Xeno.GIANT_PIECE, t);
            salt = t.getLong("salt"); size = t.getInt("size"); pal = t.getString("pal");
            o = BlockPos.of(t.getLong("o"));
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag t) {
            t.putLong("salt", salt); t.putInt("size", size); t.putString("pal", pal); t.putLong("o", o.asLong());
        }

        @Override
        public void postProcess(WorldGenLevel lvl, StructureManager sm, ChunkGenerator g, RandomSource r, BoundingBox box, ChunkPos cp, BlockPos pivot) {
            DreamTree.place(lvl, XenoBridge.tree(salt, size), o, Pal.of(pal), salt, box);
        }
    }
}
