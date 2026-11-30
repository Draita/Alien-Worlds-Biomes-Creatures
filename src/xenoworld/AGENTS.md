# Xenoworld: guide for agents

Read this before you add or change a biome, feature, plant, structure or texture here.

1. Read `docs/xenoworld-biome-spec.md` (principles, pipeline, rules, test recipe) and `.agents/skills/biome-composition/SKILL.md`.
2. **No vanilla tells:** never ship a recognisable vanilla element with a tint (glow berries, cave vines, spore blossom, seagrass, kelp, monster rooms, vanilla grass or stone ground). Use or make an alien replacement. The table is in the spec, section 2.
3. **Nothing identical twice:** plants get random rotation and 2–3 variants, placement is mixed and noise-patchy, and there are no flat counts.
4. **Every tree regrows:** canopy blocks are `XenoTrees.Leaves` (non-persistent at generation), leaves drop a sapling, and every palette has a `XenoTrees.Sapling`.
5. Edit the generators (`tools/xeno_worldgen.py`, `tools/xeno_gen.py`, `tools/xeno_retex.py`), never the generated JSON or assets.
6. Features clamp to origin ±14. Big shapes are Structures that sample the footprint corners. Reuse Dreamworld through `dreamworld.preview.XenoBridge`.
7. Every new glow block needs a colour in the instance `config/coloredlight.json`. Every new biome needs a fog row in `client/XenoFog.java`.
8. Keep testing minimal: build, `rcon` locate and count on the seed-4242 test server, grep the log, then install with Minecraft closed.
