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
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.watabou.utils.Bundle;

import java.util.Collections;
import java.util.EnumSet;

import org.junit.Test;

public class MissionCargoTest {

	@Test
	public void cargoStartsEmptyWithDefaultCapacity() {
		MissionCargo cargo = new MissionCargo();

		assertEquals(8, cargo.capacity());
		assertEquals(0, cargo.usedCapacity());
		assertEquals(8, cargo.remainingCapacity());
		assertEquals(0, cargo.totalValue());
		assertTrue(cargo.entries().isEmpty());
	}

	@Test
	public void addingEntriesConsumesCapacityAndReportsTotals() {
		MissionCargo cargo = new MissionCargo();
		MissionSalvageEntry small = entry("cable_spool", 1, 1);
		MissionSalvageEntry medium = entry("loader_servo", 2, 3);

		assertEquals(MissionCargoResult.ADDED, cargo.add(small));
		assertEquals(MissionCargoResult.ADDED, cargo.add(medium));

		assertTrue(cargo.contains("cable_spool"));
		assertTrue(cargo.contains("loader_servo"));
		assertEquals(3, cargo.usedCapacity());
		assertEquals(5, cargo.remainingCapacity());
		assertEquals(4, cargo.totalValue());
		assertEquals(small, cargo.entries().get(0));
		assertEquals(medium, cargo.entries().get(1));
	}

	@Test
	public void entryThatExceedsRemainingCapacityFailsWithoutMutation() {
		MissionCargo cargo = new MissionCargo();
		MissionSalvageEntry first = entry("industrial_actuator", 6, 6);
		MissionSalvageEntry tooLarge = entry("hull_plate_bundle", 3, 4);

		assertEquals(MissionCargoResult.ADDED, cargo.add(first));
		assertEquals(MissionCargoResult.NO_SPACE, cargo.add(tooLarge));

		assertFalse(cargo.contains("hull_plate_bundle"));
		assertEquals(6, cargo.usedCapacity());
		assertEquals(2, cargo.remainingCapacity());
		assertEquals(6, cargo.totalValue());
		assertEquals(1, cargo.entries().size());
	}

	@Test
	public void duplicateEntryIdsFailWithoutMutation() {
		MissionCargo cargo = new MissionCargo();

		assertEquals(MissionCargoResult.ADDED, cargo.add(entry("sealed_sensor_pack", 1, 4)));
		assertEquals(MissionCargoResult.DUPLICATE, cargo.add(entry("sealed_sensor_pack", 2, 6)));

		assertEquals(1, cargo.usedCapacity());
		assertEquals(4, cargo.totalValue());
		assertEquals(1, cargo.entries().size());
	}

	@Test
	public void cargoEntriesAreImmutable() {
		MissionCargo cargo = new MissionCargo();
		cargo.add(entry("loader_servo", 2, 3));

		try {
			cargo.entries().add(entry("sealed_sensor_pack", 1, 4));
			fail("entries should be immutable");
		} catch (UnsupportedOperationException expected) {
			// expected
		}
	}

	@Test
	public void cargoStoresAndRestoresThroughBundle() {
		MissionCargo cargo = new MissionCargo();
		MissionSalvageEntry first = entry("loader_servo", 2, 3);
		MissionSalvageEntry second = entry("sealed_sensor_pack", 1, 4);
		cargo.add(first);
		cargo.add(second);

		Bundle bundle = new Bundle();
		cargo.storeInBundle(bundle);

		MissionCargo restored = new MissionCargo();
		restored.restoreFromBundle(bundle);

		assertEquals(8, restored.capacity());
		assertEquals(3, restored.usedCapacity());
		assertEquals(5, restored.remainingCapacity());
		assertEquals(7, restored.totalValue());
		assertEquals(2, restored.entries().size());
		assertEntryEquals(first, restored.entries().get(0));
		assertEntryEquals(second, restored.entries().get(1));
	}

	private static MissionSalvageEntry entry(String id, int missionCargoSize, int value) {
		return new MissionSalvageEntry(
				id,
				id + "_name",
				missionCargoSize,
				missionCargoSize,
				value,
				Collections.singletonMap(MissionResourceType.SCRAP_ALLOY, value + 1),
				EnumSet.of(MissionSalvageUse.PROCESS));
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
}
