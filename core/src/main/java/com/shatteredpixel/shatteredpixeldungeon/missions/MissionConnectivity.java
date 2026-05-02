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

public final class MissionConnectivity {

	private MissionConnectivity() {
	}

	public static Result inspect(boolean[] walkable, int width, int insertion, int objective, int exfil) {
		validate(walkable, width, insertion, objective, exfil);

		boolean[] reached = new boolean[walkable.length];
		int[] queue = new int[walkable.length];
		int head = 0;
		int tail = 0;
		int reachableCells = 0;

		if (walkable[insertion]) {
			reached[insertion] = true;
			queue[tail++] = insertion;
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
				tail = enqueueIfReachable(walkable, reached, queue, tail, left);
			}
			if (x < width - 1) {
				tail = enqueueIfReachable(walkable, reached, queue, tail, right);
			}
			if (up >= 0) {
				tail = enqueueIfReachable(walkable, reached, queue, tail, up);
			}
			if (down < walkable.length) {
				tail = enqueueIfReachable(walkable, reached, queue, tail, down);
			}
		}

		boolean objectiveReachable = reached[objective];
		boolean exfilReachable = reached[exfil];
		return new Result(objectiveReachable && exfilReachable, objectiveReachable, exfilReachable, reachableCells);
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

	private static int enqueueIfReachable(boolean[] walkable, boolean[] reached, int[] queue, int tail, int cell) {
		if (walkable[cell] && !reached[cell]) {
			reached[cell] = true;
			queue[tail++] = cell;
		}
		return tail;
	}

	public static final class Result {

		public final boolean valid;
		public final boolean objectiveReachable;
		public final boolean exfilReachable;
		public final int reachableCells;

		private Result(boolean valid, boolean objectiveReachable, boolean exfilReachable, int reachableCells) {
			this.valid = valid;
			this.objectiveReachable = objectiveReachable;
			this.exfilReachable = exfilReachable;
			this.reachableCells = reachableCells;
		}
	}
}
