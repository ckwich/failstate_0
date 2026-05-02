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
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Objects;

public class ExternalMissionLevel extends RegularLevel {

	private static final String PROFILE = "profile";
	private static final int MAX_BUILD_ATTEMPTS = 30;

	private MissionProfile profile;
	private int buildAttempts;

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
		} catch (RouteValidationException e) {
			Random.popGenerator();
			buildAttempts = 0;
			throw new IllegalStateException("external mission route validation failed after "
					+ e.failedAttempts + " build attempts for profile " + profile.id(), e);
		}
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();
		initRooms.add(roomEntrance = new MissionEntranceRoom());
		initRooms.add(roomExit = new MissionExitRoom());

		for (int i = 0; i < standardRooms(false); i++) {
			initRooms.add(new MissionStandardRoom());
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
		buildAttempts++;
		boolean built = super.build();
		if (!built) {
			return retryOrFailRouteValidation();
		}
		buildFlagMaps();
		if (!hasValidMissionRoute()) {
			return retryOrFailRouteValidation();
		}
		buildAttempts = 0;
		return true;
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

	private boolean retryOrFailRouteValidation() {
		if (buildAttempts >= MAX_BUILD_ATTEMPTS) {
			int failedAttempts = buildAttempts;
			throw new RouteValidationException(failedAttempts);
		}
		return false;
	}

	private static class RouteValidationException extends RuntimeException {

		private final int failedAttempts;

		private RouteValidationException(int failedAttempts) {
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

	private static class MissionEntranceRoom extends StandardRoom {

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

	private static class MissionStandardRoom extends StandardRoom {

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);

			for (Room.Door door : connected.values()) {
				door.set(Room.Door.Type.REGULAR);
			}
		}
	}

	private static class MissionExitRoom extends StandardRoom {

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
