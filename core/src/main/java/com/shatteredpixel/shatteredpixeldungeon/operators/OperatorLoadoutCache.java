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

package com.shatteredpixel.shatteredpixeldungeon.operators;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class OperatorLoadoutCache {

	private final String id;
	private final String primaryWeaponId;
	private final String supportGearId;
	private final List<String> itemIds;

	public OperatorLoadoutCache(String id, String primaryWeaponId, String supportGearId) {
		this.id = requireText(id, "id");
		this.primaryWeaponId = requireText(primaryWeaponId, "primaryWeaponId");
		this.supportGearId = requireText(supportGearId, "supportGearId");
		this.itemIds = Collections.unmodifiableList(Arrays.asList(
				this.primaryWeaponId,
				this.supportGearId));
	}

	public String id() {
		return id;
	}

	public String primaryWeaponId() {
		return primaryWeaponId;
	}

	public String supportGearId() {
		return supportGearId;
	}

	public List<String> itemIds() {
		return itemIds;
	}

	private static String requireText(String value, String name) {
		Objects.requireNonNull(value, name);
		if (value.trim().isEmpty()) {
			throw new IllegalArgumentException(name + " must not be blank");
		}
		return value;
	}
}
