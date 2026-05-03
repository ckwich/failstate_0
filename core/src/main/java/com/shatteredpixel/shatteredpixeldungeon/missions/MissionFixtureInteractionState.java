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
import java.util.TreeSet;

public final class MissionFixtureInteractionState implements Bundlable {

	private static final String REVEALED_FIXTURE_IDS = "revealed_fixture_ids";

	private final TreeSet<Integer> revealedFixtureIds = new TreeSet<>();

	public boolean isRevealed(MissionFixturePlacement placement) {
		return isRevealed(Objects.requireNonNull(placement, "placement").id());
	}

	public boolean isRevealed(int placementId) {
		return revealedFixtureIds.contains(placementId);
	}

	public void markRevealed(MissionFixturePlacement placement) {
		markRevealed(Objects.requireNonNull(placement, "placement").id());
	}

	public void markRevealed(int placementId) {
		if (placementId <= 0) {
			throw new IllegalArgumentException("placementId must be positive");
		}
		revealedFixtureIds.add(placementId);
	}

	public ArrayList<Integer> revealedFixtureIds() {
		return new ArrayList<>(revealedFixtureIds);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		int[] ids = new int[revealedFixtureIds.size()];
		int index = 0;
		for (Integer id : revealedFixtureIds) {
			ids[index++] = id;
		}
		bundle.put(REVEALED_FIXTURE_IDS, ids);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		revealedFixtureIds.clear();
		if (!bundle.contains(REVEALED_FIXTURE_IDS)) {
			return;
		}
		int[] ids = bundle.getIntArray(REVEALED_FIXTURE_IDS);
		if (ids == null) {
			return;
		}
		for (int id : ids) {
			if (id > 0) {
				revealedFixtureIds.add(id);
			}
		}
	}
}
