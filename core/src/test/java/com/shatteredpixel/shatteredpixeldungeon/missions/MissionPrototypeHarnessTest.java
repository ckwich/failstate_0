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

package com.shatteredpixel.shatteredpixeldungeon.missions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.watabou.noosa.Game;

import org.junit.BeforeClass;
import org.junit.Test;

public class MissionPrototypeHarnessTest {

	@BeforeClass
	public static void setUpGameVersion() {
		Game.version = "test";
		Game.versionCode = ShatteredPixelDungeon.v3_3_0;
	}

	@Test
	public void harnessRunsTargetedMissionAndReportsPlayableMetrics() {
		MissionPrototypeHarnessReport report = new MissionPrototypeHarness()
				.run(1123581321L, MissionResourceType.BIOMASS);

		assertEquals("operator.marine", report.operatorId());
		assertEquals(GearCatalog.MANUAL_PULSE_RIFLE, report.primaryWeaponGearId());
		assertEquals(GearCatalog.SHOULDER_TURRET, report.supportGearId());
		assertEquals(2, report.loadoutItemCount());
		assertEquals(6, report.primaryWeaponRange());
		assertEquals(3, report.supportGearCooldownTurns());
		assertEquals(MissionResourceType.BIOMASS, report.targetResource());
		assertEquals("quarantine_med_bay_fragment.bio_stores", report.profileId());
		assertTrue(report.availableMissionCountBeforeRun() > 0);
		assertTrue(report.availableMissionCountAfterRun() > 0);
		assertTrue(report.fixtureCount() > 0);
		assertTrue(report.criticalPathDistance() > 0);
		assertTrue(report.alertValueAfterSearch() > 0);
		assertTrue(report.extractionSuccess());
		assertEquals(1, report.cargoEntries());
		assertTrue(report.cargoValue() > 0);
		assertTrue(report.totalStationResources() > 0);
	}

	@Test
	public void harnessPrefersPrimaryResourceBiasWhenSeveralProfilesMatch() {
		MissionPrototypeHarnessReport report = new MissionPrototypeHarness()
				.run(1123581321L, MissionResourceType.SCRAP_ALLOY);

		assertEquals("industrial_wreckage.freighter_spine", report.profileId());
	}

	@Test
	public void harnessRejectsNullTargetResource() {
		assertThrows(NullPointerException.class, () ->
				new MissionPrototypeHarness().run(1123581321L, null));
	}
}
