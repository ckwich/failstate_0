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

public enum MissionAlertBand {
	QUIET,
	ELEVATED,
	ACTIVE,
	SURGING,
	CRITICAL;

	static MissionAlertBand forCrossedThresholdCount(int crossedThresholdCount) {
		if (crossedThresholdCount <= 0) {
			return QUIET;
		}
		MissionAlertBand[] bands = values();
		return bands[Math.min(crossedThresholdCount, bands.length - 1)];
	}
}
