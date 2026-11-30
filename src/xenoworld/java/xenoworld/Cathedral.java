package xenoworld;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dreamworld.preview.XenoBridge;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class Cathedral extends Structure {
    public static final MapCodec<Cathedral> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i), Codec.STRING.fieldOf("palette").forGetter(c -> c.palette)).apply(i, Cathedral::new));

    final String palette;

    public Cathedral(StructureSettings settings, String palette) {
        super(settings);
        this.palette = palette;
    }

    @Override
    public StructureType<?> type() {
        return Xeno.CATHEDRAL;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        long salt = c.seed() ^ c.chunkPos().toLong() * 0x9E3779B97F4A7C15L;
        int[] s = XenoBridge.size(salt);
        int cx = c.chunkPos().getMiddleBlockX(), cz = c.chunkPos().getMiddleBlockZ();
        int x0 = c.chunkPos().getMinBlockX() - s[0] / 2, z0 = c.chunkPos().getMinBlockZ() - s[2] / 2;
        int[][] pts = {{cx, cz}, {x0, z0}, {x0 + s[0], z0}, {x0, z0 + s[2]}, {x0 + s[0], z0 + s[2]}};
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
        for (int[] q : pts) {
            int h = c.chunkGenerator().getFirstOccupiedHeight(q[0], q[1], Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
            lo = Math.min(lo, h);
            hi = Math.max(hi, h);
        }
        if (hi - lo > 24 || lo <= c.chunkGenerator().getSeaLevel() + 1) return Optional.empty();
        int y = hi - (hi - lo) / 4; // sit near the high side, foundation fills down: no cut-in
        String pal = palette;
        return Optional.of(new GenerationStub(new BlockPos(cx, y, cz),
                b -> b.addPiece(new Piece(salt, pal, new BlockPos(x0, y, z0), s))));
    }

    public static class Piece extends StructurePiece {
        final long salt;
        final String pal;

        public Piece(long salt, String pal, BlockPos o, int[] s) {
            super(Xeno.PIECE, 0, new BoundingBox(o.getX(), o.getY() - 1, o.getZ(),
                    o.getX() + s[0] - 1, o.getY() + s[1], o.getZ() + s[2] - 1));
            this.salt = salt;
            this.pal = pal;
        }

        public Piece(CompoundTag t) {
            super(Xeno.PIECE, t);
            salt = t.getLong("salt");
            pal = t.getString("pal");
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag t) {
            t.putLong("salt", salt);
            t.putString("pal", pal);
        }

        static double roll(long salt, int x, int y, int z, long k) {
            long h = salt ^ (x * 341873128712L) ^ (y * 132897987541L) ^ (z * 42317861L) ^ k;
            h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
            h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
            h ^= h >>> 31;
            return (h >>> 11) / (double) (1L << 53);
        }

        static boolean free(BlockState b) {
            return b.isAir() || b.canBeReplaced() || !b.getFluidState().isEmpty();
        }

        @Override
        public void postProcess(WorldGenLevel lvl, StructureManager sm, ChunkGenerator g, RandomSource r,
                                BoundingBox box, ChunkPos cp, BlockPos pivot) {
            BoundingBox bb = getBoundingBox();
            int floor = bb.minY() + 1;
            int h = bb.maxY() - bb.minY() - 1; // box spans oy-1 .. oy+H, so plan height H = span - 2
            Object plan = XenoBridge.plan(salt);
            Palette P = Palette.of(pal);
            int x1 = Math.min(box.maxX(), bb.maxX()), z1 = Math.min(box.maxZ(), bb.maxZ());
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            for (int x = Math.max(box.minX(), bb.minX()); x <= x1; x++)
                for (int z = Math.max(box.minZ(), bb.minZ()); z <= z1; z++) {
                    int u = x - bb.minX(), v = z - bb.minZ();
                    if (XenoBridge.state(plan, u, 0, v) != null)
                        for (int d = 0, yy = floor - 1; d < 40; d++, yy--) {
                            m.set(x, yy, z);
                            if (!free(lvl.getBlockState(m))) break;
                            lvl.setBlock(m, P.base(), 2);
                        }
                    BlockState turf = XenoBridge.ground(plan, u, v);
                    if (turf != null) lvl.setBlock(m.set(x, floor - 1, z), P.map(turf), 2);
                    for (int y = 0; y < h; y++) {
                        BlockState st = XenoBridge.state(plan, u, y, v);
                        if (st == null) continue;
                        BlockState mp = P.map(st);
                        BlockPos pos = new BlockPos(x, floor + y, z);
                        boolean top = (y == h - 1 || XenoBridge.state(plan, u, y + 1, v) == null)
                                && mp.isSolid() && roll(salt, x, y, z, 0x1234567L) < P.top();
                        if (top) {
                            lvl.setBlock(pos, P.moss(), 2);
                            BlockState pl = P.plants()[(int) (roll(salt, x, y, z, 0x7654321L) * P.plants().length)];
                            if (lvl.getBlockState(pos.above()).isAir()) lvl.setBlock(pos.above(), pl, 2);
                        } else lvl.setBlock(pos, mp, 2);
                        if (y > 0 && XenoBridge.state(plan, u, y - 1, v) == null
                                && roll(salt, x, y, z, 0x5A5A5A5L) < P.hang()
                                && lvl.getBlockState(pos.below()).isAir()) hang(lvl, P, pos.below(), x, y, z);
                    }
                }
        }

        private void hang(WorldGenLevel lvl, Palette P, BlockPos p, int x, int y, int z) {
            if (!P.vines()) {
                lvl.setBlock(p, Xeno.CHIME_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN), 2);
                return;
            }
            int len = 1 + (int) (roll(salt, x, y, z, 0x3333L) * 5);
            BlockPos q = p;
            for (int i = 0; i < len; i++) {
                if (!lvl.getBlockState(q).isAir()) break;
                boolean end = i == len - 1 || !lvl.getBlockState(q.below()).isAir();
                lvl.setBlock(q, end ? Xeno.LUMEN_VINE.defaultBlockState().setValue(BlockStateProperties.AGE_25, 25)
                        : Xeno.LUMEN_VINE_PLANT.defaultBlockState(), 2);
                if (end) break;
                q = q.below();
            }
        }
    }

    public record Palette(String[][] rules, BlockState moss, BlockState[] plants, BlockState base, double top,
                          double hang, boolean vines) {
        private static final Map<Object, Map<Block, Block>> CACHE = new ConcurrentHashMap<>();
        private static volatile Map<String, Palette> ALL;

        static Palette of(String name) {
            Map<String, Palette> a = ALL;
            if (a == null) {
                BlockState up = Xeno.CHIME_CLUSTER.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP);
                BlockState fern = Xeno.LILAC_FERN.defaultBlockState(), bloom = Xeno.LANTERN_BLOOM.defaultBlockState();
                a = Map.of(
                    "echo", new Palette(new String[][]{
                        {"mossy_stone_brick(s|_stairs|_slab|_wall)", "deepslate_brick$1"},
                        {"cracked_stone_bricks", "cracked_deepslate_bricks"},
                        {"chiseled_stone_bricks", "xenoworld:chime_crystal"},
                        {"stone_brick(s|_stairs|_slab|_wall)", "deepslate_brick$1"},
                        {"(mossy_)?cobblestone(_stairs|_slab|_wall)?", "cobbled_deepslate$2"},
                        {"stone(_slab|_button)?", "polished_blackstone$1"},
                        {"chiseled_tuff_bricks", "chiseled_polished_blackstone"},
                        {"tuff_brick(s|_stairs|_slab|_wall)", "polished_blackstone_brick$1"},
                        {"polished_tuff", "polished_blackstone"},
                        {"tuff", "blackstone"},
                        {"polished_(andesite|diorite)", "polished_deepslate"},
                        {"andesite(_slab|_wall)", "deepslate_tile$1"},
                        {"calcite|smooth_sandstone|terracotta", "xenoworld:umbral_stone"},
                        {"gold_block", "amethyst_block"},
                        {".*_stained_glass_pane", "purple_stained_glass_pane"},
                        {".*_leaves", "amethyst_block"},
                        {".*_log", "xenoworld:duskwood_log"},
                        {"dark_oak_(.*)", "crimson_$1"},
                        {"moss_block|coarse_dirt", "xenoworld:violet_moss"},
                        {"moss_carpet|red_carpet", "purple_carpet"},
                        {"short_grass|fern|sweet_berry_bush|dead_bush", "xenoworld:chime_cluster"},
                        {"poppy|oxeye_daisy|lily_of_the_valley", "xenoworld:lantern_bloom"},
                        {"lantern", "soul_lantern"},
                        {"candle", "purple_candle"}},
                        Xeno.VIOLET_MOSS.defaultBlockState(), new BlockState[]{up, fern, bloom},
                        Xeno.UMBRAL_STONE.defaultBlockState(), 0.12, 0.04, false),
                    "overgrown", new Palette(new String[][]{
                        {"(mossy_|cracked_)?stone_bricks", "purpur_block"},
                        {"chiseled_stone_bricks", "purpur_pillar"},
                        {"(mossy_)?stone_brick_(stairs|slab)", "purpur_$2"},
                        {"(mossy_)?stone_brick_wall", "deepslate_brick_wall"},
                        {"(mossy_)?cobblestone(_stairs|_slab|_wall)?", "mossy_cobblestone$2"},
                        {"stone", "xenoworld:umbral_stone"},
                        {"calcite|smooth_sandstone|terracotta|polished_(andesite|diorite)", "xenoworld:umbral_stone"},
                        {"gold_block", "xenoworld:glowbulb"},
                        {".*_stained_glass_pane", "magenta_stained_glass_pane"},
                        {".*_leaves", "xenoworld:duskwood_leaves"},
                        {".*_log", "xenoworld:duskwood_log"},
                        {"dark_oak_(.*)", "warped_$1"},
                        {"moss_block|coarse_dirt", "xenoworld:violet_moss"},
                        {"short_grass|fern", "xenoworld:lilac_fern"},
                        {"poppy|oxeye_daisy|lily_of_the_valley|sweet_berry_bush|dead_bush", "xenoworld:lantern_bloom"},
                        {"lantern", "xenoworld:glowbulb"}},
                        Xeno.VIOLET_MOSS.defaultBlockState(), new BlockState[]{fern, fern, fern, bloom},
                        Xeno.UMBRAL_STONE.defaultBlockState(), 0.35, 0.08, true));
                ALL = a;
            }
            return a.getOrDefault(name, a.get("echo"));
        }

        Block swap(Block b) {
            String n = BuiltInRegistries.BLOCK.getKey(b).getPath();
            for (String[] r : rules)
                if (n.matches(r[0]))
                    return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(n.replaceAll(r[0], r[1]))).orElse(b);
            return b;
        }

        BlockState map(BlockState s) {
            Block target = CACHE.computeIfAbsent(rules, k -> new ConcurrentHashMap<>())
                    .computeIfAbsent(s.getBlock(), this::swap);
            if (target == s.getBlock()) return s;
            BlockState t = target.defaultBlockState();
            for (Property<?> p : s.getProperties()) t = copy(t, s, p);
            if (t.hasProperty(BlockStateProperties.PERSISTENT)) t = t.setValue(BlockStateProperties.PERSISTENT, true);
            return t;
        }

        static <T extends Comparable<T>> BlockState copy(BlockState t, BlockState s, Property<T> p) {
            return t.hasProperty(p) ? t.setValue(p, s.getValue(p)) : t;
        }
    }
}
