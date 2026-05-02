# External Mission Generation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the first external mission-generation seam for Failstate 0 by adapting Shattered Pixel Dungeon's `RegularLevel` pipeline into profile-driven extraction missions with insertion, objective, exfil, route shape, site theme, reward bias, and pressure metadata.
**Architecture:** Keep Shattered's room/build/paint/save machinery in place. Add a narrow mission domain package that selects a route builder and validates connectivity before any station UI or loot economy depends on generated missions.
**Tech Stack:** Java 11, Gradle Java modules, libGDX-adjacent core code, JUnit 4 for focused JVM tests, existing Shattered `RegularLevel`, `Builder`, `Room`, `Painter`, `LevelTransition`, and `Bundle` APIs.

---

## Steelman

The approved design says external runs begin after Hangar / Starfighter Nav, and they are generated destination leads rather than numbered bespoke story missions. The implementation must prove a clear generated route from insertion to objective/exfil without replacing the whole dungeon generator. Maze-like layouts are valid only when connectivity is proven and optional branches remain distinguishable from required progress.

The smallest correct slice is not the navigation UI. It is the generation contract underneath it:

- A `MissionProfile` describes the generated run.
- A `MissionRouteShape` maps directly to an existing Shattered builder.
- A first `ExternalMissionLevel` adapts `RegularLevel`.
- A connectivity validator rejects generated maps where insertion, objective, or exfil are unreachable.
- Industrial Wreckage exists as data first, biased toward a branching broken freighter-spine profile.

Normal play should not route to external missions until this generation seam has automated proof. Use tests and direct level construction first; wire player-facing station navigation after the generator passes repeatable validation.

## Existing File Structure Map

Current generation seams:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/RegularLevel.java`
  - `build()` chooses `builder()`, gets `initRooms()`, retries `builder.build(...)`, and paints rooms.
  - `initRooms()` creates entrance, exit, standard, special, and secret rooms.
  - `builder()` currently picks `LoopBuilder` or `FigureEightBuilder`.
  - `createMobs()` and `createItems()` depend on `roomEntrance`, `roomExit`, `Dungeon.depth`, and normal Shattered loot/mob systems.
  - `storeInBundle()` and `restoreFromBundle()` persist rooms and recover entrance/exit rooms.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/builders/RegularBuilder.java`
  - Separates main path rooms, branch rooms, path tunnel chances, branch tunnel chances, and extra adjacency connections.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/builders/LineBuilder.java`
  - Best match for short linear extraction routes.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/builders/BranchesBuilder.java`
  - Best first-slice default: entrance-rooted main route with branches.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/builders/LoopBuilder.java`
  - Best match for deep objective plus safer return loop.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/builders/FigureEightBuilder.java`
  - Best match for two competing wings around a central decision point.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/builders/GridBuilder.java`
  - Best match for maze-like facilities after validation is in place.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/features/LevelTransition.java`
  - Existing entrance/exit storage remains the internal representation for insertion/exfil.
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Dungeon.java`
  - `newLevel()` is the eventual runtime hook. Keep that hook gated until generation tests exist.

New file structure for this plan:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfile.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfiles.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionRouteShape.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSiteTheme.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionRewardBias.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionPressureModel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureTag.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionEnemyTable.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactory.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivity.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionProfileTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactoryTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivityTest.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java`

## Phase 1: Add Focused JVM Test Support

- [ ] Edit `core/build.gradle` and add JUnit 4 test support:

```gradle
dependencies {
    api project(':SPD-classes')
    implementation project(':services')
    testImplementation 'junit:junit:4.13.2'
}
```

- [ ] Run the empty test task to prove Gradle can execute the core JVM test surface:

```powershell
.\gradlew.bat core:test --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/build.gradle
git commit -m "Add core JVM test support"
```

## Phase 2: Add Mission Profile Data Contracts

- [ ] Create the mission enum files with the existing Java source license header and these exact enum values:

```java
public enum MissionRouteShape {
    LINEAR,
    BRANCHING,
    LOOP,
    FIGURE_EIGHT,
    GRID
}

public enum MissionSiteTheme {
    INDUSTRIAL_WRECKAGE,
    EMERGENCY_POWER_RELAY,
    QUARANTINE_MED_BAY_FRAGMENT
}

public enum MissionRewardBias {
    SCRAP_ALLOY,
    CIRCUITRY,
    POWER_CELLS,
    BIOMED_SUPPLIES,
    DATA_CORES,
    RARE_COMPONENTS
}

public enum MissionPressureModel {
    ALERT_SWARM,
    SECURITY_LOCKDOWN,
    ENVIRONMENTAL_FAILURE,
    INFESTATION_BLOOM
}

public enum MissionFixtureTag {
    LIGHT_SALVAGE,
    HEAVY_SALVAGE,
    LOCKED_CONTAINER,
    FIXED_CAPSULE,
    NOISE_SOURCE,
    OPTIONAL_OBJECTIVE,
    SPECIAL_FIND
}

public enum MissionEnemyTable {
    INFESTED_LIGHT,
    SECURITY_DRONES,
    BIOHAZARD_LIGHT,
    MIXED_DERELICT
}
```

- [ ] Create `MissionProfile.java` as an immutable Java 11 class. Required fields:
  - `id`
  - `siteTheme`
  - `routeShape`
  - `primaryRewardBias`
  - `secondaryRewardBias`
  - `pressureModel`
  - `enemyTable`
  - `dangerBand`
  - `standardRooms`
  - `specialRooms`
  - `fixedCapsuleChance`
  - `specialFindChance`
  - `lockedBranchWeight`
  - `fixtureWeights`

- [ ] Use this constructor contract:

```java
public MissionProfile(
        String id,
        MissionSiteTheme siteTheme,
        MissionRouteShape routeShape,
        MissionRewardBias primaryRewardBias,
        MissionRewardBias secondaryRewardBias,
        MissionPressureModel pressureModel,
        MissionEnemyTable enemyTable,
        int dangerBand,
        int standardRooms,
        int specialRooms,
        float fixedCapsuleChance,
        float specialFindChance,
        int lockedBranchWeight,
        EnumMap<MissionFixtureTag, Integer> fixtureWeights) {
    this.id = requireText(id, "id");
    this.siteTheme = Objects.requireNonNull(siteTheme, "siteTheme");
    this.routeShape = Objects.requireNonNull(routeShape, "routeShape");
    this.primaryRewardBias = Objects.requireNonNull(primaryRewardBias, "primaryRewardBias");
    this.secondaryRewardBias = Objects.requireNonNull(secondaryRewardBias, "secondaryRewardBias");
    this.pressureModel = Objects.requireNonNull(pressureModel, "pressureModel");
    this.enemyTable = Objects.requireNonNull(enemyTable, "enemyTable");
    this.dangerBand = requireRange(dangerBand, 1, 5, "dangerBand");
    this.standardRooms = requireRange(standardRooms, 3, 20, "standardRooms");
    this.specialRooms = requireRange(specialRooms, 0, 8, "specialRooms");
    this.fixedCapsuleChance = requireChance(fixedCapsuleChance, "fixedCapsuleChance");
    this.specialFindChance = requireChance(specialFindChance, "specialFindChance");
    this.lockedBranchWeight = requireRange(lockedBranchWeight, 0, 10, "lockedBranchWeight");
    this.fixtureWeights = new EnumMap<>(MissionFixtureTag.class);
    this.fixtureWeights.putAll(Objects.requireNonNull(fixtureWeights, "fixtureWeights"));
}
```

- [ ] Add getters for every field. Return `Collections.unmodifiableMap(fixtureWeights)` from `fixtureWeights()`.

- [ ] Create `MissionProfiles.java` with:
  - `industrialWreckageFreighterSpine()`
  - `all()`
  - `byId(String id)`

- [ ] Define the first Industrial Wreckage profile with these exact values:
  - `id`: `industrial_wreckage.freighter_spine`
  - `siteTheme`: `INDUSTRIAL_WRECKAGE`
  - `routeShape`: `BRANCHING`
  - `primaryRewardBias`: `SCRAP_ALLOY`
  - `secondaryRewardBias`: `CIRCUITRY`
  - `pressureModel`: `ALERT_SWARM`
  - `enemyTable`: `INFESTED_LIGHT`
  - `dangerBand`: `1`
  - `standardRooms`: `6`
  - `specialRooms`: `0`
  - `fixedCapsuleChance`: `0.20f`
  - `specialFindChance`: `0.08f`
  - `lockedBranchWeight`: `2`
  - Fixture weights: light salvage `6`, heavy salvage `3`, locked container `2`, fixed capsule `1`, noise source `3`, optional objective `1`, special find `1`.

- [ ] Add `MissionProfileTest` with assertions that the profile values match the design and that `fixtureWeights()` cannot be mutated.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfileTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions
git commit -m "Add mission profile contracts"
```

## Phase 3: Map Mission Route Shapes To Existing Builders

- [ ] Create `MissionBuilderFactory.java`.

- [ ] Implement `create(MissionProfile profile)` with this route mapping:
  - `LINEAR` -> `LineBuilder`
  - `BRANCHING` -> `BranchesBuilder`
  - `LOOP` -> `LoopBuilder`
  - `FIGURE_EIGHT` -> `FigureEightBuilder`
  - `GRID` -> `GridBuilder`

- [ ] Use these builder parameters:

```java
switch (profile.routeShape()) {
    case LINEAR:
        return new LineBuilder()
                .setPathLength(0.55f, new float[]{0, 1, 2, 1})
                .setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1})
                .setExtraConnectionChance(0.10f);
    case BRANCHING:
        return new BranchesBuilder()
                .setPathLength(0.40f, new float[]{0, 1, 2, 1})
                .setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1})
                .setExtraConnectionChance(0.15f);
    case LOOP:
        return new LoopBuilder()
                .setLoopShape(2, 0.55f, 0.20f)
                .setPathLength(0.45f, new float[]{0, 1, 2, 1})
                .setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1})
                .setExtraConnectionChance(0.20f);
    case FIGURE_EIGHT:
        return new FigureEightBuilder()
                .setLoopShape(2, 0.55f, 0.25f)
                .setPathLength(0.45f, new float[]{0, 1, 2, 1})
                .setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1})
                .setExtraConnectionChance(0.20f);
    case GRID:
        return new GridBuilder();
    default:
        throw new IllegalArgumentException("Unsupported mission route shape: " + profile.routeShape());
}
```

- [ ] If Java reports the chained return type from `setLoopShape(...)` as `RegularBuilder`, split that branch into local variables:

```java
LoopBuilder builder = new LoopBuilder().setLoopShape(2, 0.55f, 0.20f);
builder.setPathLength(0.45f, new float[]{0, 1, 2, 1});
builder.setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1});
builder.setExtraConnectionChance(0.20f);
return builder;
```

- [ ] Add `MissionBuilderFactoryTest` that checks each route shape returns the expected builder class and that Industrial Wreckage defaults to `BranchesBuilder`.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionBuilderFactoryTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactory.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactoryTest.java
git commit -m "Map mission route shapes to Shattered builders"
```

## Phase 4: Add Connectivity Validation Before Runtime Integration

- [ ] Create `MissionConnectivity.java` as a pure utility with no `Dungeon` dependency.

- [ ] Add a nested immutable `Result` with:
  - `boolean valid`
  - `boolean objectiveReachable`
  - `boolean exfilReachable`
  - `int reachableCells`

- [ ] Implement:

```java
public static Result inspect(boolean[] walkable, int width, int insertion, int objective, int exfil)
```

Rules:

- Reject null `walkable`.
- Reject `width <= 0`.
- Reject arrays whose length is not divisible by `width`.
- Reject insertion, objective, or exfil cells outside the array.
- Treat a cell as traversable only when `walkable[cell]` is true.
- Traverse with four-direction movement.
- `valid` is true only when objective and exfil are reachable from insertion.

- [ ] Add `MissionConnectivityTest` with:
  - A fully walkable 3x3 map where objective and exfil are reachable.
  - A blocked 3x3 map where objective is unreachable.
  - An out-of-range exfil input that throws `IllegalArgumentException`.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivityTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivity.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionConnectivityTest.java
git commit -m "Add mission connectivity validation"
```

## Phase 5: Add ExternalMissionLevel As The RegularLevel Adapter

- [ ] Create `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`.

- [ ] Use these implementation choices for the first adapter:
  - Default constructor uses `MissionProfiles.industrialWreckageFreighterSpine()`.
  - Secondary constructor accepts `MissionProfile`.
  - `builder()` delegates to `MissionBuilderFactory.create(profile)`.
  - `standardRooms(boolean forceMax)` returns `profile.standardRooms()`.
  - `specialRooms(boolean forceMax)` returns `profile.specialRooms()`.
  - `painter()` uses `PrisonPainter` with no water or grass and existing alarm/shock/summon trap classes.
  - `createMobs()` is empty for the first generator proof.
  - `createItems()` is empty for the first generator proof.
  - `build()` calls `super.build()`, then validates `entrance()` to `exit()` using `MissionConnectivity.inspect(...)`.
  - `storeInBundle()` stores `profile.id()`.
  - `restoreFromBundle()` restores the profile with `MissionProfiles.byId(...)`.

- [ ] Use this validation bridge inside `ExternalMissionLevel`:

```java
private boolean hasValidMissionRoute() {
    boolean[] walkable = BArray.or(passable, avoid, null);
    MissionConnectivity.Result result = MissionConnectivity.inspect(
            walkable,
            width(),
            entrance(),
            exit(),
            exit());
    return result.valid();
}
```

- [ ] If `BArray.or(passable, avoid, null)` mutates inputs or returns a shared buffer, replace it with an explicit local boolean copy before calling `MissionConnectivity.inspect(...)`.

- [ ] Add `ExternalMissionLevelTest`:
  - Set `Dungeon.seed` to a fixed non-zero value.
  - Set `Dungeon.depth = 1`.
  - Set `Dungeon.branch = 2`.
  - Construct `new ExternalMissionLevel(MissionProfiles.industrialWreckageFreighterSpine())`.
  - Call `create()`.
  - Assert `length() > 0`.
  - Assert `entrance() != exit()`.
  - Assert `MissionConnectivity.inspect(BArray.or(level.passable, level.avoid, null), level.width(), level.entrance(), level.exit(), level.exit()).valid()`.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java
git commit -m "Add external mission level adapter"
```

## Phase 6: Prove Repeated Generation Across Route Shapes

- [ ] Add a test class `ExternalMissionRouteShapeTest`.

- [ ] For each `MissionRouteShape`, create a `MissionProfile` variant with:
  - same site theme as Industrial Wreckage
  - same reward and pressure values
  - `standardRooms = 6`
  - `specialRooms = 0`
  - same fixture weights as `industrialWreckageFreighterSpine()`

- [ ] For each route shape, generate 25 fixed seeds:

```java
for (int i = 1; i <= 25; i++) {
    Dungeon.seed = 1000L + i;
    Dungeon.depth = 1;
    Dungeon.branch = 2;
    ExternalMissionLevel level = new ExternalMissionLevel(profile);
    level.create();
    assertTrue(profile.routeShape().name(), MissionConnectivity.inspect(
            BArray.or(level.passable, level.avoid, null),
            level.width(),
            level.entrance(),
            level.exit(),
            level.exit()).valid());
}
```

- [ ] If `GRID` fails due rigid room sizing in `GridBuilder`, keep the test failure, mark `GRID` as unsupported in `MissionBuilderFactory` by throwing `IllegalArgumentException`, and remove `GRID` from the first selectable profile set. The plan still keeps the enum value because maze route shape is a design target, but the runtime factory must only expose route shapes that pass the repeated generation gate.

- [ ] Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionRouteShapeTest --no-daemon
```

Expected result: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionRouteShapeTest.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionBuilderFactory.java
git commit -m "Prove external mission route generation"
```

## Phase 7: Add A Non-Player Runtime Hook For Developer Proof

- [ ] Add a branch-2 case to `Dungeon.newLevel()` only after Phases 1-6 pass:

```java
} else if (branch == 2) {
    level = new ExternalMissionLevel(MissionProfiles.industrialWreckageFreighterSpine());
} else {
    level = new DeadEndLevel();
}
```

- [ ] Add imports for `ExternalMissionLevel` and `MissionProfiles`.

- [ ] Keep normal station progression and the player-facing level transition flow unchanged in this phase.

- [ ] Add a focused test or debug harness that sets `Dungeon.branch = 2`, calls `Dungeon.newLevel()`, and asserts the returned level is `ExternalMissionLevel`. If full `Dungeon.newLevel()` requires hero setup in the local JVM test runner, use a package-private `DungeonLevelFactory` extraction instead:
  - `DungeonLevelFactory.create(int depth, int branch)`
  - `Dungeon.newLevel()` delegates level selection to the factory.
  - Test the factory directly.

- [ ] Run:

```powershell
.\gradlew.bat core:test --no-daemon
.\gradlew.bat core:compileJava --no-daemon
.\gradlew.bat desktop:compileJava --no-daemon
```

Expected result for each command: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Dungeon.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/DungeonExternalMissionLevelTest.java
git commit -m "Add developer hook for external mission levels"
```

If the `DungeonLevelFactory` extraction is used, stage these exact files instead:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Dungeon.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/DungeonLevelFactory.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/DungeonLevelFactoryTest.java
git commit -m "Add developer hook for external mission levels"
```

## Phase 8: Prepare Content Attachment Points Without Player-Facing Loot

- [ ] Add `MissionAnchors` with:
  - `insertionCell`
  - `objectiveCell`
  - `exfilCell`

- [ ] In `ExternalMissionLevel`, create anchors after successful paint:
  - `insertionCell = entrance()`
  - `objectiveCell = exit()`
  - `exfilCell = exit()`

- [ ] Store and restore `MissionAnchors` in the level bundle.

- [ ] Add `MissionFeaturePlan` with:
  - immutable `MissionProfile profile`
  - immutable `MissionAnchors anchors`
  - immutable copy of profile fixture weights

- [ ] Add tests proving:
  - anchors are created after level generation
  - anchors are restored after bundling
  - the feature plan for Industrial Wreckage contains the expected fixture weights

- [ ] Run:

```powershell
.\gradlew.bat core:test --no-daemon
.\gradlew.bat core:compileJava --no-daemon
```

Expected result for each command: `BUILD SUCCESSFUL`.

- [ ] Commit this phase:

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAnchors.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFeaturePlan.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFeaturePlanTest.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelAnchorTest.java
git commit -m "Add external mission anchor and feature planning"
```

## Phase 9: Stop Point Before Gameplay Content

Stop after Phase 8 and review the generated maps in a desktop run before attaching salvage items, capsules, swarms, mission selector UI, or station project gates. At this point the code should prove:

- Profiles can describe site theme, route shape, reward bias, enemy table, fixtures, pressure, danger, capsule chance, and special-find chance.
- Existing Shattered builders can generate mission maps through a narrow adapter.
- Generated insertion/objective/exfil connectivity is checked by tests.
- Industrial Wreckage exists as a repeatable site theme profile, not a fixed first mission.
- Normal player progression remains unchanged until the station/navigation UI is ready to consume this system.

## Full Validation Gate

Before merging the completed implementation branch, run:

```powershell
.\gradlew.bat core:test --no-daemon
.\gradlew.bat core:compileJava --no-daemon
.\gradlew.bat desktop:compileJava --no-daemon
git diff --check
git status --short --branch
```

Expected result:

- Every Gradle command reports `BUILD SUCCESSFUL`.
- `git diff --check` exits 0.
- `git status --short --branch` shows only intentional files before staging, then a clean tree after the final commit.

## Commit Boundary

Each phase above is a clean commit boundary. Do not batch this plan into a single generator mega-commit. The first implementation session should complete Phases 1-4 before attempting `ExternalMissionLevel`, because route mapping without connectivity proof can create maps that look valid but fail the extraction loop's core contract.
