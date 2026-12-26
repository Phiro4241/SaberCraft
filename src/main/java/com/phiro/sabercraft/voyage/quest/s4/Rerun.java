package com.phiro.sabercraft.voyage.quest.s4;

import java.util.List;

import com.phiro.sabercraft.voyage.Feature;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Race;

/** Phase 34: the three courses stay: whoever has ridden them all may ride them again, by day, against the others and against themselves. */
public final class Rerun implements Feature {
	private static final List<String> COURSES = List.of("a", "b", "c");

	@Override
	public void tick(VoyageSession s) {
		if (s.age() % 10 != 0) {
			return;
		}

		boolean may = s.done("s4") && s.on(Where.PLANET) && s.tide() < 0.3F && !Vehicles.playing(s) && !s.filming() && !s.failing();

		if (may) {
			for (Quest.Stage stage : s.stages()) {
				may &= stage.travels();
			}
		}

		for (String id : COURSES) {
			String key = "s4.again." + id;
			Where board = Where.of("wilds.race." + id);

			if (id.equals("c")) {
				if (!may || !s.near(board.at(), 9.0)) {
					s.unspot("s4.read.c");
				} else if (s.spot("s4.read.c") == null) {
					s.asQuest("", () -> s.spot("s4.read.c", board.at().add(0.0, 1.0, 0.0)).text("s4.board").radius(0.8F).reach(3.4F).then(x -> Finds.say(x, "s4.board.c.new")));
				}
			}

			if (!may || !s.near(board.at(), 24.0)) {
				s.unspot(key);
			} else if (s.spot(key) == null) {
				s.asQuest("", () -> s.spot(key, Grid.beside(Grid.course(id), 0.0, -5.9).at().add(0.0, 1.0, 0.0)).text("s4.again").radius(0.9F).reach(4.0F).hold(8).then(x -> ride(x, id)));
			}
		}
	}

	private static void ride(VoyageSession s, String id) {
		int before = Race.best(s, Grid.course(id).laps(Heat.laps(id)));

		for (String key : COURSES) {
			s.unspot("s4.again." + key);
		}

		s.fade(6, 8, 14, "");
		s.after(7, () -> s.asQuest("", () -> {
			Vehicles.race(s, Grid.course(id).laps(Heat.laps(id)), Heat.rivals(id), new Heat(id, true), result -> home(s, id, before, result));
			s.after(20, () -> s.radio(id.equals("c") ? "juna" : "kesh", id.equals("c") ? "s4.free.juna" : "s4.free.kesh"));
		}));
	}

	private static void home(VoyageSession s, String id, int before, Race.Result result) {
		Grid.clear(s);

		if (result.gaveUp()) {
			return;
		}

		boolean better = before > 0 && result.ticks() <= before - 6;

		if (better) {
			s.give(15);
		}

		s.radio("juna", better ? "s4.free.better" : "s4.free.not");
	}
}
