package com.phiro.sabercraft.voyage.quest.m8;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the afternoon before the tide. Eight things stand on a board, and there is daylight for
 * about five: no stopwatch, each of them takes its share of the light (half of it where somebody
 * helps). Each is a stage of its own; between them one is free to go where one likes.
 */
public final class Afternoon {
	public static final String ID = "m8";
	static final double FROM = 14.6;
	static final double DARK = 18.9;
	/** What there is to spend; one thing costs two, or one with help. */
	static final int LIGHT = 10;
	/** How high the fog stands at the beginning: at the foot of the slipway. */
	private static final float LOW = 0.74F;

	/** One of the eight: who asks for it, where they stand, what is set when it is done, who makes it go faster. */
	record Task(String id, String done, String who, Where at, Predicate<VoyageSession> helped) {
	}

	static final List<Task> TASKS = List.of(
			new Task("lamps", "c2.lamps", "bexa", Where.map(277.9, 86.0, 262.9, 200.0F), s -> s.done("s2")),
			new Task("barricades", "c2.barricades", "marl", Where.map(298.4, 86.0, 266.2, -110.0F), s -> s.count("c2.prisoners") > 0),
			new Task("boats", "c2.boats", "juna", Where.map(306.8, 86.0, 276.6, 70.0F), Afternoon::tamsin),
			new Task("infirmary", "c2.infirmary", "ansa", Where.of("town.medic.desk"), s -> s.has("c2.hale.saved")),
			new Task("gate", "c2.gate", "tarn", Where.of("upper.tarn.desk"), s -> s.has("res.tarn.door")),
			new Task("denn", "m8.denn", "denn", Where.of("town.checkpoint"), s -> s.has("res.denn.next") || s.has("res.denn.almost")),
			new Task("bell", "c2.bell", "oswin", Where.of("town.tower.foot"), s -> s.done("s3")),
			new Task("nets", "c2.nets", "bo", Where.of("town.shed"), s -> s.done("s1")));

	private Afternoon() {
	}

	static boolean tamsin(VoyageSession s) {
		return s.has("c2.tamsin") || s.has("ch1.opt.prisoner");
	}

	static Task task(String id) {
		return TASKS.stream().filter(task -> task.id.equals(id)).findFirst().orElseThrow();
	}

	static boolean finished(VoyageSession s, Task task) {
		return s.has(task.done);
	}

	/** How many more there is light for. */
	static int left(VoyageSession s) {
		return Math.max(0, Mth.ceil((LIGHT - s.count("m8.light")) / 2.0F));
	}

	private static boolean over(VoyageSession s) {
		return left(s) == 0 || TASKS.stream().allMatch(task -> finished(s, task));
	}

	private static double hour(int light) {
		return FROM + (DARK - FROM) * Math.min(1.0, (double) light / LIGHT);
	}

	// --- The clock ---------------------------------------------------------------------------------------------------

	/** The light as it is by now; the fog creeps up the slipway with it. */
	static void clock(VoyageSession s) {
		int light = s.count("m8.light");
		double hour = hour(light);
		// (First: whoever comes back to it finds the fog where it was.)
		s.tideHold(LOW + 0.016F * Math.min(LIGHT, light));

		if (s.restored() || Math.abs(s.hour() - hour) > 2.0) {
			s.hour(hour);
		} else if (s.hour() < hour - 0.01) {
			s.hourTo(hour, 170);
		}
	}

	/** While one is at something the light goes on by itself, but never further than it costs. */
	private static void creeps(VoyageSession s, Task task) {
		int cost = cost(s, task);
		double to = hour(s.count("m8.light") + cost) - 0.12;

		s.after(200, () -> {
			if (s.hour() < to) {
				s.hourTo(to, 5200);
			}
		});
	}

	private static int cost(VoyageSession s, Task task) {
		return task.helped.test(s) ? 1 : 2;
	}

	/** The hour as it is called out: by the bell when it has its rope again, else by a boy with a pot. */
	private static void calls(VoyageSession s) {
		int hour = (int) s.hour();

		if (hour <= s.count("m8.called")) {
			return;
		}

		boolean first = s.count("m8.called") == 0;
		s.count("m8.called", hour);

		if (first || hour < 15) {
			return;
		}

		if (s.has("c2.bell")) {
			Vec3 bell = Where.of("town.tower.bell").at();

			for (int i = 0; i < hour - 12; i++) {
				s.after(20 + i * 34, () -> s.sound("voyage.bell", bell, 5.0F, 1.0F));
			}

			return;
		}

		// Past them at a run, a pot in his hand, and round the next corner.
		Actor pip = s.actor("pip");

		if (pip != null && s.talking("pip")) {
			return;
		}

		Vec3 me = s.pos();
		Where from = s.ways(Where.PLANET).loaded(me.x, me.z) ? Town.near(s, me, 13.0, 200.0F) : null;

		if (from == null || s.zone("in.").length() > 0) {
			return;
		}

		pip = s.cast("pip", from);
		pip.hold("bucket");
		Actor boy = pip;
		s.after(10, () -> s.overhear("pip", "m8.hour." + hour));

		for (int i = 0; i < 7; i++) {
			s.after(6 + i * 9, () -> s.sound("voyage.hammer", boy.pos(), 1.0F, 1.7F));
		}

		Where past = Town.near(s, me, 15.0, 20.0F);

		if (past != null) {
			s.walk(pip, past, 4.6, () -> s.dismiss("pip"));
		} else {
			s.after(120, () -> s.dismiss("pip"));
		}
	}

	// --- The stages --------------------------------------------------------------------------------------------------

	public static void stages(Quest quest) {
		quest.stage("ready")
				.goal(s -> Where.of("town.quay.lamp").at().add(0.0, 2.4, 0.0))
				.talk("sefa", "m8.list")
				.music("~vigil")
				.enter(s -> {
					board(s);
					s.set("m8.owed", TASKS.stream().anyMatch(task -> task.helped.test(s)));
					s.cast("sefa", Where.map(339.6, 86.0, 262.9, 90.0F)).hold("book");

					if (!s.has("m8.told")) {
						s.set("m8.told");
						s.after(160, () -> s.radio("sefa", "m8.ready.1"));
						s.after(330, () -> s.radio("sefa", "m8.ready.2"));
					}
				})
				.tick(s -> {
					if (s.near("town.quay.lamp", 7.0) && !s.has("tmp.m8.hail")) {
						s.set("tmp.m8.hail");

						// (Whatever the hour was: from here on it is that afternoon, and the fog lies at the foot of the slipway.)
						if (Math.abs(s.hour() - FROM) > 0.2 || Math.abs(s.tide() - LOW) > 0.1F) {
							s.fade(12, 14, 16, "");
							s.after(14, () -> {
								s.tideHold(LOW);
								s.hour(FROM);
								s.tideNow();
							});
						} else {
							s.tideHold(LOW);
						}

						s.after(34, () -> s.bark("sefa", "m8.ready.3"));
					} else if (s.has("tmp.m8.hail") && !s.near("town.quay.lamp", 48.0)) {
						// Gone again without a word: that afternoon can wait.
						s.unset("tmp.m8.hail");
						s.tideFree();
					}
				})
				.until("m8.list");

		Quest.Stage hub = quest.stage("afternoon")
				.at("town.quay")
				.goal(Afternoon::nearest)
				.choices(Afternoon::open)
				.words(s -> Integer.toString(left(s)))
				.hour(Double.NaN, true)
				.music("~vigil")
				.enter(Afternoon::begin)
				.tick(Afternoon::tick)
				.talk("sefa", s -> over(s) ? "m8.sefa.over" : "m8.sefa.board");

		for (Task task : TASKS) {
			hub.part(task.id, s -> finished(s, task), s -> finished(s, task) || !over(s));
			hub.talk(task.who, s -> finished(s, task) ? "m8.done." + task.id : over(s) ? null : "m8." + task.id);
		}

		hub.part("dark", s -> false, Afternoon::over);
		Crew.talks(hub);

		// (Not in turn: each is begun by a word, and leads back.)
		Lamplighter.stages(quest);
		Barricade.stages(quest);
		Moorings.stages(quest);
		Beds.stages(quest);
		Tarn.stages(quest);
		Denn.stages(quest);
		Bellrope.stages(quest);
		Nets.stages(quest);
	}

	/** A stage of one of the things: the light, the fog, the town as far as it is by now, and back to the board at its end. */
	static Quest.Stage at(Quest quest, String id, Task task) {
		return quest.stage(id)
				.hour(Double.NaN, true)
				.enter(s -> {
					s.forget(Night.PASSING);
					clock(s);
					creeps(s, task);
					Town.built(s);
				})
				.tick(Afternoon::calls)
				.tick(s -> {
					if (!id.equals("boats")) {
						Moorings.swim(s);
					}
				});
	}

	/** It is done: what it cost in light, and what the town has now. */
	static void done(VoyageSession s, String id) {
		Task task = task(id);

		if (!finished(s, task)) {
			s.set(task.done);
			s.add("c2.town", 1);
			s.add("m8.light", cost(s, task));
		}

		s.unset("m8.on." + id);
		s.sound("voyage.game_done", null, 0.8F, 1.0F);
		s.go(ID, "afternoon");
	}

	private static void begin(VoyageSession s) {
		s.forget(Night.PASSING);
		clock(s);
		Town.clear(s);
		Town.built(s);
		board(s);
		s.cast("sefa", Where.map(339.6, 86.0, 262.9, 90.0F)).hold("book");

		for (Task task : TASKS) {
			Actor who = stand(s, task);
			who.mark = finished(s, task) || over(s) ? 0 : 3;
		}

		if (!s.has("c2.nets")) {
			Town.thing(s, "m8.heap", "prop:net_heap", Where.map(292.8, 86.0, 301.8, 20.0F));
		}

		Crew.about(s);
	}

	/** Whoever asks for it is where they are to be found (not taken away from under the player's eyes). */
	private static Actor stand(VoyageSession s, Task task) {
		if (task.id.equals("gate") && !finished(s, task)) {
			// (He sits at his desk over a sheet of paper.)
			return s.cast(task.who, "upper.tarn.desk.seat").pose(Actor.Pose.SIT);
		}

		Actor who = s.actor(task.who);

		if (who != null && who.quest.equals(ID) && who.distance(task.at.at()) < 14.0 && who.pose == Actor.Pose.STAND && !s.restored()) {
			if (who.distance(task.at.at()) > 0.7 && !who.walking()) {
				s.walk(who, task.at, 1.6, null);
			}

			return who;
		}

		return s.cast(task.who, task.at);
	}

	static void board(VoyageSession s) {
		Actor board = s.cast("m8.board", "prop:slate_board", Where.map(340.2, 86.0, 260.9, 40.0F));
		board.attentive = false;
		board.talks = false;
	}

	/** All that can still be done, and where they are who ask for it. */
	private static Map<String, Vec3> open(VoyageSession s) {
		Map<String, Vec3> open = new LinkedHashMap<>();

		if (!over(s)) {
			for (Task task : TASKS) {
				if (!finished(s, task)) {
					open.put(task.id, task.at.at().add(0.0, 2.3, 0.0));
				}
			}
		}

		return open;
	}

	private static @Nullable Vec3 nearest(VoyageSession s) {
		if (over(s)) {
			return Where.of("town.quay.lamp").at().add(0.0, 2.4, 0.0);
		}

		Vec3 best = null;

		for (Task task : TASKS) {
			if (!finished(s, task)) {
				Vec3 at = task.at.at().add(0.0, 2.3, 0.0);

				if (best == null || s.pos().distanceToSqr(at) < s.pos().distanceToSqr(best)) {
					best = at;
				}
			}
		}

		return best;
	}

	private static void tick(VoyageSession s) {
		calls(s);
		Moorings.swim(s);

		if (over(s) && !s.has("tmp.m8.dark")) {
			s.set("tmp.m8.dark");
			s.after(70, () -> s.radio("sefa", "m8.dark"));
		}

		if (s.talking()) {
			return;
		}

		if (over(s) && s.near("town.quay.lamp", 9.0)) {
			// (The things themselves lie between this and dusk in the row of stages.)
			s.go(ID, "dusk");
			return;
		}

		for (Task task : TASKS) {
			if (s.has("m8.on." + task.id) && !finished(s, task)) {
				s.go(ID, task.id);
				return;
			}
		}
	}
}
