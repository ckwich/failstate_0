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

import com.shatteredpixel.shatteredpixeldungeon.operators.OperatorProfile;
import com.shatteredpixel.shatteredpixeldungeon.station.StationState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;

public final class MissionPlayableReport {

	private final String operatorId;
	private final String tutorialLoadoutCacheId;
	private final List<String> tutorialLoadoutItemIds;
	private final boolean externalMissionsUnlocked;
	private final List<String> availableMissionIds;
	private final EnumMap<MissionResourceType, Integer> resourceMissionCounts;

	private MissionPlayableReport(
			String operatorId,
			String tutorialLoadoutCacheId,
			List<String> tutorialLoadoutItemIds,
			boolean externalMissionsUnlocked,
			List<String> availableMissionIds,
			EnumMap<MissionResourceType, Integer> resourceMissionCounts) {
		this.operatorId = Objects.requireNonNull(operatorId, "operatorId");
		this.tutorialLoadoutCacheId = Objects.requireNonNull(tutorialLoadoutCacheId, "tutorialLoadoutCacheId");
		this.tutorialLoadoutItemIds = Collections.unmodifiableList(new ArrayList<>(
				Objects.requireNonNull(tutorialLoadoutItemIds, "tutorialLoadoutItemIds")));
		this.externalMissionsUnlocked = externalMissionsUnlocked;
		this.availableMissionIds = Collections.unmodifiableList(new ArrayList<>(
				Objects.requireNonNull(availableMissionIds, "availableMissionIds")));
		this.resourceMissionCounts = new EnumMap<>(
				Objects.requireNonNull(resourceMissionCounts, "resourceMissionCounts"));
	}

	public static MissionPlayableReport from(StationState station, OperatorProfile operator) {
		Objects.requireNonNull(station, "station");
		Objects.requireNonNull(operator, "operator");
		List<MissionProfile> availableMissions = MissionCatalog.availableFor(station);
		return new MissionPlayableReport(
				operator.id(),
				operator.tutorialLoadoutCache().id(),
				operator.tutorialLoadoutCache().itemIds(),
				!availableMissions.isEmpty(),
				missionIds(availableMissions),
				resourceMissionCounts(availableMissions));
	}

	public String operatorId() {
		return operatorId;
	}

	public String tutorialLoadoutCacheId() {
		return tutorialLoadoutCacheId;
	}

	public List<String> tutorialLoadoutItemIds() {
		return tutorialLoadoutItemIds;
	}

	public boolean externalMissionsUnlocked() {
		return externalMissionsUnlocked;
	}

	public int availableMissionCount() {
		return availableMissionIds.size();
	}

	public List<String> availableMissionIds() {
		return availableMissionIds;
	}

	public int resourceMissionCount(MissionResourceType resourceType) {
		Objects.requireNonNull(resourceType, "resourceType");
		Integer count = resourceMissionCounts.get(resourceType);
		return count == null ? 0 : count;
	}

	public boolean hasResourceOption(MissionResourceType resourceType) {
		return resourceMissionCount(resourceType) > 0;
	}

	private static List<String> missionIds(List<MissionProfile> missions) {
		ArrayList<String> ids = new ArrayList<>();
		for (MissionProfile mission : missions) {
			ids.add(mission.id());
		}
		return ids;
	}

	private static EnumMap<MissionResourceType, Integer> resourceMissionCounts(List<MissionProfile> missions) {
		EnumMap<MissionResourceType, Integer> counts = new EnumMap<>(MissionResourceType.class);
		for (MissionResourceType type : MissionResourceType.values()) {
			int count = 0;
			for (MissionProfile mission : missions) {
				if (MissionCatalog.supportsResource(mission, type)) {
					count++;
				}
			}
			if (count > 0) {
				counts.put(type, count);
			}
		}
		return counts;
	}
}
