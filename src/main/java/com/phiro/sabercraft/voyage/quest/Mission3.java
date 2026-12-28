package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Games;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m3.Bridge;
import com.phiro.sabercraft.voyage.quest.m3.Films3;
import com.phiro.sabercraft.voyage.quest.m3.Ridge;
import com.phiro.sabercraft.voyage.quest.m3.Seats;
import com.phiro.sabercraft.voyage.quest.m3.Traces;

/**
 * Phase 34: the third mission: a great wreck that keeps what happened ({@link Traces}, the board, the echo in {@link Seats}), a ride after somebody who
 * watched ({@link Ridge}), and the end of a bridge ({@link Bridge}).
 */
public final class Mission3 {
	public static final String ID = "m3";

	private Mission3() {
	}

	public static Quest quest() {
		Traces.init();
		Bridge.init();
		Quest quest = Quest.main(3, ID).tidy().reward(s -> {
			s.give(120);
			s.resonance(3);
		});

		quest.stage("ready")
				.goal("travel.wreck")
				.enter(s -> {
					if (!s.has("m3.ready.told")) {
						s.set("m3.ready.told");
						s.after(120, () -> s.radio("dax", "m3.ready.dax"));
						s.after(270, () -> s.radio("dax", "m3.ready.dax.2"));

						if (Traces.aboard(s)) {
							s.after(400, () -> s.radio("tamsin", "m3.ready.tamsin"));
						}
					}
				})
				.until(s -> s.near("travel.wreck", 26.0) || s.zone("area.").startsWith("area.wreck"));

		quest.stage("arrive")
				.at("travel.wreck")
				.silent().held()
				.hour(10.0, true).weather(0.0F)
				.enter(s -> s.film(Traces.aboard(s) ? "m3.arrive.tamsin" : "m3.arrive.alone", VoyageSession::next));

		// Five places, a trace in each. Where they are stands on the screen; what they are one finds oneself.
		Quest.Stage search = quest.stage("search")
				.at("travel.wreck")
				.held()
				.hour(11.0, true).weather(0.0F)
				.music("music.voyage_flats")
				.goal(Traces::marker)
				.words(s -> Traces.enough(s) ? "enough" : "look")
				.enter(s -> {
					Traces.lies(s);

					if (!s.has("m3.search.told")) {
						s.set("m3.search.told");
						s.after(50, () -> s.radio("kestrel", "m3.search.k"));
						s.after(190, () -> s.radio("kestrel", "m3.search.k.2"));
					}

					if (Traces.aboard(s) && !s.has("m3.tamsin.along")) {
						s.cast("tamsin", Ridge.ground(381.6, 545.4, -20.0)).act("hips").talk("m3.tamsin.along");
					} else if (Traces.aboard(s) || s.has("m3.tamsin.met")) {
						if (s.restored() || s.actor("tamsin") == null) {
							Traces.roof(s);
						}
					}
				})
				.tick(s -> {
					Traces.look(s);

					if (s.has("m3.tamsin.along") || s.has("m3.tamsin.met")) {
						Traces.climbs(s);
					} else if (!Traces.aboard(s) && Traces.count(s) >= 3 && !s.talking() && !s.timer("m3.above") && s.age() > 60) {
						s.timer("m3.above", 10);

						if (Traces.above(s) || Traces.enough(s) && Traces.behind(s)) {
							s.go(ID, "tamsin");
						}
					}
				})
				.until(s -> {
					if (Traces.enough(s) && (Traces.aboard(s) || s.has("m3.tamsin.met"))) {
						// (Not the next one in the row: that is where somebody else turns up.)
						s.go(ID, "board");
					}

					return false;
				});

		for (String place : Traces.places()) {
			search.part(place, s -> Traces.done(s, place), s -> !Traces.enough(s));
		}

		// (Only if nobody opened her door, back then.)
		quest.stage("tamsin")
				.at(s -> Ridge.ground(420.0, 578.0, 57.0))
				.held()
				.hour(11.0, true).weather(0.0F)
				.music("none")
				.goal(s -> null)
				.enter(s -> {
					if (s.restored() || s.actor("tamsin") == null) {
						s.unset("m3.tamsin.level");
						Traces.waits(s);
					}

					s.sound("blaster.empty", s.actor("tamsin").pos(), 1.4F, 1.2F);
					s.after(24, () -> s.talk("m3.tamsin", "tamsin"));
				})
				.talk("tamsin", "m3.tamsin")
				.tick(s -> {
					if (s.has("m3.tamsin.met") && !s.talking()) {
						s.go(ID, "search");
					} else if (!s.talking() && s.age() > 60 && s.every("tmp.asks", 60) && s.actor("tamsin").distance(s.pos()) < 20.0) {
						// (Cut short by something: she is not done with whoever stands there.)
						s.talk("m3.tamsin", "tamsin");
					}
				})
				.until(s -> false);

		quest.stage("board")
				.at("wreck.door")
				.held()
				.hour(12.5, true).weather(0.0F)
				.music("music.voyage_flats")
				.goal(s -> Seats.floor())
				.enter(s -> {
					Traces.lies(s);
					s.spot("m3.board", Seats.floor()).radius(1.5F).reach(4.0F);

					if (s.restored() || s.actor("tamsin") == null) {
						Traces.roof(s);
					}
				})
				.use("m3.board", s -> Games.open(s, "board", "wreck", 2, x -> x.after(30, x::next)))
				.tick(s -> {
					Traces.look(s);
					Traces.climbs(s);
				})
				.until(s -> false);

		quest.stage("echo")
				.at(s -> Seats.front())
				.held()
				.hour(13.0, true).weather(0.0F)
				.music("none")
				.goal(s -> Seats.floor())
				.enter(s -> {
					Traces.lies(s);
					Traces.roof(s);
					Seats.echo(s);
				})
				.until(s -> s.has("echo.m3.seats"));

		quest.stage("log")
				.at(s -> Seats.front())
				.held()
				.hour(13.5, true).weather(0.0F)
				.music("none")
				.enter(s -> {
					Traces.lies(s);
					Traces.roof(s);

					if (!s.restored()) {
						Finds.say(s, "m3.seats.me");
					}

					s.after(s.restored() ? 30 : 130, () -> s.talk("m3.log", "kestrel"));
				})
				.until("c2.wreck.log");

		quest.stage("glint")
				.at(s -> Seats.front())
				.held()
				.hour(15.5, true).weather(0.0F)
				.music("none")
				// (Whoever does not find it with the words alone is shown where after a while.)
				.goal(s -> s.age() > 560 ? Ridge.eyes() : null)
				.enter(s -> {
					Traces.roof(s);
					Ridge.lies(s);
					s.after(70, () -> s.radio("tamsin", "m3.glint.t"));
					s.after(260, () -> s.radio("tamsin", "m3.glint.2"));
				})
				.tick(s -> {
					if (s.age() > 80) {
						Ridge.flashes(s);
					}

					// (Whoever comes too near is seen as well.)
					if (!s.has("tmp.gone") && (s.has("tmp.caught") || s.near("wreck.ridge", 26.0) || s.age() > 1900)) {
						s.set("tmp.gone");
						s.film("m3.glint", VoyageSession::next);
					}
				})
				.until(s -> false);

		quest.stage("chase")
				.at("chase.m3.0")
				.held()
				.hour(16.5, true).weather(0.0F)
				.goal("@hale")
				.enter(Ridge::chase)
				.tick(Ridge::riding)
				.until(s -> false);

		quest.stage("bridge")
				.at(s -> Bridge.COMES)
				.silent().held()
				.hour(17.4, true).weather(0.0F)
				.enter(s -> {
					Vehicles.off(s);
					s.film("m3.bridge", VoyageSession::next);
				});

		quest.stage("hale")
				.at(s -> Bridge.COMES)
				.held()
				.hour(17.6, true).weather(0.0F)
				.music("none")
				.goal("@hale")
				.enter(s -> {
					Bridge.sits(s);
					Fights.truce(s, 100000);
				})
				.talk("hale", "m3.hale")
				.until("m3.hale.done");

		quest.stage("legs")
				.at(s -> Bridge.COMES)
				.held()
				.hour(18.7, true).weather(0.0F)
				.music("music.voyage_hale")
				.enter(s -> {
					Fights.truce(s, 100000);

					if (s.has("m3.legs")) {
						Bridge.sits(s).hidden = !s.has("c2.hale.heard");
						Bridge.tamsin(s);
						s.after(s.restored() ? 30 : 76, () -> s.talk("m3.tamsin.end", () -> s.set("m3.tamsin.gone"), "tamsin"));
						return;
					}

					Bridge.legs(s);
					s.after(80, () -> s.talk(s.has("c2.hale.heard") ? "m3.legs.heard" : "m3.legs.cold", s.has("c2.hale.heard") ? new String[] {"hale"} : new String[0]));
				})
				.tick(s -> {
					if (s.has("m3.legs") && !s.talking() && !Traces.aboard(s) && !s.has("m3.tamsin.gone") && !s.has("tmp.comes") && s.has("tmp.sits")) {
						s.set("tmp.comes");
						s.unset("tmp.sits");
						Bridge.tamsin(s);
						s.after(76, () -> s.talk("m3.tamsin.end", () -> s.set("m3.tamsin.gone"), "tamsin"));
					}
				})
				.leave(s -> s.unset("tmp.sits"))
				.until(s -> s.has("m3.legs") && !s.talking() && (Traces.aboard(s) || s.has("m3.tamsin.gone")));

		return quest;
	}

	public static List<Film> films() {
		List<Film> films = Films3.all();
		films.forEach(Film::sheathed);
		return films;
	}
}
