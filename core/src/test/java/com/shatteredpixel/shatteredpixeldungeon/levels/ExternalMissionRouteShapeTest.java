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

import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivity;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureTag;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfile;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfiles;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionRouteShape;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.watabou.noosa.Game;
import com.watabou.utils.BArray;

import org.junit.BeforeClass;
import org.junit.Test;

import java.util.EnumMap;

public class ExternalMissionRouteShapeTest {

	@BeforeClass
	public static void setUpGameVersion() {
		Game.version = "test";
	}

	@Test(timeout = 30000)
	public void linearRepeatedlyGeneratesConnectedEntranceAndExit() {
		repeatedlyGeneratesConnectedEntranceAndExit(MissionRouteShape.LINEAR);
	}

	@Test(timeout = 30000)
	public void branchingRepeatedlyGeneratesConnectedEntranceAndExit() {
		repeatedlyGeneratesConnectedEntranceAndExit(MissionRouteShape.BRANCHING);
	}

	@Test(timeout = 30000)
	public void loopRepeatedlyGeneratesConnectedEntranceAndExit() {
		repeatedlyGeneratesConnectedEntranceAndExit(MissionRouteShape.LOOP);
	}

	@Test(timeout = 30000)
	public void figureEightRepeatedlyGeneratesConnectedEntranceAndExit() {
		repeatedlyGeneratesConnectedEntranceAndExit(MissionRouteShape.FIGURE_EIGHT);
	}

	@Test(timeout = 30000)
	public void gridRepeatedlyGeneratesConnectedEntranceAndExit() {
		repeatedlyGeneratesConnectedEntranceAndExit(MissionRouteShape.GRID);
	}

	private static void repeatedlyGeneratesConnectedEntranceAndExit(MissionRouteShape routeShape) {
		MissionProfile profile = profileWithRouteShape(routeShape);

		for (int i = 1; i <= 25; i++) {
			long seed = 1000L + i;
			Dungeon.seed = seed;
			Dungeon.depth = 1;
			Dungeon.branch = 2;

			ExternalMissionLevel level = new ExternalMissionLevel(profile);
			try {
				level.create();
			} catch (RuntimeException e) {
				throw new AssertionError(routeShape.name() + " seed " + seed, e);
			}

			assertNonGridRoutesKeepStandardMissionRoomSizing(routeShape, seed, level);

			assertTrue(profile.routeShape().name() + " seed " + seed, MissionConnectivity.inspect(
					BArray.or(level.passable, level.avoid, null),
					level.width(),
					level.entrance(),
					level.objectiveCell(),
					level.exit()).valid);
		}
	}

	private static void assertNonGridRoutesKeepStandardMissionRoomSizing(MissionRouteShape routeShape,
			long seed, ExternalMissionLevel level) {
		if (routeShape == MissionRouteShape.GRID) {
			return;
		}

		for (Room room : level.rooms()) {
			assertTrue(routeShape.name() + " seed " + seed + " generated oversized room " + room,
					room.width() <= 10 && room.height() <= 10);
		}
	}

	private static MissionProfile profileWithRouteShape(MissionRouteShape routeShape) {
		MissionProfile base = MissionProfiles.industrialWreckageFreighterSpine();
		return new MissionProfile(
				base.id() + "." + routeShape.name().toLowerCase(),
				base.siteTheme(),
				routeShape,
				base.missionSize(),
				base.primaryRewardBias(),
				base.secondaryRewardBias(),
				base.pressureModel(),
				base.enemyTable(),
				base.dangerBand(),
				6,
				0,
				base.fixedCapsuleChance(),
				base.specialFindChance(),
				base.lockedBranchWeight(),
				new EnumMap<MissionFixtureTag, Integer>(base.fixtureWeights()));
	}
}
