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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevel;
import com.shatteredpixel.shatteredpixeldungeon.operators.OperatorLoadoutResolver;
import com.shatteredpixel.shatteredpixeldungeon.operators.OperatorProfile;
import com.shatteredpixel.shatteredpixeldungeon.operators.OperatorProfiles;
import com.shatteredpixel.shatteredpixeldungeon.operators.ResolvedOperatorLoadout;
import com.shatteredpixel.shatteredpixeldungeon.operators.RunLoadout;
import com.shatteredpixel.shatteredpixeldungeon.station.StationProjectId;
import com.shatteredpixel.shatteredpixeldungeon.station.StationState;

import java.util.List;
import java.util.Objects;

public final class MissionPrototypeHarness {

	public MissionPrototypeHarnessReport run(long seed, MissionResourceType targetResource) {
		Objects.requireNonNull(targetResource, "targetResource");
		OperatorProfile operator = OperatorProfiles.starter();
		ResolvedOperatorLoadout resolvedLoadout = OperatorLoadoutResolver.resolve(operator.tutorialLoadoutCache());
		RunLoadout runLoadout = RunLoadout.from(resolvedLoadout);
		StationState station = hangarReadyStation();
		MissionPlayableReport beforeRun = MissionPlayableReport.from(station, operator);
		MissionProfile profile = selectProfile(targetResource);
		MissionPrototypeLoop loop = new MissionPrototypeLoop();

		Dungeon.seed = seed;
		Dungeon.depth = 1;
		Dungeon.branch = 2;
		ExternalMissionLevel level = new ExternalMissionLevel(profile);
		level.create();

		MissionFixtureSearchResult searchResult = loop.searchFirstAvailableFixture(level);
		loop.takeFirstRevealedEntry(level, searchResult);
		MissionExtractionResult extractionResult = loop.extract(level);
		loop.applyToStation(station, extractionResult);
		MissionPlayableReport afterRun = MissionPlayableReport.from(station, operator);

		return new MissionPrototypeHarnessReport(
				operator.id(),
				resolvedLoadout.primaryWeapon().id(),
				resolvedLoadout.supportGear().id(),
				runLoadout.allItems().size(),
				resolvedLoadout.primaryWeapon().range(),
				resolvedLoadout.supportGear().cooldownTurns(),
				targetResource,
				profile.id(),
				beforeRun.availableMissionCount(),
				afterRun.availableMissionCount(),
				level.missionLayoutReport().fixtureCount(),
				level.missionLayoutReport().criticalPathDistance(),
				level.missionAlertState().alertValue(),
				extractionResult.success(),
				extractionResult.cargoEntries(),
				extractionResult.cargoValue(),
				station.resources());
	}

	private static MissionProfile selectProfile(MissionResourceType targetResource) {
		List<MissionProfile> matches = MissionCatalog.forResource(targetResource);
		if (matches.isEmpty()) {
			throw new IllegalArgumentException("No mission profile supports resource: " + targetResource);
		}
		for (MissionProfile profile : matches) {
			if (MissionCatalog.primarySupportsResource(profile, targetResource)) {
				return profile;
			}
		}
		return matches.get(0);
	}

	private static StationState hangarReadyStation() {
		StationState station = new StationState();
		station.applyExtractionResult(new MissionExtractionResult(true, resources(13, 9, 1), 0, 0));
		station.completeProject(StationProjectId.LIFE_SUPPORT);
		station.startProject(StationProjectId.ARMORY);
		station.advanceProjectsAfterRun();
		station.startProject(StationProjectId.HANGAR);
		station.advanceProjectsAfterRun();
		station.advanceProjectsAfterRun();
		return station;
	}

	private static MissionResourceLedger resources(int scrapAlloy, int circuitry, int biomass) {
		MissionResourceLedger resources = new MissionResourceLedger();
		resources.add(MissionResourceType.SCRAP_ALLOY, scrapAlloy);
		resources.add(MissionResourceType.CIRCUITRY, circuitry);
		resources.add(MissionResourceType.BIOMASS, biomass);
		return resources;
	}
}
