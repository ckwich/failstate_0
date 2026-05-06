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

import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class MissionAlertState implements Bundlable {

	private static final String ALERT_VALUE = "alert_value";
	private static final String CROSSED_THRESHOLDS = "crossed_thresholds";

	private MissionAlertTuning tuning;
	private int alertValue;
	private final Set<Integer> crossedThresholds = new HashSet<>();
	private List<Integer> lastCrossedThresholds = Collections.emptyList();

	public MissionAlertState() {
		this(MissionAlertTuning.forPressureModel(MissionPressureModel.ALERT_SWARM));
	}

	public MissionAlertState(MissionAlertTuning tuning) {
		configure(tuning);
	}

	public MissionAlertState configure(MissionAlertTuning tuning) {
		this.tuning = Objects.requireNonNull(tuning, "tuning");
		return this;
	}

	public int alertValue() {
		return alertValue;
	}

	public List<Integer> apply(MissionAlertEvent event) {
		Objects.requireNonNull(event, "event");
		int previousAlertValue = alertValue;
		alertValue += alertFor(event);

		ArrayList<Integer> crossings = new ArrayList<>();
		for (int threshold : tuning.thresholds()) {
			if (previousAlertValue < threshold
					&& alertValue >= threshold
					&& crossedThresholds.add(threshold)) {
				crossings.add(threshold);
			}
		}
		lastCrossedThresholds = Collections.unmodifiableList(crossings);
		return lastCrossedThresholds;
	}

	public List<Integer> apply(MissionAlertEvent event, int times) {
		Objects.requireNonNull(event, "event");
		if (times < 0) {
			throw new IllegalArgumentException("times must not be negative");
		}
		ArrayList<Integer> crossings = new ArrayList<>();
		for (int i = 0; i < times; i++) {
			crossings.addAll(apply(event));
		}
		lastCrossedThresholds = Collections.unmodifiableList(crossings);
		return lastCrossedThresholds;
	}

	public List<Integer> apply(MissionAlertEvent... events) {
		Objects.requireNonNull(events, "events");
		ArrayList<Integer> crossings = new ArrayList<>();
		for (MissionAlertEvent event : events) {
			crossings.addAll(apply(event));
		}
		lastCrossedThresholds = Collections.unmodifiableList(crossings);
		return lastCrossedThresholds;
	}

	public List<Integer> crossedThresholds() {
		return lastCrossedThresholds;
	}

	public MissionAlertReport report() {
		return new MissionAlertReport(alertValue, tuning.thresholds(), lastCrossedThresholds);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		bundle.put(ALERT_VALUE, alertValue);
		bundle.put(CROSSED_THRESHOLDS, storedCrossedThresholds());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		alertValue = Math.max(0, bundle.getInt(ALERT_VALUE));
		crossedThresholds.clear();
		int[] restoredThresholds = bundle.getIntArray(CROSSED_THRESHOLDS);
		if (restoredThresholds != null) {
			for (int threshold : restoredThresholds) {
				if (isKnownThreshold(threshold)) {
					crossedThresholds.add(threshold);
				}
			}
		}
		lastCrossedThresholds = Collections.emptyList();
	}

	private int[] storedCrossedThresholds() {
		ArrayList<Integer> thresholds = new ArrayList<>();
		for (int threshold : tuning.thresholds()) {
			if (crossedThresholds.contains(threshold)) {
				thresholds.add(threshold);
			}
		}
		int[] stored = new int[thresholds.size()];
		for (int i = 0; i < thresholds.size(); i++) {
			stored[i] = thresholds.get(i);
		}
		return stored;
	}

	private boolean isKnownThreshold(int threshold) {
		for (int knownThreshold : tuning.thresholds()) {
			if (knownThreshold == threshold) {
				return true;
			}
		}
		return false;
	}

	private int alertFor(MissionAlertEvent event) {
		return tuning.eventPressure(event);
	}
}
