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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearFireMode;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearSlot;

import org.junit.Test;

public class OperatorLoadoutResolverTest {

	@Test
	public void marineTutorialLoadoutResolvesCatalogGear() {
		ResolvedOperatorLoadout loadout = OperatorLoadoutResolver.resolve(
				OperatorProfiles.marine().tutorialLoadoutCache());

		assertEquals("tutorial.marine.first_room_cache", loadout.id());
		assertEquals(GearCatalog.MANUAL_PULSE_RIFLE, loadout.primaryWeapon().id());
		assertEquals(GearCatalog.SHOULDER_TURRET, loadout.supportGear().id());
		assertSame(GearSlot.PRIMARY_WEAPON, loadout.primaryWeapon().slot());
		assertSame(GearSlot.SUPPORT_GEAR, loadout.supportGear().slot());
		assertSame(GearFireMode.MANUAL, loadout.primaryWeapon().fireMode());
		assertSame(GearFireMode.AUTOMATIC, loadout.supportGear().fireMode());
		assertEquals(2, loadout.allGear().size());
		assertSame(loadout.primaryWeapon(), loadout.allGear().get(0));
		assertSame(loadout.supportGear(), loadout.allGear().get(1));
	}

	@Test
	public void resolvedGearListIsImmutable() {
		ResolvedOperatorLoadout loadout = OperatorLoadoutResolver.resolve(
				OperatorProfiles.marine().tutorialLoadoutCache());

		assertThrows(UnsupportedOperationException.class, () -> loadout.allGear().clear());
	}

	@Test
	public void resolverRejectsUnknownGearIds() {
		OperatorLoadoutCache cache = new OperatorLoadoutCache(
				"test.cache",
				"weapon.missing",
				GearCatalog.SHOULDER_TURRET);

		assertThrows(IllegalArgumentException.class, () -> OperatorLoadoutResolver.resolve(cache));
	}

	@Test
	public void resolverRejectsSlotMismatches() {
		OperatorLoadoutCache cache = new OperatorLoadoutCache(
				"test.cache",
				GearCatalog.SHOULDER_TURRET,
				GearCatalog.MANUAL_PULSE_RIFLE);

		assertThrows(IllegalArgumentException.class, () -> OperatorLoadoutResolver.resolve(cache));
	}
}
