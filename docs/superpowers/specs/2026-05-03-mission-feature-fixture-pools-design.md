# Failstate 0 Mission Feature And Fixture Pools

Date: 2026-05-03
Status: Draft design for implementation planning
Scope: Design only. No implementation changes in this document.

## Summary

Failstate 0 external missions need feature and fixture pools that can attach salvage opportunities, risky distractions, soft blockages, special finds, capsule opportunities, and future interaction hooks to the mission route without breaking the extraction map contract.

The current mission-generation work already gives us `MissionProfile`, `MissionFixtureTag`, `MissionSectorPlan`, `MissionLayoutReport`, and `ExternalMissionLevel`. The next design layer should reserve invisible fixture cells after a level is generated and sector-tagged. These reservations become stable anchors for later systems, but they should not yet paint terrain, spawn loot, create interaction prompts, adjust alert meters, or expose reward value to the player.

The central rule is simple: fixtures are allowed on the critical path because temptation belongs there, but no fixture may hard-block insertion-to-objective-to-exfil progress. Optional branches can carry higher average reward and higher risk, while critical-path fixtures keep a lower average reward with a real, hidden chance of meaningful payoff.

## Problem

The sector planner answers where the mission's insertion, approach, objective, exfil, and optional branch areas are. It does not yet answer what those spaces contain.

Later systems need stable answers to these questions:

1. Where can a locker, crate stack, damaged console, capsule, noise source, or special find attach?
2. Which fixtures are tempting pass-by decisions on the critical path?
3. Which fixtures belong in optional branches with higher reward and risk?
4. Can a fixture seem to block the route without actually trapping the player?
5. Can the generator prove the critical path still works if a planned fixture occupies its future footprint?
6. Can reward value stay hidden until the player spends time searching?

If fixture placement is left to later interaction code, those systems will infer intent from raw room geometry. That would make the procgen contract fragile. A fixture planner gives future loot, crafting-resource, hacking, capsule, alert, and swarm systems a shared source of truth.

## Current State

Relevant live contracts:

- `MissionProfile` owns a weighted `fixtureWeights` map keyed by `MissionFixtureTag`.
- `MissionFixtureTag` currently includes `LIGHT_SALVAGE`, `HEAVY_SALVAGE`, `LOCKED_CONTAINER`, `FIXED_CAPSULE`, `NOISE_SOURCE`, `OPTIONAL_OBJECTIVE`, and `SPECIAL_FIND`.
- `MissionProfiles.industrialWreckageFreighterSpine()` already defines fixture weights for the first proof-of-concept profile.
- `MissionSectorPlan` identifies insertion, objective, exfil, critical-path rooms, and an optional `LOOT_BRANCH` sector when branch rooms exist.
- `MissionLayoutReport` reports the generated mission size, route, sector, and reachability data.
- `ExternalMissionLevel` is the Shattered reuse seam where the planner can run after rooms are generated, painted, and sector-tagged.

Current gap:

- No system reserves concrete cells for fixture anchors or footprints.
- No report distinguishes critical-path fixtures from optional-branch fixtures.
- No validation can prove a planned fixture footprint preserves route safety.
- No contract hides fixture value while still supporting weighted reward intent.

## Design Goals

1. Reserve concrete fixture cells now so later systems do not guess.
2. Keep reservations invisible and non-interactive in this slice.
3. Put fixtures on the critical path as real pass-by temptations.
4. Allow critical-path fixtures to occasionally be valuable while keeping average value lower than optional branches.
5. Keep fixture value hidden until a future search interaction resolves it.
6. Support optional branches as denser, riskier, higher-average-reward fixture zones.
7. Allow soft block fixtures only when a bypass route is proven.
8. Reuse Shattered room geometry, room graph, map cells, and reachability checks.
9. Make the planner deterministic under the same profile, level seed, and generated layout.
10. Produce a reportable data contract that tests can verify without running the UI.

## Non-Goals

This slice should not implement:

- Search actions.
- Turn-tick costs for looting.
- Resource item drops.
- Salvage conversion, dismantling, selling, or trading.
- Gear blueprints.
- Player inventory or capsule banking behavior.
- Alert, noise, or swarm runtime effects.
- Hacking, lockpicking, keys, or trap disarming.
- Visual props, tiles, sprites, or terrain mutation.
- UI prompts, tooltips, inspect panels, or minimap markers.
- Narrative log entries or dialogue snippets.

Those systems should consume the fixture plan after the placement contract is proven.

## Feature And Fixture Vocabulary

A feature is mission intent.

Examples:

- A pass-by loot temptation.
- A side reward.
- A noisy machine.
- A locked container.
- A capsule opportunity.
- A special find.
- A soft blockage.

A fixture is the planned map reservation that can later become a real world object.

Examples:

- A locker anchored to cell `123`.
- A crate stack occupying cells `204`, `205`, and `238`.
- A damaged console with a one-cell interaction footprint.
- A capsule landing zone that needs a reserved footprint and future holdout behavior.

The fixture planner should produce fixtures, not final gameplay. The same high-level feature can map to different fixture archetypes depending on mission theme and room geometry.

## Fixture Intent

Add a fixture intent concept separate from `MissionFixtureTag`.

Initial values:

| Intent | Purpose |
| --- | --- |
| `PASS_BY` | A tempting fixture placed where the player is likely to walk past it on required progress. |
| `SIDE_REWARD` | A fixture placed in an optional branch, usually with better average reward or more risk. |
| `ANCHOR` | A fixture that marks an objective-like or future-system anchor, such as a capsule or special find. |
| `SOFT_BLOCK` | A fixture footprint that appears to obstruct a route but has a verified bypass. |

Intent answers why the fixture exists. `MissionFixtureTag` answers what content family it belongs to.

## Hidden Reward Profile

Fixture value must never be obvious before the player stops and searches.

The planner may still attach hidden reward intent so future loot resolution can honor mission tuning. This should not be surfaced through visible archetype, sprite quality, prompt text, or map marker.

Initial hidden reward tiers:

| Tier | Use |
| --- | --- |
| `LOW` | Common salvage and low-value clutter. |
| `MID` | Useful salvage, crafting inputs, or basic mod chances. |
| `HIGH` | Rare components, blueprint chances, strong mod chances, or large scrap value. |
| `SPECIAL` | Keystone, profile-specific, or rare named fixture output. |

Critical-path fixtures should skew toward `LOW` and `MID`, but must retain a small chance for `HIGH` or `SPECIAL` when the profile allows it. Optional branch fixtures should skew higher on average. The player sees only a generic fixture archetype until search resolution.

## Visible Archetype

Visible archetype should describe what the object looks like without revealing what it is worth.

Initial generic archetypes:

| Archetype | Notes |
| --- | --- |
| `LOCKER` | One-cell lootable storage. |
| `CRATE` | One-cell salvage container. |
| `CRATE_STACK` | Multi-cell obstruction or salvage cluster. |
| `TOOL_CABINET` | Industrial salvage source. |
| `DAMAGED_CONSOLE` | Hacking, noise, objective, or salvage candidate. |
| `SEALED_PANEL` | Locked or tool-gated fixture candidate. |
| `BROKEN_DRONE_RACK` | Industrial wreckage salvage candidate. |
| `CAPSULE_SOCKET` | Fixed capsule opportunity anchor. |

A high-value crate and a low-value crate can share the same visible archetype. The search interaction decides what the player actually gets.

## Placement Data Contract

Introduce a `MissionFixturePlacement` value object.

Recommended fields:

- `id`
- `tag`
- `intent`
- `sectorRole`
- `criticalPath`
- `optionalBranch`
- `anchorCell`
- `footprintCells`
- `blocksMovementWhenMaterialized`
- `bypassRequired`
- `bypassVerified`
- `rewardProfile`
- `visibleArchetype`
- `pressureHint`
- `sourceRoom`

The first implementation can simplify `pressureHint` and `sourceRoom` if the surrounding Java surface makes them awkward, but `anchorCell`, `footprintCells`, intent, tag, sector role, critical-path flag, hidden reward profile, visible archetype, and bypass state are the minimum useful contract.

## Fixture Plan Contract

Introduce a `MissionFixturePlan` value object.

Recommended fields and helpers:

- `placements`
- `placementCount`
- `criticalPathPlacementCount`
- `optionalPlacementCount`
- `softBlockPlacementCount`
- `placementsForTag(MissionFixtureTag tag)`
- `placementsForIntent(MissionFixtureIntent intent)`
- `placementsForSector(MissionSectorRole role)`
- `reservedCells`
- `hasOverlappingFootprints`
- `allSoftBlocksBypassVerified`

This plan should be exposed from `ExternalMissionLevel` after generation, similar to the sector plan and layout report.

## Placement Rules

Critical-path placement:

- Allowed and important.
- Used for pass-by tension: "Do I spend turns searching this, or keep moving?"
- Lower average reward than optional branches.
- Nonzero chance for high-value results when the profile supports it.
- No hard blocking.
- Soft blockage only with a proven bypass around the footprint.

Optional-branch placement:

- Higher density than critical-path placement.
- Higher average reward.
- Better home for `LOCKED_CONTAINER`, `NOISE_SOURCE`, `FIXED_CAPSULE`, `OPTIONAL_OBJECTIVE`, and `SPECIAL_FIND`.
- Can carry more pressure risk because the player chose to leave the main route.

Objective and exfil-adjacent placement:

- Valid for `ANCHOR` fixtures.
- Should avoid occupying entrance, objective, or exfil cells.
- Should preserve tactical room to fight, retreat, or path around.

Soft-block placement:

- Reserves a footprint that would block movement if materialized.
- Simulates that footprint as blocked before accepting the placement.
- Requires insertion-to-objective-to-exfil connectivity to remain true.
- Sets `bypassRequired` and `bypassVerified` when accepted.
- Gets rejected or downgraded to a non-blocking placement when bypass validation fails.

## Cell Reservation Rules

Fixture candidates should prefer Shattered room geometry instead of ad hoc map guessing.

Candidate cells should:

- Be inside the generated level bounds.
- Be in generated rooms that belong to the selected sector.
- Prefer room interior or item-placeable points where the room API supports it.
- Avoid entrance, objective, and exfil cells.
- Avoid doors, narrow connectors, and forced transition cells unless validating a soft block.
- Avoid overlapping existing fixture footprints.
- Avoid excessive clustering unless the fixture is intentionally a multi-cell cluster.
- Keep enough local walkable space for future interaction.

For the first implementation, fixtures may be one-cell or simple multi-cell footprints. Complex shapes can wait until art and interaction rules need them.

## Planner Flow

The fixture planner should run after the level has:

1. Selected a `MissionProfile`.
2. Generated rooms through the Shattered builder.
3. Painted terrain.
4. Built a `MissionSectorPlan`.
5. Built the route and layout report used for validation.

Recommended flow:

```text
MissionProfile
  -> ExternalMissionLevel generation
  -> MissionSectorPlan
  -> candidate cells by sector
  -> fixture budget by size/profile
  -> weighted tag selection
  -> intent selection by sector and route role
  -> hidden reward profile selection
  -> visible archetype selection
  -> cell and footprint reservation
  -> overlap and bypass validation
  -> MissionFixturePlan
  -> MissionLayoutReport fixture fields
```

The first planner can use conservative constants for fixture budget if `MissionScaleContract` does not yet expose fixture density. The important part is to keep the budget centralized so mission size and site theme can tune it later.

## Budget Direction

The exact numbers are placeholders until playtesting.

Initial direction:

- `POC` maps should generate enough fixtures to create route tension without turning every room into a rummage checklist.
- Critical-path fixtures should be common enough that the player walks past temptation every run.
- Optional branches should usually have better fixture density than the main route.
- `SPECIAL_FIND` and `FIXED_CAPSULE` should remain rare.
- `NOISE_SOURCE` and `LOCKED_CONTAINER` should be common enough to exercise future interaction rules, but not so common that every branch feels gated.

The planner should report placement counts by tag, intent, and sector so these values can be tuned from generated evidence rather than gut feel.

## Report Additions

Extend mission reporting with fixture fields once implementation begins.

Recommended `MissionLayoutReport` additions:

- `fixtureCount`
- `criticalPathFixtureCount`
- `optionalFixtureCount`
- `softBlockFixtureCount`
- `bypassVerifiedSoftBlockCount`
- `fixtureReservedCellCount`
- `fixtureOverlapCount`
- `hiddenHighValueCriticalPathFixtureCount`
- `hiddenHighValueOptionalFixtureCount`

The high-value counts are for tests and tuning only. They must not imply visible player knowledge.

## Validation Gates

Implementation should prove:

1. A generated mission can produce a fixture plan when capacity exists.
2. Fixture placement is deterministic for the same profile and generated layout.
3. Fixture anchors and footprints stay inside level bounds.
4. Fixture footprints do not overlap.
5. Fixtures can appear on the critical path.
6. Fixtures can appear in optional branches when optional rooms exist.
7. Critical-path fixtures can include hidden high-value rewards at a lower rate than optional fixtures.
8. Visible archetype does not encode reward tier.
9. Soft-block fixtures are accepted only when the blocked-footprint simulation preserves insertion-to-objective-to-exfil connectivity.
10. Failed soft-block bypass validation rejects or downgrades the placement.
11. The fixture planner does not mutate terrain, heaps, mobs, items, UI state, or alert state.
12. Existing mission route and sector tests still pass.

## Options Considered

### Mark Rooms Only

Room-only marking is simple and might be enough for broad content budgets.

Rejected as the main plan because it cannot prove the soft-block rule. It also forces later interaction code to choose cells without the planner knowing whether those choices overlap, block a route, or sit too close to mission anchors.

### Reserve Invisible Cells Now

This is the recommended path.

It gives later interaction systems concrete anchors while preserving design freedom. The generator can prove overlap and route safety before visuals or gameplay depend on the placement.

### Implement Interactions Immediately

Deferred.

Search actions, turn ticks, loot resolution, alert changes, hacking, locked containers, and capsule behavior are the next gameplay slice. They should be built on top of a tested fixture plan instead of being mixed into placement.

## Acceptance Criteria For The Next Implementation Plan

The next implementation plan should target a small, testable slice:

1. Add fixture intent, hidden reward profile, visible archetype, placement, and plan contracts.
2. Generate a `MissionFixturePlan` for the Industrial Wreckage proof-of-concept profile.
3. Reserve fixture anchors and footprints without mutating the map.
4. Support both critical-path and optional-branch placements.
5. Validate soft-block bypass before accepting blocking footprints.
6. Expose fixture counts through a reportable API.
7. Add focused tests for plan generation, overlap safety, critical-path temptation, optional-branch placement, hidden reward visibility, and soft-block bypass.

## Open Questions

1. Should fixture density become part of `MissionScaleContract` immediately, or should the first implementation use a small dedicated fixture-budget helper and promote it after tuning?
2. Should `MissionFixturePlan` be serialized immediately, or can it remain a generated runtime report until real interactions consume it?
3. How many visible archetypes should be theme-specific versus shared across all mission profiles?
4. Should future search interactions resolve all loot at once, or support partial searches that consume multiple turn ticks?

## Recommended Next Step

After this design is accepted, write the implementation plan as a test-first slice. The implementation should stop at invisible fixture reservations and reports. The following slice should then build interactions: search turn ticks, hidden reward reveal, alert pressure, locked containers, hacking hooks, and capsule behavior.
