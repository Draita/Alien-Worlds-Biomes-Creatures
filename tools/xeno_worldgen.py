"""Generate xenoworld worldgen JSON (MC 1.21.1). Run: python tools/xeno_worldgen.py"""
import json
from pathlib import Path

R = Path(__file__).resolve().parents[1]
D = R / "src" / "xenoworld" / "resources" / "data"
X = "xenoworld:"
OUT = []


def w(rel, obj):
    p = D / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(obj, indent=2) + "\n", encoding="utf-8")
    OUT.append(p)


def hx(s):
    return int(s, 16)


def bs(name, **props):
    return {"Name": name, "Properties": props} if props else {"Name": name}


def sp(name, **props):
    return {"type": "minecraft:simple_state_provider", "state": bs(name, **props)}


# vanilla mobs with an alien twin (XenoMobs.java): Xenoworld biomes spawn the twin
ALIENS = {"zombie", "husk", "drowned", "skeleton", "stray", "wither_skeleton", "creeper", "spider", "cave_spider", "enderman",
          "bat", "cow", "mooshroom", "pig", "sheep", "chicken", "wolf", "squid", "glow_squid"}


def entry(t, wt, mn, mx):
    if t.startswith("minecraft:") and t[10:] in ALIENS: t = "xenoworld:" + t[10:]
    return {"type": t, "weight": wt, "minCount": mn, "maxCount": mx}


AIR = {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}


def surf(n):
    return [{"type": "minecraft:count", "count": n}, {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]


def treep(n, grove=0):
    # grove>0: noise_based_count -> dense groves with empty clearings (noise scale grove blocks)
    c = ({"type": "minecraft:noise_based_count", "noise_to_count_ratio": n, "noise_factor": grove, "noise_offset": 0.15}
         if grove else {"type": "minecraft:count", "count": n})
    return [c, {"type": "minecraft:in_square"},
            {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0},
            {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"},
            {"type": "minecraft:block_predicate_filter", "predicate": {
                "type": "minecraft:matching_block_tag", "offset": [0, -1, 0], "tag": "minecraft:dirt"}},
            {"type": "minecraft:biome"}]


def mix(*pairs):
    return {"type": "minecraft:weighted_state_provider",
            "entries": [{"weight": wt, "data": bs(n)} for n, wt in pairs]}


def noisy(ratio, factor, offset=0.0):
    # noise-based count: bare stretches where noise+offset<=0, dense drifts elsewhere
    return [{"type": "minecraft:noise_based_count", "noise_to_count_ratio": ratio, "noise_factor": factor,
             "noise_offset": offset}, {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]


def rare(chance, n=1):
    return [{"type": "minecraft:rarity_filter", "chance": chance}] + surf(n)


def patch(state, tries, xz=7, y=3, pred=AIR):
    prov = state if "type" in state else {"type": "minecraft:simple_state_provider", "state": state}
    return {"type": "minecraft:random_patch", "config": {"tries": tries, "xz_spread": xz, "y_spread": y,
            "feature": {"feature": {"type": "minecraft:simple_block", "config": {
                "to_place": prov}},
                "placement": [{"type": "minecraft:block_predicate_filter", "predicate": pred}]}}}


def veg(replace, to_place, surface, chance, xz, depth_vr=12):
    return {"type": "minecraft:vegetation_patch", "config": {"replaceable": replace,
            "ground_state": sp("xenoworld:violet_moss"),
            "vegetation_feature": {"feature": {"type": "minecraft:simple_block", "config": {"to_place": to_place}},
                                   "placement": []},
            "surface": surface, "depth": 1, "vertical_range": depth_vr, "extra_bottom_block_chance": 0.0,
            "extra_edge_column_chance": 0.3, "vegetation_chance": chance,
            "xz_radius": {"type": "minecraft:uniform", "min_inclusive": xz[0], "max_inclusive": xz[1]}}}


def scan_place(direction, ys):
    return [{"type": "minecraft:rarity_filter", "chance": 3}, {"type": "minecraft:count", "count": 40}, {"type": "minecraft:in_square"},
            {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
             "min_inclusive": {"above_bottom": 0}, "max_inclusive": {"absolute": 256}}},
            {"type": "minecraft:environment_scan", "direction_of_search": direction, "max_steps": 12,
             "target_condition": {"type": "minecraft:solid"}, "allowed_search_condition": AIR},
            {"type": "minecraft:random_offset", "xz_spread": 0, "y_spread": ys},
            {"type": "minecraft:biome"}]


def tree(trunk, foliage, trunk_placer, foliage_placer, minimum, decorators=()):
    return {"type": "minecraft:tree", "config": {"dirt_provider": sp("minecraft:dirt"),
            "trunk_provider": trunk, "foliage_provider": foliage, "minimum_size": minimum,
            "decorators": list(decorators), "trunk_placer": trunk_placer, "foliage_placer": foliage_placer,
            "ignore_vines": True, "force_dirt": False}}


DUSK_LOG = sp("xenoworld:duskwood_log", axis="y")
DUSK_LEAVES = sp("xenoworld:duskwood_leaves", distance="7", persistent="false", waterlogged="false")


def glowbulb_att(prob):
    return {"type": "minecraft:attached_to_leaves", "probability": prob, "exclusion_radius_xz": 0,
            "exclusion_radius_y": 0, "required_empty_blocks": 1, "block_provider": sp("xenoworld:glowbulb"),
            "directions": ["down"]}


# ---- configured + placed features ----
CF, PF = {}, {}

CF["duskwood_giant"] = {"type": "xenoworld:dream_tree", "config": {"sizes": [0, 2, 7, 2], "palette": "weald"}}
PF["duskwood_giant"] = treep(5, 80)

CF["duskwood_small"] = {"type": "xenoworld:dream_tree", "config": {"sizes": [5, 5, 1, 0], "palette": "weald"}}
PF["duskwood_small"] = treep(10, 80)

CF["weald_moss_patch"] = {"type": "minecraft:vegetation_patch", "config": {"replaceable": "#minecraft:dirt",
    "ground_state": sp("xenoworld:violet_moss"),
    "vegetation_feature": {"feature": {"type": "minecraft:simple_block", "config": {
        "to_place": sp("xenoworld:lilac_fern")}}, "placement": []},
    "surface": "floor", "depth": 1, "vertical_range": 5, "extra_bottom_block_chance": 0.0,
    "extra_edge_column_chance": 0.3, "vegetation_chance": 0.5,
    "xz_radius": {"type": "minecraft:uniform", "min_inclusive": 3, "max_inclusive": 6}}}
PF["weald_moss_patch"] = noisy(3, 60, -0.1)

CF["weald_fern_patch"] = patch(mix(("xenoworld:lilac_fern", 6), ("xenoworld:spiral_fern", 4),
    ("xenoworld:star_bloom", 2), ("xenoworld:orb_stalk", 1), ("xenoworld:lantern_bloom", 1)), 48, xz=6)
PF["weald_fern_patch"] = noisy(6, 45, -0.1)
CF["weald_bloom_patch"] = patch(mix(("xenoworld:lantern_bloom", 3), ("xenoworld:orb_stalk", 1)), 12)
PF["weald_bloom_patch"] = rare(3, 1)

CF["crystal_spire"] = {"type": "xenoworld:spire", "config": {}}
PF["crystal_spire"] = [{"type": "minecraft:rarity_filter", "chance": 2}, {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"}, {"type": "minecraft:biome"}]

CF["crystal_tree"] = {"type": "xenoworld:dream_tree", "config": {"sizes": [0, 1, 1, 5], "palette": "crystal"}}
PF["crystal_tree"] = treep(2)

CF["chime_cluster_patch"] = patch(bs("xenoworld:chime_cluster", facing="up", waterlogged="false"), 24)
PF["chime_cluster_patch"] = surf(2)
CF["spires_fern_patch"] = patch(mix(("xenoworld:lilac_fern", 5), ("xenoworld:spiral_fern", 3),
    ("xenoworld:star_bloom", 3), ("xenoworld:orb_stalk", 1)), 24, xz=6)
PF["spires_fern_patch"] = noisy(3, 40, -0.05)

CF["pale_tree"] = {"type": "xenoworld:dream_tree", "config": {"sizes": [2, 0, 1], "palette": "pale"}}
PF["pale_tree"] = treep(1)

CF["giant_lily"] = {"type": "xenoworld:giant_lily", "config": {}}
PF["giant_lily"] = surf(4)

CF["glow_lily_patch"] = patch(bs("xenoworld:glow_lily"), 10, pred={"type": "minecraft:all_of", "predicates": [
    AIR, {"type": "minecraft:matching_fluids", "offset": [0, -1, 0], "fluids": "minecraft:water"}]})
PF["glow_lily_patch"] = surf(8)
CF["white_reed_patch"] = patch(mix(("xenoworld:white_reed", 8), ("xenoworld:star_bloom", 1)), 48, xz=6)
PF["white_reed_patch"] = noisy(3, 35, -0.05)
CF["mirror_fern_patch"] = patch(mix(("xenoworld:lilac_fern", 5), ("xenoworld:star_bloom", 2),
    ("xenoworld:white_reed", 3), ("xenoworld:orb_stalk", 1)), 24, xz=6)
PF["mirror_fern_patch"] = noisy(2, 50, -0.05)

# glass sea (deep ocean) + cave decor
OCEAN = [{"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR_WG"},
         {"type": "minecraft:biome"}]
for n, pl in (("crystal_reef", [{"type": "minecraft:count", "count": 2}] + OCEAN),
              ("glow_kelp", [{"type": "minecraft:count", "count": 3}] + OCEAN),
              ("sea_arch", [{"type": "minecraft:rarity_filter", "chance": 12}] + OCEAN)):
    CF[n] = {"type": X + n, "config": {}}
    PF[n] = pl
CAVE_Y = {"type": "minecraft:height_range", "height": {"type": "minecraft:uniform",
          "min_inclusive": {"absolute": -50}, "max_inclusive": {"absolute": 40}}}
for n, pl in (("cave_skin", [{"type": "minecraft:count", "count": 1}, {"type": "minecraft:in_square"},
                             {"type": "minecraft:biome"}]),
              ("crystal_stalactite", [{"type": "minecraft:count", "count": 6}, {"type": "minecraft:in_square"},
                                      CAVE_Y, {"type": "minecraft:biome"}]),
              ("fungal_pillar", [{"type": "minecraft:rarity_filter", "chance": 3}, {"type": "minecraft:count", "count": 2},
                                 {"type": "minecraft:in_square"}, CAVE_Y, {"type": "minecraft:biome"}])):
    CF[n] = {"type": X + n, "config": {}}
    PF[n] = pl

CF["glowroot_ceiling"] = veg("#minecraft:moss_replaceable", sp("xenoworld:glowroot", waterlogged="false"),
                             "ceiling", 0.45, (4, 7))
PF["glowroot_ceiling"] = scan_place("up", -1)
CF["violet_moss_floor"] = veg("#minecraft:moss_replaceable", sp("xenoworld:lilac_fern"), "floor", 0.6, (4, 7))
PF["violet_moss_floor"] = scan_place("down", 1)

for name in CF:
    w(f"xenoworld/worldgen/configured_feature/{name}.json", CF[name])
    w(f"xenoworld/worldgen/placed_feature/{name}.json", {"feature": X + name, "placement": PF[name]})

# ---- biomes ----
KEYS = ["monster", "creature", "ambient", "axolotls", "underground_water_creature", "water_creature",
        "water_ambient", "misc"]
M = "minecraft:"
STD = [("minecraft:spider", 100, 4, 4), ("minecraft:zombie", 95, 4, 4), ("minecraft:zombie_villager", 5, 1, 1),
       ("minecraft:skeleton", 100, 4, 4), ("minecraft:creeper", 100, 4, 4), ("minecraft:slime", 100, 4, 4),
       ("minecraft:enderman", 10, 1, 4), ("minecraft:witch", 5, 1, 1)]
ORES = ["minecraft:ore_dirt", "minecraft:ore_gravel", "minecraft:ore_granite_upper", "minecraft:ore_granite_lower",
        "minecraft:ore_diorite_upper", "minecraft:ore_diorite_lower", "minecraft:ore_andesite_upper",
        "minecraft:ore_andesite_lower", "minecraft:ore_tuff", "minecraft:ore_coal_upper", "minecraft:ore_coal_lower",
        "minecraft:ore_iron_upper", "minecraft:ore_iron_middle", "minecraft:ore_iron_small", "minecraft:ore_gold",
        "minecraft:ore_gold_lower", "minecraft:ore_redstone", "minecraft:ore_redstone_lower", "minecraft:ore_diamond",
        "minecraft:ore_diamond_medium", "minecraft:ore_diamond_large", "minecraft:ore_diamond_buried",
        "minecraft:ore_lapis", "minecraft:ore_lapis_buried", "minecraft:ore_copper", "minecraft:underwater_magma",
        "minecraft:disk_sand", "minecraft:disk_clay", "minecraft:disk_gravel"]
CARVERS = ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]


def feats(f9, ud=()):
    return [[], ["minecraft:lake_lava_underground", "minecraft:lake_lava_surface"], ["minecraft:amethyst_geode"],
            [], [], [], ORES, list(ud),
            ["minecraft:spring_water", "minecraft:spring_lava"], f9, ["minecraft:freeze_top_layer"]]


def biome(precip, temp, down, sky, fog, water, wfog, grass, foliage, f9, spawn=None, particle=None, ud=()):
    eff = {"sky_color": hx(sky), "water_color": hx(water), "water_fog_color": hx(wfog), "fog_color": hx(fog),
           "grass_color": hx(grass), "foliage_color": hx(foliage)}
    if particle:
        eff["particle"] = {"options": {"type": particle[0]}, "probability": particle[1]}
    eff["mood_sound"] = {"sound": "minecraft:ambient.cave", "tick_delay": 6000, "block_search_extent": 8,
                         "offset": 2.0}
    spawners = {k: [] for k in KEYS}
    spawners["monster"] = [entry(*e) for e in STD]
    spawners["ambient"] = [entry("minecraft:bat", 10, 8, 8)]
    for k, v in (spawn or {}).items():
        spawners[k] = [entry(*e) for e in v]
    return {"has_precipitation": precip, "temperature": temp, "downfall": down, "effects": eff,
            "carvers": {"air": CARVERS}, "features": feats(f9, ud), "spawners": spawners, "spawn_costs": {}, "creature_spawn_probability": 0.6}


BIOMES = {
    "lantern_weald": biome(True, 0.8, 0.9, "5A4290", "7C62B4", "4A3478", "2A1E40", "7A58A8", "5E4A9A",
        [X + "duskwood_giant", X + "duskwood_small", X + "weald_moss_patch", X + "weald_fern_patch",
         X + "weald_bloom_patch"],
        {"creature": [(X + "fleecebeast", 12, 2, 4), (M + "sheep", 8, 2, 4), (M + "pig", 8, 2, 4), (M + "cow", 8, 2, 4), (M + "chicken", 8, 2, 4), (M + "wolf", 4, 2, 4), (M + "frog", 2, 2, 3)]},
        ("minecraft:spore_blossom_air", 0.01)),
    "resonant_spires": biome(False, 0.5, 0.2, "3A3560", "9C98B8", "3C3E66", "1A1A30", "B4B0C8", "9ED8E0",
        [X + "crystal_spire", X + "crystal_tree", X + "chime_cluster_patch", X + "spires_fern_patch"],
        {"creature": [(X + "fleecebeast", 6, 2, 3), (M + "cow", 6, 2, 4), (M + "sheep", 6, 2, 4), (M + "wolf", 5, 2, 4), (M + "chicken", 4, 2, 3)]}, ("minecraft:white_ash", 0.02)),
    "mirror_lakes": biome(True, 0.6, 0.8, "D0C8D8", "DDD6E6", "0A0812", "050408", "8C8098", "D8D0C0",
        [X + "pale_tree", X + "giant_lily", X + "glow_lily_patch", X + "white_reed_patch", X + "mirror_fern_patch"],
        {"creature": [(M + "frog", 6, 2, 4), (M + "chicken", 8, 2, 4), (M + "pig", 6, 2, 4), (M + "cow", 6, 2, 4), (M + "sheep", 4, 2, 3)],
         "water_creature": [("minecraft:squid", 4, 1, 4)],
         "underground_water_creature": [("minecraft:glow_squid", 10, 4, 6)]}),
    "glowroot_hollows": biome(True, 0.5, 0.5, "6B4FA0", "2A1C44", "3C2E5C", "1A1620", "9A64D0", "B070E8",
        [X + "glowroot_ceiling", X + "violet_moss_floor"],
        {"axolotls": [("minecraft:axolotl", 10, 4, 6)],
         "underground_water_creature": [("minecraft:glow_squid", 10, 4, 6)]},
        ("minecraft:spore_blossom_air", 0.008),
        ud=[X + "cave_skin", X + "crystal_stalactite", X + "fungal_pillar"]),
    "glass_sea": biome(True, 0.5, 0.5, "2E2A50", "50487A", "1E2448", "0A0C1E", "6A6090", "5A8A9A",
        [X + "crystal_reef", X + "glow_kelp", X + "sea_arch"],
        {"water_creature": [("minecraft:squid", 6, 1, 4)],
         "underground_water_creature": [("minecraft:glow_squid", 10, 4, 6)]}),
}
# top-layer ground re-skin (XenoGround.java) for every surface biome
for name in ("lantern_weald", "resonant_spires", "mirror_lakes", "glass_sea"):
    CF[name + "_ground"] = {"type": "xenoworld:ground", "config": {"biome": name}}
    w(f"xenoworld/worldgen/configured_feature/{name}_ground.json", CF[name + "_ground"])
    w(f"xenoworld/worldgen/placed_feature/{name}_ground.json", {"feature": X + name + "_ground", "placement": []})
    BIOMES[name]["features"][10] = [X + name + "_ground"] + BIOMES[name]["features"][10]
for name, obj in BIOMES.items():
    w(f"xenoworld/worldgen/biome/{name}.json", obj)

# ---- structures ----
for name, palette, tag, salt in [("echo_cathedral", "echo", "has_echo_cathedral", 71011),
                                 ("overgrown_cathedral", "overgrown", "has_overgrown_cathedral", 71012)]:
    w(f"xenoworld/worldgen/structure/{name}.json", {"type": "xenoworld:cathedral", "biomes": f"#{X}{tag}",
        "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "none",
        "palette": palette})
    w(f"xenoworld/worldgen/structure_set/{name}.json", {"structures": [{"structure": X + name, "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": 26, "separation": 9, "salt": salt,
                      **({"exclusion_zone": {"other_set": X + "skyarch", "chunk_count": 5}} if palette == "overgrown" else {})}})
for name, size, palette, biomes, salt in [("skyarch", 4, "weald", ["lantern_weald"], 71021),
                                          ("pale_giant", 3, "pale", ["mirror_lakes"], 71023)]:
    w(f"xenoworld/worldgen/structure/{name}.json", {"type": "xenoworld:giant_tree", "biomes": f"#{X}has_{name}",
        "step": "surface_structures", "spawn_overrides": {}, "terrain_adaptation": "none", "size": size, "palette": palette})
    w(f"xenoworld/worldgen/structure_set/{name}.json", {"structures": [{"structure": X + name, "weight": 1}],
        "placement": {"type": "minecraft:random_spread", "spacing": 18, "separation": 7, "salt": salt}})
    w(f"xenoworld/tags/worldgen/biome/has_{name}.json", {"values": [X + b for b in biomes]})
w("xenoworld/tags/worldgen/biome/has_echo_cathedral.json", {"values": [X + "resonant_spires"]})
w("xenoworld/tags/worldgen/biome/has_overgrown_cathedral.json", {"values": [X + "lantern_weald"]})

# ---- world preset ----
def bent(b, humidity, cont, depth):
    return {"biome": X + b, "parameters": {"temperature": [-1, 1], "humidity": humidity, "continentalness": cont,
            "erosion": [-1, 1], "weirdness": [-1, 1], "depth": depth, "offset": 0}}


biome_list = [bent("lantern_weald", [0, 1], [-0.11, 1], 0), bent("lantern_weald", [0, 1], [-0.11, 1], 1),
              bent("resonant_spires", [-1, 0], [-0.11, 1], 0), bent("resonant_spires", [-1, 0], [-0.11, 1], 1),
              bent("mirror_lakes", [-1, 1], [-0.19, -0.11], 0), bent("mirror_lakes", [-1, 1], [-0.19, -0.11], 1),
              bent("glass_sea", [-1, 1], [-1.2, -0.19], 0), bent("glass_sea", [-1, 1], [-1.2, -0.19], 1),
              bent("glowroot_hollows", [-1, 1], [-1.2, 1], [0.2, 0.9])]
w("xenoworld/worldgen/world_preset/alien.json", {"dimensions": {
    "minecraft:overworld": {"type": "minecraft:overworld", "generator": {"type": "minecraft:noise",
        "settings": "minecraft:overworld", "biome_source": {"type": "minecraft:multi_noise", "biomes": biome_list}}},
    "minecraft:the_nether": {"type": "minecraft:the_nether", "generator": {"type": "minecraft:noise",
        "settings": "minecraft:nether", "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:nether"}}},
    "minecraft:the_end": {"type": "minecraft:the_end", "generator": {"type": "minecraft:noise",
        "settings": "minecraft:end", "biome_source": {"type": "minecraft:the_end"}}}}})
w("minecraft/tags/worldgen/world_preset/normal.json", {"replace": False, "values": [X + "alien"]})

# ---- verify every written file parses ----
for p in OUT:
    json.loads(p.read_text(encoding="utf-8"))
print(f"wrote and parsed {len(OUT)} files under {D}")
