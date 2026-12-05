# Low Poly Island Insects – 21 Rigged Animated Bugs, Butterflies, Fireflies — Blend

Thanks for getting this pack! If it helps your project, a quick rating on Fab really helps a small solo shop.

33 stylized low-poly models: 21 rigged, animated island insects and small creatures. Formats: GLB / FBX / Blend (one zip per format, see Downloads below). Godot 4 sample project included (GLB zip).
In the sample: fireflies light up the night, butterflies over the flowers, a spider web that tears when you walk through.
21 of them are rigged and animated (idle / walk / fly / swim clips by species).
Bonus: the bare 240 m game-size island from the Island kit as a stage, and the rigged castaway (Kobo 19-bone rig) as the sample's player.
This pack is part of the Low Poly Tropical Island Kit (a whole 1.25 km deserted island with everything: jungle, camp and raft, shipwreck and ruins, 58 animals, waterfalls and a sea cave). Want the whole island? Get the full kit – it costs less than the split packs together.
Total 42533 triangles for one of each model.

- Units: meters, real-world scale.
- Materials: `palette32` (ONE 512x256 palette texture with 3-tone shading baked in; use nearest / point filtering), `Kobo_Water` (falls, pond, stream – use your water shader), `Kobo_Foam` (surf line), `Kobo_Emissive` (flames, glow worms, firefly lamps – make it emissive).
- Front = Blender -Y = glTF / Godot +Z. Transforms applied.
- Each .blend has its images packed. Saved with Blender 5.1.
- All names and designs are invented (no real islands, landmarks, ships or characters). The stone face is an original carving, not a real statue.
- The sample's background music is an original track made for this kit; you may use it in your project.
- Made with AI assistance (CreatedWithAI). Checked in Godot 4.7.2. Unity: use the FBX zip (it has an import helper). Unreal: standard GLB / FBX, not tested there.

## Downloads: one zip per format
This pack is delivered as 3 separate zip files. **This zip contains the Blend version only.** Download the other zips from the same store page if you need another format (you do not need all of them).

| Zip | Contains |
| --- | --- |
| `LowPolyIslandInsects_GLB_v1.0.0.zip` | GLB models (glTF binary) + the ready-to-run Godot 4 sample project |
| `LowPolyIslandInsects_FBX_v1.0.0.zip` | FBX models |
| `LowPolyIslandInsects_Blend_v1.0.0.zip` | Blender (.blend) files |

The same README is in each model zip.

## How the pieces fit
- REAL SCALE: 1 unit = 1 m. Sea level = 0. The main island is 1.25 km across; its spots (camp, pond, summit, ruins, cape, lookout, coves, wreck) are listed in its spec / manifest.
- Every model: origin on the ground at the base, front = -Y (Blender) / +Z (Godot). Trees and rocks: origin at the foot.
- The island terrain includes the sea bed and lagoon (so any flat water plane at 0 reads tropical) and a separate pond/stream water mesh and a surf-line mesh.
- Raft stages share one origin: swap stage 1 -> 4 at the same transform to 'build' it.

## Moving parts, things to try, collision
- 19 moving part(s) are SEPARATE child objects with their origin on the pivot: the parts that move in this pack (lids, flames, sails, oars, wind-swaying leaves, pick-ups) – each is its own node with its pivot, listed in PIVOTS.txt. See PIVOTS.txt.
- Empties (markers): use / sit / sleep / climb / lookout points are in each model's spec (manifest.json): where a character stands, sits, lies or climbs.
- Things to try in the Godot sample: walk through the spider web (it tears), watch the butterflies over the flowers, press N for night: the fireflies blink and the moths come out; crouch by the anthill.
- `<name>_shadow` = a 2-triangle soft shadow plane under props. Delete it if you use real-time shadows only.
- Blend: the same collision shapes are in a hidden collection named `Collision`.

## LODs (lighter versions for far away)
- 5 heavier models come with LOD1 (and some with LOD2): about 62 % fewer triangles at LOD1, same palette, origin and size. Collision stays on the full model. Suggested switch: LOD1 below 25 % of screen height, LOD2 below 10 %. Full list: LODs/LOD_LIST.txt.
- LOD files are in the GLB and FBX zips (LODs/).

## Characters (rigged + animated)
- In `characters/`. One palette texture, same scale. The castaway uses the Kobo 19-bone humanoid rig (mixes with the other Kobo characters; +X = the character's left). Clips are named actions in the file (GLB / FBX animations, Blend actions).
- Blender: each clip is an action (NLA-free); pick it in the Action Editor.
- The castaway – the player AND the NPC of the sample (33 clips: walk, run, swim, climb, chop, fish, sleep, SOS wave ...) — `shima_castaway_01` (3506 tris, 1.779 m, 19 bones): Idle, Walk, Run, Walk_Back, Jump_Start, Jump_Air, Jump_Land, Attack, Attack2, Hit, Block, Roar, Death, Pickup, Interact, Spawn, Bow, Wave, Talk, Sit, SOS_Wave, Sit_Ground, Warm_Hands, Sleep, Chop, Fish_Cast, Fish_Wait, Swim, Climb, Drink, Look_Far, Paddle, Carry

## Contents

### 4b Nature props: nests, hive, web, burrows, feathers
- Anthill — `shima_anthill_01` (658 tris)
- Spider web (tears when you walk through) — `shima_spider_web_01` (2022 tris, 1 moving part(s))
- Termite mound — `shima_termite_mound_01` (404 tris)

### 9 Insects and small creatures (rigged, animated)
- Ant — `shima_ant_01` (284 tris)
- Ant leafcutter — `shima_ant_leafcutter_01` (304 tris)
- Bee — `shima_bee_01` (422 tris)
- Beetle rhino — `shima_beetle_rhino_01` (600 tris)
- Beetle stag — `shima_beetle_stag_01` (604 tris)
- Butterfly blue — `shima_butterfly_blue_01` (656 tris)
- Butterfly orange — `shima_butterfly_orange_01` (752 tris)
- Butterfly swallowtail — `shima_butterfly_swallowtail_01` (704 tris)
- Butterfly white — `shima_butterfly_white_01` (560 tris)
- Butterfly yellow — `shima_butterfly_yellow_01` (608 tris)
- Caterpillar — `shima_caterpillar_01` (704 tris)
- Cicada — `shima_cicada_01` (380 tris)
- Dragonfly blue — `shima_dragonfly_blue_01` (586 tris)
- Dragonfly red — `shima_dragonfly_red_01` (586 tris)
- Firefly — `shima_firefly_01` (580 tris)
- Grasshopper — `shima_grasshopper_01` (322 tris)
- Ladybug — `shima_ladybug_01` (675 tris)
- Mantis — `shima_mantis_01` (436 tris)
- Moth moon — `shima_moth_moon_01` (656 tris)
- Snail — `shima_snail_01` (510 tris)
- Spider — `shima_spider_01` (316 tris)

### 0 Bonus stage dressing
- Bush bougainvillea (bonus: dresses the sample island) — `shima_bush_bougainvillea_01` (2650 tris, 1 moving part(s))
- Bush hibiscus red (bonus: dresses the sample island) — `shima_bush_hibiscus_red_01` (2258 tris, 1 moving part(s))
- Coconut palm A (coconuts drop when you shake it) (bonus: dresses the sample island) — `shima_palm_coconut_a_01` (1916 tris, 6 moving part(s))
- Palm coconut b (bonus: dresses the sample island) — `shima_palm_coconut_b_01` (2100 tris, 6 moving part(s))
- Plant beach grass (bonus: dresses the sample island) — `shima_plant_beach_grass_01` (842 tris, 1 moving part(s))
- Plant flower patch a (bonus: dresses the sample island) — `shima_plant_flower_patch_a_01` (1178 tris, 1 moving part(s))
- Plant jungle grass (bonus: dresses the sample island) — `shima_plant_jungle_grass_01` (962 tris, 1 moving part(s))
- Tree dome a (bonus: dresses the sample island) — `shima_tree_dome_a_01` (2508 tris, 1 moving part(s))

### 0 Bonus stage island
- Bonus: bare game-size island 240 m (the stage of the Godot sample – dress it with this pack) — `shima_island_game_240m_01` (10284 tris)

## Works with
Same palette and scale as the other Kobo Assets packs. Part of the Low Poly Tropical Island Kit; mixes directly with the other island packs (camp, jungle, wreck, wildlife, falls, insects).

## Credits
- No fonts or third-party textures. Music: original, made for this kit.

## Version history
- 1.0.0: first release.

## License (for buyers)
A short summary of what you may do with this pack. The licence of the store you bought it from (on Fab: the Fab Standard License / EULA) is the binding one and wins if anything here differs.

You may:
- use the assets royalty-free in personal and commercial projects: games, apps, VR/AR, films and videos, renders, streams, prototypes and client work;
- edit, recolour, cut apart and combine them with other assets;
- distribute them as part of a finished game, app, video or render (inside that product, not as separate asset files for others to reuse).

You may not:
- resell, share, give away or re-upload the asset files themselves, original or modified: not on their own, not inside another asset pack, template, kit or library, and not in a public repository;
- present the assets as your own work for sale as assets.

Created with AI-assisted tools.
Credit ("Assets by Kobo Assets") is welcome but not required.
