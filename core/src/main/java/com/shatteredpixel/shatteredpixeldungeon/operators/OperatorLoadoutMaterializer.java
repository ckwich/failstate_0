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

package com.shatteredpixel.shatteredpixeldungeon.operators;

import com.shatteredpixel.shatteredpixeldungeon.gear.GearDefinition;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearItemFactory;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class OperatorLoadoutMaterializer {

	private OperatorLoadoutMaterializer() {
	}

	public static List<Item> materializeItems(ResolvedOperatorLoadout loadout) {
		Objects.requireNonNull(loadout, "loadout");
		ArrayList<Item> items = new ArrayList<>();
		for (GearDefinition definition : loadout.allGear()) {
			items.add(GearItemFactory.create(definition));
		}
		return Collections.unmodifiableList(items);
	}
}
