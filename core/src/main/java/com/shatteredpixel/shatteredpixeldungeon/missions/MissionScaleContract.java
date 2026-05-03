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

import java.util.EnumSet;
import java.util.Objects;

public final class MissionScaleContract {

	public static final int MAX_SUPPORTED_STANDARD_ROOMS = 72;

	private final MissionSize size;
	private final int minStandardRooms;
	private final int targetStandardRooms;
	private final int maxStandardRooms;
	private final int minSpecialRooms;
	private final int maxSpecialRooms;
	private final int minSectors;
	private final int targetSectors;
	private final int maxSectors;
	private final int minCriticalPathDistance;
	private final int targetCriticalPathDistance;
	private final int minOptionalBranches;
	private final int targetOptionalBranches;
	private final int maxGenerationAttempts;
	private final int minWalkableCells;
	private final int targetWalkableCells;
	private final int minFootprintCells;
	private final int targetFootprintCells;
	private final EnumSet<MissionRouteShape> supportedRouteShapes;

	private MissionScaleContract(
			MissionSize size,
			int minStandardRooms,
			int targetStandardRooms,
			int maxStandardRooms,
			int minSpecialRooms,
			int maxSpecialRooms,
			int minSectors,
			int targetSectors,
			int maxSectors,
			int minCriticalPathDistance,
			int targetCriticalPathDistance,
			int minOptionalBranches,
			int targetOptionalBranches,
			int maxGenerationAttempts,
			int minWalkableCells,
			int targetWalkableCells,
			int minFootprintCells,
			int targetFootprintCells,
			EnumSet<MissionRouteShape> supportedRouteShapes) {
		this.size = Objects.requireNonNull(size, "size");
		this.minStandardRooms = minStandardRooms;
		this.targetStandardRooms = targetStandardRooms;
		this.maxStandardRooms = maxStandardRooms;
		this.minSpecialRooms = minSpecialRooms;
		this.maxSpecialRooms = maxSpecialRooms;
		this.minSectors = minSectors;
		this.targetSectors = targetSectors;
		this.maxSectors = maxSectors;
		this.minCriticalPathDistance = minCriticalPathDistance;
		this.targetCriticalPathDistance = targetCriticalPathDistance;
		this.minOptionalBranches = minOptionalBranches;
		this.targetOptionalBranches = targetOptionalBranches;
		this.maxGenerationAttempts = maxGenerationAttempts;
		this.minWalkableCells = minWalkableCells;
		this.targetWalkableCells = targetWalkableCells;
		this.minFootprintCells = minFootprintCells;
		this.targetFootprintCells = targetFootprintCells;
		this.supportedRouteShapes = copySupportedRouteShapes(supportedRouteShapes);

		validateOrderedRange(minStandardRooms, targetStandardRooms, maxStandardRooms, "standardRooms");
		validateOrderedRange(minSectors, targetSectors, maxSectors, "sectors");
		validateNonNegative(minSpecialRooms, "minSpecialRooms");
		validateNonNegative(maxSpecialRooms, "maxSpecialRooms");
		if (minSpecialRooms > maxSpecialRooms) {
			throw new IllegalArgumentException("specialRooms min must be <= max");
		}
		validateNonNegative(minCriticalPathDistance, "minCriticalPathDistance");
		validateNonNegative(targetCriticalPathDistance, "targetCriticalPathDistance");
		validateNonNegative(minOptionalBranches, "minOptionalBranches");
		validateNonNegative(targetOptionalBranches, "targetOptionalBranches");
		validateNonNegative(minWalkableCells, "minWalkableCells");
		validateNonNegative(targetWalkableCells, "targetWalkableCells");
		validateNonNegative(minFootprintCells, "minFootprintCells");
		validateNonNegative(targetFootprintCells, "targetFootprintCells");
		if (maxGenerationAttempts <= 0) {
			throw new IllegalArgumentException("maxGenerationAttempts must be greater than 0");
		}
	}

	public static MissionScaleContract forSize(MissionSize size) {
		Objects.requireNonNull(size, "size");
		switch (size) {
			case POC:
				return contract(size, 3, 6, 20, 3, 4, 5, 100, 250, 400, 900,
						EnumSet.allOf(MissionRouteShape.class), 100);
			case STANDARD:
				return contract(size, 10, 16, 32, 5, 6, 8, 250, 600, 900, 1800,
						EnumSet.allOf(MissionRouteShape.class), 200);
			case LARGE:
				return contract(size, 20, 32, 56, 7, 9, 12, 600, 1200, 1800, 3600,
						EnumSet.of(MissionRouteShape.BRANCHING, MissionRouteShape.LOOP,
								MissionRouteShape.FIGURE_EIGHT, MissionRouteShape.GRID), 300);
			case EXPEDITION:
				return contract(size, 32, 48, 72, 10, 14, 18, 1000, 2000, 3000, 6000,
						EnumSet.of(MissionRouteShape.LOOP, MissionRouteShape.FIGURE_EIGHT,
								MissionRouteShape.GRID), 400);
			default:
				throw new IllegalArgumentException("Unknown mission size: " + size);
		}
	}

	private static MissionScaleContract contract(
			MissionSize size,
			int minStandardRooms,
			int targetStandardRooms,
			int maxStandardRooms,
			int minSectors,
			int targetSectors,
			int maxSectors,
			int minWalkableCells,
			int targetWalkableCells,
			int minFootprintCells,
			int targetFootprintCells,
			EnumSet<MissionRouteShape> supportedRouteShapes,
			int maxGenerationAttempts) {
		return new MissionScaleContract(
				size,
				minStandardRooms,
				targetStandardRooms,
				maxStandardRooms,
				0,
				8,
				minSectors,
				targetSectors,
				maxSectors,
				0,
				0,
				0,
				0,
				maxGenerationAttempts,
				minWalkableCells,
				targetWalkableCells,
				minFootprintCells,
				targetFootprintCells,
				supportedRouteShapes);
	}

	public MissionSize size() {
		return size;
	}

	public int minStandardRooms() {
		return minStandardRooms;
	}

	public int targetStandardRooms() {
		return targetStandardRooms;
	}

	public int maxStandardRooms() {
		return maxStandardRooms;
	}

	public int minSpecialRooms() {
		return minSpecialRooms;
	}

	public int maxSpecialRooms() {
		return maxSpecialRooms;
	}

	public int minSectors() {
		return minSectors;
	}

	public int targetSectors() {
		return targetSectors;
	}

	public int maxSectors() {
		return maxSectors;
	}

	public int minCriticalPathDistance() {
		return minCriticalPathDistance;
	}

	public int targetCriticalPathDistance() {
		return targetCriticalPathDistance;
	}

	public int minOptionalBranches() {
		return minOptionalBranches;
	}

	public int targetOptionalBranches() {
		return targetOptionalBranches;
	}

	public int maxGenerationAttempts() {
		return maxGenerationAttempts;
	}

	public int minWalkableCells() {
		return minWalkableCells;
	}

	public int targetWalkableCells() {
		return targetWalkableCells;
	}

	public int minFootprintCells() {
		return minFootprintCells;
	}

	public int targetFootprintCells() {
		return targetFootprintCells;
	}

	public EnumSet<MissionRouteShape> supportedRouteShapes() {
		return EnumSet.copyOf(supportedRouteShapes);
	}

	private static void validateOrderedRange(int min, int target, int max, String name) {
		if (min > target || target > max) {
			throw new IllegalArgumentException(name + " must satisfy min <= target <= max");
		}
	}

	private static void validateNonNegative(int value, String name) {
		if (value < 0) {
			throw new IllegalArgumentException(name + " must be non-negative");
		}
	}

	private static EnumSet<MissionRouteShape> copySupportedRouteShapes(
			EnumSet<MissionRouteShape> supportedRouteShapes) {
		Objects.requireNonNull(supportedRouteShapes, "supportedRouteShapes");
		if (supportedRouteShapes.isEmpty()) {
			throw new IllegalArgumentException("supportedRouteShapes must not be empty");
		}
		return EnumSet.copyOf(supportedRouteShapes);
	}
}
