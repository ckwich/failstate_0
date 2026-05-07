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
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MissionSwarmReleaseReportTest {

	@Test
	public void releasedReportExposesQueueAndTuningState() {
		MissionSwarmReleaseReport report = new MissionSwarmReleaseReport(
				3,
				1,
				2,
				1,
				8);

		assertEquals(3, report.pendingBefore());
		assertEquals(1, report.releasedReinforcements());
		assertEquals(2, report.pendingAfter());
		assertEquals(1, report.maxReinforcements());
		assertEquals(8, report.distanceLimit());
		assertEquals(MissionEncounterRole.ALERT_RELEASE, report.spawnRole());
		assertTrue(report.releasedAny());
		assertFalse(report.blocked());
	}

	@Test
	public void blockedReportKeepsPendingPressureVisible() {
		MissionSwarmReleaseReport report = new MissionSwarmReleaseReport(
				2,
				0,
				2,
				1,
				9999);

		assertFalse(report.releasedAny());
		assertTrue(report.blocked());
	}
}
