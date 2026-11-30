"""Alien mob sounds: reprocess every vanilla mob sound (and squid) into an Echo-style alien version.
Writes assets/xenoworld/sounds/<vanilla path>.ogg plus assets/xenoworld/sounds.json, which defines xenoworld:entity.* twins of every
vanilla entity.* sound event. Vanilla sounds are untouched; alien mobs (xenoworld:* entity types) play the twins via EntitySoundMixin.
Deterministic (seeded per file). Needs numpy, scipy, soundfile. Usage: python tools/xeno_sounds.py"""
import json, os, zlib
import numpy as np, soundfile as sf
from scipy.signal import fftconvolve, butter, sosfilt, resample, lfilter

ASSETS = os.path.expanduser("~/.gradle/caches/fabric-loom/assets")
INDEX = os.path.join(ASSETS, "indexes", "1.21-17.json")
OUT = "src/xenoworld/resources/assets/xenoworld/sounds"
PREFIXES = ("minecraft/sounds/mob/", "minecraft/sounds/entity/squid/", "minecraft/sounds/entity/glow_squid/")

# flavour per mob family: pitch factor, ring-mod Hz, flutter Hz, tube resonance ms, reverse-ghost mix, reverb mix
BASE = dict(pitch=0.78, ring=55, flutter=0, tube=7, ghost=0.25, verb=0.25)
FLAVOUR = {
    "zombie": dict(pitch=0.7, ring=38, tube=11, ghost=0.35), "husk": dict(pitch=0.68, ring=34, tube=13),
    "drowned": dict(pitch=0.66, ring=30, tube=17, verb=0.45), "zombie_villager": dict(pitch=0.72, ring=40),
    "skeleton": dict(pitch=1.15, ring=140, flutter=22, tube=3), "stray": dict(pitch=1.1, ring=120, flutter=18, verb=0.4),
    "wither_skeleton": dict(pitch=0.75, ring=90, flutter=16), "creeper": dict(pitch=0.85, ring=70, flutter=30, ghost=0.1),
    "spider": dict(pitch=1.2, ring=180, flutter=28, tube=2), "endermen": dict(pitch=0.6, ring=24, ghost=0.5, verb=0.45),
    "bat": dict(pitch=1.35, ring=220, flutter=35, tube=2, ghost=0.15), "cow": dict(pitch=0.62, ring=28, tube=14, ghost=0.3),
    "mooshroom": dict(pitch=0.62, ring=28, tube=14), "pig": dict(pitch=0.7, ring=45, flutter=12, tube=9),
    "sheep": dict(pitch=0.74, ring=50, flutter=14, tube=8), "chicken": dict(pitch=1.25, ring=160, flutter=26, tube=3),
    "wolf": dict(pitch=0.72, ring=42, tube=10, ghost=0.35), "squid": dict(pitch=0.6, ring=20, tube=19, verb=0.5),
    "glow_squid": dict(pitch=0.7, ring=26, tube=15, verb=0.55),
}


def lowshelf(x, sr):  # gentle body boost below ~300 Hz
    return x + 0.4 * sosfilt(butter(2, 300, "low", fs=sr, output="sos"), x)


def alien(x, sr, f, rnd):
    p = f["pitch"] * rnd.uniform(0.94, 1.06)
    x = resample(x, max(16, int(len(x) / p)))  # varispeed: pitch and length together, keeps the creak of the source
    t = np.arange(len(x)) / sr
    ring = np.sin(2 * np.pi * f["ring"] * rnd.uniform(0.85, 1.15) * t)
    x = 0.55 * x + 0.45 * x * ring  # metallic, inhuman partials
    if f["flutter"]:
        x *= 0.65 + 0.35 * np.sign(np.sin(2 * np.pi * f["flutter"] * t))  # insect chitter gate
    d = max(1, int(sr * f["tube"] / 1000))  # feedback comb = resonant bone tube
    a = np.zeros(d + 1); a[0], a[d] = 1, -0.55
    y = lfilter([1.0], a, x)
    x = y / (np.max(np.abs(y)) + 1e-9)
    tail = int(sr * 0.5)
    x = np.concatenate([x, np.zeros(tail)])
    g = x[: len(x) - tail][::-1]  # reversed ghost, delayed: the sound "breathes in" after it is made
    off = int(sr * 0.08)
    x[off: off + len(g)] += f["ghost"] * g
    ir = rnd.standard_normal(int(sr * 0.45)) * np.exp(-np.linspace(0, 7, int(sr * 0.45)))
    x = (1 - f["verb"]) * x + f["verb"] * fftconvolve(x, ir)[: len(x)] / (np.sum(np.abs(ir)) ** 0.5)
    x = lowshelf(x, sr)
    nz = np.nonzero(np.abs(x) > 1e-3)[0]
    x = x[: nz[-1] + 1] if len(nz) else x
    return 0.9 * x / (np.max(np.abs(x)) + 1e-9)


def sounds_json(objs):
    """xenoworld:<event> for every vanilla entity.* event: processed files -> xenoworld:<path>, others stay minecraft:<path>."""
    h = objs["minecraft/sounds.json"]["hash"]
    van = json.load(open(os.path.join(ASSETS, "objects", h[:2], h)))
    done = {k[len("minecraft/sounds/"):-4] for k in objs if k.startswith(PREFIXES) and k.endswith(".ogg")}
    def fix(e):
        e = dict(e) if isinstance(e, dict) else {"name": e}
        if e.get("type") != "event":
            e["name"] = ("xenoworld:" if e["name"] in done else "minecraft:") + e["name"].removeprefix("minecraft:")
        return e
    out = {k: {**{a: b for a, b in v.items() if a != "sounds"}, "sounds": [fix(e) for e in v["sounds"]]}
           for k, v in van.items() if k.startswith("entity.")}
    json.dump(out, open(os.path.join(os.path.dirname(OUT), "sounds.json"), "w"), indent=1)
    print(f"wrote sounds.json with {len(out)} alien entity events")


def main(process=True):
    objs = json.load(open(INDEX))["objects"]
    sounds_json(objs)
    if not process:
        return
    n = 0
    for k, v in sorted(objs.items()):
        if not k.startswith(PREFIXES) or not k.endswith(".ogg"):
            continue
        rel = k[len("minecraft/sounds/"):]
        fam = rel.split("/")[1]
        f = {**BASE, **FLAVOUR.get(fam, {})}
        h = v["hash"]
        x, sr = sf.read(os.path.join(ASSETS, "objects", h[:2], h), always_2d=True)
        x = x.mean(axis=1)  # mono: Minecraft only attenuates mono sounds by distance
        y = alien(x, sr, f, np.random.default_rng(zlib.crc32(rel.encode())))
        dst = os.path.join(OUT, rel)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with sf.SoundFile(dst, "w", sr, 1, format="OGG", subtype="VORBIS") as o:  # chunked: one big write overflows libvorbis' stack
            for i in range(0, len(y), 4096): o.write(y[i:i + 4096].astype(np.float32))
        n += 1
    print(f"wrote {n} alien sounds to {OUT}")


if __name__ == "__main__":
    import sys
    main("--json-only" not in sys.argv)
