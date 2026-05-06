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
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

import com.watabou.utils.Bundle;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class MissionAlertStateTest {

	@Test
	public void alertEventsAddExpectedPressure() {
		MissionAlertState state = new MissionAlertState();

		assertEquals(0, state.alertValue());

		state.apply(MissionAlertEvent.TURN_SPENT);
		assertEquals(1, state.alertValue());

		state.apply(MissionAlertEvent.SEARCH_TICK);
		assertEquals(11, state.alertValue());

		state.apply(MissionAlertEvent.MANUAL_WEAPON_FIRE);
		assertEquals(31, state.alertValue());

		state.apply(MissionAlertEvent.HIGH_VALUE_PICKUP);
		assertEquals(61, state.alertValue());

		state.apply(MissionAlertEvent.OBJECTIVE_PICKUP);
		assertEquals(111, state.alertValue());
	}

	@Test
	public void alertSwarmTuningTreatsTurnsAsBackgroundPressure() {
		MissionAlertTuning tuning = MissionAlertTuning.forProfile(
				MissionProfiles.industrialWreckageFreighterSpine());

		assertArrayEquals(new int[] {120, 240, 360, 480}, tuning.thresholds());
		assertEquals(1, tuning.eventPressure(MissionAlertEvent.TURN_SPENT));
		assertEquals(10, tuning.eventPressure(MissionAlertEvent.SEARCH_TICK));
		assertEquals(20, tuning.eventPressure(MissionAlertEvent.MANUAL_WEAPON_FIRE));
		assertEquals(30, tuning.eventPressure(MissionAlertEvent.HIGH_VALUE_PICKUP));
		assertEquals(50, tuning.eventPressure(MissionAlertEvent.OBJECTIVE_PICKUP));
		assertTrue(
				tuning.eventPressure(MissionAlertEvent.TURN_SPENT)
						< tuning.eventPressure(MissionAlertEvent.SEARCH_TICK));
	}

	@Test
	public void alertSwarmTuningUsesSimulatedScaleThresholds() {
		MissionAlertTuning standard = MissionAlertTuning.forPressureModel(
				MissionPressureModel.ALERT_SWARM,
				MissionSize.STANDARD);
		MissionAlertTuning large = MissionAlertTuning.forPressureModel(
				MissionPressureModel.ALERT_SWARM,
				MissionSize.LARGE);

		assertArrayEquals(new int[] {800, 1600, 2400, 3000}, standard.thresholds());
		assertArrayEquals(new int[] {1200, 2600, 3800, 5000}, large.thresholds());
	}

	@Test
	public void thresholdsReportEachCrossingExactlyOnce() {
		MissionAlertState state = new MissionAlertState();

		applyTimes(state, MissionAlertEvent.TURN_SPENT, 119);
		assertEquals(119, state.alertValue());
		assertTrue(state.crossedThresholds().isEmpty());

		assertEquals(Collections.singletonList(120), state.apply(MissionAlertEvent.TURN_SPENT));
		assertEquals(Collections.singletonList(120), state.crossedThresholds());
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(state, MissionAlertEvent.OBJECTIVE_PICKUP, 2);
		assertEquals(Arrays.asList(240), state.apply(MissionAlertEvent.MANUAL_WEAPON_FIRE));
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(state, MissionAlertEvent.HIGH_VALUE_PICKUP, 3);
		assertEquals(Arrays.asList(360), state.apply(MissionAlertEvent.HIGH_VALUE_PICKUP));
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(state, MissionAlertEvent.OBJECTIVE_PICKUP, 2);
		assertEquals(Arrays.asList(480), state.apply(MissionAlertEvent.MANUAL_WEAPON_FIRE));
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.OBJECTIVE_PICKUP));
	}

	@Test
	public void alertStateStoresAndRestoresThroughBundle() {
		MissionAlertState state = new MissionAlertState();
		applyTimes(state, MissionAlertEvent.OBJECTIVE_PICKUP, 5);

		Bundle bundle = new Bundle();
		state.storeInBundle(bundle);

		MissionAlertState restored = new MissionAlertState();
		restored.restoreFromBundle(bundle);

		assertEquals(250, restored.alertValue());
		assertEquals(Collections.emptyList(), restored.crossedThresholds());
		assertEquals(Collections.emptyList(), restored.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(restored, MissionAlertEvent.OBJECTIVE_PICKUP, 2);
		assertEquals(Collections.singletonList(360), restored.apply(MissionAlertEvent.MANUAL_WEAPON_FIRE));
	}

	private static void applyTimes(MissionAlertState state, MissionAlertEvent event, int times) {
		for (int i = 0; i < times; i++) {
			state.apply(event);
		}
	}
}
