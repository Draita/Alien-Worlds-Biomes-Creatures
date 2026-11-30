"""Alien zombie / skeleton / creeper textures (+ variants + glow layers). UVs match tools of Alien*Model.java."""
import os, random
from PIL import Image

OUT = "src/xenoworld/resources/assets/xenoworld/textures/entity/alien"
os.makedirs(OUT, exist_ok=True)
random.seed(4242)
LILAC, VIOLET, BONE, OBS, TEAL = (217, 200, 255), (74, 58, 90), (200, 191, 174), (26, 22, 32), (95, 224, 224)


def mix(c, d): return tuple(max(0, min(255, int(v + d))) for v in c)


def faces(u, v, w, h, d):
    return [("top", u + d, v, w, d), ("bottom", u + d + w, v, w, d), ("west", u, v + d, d, h),
            ("front", u + d, v + d, w, h), ("east", u + d + w, v + d, d, h), ("back", u + 2 * d + w, v + d, w, h)]


class Tex:
    def __init__(self):
        self.im = Image.new("RGBA", (64, 64), (0, 0, 0, 0)); self.gl = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.p, self.g = self.im.load(), self.gl.load()

    def box(self, u, v, w, h, d, fn):
        for face, fx, fy, fw, fh in faces(u, v, w, h, d):
            for x in range(fw):
                for y in range(fh):
                    c, gc = fn(face, x, y, fw, fh)
                    self.p[fx + x, fy + y] = c if len(c) == 4 else c + (255,)
                    if gc: self.g[fx + x, fy + y] = gc + (255,)

    def save(self, name, glow=False):
        self.im.save(f"{OUT}/{name}.png")
        if glow: self.gl.save(f"{OUT}/{name}_glow.png")


def noise(n=12): return random.randint(-n, n)


# ---------------------------------------------------------------- zombie
def zombie(name, skin, accent, write_glow):
    t = Tex()

    def flesh(face, x, y, fw, fh):
        c = mix(skin, noise())
        if random.random() < 0.08: c = mix(accent, noise(20))
        if y % 4 == 3 and face in ("west", "front", "east", "back"): c = mix(c, -18)
        return c, None

    def bone(face, x, y, fw, fh):
        c = mix(BONE, noise() - 25)
        if y % 2 == 1 or face in ("top", "bottom"): c = mix(BONE, -85)
        return c, None

    def head(face, x, y, fw, fh):
        c = mix(skin, noise(10) - 5)
        if face == "front":
            if y == 2 and x in (1, 4): return OBS + (255,), LILAC  # pinprick eyes
            if x in (2, 3) and y >= 4: c = mix(OBS, 8)  # mouth cleft
            if y == 1: c = mix(skin, -30)
        if face == "top" and (x + y) % 3 == 0: c = mix(BONE, -60)
        return c, None

    def jaw(face, x, y, fw, fh):
        return mix(BONE, noise(8) - 15), None

    def dark(face, x, y, fw, fh): return mix(OBS, noise(5) + 8), None

    def spine(face, x, y, fw, fh):
        return (mix(BONE, -40 - 25 * (y % 2)), None)

    t.box(0, 0, 6, 11, 4, flesh)
    t.box(0, 16, 7, 5, 1, bone)
    t.box(36, 24, 1, 9, 1, spine)
    t.box(24, 0, 6, 6, 6, head)
    t.box(48, 0, 1, 4, 1, jaw)
    t.box(0, 24, 2, 6, 2, flesh)
    t.box(10, 24, 1, 6, 1, lambda f, x, y, fw, fh: (mix(skin, noise(10) - 15), None))
    t.box(16, 24, 1, 5, 1, lambda f, x, y, fw, fh: (mix(BONE, noise(8) - 30) if y > 2 else mix(skin, -20), None))
    t.box(0, 34, 2, 6, 2, flesh)
    t.box(10, 34, 2, 6, 2, flesh)
    t.box(20, 34, 3, 1, 4, dark)
    t.save(name, write_glow)


zombie("zombie", VIOLET, (95, 224, 224), True)
zombie("husk", (140, 112, 84), (200, 160, 90), False)
zombie("drowned", (38, 82, 92), TEAL, False)


# ---------------------------------------------------------------- skeleton
def skeleton(name, tone, write_glow):
    t = Tex()

    def bone(face, x, y, fw, fh):
        c = mix(tone, noise(9) - 8)
        if y % 4 == 3 and fh > 4: c = mix(tone, -55)
        return c, None

    def skull(face, x, y, fw, fh):
        c = mix(tone, noise(8))
        if face == "front" and 1 <= x <= 4 and 2 <= y <= 3: return (0, 0, 0, 0), None  # visor slit
        if face in ("west", "east") and 2 <= x <= 3 and 2 <= y <= 3: return (0, 0, 0, 0), None  # side vents
        if face == "front" and y == 5 and x in (1, 3, 5 - 1): c = mix(tone, -80)  # teeth gaps
        if face == "top" and (x + y) % 3 == 0: c = mix(tone, -45)
        return c, None

    def core(face, x, y, fw, fh):
        c = LILAC if (x + y) % 3 else TEAL
        return c, c

    def ribs(face, x, y, fw, fh): return mix(tone, noise(6) - 10 - 20 * (x % 2)), None

    def joint(face, x, y, fw, fh): return mix(OBS, noise(4) + 12) if y % 5 == 0 else mix(tone, noise(7) - 10), None

    t.box(0, 0, 6, 6, 6, skull)
    t.box(24, 0, 3, 3, 3, core)
    t.box(0, 12, 4, 9, 3, bone)
    t.box(16, 12, 5, 1, 1, ribs)
    t.box(30, 12, 1, 9, 1, ribs)
    t.box(36, 12, 5, 2, 3, bone)
    t.box(0, 26, 1, 12, 1, joint)
    t.box(6, 26, 1, 10, 1, joint)
    t.box(12, 26, 1, 9, 1, joint)
    t.box(18, 26, 1, 9, 1, joint)
    t.box(24, 26, 3, 1, 3, lambda f, x, y, fw, fh: (mix(OBS, noise(5) + 10), None))
    t.save(name, write_glow)


skeleton("skeleton", BONE, True)
skeleton("stray", (176, 206, 218), False)
skeleton("wither_skeleton", (52, 46, 62), False)


# ---------------------------------------------------------------- creeper
def creeper():
    t = Tex()

    def sac(face, x, y, fw, fh):
        c = mix((82, 70, 100), noise(10))
        if random.random() < 0.07: c = mix(VIOLET, noise(10) - 20)
        # teal veins: sparse vertical/diagonal streaks, mirrored on glow layer
        if (x * 3 + y * 2) % 11 == 0 or (x + 2 * y) % 13 == 0 and face not in ("top", "bottom"):
            return TEAL + (255,), mix(TEAL, -60)
        return c, None

    def head(face, x, y, fw, fh):
        c = mix(OBS, noise(6) + 14)
        if face == "front":
            if y == 3 and x in (1, 4): return OBS + (255,), TEAL  # pinprick eyes
            if y == 2 and x in (1, 4): c = mix(OBS, -6)
        if face in ("top", "west", "east", "back") and random.random() < 0.1: c = mix(VIOLET, noise(8))
        return c, None

    def leg(face, x, y, fw, fh): return mix(BONE, noise(8) - 35 - (25 if y % 3 == 2 else 0)), None

    def nodule(face, x, y, fw, fh): return TEAL + (255,), mix(TEAL, 10)

    t.box(0, 0, 10, 12, 10, sac)
    t.box(0, 24, 6, 6, 6, head)
    t.box(26, 24, 1, 5, 1, leg)
    t.box(32, 24, 1, 8, 1, leg)
    t.box(40, 24, 2, 2, 2, nodule)
    t.save("creeper", True)


creeper()
print("ok")
