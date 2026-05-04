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
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class MissionCargo implements Bundlable {

	public static final int DEFAULT_CAPACITY = 8;

	private static final String CAPACITY = "capacity";
	private static final String ENTRY_COUNT = "entry_count";
	private static final String ID = "id";
	private static final String NAME_KEY = "name_key";
	private static final String MISSION_CARGO_SIZE = "mission_cargo_size";
	private static final String BASE_STORAGE_SIZE = "base_storage_size";
	private static final String VALUE = "value";
	private static final String RESOURCE_TYPES = "resource_types";
	private static final String RESOURCE_AMOUNTS = "resource_amounts";
	private static final String USES = "uses";

	private int capacity;
	private final ArrayList<MissionSalvageEntry> entries = new ArrayList<>();

	public MissionCargo() {
		this(DEFAULT_CAPACITY);
	}

	private MissionCargo(int capacity) {
		if (capacity < 1) {
			throw new IllegalArgumentException("capacity must be at least 1");
		}
		this.capacity = capacity;
	}

	public int capacity() {
		return capacity;
	}

	public MissionCargoResult add(MissionSalvageEntry entry) {
		Objects.requireNonNull(entry, "entry");
		if (contains(entry.id())) {
			return MissionCargoResult.DUPLICATE;
		}
		if (entry.missionCargoSize() > remainingCapacity()) {
			return MissionCargoResult.NO_SPACE;
		}
		entries.add(entry);
		return MissionCargoResult.ADDED;
	}

	public boolean contains(String entryId) {
		Objects.requireNonNull(entryId, "entryId");
		for (MissionSalvageEntry entry : entries) {
			if (entry.id().equals(entryId)) {
				return true;
			}
		}
		return false;
	}

	public int usedCapacity() {
		int total = 0;
		for (MissionSalvageEntry entry : entries) {
			total += entry.missionCargoSize();
		}
		return total;
	}

	public int remainingCapacity() {
		return capacity - usedCapacity();
	}

	public int totalValue() {
		int total = 0;
		for (MissionSalvageEntry entry : entries) {
			total += entry.value();
		}
		return total;
	}

	public List<MissionSalvageEntry> entries() {
		return Collections.unmodifiableList(entries);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		bundle.put(CAPACITY, capacity);
		bundle.put(ENTRY_COUNT, entries.size());
		for (int i = 0; i < entries.size(); i++) {
			storeEntry(bundle, i, entries.get(i));
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		capacity = bundle.contains(CAPACITY) ? bundle.getInt(CAPACITY) : DEFAULT_CAPACITY;
		if (capacity < 1) {
			capacity = DEFAULT_CAPACITY;
		}
		entries.clear();
		int entryCount = bundle.getInt(ENTRY_COUNT);
		for (int i = 0; i < entryCount; i++) {
			MissionSalvageEntry entry = restoreEntry(bundle, i);
			if (entry != null && add(entry) == MissionCargoResult.NO_SPACE) {
				break;
			}
		}
	}

	private static void storeEntry(Bundle bundle, int index, MissionSalvageEntry entry) {
		bundle.put(key(index, ID), entry.id());
		bundle.put(key(index, NAME_KEY), entry.nameKey());
		bundle.put(key(index, MISSION_CARGO_SIZE), entry.missionCargoSize());
		bundle.put(key(index, BASE_STORAGE_SIZE), entry.baseStorageSize());
		bundle.put(key(index, VALUE), entry.value());
		storeResourceYields(bundle, index, entry.resourceYields());
		storeUses(bundle, index, entry.uses());
	}

	private static MissionSalvageEntry restoreEntry(Bundle bundle, int index) {
		String id = bundle.getString(key(index, ID));
		String nameKey = bundle.getString(key(index, NAME_KEY));
		if (id.length() == 0 || nameKey.length() == 0) {
			return null;
		}
		return new MissionSalvageEntry(
				id,
				nameKey,
				bundle.getInt(key(index, MISSION_CARGO_SIZE)),
				bundle.getInt(key(index, BASE_STORAGE_SIZE)),
				bundle.getInt(key(index, VALUE)),
				restoreResourceYields(bundle, index),
				restoreUses(bundle, index));
	}

	private static void storeResourceYields(
			Bundle bundle,
			int index,
			Map<MissionResourceType, Integer> resourceYields) {
		String[] types = new String[resourceYields.size()];
		int[] amounts = new int[resourceYields.size()];
		int offset = 0;
		for (Map.Entry<MissionResourceType, Integer> yield : resourceYields.entrySet()) {
			types[offset] = yield.getKey().name();
			amounts[offset] = yield.getValue();
			offset++;
		}
		bundle.put(key(index, RESOURCE_TYPES), types);
		bundle.put(key(index, RESOURCE_AMOUNTS), amounts);
	}

	private static EnumMap<MissionResourceType, Integer> restoreResourceYields(
			Bundle bundle,
			int index) {
		EnumMap<MissionResourceType, Integer> restored = new EnumMap<>(MissionResourceType.class);
		String[] types = bundle.getStringArray(key(index, RESOURCE_TYPES));
		int[] amounts = bundle.getIntArray(key(index, RESOURCE_AMOUNTS));
		if (types == null || amounts == null) {
			return restored;
		}
		int length = Math.min(types.length, amounts.length);
		for (int i = 0; i < length; i++) {
			if (amounts[i] > 0) {
				restored.put(MissionResourceType.valueOf(types[i]), amounts[i]);
			}
		}
		return restored;
	}

	private static void storeUses(Bundle bundle, int index, Iterable<MissionSalvageUse> uses) {
		ArrayList<String> names = new ArrayList<>();
		for (MissionSalvageUse use : uses) {
			names.add(use.name());
		}
		bundle.put(key(index, USES), names.toArray(new String[0]));
	}

	private static EnumSet<MissionSalvageUse> restoreUses(Bundle bundle, int index) {
		String[] names = bundle.getStringArray(key(index, USES));
		EnumSet<MissionSalvageUse> uses = EnumSet.noneOf(MissionSalvageUse.class);
		if (names != null) {
			for (String name : names) {
				uses.add(MissionSalvageUse.valueOf(name));
			}
		}
		return uses;
	}

	private static String key(int index, String suffix) {
		return "entry_" + index + "_" + suffix;
	}
}
