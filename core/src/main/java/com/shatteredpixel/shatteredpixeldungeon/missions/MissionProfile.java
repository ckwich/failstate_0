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
import java.util.Map;
import java.util.Objects;

public final class MissionProfile {

	private final String id;
	private final MissionSiteTheme siteTheme;
	private final MissionRouteShape routeShape;
	private final MissionSize missionSize;
	private final MissionRewardBias primaryRewardBias;
	private final MissionRewardBias secondaryRewardBias;
	private final MissionPressureModel pressureModel;
	private final MissionEnemyTable enemyTable;
	private final int dangerBand;
	private final int standardRooms;
	private final int specialRooms;
	private final float fixedCapsuleChance;
	private final float specialFindChance;
	private final int lockedBranchWeight;
	private final EnumMap<MissionFixtureTag, Integer> fixtureWeights;

	public MissionProfile(
			String id,
			MissionSiteTheme siteTheme,
			MissionRouteShape routeShape,
			MissionSize missionSize,
			MissionRewardBias primaryRewardBias,
			MissionRewardBias secondaryRewardBias,
			MissionPressureModel pressureModel,
			MissionEnemyTable enemyTable,
			int dangerBand,
			int standardRooms,
			int specialRooms,
			float fixedCapsuleChance,
			float specialFindChance,
			int lockedBranchWeight,
			EnumMap<MissionFixtureTag, Integer> fixtureWeights) {
		this.id = requireText(id, "id");
		this.siteTheme = Objects.requireNonNull(siteTheme, "siteTheme");
		this.routeShape = Objects.requireNonNull(routeShape, "routeShape");
		this.missionSize = Objects.requireNonNull(missionSize, "missionSize");
		MissionScaleContract scaleContract = MissionScaleContract.forSize(missionSize);
		requireSupportedRouteShape(routeShape, scaleContract);
		this.primaryRewardBias = Objects.requireNonNull(primaryRewardBias, "primaryRewardBias");
		this.secondaryRewardBias = Objects.requireNonNull(secondaryRewardBias, "secondaryRewardBias");
		this.pressureModel = Objects.requireNonNull(pressureModel, "pressureModel");
		this.enemyTable = Objects.requireNonNull(enemyTable, "enemyTable");
		this.dangerBand = requireRange(dangerBand, 1, 5, "dangerBand");
		this.standardRooms = requireRange(
				standardRooms,
				scaleContract.minStandardRooms(),
				scaleContract.maxStandardRooms(),
				"standardRooms");
		this.specialRooms = requireRange(specialRooms, 0, 8, "specialRooms");
		this.fixedCapsuleChance = requireChance(fixedCapsuleChance, "fixedCapsuleChance");
		this.specialFindChance = requireChance(specialFindChance, "specialFindChance");
		this.lockedBranchWeight = requireRange(lockedBranchWeight, 0, 10, "lockedBranchWeight");
		this.fixtureWeights = copyFixtureWeights(fixtureWeights);
	}

	public String id() {
		return id;
	}

	public MissionSiteTheme siteTheme() {
		return siteTheme;
	}

	public MissionRouteShape routeShape() {
		return routeShape;
	}

	public MissionSize missionSize() {
		return missionSize;
	}

	public MissionRewardBias primaryRewardBias() {
		return primaryRewardBias;
	}

	public MissionRewardBias secondaryRewardBias() {
		return secondaryRewardBias;
	}

	public MissionPressureModel pressureModel() {
		return pressureModel;
	}

	public MissionEnemyTable enemyTable() {
		return enemyTable;
	}

	public int dangerBand() {
		return dangerBand;
	}

	public int standardRooms() {
		return standardRooms;
	}

	public int specialRooms() {
		return specialRooms;
	}

	public float fixedCapsuleChance() {
		return fixedCapsuleChance;
	}

	public float specialFindChance() {
		return specialFindChance;
	}

	public int lockedBranchWeight() {
		return lockedBranchWeight;
	}

	public Map<MissionFixtureTag, Integer> fixtureWeights() {
		return Collections.unmodifiableMap(fixtureWeights);
	}

	private static String requireText(String value, String name) {
		if (value == null) {
			throw new NullPointerException(name);
		}
		if (value.trim().isEmpty()) {
			throw new IllegalArgumentException(name + " must not be blank");
		}
		return value;
	}

	private static int requireRange(int value, int min, int max, String name) {
		if (value < min || value > max) {
			throw new IllegalArgumentException(name + " must be between " + min + " and " + max);
		}
		return value;
	}

	private static void requireSupportedRouteShape(
			MissionRouteShape routeShape,
			MissionScaleContract scaleContract) {
		if (!scaleContract.supportedRouteShapes().contains(routeShape)) {
			throw new IllegalArgumentException(
					"routeShape " + routeShape + " is not supported for missionSize " + scaleContract.size());
		}
	}

	private static float requireChance(float value, String name) {
		if (Float.isNaN(value) || value < 0f || value > 1f) {
			throw new IllegalArgumentException(name + " must be between 0 and 1");
		}
		return value;
	}

	private static EnumMap<MissionFixtureTag, Integer> copyFixtureWeights(
			EnumMap<MissionFixtureTag, Integer> fixtureWeights) {
		Objects.requireNonNull(fixtureWeights, "fixtureWeights");

		EnumMap<MissionFixtureTag, Integer> copy = new EnumMap<>(MissionFixtureTag.class);
		long totalWeight = 0;
		for (Map.Entry<MissionFixtureTag, Integer> entry : fixtureWeights.entrySet()) {
			Integer weight = Objects.requireNonNull(entry.getValue(), "fixtureWeights value");
			if (weight < 0) {
				throw new IllegalArgumentException("fixtureWeights value must be non-negative");
			}
			totalWeight += weight;
			copy.put(entry.getKey(), weight);
		}
		if (totalWeight <= 0) {
			throw new IllegalArgumentException("fixtureWeights total must be greater than 0");
		}
		return copy;
	}
}
