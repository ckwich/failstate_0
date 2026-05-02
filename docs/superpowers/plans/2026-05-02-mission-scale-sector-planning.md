# Mission Scale And Sector Planning Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first mission-size, layout-reporting, and sector-planning contracts for Failstate 0 external missions, while preserving the current Shattered `RegularLevel`/`Builder` generation seam and avoiding mission UI, loot, swarm, capsule, station, or art work in this slice.
**Architecture:** Keep `MissionProfile` as the data entry point, add `MissionSize` and `MissionScaleContract` as scale metadata, expand `MissionConnectivity` into a measurable insertion/objective/exfil gate, derive `MissionSectorPlan` from the generated Shattered room graph, and expose `MissionLayoutReport` from `ExternalMissionLevel` after successful generation.
**Tech Stack:** Java 11, Gradle Java modules, existing Shattered Pixel Dungeon `RegularLevel`, `Builder`, `Room`, `Painter`, `LevelTransition`, `BArray`, `Bundle`, and JUnit 4 tests.

---

## Steelman

The design target is not "fit Failstate 0 into the old dungeon descent." The design target is one operation site with readable sectors, a clear critical path, optional branches, looting affordances, extraction pressure, and future scale bands. This slice should change the code toward that target while still reusing the Shattered systems that already work.

The current code has the right first seam:

- `MissionProfile` describes an external mission.
- `MissionBuilderFactory` maps route shape to existing Shattered builders.
- `ExternalMissionLevel` adapts `RegularLevel`.
- `MissionConnectivity` proves a painted map has a walkable route.

The current code does not yet describe mission scale, identify a real objective anchor, annotate rooms as sectors, or report whether a generated layout actually matches the design. Those contracts must exist before lootable fixtures, locked branches, capsules, alert/swarm pressure, resource farming, or starfighter mission selection attach to maps.

The implementation should make the smallest production-worthy move:

- Add scale and sector vocabulary as real Java contracts.
- Keep larger scale bands visible but report-only until metrics exist.
- Make `POC` the strict first playable proof.
- Validate insertion -> objective -> exfil, not just insertion -> exit.
- Do not add player-facing systems yet.

## Binding Inputs

Approved design document:

- `docs/superpowers/specs/2026-05-02-mission-scale-sector-planning-design.md`

Engram codebase mapping:

- `read_codebase_mapping_config` confirms the repo has a mapping config.
- `preview_codebase_mapping` for `world_mobs_levels` confirms the mapped Shattered seams include `Level`, `RegularLevel`, `Builder`, `RegularBuilder`, `LevelTransition`, `Room`, `StandardRoom`, `ConnectionRoom`, traps, and mob systems.
- The mapping config predates the new `missions` package, so live source inspection is authoritative for current mission files.

Current branch/worktree:

- Branch: `codex/external-mission-generation`
- Planning worktree: `C:\Users\colek\.config\superpowers\worktrees\Failstate_0\codex-external-mission-generation`

## Current File Structure Map

Existing mission files:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfile.java`
  - Immutable profile data.
  - Currently has no mission size.
  - `standardRooms` is capped at `3..20`.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfiles.java`
  - Defines `industrialWreckageFreighterSpine()`.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionRouteShape.java`
  - Route topology hint: linear, branching, loop, figure-eight, grid.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactory.java`
  - Converts route shape into Shattered builder choice.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivity.java`
  - Pure cell BFS.
  - Currently reports objective/exfil reachability from insertion only.
  - Does not report distances or objective-to-exfil reachability.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
  - Builds profile-driven generated missions.
  - Uses `RegularLevel` machinery.
  - Validates the route by passing `exit()` as both objective and exfil.
  - Resets `generationAttempts` after success and does not expose a layout report.

Existing tests:

- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfileTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactoryTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivityTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionRouteShapeTest.java`

Likely Shattered reuse seams:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/RegularLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/builders/*.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/rooms/Room.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/rooms/standard/StandardRoom.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/rooms/connection/ConnectionRoom.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/features/LevelTransition.java`

## Subagent Execution Shape

Use `superpowers:subagent-driven-development` for implementation. Dispatch one implementer task at a time, then run spec-review and code-quality-review before marking that task done. Do not dispatch multiple implementers into overlapping source files.

Recommended ownership:

- Worker A: scale contracts and `MissionProfile` updates.
- Worker B: `MissionConnectivity` expansion.
- Worker C: sector contracts and sector plan tests.
- Controller or senior worker: `ExternalMissionLevel` integration, because it touches generation state, retries, save/restore concerns, and route validation.

Workers are not alone in the codebase. Each worker must preserve existing edits, avoid reverting unrelated changes, and keep their write set to the task they own.

## Task 0: Baseline And Guardrails

- [ ] Confirm the branch and worktree before code changes:

```powershell
git status --short --branch
```

Expected output includes:

```text
## codex/external-mission-generation
```

- [ ] Run the current focused mission tests before changes:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfileTest --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivityTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionRouteShapeTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] If the baseline fails, stop and follow AGENTS.md debugging discipline:
  - Lock the symptom.
  - Inspect live runtime state.
  - Prove the failing gate.
  - Change exactly one thing.
  - Re-verify.

## Task 1: Add Mission Scale Contracts

Write set:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSize.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionScaleContract.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionScaleContractTest.java`

- [ ] Create `MissionSize.java` with the project license header and exact values:

```java
public enum MissionSize {
    POC,
    STANDARD,
    LARGE,
    EXPEDITION
}
```

- [ ] Create `MissionScaleContract.java` as an immutable final class with these fields:

```java
private final MissionSize size;
private final int minStandardRooms;
private final int targetStandardRooms;
private final int maxStandardRooms;
private final int minSpecialRooms;
private final int maxSpecialRooms;
private final int minSectors;
private final int targetSectors;
private final int maxSectors;
private final int minCriticalPathDistance;
private final int targetCriticalPathDistance;
private final int minOptionalBranches;
private final int targetOptionalBranches;
private final int maxGenerationAttempts;
private final int minWalkableCells;
private final int targetWalkableCells;
private final int minFootprintCells;
private final int targetFootprintCells;
private final EnumSet<MissionRouteShape> supportedRouteShapes;
```

- [ ] Add `public static final int MAX_SUPPORTED_STANDARD_ROOMS` so `MissionProfile` can stop hardcoding the old `20` ceiling once mission size is wired in. This should reflect the largest non-expedition target this slice wants to represent, not only what current POC generation uses.

- [ ] Add a static factory:

```java
public static MissionScaleContract forSize(MissionSize size)
```

- [ ] Use placeholder scale bands that preserve `POC` as strict and make larger sizes visible for future tuning:

```text
POC:        standard rooms 3/6/20, sectors 3/4/5, attempts 100, route shapes all
STANDARD:  standard rooms 10/16/32, sectors 5/6/8, attempts 200, route shapes all
LARGE:     standard rooms 20/32/56, sectors 7/9/12, attempts 300, route shapes branching/loop/figure-eight/grid
EXPEDITION: report-only future tier, standard rooms 32/48/72, sectors 10/14/18, attempts 400, route shapes loop/figure-eight/grid
```

Use walkable-cell and footprint targets as placeholders. Suggested first values:

```text
POC:        minWalkable 100, targetWalkable 250, minFootprint 400, targetFootprint 900
STANDARD:  minWalkable 250, targetWalkable 600, minFootprint 900, targetFootprint 1800
LARGE:     minWalkable 600, targetWalkable 1200, minFootprint 1800, targetFootprint 3600
EXPEDITION: minWalkable 1000, targetWalkable 2000, minFootprint 3000, targetFootprint 6000
```

These are measurement targets, not final balance.

- [ ] Validate constructor ranges:
  - `min <= target <= max` for room and sector fields.
  - non-negative report thresholds.
  - `maxGenerationAttempts > 0`.
  - `supportedRouteShapes` not null and not empty.

- [ ] Return a defensive copy from `supportedRouteShapes()`:

```java
public EnumSet<MissionRouteShape> supportedRouteShapes() {
    return EnumSet.copyOf(supportedRouteShapes);
}
```

- [ ] Add tests:
  - `forSizeRejectsNull`.
  - `pocContractKeepsCurrentRoomTarget`.
  - `largerContractsExposeHigherTargetsThanPoc`.
  - `supportedRouteShapesReturnsDefensiveCopy`.
  - `allMissionSizesHaveContracts`.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionScaleContractTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

## Task 2: Wire Mission Size Into MissionProfile

Write set:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfile.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfiles.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfileTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactoryTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionRouteShapeTest.java`

- [ ] Add `missionSize` to `MissionProfile`:

```java
private final MissionSize missionSize;
```

- [ ] Add the constructor parameter immediately after `routeShape`:

```java
MissionRouteShape routeShape,
MissionSize missionSize,
MissionRewardBias primaryRewardBias,
```

- [ ] Validate it with:

```java
this.missionSize = Objects.requireNonNull(missionSize, "missionSize");
```

- [ ] Add a getter:

```java
public MissionSize missionSize() {
    return missionSize;
}
```

- [ ] Replace the `standardRooms` validation ceiling with the scale contract ceiling:

```java
this.standardRooms = requireRange(
        standardRooms,
        3,
        MissionScaleContract.MAX_SUPPORTED_STANDARD_ROOMS,
        "standardRooms");
```

This does not require generating large maps in this slice. It only prevents the profile contract from preserving the old Shattered floor cap as design law.

- [ ] Update `MissionProfiles.industrialWreckageFreighterSpine()` to pass `MissionSize.POC`.

- [ ] Update every test constructor call found by:

```powershell
rg "new MissionProfile|MissionProfile\\(" core/src/main/java core/src/test/java
```

- [ ] Add tests:
  - Industrial Wreckage profile defaults to `MissionSize.POC`.
  - Null `missionSize` is rejected.
  - Larger room counts up to `MissionScaleContract.MAX_SUPPORTED_STANDARD_ROOMS` are accepted by data contracts.
  - Room count above `MAX_SUPPORTED_STANDARD_ROOMS` is rejected.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfileTest --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionBuilderFactoryTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionRouteShapeTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

## Task 3: Expand MissionConnectivity Into A Full Route Gate

Write set:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivity.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivityTest.java`

- [ ] Replace the one-pass reachability result with two BFS passes:
  - BFS from insertion.
  - BFS from objective.

- [ ] Keep the public method signature:

```java
public static Result inspect(boolean[] walkable, int width, int insertion, int objective, int exfil)
```

- [ ] Add distance support. Unreachable distance must be `Integer.MAX_VALUE`.

Suggested internal helper:

```java
private static BfsResult bfs(boolean[] walkable, int width, int start) {
    int[] distances = new int[walkable.length];
    Arrays.fill(distances, Integer.MAX_VALUE);
    ...
}
```

- [ ] Expand `Result` fields:

```java
public final boolean valid;
public final boolean objectiveReachable;
public final boolean exfilReachable;
public final boolean exfilReachableFromObjective;
public final int reachableCells;
public final int insertionToObjectiveDistance;
public final int insertionToExfilDistance;
public final int objectiveToExfilDistance;
```

- [ ] Define `valid` as:

```java
objectiveReachable && exfilReachable && exfilReachableFromObjective
```

- [ ] Preserve existing validation errors for null maps, invalid width, non-divisible width, and out-of-range anchors.

- [ ] Add tests:
  - Fully walkable `3x3` map from `0 -> 4 -> 8` reports distances `2`, `4`, and `2`.
  - Blocked map reports unreachable objective and `Integer.MAX_VALUE` distances.
  - Map where insertion reaches exfil but objective cannot reach exfil is invalid.
  - Blocked insertion still reports zero reachable cells.
  - Diagonal-only contact still does not connect.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivityTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

## Task 4: Add Sector Contracts And Room-Graph Planning

Write set:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorRole.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSector.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorPlan.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorPlanTest.java`

- [ ] Create `MissionSectorRole.java` with exact values:

```java
public enum MissionSectorRole {
    INSERTION,
    APPROACH,
    OBJECTIVE,
    EXFIL,
    LOOT_BRANCH,
    LOCKED_BRANCH,
    HAZARD_BRANCH,
    CAPSULE_OPPORTUNITY,
    SPECIAL_FIND
}
```

- [ ] Create immutable `MissionSector` with:

```java
private final MissionSectorRole role;
private final List<Room> rooms;
private final boolean critical;
private final boolean optional;
private final int depthFromInsertion;
```

- [ ] Validate that every sector has:
  - non-null role.
  - non-null, non-empty rooms list.
  - no null rooms.
  - non-negative `depthFromInsertion`.

- [ ] Return an unmodifiable defensive copy from `rooms()`.

- [ ] Create immutable `MissionSectorPlan` with:

```java
private final List<MissionSector> sectors;
private final Room insertionRoom;
private final Room objectiveRoom;
private final Room exfilRoom;
private final List<Room> criticalPathRooms;
```

- [ ] Add static factory:

```java
public static MissionSectorPlan fromRooms(List<Room> rooms)
```

- [ ] Implement the first room-graph planner:
  - Find `insertionRoom` by `room.isEntrance()`.
  - Find `exfilRoom` by `room.isExit()`.
  - Build graph edges from `room.connected.keySet()`.
  - BFS from insertion.
  - Choose `objectiveRoom` as the farthest reachable non-insertion, non-exfil room.
  - If no middle room exists, use exfil as the objective fallback for tiny maps.
  - Reconstruct insertion -> objective path.
  - Reconstruct objective -> exfil path.
  - Critical rooms are the union of both paths in route order.
  - Non-critical reachable rooms become optional branch candidates.

- [ ] Emit sectors with these rules:
  - Always emit `INSERTION`, `OBJECTIVE`, and `EXFIL`.
  - Emit `APPROACH` only when there are critical middle rooms besides anchors.
  - Emit one `LOOT_BRANCH` when non-critical rooms exist.
  - Do not emit empty sectors.
  - Mark insertion, approach, objective, and exfil sectors as critical.
  - Mark loot branch as optional.

- [ ] Add query helpers:

```java
public List<MissionSector> sectors()
public MissionSector requiredSector(MissionSectorRole role)
public boolean hasSector(MissionSectorRole role)
public int sectorCount()
public int criticalSectorCount()
public int optionalSectorCount()
public Room insertionRoom()
public Room objectiveRoom()
public Room exfilRoom()
public List<Room> criticalPathRooms()
```

- [ ] Add tests with a lightweight `TestRoom extends Room` helper:
  - Room graph `entrance -> approach -> objective -> exit` emits required sectors and non-empty rooms.
  - Branch room off approach becomes a `LOOT_BRANCH`.
  - Required sectors are connected through critical path rooms.
  - Missing entrance is rejected.
  - Missing exit is rejected.
  - Disconnected exit is rejected.
  - Returned sector/room lists are immutable.

Use direct `connected` map setup in tests:

```java
private static void connect(Room a, Room b) {
    a.connected.put(b, null);
    b.connected.put(a, null);
}
```

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionSectorPlanTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

## Task 5: Add MissionLayoutReport

Write set:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionLayoutReport.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionLayoutReportTest.java`

- [ ] Create immutable `MissionLayoutReport` with these fields:

```java
private final String profileId;
private final MissionSize missionSize;
private final MissionRouteShape routeShape;
private final int generationAttempts;
private final int width;
private final int height;
private final int totalCells;
private final int walkableCells;
private final int reachableCells;
private final int roomCount;
private final int standardRoomCount;
private final int connectionRoomCount;
private final int sectorCount;
private final int criticalSectorCount;
private final int optionalSectorCount;
private final int criticalPathDistance;
private final boolean insertionReachable;
private final boolean objectiveReachable;
private final boolean exfilReachable;
private final boolean exfilReachableFromObjective;
private final int connectedComponentCount;
```

- [ ] Add a static factory that can be called from a generated level:

```java
public static MissionLayoutReport from(
        MissionProfile profile,
        Level level,
        List<Room> rooms,
        MissionSectorPlan sectorPlan,
        MissionConnectivity.Result connectivity,
        int generationAttempts)
```

- [ ] Count room types using existing Shattered classes:
  - `StandardRoom` for standard room count.
  - `ConnectionRoom` for connection room count.

- [ ] Count walkable cells from:

```java
BArray.or(level.passable, level.avoid, null)
```

- [ ] Calculate:
  - `height` as `level.length() / level.width()`.
  - `totalCells` as `level.length()`.
  - `criticalPathDistance` as `connectivity.insertionToObjectiveDistance + connectivity.objectiveToExfilDistance`, unless either component is `Integer.MAX_VALUE`; in that case report `Integer.MAX_VALUE`.
  - `connectedComponentCount` with a local flood-fill over walkable cells.

- [ ] Validate inputs are non-null, generation attempts are positive for newly generated reports, and dimensions are sane.

- [ ] Add tests:
  - A hand-built boolean map and simple room list produce expected counts.
  - Unreachable critical path reports `Integer.MAX_VALUE`.
  - Null profile, level, rooms, sector plan, or connectivity is rejected.

If constructing a real `Level` in this pure test is awkward, keep a narrow package-private constructor for tests and cover the `from(...)` factory through `ExternalMissionLevelTest` in Task 6.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionLayoutReportTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

## Task 6: Wire Sector Planning And Layout Reports Into ExternalMissionLevel

Write set:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionRouteShapeTest.java`

- [ ] Add state fields:

```java
private MissionSectorPlan sectorPlan;
private MissionLayoutReport layoutReport;
private int objectiveCell = -1;
private int successfulGenerationAttempts;
```

- [ ] Add getters:

```java
public MissionSectorPlan missionSectorPlan()
public MissionLayoutReport missionLayoutReport()
public int objectiveCell()
```

- [ ] Ensure getters either return generated state or lazily reconstruct from restored room/map state where possible. Do not serialize sector plan or layout report in this slice unless restore tests prove it is necessary.

- [ ] In each generation attempt, clear stale planning state before rebuilding:

```java
sectorPlan = null;
layoutReport = null;
objectiveCell = -1;
```

- [ ] After `painter().paint(this, rooms)` and `buildFlagMaps()`, derive the sector plan before route validation:

```java
sectorPlan = MissionSectorPlan.fromRooms(rooms);
objectiveCell = roomCenterCell(sectorPlan.objectiveRoom());
```

- [ ] Add deterministic room center helper:

```java
private int roomCenterCell(Room room) {
    int x = (room.left + room.right) / 2;
    int y = (room.top + room.bottom) / 2;
    return x + y * width();
}
```

If the center cell is not walkable in practice, prove that with a failing test before changing the objective selection.

- [ ] Update `hasValidMissionRoute()` to use `objectiveCell`:

```java
MissionConnectivity.Result result = MissionConnectivity.inspect(
        walkable,
        width(),
        entrance(),
        objectiveCell,
        exit());
return result.valid;
```

- [ ] Preserve the retry contract:
  - Failed generation attempts should retry until `MAX_GENERATION_ATTEMPTS`.
  - Exhaustion should still throw the clear external mission generation exception.
  - `Random.popGenerator()` cleanup behavior should remain covered by tests.

- [ ] On successful route validation:
  - Set `successfulGenerationAttempts = generationAttempts`.
  - Build `layoutReport` using the current `MissionConnectivity.Result`.
  - Reset active retry `generationAttempts` to `0`.

- [ ] Do not spawn mobs or items here.

- [ ] Add tests:
  - Created Industrial Wreckage mission has a non-null sector plan.
  - Sector plan has `INSERTION`, `OBJECTIVE`, and `EXFIL`.
  - Every sector has at least one room.
  - Layout report is non-null.
  - Layout report profile id matches `industrial_wreckage.freighter_spine`.
  - Layout report mission size is `POC`.
  - Layout report route shape is `BRANCHING`.
  - Layout report reports objective and exfil reachable.
  - Layout report reports exfil reachable from objective.
  - `objectiveCell()` is inside the map and walkable.
  - Route-shape tests still pass for every current shape.

- [ ] Update tests that currently pass `exit()` as objective. They should use `level.objectiveCell()` where the external mission level now exposes it.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionRouteShapeTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

## Task 7: Full Mission Test Pass And Integration Review

- [ ] Run all mission and external mission tests:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.* --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionRouteShapeTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Run the full core test task:

```powershell
.\gradlew.bat core:test --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Run whitespace/diff hygiene:

```powershell
git diff --check
```

Expected result: no output.

- [ ] Inspect changed files:

```powershell
git status --short
git diff --stat
```

- [ ] Self-review against non-goals:
  - No mission selector UI.
  - No starfighter navigation UI.
  - No station project gates.
  - No salvage items or lootable world objects.
  - No capsule banking.
  - No alert or swarm runtime behavior.
  - No enemies, art, tiles, or assets.
  - No attempt to fake large missions with multiple floors.

- [ ] Dispatch final code-review subagent for the whole implementation after all task reviews pass.

## Expected Final Code Shape

New production files:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSize.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionScaleContract.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorRole.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSector.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorPlan.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionLayoutReport.java`

Updated production files:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfile.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfiles.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivity.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`

New or updated tests:

- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionScaleContractTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfileTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivityTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSectorPlanTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionLayoutReportTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionRouteShapeTest.java`

## Commit Boundary

This implementation should be one logical commit if all tasks complete cleanly:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionRouteShapeTest.java
git commit -m "Add mission scale and sector planning"
```

If a worker leaves unrelated changes or the worktree contains user changes, stop and call it out instead of forcing a mixed commit.

## Engram Closeout

After the implementation commit, write a concise Engram memory with:

- Repo/worktree path.
- Branch.
- Commit SHA.
- Files changed.
- Mission scale/sector decisions.
- Validation commands and results.
- Next recommended step.

Suggested memory title:

```text
Failstate 0 mission scale and sector planning implementation
```

Suggested key:

```text
failstate0_mission_scale_sector_planning_implementation
```

## Handoff If Interrupted

If interrupted mid-plan, leave the worktree clean or clearly report dirty files, the last completed checkbox, the failing command if any, and the next exact command to run.

Do not continue from speculation after a failed gate. Re-lock the symptom and prove the failing gate before changing more code.
