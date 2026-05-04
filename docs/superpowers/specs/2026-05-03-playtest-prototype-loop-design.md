# Failstate 0 Playtest Prototype Loop

Date: 2026-05-03
Status: Approved prototype direction
Scope: Design only. No implementation changes in this document.

## Summary

The first playtestable prototype should prove the extraction loop before the wider class, crafting, base-building, and identity overhaul expands around it.

The prototype target is a desktop/dev playable loop:

1. Launch or enter a generated external mission.
2. Walk a clear insertion-to-objective-to-exfil route with optional branches.
3. Search fixtures over turn ticks.
4. Reveal hidden salvage entries.
5. Choose what to take into limited mission cargo.
6. Extract at an exfil marker.
7. Convert carried cargo into persistent station resources.
8. Spend those resources on a minimal station project.

This is not a mobile-polished release candidate. It is the first build where the core Failstate 0 question is playable: keep looting under pressure, or get out with what you have.

## Binding Defaults

These defaults resolve the gray areas from the prototype roadmap.

| Area | Decision |
| --- | --- |
| Playtest target | Desktop/dev build first. Android/mobile polish waits until the loop is fun. |
| Entry point | Use a dev mission launcher or direct route first, then wire the proper station sequence. |
| Loot shape | Use named salvage entries with size, value, and resource yields. Do not add random gear affixes yet. |
| Inventory pressure | Add a separate mission cargo system instead of relying on Shattered's backpack. |
| Search reveal | Reveal one hidden salvage entry per search tick. The player cannot see value before searching. |
| Search interruption | Moving, cancelling, or losing the action resets search progress for the prototype. |
| Extraction | Use a distinct exfil marker or room on the mission route. Extraction converts carried cargo. |
| Alert pressure | Turns, searching, firing, and high-value pickup should feed alert. |
| Swarms | Reuse existing mob and spawn plumbing with temporary sci-fi enemy definitions before new AI. |
| Marine timing | Build Marine combat after loot, cargo, extraction, and resource conversion are playable. |
| Prototype resources | Start with Scrap Alloy, Circuitry, and Biomass. Add more station families after the first loop. |
| Base projects | Use a minimal station project list: Life Support, Armory, Hangar. |
| Save/package reset | Rename package/save identity before persistent base saves become serious. |

The inventory rework is not optional. Shattered's backpack can remain for equipment, consumables, and transitional compatibility, but extracted salvage needs a different pressure model: cargo slots, cargo size, extraction value, and failure loss.

## Prototype Player Experience

The prototype can start from a developer shortcut instead of the final tutorial arc. That shortcut should still model the final loop honestly.

The player enters an Industrial Wreckage mission, sees fixture props along the main path and optional branch, and starts searching one by one. Each search tick costs a turn and reveals a salvage entry, not a guaranteed item grant. The player then chooses whether to take the revealed entry into mission cargo. Cargo has a small capacity, so a bulky salvage object should crowd out several compact objects.

If the player reaches exfil, carried cargo converts into station resources. If the player fails before extraction, unsecured cargo is lost. Capsuled loot and deployable capsules remain out of prototype scope unless a fixed capsule test hook is needed later.

## Loot And Cargo Model

Field loot should be physical and specific. Station resources should be processed outputs.

### Extraction Loot Research Inputs

Task 1 should be informed by other extraction inventories without copying their economies.

Research snapshot:

1. Escape from Tarkov separates large base stash storage from risky in-raid carried storage. Stashes range from 10x30 to 10x72 cells, can be upgraded, and in-raid inventory can be lost except for limited secure containers. Its loot containers also have their own grid sizes and content families, such as technical crates, ration crates, safes, weapon boxes, bodies, and sports bags.
2. Dark and Darker makes per-slot value a visible player skill. Its run inventory has 50 slots, and smaller treasures can outperform larger treasures by value density even when the larger object looks more impressive.
3. Marauders backpack data exposes useful "container efficiency": a bag's carried capacity is measured against the bag's own footprint. This supports the idea that future cargo expansions should be discoverable base/loadout improvements, not free global capacity.
4. The Cycle: Frontier uses weight capacity instead of grid shape, and fullness affects movement/noise. Failstate 0 does not need weight simulation now, but cargo fullness can later feed alert or mobility pressure.
5. Gray Zone Warfare reinforces the split between base locker size, carried equipment containers, and secure lockboxes. Failstate 0's fixed/crafted capsules should fill the secure-loot role later, while normal mission cargo remains losable.

Design implications for Failstate 0:

1. Every salvage entry needs mission cargo size, base storage size, value, resource yield, and usability.
2. Mission cargo percentage should be easy to compute. With first capacity `8`, size `1` is 12.5%, size `2` is 25%, size `3` is 37.5%, and size `4` is 50%.
3. Base storage percentage should also be easy to compute. With first base storage capacity `80`, size `1` is 1.25%, size `2` is 2.5%, size `3` is 3.75%, and size `4` is 5%.
4. Compact loot should not always be trash, and bulky loot should not always be best. The decision space needs compact high-value data/electronics, bulky project-solving machinery, low-value filler, and rare high-value bulky temptations.
5. Fixture archetypes should bias content families without revealing value. A technical console should skew Circuitry/Data-style output; a crate stack should skew Scrap Alloy/heavy parts; a bio growth should skew Biomass. The exact value stays hidden until search reveal.
6. Some salvage should be immediately useful for projects, some should process into resources, some should be analysis/crafting material later, and some should be poor value unless a specific project wants it.

Initial field salvage examples:

| Salvage | Mission size | Base size | Mission share | Base share | Value | Usability | Resource output |
| --- | ---: | ---: | ---: | ---: | ---: | --- | --- |
| Hull Plate Bundle | 3 | 3 | 37.5% | 3.75% | 3 | Process, project input | Scrap Alloy |
| Loader Servo | 2 | 2 | 25% | 2.5% | 3 | Process, crafting input | Scrap Alloy, Circuitry |
| Cracked Scanner Board | 1 | 1 | 12.5% | 1.25% | 2 | Process, analysis, project input | Circuitry |
| Cable Spool | 1 | 1 | 12.5% | 1.25% | 1 | Process, project input | Circuitry |
| Biomass Sample | 1 | 1 | 12.5% | 1.25% | 2 | Process, analysis | Biomass |
| Industrial Actuator | 4 | 4 | 50% | 5% | 6 | Project input, crafting input | Scrap Alloy, Circuitry |

Initial cargo rules:

1. Mission cargo has a small capacity, recommended first value `8`.
2. Salvage size consumes capacity.
3. Cargo can contain multiple salvage entries.
4. Taking cargo is explicit after reveal.
5. Dropping cargo can wait unless implementation needs it to keep tests or UI sane.
6. Cargo is lost on failed extraction.
7. Extracted cargo converts to station resources through a deterministic processor.

Do not use cash. The Tarkov influence is physical item pressure, not money. A trade beacon or market beacon remains a later station unlock.

Research references:

- Escape from Tarkov Looting: https://escapefromtarkov.fandom.com/wiki/Looting
- Dark and Darker loot value guide: https://www.studioloot.com/dark-and-darker/articles/maximizing-loot-value-guide/
- Dark and Darker Treasure: https://darkanddarker.wiki.spellsandguns.com/Treasure
- Marauders Backpacks: https://marauders.fandom.com/wiki/Backpacks
- The Cycle: Frontier Backpack: https://thecyclefrontier.fandom.com/wiki/Backpack
- Gray Zone Warfare Looting: https://gray-zone-warfare.fandom.com/wiki/Looting

## Search Reveal Model

Current fixture search behavior auto-reveals a fixture reward profile and can immediately grant `MissionSalvage`. The next loop slice should split that into three concepts:

1. Fixture contains hidden salvage entries.
2. Searching reveals entries over ticks.
3. Taking revealed entries adds them to mission cargo.

The visible fixture archetype must not expose value. A low-value crate and a high-value crate can look identical.

Recommended first behavior:

1. Each fixture owns a deterministic hidden contents list based on its placement and reward profile.
2. Each search tick reveals one unrevealed entry.
3. If all entries are revealed, additional search attempts return an already-searched result.
4. Search progress resets if the hero stops the search action before the current tick completes.
5. Final reveal logging should say what became visible, not that it was already collected.

## Extraction And Resource Conversion

Extraction should be a mission result, not merely walking downstairs.

Prototype extraction rules:

1. External missions expose an insertion cell, objective cell, and exfil cell.
2. The exfil cell is reachable by the validated critical path.
3. Activating exfil ends the mission successfully.
4. On success, mission cargo converts into station resources.
5. On failure, mission cargo is discarded.
6. Temporary run mods are not persisted.
7. Operator injury, wound timers, and hardcore mode stay out of this prototype unless required by existing death flow.

Station resource conversion should start deterministic. For example, a `Loader Servo` always yields the same Scrap Alloy and Circuitry amounts until playtesting proves a need for variance.

## Minimal Station Layer

The prototype station layer should be intentionally plain.

Required concepts:

1. A station resource ledger for Scrap Alloy, Circuitry, and Biomass.
2. A project list with Life Support, Armory, and Hangar.
3. A way to spend resources into a project.
4. A way to report completion/unlock flags.

The full base-builder and city-builder-like expansion are later layers. The prototype only needs to prove that extracted salvage changes station state and gives the next run a reason to exist.

Recommended first project costs:

| Project | Scrap Alloy | Circuitry | Biomass | Prototype unlock |
| --- | ---: | ---: | ---: | --- |
| Life Support | 4 | 2 | 1 | Marks the station as stable. |
| Armory | 3 | 3 | 0 | Marks loadout editing as available. |
| Hangar | 6 | 4 | 0 | Marks external mission selection as available. |

These numbers are starting values for playtesting, but they are concrete enough for tests and UI.

## Alert And Swarm Pressure

Alert exists to turn searching into tension. It should come after loot/cargo/extraction works, not before.

Recommended prototype events:

| Event | Alert gain |
| --- | ---: |
| Turn spent | 1 |
| Search tick | 3 |
| Manual weapon fire | 4 |
| High-value salvage pickup | 5 |
| Objective salvage pickup | 8 |

Recommended thresholds:

| Alert | Effect |
| ---: | --- |
| 25 | Warning message and light spawn chance. |
| 50 | Reinforcement spawn. |
| 75 | Stronger repeated pressure. |
| 100 | Extraction pressure state with repeated spawns. |

Use existing mob creation/spawn seams first. Enemy art, final enemy taxonomy, advanced AI, and deep swarm ecology are not needed for the first playtest loop.

## Marine Vertical Slice

The Marine should not block the extraction prototype. Build the Marine once the loop can be played with basic combat.

First Marine scope:

1. Manual pulse rifle.
2. Shoulder-mounted turret as a free extra attack on cooldown.
3. No drone companion behavior.
4. Overwatch after basic manual ranged attacks are proven.
5. Passive tree after extraction and base resource persistence are proven.

This keeps class work grounded in a loop we can actually test.

## Save And Identity Boundary

Failstate 0 saves must be incompatible with Shattered Pixel Dungeon saves. Package and namespace rename work should happen before station progression becomes durable enough that we care about preserving local prototype saves.

Prototype sequencing:

1. Build the extraction loop in the current package for speed.
2. Add station persistence only behind a Failstate 0 save/version namespace.
3. Rename package/application/save identity before broad playtest distribution.
4. Preserve license and credits exactly as required.

## Non-Goals For The Playtest Prototype

Do not implement these before the first loop is playable:

1. Random gear affixes.
2. Full weapon crafting.
3. Permanent ARPG passive tree.
4. Multiple operators.
5. Narrative branches.
6. Capsule crafting.
7. Market Beacon trading.
8. Mobile UI polish.
9. Final sci-fi art pass.
10. Full package rename before there is durable station save state.

## Acceptance Criteria

The prototype direction is satisfied when:

1. A generated external mission can be launched through a dev path.
2. Fixtures contain hidden salvage entries.
3. Search ticks reveal entries without auto-collecting them.
4. The player can explicitly take revealed salvage into limited mission cargo.
5. Mission cargo capacity limits greedy pickup.
6. Exfil successfully converts cargo into station resources.
7. Failed extraction loses mission cargo.
8. A minimal station ledger persists resources in memory or save state.
9. A minimal station project can consume resources and set an unlock flag.
10. Alert pressure can be added on top without rewriting loot or extraction contracts.

## Next Implementation Plan

The next plan should implement the loop in this order:

1. Salvage content and cargo contracts.
2. Search reveal instead of auto-grant.
3. Explicit take/carry action.
4. Exfil and extraction result.
5. Station resource ledger and project spending.
6. Alert pressure.
7. Marine prototype loadout.

Each task should be test-first and committed separately where practical.
