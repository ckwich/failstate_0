/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.levels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargoResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertEvent;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertBand;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertReport;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivity;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionEnemyPools;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionEncounterPlacement;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionEncounterRole;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionExtractionResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureArchetype;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureContentResolver;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureContents;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureIntent;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractionState;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractions;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlan;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlacement;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureRewardProfile;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureSearchOutcome;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureSearchResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureTag;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionLayoutReport;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfiles;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionRouteShape;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSalvageEntry;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSector;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSectorPlan;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSectorRole;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSize;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSwarmReleaseReport;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceType;
import com.watabou.noosa.Game;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExternalMissionLevelTest {

	@BeforeClass
	public static void setUpGameVersion() {
		Game.version = "test";
		Game.versionCode = ShatteredPixelDungeon.v3_3_0;
	}

	@Before
	public void resetActors() {
		Actor.clear();
	}

	@Test
	public void createsIndustrialWreckageMissionWithConnectedEntranceAndExit() {
		Dungeon.seed = 123456789L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());

		level.create();

		assertTrue(level.length() > 0);
		assertNotEquals(level.entrance(), level.exit());
		assertTrue(MissionConnectivity.inspect(
				BArray.or(level.passable, level.avoid, null),
				level.width(),
				level.entrance(),
				level.objectiveCell(),
				level.exit()).valid);
	}

	@Test
	public void createsIndustrialWreckageMissionWithSectorPlanAndLayoutReport() {
		Dungeon.seed = 123456789L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());

		level.create();

		MissionSectorPlan sectorPlan = level.missionSectorPlan();
		assertNotNull(sectorPlan);
		assertTrue(sectorPlan.hasSector(MissionSectorRole.INSERTION));
		assertTrue(sectorPlan.hasSector(MissionSectorRole.OBJECTIVE));
		assertTrue(sectorPlan.hasSector(MissionSectorRole.EXFIL));
		for (MissionSector sector : sectorPlan.sectors()) {
			assertFalse(sector.rooms().isEmpty());
		}

		MissionLayoutReport report = level.missionLayoutReport();
		assertNotNull(report);
		assertEquals("industrial_wreckage.freighter_spine", report.profileId());
		assertEquals(MissionSize.POC, report.missionSize());
		assertEquals(MissionRouteShape.BRANCHING, report.routeShape());
		assertTrue(report.objectiveReachable());
		assertTrue(report.exfilReachable());
		assertTrue(report.exfilReachableFromObjective());

		assertTrue(level.objectiveCell() >= 0);
		assertTrue(level.objectiveCell() < level.length());
		assertTrue(level.passable[level.objectiveCell()]);
	}

	@Test
	public void createsIndustrialWreckageMissionWithFixturePlanAndReportCounts() {
		Dungeon.seed = 123456789L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());

		level.create();

		MissionFixturePlan fixturePlan = level.missionFixturePlan();
		MissionLayoutReport report = level.missionLayoutReport();

		assertNotNull(fixturePlan);
		assertTrue(fixturePlan.placementCount() > 0);
		assertTrue(fixturePlan.criticalPathPlacementCount() > 0);
		assertFalse(fixturePlan.hasOverlappingFootprints());
		assertTrue(fixturePlan.allSoftBlocksBypassVerified());
		assertEquals(fixturePlan.placementCount(), report.fixtureCount());
		assertEquals(fixturePlan.criticalPathPlacementCount(), report.criticalPathFixtureCount());
		assertEquals(fixturePlan.optionalPlacementCount(), report.optionalFixtureCount());
		assertEquals(fixturePlan.softBlockPlacementCount(), report.softBlockFixtureCount());
		assertEquals(fixturePlan.reservedCells().size(), report.fixtureReservedCellCount());
		assertEquals(fixturePlan.hasOverlappingFootprints() ? 1 : 0, report.fixtureOverlapCount());
	}

	@Test
	public void createsIndustrialWreckageMissionWithInitialMissionEnemyPoolMobs() {
		Dungeon.seed = 123456789L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();

		List<Class<? extends Mob>> missionPool = MissionEnemyPools.rotation(
				MissionProfiles.industrialWreckageFreighterSpine().enemyTable(),
				MissionProfiles.industrialWreckageFreighterSpine().dangerBand());
		assertEquals(
				MissionEnemyPools.initialSpawnCount(MissionProfiles.industrialWreckageFreighterSpine()),
				level.mobs.size());
		assertTrue(missionPool.containsAll(mobClasses(level)));
	}

	@Test
	public void createsIndustrialWreckageMissionWithInitialEncounterRoleMetadata() {
		Dungeon.seed = 123456789L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();

		List<MissionEncounterPlacement> encounters = level.missionEncounterPlacements();
		assertEquals(level.mobs.size(), encounters.size());
		assertEquals(1, encounterRoleCount(encounters, MissionEncounterRole.OBJECTIVE_GUARD));
		assertEquals(1, encounterRoleCount(encounters, MissionEncounterRole.CRITICAL_PATH));
		assertFalse(encountersContainRole(encounters, MissionEncounterRole.ALERT_RELEASE));
		for (MissionEncounterPlacement encounter : encounters) {
			assertTrue(encounter.cell() >= 0);
			assertTrue(encounter.cell() < level.length());
			assertTrue(level.passable[encounter.cell()]);
		}
	}

	@Test
	public void defaultConstructorCreatesConnectedIndustrialWreckageMission() {
		Dungeon.seed = 987654321L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel();

		level.create();

		assertTrue(level.length() > 0);
		assertTrue(MissionConnectivity.inspect(
				BArray.or(level.passable, level.avoid, null),
				level.width(),
				level.entrance(),
				level.objectiveCell(),
				level.exit()).valid);
	}

	@Test
	public void restoredIndustrialWreckageMissionReconstructsPlanningState() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel generated = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		generated.create();
		Bundle bundle = new Bundle();
		generated.storeInBundle(bundle);

		ExternalMissionLevel restored = new ExternalMissionLevel();
		restored.restoreFromBundle(bundle);

		assertNotNull(restored.missionSectorPlan());
		assertNotNull(restored.missionLayoutReport());
		assertTrue(restored.objectiveCell() >= 0);
		assertTrue(restored.objectiveCell() < restored.length());
		assertTrue(restored.passable[restored.objectiveCell()]);
		assertTrue(MissionConnectivity.inspect(
				BArray.or(restored.passable, restored.avoid, null),
				restored.width(),
				restored.entrance(),
				restored.objectiveCell(),
				restored.exit()).valid);
	}

	@Test
	public void restoredIndustrialWreckageMissionPreservesFixtureSearchState() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel generated = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		generated.create();
		MissionFixturePlacement placement = multiEntryPlacement(generated.missionFixturePlan());
		MissionFixtureContents contents = MissionFixtureContentResolver.resolve(placement);

		MissionFixtureSearchResult search = generated.searchMissionFixture(placement.anchorCell());
		Bundle bundle = new Bundle();
		generated.storeInBundle(bundle);

		ExternalMissionLevel restored = new ExternalMissionLevel();
		restored.restoreFromBundle(bundle);
		MissionFixtureInteractionState restoredState = restored.missionFixtureInteractionState();

		assertEquals(MissionFixtureSearchOutcome.REVEALED, search.outcome());
		assertEquals(1, search.newlyRevealedEntries().size());
		assertEquals(1, restoredState.revealedEntryCount(placement.id()));
		assertFalse(restoredState.isRevealed(placement.id(), contents));
		MissionFixtureSearchResult restoredSearch = restored.searchMissionFixture(placement.anchorCell());
		assertEquals(MissionFixtureSearchOutcome.REVEALED, restoredSearch.outcome());
		assertEquals(2, restoredSearch.revealedEntryCount());
	}

	@Test
	public void restoredIndustrialWreckageMissionPreservesMissionCargo() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel generated = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		generated.create();
		MissionFixturePlacement placement = multiEntryPlacement(generated.missionFixturePlan());
		MissionFixtureSearchResult search = generated.searchMissionFixture(placement.anchorCell());
		MissionSalvageEntry entry = search.newlyRevealedEntries().get(0);

		assertEquals(MissionCargoResult.ADDED, generated.takeMissionFixtureEntry(placement.anchorCell(), entry.id()));

		Bundle bundle = new Bundle();
		generated.storeInBundle(bundle);

		ExternalMissionLevel restored = new ExternalMissionLevel();
		restored.restoreFromBundle(bundle);

		assertTrue(restored.missionCargo().contains(entry.id()));
		assertEquals(entry.missionCargoSize(), restored.missionCargo().usedCapacity());
		assertEquals(MissionCargoResult.DUPLICATE, restored.takeMissionFixtureEntry(placement.anchorCell(), entry.id()));
		assertEquals(1, restored.missionCargo().entries().size());
	}

	@Test
	public void searchingMissionFixtureAppliesSearchAlertPressure() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		MissionFixturePlacement placement = multiEntryPlacement(level.missionFixturePlan());

		MissionFixtureSearchResult search = level.searchMissionFixture(placement.anchorCell());

		assertEquals(MissionFixtureSearchOutcome.REVEALED, search.outcome());
		assertEquals(
				level.missionAlertTuning().eventPressure(MissionAlertEvent.SEARCH_TICK)
						* MissionFixtureInteractions.SEARCH_TURNS,
				level.missionAlertState().alertValue());
		assertTrue(level.missionAlertState().crossedThresholds().isEmpty());
	}

	@Test
	public void searchingMissionFixtureReportsThresholdCrossedDuringAnySearchTick() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		MissionFixturePlacement placement = multiEntryPlacement(level.missionFixturePlan());
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);

		level.searchMissionFixture(placement.anchorCell());
		MissionAlertReport report = level.missionAlertReport();

		assertEquals(130, report.alertValue());
		assertEquals(MissionAlertBand.ELEVATED, report.band());
		assertEquals(Collections.singletonList(120), report.crossedThresholds());
	}

	@Test
	public void missionAlertReportReflectsLatestMissionPressure() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();

		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		MissionAlertReport report = level.missionAlertReport();

		assertEquals(150, report.alertValue());
		assertEquals(MissionAlertBand.ELEVATED, report.band());
		assertEquals(240, report.nextThreshold());
		assertEquals(Collections.singletonList(120), report.crossedThresholds());
	}

	@Test
	public void alertThresholdCrossingQueuesMissionSwarmPressure() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();

		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		assertEquals(0, level.pendingMissionSwarmReinforcements());

		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);

		assertEquals(1, level.pendingMissionSwarmReinforcements());
	}

	@Test
	public void multipleAlertThresholdCrossingsQueueCumulativeMissionSwarmPressure() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();

		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);

		assertEquals(3, level.pendingMissionSwarmReinforcements());
	}

	@Test
	public void restoredIndustrialWreckageMissionPreservesPendingSwarmPressure() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel generated = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		generated.create();
		generated.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		generated.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		generated.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);

		Bundle bundle = new Bundle();
		generated.storeInBundle(bundle);

		ExternalMissionLevel restored = new ExternalMissionLevel();
		restored.restoreFromBundle(bundle);

		assertEquals(1, restored.pendingMissionSwarmReinforcements());
	}

	@Test
	public void releaseMissionSwarmPressureSpawnsAndDrainsQueuedReinforcement() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;
		Actor.clear();

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		Dungeon.level = level;
		Hero hero = new Hero();
		hero.pos = level.entrance();
		Dungeon.hero = hero;
		Actor.add(hero);
		queueSingleSwarmReinforcement(level);
		int mobCountBefore = level.mobs.size();

		assertEquals(1, level.releaseMissionSwarmPressure(1, 0));

		assertEquals(0, level.pendingMissionSwarmReinforcements());
		assertEquals(mobCountBefore + 1, level.mobs.size());
	}

	@Test
	public void releaseMissionSwarmPressureReportExposesReleaseResult() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = missionLevelWithHero();
		queueSingleSwarmReinforcement(level);
		int encounterCountBefore = level.missionEncounterPlacements().size();
		List<Class<? extends Mob>> missionPool = MissionEnemyPools.rotation(
				MissionProfiles.industrialWreckageFreighterSpine().enemyTable(),
				MissionProfiles.industrialWreckageFreighterSpine().dangerBand());

		MissionSwarmReleaseReport report = level.releaseMissionSwarmPressureReport(1, 0);

		assertEquals(1, report.pendingBefore());
		assertEquals(1, report.releasedReinforcements());
		assertEquals(0, report.pendingAfter());
		assertEquals(1, report.maxReinforcements());
		assertEquals(0, report.distanceLimit());
		assertTrue(report.releasedAny());
		assertFalse(report.blocked());
		assertTrue(missionPool.containsAll(mobClasses(level)));
		assertEquals(MissionEncounterRole.ALERT_RELEASE, report.spawnRole());
		assertEquals(encounterCountBefore + 1, level.missionEncounterPlacements().size());
		assertEquals(
				MissionEncounterRole.ALERT_RELEASE,
				level.missionEncounterPlacements().get(encounterCountBefore).role());
	}

	@Test
	public void failedMissionSwarmReleasePreservesQueuedReinforcement() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;
		Actor.clear();

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		Dungeon.level = level;
		Hero hero = new Hero();
		hero.pos = level.entrance();
		Dungeon.hero = hero;
		Actor.add(hero);
		queueSingleSwarmReinforcement(level);
		int mobCountBefore = level.mobs.size();

		assertEquals(0, level.releaseMissionSwarmPressure(1, 9999));

		assertEquals(1, level.pendingMissionSwarmReinforcements());
		assertEquals(mobCountBefore, level.mobs.size());
	}

	@Test
	public void failedMissionSwarmReleaseReportShowsBlockedPressure() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = missionLevelWithHero();
		queueSingleSwarmReinforcement(level);

		MissionSwarmReleaseReport report = level.releaseMissionSwarmPressureReport(1, 9999);

		assertEquals(1, report.pendingBefore());
		assertEquals(0, report.releasedReinforcements());
		assertEquals(1, report.pendingAfter());
		assertTrue(report.blocked());
	}

	@Test
	public void takingObjectiveHighValueFixtureEntryAddsPickupAlertPressure() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		MissionFixturePlacement placement = objectiveHighValuePlacement(level);
		replaceFixturePlan(level, new MissionFixturePlan(Collections.singletonList(placement)));
		MissionFixtureSearchResult search = level.searchMissionFixture(placement.anchorCell());
		MissionSalvageEntry entry = search.newlyRevealedEntries().get(0);
		int alertBeforeTake = level.missionAlertState().alertValue();

		assertEquals(MissionCargoResult.ADDED, level.takeMissionFixtureEntry(placement.anchorCell(), entry.id()));

		assertEquals(
				alertBeforeTake
						+ level.missionAlertTuning().eventPressure(MissionAlertEvent.HIGH_VALUE_PICKUP)
						+ level.missionAlertTuning().eventPressure(MissionAlertEvent.OBJECTIVE_PICKUP),
				level.missionAlertState().alertValue());
	}

	@Test
	public void restoredIndustrialWreckageMissionPreservesAlertState() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel generated = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		generated.create();
		generated.recordMissionTurnSpent();
		MissionFixturePlacement placement = multiEntryPlacement(generated.missionFixturePlan());
		generated.searchMissionFixture(placement.anchorCell());
		int alertBeforeStore = generated.missionAlertState().alertValue();

		Bundle bundle = new Bundle();
		generated.storeInBundle(bundle);

		ExternalMissionLevel restored = new ExternalMissionLevel();
		restored.restoreFromBundle(bundle);

		assertEquals(alertBeforeStore, restored.missionAlertState().alertValue());
		assertEquals(Collections.emptyList(), restored.missionAlertState().crossedThresholds());
	}

	@Test
	public void successfulExtractionReturnsResourcesAndClearsMissionCargo() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		MissionSalvageEntry entry = revealAndTakeFirstFixtureEntry(level);

		MissionExtractionResult result = level.extractMissionCargo();

		assertTrue(result.success());
		assertEquals(1, result.cargoEntries());
		assertEquals(entry.value(), result.cargoValue());
		for (MissionResourceType type : MissionResourceType.values()) {
			assertEquals((int) entry.resourceYields().getOrDefault(type, 0), result.resources().amount(type));
		}
		assertTrue(level.missionCargo().entries().isEmpty());
		assertEquals(0, level.missionCargo().usedCapacity());
	}

	@Test
	public void failedExtractionDiscardsCargoWithoutResources() {
		Dungeon.seed = 2468024680L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		MissionSalvageEntry entry = revealAndTakeFirstFixtureEntry(level);

		MissionExtractionResult result = level.failMissionCargo();

		assertFalse(result.success());
		assertEquals(1, result.cargoEntries());
		assertEquals(entry.value(), result.cargoValue());
		assertTrue(result.resources().isEmpty());
		assertTrue(level.missionCargo().entries().isEmpty());
		assertEquals(0, level.missionCargo().usedCapacity());
	}

	@Test
	public void externalMissionReportsExfilCellFromRoute() {
		Dungeon.seed = 123456789L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();

		assertEquals(level.exit(), level.exfilCell());
		assertNotEquals(level.entrance(), level.exfilCell());
		assertTrue(level.exfilCell() >= 0);
		assertTrue(level.exfilCell() < level.length());
	}

	@Test
	public void throwsClearExceptionWhenRouteValidationCannotSucceed() {
		Dungeon.seed = 1357913579L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;
		int initialGeneratorStackSize = generatorStackSize();

		InvalidRouteMissionLevel level = new InvalidRouteMissionLevel();

		try {
			level.create();
			fail("Expected external mission generation failure");
		} catch (IllegalStateException e) {
			assertTrue(e.getMessage().contains("external mission generation failed after 100 attempts"));
			assertTrue(level.routeValidationAttempts() > 1);
			assertTrue(level.routeValidationAttempts() <= 100);
		}

		assertEquals(initialGeneratorStackSize, generatorStackSize());

		ExternalMissionLevel nextLevel = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		nextLevel.create();

		assertTrue(nextLevel.length() > 0);
		assertTrue(MissionConnectivity.inspect(
				BArray.or(nextLevel.passable, nextLevel.avoid, null),
				nextLevel.width(),
				nextLevel.entrance(),
				nextLevel.objectiveCell(),
				nextLevel.exit()).valid);
	}

	private static class InvalidRouteMissionLevel extends ExternalMissionLevel {

		private int routeValidationAttempts;

		@Override
		protected boolean hasValidMissionRoute() {
			routeValidationAttempts++;
			return false;
		}

		private int routeValidationAttempts() {
			return routeValidationAttempts;
		}
	}

	private static MissionFixturePlacement multiEntryPlacement(MissionFixturePlan fixturePlan) {
		for (MissionFixturePlacement placement : fixturePlan.placements()) {
			if (MissionFixtureContentResolver.resolve(placement).entryCount() > 1) {
				return placement;
			}
		}
		throw new AssertionError("fixture plan has no multi-entry placement");
	}

	private static MissionSalvageEntry revealAndTakeFirstFixtureEntry(ExternalMissionLevel level) {
		MissionFixturePlacement placement = multiEntryPlacement(level.missionFixturePlan());
		MissionFixtureSearchResult search = level.searchMissionFixture(placement.anchorCell());
		MissionSalvageEntry entry = search.newlyRevealedEntries().get(0);
		assertEquals(MissionCargoResult.ADDED, level.takeMissionFixtureEntry(placement.anchorCell(), entry.id()));
		return entry;
	}

	private static void queueSingleSwarmReinforcement(ExternalMissionLevel level) {
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		level.applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		assertEquals(1, level.pendingMissionSwarmReinforcements());
	}

	private static List<Class<? extends Mob>> mobClasses(ExternalMissionLevel level) {
		ArrayList<Class<? extends Mob>> classes = new ArrayList<>();
		for (Mob mob : level.mobs) {
			classes.add(mob.getClass());
		}
		return classes;
	}

	private static int encounterRoleCount(
			List<MissionEncounterPlacement> encounters,
			MissionEncounterRole role) {
		int count = 0;
		for (MissionEncounterPlacement encounter : encounters) {
			if (encounter.role() == role) {
				count++;
			}
		}
		return count;
	}

	private static boolean encountersContainRole(
			List<MissionEncounterPlacement> encounters,
			MissionEncounterRole role) {
		return encounterRoleCount(encounters, role) > 0;
	}

	private static ExternalMissionLevel missionLevelWithHero() {
		Actor.clear();
		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		Dungeon.level = level;
		Hero hero = new Hero();
		hero.pos = level.entrance();
		Dungeon.hero = hero;
		Actor.add(hero);
		return level;
	}

	private static MissionFixturePlacement objectiveHighValuePlacement(ExternalMissionLevel level) {
		int cell = firstPassableNonTransitionCell(level);
		return new MissionFixturePlacement(
				1,
				MissionFixtureTag.OPTIONAL_OBJECTIVE,
				MissionFixtureIntent.SIDE_REWARD,
				MissionSectorRole.LOOT_BRANCH,
				false,
				true,
				cell,
				new int[] {cell},
				false,
				false,
				false,
				MissionFixtureRewardProfile.HIGH,
				MissionFixtureArchetype.DAMAGED_CONSOLE);
	}

	private static int firstPassableNonTransitionCell(ExternalMissionLevel level) {
		for (int cell = 0; cell < level.length(); cell++) {
			if (level.passable[cell] && cell != level.entrance() && cell != level.exit()) {
				return cell;
			}
		}
		throw new AssertionError("level has no passable fixture test cell");
	}

	private static void replaceFixturePlan(ExternalMissionLevel level, MissionFixturePlan fixturePlan) {
		try {
			Field field = ExternalMissionLevel.class.getDeclaredField("fixturePlan");
			field.setAccessible(true);
			field.set(level, fixturePlan);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	@SuppressWarnings("unchecked")
	private static int generatorStackSize() {
		try {
			Field generators = Random.class.getDeclaredField("generators");
			generators.setAccessible(true);
			return ((ArrayDeque<java.util.Random>) generators.get(null)).size();
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}
}
