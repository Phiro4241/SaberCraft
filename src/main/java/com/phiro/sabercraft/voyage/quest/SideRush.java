package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Pathfinder;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;
import com.phiro.sabercraft.voyage.quest.s4.Board;
import com.phiro.sabercraft.voyage.quest.s4.FilmsS4;
import com.phiro.sabercraft.voyage.quest.s4.Grid;
import com.phiro.sabercraft.voyage.quest.s4.Heat;
import com.phiro.sabercraft.voyage.quest.s4.Light;
import com.phiro.sabercraft.voyage.vehicle.Race;

/** Phase 34: a side quest: the races on the salt. */
public final class SideRush {
	public static final String ID = "s4";
	/** Where somebody waits for his half of the second race. */
	private static final Where ROCK = Where.map(548.6, 53.0, 313.4, 20.0F);

	private SideRush() {
	}

	public static Quest quest() {
		hooks();
		Quest quest = Quest.side(ID).reward(s -> {
			s.give(60);
			s.resonance(2);
		});

		// --- The first two: people, flags, somebody who takes bets ------------------------------------------------------------------------

		start(quest, "a");
		race(quest, "arace", "a");
		after(quest, "afin", "a", SideRush::first);
		start(quest, "b");
		race(quest, "brace", "b");
		after(quest, "bfin", "b", s -> "s4.b.after");

		// --- The third: at night, and somebody rides along who is not there -------------------------------------------------------------------

		quest.stage("c")
				.goal("wilds.race.c")
				.enter(s -> {
					Grid.begin(s);

					if (s.count("s4.bet") > 0) {
						// (Nobody takes bets on this one: what was put on it comes back.)
						s.give(s.count("s4.bet"));
						s.count("s4.bet", 0);
					}
				})
				.tick(s -> Grid.tick(s, "c", false))
				.talk("juna", s -> Grid.says(s, "juna", "s4.c.early"))
				.use("s4.board.c", s -> Finds.say(s, "s4.board.c"));

		quest.stage("cdusk")
				.at(s -> Grid.front("c"))
				.goal("@juna")
				.hour(21.6, true)
				.tide(0.0F)
				.weather(0.0F)
				.enter(s -> {
					Wildlife.quiet(s, true);
					Grid.begin(s);
					Grid.tick(s, "c", false);

					if (!s.restored()) {
						s.fade(0, 76, 30, "s4.dusk");
						s.tp(Grid.front("c"));
					}
				})
				.tick(s -> Grid.tick(s, "c", false))
				.talk("juna", "s4.c.juna")
				.use("s4.board.c", s -> Finds.say(s, "s4.board.c"));

		race(quest, "crace", "c");

		quest.stage("cfin")
				.at(s -> Grid.front("c"))
				.goal("@juna")
				.held()
				.hour(22.3, true)
				.tide(0.0F)
				.weather(0.0F)
				.enter(s -> {
					Wildlife.quiet(s, true);
					Grid.begin(s);
					back(s, "c");
					speaks(s, "s4.c.after");
				})
				.tick(s -> Grid.tick(s, "c", false))
				.talk("juna", "s4.c.again")
				.use("s4.board.c", s -> Finds.say(s, "s4.board.c"));

		// (Whoever sleeps on it finds her there again by day.)
		quest.stage("clater")
				.goal("wilds.race.c")
				.enter(Grid::begin)
				.tick(s -> Grid.tick(s, "c", false))
				.talk("juna", s -> Grid.says(s, "juna", "s4.c.again"))
				.use("s4.board.c", s -> Finds.say(s, "s4.board.c"));

		quest.stage("light")
				.at(s -> new Where(Where.PLANET, Light.way().at(0.0), Light.way().yaw(0.5)))
				.goal(s -> s.actor("s4.light") instanceof Actor light ? light.pos().add(0.0, 1.4, 0.0) : null)
				.held()
				.hour(22.6, true)
				.tide(0.0F)
				.weather(0.0F)
				.music("music.voyage_basin")
				.enter(s -> {
					Wildlife.quiet(s, true);
					s.set(Pathfinder.HUSH);
					Light.ride(s);
				})
				.tick(s -> {
					Light.follow(s);

					if (Light.arrived(s) && !s.has("tmp.s4.halt")) {
						s.set("tmp.s4.halt");
						s.bark("juna", "s4.l.6");
						s.after(46, () -> {
							s.fade(10, 8, 14, "");
							s.after(11, s::next);
						});
					}
				})
				.leave(s -> {
					Vehicles.with(s, null);
					Vehicles.lamp(s, true);
					Vehicles.off(s);
				});

		quest.stage("boats")
				.at(s -> Light.edge())
				.goal(s -> null)
				.held()
				.hour(22.8, true)
				.tide(0.0F)
				.weather(0.0F)
				.music("none")
				.enter(s -> {
					Wildlife.quiet(s, true);
					s.set(Pathfinder.HUSH);

					if (!s.restored()) {
						s.tp(Light.edge());
					}

					Light.boats(s);
				})
				.tick(Light::tick)
				.talk("juna", s -> s.has("s4.met.edge") ? "s4.boats.juna2" : "s4.boats.juna")
				.part("place", "s4.saw.place")
				.part("lamp", "s4.saw.lamp")
				.part("can", "s4.saw.can");

		quest.stage("tell")
				.at(s -> Where.map(719.0, Grid.ground(719.0, 692.4), 692.4, 80.0F))
				.goal("@juna")
				.held()
				.hour(23.0, true)
				.tide(0.0F)
				.weather(0.0F)
				.music("none")
				.enter(s -> {
					Wildlife.quiet(s, true);
					s.set(Pathfinder.HUSH);
					Light.waits(s);
				})
				.talk("juna", "s4.tell")
				.until("s4.told");

		// --- Pale wood ---------------------------------------------------------------------------------------------------------------------------------

		quest.stage("board")
				.at(s -> Board.stand())
				.goal("@juna")
				.held()
				.hour(6.4, true)
				.weather(0.0F)
				.music("music.voyage_basin")
				.enter(s -> {
					Board.people(s);
					s.unset(Pathfinder.HUSH);
					Runnable talk = () -> s.talk("s4.board", s::next, "juna", "kesh");

					if (s.has("s4.film.board")) {
						s.after(30, talk);
						return;
					}

					s.fade(0, 50, 20, "s4.morning");
					s.after(34, () -> s.film("s4.board", x -> {
						x.set("s4.film.board");
						talk.run();
					}));
				})
				.leave(s -> {
					if (!s.has("look.wilds.race.c")) {
						// (What stands on that board now is read with other words.)
						s.set("look.wilds.race.c");
						s.add("looks", 1);
					}

					s.set("paint.6");
					s.set("up.speeder.fin");
					s.toast("item", "toast.up.speeder.fin");
					s.toast("item", "toast.paint.6");
				});

		return quest;
	}

	public static List<Film> films() {
		return FilmsS4.all();
	}

	// --- Bits of it ---------------------------------------------------------------------------------------------------------------------------------------

	private static void hooks() {
		Hooks.on("s4.go", s -> s.go(ID, race(s)));
		Hooks.on("s4.bet10", s -> bet(s, 10));
		Hooks.on("s4.bet20", s -> bet(s, 20));
		Hooks.on("s4.bet40", s -> bet(s, 40));
		Hooks.on("s4.paint", s -> {
			s.set("paint.7");
			s.toast("item", "toast.paint.7");
		});
		Hooks.on("s4.leaves", s -> s.set("s4.told"));
	}

	/** Which race is meant at this stage. */
	private static String race(VoyageSession s) {
		return s.at("s4.a") || s.at("s4.afin") ? "arace" : s.at("s4.b") || s.at("s4.bfin") ? "brace" : "crace";
	}

	private static void bet(VoyageSession s, int credits) {
		s.give(-credits);
		s.count("s4.bet", credits);
	}

	private static String first(VoyageSession s) {
		return s.count("s4.place") <= 1 ? "s4.a.first" : s.count("s4.place") == 2 ? "s4.a.second" : "s4.a.third";
	}

	private static void start(Quest quest, String id) {
		quest.stage(id)
				.goal("wilds.race." + id)
				.enter(Grid::begin)
				.tick(s -> {
					Grid.tick(s, id, true);

					if (id.equals("b")) {
						other(s);
					}
				})
				.talk("juna", s -> Grid.says(s, "juna", id.equals("a") && s.has("s4.met") ? "s4.a.again" : "s4." + id + ".juna"))
				.talk("nilo", s -> Grid.says(s, "nilo", "s4.nilo"))
				.talk("kesh", s -> Grid.says(s, "kesh", s.has("s4.kesh." + id) ? "s4." + id + ".kesh2" : "s4." + id + ".kesh"))
				.talk("twin", s -> !id.equals("a") ? "s4.b.twin" : s.has("s4.ono") ? "s4.a.twin2" : "s4.a.twin")
				.talk("twin2", s -> s.has("s4.twin.seen") ? "s4.twin2.again" : "s4.twin2")
				.use("s4.board." + id, s -> Finds.say(s, "s4.board." + id));

		if (id.equals("b")) {
			quest.get("b").part("other", "s4.twin.seen");
		}
	}

	/** Behind a rock beside the second course sits somebody with an engine running. */
	private static void other(VoyageSession s) {
		boolean near = s.on(Where.PLANET) && s.pos().distanceTo(ROCK.at()) < 80.0;

		if (near && s.actor("twin2") == null) {
			Where at = Where.map(ROCK.at().x, Grid.ground(ROCK.at().x, ROCK.at().z), ROCK.at().z, ROCK.yaw());
			Actor craft = s.cast("s4.craft.twin2", "speeder:2", at.plus(2.2, 0.0, -0.6).facing(150.0F));
			craft.attentive = false;
			craft.solid = true;
			craft.radius = 0.8F;
			s.cast("twin2", "twin:2", at).named("who.twin2").act("eat").hold("bread");
			s.actor("twin2").talks = true;
		} else if (!near && s.actor("twin2") != null && s.pos().distanceTo(ROCK.at()) > 100.0) {
			s.dismiss("twin2");
			s.dismiss("s4.craft.twin2");
		}
	}

	/** A race: once with a look along the row, then at once. */
	private static void race(Quest quest, String stage, String id) {
		Quest.Stage race = quest.stage(stage)
				.at(s -> Grid.front(id))
				.held()
				.tide(0.0F)
				.weather(0.0F)
				.music("voyage_race")
				.enter(s -> {
					Wildlife.quiet(s, true);

					if (s.has("s4.film." + id)) {
						ride(s, id);
					} else {
						s.film("s4.row." + id, x -> {
							x.set("s4.film." + id);
							ride(x, id);
						});
					}
				})
				.leave(s -> Vehicles.lamp(s, true));

		if (id.equals("b")) {
			// (Towards evening, when the first lamps are lit.)
			race.hour(18.35, true);
		} else if (id.equals("c")) {
			race.hour(22.0, true);
		}
	}

	private static void ride(VoyageSession s, String id) {
		for (String key : List.of("s4.row.kesh", "s4.row.twin", "s4.row.juna", "s4.craft.kesh", "s4.craft.twin", "s4.craft.juna", "kesh", "twin", "juna")) {
			// (Those who ride or speak over the radio now do not stand about here as well, nor stroll home across the track.)
			if (s.actor(key) instanceof Actor actor) {
				s.remove(actor);
			}
		}

		Vehicles.race(s, Grid.course(id).laps(Heat.laps(id)), Heat.rivals(id), new Heat(id, false), result -> home(s, id, result));
	}

	private static void home(VoyageSession s, String id, Race.Result result) {
		s.count("s4.place", result.gaveUp() ? 3 : result.place());
		s.add("s4." + id + ".tries", 1);
		int bet = s.count("s4.bet");

		if (bet > 0) {
			s.count("s4.bet", 0);
			s.count("s4.won", result.place() == 1 && !result.gaveUp() ? bet * 2 : -1);
		}

		s.fade(9, 9, 16, "");
		s.after(10, () -> s.next(ID, id + "race"));
	}

	/** At the start again after a race: off the speeder, among the people. */
	private static void after(Quest quest, String stage, String id, java.util.function.Function<VoyageSession, String> talk) {
		quest.stage(stage)
				.at(s -> Grid.front(id))
				.goal(s -> s.actor("juna") instanceof Actor juna && juna.quest.equals(ID) ? juna.pos().add(0.0, 2.2, 0.0) : Where.of("wilds.race." + id).at())
				.enter(s -> {
					Grid.begin(s);
					back(s, id);
					speaks(s, talk.apply(s));

					if (s.count("s4.won") != 0) {
						int won = s.count("s4.won");
						s.count("s4.won", 0);

						if (won > 0) {
							s.give(won);
						}

						s.after(26, () -> s.bark("nilo", won > 0 ? "s4.nilo.pays" : "s4.nilo.keeps"));
					}
				})
				.tick(s -> Grid.tick(s, id, true))
				.talk("juna", s -> Grid.says(s, "juna", talk.apply(s)))
				.talk("nilo", s -> Grid.says(s, "nilo", "s4.nilo"))
				.use("s4.board." + id, s -> Finds.say(s, "s4.board." + id));
	}

	private static void back(VoyageSession s, String id) {
		if (Vehicles.riding(s)) {
			Vehicles.off(s);
			s.tp(Grid.front(id));
		}
	}

	private static void speaks(VoyageSession s, String talk) {
		s.after(s.restored() ? 40 : 60, () -> s.talk(talk, () -> {
		}, "juna"));
	}
}
