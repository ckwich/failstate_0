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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.failstate;

import com.shatteredpixel.shatteredpixeldungeon.gear.GearCatalog;
import com.shatteredpixel.shatteredpixeldungeon.gear.GearDefinition;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class ManualPulseRifle extends Weapon {

	public static final String AC_SHOOT = "SHOOT";

	private static final GearDefinition DEFINITION = GearCatalog.byId(GearCatalog.MANUAL_PULSE_RIFLE);

	{
		image = ItemSpriteSheet.CROSSBOW;
		defaultAction = AC_SHOOT;
		usesTargeting = true;
		bones = false;
	}

	public String gearId() {
		return DEFINITION.id();
	}

	public GearDefinition definition() {
		return DEFINITION;
	}

	public int range() {
		return DEFINITION.range();
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (!actions.contains(AC_SHOOT)) {
			actions.add(AC_SHOOT);
		}
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);

		if (AC_SHOOT.equals(action)) {
			curUser = hero;
			curItem = this;
			GameScene.selectCell(shooter);
		}
	}

	@Override
	public int min(int lvl) {
		return DEFINITION.minDamage();
	}

	@Override
	public int max(int lvl) {
		return DEFINITION.maxDamage();
	}

	@Override
	public int STRReq(int lvl) {
		return STRReq(1, lvl);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	public PulseRound chamberRound() {
		return new PulseRound();
	}

	public class PulseRound extends MissileWeapon {

		{
			image = ItemSpriteSheet.DART;
			tier = 1;
			bones = false;
			spawnedForEffect = true;
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			return new ArrayList<>();
		}

		@Override
		public String defaultAction() {
			return null;
		}

		@Override
		public int defaultQuantity() {
			return 1;
		}

		@Override
		public int min(int lvl) {
			return ManualPulseRifle.this.min(lvl);
		}

		@Override
		public int max(int lvl) {
			return ManualPulseRifle.this.max(lvl);
		}

		@Override
		public int STRReq(int lvl) {
			return ManualPulseRifle.this.STRReq(lvl);
		}

		@Override
		public int proc(Char attacker, Char defender, int damage) {
			return ManualPulseRifle.this.proc(attacker, defender, damage);
		}

		@Override
		public Item split(int amount) {
			return null;
		}
	}

	private final CellSelector.Listener shooter = new CellSelector.Listener() {
		@Override
		public void onSelect(Integer target) {
			if (target != null) {
				chamberRound().cast(curUser, target);
			}
		}

		@Override
		public String prompt() {
			return Messages.get(ManualPulseRifle.class, "prompt");
		}
	};
}
