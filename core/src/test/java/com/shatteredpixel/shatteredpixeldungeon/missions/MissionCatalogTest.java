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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.station.StationProjectId;
import com.shatteredpixel.shatteredpixeldungeon.station.StationState;

import java.util.List;

import org.junit.Test;

public class MissionCatalogTest {

	@Test
	public void externalMissionOptionsRequireCompletedHangar() {
		StationState station = new StationState();

		assertTrue(MissionCatalog.availableFor(station).isEmpty());
		completeHangar(station);

		assertEquals(MissionProfiles.all(), MissionCatalog.availableFor(station));
	}

	@Test
	public void externalMissionOptionsCannotBeMutatedThroughCatalog() {
		StationState station = new StationState();
		completeHangar(station);

		List<MissionProfile> available = MissionCatalog.availableFor(station);

		assertThrows(UnsupportedOperationException.class, available::clear);
	}

	@Test
	public void resourceFilterMatchesPrimaryAndSecondaryMissionBiases() {
		List<MissionProfile> scrapMissions = MissionCatalog.forResource(MissionResourceType.SCRAP_ALLOY);
		List<MissionProfile> circuitryMissions = MissionCatalog.forResource(MissionResourceType.CIRCUITRY);
		List<MissionProfile> biomassMissions = MissionCatalog.forResource(MissionResourceType.BIOMASS);

		assertTrue(scrapMissions.contains(MissionProfiles.industrialWreckageFreighterSpine()));
		assertTrue(scrapMissions.contains(MissionProfiles.emergencyPowerRelaySignalArray()));
		assertTrue(circuitryMissions.contains(MissionProfiles.industrialWreckageFreighterSpine()));
		assertTrue(circuitryMissions.contains(MissionProfiles.emergencyPowerRelaySignalArray()));
		assertEquals(1, biomassMissions.size());
		assertSame(MissionProfiles.quarantineMedBayFragment(), biomassMissions.get(0));
	}

	@Test
	public void resourceFilterReturnsImmutableOptions() {
		List<MissionProfile> biomassMissions = MissionCatalog.forResource(MissionResourceType.BIOMASS);

		assertThrows(UnsupportedOperationException.class, () ->
				biomassMissions.add(MissionProfiles.industrialWreckageFreighterSpine()));
	}

	@Test
	public void profileSupportsResourceUsesAuthoredRewardBiases() {
		MissionProfile bioProfile = MissionProfiles.quarantineMedBayFragment();

		assertTrue(MissionCatalog.supportsResource(bioProfile, MissionResourceType.BIOMASS));
		assertTrue(MissionCatalog.supportsResource(bioProfile, MissionResourceType.SCRAP_ALLOY));
		assertFalse(MissionCatalog.supportsResource(bioProfile, MissionResourceType.CIRCUITRY));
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
