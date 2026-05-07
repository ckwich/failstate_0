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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class OperatorProfiles {

	private static final OperatorProfile MARINE = new OperatorProfile(
			"operator.marine",
			OperatorRole.MARINE,
			"operators.marine.name",
			HeroClass.WARRIOR,
			Arrays.asList(HeroSubClass.BERSERKER, HeroSubClass.GLADIATOR),
			new OperatorLoadoutCache(
					"tutorial.marine.first_room_cache",
					"weapon.manual_pulse_rifle",
					"gear.shoulder_turret"));

	private static final List<OperatorProfile> ALL = Collections.unmodifiableList(
			Collections.singletonList(MARINE));

	private OperatorProfiles() {
	}

	public static OperatorProfile starter() {
		return MARINE;
	}

	public static OperatorProfile marine() {
		return MARINE;
	}

	public static List<OperatorProfile> all() {
		return ALL;
	}

	public static OperatorProfile byId(String id) {
		Objects.requireNonNull(id, "id");
		for (OperatorProfile profile : ALL) {
			if (profile.id().equals(id)) {
				return profile;
			}
		}
		throw new IllegalArgumentException("Unknown operator profile id: " + id);
	}
}
