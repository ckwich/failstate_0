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

package com.shatteredpixel.shatteredpixeldungeon.items.gear.failstate;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearDefinition;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearFireMode;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class ShoulderTurretRig extends Item {

	private static final GearDefinition DEFINITION = GearCatalog.byId(GearCatalog.SHOULDER_TURRET);

	{
		image = ItemSpriteSheet.WAND_HOLDER;
		bones = false;
	}

	public String gearId() {
		return DEFINITION.id();
	}

	public GearDefinition definition() {
		return DEFINITION;
	}

	public GearFireMode fireMode() {
		return DEFINITION.fireMode();
	}

	public int range() {
		return DEFINITION.range();
	}

	public int minDamage() {
		return DEFINITION.minDamage();
	}

	public int maxDamage() {
		return DEFINITION.maxDamage();
	}

	public int cooldownTurns() {
		return DEFINITION.cooldownTurns();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_THROW);
		return actions;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}
}
