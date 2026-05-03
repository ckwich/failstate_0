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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class MissionSectorPlan {

	private final List<MissionSector> sectors;
	private final Room insertionRoom;
	private final Room objectiveRoom;
	private final Room exfilRoom;
	private final List<Room> criticalPathRooms;

	private MissionSectorPlan(
			List<MissionSector> sectors,
			Room insertionRoom,
			Room objectiveRoom,
			Room exfilRoom,
			List<Room> criticalPathRooms) {
		this.sectors = Collections.unmodifiableList(new ArrayList<>(sectors));
		this.insertionRoom = Objects.requireNonNull(insertionRoom, "insertionRoom");
		this.objectiveRoom = Objects.requireNonNull(objectiveRoom, "objectiveRoom");
		this.exfilRoom = Objects.requireNonNull(exfilRoom, "exfilRoom");
		this.criticalPathRooms = Collections.unmodifiableList(new ArrayList<>(criticalPathRooms));
	}

	public static MissionSectorPlan fromRooms(List<Room> rooms) {
		List<Room> roomList = copyRooms(rooms);
		Set<Room> roomSet = Collections.newSetFromMap(new IdentityHashMap<Room, Boolean>());
		roomSet.addAll(roomList);
		Room insertion = findAnchor(roomList, Anchor.INSERTION);
		Room exfil = findAnchor(roomList, Anchor.EXFIL);
		BfsResult fromInsertion = bfs(insertion, roomSet);
		if (!fromInsertion.distanceByRoom.containsKey(exfil)) {
			throw new IllegalArgumentException("exfil room must be reachable from insertion room");
		}

		Room objective = chooseObjective(roomList, insertion, exfil, fromInsertion);
		List<Room> insertionToObjective = reconstructPath(insertion, objective, fromInsertion.parentByRoom);
		BfsResult fromObjective = bfs(objective, roomSet);
		if (!fromObjective.distanceByRoom.containsKey(exfil)) {
			throw new IllegalArgumentException("exfil room must be reachable from objective room");
		}
		List<Room> objectiveToExfil = reconstructPath(objective, exfil, fromObjective.parentByRoom);
		List<Room> criticalPath = combinePaths(insertionToObjective, objectiveToExfil);
		Set<Room> criticalRooms = Collections.newSetFromMap(new IdentityHashMap<Room, Boolean>());
		criticalRooms.addAll(criticalPath);

		List<MissionSector> sectors = new ArrayList<>();
		sectors.add(new MissionSector(
				MissionSectorRole.INSERTION,
				Collections.singletonList(insertion),
				true,
				false,
				depth(fromInsertion, insertion)));

		List<Room> approachRooms = new ArrayList<>();
		for (Room room : criticalPath) {
			if (room != insertion && room != objective && room != exfil) {
				approachRooms.add(room);
			}
		}
		if (!approachRooms.isEmpty()) {
			sectors.add(new MissionSector(
					MissionSectorRole.APPROACH,
					approachRooms,
					true,
					false,
					minDepth(fromInsertion, approachRooms)));
		}

		sectors.add(new MissionSector(
				MissionSectorRole.OBJECTIVE,
				Collections.singletonList(objective),
				true,
				false,
				depth(fromInsertion, objective)));
		sectors.add(new MissionSector(
				MissionSectorRole.EXFIL,
				Collections.singletonList(exfil),
				true,
				false,
				depth(fromInsertion, exfil)));

		List<Room> branchRooms = new ArrayList<>();
		for (Room room : roomList) {
			if (fromInsertion.distanceByRoom.containsKey(room) && !criticalRooms.contains(room)) {
				branchRooms.add(room);
			}
		}
		if (!branchRooms.isEmpty()) {
			sectors.add(new MissionSector(
					MissionSectorRole.LOOT_BRANCH,
					branchRooms,
					false,
					true,
					minDepth(fromInsertion, branchRooms)));
		}

		return new MissionSectorPlan(sectors, insertion, objective, exfil, criticalPath);
	}

	public List<MissionSector> sectors() {
		return sectors;
	}

	public MissionSector requiredSector(MissionSectorRole role) {
		Objects.requireNonNull(role, "role");
		for (MissionSector sector : sectors) {
			if (sector.role() == role) {
				return sector;
			}
		}
		throw new IllegalArgumentException("Missing mission sector: " + role);
	}

	public boolean hasSector(MissionSectorRole role) {
		Objects.requireNonNull(role, "role");
		for (MissionSector sector : sectors) {
			if (sector.role() == role) {
				return true;
			}
		}
		return false;
	}

	public int sectorCount() {
		return sectors.size();
	}

	public int criticalSectorCount() {
		int count = 0;
		for (MissionSector sector : sectors) {
			if (sector.critical()) {
				count++;
			}
		}
		return count;
	}

	public int optionalSectorCount() {
		int count = 0;
		for (MissionSector sector : sectors) {
			if (sector.optional()) {
				count++;
			}
		}
		return count;
	}

	public Room insertionRoom() {
		return insertionRoom;
	}

	public Room objectiveRoom() {
		return objectiveRoom;
	}

	public Room exfilRoom() {
		return exfilRoom;
	}

	public List<Room> criticalPathRooms() {
		return criticalPathRooms;
	}

	private static List<Room> copyRooms(List<Room> rooms) {
		Objects.requireNonNull(rooms, "rooms");
		if (rooms.isEmpty()) {
			throw new IllegalArgumentException("rooms must not be empty");
		}
		List<Room> copy = new ArrayList<>(rooms.size());
		for (Room room : rooms) {
			copy.add(Objects.requireNonNull(room, "rooms must not contain null"));
		}
		return copy;
	}

	private static Room findAnchor(List<Room> rooms, Anchor anchor) {
		for (Room room : rooms) {
			if (anchor.matches(room)) {
				return room;
			}
		}
		throw new IllegalArgumentException(anchor.label + " room is required");
	}

	private static Room chooseObjective(
			List<Room> rooms,
			Room insertion,
			Room exfil,
			BfsResult fromInsertion) {
		Room objective = null;
		int farthestDistance = -1;
		for (Room room : rooms) {
			if (room == insertion || room == exfil || !fromInsertion.distanceByRoom.containsKey(room)) {
				continue;
			}
			int distance = fromInsertion.distanceByRoom.get(room);
			if (distance > farthestDistance) {
				objective = room;
				farthestDistance = distance;
			}
		}
		return objective == null ? exfil : objective;
	}

	private static BfsResult bfs(Room start, Set<Room> allowedRooms) {
		Map<Room, Integer> distanceByRoom = new IdentityHashMap<>();
		Map<Room, Room> parentByRoom = new IdentityHashMap<>();
		ArrayDeque<Room> queue = new ArrayDeque<>();
		distanceByRoom.put(start, 0);
		queue.add(start);

		while (!queue.isEmpty()) {
			Room room = queue.removeFirst();
			int nextDistance = distanceByRoom.get(room) + 1;
			for (Room next : traversableConnections(room)) {
				if (next == null || !allowedRooms.contains(next) || distanceByRoom.containsKey(next)) {
					continue;
				}
				distanceByRoom.put(next, nextDistance);
				parentByRoom.put(next, room);
				queue.addLast(next);
			}
		}

		return new BfsResult(distanceByRoom, parentByRoom);
	}

	private static List<Room> traversableConnections(Room room) {
		ArrayList<Room> connections = new ArrayList<>();
		for (Map.Entry<Room, Room.Door> entry : room.connected.entrySet()) {
			if (isTraversableDoor(entry.getValue())) {
				connections.add(entry.getKey());
			}
		}
		return connections;
	}

	private static boolean isTraversableDoor(Room.Door door) {
		if (door == null) {
			return true;
		}
		return door.type == Room.Door.Type.EMPTY
				|| door.type == Room.Door.Type.TUNNEL
				|| door.type == Room.Door.Type.UNLOCKED
				|| door.type == Room.Door.Type.REGULAR;
	}

	private static List<Room> reconstructPath(Room start, Room end, Map<Room, Room> parentByRoom) {
		ArrayList<Room> path = new ArrayList<>();
		Room current = end;
		while (current != null) {
			path.add(current);
			if (current == start) {
				Collections.reverse(path);
				return path;
			}
			current = parentByRoom.get(current);
		}
		throw new IllegalArgumentException("rooms must be connected through the mission graph");
	}

	private static List<Room> combinePaths(List<Room> first, List<Room> second) {
		ArrayList<Room> combined = new ArrayList<>(first);
		for (int i = 1; i < second.size(); i++) {
			combined.add(second.get(i));
		}
		return combined;
	}

	private static int depth(BfsResult bfsResult, Room room) {
		Integer depth = bfsResult.distanceByRoom.get(room);
		if (depth == null) {
			throw new IllegalArgumentException("sector room must be reachable from insertion");
		}
		return depth;
	}

	private static int minDepth(BfsResult bfsResult, List<Room> rooms) {
		int min = Integer.MAX_VALUE;
		for (Room room : rooms) {
			min = Math.min(min, depth(bfsResult, room));
		}
		return min;
	}

	private enum Anchor {
		INSERTION("insertion") {
			@Override
			boolean matches(Room room) {
				return room.isEntrance();
			}
		},
		EXFIL("exfil") {
			@Override
			boolean matches(Room room) {
				return room.isExit();
			}
		};

		private final String label;

		Anchor(String label) {
			this.label = label;
		}

		abstract boolean matches(Room room);
	}

	private static final class BfsResult {

		private final Map<Room, Integer> distanceByRoom;
		private final Map<Room, Room> parentByRoom;

		private BfsResult(Map<Room, Integer> distanceByRoom, Map<Room, Room> parentByRoom) {
			this.distanceByRoom = distanceByRoom;
			this.parentByRoom = parentByRoom;
		}
	}
}
