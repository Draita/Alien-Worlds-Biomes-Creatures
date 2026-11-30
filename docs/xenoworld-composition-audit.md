# Xenoworld composition audit (biome-composition skill)

The evidence comes from `tools/xeno_worldgen.py`, `DreamTree.java`, `XenoFeatures.java` and a test-server block count around the spawn Skyarch (seed 4242).

| # | Lantern Weald | Resonant Spires | Mirror Lakes | Glowroot Hollows |
|---|---|---|---|---|
| 1 Hero | Weak: the Skyarch (spacing 18) and the Overgrown Cathedral (34) compete, and the Skyarch canopy hides the cathedral | Broken: three candidates, the Echo Cathedral (34), the crystal_giant umbrella (18) and the 14–40 tall spires | Weak: the pale_giant needs y > sea+1, and this biome is mostly ocean, so it almost never spawns | Broken: none |
| 2 Scale | Weak: 9 trees per chunk (count 3 + 6), some up to 25 tall, crowd the hero | Broken: crystal pines (size 6) are 24–38 tall, the same height as the spires | OK: giant lilies, reeds | n/a |
| 3 Negative space | Broken: flat counts everywhere, no clearings | OK: open plain (spire 1/2 chunks) | Good: the water is the space | Broken: 125+125 scans per chunk, so every cave looks the same |
| 4 Silhouette | Weak: umbrella and blob trees both read as domes | Broken: needle language, but the umbrella crystal giant and the round crystal canopies break it | OK | n/a |
| 5 Value | Broken: sky 6B4FA0, fog 8A6FC7, grass 7A4FB8 and foliage 9B5FD6 are all mid-violet, with no dark anchor | Good: dark sky 2B2440 and fog 4A3A5A behind light crystals | Good: bone sky C8BFAE against black water 0A0812 | n/a |
| 6 Glow | Weak: bloom leaves are about 17% of the canopy (5.9k of 34.6k leaves), sprinkled evenly, on top of glowbulbs and lantern blooms | OK: crystals at light 6 | OK: lilies at light 9 | Broken: glowroot on every ceiling, so caves have no darkness left |
| 7 Ground | Broken: vanilla stone cliffs and dirt, only tinted grass | Broken: same | OK: mostly water | Weak: vanilla stone walls |
| 8 Layers | Good: canopy, bushes and ferns | Weak: no understory | OK | Weak: only ceiling and floor |
| 9 Edges | Broken: Weald and Spires split on humidity = 0 only, so the border is a hard line | same | OK: the coast is a natural edge | n/a |
| 10 Rhythm | Good: per-tree salt, 7 shapes | Weak: same spire every time | OK | Weak |

## Top fixes (impact / effort)
1. **Groves and clearings in the Weald.** Replace the flat `treep(3)`/`treep(6)` with `noise_threshold_count` (for example 0 above the noise threshold, 10 below it). This only touches the JSON in `xeno_worldgen.py`.
2. **One hero per biome.**
   - Spires: drop `crystal_giant`, or turn it into a giant needle instead of an umbrella.
   - Crystal trees: change sizes `[6,6,0,1]` to `[0,1,1,5]` so they stay under 15 blocks and the spires dominate.
   - Weald: give the cathedral an exclusion zone from the Skyarch (structure_set `exclusion_zone`).
3. **Value anchor in the Weald.** Darken grass to about 3A2652 and foliage to about 5A3A80 so the bloom and glow pop. Make bloom leaves about 8% and clustered: in `DreamTree.Pal`, use the accent only on the canopy rim, or set the share by noise.
4. **Cave darkness.** In Glowroot Hollows, lower the glowroot and moss counts from 125 to about 30, and wrap them in a `rarity_filter` so you get lit grottos between dark tunnels.
5. **Ground plane.** Add per-biome surface rules (a custom `noise_settings` or a surface-rule injection) so the Weald gets violet moss and umbral stone cliffs, and the Spires get umbral stone and calcite. Without this, about half of each view is vanilla.
- Then: move Mirror Lakes into a shallow band (continentalness about -0.19 to -0.11 plus low erosion) so it reads as lakes, not sea, and lets the pale giants spawn. Add a low-density ecotone feature, for example a few spires at the edge of the Weald.
