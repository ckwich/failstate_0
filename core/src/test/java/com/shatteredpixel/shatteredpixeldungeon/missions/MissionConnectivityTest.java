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

import org.junit.Test;

public class MissionConnectivityTest {

	@Test
	public void fullyWalkableMapConnectsObjectiveAndExfil() {
		boolean[] walkable = {
				true, true, true,
				true, true, true,
				true, true, true
		};

		MissionConnectivity.Result result = MissionConnectivity.inspect(walkable, 3, 0, 4, 8);

		assertTrue(result.valid);
		assertTrue(result.objectiveReachable);
		assertTrue(result.exfilReachable);
		assertTrue(result.exfilReachableFromObjective);
		assertEquals(9, result.reachableCells);
		assertEquals(2, result.insertionToObjectiveDistance);
		assertEquals(4, result.insertionToExfilDistance);
		assertEquals(2, result.objectiveToExfilDistance);
	}

	@Test
	public void blockedMapReportsUnreachableObjective() {
		boolean[] walkable = {
				true, false, true,
				true, false, true,
				true, false, true
		};

		MissionConnectivity.Result result = MissionConnectivity.inspect(walkable, 3, 0, 2, 6);

		assertFalse(result.valid);
		assertFalse(result.objectiveReachable);
		assertTrue(result.exfilReachable);
		assertFalse(result.exfilReachableFromObjective);
		assertEquals(3, result.reachableCells);
		assertEquals(Integer.MAX_VALUE, result.insertionToObjectiveDistance);
		assertEquals(2, result.insertionToExfilDistance);
		assertEquals(Integer.MAX_VALUE, result.objectiveToExfilDistance);
	}

	@Test
	public void objectiveMustBeAbleToReachExfil() {
		boolean[] walkable = {
				true, true, true, false, true
		};

		MissionConnectivity.Result result = MissionConnectivity.inspect(walkable, 5, 0, 4, 2);

		assertFalse(result.valid);
		assertFalse(result.objectiveReachable);
		assertTrue(result.exfilReachable);
		assertFalse(result.exfilReachableFromObjective);
		assertEquals(3, result.reachableCells);
		assertEquals(Integer.MAX_VALUE, result.insertionToObjectiveDistance);
		assertEquals(2, result.insertionToExfilDistance);
		assertEquals(Integer.MAX_VALUE, result.objectiveToExfilDistance);
	}

	@Test
	public void rejectsOutOfRangeExfil() {
		boolean[] walkable = {
				true, true, true,
				true, true, true,
				true, true, true
		};

		assertThrows(IllegalArgumentException.class, () ->
				MissionConnectivity.inspect(walkable, 3, 0, 4, 9));
	}

	@Test
	public void rejectsNullMap() {
		assertThrows(IllegalArgumentException.class, () ->
				MissionConnectivity.inspect(null, 3, 0, 1, 2));
	}

	@Test
	public void rejectsNonPositiveWidth() {
		assertThrows(IllegalArgumentException.class, () ->
				MissionConnectivity.inspect(new boolean[] {true}, 0, 0, 0, 0));
	}

	@Test
	public void rejectsMapLengthNotDivisibleByWidth() {
		assertThrows(IllegalArgumentException.class, () ->
				MissionConnectivity.inspect(new boolean[] {true, true, true, true, true}, 3, 0, 1, 2));
	}

	@Test
	public void blockedInsertionCannotReachAnything() {
		boolean[] walkable = {
				false, true, true,
				true, true, true,
				true, true, true
		};

		MissionConnectivity.Result result = MissionConnectivity.inspect(walkable, 3, 0, 1, 3);

		assertFalse(result.valid);
		assertFalse(result.objectiveReachable);
		assertFalse(result.exfilReachable);
		assertTrue(result.exfilReachableFromObjective);
		assertEquals(0, result.reachableCells);
		assertEquals(Integer.MAX_VALUE, result.insertionToObjectiveDistance);
		assertEquals(Integer.MAX_VALUE, result.insertionToExfilDistance);
		assertEquals(2, result.objectiveToExfilDistance);
	}

	@Test
	public void diagonalContactDoesNotConnectCells() {
		boolean[] walkable = {
				true, false, false,
				false, true, false,
				false, false, true
		};

		MissionConnectivity.Result result = MissionConnectivity.inspect(walkable, 3, 0, 4, 8);

		assertFalse(result.valid);
		assertFalse(result.objectiveReachable);
		assertFalse(result.exfilReachable);
		assertFalse(result.exfilReachableFromObjective);
		assertEquals(1, result.reachableCells);
		assertEquals(Integer.MAX_VALUE, result.insertionToObjectiveDistance);
		assertEquals(Integer.MAX_VALUE, result.insertionToExfilDistance);
		assertEquals(Integer.MAX_VALUE, result.objectiveToExfilDistance);
	}
}
