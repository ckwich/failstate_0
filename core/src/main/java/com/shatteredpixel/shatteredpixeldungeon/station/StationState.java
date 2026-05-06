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

import com.shatteredpixel.shatteredpixeldungeon.missions.MissionExtractionResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceLedger;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceType;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.EnumSet;
import java.util.Objects;

public final class StationState implements Bundlable {

	private static final String RESOURCES = "resources";
	private static final String COMPLETED_PROJECTS = "completed_projects";

	private MissionResourceLedger resources = new MissionResourceLedger();
	private final EnumSet<StationProjectId> completedProjects = EnumSet.noneOf(StationProjectId.class);

	public void applyExtractionResult(MissionExtractionResult result) {
		Objects.requireNonNull(result, "result");
		if (result.success()) {
			resources.add(result.resources());
		}
	}

	public MissionResourceLedger resources() {
		return resources.copy();
	}

	public int resourceAmount(MissionResourceType type) {
		return resources.amount(type);
	}

	public boolean isProjectComplete(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		return completedProjects.contains(id);
	}

	public boolean isUnlocked(String unlockKey) {
		Objects.requireNonNull(unlockKey, "unlockKey");
		for (StationProjectId id : completedProjects) {
			if (StationProject.definition(id).unlockKey().equals(unlockKey)) {
				return true;
			}
		}
		return false;
	}

	public boolean canCompleteProject(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		return !isProjectComplete(id) && hasResourcesFor(StationProject.definition(id).cost());
	}

	public boolean completeProject(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		if (!canCompleteProject(id)) {
			return false;
		}
		spend(StationProject.definition(id).cost());
		completedProjects.add(id);
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		Bundle resourcesBundle = new Bundle();
		resources.storeInBundle(resourcesBundle);
		bundle.put(RESOURCES, resourcesBundle);
		bundle.put(COMPLETED_PROJECTS, completedProjectNames());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		resources = new MissionResourceLedger();
		if (bundle.contains(RESOURCES)) {
			resources.restoreFromBundle(bundle.getBundle(RESOURCES));
		}
		completedProjects.clear();
		String[] projectNames = bundle.getStringArray(COMPLETED_PROJECTS);
		if (projectNames != null) {
			for (String projectName : projectNames) {
				completedProjects.add(StationProjectId.valueOf(projectName));
			}
		}
	}

	private boolean hasResourcesFor(MissionResourceLedger cost) {
		for (MissionResourceType type : MissionResourceType.values()) {
			if (resources.amount(type) < cost.amount(type)) {
				return false;
			}
		}
		return true;
	}

	private void spend(MissionResourceLedger cost) {
		MissionResourceLedger remaining = new MissionResourceLedger();
		for (MissionResourceType type : MissionResourceType.values()) {
			int amount = resources.amount(type) - cost.amount(type);
			if (amount > 0) {
				remaining.add(type, amount);
			}
		}
		resources = remaining;
	}

	private String[] completedProjectNames() {
		String[] projectNames = new String[completedProjects.size()];
		int index = 0;
		for (StationProjectId id : completedProjects) {
			projectNames[index] = id.name();
			index++;
		}
		return projectNames;
	}
}
