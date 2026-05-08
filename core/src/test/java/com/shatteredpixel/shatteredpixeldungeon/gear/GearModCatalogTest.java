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

public class GearModCatalogTest {

	@Test
	public void catalogSeedsPulseRifleAndTurretMods() {
		GearModDefinition burstCapacitor = GearModCatalog.byId(GearModCatalog.PULSE_RIFLE_BURST_CAPACITOR);
		GearModDefinition armorPiercer = GearModCatalog.byId(GearModCatalog.PULSE_RIFLE_ARMOR_PIERCER);
		GearModDefinition heatSink = GearModCatalog.byId(GearModCatalog.SHOULDER_TURRET_HEAT_SINK);

		assertEquals("mod.manual_pulse_rifle.burst_capacitor", burstCapacitor.id());
		assertEquals("gear_mod.manual_pulse_rifle.burst_capacitor.name", burstCapacitor.nameKey());
		assertSame(GearModStat.PROJECTILE_COUNT, burstCapacitor.stat());
		assertEquals(1, burstCapacitor.amount());
		assertTrue(burstCapacitor.compatibleWith(GearCatalog.MANUAL_PULSE_RIFLE));
		assertFalse(burstCapacitor.compatibleWith(GearCatalog.SHOULDER_TURRET));

		assertSame(GearModStat.PIERCE_COUNT, armorPiercer.stat());
		assertEquals(1, armorPiercer.amount());
		assertTrue(armorPiercer.compatibleWith(GearCatalog.MANUAL_PULSE_RIFLE));

		assertSame(GearModStat.COOLDOWN_TURNS, heatSink.stat());
		assertEquals(-1, heatSink.amount());
		assertTrue(heatSink.compatibleWith(GearCatalog.SHOULDER_TURRET));
	}

	@Test
	public void catalogFiltersModsByCompatibleGear() {
		assertEquals(2, GearModCatalog.forGear(GearCatalog.MANUAL_PULSE_RIFLE).size());
		assertTrue(GearModCatalog.forGear(GearCatalog.MANUAL_PULSE_RIFLE)
				.contains(GearModCatalog.byId(GearModCatalog.PULSE_RIFLE_BURST_CAPACITOR)));
		assertTrue(GearModCatalog.forGear(GearCatalog.MANUAL_PULSE_RIFLE)
				.contains(GearModCatalog.byId(GearModCatalog.PULSE_RIFLE_ARMOR_PIERCER)));

		assertEquals(1, GearModCatalog.forGear(GearCatalog.SHOULDER_TURRET).size());
		assertTrue(GearModCatalog.forGear(GearCatalog.SHOULDER_TURRET)
				.contains(GearModCatalog.byId(GearModCatalog.SHOULDER_TURRET_HEAT_SINK)));
	}

	@Test
	public void catalogCollectionsAreImmutableAndRejectUnknownIds() {
		assertThrows(UnsupportedOperationException.class, () -> GearModCatalog.all().clear());
		assertThrows(UnsupportedOperationException.class, () ->
				GearModCatalog.forGear(GearCatalog.MANUAL_PULSE_RIFLE).clear());
		assertThrows(IllegalArgumentException.class, () -> GearModCatalog.byId("mod.missing"));
		assertThrows(IllegalArgumentException.class, () -> GearModCatalog.forGear("gear.missing"));
	}

	@Test
	public void gearModDefinitionRejectsInvalidValues() {
		assertThrows(IllegalArgumentException.class, () ->
				new GearModDefinition("", "gear_mod.test.name", GearModStat.PROJECTILE_COUNT, 1,
						GearCatalog.MANUAL_PULSE_RIFLE));
		assertThrows(IllegalArgumentException.class, () ->
				new GearModDefinition("mod.test", "", GearModStat.PROJECTILE_COUNT, 1,
						GearCatalog.MANUAL_PULSE_RIFLE));
		assertThrows(IllegalArgumentException.class, () ->
				new GearModDefinition("mod.test", "gear_mod.test.name", GearModStat.PROJECTILE_COUNT, 0,
						GearCatalog.MANUAL_PULSE_RIFLE));
		assertThrows(IllegalArgumentException.class, () ->
				new GearModDefinition("mod.test", "gear_mod.test.name", GearModStat.PROJECTILE_COUNT, 1));
		assertThrows(IllegalArgumentException.class, () ->
				new GearModDefinition("mod.test", "gear_mod.test.name", GearModStat.PROJECTILE_COUNT, 1,
						"gear.missing"));
	}
}
