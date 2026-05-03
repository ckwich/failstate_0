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

package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureArchetype;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractionState;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlacement;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlan;

import java.util.Arrays;
import java.util.Objects;

public final class MissionFixtureVisuals {

	public static final int NO_FRAME = -1;
	public static final int FRAME_SIZE = 32;
	public static final int FRAME_COUNT = MissionFixtureArchetype.values().length;
	public static final float WORLD_SCALE = DungeonTilemap.SIZE / (float) FRAME_SIZE;

	private MissionFixtureVisuals() {
	}

	public static int frameIndex(MissionFixtureArchetype archetype) {
		Objects.requireNonNull(archetype, "archetype");
		switch (archetype) {
			case LOCKER:
				return 0;
			case CRATE:
				return 1;
			case CRATE_STACK:
				return 2;
			case TOOL_CABINET:
				return 3;
			case DAMAGED_CONSOLE:
				return 4;
			case SEALED_PANEL:
				return 5;
			case BROKEN_DRONE_RACK:
				return 6;
			case CAPSULE_SOCKET:
				return 7;
			default:
				throw new IllegalArgumentException("unmapped mission fixture archetype: " + archetype);
		}
	}

	public static int searchedFrameIndex(MissionFixtureArchetype archetype) {
		return frameIndex(archetype) + FRAME_COUNT;
	}

	public static int frameIndexAt(MissionFixturePlan plan, int cell) {
		return frameIndexAt(plan, null, cell);
	}

	public static int frameIndexAt(
			MissionFixturePlan plan,
			MissionFixtureInteractionState state,
			int cell) {
		MissionFixturePlacement placement = placementAt(plan, cell);
		return frameIndexForPlacement(placement, state);
	}

	public static int[] frameMap(MissionFixturePlan plan, int length) {
		return frameMap(plan, null, length);
	}

	public static int[] frameMap(
			MissionFixturePlan plan,
			MissionFixtureInteractionState state,
			int length) {
		if (length < 0) {
			throw new IllegalArgumentException("length must be non-negative");
		}
		int[] frames = new int[length];
		Arrays.fill(frames, NO_FRAME);
		if (plan == null) {
			return frames;
		}
		for (MissionFixturePlacement placement : plan.placements()) {
			int frame = frameIndexForPlacement(placement, state);
			for (int cell : placement.footprintCells()) {
				if (cell >= 0 && cell < length) {
					frames[cell] = frame;
				}
			}
		}
		return frames;
	}

	private static MissionFixturePlacement placementAt(MissionFixturePlan plan, int cell) {
		if (plan == null || cell < 0) {
			return null;
		}
		return plan.placementAt(cell);
	}

	private static int frameIndexForPlacement(
			MissionFixturePlacement placement,
			MissionFixtureInteractionState state) {
		if (placement == null) {
			return NO_FRAME;
		}
		if (state != null && state.isRevealed(placement)) {
			return searchedFrameIndex(placement.visibleArchetype());
		}
		return frameIndex(placement.visibleArchetype());
	}
}
