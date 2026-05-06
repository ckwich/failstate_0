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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevel;
import com.shatteredpixel.shatteredpixeldungeon.station.StationState;
import com.watabou.noosa.Game;

import org.junit.BeforeClass;
import org.junit.Test;

public class MissionPrototypeLoopTest {

	@BeforeClass
	public static void setUpGameVersion() {
		Game.version = "test";
		Game.versionCode = ShatteredPixelDungeon.v3_3_0;
	}

	@Test
	public void prototypeLoopComposesMissionExtractionAndStationResources() {
		Dungeon.seed = 1123581321L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;
		MissionPrototypeLoop loop = new MissionPrototypeLoop();

		ExternalMissionLevel level = loop.createMission();

		assertNotNull(level);
		assertTrue(level.missionFixturePlan().placementCount() > 0);

		MissionFixtureSearchResult searchResult = loop.searchFirstAvailableFixture(level);

		assertEquals(MissionFixtureSearchOutcome.REVEALED, searchResult.outcome());
		assertEquals(1, searchResult.newlyRevealedEntries().size());
		assertTrue(level.missionAlertState().alertValue() > 0);
		assertTrue(level.missionAlertState().crossedThresholds().isEmpty());
		MissionSalvageEntry entry = searchResult.newlyRevealedEntries().get(0);

		MissionCargoResult cargoResult = loop.takeFirstRevealedEntry(level, searchResult);

		assertEquals(MissionCargoResult.ADDED, cargoResult);
		assertTrue(level.missionCargo().contains(entry.id()));
		assertEquals(1, level.missionCargo().entries().size());

		MissionExtractionResult extractionResult = loop.extract(level);

		assertTrue(extractionResult.success());
		assertFalse(extractionResult.resources().isEmpty());
		assertEquals(1, extractionResult.cargoEntries());
		assertTrue(level.missionCargo().entries().isEmpty());

		StationState station = loop.applyToNewStation(extractionResult);

		for (MissionResourceType type : MissionResourceType.values()) {
			assertEquals(
					extractionResult.resources().amount(type),
					station.resourceAmount(type));
		}
	}
}
