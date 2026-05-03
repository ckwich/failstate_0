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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureRewardProfile;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.Locale;
import java.util.Objects;

public class MissionSalvage extends Item {

	private static final String REWARD_PROFILE = "reward_profile";
	private static final String NAME_SUFFIX = "_name";
	private static final String DESC_SUFFIX = "_desc";

	private MissionFixtureRewardProfile rewardProfile = MissionFixtureRewardProfile.LOW;

	{
		image = ItemSpriteSheet.KIT;
		stackable = true;
	}

	public MissionSalvage() {
	}

	private MissionSalvage(MissionFixtureRewardProfile rewardProfile) {
		this.rewardProfile = Objects.requireNonNull(rewardProfile, "rewardProfile");
		quantity(unitsFor(rewardProfile));
	}

	public static MissionSalvage from(MissionFixtureRewardProfile rewardProfile) {
		if (rewardProfile == null) {
			return null;
		}
		return new MissionSalvage(rewardProfile);
	}

	public static int unitsFor(MissionFixtureRewardProfile rewardProfile) {
		if (rewardProfile == null) {
			return 0;
		}
		switch (rewardProfile) {
			case LOW:
				return 1;
			case MID:
				return 2;
			case HIGH:
				return 4;
			case SPECIAL:
				return 8;
			default:
				throw new IllegalArgumentException("unknown reward profile: " + rewardProfile);
		}
	}

	public MissionFixtureRewardProfile rewardProfile() {
		return rewardProfile;
	}

	@Override
	public boolean isSimilar(Item item) {
		return item instanceof MissionSalvage
				&& ((MissionSalvage) item).rewardProfile == rewardProfile;
	}

	@Override
	public String name() {
		return Messages.get(MissionSalvage.class, profileKey() + NAME_SUFFIX);
	}

	@Override
	public String desc() {
		return Messages.get(MissionSalvage.class, profileKey() + DESC_SUFFIX);
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(REWARD_PROFILE, rewardProfile.name());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		String storedProfile = bundle.getString(REWARD_PROFILE);
		if (storedProfile != null && !storedProfile.isEmpty()) {
			rewardProfile = MissionFixtureRewardProfile.valueOf(storedProfile);
		}
	}

	private String profileKey() {
		return rewardProfile.name().toLowerCase(Locale.ENGLISH);
	}
}
