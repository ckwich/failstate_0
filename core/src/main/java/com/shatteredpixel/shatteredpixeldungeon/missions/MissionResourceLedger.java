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

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class MissionResourceLedger implements Bundlable {

	private static final String RESOURCE_TYPES = "resource_types";
	private static final String RESOURCE_AMOUNTS = "resource_amounts";

	private final EnumMap<MissionResourceType, Integer> amounts = new EnumMap<>(MissionResourceType.class);

	public MissionResourceLedger add(MissionResourceType type, int amount) {
		Objects.requireNonNull(type, "type");
		if (amount < 0) {
			throw new IllegalArgumentException("amount must be non-negative");
		}
		if (amount == 0) {
			return this;
		}
		amounts.put(type, amount(type) + amount);
		return this;
	}

	public MissionResourceLedger add(MissionResourceLedger other) {
		Objects.requireNonNull(other, "other");
		for (Map.Entry<MissionResourceType, Integer> entry : other.amounts.entrySet()) {
			add(entry.getKey(), entry.getValue());
		}
		return this;
	}

	public int amount(MissionResourceType type) {
		Objects.requireNonNull(type, "type");
		Integer amount = amounts.get(type);
		return amount == null ? 0 : amount;
	}

	public boolean isEmpty() {
		return amounts.isEmpty();
	}

	public MissionResourceLedger copy() {
		MissionResourceLedger copy = new MissionResourceLedger();
		copy.amounts.putAll(amounts);
		return copy;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		String[] types = new String[amounts.size()];
		int[] resourceAmounts = new int[amounts.size()];
		int index = 0;
		for (Map.Entry<MissionResourceType, Integer> entry : amounts.entrySet()) {
			types[index] = entry.getKey().name();
			resourceAmounts[index] = entry.getValue();
			index++;
		}
		bundle.put(RESOURCE_TYPES, types);
		bundle.put(RESOURCE_AMOUNTS, resourceAmounts);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		amounts.clear();
		String[] types = bundle.getStringArray(RESOURCE_TYPES);
		int[] resourceAmounts = bundle.getIntArray(RESOURCE_AMOUNTS);
		if (types == null || resourceAmounts == null) {
			return;
		}
		int length = Math.min(types.length, resourceAmounts.length);
		for (int i = 0; i < length; i++) {
			if (resourceAmounts[i] > 0) {
				amounts.put(MissionResourceType.valueOf(types[i]), resourceAmounts[i]);
			}
		}
	}
}
