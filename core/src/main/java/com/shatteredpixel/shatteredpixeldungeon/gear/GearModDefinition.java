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

package com.shatteredpixel.shatteredpixeldungeon.gear;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class GearModDefinition {

	private final String id;
	private final String nameKey;
	private final GearModStat stat;
	private final int amount;
	private final List<String> compatibleGearIds;

	public GearModDefinition(
			String id,
			String nameKey,
			GearModStat stat,
			int amount,
			String... compatibleGearIds) {
		this.id = requireText(id, "id");
		this.nameKey = requireText(nameKey, "nameKey");
		this.stat = Objects.requireNonNull(stat, "stat");
		if (amount == 0) {
			throw new IllegalArgumentException("amount must not be zero");
		}
		this.amount = amount;
		this.compatibleGearIds = copyCompatibleGearIds(compatibleGearIds);
	}

	public String id() {
		return id;
	}

	public String nameKey() {
		return nameKey;
	}

	public GearModStat stat() {
		return stat;
	}

	public int amount() {
		return amount;
	}

	public List<String> compatibleGearIds() {
		return compatibleGearIds;
	}

	public boolean compatibleWith(String gearId) {
		return compatibleGearIds.contains(GearCatalog.byId(gearId).id());
	}

	private static List<String> copyCompatibleGearIds(String[] compatibleGearIds) {
		if (compatibleGearIds == null || compatibleGearIds.length == 0) {
			throw new IllegalArgumentException("compatibleGearIds must not be empty");
		}
		ArrayList<String> copy = new ArrayList<>();
		for (String gearId : compatibleGearIds) {
			String canonicalId = GearCatalog.byId(gearId).id();
			if (!copy.contains(canonicalId)) {
				copy.add(canonicalId);
			}
		}
		return Collections.unmodifiableList(copy);
	}

	private static String requireText(String value, String name) {
		Objects.requireNonNull(value, name);
		if (value.trim().isEmpty()) {
			throw new IllegalArgumentException(name + " must not be blank");
		}
		return value;
	}
}
