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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MissionFixtureInfoTest {

	@Test
	public void exposesInspectableTextKeysWithoutRewardValue() {
		MissionFixtureInfo info = new MissionFixtureInfo(
				42,
				MissionFixtureArchetype.SEALED_PANEL,
				false);

		assertEquals(42, info.placementId());
		assertEquals(MissionFixtureArchetype.SEALED_PANEL, info.archetype());
		assertFalse(info.searched());
		assertEquals("sealed_panel_name", info.nameKey());
		assertEquals("sealed_panel_desc", info.descriptionKey());
		assertEquals("search", info.actionKey());
	}

	@Test
	public void searchedFixturesUseSearchedDescriptionAndActionKeys() {
		MissionFixtureInfo info = new MissionFixtureInfo(
				7,
				MissionFixtureArchetype.BROKEN_DRONE_RACK,
				true);

		assertTrue(info.searched());
		assertEquals("broken_drone_rack_name", info.nameKey());
		assertEquals("broken_drone_rack_searched_desc", info.descriptionKey());
		assertEquals("already_searched", info.actionKey());
	}

	@Test
	public void missingPreviewProducesNoInspectableFixture() {
		assertNull(MissionFixtureInfo.from(new MissionFixturePreview(null, false)));
	}
}
