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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.EnumSet;

import org.junit.Test;

public class MissionScaleContractTest {

	@Test
	public void forSizeRejectsNull() {
		assertThrows(NullPointerException.class, () -> MissionScaleContract.forSize(null));
	}

	@Test
	public void pocContractKeepsCurrentRoomTarget() {
		MissionScaleContract contract = MissionScaleContract.forSize(MissionSize.POC);

		assertEquals(MissionSize.POC, contract.size());
		assertEquals(3, contract.minStandardRooms());
		assertEquals(6, contract.targetStandardRooms());
		assertEquals(20, contract.maxStandardRooms());
		assertEquals(3, contract.minSectors());
		assertEquals(4, contract.targetSectors());
		assertEquals(5, contract.maxSectors());
		assertEquals(100, contract.maxGenerationAttempts());
		assertEquals(100, contract.minWalkableCells());
		assertEquals(250, contract.targetWalkableCells());
		assertEquals(400, contract.minFootprintCells());
		assertEquals(900, contract.targetFootprintCells());
		assertEquals(EnumSet.allOf(MissionRouteShape.class), contract.supportedRouteShapes());
	}

	@Test
	public void largerContractsExposeHigherTargetsThanPoc() {
		MissionScaleContract poc = MissionScaleContract.forSize(MissionSize.POC);
		MissionScaleContract standard = MissionScaleContract.forSize(MissionSize.STANDARD);
		MissionScaleContract large = MissionScaleContract.forSize(MissionSize.LARGE);
		MissionScaleContract expedition = MissionScaleContract.forSize(MissionSize.EXPEDITION);

		assertTrue(standard.targetStandardRooms() > poc.targetStandardRooms());
		assertTrue(large.targetStandardRooms() > standard.targetStandardRooms());
		assertTrue(expedition.targetStandardRooms() > large.targetStandardRooms());
		assertTrue(standard.targetSectors() > poc.targetSectors());
		assertTrue(large.targetSectors() > standard.targetSectors());
		assertTrue(expedition.targetSectors() > large.targetSectors());
		assertEquals(72, MissionScaleContract.MAX_SUPPORTED_STANDARD_ROOMS);
	}

	@Test
	public void supportedRouteShapesReturnsDefensiveCopy() {
		MissionScaleContract contract = MissionScaleContract.forSize(MissionSize.LARGE);

		EnumSet<MissionRouteShape> supported = contract.supportedRouteShapes();
		supported.remove(MissionRouteShape.BRANCHING);

		assertTrue(contract.supportedRouteShapes().contains(MissionRouteShape.BRANCHING));
		assertFalse(contract.supportedRouteShapes().contains(MissionRouteShape.LINEAR));
	}

	@Test
	public void allMissionSizesHaveContracts() {
		for (MissionSize size : MissionSize.values()) {
			MissionScaleContract contract = MissionScaleContract.forSize(size);

			assertNotNull(contract);
			assertEquals(size, contract.size());
			assertFalse(contract.supportedRouteShapes().isEmpty());
			assertTrue(contract.minStandardRooms() <= contract.targetStandardRooms());
			assertTrue(contract.targetStandardRooms() <= contract.maxStandardRooms());
			assertTrue(contract.minSectors() <= contract.targetSectors());
			assertTrue(contract.targetSectors() <= contract.maxSectors());
		}
	}
}
