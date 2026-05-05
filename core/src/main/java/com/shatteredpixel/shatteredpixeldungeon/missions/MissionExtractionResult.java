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

import java.util.Objects;

public final class MissionExtractionResult {

	private final boolean success;
	private final MissionResourceLedger resources;
	private final int cargoValue;
	private final int cargoEntries;

	public MissionExtractionResult(
			boolean success,
			MissionResourceLedger resources,
			int cargoValue,
			int cargoEntries) {
		if (cargoValue < 0) {
			throw new IllegalArgumentException("cargoValue must be non-negative");
		}
		if (cargoEntries < 0) {
			throw new IllegalArgumentException("cargoEntries must be non-negative");
		}
		this.success = success;
		this.resources = Objects.requireNonNull(resources, "resources").copy();
		this.cargoValue = cargoValue;
		this.cargoEntries = cargoEntries;
	}

	public boolean success() {
		return success;
	}

	public MissionResourceLedger resources() {
		return resources.copy();
	}

	public int cargoValue() {
		return cargoValue;
	}

	public int cargoEntries() {
		return cargoEntries;
	}
}
