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

package com.shatteredpixel.shatteredpixeldungeon.station;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionExtractionResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceLedger;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceType;
import com.watabou.utils.Bundle;

import java.util.List;

import org.junit.Test;

public class StationStateTest {

	@Test
	public void stationStartsWithZeroResourcesAndIncompleteProjects() {
		StationState station = new StationState();

		for (MissionResourceType type : MissionResourceType.values()) {
			assertEquals(0, station.resourceAmount(type));
		}
		for (StationProjectId id : StationProjectId.values()) {
			StationProject project = StationProject.definition(id);
			assertFalse(station.isProjectComplete(id));
			assertFalse(station.isUnlocked(project.unlockKey()));
		}
		assertTrue(station.isGearUnlocked(GearCatalog.MANUAL_PULSE_RIFLE));
		assertTrue(station.isGearUnlocked(GearCatalog.SHOULDER_TURRET));
		assertEquals(2, station.unlockedGearIds().size());
	}

	@Test
	public void stationGearUnlocksAreValidatedAndImmutable() {
		StationState station = new StationState();
		List<String> unlockedGearIds = station.unlockedGearIds();

		assertFalse(station.unlockGear(GearCatalog.MANUAL_PULSE_RIFLE));
		assertThrows(IllegalArgumentException.class, () -> station.unlockGear("gear.missing"));
		assertThrows(UnsupportedOperationException.class, () -> unlockedGearIds.clear());
	}

	@Test
	public void applyingExtractionLedgerIncreasesStationResources() {
		StationState station = new StationState();

		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(5, 3, 2),
				10,
				4));

		assertEquals(5, station.resourceAmount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(3, station.resourceAmount(MissionResourceType.CIRCUITRY));
		assertEquals(2, station.resourceAmount(MissionResourceType.BIOMASS));
	}

	@Test
	public void projectDefinitionsUsePrototypeCosts() {
		assertProject(
				StationProject.definition(StationProjectId.LIFE_SUPPORT),
				"life_support",
				4,
				2,
				1,
				0);
		assertProject(
				StationProject.definition(StationProjectId.ARMORY),
				"armory",
				3,
				3,
				0,
				1,
				StationProjectId.LIFE_SUPPORT);
		assertProject(
				StationProject.definition(StationProjectId.HANGAR),
				"hangar",
				6,
				4,
				0,
				2,
				StationProjectId.ARMORY);
	}

	@Test
	public void completingProjectConsumesResourcesAndSetsUnlockFlag() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(4, 2, 1),
				7,
				3));

		assertTrue(station.completeProject(StationProjectId.LIFE_SUPPORT));

		assertTrue(station.isProjectComplete(StationProjectId.LIFE_SUPPORT));
		assertTrue(station.isUnlocked("life_support"));
		assertEquals(0, station.resourceAmount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(0, station.resourceAmount(MissionResourceType.CIRCUITRY));
		assertEquals(0, station.resourceAmount(MissionResourceType.BIOMASS));
	}

	@Test
	public void startingTimedProjectConsumesResourcesAndCompletesAfterRequiredRuns() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(13, 9, 1),
				10,
				3));
		completeHangarPrerequisites(station);

		assertTrue(station.startProject(StationProjectId.HANGAR));

		assertFalse(station.isProjectComplete(StationProjectId.HANGAR));
		assertTrue(station.isProjectInProgress(StationProjectId.HANGAR));
		assertEquals(2, station.projectRunsRemaining(StationProjectId.HANGAR));
		assertEquals(0, station.resourceAmount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(0, station.resourceAmount(MissionResourceType.CIRCUITRY));

		station.advanceProjectsAfterRun();

		assertFalse(station.isProjectComplete(StationProjectId.HANGAR));
		assertTrue(station.isProjectInProgress(StationProjectId.HANGAR));
		assertEquals(1, station.projectRunsRemaining(StationProjectId.HANGAR));

		station.advanceProjectsAfterRun();

		assertTrue(station.isProjectComplete(StationProjectId.HANGAR));
		assertTrue(station.isUnlocked("hangar"));
		assertFalse(station.isProjectInProgress(StationProjectId.HANGAR));
		assertEquals(0, station.projectRunsRemaining(StationProjectId.HANGAR));
	}

	@Test
	public void stationStateStoresAndRestoresTimedProjectProgress() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(13, 9, 1),
				10,
				3));
		completeHangarPrerequisites(station);
		assertTrue(station.startProject(StationProjectId.HANGAR));
		station.advanceProjectsAfterRun();

		Bundle bundle = new Bundle();
		station.storeInBundle(bundle);

		StationState restored = new StationState();
		restored.restoreFromBundle(bundle);

		assertFalse(restored.isProjectComplete(StationProjectId.HANGAR));
		assertTrue(restored.isProjectInProgress(StationProjectId.HANGAR));
		assertEquals(1, restored.projectRunsRemaining(StationProjectId.HANGAR));

		restored.advanceProjectsAfterRun();

		assertTrue(restored.isProjectComplete(StationProjectId.HANGAR));
		assertTrue(restored.isUnlocked("hangar"));
	}

	@Test
	public void projectPrerequisitesGateStartUntilPreviousProjectComplete() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(10, 10, 2),
				22,
				5));

		assertFalse(station.prerequisitesMet(StationProjectId.ARMORY));
		assertFalse(station.canStartProject(StationProjectId.ARMORY));
		assertFalse(station.startProject(StationProjectId.ARMORY));

		assertTrue(station.completeProject(StationProjectId.LIFE_SUPPORT));

		assertTrue(station.prerequisitesMet(StationProjectId.ARMORY));
		assertTrue(station.startProject(StationProjectId.ARMORY));
		assertTrue(station.isProjectInProgress(StationProjectId.ARMORY));
	}

	@Test
	public void hangarRequiresArmoryCompletionNotJustConstructionStart() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(20, 20, 2),
				42,
				8));
		assertTrue(station.completeProject(StationProjectId.LIFE_SUPPORT));
		assertTrue(station.startProject(StationProjectId.ARMORY));

		assertFalse(station.prerequisitesMet(StationProjectId.HANGAR));
		assertFalse(station.startProject(StationProjectId.HANGAR));

		station.advanceProjectsAfterRun();

		assertTrue(station.isProjectComplete(StationProjectId.ARMORY));
		assertTrue(station.prerequisitesMet(StationProjectId.HANGAR));
		assertTrue(station.startProject(StationProjectId.HANGAR));
		assertTrue(station.isProjectInProgress(StationProjectId.HANGAR));
	}

	@Test
	public void completingProjectRejectsInsufficientResourcesWithoutMutation() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(3, 2, 1),
				6,
				2));

		assertFalse(station.completeProject(StationProjectId.LIFE_SUPPORT));

		assertFalse(station.isProjectComplete(StationProjectId.LIFE_SUPPORT));
		assertFalse(station.isUnlocked("life_support"));
		assertEquals(3, station.resourceAmount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(2, station.resourceAmount(MissionResourceType.CIRCUITRY));
		assertEquals(1, station.resourceAmount(MissionResourceType.BIOMASS));
	}

	@Test
	public void stationStateStoresAndRestoresThroughBundle() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(
				true,
				resources(10, 10, 2),
				22,
				5));
		assertTrue(station.completeProject(StationProjectId.LIFE_SUPPORT));

		Bundle bundle = new Bundle();
		station.storeInBundle(bundle);

		StationState restored = new StationState();
		restored.restoreFromBundle(bundle);

		assertTrue(restored.isProjectComplete(StationProjectId.LIFE_SUPPORT));
		assertTrue(restored.isUnlocked("life_support"));
		assertFalse(restored.isProjectComplete(StationProjectId.ARMORY));
		assertEquals(6, restored.resourceAmount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(8, restored.resourceAmount(MissionResourceType.CIRCUITRY));
		assertEquals(1, restored.resourceAmount(MissionResourceType.BIOMASS));
		assertTrue(restored.isGearUnlocked(GearCatalog.MANUAL_PULSE_RIFLE));
		assertTrue(restored.isGearUnlocked(GearCatalog.SHOULDER_TURRET));
		assertEquals(2, restored.unlockedGearIds().size());
	}

	private static MissionResourceLedger resources(int scrapAlloy, int circuitry, int biomass) {
		MissionResourceLedger resources = new MissionResourceLedger();
		resources.add(MissionResourceType.SCRAP_ALLOY, scrapAlloy);
		resources.add(MissionResourceType.CIRCUITRY, circuitry);
		resources.add(MissionResourceType.BIOMASS, biomass);
		return resources;
	}

	private static void completeHangarPrerequisites(StationState station) {
		assertTrue(station.completeProject(StationProjectId.LIFE_SUPPORT));
		assertTrue(station.startProject(StationProjectId.ARMORY));
		station.advanceProjectsAfterRun();
		assertTrue(station.isProjectComplete(StationProjectId.ARMORY));
	}

	private static void assertProject(
			StationProject project,
			String unlockKey,
			int scrapAlloy,
			int circuitry,
			int biomass,
			int buildRuns,
			StationProjectId... prerequisiteIds) {
		assertEquals(unlockKey, project.unlockKey());
		assertEquals(scrapAlloy, project.cost().amount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(circuitry, project.cost().amount(MissionResourceType.CIRCUITRY));
		assertEquals(biomass, project.cost().amount(MissionResourceType.BIOMASS));
		assertEquals(buildRuns, project.buildRuns());
		assertEquals(prerequisiteIds.length, project.prerequisites().size());
		for (int i = 0; i < prerequisiteIds.length; i++) {
			assertEquals(prerequisiteIds[i], project.prerequisites().get(i));
		}
	}
}
