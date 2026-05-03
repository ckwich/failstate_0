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

import org.junit.Test;

public class MissionFixtureSearchFeedbackTest {

	@Test
	public void progressReportsCompletedRemainingAndTotalTurns() {
		MissionFixtureSearchFeedback.Progress firstTick =
				MissionFixtureSearchFeedback.progress(3, 2);
		MissionFixtureSearchFeedback.Progress secondTick =
				MissionFixtureSearchFeedback.progress(3, 1);

		assertEquals(1, firstTick.completedTurns());
		assertEquals(2, firstTick.turnsRemaining());
		assertEquals(3, firstTick.totalTurns());
		assertEquals(2, secondTick.completedTurns());
		assertEquals(1, secondTick.turnsRemaining());
		assertEquals(3, secondTick.totalTurns());
	}

	@Test
	public void clampsProgressToValidTurnBounds() {
		MissionFixtureSearchFeedback.Progress beforeStart =
				MissionFixtureSearchFeedback.progress(3, 5);
		MissionFixtureSearchFeedback.Progress afterCompletion =
				MissionFixtureSearchFeedback.progress(3, -2);

		assertEquals(0, beforeStart.completedTurns());
		assertEquals(3, beforeStart.turnsRemaining());
		assertEquals(3, beforeStart.totalTurns());
		assertEquals(3, afterCompletion.completedTurns());
		assertEquals(0, afterCompletion.turnsRemaining());
		assertEquals(3, afterCompletion.totalTurns());
	}
}
