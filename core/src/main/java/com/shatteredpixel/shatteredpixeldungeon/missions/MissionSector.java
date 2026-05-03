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

import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class MissionSector {

	private final MissionSectorRole role;
	private final List<Room> rooms;
	private final boolean critical;
	private final boolean optional;
	private final int depthFromInsertion;

	public MissionSector(
			MissionSectorRole role,
			List<Room> rooms,
			boolean critical,
			boolean optional,
			int depthFromInsertion) {
		this.role = Objects.requireNonNull(role, "role");
		this.rooms = copyRooms(rooms);
		this.critical = critical;
		this.optional = optional;
		if (depthFromInsertion < 0) {
			throw new IllegalArgumentException("depthFromInsertion must be non-negative");
		}
		this.depthFromInsertion = depthFromInsertion;
	}

	public MissionSectorRole role() {
		return role;
	}

	public List<Room> rooms() {
		return rooms;
	}

	public boolean critical() {
		return critical;
	}

	public boolean optional() {
		return optional;
	}

	public int depthFromInsertion() {
		return depthFromInsertion;
	}

	private static List<Room> copyRooms(List<Room> rooms) {
		Objects.requireNonNull(rooms, "rooms");
		if (rooms.isEmpty()) {
			throw new IllegalArgumentException("rooms must not be empty");
		}
		ArrayList<Room> copy = new ArrayList<>(rooms.size());
		for (Room room : rooms) {
			copy.add(Objects.requireNonNull(room, "rooms must not contain null"));
		}
		return Collections.unmodifiableList(copy);
	}
}
