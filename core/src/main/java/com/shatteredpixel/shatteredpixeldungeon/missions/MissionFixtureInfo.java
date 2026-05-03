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

import java.util.Locale;
import java.util.Objects;

public final class MissionFixtureInfo {

	private static final String NAME_SUFFIX = "_name";
	private static final String DESC_SUFFIX = "_desc";
	private static final String SEARCHED_DESC_SUFFIX = "_searched_desc";
	private static final String SEARCH_ACTION = "search";
	private static final String ALREADY_SEARCHED_ACTION = "already_searched";

	private final int placementId;
	private final MissionFixtureArchetype archetype;
	private final boolean searched;

	public MissionFixtureInfo(
			int placementId,
			MissionFixtureArchetype archetype,
			boolean searched) {
		if (placementId <= 0) {
			throw new IllegalArgumentException("placementId must be positive");
		}
		this.placementId = placementId;
		this.archetype = Objects.requireNonNull(archetype, "archetype");
		this.searched = searched;
	}

	public static MissionFixtureInfo from(MissionFixturePreview preview) {
		Objects.requireNonNull(preview, "preview");
		if (!preview.fixturePresent()) {
			return null;
		}
		return new MissionFixtureInfo(
				preview.placementId(),
				preview.visibleArchetype(),
				preview.revealed());
	}

	public int placementId() {
		return placementId;
	}

	public MissionFixtureArchetype archetype() {
		return archetype;
	}

	public boolean searched() {
		return searched;
	}

	public String nameKey() {
		return keyPrefix() + NAME_SUFFIX;
	}

	public String descriptionKey() {
		return keyPrefix() + (searched ? SEARCHED_DESC_SUFFIX : DESC_SUFFIX);
	}

	public String actionKey() {
		return searched ? ALREADY_SEARCHED_ACTION : SEARCH_ACTION;
	}

	private String keyPrefix() {
		return archetype.name().toLowerCase(Locale.ENGLISH);
	}
}
