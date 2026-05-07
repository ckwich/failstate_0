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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class OperatorProfile {

	private final String id;
	private final OperatorRole role;
	private final String nameKey;
	private final HeroClass talentScaffold;
	private final List<HeroSubClass> subclassScaffolds;
	private final OperatorLoadoutCache tutorialLoadoutCache;

	public OperatorProfile(
			String id,
			OperatorRole role,
			String nameKey,
			HeroClass talentScaffold,
			List<HeroSubClass> subclassScaffolds,
			OperatorLoadoutCache tutorialLoadoutCache) {
		this.id = requireText(id, "id");
		this.role = Objects.requireNonNull(role, "role");
		this.nameKey = requireText(nameKey, "nameKey");
		this.talentScaffold = Objects.requireNonNull(talentScaffold, "talentScaffold");
		this.subclassScaffolds = copySubclassScaffolds(subclassScaffolds);
		this.tutorialLoadoutCache = Objects.requireNonNull(tutorialLoadoutCache, "tutorialLoadoutCache");
	}

	public String id() {
		return id;
	}

	public OperatorRole role() {
		return role;
	}

	public String nameKey() {
		return nameKey;
	}

	public HeroClass talentScaffold() {
		return talentScaffold;
	}

	public List<HeroSubClass> subclassScaffolds() {
		return subclassScaffolds;
	}

	public OperatorLoadoutCache tutorialLoadoutCache() {
		return tutorialLoadoutCache;
	}

	private static List<HeroSubClass> copySubclassScaffolds(List<HeroSubClass> subclassScaffolds) {
		Objects.requireNonNull(subclassScaffolds, "subclassScaffolds");
		if (subclassScaffolds.isEmpty()) {
			throw new IllegalArgumentException("subclassScaffolds must not be empty");
		}
		ArrayList<HeroSubClass> copy = new ArrayList<>();
		for (HeroSubClass subClass : subclassScaffolds) {
			copy.add(Objects.requireNonNull(subClass, "subclassScaffolds must not contain null"));
		}
		return Collections.unmodifiableList(copy);
	}

	private static String requireText(String value, String name) {
		Objects.requireNonNull(value, name);
		if (value.trim().isEmpty()) {
			throw new IllegalArgumentException(name + " must not be blank");
		}
		return value;
	}
}
