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

package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.levels.ExternalMissionLevel;
import com.shatteredpixel.shatteredpixeldungeon.missions.MissionFixtureInfo;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.Tilemap;

public class MissionFixtureTilemap extends Tilemap {

	public MissionFixtureTilemap(ExternalMissionLevel level) {
		super(Assets.Environment.MISSION_FIXTURES, new TextureFilm(
				Assets.Environment.MISSION_FIXTURES,
				MissionFixtureVisuals.FRAME_SIZE,
				MissionFixtureVisuals.FRAME_SIZE));
		scale.set(MissionFixtureVisuals.WORLD_SCALE);
		map(MissionFixtureVisuals.frameMap(
				level.missionFixturePlan(),
				level.missionFixtureInteractionState(),
				level.length()), level.width());
	}

	public void remap(ExternalMissionLevel level) {
		map(MissionFixtureVisuals.frameMap(
				level.missionFixturePlan(),
				level.missionFixtureInteractionState(),
				level.length()), level.width());
	}

	public static Image tile(MissionFixtureInfo fixture) {
		if (fixture == null) {
			return null;
		}
		Image image = new Image(Assets.Environment.MISSION_FIXTURES);
		TextureFilm film = new TextureFilm(
				Assets.Environment.MISSION_FIXTURES,
				MissionFixtureVisuals.FRAME_SIZE,
				MissionFixtureVisuals.FRAME_SIZE);
		image.frame(film.get(fixture.searched()
				? MissionFixtureVisuals.searchedFrameIndex(fixture.archetype())
				: MissionFixtureVisuals.frameIndex(fixture.archetype())));
		image.scale.set(MissionFixtureVisuals.WORLD_SCALE);
		return image;
	}

	@Override
	public Image image(int x, int y) {
		Image image = super.image(x, y);
		if (image != null) {
			image.scale.set(MissionFixtureVisuals.WORLD_SCALE);
		}
		return image;
	}

	@Override
	protected boolean needsRender(int pos) {
		return data[pos] >= 0
				&& Dungeon.level != null
				&& Dungeon.level.discoverable != null
				&& pos < Dungeon.level.discoverable.length
				&& Dungeon.level.discoverable[pos];
	}
}
