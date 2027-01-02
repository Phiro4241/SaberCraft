package com.phiro.sabercraft.voyage.quest;

import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;
import com.phiro.sabercraft.voyage.quest.s6.Boots;
import com.phiro.sabercraft.voyage.quest.s6.Buckets;
import com.phiro.sabercraft.voyage.quest.s6.FilmsS6;
import com.phiro.sabercraft.voyage.quest.s6.Tones;
import com.phiro.sabercraft.voyage.quest.s6.Tooth;

/**
 * Phase 34: a side quest: the four sheets on the broker's table, in any order. {@code s6.<a..d>.done}: that one is over; {@code .paid}: he has heard of it.
 */
public final class SideBounties {
	public static final String ID = "s6";
	private static final List<String> SHEETS = List.of("a", "b", "c", "d");
	private static final Vec3 HATCH = new Vec3(548.3, 60.4, 63.8);
	private static final Vec3 TANK = new Vec3(550.4, 59.4, 63.4);
	private static final Vec3 HELMET = new Vec3(542.0, 59.2, 61.0);
	private static final Where MORNING = Where.map(279.4, 86.0, 257.8, -80.0F);

	private SideBounties() {
	}

	public static @Nullable Quest quest() {
		hooks();
		Quest quest = Quest.side(ID).reward(s -> s.resonance(3));

		// --- The table ----------------------------------------------------------------------------------------------------------------------

		quest.stage("board")
				.goal("@hesk")
				.enter(s -> {
					s.cast("hesk", "town.market.hesk").act("read").hold("datapad");
					s.unset("tmp.s6.spoken");
				})
				.tick(s -> {
					if (s.every("s6.tidy", 40)) {
						tidy(s, 30.0);
					}

					// Whoever comes with something new is spoken to.
					if (!s.has("tmp.s6.spoken") && s.actor("hesk") instanceof Actor hesk && s.near(hesk.pos(), 6.0) && !s.talking() && !s.filming() && s.age() > 12) {
						String said = broker(s);
						s.set("tmp.s6.spoken");
						s.talk(said, () -> goesOn(s, said), "hesk");
					}
				})
				.talk("hesk", SideBounties::broker)
				.part("a", "s6.a.done")
				.part("b", "s6.b.done")
				.part("c", "s6.c.done")
				.part("d", "s6.d.done");

		fighter(quest);
		beast(quest);
		well(quest);
		informer(quest);
		return quest;
	}

	private static String broker(VoyageSession s) {
		for (String sheet : SHEETS) {
			if (s.has("s6." + sheet + ".done") && !s.has("s6." + sheet + ".paid")) {
				return "s6.pay." + sheet;
			}
		}

		return SHEETS.stream().allMatch(sheet -> s.has("s6." + sheet + ".paid")) ? "s6.fifth" : "s6.hesk";
	}

	/** Whoever takes a sheet goes for it now, whatever else there is to do. */
	private static void taken(VoyageSession s) {
		if (!s.restored()) {
			s.track(ID);
		}
	}

	/** After he has paid he shows what else he has. */
	private static void goesOn(VoyageSession s, String said) {
		if (s.at("s6.board") && !broker(s).equals(said)) {
			s.after(30, () -> s.unset("tmp.s6.spoken"));
		}
	}

	/** Everybody and everything of a hunt that is over goes home, as soon as one is far enough away. */
	private static void tidy(VoyageSession s, double off) {
		for (Actor actor : List.copyOf(s.actors())) {
			if (actor.quest.equals(ID) && !actor.key.equals("hesk") && !actor.walking() && !s.near(actor.pos(), off)) {
				s.dismiss(actor.key);
			}
		}
	}

	private static void over(VoyageSession s, String sheet) {
		s.set("s6." + sheet + ".done");
		s.go(ID, "board");
	}

	// --- a -------------------------------------------------------------------------------------------------------------------------------------

	private static void fighter(Quest quest) {
		quest.stage("crash")
				.goal("wilds.crash")
				.enter(s -> {
					taken(s);
					look(s, "hatch", HATCH, "s6.look", 1.0F, 4.6F);
					look(s, "tank", TANK, "s6.feel", 0.9F, 3.8F);
					look(s, "helmet", HELMET, "s6.helmet", 0.7F, 3.4F);
				})
				.tick(s -> {
					Boots.prints(s);

					if (s.has("s6.saw.hatch") && s.has("s6.saw.tank") && s.has("s6.helmet") && !s.timer("s6.reads")) {
						Finds.say(s, "s6.a.boots");
						s.next();
					}
				})
				.talk("hesk", "s6.other")
				.use("s6.crash.hatch", s -> saw(s, "hatch", "s6.saw.hatch"))
				.use("s6.crash.tank", s -> saw(s, "tank", "s6.saw.tank"))
				.use("s6.crash.helmet", s -> saw(s, "helmet", "s6.helmet"))
				.part("hatch", "s6.saw.hatch")
				.part("tank", "s6.saw.tank")
				.part("helmet", "s6.helmet");

		quest.stage("trail")
				.at("wilds.crash")
				.goal(s -> s.age() > 2400 || s.difficulty().ordinal() == 0 && s.age() > 900 ? Boots.ahead(s) : null)
				.tick(Boots::trail)
				.talk("hesk", "s6.other")
				.until(s -> s.on(Where.PLANET) && s.near(Boots.PAINTS.at(), 15.0));

		quest.stage("pilot")
				.at(s -> Where.map(434.4, 66.0, 27.0, 100.0F))
				.goal("@vesko")
				.enter(s -> Boots.vesko(s, Boots.PAINTS, "who.vesko.boots"))
				.talk("vesko", "s6.pilot");

		quest.stage("search")
				.at(s -> Where.map(433.0, 66.0, 26.6, -70.0F))
				.goal("@s6.scout")
				.held()
				.enter(s -> {
					if (s.done("m10") || s.has("s6.a.caught")) {
						s.set("s6.scouts.gone");
						return;
					}

					Boots.vesko(s, Boots.PAINTS, "who.vesko");
					s.after(30, () -> Boots.scouts(s));
				})
				.tick(s -> {
					Actor scout = s.actor("s6.scout");
					Boots.halt(s);

					if (s.has("s6.scouts.gone")) {
						if (!s.talking() && s.every("s6.over", 400)) {
							boolean none = scout == null;
							Boots.leave(s);
							s.after(none ? 5 : 120, () -> over(s, "a"));
						}
					} else if (s.has("s6.scouts.fight")) {
						if (scout != null && !s.talking()) {
							Boots.fight(s);
							s.set("tmp.s6.fought");
						} else if (s.has("tmp.s6.fought") && Fights.cleared(s, "s6.scouts") && s.every("s6.over", 400)) {
							s.after(40, () -> over(s, "a"));
						}
					} else if (scout != null && !scout.walking() && !s.talking() && s.near(scout.pos(), 7.0) && s.every("s6.scouts", 100)) {
						s.talk("s6.scouts", "s6.scout", "s6.scout2");
					}
				})
				.talk("vesko", "s6.pilot.again")
				.talk("s6.scout", "s6.scouts")
				.talk("s6.scout2", "s6.scouts");
	}

	private static void look(VoyageSession s, String what, Vec3 at, String text, float radius, float reach) {
		if (!s.has("s6.saw." + what) && !(what.equals("helmet") && s.has("s6.helmet"))) {
			double ground = Ground.at(at.x, at.z);
			s.spot("s6.crash." + what, new Vec3(at.x, Math.max(at.y, ground + 0.4), at.z)).text(text).radius(radius).reach(reach);
		}
	}

	private static void saw(VoyageSession s, String what, String flag) {
		s.set(flag);
		s.unspot("s6.crash." + what);
		s.timer("s6.reads", Film.reading("s6.a." + what) + 26);
		Finds.say(s, "s6.a." + what);

		if (what.equals("helmet")) {
			s.sound("voyage.ui_item");
		}
	}

	// --- b -------------------------------------------------------------------------------------------------------------------------------------

	private static void beast(Quest quest) {
		quest.stage("den")
				.goal("ribs.den.edge")
				.enter(SideBounties::taken)
				.talk("hesk", "s6.other")
				.until(s -> s.on(Where.PLANET) && s.near("ribs.den.edge", 7.0));

		quest.stage("tooth")
				.at("ribs.den.edge")
				.goal(s -> null)
				.words(s -> s.has("tmp.s6.torn") ? "torn" : null)
				.armed()
				.held()
				.hour(22.2, true)
				.tide(0.12F)
				.weather(0.0F)
				.music("none")
				.enter(s -> {
					Wildlife.quiet(s, true);

					if (s.has("s6.film.den")) {
						s.after(20, () -> Tooth.begins(s));
						return;
					}

					s.fade(0, 46, 16, "s6.dusk");
					s.tp(Where.of("ribs.den.edge"));
					s.after(40, () -> s.film("s6.den", x -> {
						x.set("s6.film.den");
						Kit.hands(x, true);
						Finds.say(x, "s6.b.edge");
						x.after(30, () -> Tooth.begins(x));
					}));
				})
				.tick(Tooth::tick);

		quest.stage("net")
				.at("ribs.den.edge")
				.goal(s -> s.actor("s6.net") instanceof Actor net ? net.pos().add(0.0, 0.8, 0.0) : null)
				.held()
				.hour(22.8, true)
				.tide(0.1F)
				.weather(0.0F)
				.enter(s -> {
					Wildlife.quiet(s, true);
					Tooth.after(s);
					s.spot("s6.net", s.actor("s6.net").pos().add(0.0, 0.4, 0.0)).text("s6.net").radius(1.1F).reach(3.6F).hold(14);
					s.spot("s6.nest", Where.of("ribs.den.hole").at().add(-0.3, 0.55, 2.7)).text("s6.look").radius(0.9F).reach(4.0F).secret();
				})
				.use("s6.nest", s -> {
					s.unspot("s6.nest");
					Finds.say(s, "s6.b.nest");
				})
				.use("s6.net", s -> {
					s.unspot("s6.net");
					s.dismiss("s6.net");
					s.sound("voyage.rope_creak", s.pos(), 0.8F, 0.9F);
					Finds.say(s, "s6.b.took");
					s.after(Film.reading("s6.b.took") + 20, () -> over(s, "b"));
				});
	}

	// --- c -------------------------------------------------------------------------------------------------------------------------------------

	private static void well(Quest quest) {
		quest.stage("well")
				.goal("town.well")
				.enter(s -> {
					taken(s);
					s.spot("s6.well", Where.of("town.well").at().add(0.0, 0.9, 0.0)).text("s6.look").radius(1.0F).reach(3.8F);
					s.spot("s6.wait", Where.of("town.well.seat").at().add(0.0, 0.5, 0.0)).text("s6.wait").radius(0.9F).reach(3.6F).hold(10);
				})
				.talk("hesk", "s6.other")
				.use("s6.well", s -> {
					s.set("s6.saw.well");
					s.unspot("s6.well");
					Finds.say(s, "s6.c.well");
				})
				.use("s6.wait", s -> {
					s.unspot("s6.wait");
					Finds.say(s, "s6.c.wait");
					s.after(40, () -> s.fade(14, 60, 20, "s6.night"));
					s.after(58, s::next);
				})
				.part("night", s -> false);

		quest.stage("bucket")
				.at(s -> Where.of("town.well.seat").step(0.0, 0.0, 0.9))
				.goal(s -> null)
				.held()
				.empty()
				.hour(23.0, true)
				.weather(0.0F)
				.music("none")
				.enter(s -> {
					// (The tables of the feast stand where this plays: they are in for the night.)
					if (s.has("w.town.festive")) {
						s.show("town.festive", false);
						s.set("s6.c.feast");
					}

					Buckets.begins(s);
					s.after(s.restored() ? 30 : 60, () -> Finds.say(s, "s6.c.first"));
				})
				.tick(Buckets::tick);

		quest.stage("shell")
				.at(s -> Buckets.BEFORE)
				.goal(s -> null)
				.held()
				.empty()
				.hour(23.2, true)
				.weather(0.0F)
				.music("none")
				.enter(s -> {
					s.fade(s.restored() ? 0 : 9, 6, 14, "");
					s.after(s.restored() ? 1 : 10, () -> {
						Buckets.scene(s);
						s.tp(Buckets.BEFORE);
					});
					s.after(44, () -> s.talk("s6.shell", s::next, "bexa", "nilo"));
				});

		quest.stage("dawn")
				.at(s -> MORNING)
				.silent()
				.held()
				.enter(s -> {
					s.after(20, () -> s.fade(14, 44, 20, "s6.morning"));
					s.after(36, () -> {
						s.hour(8.6);
						tidy(s, 0.0);

						if (s.has("s6.c.feast")) {
							s.unset("s6.c.feast");
							s.show("town.festive", true);
						}

						s.tp(MORNING);
						over(s, "c");
					});
				});
	}

	// --- d -------------------------------------------------------------------------------------------------------------------------------------

	private static void informer(Quest quest) {
		quest.stage("listen")
				.goal(Tones::mark)
				.enter(s -> {
					taken(s);
					if (!s.restored()) {
						s.after(60, () -> Finds.say(s, "s6.d.start"));
					}
				})
				.tick(Tones::listen)
				.talk("hesk", "s6.other");

		quest.stage("corner")
				.at("town.droidyard")
				.goal(s -> s.actor("s6.probe") instanceof Actor probe ? probe.pos().add(0.0, 1.1, 0.0) : null)
				.held()
				.enter(Tones::corner)
				.tick(Tones::cornered)
				.use("s6.pull", Tones::pulled);

		quest.stage("client")
				.goal("@denn")
				.enter(s -> s.cast("denn", s.done("m8") || s.has("c2.denn.free") ? Where.map(292.4, 86.0, 262.4, 60.0F) : Where.of("town.checkpoint.guard1")))
				.talk("denn", "s6.client")
				.leave(s -> {
					s.set("s6.d.done");
					s.dismiss("denn");
				});
	}

	private static void hooks() {
		Map<String, java.util.function.Consumer<VoyageSession>> all = Map.of(
				"s6.things", Buckets::things,
				"s6.in", Buckets::in,
				"s6.coins", s -> {
					s.give(8);
					s.sound("voyage.ui_coin");
				},
				"s6.sheet", s -> {
					s.item("s6.sheet");
					s.finish(ID);
				});

		all.forEach((name, then) -> {
			if (!Hooks.has(name)) {
				Hooks.on(name, s -> s.asQuest(ID, () -> then.accept(s)));
			}
		});
	}

	public static List<Film> films() {
		return FilmsS6.films();
	}
}
