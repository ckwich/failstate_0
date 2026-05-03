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

import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.BArray;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;

public final class MissionLayoutReport {

	private final String profileId;
	private final MissionSize missionSize;
	private final MissionRouteShape routeShape;
	private final int generationAttempts;
	private final int width;
	private final int height;
	private final int totalCells;
	private final int walkableCells;
	private final int reachableCells;
	private final int roomCount;
	private final int standardRoomCount;
	private final int connectionRoomCount;
	private final int sectorCount;
	private final int criticalSectorCount;
	private final int optionalSectorCount;
	private final int criticalPathDistance;
	private final boolean insertionReachable;
	private final boolean objectiveReachable;
	private final boolean exfilReachable;
	private final boolean exfilReachableFromObjective;
	private final int connectedComponentCount;
	private final int fixtureCount;
	private final int criticalPathFixtureCount;
	private final int optionalFixtureCount;
	private final int softBlockFixtureCount;
	private final int bypassVerifiedSoftBlockCount;
	private final int fixtureReservedCellCount;
	private final int fixtureOverlapCount;
	private final int hiddenHighValueCriticalPathFixtureCount;
	private final int hiddenHighValueOptionalFixtureCount;

	private MissionLayoutReport(
			String profileId,
			MissionSize missionSize,
			MissionRouteShape routeShape,
			int generationAttempts,
			int width,
			int height,
			int totalCells,
			int walkableCells,
			int reachableCells,
			int roomCount,
			int standardRoomCount,
			int connectionRoomCount,
			int sectorCount,
			int criticalSectorCount,
			int optionalSectorCount,
			int criticalPathDistance,
			boolean insertionReachable,
			boolean objectiveReachable,
			boolean exfilReachable,
			boolean exfilReachableFromObjective,
			int connectedComponentCount,
			int fixtureCount,
			int criticalPathFixtureCount,
			int optionalFixtureCount,
			int softBlockFixtureCount,
			int bypassVerifiedSoftBlockCount,
			int fixtureReservedCellCount,
			int fixtureOverlapCount,
			int hiddenHighValueCriticalPathFixtureCount,
			int hiddenHighValueOptionalFixtureCount) {
		this.profileId = profileId;
		this.missionSize = missionSize;
		this.routeShape = routeShape;
		this.generationAttempts = generationAttempts;
		this.width = width;
		this.height = height;
		this.totalCells = totalCells;
		this.walkableCells = walkableCells;
		this.reachableCells = reachableCells;
		this.roomCount = roomCount;
		this.standardRoomCount = standardRoomCount;
		this.connectionRoomCount = connectionRoomCount;
		this.sectorCount = sectorCount;
		this.criticalSectorCount = criticalSectorCount;
		this.optionalSectorCount = optionalSectorCount;
		this.criticalPathDistance = criticalPathDistance;
		this.insertionReachable = insertionReachable;
		this.objectiveReachable = objectiveReachable;
		this.exfilReachable = exfilReachable;
		this.exfilReachableFromObjective = exfilReachableFromObjective;
		this.connectedComponentCount = connectedComponentCount;
		this.fixtureCount = fixtureCount;
		this.criticalPathFixtureCount = criticalPathFixtureCount;
		this.optionalFixtureCount = optionalFixtureCount;
		this.softBlockFixtureCount = softBlockFixtureCount;
		this.bypassVerifiedSoftBlockCount = bypassVerifiedSoftBlockCount;
		this.fixtureReservedCellCount = fixtureReservedCellCount;
		this.fixtureOverlapCount = fixtureOverlapCount;
		this.hiddenHighValueCriticalPathFixtureCount = hiddenHighValueCriticalPathFixtureCount;
		this.hiddenHighValueOptionalFixtureCount = hiddenHighValueOptionalFixtureCount;
	}

	public static MissionLayoutReport from(
			MissionProfile profile,
			Level level,
			List<Room> rooms,
			MissionSectorPlan sectorPlan,
			MissionConnectivity.Result connectivity,
			int generationAttempts) {
		return from(profile, level, rooms, sectorPlan, connectivity, generationAttempts, null);
	}

	public static MissionLayoutReport from(
			MissionProfile profile,
			Level level,
			List<Room> rooms,
			MissionSectorPlan sectorPlan,
			MissionConnectivity.Result connectivity,
			int generationAttempts,
			MissionFixturePlan fixturePlan) {
		Objects.requireNonNull(profile, "profile");
		Objects.requireNonNull(level, "level");
		Objects.requireNonNull(rooms, "rooms");
		Objects.requireNonNull(sectorPlan, "sectorPlan");
		Objects.requireNonNull(connectivity, "connectivity");
		if (generationAttempts <= 0) {
			throw new IllegalArgumentException("generationAttempts must be positive");
		}
		validateDimensions(level);

		boolean[] walkable = BArray.or(level.passable, level.avoid, null);
		int standardRooms = 0;
		int connectionRooms = 0;
		for (Room room : rooms) {
			Objects.requireNonNull(room, "rooms must not contain null");
			if (room instanceof StandardRoom) {
				standardRooms++;
			}
			if (room instanceof ConnectionRoom) {
				connectionRooms++;
			}
		}

		return new MissionLayoutReport(
				profile.id(),
				profile.missionSize(),
				profile.routeShape(),
				generationAttempts,
				level.width(),
				level.height(),
				level.length(),
				countTrue(walkable),
				connectivity.reachableCells,
				rooms.size(),
				standardRooms,
				connectionRooms,
				sectorPlan.sectorCount(),
				sectorPlan.criticalSectorCount(),
				sectorPlan.optionalSectorCount(),
				criticalPathDistance(connectivity),
				connectivity.reachableCells > 0,
				connectivity.objectiveReachable,
				connectivity.exfilReachable,
				connectivity.exfilReachableFromObjective,
				connectedComponentCount(walkable, level.width()),
				fixtureCount(fixturePlan),
				criticalPathFixtureCount(fixturePlan),
				optionalFixtureCount(fixturePlan),
				softBlockFixtureCount(fixturePlan),
				bypassVerifiedSoftBlockCount(fixturePlan),
				fixtureReservedCellCount(fixturePlan),
				fixtureOverlapCount(fixturePlan),
				hiddenHighValueCriticalPathFixtureCount(fixturePlan),
				hiddenHighValueOptionalFixtureCount(fixturePlan));
	}

	public String profileId() {
		return profileId;
	}

	public MissionSize missionSize() {
		return missionSize;
	}

	public MissionRouteShape routeShape() {
		return routeShape;
	}

	public int generationAttempts() {
		return generationAttempts;
	}

	public int width() {
		return width;
	}

	public int height() {
		return height;
	}

	public int totalCells() {
		return totalCells;
	}

	public int walkableCells() {
		return walkableCells;
	}

	public int reachableCells() {
		return reachableCells;
	}

	public int roomCount() {
		return roomCount;
	}

	public int standardRoomCount() {
		return standardRoomCount;
	}

	public int connectionRoomCount() {
		return connectionRoomCount;
	}

	public int sectorCount() {
		return sectorCount;
	}

	public int criticalSectorCount() {
		return criticalSectorCount;
	}

	public int optionalSectorCount() {
		return optionalSectorCount;
	}

	public int criticalPathDistance() {
		return criticalPathDistance;
	}

	public boolean insertionReachable() {
		return insertionReachable;
	}

	public boolean objectiveReachable() {
		return objectiveReachable;
	}

	public boolean exfilReachable() {
		return exfilReachable;
	}

	public boolean exfilReachableFromObjective() {
		return exfilReachableFromObjective;
	}

	public int connectedComponentCount() {
		return connectedComponentCount;
	}

	public int fixtureCount() {
		return fixtureCount;
	}

	public int criticalPathFixtureCount() {
		return criticalPathFixtureCount;
	}

	public int optionalFixtureCount() {
		return optionalFixtureCount;
	}

	public int softBlockFixtureCount() {
		return softBlockFixtureCount;
	}

	public int bypassVerifiedSoftBlockCount() {
		return bypassVerifiedSoftBlockCount;
	}

	public int fixtureReservedCellCount() {
		return fixtureReservedCellCount;
	}

	public int fixtureOverlapCount() {
		return fixtureOverlapCount;
	}

	public int hiddenHighValueCriticalPathFixtureCount() {
		return hiddenHighValueCriticalPathFixtureCount;
	}

	public int hiddenHighValueOptionalFixtureCount() {
		return hiddenHighValueOptionalFixtureCount;
	}

	private static void validateDimensions(Level level) {
		int width = level.width();
		int height = level.height();
		int length = level.length();
		if (width <= 0 || height <= 0 || length <= 0) {
			throw new IllegalArgumentException("level dimensions must be positive");
		}
		if (width * height != length) {
			throw new IllegalArgumentException("level dimensions must match length");
		}
		if (level.passable == null || level.avoid == null) {
			throw new IllegalArgumentException("level passable and avoid maps must not be null");
		}
		if (level.passable.length != length || level.avoid.length != length) {
			throw new IllegalArgumentException("level flag maps must match length");
		}
	}

	private static int countTrue(boolean[] values) {
		int count = 0;
		for (boolean value : values) {
			if (value) {
				count++;
			}
		}
		return count;
	}

	private static int criticalPathDistance(MissionConnectivity.Result connectivity) {
		if (connectivity.insertionToObjectiveDistance == Integer.MAX_VALUE
				|| connectivity.objectiveToExfilDistance == Integer.MAX_VALUE) {
			return Integer.MAX_VALUE;
		}
		return connectivity.insertionToObjectiveDistance + connectivity.objectiveToExfilDistance;
	}

	private static int connectedComponentCount(boolean[] walkable, int width) {
		boolean[] visited = new boolean[walkable.length];
		int count = 0;
		for (int cell = 0; cell < walkable.length; cell++) {
			if (walkable[cell] && !visited[cell]) {
				count++;
				floodFill(walkable, visited, width, cell);
			}
		}
		return count;
	}

	private static void floodFill(boolean[] walkable, boolean[] visited, int width, int start) {
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		visited[start] = true;
		queue.add(start);
		while (!queue.isEmpty()) {
			int cell = queue.removeFirst();
			int x = cell % width;
			if (x > 0) {
				enqueue(walkable, visited, queue, cell - 1);
			}
			if (x < width - 1) {
				enqueue(walkable, visited, queue, cell + 1);
			}
			if (cell - width >= 0) {
				enqueue(walkable, visited, queue, cell - width);
			}
			if (cell + width < walkable.length) {
				enqueue(walkable, visited, queue, cell + width);
			}
		}
	}

	private static void enqueue(boolean[] walkable, boolean[] visited, ArrayDeque<Integer> queue, int cell) {
		if (walkable[cell] && !visited[cell]) {
			visited[cell] = true;
			queue.addLast(cell);
		}
	}

	private static int fixtureCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.placementCount();
	}

	private static int criticalPathFixtureCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.criticalPathPlacementCount();
	}

	private static int optionalFixtureCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.optionalPlacementCount();
	}

	private static int softBlockFixtureCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.softBlockPlacementCount();
	}

	private static int bypassVerifiedSoftBlockCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.bypassVerifiedSoftBlockCount();
	}

	private static int fixtureReservedCellCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.reservedCells().size();
	}

	private static int fixtureOverlapCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.overlapCount();
	}

	private static int hiddenHighValueCriticalPathFixtureCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.highValueCriticalPathPlacementCount();
	}

	private static int hiddenHighValueOptionalFixtureCount(MissionFixturePlan fixturePlan) {
		return fixturePlan == null ? 0 : fixturePlan.highValueOptionalPlacementCount();
	}
}
