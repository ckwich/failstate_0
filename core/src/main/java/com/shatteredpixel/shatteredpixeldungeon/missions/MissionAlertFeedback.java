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

import java.util.Objects;

public final class MissionAlertFeedback {

	private static final MissionAlertFeedback NONE = new MissionAlertFeedback(null, null);

	private final String messageKey;
	private final Severity severity;

	private MissionAlertFeedback(String messageKey, Severity severity) {
		this.messageKey = messageKey;
		this.severity = severity;
	}

	public static MissionAlertFeedback forReport(MissionAlertReport report) {
		Objects.requireNonNull(report, "report");
		if (report.crossedThresholds().isEmpty()) {
			return NONE;
		}
		switch (report.band()) {
			case ELEVATED:
				return warning("mission_alert_elevated");
			case ACTIVE:
				return warning("mission_alert_active");
			case SURGING:
				return warning("mission_alert_surging");
			case CRITICAL:
				return new MissionAlertFeedback("mission_alert_critical", Severity.CRITICAL);
			case QUIET:
			default:
				return NONE;
		}
	}

	public static MissionAlertFeedback forTransition(
			MissionAlertReport previous,
			MissionAlertReport current) {
		Objects.requireNonNull(previous, "previous");
		Objects.requireNonNull(current, "current");
		if (previous.alertValue() == current.alertValue()) {
			return NONE;
		}
		return forReport(current);
	}

	public boolean visible() {
		return messageKey != null;
	}

	public String messageKey() {
		return messageKey;
	}

	public Severity severity() {
		return severity;
	}

	private static MissionAlertFeedback warning(String messageKey) {
		return new MissionAlertFeedback(messageKey, Severity.WARNING);
	}

	public enum Severity {
		WARNING,
		CRITICAL
	}
}
