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

import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.failstate.ShoulderTurretRig;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.failstate.ManualPulseRifle;

import java.util.List;

import org.junit.Test;

public class OperatorLoadoutMaterializerTest {

	@Test
	public void materializerCreatesItemsInResolvedLoadoutOrder() {
		ResolvedOperatorLoadout loadout = OperatorLoadoutResolver.resolve(
				OperatorProfiles.marine().tutorialLoadoutCache());
		List<Item> items = OperatorLoadoutMaterializer.materializeItems(loadout);

		assertTrue(items.get(0) instanceof ManualPulseRifle);
		assertTrue(items.get(1) instanceof ShoulderTurretRig);
		assertSame(loadout.primaryWeapon(), ((ManualPulseRifle) items.get(0)).definition());
		assertSame(loadout.supportGear(), ((ShoulderTurretRig) items.get(1)).definition());
	}

	@Test
	public void materializedItemsAreFreshAndListIsImmutable() {
		ResolvedOperatorLoadout loadout = OperatorLoadoutResolver.resolve(
				OperatorProfiles.marine().tutorialLoadoutCache());
		List<Item> firstItems = OperatorLoadoutMaterializer.materializeItems(loadout);
		List<Item> secondItems = OperatorLoadoutMaterializer.materializeItems(loadout);

		assertNotSame(firstItems.get(0), secondItems.get(0));
		assertNotSame(firstItems.get(1), secondItems.get(1));
		assertThrows(UnsupportedOperationException.class, () -> firstItems.clear());
	}

	@Test
	public void materializerRejectsNullLoadout() {
		assertThrows(NullPointerException.class, () -> OperatorLoadoutMaterializer.materializeItems(null));
	}
}
