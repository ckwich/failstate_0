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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.failstate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearDefinition;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

import org.junit.Test;

public class ManualPulseRifleTest {

	@Test
	public void rifleUsesManualPulseRifleCatalogDefinition() {
		ManualPulseRifle rifle = new ManualPulseRifle();
		GearDefinition definition = GearCatalog.byId(GearCatalog.MANUAL_PULSE_RIFLE);

		assertEquals(GearCatalog.MANUAL_PULSE_RIFLE, rifle.gearId());
		assertSame(definition, rifle.definition());
		assertEquals(definition.range(), rifle.range());
		assertEquals(definition.minDamage(), rifle.min(0));
		assertEquals(definition.maxDamage(), rifle.max(0));
		assertEquals(definition.minDamage(), rifle.min());
		assertEquals(definition.maxDamage(), rifle.max());
		assertEquals(ItemSpriteSheet.CROSSBOW, rifle.image);
		assertFalse(rifle.isUpgradable());
	}

	@Test
	public void rifleActionsKeepWeaponEquipAndAddManualShoot() {
		ManualPulseRifle rifle = new ManualPulseRifle();
		ArrayList<String> actions = rifle.actions(null);

		assertEquals(ManualPulseRifle.AC_SHOOT, rifle.defaultAction());
		assertTrue(rifle.usesTargeting);
		assertTrue(actions.contains(Item.AC_DROP));
		assertTrue(actions.contains(Item.AC_THROW));
		assertTrue(actions.contains(EquipableItem.AC_EQUIP));
		assertTrue(actions.contains(ManualPulseRifle.AC_SHOOT));
	}
}
