package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Where;

/** Development tool, Phase 34: what everybody of the coast does where, out of their days and rounds, for {@code PlanetPreview --acts}. */
public final class ActPlaces {
	/** One act at one place; walking: done while going there. */
	public record Row(String who, String place, Where where, Actor.Pose pose, String act, String held, boolean walking) {
	}

	private ActPlaces() {
	}

	public static List<Row> all() {
		List<Row> rows = new ArrayList<>();

		for (Map.Entry<String, List<Day>> entry : Day.all().entrySet()) {
			for (Day day : entry.getValue()) {
				for (Day.Entry hour : day.entries()) {
					add(rows, entry.getKey(), hour.stops());
				}
			}
		}

		for (Loop loop : Loop.all()) {
			add(rows, loop.id(), loop.stops());
		}

		return rows;
	}

	private static void add(List<Row> rows, String who, List<Stop> stops) {
		for (Stop stop : stops) {
			Actor.Pose pose = stop.pose() != null ? stop.pose() : stop.place().pose();
			Where where = stop.place().where();

			if (!stop.gait().act().isEmpty()) {
				rows.add(new Row(who, stop.place().name(), where, pose, stop.gait().act(), stop.gait().held(), true));
			}

			for (Stop.Acted acted : stop.acts()) {
				rows.add(new Row(who, stop.place().name(), where, pose, acted.act(), acted.held(), false));
			}
		}
	}
}
