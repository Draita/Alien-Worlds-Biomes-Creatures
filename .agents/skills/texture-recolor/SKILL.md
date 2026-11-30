---
name: texture-recolor
description: Make good-looking block/item/mob textures for this repo's mods by recoloring vanilla pixel art into a palette ramp. Use when adding or fixing textures (Xenoworld or any new biome mod), or when textures "look ugly".
---

Never draw textures from noise. Recolor a vanilla texture with similar shape instead.

How (see `tools/xeno_retex.py`):
- Source: `~/.gradle/caches/fabric-loom/1.21.1/minecraft-client.jar`, `assets/minecraft/textures/<block|item|entity>/...png`.
- Per texture: luminance → min-max stretch → `** gamma` → dark-to-light hex ramp. Keep alpha and size.
- Add a line to `MAP`: `"block/<id>": ("block/<vanilla>", "<ramp>", gamma)`. Add ramps to `RAMPS` (4–5 stops, dark→light).
- Run order: `python tools/xeno_gen.py` (JSON + placeholder textures), then `python tools/xeno_retex.py`.

Pick the source by shape: stone→deepslate, log→dark_oak_log(+_top), leaves→azalea_leaves, glow block→shroomlight, hanging plant→hanging_roots, moss→moss_block, fern/grass→fern/short_grass, flower→allium, pad→lily_pad, crystal→amethyst_block/cluster, meat→mutton, mob→its vanilla base mob texture.

Gamma: <1 brightens (glowing things 0.8), >1 darkens. Sources with mostly bright pixels (lily_pad) need ~3.

Check: build a zoomed contact sheet (NEAREST resize) into the scratchpad and Read it before installing. Fix flat or washed-out ones with gamma or a darker ramp.

Echo palette: violet #4A3A5A, bone #C8BFAE, obsidian #1A1620, lilac glow #D9C8FF.

Personal use only: these are derived from Mojang textures, so do not publish them.
