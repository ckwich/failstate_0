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

package com.shatteredpixel.shatteredpixeldungeon.missions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.operators.OperatorProfiles;
import com.shatteredpixel.shatteredpixeldungeon.station.StationProjectId;
import com.shatteredpixel.shatteredpixeldungeon.station.StationState;

import org.junit.Test;

public class MissionPlayableReportTest {

	@Test
	public void lockedStationReportShowsOperatorButNoExternalMissions() {
		MissionPlayableReport report = MissionPlayableReport.from(
				new StationState(),
				OperatorProfiles.starter());

		assertEquals("operator.marine", report.operatorId());
		assertEquals("tutorial.marine.first_room_cache", report.tutorialLoadoutCacheId());
		assertTrue(report.tutorialLoadoutItemIds().contains("weapon.manual_pulse_rifle"));
		assertTrue(report.tutorialLoadoutItemIds().contains("gear.shoulder_turret"));
		assertFalse(report.externalMissionsUnlocked());
		assertEquals(0, report.availableMissionCount());
		assertTrue(report.availableMissionIds().isEmpty());
		assertEquals(0, report.resourceMissionCount(MissionResourceType.SCRAP_ALLOY));
		assertFalse(report.hasResourceOption(MissionResourceType.SCRAP_ALLOY));
	}

	@Test
	public void completedHangarReportShowsAvailableMissionAndResourceOptions() {
		StationState station = new StationState();
		completeHangar(station);

		MissionPlayableReport report = MissionPlayableReport.from(
				station,
				OperatorProfiles.starter());

		assertTrue(report.externalMissionsUnlocked());
		assertEquals(MissionProfiles.all().size(), report.availableMissionCount());
		assertTrue(report.availableMissionIds().contains("industrial_wreckage.freighter_spine"));
		assertTrue(report.availableMissionIds().contains("emergency_power_relay.signal_array"));
		assertTrue(report.availableMissionIds().contains("quarantine_med_bay_fragment.bio_stores"));
		assertTrue(report.hasResourceOption(MissionResourceType.SCRAP_ALLOY));
		assertTrue(report.hasResourceOption(MissionResourceType.CIRCUITRY));
		assertTrue(report.hasResourceOption(MissionResourceType.BIOMASS));
		assertEquals(3, report.resourceMissionCount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(2, report.resourceMissionCount(MissionResourceType.CIRCUITRY));
		assertEquals(1, report.resourceMissionCount(MissionResourceType.BIOMASS));
	}

	@Test
	public void reportCollectionsCannotBeMutated() {
		StationState station = new StationState();
		completeHangar(station);
		MissionPlayableReport report = MissionPlayableReport.from(
				station,
				OperatorProfiles.starter());

		assertThrows(UnsupportedOperationException.class, () ->
				report.availableMissionIds().clear());
		assertThrows(UnsupportedOperationException.class, () ->
				report.tutorialLoadoutItemIds().add("gear.extra"));
	}

	private static void completeHangar(StationState station) {
		station.applyExtractionResult(new MissionExtractionResult(true, resources(13, 9, 1), 0, 0));
		assertTrue(station.completeProject(StationProjectId.LIFE_SUPPORT));
		assertTrue(station.startProject(StationProjectId.ARMORY));
		station.advanceProjectsAfterRun();
		assertTrue(station.startProject(StationProjectId.HANGAR));
		station.advanceProjectsAfterRun();
		station.advanceProjectsAfterRun();
		assertTrue(station.isProjectComplete(StationProjectId.HANGAR));
	}

	private static MissionResourceLedger resources(int scrapAlloy, int circuitry, int biomass) {
		MissionResourceLedger resources = new MissionResourceLedger();
		resources.add(MissionResourceType.SCRAP_ALLOY, scrapAlloy);
		resources.add(MissionResourceType.CIRCUITRY, circuitry);
		resources.add(MissionResourceType.BIOMASS, biomass);
		return resources;
	}
}
