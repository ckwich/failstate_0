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

import com.shatteredpixel.shatteredpixeldungeon.gear.GearDefinition;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ResolvedOperatorLoadout {

	private final String id;
	private final GearDefinition primaryWeapon;
	private final GearDefinition supportGear;
	private final List<GearDefinition> allGear;

	public ResolvedOperatorLoadout(String id, GearDefinition primaryWeapon, GearDefinition supportGear) {
		this.id = requireText(id, "id");
		this.primaryWeapon = Objects.requireNonNull(primaryWeapon, "primaryWeapon");
		this.supportGear = Objects.requireNonNull(supportGear, "supportGear");
		this.allGear = Collections.unmodifiableList(Arrays.asList(this.primaryWeapon, this.supportGear));
	}

	public String id() {
		return id;
	}

	public GearDefinition primaryWeapon() {
		return primaryWeapon;
	}

	public GearDefinition supportGear() {
		return supportGear;
	}

	public List<GearDefinition> allGear() {
		return allGear;
	}

	private static String requireText(String value, String name) {
		Objects.requireNonNull(value, name);
		if (value.trim().isEmpty()) {
			throw new IllegalArgumentException(name + " must not be blank");
		}
		return value;
	}
}
