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

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class MissionFixtureContentResolver {

	private MissionFixtureContentResolver() {
	}

	public static MissionFixtureContents resolve(MissionFixturePlacement placement) {
		Objects.requireNonNull(placement, "placement");
		return new MissionFixtureContents(placement.id(), entriesFor(placement));
	}

	private static List<MissionSalvageEntry> entriesFor(MissionFixturePlacement placement) {
		switch (placement.rewardProfile()) {
			case LOW:
				return Collections.singletonList(lowEntry(placement));
			case MID:
				return Collections.singletonList(midEntry(placement));
			case HIGH:
				return highEntries(placement);
			case SPECIAL:
				return specialEntries();
			default:
				throw new IllegalArgumentException("unknown reward profile: " + placement.rewardProfile());
		}
	}

	private static MissionSalvageEntry lowEntry(MissionFixturePlacement placement) {
		return variantIndex(placement, 2) == 0 ? cableSpool() : hullFasteners();
	}

	private static MissionSalvageEntry midEntry(MissionFixturePlacement placement) {
		switch (variantIndex(placement, 3)) {
			case 0:
				return crackedScannerBoard();
			case 1:
				return hullPlateBundle();
			default:
				return loaderServo();
		}
	}

	private static List<MissionSalvageEntry> highEntries(MissionFixturePlacement placement) {
		if (variantIndex(placement, 2) == 0) {
			return Arrays.asList(loaderServo(), sealedSensorPack());
		}
		return Arrays.asList(sealedSensorPack(), biomassSample());
	}

	private static List<MissionSalvageEntry> specialEntries() {
		return Arrays.asList(industrialActuator(), hullFasteners(), biomassSample());
	}

	private static int variantIndex(MissionFixturePlacement placement, int variants) {
		return Math.floorMod(placement.id() + placement.anchorCell(), variants);
	}

	private static MissionSalvageEntry cableSpool() {
		return entry(
				"cable_spool",
				"cable_spool_name",
				1,
				1,
				1,
				resourceYield(MissionResourceType.CIRCUITRY, 1),
				EnumSet.of(MissionSalvageUse.PROCESS, MissionSalvageUse.PROJECT_INPUT));
	}

	private static MissionSalvageEntry hullFasteners() {
		return entry(
				"hull_fasteners",
				"hull_fasteners_name",
				1,
				1,
				1,
				resourceYield(MissionResourceType.SCRAP_ALLOY, 1),
				EnumSet.of(MissionSalvageUse.PROCESS));
	}

	private static MissionSalvageEntry crackedScannerBoard() {
		return entry(
				"cracked_scanner_board",
				"cracked_scanner_board_name",
				1,
				1,
				2,
				resourceYield(MissionResourceType.CIRCUITRY, 2),
				EnumSet.of(
						MissionSalvageUse.PROCESS,
						MissionSalvageUse.ANALYSIS,
						MissionSalvageUse.PROJECT_INPUT));
	}

	private static MissionSalvageEntry loaderServo() {
		EnumMap<MissionResourceType, Integer> yields = resourceYield(MissionResourceType.SCRAP_ALLOY, 2);
		yields.put(MissionResourceType.CIRCUITRY, 1);
		return entry(
				"loader_servo",
				"loader_servo_name",
				2,
				2,
				3,
				yields,
				EnumSet.of(MissionSalvageUse.PROCESS, MissionSalvageUse.CRAFTING_INPUT));
	}

	private static MissionSalvageEntry hullPlateBundle() {
		return entry(
				"hull_plate_bundle",
				"hull_plate_bundle_name",
				3,
				3,
				3,
				resourceYield(MissionResourceType.SCRAP_ALLOY, 3),
				EnumSet.of(MissionSalvageUse.PROCESS, MissionSalvageUse.PROJECT_INPUT));
	}

	private static MissionSalvageEntry biomassSample() {
		return entry(
				"biomass_sample",
				"biomass_sample_name",
				1,
				1,
				2,
				resourceYield(MissionResourceType.BIOMASS, 1),
				EnumSet.of(MissionSalvageUse.PROCESS, MissionSalvageUse.ANALYSIS));
	}

	private static MissionSalvageEntry sealedSensorPack() {
		return entry(
				"sealed_sensor_pack",
				"sealed_sensor_pack_name",
				1,
				1,
				4,
				resourceYield(MissionResourceType.CIRCUITRY, 3),
				EnumSet.of(MissionSalvageUse.ANALYSIS, MissionSalvageUse.CRAFTING_INPUT));
	}

	private static MissionSalvageEntry industrialActuator() {
		EnumMap<MissionResourceType, Integer> yields = resourceYield(MissionResourceType.SCRAP_ALLOY, 4);
		yields.put(MissionResourceType.CIRCUITRY, 2);
		return entry(
				"industrial_actuator",
				"industrial_actuator_name",
				4,
				4,
				6,
				yields,
				EnumSet.of(MissionSalvageUse.PROJECT_INPUT, MissionSalvageUse.CRAFTING_INPUT));
	}

	private static MissionSalvageEntry entry(
			String id,
			String nameKey,
			int missionCargoSize,
			int baseStorageSize,
			int value,
			Map<MissionResourceType, Integer> resourceYields,
			EnumSet<MissionSalvageUse> uses) {
		return new MissionSalvageEntry(
				id,
				nameKey,
				missionCargoSize,
				baseStorageSize,
				value,
				resourceYields,
				uses);
	}

	private static EnumMap<MissionResourceType, Integer> resourceYield(MissionResourceType type, int amount) {
		EnumMap<MissionResourceType, Integer> yields = new EnumMap<>(MissionResourceType.class);
		yields.put(type, amount);
		return yields;
	}
}
