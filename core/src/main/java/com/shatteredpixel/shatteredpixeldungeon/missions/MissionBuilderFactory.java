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

import com.shatteredpixel.shatteredpixeldungeon.levels.builders.BranchesBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.Builder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.FigureEightBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.GridBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LineBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.LoopBuilder;

import java.util.Objects;

public final class MissionBuilderFactory {

	private MissionBuilderFactory() {
	}

	public static Builder create(MissionProfile profile) {
		Objects.requireNonNull(profile, "profile");

		switch (profile.routeShape()) {
			case LINEAR:
				LineBuilder lineBuilder = new LineBuilder();
				lineBuilder.setPathLength(0.55f, new float[]{0, 1, 2, 1});
				lineBuilder.setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1});
				lineBuilder.setExtraConnectionChance(0.10f);
				return lineBuilder;
			case BRANCHING:
				BranchesBuilder branchesBuilder = new BranchesBuilder();
				branchesBuilder.setPathLength(0.40f, new float[]{0, 1, 2, 1});
				branchesBuilder.setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1});
				branchesBuilder.setExtraConnectionChance(0.15f);
				return branchesBuilder;
			case LOOP:
				LoopBuilder loopBuilder = new LoopBuilder();
				loopBuilder.setLoopShape(2, 0.55f, 0.20f);
				loopBuilder.setPathLength(0.45f, new float[]{0, 1, 2, 1});
				loopBuilder.setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1});
				loopBuilder.setExtraConnectionChance(0.20f);
				return loopBuilder;
			case FIGURE_EIGHT:
				FigureEightBuilder figureEightBuilder = new FigureEightBuilder();
				figureEightBuilder.setLoopShape(2, 0.55f, 0.25f);
				figureEightBuilder.setPathLength(0.45f, new float[]{0, 1, 2, 1});
				figureEightBuilder.setTunnelLength(new float[]{1, 2, 1}, new float[]{2, 2, 1});
				figureEightBuilder.setExtraConnectionChance(0.20f);
				return figureEightBuilder;
			case GRID:
				return new GridBuilder();
			default:
				throw new AssertionError("Unhandled mission route shape: " + profile.routeShape());
		}
	}
}
