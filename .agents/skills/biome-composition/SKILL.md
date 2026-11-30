---
name: biome-composition
description: Audit or design a Minecraft biome's visual composition (landmarks, scale hierarchy, density and clearings, value/colour contrast, colour gradients, mist, glow, edges). Use when adding or reviewing biomes, features or structures, or when a biome "looks flat/cluttered/samey".
---

Read a biome as a picture seen from a player's eye height and from a hilltop, not as a feature list. Data lives in `tools/xeno_worldgen.py` (counts, colours, climate), Java shapes in `src/xenoworld/java/xenoworld/`.

Checklist (score each Good / Weak / Broken, with the number that proves it):
1. **One hero per biome.** One landmark type that is clearly the biggest, rarest silhouette (structure or giant feature), visible from ~150 blocks. Two landmarks of similar size compete, so pick one or split them by biome.
2. **Scale hierarchy: big / medium / small at roughly 1 : 10 : 100 per area.** Hero is rare (spacing 16–40 chunks), medium (trees, spires, rocks) every chunk or two, small (plants) everywhere. Medium must stay clearly smaller than the hero.
3. **Negative space.** Density should vary: groves and clearings, not a flat `count`. Use `noise_based_count` / `noise_threshold_count` / `rarity_filter`. If every chunk looks the same, it's broken.
4. **Silhouette language.** Each biome has one shape idea (needles, domes, discs, ribs). Features that contradict it weaken it.
5. **Value contrast.** About 60% dominant tone, 30% secondary, 10% accent. Check sky, fog, grass and foliage hex values: if they are all mid-value in the same hue, the biome is mush. Need one dark and one light anchor.
6. **Glow as accent.** Light blocks are around 10% and clustered (lanterns under a canopy, a lit path, a glowing heart), not sprinkled evenly. Keep some darkness so the glow reads. Caves especially.
7. **Ground plane.** The floor is most of the view. Vanilla grass, stone or dirt showing through means the palette breaks. Check surface rules, cliffs and the default block.
8. **Layers.** Canopy, understory and ground cover should each be present where the theme wants them, and each in a different value.
9. **Edges and transitions.** Borders between biomes should have an ecotone (a shared feature at low density, colour ramp), not a hard line. Check climate params for single-axis splits.
10. **Rhythm and repetition.** Repeated elements need variation in size, rotation and spacing. A procedural salt alone isn't enough if the size range is narrow.
11. **Atmosphere.** Fog depth per biome (`client/XenoFog.java` FOG table: day/night start-end, night swell for dread) and coloured light per glow block (instance `config/coloredlight.json` `blockColors`, hex). One dominant light hue plus one complementary accent (violet + teal).
12. **No vanilla tells.** No recognisable vanilla element with only a tint (glow berries, cave vines, spore blossom, seagrass, monster rooms, vanilla ground). Replace keeping the role, not the look. Table in `docs/xenoworld-biome-spec.md`.
13. **Colour gradients, not flat tints.** One flat tint per biome reads as a filter.
    - Each biome needs two colour stops for its ground and foliage:
      - `grass_color` is stop A, the dominant 60%.
      - `foliage_color` is stop B, the 30% drift.
    - Give both stops as the *bright* end: the greyscale texture (luminance 0.55–1) multiplies them down.
    - `client/XenoTint` does the rest:
      - mixes A and B through smooth patch noise (~28-block drifts plus ~9-block detail);
      - darkens lowland and cave floors;
      - lightens and desaturates ridges (atmospheric perspective);
      - adds ±2.5% per-block grain.
    - Vanilla blends these colours across biome borders, which gives the ecotone for free.
    - Never tint glow blocks: they stay the pure 10% accent.
14. **Mist is a composition tool.** Fog colour is the frame (the 30% mid tone), so the subject must sit darker or lighter than it.
    - Per biome, `XenoFog.COL` holds {day, dusk, night, low mist, mist %}:
      - day is the mid-tone frame;
      - night is the dark anchor;
      - dusk is a warm complement for the sunset minutes;
      - mist is the light anchor. It pools below ~sea+28 and pulls the fog distance in there.
    - Pale lowland mist against dark ridge silhouettes gives depth. Example: Mirror Lakes, 80% bone mist over black water.
    - Clear biomes with a silhouette hero keep the mist low. Example: Resonant Spires at 15%, dark spires against pale cold air.
    - Check: is the hero's value opposite to its fog's? If they share a value, the hero disappears.

Colour scheme rules learnt:
- Write each biome down as sky / fog / water / stop A / stop B / accent. Check that one of them is clearly dark (water or night) and one clearly light (mist or ground).
- Keep each biome's hue family narrow (violet to indigo, mauve to bone, grey-lilac to teal) and let *value* do the work. Use the complementary teal only as a drift or an accent, never as the dominant colour.
- Tint stops are colours before multiplication: the rendered ground is about 0.55–1 × stop × height shade. Pick stops about 25% brighter than the colour you want to see.
- The fog colour hook sits just before `RenderSystem.clearColor` in `FogRenderer.setupColor`, so the sky horizon, the clear colour and the terrain fog stay one colour. Changing only the shader fog colour leaves a seam at the horizon.

Report:
- a table of biome × checklist item, with the evidence;
- the top 5 fixes, ranked by impact over effort, each naming the file and the number to change.

Fix with data (counts, noise placement, colours, sizes) before writing new Java.
