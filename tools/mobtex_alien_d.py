"""Alien group D textures (chicken, wolf, squid, glow_squid). UVs match Alien{Chicken,Wolf,Squid}Model box UV nets."""
import random
from PIL import Image
random.seed(404)
OUT = "src/xenoworld/resources/assets/xenoworld/textures/entity/alien/"
LILAC, VIOLET, BONE, OBS, TEAL = (217, 200, 255), (74, 58, 90), (200, 191, 174), (26, 22, 32), (95, 224, 224)

def mix(c, d): return tuple(max(0, min(255, v + d)) for v in c)

def kind_color(kind, f, x, y, fw, fh):
    n = random.randint(-14, 14)
    if kind == "bone":
        return mix(BONE, n - 30 - (70 if (x + y) % 3 == 0 and fh > 3 else 0)) + (255,)
    if kind == "plate":
        c = mix(BONE, n - 20) if y % 4 == 0 else mix(VIOLET, n)
        return c + (255,)
    if kind == "obs":
        return (mix(VIOLET, n) if random.random() < 0.1 else mix(OBS, n // 2 + 6)) + (255,)
    if kind in ("head_side", "head_front"):  # pinprick eyes
        eye = (kind == "head_side" and f in (2, 4) and (x, y) == (1, 1)) or (kind == "head_front" and f == 3 and y == 1 and x in (0, fw - 1))
        return (LILAC + (255,)) if eye else (mix(OBS, n // 2 + 6) + (255,))
    if kind == "membrane":
        c = mix(VIOLET, 20 + y * 40 // max(1, fh) + n)
        if x % 2 == 0: c = mix(c, -35)
        if random.random() < 0.08: c = mix(LILAC, -random.randint(0, 50))
        return c + (255,)
    # squid kinds (translucent)
    if kind == "bell":
        veins = (x + y) % 5 == 0
        return (mix(LILAC, -60 + n) + (190,)) if veins else (mix(VIOLET, 30 + n) + (110,))
    if kind == "core":
        return (mix(TEAL, n) if random.random() < .3 else mix(LILAC, n)) + (255,)
    if kind == "tent":
        c = mix(TEAL, n - 50 - y * 2) if y % 3 else LILAC
        return c + (210,)
    if kind == "gbell":
        veins = (x + y) % 5 == 0
        return (mix(TEAL, n) + (200,)) if veins else (mix((40, 150, 160), n) + (120,))
    if kind == "gcore":
        return (mix((210, 255, 255), n) if random.random() < .6 else mix(TEAL, n)) + (255,)
    if kind == "gtent":
        return (mix(TEAL, n + 20) if y % 3 else (230, 255, 255)) + (230,)
    raise KeyError(kind)

def paint(im, u, v, w, h, d, kind):
    px = im.load()
    faces = [(u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h), (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)]
    for f, (fx, fy, fw, fh) in enumerate(faces):
        for x in range(fw):
            for y in range(fh):
                px[fx + x, fy + y] = kind_color(kind, f, x, y, fw, fh)

def make(name, boxes, size=(64, 64)):
    im = Image.new("RGBA", size, (0, 0, 0, 0))
    for b in boxes: paint(im, *b)
    im.save(OUT + name + ".png")

# (u, v, w, h, d, kind) -- mirrors texOffs/addBox in the models
make("chicken", [(0, 0, 4, 5, 8, "plate"), (26, 0, 1, 6, 1, "bone"), (32, 0, 1, 6, 1, "bone"), (38, 0, 1, 5, 1, "bone"),
                 (44, 0, 3, 3, 4, "head_side"), (12, 14, 1, 1, 3, "bone"), (0, 14, 1, 5, 4, "membrane"),
                 (22, 14, 1, 5, 1, "bone"), (28, 14, 1, 6, 1, "bone"), (34, 14, 3, 1, 2, "obs"),
                 (0, 24, 1, 5, 7, "membrane"), (18, 24, 1, 1, 6, "bone")])
make("wolf", [(0, 0, 6, 6, 12, "plate"), (44, 6, 1, 5, 3, "membrane"), (0, 20, 3, 4, 5, "head_front"),
              (18, 20, 1, 1, 4, "bone"), (30, 20, 1, 3, 2, "membrane"), (0, 30, 2, 5, 2, "bone"),
              (10, 30, 1, 5, 1, "bone"), (16, 30, 2, 1, 3, "obs"), (28, 30, 1, 1, 6, "bone"), (0, 40, 3, 3, 4, "plate")])
for nm, p in (("squid", ("bell", "core", "tent")), ("glow_squid", ("gbell", "gcore", "gtent"))):
    make(nm, [(0, 0, 10, 14, 10, p[0]), (44, 0, 6, 8, 6, p[1]), (72, 0, 1, 6, 8, p[0]),
              (0, 24, 1, 8, 1, p[2]), (8, 24, 1, 12, 1, p[2])], (128, 64))
