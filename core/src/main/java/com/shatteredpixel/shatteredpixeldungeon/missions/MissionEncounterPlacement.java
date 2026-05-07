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

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;

import java.util.Objects;

public final class MissionEncounterPlacement {

	private final int id;
	private final MissionEncounterRole role;
	private final int cell;
	private final Class<? extends Mob> mobClass;

	public MissionEncounterPlacement(
			int id,
			MissionEncounterRole role,
			int cell,
			Class<? extends Mob> mobClass) {
		if (id <= 0) {
			throw new IllegalArgumentException("id must be positive");
		}
		if (cell < 0) {
			throw new IllegalArgumentException("cell must be non-negative");
		}
		this.id = id;
		this.role = Objects.requireNonNull(role, "role");
		this.cell = cell;
		this.mobClass = Objects.requireNonNull(mobClass, "mobClass");
	}

	public int id() {
		return id;
	}

	public MissionEncounterRole role() {
		return role;
	}

	public int cell() {
		return cell;
	}

	public Class<? extends Mob> mobClass() {
		return mobClass;
	}
}
