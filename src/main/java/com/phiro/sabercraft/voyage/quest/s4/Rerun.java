package com.phiro.sabercraft.voyage.quest.s4;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Feature;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.vehicle.Race;

/** Phase 34: the three courses stay: whoever has ridden them all may ride them again, by day, against the others and against themselves. */
public final class Rerun implements Feature {
	/** Once it is done the courses are open. */
	public static final String QUEST = "s4";
	/** Set once the new line on the board of the last course has been read. */
	private static final String READ = "s4.read.c";
	private static final List<String> COURSES = List.of("a", "b", "c");

	/** For the chart: the starts, with the player's best time (ticks; 0: none). */
	public static void marks(VoyageSession s, java.util.function.Consumer<CompoundTag> to) {
		if (!s.done(QUEST)) {
			return;
		}

		for (String id : COURSES) {
			CompoundTag tag = new CompoundTag();
			tag.putString("kind", "race");
			tag.putString("id", id);
			tag.putInt("best", Race.best(s, Grid.course(id).laps(Heat.laps(id))));
			VoyageSession.put(tag, Grid.course(id).at(0.0));
			to.accept(tag);
		}
	}

	@Override
	public void tick(VoyageSession s) {
		if (s.age() % 10 != 0) {
			return;
		}

		boolean could = s.done(QUEST) && s.on(Where.PLANET) && !Vehicles.playing(s) && !s.filming() && !s.failing();

		if (could) {
			for (Quest.Stage stage : s.stages()) {
				could &= stage.travels();
			}
		}

		boolean may = could && s.tide() < 0.3F;

		for (String id : COURSES) {
			Where board = Where.of("wilds.race." + id);
			boolean here = may && s.near(board.at(), 24.0);
			// (On one board there is something new to read first.)
			boolean read = !id.equals("c") || s.has(READ);

			if (!here || read) {
				s.unspot("s4.read.c");
			} else if (id.equals("c") && s.spot("s4.read.c") == null) {
				s.asQuest("", () -> s.spot("s4.read.c", Grid.board(id)).text("s4.board").radius(0.8F).reach(3.4F).then(x -> {
					x.set(READ);
					Finds.say(x, "s4.board.c.new");
				}));
			}

			// (In the fog nobody rides: the board says why.)
			String note = "s4.board.fog." + id;

			if (!could || may || !s.near(board.at(), 24.0)) {
				s.unspot(note);
			} else if (s.spot(note) == null) {
				s.unspot("look.wilds.race." + id);
				s.asQuest("", () -> s.spot(note, Grid.board(id)).text("s4.board").radius(0.9F).reach(4.0F).then(x -> Finds.say(x, "s4.fog")));
			}

			// At the board, where the chart sends one, and at the line itself.
			start(s, id, "s4.board.ride." + id, here && read, Grid.board(id));
			start(s, id, "s4.again." + id, here, Grid.beside(Grid.course(id), 0.0, -5.9).at().add(0.0, 1.0, 0.0));
		}
	}

	private static void start(VoyageSession s, String id, String key, boolean may, Vec3 at) {
		if (!may) {
			s.unspot(key);
		} else if (s.spot(key) == null) {
			if (key.startsWith("s4.board.") && !s.has("look.wilds.race." + id)) {
				// (What stood on that board in passing gives way to what one can do there.)
				s.set("look.wilds.race." + id);
				s.unspot("look.wilds.race." + id);
				s.add("looks", 1);
			}

			s.asQuest("", () -> s.spot(key, at).text("s4.again").radius(0.9F).reach(4.0F).hold(8).then(x -> ride(x, id)));
		}
	}

	private static void ride(VoyageSession s, String id) {
		int before = Race.best(s, Grid.course(id).laps(Heat.laps(id)));

		for (String key : COURSES) {
			s.unspot("s4.again." + key);
			s.unspot("s4.board.ride." + key);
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

		if (before == 0) {
			s.radio("juna", "s4.free.first");
		} else if (result.ticks() >= before) {
			s.radio("juna", "s4.free.not");
		} else {
			s.give(15);
			s.radio("juna", "s4.free.better");
		}
	}
}
