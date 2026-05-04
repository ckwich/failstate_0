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

import static org.junit.Assert.assertNull;

import org.junit.Test;

public class MissionFixtureRewardsTest {

	@Test
	public void searchResultsDoNotCreateCarriedSalvageItems() {
		MissionFixtureSearchResult revealed = new MissionFixtureSearchResult(
				MissionFixtureSearchOutcome.REVEALED,
				null,
				MissionFixtureInteractions.SEARCH_TIME,
				MissionFixtureRewardProfile.HIGH);
		MissionFixtureSearchResult alreadyRevealed = new MissionFixtureSearchResult(
				MissionFixtureSearchOutcome.ALREADY_REVEALED,
				null,
				0f,
				MissionFixtureRewardProfile.HIGH);
		MissionFixtureSearchResult missing = new MissionFixtureSearchResult(
				MissionFixtureSearchOutcome.NO_FIXTURE,
				null,
				0f,
				null);

		assertNull(MissionFixtureRewards.createSalvage(revealed));
		assertNull(MissionFixtureRewards.createSalvage(alreadyRevealed));
		assertNull(MissionFixtureRewards.createSalvage(missing));
	}
}
