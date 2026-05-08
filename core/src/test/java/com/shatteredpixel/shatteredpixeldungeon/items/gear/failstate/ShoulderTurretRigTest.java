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

package com.shatteredpixel.shatteredpixeldungeon.items.gear.failstate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearDefinition;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearFireMode;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

import org.junit.Test;

public class ShoulderTurretRigTest {

	@Test
	public void turretRigUsesShoulderTurretDefinition() {
		ShoulderTurretRig turret = new ShoulderTurretRig();
		GearDefinition definition = GearCatalog.byId(GearCatalog.SHOULDER_TURRET);

		assertEquals(GearCatalog.SHOULDER_TURRET, turret.gearId());
		assertSame(definition, turret.definition());
		assertEquals(definition.range(), turret.range());
		assertEquals(definition.minDamage(), turret.minDamage());
		assertEquals(definition.maxDamage(), turret.maxDamage());
		assertEquals(definition.cooldownTurns(), turret.cooldownTurns());
		assertSame(GearFireMode.AUTOMATIC, turret.fireMode());
		assertEquals(ItemSpriteSheet.WAND_HOLDER, turret.image);
		assertFalse(turret.usesTargeting);
		assertFalse(turret.isUpgradable());
	}

	@Test
	public void turretRigDoesNotExposeManualTargetingActions() {
		ShoulderTurretRig turret = new ShoulderTurretRig();
		ArrayList<String> actions = turret.actions(null);

		assertEquals(null, turret.defaultAction());
		assertTrue(actions.contains(Item.AC_DROP));
		assertFalse(actions.contains(Item.AC_THROW));
	}
}
