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

public final class MissionSwarmPressure {

	public static final int DEFAULT_RELEASE_LIMIT = 1;
	public static final int DEFAULT_RELEASE_DISTANCE = 8;

	private MissionSwarmPressure() {
	}

	public static int reinforcementBudget(MissionAlertReport report) {
		Objects.requireNonNull(report, "report");
		int budget = 0;
		for (int crossedThreshold : report.crossedThresholds()) {
			budget += reinforcementBudget(bandForThreshold(report, crossedThreshold));
		}
		return budget;
	}

	private static MissionAlertBand bandForThreshold(MissionAlertReport report, int crossedThreshold) {
		int[] thresholds = report.thresholds();
		for (int i = 0; i < thresholds.length; i++) {
			if (thresholds[i] == crossedThreshold) {
				return MissionAlertBand.forCrossedThresholdCount(i + 1);
			}
		}
		throw new IllegalArgumentException(
				"crossed threshold is not part of report thresholds: " + crossedThreshold);
	}

	private static int reinforcementBudget(MissionAlertBand band) {
		switch (band) {
			case ELEVATED:
				return 1;
			case ACTIVE:
				return 2;
			case SURGING:
				return 3;
			case CRITICAL:
				return 4;
			case QUIET:
			default:
				return 0;
		}
	}
}
