"""Generate xenoworld resources (textures, models, lang, data). Run from repo root: python tools/xeno_gen.py"""
import io, json, math, random, re, zipfile
from collections import Counter
from pathlib import Path
from PIL import Image, ImageDraw
import colorsys

R = Path(__file__).resolve().parents[1]
RES = R / "src" / "xenoworld" / "resources"
RNG = random.Random(1337)
WRITTEN = Counter()
M = "xenoworld:block/"

def hx(s): return tuple(int(s[i:i + 2], 16) for i in (0, 2, 4))
VIOLET, BONE, OBS, LILAC, WHITE, TEAL = hx("4A3A5A"), hx("C8BFAE"), hx("1A1620"), hx("D9C8FF"), (255, 255, 255), hx("2E4A52")
TEAL_ACC = hx("5FE0E0")

def mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3))

def new(): return Image.new("RGBA", (16, 16), (0, 0, 0, 0))

def paint(fn):
    img = new(); px = img.load()
    for y in range(16):
        for x in range(16):
            c = fn(x, y)
            if c is not None: px[x, y] = (*c, 255)
    return img

def lum(img, lo=0.55):
    img = img.convert("RGBA"); px = img.load()
    L = {(x, y): 0.299 * px[x, y][0] + 0.587 * px[x, y][1] + 0.114 * px[x, y][2] for y in range(img.height) for x in range(img.width) if px[x, y][3] > 0}
    if not L: return img
    a, b = min(L.values()), max(L.values())
    for (x, y), v in L.items():
        g = round(255 * (lo + (1 - lo) * ((v - a) / (b - a) if b > a else 1)))
        px[x, y] = (g, g, g, px[x, y][3])
    return img

def out(rel, data):
    p = RES / rel; p.parent.mkdir(parents=True, exist_ok=True)
    if isinstance(data, Image.Image): data.save(p)
    else: p.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    WRITTEN[p.parent.relative_to(RES).as_posix()] += 1

def _retexed():  # texture paths xeno_retex.py owns (its MAP plus _2/_3 VARIANTS), parsed so retex's jar work is not run here
    src = (Path(__file__).parent / "xeno_retex.py").read_text(encoding="utf-8")
    base = re.findall(r'^\s+"((?:block|item|entity)/[a-z_]+)": \(', src, re.M)
    var = re.findall(r'"((?:block|item|entity)/[a-z_]+)": \[', re.search(r"VARIANTS = \{(.*?)\n\}", src, re.S).group(1))
    return set(base) | {f"{v}_{k}" for v in var for k in (2, 3)}
RETEXED = _retexed()

def tex(rel, img):  # write a procedural texture unless retex already made one there
    if rel in RETEXED and (RES / f"assets/xenoworld/textures/{rel}.png").exists(): return
    out(f"assets/xenoworld/textures/{rel}.png", img)

# ---- textures ----
def umbral_stone():
    def f(x, y):
        c = mix(OBS, VIOLET, RNG.random() * 0.6)
        return mix(VIOLET, BONE, 0.25 + RNG.random() * 0.2) if RNG.random() < 0.08 else c
    return paint(f)

def duskwood_log():
    cols = [RNG.random() for _ in range(16)]
    return paint(lambda x, y: mix(OBS, VIOLET, cols[x] * 0.8 + RNG.random() * 0.15))

def duskwood_log_top():
    def f(x, y):
        ring = int(math.hypot(x - 7.5, y - 7.5) * 1.2) % 2
        c = mix(VIOLET, OBS, 0.25 + 0.35 * ring)
        return mix(c, BONE, 0.3) if RNG.random() < 0.05 else c
    return paint(f)

def duskwood_leaves():
    blobs = [(RNG.uniform(2, 14), RNG.uniform(2, 14), RNG.uniform(3, 5)) for _ in range(7)]
    def f(x, y):
        if not any(math.hypot(x - cx, y - cy) <= r for cx, cy, r in blobs) or RNG.random() < 0.2: return None
        return mix(VIOLET, LILAC, RNG.random() * 0.55)
    return paint(f)

def bloom_leaves():
    blobs = [(RNG.uniform(2, 14), RNG.uniform(2, 14), RNG.uniform(3, 5)) for _ in range(7)]
    def f(x, y):
        if not any(math.hypot(x - cx, y - cy) <= r for cx, cy, r in blobs) or RNG.random() < 0.2: return None
        return mix(VIOLET, LILAC, RNG.random() * 0.55)
    return paint(f)

def glowbulb():
    def f(x, y):
        d = math.hypot(x - 7.5, y - 7.5)
        return mix(LILAC, WHITE, 1 - d / 6) if d <= 6 else mix(VIOLET, LILAC, 0.35 + RNG.random() * 0.2)
    return paint(f)

def violet_moss():
    def f(x, y):
        c = mix(VIOLET, OBS, 0.3 + RNG.random() * 0.4)
        return mix(c, LILAC, 0.3) if RNG.random() < 0.25 else c
    return paint(f)

def chime_crystal():
    seeds = [(RNG.uniform(0, 16), RNG.uniform(0, 16), RNG.random()) for _ in range(7)]
    def f(x, y):
        (d0, t0), (d1, _) = sorted((math.hypot(x - sx, y - sy), t) for sx, sy, t in seeds)[:2]
        c = mix(VIOLET, LILAC, t0)
        return mix(c, OBS, 0.5) if d1 - d0 < 0.9 else c
    return paint(f)

def glowroot():
    img = new(); d = ImageDraw.Draw(img)
    for _ in range(5):
        x, n, ph = RNG.randint(1, 14), RNG.randint(8, 15), RNG.uniform(0, 6)
        d.line([(x + round(math.sin(y * 0.7 + ph)), y) for y in range(n)], fill=(*mix(LILAC, BONE, RNG.random() * 0.4), 255))
    return img

def lilac_fern():
    img = new(); d = ImageDraw.Draw(img)
    d.line([(8, 15), (8, 1)], fill=(*mix(OBS, VIOLET, 0.6), 255))
    for y in range(3, 15, 2):
        L = 5 - (y - 3) // 4
        c = (*mix(VIOLET, LILAC, 0.5 + RNG.random() * 0.5), 255)
        d.line([(8, y), (8 - L, y - 2)], fill=c); d.line([(8, y), (8 + L, y - 2)], fill=c)
    return img

def lantern_bloom():
    img = new(); d = ImageDraw.Draw(img)
    d.line([(8, 15), (8, 7)], fill=(*mix(OBS, VIOLET, 0.6), 255))
    d.ellipse([4, 1, 11, 8], fill=(*mix(LILAC, WHITE, 0.4), 255))
    d.ellipse([6, 3, 9, 6], fill=(*WHITE, 255))
    return img

def glow_lily():
    img = new(); px = img.load()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 7.5)
            if d <= 7.6: px[x, y] = (*mix(TEAL, VIOLET, d / 8 + RNG.random() * 0.1), 255)
    d = ImageDraw.Draw(img)
    for a in range(0, 360, 45):
        t = math.radians(a)
        d.line([(7.5, 7.5), (7.5 + 6.5 * math.cos(t), 7.5 + 6.5 * math.sin(t))], fill=(*LILAC, 255))
    return img

def white_reed():
    img = new(); d = ImageDraw.Draw(img)
    for x in (3, 7, 11, 13):
        top = RNG.randint(0, 4)
        d.line([(x, 15), (x, top)], fill=(*mix(BONE, WHITE, RNG.random() * 0.3), 255))
        for y in range(top + 3, 15, 4): d.point((x, y), fill=(*mix(BONE, VIOLET, 0.3), 255))
    return img

def chime_cluster():
    img = new(); d = ImageDraw.Draw(img)
    for x, h, w in ((4, 11, 2.5), (8, 15, 3), (12, 9, 2)):
        top = 15 - h
        d.polygon([(x - w, 15), (x, top), (x + w, 15)], fill=(*mix(VIOLET, LILAC, 0.4 + RNG.random() * 0.4), 255))
        d.polygon([(x - w, 15), (x, top), (x, 15)], fill=(*mix(VIOLET, OBS, 0.3), 255))
    return img

def lumen_vine(head):
    img = new(); d = ImageDraw.Draw(img)
    for y in range(16): d.point((8 + round(math.sin(y * 0.6)), y), fill=(*mix(VIOLET, OBS, 0.3), 255))
    if head: d.ellipse([6, 8, 10, 13], fill=(*LILAC, 255)); d.point((8, 10), fill=(*WHITE, 255))
    return img

def orb_stalk():
    return paint(lambda x, y: mix(OBS, VIOLET, 0.3 + 0.5 * y / 15 + RNG.random() * 0.15))

def orb_stalk_orb():
    def f(x, y):
        d = math.hypot(x - 7.5, y - 7.5) / 10.6
        c = mix(WHITE, LILAC, d * 1.4)
        return mix(c, TEAL_ACC, 0.5) if RNG.random() < 0.08 else c
    return paint(f)

def star_bloom():  # star icon; petal bars sample its centre rows
    img = new(); d = ImageDraw.Draw(img)
    for x in range(16):
        d.point((x, 7), fill=(*mix(LILAC, WHITE, abs(x - 7.5) / 8 * 0.3), 255)); d.point((x, 8), fill=(*mix(LILAC, TEAL_ACC, abs(x - 7.5) / 8), 255))
    for a in (0, 45, 90, 135):
        t = math.radians(a); d.line([(7.5 - 7.5 * math.cos(t), 7.5 - 7.5 * math.sin(t)), (7.5 + 7.5 * math.cos(t), 7.5 + 7.5 * math.sin(t))], fill=(*LILAC, 255))
    d.ellipse([6, 6, 9, 9], fill=(*WHITE, 255))
    return img

def star_bloom_core():
    return paint(lambda x, y: mix(WHITE, TEAL_ACC, math.hypot(x - 7.5, y - 7.5) / 11 + RNG.random() * 0.1))

def hue_variant(img, shift, flip):
    img = img.copy(); px = img.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if a:
                h, sat, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
                px[x, y] = (*(round(c * 255) for c in colorsys.hsv_to_rgb((h + shift) % 1, sat, v)), a)
    return img.transpose(Image.FLIP_LEFT_RIGHT) if flip else img

def flank(a, b):
    def f(x, y):
        if 13 <= x <= 15 and 12 <= y <= 14: return BONE
        if ((x - 7) / 6.5) ** 2 + ((y - 7) / 5) ** 2 > 1: return None
        return mix(mix(a, b, RNG.random() * 0.6), BONE, 0.5) if RNG.random() < 0.08 else mix(a, b, RNG.random() * 0.6)
    return paint(f)

def fleecebeast():
    jar = Path.home() / ".gradle/caches/fabric-loom/1.21.1/minecraft-client.jar"
    with zipfile.ZipFile(jar) as z:
        src = Image.open(io.BytesIO(z.read("assets/minecraft/textures/entity/sheep/sheep.png"))).convert("RGBA")
    img = src.copy(); px = img.load(); w, h = img.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a: px[x, y] = (*mix(VIOLET, LILAC, (0.299 * r + 0.587 * g + 0.114 * b) / 255), a)
    for _ in range(14):
        cx, cy = RNG.randrange(w - 1), RNG.randrange(h - 1)
        for dx in (0, 1):
            for dy in (0, 1):
                if px[cx + dx, cy + dy][3] == 255: px[cx + dx, cy + dy] = (*BONE, 255)
    return img

# ---- json helpers ----
def single(n): return {"variants": {"": {"model": M + n}}}
def tinted(n): return n.removesuffix("_2").removesuffix("_3") in TINT
def cube(n): return {"parent": "minecraft:block/leaves" if tinted(n) else "minecraft:block/cube_all", "textures": {"all": M + n}}
def cross(n): return {"parent": "minecraft:block/tinted_cross" if tinted(n) else "minecraft:block/cross", "textures": {"cross": M + n}}
def generated(tex): return {"parent": "minecraft:item/generated", "textures": {"layer0": tex}}
def drop_self(n):
    return {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": f"xenoworld:{n}"}], "conditions": [{"condition": "minecraft:survives_explosion"}]}]}
def shear_drop(n):
    entry = lambda pred: {"type": "minecraft:item", "name": f"xenoworld:{n}", "conditions": [{"condition": "minecraft:match_tool", "predicate": pred}]}
    silk = {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}
    return {"type": "minecraft:block", "pools": [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [entry({"items": "minecraft:shears"}), entry(silk)]}]}]}
def leaf_drop(n):
    sap = f"xenoworld:{SAP_OF[n]}"
    mt = lambda pred: {"condition": "minecraft:match_tool", "predicate": pred}
    silk = {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}
    ss = {"condition": "minecraft:any_of", "terms": [mt({"items": "minecraft:shears"}), mt(silk)]}
    bonus = lambda ch: {"condition": "minecraft:table_bonus", "enchantment": "minecraft:fortune", "chances": ch}
    return {"type": "minecraft:block", "pools": [
        {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": f"xenoworld:{n}", "conditions": [ss]},
            {"type": "minecraft:item", "name": sap, "conditions": [{"condition": "minecraft:survives_explosion"}, bonus([0.05, 0.0625, 0.083333336, 0.1])]}]}]},
        {"rolls": 1.0, "bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:inverted", "term": ss}], "entries": [
            {"type": "minecraft:item", "name": "minecraft:stick", "conditions": [bonus([0.02, 0.022222223, 0.025, 0.033333335, 0.1])],
             "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1.0, "max": 2.0}, "add": False}, {"function": "minecraft:explosion_decay"}]}]}]}
def is_fire(): return {"condition": "minecraft:entity_properties", "entity": "this", "predicate": {"flags": {"is_on_fire": True}}}

def pick(n):  # blockstate: 3 texture variants x 4 rotations, equal weight
    return {"variants": {"": [{"model": M + m, "y": y} for m in (n, n + "_2", n + "_3") for y in (0, 90, 180, 270)]}}

def box(f, t, tex, uv=None):
    sz = [t[i] - f[i] for i in range(3)]
    u = lambda a, b: uv or [0, 0, round(a, 3), round(b, 3)]
    return {"from": f, "to": t, "faces": {
        "north": {"uv": u(sz[0], sz[1]), "texture": tex}, "south": {"uv": u(sz[0], sz[1]), "texture": tex},
        "east": {"uv": u(sz[2], sz[1]), "texture": tex}, "west": {"uv": u(sz[2], sz[1]), "texture": tex},
        "up": {"uv": u(sz[0], sz[2]), "texture": tex}, "down": {"uv": u(sz[0], sz[2]), "texture": tex}}}

def orb_model(sfx, h, orbs):
    els = [box([7.5, 0, 7.5], [8.5, h, 8.5], "#stalk", [7, 0, 8, h])]
    for ox, oy, oz in orbs: els.append(box([ox, oy, oz], [ox + 3, oy + 3, oz + 3], "#orb", [6, 6, 9, 9]))
    return {"ambientocclusion": False, "textures": {"stalk": M + "orb_stalk" + sfx, "orb": M + "orb_stalk_orb" + sfx, "particle": M + "orb_stalk_orb" + sfx}, "elements": els}

def star_model(sfx, h, L, angles):
    els = [box([7.5, 0, 7.5], [8.5, h, 8.5], "#stem", [7, 0, 8, h])]
    for kind, a in [(0, 0), (1, 0)] + [(0, a) for a in angles]:  # flat 0.1-high bars: x-bar, z-bar, plus rotated x-bars
        if kind == 0: f, t, uv = [8 - L, h, 7], [8 + L, h + 0.1, 9], [0, 7, 16, 9]
        else: f, t, uv = [7, h + 0.05, 8 - L], [9, h + 0.15, 8 + L], [7, 0, 9, 16]
        e = box(f, t, "#petal", uv); e["faces"] = {k: v for k, v in e["faces"].items() if k in ("up", "down")}
        if a: e["rotation"] = {"origin": [8, h, 8], "axis": "y", "angle": a}
        els.append(e)
    els.append(box([6.5, h - 1, 6.5], [9.5, h + 2, 9.5], "#core", [6, 6, 9, 9]))
    return {"ambientocclusion": False, "textures": {"stem": M + "orb_stalk" + sfx, "petal": M + "star_bloom" + sfx, "core": M + "star_bloom_core" + sfx, "particle": M + "star_bloom" + sfx}, "elements": els}

ORB_V = [("", 10, [(6.5, 10, 6.5)]), ("_2", 7, [(5, 7, 7), (8, 8.5, 5.5)]), ("_3", 12, [(6.5, 12, 6.5), (4.5, 9, 8.5), (9, 8, 4.5)])]
STAR_V = [("", 6, 6, [-45, 45]), ("_2", 8, 5.5, [-22.5, 22.5]), ("_3", 4, 7, [-45, 22.5, 45])]
NEWPLANTS = {"orb_stalk": "Orb Stalk", "star_bloom": "Star Bloom", "spiral_fern": "Spiral Fern", "lumen_vine": "Lumen Vine", "lumen_vine_plant": "Lumen Vine Plant"}
VARIANT_TEX = ["lilac_fern", "lantern_bloom", "white_reed", "glowroot", "glow_lily", "spiral_fern", "lumen_vine", "lumen_vine_plant", "orb_stalk", "orb_stalk_orb", "star_bloom", "star_bloom_core"]

CUBE = ["umbral_stone", "glowbulb", "violet_moss", "chime_crystal"]
CROSS = ["glowroot", "lilac_fern", "lantern_bloom", "white_reed", "spiral_fern"]
TINT = ["violet_moss", "duskwood_leaves", "crystal_leaves", "lilac_fern", "spiral_fern"]  # biome-tinted at runtime: grey luminance textures + tintindex 0 models
NEWLEAVES = ["crystal_leaves", "prism_leaves", "bulb_leaves"]
LEAVES = ["duskwood_leaves", "bloom_leaves"] + NEWLEAVES
SAPLINGS = ["duskwood_sapling", "crystal_sapling", "pale_sapling"]
SAP_OF = {"duskwood_leaves": "duskwood_sapling", "bulb_leaves": "duskwood_sapling", "bloom_leaves": "pale_sapling", "crystal_leaves": "crystal_sapling", "prism_leaves": "crystal_sapling"}
SHEAR = ["glowroot", "lilac_fern", "white_reed", "chime_cluster"]
BLOCKS = {"umbral_stone": "Umbral Stone", "duskwood_log": "Duskwood Log", "duskwood_leaves": "Duskwood Leaves", "bloom_leaves": "Bloom Leaves",
          "glowbulb": "Glowbulb", "glowroot": "Glowroot", "violet_moss": "Violet Moss", "lilac_fern": "Lilac Fern",
          "lantern_bloom": "Lantern Bloom", "glow_lily": "Glow Lily", "white_reed": "White Reed",
          "chime_crystal": "Chime Crystal", "chime_cluster": "Chime Cluster", **NEWPLANTS,
          "crystal_leaves": "Crystal Leaves", "prism_leaves": "Prism Leaves", "bulb_leaves": "Bulb Leaves",
          "duskwood_sapling": "Duskwood Sapling", "crystal_sapling": "Crystal Sapling", "pale_sapling": "Pale Sapling"}
ALIENS = ["zombie", "husk", "drowned", "skeleton", "stray", "wither_skeleton", "creeper", "spider", "cave_spider", "enderman",
          "bat", "cow", "mooshroom", "pig", "sheep", "chicken", "wolf", "squid", "glow_squid"]
TAGS = {
    "block/logs": ["duskwood_log"], "block/logs_that_burn": ["duskwood_log"], "block/leaves": LEAVES, "block/saplings": SAPLINGS, "item/saplings": SAPLINGS, "item/leaves": LEAVES,
    "block/mineable/pickaxe": ["umbral_stone", "chime_crystal", "chime_cluster"], "block/mineable/axe": ["duskwood_log"],
    "block/mineable/hoe": LEAVES + ["violet_moss", "glowbulb"], "block/small_flowers": ["lantern_bloom"],
    "block/dirt": ["violet_moss"], "block/animals_spawnable_on": ["violet_moss", "umbral_stone"], "block/frogs_spawnable_on": ["violet_moss"],
    "block/wolves_spawnable_on": ["violet_moss"], "block/rabbits_spawnable_on": ["violet_moss"], "block/moss_replaceable": ["umbral_stone"],
    "item/logs": ["duskwood_log"], "item/small_flowers": ["lantern_bloom"],
}

def main():
    TEX = {"umbral_stone": umbral_stone, "duskwood_log": duskwood_log, "duskwood_log_top": duskwood_log_top,
           "duskwood_leaves": duskwood_leaves, "bloom_leaves": bloom_leaves, "glowbulb": glowbulb, "glowroot": glowroot, "violet_moss": violet_moss,
           "lilac_fern": lilac_fern, "lantern_bloom": lantern_bloom, "glow_lily": glow_lily, "white_reed": white_reed,
           "chime_crystal": chime_crystal, "chime_cluster": chime_cluster,
           "spiral_fern": lilac_fern, "lumen_vine": lambda: lumen_vine(True), "lumen_vine_plant": lambda: lumen_vine(False),
           "orb_stalk": orb_stalk, "orb_stalk_orb": orb_stalk_orb, "star_bloom": star_bloom, "star_bloom_core": star_bloom_core}
    for n, fn in TEX.items():  # procedural placeholders; never overwrite a texture xeno_retex.py made (run retex first)
        img = fn(); tex(f"block/{n}", img)
        if n in VARIANT_TEX:
            tex(f"block/{n}_2", hue_variant(img, 0.30, True))
            tex(f"block/{n}_3", hue_variant(img, -0.12, False))
    for n in TINT:
        for sfx in ("", "_2", "_3"):
            p = RES / f"assets/xenoworld/textures/block/{n}{sfx}.png"
            if p.exists(): im = Image.open(p).convert("RGBA"); im = lum(im); im.save(p)
    tex("item/raw_flank", flank((0x9B, 0x5F, 0x7E), (0x6E, 0x45, 0x63)))
    tex("item/cooked_flank", flank((0x6B, 0x3F, 0x34), (0x3E, 0x26, 0x30)))

    for n in CUBE:
        out(f"assets/xenoworld/models/block/{n}.json", cube(n))
        out(f"assets/xenoworld/blockstates/{n}.json", single(n))
        out(f"assets/xenoworld/models/item/{n}.json", {"parent": M + n})
    for n in LEAVES:
        out(f"assets/xenoworld/models/block/{n}.json", cube(n))
        out(f"assets/xenoworld/blockstates/{n}.json", single(n))
        out(f"assets/xenoworld/models/item/{n}.json", {"parent": M + n})
    for n in SAPLINGS:
        out(f"assets/xenoworld/models/block/{n}.json", cross(n))
        out(f"assets/xenoworld/blockstates/{n}.json", single(n))
        out(f"assets/xenoworld/models/item/{n}.json", generated(M + n))
    out("assets/xenoworld/models/block/duskwood_log.json", {"parent": "minecraft:block/cube_column", "textures": {"end": M + "duskwood_log_top", "side": M + "duskwood_log"}})
    out("assets/xenoworld/models/block/duskwood_log_horizontal.json", {"parent": "minecraft:block/cube_column_horizontal", "textures": {"end": M + "duskwood_log_top", "side": M + "duskwood_log"}})
    out("assets/xenoworld/blockstates/duskwood_log.json", {"variants": {"axis=y": {"model": M + "duskwood_log"},
        "axis=z": {"model": M + "duskwood_log_horizontal", "x": 90}, "axis=x": {"model": M + "duskwood_log_horizontal", "x": 90, "y": 90}}})
    out("assets/xenoworld/models/item/duskwood_log.json", {"parent": M + "duskwood_log"})
    for n in CROSS:
        out(f"assets/xenoworld/models/block/{n}.json", cross(n))
        for k in ("_2", "_3"): out(f"assets/xenoworld/models/block/{n}{k}.json", cross(n + k))
        out(f"assets/xenoworld/blockstates/{n}.json", pick(n))
        out(f"assets/xenoworld/models/item/{n}.json", generated(M + n))
    for n in ("lumen_vine", "lumen_vine_plant"):
        for k in ("", "_2", "_3"): out(f"assets/xenoworld/models/block/{n}{k}.json", cross(n + k))
        out(f"assets/xenoworld/blockstates/{n}.json", pick(n))
        out(f"assets/xenoworld/models/item/{n}.json", generated(M + "lumen_vine"))
    for sfx, h, orbs in ORB_V: out(f"assets/xenoworld/models/block/orb_stalk{sfx}.json", orb_model(sfx, h, orbs))
    out("assets/xenoworld/blockstates/orb_stalk.json", pick("orb_stalk"))
    out("assets/xenoworld/models/item/orb_stalk.json", generated(M + "orb_stalk_orb"))
    for sfx, h, L, ang in STAR_V: out(f"assets/xenoworld/models/block/star_bloom{sfx}.json", star_model(sfx, h, L, ang))
    out("assets/xenoworld/blockstates/star_bloom.json", pick("star_bloom"))
    out("assets/xenoworld/models/item/star_bloom.json", generated(M + "star_bloom"))
    v = lambda **kw: {"model": M + "chime_cluster", **kw}
    out("assets/xenoworld/models/block/chime_cluster.json", cross("chime_cluster"))
    out("assets/xenoworld/blockstates/chime_cluster.json", {"variants": {"facing=up": v(), "facing=down": v(x=180), "facing=north": v(x=90),
        "facing=south": v(x=90, y=180), "facing=east": v(x=90, y=90), "facing=west": v(x=90, y=270)}})
    out("assets/xenoworld/models/item/chime_cluster.json", generated(M + "chime_cluster"))
    for k in ("", "_2", "_3"):
        out(f"assets/xenoworld/models/block/glow_lily{k}.json", {"ambientocclusion": False,
            "textures": {"texture": M + "glow_lily" + k, "particle": M + "glow_lily" + k},
            "elements": [{"from": [0, 0.25, 0], "to": [16, 0.25, 16], "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#texture"}, "down": {"uv": [0, 0, 16, 16], "texture": "#texture"}}}]})
    out("assets/xenoworld/blockstates/glow_lily.json", pick("glow_lily"))
    out("assets/xenoworld/models/item/glow_lily.json", generated(M + "glow_lily"))
    for it in ("raw_flank", "cooked_flank"):
        out(f"assets/xenoworld/models/item/{it}.json", generated(f"xenoworld:item/{it}"))
    out("assets/xenoworld/models/item/fleecebeast_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
    # alien twins of vanilla mobs (XenoMobs.java): eggs, names, vanilla drops, vanilla entity tags
    for a in ALIENS:
        out(f"assets/xenoworld/models/item/{a}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
        out(f"data/xenoworld/loot_table/entities/{a}.json", {"type": "minecraft:entity", "pools": [{"rolls": 1,
            "entries": [{"type": "minecraft:loot_table", "value": f"minecraft:entities/{a}"}]}]})
    import zipfile
    jar = zipfile.ZipFile(Path.home() / ".gradle/caches/fabric-loom/1.21.1/minecraft-merged.jar")
    for nm in jar.namelist():
        if nm.startswith("data/minecraft/tags/entity_type/") and nm.endswith(".json"):
            vals = [v if isinstance(v, str) else v.get("id", "") for v in json.loads(jar.read(nm))["values"]]
            ours = [f"xenoworld:{a}" for a in ALIENS if f"minecraft:{a}" in vals]
            if ours: out(nm, {"replace": False, "values": ours})

    lang = {f"block.xenoworld.{k}": v_ for k, v_ in BLOCKS.items()}
    lang.update({"item.xenoworld.raw_flank": "Raw Fleecebeast Flank", "item.xenoworld.cooked_flank": "Cooked Fleecebeast Flank",
        "item.xenoworld.fleecebeast_spawn_egg": "Fleecebeast Spawn Egg", "entity.xenoworld.fleecebeast": "Fleecebeast",
        **{f"entity.xenoworld.{a}": "Alien " + a.replace("_", " ").title() for a in ALIENS},
        **{f"item.xenoworld.{a}_spawn_egg": "Alien " + a.replace("_", " ").title() + " Spawn Egg" for a in ALIENS},
        "generator.xenoworld.alien": "Alien World", "itemGroup.xenoworld": "Xenoworld",
        "biome.xenoworld.lantern_weald": "Lantern Weald", "biome.xenoworld.resonant_spires": "Resonant Spires",
        "biome.xenoworld.mirror_lakes": "Mirror Lakes", "biome.xenoworld.glowroot_hollows": "Glowroot Hollows", "biome.xenoworld.glass_sea": "Glass Sea"})
    out("assets/xenoworld/lang/en_us.json", lang)

    for n in BLOCKS:
        out(f"data/xenoworld/loot_table/blocks/{n}.json", leaf_drop(n) if n in LEAVES else shear_drop(n) if n in SHEAR else drop_self(n))
    out("data/xenoworld/loot_table/entities/fleecebeast.json", {"type": "minecraft:entity", "pools": [
        {"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": "xenoworld:raw_flank", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1.0, "max": 3.0}, "add": False},
            {"function": "minecraft:furnace_smelt", "conditions": [is_fire()]},
            {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0.0, "max": 1.0}}]}]}]})  # wool comes from shearing (1.21.1 has no sheep loot predicate)

    for suffix, typ, t in (("smelting", "minecraft:smelting", 200), ("smoking", "minecraft:smoking", 100), ("campfire", "minecraft:campfire_cooking", 600)):
        out(f"data/xenoworld/recipe/cooked_flank_{suffix}.json", {"type": typ, "ingredient": {"item": "xenoworld:raw_flank"},
            "result": {"id": "xenoworld:cooked_flank"}, "experience": 0.35, "cookingtime": t})

    for k, ids in TAGS.items():
        out(f"data/minecraft/tags/{k}.json", {"replace": False, "values": [f"xenoworld:{i}" for i in ids]})

    print(f"wrote {sum(WRITTEN.values())} files")
    for k, c in sorted(WRITTEN.items()): print(f"  {c:3d}  {k}")

if __name__ == "__main__":
    main()
