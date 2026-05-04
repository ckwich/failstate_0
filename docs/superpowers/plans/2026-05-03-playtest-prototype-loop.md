# Playtest Prototype Loop Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first playable extraction loop: fixture search reveals salvage, explicit cargo pickup creates inventory pressure, exfil converts cargo into station resources, and a minimal station project can spend those resources.

**Architecture:** Keep Shattered's existing level, hero action, item, bundle, and message systems in place. Add small Failstate 0 mission-domain contracts for salvage contents, cargo, extraction results, and station resources, then wire them through `ExternalMissionLevel` and `Hero` without redesigning the full backpack, class, crafting, or station UI yet.

**Tech Stack:** Java 11, Gradle core JVM tests, JUnit 4, existing Shattered `RegularLevel`, `HeroAction`, `Hero`, `Item`, `Bundle`, `Messages`, `GLog`, and current `missions` package contracts.

---

## Steelman

The next smooth session should not try to ship the whole prototype in one giant patch. It should build the loop as a sequence of tested contracts where each commit leaves the project in a playable direction:

1. Hidden fixture contents become real data.
2. Search reveals contents instead of granting salvage automatically.
3. Mission cargo creates the inventory pressure Shattered's backpack cannot model.
4. Extraction turns cargo into station resources.
5. Station projects give those resources a reason to exist.
6. Alert and Marine work attach after the loop is stable.

The key design decision is that mission cargo is separate from Shattered's backpack. Shattered inventory can still hold equipment and ordinary items, but extraction salvage needs size, capacity, value, failure loss, and station-side processing. That is a different system.

## Binding Inputs

Approved design:

- `docs/superpowers/specs/2026-05-03-playtest-prototype-loop-design.md`
- `docs/superpowers/specs/2026-05-03-mission-feature-fixture-pools-design.md`
- `docs/superpowers/specs/2026-04-29-core-identity-gameplay-pillars-design.md`

Current live seams:

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractions.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureSearchResult.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractionState.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureSearchFeedback.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/MissionSalvage.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroAction.java`

Validation baseline:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureSearchFeedbackTest --tests com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroMissionFixtureSearchTest --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractionTest --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureRewardsTest --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInfoTest --tests com.shatteredpixel.shatteredpixeldungeon.tiles.MissionFixtureVisualsTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --no-daemon
```

Expected result before starting each task: `BUILD SUCCESSFUL`.

## Task 0: Baseline Guard

**Files:**
- Inspect only.

- [ ] **Step 1: Confirm branch and cleanliness**

Run:

```powershell
git status --short --branch
```

Expected output includes:

```text
## codex/external-mission-generation
```

- [ ] **Step 2: Run the focused fixture and mission tests**

Run the validation baseline command from this plan.

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 3: Stop on failure**

If the baseline fails, follow the repo debugging rule:

1. Lock the symptom.
2. Inspect live runtime state.
3. Prove the failing gate.
4. Change exactly one thing.
5. Re-verify.

Do not continue implementation from an unproven failure.

## Task 1: Add Salvage Content Contracts

**Files:**
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionResourceType.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSalvageUse.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSalvageEntry.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContents.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContentResolver.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContentResolverTest.java`

- [ ] **Step 1: Write failing tests for deterministic hidden contents**

Test cases:

1. Low reward fixtures produce at least one small salvage entry.
2. High reward fixtures produce more total value than low reward fixtures.
3. The same placement id and reward profile produce the same contents.
4. Contents include mission cargo size, base storage size, resource yields, value, and usability tags.
5. Contents can report mission cargo share and base storage share against supplied capacities.
6. The starter content set includes compact high-value entries, bulky project/crafting entries, low-value filler, and rare bulky temptation.

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureContentResolverTest --no-daemon
```

Expected: compile failure because the new content classes do not exist.

- [ ] **Step 2: Add `MissionResourceType`**

Use exact first values:

```java
public enum MissionResourceType {
	SCRAP_ALLOY,
	CIRCUITRY,
	BIOMASS
}
```

- [ ] **Step 3: Add `MissionSalvageUse`**

Use exact first values:

```java
public enum MissionSalvageUse {
	PROCESS,
	PROJECT_INPUT,
	CRAFTING_INPUT,
	ANALYSIS,
	FIELD_UTILITY
}
```

`FIELD_UTILITY` exists so later loot can be usable during the run. Task 1 should only tag entries; it should not implement field-use behavior.

- [ ] **Step 4: Add immutable salvage entries**

`MissionSalvageEntry` should include:

- `id`
- `nameKey`
- `missionCargoSize`
- `baseStorageSize`
- `value`
- `Map<MissionResourceType, Integer> resourceYields`
- `EnumSet<MissionSalvageUse> uses`

Validate:

- `id` and `nameKey` are non-null.
- `missionCargoSize` is at least `1`.
- `baseStorageSize` is at least `1`.
- `value` is at least `0`.
- Empty resource-yield maps are allowed only for future special entries, not first resolver outputs.
- Empty use sets are not allowed.

Add helpers:

- `float missionCargoShare(int capacity)`
- `float baseStorageShare(int capacity)`

These helpers should throw `IllegalArgumentException` if capacity is less than `1`.

- [ ] **Step 5: Add fixture contents**

`MissionFixtureContents` should include:

- `placementId`
- ordered `entries`
- helper `entryCount()`
- helper `totalMissionCargoSize()`
- helper `totalBaseStorageSize()`
- helper `totalValue()`

- [ ] **Step 6: Add deterministic resolver**

`MissionFixtureContentResolver.resolve(MissionFixturePlacement placement)` should map current reward profiles to first salvage entries:

| Reward profile | Entries |
| --- | --- |
| LOW | `Cable Spool` or low-condition `Hull Fasteners` |
| MID | `Cracked Scanner Board`, `Hull Plate Bundle`, or `Loader Servo` |
| HIGH | `Loader Servo` plus compact circuitry, or `Sealed Sensor Pack` |
| SPECIAL | `Industrial Actuator` plus compact circuitry |

Use placement id or anchor cell to choose between same-tier variants deterministically. Do not use global random state.

Starter entry guidance:

| Salvage | Mission size | Base size | Value | Uses | Resource output |
| --- | ---: | ---: | ---: | --- | --- |
| Cable Spool | 1 | 1 | 1 | `PROCESS`, `PROJECT_INPUT` | Circuitry |
| Hull Fasteners | 1 | 1 | 1 | `PROCESS` | Scrap Alloy |
| Cracked Scanner Board | 1 | 1 | 2 | `PROCESS`, `ANALYSIS`, `PROJECT_INPUT` | Circuitry |
| Loader Servo | 2 | 2 | 3 | `PROCESS`, `CRAFTING_INPUT` | Scrap Alloy, Circuitry |
| Hull Plate Bundle | 3 | 3 | 3 | `PROCESS`, `PROJECT_INPUT` | Scrap Alloy |
| Biomass Sample | 1 | 1 | 2 | `PROCESS`, `ANALYSIS` | Biomass |
| Sealed Sensor Pack | 1 | 1 | 4 | `ANALYSIS`, `CRAFTING_INPUT` | Circuitry |
| Industrial Actuator | 4 | 4 | 6 | `PROJECT_INPUT`, `CRAFTING_INPUT` | Scrap Alloy, Circuitry |

With first mission capacity `8`, entry mission-share examples are:

- Size `1`: 12.5%
- Size `2`: 25%
- Size `3`: 37.5%
- Size `4`: 50%

With first base storage capacity `80`, entry base-share examples are:

- Size `1`: 1.25%
- Size `2`: 2.5%
- Size `3`: 3.75%
- Size `4`: 5%

- [ ] **Step 7: Run focused test**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureContentResolverTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 8: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionResourceType.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSalvageUse.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSalvageEntry.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContents.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContentResolver.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContentResolverTest.java
git commit -m "Add fixture salvage contents"
```

## Task 2: Reveal Fixture Contents Over Search Ticks

**Files:**
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractionState.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractions.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureSearchResult.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureRewards.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractionTest.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureRewardsTest.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroMissionFixtureSearchTest.java`

- [ ] **Step 1: Write failing tests for reveal without collection**

Test cases:

1. First search reveal exposes exactly one salvage entry.
2. Repeated search reveals the next entry until all contents are revealed.
3. Search result exposes revealed entries and remaining hidden count.
4. Search does not create or grant `MissionSalvage`.
5. Revealed state survives level bundle round-trip.

Run focused tests:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractionTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --no-daemon
```

Expected: failure because state/result do not track revealed entries yet.

- [ ] **Step 2: Extend interaction state**

Track revealed entry count by placement id. Keep existing revealed-fixture behavior only as a derived state: a fixture is fully searched when revealed count equals contents entry count.

- [ ] **Step 3: Extend search result**

Add:

- `MissionFixtureContents contents`
- `List<MissionSalvageEntry> newlyRevealedEntries`
- `int revealedEntryCount`
- `int hiddenEntryCount`
- `boolean fullySearched`

Keep `rewardProfile()` temporarily if existing callers need it, but stop treating reward profile as the loot item.

- [ ] **Step 4: Update search logic**

`MissionFixtureInteractions.search(...)` should:

1. Find placement.
2. Resolve contents.
3. Reveal one unrevealed entry.
4. Mark fully searched only after all entries are revealed.
5. Return `ALREADY_REVEALED` only when no hidden entries remain.

- [ ] **Step 5: Stop auto-grant behavior at the mission layer**

Do not create `MissionSalvage` from search results in this task. The old hero auto-collect path and the temporary `MissionFixtureRewards.createSalvage(...)` helper should stop producing carried loot. Hero logging can still mention revealed entry names through messages in a later UI task.

- [ ] **Step 6: Run focused tests**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractionTest --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureRewardsTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --tests com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroMissionFixtureSearchTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractionState.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractions.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureSearchResult.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureRewards.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureInteractionTest.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureRewardsTest.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroMissionFixtureSearchTest.java docs/superpowers/plans/2026-05-03-playtest-prototype-loop.md
git commit -m "Reveal fixture contents during search"
```

## Task 3: Add Mission Cargo

**Files:**
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargo.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoResult.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoTest.java`

- [ ] **Step 1: Write failing cargo tests**

Test cases:

1. Cargo starts empty with capacity `8`.
2. Adding entries consumes capacity by entry size.
3. Adding an entry that exceeds remaining capacity fails without mutation.
4. Cargo reports used capacity, remaining capacity, total value, and entries.
5. Cargo stores/restores through `Bundle`.

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargoTest --no-daemon
```

Expected: compile failure because cargo classes do not exist.

- [ ] **Step 2: Add cargo result**

Use enum values:

```java
public enum MissionCargoResult {
	ADDED,
	NO_SPACE,
	DUPLICATE
}
```

If duplicate handling is awkward for first implementation, reject by entry id and return `DUPLICATE`.

- [ ] **Step 3: Add cargo class**

`MissionCargo` should:

- Default capacity to `8`.
- Store ordered `MissionSalvageEntry` entries.
- Implement `Bundlable`.
- Expose `add(MissionSalvageEntry entry)`.
- Expose `contains(String entryId)`.
- Expose `usedCapacity()`, `remainingCapacity()`, `totalValue()`, `entries()`.

- [ ] **Step 4: Run focused test**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargoTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargo.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoResult.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoTest.java
git commit -m "Add mission cargo capacity"
```

## Task 4: Require Explicit Fixture Loot Pickup

**Files:**
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroAction.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`
- Modify: `core/src/main/assets/messages/actors/actors.properties`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroMissionFixtureSearchTest.java`

- [ ] **Step 1: Write failing hero pickup tests**

Test cases:

1. Searching reveals a salvage entry but does not add cargo.
2. Taking a revealed entry adds it to mission cargo.
3. Taking an entry that exceeds capacity logs or returns no-space behavior.
4. Taking the same entry twice does not duplicate it.

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroMissionFixtureSearchTest --no-daemon
```

Expected: failure because take action does not exist.

- [ ] **Step 2: Add mission cargo to external mission level**

`ExternalMissionLevel` should own mission cargo for the active mission until a broader run-state object exists.

Add:

- `missionCargo()`
- `takeMissionFixtureEntry(int cell, String entryId)`
- bundle storage for cargo

- [ ] **Step 3: Add hero action**

Add `HeroAction.TakeFixtureLoot` with:

- `int dst`
- `String entryId`

Keep action naming consistent with existing `HeroAction.SearchFixture`.

- [ ] **Step 4: Wire hero handling**

Hero should call the level take method. It should spend a turn only when cargo is added. No-space or duplicate attempts should not silently consume loot.

- [ ] **Step 5: Add messages**

Add localized actor messages for:

- revealed salvage
- cargo added
- cargo full
- already taken

- [ ] **Step 6: Run focused test**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroMissionFixtureSearchTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroAction.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java core/src/main/assets/messages/actors/actors.properties core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroMissionFixtureSearchTest.java
git commit -m "Require explicit fixture loot pickup"
```

## Task 5: Add Extraction Result And Resource Conversion

**Files:**
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionExtractionResult.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionResourceLedger.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoProcessor.java`
- Modify: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoProcessorTest.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java`

- [ ] **Step 1: Write failing extraction/conversion tests**

Test cases:

1. Cargo processor converts entries into Scrap Alloy, Circuitry, and Biomass.
2. Successful extraction returns a resource ledger and clears mission cargo.
3. Failed extraction discards mission cargo and returns no resources.
4. Exfil cell is reported from the generated mission route.

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargoProcessorTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --no-daemon
```

Expected: failure because extraction result and processor do not exist.

- [ ] **Step 2: Add resource ledger**

`MissionResourceLedger` should:

- Track integer amounts by `MissionResourceType`.
- Expose `add`, `amount`, `isEmpty`, and `copy`.
- Implement `Bundlable` if station persistence starts in this task.

- [ ] **Step 3: Add cargo processor**

`MissionCargoProcessor.process(MissionCargo cargo)` should sum each entry's resource yields into a ledger.

- [ ] **Step 4: Add extraction result**

`MissionExtractionResult` should include:

- `boolean success`
- `MissionResourceLedger resources`
- `int cargoValue`
- `int cargoEntries`

- [ ] **Step 5: Wire mission extraction**

`ExternalMissionLevel.extractMissionCargo()` returns success and processes cargo. `ExternalMissionLevel.failMissionCargo()` discards cargo.

Runtime scene transition can stay separate. This task proves the domain result.

- [ ] **Step 6: Run focused tests**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargoProcessorTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 7: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionExtractionResult.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionResourceLedger.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoProcessor.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargoProcessorTest.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevelTest.java
git commit -m "Convert extracted cargo into resources"
```

## Task 6: Add Minimal Station Projects

**Files:**
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/station/StationProjectId.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/station/StationProject.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/station/StationState.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/station/StationStateTest.java`

- [ ] **Step 1: Write failing station tests**

Test cases:

1. Station starts with zero resources and incomplete projects.
2. Applying an extraction ledger increases station resources.
3. Life Support costs 4 Scrap Alloy, 2 Circuitry, 1 Biomass.
4. Armory costs 3 Scrap Alloy, 3 Circuitry.
5. Hangar costs 6 Scrap Alloy, 4 Circuitry.
6. Completing a project consumes resources and sets its unlock flag.
7. Station state stores/restores through `Bundle`.

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.station.StationStateTest --no-daemon
```

Expected: compile failure because station classes do not exist.

- [ ] **Step 2: Add station project ids**

Use exact values:

```java
public enum StationProjectId {
	LIFE_SUPPORT,
	ARMORY,
	HANGAR
}
```

- [ ] **Step 3: Add project definitions**

`StationProject` should be immutable and expose `id`, `cost`, and `unlockKey`.

Use costs from the design spec.

- [ ] **Step 4: Add station state**

`StationState` should:

- Own a `MissionResourceLedger`.
- Track completed projects.
- Apply extraction results.
- Complete projects when resources are sufficient.
- Reject project completion when resources are insufficient.
- Implement `Bundlable`.

- [ ] **Step 5: Run focused test**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.station.StationStateTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 6: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/station/StationProjectId.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/station/StationProject.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/station/StationState.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/station/StationStateTest.java
git commit -m "Add prototype station projects"
```

## Task 7: Add Alert Pressure Contract

**Files:**
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertEvent.java`
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertState.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertStateTest.java`

- [ ] **Step 1: Write failing alert tests**

Test cases:

1. Turn spent adds 1 alert.
2. Search tick adds 3 alert.
3. Manual weapon fire adds 4 alert.
4. High-value salvage pickup adds 5 alert.
5. Objective salvage pickup adds 8 alert.
6. Thresholds report 25, 50, 75, and 100 crossings exactly once.
7. Alert state stores/restores through `Bundle`.

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertStateTest --no-daemon
```

Expected: compile failure because alert classes do not exist.

- [ ] **Step 2: Add alert event enum**

Use exact values:

```java
public enum MissionAlertEvent {
	TURN_SPENT,
	SEARCH_TICK,
	MANUAL_WEAPON_FIRE,
	HIGH_VALUE_PICKUP,
	OBJECTIVE_PICKUP
}
```

- [ ] **Step 3: Add alert state**

`MissionAlertState` should track:

- current alert value
- crossed thresholds
- `apply(MissionAlertEvent event)`
- `crossedThresholds()`

Do not spawn mobs in this task. Spawn wiring is a follow-up after alert accounting is proven.

- [ ] **Step 4: Run focused test**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertStateTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertEvent.java core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertState.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertStateTest.java
git commit -m "Add mission alert pressure state"
```

## Task 8: Add Prototype Loop Harness

**Files:**
- Create: `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionPrototypeLoop.java`
- Test: `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionPrototypeLoopTest.java`

- [ ] **Step 1: Write failing loop harness test**

Test cases:

1. A prototype loop can create an `ExternalMissionLevel`.
2. It can search a fixture until one salvage entry is revealed.
3. It can take that entry into mission cargo.
4. It can extract cargo into a non-empty resource ledger.
5. It can apply that ledger to `StationState`.

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionPrototypeLoopTest --no-daemon
```

Expected: compile failure because `MissionPrototypeLoop` does not exist.

- [ ] **Step 2: Add loop harness**

`MissionPrototypeLoop` should be a small JVM-testable orchestration helper, not a final player UI. It should expose:

- `ExternalMissionLevel createMission()`
- `MissionFixtureSearchResult searchFirstAvailableFixture(ExternalMissionLevel level)`
- `MissionCargoResult takeFirstRevealedEntry(ExternalMissionLevel level, MissionFixtureSearchResult result)`
- `MissionExtractionResult extract(ExternalMissionLevel level)`
- `StationState applyToNewStation(MissionExtractionResult result)`

The harness exists to prove the gameplay contracts compose before modifying scene navigation.

- [ ] **Step 3: Run focused harness test**

Run:

```powershell
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionPrototypeLoopTest --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Run full core tests**

Run:

```powershell
.\gradlew.bat core:test --no-daemon
```

Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**

```powershell
git add core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionPrototypeLoop.java core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionPrototypeLoopTest.java
git commit -m "Add prototype mission loop harness"
```

## Deferred Tasks

These are intentionally after the first loop works:

1. Spawn mobs from alert thresholds.
2. Add Marine pulse rifle and shoulder turret.
3. Add Overwatch.
4. Add a real station/base UI.
5. Add package/save namespace rename.
6. Add mobile-specific UI polish.

## Final Validation

After the prototype-loop tasks are implemented, run:

```powershell
git diff --check
.\gradlew.bat core:test --no-daemon
git status --short
```

Expected:

- `git diff --check` reports no whitespace errors.
- Gradle reports `BUILD SUCCESSFUL`.
- `git status --short` shows only intentional uncommitted files, or no files after the final commit.

## Plan Self-Review

Spec coverage:

- Hidden salvage contents are covered by Task 1.
- Extraction-loot research requirements are covered by Task 1 fields for mission cargo size, base storage size, value, resource yields, and usability.
- Search reveal is covered by Task 2.
- Cargo capacity and explicit pickup are covered by Tasks 3 and 4.
- Extraction/resource conversion is covered by Task 5.
- Minimal station projects are covered by Task 6.
- Alert accounting is covered by Task 7.
- Runtime playtest entry is covered by Task 8.
- Marine is deliberately deferred until the extraction loop is testable.

Placeholder scan:

- The plan contains no variable staging commands. Runtime scene entry remains deferred until the pure mission loop harness passes.

Type consistency:

- Resource type, salvage entry, fixture contents, cargo, extraction result, resource ledger, station state, and alert state names are consistent across tasks.
