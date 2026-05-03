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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.utils.Point;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class MissionFixturePlanTest {

	@Test
	public void plannerReservesCriticalAndOptionalFixturesWithoutMutatingMap() {
		TestLevel level = new TestLevel(9, 9);
		level.fillWalkable();
		TestRoom insertion = room(true, false, 0, 0, 2, 4);
		TestRoom approach = room(false, false, 2, 0, 4, 4);
		TestRoom objective = room(false, false, 4, 0, 6, 4);
		TestRoom exfil = room(false, true, 6, 0, 8, 4);
		TestRoom branch = room(false, false, 2, 4, 4, 8);
		connect(insertion, approach);
		connect(approach, objective);
		connect(objective, exfil);
		connect(approach, branch);
		MissionSectorPlan sectorPlan = MissionSectorPlan.fromRooms(
				Arrays.asList(insertion, approach, objective, exfil, branch));
		boolean[] originalPassable = level.passable.clone();
		boolean[] originalAvoid = level.avoid.clone();

		MissionFixturePlan plan = MissionFixturePlanner.plan(
				MissionProfiles.industrialWreckageFreighterSpine(),
				level,
				sectorPlan,
				cell(level, 1, 1),
				cell(level, 5, 2),
				cell(level, 7, 2));

		assertArrayEquals(originalPassable, level.passable);
		assertArrayEquals(originalAvoid, level.avoid);
		assertTrue(plan.placementCount() > 0);
		assertTrue(plan.criticalPathPlacementCount() > 0);
		assertTrue(plan.optionalPlacementCount() > 0);
		assertFalse(plan.hasOverlappingFootprints());
		assertTrue(plan.allSoftBlocksBypassVerified());
		assertTrue(plan.softBlockPlacementCount() > 0);
		assertTrue(plan.placementsForIntent(MissionFixtureIntent.PASS_BY).size() > 0);
		assertTrue(plan.placementsForIntent(MissionFixtureIntent.SIDE_REWARD).size() > 0);
		assertTrue(plan.placementsForSector(MissionSectorRole.LOOT_BRANCH).size() > 0);

		for (MissionFixturePlacement placement : plan.placements()) {
			assertNotNull(placement.tag());
			assertNotNull(placement.intent());
			assertNotNull(placement.sectorRole());
			assertNotNull(placement.rewardProfile());
			assertNotNull(placement.visibleArchetype());
			assertTrue(placement.anchorCell() >= 0);
			assertTrue(placement.anchorCell() < level.length());
			assertTrue(placement.footprintCells().length > 0);
			assertTrue(placement.bypassVerified() || !placement.bypassRequired());
			for (int cell : placement.footprintCells()) {
				assertTrue(cell >= 0);
				assertTrue(cell < level.length());
				assertTrue(plan.reservedCells().contains(cell));
			}
		}
	}

	@Test
	public void softBlockPlacementsAreRejectedWhenBypassFails() {
		TestLevel level = new TestLevel(5, 3);
		for (int x = 0; x < level.width(); x++) {
			level.passable[cell(level, x, 1)] = true;
		}
		TestRoom insertion = room(true, false, 0, 0, 1, 2);
		TestRoom corridor = room(false, false, 0, 0, 4, 2);
		TestRoom objective = room(false, false, 2, 0, 3, 2);
		TestRoom exfil = room(false, true, 3, 0, 4, 2);
		connect(insertion, corridor);
		connect(corridor, objective);
		connect(objective, exfil);
		MissionSectorPlan sectorPlan = MissionSectorPlan.fromRooms(
				Arrays.asList(insertion, corridor, objective, exfil));

		MissionFixturePlan plan = MissionFixturePlanner.plan(
				MissionProfiles.industrialWreckageFreighterSpine(),
				level,
				sectorPlan,
				cell(level, 0, 1),
				cell(level, 2, 1),
				cell(level, 4, 1));

		assertTrue(plan.placementCount() > 0);
		assertEquals(0, plan.softBlockPlacementCount());
		assertTrue(plan.allSoftBlocksBypassVerified());
	}

	@Test
	public void placementAndPlanCollectionsAreImmutable() {
		MissionFixturePlacement placement = new MissionFixturePlacement(
				1,
				MissionFixtureTag.LIGHT_SALVAGE,
				MissionFixtureIntent.PASS_BY,
				MissionSectorRole.APPROACH,
				true,
				false,
				3,
				new int[] {3},
				false,
				false,
				false,
				MissionFixtureRewardProfile.LOW,
				MissionFixtureArchetype.LOCKER);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));

		assertThrows(UnsupportedOperationException.class, () -> plan.placements().clear());
		assertThrows(UnsupportedOperationException.class, () -> plan.reservedCells().clear());

		int[] footprint = placement.footprintCells();
		footprint[0] = 99;

		assertEquals(3, placement.footprintCells()[0]);
	}

	@Test
	public void planDetectsOverlappingFootprints() {
		MissionFixturePlacement first = placement(1, 4);
		MissionFixturePlacement second = placement(2, 4);

		MissionFixturePlan plan = new MissionFixturePlan(Arrays.asList(first, second));

		assertTrue(plan.hasOverlappingFootprints());
		assertEquals(1, plan.reservedCells().size());
	}

	private static MissionFixturePlacement placement(int id, int cell) {
		return new MissionFixturePlacement(
				id,
				MissionFixtureTag.LIGHT_SALVAGE,
				MissionFixtureIntent.PASS_BY,
				MissionSectorRole.APPROACH,
				true,
				false,
				cell,
				new int[] {cell},
				false,
				false,
				false,
				MissionFixtureRewardProfile.LOW,
				MissionFixtureArchetype.LOCKER);
	}

	private static TestRoom room(boolean entrance, boolean exit, int left, int top, int right, int bottom) {
		TestRoom room = new TestRoom(entrance, exit);
		room.set(left, top, right, bottom);
		return room;
	}

	private static int cell(TestLevel level, int x, int y) {
		return x + y * level.width();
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

		private void fillWalkable() {
			Arrays.fill(passable, true);
		}

		@Override
		public int pointToCell(Point p) {
			return p.x + p.y * width();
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
