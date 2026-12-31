package com.phiro.sabercraft.voyage.quest;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;
import com.phiro.sabercraft.voyage.quest.s5.Count;
import com.phiro.sabercraft.voyage.quest.s5.FilmsS5;
import com.phiro.sabercraft.voyage.quest.s5.Power;

/** Phase 34: a side quest: the signal. Nobody gives it; {@link com.phiro.sabercraft.voyage.quest.s5.Signal} begins it. */
public final class SideGauge {
	public static final String ID = "s5";
	private static final Vec3 CORE = new Vec3(172.5, 39.5, 623.9);
	private static final Vec3 TAPE = new Vec3(168.75, 39.3, 626.0);
	private static final Vec3 LEVEL = new Vec3(140.8, 53.0, 610.2);
	private static final Vec3 CUP = new Vec3(139.8, 52.3, 609.9);
	private static final Vec3 STONES = new Vec3(137.5, 52.7, 611.6);
	private static final Where BENCH = Where.map(164.6, 32.46, 635.0, 90.0F);
	private static final Vec3 CRYSTAL = new Vec3(164.7, 32.5, 634.0);
	/** What there is to look at in the dark: its spot, its words. */
	private static final Object[][] LOOKS = {{"chess", new Vec3(162.5, 44.9, 638.2)}, {"bed", new Vec3(161.9, 44.8, 627.2)}, {"desk", new Vec3(160.7, 44.9, 635.7)}, {"strokes", new Vec3(169.5, 45.0, 634.1)}};

	private SideGauge() {
	}

	public static Quest quest() {
		Quest quest = Quest.side(ID).reward(s -> {
			s.item("crystal.yellow");
			s.resonance(3);
		});

		// She is somewhere out there. No mark for whoever likes to listen; after a while, or near it, there is one.
		quest.stage("voice")
				.goal(s -> s.age() > 3600 || Math.hypot(s.pos().x - 165.5, s.pos().z - 642.5) < 240.0 ? Where.of("gauge.mast").at().add(0.0, 1.0, 0.0) : null)
				.until(s -> s.on(Where.PLANET) && s.near("gauge.hatch", 6.0) && !Vehicles.playing(s));

		// --- Down there -------------------------------------------------------------------------------------------------------------------

		Quest.Stage hatch = quest.stage("hatch")
				.at("gauge.hatch")
				.goal(s -> s.in("in.gauge") ? null : new Vec3(172.5, 53.0, 635.5))
				.music("none")
				.enter(s -> {
					Power.shows(s);
					Power.things(s);
					looks(s);
				})
				.tick(s -> {
					Count.rooms(s);
					Power.tick(s);

					if (Power.awake(s) && !s.has("tmp.s5.wakes")) {
						s.set("tmp.s5.wakes");
						s.after(50, () -> {
							s.unset("tmp.s5.wakes");

							if (s.at("s5.hatch") && Power.awake(s)) {
								s.radio("nine", s.has(Power.LIGHT) ? "s5.wakes" : "s5.wakes.dark");
								s.next();
							}
						});
					}
				})
				.part("power", s -> s.has("s5.saw.note"))
				.part("oil", s -> s.has("s5.oil"), s -> s.has("s5.saw.note"))
				.part("air", s -> s.has("s5.air"), s -> s.has("s5.saw.note"))
				.part("board", Power::set, s -> s.has("s5.saw.note"))
				.part("wheel", s -> s.has(Power.RUNS), s -> s.has("s5.saw.note"));
		power(hatch);

		for (Object[] look : LOOKS) {
			hatch.use("s5.look." + look[0], s -> {
				s.set("s5.saw." + look[0]);
				s.unspot("s5.look." + look[0]);
				Finds.say(s, "s5.look." + look[0]);
			});
		}

		Quest.Stage nine = quest.stage("nine")
				.at("gauge.core")
				.goal(s -> goal(s, false, Where.of("gauge.core").at().add(0.0, 1.0, 0.0)))
				.words(s -> Power.missing(s, false))
				.music("none")
				.enter(SideGauge::station)
				.tick(s -> {
					Power.tick(s);

					if (Power.awake(s) && s.near("gauge.core", 3.4) && !s.talking() && s.every("s5.core", 120)) {
						s.talk("s5.core", "nine");
					}
				});
		power(nine);

		Quest.Stage tape = quest.stage("tape")
				.at("gauge.core")
				.goal(s -> goal(s, false, TAPE))
				.words(s -> Power.missing(s, false))
				.music("none")
				.enter(s -> {
					station(s);
					s.spot("s5.tape", TAPE).text("s5.tape").hold(30).radius(0.7F).reach(3.4F);
					s.spot("s5.core", CORE).text("s5.listen").radius(0.9F).reach(3.6F);
				})
				.tick(s -> {
					Power.tick(s);

					if (s.near(TAPE, 9.0) && s.spot("s5.tape") != null && s.every("s5.tape", 46)) {
						s.sound("voyage.musicbox_stuck", TAPE, 0.25F, 0.5F);
					}
				})
				.use("s5.core", s -> {
					if (Power.awake(s)) {
						s.talk("s5.core.again", "nine");
					} else {
						Finds.say(s, "s5.core.dark");
					}
				})
				.use("s5.tape", s -> {
					if (!Power.awake(s)) {
						Finds.say(s, "s5.core.dark");
						return;
					}

					s.unspot("s5.tape");
					s.sound("voyage.grate", TAPE, 0.4F, 1.6F);
					s.after(18, () -> {
						s.sound("voyage.comm_in", TAPE, 0.6F, 0.6F);
						s.talk("s5.tape", "nine");
					});
				});
		power(tape);

		Quest.Stage horns = quest.stage("horns")
				.at("gauge.core")
				.goal(s -> goal(s, true, Where.of("gauge.board").at().add(0.0, 1.0, 0.0)))
				.words(s -> {
					String missing = Power.missing(s, true);
					return "board".equals(missing) && s.has(Power.NINE) ? null : missing;
				})
				.music("none")
				.enter(SideGauge::station)
				.tick(s -> {
					Power.tick(s);

					if (s.has(Power.RUNS) && s.has(Power.HORNS)) {
						if (s.has(Power.NINE)) {
							s.next();
						} else if (s.every("s5.horns.wrong", 240)) {
							s.after(30, () -> Finds.say(s, "s5.horns.wrong"));
						}
					}
				});
		power(horns);

		// --- Out there --------------------------------------------------------------------------------------------------------------------

		quest.stage("steps")
				.at(s -> Count.door())
				.goal(s -> s.in("in.gauge") ? new Vec3(172.5, 53.0, 635.5) : s.age() > 1500 ? Count.point(Count.length()).add(0.0, 1.0, 0.0) : null)
				.held()
				.hour(20.2, true)
				.tide(0.47F)
				.weather(0.0F)
				.music("none")
				.enter(s -> {
					Power.voice(s, false);
					Wildlife.quiet(s, true);
					Count.again(s);
					s.after(24, () -> s.radio("nine", s.restored() ? "s5.out" : "s5.horns.on"));
				})
				.tick(s -> {
					Power.tick(s);

					if (!s.in("in.gauge") && !s.has("tmp.s5.out")) {
						s.set("tmp.s5.out");

						if (s.age() > 60) {
							s.radio("nine", "s5.out");
						}
					}

					if (Count.outside(s, false) >= Count.ALL && s.near(Count.point(Count.length()), 5.0) && !s.has("tmp.s5.there")) {
						s.set("tmp.s5.there");
						s.after(30, s::next);
					}
				});

		quest.stage("last")
				.at(s -> Count.last())
				.goal(s -> null)
				.held()
				.hour(20.4, true)
				.tide(0.47F)
				.weather(0.0F)
				.music("none")
				.enter(s -> {
					Wildlife.quiet(s, true);

					if (!s.has("s5.saw.level")) {
						s.spot("s5.last.level", LEVEL).text("s5.read").radius(0.45F).reach(3.4F);
					}

					if (!s.has("s5.saw.cup")) {
						s.spot("s5.last.cup", CUP).text("s5.look").radius(0.4F).reach(3.4F);
					}

					if (!s.has("s5.saw.stones")) {
						s.spot("s5.last.stones", STONES).text("s5.look").radius(0.9F).reach(3.8F);
					}
				})
				.tick(s -> {
					if (s.has("s5.saw.level") && s.has("s5.saw.cup") && s.has("s5.saw.stones") && !s.talking() && !s.timer("s5.quiet") && s.every("s5.last", 200)) {
						s.talk("s5.last");
					}
				})
				.part("level", "s5.saw.level")
				.part("cup", "s5.saw.cup")
				.part("stones", "s5.saw.stones")
				.use("s5.last.level", s -> saw(s, "level", s.done("m10") ? "s5.last.level.new" : "s5.last.level"))
				.use("s5.last.cup", s -> {
					saw(s, "cup", "s5.last.cup");
					s.sound("voyage.cup_down", CUP, 0.6F, 1.0F);
					s.item("tidechart");
				})
				.use("s5.last.stones", s -> saw(s, "stones", "s5.last.stones"));

		quest.stage("home")
				.at(s -> Count.last())
				.goal(s -> s.near("gauge.hatch", 14.0) ? new Vec3(174.5, 53.0, 635.5) : null)
				.held()
				.hour(20.6, true)
				.tide(0.47F)
				.weather(0.0F)
				.music("music.voyage_lullaby")
				.enter(s -> {
					Wildlife.quiet(s, true);
					Count.again(s);
				})
				.tick(s -> {
					if (Count.outside(s, true) >= Count.ALL && !s.has("tmp.s5.home")) {
						s.set("tmp.s5.home");
						s.radio("nine", "s5.home.door");
						s.after(70, s::next);
					}
				})
				.until(s -> s.in("in.gauge"));

		// --- The last of it -----------------------------------------------------------------------------------------------------------------

		quest.stage("sea")
				.at(s -> Count.door())
				.goal(s -> s.has("s5.saw.sea") ? CRYSTAL : BENCH.at().add(0.0, 0.6, 0.0))
				.words(s -> s.has("s5.saw.sea") ? "stone" : null)
				.enter(s -> {
					s.set(Power.RUNS);
					s.set(Power.LIGHT);
					s.set(Power.NINE);
					s.unset(Power.HORNS);
					Power.shows(s);
					s.show("gauge.cellar.open", true);

					if (!s.restored()) {
						s.after(20, () -> s.radio("nine", "s5.home.open"));
						s.sound("voyage.door_heavy", new Vec3(170.0, 33.0, 634.5), 0.9F, 0.8F);
					}

					FilmsS5.small(s);
					Actor stone = s.cast("s5.crystal", "find:crystal.yellow", new Where(Where.PLANET, CRYSTAL, 0.0F));
					stone.attentive = false;
					stone.name = "";

					if (s.has("s5.saw.sea")) {
						s.spot("s5.stone", CRYSTAL.add(0.0, 0.2, 0.0)).text("find.crystal").radius(0.7F).reach(3.4F);
					} else {
						s.spot("s5.sit", BENCH.at().add(0.0, 0.2, 0.0)).text("s5.sit").radius(0.9F).reach(3.6F);
					}
				})
				.tick(Power::tick)
				.use("s5.sit", s -> {
					s.unspot("s5.sit");
					s.fade(8, 6, 10, "");
					s.after(9, () -> {
						Sit.down(s, BENCH);
						s.film("s5.sea", x -> x.talk("s5.sea", () -> {
							x.set("s5.saw.sea");
							Sit.up(x, Where.map(164.6, 32.0, 633.0, 60.0F));
							x.spot("s5.stone", CRYSTAL.add(0.0, 0.2, 0.0)).text("find.crystal").radius(0.7F).reach(3.4F);
						}));
					});
				})
				.use("s5.stone", s -> {
					s.dismiss("s5.crystal");
					s.sound("voyage.ui_item");
					s.next();
				})
				.leave(s -> {
					if (s.has("s5.sleeps")) {
						s.unset(Power.NINE);
						Power.shows(s);
					}
				});

		return quest;
	}

	/** Where to go next down there: to her, or first to whatever keeps her silent. */
	private static Vec3 goal(VoyageSession s, boolean horns, Vec3 to) {
		String missing = Power.missing(s, horns);
		return missing == null ? to : Power.place(s, missing);
	}

	/** The station as it is by now, for every stage in it. */
	private static void station(VoyageSession s) {
		Power.shows(s);
		Power.things(s);
		Power.voice(s, Power.awake(s));
	}

	private static void looks(VoyageSession s) {
		for (Object[] look : LOOKS) {
			if (!s.has("s5.saw." + look[0])) {
				s.spot("s5.look." + look[0], (Vec3) look[1]).text("s5.look").radius(0.6F).reach(3.2F).secret();
			}
		}
	}

	private static void saw(VoyageSession s, String what, String words) {
		s.set("s5.saw." + what);
		s.unspot("s5.last." + what);
		s.timer("s5.quiet", Film.reading(words) + 30);
		Finds.say(s, words);
	}

	/** The switches and all the rest work in every stage down there. */
	private static void power(Quest.Stage stage) {
		stage.use("s5.can", Power::can)
				.use("s5.tank", Power::tank)
				.use("s5.air", Power::air)
				.use("s5.wheel", Power::wheel)
				.use("s5.switch.light", s -> Power.flip(s, Power.LIGHT))
				.use("s5.switch.horns", s -> Power.flip(s, Power.HORNS))
				.use("s5.switch.nine", s -> Power.flip(s, Power.NINE))
				.use("s5.note", s -> {
					s.set("s5.saw.note");
					Finds.say(s, "s5.note.wall");
				});
	}

	public static List<Film> films() {
		return FilmsS5.films();
	}
}
