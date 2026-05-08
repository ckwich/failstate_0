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
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.gear.failstate.ShoulderTurretRig;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.failstate.ManualPulseRifle;

import org.junit.Test;

public class GearItemFactoryTest {

	@Test
	public void factoryCreatesManualPulseRifleFromCatalogId() {
		Item item = GearItemFactory.createById(GearCatalog.MANUAL_PULSE_RIFLE);

		assertTrue(item instanceof ManualPulseRifle);
		assertEquals(GearCatalog.MANUAL_PULSE_RIFLE, ((ManualPulseRifle) item).gearId());
	}

	@Test
	public void factoryCreatesShoulderTurretFromCatalogDefinition() {
		Item item = GearItemFactory.create(GearCatalog.byId(GearCatalog.SHOULDER_TURRET));

		assertTrue(item instanceof ShoulderTurretRig);
		assertEquals(GearCatalog.SHOULDER_TURRET, ((ShoulderTurretRig) item).gearId());
		assertSame(GearCatalog.byId(GearCatalog.SHOULDER_TURRET), ((ShoulderTurretRig) item).definition());
	}

	@Test
	public void factoryRejectsUnknownCatalogIds() {
		assertThrows(IllegalArgumentException.class, () -> GearItemFactory.createById("gear.missing"));
	}

	@Test
	public void factoryRejectsUnsupportedDefinitions() {
		GearDefinition unsupported = new GearDefinition(
				"gear.unsupported",
				"gear.unsupported.name",
				GearSlot.SUPPORT_GEAR,
				GearFireMode.PASSIVE,
				0,
				1,
				1,
				0);

		assertThrows(IllegalArgumentException.class, () -> GearItemFactory.create(unsupported));
	}
}
