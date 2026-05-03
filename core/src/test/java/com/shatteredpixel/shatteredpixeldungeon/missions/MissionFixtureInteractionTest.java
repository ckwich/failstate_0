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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.watabou.utils.Bundle;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class MissionFixtureInteractionTest {

	@Test
	public void previewHidesRewardUntilSearchRevealsItForTurnCost() {
		MissionFixturePlacement placement = placement(
				1,
				12,
				MissionFixtureRewardProfile.HIGH,
				MissionFixtureArchetype.CRATE);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();

		MissionFixturePreview preview = MissionFixtureInteractions.preview(plan, state, 12);

		assertTrue(preview.fixturePresent());
		assertFalse(preview.revealed());
		assertEquals(1, preview.placementId());
		assertEquals(MissionFixtureArchetype.CRATE, preview.visibleArchetype());
		assertNull(preview.rewardProfile());

		MissionFixtureSearchResult result = MissionFixtureInteractions.search(plan, state, 12);

		assertEquals(MissionFixtureSearchOutcome.REVEALED, result.outcome());
		assertSame(placement, result.placement());
		assertEquals(Actor.TICK, result.timeCost(), 0.0001f);
		assertEquals(MissionFixtureRewardProfile.HIGH, result.rewardProfile());
		assertTrue(state.isRevealed(placement));

		MissionFixturePreview revealedPreview = MissionFixtureInteractions.preview(plan, state, 12);
		assertTrue(revealedPreview.revealed());
		assertEquals(MissionFixtureRewardProfile.HIGH, revealedPreview.rewardProfile());
	}

	@Test
	public void repeatedSearchDoesNotSpendAnotherTick() {
		MissionFixturePlacement placement = placement(
				2,
				20,
				MissionFixtureRewardProfile.MID,
				MissionFixtureArchetype.LOCKER);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();

		MissionFixtureSearchResult first = MissionFixtureInteractions.search(plan, state, 20);
		MissionFixtureSearchResult second = MissionFixtureInteractions.search(plan, state, 20);

		assertEquals(MissionFixtureSearchOutcome.REVEALED, first.outcome());
		assertEquals(MissionFixtureSearchOutcome.ALREADY_REVEALED, second.outcome());
		assertEquals(0f, second.timeCost(), 0.0001f);
		assertEquals(MissionFixtureRewardProfile.MID, second.rewardProfile());
		assertTrue(state.isRevealed(2));
	}

	@Test
	public void searchEmptyCellDoesNotSpendTime() {
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(
				placement(3, 30, MissionFixtureRewardProfile.LOW, MissionFixtureArchetype.LOCKER)));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();

		MissionFixtureSearchResult result = MissionFixtureInteractions.search(plan, state, 99);
		MissionFixturePreview preview = MissionFixtureInteractions.preview(plan, state, 99);

		assertEquals(MissionFixtureSearchOutcome.NO_FIXTURE, result.outcome());
		assertNull(result.placement());
		assertNull(result.rewardProfile());
		assertEquals(0f, result.timeCost(), 0.0001f);
		assertFalse(preview.fixturePresent());
	}

	@Test
	public void footprintCellsCanBeSearchedLikeAnchorCells() {
		MissionFixturePlacement placement = new MissionFixturePlacement(
				4,
				MissionFixtureTag.HEAVY_SALVAGE,
				MissionFixtureIntent.SOFT_BLOCK,
				MissionSectorRole.APPROACH,
				true,
				false,
				40,
				new int[] {40, 41},
				true,
				true,
				true,
				MissionFixtureRewardProfile.MID,
				MissionFixtureArchetype.CRATE_STACK);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();

		MissionFixtureSearchResult result = MissionFixtureInteractions.search(plan, state, 41);

		assertEquals(MissionFixtureSearchOutcome.REVEALED, result.outcome());
		assertSame(placement, result.placement());
		assertTrue(state.isRevealed(4));
	}

	@Test
	public void interactionStateStoresAndRestoresRevealedFixtureIds() {
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();
		state.markRevealed(7);
		state.markRevealed(3);
		Bundle bundle = new Bundle();

		state.storeInBundle(bundle);

		MissionFixtureInteractionState restored = new MissionFixtureInteractionState();
		restored.restoreFromBundle(bundle);

		assertTrue(restored.isRevealed(3));
		assertTrue(restored.isRevealed(7));
		assertFalse(restored.isRevealed(8));
		assertEquals(Arrays.asList(3, 7), restored.revealedFixtureIds());
	}

	private static MissionFixturePlacement placement(
			int id,
			int cell,
			MissionFixtureRewardProfile rewardProfile,
			MissionFixtureArchetype archetype) {
		return new MissionFixturePlacement(
				id,
				MissionFixtureTag.LIGHT_SALVAGE,
				MissionFixtureIntent.PASS_BY,
				MissionSectorRole.APPROACH,
				true,
				false,
				cell,
				new int[] {cell},
				false,
				false,
				false,
				rewardProfile,
				archetype);
	}
}
