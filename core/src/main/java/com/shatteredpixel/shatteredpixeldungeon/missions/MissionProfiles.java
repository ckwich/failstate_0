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

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

public final class MissionProfiles {

	private static final MissionProfile INDUSTRIAL_WRECKAGE_FREIGHTER_SPINE =
			new MissionProfile(
					"industrial_wreckage.freighter_spine",
					MissionSiteTheme.INDUSTRIAL_WRECKAGE,
					MissionRouteShape.BRANCHING,
					MissionSize.POC,
					MissionRewardBias.SCRAP_ALLOY,
					MissionRewardBias.CIRCUITRY,
					MissionPressureModel.ALERT_SWARM,
					MissionEnemyTable.INFESTED_LIGHT,
					1,
					6,
					0,
					0.20f,
					0.08f,
					2,
					industrialWreckageFreighterSpineFixtureWeights());

	private static final List<MissionProfile> ALL = Collections.unmodifiableList(
			Collections.singletonList(INDUSTRIAL_WRECKAGE_FREIGHTER_SPINE));

	private MissionProfiles() {
	}

	public static MissionProfile industrialWreckageFreighterSpine() {
		return INDUSTRIAL_WRECKAGE_FREIGHTER_SPINE;
	}

	public static List<MissionProfile> all() {
		return ALL;
	}

	public static MissionProfile byId(String id) {
		Objects.requireNonNull(id, "id");
		for (MissionProfile profile : ALL) {
			if (profile.id().equals(id)) {
				return profile;
			}
		}
		throw new IllegalArgumentException("Unknown mission profile id: " + id);
	}

	private static EnumMap<MissionFixtureTag, Integer> industrialWreckageFreighterSpineFixtureWeights() {
		EnumMap<MissionFixtureTag, Integer> weights = new EnumMap<>(MissionFixtureTag.class);
		weights.put(MissionFixtureTag.LIGHT_SALVAGE, 6);
		weights.put(MissionFixtureTag.HEAVY_SALVAGE, 3);
		weights.put(MissionFixtureTag.LOCKED_CONTAINER, 2);
		weights.put(MissionFixtureTag.FIXED_CAPSULE, 1);
		weights.put(MissionFixtureTag.NOISE_SOURCE, 3);
		weights.put(MissionFixtureTag.OPTIONAL_OBJECTIVE, 1);
		weights.put(MissionFixtureTag.SPECIAL_FIND, 1);
		return weights;
	}
}
