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
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;

import java.util.List;

import org.junit.Test;

public class OperatorProfilesTest {

	@Test
	public void starterOperatorIsMarineWithPrototypeTalentScaffold() {
		OperatorProfile marine = OperatorProfiles.starter();

		assertEquals("operator.marine", marine.id());
		assertSame(OperatorRole.MARINE, marine.role());
		assertEquals("operators.marine.name", marine.nameKey());
		assertSame(HeroClass.WARRIOR, marine.talentScaffold());
		assertEquals(2, marine.subclassScaffolds().size());
		assertTrue(marine.subclassScaffolds().contains(HeroSubClass.BERSERKER));
		assertTrue(marine.subclassScaffolds().contains(HeroSubClass.GLADIATOR));
	}

	@Test
	public void marineTutorialCacheCarriesPulseRifleAndShoulderTurret() {
		OperatorLoadoutCache cache = OperatorProfiles.marine().tutorialLoadoutCache();

		assertEquals("tutorial.marine.first_room_cache", cache.id());
		assertEquals("weapon.manual_pulse_rifle", cache.primaryWeaponId());
		assertEquals("gear.shoulder_turret", cache.supportGearId());
		assertEquals(2, cache.itemIds().size());
		assertTrue(cache.itemIds().contains("weapon.manual_pulse_rifle"));
		assertTrue(cache.itemIds().contains("gear.shoulder_turret"));
	}

	@Test
	public void operatorProfileCollectionsAreImmutable() {
		OperatorProfile marine = OperatorProfiles.marine();
		List<HeroSubClass> subclassScaffolds = marine.subclassScaffolds();
		List<String> itemIds = marine.tutorialLoadoutCache().itemIds();

		assertThrows(UnsupportedOperationException.class, () ->
				subclassScaffolds.add(HeroSubClass.SNIPER));
		assertThrows(UnsupportedOperationException.class, () ->
				itemIds.add("gear.extra"));
		assertThrows(UnsupportedOperationException.class, () ->
				OperatorProfiles.all().clear());
	}

	@Test
	public void byIdFindsAuthoredOperator() {
		assertSame(OperatorProfiles.marine(), OperatorProfiles.byId("operator.marine"));
		assertThrows(IllegalArgumentException.class, () -> OperatorProfiles.byId("operator.missing"));
	}
}
