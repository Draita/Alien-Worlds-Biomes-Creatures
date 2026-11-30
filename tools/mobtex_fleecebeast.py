import random
from PIL import Image
random.seed(77)
im = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
px = im.load()
def mix(c, d): return tuple(max(0, min(255, v + d)) for v in c)
# (u, v, w, h, d, kind) -- matches texOffs/addBox in FleecebeastModel
BOXES = [(0, 0, 10, 9, 16, "wool"), (0, 26, 8, 3, 12, "wool"), (54, 0, 5, 5, 3, "wool"),
         (54, 10, 6, 4, 14, "bone"), (96, 0, 2, 10, 2, "bone"), (96, 14, 3, 7, 3, "head"),
         (96, 26, 1, 1, 8, "head"), (96, 36, 1, 1, 3, "bone"), (0, 44, 1, 10, 1, "bone"), (8, 44, 1, 14, 1, "bone")]
LILAC, VIOLET, BONE, OBS = (217, 200, 255), (74, 58, 90), (200, 191, 174), (26, 22, 32)
def paint(u, v, w, h, d, kind):
    faces = [(u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h), (u + d + w, v + d, d, h), (u + 2 * d + w, v + d, w, h)]
    for fx, fy, fw, fh in faces:
        for x in range(fw):
            for y in range(fh):
                n = random.randint(-14, 14)
                if kind == "wool":
                    c = mix((150, 120, 200), n * 2)
                    if random.random() < 0.15: c = mix(LILAC, -random.randint(0, 40))
                    elif random.random() < 0.1: c = mix(VIOLET, random.randint(0, 25))
                elif kind == "bone":
                    c = mix(BONE, n - 30)
                    if (fx + x) % 3 == 0 and fh > 3: c = mix(BONE, -70)
                else:
                    c = mix(OBS, n // 2 + 6)
                    if random.random() < 0.08: c = LILAC
                px[fx + x, fy + y] = c + (255,)
for b in BOXES: paint(*b)
im.save("src/xenoworld/resources/assets/xenoworld/textures/entity/fleecebeast.png")
