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
import com.watabou.utils.Point;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class MissionFixturePlanner {

	private static final MissionFixtureTag[] CRITICAL_TAGS = {
			MissionFixtureTag.LIGHT_SALVAGE,
			MissionFixtureTag.HEAVY_SALVAGE,
			MissionFixtureTag.NOISE_SOURCE,
			MissionFixtureTag.LOCKED_CONTAINER
	};

	private static final MissionFixtureTag[] OPTIONAL_TAGS = {
			MissionFixtureTag.HEAVY_SALVAGE,
			MissionFixtureTag.LOCKED_CONTAINER,
			MissionFixtureTag.NOISE_SOURCE,
			MissionFixtureTag.FIXED_CAPSULE,
			MissionFixtureTag.OPTIONAL_OBJECTIVE,
			MissionFixtureTag.SPECIAL_FIND,
			MissionFixtureTag.LIGHT_SALVAGE
	};

	private MissionFixturePlanner() {
	}

	public static MissionFixturePlan plan(
			MissionProfile profile,
			Level level,
			MissionSectorPlan sectorPlan,
			int insertionCell,
			int objectiveCell,
			int exfilCell) {
		Objects.requireNonNull(profile, "profile");
		Objects.requireNonNull(level, "level");
		Objects.requireNonNull(sectorPlan, "sectorPlan");
		validateLevel(level);
		validateCell(level, insertionCell, "insertionCell");
		validateCell(level, objectiveCell, "objectiveCell");
		validateCell(level, exfilCell, "exfilCell");

		boolean[] walkable = walkable(level);
		ArrayList<MissionFixturePlacement> placements = new ArrayList<>();
		HashSet<Integer> reservedCells = new HashSet<>();
		HashSet<Integer> anchorCells = new HashSet<>();
		anchorCells.add(insertionCell);
		anchorCells.add(objectiveCell);
		anchorCells.add(exfilCell);

		List<Candidate> criticalCandidates = candidatesFor(level, sectorPlan, true, false, anchorCells);
		List<Candidate> optionalCandidates = candidatesFor(level, sectorPlan, false, true, anchorCells);

		int nextId = 1;
		int criticalBudget = Math.min(3, Math.max(1, profile.standardRooms() / 2));
		if (!criticalCandidates.isEmpty()) {
			MissionFixturePlacement softBlock = trySoftBlock(
					nextId,
					profile,
					level,
					walkable,
					criticalCandidates,
					reservedCells,
					insertionCell,
					objectiveCell,
					exfilCell);
			if (softBlock != null) {
				placements.add(softBlock);
				reserve(reservedCells, softBlock);
				nextId++;
				criticalBudget--;
			}
		}

		nextId = addPlacements(
				placements,
				reservedCells,
				criticalCandidates,
				profile,
				MissionFixtureIntent.PASS_BY,
				criticalBudget,
				nextId);

		int optionalBudget = sectorPlan.optionalSectorCount() > 0
				? Math.min(3, Math.max(1, profile.standardRooms() / 3))
				: 0;
		addPlacements(
				placements,
				reservedCells,
				optionalCandidates,
				profile,
				MissionFixtureIntent.SIDE_REWARD,
				optionalBudget,
				nextId);

		return new MissionFixturePlan(placements);
	}

	private static MissionFixturePlacement trySoftBlock(
			int id,
			MissionProfile profile,
			Level level,
			boolean[] walkable,
			List<Candidate> candidates,
			Set<Integer> reservedCells,
			int insertionCell,
			int objectiveCell,
			int exfilCell) {
		for (Candidate candidate : candidates) {
			if (reservedCells.contains(candidate.cell)) {
				continue;
			}
			int[] footprint = new int[] {candidate.cell};
			if (!missionRouteSurvivesBlockedFootprint(
					walkable,
					level.width(),
					footprint,
					insertionCell,
					objectiveCell,
					exfilCell)) {
				continue;
			}
			return new MissionFixturePlacement(
					id,
					preferredTag(profile, MissionFixtureTag.HEAVY_SALVAGE, MissionFixtureTag.LIGHT_SALVAGE),
					MissionFixtureIntent.SOFT_BLOCK,
					candidate.sector.role(),
					candidate.sector.critical(),
					candidate.sector.optional(),
					candidate.cell,
					footprint,
					true,
					true,
					true,
					MissionFixtureRewardProfile.MID,
					MissionFixtureArchetype.CRATE_STACK);
		}
		return null;
	}

	private static int addPlacements(
			List<MissionFixturePlacement> placements,
			Set<Integer> reservedCells,
			List<Candidate> candidates,
			MissionProfile profile,
			MissionFixtureIntent intent,
			int budget,
			int nextId) {
		int placedForIntent = 0;
		for (Candidate candidate : candidates) {
			if (placedForIntent >= budget) {
				break;
			}
			if (reservedCells.contains(candidate.cell)) {
				continue;
			}
			MissionFixtureTag tag = selectTag(profile, intent, placedForIntent);
			MissionFixturePlacement placement = new MissionFixturePlacement(
					nextId,
					tag,
					intent,
					candidate.sector.role(),
					candidate.sector.critical(),
					candidate.sector.optional(),
					candidate.cell,
					new int[] {candidate.cell},
					false,
					false,
					false,
					rewardProfile(intent, tag, placedForIntent),
					visibleArchetype(tag, intent, placedForIntent));
			placements.add(placement);
			reserve(reservedCells, placement);
			nextId++;
			placedForIntent++;
		}
		return nextId;
	}

	private static List<Candidate> candidatesFor(
			Level level,
			MissionSectorPlan sectorPlan,
			boolean critical,
			boolean optional,
			Set<Integer> anchorCells) {
		ArrayList<Candidate> candidates = new ArrayList<>();
		for (MissionSector sector : sectorPlan.sectors()) {
			if (critical && !sector.critical() || optional && !sector.optional()) {
				continue;
			}
			for (Room room : sector.rooms()) {
				for (Point point : room.itemPlaceablePoints(level)) {
					int cell = point.x + point.y * level.width();
					if (isCandidateCell(level, cell, anchorCells)) {
						candidates.add(new Candidate(cell, sector));
					}
				}
			}
		}
		Collections.sort(candidates, Candidate.ORDER);
		return candidates;
	}

	private static boolean isCandidateCell(Level level, int cell, Set<Integer> anchorCells) {
		if (cell < 0 || cell >= level.length() || anchorCells.contains(cell)) {
			return false;
		}
		return level.passable[cell] || level.avoid[cell];
	}

	private static boolean missionRouteSurvivesBlockedFootprint(
			boolean[] walkable,
			int width,
			int[] footprint,
			int insertionCell,
			int objectiveCell,
			int exfilCell) {
		boolean[] blockedWalkable = walkable.clone();
		for (int cell : footprint) {
			if (cell == insertionCell || cell == objectiveCell || cell == exfilCell) {
				return false;
			}
			blockedWalkable[cell] = false;
		}
		return MissionConnectivity.inspect(
				blockedWalkable,
				width,
				insertionCell,
				objectiveCell,
				exfilCell).valid;
	}

	private static MissionFixtureTag selectTag(
			MissionProfile profile,
			MissionFixtureIntent intent,
			int index) {
		MissionFixtureTag[] tags = intent == MissionFixtureIntent.SIDE_REWARD ? OPTIONAL_TAGS : CRITICAL_TAGS;
		int totalWeight = totalWeight(profile.fixtureWeights(), tags);
		if (totalWeight <= 0) {
			return MissionFixtureTag.LIGHT_SALVAGE;
		}
		int target = Math.floorMod(index * 7 + 3, totalWeight);
		for (MissionFixtureTag tag : tags) {
			Integer weight = profile.fixtureWeights().get(tag);
			if (weight == null || weight <= 0) {
				continue;
			}
			if (target < weight) {
				return tag;
			}
			target -= weight;
		}
		return MissionFixtureTag.LIGHT_SALVAGE;
	}

	private static int totalWeight(Map<MissionFixtureTag, Integer> weights, MissionFixtureTag[] tags) {
		int total = 0;
		for (MissionFixtureTag tag : tags) {
			Integer weight = weights.get(tag);
			if (weight != null && weight > 0) {
				total += weight;
			}
		}
		return total;
	}

	private static MissionFixtureTag preferredTag(
			MissionProfile profile,
			MissionFixtureTag preferred,
			MissionFixtureTag fallback) {
		Integer preferredWeight = profile.fixtureWeights().get(preferred);
		if (preferredWeight != null && preferredWeight > 0) {
			return preferred;
		}
		return fallback;
	}

	private static MissionFixtureRewardProfile rewardProfile(
			MissionFixtureIntent intent,
			MissionFixtureTag tag,
			int index) {
		if (tag == MissionFixtureTag.SPECIAL_FIND) {
			return MissionFixtureRewardProfile.SPECIAL;
		}
		if (intent == MissionFixtureIntent.SIDE_REWARD) {
			return index % 2 == 0 ? MissionFixtureRewardProfile.MID : MissionFixtureRewardProfile.HIGH;
		}
		return index % 5 == 4 ? MissionFixtureRewardProfile.HIGH : MissionFixtureRewardProfile.LOW;
	}

	private static MissionFixtureArchetype visibleArchetype(
			MissionFixtureTag tag,
			MissionFixtureIntent intent,
			int index) {
		switch (tag) {
			case HEAVY_SALVAGE:
				return intent == MissionFixtureIntent.SOFT_BLOCK
						? MissionFixtureArchetype.CRATE_STACK
						: MissionFixtureArchetype.TOOL_CABINET;
			case LOCKED_CONTAINER:
				return MissionFixtureArchetype.SEALED_PANEL;
			case FIXED_CAPSULE:
				return MissionFixtureArchetype.CAPSULE_SOCKET;
			case NOISE_SOURCE:
			case OPTIONAL_OBJECTIVE:
			case SPECIAL_FIND:
				return MissionFixtureArchetype.DAMAGED_CONSOLE;
			case LIGHT_SALVAGE:
			default:
				return index % 3 == 0
						? MissionFixtureArchetype.LOCKER
						: index % 3 == 1
								? MissionFixtureArchetype.CRATE
								: MissionFixtureArchetype.BROKEN_DRONE_RACK;
		}
	}

	private static void reserve(Set<Integer> reservedCells, MissionFixturePlacement placement) {
		for (int cell : placement.footprintCells()) {
			reservedCells.add(cell);
		}
	}

	private static boolean[] walkable(Level level) {
		boolean[] walkable = new boolean[level.length()];
		for (int i = 0; i < walkable.length; i++) {
			walkable[i] = level.passable[i] || level.avoid[i];
		}
		return walkable;
	}

	private static void validateLevel(Level level) {
		if (level.width() <= 0 || level.height() <= 0 || level.length() <= 0) {
			throw new IllegalArgumentException("level dimensions must be positive");
		}
		if (level.width() * level.height() != level.length()) {
			throw new IllegalArgumentException("level dimensions must match length");
		}
		if (level.passable == null || level.avoid == null) {
			throw new IllegalArgumentException("level passable and avoid maps must not be null");
		}
		if (level.passable.length != level.length() || level.avoid.length != level.length()) {
			throw new IllegalArgumentException("level flag maps must match length");
		}
	}

	private static void validateCell(Level level, int cell, String name) {
		if (cell < 0 || cell >= level.length()) {
			throw new IllegalArgumentException(name + " must be inside level");
		}
	}

	private static final class Candidate {

		private static final Comparator<Candidate> ORDER = new Comparator<Candidate>() {
			@Override
			public int compare(Candidate a, Candidate b) {
				int roleCompare = Integer.compare(rolePriority(a.sector.role()), rolePriority(b.sector.role()));
				if (roleCompare != 0) {
					return roleCompare;
				}
				return Integer.compare(a.cell, b.cell);
			}
		};

		private final int cell;
		private final MissionSector sector;

		private Candidate(int cell, MissionSector sector) {
			this.cell = cell;
			this.sector = sector;
		}

		private static int rolePriority(MissionSectorRole role) {
			switch (role) {
				case APPROACH:
				case LOOT_BRANCH:
				case LOCKED_BRANCH:
				case HAZARD_BRANCH:
					return 0;
				case OBJECTIVE:
				case SPECIAL_FIND:
					return 1;
				case CAPSULE_OPPORTUNITY:
					return 2;
				case INSERTION:
					return 3;
				case EXFIL:
					return 4;
				default:
					return 5;
			}
		}
	}
}
