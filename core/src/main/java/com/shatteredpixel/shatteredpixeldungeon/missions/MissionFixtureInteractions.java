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
		boolean revealed = placement != null && state(state).isRevealed(placement);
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
					null);
		}

		MissionFixtureInteractionState safeState = state(state);
		if (safeState.isRevealed(placement)) {
			return new MissionFixtureSearchResult(
					MissionFixtureSearchOutcome.ALREADY_REVEALED,
					placement,
					0f,
					placement.rewardProfile());
		}

		safeState.markRevealed(placement);
		return new MissionFixtureSearchResult(
				MissionFixtureSearchOutcome.REVEALED,
				placement,
				SEARCH_TIME,
				placement.rewardProfile());
	}

	private static MissionFixturePlacement placementAt(MissionFixturePlan plan, int cell) {
		return Objects.requireNonNull(plan, "plan").placementAt(cell);
	}

	private static MissionFixtureInteractionState state(MissionFixtureInteractionState state) {
		return Objects.requireNonNull(state, "state");
	}
}
