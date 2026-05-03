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

import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.levels.builders.BranchesBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.FigureEightBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.GridBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LineBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;

import java.util.EnumMap;

import org.junit.Test;

public class MissionBuilderFactoryTest {

	@Test
	public void createsLineBuilderForLinearRouteShape() {
		assertTrue(MissionBuilderFactory.create(profileWithRouteShape(MissionRouteShape.LINEAR))
				instanceof LineBuilder);
	}

	@Test
	public void createsBranchesBuilderForBranchingRouteShape() {
		assertTrue(MissionBuilderFactory.create(profileWithRouteShape(MissionRouteShape.BRANCHING))
				instanceof BranchesBuilder);
	}

	@Test
	public void createsLoopBuilderForLoopRouteShape() {
		assertTrue(MissionBuilderFactory.create(profileWithRouteShape(MissionRouteShape.LOOP))
				instanceof LoopBuilder);
	}

	@Test
	public void createsFigureEightBuilderForFigureEightRouteShape() {
		assertTrue(MissionBuilderFactory.create(profileWithRouteShape(MissionRouteShape.FIGURE_EIGHT))
				instanceof FigureEightBuilder);
	}

	@Test
	public void createsGridBuilderForGridRouteShape() {
		assertTrue(MissionBuilderFactory.create(profileWithRouteShape(MissionRouteShape.GRID))
				instanceof GridBuilder);
	}

	@Test
	public void createsBranchesBuilderForIndustrialWreckageFreighterSpine() {
		assertTrue(MissionBuilderFactory.create(MissionProfiles.industrialWreckageFreighterSpine())
				instanceof BranchesBuilder);
	}

	@Test
	public void createRejectsNullProfile() {
		assertThrows(NullPointerException.class, () -> MissionBuilderFactory.create(null));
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
				base.standardRooms(),
				base.specialRooms(),
				base.fixedCapsuleChance(),
				base.specialFindChance(),
				base.lockedBranchWeight(),
				new EnumMap<>(base.fixtureWeights()));
	}
}
