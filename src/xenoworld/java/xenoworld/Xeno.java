package xenoworld;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;

/** Xenoworld: alien biomes in the Echo palette. Everything registers on class load. */
public final class Xeno implements ModInitializer {
    public static final String ID = "xenoworld";
    static final List<Item> TAB = new ArrayList<>();

    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath(ID, p); }
    static BlockBehaviour.Properties p(Block like) { return BlockBehaviour.Properties.ofFullCopy(like); }
    static Item item(String n, Item i) { TAB.add(Registry.register(BuiltInRegistries.ITEM, id(n), i)); return i; }
    static <T extends Block> T block(String n, T b) {
        Registry.register(BuiltInRegistries.BLOCK, id(n), b);
        item(n, b instanceof WaterlilyBlock ? new PlaceOnWaterBlockItem(b, new Item.Properties()) : new BlockItem(b, new Item.Properties()));
        return b;
    }
    static Item food(String n, int hunger, float sat) {
        return item(n, new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(hunger).saturationModifier(sat).build())));
    }

    public static final Block UMBRAL_STONE = block("umbral_stone", new Block(p(Blocks.DEEPSLATE).mapColor(MapColor.COLOR_PURPLE)));
    public static final Block DUSKWOOD_LOG = block("duskwood_log", new RotatedPillarBlock(p(Blocks.DARK_OAK_LOG).mapColor(MapColor.COLOR_PURPLE)));
    public static final Block DUSKWOOD_LEAVES = block("duskwood_leaves", new XenoTrees.Leaves(p(Blocks.AZALEA_LEAVES).mapColor(MapColor.COLOR_MAGENTA)));
    public static final Block BLOOM_LEAVES = block("bloom_leaves", new XenoTrees.Leaves(p(Blocks.AZALEA_LEAVES).mapColor(MapColor.COLOR_PINK).lightLevel(s -> 9)));
    // leaf versions of every solid canopy block, so all trees decay naturally and drop saplings
    public static final Block CRYSTAL_LEAVES = block("crystal_leaves", new XenoTrees.Leaves(p(Blocks.AZALEA_LEAVES).mapColor(MapColor.COLOR_PURPLE).sound(net.minecraft.world.level.block.SoundType.AMETHYST).lightLevel(s -> 4)));
    public static final Block PRISM_LEAVES = block("prism_leaves", new XenoTrees.Leaves(p(Blocks.AZALEA_LEAVES).mapColor(MapColor.COLOR_MAGENTA).sound(net.minecraft.world.level.block.SoundType.GLASS)));
    public static final Block BULB_LEAVES = block("bulb_leaves", new XenoTrees.Leaves(p(Blocks.AZALEA_LEAVES).mapColor(MapColor.COLOR_PURPLE).sound(net.minecraft.world.level.block.SoundType.SHROOMLIGHT).lightLevel(s -> 12)));
    public static final Block DUSKWOOD_SAPLING = block("duskwood_sapling", new XenoTrees.Sapling("weald", List.of(5, 5, 1, 0, 0, 2, 7), p(Blocks.DARK_OAK_SAPLING)));
    public static final Block CRYSTAL_SAPLING = block("crystal_sapling", new XenoTrees.Sapling("crystal", List.of(0, 1, 1, 5), p(Blocks.CHERRY_SAPLING).lightLevel(s -> 5)));
    public static final Block PALE_SAPLING = block("pale_sapling", new XenoTrees.Sapling("pale", List.of(2, 0, 1), p(Blocks.BIRCH_SAPLING)));
    public static final Block GLOWBULB = block("glowbulb", new Block(p(Blocks.SHROOMLIGHT).mapColor(MapColor.COLOR_PURPLE)));
    public static final Block GLOWROOT = block("glowroot", new HangingRootsBlock(p(Blocks.HANGING_ROOTS).lightLevel(s -> 10)) {});
    public static final Block VIOLET_MOSS = block("violet_moss", new Block(p(Blocks.MOSS_BLOCK).mapColor(MapColor.COLOR_PURPLE)));
    public static final Block LILAC_FERN = block("lilac_fern", new TallGrassBlock(p(Blocks.FERN)) {});
    public static final Block LANTERN_BLOOM = block("lantern_bloom", new FlowerBlock(MobEffects.GLOWING, 8, p(Blocks.POPPY).lightLevel(s -> 12)));
    public static final Block GLOW_LILY = block("glow_lily", new WaterlilyBlock(p(Blocks.LILY_PAD).lightLevel(s -> 9)) {});
    public static final Block WHITE_REED = block("white_reed", new TallGrassBlock(p(Blocks.SHORT_GRASS)) {});
    public static final Block CHIME_CRYSTAL = block("chime_crystal", new AmethystBlock(p(Blocks.AMETHYST_BLOCK).lightLevel(s -> 6)));
    public static final Block CHIME_CLUSTER = block("chime_cluster", new AmethystClusterBlock(7, 3, p(Blocks.AMETHYST_CLUSTER)) {});
    // lumen vine: alien replacement for glow berries (weeping-vine growth, glowing bud at the tip)
    public static final Block LUMEN_VINE = block("lumen_vine", new WeepingVinesBlock(p(Blocks.WEEPING_VINES).mapColor(MapColor.COLOR_PURPLE).lightLevel(s -> 12)) {
        @Override protected Block getBodyBlock() { return LUMEN_VINE_PLANT; }
    });
    public static final Block LUMEN_VINE_PLANT = block("lumen_vine_plant", new WeepingVinesPlantBlock(p(Blocks.WEEPING_VINES_PLANT).mapColor(MapColor.COLOR_PURPLE).lightLevel(s -> 4)) {
        @Override protected GrowingPlantHeadBlock getHeadBlock() { return (GrowingPlantHeadBlock) LUMEN_VINE; }
    });
    // small 3D alien plants (models from tools/xeno_gen.py)
    public static final Block ORB_STALK = block("orb_stalk", new TallGrassBlock(p(Blocks.FERN).lightLevel(s -> 8)) {});
    public static final Block STAR_BLOOM = block("star_bloom", new FlowerBlock(MobEffects.NIGHT_VISION, 5, p(Blocks.POPPY).lightLevel(s -> 6)));
    public static final Block SPIRAL_FERN = block("spiral_fern", new TallGrassBlock(p(Blocks.FERN)) {});

    public static final Item RAW_FLANK = food("raw_flank", 3, 0.3f), COOKED_FLANK = food("cooked_flank", 8, 0.8f);

    public static final EntityType<Fleecebeast> FLEECEBEAST = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("fleecebeast"),
            EntityType.Builder.of(Fleecebeast::new, MobCategory.CREATURE).sized(1.1f, 1.6f).eyeHeight(1.4f).clientTrackingRange(10).build("fleecebeast"));
    public static final Item FLEECEBEAST_EGG = item("fleecebeast_spawn_egg", new SpawnEggItem(FLEECEBEAST, 0x4A3A5A, 0xD9C8FF, new Item.Properties()));

    public static final StructureType<Cathedral> CATHEDRAL = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id("cathedral"), () -> Cathedral.CODEC);
    public static final StructurePieceType PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, id("cathedral"),
            (StructurePieceType.ContextlessType) Cathedral.Piece::new);

    public static final StructureType<DreamTree.Giant> GIANT_TREE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id("giant_tree"), () -> DreamTree.Giant.CODEC);
    public static final StructurePieceType GIANT_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, id("giant_tree"),
            (StructurePieceType.ContextlessType) DreamTree.Piece::new);

    @Override
    public void onInitialize() {
        Registry.register(BuiltInRegistries.FEATURE, id("dream_tree"), new DreamTree.Tree());
        Registry.register(BuiltInRegistries.FEATURE, id("ground"), new XenoGround());
        Registry.register(BuiltInRegistries.FEATURE, id("spire"), new XenoFeatures.Spire());
        Registry.register(BuiltInRegistries.FEATURE, id("giant_lily"), new XenoFeatures.GiantLily());
        for (var e : java.util.Map.<String, net.minecraft.world.level.levelgen.feature.Feature<?>>of("cave_skin", new XenoCaves.Skin(),
                "crystal_stalactite", new XenoCaves.Stalactite(), "fungal_pillar", new XenoCaves.Pillar(), "crystal_reef", new XenoOcean.Reef(),
                "glow_kelp", new XenoOcean.GlowKelp(), "sea_arch", new XenoOcean.SeaArch()).entrySet())
            Registry.register(BuiltInRegistries.FEATURE, id(e.getKey()), e.getValue());
        FabricDefaultAttributeRegistry.register(FLEECEBEAST, Fleecebeast.createAttributes());
        net.minecraft.world.entity.SpawnPlacements.register(FLEECEBEAST, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.minecraft.world.entity.animal.Animal::checkAnimalSpawnRules);
        XenoHostile.init();
        XenoMobs.init();
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.NATURAL_BLOCKS).register(e -> TAB.forEach(e::accept));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("xenoworld"), net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup.builder()
                .title(net.minecraft.network.chat.Component.translatable("itemGroup.xenoworld")).icon(() -> new ItemStack(GLOWBULB))
                .displayItems((params, out) -> TAB.forEach(out::accept)).build());
    }
}
