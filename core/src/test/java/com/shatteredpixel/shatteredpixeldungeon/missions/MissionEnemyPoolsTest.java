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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class MissionEnemyPoolsTest {

	@Test
	public void infestedLightPoolIsNotTheDepthOneDungeonRotation() {
		List<Class<? extends Mob>> pool = MissionEnemyPools.rotation(
				MissionEnemyTable.INFESTED_LIGHT,
				1);

		assertTrue(pool.contains(Swarm.class));
		assertEquals(Arrays.asList(Rat.class, Rat.class, Snake.class, Swarm.class), pool);
	}

	@Test
	public void allAuthoredEnemyTablesResolveToConfiguredPools() {
		for (MissionEnemyTable table : MissionEnemyTable.values()) {
			assertTrue(MissionEnemyPools.rotation(table, 1).size() > 0);
		}
	}

	@Test
	public void initialSpawnCountScalesWithMissionDanger() {
		assertEquals(3, MissionEnemyPools.initialSpawnCount(
				MissionProfiles.industrialWreckageFreighterSpine()));
	}

	@Test
	public void rejectsOutOfRangeDangerBands() {
		assertThrows(IllegalArgumentException.class, () ->
				MissionEnemyPools.rotation(MissionEnemyTable.INFESTED_LIGHT, 0));
		assertThrows(IllegalArgumentException.class, () ->
				MissionEnemyPools.rotation(MissionEnemyTable.INFESTED_LIGHT, 6));
	}
}
