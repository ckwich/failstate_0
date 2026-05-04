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

public final class MissionFixtureContents {

	private final int placementId;
	private final List<MissionSalvageEntry> entries;

	public MissionFixtureContents(int placementId, List<MissionSalvageEntry> entries) {
		if (placementId <= 0) {
			throw new IllegalArgumentException("placementId must be positive");
		}
		Objects.requireNonNull(entries, "entries");
		ArrayList<MissionSalvageEntry> copy = new ArrayList<>(entries.size());
		for (MissionSalvageEntry entry : entries) {
			copy.add(Objects.requireNonNull(entry, "entries must not contain null"));
		}
		this.placementId = placementId;
		this.entries = Collections.unmodifiableList(copy);
	}

	public int placementId() {
		return placementId;
	}

	public List<MissionSalvageEntry> entries() {
		return entries;
	}

	public int entryCount() {
		return entries.size();
	}

	public int totalMissionCargoSize() {
		int total = 0;
		for (MissionSalvageEntry entry : entries) {
			total += entry.missionCargoSize();
		}
		return total;
	}

	public int totalBaseStorageSize() {
		int total = 0;
		for (MissionSalvageEntry entry : entries) {
			total += entry.baseStorageSize();
		}
		return total;
	}

	public int totalValue() {
		int total = 0;
		for (MissionSalvageEntry entry : entries) {
			total += entry.value();
		}
		return total;
	}
}
