# Failstate 0 Mission Scale And Sector Planning

Date: 2026-05-02
Status: Draft design for implementation planning
Scope: Design only. No implementation changes in this document.

## Summary

Failstate 0 external missions should scale from the current proof-of-concept generator into larger sector-based extraction sites without replacing Shattered Pixel Dungeon's level generation pipeline too early.

The current route work proves that `ExternalMissionLevel` can use `MissionProfile`, `MissionRouteShape`, `MissionBuilderFactory`, Shattered `Builder` classes, and `MissionConnectivity` to generate connected maps. The next step is to define a scale and sector contract above that route layer so future systems have a stable map shape to attach to: lootable fixtures, objectives, swarms, capsules, locked branches, resource bias, and extraction pressure.

This design keeps the existing Shattered builder seam. It does not introduce a clean-room map generator.

## Problem

The route layer answers one question:

Can this mission profile generate a connected route from insertion to exfil?

The larger game needs more questions answered:

1. How large is this mission supposed to feel?
2. How many rooms, sectors, and optional branches should the generator target?
3. Which generated areas are critical path versus optional risk?
4. Where can objectives, capsules, loot clusters, hazards, and locked branches safely attach?
5. How do we prove a generated map is large enough, readable enough, and still connected?

Without this contract, every later system will be tempted to infer layout intent from raw room counts or cell dimensions. That would be brittle. A mission can have more rooms and still feel small, or have fewer rooms and still play long if the critical path winds, branches, and pressure pacing are right.

## Current State

Implemented route-generation branch:

- `MissionProfile` describes theme, route shape, reward bias, pressure model, enemy table, danger band, room counts, capsule chance, special find chance, locked branch weight, and fixture weights.
- `MissionRouteShape` maps to Shattered builders through `MissionBuilderFactory`.
- `ExternalMissionLevel` adapts `RegularLevel`, creates mission-specific entrance, standard, and exit rooms, paints with the existing painter pipeline, and retries failed generation up to a fixed attempt cap.
- `MissionConnectivity` performs a pure reachability pass on walkable cells.
- Current validation uses `exit()` as both objective and exfil, so it proves entrance-to-exit connectivity but not a real insertion-to-objective-to-exfil mission spine.
- Current route-shape tests prove each route shape can repeatedly generate a connected entrance and exit for small profiles.

Known bottlenecks:

- `MissionProfile.standardRooms` is capped at `3..20`.
- `MissionProfile.specialRooms` is capped at `0..8`.
- `ExternalMissionLevel.MAX_GENERATION_ATTEMPTS` is fixed at `100`.
- Builder success is stochastic; larger room counts can increase collision and retry failures.
- `GridBuilder` is promising for large facilities but rigid: fixed `ROOM_SIZE`, forced 1x/2x room sizing, and hardcoded sparse-grid indexing.
- Existing validation does not measure path length, optional branch depth, objective reachability, sector coverage, footprint, walkable-cell count, or generation time.

## Design Goals

1. Preserve the player's vision of one operation site made of sectors.
2. Preserve a guaranteed critical path without forcing every map to be a straight line.
3. Reuse Shattered `RegularLevel`, `Builder`, `Room`, and `Painter` systems wherever possible.
4. Let scale be a contract, not a loose room-count multiplier.
5. Tag generated areas with intent before loot, swarms, capsules, or objectives depend on them.
6. Keep first implementation small enough to test thoroughly.
7. Treat numeric scale bands as tuning targets until playtesting and generator metrics refine them.

## Non-Goals

This slice should not implement:

- Mission selector UI.
- Starfighter navigation UI.
- Station project gates.
- Salvage items or lootable world objects.
- Capsule banking.
- Alert or swarm runtime behavior.
- New sci-fi enemies.
- New room art, tiles, or visual assets.
- Full 2x or 4x production maps.
- Multiple stitched Shattered levels pretending to be one site.

Those systems should attach after the generator can describe and validate mission scale and sectors.

## Recommended Architecture

Add a planner layer above the existing route generator:

```text
MissionProfile
  -> MissionSize
  -> MissionScaleContract
  -> ExternalMissionLevel
  -> MissionBuilderFactory
  -> Shattered Builder
  -> Room graph and painted map
  -> MissionSectorPlan
  -> MissionLayoutReport
  -> Validation gates
```

`MissionSize` defines the intended scale budget.

`MissionScaleContract` translates that size into generation targets and validation thresholds.

`MissionSectorPlan` annotates generated rooms with sector roles after the builder succeeds.

`MissionLayoutReport` measures the generated result so tests can prove whether the map actually matches the contract.

## Mission Size

`MissionSize` should be an enum or immutable value object on `MissionProfile`.

Initial values:

| Size | Purpose | First-pass tuning target |
| --- | --- | --- |
| `POC` | Current proof-of-concept and early internal station clears | Current Shattered-floor feel |
| `STANDARD` | First external mission tier after Hangar unlock | Roughly 2x current floor footprint |
| `LARGE` | Later external sites with more branches and objective distance | Roughly 4x current floor footprint |
| `EXPEDITION` | Future stress tier or multi-objective long run | Future design, not first implementation |

These are tuning targets, not permanent design law. The implementation should measure final width, height, total cells, walkable cells, route distance, branch count, generation attempts, and generation time before any number becomes firm.

### Size Contract Fields

Each size should define:

- `minStandardRooms`
- `targetStandardRooms`
- `maxStandardRooms`
- `minSpecialRooms`
- `maxSpecialRooms`
- `minSectors`
- `targetSectors`
- `maxSectors`
- `minCriticalPathDistance`
- `targetCriticalPathDistance`
- `minOptionalBranches`
- `targetOptionalBranches`
- `maxGenerationAttempts`
- `minWalkableCells`
- `targetWalkableCells`
- `minFootprintCells`
- `targetFootprintCells`
- `supportedRouteShapes`

The first implementation may only enforce the fields that are measurable with the current map data. Fields that need richer room classification can be present but treated as report-only until reliable.

## Sector Model

A sector is not a separate floor. A sector is an annotated group of generated rooms inside one mission site.

Sectors should be derived from the room graph after generation succeeds. The generator should not need a new map renderer to understand sectors.

### Sector Roles

Initial sector roles:

| Role | Purpose |
| --- | --- |
| `INSERTION` | Player arrival, early safety, first tactical read |
| `APPROACH` | Main route from insertion toward the objective |
| `OBJECTIVE` | Primary mission destination or deepest required room group |
| `EXFIL` | Exit or return route anchor |
| `LOOT_BRANCH` | Optional reward branch off the critical path |
| `LOCKED_BRANCH` | Optional branch that wants keys, hacking, tools, or later mechanics |
| `HAZARD_BRANCH` | Optional branch gated by environmental or enemy pressure |
| `CAPSULE_OPPORTUNITY` | Off-path or risky location suitable for fixed capsule content |
| `SPECIAL_FIND` | Rare branch or room group suitable for blueprints, keystone clues, or named components |

Roles are intent tags. They do not spawn content by themselves in this slice.

### Sector Properties

Each sector should eventually expose:

- `id`
- `role`
- `rooms`
- `entryRooms`
- `exitRooms`
- `critical`
- `optional`
- `depthFromInsertion`
- `distanceFromCriticalPath`
- `routeShapeHint`
- `rewardBias`
- `pressureBias`
- `fixtureBudget`

The first implementation can keep this simpler:

- `role`
- `rooms`
- `critical`
- `optional`
- `depthFromInsertion`

## Critical Path

The hard invariant is:

Insertion reaches objective, and objective reaches exfil.

This must remain true for every route shape and every mission size.

The path does not have to be straight. Branching, loop, figure-eight, and grid/maze routes remain valid if the critical path is provable and optional branches can be distinguished from required progress.

The current route proof should evolve from:

```text
insertion -> exit
```

to:

```text
insertion -> objective -> exfil
```

For the first implementation, objective may be chosen as a generated room near the deepest reachable room from insertion, with exfil remaining the painted exit. Later, mission objectives can override this anchor.

## Layout Report

Every generated mission should be able to produce a `MissionLayoutReport`.

Report fields:

- `profileId`
- `missionSize`
- `routeShape`
- `generationAttempts`
- `width`
- `height`
- `totalCells`
- `walkableCells`
- `reachableCells`
- `roomCount`
- `standardRoomCount`
- `connectionRoomCount`
- `sectorCount`
- `criticalSectorCount`
- `optionalSectorCount`
- `criticalPathDistance`
- `insertionReachable`
- `objectiveReachable`
- `exfilReachable`
- `connectedComponentCount`

Useful later, but not required in the first code slice:

- `loopCount`
- `deadEndCount`
- `deadEndRatio`
- `branchDepths`
- `averageRoomArea`
- `largestRoomArea`
- `generationDurationMillis`
- `memoryFootprintEstimate`

This report should be testable without a running UI.

## Validation Gates

Generation should reject or fail tests when:

- Insertion, objective, or exfil are outside the map.
- Any required anchor is not walkable.
- Objective is not reachable from insertion.
- Exfil is not reachable from objective.
- The generated map has disconnected required sectors.
- A sector has no rooms.
- A required sector is not connected to the sector graph.
- A `POC` mission falls outside the first-pass size contract.

Report-only metrics for the first implementation:

- Exact 2x/4x scale compliance.
- Optional branch depth.
- Dead-end ratio.
- Loop count.
- Generation duration.
- Attempts-to-success distribution.

The first code slice should make these visible before it makes them strict.

## Route Shape Interaction

`MissionRouteShape` remains the topology hint.

`MissionSize` remains the scale budget.

`MissionSectorPlan` remains the intent annotation.

These concepts should not collapse into one enum. For example:

- A `STANDARD` mission can be `BRANCHING`.
- A `STANDARD` mission can be `LOOP`.
- A `LARGE` mission can be `GRID`.
- A `POC` mission can still use every route shape in route tests.

Builder-specific tuning should happen behind `MissionBuilderFactory` or a new factory parameter object, not inside content systems.

## Options Considered

### Option A: Room-Graph Sector Planning Over Existing Builders

Generate with the existing Shattered builders, then partition the resulting room graph into sectors.

Pros:

- Fastest path from current code.
- Preserves Shattered reuse.
- Keeps route-shape work valuable.
- Lets later systems attach to sector roles.
- Testable with current JVM test surface.

Cons:

- Sector shape is inferred after generation.
- Large maps may expose stochastic builder failure modes.
- Some size targets may require tuning builder parameters and room-count limits.

Recommendation: choose this now.

### Option B: Direct Footprint Validation Only

Keep the generator as-is and add width, height, walkable-cell, and path-distance validation.

Pros:

- Smaller implementation.
- Immediately measures whether maps are actually bigger.

Cons:

- Does not tell later systems where objectives, loot branches, capsules, or hazards belong.
- Easy to pass numeric size checks while still producing muddy gameplay layouts.
- Does not create the sector vocabulary the rest of Failstate 0 needs.

Recommendation: use footprint validation as part of Option A, not by itself.

### Option C: Stitch Multiple Generated Floors Into One Site

Generate several Shattered-like floors and present them as sectors of one site.

Pros:

- Could reach 2x/4x quickly in raw cell count.
- Reuses existing floor generation heavily.

Cons:

- Risks recreating the 25-floor descent feeling.
- Complicates extraction, capsules, swarms, and one-site fiction.
- Delays the sector contract behind transition plumbing.
- Harder to validate as one coherent operation.

Recommendation: defer until the room-graph sector contract proves insufficient.

## Implementation Shape

First implementation should add:

- `MissionSize`
- `MissionScaleContract`
- `MissionSectorRole`
- `MissionSector`
- `MissionSectorPlan`
- `MissionLayoutReport`
- A planner that derives sector roles from generated rooms.
- Expanded connectivity inspection for insertion, objective, and exfil.
- Tests for POC size, sector non-emptiness, sector contiguity, objective reachability, exfil reachability, and route-shape compatibility.

Existing files likely touched:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfile.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfiles.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivity.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- Existing mission tests under `core/src/test/java/...`

New files likely added:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSize.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionScaleContract.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorRole.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSector.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorPlan.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionLayoutReport.java`
- Focused tests for each new contract.

## First-Pass Tuning Targets

These numbers are placeholders for tests and measurement, not final gameplay balance.

| Size | Rooms | Sectors | Footprint | Enforcement |
| --- | --- | --- | --- | --- |
| `POC` | Similar to current generated route tests | 3 to 5 | Shattered-like | Strict once tests pass |
| `STANDARD` | More than `POC` | 5 to 7 | Roughly 2x target | Report-only at first |
| `LARGE` | More than `STANDARD` | 7 to 10 | Roughly 4x target | Report-only at first |
| `EXPEDITION` | Future | Future | Future | Not implemented |

The implementation should prioritize measurable reports over premature final values.

## Acceptance Criteria

The design is ready for implementation when:

1. `MissionProfile` can identify a mission size.
2. The current Industrial Wreckage profile defaults to `POC`.
3. Generated external missions can produce a layout report.
4. Generated external missions can produce a sector plan.
5. A test proves insertion, objective, and exfil connectivity.
6. A test proves each sector has at least one room.
7. A test proves required sectors are connected.
8. Route-shape tests still pass for current POC generation.
9. No mission selector, loot, swarm, capsule, or station UI behavior is added.

## Open Questions

These can remain open until implementation or playtesting:

1. Which exact numeric thresholds define `STANDARD` and `LARGE` after generation metrics are available?
2. Should `EXPEDITION` mean one very large room graph, staged sector loading, or a future multi-map operation wrapper?
3. Should objective selection prefer graph depth, physical distance, or a weighted blend?
4. Should exfil always be the painted exit, or can later mission profiles use alternate exfil anchors?

## Next Step

Write an implementation plan for the first code slice:

1. Add pure data contracts and tests.
2. Add layout reporting.
3. Expand connectivity to insertion-objective-exfil.
4. Add sector planning from the generated room graph.
5. Wire the planner into `ExternalMissionLevel`.
6. Keep larger size tiers report-only until metrics prove the generator can support them.
