package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m7.Cove7;
import com.phiro.sabercraft.voyage.quest.m7.Films7;
import com.phiro.sabercraft.voyage.quest.m7.Harbour7;
import com.phiro.sabercraft.voyage.quest.m7.LastHour;
import com.phiro.sabercraft.voyage.quest.m7.Morning;
import com.phiro.sabercraft.voyage.quest.m7.Sortie;
import com.phiro.sabercraft.voyage.quest.m7.Wheelhouse;

/** Phase 34: the seventh mission: a morning that begins with a sheet of paper and ends at noon. */
public final class Mission7 {
	public static final String ID = "m7";
	private static final Where COVE = Where.of("cove.path.foot");

	/** On Juna's workbench: under the spanner, and in front of the machine. */
	private static final Where NOTE = Where.map(308.53, 86.922, 256.6, -90.0F);
	private static final Where BIG = Where.map(308.7, 86.92, 255.84, -90.0F);
	private static final Where SHINY = Where.map(308.76, 86.92, 256.27, -90.0F);

	private Mission7() {
	}

	public static Quest quest() {
		Morning.hooks();
		Quest quest = Quest.main(7, ID).reward(s -> {
			s.give(120);
			s.resonance(3);
			s.set("c2.xwing");
		});

		// --- Aboard ------------------------------------------------------------------------------------------------------

		quest.stage("wake")
				.at("falcon:bunk")
				.goal("@mira")
				.hour(5.2)
				.music("none")
				.enter(s -> {
					Morning.asleep(s);
					Morning.looks(s);

					if (!s.has("m7.began")) {
						s.set("m7.began");
						s.tp(Where.of("falcon:bunk"));
						s.fade(0, 44, 26, "m7.next");
					}
				})
				.talk("mira", "m7.mira")
				.until(s -> s.has("m7.almost") && !s.talking());

		quest.stage("order").empty().held().hour(5.6, true).film("m7.order");

		quest.stage("hold")
				.at(s -> Morning.among())
				.held()
				.hour(5.6, true)
				.music("music.voyage_grave")
				.enter(s -> {
					Morning.awake(s);
					s.after(s.restored() ? 30 : 8, () -> s.talk("m7.hold", s::next, "mira", "dax", "kestrel", "rorrak", "elin", "hale", "tamsin"));
				});

		// --- In town -----------------------------------------------------------------------------------------------------

		town(quest.stage("town")
				.at("falcon.outside")
				.goal(s -> s.has("m7.sefa") ? Where.of("town.workshop.bench").at().add(0.0, 1.0, 0.0) : Harbour7.SEFA.at().add(0.0, 1.0, 0.0))
				.hour(6.2)
				.part("sefa", "m7.sefa")
				.part("coil", "m7.coil")
				.until(s -> s.has("m7.sefa") && s.has("m7.coil") && !s.talking()));

		town(quest.stage("way")
				.at("town.workshop.door")
				.goal(s -> COVE.at().add(0.0, 1.0, 0.0))
				.part("tilde", s -> s.has("m7.tilde.aboard") || s.has("m7.tilde.stayed"))
				.part("mira", "m7.mira.ok")
				.until(s -> cove(s) && !s.talking()))
				.leave(s -> s.set("m7.tilde.stayed", !s.has("m7.tilde.aboard")));

		// --- Under the cloth ----------------------------------------------------------------------------------------------

		quest.stage("cove")
				.at("cove.path.foot")
				.goal("@juna")
				.held()
				.hour(7.0, true)
				.music("~vigil")
				.enter(s -> Cove7.enter(s, true))
				.talk("juna", "m7.juna")
				.talk("kesh", "m7.kesh")
				.talk("rorrak", "m7.rorrak")
				.until(s -> s.has("m7.out") && !s.talking());

		quest.stage("cloth").empty().held().hour(7.0, true).film("m7.cloth");

		quest.stage("coil")
				.at(s -> Where.map(83.6, 77.0, 463.4, 150.0F))
				.goal(s -> s.has("m7.sheet") ? Cove7.left() : null)
				.held()
				.hour(7.1, true)
				.music("~vigil")
				.enter(s -> {
					Cove7.coil(s);

					if (!s.has("m7.sheet")) {
						s.after(20, () -> s.talk("m7.juna.coil", "juna", "kesh"));
					}
				})
				.talk("juna", s -> s.has("m7.sheet") ? "m7.juna.fit" : "m7.juna.coil")
				.talk("kesh", "m7.kesh")
				.talk("rorrak", "m7.rorrak");

		quest.stage("tune")
				.at(s -> Where.map(83.6, 77.0, 463.4, 150.0F))
				.held()
				.hour(7.2, true)
				.music("none")
				.enter(Cove7::tune)
				.tick(Cove7::tunes);

		quest.stage("board")
				.at(s -> Where.map(83.0, 77.0, 460.4, 160.0F))
				.held()
				.hour(7.3, true)
				.music("none")
				.enter(s -> Cove7.ready(s, () -> {
					s.fade(8, 12, 10, "");
					s.after(9, s::next);
				}))
				.tick(Cove7::hums)
				.talk("juna", "m7.juna.board")
				.talk("kesh", "m7.kesh")
				.talk("rorrak", "m7.rorrak");

		// --- Up ------------------------------------------------------------------------------------------------------------

		quest.stage("start")
				.at("cove.pad")
				.held()
				.hour(7.3, true)
				.music("music.voyage_space")
				.enter(Sortie::cave)
				.tick(Sortie::tick);

		quest.stage("off").empty().silent().held().hour(6.9, true).tide(0.35F).enter(s -> s.film("m7.off", x -> x.film("m7.boats", y -> y.film("m7.rise", VoyageSession::next))));

		quest.stage("sortie")
				.at("cove.pad")
				.held()
				.hour(8.4, true)
				.music("music.voyage_space")
				.enter(Sortie::sky)
				.tick(Sortie::tick);

		// --- Somebody very large ----------------------------------------------------------------------------------------------

		quest.stage("tall").empty().silent().held().hour(10.4, true).film("m7.tall");

		quest.stage("vane")
				.at(s -> Where.space(0.0, 122.5, 0.2, 0.0F))
				.held()
				.empty()
				.hour(10.6, true)
				.music("none")
				.enter(Wheelhouse::enter)
				.tick(Wheelhouse::tick)
				.leave(Wheelhouse::leave);

		// --- A voice, and an hour -----------------------------------------------------------------------------------------------

		quest.stage("voice").empty().held().hour(11.0, true).tide(0.3F).film("m7.voice");

		quest.stage("hour")
				.at(s -> LastHour.out())
				.goal(s -> Harbour7.bench().at().add(0.0, 1.0, 0.0))
				.held()
				.hour(11.2, true)
				.tide(0.3F)
				.music("~grave,vigil")
				.enter(LastHour::enter)
				.leave(Sit::up)
				.talk("juna", s -> s.has("m7.back") ? "m7.juna.after" : "m7.back")
				.talk("dax", "m7.dax.after")
				.talk("kesh", "m7.kesh.after")
				.talk("mira", "m7.mira.after")
				.talk("sefa", "m7.sefa.after")
				.talk("kestrel", "m7.kestrel.after")
				.talk("elin", "m7.elin.after")
				.talk("hale", "m7.hale.after")
				.talk("wenna", "m7.wenna.after")
				.talk("tamsin", "m7.tamsin.after")
				.talk("m7.tilde", "m7.tilde.after")
				.part("bench", s -> false);

		quest.stage("noon").empty().silent().held().hour(12.0, true).tide(0.3F).enter(s -> Films7.twelve(s, VoyageSession::next)).leave(s -> s.fogAt(Double.NaN));

		return quest;
	}

	/** What goes on in town while the boats fill: the same whether one still looks for something or is on the way. */
	private static Quest.Stage town(Quest.Stage stage) {
		return stage
				.music("~vigil")
				.enter(s -> {
					Harbour7.enter(s);
					bench(s);
				})
				.tick(Harbour7::tick)
				.talk("sefa", s -> s.has("m7.sefa") ? "m7.sefa.wait" : "m7.sefa")
				.talk("dax", s -> s.has("m7.dax") ? "m7.dax.wait" : "m7.dax.town")
				.talk("mira", s -> s.has("m7.mira.ok") ? "m7.mira.wait" : "m7.mira.town")
				.talk("m7.tilde", s -> s.has("m7.tilde.aboard") ? null : s.has("m7.tilde.stayed") ? "m7.tilde.after" : "m7.tilde");
	}

	/** On Juna's workbench: a note, a coil and a prettier one. */
	private static void bench(VoyageSession s) {
		// (What there is to read and to take lies there to be seen: the note under the spanner at the left end, the coils in front.)
		s.cast("m7.paper", "prop:bench_note", NOTE);
		s.cast("m7.shiny", "prop:coil_shiny", SHINY);

		if (!s.has("m7.coil")) {
			s.cast("m7.big", "prop:coil_big", BIG);
		}

		if (s.has("m7.coil")) {
			if (!s.has("m7.on.way")) {
				s.set("m7.on.way");
				s.after(60, () -> s.radio("kestrel", "m7.way.1"));
				s.after(700, () -> s.radio("dax", "m7.way.2"));
			}

			return;
		}

		// (With their place: the player is still aboard when this stage begins.)

		if (!s.has("m7.note")) {
			s.spot("m7.note", NOTE.step(0.0, 0.08, 0.0)).text("m7.note").radius(0.5F).then(x -> x.talk("m7.note", () -> {
				x.set("m7.note");
				x.unspot("m7.note");
				bench(x);
			}));
			return;
		}

		s.spot("m7.coil", BIG.step(0.0, 0.1, 0.0)).text("m7.coil").radius(0.26F).hold(6).then(x -> {
			x.dismiss("m7.big");
			x.unspot("m7.coil");
			x.unspot("m7.pretty");
			x.item("m7.coil");
			x.set("m7.coil");
		});
		s.spot("m7.pretty", SHINY.step(0.0, 0.06, 0.0)).text("m7.pretty").radius(0.22F).then(x -> {
			x.unspot("m7.pretty");
			x.bark("me", "m7.pretty");
		});
	}

	private static boolean cove(VoyageSession s) {
		return s.on(Where.PLANET) && s.pos().y < 96.0 && s.pos().y > 60.0 && s.near(Where.of("cove.pad").at().add(-8.0, 0.0, -6.0), 26.0);
	}

	public static List<Film> films() {
		return Films7.all();
	}
}
