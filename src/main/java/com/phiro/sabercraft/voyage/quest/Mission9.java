package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Healing;
import com.phiro.sabercraft.voyage.fight.Warden;
import com.phiro.sabercraft.voyage.quest.m9.Dusk;
import com.phiro.sabercraft.voyage.quest.m9.DuskFilms;
import com.phiro.sabercraft.voyage.quest.m9.Keeper;
import com.phiro.sabercraft.voyage.quest.m9.Nodes;
import com.phiro.sabercraft.voyage.quest.m9.Out;
import com.phiro.sabercraft.voyage.quest.m9.Tea;
import com.phiro.sabercraft.voyage.quest.m9.Wards;
import com.phiro.sabercraft.voyage.quest.m9.WaysIn;

/** Phase 34: the ninth mission: a plan at three in the morning, one of four ways in, a house, its keeper, a talk, the way out. */
public final class Mission9 {
	public static final String ID = Dusk.ID;

	private Mission9() {
	}

	public static Quest quest() {
		WaysIn.hooks();
		Wards.hooks();
		Quest quest = Quest.main(9, ID).reward(s -> {
			s.give(120);
			s.resonance(3);
		});

		quest.stage("plan")
				.at("town.harbour.guest")
				.goal(s -> {
					Actor next = s.has("m9.plan") ? asks(s) : s.actor("kestrel");
					return next == null ? null : next.pos().add(0.0, 2.3, 0.0);
				})
				.words(s -> s.has("m9.plan") ? "choose" : null)
				.hour(3.0)
				.music("~grave,vigil")
				.enter(Mission9::office)
				.talk("kestrel", s -> s.has("m9.plan") ? "m9.kestrel" : "m9.plan")
				.talk("sefa", "m9.sefa")
				.talk("mira", "m9.mira")
				.talk("elin", "m9.elin")
				.talk("wenna", "m9.wenna")
				.talk("rorrak", s -> s.has("m9.plan") ? "m9.rorrak" : null)
				.talk("tamsin", s -> s.has("m9.plan") ? "m9.tamsin" : null)
				.talk("hale", s -> s.has("m9.plan") ? "m9.hale" : null)
				.use("m9.drawing", Mission9::drawing)
				.part("kestrel", "c2.mate.kestrel")
				.part("rorrak", "c2.mate.rorrak")
				.part("tamsin", "c2.mate.tamsin")
				.part("hale", "c2.mate.hale")
				.until(s -> Dusk.MATES.stream().anyMatch(key -> s.has("c2.mate." + key)) && !s.talking());

		quest.stage("go")
				.at("town.harbour.door")
				.goal("@dax")
				.music("~vigil")
				.enter(Mission9::office)
				.enter(s -> {
					String mate = Dusk.mate(s);
					Actor along = s.actor(mate);

					if (s.restored()) {
						along.at(Where.map(314.6, 80.0, 231.0, 90.0F));
					}

					along.pose(Actor.Pose.STAND).act("").hold("");
					s.walk(along, Where.map(314.6, 80.0, 231.0, 90.0F), 2.2, null);
				})
				.talk("dax", "m9.dax")
				.talk("kestrel", "m9.kestrel")
				.talk("rorrak", "m9.rorrak")
				.talk("tamsin", "m9.tamsin")
				.talk("hale", "m9.hale")
				.talk("sefa", "m9.sefa")
				.talk("mira", "m9.mira")
				.talk("elin", "m9.elin")
				.talk("wenna", "m9.wenna")
				.use("m9.drawing", Mission9::drawing)
				.until(s -> s.has("m9.go") && !s.talking());

		quest.stage("flight")
				.at(WaysIn::start)
				.silent()
				.held()
				.hour(3.6, true)
				.enter(s -> s.film(DuskFilms.flown(s), x -> x.go(ID, WaysIn.stage(x))));

		WaysIn.stages(quest);
		Wards.stages(quest);
		Nodes.stages(quest);
		Wards.cell(quest);
		hall(quest);
		Tea.stages(quest);
		Out.stages(quest);

		quest.stage("out")
				.at("falcon.outside")
				.held()
				.hour(5.1, true)
				.enter(Mission9::aboard)
				.enter(s -> s.film(s.has("c2.thorne.open") ? "m9.out.open" : "m9.out.seal", VoyageSession::next))
				.silent();

		return quest;
	}

	/** The nearest of those who could come along and have not been heard yet. */
	private static Actor asks(VoyageSession s) {
		return Dusk.MATES.stream().filter(key -> Dusk.here(s, key) && !s.has("m9.heard." + key)).map(s::actor).filter(java.util.Objects::nonNull)
				.min(java.util.Comparator.comparingDouble(actor -> actor.distance(s.pos()))).orElse(null);
	}

	/** The harbour office and the quay at three in the morning: whoever is still there. */
	private static void office(VoyageSession s) {
		s.showNow("town.office.plan", true);
		s.cast("kestrel", Where.map(322.9, 86.0, 253.2, 0.0F)).hold("spoon").act("think");
		s.cast("sefa", "town.harbour.desk.seat").pose(Actor.Pose.SIT).act("write");
		s.cast("mira", Where.map(322.3, 86.0, 255.3, -90.0F)).act("crossed");
		s.cast("dax", Where.map(314.8, 80.0, 226.0, -90.0F)).act("repair");

		if (s.has("c2.barricades")) {
			// (Where he used to sit there is a barricade now; he sits before it, his back against it.)
			s.cast("rorrak", Where.map(325.45, 86.0, 261.6, -90.0F)).pose(Actor.Pose.GROUND).act("think");
		} else {
			s.cast("rorrak", Where.map(324.75, 86.0, 262.4, -90.0F)).pose(Actor.Pose.SIT).act("think");
		}

		s.cast("m31", Where.map(328.4, 86.0, 262.8, 170.0F));

		if (Dusk.here(s, "tamsin")) {
			s.cast("tamsin", Where.map(333.4, 86.0, 262.6, -160.0F)).act("count");
		}

		if (Dusk.here(s, "hale")) {
			s.cast("hale", "town.quay.bench.seat").pose(Actor.Pose.SIT);
		}

		if (s.has("c2.taken.wenna")) {
			s.cast("elin", Where.map(342.05, 86.0, 266.5, 90.0F)).pose(Actor.Pose.SIT).act("count");
		} else {
			s.cast("wenna", Where.map(347.6, 86.0, 266.0, -90.0F)).act("listen");
		}

		if (!s.has("m9.drawing")) {
			// (Pinned to the notice board, between the papers.)
			s.cast("m9.sheet", "prop:found_drawing", Where.map(319.39, 87.02, 259.32, 20.0F));
			s.spot("m9.drawing", new Vec3(319.37, 87.05, 259.42)).text("m9.drawing").radius(0.6F);
		}
	}

	private static void drawing(VoyageSession s) {
		s.talk("m9.sketch", () -> {
			s.set("m9.drawing");
			s.unspot("m9.drawing");
			s.dismiss("m9.sheet");
			s.sound("voyage.ui_note");
		});
	}

	// --- The hall ------------------------------------------------------------------------------------

	private static void hall(Quest quest) {
		quest.stage("hall")
				.brief()
				.at("dusk.hall.3")
				.goal(s -> Where.of(s.pos().y < 139.0 ? "dusk.low.3" : "dusk.hall.4").at().add(0.0, 1.6, 0.0))
				.held()
				.hour(4.4, true)
				.music("music.voyage_omen")
				.enter(s -> {
					Dusk.opened(s, 5, 6, 7, 8, 9);
					Dusk.shut(s, 3);
					Dusk.shut(s, 4);
					Dusk.follow(s, false);
					Dusk.alarm(s);

					for (int n = 1; n <= 4; n++) {
						s.show("dusk.anchor." + n + ".cut", false);
					}

					Healing.place(s, "m9.hall", Where.of("dusk.hall.4"));

					if (s.has("c2.hale.found")) {
						Actor hale = s.cast("hale", "dusk.low.3");
						hale.look = "hale:plain";
						s.walk(hale, Where.of("dusk.low.1"), 1.4, () -> s.gone("hale"));
					} else if (s.has("c2.stroud.free")) {
						Actor stroud = s.cast("stroud", "dusk.low.3");
						stroud.hold("");
						s.walk(stroud, Where.of("dusk.low.1"), 1.8, () -> s.gone("stroud"));
					}
				})
				.until(s -> s.near("dusk.hall.4", 3.6));

		quest.stage("keeper")
				.at("dusk.warden.in")
				.held()
				.hour(4.4, true)
				.music("music.voyage_omen")
				.enter(s -> {
					Dusk.opened(s, 5, 6, 7, 8, 9);
					s.show("dusk.door.4", true);
					s.show("dusk.door.3", false);
					Companions.stay(s, Dusk.mate(s), Where.of("dusk.hall.4"));
					Actor warden = s.cast("warden", "warden", Where.of("dusk.warden.middle"));
					warden.attentive = false;
				})
				.film("m9.keeper");

		quest.stage("warden")
				.at("dusk.warden.in")
				.held()
				.armed()
				.hour(4.4, true)
				.enter(s -> {
					arena(s);
					Warden warden = warden(s);

					for (int i = 1; i <= 4; i++) {
						int n = i;
						warden.anchor(Where.of("dusk.anchor." + n), x -> x.show("dusk.anchor." + n + ".cut", true));
					}

					warden.turn(3, x -> x.go(ID, "cage"));
					warden.begin(s, "who.warden");
					s.after(20, () -> Dusk.voice(s, "hall"));
					s.after(130, () -> Dusk.say(s, "hall"));
				});

		// (Its cage comes down round both: whoever was elsewhere in the hall is in it all the same.)
		quest.stage("cage")
				.at(s -> DuskFilms.CAGED)
				.held()
				.armed()
				.hour(4.5, true)
				.enter(s -> {
					arena(s);

					for (int n = 1; n <= 4; n++) {
						s.show("dusk.anchor." + n + ".cut", true);
					}

					if (s.restored()) {
						caged(s);
					} else {
						// (It holds still until the picture is black.)
						if (s.actor("warden") instanceof Actor keeper && keeper.brain instanceof Warden warden) {
							warden.halt();
							warden.arena(Where.of("dusk.warden.middle").at(), 14.6);
						}

						s.film("m9.cage", Mission9::caged);
					}
				});
	}

	private static void caged(VoyageSession s) {
		Keeper.shut(s);
		Warden warden = warden(s);
		warden.from(3);
		warden.beaten(VoyageSession::next);
		warden.begin(s, "who.warden");
	}

	private static void arena(VoyageSession s) {
		Keeper.open(s);
		Dusk.opened(s, 5, 6, 7, 8, 9);
		s.show("dusk.door.3", false);
		s.show("dusk.door.4", false);
	}

	private static Warden warden(VoyageSession s) {
		// (Where the film before it has left it: on its rail, or on the floor.)
		Actor before = s.restored() ? null : s.actor("warden");
		Warden warden = new Warden(s, s.cast("warden", "warden", before == null || before.hidden ? Where.of("dusk.warden.middle") : before.where()));
		warden.rail(11.5, 10.5).cage(4.6);
		warden.arena(Where.of("dusk.warden.middle").at(), 14.6);
		return warden;
	}

	private static void aboard(VoyageSession s) {
		// (On their way up the ramp.)
		s.cast(Dusk.mate(s), Where.map(Out.RAMP_X + 1.4, 140.59, Out.RAMP_Z - 0.6, -90.0F)).close("m9.falcon");
		s.cast("corin", Where.map(Out.RAMP_X + 2.4, 141.02, Out.RAMP_Z + 0.5, -90.0F)).close("m9.falcon");
		Actor falcon = s.cast("m9.falcon", "falcon", Out.PAD);
		falcon.state = 1;
	}

	public static List<Film> films() {
		return DuskFilms.all();
	}
}
