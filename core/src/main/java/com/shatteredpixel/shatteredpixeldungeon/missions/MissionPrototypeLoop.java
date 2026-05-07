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

import com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevel;
import com.shatteredpixel.shatteredpixeldungeon.station.StationState;

import java.util.Objects;

public final class MissionPrototypeLoop {

	public ExternalMissionLevel createMission() {
		ExternalMissionLevel level = new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine());
		level.create();
		return level;
	}

	public MissionFixtureSearchResult searchFirstAvailableFixture(ExternalMissionLevel level) {
		Objects.requireNonNull(level, "level");
		for (MissionFixturePlacement placement : level.missionFixturePlan().placements()) {
			MissionFixtureSearchResult result = level.searchMissionFixture(placement.anchorCell());
			if (result.outcome() == MissionFixtureSearchOutcome.REVEALED
					&& !result.newlyRevealedEntries().isEmpty()) {
				return result;
			}
		}
		throw new IllegalStateException("mission has no searchable fixture contents");
	}

	public MissionCargoResult takeFirstRevealedEntry(
			ExternalMissionLevel level,
			MissionFixtureSearchResult result) {
		Objects.requireNonNull(level, "level");
		Objects.requireNonNull(result, "result");
		if (result.placement() == null || result.newlyRevealedEntries().isEmpty()) {
			throw new IllegalArgumentException("search result must contain a newly revealed fixture entry");
		}
		MissionSalvageEntry entry = result.newlyRevealedEntries().get(0);
		return level.takeMissionFixtureEntry(result.placement().anchorCell(), entry.id());
	}

	public MissionExtractionResult extract(ExternalMissionLevel level) {
		Objects.requireNonNull(level, "level");
		return level.extractMissionCargo();
	}

	public StationState applyToNewStation(MissionExtractionResult result) {
		StationState station = new StationState();
		applyToStation(station, result);
		return station;
	}

	public void applyToStation(StationState station, MissionExtractionResult result) {
		Objects.requireNonNull(station, "station");
		Objects.requireNonNull(result, "result");
		station.applyExtractionResult(result);
		station.advanceProjectsAfterRun();
	}
}
