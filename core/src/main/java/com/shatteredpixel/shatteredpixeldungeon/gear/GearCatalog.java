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

package com.shatteredpixel.shatteredpixeldungeon.gear;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class GearCatalog {

	public static final String MANUAL_PULSE_RIFLE = "weapon.manual_pulse_rifle";
	public static final String SHOULDER_TURRET = "gear.shoulder_turret";

	private static final List<GearDefinition> ALL = createDefinitions();
	private static final Map<String, GearDefinition> BY_ID = indexById(ALL);

	private GearCatalog() {
	}

	public static List<GearDefinition> all() {
		return ALL;
	}

	public static GearDefinition byId(String id) {
		Objects.requireNonNull(id, "id");
		GearDefinition definition = BY_ID.get(id);
		if (definition == null) {
			throw new IllegalArgumentException("Unknown gear definition id: " + id);
		}
		return definition;
	}

	public static boolean containsId(String id) {
		Objects.requireNonNull(id, "id");
		return BY_ID.containsKey(id);
	}

	private static List<GearDefinition> createDefinitions() {
		ArrayList<GearDefinition> definitions = new ArrayList<>();
		definitions.add(new GearDefinition(
				MANUAL_PULSE_RIFLE,
				"gear.manual_pulse_rifle.name",
				GearSlot.PRIMARY_WEAPON,
				GearFireMode.MANUAL,
				6,
				3,
				7,
				0));
		definitions.add(new GearDefinition(
				SHOULDER_TURRET,
				"gear.shoulder_turret.name",
				GearSlot.SUPPORT_GEAR,
				GearFireMode.AUTOMATIC,
				5,
				1,
				3,
				3));
		return Collections.unmodifiableList(definitions);
	}

	private static Map<String, GearDefinition> indexById(List<GearDefinition> definitions) {
		LinkedHashMap<String, GearDefinition> index = new LinkedHashMap<>();
		for (GearDefinition definition : definitions) {
			if (index.put(definition.id(), definition) != null) {
				throw new IllegalStateException("Duplicate gear definition id: " + definition.id());
			}
		}
		return Collections.unmodifiableMap(index);
	}
}
