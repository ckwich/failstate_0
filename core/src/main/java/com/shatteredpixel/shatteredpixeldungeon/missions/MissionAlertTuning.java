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

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class MissionAlertTuning {

	private final MissionPressureModel pressureModel;
	private final MissionSize missionSize;
	private final int[] thresholds;
	private final EnumMap<MissionAlertEvent, Integer> eventPressures;

	private MissionAlertTuning(
			MissionPressureModel pressureModel,
			MissionSize missionSize,
			int[] thresholds,
			EnumMap<MissionAlertEvent, Integer> eventPressures) {
		this.pressureModel = Objects.requireNonNull(pressureModel, "pressureModel");
		this.missionSize = Objects.requireNonNull(missionSize, "missionSize");
		this.thresholds = copyThresholds(thresholds);
		this.eventPressures = copyEventPressures(eventPressures);
	}

	public static MissionAlertTuning forProfile(MissionProfile profile) {
		Objects.requireNonNull(profile, "profile");
		return forPressureModel(profile.pressureModel(), profile.missionSize());
	}

	public static MissionAlertTuning forPressureModel(MissionPressureModel pressureModel) {
		return forPressureModel(pressureModel, MissionSize.POC);
	}

	public static MissionAlertTuning forPressureModel(
			MissionPressureModel pressureModel,
			MissionSize missionSize) {
		Objects.requireNonNull(pressureModel, "pressureModel");
		Objects.requireNonNull(missionSize, "missionSize");
		return new MissionAlertTuning(
				pressureModel,
				missionSize,
				scaledThresholds(missionSize),
				alertSwarmPressures());
	}

	public MissionPressureModel pressureModel() {
		return pressureModel;
	}

	public MissionSize missionSize() {
		return missionSize;
	}

	public int[] thresholds() {
		return Arrays.copyOf(thresholds, thresholds.length);
	}

	public int eventPressure(MissionAlertEvent event) {
		Objects.requireNonNull(event, "event");
		Integer pressure = eventPressures.get(event);
		if (pressure == null) {
			throw new IllegalArgumentException("No alert pressure configured for " + event);
		}
		return pressure;
	}

	private static int[] scaledThresholds(MissionSize missionSize) {
		switch (missionSize) {
			case POC:
				return new int[] {120, 240, 360, 480};
			case STANDARD:
				return new int[] {800, 1600, 2400, 3000};
			case LARGE:
				return new int[] {1200, 2600, 3800, 5000};
			case EXPEDITION:
				return new int[] {480, 960, 1440, 1920};
			default:
				throw new IllegalArgumentException("Unhandled mission size: " + missionSize);
		}
	}

	private static EnumMap<MissionAlertEvent, Integer> alertSwarmPressures() {
		EnumMap<MissionAlertEvent, Integer> pressures = new EnumMap<>(MissionAlertEvent.class);
		pressures.put(MissionAlertEvent.TURN_SPENT, 1);
		pressures.put(MissionAlertEvent.SEARCH_TICK, 10);
		pressures.put(MissionAlertEvent.MANUAL_WEAPON_FIRE, 20);
		pressures.put(MissionAlertEvent.HIGH_VALUE_PICKUP, 30);
		pressures.put(MissionAlertEvent.OBJECTIVE_PICKUP, 50);
		return pressures;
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

	private static EnumMap<MissionAlertEvent, Integer> copyEventPressures(
			EnumMap<MissionAlertEvent, Integer> eventPressures) {
		Objects.requireNonNull(eventPressures, "eventPressures");
		EnumMap<MissionAlertEvent, Integer> copy = new EnumMap<>(MissionAlertEvent.class);
		for (Map.Entry<MissionAlertEvent, Integer> entry : eventPressures.entrySet()) {
			MissionAlertEvent event = Objects.requireNonNull(entry.getKey(), "eventPressures key");
			Integer pressure = Objects.requireNonNull(entry.getValue(), "eventPressures value");
			if (pressure < 0) {
				throw new IllegalArgumentException("event pressure must be non-negative");
			}
			copy.put(event, pressure);
		}
		for (MissionAlertEvent event : MissionAlertEvent.values()) {
			if (!copy.containsKey(event)) {
				throw new IllegalArgumentException("event pressure missing for " + event);
			}
		}
		return copy;
	}
}
