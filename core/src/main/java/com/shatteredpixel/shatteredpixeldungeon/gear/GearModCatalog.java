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

public final class GearModCatalog {

	public static final String PULSE_RIFLE_BURST_CAPACITOR = "mod.manual_pulse_rifle.burst_capacitor";
	public static final String PULSE_RIFLE_ARMOR_PIERCER = "mod.manual_pulse_rifle.armor_piercer";
	public static final String SHOULDER_TURRET_HEAT_SINK = "mod.shoulder_turret.heat_sink";

	private static final List<GearModDefinition> ALL = createDefinitions();
	private static final Map<String, GearModDefinition> BY_ID = indexById(ALL);

	private GearModCatalog() {
	}

	public static List<GearModDefinition> all() {
		return ALL;
	}

	public static GearModDefinition byId(String id) {
		Objects.requireNonNull(id, "id");
		GearModDefinition definition = BY_ID.get(id);
		if (definition == null) {
			throw new IllegalArgumentException("Unknown gear mod definition id: " + id);
		}
		return definition;
	}

	public static List<GearModDefinition> forGear(String gearId) {
		String canonicalGearId = GearCatalog.byId(gearId).id();
		ArrayList<GearModDefinition> matches = new ArrayList<>();
		for (GearModDefinition definition : ALL) {
			if (definition.compatibleWith(canonicalGearId)) {
				matches.add(definition);
			}
		}
		return Collections.unmodifiableList(matches);
	}

	private static List<GearModDefinition> createDefinitions() {
		ArrayList<GearModDefinition> definitions = new ArrayList<>();
		definitions.add(new GearModDefinition(
				PULSE_RIFLE_BURST_CAPACITOR,
				"gear_mod.manual_pulse_rifle.burst_capacitor.name",
				GearModStat.PROJECTILE_COUNT,
				1,
				GearCatalog.MANUAL_PULSE_RIFLE));
		definitions.add(new GearModDefinition(
				PULSE_RIFLE_ARMOR_PIERCER,
				"gear_mod.manual_pulse_rifle.armor_piercer.name",
				GearModStat.PIERCE_COUNT,
				1,
				GearCatalog.MANUAL_PULSE_RIFLE));
		definitions.add(new GearModDefinition(
				SHOULDER_TURRET_HEAT_SINK,
				"gear_mod.shoulder_turret.heat_sink.name",
				GearModStat.COOLDOWN_TURNS,
				-1,
				GearCatalog.SHOULDER_TURRET));
		return Collections.unmodifiableList(definitions);
	}

	private static Map<String, GearModDefinition> indexById(List<GearModDefinition> definitions) {
		LinkedHashMap<String, GearModDefinition> index = new LinkedHashMap<>();
		for (GearModDefinition definition : definitions) {
			if (index.put(definition.id(), definition) != null) {
				throw new IllegalStateException("Duplicate gear mod definition id: " + definition.id());
			}
		}
		return Collections.unmodifiableMap(index);
	}
}
