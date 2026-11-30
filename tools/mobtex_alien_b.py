import os, random
from PIL import Image
random.seed(4242)
OUT = "src/xenoworld/resources/assets/xenoworld/textures/entity/alien"
os.makedirs(OUT, exist_ok=True)
LILAC, VIOLET, BONE, OBS, TEAL = (217, 200, 255), (74, 58, 90), (200, 191, 174), (26, 22, 32), (95, 224, 224)
def mix(c, d): return tuple(max(0, min(255, v + d)) for v in c)

def faces(u, v, w, h, d):
    # top, bottom, west, north, east, south (vanilla box UV net)
    return [(u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h), (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)]

def paint(px, u, v, w, h, d, kind, pal):
    for fx, fy, fw, fh in faces(u, v, w, h, d):
        for x in range(fw):
            for y in range(fh):
                n = random.randint(-12, 12)
                if kind == "skin":
                    c = mix(pal["skin"], n)
                    if random.random() < 0.07: c = mix(LILAC, -random.randint(40, 90))
                elif kind == "bone":
                    c = mix(BONE, n - 25)
                    if (fx + x) % 3 == 0 and fh > 2: c = mix(BONE, -65)
                elif kind == "dark":
                    c = mix(OBS, n // 2 + 6)
                    if random.random() < 0.05: c = mix(pal["skin"], 10)
                elif kind == "leg":
                    c = mix(OBS, n // 2 + 8)
                    if y % 6 == 5 or y == fh - 1: c = mix(BONE, n - 30)
                else:  # membrane: thin violet skin with lilac veins
                    c = mix(pal["skin"], n * 2 + 10)
                    if (x + y // 2) % 4 == 0: c = mix(LILAC, -60 + n)
                px[fx + x, fy + y] = c + (255,)

def make(name, size, boxes, pal, glow=None):
    im = Image.new("RGBA", size, (0, 0, 0, 0)); px = im.load()
    for b in boxes: paint(px, *b, pal)
    im.save(f"{OUT}/{name}.png")
    if glow is not None:
        g = Image.new("RGBA", size, (0, 0, 0, 0)); gp = g.load()
        for (x, y) in glow: gp[x, y] = pal["glow"] + (255,)
        g.save(f"{OUT}/{name}_glow.png")

# ---- spider (matches AlienSpiderModel) ----
SP = [(0, 0, 4, 4, 4, "dark"), (16, 0, 4, 4, 3, "dark"), (32, 0, 5, 5, 7, "skin"), (0, 20, 4, 1, 6, "bone"),
      (0, 16, 1, 3, 1, "bone"), (0, 32, 1, 9, 1, "leg"), (4, 32, 1, 12, 1, "leg"), (8, 32, 1, 14, 1, "leg")]
# head box (16,0,4,4,3): north face at (19,3) 4x4; west (16,3) 3x4; east (23,3) 3x4
eyes = [(19 + a, 3 + b) for a, b in [(0, 0), (2, 0), (3, 1), (1, 1), (0, 2), (2, 2), (1, 3), (3, 3), (1, 2)]] + [(16 + 2, 4), (23, 4), (23 + 1, 5)]
make("spider", (64, 64), SP, {"skin": (74, 58, 90), "glow": LILAC}, eyes)
make("cave_spider", (64, 64), SP, {"skin": (40, 80, 90), "glow": TEAL}, eyes)

# ---- enderman (matches AlienEndermanModel) ----
EN = [(0, 0, 2, 11, 2, "dark"), (8, 0, 2, 11, 2, "bone"), (16, 0, 6, 12, 3, "skin"), (40, 0, 7, 1, 4, "bone"),
      (64, 0, 2, 4, 2, "bone"), (72, 0, 6, 5, 6, "dark"), (96, 0, 5, 2, 5, "bone"), (96, 8, 1, 4, 5, "bone"),
      (0, 20, 1, 13, 1, "bone"), (4, 20, 1, 15, 1, "bone"), (8, 20, 2, 4, 1, "dark"),
      (16, 20, 1, 18, 1, "bone"), (20, 20, 1, 20, 1, "bone"), (24, 20, 1, 14, 1, "bone"), (32, 20, 10, 16, 1, "membrane")]
# head box (72,0,6,5,6): north face at (78,6) 6x5 -> two lilac slit eyes + faint teal fleck
slit = [(78 + 0, 6 + 2), (78 + 1, 6 + 2), (78 + 4, 6 + 2), (78 + 5, 6 + 2), (78 + 1, 6 + 3), (78 + 4, 6 + 3)]
make("enderman", (128, 64), EN, {"skin": (74, 58, 90), "glow": LILAC}, slit)

# ---- bat (matches AlienBatModel) ----
BT = [(0, 0, 3, 5, 2, "skin"), (12, 0, 3, 3, 3, "dark"), (24, 0, 1, 3, 1, "bone"), (30, 0, 9, 1, 1, "bone"), (30, 4, 8, 1, 1, "bone"),
      (36, 8, 1, 1, 9, "bone"), (0, 10, 9, 1, 8, "membrane"), (0, 22, 8, 1, 6, "membrane"),
      (0, 32, 1, 5, 1, "bone"), (4, 32, 1, 5, 1, "bone"), (8, 32, 1, 6, 1, "bone"), (16, 32, 3, 3, 1, "bone"), (28, 32, 1, 3, 1, "bone")]
make("bat", (64, 64), BT, {"skin": (74, 58, 90), "glow": LILAC})
# pinprick eyes painted into base texture (head north face at (16,3) 3x3)
im = Image.open(f"{OUT}/bat.png"); p = im.load()
for x, y in [(16, 4), (18, 4)]: p[x, y] = LILAC + (255,)
im.save(f"{OUT}/bat.png")
