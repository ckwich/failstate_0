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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.MissionSalvage;
import com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevel;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureContentResolver;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInteractions;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixturePlacement;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionProfiles;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionResourceType;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSalvageEntry;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSalvageUse;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionSwarmReleaseReport;
import com.watabou.noosa.Game;

import java.util.Collections;
import java.util.EnumSet;

import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;

public class HeroMissionFixtureSearchTest {

	@BeforeClass
	public static void setUpGameVersion() {
		Game.version = "test";
		Game.versionCode = ShatteredPixelDungeon.v3_3_0;
	}

	@Before
	public void resetActors() {
		Actor.clear();
	}

	@Test
	public void tappingVisibleFixtureQueuesFixtureSearchAction() {
		FixtureScenario scenario = fixtureScenario();

		assertTrue(scenario.hero.handle(scenario.fixture.anchorCell()));

		assertTrue(scenario.hero.curAction instanceof HeroAction.SearchFixture);
		assertEquals(scenario.fixture.anchorCell(), scenario.hero.curAction.dst);
		assertEquals(
				MissionFixtureInteractions.SEARCH_TURNS,
				((HeroAction.SearchFixture) scenario.hero.curAction).turnsRemaining());
		assertFalse(scenario.level.missionFixtureInteractionState().isRevealed(scenario.fixture));
	}

	@Test
	public void fixtureSearchSpendsMultipleTicksForEachEntryReveal() {
		FixtureScenario scenario = fixtureScenario();

		scenario.hero.curAction = new HeroAction.SearchFixture(scenario.fixture.anchorCell());
		scenario.hero.onOperateComplete();

		assertEquals(0, scenario.level.missionFixtureInteractionState().revealedEntryCount(scenario.fixture));
		assertEquals(0, salvageQuantity(scenario.hero));
		assertTrue(scenario.hero.curAction instanceof HeroAction.SearchFixture);
		assertEquals(Actor.TICK, scenario.hero.cooldown(), 0.0001f);

		completeRemainingFixtureSearch(scenario.hero);

		float cooldownAfterFirstSearch = scenario.hero.cooldown();
		assertEquals(1, scenario.level.missionFixtureInteractionState().revealedEntryCount(scenario.fixture));
		assertFalse(scenario.level.missionFixtureInteractionState().isRevealed(
				scenario.fixture,
				MissionFixtureContentResolver.resolve(scenario.fixture)));
		assertEquals(
				Actor.TICK * MissionFixtureInteractions.SEARCH_TURNS,
				cooldownAfterFirstSearch,
				0.0001f);

		scenario.hero.curAction = new HeroAction.SearchFixture(scenario.fixture.anchorCell());
		scenario.hero.onOperateComplete();

		assertTrue(scenario.hero.curAction instanceof HeroAction.SearchFixture);
		assertEquals(cooldownAfterFirstSearch + Actor.TICK, scenario.hero.cooldown(), 0.0001f);
	}

	@Test
	public void fixtureSearchCompletionRevealsContentsWithoutGrantingCarriedSalvage() {
		FixtureScenario scenario = fixtureScenario();

		scenario.hero.curAction = new HeroAction.SearchFixture(scenario.fixture.anchorCell());
		scenario.hero.onOperateComplete();

		assertEquals(0, salvageQuantity(scenario.hero));
		assertTrue(scenario.level.missionCargo().entries().isEmpty());

		completeRemainingFixtureSearch(scenario.hero);

		assertEquals(0, salvageQuantity(scenario.hero));
		assertTrue(scenario.level.missionCargo().entries().isEmpty());
		assertEquals(1, scenario.level.missionFixtureInteractionState().revealedEntryCount(scenario.fixture));

		while (!scenario.level.missionFixtureInteractionState().isRevealed(
				scenario.fixture,
				MissionFixtureContentResolver.resolve(scenario.fixture))) {
			scenario.hero.curAction = new HeroAction.SearchFixture(scenario.fixture.anchorCell());
			completeFullFixtureSearch(scenario.hero);
		}

		assertEquals(0, salvageQuantity(scenario.hero));
		assertTrue(scenario.level.missionCargo().entries().isEmpty());
		assertTrue(scenario.level.missionFixtureInteractionState().isRevealed(
				scenario.fixture,
				MissionFixtureContentResolver.resolve(scenario.fixture)));
	}

	@Test
	public void fixtureSearchRevealReleasesMissionSwarmPressure() {
		TrackingExternalMissionLevel level = new TrackingExternalMissionLevel();
		FixtureScenario scenario = fixtureScenario(level);

		scenario.hero.curAction = new HeroAction.SearchFixture(scenario.fixture.anchorCell());
		completeFullFixtureSearch(scenario.hero);

		assertEquals(1, level.releaseCalls());
	}

	@Test
	public void tappingRevealedFixtureQueuesTakeFixtureLootAction() {
		FixtureScenario scenario = fixtureScenario();
		MissionSalvageEntry revealedEntry = revealFirstFixtureEntry(scenario);

		assertTrue(scenario.hero.handle(scenario.fixture.anchorCell()));

		assertTrue(scenario.hero.curAction instanceof HeroAction.TakeFixtureLoot);
		assertEquals(scenario.fixture.anchorCell(), scenario.hero.curAction.dst);
		assertEquals(
				revealedEntry.id(),
				((HeroAction.TakeFixtureLoot) scenario.hero.curAction).entryId());
	}

	@Test
	public void takingRevealedFixtureEntryAddsMissionCargoAndSpendsTurn() {
		FixtureScenario scenario = fixtureScenario();
		MissionSalvageEntry revealedEntry = revealFirstFixtureEntry(scenario);
		float cooldownBeforeTake = scenario.hero.cooldown();

		scenario.hero.curAction = new HeroAction.TakeFixtureLoot(
				scenario.fixture.anchorCell(),
				revealedEntry.id());
		scenario.hero.onOperateComplete();

		assertTrue(scenario.level.missionCargo().contains(revealedEntry.id()));
		assertEquals(1, scenario.level.missionCargo().entries().size());
		assertEquals(cooldownBeforeTake + Actor.TICK, scenario.hero.cooldown(), 0.0001f);
		assertEquals(0, salvageQuantity(scenario.hero));
	}

	@Test
	public void takingRevealedFixtureEntryReleasesMissionSwarmPressure() {
		TrackingExternalMissionLevel level = new TrackingExternalMissionLevel();
		FixtureScenario scenario = fixtureScenario(level);
		MissionSalvageEntry revealedEntry = revealFirstFixtureEntry(scenario);
		int releaseCallsAfterSearch = level.releaseCalls();

		scenario.hero.curAction = new HeroAction.TakeFixtureLoot(
				scenario.fixture.anchorCell(),
				revealedEntry.id());
		scenario.hero.onOperateComplete();

		assertEquals(releaseCallsAfterSearch + 1, level.releaseCalls());
	}

	@Test
	public void takingSameFixtureEntryTwiceDoesNotDuplicateOrSpendTurn() {
		FixtureScenario scenario = fixtureScenario();
		MissionSalvageEntry revealedEntry = revealFirstFixtureEntry(scenario);
		scenario.hero.curAction = new HeroAction.TakeFixtureLoot(
				scenario.fixture.anchorCell(),
				revealedEntry.id());
		scenario.hero.onOperateComplete();
		float cooldownAfterTake = scenario.hero.cooldown();

		scenario.hero.curAction = new HeroAction.TakeFixtureLoot(
				scenario.fixture.anchorCell(),
				revealedEntry.id());
		scenario.hero.onOperateComplete();

		assertTrue(scenario.level.missionCargo().contains(revealedEntry.id()));
		assertEquals(1, scenario.level.missionCargo().entries().size());
		assertEquals(cooldownAfterTake, scenario.hero.cooldown(), 0.0001f);
	}

	@Test
	public void takingFixtureEntryWithoutCargoSpaceDoesNotSpendTurn() {
		FixtureScenario scenario = fixtureScenario();
		MissionSalvageEntry revealedEntry = revealFirstFixtureEntry(scenario);
		scenario.level.missionCargo().add(fillerEntry("packed_cargo", scenario.level.missionCargo().capacity()));
		float cooldownBeforeTake = scenario.hero.cooldown();

		scenario.hero.curAction = new HeroAction.TakeFixtureLoot(
				scenario.fixture.anchorCell(),
				revealedEntry.id());
		scenario.hero.onOperateComplete();

		assertFalse(scenario.level.missionCargo().contains(revealedEntry.id()));
		assertEquals(1, scenario.level.missionCargo().entries().size());
		assertEquals(cooldownBeforeTake, scenario.hero.cooldown(), 0.0001f);
	}

	@Test
	public void fixtureSearchCancelsWithoutRewardWhenHeroLeavesAdjacency() {
		FixtureScenario scenario = fixtureScenario();

		scenario.hero.curAction = new HeroAction.SearchFixture(scenario.fixture.anchorCell());
		scenario.hero.onOperateComplete();
		scenario.hero.pos = distantPassableCell(scenario.level, scenario.fixture.anchorCell());
		scenario.hero.onOperateComplete();

		assertFalse(scenario.level.missionFixtureInteractionState().isRevealed(scenario.fixture));
		assertEquals(0, salvageQuantity(scenario.hero));
		assertEquals(Actor.TICK, scenario.hero.cooldown(), 0.0001f);
		assertFalse(scenario.hero.curAction instanceof HeroAction.SearchFixture);
	}

	private static FixtureScenario fixtureScenario() {
		return fixtureScenario(new ExternalMissionLevel(
				MissionProfiles.industrialWreckageFreighterSpine()));
	}

	private static FixtureScenario fixtureScenario(ExternalMissionLevel level) {
		Dungeon.seed = 1357913579L;
		Dungeon.depth = 1;
		Dungeon.branch = 2;

		level.create();
		Dungeon.level = level;

		MissionFixturePlacement fixture = multiEntryFixtureWithAdjacentPassableCell(level);
		Hero hero = new Hero();
		hero.pos = adjacentPassableCell(level, fixture.anchorCell());
		hero.fieldOfView = new boolean[level.length()];
		hero.fieldOfView[fixture.anchorCell()] = true;
		Dungeon.hero = hero;

		return new FixtureScenario(level, hero, fixture);
	}

	private static int adjacentPassableCell(ExternalMissionLevel level, int fixtureCell) {
		for (int cell = 0; cell < level.length(); cell++) {
			if (level.adjacent(cell, fixtureCell) && level.passable[cell]) {
				return cell;
			}
		}
		throw new AssertionError("fixture has no adjacent passable cell");
	}

	private static int distantPassableCell(ExternalMissionLevel level, int fixtureCell) {
		for (int cell = 0; cell < level.length(); cell++) {
			if (!level.adjacent(cell, fixtureCell) && cell != fixtureCell && level.passable[cell]) {
				return cell;
			}
		}
		throw new AssertionError("fixture has no distant passable cell");
	}

	private static int salvageQuantity(Hero hero) {
		int quantity = 0;
		for (Item item : hero.belongings.backpack.items) {
			if (item instanceof MissionSalvage) {
				quantity += item.quantity();
			}
		}
		return quantity;
	}

	private static MissionSalvageEntry revealFirstFixtureEntry(FixtureScenario scenario) {
		MissionSalvageEntry revealedEntry = MissionFixtureContentResolver.resolve(scenario.fixture).entries().get(0);
		scenario.hero.curAction = new HeroAction.SearchFixture(scenario.fixture.anchorCell());
		completeFullFixtureSearch(scenario.hero);
		assertEquals(1, scenario.level.missionFixtureInteractionState().revealedEntryCount(scenario.fixture));
		assertFalse(scenario.level.missionCargo().contains(revealedEntry.id()));
		return revealedEntry;
	}

	private static MissionSalvageEntry fillerEntry(String id, int missionCargoSize) {
		return new MissionSalvageEntry(
				id,
				"test." + id,
				missionCargoSize,
				1,
				1,
				Collections.singletonMap(MissionResourceType.SCRAP_ALLOY, 1),
				EnumSet.of(MissionSalvageUse.PROCESS));
	}

	private static void completeRemainingFixtureSearch(Hero hero) {
		for (int i = 1; i < MissionFixtureInteractions.SEARCH_TURNS; i++) {
			hero.onOperateComplete();
		}
	}

	private static void completeFullFixtureSearch(Hero hero) {
		for (int i = 0; i < MissionFixtureInteractions.SEARCH_TURNS; i++) {
			hero.onOperateComplete();
		}
	}

	private static MissionFixturePlacement multiEntryFixtureWithAdjacentPassableCell(ExternalMissionLevel level) {
		for (MissionFixturePlacement fixture : level.missionFixturePlan().placements()) {
			if (MissionFixtureContentResolver.resolve(fixture).entryCount() > 1
					&& hasAdjacentPassableCell(level, fixture.anchorCell())) {
				return fixture;
			}
		}
		throw new AssertionError("fixture plan has no searchable multi-entry fixture");
	}

	private static boolean hasAdjacentPassableCell(ExternalMissionLevel level, int fixtureCell) {
		for (int cell = 0; cell < level.length(); cell++) {
			if (level.adjacent(cell, fixtureCell) && level.passable[cell]) {
				return true;
			}
		}
		return false;
	}

	private static class FixtureScenario {

		private final ExternalMissionLevel level;
		private final Hero hero;
		private final MissionFixturePlacement fixture;

		private FixtureScenario(
				ExternalMissionLevel level,
				Hero hero,
				MissionFixturePlacement fixture) {
			this.level = level;
			this.hero = hero;
			this.fixture = fixture;
		}
	}

	private static class TrackingExternalMissionLevel extends ExternalMissionLevel {

		private int releaseCalls;

		@Override
		public MissionSwarmReleaseReport releaseMissionSwarmPressureReport() {
			releaseCalls++;
			return new MissionSwarmReleaseReport(0, 0, 0, 1, 8);
		}

		private int releaseCalls() {
			return releaseCalls;
		}
	}
}
