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

import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionExtractionResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceLedger;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceType;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

public final class StationState implements Bundlable {

	private static final String RESOURCES = "resources";
	private static final String COMPLETED_PROJECTS = "completed_projects";
	private static final String ACTIVE_PROJECTS = "active_projects";
	private static final String ACTIVE_PROJECT_RUNS = "active_project_runs";
	private static final String UNLOCKED_GEAR = "unlocked_gear";

	private MissionResourceLedger resources = new MissionResourceLedger();
	private final EnumSet<StationProjectId> completedProjects = EnumSet.noneOf(StationProjectId.class);
	private final EnumMap<StationProjectId, Integer> activeProjectRuns = new EnumMap<>(StationProjectId.class);
	private final LinkedHashSet<String> unlockedGearIds = new LinkedHashSet<>();

	public StationState() {
		unlockStarterGear();
	}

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

	public boolean isProjectInProgress(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		return activeProjectRuns.containsKey(id);
	}

	public int projectRunsRemaining(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		Integer runsRemaining = activeProjectRuns.get(id);
		return runsRemaining == null ? 0 : runsRemaining;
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

	public List<String> unlockedGearIds() {
		return Collections.unmodifiableList(new ArrayList<>(unlockedGearIds));
	}

	public boolean isGearUnlocked(String gearId) {
		return unlockedGearIds.contains(GearCatalog.byId(gearId).id());
	}

	public boolean unlockGear(String gearId) {
		return unlockedGearIds.add(GearCatalog.byId(gearId).id());
	}

	public boolean canStartProject(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		return !isProjectComplete(id)
				&& !isProjectInProgress(id)
				&& prerequisitesMet(id)
				&& hasResourcesFor(StationProject.definition(id).cost());
	}

	public boolean prerequisitesMet(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		for (StationProjectId prerequisite : StationProject.definition(id).prerequisites()) {
			if (!isProjectComplete(prerequisite)) {
				return false;
			}
		}
		return true;
	}

	public boolean startProject(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		if (!canStartProject(id)) {
			return false;
		}
		StationProject project = StationProject.definition(id);
		spend(project.cost());
		if (project.buildRuns() == 0) {
			completedProjects.add(id);
		} else {
			activeProjectRuns.put(id, project.buildRuns());
		}
		return true;
	}

	public boolean canCompleteProject(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		return StationProject.definition(id).buildRuns() == 0 && canStartProject(id);
	}

	public boolean completeProject(StationProjectId id) {
		Objects.requireNonNull(id, "id");
		if (!canCompleteProject(id)) {
			return false;
		}
		return startProject(id);
	}

	public void advanceProjectsAfterRun() {
		ArrayList<StationProjectId> activeIds = new ArrayList<>(activeProjectRuns.keySet());
		for (StationProjectId id : activeIds) {
			int runsRemaining = activeProjectRuns.get(id) - 1;
			if (runsRemaining <= 0) {
				activeProjectRuns.remove(id);
				completedProjects.add(id);
			} else {
				activeProjectRuns.put(id, runsRemaining);
			}
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		Objects.requireNonNull(bundle, "bundle");
		Bundle resourcesBundle = new Bundle();
		resources.storeInBundle(resourcesBundle);
		bundle.put(RESOURCES, resourcesBundle);
		bundle.put(COMPLETED_PROJECTS, completedProjectNames());
		storeActiveProjects(bundle);
		bundle.put(UNLOCKED_GEAR, unlockedGearNames());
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
		restoreActiveProjects(bundle);
		restoreGearUnlocks(bundle);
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

	private void storeActiveProjects(Bundle bundle) {
		String[] projectNames = new String[activeProjectRuns.size()];
		int[] runsRemaining = new int[activeProjectRuns.size()];
		int index = 0;
		for (StationProjectId id : activeProjectRuns.keySet()) {
			projectNames[index] = id.name();
			runsRemaining[index] = activeProjectRuns.get(id);
			index++;
		}
		bundle.put(ACTIVE_PROJECTS, projectNames);
		bundle.put(ACTIVE_PROJECT_RUNS, runsRemaining);
	}

	private void restoreActiveProjects(Bundle bundle) {
		activeProjectRuns.clear();
		String[] projectNames = bundle.getStringArray(ACTIVE_PROJECTS);
		int[] runsRemaining = bundle.getIntArray(ACTIVE_PROJECT_RUNS);
		if (projectNames == null || runsRemaining == null) {
			return;
		}
		int length = Math.min(projectNames.length, runsRemaining.length);
		for (int i = 0; i < length; i++) {
			StationProjectId id = StationProjectId.valueOf(projectNames[i]);
			if (!completedProjects.contains(id) && runsRemaining[i] > 0) {
				activeProjectRuns.put(id, runsRemaining[i]);
			}
		}
	}

	private String[] unlockedGearNames() {
		String[] gearNames = new String[unlockedGearIds.size()];
		int index = 0;
		for (String gearId : unlockedGearIds) {
			gearNames[index] = gearId;
			index++;
		}
		return gearNames;
	}

	private void restoreGearUnlocks(Bundle bundle) {
		unlockedGearIds.clear();
		if (!bundle.contains(UNLOCKED_GEAR)) {
			unlockStarterGear();
			return;
		}
		String[] gearIds = bundle.getStringArray(UNLOCKED_GEAR);
		if (gearIds != null) {
			for (String gearId : gearIds) {
				unlockGear(gearId);
			}
		}
	}

	private void unlockStarterGear() {
		unlockGear(GearCatalog.MANUAL_PULSE_RIFLE);
		unlockGear(GearCatalog.SHOULDER_TURRET);
	}
}
