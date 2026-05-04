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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class MissionFixtureContentResolverTest {

	@Test
	public void lowRewardFixturesProduceSmallSalvageEntries() {
		MissionFixtureContents contents = MissionFixtureContentResolver.resolve(
				placement(1, 10, MissionFixtureRewardProfile.LOW));

		assertTrue(contents.entryCount() >= 1);
		for (MissionSalvageEntry entry : contents.entries()) {
			assertTrue(entry.missionCargoSize() <= 1);
			assertTrue(entry.baseStorageSize() <= 1);
			assertTrue(entry.value() >= 1);
			assertFalse(entry.resourceYields().isEmpty());
			assertFalse(entry.uses().isEmpty());
		}
	}

	@Test
	public void highRewardFixturesProduceMoreTotalValueThanLowRewardFixtures() {
		MissionFixtureContents low = MissionFixtureContentResolver.resolve(
				placement(2, 20, MissionFixtureRewardProfile.LOW));
		MissionFixtureContents high = MissionFixtureContentResolver.resolve(
				placement(3, 30, MissionFixtureRewardProfile.HIGH));

		assertTrue(high.totalValue() > low.totalValue());
		assertTrue(high.totalMissionCargoSize() >= low.totalMissionCargoSize());
		assertTrue(high.totalBaseStorageSize() >= low.totalBaseStorageSize());
	}

	@Test
	public void samePlacementProducesSameContentsEveryTime() {
		MissionFixturePlacement placement = placement(4, 40, MissionFixtureRewardProfile.MID);

		MissionFixtureContents first = MissionFixtureContentResolver.resolve(placement);
		MissionFixtureContents second = MissionFixtureContentResolver.resolve(placement);

		assertEquals(first.placementId(), second.placementId());
		assertEquals(first.entryCount(), second.entryCount());
		assertEquals(first.totalValue(), second.totalValue());
		for (int i = 0; i < first.entryCount(); i++) {
			assertEntryEquals(first.entries().get(i), second.entries().get(i));
		}
	}

	@Test
	public void differentPlacementIdsCanChooseDifferentSameTierVariants() {
		MissionFixtureContents first = MissionFixtureContentResolver.resolve(
				placement(5, 50, MissionFixtureRewardProfile.LOW));
		MissionFixtureContents second = MissionFixtureContentResolver.resolve(
				placement(6, 50, MissionFixtureRewardProfile.LOW));

		assertNotEquals(first.entries().get(0).id(), second.entries().get(0).id());
	}

	@Test
	public void entriesReportMissionAndBaseStorageShare() {
		MissionSalvageEntry entry = new MissionSalvageEntry(
				"loader_servo",
				"loader_servo_name",
				2,
				2,
				3,
				Collections.singletonMap(MissionResourceType.SCRAP_ALLOY, 2),
				EnumSet.of(MissionSalvageUse.PROCESS, MissionSalvageUse.CRAFTING_INPUT));

		assertEquals(0.25f, entry.missionCargoShare(8), 0.0001f);
		assertEquals(0.025f, entry.baseStorageShare(80), 0.0001f);

		try {
			entry.missionCargoShare(0);
			fail("mission cargo share should reject non-positive capacity");
		} catch (IllegalArgumentException expected) {
			// expected
		}

		try {
			entry.baseStorageShare(0);
			fail("base storage share should reject non-positive capacity");
		} catch (IllegalArgumentException expected) {
			// expected
		}
	}

	@Test
	public void resolverStarterSetIncludesExpectedValueAndSizeRoles() {
		MissionFixtureContents low = MissionFixtureContentResolver.resolve(
				placement(8, 80, MissionFixtureRewardProfile.LOW));
		MissionFixtureContents mid = MissionFixtureContentResolver.resolve(
				placement(9, 90, MissionFixtureRewardProfile.MID));
		MissionFixtureContents high = MissionFixtureContentResolver.resolve(
				placement(10, 100, MissionFixtureRewardProfile.HIGH));
		MissionFixtureContents special = MissionFixtureContentResolver.resolve(
				placement(11, 110, MissionFixtureRewardProfile.SPECIAL));

		List<MissionSalvageEntry> entries = new java.util.ArrayList<>();
		entries.addAll(low.entries());
		entries.addAll(mid.entries());
		entries.addAll(high.entries());
		entries.addAll(special.entries());

		assertTrue(contains(entries, "cable_spool"));
		assertTrue(contains(entries, "hull_fasteners"));
		assertTrue(contains(entries, "sealed_sensor_pack"));
		assertTrue(contains(entries, "industrial_actuator"));
		assertTrue(hasUse(entries, MissionSalvageUse.PROJECT_INPUT));
		assertTrue(hasUse(entries, MissionSalvageUse.CRAFTING_INPUT));
		assertTrue(hasUse(entries, MissionSalvageUse.ANALYSIS));
		assertTrue(hasResource(entries, MissionResourceType.SCRAP_ALLOY));
		assertTrue(hasResource(entries, MissionResourceType.CIRCUITRY));
		assertTrue(hasResource(entries, MissionResourceType.BIOMASS));
	}

	private static void assertEntryEquals(MissionSalvageEntry expected, MissionSalvageEntry actual) {
		assertEquals(expected.id(), actual.id());
		assertEquals(expected.nameKey(), actual.nameKey());
		assertEquals(expected.missionCargoSize(), actual.missionCargoSize());
		assertEquals(expected.baseStorageSize(), actual.baseStorageSize());
		assertEquals(expected.value(), actual.value());
		assertEquals(expected.resourceYields(), actual.resourceYields());
		assertEquals(expected.uses(), actual.uses());
	}

	private static boolean contains(List<MissionSalvageEntry> entries, String id) {
		for (MissionSalvageEntry entry : entries) {
			if (entry.id().equals(id)) {
				return true;
			}
		}
		return false;
	}

	private static boolean hasUse(List<MissionSalvageEntry> entries, MissionSalvageUse use) {
		for (MissionSalvageEntry entry : entries) {
			if (entry.uses().contains(use)) {
				return true;
			}
		}
		return false;
	}

	private static boolean hasResource(List<MissionSalvageEntry> entries, MissionResourceType type) {
		for (MissionSalvageEntry entry : entries) {
			for (Map.Entry<MissionResourceType, Integer> yield : entry.resourceYields().entrySet()) {
				if (yield.getKey() == type && yield.getValue() > 0) {
					return true;
				}
			}
		}
		return false;
	}

	private static MissionFixturePlacement placement(
			int id,
			int cell,
			MissionFixtureRewardProfile rewardProfile) {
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
				MissionFixtureArchetype.LOCKER);
	}
}
