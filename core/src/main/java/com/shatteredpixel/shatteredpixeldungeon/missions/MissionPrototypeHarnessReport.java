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

public final class MissionPrototypeHarnessReport {

	private final String operatorId;
	private final String primaryWeaponGearId;
	private final String supportGearId;
	private final int loadoutItemCount;
	private final int primaryWeaponRange;
	private final int supportGearCooldownTurns;
	private final MissionResourceType targetResource;
	private final String profileId;
	private final int availableMissionCountBeforeRun;
	private final int availableMissionCountAfterRun;
	private final int fixtureCount;
	private final int criticalPathDistance;
	private final int alertValueAfterSearch;
	private final boolean extractionSuccess;
	private final int cargoEntries;
	private final int cargoValue;
	private final MissionResourceLedger stationResources;

	MissionPrototypeHarnessReport(
			String operatorId,
			String primaryWeaponGearId,
			String supportGearId,
			int loadoutItemCount,
			int primaryWeaponRange,
			int supportGearCooldownTurns,
			MissionResourceType targetResource,
			String profileId,
			int availableMissionCountBeforeRun,
			int availableMissionCountAfterRun,
			int fixtureCount,
			int criticalPathDistance,
			int alertValueAfterSearch,
			boolean extractionSuccess,
			int cargoEntries,
			int cargoValue,
			MissionResourceLedger stationResources) {
		if (availableMissionCountBeforeRun < 0) {
			throw new IllegalArgumentException("availableMissionCountBeforeRun must be non-negative");
		}
		if (loadoutItemCount < 0) {
			throw new IllegalArgumentException("loadoutItemCount must be non-negative");
		}
		if (primaryWeaponRange < 0) {
			throw new IllegalArgumentException("primaryWeaponRange must be non-negative");
		}
		if (supportGearCooldownTurns < 0) {
			throw new IllegalArgumentException("supportGearCooldownTurns must be non-negative");
		}
		if (availableMissionCountAfterRun < 0) {
			throw new IllegalArgumentException("availableMissionCountAfterRun must be non-negative");
		}
		if (fixtureCount < 0) {
			throw new IllegalArgumentException("fixtureCount must be non-negative");
		}
		if (criticalPathDistance < 0) {
			throw new IllegalArgumentException("criticalPathDistance must be non-negative");
		}
		if (alertValueAfterSearch < 0) {
			throw new IllegalArgumentException("alertValueAfterSearch must be non-negative");
		}
		if (cargoEntries < 0) {
			throw new IllegalArgumentException("cargoEntries must be non-negative");
		}
		if (cargoValue < 0) {
			throw new IllegalArgumentException("cargoValue must be non-negative");
		}
		this.operatorId = Objects.requireNonNull(operatorId, "operatorId");
		this.primaryWeaponGearId = Objects.requireNonNull(primaryWeaponGearId, "primaryWeaponGearId");
		this.supportGearId = Objects.requireNonNull(supportGearId, "supportGearId");
		this.loadoutItemCount = loadoutItemCount;
		this.primaryWeaponRange = primaryWeaponRange;
		this.supportGearCooldownTurns = supportGearCooldownTurns;
		this.targetResource = Objects.requireNonNull(targetResource, "targetResource");
		this.profileId = Objects.requireNonNull(profileId, "profileId");
		this.availableMissionCountBeforeRun = availableMissionCountBeforeRun;
		this.availableMissionCountAfterRun = availableMissionCountAfterRun;
		this.fixtureCount = fixtureCount;
		this.criticalPathDistance = criticalPathDistance;
		this.alertValueAfterSearch = alertValueAfterSearch;
		this.extractionSuccess = extractionSuccess;
		this.cargoEntries = cargoEntries;
		this.cargoValue = cargoValue;
		this.stationResources = Objects.requireNonNull(stationResources, "stationResources").copy();
	}

	public String operatorId() {
		return operatorId;
	}

	public String primaryWeaponGearId() {
		return primaryWeaponGearId;
	}

	public String supportGearId() {
		return supportGearId;
	}

	public int loadoutItemCount() {
		return loadoutItemCount;
	}

	public int primaryWeaponRange() {
		return primaryWeaponRange;
	}

	public int supportGearCooldownTurns() {
		return supportGearCooldownTurns;
	}

	public MissionResourceType targetResource() {
		return targetResource;
	}

	public String profileId() {
		return profileId;
	}

	public int availableMissionCountBeforeRun() {
		return availableMissionCountBeforeRun;
	}

	public int availableMissionCountAfterRun() {
		return availableMissionCountAfterRun;
	}

	public int fixtureCount() {
		return fixtureCount;
	}

	public int criticalPathDistance() {
		return criticalPathDistance;
	}

	public int alertValueAfterSearch() {
		return alertValueAfterSearch;
	}

	public boolean extractionSuccess() {
		return extractionSuccess;
	}

	public int cargoEntries() {
		return cargoEntries;
	}

	public int cargoValue() {
		return cargoValue;
	}

	public int stationResourceAmount(MissionResourceType type) {
		return stationResources.amount(type);
	}

	public int totalStationResources() {
		int total = 0;
		for (MissionResourceType type : MissionResourceType.values()) {
			total += stationResources.amount(type);
		}
		return total;
	}
}
