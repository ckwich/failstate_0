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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class MissionFixturePlan {

	private final List<MissionFixturePlacement> placements;
	private final Set<Integer> reservedCells;
	private final boolean overlappingFootprints;
	private final int overlapCount;

	public MissionFixturePlan(List<MissionFixturePlacement> placements) {
		Objects.requireNonNull(placements, "placements");
		ArrayList<MissionFixturePlacement> copy = new ArrayList<>(placements.size());
		HashSet<Integer> reserved = new HashSet<>();
		int overlaps = 0;
		for (MissionFixturePlacement placement : placements) {
			MissionFixturePlacement safePlacement = Objects.requireNonNull(
					placement, "placements must not contain null");
			copy.add(safePlacement);
			for (int cell : safePlacement.footprintCells()) {
				if (!reserved.add(cell)) {
					overlaps++;
				}
			}
		}
		this.placements = Collections.unmodifiableList(copy);
		this.reservedCells = Collections.unmodifiableSet(reserved);
		this.overlapCount = overlaps;
		this.overlappingFootprints = overlaps > 0;
	}

	public List<MissionFixturePlacement> placements() {
		return placements;
	}

	public MissionFixturePlacement placementAt(int cell) {
		for (MissionFixturePlacement placement : placements) {
			if (placement.anchorCell() == cell) {
				return placement;
			}
			for (int footprintCell : placement.footprintCells()) {
				if (footprintCell == cell) {
					return placement;
				}
			}
		}
		return null;
	}

	public int placementCount() {
		return placements.size();
	}

	public int criticalPathPlacementCount() {
		int count = 0;
		for (MissionFixturePlacement placement : placements) {
			if (placement.criticalPath()) {
				count++;
			}
		}
		return count;
	}

	public int optionalPlacementCount() {
		int count = 0;
		for (MissionFixturePlacement placement : placements) {
			if (placement.optionalBranch()) {
				count++;
			}
		}
		return count;
	}

	public int softBlockPlacementCount() {
		int count = 0;
		for (MissionFixturePlacement placement : placements) {
			if (placement.intent() == MissionFixtureIntent.SOFT_BLOCK) {
				count++;
			}
		}
		return count;
	}

	public int bypassVerifiedSoftBlockCount() {
		int count = 0;
		for (MissionFixturePlacement placement : placements) {
			if (placement.intent() == MissionFixtureIntent.SOFT_BLOCK && placement.bypassVerified()) {
				count++;
			}
		}
		return count;
	}

	public int highValueCriticalPathPlacementCount() {
		int count = 0;
		for (MissionFixturePlacement placement : placements) {
			if (placement.criticalPath() && placement.rewardProfile().highValue()) {
				count++;
			}
		}
		return count;
	}

	public int highValueOptionalPlacementCount() {
		int count = 0;
		for (MissionFixturePlacement placement : placements) {
			if (placement.optionalBranch() && placement.rewardProfile().highValue()) {
				count++;
			}
		}
		return count;
	}

	public List<MissionFixturePlacement> placementsForTag(MissionFixtureTag tag) {
		Objects.requireNonNull(tag, "tag");
		ArrayList<MissionFixturePlacement> matches = new ArrayList<>();
		for (MissionFixturePlacement placement : placements) {
			if (placement.tag() == tag) {
				matches.add(placement);
			}
		}
		return Collections.unmodifiableList(matches);
	}

	public List<MissionFixturePlacement> placementsForIntent(MissionFixtureIntent intent) {
		Objects.requireNonNull(intent, "intent");
		ArrayList<MissionFixturePlacement> matches = new ArrayList<>();
		for (MissionFixturePlacement placement : placements) {
			if (placement.intent() == intent) {
				matches.add(placement);
			}
		}
		return Collections.unmodifiableList(matches);
	}

	public List<MissionFixturePlacement> placementsForSector(MissionSectorRole role) {
		Objects.requireNonNull(role, "role");
		ArrayList<MissionFixturePlacement> matches = new ArrayList<>();
		for (MissionFixturePlacement placement : placements) {
			if (placement.sectorRole() == role) {
				matches.add(placement);
			}
		}
		return Collections.unmodifiableList(matches);
	}

	public Set<Integer> reservedCells() {
		return reservedCells;
	}

	public boolean hasOverlappingFootprints() {
		return overlappingFootprints;
	}

	public int overlapCount() {
		return overlapCount;
	}

	public boolean allSoftBlocksBypassVerified() {
		for (MissionFixturePlacement placement : placements) {
			if (placement.bypassRequired() && !placement.bypassVerified()) {
				return false;
			}
		}
		return true;
	}
}
