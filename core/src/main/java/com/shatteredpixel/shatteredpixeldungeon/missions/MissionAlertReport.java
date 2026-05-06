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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class MissionAlertReport {

	private final int alertValue;
	private final MissionAlertBand band;
	private final int[] thresholds;
	private final int nextThreshold;
	private final List<Integer> crossedThresholds;

	MissionAlertReport(
			int alertValue,
			int[] thresholds,
			List<Integer> crossedThresholds) {
		if (alertValue < 0) {
			throw new IllegalArgumentException("alertValue must not be negative");
		}
		this.alertValue = alertValue;
		this.thresholds = copyThresholds(thresholds);
		this.band = MissionAlertBand.forCrossedThresholdCount(
				reachedThresholdCount(alertValue, this.thresholds));
		this.nextThreshold = nextThreshold(alertValue, this.thresholds);
		this.crossedThresholds = Collections.unmodifiableList(new ArrayList<>(
				Objects.requireNonNull(crossedThresholds, "crossedThresholds")));
	}

	public int alertValue() {
		return alertValue;
	}

	public MissionAlertBand band() {
		return band;
	}

	public int[] thresholds() {
		return Arrays.copyOf(thresholds, thresholds.length);
	}

	public int nextThreshold() {
		return nextThreshold;
	}

	public List<Integer> crossedThresholds() {
		return crossedThresholds;
	}

	private static int[] copyThresholds(int[] thresholds) {
		Objects.requireNonNull(thresholds, "thresholds");
		if (thresholds.length == 0) {
			throw new IllegalArgumentException("thresholds must not be empty");
		}
		int[] copy = Arrays.copyOf(thresholds, thresholds.length);
		int previous = 0;
		for (int threshold : copy) {
			if (threshold <= previous) {
				throw new IllegalArgumentException("thresholds must be positive and strictly ascending");
			}
			previous = threshold;
		}
		return copy;
	}

	private static int reachedThresholdCount(int alertValue, int[] thresholds) {
		int count = 0;
		for (int threshold : thresholds) {
			if (alertValue >= threshold) {
				count++;
			}
		}
		return count;
	}

	private static int nextThreshold(int alertValue, int[] thresholds) {
		for (int threshold : thresholds) {
			if (alertValue < threshold) {
				return threshold;
			}
		}
		return -1;
	}
}
