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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;

import java.util.EnumMap;
import java.util.List;

import org.junit.Test;

public class MissionProfileTest {

	@Test
	public void industrialWreckageFreighterSpineMatchesAuthoredValues() {
		MissionProfile profile = MissionProfiles.industrialWreckageFreighterSpine();

		assertEquals("industrial_wreckage.freighter_spine", profile.id());
		assertSame(MissionSiteTheme.INDUSTRIAL_WRECKAGE, profile.siteTheme());
		assertSame(MissionRouteShape.BRANCHING, profile.routeShape());
		assertSame(MissionSize.POC, profile.missionSize());
		assertSame(MissionRewardBias.SCRAP_ALLOY, profile.primaryRewardBias());
		assertSame(MissionRewardBias.CIRCUITRY, profile.secondaryRewardBias());
		assertSame(MissionPressureModel.ALERT_SWARM, profile.pressureModel());
		assertSame(MissionEnemyTable.INFESTED_LIGHT, profile.enemyTable());
		assertEquals(1, profile.dangerBand());
		assertEquals(6, profile.standardRooms());
		assertEquals(0, profile.specialRooms());
		assertEquals(0.20f, profile.fixedCapsuleChance(), 0.0001f);
		assertEquals(0.08f, profile.specialFindChance(), 0.0001f);
		assertEquals(2, profile.lockedBranchWeight());

		assertEquals(6, profile.fixtureWeights().get(MissionFixtureTag.LIGHT_SALVAGE).intValue());
		assertEquals(3, profile.fixtureWeights().get(MissionFixtureTag.HEAVY_SALVAGE).intValue());
		assertEquals(2, profile.fixtureWeights().get(MissionFixtureTag.LOCKED_CONTAINER).intValue());
		assertEquals(1, profile.fixtureWeights().get(MissionFixtureTag.FIXED_CAPSULE).intValue());
		assertEquals(3, profile.fixtureWeights().get(MissionFixtureTag.NOISE_SOURCE).intValue());
		assertEquals(1, profile.fixtureWeights().get(MissionFixtureTag.OPTIONAL_OBJECTIVE).intValue());
		assertEquals(1, profile.fixtureWeights().get(MissionFixtureTag.SPECIAL_FIND).intValue());
	}

	@Test
	public void fixtureWeightsCannotBeMutatedThroughGetter() {
		MissionProfile profile = validProfile();

		assertThrows(UnsupportedOperationException.class, () ->
				profile.fixtureWeights().put(MissionFixtureTag.SPECIAL_FIND, 99));
		assertEquals(1, profile.fixtureWeights().get(MissionFixtureTag.SPECIAL_FIND).intValue());
	}

	@Test
	public void constructorRejectsBlankId() {
		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				" ",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights()));
	}

	@Test
	public void constructorRejectsOutOfRangeDangerBand() {
		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				"invalid_danger",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				6,
				6,
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights()));
	}

	@Test
	public void constructorRejectsOutOfRangeChance() {
		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				"invalid_chance",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				1.01f,
				0.08f,
				2,
				fixtureWeights()));
	}

	@Test
	public void constructorRejectsNullFixtureWeights() {
		assertThrows(NullPointerException.class, () -> new MissionProfile(
				"null_fixture_weights",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				0.20f,
				0.08f,
				2,
				null));
	}

	@Test
	public void constructorRejectsNullFixtureWeightValue() {
		EnumMap<MissionFixtureTag, Integer> weights = fixtureWeights();
		weights.put(MissionFixtureTag.SPECIAL_FIND, null);

		assertThrows(NullPointerException.class, () -> new MissionProfile(
				"null_fixture_weight_value",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				0.20f,
				0.08f,
				2,
				weights));
	}

	@Test
	public void constructorRejectsNegativeFixtureWeightValue() {
		EnumMap<MissionFixtureTag, Integer> weights = fixtureWeights();
		weights.put(MissionFixtureTag.SPECIAL_FIND, -1);

		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				"negative_fixture_weight_value",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				0.20f,
				0.08f,
				2,
				weights));
	}

	@Test
	public void constructorRejectsAllZeroFixtureWeights() {
		EnumMap<MissionFixtureTag, Integer> weights = fixtureWeights();
		for (MissionFixtureTag tag : weights.keySet()) {
			weights.put(tag, 0);
		}

		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				"all_zero_fixture_weights",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				0.20f,
				0.08f,
				2,
				weights));
	}

	@Test
	public void allContainsAuthoredProfiles() {
		List<MissionProfile> profiles = MissionProfiles.all();

		assertEquals(3, profiles.size());
		assertEquals("industrial_wreckage.freighter_spine", profiles.get(0).id());
		assertEquals("emergency_power_relay.signal_array", profiles.get(1).id());
		assertEquals("quarantine_med_bay_fragment.bio_stores", profiles.get(2).id());
		assertThrows(UnsupportedOperationException.class, () ->
				profiles.add(MissionProfiles.industrialWreckageFreighterSpine()));
	}

	@Test
	public void byIdFindsAuthoredProfile() {
		MissionProfile profile = MissionProfiles.byId("industrial_wreckage.freighter_spine");

		assertEquals("industrial_wreckage.freighter_spine", profile.id());
		assertSame(MissionSiteTheme.INDUSTRIAL_WRECKAGE, profile.siteTheme());
	}

	@Test
	public void byIdRejectsUnknownProfile() {
		assertThrows(IllegalArgumentException.class, () -> MissionProfiles.byId("missing"));
	}

	@Test
	public void constructorRejectsNullMissionSize() {
		assertThrows(NullPointerException.class, () -> new MissionProfile(
				"null_mission_size",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				null,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights()));
	}

	@Test
	public void maxSupportedStandardRoomsAccepted() {
		MissionProfile profile = new MissionProfile(
				"max_supported_rooms",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.LOOP,
				MissionSize.EXPEDITION,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				MissionScaleContract.MAX_SUPPORTED_STANDARD_ROOMS,
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights());

		assertEquals(MissionScaleContract.MAX_SUPPORTED_STANDARD_ROOMS, profile.standardRooms());
	}

	@Test
	public void pocRejectsStandardRoomsAboveItsContractMax() {
		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				"poc_above_max_rooms",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				MissionScaleContract.forSize(MissionSize.POC).maxStandardRooms() + 1,
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights()));
	}

	@Test
	public void expeditionRejectsUnsupportedLinearRouteShape() {
		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				"expedition_linear",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.LINEAR,
				MissionSize.EXPEDITION,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				MissionScaleContract.forSize(MissionSize.EXPEDITION).maxStandardRooms(),
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights()));
	}

	@Test
	public void standardRoomsAboveMaxSupportedRejected() {
		assertThrows(IllegalArgumentException.class, () -> new MissionProfile(
				"above_max_supported_rooms",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.LOOP,
				MissionSize.EXPEDITION,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				MissionScaleContract.MAX_SUPPORTED_STANDARD_ROOMS + 1,
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights()));
	}

	private static MissionProfile validProfile() {
		return new MissionProfile(
				"valid",
				MissionSiteTheme.INDUSTRIAL_WRECKAGE,
				MissionRouteShape.BRANCHING,
				MissionSize.POC,
				MissionRewardBias.SCRAP_ALLOY,
				MissionRewardBias.CIRCUITRY,
				MissionPressureModel.ALERT_SWARM,
				MissionEnemyTable.INFESTED_LIGHT,
				1,
				6,
				0,
				0.20f,
				0.08f,
				2,
				fixtureWeights());
	}

	private static EnumMap<MissionFixtureTag, Integer> fixtureWeights() {
		EnumMap<MissionFixtureTag, Integer> weights = new EnumMap<>(MissionFixtureTag.class);
		weights.put(MissionFixtureTag.LIGHT_SALVAGE, 6);
		weights.put(MissionFixtureTag.HEAVY_SALVAGE, 3);
		weights.put(MissionFixtureTag.LOCKED_CONTAINER, 2);
		weights.put(MissionFixtureTag.FIXED_CAPSULE, 1);
		weights.put(MissionFixtureTag.NOISE_SOURCE, 3);
		weights.put(MissionFixtureTag.OPTIONAL_OBJECTIVE, 1);
		weights.put(MissionFixtureTag.SPECIAL_FIND, 1);
		return weights;
	}
}
