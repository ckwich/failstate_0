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
import java.util.List;
import java.util.Objects;

public final class MissionFixtureSearchResult {

	private final MissionFixtureSearchOutcome outcome;
	private final MissionFixturePlacement placement;
	private final float timeCost;
	private final MissionFixtureRewardProfile rewardProfile;
	private final MissionFixtureContents contents;
	private final List<MissionSalvageEntry> newlyRevealedEntries;
	private final int revealedEntryCount;
	private final int hiddenEntryCount;
	private final boolean fullySearched;

	MissionFixtureSearchResult(
			MissionFixtureSearchOutcome outcome,
			MissionFixturePlacement placement,
			float timeCost,
			MissionFixtureRewardProfile rewardProfile) {
		this(
				outcome,
				placement,
				timeCost,
				rewardProfile,
				null,
				Collections.<MissionSalvageEntry>emptyList(),
				0,
				0,
				false);
	}

	MissionFixtureSearchResult(
			MissionFixtureSearchOutcome outcome,
			MissionFixturePlacement placement,
			float timeCost,
			MissionFixtureRewardProfile rewardProfile,
			MissionFixtureContents contents,
			List<MissionSalvageEntry> newlyRevealedEntries,
			int revealedEntryCount,
			int hiddenEntryCount,
			boolean fullySearched) {
		if (revealedEntryCount < 0) {
			throw new IllegalArgumentException("revealedEntryCount must be non-negative");
		}
		if (hiddenEntryCount < 0) {
			throw new IllegalArgumentException("hiddenEntryCount must be non-negative");
		}
		this.outcome = Objects.requireNonNull(outcome, "outcome");
		this.placement = placement;
		this.timeCost = timeCost;
		this.rewardProfile = rewardProfile;
		this.contents = contents;
		this.newlyRevealedEntries = copyEntries(newlyRevealedEntries);
		this.revealedEntryCount = revealedEntryCount;
		this.hiddenEntryCount = hiddenEntryCount;
		this.fullySearched = fullySearched;
	}

	public MissionFixtureSearchOutcome outcome() {
		return outcome;
	}

	public MissionFixturePlacement placement() {
		return placement;
	}

	public float timeCost() {
		return timeCost;
	}

	public MissionFixtureRewardProfile rewardProfile() {
		return rewardProfile;
	}

	public MissionFixtureContents contents() {
		return contents;
	}

	public List<MissionSalvageEntry> newlyRevealedEntries() {
		return newlyRevealedEntries;
	}

	public int revealedEntryCount() {
		return revealedEntryCount;
	}

	public int hiddenEntryCount() {
		return hiddenEntryCount;
	}

	public boolean fullySearched() {
		return fullySearched;
	}

	private static List<MissionSalvageEntry> copyEntries(List<MissionSalvageEntry> entries) {
		Objects.requireNonNull(entries, "newlyRevealedEntries");
		ArrayList<MissionSalvageEntry> copy = new ArrayList<>(entries.size());
		for (MissionSalvageEntry entry : entries) {
			copy.add(Objects.requireNonNull(entry, "newlyRevealedEntries must not contain null"));
		}
		return Collections.unmodifiableList(copy);
	}
}
