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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivity;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfiles;
import com.watabou.noosa.Game;
import com.watabou.utils.BArray;
import com.watabou.utils.Random;

import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayDeque;

public class ExternalMissionLevelTest {

	@BeforeClass
	public static void setUpGameVersion() {
		Game.version = "test";
	}

	@Test
	public void createsIndustrialWreckageMissionWithConnectedEntranceAndExit() {
		Dungeon.seed = 123456789L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());

		level.create();

		assertTrue(level.length() > 0);
		assertNotEquals(level.entrance(), level.exit());
		assertTrue(MissionConnectivity.inspect(
				BArray.or(level.passable, level.avoid, null),
				level.width(),
				level.entrance(),
				level.exit(),
				level.exit()).valid);
	}

	@Test
	public void defaultConstructorCreatesConnectedIndustrialWreckageMission() {
		Dungeon.seed = 987654321L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		ExternalMissionLevel level = new ExternalMissionLevel();

		level.create();

		assertTrue(level.length() > 0);
		assertTrue(MissionConnectivity.inspect(
				BArray.or(level.passable, level.avoid, null),
				level.width(),
				level.entrance(),
				level.exit(),
				level.exit()).valid);
	}

	@Test
	public void throwsClearExceptionWhenRouteValidationCannotSucceed() {
		Dungeon.seed = 1357913579L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;
		int initialGeneratorStackSize = generatorStackSize();

		InvalidRouteMissionLevel level = new InvalidRouteMissionLevel();

		try {
			level.create();
			fail("Expected external mission generation failure");
		} catch (IllegalStateException e) {
			assertTrue(e.getMessage().contains("external mission generation failed after 100 attempts"));
			assertTrue(level.routeValidationAttempts() > 1);
			assertTrue(level.routeValidationAttempts() <= 100);
		}

		assertEquals(initialGeneratorStackSize, generatorStackSize());

		ExternalMissionLevel nextLevel = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		nextLevel.create();

		assertTrue(nextLevel.length() > 0);
		assertTrue(MissionConnectivity.inspect(
				BArray.or(nextLevel.passable, nextLevel.avoid, null),
				nextLevel.width(),
				nextLevel.entrance(),
				nextLevel.exit(),
				nextLevel.exit()).valid);
	}

	private static class InvalidRouteMissionLevel extends ExternalMissionLevel {

		private int routeValidationAttempts;

		@Override
		protected boolean hasValidMissionRoute() {
			routeValidationAttempts++;
			return false;
		}

		private int routeValidationAttempts() {
			return routeValidationAttempts;
		}
	}

	@SuppressWarnings("unchecked")
	private static int generatorStackSize() {
		try {
			Field generators = Random.class.getDeclaredField("generators");
			generators.setAccessible(true);
			return ((ArrayDeque<java.util.Random>) generators.get(null)).size();
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}
}
