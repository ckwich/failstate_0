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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.TunnelRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class MissionLayoutReportTest {

	@Test
	public void handBuiltMapAndRoomsProduceExpectedCounts() {
		TestLevel level = new TestLevel(4, 3);
		level.passable[0] = true;
		level.passable[1] = true;
		level.passable[2] = true;
		level.passable[3] = true;
		level.passable[11] = true;
		level.avoid[4] = true;
		EmptyRoom insertion = new EntranceRoom();
		TunnelRoom connector = new TunnelRoom();
		EmptyRoom objective = new EmptyRoom();
		EmptyRoom exfil = new ExitRoom();
		connect(insertion, connector);
		connect(connector, objective);
		connect(objective, exfil);
		List<Room> rooms = Arrays.asList(insertion, connector, objective, exfil);
		MissionSectorPlan sectorPlan = MissionSectorPlan.fromRooms(rooms);
		MissionConnectivity.Result connectivity = MissionConnectivity.inspect(
				or(level.passable, level.avoid), level.width(), 0, 2, 3);

		MissionLayoutReport report = MissionLayoutReport.from(
				MissionProfiles.industrialWreckageFreighterSpine(),
				level,
				rooms,
				sectorPlan,
				connectivity,
				3);

		assertEquals("industrial_wreckage.freighter_spine", report.profileId());
		assertEquals(MissionSize.POC, report.missionSize());
		assertEquals(MissionRouteShape.BRANCHING, report.routeShape());
		assertEquals(3, report.generationAttempts());
		assertEquals(4, report.width());
		assertEquals(3, report.height());
		assertEquals(12, report.totalCells());
		assertEquals(6, report.walkableCells());
		assertEquals(5, report.reachableCells());
		assertEquals(4, report.roomCount());
		assertEquals(3, report.standardRoomCount());
		assertEquals(1, report.connectionRoomCount());
		assertEquals(4, report.sectorCount());
		assertEquals(4, report.criticalSectorCount());
		assertEquals(0, report.optionalSectorCount());
		assertEquals(3, report.criticalPathDistance());
		assertTrue(report.insertionReachable());
		assertTrue(report.objectiveReachable());
		assertTrue(report.exfilReachable());
		assertTrue(report.exfilReachableFromObjective());
		assertEquals(2, report.connectedComponentCount());
	}

	@Test
	public void unreachableCriticalPathReportsMaxDistance() {
		TestLevel level = new TestLevel(5, 1);
		level.passable[0] = true;
		level.passable[1] = true;
		level.passable[2] = true;
		level.passable[4] = true;
		EmptyRoom insertion = new EntranceRoom();
		EmptyRoom objective = new EmptyRoom();
		EmptyRoom exfil = new ExitRoom();
		connect(insertion, objective);
		connect(objective, exfil);
		List<Room> rooms = Arrays.asList(insertion, objective, exfil);
		MissionSectorPlan sectorPlan = MissionSectorPlan.fromRooms(rooms);
		MissionConnectivity.Result connectivity = MissionConnectivity.inspect(
				or(level.passable, level.avoid), level.width(), 0, 4, 2);

		MissionLayoutReport report = MissionLayoutReport.from(
				MissionProfiles.industrialWreckageFreighterSpine(),
				level,
				rooms,
				sectorPlan,
				connectivity,
				1);

		assertEquals(Integer.MAX_VALUE, report.criticalPathDistance());
		assertFalse(report.objectiveReachable());
		assertTrue(report.exfilReachable());
		assertFalse(report.exfilReachableFromObjective());
	}

	@Test
	public void rejectsNullFactoryInputsAndNonPositiveAttempts() {
		TestLevel level = new TestLevel(3, 1);
		level.passable[0] = true;
		level.passable[1] = true;
		level.passable[2] = true;
		EmptyRoom insertion = new EntranceRoom();
		EmptyRoom objective = new EmptyRoom();
		EmptyRoom exfil = new ExitRoom();
		connect(insertion, objective);
		connect(objective, exfil);
		List<Room> rooms = Arrays.asList(insertion, objective, exfil);
		MissionSectorPlan sectorPlan = MissionSectorPlan.fromRooms(rooms);
		MissionConnectivity.Result connectivity = MissionConnectivity.inspect(
				or(level.passable, level.avoid), level.width(), 0, 1, 2);
		MissionProfile profile = MissionProfiles.industrialWreckageFreighterSpine();

		assertThrows(NullPointerException.class, () ->
				MissionLayoutReport.from(null, level, rooms, sectorPlan, connectivity, 1));
		assertThrows(NullPointerException.class, () ->
				MissionLayoutReport.from(profile, null, rooms, sectorPlan, connectivity, 1));
		assertThrows(NullPointerException.class, () ->
				MissionLayoutReport.from(profile, level, null, sectorPlan, connectivity, 1));
		assertThrows(NullPointerException.class, () ->
				MissionLayoutReport.from(profile, level, rooms, null, connectivity, 1));
		assertThrows(NullPointerException.class, () ->
				MissionLayoutReport.from(profile, level, rooms, sectorPlan, null, 1));
		assertThrows(IllegalArgumentException.class, () ->
				MissionLayoutReport.from(profile, level, rooms, sectorPlan, connectivity, 0));
	}

	private static boolean[] or(boolean[] a, boolean[] b) {
		boolean[] result = new boolean[a.length];
		for (int i = 0; i < result.length; i++) {
			result[i] = a[i] || b[i];
		}
		return result;
	}

	private static void connect(Room a, Room b) {
		Room.Door door = new Room.Door();
		door.type = Room.Door.Type.REGULAR;
		a.connected.put(b, door);
		b.connected.put(a, door);
	}

	private static class TestLevel extends Level {

		private TestLevel(int width, int height) {
			this.width = width;
			this.height = height;
			this.length = width * height;
			this.passable = new boolean[length];
			this.avoid = new boolean[length];
		}

		@Override
		protected boolean build() {
			return true;
		}

		@Override
		protected void createMobs() {
		}

		@Override
		protected void createItems() {
		}
	}

	private static class EntranceRoom extends EmptyRoom {

		@Override
		public boolean isEntrance() {
			return true;
		}
	}

	private static class ExitRoom extends EmptyRoom {

		@Override
		public boolean isExit() {
			return true;
		}
	}
}
