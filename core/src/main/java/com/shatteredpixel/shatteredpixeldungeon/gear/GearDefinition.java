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

import java.util.Objects;

public final class GearDefinition {

	private final String id;
	private final String nameKey;
	private final GearSlot slot;
	private final GearFireMode fireMode;
	private final int range;
	private final int minDamage;
	private final int maxDamage;
	private final int cooldownTurns;

	public GearDefinition(
			String id,
			String nameKey,
			GearSlot slot,
			GearFireMode fireMode,
			int range,
			int minDamage,
			int maxDamage,
			int cooldownTurns) {
		this.id = requireText(id, "id");
		this.nameKey = requireText(nameKey, "nameKey");
		this.slot = Objects.requireNonNull(slot, "slot");
		this.fireMode = Objects.requireNonNull(fireMode, "fireMode");
		this.range = requireAtLeast(range, 0, "range");
		this.minDamage = requireAtLeast(minDamage, 1, "minDamage");
		this.maxDamage = requireAtLeast(maxDamage, this.minDamage, "maxDamage");
		this.cooldownTurns = requireAtLeast(cooldownTurns, 0, "cooldownTurns");
	}

	public String id() {
		return id;
	}

	public String nameKey() {
		return nameKey;
	}

	public GearSlot slot() {
		return slot;
	}

	public GearFireMode fireMode() {
		return fireMode;
	}

	public int range() {
		return range;
	}

	public int minDamage() {
		return minDamage;
	}

	public int maxDamage() {
		return maxDamage;
	}

	public int cooldownTurns() {
		return cooldownTurns;
	}

	private static String requireText(String value, String name) {
		Objects.requireNonNull(value, name);
		if (value.trim().isEmpty()) {
			throw new IllegalArgumentException(name + " must not be blank");
		}
		return value;
	}

	private static int requireAtLeast(int value, int minimum, String name) {
		if (value < minimum) {
			throw new IllegalArgumentException(name + " must be at least " + minimum);
		}
		return value;
	}
}
