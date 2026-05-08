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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GearCatalogTest {

	@Test
	public void marineStarterGearDefinitionsAreCataloged() {
		GearDefinition rifle = GearCatalog.byId("weapon.manual_pulse_rifle");
		GearDefinition turret = GearCatalog.byId("gear.shoulder_turret");

		assertEquals("weapon.manual_pulse_rifle", rifle.id());
		assertEquals("gear.manual_pulse_rifle.name", rifle.nameKey());
		assertSame(GearSlot.PRIMARY_WEAPON, rifle.slot());
		assertSame(GearFireMode.MANUAL, rifle.fireMode());
		assertEquals(6, rifle.range());
		assertEquals(3, rifle.minDamage());
		assertEquals(7, rifle.maxDamage());
		assertEquals(0, rifle.cooldownTurns());

		assertEquals("gear.shoulder_turret", turret.id());
		assertEquals("gear.shoulder_turret.name", turret.nameKey());
		assertSame(GearSlot.SUPPORT_GEAR, turret.slot());
		assertSame(GearFireMode.AUTOMATIC, turret.fireMode());
		assertEquals(5, turret.range());
		assertEquals(1, turret.minDamage());
		assertEquals(3, turret.maxDamage());
		assertEquals(3, turret.cooldownTurns());
	}

	@Test
	public void catalogRejectsUnknownGearIds() {
		assertTrue(GearCatalog.containsId("weapon.manual_pulse_rifle"));
		assertTrue(GearCatalog.containsId("gear.shoulder_turret"));
		assertFalse(GearCatalog.containsId("gear.missing"));
		assertThrows(IllegalArgumentException.class, () -> GearCatalog.byId("gear.missing"));
	}

	@Test
	public void catalogListIsImmutable() {
		assertThrows(UnsupportedOperationException.class, () -> GearCatalog.all().clear());
	}

	@Test
	public void gearDefinitionRejectsInvalidValues() {
		assertThrows(IllegalArgumentException.class, () ->
				new GearDefinition("", "gear.test.name", GearSlot.PRIMARY_WEAPON, GearFireMode.MANUAL, 1, 1, 1, 0));
		assertThrows(IllegalArgumentException.class, () ->
				new GearDefinition("gear.test", "", GearSlot.PRIMARY_WEAPON, GearFireMode.MANUAL, 1, 1, 1, 0));
		assertThrows(IllegalArgumentException.class, () ->
				new GearDefinition("gear.test", "gear.test.name", GearSlot.PRIMARY_WEAPON, GearFireMode.MANUAL, -1, 1, 1, 0));
		assertThrows(IllegalArgumentException.class, () ->
				new GearDefinition("gear.test", "gear.test.name", GearSlot.PRIMARY_WEAPON, GearFireMode.MANUAL, 1, 0, 1, 0));
		assertThrows(IllegalArgumentException.class, () ->
				new GearDefinition("gear.test", "gear.test.name", GearSlot.PRIMARY_WEAPON, GearFireMode.MANUAL, 1, 2, 1, 0));
		assertThrows(IllegalArgumentException.class, () ->
				new GearDefinition("gear.test", "gear.test.name", GearSlot.PRIMARY_WEAPON, GearFireMode.MANUAL, 1, 1, 1, -1));
	}
}
