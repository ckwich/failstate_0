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

import com.watabou.utils.Bundle;

import java.util.EnumMap;
import java.util.EnumSet;

import org.junit.Test;

public class MissionCargoProcessorTest {

	@Test
	public void resourceLedgerTracksAmountsAndCopiesIndependently() {
		MissionResourceLedger ledger = new MissionResourceLedger();

		assertTrue(ledger.isEmpty());

		ledger.add(MissionResourceType.SCRAP_ALLOY, 2);
		ledger.add(MissionResourceType.SCRAP_ALLOY, 3);
		ledger.add(MissionResourceType.CIRCUITRY, 1);
		MissionResourceLedger copy = ledger.copy();
		ledger.add(MissionResourceType.BIOMASS, 4);

		assertEquals(5, ledger.amount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(1, ledger.amount(MissionResourceType.CIRCUITRY));
		assertEquals(4, ledger.amount(MissionResourceType.BIOMASS));
		assertFalse(ledger.isEmpty());
		assertEquals(5, copy.amount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(1, copy.amount(MissionResourceType.CIRCUITRY));
		assertEquals(0, copy.amount(MissionResourceType.BIOMASS));
	}

	@Test
	public void resourceLedgerStoresAndRestoresThroughBundle() {
		MissionResourceLedger ledger = new MissionResourceLedger();
		ledger.add(MissionResourceType.SCRAP_ALLOY, 4);
		ledger.add(MissionResourceType.CIRCUITRY, 2);

		Bundle bundle = new Bundle();
		ledger.storeInBundle(bundle);

		MissionResourceLedger restored = new MissionResourceLedger();
		restored.restoreFromBundle(bundle);

		assertEquals(4, restored.amount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(2, restored.amount(MissionResourceType.CIRCUITRY));
		assertEquals(0, restored.amount(MissionResourceType.BIOMASS));
		assertFalse(restored.isEmpty());
	}

	@Test
	public void cargoProcessorConvertsEntriesIntoResourceLedger() {
		MissionCargo cargo = new MissionCargo();
		cargo.add(entry(
				"loader_servo",
				3,
				resourceYield(MissionResourceType.SCRAP_ALLOY, 2, MissionResourceType.CIRCUITRY, 1)));
		cargo.add(entry(
				"sealed_sensor_pack",
				4,
				resourceYield(MissionResourceType.CIRCUITRY, 3)));
		cargo.add(entry(
				"biomass_sample",
				2,
				resourceYield(MissionResourceType.BIOMASS, 1)));

		MissionResourceLedger ledger = MissionCargoProcessor.process(cargo);

		assertEquals(2, ledger.amount(MissionResourceType.SCRAP_ALLOY));
		assertEquals(4, ledger.amount(MissionResourceType.CIRCUITRY));
		assertEquals(1, ledger.amount(MissionResourceType.BIOMASS));
		assertFalse(ledger.isEmpty());
		assertEquals(3, cargo.entries().size());
	}

	private static MissionSalvageEntry entry(
			String id,
			int value,
			EnumMap<MissionResourceType, Integer> resourceYields) {
		return new MissionSalvageEntry(
				id,
				id + "_name",
				1,
				1,
				value,
				resourceYields,
				EnumSet.of(MissionSalvageUse.PROCESS));
	}

	private static EnumMap<MissionResourceType, Integer> resourceYield(
			MissionResourceType firstType,
			int firstAmount) {
		EnumMap<MissionResourceType, Integer> yields = new EnumMap<>(MissionResourceType.class);
		yields.put(firstType, firstAmount);
		return yields;
	}

	private static EnumMap<MissionResourceType, Integer> resourceYield(
			MissionResourceType firstType,
			int firstAmount,
			MissionResourceType secondType,
			int secondAmount) {
		EnumMap<MissionResourceType, Integer> yields = resourceYield(firstType, firstAmount);
		yields.put(secondType, secondAmount);
		return yields;
	}
}
