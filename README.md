# Alien Worlds: Biomes & Creatures

A Fabric mod for Minecraft 1.21.1 that adds an **Alien World** preset: alien biomes, alien creatures, alien sounds and per-biome mist. It shares one palette (violet `#4A3A5A`, bone `#C8BFAE`, obsidian `#1A1620`, lilac glow `#D9C8FF`, teal accent `#5FE0E0`). Mod id: `xenoworld`.

## Biomes
| Biome | Idea |
|---|---|
| **Lantern Weald** | Glow jungle of Duskwood giants, dense lilac ferns and lantern blooms, in a plum haze. Overgrown cathedrals. |
| **Resonant Spires** | Obsidian needles and chime crystals on a pale, cold plain. Clear air, so the spires stand out as silhouettes. |
| **Mirror Lakes** | Black water under bone-white mist, with giant glow lilies, white reeds and pale trees. |
| **Glass Sea** | Open dusky sea with crystal reefs, glow kelp and sea arches. |
| **Glowroot Hollows** | Caves with hanging glow roots, violet moss, crystal stalactites and fungal pillars. |

## Features
- **Alien creatures:** own entity types (`/summon xenoworld:cow`, `xenoworld:zombie`, …) with vanilla AI and drops but alien models and textures, plus the **Fleecebeast**. Vanilla mobs stay vanilla in normal worlds. Inside alien biomes they are swapped for their alien twins.
- **A hostile world:** in alien biomes, passive animals fight back and hunt at night, and sheep attack whoever shears them.
- **Alien sounds:** every mob sound reprocessed (pitch, ring modulation, chitter, resonance, reversed ghost, reverb).
- **Colour gradients and mist:** ground and foliage drift between two colours per biome, darken in lowlands and fade on ridges. Fog colour follows day, dusk and night, and pale mist pools in valleys.
- **Regrowing trees, varied plants, re-skinned cathedrals** and no vanilla look-alikes.

## Requirements
- Minecraft 1.21.1, Fabric Loader 0.16+, Fabric API
- The Dreamworld mod (`dreamworld_preview`): Xenoworld reuses its tree and cathedral generators at runtime.

## Generating the assets (needed after cloning)
Some textures and all the alien sounds are made **from your own Minecraft install's vanilla assets**. They are Mojang's work, so they are not in this repo and not under its license. Generate them locally (needs Python 3 with `pillow`, `numpy`, `scipy`, `soundfile`, plus a Minecraft 1.21.1 client jar and assets in the Fabric Loom cache, which any Loom build downloads):

```
python tools/xeno_retex.py     # recolours vanilla block/item textures into the palette
python tools/xeno_gen.py       # blockstates, models, lang, loot, tags, procedural textures
python tools/xeno_worldgen.py  # biomes, features, spawns
python tools/xeno_sounds.py    # alien mob sounds + sounds.json
```

The other tools (`mobtex_*.py`) paint the alien mob textures procedurally. Those textures are already committed.

## Building
The Gradle build currently lives in the author's Dreamworld development workspace (a `xenoworld` source set on top of Dreamworld and VoxelArchitecture), so this repo is not yet buildable on its own. Contributions toward a standalone build are welcome.

## Docs
- `docs/xenoworld-biome-spec.md`: how to add or change a biome (principles, pipeline, rules, test recipe)
- `src/xenoworld/AGENTS.md` and `.agents/skills/`: guides for coding agents (composition, texture recolouring, mod architecture)

## License
GPL-3.0 (see `LICENSE`). This covers the code and the assets in this repository. It does not cover Minecraft or any assets generated from Minecraft's files. This project is not affiliated with Mojang or Microsoft.
