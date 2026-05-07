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

import com.shatteredpixel.shatteredpixeldungeon.station.StationProjectId;
import com.shatteredpixel.shatteredpixeldungeon.station.StationState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class MissionCatalog {

	private MissionCatalog() {
	}

	public static List<MissionProfile> availableFor(StationState station) {
		Objects.requireNonNull(station, "station");
		if (!station.isProjectComplete(StationProjectId.HANGAR)) {
			return Collections.emptyList();
		}
		return MissionProfiles.all();
	}

	public static List<MissionProfile> forResource(MissionResourceType resourceType) {
		Objects.requireNonNull(resourceType, "resourceType");
		ArrayList<MissionProfile> profiles = new ArrayList<>();
		for (MissionProfile profile : MissionProfiles.all()) {
			if (supportsResource(profile, resourceType)) {
				profiles.add(profile);
			}
		}
		return Collections.unmodifiableList(profiles);
	}

	public static boolean supportsResource(MissionProfile profile, MissionResourceType resourceType) {
		Objects.requireNonNull(profile, "profile");
		Objects.requireNonNull(resourceType, "resourceType");
		return rewardSupportsResource(profile.primaryRewardBias(), resourceType)
				|| rewardSupportsResource(profile.secondaryRewardBias(), resourceType);
	}

	public static boolean primarySupportsResource(MissionProfile profile, MissionResourceType resourceType) {
		Objects.requireNonNull(profile, "profile");
		Objects.requireNonNull(resourceType, "resourceType");
		return rewardSupportsResource(profile.primaryRewardBias(), resourceType);
	}

	private static boolean rewardSupportsResource(
			MissionRewardBias rewardBias,
			MissionResourceType resourceType) {
		switch (resourceType) {
			case SCRAP_ALLOY:
				return rewardBias == MissionRewardBias.SCRAP_ALLOY;
			case CIRCUITRY:
				return rewardBias == MissionRewardBias.CIRCUITRY;
			case BIOMASS:
				return rewardBias == MissionRewardBias.BIOMED_SUPPLIES;
			default:
				throw new AssertionError("Unhandled mission resource type: " + resourceType);
		}
	}
}
