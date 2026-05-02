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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.GridBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionBuilderFactory;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivity;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfile;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfiles;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionRouteShape;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Objects;

public class ExternalMissionLevel extends RegularLevel {

	private static final String PROFILE = "profile";
	private static final int MAX_GENERATION_ATTEMPTS = 100;
	private static final int MAX_GRID_COMPATIBLE_ROOM_SIZE = 2 * GridBuilder.ROOM_SIZE - 1;

	private MissionProfile profile;
	private int generationAttempts;

	public ExternalMissionLevel() {
		this(MissionProfiles.industrialWreckageFreighterSpine());
	}

	public ExternalMissionLevel(MissionProfile profile) {
		this.profile = Objects.requireNonNull(profile, "profile");
	}

	@Override
	public void create() {
		try {
			super.create();
		} catch (MissionGenerationException e) {
			Random.popGenerator();
			generationAttempts = 0;
			throw new IllegalStateException("external mission generation failed after "
					+ e.failedAttempts + " attempts for profile " + profile.id(), e);
		}
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();
		boolean gridCompatible = profile.routeShape() == MissionRouteShape.GRID;
		initRooms.add(roomEntrance = new MissionEntranceRoom(gridCompatible));
		initRooms.add(roomExit = new MissionExitRoom(gridCompatible));

		for (int i = 0; i < standardRooms(false); i++) {
			initRooms.add(new MissionStandardRoom(gridCompatible));
		}

		return initRooms;
	}

	@Override
	protected Builder builder() {
		return MissionBuilderFactory.create(profile);
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		return profile.standardRooms();
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		return profile.specialRooms();
	}

	@Override
	protected Painter painter() {
		return new PrisonPainter()
				.setWater(0f, 0)
				.setGrass(0f, 0)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class<?>[]{
				AlarmTrap.class, ShockingTrap.class, SummoningTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{1, 1, 1};
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
	}

	@Override
	protected boolean build() {
		boolean built = buildMissionLayout();
		if (!built) {
			return retryOrFailGeneration();
		}
		buildFlagMaps();
		if (!hasValidMissionRoute()) {
			return retryOrFailGeneration();
		}
		generationAttempts = 0;
		return true;
	}

	private boolean buildMissionLayout() {
		ArrayList<Room> initRooms = initRooms();
		Random.shuffle(initRooms);

		while (generationAttempts < MAX_GENERATION_ATTEMPTS) {
			generationAttempts++;
			builder = builder();
			rooms = null;

			for (Room r : initRooms) {
				r.neigbours.clear();
				r.connected.clear();
			}

			rooms = builder.build(new ArrayList<>(initRooms));
			if (rooms != null) {
				return painter().paint(this, rooms);
			}
		}

		throw new MissionGenerationException(generationAttempts);
	}

	protected boolean hasValidMissionRoute() {
		boolean[] walkable = BArray.or(passable, avoid, null);
		MissionConnectivity.Result result = MissionConnectivity.inspect(
				walkable,
				width(),
				entrance(),
				exit(),
				exit());
		return result.valid;
	}

	private boolean retryOrFailGeneration() {
		if (generationAttempts >= MAX_GENERATION_ATTEMPTS) {
			int failedAttempts = generationAttempts;
			throw new MissionGenerationException(failedAttempts);
		}
		return false;
	}

	private static class MissionGenerationException extends RuntimeException {

		private final int failedAttempts;

		private MissionGenerationException(int failedAttempts) {
			this.failedAttempts = failedAttempts;
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PROFILE, profile.id());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		profile = MissionProfiles.byId(bundle.getString(PROFILE));
	}

	private abstract static class MissionRoom extends StandardRoom {

		private final boolean gridCompatible;

		private MissionRoom(boolean gridCompatible) {
			this.gridCompatible = gridCompatible;
		}

		@Override
		public int maxWidth() {
			if (gridCompatible) {
				return Math.max(super.maxWidth(), MAX_GRID_COMPATIBLE_ROOM_SIZE);
			}
			return super.maxWidth();
		}

		@Override
		public int maxHeight() {
			if (gridCompatible) {
				return Math.max(super.maxHeight(), MAX_GRID_COMPATIBLE_ROOM_SIZE);
			}
			return super.maxHeight();
		}
	}

	private static class MissionEntranceRoom extends MissionRoom {

		private MissionEntranceRoom(boolean gridCompatible) {
			super(gridCompatible);
		}

		@Override
		public boolean isEntrance() {
			return true;
		}

		@Override
		public int minWidth() {
			return Math.max(super.minWidth(), 5);
		}

		@Override
		public int minHeight() {
			return Math.max(super.minHeight(), 5);
		}

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);

			for (Room.Door door : connected.values()) {
				door.set(Room.Door.Type.REGULAR);
			}

			int entrance = level.pointToCell(random(2));
			Painter.set(level, entrance, Terrain.ENTRANCE);
			level.transitions.add(new LevelTransition(level, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		}
	}

	private static class MissionStandardRoom extends MissionRoom {

		private MissionStandardRoom(boolean gridCompatible) {
			super(gridCompatible);
		}

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);

			for (Room.Door door : connected.values()) {
				door.set(Room.Door.Type.REGULAR);
			}
		}
	}

	private static class MissionExitRoom extends MissionRoom {

		private MissionExitRoom(boolean gridCompatible) {
			super(gridCompatible);
		}

		@Override
		public boolean isExit() {
			return true;
		}

		@Override
		public int minWidth() {
			return Math.max(super.minWidth(), 5);
		}

		@Override
		public int minHeight() {
			return Math.max(super.minHeight(), 5);
		}

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);

			for (Room.Door door : connected.values()) {
				door.set(Room.Door.Type.REGULAR);
			}

			int exit = level.pointToCell(random(2));
			Painter.set(level, exit, Terrain.EXIT);
			level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));
		}
	}
}
