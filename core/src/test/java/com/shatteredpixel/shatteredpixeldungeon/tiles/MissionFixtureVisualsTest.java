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

package com.shatteredpixel.shatteredpixeldungeon.tiles;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureArchetype;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractionState;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureIntent;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlan;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlacement;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureRewardProfile;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureTag;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSectorRole;

import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;

public class MissionFixtureVisualsTest {

	@Test
	public void assignsUniqueSpriteFrameToEveryFixtureArchetype() {
		HashSet<Integer> frameIndexes = new HashSet<>();

		for (MissionFixtureArchetype archetype : MissionFixtureArchetype.values()) {
			int frameIndex = MissionFixtureVisuals.frameIndex(archetype);

			assertTrue("missing frame for " + archetype, frameIndex >= 0);
			assertTrue("duplicate frame for " + archetype, frameIndexes.add(frameIndex));
		}
	}

	@Test
	public void treatsTheFullFixtureFootprintAsRenderableFixtureCells() {
		MissionFixturePlacement placement = placement(MissionFixtureArchetype.CRATE_STACK);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		int expectedFrame = MissionFixtureVisuals.frameIndex(MissionFixtureArchetype.CRATE_STACK);

		assertEquals(expectedFrame, MissionFixtureVisuals.frameIndexAt(plan, 20));
		assertEquals(expectedFrame, MissionFixtureVisuals.frameIndexAt(plan, 21));
		assertEquals(expectedFrame, MissionFixtureVisuals.frameIndexAt(plan, 22));
		assertEquals(MissionFixtureVisuals.NO_FRAME, MissionFixtureVisuals.frameIndexAt(plan, 23));
	}

	@Test
	public void usesSearchedSpriteFramesForRevealedFixtureCells() {
		MissionFixturePlacement placement = placement(MissionFixtureArchetype.DAMAGED_CONSOLE);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();

		assertEquals(
				MissionFixtureVisuals.frameIndex(MissionFixtureArchetype.DAMAGED_CONSOLE),
				MissionFixtureVisuals.frameIndexAt(plan, state, 20));

		state.markRevealed(placement);

		assertEquals(
				MissionFixtureVisuals.searchedFrameIndex(MissionFixtureArchetype.DAMAGED_CONSOLE),
				MissionFixtureVisuals.frameIndexAt(plan, state, 20));
		assertEquals(
				MissionFixtureVisuals.searchedFrameIndex(MissionFixtureArchetype.DAMAGED_CONSOLE),
				MissionFixtureVisuals.frameMap(plan, state, 3 + 20)[20]);
	}

	@Test
	public void usesHigherResolutionSourceFramesScaledToDungeonCells() {
		assertTrue(MissionFixtureVisuals.FRAME_SIZE > DungeonTilemap.SIZE);
		assertEquals(0.5f, MissionFixtureVisuals.WORLD_SCALE, 0.0001f);
	}

	private static MissionFixturePlacement placement(MissionFixtureArchetype archetype) {
		return new MissionFixturePlacement(
				1,
				MissionFixtureTag.HEAVY_SALVAGE,
				MissionFixtureIntent.SOFT_BLOCK,
				MissionSectorRole.APPROACH,
				true,
				false,
				20,
				new int[]{20, 21, 22},
				true,
				true,
				true,
				MissionFixtureRewardProfile.MID,
				archetype);
	}
}
