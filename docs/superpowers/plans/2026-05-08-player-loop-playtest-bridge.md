# Player Loop Playtest Bridge Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `superpowers:subagent-driven-development` or `superpowers:executing-plans` to execute this plan one task at a time. Keep each task as a small, validated commit.

**Goal:** Build from the current prototype contracts to a playable Failstate 0 loop: start as the Marine, enter a generated mission, carry the pulse rifle and shoulder turret, search fixtures over turns, pick cargo and temporary gear mods, feel alert/swarm pressure, extract, convert loot into station progress, and launch another mission.

**Architecture:** Use Shattered's existing runtime seams first: `Dungeon.init`, `Dungeon.newLevel`, `HeroClass.initHero`, `HeroAction`, `Hero`, `Belongings`, `Item`, `Weapon`, `Buff`, `LevelTransition`, `RegularLevel`, `GLog`, `Bundle`, and the current Failstate mission/domain contracts. Avoid a separate prototype runtime unless the live game entry path is blocked by a proven Shattered constraint.

**Tech Stack:** Java 11, Gradle, JUnit 4, existing core JVM tests, existing desktop/Android launch workflow.

---

## Current State

The active implementation worktree is:

```text
C:\Users\colek\.config\superpowers\worktrees\Failstate_0\codex-external-mission-generation
```

The live branch is:

```text
codex/external-mission-generation
```

The main checkout at `C:\Dev\Failstate_0` is currently `master` and does not contain the newest gear/loadout commits. Build work for this loop should continue in the worktree above unless the branch is intentionally merged or moved.

The previous `2026-05-03-playtest-prototype-loop.md` plan has largely landed:

- Mission fixture contents exist.
- Searching fixtures consumes turns and reveals hidden salvage.
- Cargo capacity and explicit pickup exist.
- Extraction converts cargo into station resources.
- Station projects can spend resources.
- Alert accounting and swarm release reports exist.
- Prototype harness reports operator loadout, mission choice, fixture count, cargo value, and station resources.
- Marine profile, run loadout, manual pulse rifle, shoulder turret support gear, station gear unlocks, and starter gear mod catalog exist.

The missing bridge is not more paper design. It is runtime stitching.

## Playtest Gate

Stop for playtest when this can be done in the running game, not only in a JVM harness:

1. Start a new prototype run as the Marine.
2. Spawn into an external mission map.
3. Confirm the Marine has a manual pulse rifle and shoulder turret support gear.
4. Move along the critical path and see searchable fixtures on or near the route.
5. Tap a fixture, spend search turns, reveal non-obvious loot.
6. Pick cargo until capacity matters.
7. Find at least one temporary gear mod and see it affect the current run.
8. Fire the pulse rifle manually.
9. See the shoulder turret contribute a free cooldown-based shot.
10. Let alert rise from turns, searching, firing, pickup, and swarm release.
11. Reach exfil, extract, and convert cargo into station resources.
12. Return to a station/prototype summary state where another mission can be launched.

If any of those are missing, we are still pre-playtest.

## Validation Cadence

Before every slice:

```powershell
git status --short --branch
.\gradlew.bat core:test --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionPrototypeHarnessTest --tests com.shatteredpixel.shatteredpixeldungeon.missions.MissionPrototypeLoopTest --tests com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevelTest --tests com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroMissionFixtureSearchTest --tests com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalogTest --tests com.shatteredpixel.shatteredpixeldungeon.gear.GearModCatalogTest --tests com.shatteredpixel.shatteredpixeldungeon.operators.RunLoadoutTest --no-daemon
```

After every slice:

```powershell
.\gradlew.bat core:test --tests <new-or-touched-test-class> --no-daemon
.\gradlew.bat core:test --no-daemon
git diff --check
git status --short
git add <intentional-files-only>
git commit -m "<small readable commit message>"
```

If a test fails unexpectedly, follow the repo debugging rule exactly: lock the symptom, inspect live runtime state, prove the failing gate, change one thing, re-verify.

## Slice 1: Runtime Start Contract

**Intent:** Create one explicit prototype entry decision that can route new games into Failstate 0 behavior without rewriting the menu system yet.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Dungeon.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroClass.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/HeroSelectScene.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/GamesInProgress.java`

**Likely files to change:**

- Create `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/operators/OperatorRunStarter.java`
- Test `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/operators/OperatorRunStarterTest.java`

**Behavior:**

- Resolve `OperatorProfiles.marine().tutorialLoadoutCache()`.
- Build a `RunLoadout`.
- Apply the primary weapon to `hero.belongings.weapon`.
- Collect support gear into the backpack or the cleanest existing Shattered slot after inspecting `Belongings`.
- Quickslot the pulse rifle and support gear if slots are open.
- Leave Shattered class selection intact for now, with Marine as the prototype overlay.

**Validation:**

- A new unit test proves applying the Marine starter gives the hero a `ManualPulseRifle` and `ShoulderTurretRig`.
- Existing `HeroClass.initHero` behavior still passes.

## Slice 2: External Mission Runtime Entry

**Intent:** Route the first prototype level into `ExternalMissionLevel` through `Dungeon.newLevel()` or the narrowest adjacent seam.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/Dungeon.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/InterlevelScene.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCatalog.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/station/StationState.java`

**Likely files to change:**

- Create `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionRunContext.java`
- Add a small branch in `Dungeon.newLevel()` to generate the prototype external mission when the context is active.
- Test `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionRunContextTest.java`

**Behavior:**

- Select an external mission from `MissionCatalog` using the current target resource.
- Create `ExternalMissionLevel` with the selected profile and deterministic seed.
- Preserve current Shattered level generation for non-prototype paths.

**Validation:**

- A test proves active mission context returns `ExternalMissionLevel`.
- A test proves default/no context still returns the original depth 1 level.

## Slice 3: Exfil Action In The Live Game

**Intent:** Make extraction a player action at the exfil cell instead of harness-only `extractMissionCargo()`.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/features/LevelTransition.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/HeroAction.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/InterlevelScene.java`

**Behavior:**

- Standing on the external mission exfil triggers an extraction confirmation or direct prototype extraction.
- Successful extraction calls `ExternalMissionLevel.extractMissionCargo()`.
- The result is applied to the active `StationState`.
- Failed/death path calls `failMissionCargo()` later, when death/wound work is in scope.

**Validation:**

- Unit test proves exfil extraction returns success and clears mission cargo.
- Unit test proves station resources increase after extraction.
- Manual smoke verifies the exfil cell is reachable and not blocked by fixtures.

## Slice 4: Station Loop Summary And Relaunch

**Intent:** Give the player a minimal station-facing result screen or report path after extraction, then allow another generated mission.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionPlayableReport.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionPrototypeHarnessReport.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/GameScene.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/InterlevelScene.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows`

**Behavior:**

- Show extracted cargo value and converted resources.
- Show active/available station projects.
- Allow launching the next generated mission from the prototype loop.
- Keep the UI minimal and Shattered-native.

**Validation:**

- Report test proves the post-run summary includes resources, cargo value, and next mission count.
- Manual smoke proves extraction does not leave the game in a dead scene.

## Slice 5: Temporary Gear Mod Run State

**Intent:** Treat found gear mods as temporary run mutations, not station unlocks or permanent crafting.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/gear/GearModCatalog.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/gear/GearModDefinition.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContentResolver.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionCargo.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`

**Likely files to add:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/gear/RunGearMods.java`
- `core/src/test/java/com/shatteredpixel/shatteredpixeldungeon/gear/RunGearModsTest.java`

**Behavior:**

- A mission can carry run-only gear mod ids.
- Mods are compatible only with the target gear id.
- Duplicate pickup is rejected or ignored consistently.
- Run mods bundle/restore with the level.
- Mods are lost on mission failure and can be reported on extraction.

**Validation:**

- Tests prove compatible, incompatible, duplicate, bundle/restore, and failure-clear behavior.

## Slice 6: Gear Mods In Fixture Loot

**Intent:** Add the first chance for a searched fixture to reveal a temporary weapon/support mod.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContents.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSalvageEntry.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionFixtureContentResolver.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`

**Behavior:**

- Search reveal can expose either cargo salvage or a gear mod.
- The player must still explicitly take it.
- Taking a gear mod spends a turn and raises alert.
- Gear mods do not consume mission cargo capacity unless we deliberately decide they should later.
- First playable mods should include:
  - Pulse rifle burst capacitor.
  - Pulse rifle armor piercer.
  - Shoulder turret heat sink.

**Validation:**

- Fixture content tests prove mod entries can appear deterministically.
- External mission tests prove taking a mod updates run mod state, not cargo.
- Hero fixture tests prove the tap/take path handles cargo and mod entries cleanly.

## Slice 7: Apply Pulse Rifle Mods

**Intent:** Make at least one temporary pulse rifle mod visibly affect manual combat.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/weapon/failstate/ManualPulseRifle.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/weapon/missiles/MissileWeapon.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/gear/GearModStat.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/gear/GearModDefinition.java`

**Behavior:**

- The rifle can receive run mod ids from the active run state.
- A conservative first implementation should make the effect measurable and low-risk:
  - Armor piercer can increase projectile damage or proc behavior.
  - Burst capacitor can affect shot count only if the existing missile targeting path supports it cleanly.
- If multiple projectile casting is not clean in this slice, prove that gate and implement the damage/pierce mod first.

**Validation:**

- Rifle tests prove base stats are unchanged without mods.
- Rifle tests prove compatible mods alter the intended stat.
- Runtime search/take path applies the mod to the equipped rifle.

## Slice 8: Shoulder Turret Free Attack

**Intent:** Make the starter shoulder turret contribute a free automatic attack on a turn-based cooldown without replacing the player's manual attack.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/gear/failstate/ShoulderTurretRig.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/buffs`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/Char.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/mobs/Mob.java`

**Behavior:**

- Support gear attaches a buff or equivalent actor-safe state to the hero.
- Every `cooldownTurns`, the turret selects a visible hostile within range.
- It fires as a free extra attack.
- It logs a short message and raises alert through the existing mission alert event path.
- Heat sink mod reduces cooldown only for the current run.

**Validation:**

- Unit tests prove cooldown ticks, target selection, and heat sink cooldown reduction.
- Runtime smoke proves the hero can still act normally while the turret fires.

## Slice 9: Alert Pressure From Real Actions

**Intent:** Ensure alert is driven by actual player actions, not only fixture/harness calls.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertEvent.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionAlertState.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/items/weapon/failstate/ManualPulseRifle.java`

**Behavior:**

- Turns spent moving/waiting in an external mission add low alert.
- Fixture search adds search alert.
- Cargo/mod pickup adds pickup alert.
- Pulse rifle fire adds weapon alert.
- Turret shots add support-fire alert.
- Threshold crossings release swarm pressure through the existing `MissionSwarmPressure` report path.

**Validation:**

- Tests prove each real action path applies the correct event once.
- Manual smoke proves alert messages are visible and not spammy.

## Slice 10: Swarm Gameplay Pressure

**Intent:** Convert released swarm pressure into actual mission danger.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionSwarmPressure.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/missions/MissionEnemyPools.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/ExternalMissionLevel.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/mobs`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/levels/Level.java`

**Behavior:**

- Released pressure spawns reinforcements at valid distant cells, preferably behind or off-branch from the player's route.
- Spawn count scales with released threshold budget.
- The first enemy set can reuse existing mobs if sci-fi enemies are not ready, but wrap selection in mission enemy pool classes so replacement is straightforward.

**Validation:**

- Tests prove spawn cells are passable, unoccupied, reachable, and not adjacent to the hero unless no valid cell exists.
- Manual smoke proves pressure changes the decision to loot versus leave.

## Slice 11: Minimal Playtest HUD/Text Feedback

**Intent:** Surface enough state for playtesting without building the final UI.

**Files to inspect first:**

- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/messages`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/scenes/GameScene.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/windows/WndInfoMissionFixture.java`
- `core/src/main/java/com/shatteredpixel/shatteredpixeldungeon/actors/hero/Hero.java`

**Behavior:**

- Fixture search progress is visible.
- Revealed loot name/type is visible.
- Cargo full message is visible.
- Gear mod applied message is visible.
- Alert band messages are visible.
- Exfil result message is visible.

**Validation:**

- Message tests or fixture/hero tests prove expected keys exist.
- Manual smoke verifies the player can understand what happened without reading debug output.

## Slice 12: Playtest Build Gate

**Intent:** Freeze the first playtestable prototype and prove it can be launched.

**Commands:**

```powershell
.\gradlew.bat core:test --no-daemon
.\gradlew.bat desktop:run
```

If `desktop:run` is not the correct task in this fork, inspect:

```powershell
.\gradlew.bat tasks --all
```

Then use the existing desktop or Android launch task rather than inventing a new launcher.

**Manual script:**

1. Start a fresh run.
2. Confirm Marine loadout.
3. Search two fixtures.
4. Take one cargo item and one gear mod.
5. Fire the pulse rifle.
6. Wait/move until turret fires.
7. Push alert to at least one swarm release.
8. Extract.
9. Confirm station resources changed.
10. Launch one more generated mission.

**Commit:**

Use a final playtest gate commit only if it contains code/docs produced by the gate. Do not create an empty commit.

## Subagent Split

When executing with subagents, use disjoint write sets:

1. Worker A: runtime entry and station loop (`Dungeon`, `HeroClass`, `OperatorRunStarter`, `MissionRunContext`, station summary).
2. Worker B: gear mod run state and fixture reward integration (`gear`, `missions` fixture content, `ExternalMissionLevel` mod pickup).
3. Worker C: pulse rifle/turret combat behavior (`ManualPulseRifle`, `ShoulderTurretRig`, buff/targeting tests).
4. Worker D: alert/swarm pressure from real actions (`MissionAlert*`, `MissionSwarm*`, `ExternalMissionLevel`, hero action hooks).

Coordinate through tests and reports, not overlapping edits to the same files. `Hero.java` and `ExternalMissionLevel.java` are shared hot files; only one worker should own each at a time.

## Gray Areas To Watch

- Whether Marine overlay should replace Shattered `HeroClass` immediately or remain a prototype overlay for this gate. Default: overlay now, full class/package identity later.
- Whether gear mods consume cargo space. Default: no, they are temporary run mutations.
- Whether pulse rifle burst should be true multi-shot in the first playtest. Default: implement only if the existing missile path supports it cleanly; otherwise make the first visible mod a damage/pierce effect and return to multi-shot next.
- Whether exfil should be direct or confirmation-gated. Default: direct for prototype, confirmation later if accidental extraction becomes a playtest issue.
- Whether spawned swarm enemies use Shattered mobs temporarily. Default: yes, behind mission enemy pools, until sci-fi enemy classes/assets are ready.

## Recommended Next Slice

Start with **Slice 1: Runtime Start Contract**. It is the cleanest next commit because the prototype already proves the loop in data, but the player still cannot enter that loop naturally with the Marine loadout.
