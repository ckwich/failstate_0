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

package com.shatteredpixel.shatteredpixeldungeon.station;

import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceLedger;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class StationProject {

	private static final StationProject LIFE_SUPPORT = new StationProject(
			StationProjectId.LIFE_SUPPORT,
			cost(4, 2, 1),
			"life_support",
			0);
	private static final StationProject ARMORY = new StationProject(
			StationProjectId.ARMORY,
			cost(3, 3, 0),
			"armory",
			1,
			StationProjectId.LIFE_SUPPORT);
	private static final StationProject HANGAR = new StationProject(
			StationProjectId.HANGAR,
			cost(6, 4, 0),
			"hangar",
			2,
			StationProjectId.ARMORY);

	private final StationProjectId id;
	private final MissionResourceLedger cost;
	private final String unlockKey;
	private final int buildRuns;
	private final List<StationProjectId> prerequisites;

	private StationProject(
			StationProjectId id,
			MissionResourceLedger cost,
			String unlockKey,
			int buildRuns,
			StationProjectId... prerequisites) {
		if (buildRuns < 0) {
			throw new IllegalArgumentException("buildRuns must be non-negative");
		}
		this.id = Objects.requireNonNull(id, "id");
		this.cost = Objects.requireNonNull(cost, "cost").copy();
		this.unlockKey = Objects.requireNonNull(unlockKey, "unlockKey");
		this.buildRuns = buildRuns;
		this.prerequisites = copyPrerequisites(prerequisites);
	}

	public static StationProject definition(StationProjectId id) {
		switch (Objects.requireNonNull(id, "id")) {
			case LIFE_SUPPORT:
				return LIFE_SUPPORT;
			case ARMORY:
				return ARMORY;
			case HANGAR:
				return HANGAR;
			default:
				throw new IllegalArgumentException("unknown station project: " + id);
		}
	}

	public StationProjectId id() {
		return id;
	}

	public MissionResourceLedger cost() {
		return cost.copy();
	}

	public String unlockKey() {
		return unlockKey;
	}

	public int buildRuns() {
		return buildRuns;
	}

	public List<StationProjectId> prerequisites() {
		return prerequisites;
	}

	private static MissionResourceLedger cost(int scrapAlloy, int circuitry, int biomass) {
		MissionResourceLedger cost = new MissionResourceLedger();
		cost.add(MissionResourceType.SCRAP_ALLOY, scrapAlloy);
		cost.add(MissionResourceType.CIRCUITRY, circuitry);
		cost.add(MissionResourceType.BIOMASS, biomass);
		return cost;
	}

	private static List<StationProjectId> copyPrerequisites(StationProjectId[] prerequisites) {
		ArrayList<StationProjectId> copy = new ArrayList<>();
		if (prerequisites != null) {
			for (StationProjectId prerequisite : prerequisites) {
				copy.add(Objects.requireNonNull(prerequisite, "prerequisites must not contain null"));
			}
		}
		return Collections.unmodifiableList(copy);
	}
}
