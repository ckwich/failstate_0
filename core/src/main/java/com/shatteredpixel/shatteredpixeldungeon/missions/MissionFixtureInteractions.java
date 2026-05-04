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

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;

import java.util.Collections;
import java.util.Objects;

public final class MissionFixtureInteractions {

	public static final int SEARCH_TURNS = 3;
	public static final float SEARCH_TIME = Actor.TICK;

	private MissionFixtureInteractions() {
	}

	public static MissionFixturePreview preview(
			MissionFixturePlan plan,
			MissionFixtureInteractionState state,
			int cell) {
		MissionFixturePlacement placement = placementAt(plan, cell);
		boolean revealed = false;
		if (placement != null) {
			MissionFixtureContents contents = MissionFixtureContentResolver.resolve(placement);
			revealed = state(state).isRevealed(placement, contents);
		}
		return new MissionFixturePreview(placement, revealed);
	}

	public static MissionFixtureSearchResult search(
			MissionFixturePlan plan,
			MissionFixtureInteractionState state,
			int cell) {
		MissionFixturePlacement placement = placementAt(plan, cell);
		if (placement == null) {
			return new MissionFixtureSearchResult(
					MissionFixtureSearchOutcome.NO_FIXTURE,
					null,
					0f,
					null,
					null,
					Collections.<MissionSalvageEntry>emptyList(),
					0,
					0,
					false);
		}

		MissionFixtureInteractionState safeState = state(state);
		MissionFixtureContents contents = MissionFixtureContentResolver.resolve(placement);
		int revealedEntryCount = safeState.revealedEntryCount(placement);
		int totalEntryCount = contents.entryCount();
		if (safeState.isRevealed(placement, contents)) {
			return new MissionFixtureSearchResult(
					MissionFixtureSearchOutcome.ALREADY_REVEALED,
					placement,
					0f,
					placement.rewardProfile(),
					contents,
					Collections.<MissionSalvageEntry>emptyList(),
					totalEntryCount,
					0,
					true);
		}

		MissionSalvageEntry newlyRevealedEntry = contents.entries().get(revealedEntryCount);
		int nextRevealedEntryCount = revealedEntryCount + 1;
		safeState.markEntryRevealed(placement, nextRevealedEntryCount);
		int hiddenEntryCount = totalEntryCount - nextRevealedEntryCount;
		return new MissionFixtureSearchResult(
				MissionFixtureSearchOutcome.REVEALED,
				placement,
				SEARCH_TIME,
				placement.rewardProfile(),
				contents,
				Collections.singletonList(newlyRevealedEntry),
				nextRevealedEntryCount,
				hiddenEntryCount,
				hiddenEntryCount == 0);
	}

	private static MissionFixturePlacement placementAt(MissionFixturePlan plan, int cell) {
		return Objects.requireNonNull(plan, "plan").placementAt(cell);
	}

	private static MissionFixtureInteractionState state(MissionFixtureInteractionState state) {
		return Objects.requireNonNull(state, "state");
	}
}
