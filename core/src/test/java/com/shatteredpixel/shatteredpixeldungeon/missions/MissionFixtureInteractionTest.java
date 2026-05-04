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
import java.util.List;

import org.junit.Test;

public class MissionFixtureInteractionTest {

	@Test
	public void previewHidesRewardUntilAllContentsAreRevealed() {
		MissionFixturePlacement placement = placement(
				1,
				12,
				MissionFixtureRewardProfile.HIGH,
				MissionFixtureArchetype.CRATE);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();
		MissionFixtureContents contents = MissionFixtureContentResolver.resolve(placement);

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
		assertEquals(contents.entryCount(), result.contents().entryCount());
		assertEquals(1, result.newlyRevealedEntries().size());
		assertEquals(contents.entries().get(0).id(), result.newlyRevealedEntries().get(0).id());
		assertEquals(1, result.revealedEntryCount());
		assertEquals(contents.entryCount() - 1, result.hiddenEntryCount());
		assertFalse(result.fullySearched());
		assertFalse(state.isRevealed(placement));
		assertEquals(1, state.revealedEntryCount(placement));

		MissionFixturePreview revealedPreview = MissionFixtureInteractions.preview(plan, state, 12);
		assertFalse(revealedPreview.revealed());
		assertNull(revealedPreview.rewardProfile());

		MissionFixtureSearchResult second = MissionFixtureInteractions.search(plan, state, 12);

		assertEquals(MissionFixtureSearchOutcome.REVEALED, second.outcome());
		assertEquals(1, second.newlyRevealedEntries().size());
		assertEquals(contents.entries().get(1).id(), second.newlyRevealedEntries().get(0).id());
		assertEquals(contents.entryCount(), second.revealedEntryCount());
		assertEquals(0, second.hiddenEntryCount());
		assertTrue(second.fullySearched());

		MissionFixturePreview fullyRevealedPreview = MissionFixtureInteractions.preview(plan, state, 12);
		assertTrue(fullyRevealedPreview.revealed());
		assertEquals(MissionFixtureRewardProfile.HIGH, fullyRevealedPreview.rewardProfile());
	}

	@Test
	public void repeatedSearchRevealsNextEntryUntilFixtureIsFullySearched() {
		MissionFixturePlacement placement = placement(
				1,
				20,
				MissionFixtureRewardProfile.HIGH,
				MissionFixtureArchetype.LOCKER);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();
		MissionFixtureContents contents = MissionFixtureContentResolver.resolve(placement);

		MissionFixtureSearchResult first = MissionFixtureInteractions.search(plan, state, 20);
		MissionFixtureSearchResult second = MissionFixtureInteractions.search(plan, state, 20);
		MissionFixtureSearchResult third = MissionFixtureInteractions.search(plan, state, 20);

		assertEquals(MissionFixtureSearchOutcome.REVEALED, first.outcome());
		assertEquals(contents.entries().get(0).id(), first.newlyRevealedEntries().get(0).id());
		assertEquals(1, first.revealedEntryCount());
		assertEquals(1, first.hiddenEntryCount());
		assertFalse(first.fullySearched());

		assertEquals(MissionFixtureSearchOutcome.REVEALED, second.outcome());
		assertEquals(contents.entries().get(1).id(), second.newlyRevealedEntries().get(0).id());
		assertEquals(2, second.revealedEntryCount());
		assertEquals(0, second.hiddenEntryCount());
		assertTrue(second.fullySearched());

		assertEquals(MissionFixtureSearchOutcome.ALREADY_REVEALED, third.outcome());
		assertTrue(third.newlyRevealedEntries().isEmpty());
		assertEquals(2, third.revealedEntryCount());
		assertEquals(0, third.hiddenEntryCount());
		assertTrue(third.fullySearched());
		assertEquals(0f, third.timeCost(), 0.0001f);
		assertTrue(state.isRevealed(placement, contents));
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
		assertNull(result.contents());
		assertTrue(result.newlyRevealedEntries().isEmpty());
		assertEquals(0, result.revealedEntryCount());
		assertEquals(0, result.hiddenEntryCount());
		assertFalse(result.fullySearched());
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
		assertEquals(1, state.revealedEntryCount(4));
	}

	@Test
	public void interactionStateStoresAndRestoresRevealedEntryCounts() {
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();
		state.markEntryRevealed(7, 2);
		state.markEntryRevealed(3, 1);
		Bundle bundle = new Bundle();

		state.storeInBundle(bundle);

		MissionFixtureInteractionState restored = new MissionFixtureInteractionState();
		restored.restoreFromBundle(bundle);

		assertEquals(1, restored.revealedEntryCount(3));
		assertEquals(2, restored.revealedEntryCount(7));
		assertEquals(0, restored.revealedEntryCount(8));
		assertFalse(restored.isRevealed(3));
		assertEquals(Arrays.asList(3, 7), restored.revealedFixtureIds());
	}

	@Test
	public void searchResultExposesImmutableRevealedEntries() {
		MissionFixturePlacement placement = placement(
				1,
				12,
				MissionFixtureRewardProfile.HIGH,
				MissionFixtureArchetype.CRATE);
		MissionFixturePlan plan = new MissionFixturePlan(Collections.singletonList(placement));
		MissionFixtureInteractionState state = new MissionFixtureInteractionState();

		MissionFixtureSearchResult result = MissionFixtureInteractions.search(plan, state, 12);
		List<MissionSalvageEntry> newlyRevealedEntries = result.newlyRevealedEntries();

		try {
			newlyRevealedEntries.clear();
		} catch (UnsupportedOperationException expected) {
			return;
		}
		throw new AssertionError("newly revealed entries should be immutable");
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
