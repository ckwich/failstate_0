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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class MissionSectorPlanTest {

	@Test
	public void linearRouteEmitsRequiredSectorsWithNonEmptyRooms() {
		TestRoom insertion = new TestRoom(true, false);
		TestRoom approach = new TestRoom(false, false);
		TestRoom objective = new TestRoom(false, false);
		TestRoom exfil = new TestRoom(false, true);
		connect(insertion, approach);
		connect(approach, objective);
		connect(objective, exfil);

		MissionSectorPlan plan = MissionSectorPlan.fromRooms(Arrays.asList(insertion, approach, objective, exfil));

		assertSame(insertion, plan.insertionRoom());
		assertSame(objective, plan.objectiveRoom());
		assertSame(exfil, plan.exfilRoom());
		assertEquals(Arrays.asList(insertion, approach, objective, exfil), plan.criticalPathRooms());
		assertEquals(4, plan.sectorCount());
		assertEquals(4, plan.criticalSectorCount());
		assertEquals(0, plan.optionalSectorCount());
		assertTrue(plan.hasSector(MissionSectorRole.INSERTION));
		assertTrue(plan.hasSector(MissionSectorRole.APPROACH));
		assertTrue(plan.hasSector(MissionSectorRole.OBJECTIVE));
		assertTrue(plan.hasSector(MissionSectorRole.EXFIL));
		for (MissionSector sector : plan.sectors()) {
			assertFalse(sector.rooms().isEmpty());
		}
	}

	@Test
	public void branchRoomOffApproachBecomesLootBranch() {
		TestRoom insertion = new TestRoom(true, false);
		TestRoom approach = new TestRoom(false, false);
		TestRoom objective = new TestRoom(false, false);
		TestRoom exfil = new TestRoom(false, true);
		TestRoom branch = new TestRoom(false, false);
		connect(insertion, approach);
		connect(approach, objective);
		connect(objective, exfil);
		connect(approach, branch);

		MissionSectorPlan plan = MissionSectorPlan.fromRooms(Arrays.asList(insertion, approach, objective, exfil, branch));

		MissionSector lootBranch = plan.requiredSector(MissionSectorRole.LOOT_BRANCH);
		assertEquals(Collections.singletonList(branch), lootBranch.rooms());
		assertFalse(lootBranch.critical());
		assertTrue(lootBranch.optional());
		assertEquals(1, plan.optionalSectorCount());
	}

	@Test
	public void requiredSectorsAreConnectedThroughCriticalPathRooms() {
		TestRoom insertion = new TestRoom(true, false);
		TestRoom approach = new TestRoom(false, false);
		TestRoom objective = new TestRoom(false, false);
		TestRoom exfil = new TestRoom(false, true);
		connect(insertion, approach);
		connect(approach, objective);
		connect(objective, exfil);

		MissionSectorPlan plan = MissionSectorPlan.fromRooms(Arrays.asList(insertion, approach, objective, exfil));
		List<Room> criticalPath = plan.criticalPathRooms();

		for (int i = 0; i < criticalPath.size() - 1; i++) {
			Room current = criticalPath.get(i);
			Room next = criticalPath.get(i + 1);
			assertTrue(current.connected.containsKey(next));
			assertTrue(next.connected.containsKey(current));
		}
	}

	@Test
	public void missingEntranceRejected() {
		TestRoom objective = new TestRoom(false, false);
		TestRoom exfil = new TestRoom(false, true);
		connect(objective, exfil);

		assertThrows(IllegalArgumentException.class, () ->
				MissionSectorPlan.fromRooms(Arrays.asList(objective, exfil)));
	}

	@Test
	public void missingExitRejected() {
		TestRoom insertion = new TestRoom(true, false);
		TestRoom objective = new TestRoom(false, false);
		connect(insertion, objective);

		assertThrows(IllegalArgumentException.class, () ->
				MissionSectorPlan.fromRooms(Arrays.asList(insertion, objective)));
	}

	@Test
	public void disconnectedExitRejected() {
		TestRoom insertion = new TestRoom(true, false);
		TestRoom objective = new TestRoom(false, false);
		TestRoom exfil = new TestRoom(false, true);
		connect(insertion, objective);

		assertThrows(IllegalArgumentException.class, () ->
				MissionSectorPlan.fromRooms(Arrays.asList(insertion, objective, exfil)));
	}

	@Test
	public void nullDoorConnectionsAreTraversableBeforePainting() {
		TestRoom insertion = new TestRoom(true, false);
		TestRoom approach = new TestRoom(false, false);
		TestRoom objective = new TestRoom(false, false);
		TestRoom exfil = new TestRoom(false, true);
		connectPrePaint(insertion, approach);
		connectPrePaint(approach, objective);
		connectPrePaint(objective, exfil);

		MissionSectorPlan plan = MissionSectorPlan.fromRooms(Arrays.asList(insertion, approach, objective, exfil));

		assertEquals(Arrays.asList(insertion, approach, objective, exfil), plan.criticalPathRooms());
		assertEquals(3, plan.requiredSector(MissionSectorRole.EXFIL).depthFromInsertion());
	}

	@Test
	public void lockedBlockedAndHiddenDoorsAreNotTraversed() {
		Room.Door.Type[] blockedTypes = {
				Room.Door.Type.LOCKED,
				Room.Door.Type.HIDDEN,
				Room.Door.Type.BARRICADE
		};

		for (Room.Door.Type blockedType : blockedTypes) {
			TestRoom insertion = new TestRoom(true, false);
			TestRoom approach = new TestRoom(false, false);
			TestRoom objective = new TestRoom(false, false);
			TestRoom exfil = new TestRoom(false, true);
			connect(insertion, approach);
			connect(approach, objective);
			connect(objective, exfil);
			connect(insertion, exfil, blockedType);

			MissionSectorPlan plan = MissionSectorPlan.fromRooms(Arrays.asList(insertion, approach, objective, exfil));

			assertEquals(Arrays.asList(insertion, approach, objective, exfil), plan.criticalPathRooms());
			assertEquals(3, plan.requiredSector(MissionSectorRole.EXFIL).depthFromInsertion());
		}
	}

	@Test
	public void returnedSectorAndRoomListsAreImmutable() {
		TestRoom insertion = new TestRoom(true, false);
		TestRoom objective = new TestRoom(false, false);
		TestRoom exfil = new TestRoom(false, true);
		connect(insertion, objective);
		connect(objective, exfil);

		MissionSectorPlan plan = MissionSectorPlan.fromRooms(Arrays.asList(insertion, objective, exfil));
		MissionSector insertionSector = plan.requiredSector(MissionSectorRole.INSERTION);

		assertThrows(UnsupportedOperationException.class, () -> plan.sectors().clear());
		assertThrows(UnsupportedOperationException.class, () -> plan.criticalPathRooms().clear());
		assertThrows(UnsupportedOperationException.class, () -> insertionSector.rooms().clear());
	}

	@Test
	public void sectorRejectsInvalidInputs() {
		TestRoom room = new TestRoom(true, false);

		assertThrows(NullPointerException.class, () ->
				new MissionSector(null, Collections.singletonList(room), true, false, 0));
		assertThrows(NullPointerException.class, () ->
				new MissionSector(MissionSectorRole.INSERTION, null, true, false, 0));
		assertThrows(IllegalArgumentException.class, () ->
				new MissionSector(MissionSectorRole.INSERTION, Collections.emptyList(), true, false, 0));
		assertThrows(NullPointerException.class, () ->
				new MissionSector(MissionSectorRole.INSERTION, Arrays.asList(room, null), true, false, 0));
		assertThrows(IllegalArgumentException.class, () ->
				new MissionSector(MissionSectorRole.INSERTION, Collections.singletonList(room), true, false, -1));
	}

	private static void connect(Room a, Room b) {
		connect(a, b, Room.Door.Type.REGULAR);
	}

	private static void connect(Room a, Room b, Room.Door.Type type) {
		Room.Door door = new Room.Door();
		door.type = type;
		a.connected.put(b, door);
		b.connected.put(a, door);
	}

	private static void connectPrePaint(Room a, Room b) {
		a.connected.put(b, null);
		b.connected.put(a, null);
	}

	private static class TestRoom extends Room {

		private final boolean entrance;
		private final boolean exit;

		private TestRoom(boolean entrance, boolean exit) {
			this.entrance = entrance;
			this.exit = exit;
		}

		@Override
		public boolean isEntrance() {
			return entrance;
		}

		@Override
		public boolean isExit() {
			return exit;
		}

		@Override
		public void paint(Level level) {
		}
	}
}
