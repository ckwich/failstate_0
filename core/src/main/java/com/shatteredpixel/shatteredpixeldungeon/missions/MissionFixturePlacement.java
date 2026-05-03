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
import java.util.Objects;

public final class MissionFixturePlacement {

	private final int id;
	private final MissionFixtureTag tag;
	private final MissionFixtureIntent intent;
	private final MissionSectorRole sectorRole;
	private final boolean criticalPath;
	private final boolean optionalBranch;
	private final int anchorCell;
	private final int[] footprintCells;
	private final boolean blocksMovementWhenMaterialized;
	private final boolean bypassRequired;
	private final boolean bypassVerified;
	private final MissionFixtureRewardProfile rewardProfile;
	private final MissionFixtureArchetype visibleArchetype;

	public MissionFixturePlacement(
			int id,
			MissionFixtureTag tag,
			MissionFixtureIntent intent,
			MissionSectorRole sectorRole,
			boolean criticalPath,
			boolean optionalBranch,
			int anchorCell,
			int[] footprintCells,
			boolean blocksMovementWhenMaterialized,
			boolean bypassRequired,
			boolean bypassVerified,
			MissionFixtureRewardProfile rewardProfile,
			MissionFixtureArchetype visibleArchetype) {
		if (id <= 0) {
			throw new IllegalArgumentException("id must be positive");
		}
		if (anchorCell < 0) {
			throw new IllegalArgumentException("anchorCell must be non-negative");
		}
		this.id = id;
		this.tag = Objects.requireNonNull(tag, "tag");
		this.intent = Objects.requireNonNull(intent, "intent");
		this.sectorRole = Objects.requireNonNull(sectorRole, "sectorRole");
		this.criticalPath = criticalPath;
		this.optionalBranch = optionalBranch;
		this.anchorCell = anchorCell;
		this.footprintCells = copyFootprintCells(footprintCells);
		this.blocksMovementWhenMaterialized = blocksMovementWhenMaterialized;
		this.bypassRequired = bypassRequired;
		this.bypassVerified = bypassVerified;
		this.rewardProfile = Objects.requireNonNull(rewardProfile, "rewardProfile");
		this.visibleArchetype = Objects.requireNonNull(visibleArchetype, "visibleArchetype");
	}

	public int id() {
		return id;
	}

	public MissionFixtureTag tag() {
		return tag;
	}

	public MissionFixtureIntent intent() {
		return intent;
	}

	public MissionSectorRole sectorRole() {
		return sectorRole;
	}

	public boolean criticalPath() {
		return criticalPath;
	}

	public boolean optionalBranch() {
		return optionalBranch;
	}

	public int anchorCell() {
		return anchorCell;
	}

	public int[] footprintCells() {
		return Arrays.copyOf(footprintCells, footprintCells.length);
	}

	public boolean blocksMovementWhenMaterialized() {
		return blocksMovementWhenMaterialized;
	}

	public boolean bypassRequired() {
		return bypassRequired;
	}

	public boolean bypassVerified() {
		return bypassVerified;
	}

	public MissionFixtureRewardProfile rewardProfile() {
		return rewardProfile;
	}

	public MissionFixtureArchetype visibleArchetype() {
		return visibleArchetype;
	}

	private static int[] copyFootprintCells(int[] footprintCells) {
		Objects.requireNonNull(footprintCells, "footprintCells");
		if (footprintCells.length == 0) {
			throw new IllegalArgumentException("footprintCells must not be empty");
		}
		int[] copy = Arrays.copyOf(footprintCells, footprintCells.length);
		for (int cell : copy) {
			if (cell < 0) {
				throw new IllegalArgumentException("footprintCells must be non-negative");
			}
		}
		return copy;
	}
}
