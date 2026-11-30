"""Xenoworld textures: recolor vanilla pixel art (from the local loom client jar) into the Echo palette.
Run after xeno_gen.py (which writes placeholder textures): python tools/xeno_retex.py"""
import io, math, random, zipfile, pathlib
from PIL import Image

JAR = pathlib.Path.home() / ".gradle/caches/fabric-loom/1.21.1/minecraft-client.jar"
OUT = pathlib.Path(__file__).resolve().parent.parent / "src/xenoworld/resources/assets/xenoworld/textures"
hx = lambda s: tuple(int(s[i:i + 2], 16) for i in (1, 3, 5))
RAMPS = {  # dark -> light
    "violet": ["#120E18", "#2E2340", "#4A3A5A", "#7A5FA8", "#B89BE6"],
    "umbral": ["#0E0B12", "#1A1620", "#2B2236", "#41344F", "#5C4C6B"],
    "bark":   ["#140F1A", "#2A1F36", "#43325A", "#5E4A78"],
    "wood":   ["#2A1F36", "#4A3A5A", "#6E5788", "#9A80B8"],
    "leaf":   ["#2A1A40", "#4E2F78", "#7A4FB8", "#A97FE0", "#D9C8FF"],
    "glow":   ["#5A3F8C", "#9B7FD6", "#D9C8FF", "#FFFFFF"],
    "moss":   ["#2A1A3A", "#4A2F66", "#6E4A94", "#9470BE"],
    "bone":   ["#3A3238", "#7A7068", "#C8BFAE", "#F0EADC"],
    "crystal": ["#1A1230", "#4A2F80", "#8A5FD0", "#C8A8FF", "#F4ECFF"],
    "lily":   ["#0E0A18", "#1E2440", "#2E5060", "#6FC8D0", "#D9F8FF"],
    "meat":   ["#3A1830", "#7A3460", "#B8608A", "#E0A8C0", "#F0EADC"],
    "cooked": ["#2A140E", "#5A2E2A", "#8A4E4A", "#B88070", "#D8B0A0"],
    "vine":   ["#120E18", "#2E2340", "#4A3A5A", "#9B7FD6", "#D9C8FF", "#FFFFFF"],
    "prism": ["#2A0E3A", "#5A1F80", "#9B3FB8", "#D86FE0", "#F8C8FF"],
    "crystal_leaf": ["#2A1A50", "#6A4FB0", "#A98AE0", "#D9C8FF", "#F4ECFF"],
    "sap_crystal": ["#1A1230", "#3A5A98", "#7A8AE0", "#B8A8FF", "#5FE0E0"],
    "sap_pale": ["#3A3238", "#7A7068", "#C8BFAE", "#F0EADC", "#FFFFFF"],
    "spiral": ["#12202A", "#2E4A52", "#4A3A5A", "#5FE0E0", "#D9C8FF"],
    # variant ramps (teal accent / pink-lilac / bone-lilac / deep violet)
    "leaf_teal": ["#10262E", "#2E4A52", "#3A8A98", "#5FE0E0", "#E0FFFF"],
    "leaf_rose": ["#2A1A40", "#6A2F78", "#B05FB8", "#E0A8F0", "#FFF0FF"],
    "glow_teal": ["#1E3A48", "#3A8A98", "#5FE0E0", "#FFFFFF"],
    "glow_rose": ["#4A2F66", "#B05FB8", "#F0C8FF", "#FFFFFF"],
    "bone_teal": ["#1A2E34", "#3A6A70", "#9FD8D8", "#F0FFFF"],
    "bone_lilac": ["#2E2340", "#6E5788", "#D9C8FF", "#FFFFFF"],
    "lily_violet": ["#0E0A18", "#2E2340", "#6A4FA0", "#B89BE6", "#F0E8FF"],
    "lily_lilac": ["#1A1230", "#4A3A5A", "#9B7FD6", "#D9C8FF", "#FFFFFF"],
    "spiral_rose": ["#2A1A40", "#4A3A5A", "#B05FB8", "#D9C8FF", "#FFFFFF"],
    "spiral_bone": ["#1A1620", "#4A3A5A", "#C8BFAE", "#F0EADC", "#FFFFFF"],
    "vine_teal": ["#10262E", "#2E4A52", "#3A8A98", "#5FE0E0", "#E0FFFF", "#FFFFFF"],
    "vine_rose": ["#1A1230", "#4A3A5A", "#B05FB8", "#E0A8F0", "#FFF0FF", "#FFFFFF"],
}
# out path -> (vanilla texture, ramp, gamma)
MAP = {
    "block/umbral_stone": ("block/deepslate", "umbral", 1.0),
    "block/duskwood_log": ("block/dark_oak_log", "bark", 0.9),
    "block/duskwood_log_top": ("block/dark_oak_log_top", "wood", 0.9),
    "block/duskwood_leaves": ("block/azalea_leaves", "leaf", 0.9),
    "block/bloom_leaves": ("block/flowering_azalea_leaves", "glow", 0.85),
    "block/glowbulb": ("block/shroomlight", "glow", 0.8),
    "block/crystal_leaves": ("block/amethyst_block", "crystal_leaf", 1.0),
    "block/prism_leaves": ("block/glass", "prism", 0.8),
    "block/bulb_leaves": ("block/shroomlight", "glow", 0.8),
    "block/duskwood_sapling": ("block/dark_oak_sapling", "leaf", 0.9),
    "block/crystal_sapling": ("block/cherry_sapling", "sap_crystal", 0.9),
    "block/pale_sapling": ("block/birch_sapling", "sap_pale", 0.9),
    "block/glowroot": ("block/hanging_roots", "glow", 0.9),
    "block/violet_moss": ("block/moss_block", "moss", 1.0),
    "block/lilac_fern": ("block/fern", "leaf", 0.9),
    "block/lantern_bloom": ("block/allium", "glow", 0.8),
    "block/glow_lily": ("block/lily_pad", "lily", 3.2),
    "block/white_reed": ("block/short_grass", "bone", 0.8),
    "block/chime_crystal": ("block/amethyst_block", "crystal", 1.0),
    "block/chime_cluster": ("block/amethyst_cluster", "crystal", 0.9),
    "block/lumen_vine": ("block/weeping_vines", "vine", 0.8),
    "block/lumen_vine_plant": ("block/weeping_vines_plant", "vine", 0.8),
    "block/spiral_fern": ("block/fern", "spiral", 0.9),
    "item/raw_flank": ("item/mutton", "meat", 1.0),
    "item/cooked_flank": ("item/cooked_mutton", "cooked", 1.0),
}

PUNCH = {"block/crystal_leaves": 0.20, "block/bulb_leaves": 0.15}  # fraction of pixels made fully transparent (deterministic)
SOLID = {"block/prism_leaves"}  # cutout: keep every kept pixel opaque

# plant -> [(ramp for _2, flip), (ramp for _3, flip)]; textures saved as <name>_2 / <name>_3
VARIANTS = {
    "block/lilac_fern": [("leaf_teal", True), ("leaf_rose", False)],
    "block/lantern_bloom": [("glow_teal", True), ("glow_rose", False)],
    "block/white_reed": [("bone_teal", True), ("bone_lilac", False)],
    "block/glowroot": [("glow_teal", False), ("glow_rose", True)],
    "block/glow_lily": [("lily_violet", True), ("lily_lilac", False)],
    "block/spiral_fern": [("spiral_rose", True), ("spiral_bone", False)],
    "block/lumen_vine": [("vine_teal", False), ("vine_rose", False)],
    "block/lumen_vine_plant": [("vine_teal", False), ("vine_rose", False)],
}

def twist(img):  # shear rows sideways in a sine so a fern looks corkscrewed
    src = img.copy(); out = Image.new("RGBA", img.size, (0, 0, 0, 0))
    w, h = img.size
    for y in range(h):
        sh = round(3 * math.sin(y * 0.55))
        for x in range(w):
            if 0 <= x - sh < w: out.putpixel((x, y), src.getpixel((x - sh, y)))
    return out

def ramp(stops, t):
    c = [hx(s) for s in stops]; f = t * (len(c) - 1); i = min(int(f), len(c) - 2); k = f - i
    return tuple(round(a + (b - a) * k) for a, b in zip(c[i], c[i + 1]))

def recolor(img, stops, gamma):
    img = img.convert("RGBA"); px = img.load(); w, h = img.size
    lum = {(x, y): (0.3 * r + 0.59 * g + 0.11 * b) for x in range(w) for y in range(h) for r, g, b, a in [px[x, y]] if a}
    lo, hi = min(lum.values()), max(lum.values()); span = max(hi - lo, 1)
    for (x, y), l in lum.items():  # stretch contrast so the whole ramp is used, keep alpha
        px[x, y] = ramp(stops, ((l - lo) / span) ** gamma) + (px[x, y][3],)
    return img

with zipfile.ZipFile(JAR) as z:
    for out, (src, r, g) in MAP.items():
        raw = Image.open(io.BytesIO(z.read(f"assets/minecraft/textures/{src}.png")))
        if out == "block/spiral_fern": raw = twist(raw.convert("RGBA"))
        im = recolor(raw, RAMPS[r], g)
        if out in SOLID: im.putdata([(*p[:3], 255 if p[3] else 0) for p in im.getdata()])
        if out in PUNCH:
            rng = random.Random(out); im.putdata([(*p[:3], 0) if rng.random() < PUNCH[out] else p for p in im.getdata()])
        p = OUT / f"{out}.png"; p.parent.mkdir(parents=True, exist_ok=True); im.save(p)
        for k, (vr, flip) in enumerate(VARIANTS.get(out, []), 2):
            v = recolor(raw, RAMPS[vr], g)
            if flip: v = v.transpose(Image.FLIP_LEFT_RIGHT)
            v.save(OUT / f"{out}_{k}.png")
print(f"recolored {len(MAP)} textures (+{2 * len(VARIANTS)} variants)")
