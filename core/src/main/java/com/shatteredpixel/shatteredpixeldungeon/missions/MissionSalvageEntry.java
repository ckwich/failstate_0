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

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class MissionSalvageEntry {

	private final String id;
	private final String nameKey;
	private final int missionCargoSize;
	private final int baseStorageSize;
	private final int value;
	private final EnumMap<MissionResourceType, Integer> resourceYields;
	private final EnumSet<MissionSalvageUse> uses;

	public MissionSalvageEntry(
			String id,
			String nameKey,
			int missionCargoSize,
			int baseStorageSize,
			int value,
			Map<MissionResourceType, Integer> resourceYields,
			EnumSet<MissionSalvageUse> uses) {
		if (missionCargoSize < 1) {
			throw new IllegalArgumentException("missionCargoSize must be at least 1");
		}
		if (baseStorageSize < 1) {
			throw new IllegalArgumentException("baseStorageSize must be at least 1");
		}
		if (value < 0) {
			throw new IllegalArgumentException("value must be non-negative");
		}
		this.id = Objects.requireNonNull(id, "id");
		this.nameKey = Objects.requireNonNull(nameKey, "nameKey");
		this.missionCargoSize = missionCargoSize;
		this.baseStorageSize = baseStorageSize;
		this.value = value;
		this.resourceYields = copyResourceYields(resourceYields);
		this.uses = copyUses(uses);
	}

	public String id() {
		return id;
	}

	public String nameKey() {
		return nameKey;
	}

	public int missionCargoSize() {
		return missionCargoSize;
	}

	public int baseStorageSize() {
		return baseStorageSize;
	}

	public int value() {
		return value;
	}

	public Map<MissionResourceType, Integer> resourceYields() {
		return Collections.unmodifiableMap(resourceYields);
	}

	public Set<MissionSalvageUse> uses() {
		return Collections.unmodifiableSet(uses);
	}

	public float missionCargoShare(int capacity) {
		return share(missionCargoSize, capacity);
	}

	public float baseStorageShare(int capacity) {
		return share(baseStorageSize, capacity);
	}

	private static float share(int size, int capacity) {
		if (capacity < 1) {
			throw new IllegalArgumentException("capacity must be at least 1");
		}
		return (float) size / (float) capacity;
	}

	private static EnumMap<MissionResourceType, Integer> copyResourceYields(
			Map<MissionResourceType, Integer> resourceYields) {
		Objects.requireNonNull(resourceYields, "resourceYields");
		EnumMap<MissionResourceType, Integer> copy = new EnumMap<>(MissionResourceType.class);
		for (Map.Entry<MissionResourceType, Integer> entry : resourceYields.entrySet()) {
			MissionResourceType type = Objects.requireNonNull(entry.getKey(), "resourceYields key");
			Integer yield = Objects.requireNonNull(entry.getValue(), "resourceYields value");
			if (yield <= 0) {
				throw new IllegalArgumentException("resourceYields value must be positive");
			}
			copy.put(type, yield);
		}
		return copy;
	}

	private static EnumSet<MissionSalvageUse> copyUses(EnumSet<MissionSalvageUse> uses) {
		Objects.requireNonNull(uses, "uses");
		if (uses.isEmpty()) {
			throw new IllegalArgumentException("uses must not be empty");
		}
		return EnumSet.copyOf(uses);
	}
}
