# Xenoworld biome spec

How to add or change a Xenoworld biome. It is based on what worked and what broke in the first four biomes (Lantern Weald, Resonant Spires, Mirror Lakes, Glowroot Hollows) and the Glass Sea. Read `.agents/skills/biome-composition/SKILL.md` alongside it.

## 1. Identity
- **Shared palette:** violet `#4A3A5A`, bone `#C8BFAE`, obsidian `#1A1620`, lilac glow `#D9C8FF`, and teal `#5FE0E0` as the only complementary accent.
- **One sentence per biome.** It names the hero, the silhouette idea and the mood, for example "Resonant Spires: obsidian needles on a dark calcite plain, cold and humming." If you can't write the sentence, the biome isn't designed yet.
- **One hero per biome.** It is the rarest and biggest thing, visible from about 150 blocks: a structure or a giant feature. Medium features (trees, spires, rocks) must stay clearly smaller than the hero.

## 2. Principles
1. **Composition:** follow the biome-composition checklist (hero, scale 1:10:100, negative space, silhouette, value 60/30/10, clustered glow, ground plane, layers, edges, rhythm, atmosphere).
2. **No vanilla tells.** The player should never think "that's a vanilla X with a tint". Every repeated, recognisable vanilla element needs an alien replacement that keeps its role but not its look.

   | Vanilla tell | Xeno replacement |
   |---|---|
   | glow berries / cave vines | `lumen_vine` (glowing bud tip) |
   | grass, dirt, stone cliffs | `XenoGround` re-skin: violet moss, umbral stone, calcite bands |
   | spore blossom, lush cave patches | `cave_skin`, crystal stalactites, fungal pillars |
   | seagrass, kelp, coral | `glow_kelp`, `crystal_reef` |
   | monster rooms (cobblestone and a spawner) | removed |
   | vanilla flowers, short grass | lilac fern, spiral fern, star bloom, orb stalk |

   Vanilla blocks are fine as raw material (bone block, calcite, amethyst, stained glass) when they are used in shapes vanilla never makes. Ores, springs and lakes are fine to keep.
3. **Nothing identical twice.** Every plant blockstate gets random `y` rotation and 2–3 texture or model variants. Placement is mixed (`weighted_state_provider`) and patchy (`noise_based_count`), never a flat count.
4. **Glow is an accent.** Light blocks make up about 10% of a view and come in clusters. Keep real darkness, especially in caves. Give every new light block a colour in `coloredlight.json`.
5. **Every tree regrows.** Canopy blocks are always `XenoTrees.Leaves`, never solid blocks (crystal, glass or bulb looks get their own leaf block). They are placed non-persistent, decay when cut off from any log or bone block, and drop that palette's sapling (`XenoTrees.Sapling`, which grows the same `DreamTree` palette). A new tree palette needs a leaf loot table and a sapling.
6. **Fix with data before Java.** Change counts, noise, colours and sizes in the generator scripts first. Only add Java for shapes vanilla can't make.

## 3. Pipeline (the only files you edit)
| What | Where |
|---|---|
| Biome JSON, features, placement, climate, structure sets | `tools/xeno_worldgen.py` (then run it) |
| Blockstates, models, lang, loot, generated textures | `tools/xeno_gen.py` |
| Textures recoloured from vanilla into the palette | `tools/xeno_retex.py` (run it before xeno_gen) |
| Alien mobs: own types `xenoworld:<vanilla name>` with vanilla AI; vanilla twins in Xeno biomes are swapped | `XenoMobs.java` (types, eggs, swap, sound remap), models in `client/mobs/Alien<X>{Model,Renderer}`, textures from `tools/mobtex_alien_*.py` |
| Alien mob sounds (`xenoworld:entity.*` twins, files + sounds.json) | `tools/xeno_sounds.py`, flavour per mob family in `FLAVOUR` |
| Block registration, features, structures | `src/xenoworld/java/xenoworld/Xeno.java` (render layers in `client/XenoClient.java`) |
| Java features | `XenoFeatures`, `XenoGround`, `XenoCaves`, `XenoOcean`, `DreamTree` |
| Fog | `client/XenoFog.java` FOG table: {dayStart, dayEnd, nightStart, nightEnd, swell} as fractions of render distance; COL table: {day, dusk, night, low mist, mist %} fog colours |
| Ground/foliage colour gradients | biome `grass_color` (stop A) and `foliage_color` (stop B), both bright ends, in `xeno_worldgen.py`; mixing in `client/XenoTint.java`; tinted blocks in `TINT` in `xeno_gen.py` (greyscale texture + tintindex), registered in `XenoTint.init` |
| Coloured light | instance `config/coloredlight.json` → `blockColors` (client only, no API) |

Never hand-edit the generated JSON under `src/xenoworld/resources/data` or `assets`, because the next script run overwrites it.

## 4. Java rules
- **Features** may write only inside the 3×3 chunk area around their origin: clamp to origin ±14, or to the chunk ±16 like `DreamTree.Tree`.
- **Big things are Structures:** a `StructurePiece` writes only inside the `box` passed to `postProcess`, and can be any size (`DreamTree.Giant`, `Cathedral`).
- **Structure placement** samples the height at the footprint corners as well as the centre, and rejects slopes over about 8 blocks. Otherwise structures cut into mountains or float. Use structure_set `exclusion_zone` to keep two heroes apart.
- **Reuse Dreamworld through `dreamworld.preview.XenoBridge`** (split package in the Xenoworld jar). Use `XenoBridge.tree(salt, size)` for trees, and `plan`/`state`/`ground` for cathedrals. Re-skin by mapping block states (`DreamTree.Pal.map`).
- **Determinism:** use `Cathedral.Piece.roll(seed, x, y, z, salt)` for per-block hashes and `highlands.Landscape.noise` for smooth noise. Never use `Random` without a seed.
- **The top-layer re-skin** (`<biome>_ground`) is prepended to feature step 10, so it runs after vegetation. It keeps moss under plants.

## 5. Checklist for a new biome
1. Write the one sentence, then pick the hero, the silhouette and the 60/30/10 colours: sky, fog, water, grass and foliage hex values, with one dark and one light anchor.
2. Add the biome to `xeno_worldgen.py`: climate cell (check for gaps, and blend edges with a shared low-density feature), features, colours. Add it to the preset.
3. Ground: add a `case` in `XenoGround.map`, so no vanilla grass, stone or sand stays visible.
4. Flora: mixed, patchy, rotated plants. Trees through `DreamTree` with a new `Pal`.
5. Hero structure with spacing 16–40 chunks and an exclusion zone from other heroes.
6. Fog rows in `XenoFog` (`FOG` distances, `COL` colours), two tint stops in the biome colours, and coloured light for each glow block.
7. Grep the biome's feature list for `minecraft:` entries and replace the tells.

## 6. Test recipe (minimal)
1. Build: `gradlew remapXenoworldJar -PvoxelCoreJar=…` produces `build/libs/xenoworld-1.0.0.jar`.
2. Test server: `build/xeno-run`, level-type `xenoworld:alien`, seed 4242, RCON on port 25599 through `python tools/rcon.py "<cmd>" ...`.
3. Run `locate biome/structure`, then count blocks. Count with `fill … structure_void replace <block>` followed by a restore: plain `replace X X` only counts changed states. Fills are capped at 32,768 blocks, so use 32³ cubes, and batch commands per block type because of Windows' command-line limit.
4. Grep the server log for `Exception|Failed to parse|Unknown`.
5. Install: close Minecraft, then copy the jar to your instance's `mods` folder. Fog and coloured light can only be checked in the client.
