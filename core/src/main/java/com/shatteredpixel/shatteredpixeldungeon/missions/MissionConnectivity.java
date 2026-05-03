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

import java.util.Arrays;

public final class MissionConnectivity {

	private MissionConnectivity() {
	}

	public static Result inspect(boolean[] walkable, int width, int insertion, int objective, int exfil) {
		validate(walkable, width, insertion, objective, exfil);

		BfsResult insertionReach = bfs(walkable, width, insertion);
		BfsResult objectiveReach = bfs(walkable, width, objective);

		boolean objectiveReachable = insertionReach.distances[objective] != Integer.MAX_VALUE;
		boolean exfilReachable = insertionReach.distances[exfil] != Integer.MAX_VALUE;
		boolean exfilReachableFromObjective = objectiveReach.distances[exfil] != Integer.MAX_VALUE;
		return new Result(
				objectiveReachable && exfilReachable && exfilReachableFromObjective,
				objectiveReachable,
				exfilReachable,
				exfilReachableFromObjective,
				insertionReach.reachableCells,
				insertionReach.distances[objective],
				insertionReach.distances[exfil],
				objectiveReach.distances[exfil]);
	}

	private static void validate(boolean[] walkable, int width, int insertion, int objective, int exfil) {
		if (walkable == null) {
			throw new IllegalArgumentException("walkable must not be null");
		}
		if (width <= 0) {
			throw new IllegalArgumentException("width must be positive");
		}
		if (walkable.length % width != 0) {
			throw new IllegalArgumentException("walkable length must be divisible by width");
		}
		validateCell(walkable, insertion, "insertion");
		validateCell(walkable, objective, "objective");
		validateCell(walkable, exfil, "exfil");
	}

	private static void validateCell(boolean[] walkable, int cell, String name) {
		if (cell < 0 || cell >= walkable.length) {
			throw new IllegalArgumentException(name + " must be inside walkable");
		}
	}

	private static BfsResult bfs(boolean[] walkable, int width, int start) {
		int[] distances = new int[walkable.length];
		Arrays.fill(distances, Integer.MAX_VALUE);
		int[] queue = new int[walkable.length];
		int head = 0;
		int tail = 0;
		int reachableCells = 0;

		if (walkable[start]) {
			distances[start] = 0;
			queue[tail++] = start;
		}

		while (head < tail) {
			int cell = queue[head++];
			reachableCells++;

			int x = cell % width;
			int left = cell - 1;
			int right = cell + 1;
			int up = cell - width;
			int down = cell + width;

			if (x > 0) {
				tail = enqueueIfReachable(walkable, distances, queue, tail, cell, left);
			}
			if (x < width - 1) {
				tail = enqueueIfReachable(walkable, distances, queue, tail, cell, right);
			}
			if (up >= 0) {
				tail = enqueueIfReachable(walkable, distances, queue, tail, cell, up);
			}
			if (down < walkable.length) {
				tail = enqueueIfReachable(walkable, distances, queue, tail, cell, down);
			}
		}

		return new BfsResult(distances, reachableCells);
	}

	private static int enqueueIfReachable(boolean[] walkable, int[] distances, int[] queue, int tail, int from, int cell) {
		if (walkable[cell] && distances[cell] == Integer.MAX_VALUE) {
			distances[cell] = distances[from] + 1;
			queue[tail++] = cell;
		}
		return tail;
	}

	private static final class BfsResult {

		private final int[] distances;
		private final int reachableCells;

		private BfsResult(int[] distances, int reachableCells) {
			this.distances = distances;
			this.reachableCells = reachableCells;
		}
	}

	public static final class Result {

		public final boolean valid;
		public final boolean objectiveReachable;
		public final boolean exfilReachable;
		public final boolean exfilReachableFromObjective;
		public final int reachableCells;
		public final int insertionToObjectiveDistance;
		public final int insertionToExfilDistance;
		public final int objectiveToExfilDistance;

		private Result(
				boolean valid,
				boolean objectiveReachable,
				boolean exfilReachable,
				boolean exfilReachableFromObjective,
				int reachableCells,
				int insertionToObjectiveDistance,
				int insertionToExfilDistance,
				int objectiveToExfilDistance) {
			this.valid = valid;
			this.objectiveReachable = objectiveReachable;
			this.exfilReachable = exfilReachable;
			this.exfilReachableFromObjective = exfilReachableFromObjective;
			this.reachableCells = reachableCells;
			this.insertionToObjectiveDistance = insertionToObjectiveDistance;
			this.insertionToExfilDistance = insertionToExfilDistance;
			this.objectiveToExfilDistance = objectiveToExfilDistance;
		}
	}
}
