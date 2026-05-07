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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.GridBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.PrisonPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.AlarmTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.ShockingTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionBuilderFactory;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertEvent;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertReport;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertState;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionAlertTuning;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargo;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargoProcessor;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionCargoResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionConnectivity;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionExtractionResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionEncounterPlacement;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionEncounterRole;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureContentResolver;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureContents;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractionState;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractions;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlan;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlacement;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlanner;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePreview;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureSearchOutcome;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureSearchResult;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureTag;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionEnemyPools;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionLayoutReport;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfile;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfiles;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceLedger;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionRouteShape;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSalvageEntry;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSectorPlan;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSectorRole;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSwarmPressure;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSwarmReleaseReport;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.BArray;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import com.watabou.utils.Rect;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ExternalMissionLevel extends RegularLevel {

	private static final String PROFILE = "profile";
	private static final String FIXTURE_INTERACTION_STATE = "fixture_interaction_state";
	private static final String MISSION_CARGO = "mission_cargo";
	private static final String MISSION_ALERT_STATE = "mission_alert_state";
	private static final String MISSION_SWARM_REINFORCEMENTS = "mission_swarm_reinforcements";
	private static final int MAX_GENERATION_ATTEMPTS = 100;
	private static final int MAX_GRID_COMPATIBLE_ROOM_SIZE = 2 * GridBuilder.ROOM_SIZE - 1;

	private MissionProfile profile;
	private int generationAttempts;
	private MissionSectorPlan sectorPlan;
	private MissionFixturePlan fixturePlan;
	private MissionFixtureInteractionState fixtureInteractionState = new MissionFixtureInteractionState();
	private MissionCargo missionCargo = new MissionCargo();
	private MissionAlertState missionAlertState;
	private int pendingMissionSwarmReinforcements;
	private final ArrayList<MissionEncounterPlacement> missionEncounterPlacements = new ArrayList<>();
	private int nextMissionEncounterId = 1;
	private MissionLayoutReport layoutReport;
	private int objectiveCell = -1;
	private int successfulGenerationAttempts;
	private MissionConnectivity.Result connectivityResult;

	public ExternalMissionLevel() {
		this(MissionProfiles.industrialWreckageFreighterSpine());
	}

	public ExternalMissionLevel(MissionProfile profile) {
		this.profile = Objects.requireNonNull(profile, "profile");
		missionAlertState = new MissionAlertState(missionAlertTuning());
	}

	@Override
	public void create() {
		try {
			super.create();
		} catch (MissionGenerationException e) {
			Random.popGenerator();
			generationAttempts = 0;
			throw new IllegalStateException("external mission generation failed after "
					+ e.failedAttempts + " attempts for profile " + profile.id(), e);
		}
	}

	@Override
	protected ArrayList<Room> initRooms() {
		ArrayList<Room> initRooms = new ArrayList<>();
		boolean gridCompatible = profile.routeShape() == MissionRouteShape.GRID;
		initRooms.add(roomEntrance = new MissionEntranceRoom(gridCompatible));
		initRooms.add(roomExit = new MissionExitRoom(gridCompatible));

		for (int i = 0; i < standardRooms(false); i++) {
			initRooms.add(new MissionStandardRoom(gridCompatible));
		}

		return initRooms;
	}

	@Override
	protected Builder builder() {
		return MissionBuilderFactory.create(profile);
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		return profile.standardRooms();
	}

	@Override
	protected int specialRooms(boolean forceMax) {
		return profile.specialRooms();
	}

	@Override
	protected Painter painter() {
		return new MissionPainter()
				.setWater(0f, 0)
				.setGrass(0f, 0)
				.setTraps(nTraps(), trapClasses(), trapChances());
	}

	@Override
	protected Class<?>[] trapClasses() {
		return new Class<?>[]{
				AlarmTrap.class, ShockingTrap.class, SummoningTrap.class };
	}

	@Override
	protected float[] trapChances() {
		return new float[]{1, 1, 1};
	}

	@Override
	protected void createMobs() {
		for (int i = 0; i < MissionEnemyPools.initialSpawnCount(profile); i++) {
			if (!addInitialMissionMob(initialEncounterRole(i))) {
				return;
			}
		}
	}

	@Override
	public Mob createMob() {
		Mob mob = Reflection.newInstance(MissionEnemyPools.randomMobClass(profile));
		ChampionEnemy.rollForChampion(mob);
		return mob;
	}

	private boolean addInitialMissionMob(MissionEncounterRole role) {
		Mob mob = createMob();
		for (int tries = 0; tries < 60; tries++) {
			int cell = randomMissionEncounterCell(mob, role);
			if (isValidInitialMissionMobCell(cell)) {
				mob.pos = cell;
				mobs.add(mob);
				recordMissionEncounter(role, mob);
				return true;
			}
		}
		return false;
	}

	private MissionEncounterRole initialEncounterRole(int spawnIndex) {
		if (spawnIndex == 0) {
			return MissionEncounterRole.OBJECTIVE_GUARD;
		}
		if (spawnIndex == 1) {
			return MissionEncounterRole.CRITICAL_PATH;
		}
		if (spawnIndex == 2) {
			return sectorPlan != null && sectorPlan.hasSector(MissionSectorRole.LOOT_BRANCH)
					? MissionEncounterRole.BRANCH_GUARD
					: MissionEncounterRole.EXFIL_PRESSURE;
		}

		MissionEncounterRole[] rotation = new MissionEncounterRole[]{
				MissionEncounterRole.FIXTURE_GUARD,
				MissionEncounterRole.EXFIL_PRESSURE,
				MissionEncounterRole.CRITICAL_PATH,
				MissionEncounterRole.BRANCH_GUARD
		};
		return rotation[(spawnIndex - 3) % rotation.length];
	}

	private int randomMissionEncounterCell(Mob mob, MissionEncounterRole role) {
		ArrayList<Integer> candidates = encounterCandidateCells(role);
		for (int tries = 0; tries < 60 && !candidates.isEmpty(); tries++) {
			int cell = candidates.get(Random.Int(candidates.size()));
			if (isValidInitialMissionMobCell(cell)) {
				return cell;
			}
		}
		return randomRespawnCell(mob);
	}

	private ArrayList<Integer> encounterCandidateCells(MissionEncounterRole role) {
		ArrayList<Integer> candidates = new ArrayList<>();
		if (sectorPlan == null) {
			return candidates;
		}
		switch (role) {
			case OBJECTIVE_GUARD:
				addRoomCells(candidates, sectorPlan.objectiveRoom());
				break;
			case EXFIL_PRESSURE:
				addRoomCells(candidates, sectorPlan.exfilRoom());
				break;
			case BRANCH_GUARD:
				addSectorCells(candidates, MissionSectorRole.LOOT_BRANCH);
				if (candidates.isEmpty()) {
					addCriticalPathCells(candidates);
				}
				break;
			case FIXTURE_GUARD:
				addFixtureGuardCells(candidates);
				if (candidates.isEmpty()) {
					addCriticalPathCells(candidates);
				}
				break;
			case CRITICAL_PATH:
				addCriticalPathCells(candidates);
				break;
			case ALERT_RELEASE:
				break;
			default:
				throw new IllegalArgumentException("Unhandled encounter role: " + role);
		}
		return candidates;
	}

	private void addCriticalPathCells(ArrayList<Integer> candidates) {
		for (Room room : sectorPlan.criticalPathRooms()) {
			addRoomCells(candidates, room);
		}
	}

	private void addSectorCells(ArrayList<Integer> candidates, MissionSectorRole role) {
		if (!sectorPlan.hasSector(role)) {
			return;
		}
		for (Room room : sectorPlan.requiredSector(role).rooms()) {
			addRoomCells(candidates, room);
		}
	}

	private void addFixtureGuardCells(ArrayList<Integer> candidates) {
		if (fixturePlan == null) {
			return;
		}
		int[] offsets = new int[]{-1, 1, -width(), width()};
		for (MissionFixturePlacement placement : fixturePlan.placements()) {
			candidates.add(placement.anchorCell());
			for (int footprintCell : placement.footprintCells()) {
				candidates.add(footprintCell);
				for (int offset : offsets) {
					candidates.add(footprintCell + offset);
				}
			}
		}
	}

	private void addRoomCells(ArrayList<Integer> candidates, Room room) {
		for (Point point : room.getPoints()) {
			candidates.add(point.x + point.y * width());
		}
	}

	private boolean isValidInitialMissionMobCell(int cell) {
		return cell >= 0
				&& cell < length()
				&& cell != entrance()
				&& cell != objectiveCell
				&& cell != exit()
				&& passable[cell]
				&& !solid[cell]
				&& findMob(cell) == null;
	}

	private boolean spawnMissionEncounter(MissionEncounterRole role, int distanceLimit) {
		PathFinder.buildDistanceMap(Dungeon.hero.pos, BArray.or(passable, avoid, null));

		Mob mob = createMob();
		if (mob.state != mob.PASSIVE) {
			mob.state = mob.WANDERING;
		}
		int tries = 30;
		do {
			mob.pos = randomRespawnCell(mob);
			tries--;
		} while ((mob.pos == -1 || PathFinder.distance[mob.pos] < distanceLimit) && tries > 0);

		if (Dungeon.hero.isAlive() && mob.pos != -1 && PathFinder.distance[mob.pos] >= distanceLimit) {
			GameScene.add(mob);
			recordMissionEncounter(role, mob);
			if (!mob.buffs(ChampionEnemy.class).isEmpty()) {
				GLog.w(Messages.get(ChampionEnemy.class, "warn"));
			}
			return true;
		}
		return false;
	}

	private void recordMissionEncounter(MissionEncounterRole role, Mob mob) {
		missionEncounterPlacements.add(new MissionEncounterPlacement(
				nextMissionEncounterId++,
				role,
				mob.pos,
				mob.getClass()));
	}

	@Override
	protected void createItems() {
	}

	@Override
	protected boolean build() {
		boolean built = buildMissionLayout();
		if (!built) {
			return retryOrFailGeneration();
		}
		buildFlagMaps();
		sectorPlan = MissionSectorPlan.fromRooms(rooms);
		objectiveCell = roomCenterCell(sectorPlan.objectiveRoom());
		if (!hasValidMissionRoute()) {
			return retryOrFailGeneration();
		}
		fixturePlan = MissionFixturePlanner.plan(
				profile,
				this,
				sectorPlan,
				entrance(),
				objectiveCell,
				exit());
		successfulGenerationAttempts = generationAttempts;
		layoutReport = MissionLayoutReport.from(
				profile,
				this,
				rooms,
				sectorPlan,
				connectivityResult,
				successfulGenerationAttempts,
				fixturePlan);
		generationAttempts = 0;
		return true;
	}

	private boolean buildMissionLayout() {
		ArrayList<Room> initRooms = initRooms();
		Random.shuffle(initRooms);

		while (generationAttempts < MAX_GENERATION_ATTEMPTS) {
			generationAttempts++;
			clearMissionPlanningState();
			builder = builder();
			rooms = null;

			for (Room r : initRooms) {
				r.neigbours.clear();
				r.connected.clear();
			}

			rooms = builder.build(new ArrayList<>(initRooms));
			if (rooms != null) {
				return painter().paint(this, rooms);
			}
		}

		throw new MissionGenerationException(generationAttempts);
	}

	protected boolean hasValidMissionRoute() {
		connectivityResult = inspectMissionConnectivity();
		return connectivityResult.valid;
	}

	private void clearMissionPlanningState() {
		sectorPlan = null;
		fixturePlan = null;
		fixtureInteractionState = new MissionFixtureInteractionState();
		missionCargo = new MissionCargo();
		missionAlertState = new MissionAlertState(missionAlertTuning());
		pendingMissionSwarmReinforcements = 0;
		missionEncounterPlacements.clear();
		nextMissionEncounterId = 1;
		layoutReport = null;
		objectiveCell = -1;
		successfulGenerationAttempts = 0;
		connectivityResult = null;
	}

	private int roomCenterCell(Room room) {
		int x = (room.left + room.right) / 2;
		int y = (room.top + room.bottom) / 2;
		return x + y * width();
	}

	private MissionConnectivity.Result inspectMissionConnectivity() {
		return MissionConnectivity.inspect(
				BArray.or(passable, avoid, null),
				width(),
				entrance(),
				objectiveCell,
				exit());
	}

	private void reconstructMissionPlanningStateIfPossible() {
		if (!canReconstructMissionPlanningState()) {
			return;
		}
		if (sectorPlan == null) {
			prepareRestoredMissionRoomsForPlanning();
			sectorPlan = MissionSectorPlan.fromRooms(rooms);
		}
		if (objectiveCell < 0) {
			objectiveCell = roomCenterCell(sectorPlan.objectiveRoom());
		}
		if (connectivityResult == null) {
			connectivityResult = inspectMissionConnectivity();
		}
		if (fixturePlan == null) {
			fixturePlan = MissionFixturePlanner.plan(
					profile,
					this,
					sectorPlan,
					entrance(),
					objectiveCell,
					exit());
		}
		if (layoutReport == null) {
			layoutReport = MissionLayoutReport.from(
					profile,
					this,
					rooms,
					sectorPlan,
					connectivityResult,
					reportGenerationAttempts(),
					fixturePlan);
		}
	}

	private boolean canReconstructMissionPlanningState() {
		return profile != null
				&& rooms != null
				&& !rooms.isEmpty()
				&& width() > 0
				&& length() > 0
				&& passable != null
				&& avoid != null
				&& transitions != null
				&& !transitions.isEmpty();
	}

	private int reportGenerationAttempts() {
		return successfulGenerationAttempts > 0 ? successfulGenerationAttempts : 1;
	}

	private void prepareRestoredMissionRoomsForPlanning() {
		restoreMissionRoomAnchorsFromTransitions();
		reconnectRestoredMissionRoomGraph();
	}

	private void restoreMissionRoomAnchorsFromTransitions() {
		roomEntrance = missionAnchorRoom(roomEntrance, true);
		roomExit = missionAnchorRoom(roomExit, false);
	}

	private Room missionAnchorRoom(Room current, boolean entranceAnchor) {
		if (current != null && (entranceAnchor ? current.isEntrance() : current.isExit())) {
			return current;
		}

		int anchorCell = entranceAnchor ? entrance() : exit();
		Room restoredRoom = roomContaining(anchorCell);
		if (restoredRoom == null) {
			return current;
		}
		if (entranceAnchor && restoredRoom.isEntrance() || !entranceAnchor && restoredRoom.isExit()) {
			return restoredRoom;
		}

		Room anchorRoom = entranceAnchor ? new MissionEntranceRoom(false) : new MissionExitRoom(false);
		anchorRoom.set(restoredRoom);
		int index = rooms.indexOf(restoredRoom);
		if (index >= 0) {
			rooms.set(index, anchorRoom);
		}
		return anchorRoom;
	}

	private Room roomContaining(int cell) {
		Point point = new Point(cell % width(), cell / width());
		for (Room room : rooms) {
			if (room.inside(point)) {
				return room;
			}
		}
		return null;
	}

	private void reconnectRestoredMissionRoomGraph() {
		for (Room room : rooms) {
			room.clearConnections();
		}
		for (int i = 0; i < rooms.size(); i++) {
			Room room = rooms.get(i);
			for (int j = i + 1; j < rooms.size(); j++) {
				Room other = rooms.get(j);
				if (roomsShareTraversableBoundary(room, other)) {
					room.connect(other);
				}
			}
		}
	}

	private boolean roomsShareTraversableBoundary(Room room, Room other) {
		Rect intersection = room.intersect(other);
		if (!roomsShareBoundary(intersection)) {
			return false;
		}
		for (Point point : intersection.getPoints()) {
			if (room.canConnect(point) && other.canConnect(point) && traversableBoundaryCell(point)) {
				return true;
			}
		}
		return false;
	}

	private boolean roomsShareBoundary(Rect intersection) {
		return intersection.width() == 0 && intersection.height() >= 2
				|| intersection.height() == 0 && intersection.width() >= 2;
	}

	private boolean traversableBoundaryCell(Point point) {
		if (point.x <= 0 || point.y <= 0 || point.x >= width() - 1 || point.y >= height() - 1) {
			return false;
		}
		int cell = point.x + point.y * width();
		return passable[cell] || avoid[cell];
	}

	private boolean retryOrFailGeneration() {
		if (generationAttempts >= MAX_GENERATION_ATTEMPTS) {
			int failedAttempts = generationAttempts;
			throw new MissionGenerationException(failedAttempts);
		}
		return false;
	}

	private static class MissionGenerationException extends RuntimeException {

		private final int failedAttempts;

		private MissionGenerationException(int failedAttempts) {
			this.failedAttempts = failedAttempts;
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_PRISON;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_PRISON;
	}

	public MissionSectorPlan missionSectorPlan() {
		reconstructMissionPlanningStateIfPossible();
		return sectorPlan;
	}

	public MissionLayoutReport missionLayoutReport() {
		reconstructMissionPlanningStateIfPossible();
		return layoutReport;
	}

	public MissionFixturePlan missionFixturePlan() {
		reconstructMissionPlanningStateIfPossible();
		return fixturePlan;
	}

	public MissionFixtureInteractionState missionFixtureInteractionState() {
		if (fixtureInteractionState == null) {
			fixtureInteractionState = new MissionFixtureInteractionState();
		}
		return fixtureInteractionState;
	}

	public MissionCargo missionCargo() {
		if (missionCargo == null) {
			missionCargo = new MissionCargo();
		}
		return missionCargo;
	}

	public MissionAlertTuning missionAlertTuning() {
		return MissionAlertTuning.forProfile(profile);
	}

	public MissionAlertState missionAlertState() {
		if (missionAlertState == null) {
			missionAlertState = new MissionAlertState(missionAlertTuning());
		} else {
			missionAlertState.configure(missionAlertTuning());
		}
		return missionAlertState;
	}

	public List<Integer> recordMissionTurnSpent() {
		return applyMissionAlert(MissionAlertEvent.TURN_SPENT);
	}

	public List<Integer> applyMissionAlert(MissionAlertEvent event) {
		List<Integer> crossings = missionAlertState().apply(event);
		queueMissionSwarmPressure();
		return crossings;
	}

	public MissionAlertReport missionAlertReport() {
		return missionAlertState().report();
	}

	public int pendingMissionSwarmReinforcements() {
		return pendingMissionSwarmReinforcements;
	}

	public List<MissionEncounterPlacement> missionEncounterPlacements() {
		return Collections.unmodifiableList(missionEncounterPlacements);
	}

	public int releaseMissionSwarmPressure() {
		return releaseMissionSwarmPressureReport().releasedReinforcements();
	}

	public MissionSwarmReleaseReport releaseMissionSwarmPressureReport() {
		return releaseMissionSwarmPressureReport(
				MissionSwarmPressure.DEFAULT_RELEASE_LIMIT,
				MissionSwarmPressure.DEFAULT_RELEASE_DISTANCE);
	}

	public int releaseMissionSwarmPressure(int maxReinforcements, int distanceLimit) {
		return releaseMissionSwarmPressureReport(maxReinforcements, distanceLimit).releasedReinforcements();
	}

	public MissionSwarmReleaseReport releaseMissionSwarmPressureReport(int maxReinforcements, int distanceLimit) {
		if (maxReinforcements < 0) {
			throw new IllegalArgumentException("maxReinforcements must not be negative");
		}
		if (distanceLimit < 0) {
			throw new IllegalArgumentException("distanceLimit must not be negative");
		}
		int pendingBefore = pendingMissionSwarmReinforcements;
		if (pendingMissionSwarmReinforcements == 0 || maxReinforcements == 0 || Dungeon.hero == null) {
			return new MissionSwarmReleaseReport(
					pendingBefore,
					0,
					pendingMissionSwarmReinforcements,
					maxReinforcements,
					distanceLimit);
		}

		int released = 0;
		while (released < maxReinforcements && pendingMissionSwarmReinforcements > 0) {
			if (!spawnMissionEncounter(MissionEncounterRole.ALERT_RELEASE, distanceLimit)) {
				break;
			}
			pendingMissionSwarmReinforcements--;
			released++;
		}
		return new MissionSwarmReleaseReport(
				pendingBefore,
				released,
				pendingMissionSwarmReinforcements,
				maxReinforcements,
				distanceLimit,
				MissionEncounterRole.ALERT_RELEASE);
	}

	public MissionExtractionResult extractMissionCargo() {
		MissionCargo cargo = missionCargo();
		MissionResourceLedger resources = MissionCargoProcessor.process(cargo);
		MissionExtractionResult result = new MissionExtractionResult(
				true,
				resources,
				cargo.totalValue(),
				cargo.entries().size());
		missionCargo = new MissionCargo();
		return result;
	}

	public MissionExtractionResult failMissionCargo() {
		MissionCargo cargo = missionCargo();
		MissionExtractionResult result = new MissionExtractionResult(
				false,
				new MissionResourceLedger(),
				cargo.totalValue(),
				cargo.entries().size());
		missionCargo = new MissionCargo();
		return result;
	}

	public MissionFixturePreview previewMissionFixture(int cell) {
		reconstructMissionPlanningStateIfPossible();
		return MissionFixtureInteractions.preview(
				fixturePlan,
				missionFixtureInteractionState(),
				cell);
	}

	public MissionFixtureSearchResult searchMissionFixture(int cell) {
		reconstructMissionPlanningStateIfPossible();
		MissionFixtureSearchResult result = MissionFixtureInteractions.search(
				fixturePlan,
				missionFixtureInteractionState(),
				cell);
		if (result.outcome() == MissionFixtureSearchOutcome.REVEALED) {
			applyMissionAlert(MissionAlertEvent.SEARCH_TICK, MissionFixtureInteractions.SEARCH_TURNS);
		}
		return result;
	}

	public MissionSalvageEntry firstAvailableMissionFixtureEntry(int cell) {
		MissionFixturePlacement placement = missionFixturePlacementAt(cell);
		if (placement == null) {
			return null;
		}

		MissionFixtureContents contents = MissionFixtureContentResolver.resolve(placement);
		int revealedCount = Math.min(
				missionFixtureInteractionState().revealedEntryCount(placement),
				contents.entryCount());
		for (int i = 0; i < revealedCount; i++) {
			MissionSalvageEntry entry = contents.entries().get(i);
			if (!missionCargo().contains(entry.id())) {
				return entry;
			}
		}
		return null;
	}

	public MissionCargoResult takeMissionFixtureEntry(int cell, String entryId) {
		MissionSalvageEntry entry = revealedMissionFixtureEntry(cell, entryId);
		if (entry == null) {
			return missionCargo().contains(entryId) ? MissionCargoResult.DUPLICATE : null;
		}
		MissionCargoResult result = missionCargo().add(entry);
		if (result == MissionCargoResult.ADDED) {
			applyMissionPickupAlert(missionFixturePlacementAt(cell), entry);
		}
		return result;
	}

	private void applyMissionAlert(MissionAlertEvent event, int times) {
		missionAlertState().apply(event, times);
		queueMissionSwarmPressure();
	}

	private void applyMissionAlert(MissionAlertEvent... events) {
		missionAlertState().apply(events);
		queueMissionSwarmPressure();
	}

	private void queueMissionSwarmPressure() {
		pendingMissionSwarmReinforcements += MissionSwarmPressure.reinforcementBudget(missionAlertReport());
	}

	private void applyMissionPickupAlert(
			MissionFixturePlacement placement,
			MissionSalvageEntry entry) {
		Objects.requireNonNull(entry, "entry");
		if (placement == null) {
			return;
		}
		boolean highValue = placement.rewardProfile().highValue();
		boolean objective = placement.tag() == MissionFixtureTag.OPTIONAL_OBJECTIVE
				|| placement.tag() == MissionFixtureTag.SPECIAL_FIND;
		if (highValue && objective) {
			applyMissionAlert(
					MissionAlertEvent.HIGH_VALUE_PICKUP,
					MissionAlertEvent.OBJECTIVE_PICKUP);
		} else if (highValue) {
			applyMissionAlert(MissionAlertEvent.HIGH_VALUE_PICKUP);
		} else if (objective) {
			applyMissionAlert(MissionAlertEvent.OBJECTIVE_PICKUP);
		}
	}

	private MissionSalvageEntry revealedMissionFixtureEntry(int cell, String entryId) {
		Objects.requireNonNull(entryId, "entryId");
		MissionFixturePlacement placement = missionFixturePlacementAt(cell);
		if (placement == null) {
			return null;
		}

		MissionFixtureContents contents = MissionFixtureContentResolver.resolve(placement);
		int revealedCount = Math.min(
				missionFixtureInteractionState().revealedEntryCount(placement),
				contents.entryCount());
		for (int i = 0; i < revealedCount; i++) {
			MissionSalvageEntry entry = contents.entries().get(i);
			if (entry.id().equals(entryId)) {
				return entry;
			}
		}
		return null;
	}

	private MissionFixturePlacement missionFixturePlacementAt(int cell) {
		reconstructMissionPlanningStateIfPossible();
		if (fixturePlan == null) {
			return null;
		}
		for (MissionFixturePlacement placement : fixturePlan.placements()) {
			for (Integer footprintCell : placement.footprintCells()) {
				if (footprintCell == cell) {
					return placement;
				}
			}
		}
		return null;
	}

	public int objectiveCell() {
		reconstructMissionPlanningStateIfPossible();
		return objectiveCell;
	}

	public int exfilCell() {
		reconstructMissionPlanningStateIfPossible();
		return exit();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PROFILE, profile.id());
		bundle.put(FIXTURE_INTERACTION_STATE, missionFixtureInteractionState());
		bundle.put(MISSION_CARGO, missionCargo());
		bundle.put(MISSION_ALERT_STATE, missionAlertState());
		bundle.put(MISSION_SWARM_REINFORCEMENTS, pendingMissionSwarmReinforcements);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		profile = MissionProfiles.byId(bundle.getString(PROFILE));
		clearMissionPlanningState();
		if (bundle.contains(FIXTURE_INTERACTION_STATE)) {
			fixtureInteractionState = (MissionFixtureInteractionState) bundle.get(FIXTURE_INTERACTION_STATE);
		}
		if (fixtureInteractionState == null) {
			fixtureInteractionState = new MissionFixtureInteractionState();
		}
		if (bundle.contains(MISSION_CARGO)) {
			missionCargo = (MissionCargo) bundle.get(MISSION_CARGO);
		}
		if (missionCargo == null) {
			missionCargo = new MissionCargo();
		}
		if (bundle.contains(MISSION_ALERT_STATE)) {
			missionAlertState = (MissionAlertState) bundle.get(MISSION_ALERT_STATE);
		}
		if (missionAlertState == null) {
			missionAlertState = new MissionAlertState(missionAlertTuning());
		} else {
			missionAlertState.configure(missionAlertTuning());
		}
		if (bundle.contains(MISSION_SWARM_REINFORCEMENTS)) {
			pendingMissionSwarmReinforcements = Math.max(0, bundle.getInt(MISSION_SWARM_REINFORCEMENTS));
		}
	}

	public abstract static class MissionRoom extends StandardRoom {

		private final boolean gridCompatible;

		protected MissionRoom() {
			this(false);
		}

		private MissionRoom(boolean gridCompatible) {
			this.gridCompatible = gridCompatible;
		}

		@Override
		public int maxWidth() {
			if (gridCompatible) {
				return Math.max(super.maxWidth(), MAX_GRID_COMPATIBLE_ROOM_SIZE);
			}
			return super.maxWidth();
		}

		@Override
		public int maxHeight() {
			if (gridCompatible) {
				return Math.max(super.maxHeight(), MAX_GRID_COMPATIBLE_ROOM_SIZE);
			}
			return super.maxHeight();
		}
	}

	public static class MissionEntranceRoom extends MissionRoom {

		public MissionEntranceRoom() {
			this(false);
		}

		private MissionEntranceRoom(boolean gridCompatible) {
			super(gridCompatible);
		}

		@Override
		public boolean isEntrance() {
			return true;
		}

		@Override
		public int minWidth() {
			return Math.max(super.minWidth(), 5);
		}

		@Override
		public int minHeight() {
			return Math.max(super.minHeight(), 5);
		}

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);

			for (Room.Door door : connected.values()) {
				door.set(Room.Door.Type.REGULAR);
			}

			int entrance = level.pointToCell(random(2));
			Painter.set(level, entrance, Terrain.ENTRANCE);
			level.transitions.add(new LevelTransition(level, entrance, LevelTransition.Type.REGULAR_ENTRANCE));
		}
	}

	public static class MissionStandardRoom extends MissionRoom {

		public MissionStandardRoom() {
			this(false);
		}

		private MissionStandardRoom(boolean gridCompatible) {
			super(gridCompatible);
		}

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);

			for (Room.Door door : connected.values()) {
				door.set(Room.Door.Type.REGULAR);
			}
		}
	}

	public static class MissionExitRoom extends MissionRoom {

		public MissionExitRoom() {
			this(false);
		}

		private MissionExitRoom(boolean gridCompatible) {
			super(gridCompatible);
		}

		@Override
		public boolean isExit() {
			return true;
		}

		@Override
		public int minWidth() {
			return Math.max(super.minWidth(), 5);
		}

		@Override
		public int minHeight() {
			return Math.max(super.minHeight(), 5);
		}

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY);

			for (Room.Door door : connected.values()) {
				door.set(Room.Door.Type.REGULAR);
			}

			int exit = level.pointToCell(random(2));
			Painter.set(level, exit, Terrain.EXIT);
			level.transitions.add(new LevelTransition(level, exit, LevelTransition.Type.REGULAR_EXIT));
		}
	}

	private static class MissionPainter extends PrisonPainter {

		@Override
		protected void paintDoors(Level level, ArrayList<Room> rooms) {
			super.paintDoors(level, rooms);
			for (Room room : rooms) {
				for (Room neighbour : room.connected.keySet()) {
					if (!room.isEntrance() && !neighbour.isEntrance()
							&& !room.isExit() && !neighbour.isExit()) {
						continue;
					}
					Room.Door door = room.connected.get(neighbour);
					if (door != null && door.type == Room.Door.Type.HIDDEN) {
						door.type = Room.Door.Type.UNLOCKED;
						Painter.set(level, door.x + door.y * level.width(), Terrain.DOOR);
					}
				}
			}
		}
	}
}
