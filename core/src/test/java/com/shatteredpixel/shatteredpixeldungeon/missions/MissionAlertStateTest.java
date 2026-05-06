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
		assertEquals(4, state.alertValue());

		state.apply(MissionAlertEvent.MANUAL_WEAPON_FIRE);
		assertEquals(8, state.alertValue());

		state.apply(MissionAlertEvent.HIGH_VALUE_PICKUP);
		assertEquals(13, state.alertValue());

		state.apply(MissionAlertEvent.OBJECTIVE_PICKUP);
		assertEquals(21, state.alertValue());
	}

	@Test
	public void thresholdsReportEachCrossingExactlyOnce() {
		MissionAlertState state = new MissionAlertState();

		applyTimes(state, MissionAlertEvent.SEARCH_TICK, 8);
		assertEquals(24, state.alertValue());
		assertTrue(state.crossedThresholds().isEmpty());

		assertEquals(Collections.singletonList(25), state.apply(MissionAlertEvent.TURN_SPENT));
		assertEquals(Collections.singletonList(25), state.crossedThresholds());
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(state, MissionAlertEvent.OBJECTIVE_PICKUP, 2);
		assertEquals(Arrays.asList(50), state.apply(MissionAlertEvent.OBJECTIVE_PICKUP));
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(state, MissionAlertEvent.OBJECTIVE_PICKUP, 2);
		assertEquals(Arrays.asList(75), state.apply(MissionAlertEvent.OBJECTIVE_PICKUP));
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(state, MissionAlertEvent.OBJECTIVE_PICKUP, 2);
		assertEquals(Arrays.asList(100), state.apply(MissionAlertEvent.OBJECTIVE_PICKUP));
		assertEquals(Collections.emptyList(), state.apply(MissionAlertEvent.OBJECTIVE_PICKUP));
	}

	@Test
	public void alertStateStoresAndRestoresThroughBundle() {
		MissionAlertState state = new MissionAlertState();
		applyTimes(state, MissionAlertEvent.SEARCH_TICK, 8);
		state.apply(MissionAlertEvent.TURN_SPENT);
		applyTimes(state, MissionAlertEvent.OBJECTIVE_PICKUP, 3);
		state.apply(MissionAlertEvent.TURN_SPENT);

		Bundle bundle = new Bundle();
		state.storeInBundle(bundle);

		MissionAlertState restored = new MissionAlertState();
		restored.restoreFromBundle(bundle);

		assertEquals(50, restored.alertValue());
		assertEquals(Collections.emptyList(), restored.crossedThresholds());
		assertEquals(Collections.emptyList(), restored.apply(MissionAlertEvent.TURN_SPENT));

		applyTimes(restored, MissionAlertEvent.OBJECTIVE_PICKUP, 2);
		assertEquals(Collections.singletonList(75), restored.apply(MissionAlertEvent.OBJECTIVE_PICKUP));
	}

	private static void applyTimes(MissionAlertState state, MissionAlertEvent event, int times) {
		for (int i = 0; i < times; i++) {
			state.apply(event);
		}
	}
}
