import os, random
from PIL import Image
OUT = "src/xenoworld/resources/assets/xenoworld/textures/entity/alien/"
os.makedirs(OUT, exist_ok=True)
LILAC, VIOLET, BONE, OBS, TEAL = (217, 200, 255), (74, 58, 90), (200, 191, 174), (26, 22, 32), (95, 224, 224)
def mix(c, d): return tuple(max(0, min(255, v + d)) for v in c)
def faces(u, v, w, h, d):
    return [(u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h), (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)]
def color(kind, pal, rng, fx, fh):
    n = rng.randint(-14, 14)
    if kind == "skin": return mix(LILAC, -90) if rng.random() < 0.06 else mix(pal["skin"], n)
    if kind == "bone": return mix(BONE, -70) if (fx % 3 == 0 and fh > 3) else mix(BONE, n - 30)
    if kind == "head": return mix(OBS, n // 2 + 6)
    if kind == "sac": return mix(pal["sac"], n)
    if kind == "cap": return mix(LILAC, -rng.randint(0, 40)) if rng.random() < 0.12 else mix(pal["cap"], n)
    if kind == "fleece":
        if rng.random() < 0.15: return mix(LILAC, -rng.randint(0, 40))
        return mix(VIOLET, rng.randint(0, 25)) if rng.random() < 0.1 else mix(pal["fleece"], n * 2)
    return mix(pal["frill"], n)
def make(name, boxes, eyes, pal, seed):
    rng = random.Random(seed)
    im = Image.new("RGBA", (128, 64), (0, 0, 0, 0)); px = im.load()
    gl = Image.new("RGBA", (128, 64), (0, 0, 0, 0)); gp = gl.load()
    for u, v, w, h, d, kind in boxes:
        for fx, fy, fw, fh in faces(u, v, w, h, d):
            for x in range(fw):
                for y in range(fh):
                    px[fx + x, fy + y] = color(kind, pal, rng, fx + x, fh) + (255,)
                    if kind == "sac": gp[fx + x, fy + y] = (TEAL if rng.random() < 0.5 else LILAC) + (rng.randint(60, 130),)
                    elif kind == "frill" and (fx + x + y) % 4 == 0: gp[fx + x, fy + y] = TEAL + (110,)
    for x, y in eyes: gp[x, y] = LILAC + (255,)
    im.save(OUT + name + ".png"); gl.save(OUT + name + "_glow.png")
# (u, v, w, h, d, kind) -- matches texOffs/addBox in Alien{Cow,Pig,Sheep}Model
cow = [(0, 0, 8, 7, 16, "skin"), (48, 0, 2, 12, 2, "bone"), (56, 0, 5, 4, 6, "head"), (78, 0, 1, 6, 1, "bone"), (82, 0, 1, 3, 1, "bone"),
       (86, 0, 3, 4, 3, "sac"), (0, 24, 1, 11, 1, "skin"), (4, 24, 1, 11, 1, "bone"), (8, 24, 6, 2, 6, "cap"), (32, 24, 1, 3, 1, "bone"), (36, 24, 1, 3, 12, "bone")]
make("cow", cow, [(63, 7), (65, 7)], {"skin": (74, 58, 90), "sac": (110, 90, 150), "cap": (120, 90, 170)}, 11)
make("mooshroom", cow, [(63, 7), (65, 7)], {"skin": (58, 70, 92), "sac": (60, 130, 140), "cap": (70, 150, 150)}, 12)
pig = [(0, 0, 8, 6, 18, "skin"), (52, 0, 6, 6, 6, "head"), (76, 0, 3, 2, 3, "bone"), (88, 0, 1, 1, 3, "bone"), (96, 0, 6, 6, 6, "sac"),
       (0, 26, 9, 1, 1, "bone"), (22, 26, 2, 4, 2, "skin"), (32, 26, 1, 5, 1, "bone")]
make("pig", pig, [(59, 7), (62, 7)], {"skin": (80, 60, 90), "sac": (110, 90, 150)}, 13)
sheep = [(0, 0, 5, 4, 12, "skin"), (34, 0, 8, 16, 8, "fleece"), (66, 0, 6, 4, 6, "fleece"), (90, 0, 2, 6, 2, "bone"), (98, 0, 4, 4, 5, "head"),
         (0, 24, 8, 6, 1, "frill"), (18, 24, 3, 5, 1, "frill"), (26, 24, 1, 8, 1, "bone"), (30, 24, 1, 8, 1, "skin")]
make("sheep", sheep, [(103, 6), (106, 6)], {"skin": (74, 58, 90), "fleece": (165, 145, 205), "frill": (90, 70, 130)}, 14)
