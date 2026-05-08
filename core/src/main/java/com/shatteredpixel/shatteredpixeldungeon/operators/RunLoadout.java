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

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class RunLoadout {

	private final Weapon primaryWeapon;
	private final Weapon secondaryWeapon;
	private final Item supportGear;
	private final List<Item> allItems;

	private RunLoadout(Weapon primaryWeapon, Weapon secondaryWeapon, Item supportGear) {
		this.primaryWeapon = Objects.requireNonNull(primaryWeapon, "primaryWeapon");
		this.secondaryWeapon = secondaryWeapon;
		this.supportGear = Objects.requireNonNull(supportGear, "supportGear");
		this.allItems = createItemList(this.primaryWeapon, this.secondaryWeapon, this.supportGear);
	}

	public static RunLoadout from(ResolvedOperatorLoadout loadout) {
		Objects.requireNonNull(loadout, "loadout");
		List<Item> items = OperatorLoadoutMaterializer.materializeItems(loadout);
		return of(requireWeapon(items.get(0), "primaryWeapon"), null, items.get(1));
	}

	public static RunLoadout of(Weapon primaryWeapon, Weapon secondaryWeapon, Item supportGear) {
		return new RunLoadout(primaryWeapon, secondaryWeapon, supportGear);
	}

	public Weapon primaryWeapon() {
		return primaryWeapon;
	}

	public Weapon secondaryWeapon() {
		return secondaryWeapon;
	}

	public boolean hasSecondaryWeapon() {
		return secondaryWeapon != null;
	}

	public Item supportGear() {
		return supportGear;
	}

	public List<Item> allItems() {
		return allItems;
	}

	private static List<Item> createItemList(Weapon primaryWeapon, Weapon secondaryWeapon, Item supportGear) {
		ArrayList<Item> items = new ArrayList<>();
		items.add(primaryWeapon);
		if (secondaryWeapon != null) {
			items.add(secondaryWeapon);
		}
		items.add(supportGear);
		return Collections.unmodifiableList(items);
	}

	private static Weapon requireWeapon(Item item, String slotName) {
		if (!(item instanceof Weapon)) {
			throw new IllegalArgumentException(slotName + " must be a Weapon: " + item.getClass().getName());
		}
		return (Weapon) item;
	}
}
