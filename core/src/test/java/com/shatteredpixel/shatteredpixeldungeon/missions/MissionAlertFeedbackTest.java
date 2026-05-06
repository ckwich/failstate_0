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

public class MissionAlertFeedbackTest {

	@Test
	public void quietReportHasNoVisibleFeedback() {
		MissionAlertState state = new MissionAlertState();

		MissionAlertFeedback feedback = MissionAlertFeedback.forReport(state.report());

		assertFalse(feedback.visible());
	}

	@Test
	public void crossedThresholdMapsToCurrentBandMessage() {
		MissionAlertState state = new MissionAlertState();

		state.apply(MissionAlertEvent.TURN_SPENT, 120);
		MissionAlertFeedback feedback = MissionAlertFeedback.forReport(state.report());

		assertTrue(feedback.visible());
		assertEquals("mission_alert_elevated", feedback.messageKey());
		assertEquals(MissionAlertFeedback.Severity.WARNING, feedback.severity());
	}

	@Test
	public void unchangedAlertTransitionHasNoVisibleFeedback() {
		MissionAlertState state = new MissionAlertState();

		state.apply(MissionAlertEvent.TURN_SPENT, 120);
		MissionAlertReport report = state.report();
		MissionAlertFeedback feedback = MissionAlertFeedback.forTransition(report, report);

		assertFalse(feedback.visible());
	}

	@Test
	public void criticalBandUsesCriticalSeverity() {
		MissionAlertState state = new MissionAlertState();

		state.apply(MissionAlertEvent.OBJECTIVE_PICKUP, 10);
		MissionAlertFeedback feedback = MissionAlertFeedback.forReport(state.report());

		assertTrue(feedback.visible());
		assertEquals("mission_alert_critical", feedback.messageKey());
		assertEquals(MissionAlertFeedback.Severity.CRITICAL, feedback.severity());
	}
}
