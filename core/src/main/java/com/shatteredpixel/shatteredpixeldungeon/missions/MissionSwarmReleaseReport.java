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

public final class MissionSwarmReleaseReport {

	private final int pendingBefore;
	private final int releasedReinforcements;
	private final int pendingAfter;
	private final int maxReinforcements;
	private final int distanceLimit;
	private final MissionEncounterRole spawnRole;

	public MissionSwarmReleaseReport(
			int pendingBefore,
			int releasedReinforcements,
			int pendingAfter,
			int maxReinforcements,
			int distanceLimit) {
		this(
				pendingBefore,
				releasedReinforcements,
				pendingAfter,
				maxReinforcements,
				distanceLimit,
				MissionEncounterRole.ALERT_RELEASE);
	}

	public MissionSwarmReleaseReport(
			int pendingBefore,
			int releasedReinforcements,
			int pendingAfter,
			int maxReinforcements,
			int distanceLimit,
			MissionEncounterRole spawnRole) {
		if (pendingBefore < 0) {
			throw new IllegalArgumentException("pendingBefore must not be negative");
		}
		if (releasedReinforcements < 0) {
			throw new IllegalArgumentException("releasedReinforcements must not be negative");
		}
		if (pendingAfter < 0) {
			throw new IllegalArgumentException("pendingAfter must not be negative");
		}
		if (maxReinforcements < 0) {
			throw new IllegalArgumentException("maxReinforcements must not be negative");
		}
		if (distanceLimit < 0) {
			throw new IllegalArgumentException("distanceLimit must not be negative");
		}
		this.pendingBefore = pendingBefore;
		this.releasedReinforcements = releasedReinforcements;
		this.pendingAfter = pendingAfter;
		this.maxReinforcements = maxReinforcements;
		this.distanceLimit = distanceLimit;
		this.spawnRole = Objects.requireNonNull(spawnRole, "spawnRole");
	}

	public int pendingBefore() {
		return pendingBefore;
	}

	public int releasedReinforcements() {
		return releasedReinforcements;
	}

	public int pendingAfter() {
		return pendingAfter;
	}

	public int maxReinforcements() {
		return maxReinforcements;
	}

	public int distanceLimit() {
		return distanceLimit;
	}

	public MissionEncounterRole spawnRole() {
		return spawnRole;
	}

	public boolean releasedAny() {
		return releasedReinforcements > 0;
	}

	public boolean blocked() {
		return pendingBefore > 0
				&& releasedReinforcements == 0
				&& pendingAfter == pendingBefore
				&& maxReinforcements > 0;
	}
}
