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

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Objects;
import java.util.TreeMap;

public final class MissionFixtureInteractionState implements Bundlable {

	private static final String REVEALED_FIXTURE_IDS = "revealed_fixture_ids";
	private static final String REVEALED_ENTRY_FIXTURE_IDS = "revealed_entry_fixture_ids";
	private static final String REVEALED_ENTRY_COUNTS = "revealed_entry_counts";

	private final TreeMap<Integer, Integer> revealedEntryCounts = new TreeMap<>();

	public boolean isRevealed(MissionFixturePlacement placement) {
		return isRevealed(Objects.requireNonNull(placement, "placement").id());
	}

	public boolean isRevealed(int placementId) {
		return revealedEntryCount(placementId) == Integer.MAX_VALUE;
	}

	public boolean isRevealed(MissionFixturePlacement placement, MissionFixtureContents contents) {
		Objects.requireNonNull(placement, "placement");
		return isRevealed(placement.id(), contents);
	}

	public boolean isRevealed(int placementId, MissionFixtureContents contents) {
		Objects.requireNonNull(contents, "contents");
		if (contents.placementId() != placementId) {
			throw new IllegalArgumentException("contents placementId must match placementId");
		}
		int revealedEntryCount = revealedEntryCount(placementId);
		return revealedEntryCount == Integer.MAX_VALUE
				|| revealedEntryCount >= contents.entryCount();
	}

	public int revealedEntryCount(MissionFixturePlacement placement) {
		return revealedEntryCount(Objects.requireNonNull(placement, "placement").id());
	}

	public int revealedEntryCount(int placementId) {
		if (placementId <= 0) {
			throw new IllegalArgumentException("placementId must be positive");
		}
		Integer count = revealedEntryCounts.get(placementId);
		return count == null ? 0 : count;
	}

	public void markRevealed(MissionFixturePlacement placement) {
		markRevealed(Objects.requireNonNull(placement, "placement").id());
	}

	public void markRevealed(int placementId) {
		if (placementId <= 0) {
			throw new IllegalArgumentException("placementId must be positive");
		}
		revealedEntryCounts.put(placementId, Integer.MAX_VALUE);
	}

	public void markEntryRevealed(MissionFixturePlacement placement, int revealedEntryCount) {
		markEntryRevealed(
				Objects.requireNonNull(placement, "placement").id(),
				revealedEntryCount);
	}

	public void markEntryRevealed(int placementId, int revealedEntryCount) {
		if (placementId <= 0) {
			throw new IllegalArgumentException("placementId must be positive");
		}
		if (revealedEntryCount <= 0) {
			throw new IllegalArgumentException("revealedEntryCount must be positive");
		}
		int current = revealedEntryCount(placementId);
		if (current == Integer.MAX_VALUE) {
			return;
		}
		revealedEntryCounts.put(placementId, Math.max(current, revealedEntryCount));
	}

	public ArrayList<Integer> revealedFixtureIds() {
		return new ArrayList<>(revealedEntryCounts.keySet());
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		int[] ids = new int[revealedEntryCounts.size()];
		int[] counts = new int[revealedEntryCounts.size()];
		int index = 0;
		for (Integer id : revealedEntryCounts.keySet()) {
			ids[index] = id;
			counts[index] = revealedEntryCounts.get(id);
			index++;
		}
		bundle.put(REVEALED_ENTRY_FIXTURE_IDS, ids);
		bundle.put(REVEALED_ENTRY_COUNTS, counts);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		revealedEntryCounts.clear();
		if (bundle.contains(REVEALED_ENTRY_FIXTURE_IDS)) {
			restoreEntryCounts(bundle);
			return;
		}
		restoreLegacyRevealedFixtures(bundle);
	}

	private void restoreEntryCounts(Bundle bundle) {
		int[] ids = bundle.getIntArray(REVEALED_ENTRY_FIXTURE_IDS);
		int[] counts = bundle.getIntArray(REVEALED_ENTRY_COUNTS);
		if (ids == null || counts == null) {
			return;
		}
		int length = Math.min(ids.length, counts.length);
		for (int i = 0; i < length; i++) {
			if (ids[i] > 0 && counts[i] > 0) {
				revealedEntryCounts.put(ids[i], counts[i]);
			}
		}
	}

	private void restoreLegacyRevealedFixtures(Bundle bundle) {
		if (!bundle.contains(REVEALED_FIXTURE_IDS)) {
			return;
		}
		int[] ids = bundle.getIntArray(REVEALED_FIXTURE_IDS);
		if (ids == null) {
			return;
		}
		for (int id : ids) {
			if (id > 0) {
				revealedEntryCounts.put(id, Integer.MAX_VALUE);
			}
		}
	}
}
