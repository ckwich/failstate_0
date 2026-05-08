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

import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearDefinition;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearSlot;

import java.util.Objects;

public final class OperatorLoadoutResolver {

	private OperatorLoadoutResolver() {
	}

	public static ResolvedOperatorLoadout resolve(OperatorLoadoutCache cache) {
		Objects.requireNonNull(cache, "cache");
		GearDefinition primaryWeapon = GearCatalog.byId(cache.primaryWeaponId());
		GearDefinition supportGear = GearCatalog.byId(cache.supportGearId());

		requireSlot(primaryWeapon, GearSlot.PRIMARY_WEAPON, "primaryWeaponId");
		requireSlot(supportGear, GearSlot.SUPPORT_GEAR, "supportGearId");

		return new ResolvedOperatorLoadout(cache.id(), primaryWeapon, supportGear);
	}

	private static void requireSlot(GearDefinition definition, GearSlot expected, String fieldName) {
		if (definition.slot() != expected) {
			throw new IllegalArgumentException(fieldName + " must resolve to " + expected
					+ ": " + definition.id() + " is " + definition.slot());
		}
	}
}
