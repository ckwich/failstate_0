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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DM100;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gnoll;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Rat;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Slime;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Snake;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Swarm;
import com.watabou.utils.Random;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class MissionEnemyPools {

	private static final int MIN_DANGER_BAND = 1;
	private static final int MAX_DANGER_BAND = 5;

	private static final List<Class<? extends Mob>> INFESTED_LIGHT =
			immutablePool(Rat.class, Rat.class, Snake.class, Swarm.class);
	private static final List<Class<? extends Mob>> SECURITY_DRONES =
			immutablePool(DM100.class, DM100.class, Gnoll.class);
	private static final List<Class<? extends Mob>> BIOHAZARD_LIGHT =
			immutablePool(Slime.class, Swarm.class, Rat.class);
	private static final List<Class<? extends Mob>> MIXED_DERELICT =
			immutablePool(Rat.class, Snake.class, Swarm.class, DM100.class);

	private MissionEnemyPools() {
	}

	public static List<Class<? extends Mob>> rotation(MissionEnemyTable table, int dangerBand) {
		Objects.requireNonNull(table, "table");
		requireDangerBand(dangerBand);
		switch (table) {
			case INFESTED_LIGHT:
				return INFESTED_LIGHT;
			case SECURITY_DRONES:
				return SECURITY_DRONES;
			case BIOHAZARD_LIGHT:
				return BIOHAZARD_LIGHT;
			case MIXED_DERELICT:
				return MIXED_DERELICT;
			default:
				throw new IllegalArgumentException("Unhandled mission enemy table: " + table);
		}
	}

	public static Class<? extends Mob> randomMobClass(MissionProfile profile) {
		Objects.requireNonNull(profile, "profile");
		return Random.element(rotation(profile.enemyTable(), profile.dangerBand()));
	}

	public static int initialSpawnCount(MissionProfile profile) {
		Objects.requireNonNull(profile, "profile");
		int baseCount = 2 + profile.dangerBand();
		switch (profile.missionSize()) {
			case POC:
				return baseCount;
			case STANDARD:
				return baseCount + 4;
			case LARGE:
				return baseCount + 8;
			case EXPEDITION:
				return baseCount + 12;
			default:
				throw new IllegalArgumentException("Unhandled mission size: " + profile.missionSize());
		}
	}

	@SafeVarargs
	private static List<Class<? extends Mob>> immutablePool(Class<? extends Mob>... mobClasses) {
		return Collections.unmodifiableList(Arrays.asList(mobClasses));
	}

	private static void requireDangerBand(int dangerBand) {
		if (dangerBand < MIN_DANGER_BAND || dangerBand > MAX_DANGER_BAND) {
			throw new IllegalArgumentException(
					"dangerBand must be between " + MIN_DANGER_BAND + " and " + MAX_DANGER_BAND);
		}
	}
}
