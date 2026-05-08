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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.items.gear.failstate.ShoulderTurretRig;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.failstate.ManualPulseRifle;

import org.junit.Test;

public class RunLoadoutTest {

	@Test
	public void marineStarterRunLoadoutSlotsPrimaryWeaponAndSupportGear() {
		ResolvedOperatorLoadout resolved = OperatorLoadoutResolver.resolve(
				OperatorProfiles.marine().tutorialLoadoutCache());
		RunLoadout loadout = RunLoadout.from(resolved);

		assertTrue(loadout.primaryWeapon() instanceof ManualPulseRifle);
		assertFalse(loadout.hasSecondaryWeapon());
		assertEquals(null, loadout.secondaryWeapon());
		assertTrue(loadout.supportGear() instanceof ShoulderTurretRig);
		assertEquals(2, loadout.allItems().size());
		assertSame(loadout.primaryWeapon(), loadout.allItems().get(0));
		assertSame(loadout.supportGear(), loadout.allItems().get(1));
	}

	@Test
	public void runLoadoutCanRepresentTwoWeapons() {
		Weapon primary = new ManualPulseRifle();
		Weapon secondary = new ManualPulseRifle();
		ShoulderTurretRig support = new ShoulderTurretRig();
		RunLoadout loadout = RunLoadout.of(primary, secondary, support);

		assertSame(primary, loadout.primaryWeapon());
		assertSame(secondary, loadout.secondaryWeapon());
		assertTrue(loadout.hasSecondaryWeapon());
		assertSame(support, loadout.supportGear());
		assertEquals(3, loadout.allItems().size());
	}

	@Test
	public void allItemsListIsImmutable() {
		RunLoadout loadout = RunLoadout.from(OperatorLoadoutResolver.resolve(
				OperatorProfiles.marine().tutorialLoadoutCache()));

		assertThrows(UnsupportedOperationException.class, () -> loadout.allItems().clear());
	}

	@Test
	public void runLoadoutRejectsMissingRequiredSlots() {
		assertThrows(NullPointerException.class, () -> RunLoadout.from(null));
		assertThrows(NullPointerException.class, () ->
				RunLoadout.of(null, null, new ShoulderTurretRig()));
		assertThrows(NullPointerException.class, () ->
				RunLoadout.of(new ManualPulseRifle(), null, null));
	}
}
