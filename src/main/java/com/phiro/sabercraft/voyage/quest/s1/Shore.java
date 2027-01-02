package com.phiro.sabercraft.voyage.quest.s1;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.Wildlife;
import com.phiro.sabercraft.voyage.quest.Side;
import com.phiro.sabercraft.voyage.quest.Sit;

/** Phase 34: the jetty before it, the way back, and the jetty after it. */
public final class Shore {
	private static final Where NET = Where.map(543.0, 76.0, 442.4, 0.0F);
	private static final Where BO = Where.map(541.7, 76.0, 443.1, -115.0F);
	/** Where he stands while there is only a burnt jetty to stand before. */
	private static final Where BEFORE = Where.map(536.6, 76.0, 427.6, 180.0F);
	private static final Where HELP = Where.map(541.9, 76.0, 441.6, -60.0F);
	private static final Vec3 LAMP = new Vec3(541.1, 77.0, 436.9);
	private static final Vec3 BOARD = new Vec3(540.9, 75.8, 434.4);
	private static final Where SEAT = Where.map(531.6, 76.5, 443.7, -90.0F);
	private static final Where BO_SEAT = Where.map(531.6, 76.0, 444.75, -90.0F);
	/** Late enough to go. */
	private static final double DARK = 21.2;
	private static final List<Vec3> BACK = List.of(new Vec3(571.0, 0.0, 508.0), new Vec3(584.0, 0.0, 512.0), new Vec3(600.0, 0.0, 500.0), new Vec3(608.0, 0.0, 480.0), new Vec3(600.0, 0.0, 462.0), new Vec3(580.0, 0.0, 454.0), new Vec3(562.0, 0.0, 453.0),
			new Vec3(550.0, 0.0, 454.0));

	private Shore() {
	}

	// --- Before ----------------------------------------------------------------------------------------------------------------

	static void before(Quest quest) {
		quest.stage("jetty")
				.goal(s -> burnt(s) ? BEFORE.at() : NET.at())
				.tick(s -> {
					if (burnt(s) && !s.near(NET.at(), 90.0)) {
						// (Whoever comes later finds the boards laid.)
						boards(s);
					}

					// (He is only fetched from his day when somebody comes for him, and nothing else needs him.)
					boolean here = s.near(NET.at(), 48.0) && Side.quiet(s);
					Actor bo = s.actor("bo");

					if (here && (bo == null || !bo.quest.equals("s1"))) {
						bo = s.cast("bo", burnt(s) ? BEFORE : BO);
						bo.act(burnt(s) ? "" : "mend");
					} else if (!here && bo != null && bo.quest.equals("s1") && !s.talking() && !s.near(NET.at(), 52.0)) {
						s.dismiss("bo");
					}
				})
				.talk("bo", "s1.jetty");

		quest.stage("mend")
				.at(s -> HELP)
				.goal(s -> !s.has("s1.knot") ? NET.at().add(0.0, 0.7, 0.0) : !s.has("s1.lamp") ? LAMP : BOARD)
				.held()
				.weather(0.0F)
				.music("music.voyage_mistwharf")
				.part("knot", "s1.knot")
				.part("lamp", "s1.lamp")
				.part("board", s -> false)
				.enter(Shore::mends)
				.tick(Shore::mending);
	}

	/** Whether the jetty has burnt and nobody has laid new boards yet. */
	private static boolean burnt(VoyageSession s) {
		return s.has("w.mist.burnt") && !s.has("w.mist.mended");
	}

	/** New boards over the holes: for good. */
	private static void boards(VoyageSession s) {
		if (burnt(s)) {
			s.show("mist.mended", true);
		}
	}

	/** (From the talk.) */
	public static void help(VoyageSession s) {
		s.after(12, () -> {
			if (!Side.free(s)) {
				return;
			}

			if (!burnt(s)) {
				s.next("s1", "jetty");
				return;
			}

			// First the boards, both of them.
			s.fade(16, 50, 20, "s1.boards");
			s.sound("voyage.hammer", null, 0.7F, 0.9F);
			s.after(18, () -> boards(s));
			s.after(24, () -> s.sound("voyage.hammer", null, 0.8F, 1.0F));
			s.after(40, () -> s.sound("voyage.hammer", null, 0.7F, 0.95F));
			s.after(58, () -> {
				s.tp(HELP);
				s.next("s1", "jetty");
			});
		});
	}

	private static void mends(VoyageSession s) {
		boards(s);
		Actor bo = s.cast("bo", BO);
		bo.act("mend");
		bo.talk = "";
		// (What is to be picked up now is the net, not a conversation.)
		bo.talks = false;
		Kit.hands(s, false);

		if (s.has("w.mist.burnt") && !s.has("w.mist.boats.afloat")) {
			// (The davits are new; the boat was out that night.)
			Actor boat = s.cast("s1.hung", "prop:mist_boat:0", new Where(Where.PLANET, new Vec3(541.3, 75.2, 434.0), 0.0F));
			boat.attentive = false;
			boat.name = "";
		}

		if (!s.night() && s.hour() < DARK) {
			// While they work it gets dark.
			s.hourTo(DARK, 1300);
		} else if (s.hour() < 5.5) {
			// (A night nearly over will not do: the next one.)
			s.hour(21.4);
		}

		if (!s.has("s1.knot")) {
			knot(s, 1);
		} else if (!s.has("s1.lamp")) {
			cover(s);
		}
	}

	private static void knot(VoyageSession s, int step) {
		Side.spot(s, "s1.knot." + step, NET.at().add(-0.3, 0.75, 0.1)).text("s1.knot." + step).hold(step == 4 ? 12 : 30).radius(0.8F).reach(3.0F).then(x -> {
			x.unspot("s1.knot." + step);
			x.sound(step == 4 ? "voyage.cloth_flap" : "voyage.rope_creak", NET.at(), 0.7F, 1.2F + step * 0.1F);

			if (step < 4) {
				x.bark("bo", "s1.mend." + step);
				x.after(34, () -> knot(x, step + 1));
			} else {
				x.effect("dust", NET.at().add(0.0, 0.5, 0.0), 0.8);
				x.after(14, () -> x.talk("s1.knot", () -> {
					x.set("s1.knot");
					x.bark("bo", "s1.mend.lamp");
					cover(x);
				}, "bo"));
			}
		});
	}

	private static void cover(VoyageSession s) {
		Side.spot(s, "s1.lamp", LAMP).text("s1.lamp").hold(24).radius(1.0F).reach(4.6F).then(x -> {
			x.unspot("s1.lamp");
			x.set("s1.lamp");
			x.sound("voyage.cloth_flap", LAMP, 1.0F, 0.8F);
			x.sound("voyage.lamp_low", LAMP, 0.7F, 0.8F);
		});
	}

	private static void mending(VoyageSession s) {
		Actor bo = s.actor("bo");

		if (!s.has("s1.lamp") || bo == null || s.has("tmp.s1.board")) {
			return;
		}

		if (!s.night() || s.hour() < DARK - 0.05 && s.hour() > 12.0) {
			if (!s.has("tmp.s1.wait")) {
				s.set("tmp.s1.wait");
				bo.act("smoke");
				s.after(20, () -> s.bark("bo", "s1.mend.wait"));
				s.hourTo(DARK, 150);
			}

			return;
		}

		s.set("tmp.s1.board");
		bo.act("");
		s.bark("bo", "s1.mend.now");
		s.walk(bo, Where.map(538.9, 76.0, 435.4, -90.0F), 1.3, () -> bo.act("hawser"));
		Side.spot(s, "s1.board", BOARD).text("s1.board").radius(1.6F).reach(4.6F).then(x -> {
			x.unspot("s1.board");
			x.sound("voyage.house_creak", BOARD, 0.8F, 1.2F);
			x.fade(12, 14, 6, "");
			x.after(14, x::next);
		});
	}

	// --- The way back ----------------------------------------------------------------------------------------------------------

	private static final class Way {
		double along;
		int since;
	}

	static void after(Quest quest) {
		Night.night(quest.stage("home").at(s -> Sea.on(571.0, 508.0, -70.0F)).goal(s -> s.has("s1.free") ? null : BACK.getLast()))
				.music("none")
				.enter(s -> {
					s.fresh(Way.class, Way::new);
					s.fogAt(Double.NaN);
					s.dismiss("s1.boat");
					s.dismiss("s1.singer");
					s.dismiss("s1.net");
					s.dismiss("s1.harpoon");
					Sea.aboard(s, Sea.on(571.0, 508.0, -70.0F), true);
					Kit.hands(s, false);
					Actor calf = s.cast("s1.calf", "calf", new Where(Where.PLANET, new Vec3(574.0, Sea.FOG - 5.0, 514.0), -70.0F));
					calf.attentive = false;
					calf.name = "";

					if (s.has("s1.free")) {
						s.set("tmp.boat.dead");
						s.after(30, () -> s.sound("voyage.engine_pass", s.pos(), 0.4F, 0.5F));
						s.after(54, () -> s.bark("bo", "s1.home.1"));
					} else {
						calf.act("dead");
						s.after(70, () -> s.bark("bo", "s1.dark.1"));
					}
				})
				.tick(s -> {
					if (s.has("s1.free")) {
						carried(s);
					} else {
						driven(s);
					}
				});

		quest.stage("end")
				.at(s -> s.has("s1.free") ? Where.map(534.4, 76.0, 442.6, 110.0F) : Where.map(537.2, 76.0, 441.2, 0.0F))
				.goal(s -> s.has("s1.free") ? SEAT.at().add(0.0, 0.6, 0.0) : s.has("tmp.s1.told") || s.actor("bo") == null ? null : s.actor("bo").eye())
				.words(s -> s.has("s1.free") ? null : "landed")
				.held()
				.hour(4.9, true)
				.weather(0.0F)
				.music("none")
				.enter(Shore::ends)
				.tick(Shore::ending);
	}

	/** Nobody drives. Something under the keel has its own idea of the way, and it is the right one. */
	private static void carried(VoyageSession s) {
		Sea.Trim trim = Sea.tick(s);
		Way way = s.data(Way.class, Way::new);
		Vec3 me = s.pos();
		int t = ++way.since;

		if (t == 120) {
			s.sound("voyage.sea_memory", me, 1.0F, 0.7F);
			s.shake(0.5, 30);
			s.bark("bo", "s1.home.2");
			s.music("music.voyage_lullaby");
			Actor lights = s.cast("s1.below", "fogglow:5FD8E8:7:7", new Where(Where.PLANET, new Vec3(me.x, Sea.FOG - 12.0, me.z), 0.0F));
			lights.attentive = false;
			lights.name = "";
			lights.progress = 0.0F;
		}

		if (t > 110) {
			double pace = Math.min(0.26, (t - 110) * 0.002);
			way.along += pace;
			Vec3 to = Night.on(BACK, way.along + 5.0, false);
			Vec3 wanted = new Vec3(to.x - me.x, 0.0, to.z - me.z);
			wanted = wanted.length() < 0.5 ? Vec3.ZERO : wanted.normalize().scale(Math.min(pace * 1.25, wanted.length() * 0.05));
			Vec3 is = trim.way.scale(trim.speed);
			Vehicles.drag(s, wanted.subtract(is).scale(0.09).add(0.0, t % 90 < 8 ? 0.012 : 0.0, 0.0), 0.0);
		}

		Actor lights = s.actor("s1.below");

		if (lights != null) {
			Vec3 to = me.add(trim.way.scale(20.0));
			lights.x += (to.x - lights.x) * 0.06;
			lights.z += (to.z - lights.z) * 0.06;
			lights.y += (Sea.FOG - 5.0 - lights.y) * 0.02;
			lights.yaw = (float) Math.toDegrees(Math.atan2(-trim.way.x, trim.way.z));
			lights.progress = Math.min(0.55F, lights.progress + 0.005F);

			if (t % 6 == 0) {
				double side = (s.random.nextBoolean() ? 1.0 : -1.0) * (2.4 + s.random.nextDouble() * 2.0);
				s.effect("fogpuff", new Vec3(me.x - trim.way.z * side + trim.way.x * (s.random.nextDouble() * 8.0 - 3.0), Sea.FOG - 0.2, me.z + trim.way.x * side + trim.way.z * (s.random.nextDouble() * 8.0 - 3.0)), 1.4);
			}
		}

		plays(s, trim, me, t);

		switch (t) {
			case 210 -> s.bark("bo", "s1.home.3");
			case 330 -> s.bark("bo", "s1.home.4");
			case 480 -> {
				Sea.looks(s, null, "hum");
				s.sound("voyage.lullaby_hum", me, 0.8F, 0.72F);
			}
			case 540 -> s.bark("me", "s1.home.5");
			case 590 -> s.bark("bo", "s1.home.6");
			case 700 -> {
				Sea.looks(s, new Vec3(540.0, 78.0, 430.0), "lookout");
				s.bark("bo", "s1.home.7");
			}
			default -> {
			}
		}

		if (t > 740 && me.x < 566.0 || t > 1100) {
			over(s);
		}
	}

	/** The small one leaps, now on this side, now on that. */
	private static void plays(VoyageSession s, Sea.Trim trim, Vec3 me, int t) {
		Actor calf = s.actor("s1.calf");

		if (calf == null) {
			return;
		}

		double round = t % 170;
		double side = (t / 170 % 2 == 0 ? 1.0 : -1.0) * 7.5;
		double ahead = -8.0 + round * 0.13;
		double up = round > 60 && round < 116 ? Math.sin((round - 60) / 56.0 * Math.PI) * 3.6 - 1.6 : -3.4;
		Vec3 to = new Vec3(me.x + trim.way.x * ahead - trim.way.z * side, Sea.FOG + up, me.z + trim.way.z * ahead + trim.way.x * side);
		double was = calf.y;
		calf.x += (to.x - calf.x) * 0.12;
		calf.y += (to.y - calf.y) * 0.2;
		calf.z += (to.z - calf.z) * 0.12;
		calf.yaw = (float) Math.toDegrees(Math.atan2(-trim.way.x, trim.way.z));
		calf.headYaw = calf.yaw;
		calf.pitch = (float) Mth.clamp((was - calf.y) * 170.0, -40.0, 40.0);
		calf.driven = 0.3F;

		if (round == 66 || round == 118) {
			s.effect("fogpuff", new Vec3(calf.x, Sea.FOG, calf.z), 2.6);
			s.sound("voyage.water_drip", calf.pos(), 0.8F, 1.2F);
		}

		if (round == 88) {
			s.sound("voyage.singer_call", calf.pos(), 1.0F, 1.75F);
		}
	}

	/** One drives oneself. Nobody says much. */
	private static void driven(VoyageSession s) {
		Sea.Trim trim = Sea.tick(s);
		Vec3 me = s.pos();
		int t = ++s.data(Way.class, Way::new).since;
		Actor calf = s.actor("s1.calf");

		if (calf != null) {
			// Alongside, on two lines.
			calf.x = me.x + trim.way.x * 2.0 + trim.way.z * 2.3;
			calf.y = Sea.FOG - 0.95 + Math.sin(t * 0.05) * 0.06;
			calf.z = me.z + trim.way.z * 2.0 - trim.way.x * 2.3;
			calf.yaw = (float) Math.toDegrees(Math.atan2(-trim.way.x, trim.way.z));
			calf.headYaw = calf.yaw;
			calf.roll = 12.0F;
		}

		if (t % 230 == 150) {
			// It stays where it was; one hears how far one has got.
			s.sound("voyage.singer_call", new Vec3(572.0, 70.0, 520.0), 4.0F, 0.66F);
		}

		if (t == 260) {
			s.bark("bo", s.has("s1.waited") ? "s1.dark.waited" : "s1.dark.2");
		} else if (t == 520) {
			s.bark("bo", "s1.dark.3");
		}

		if (me.x < 566.0 && me.z < 464.0 && t > 100) {
			over(s);
		}
	}

	private static void over(VoyageSession s) {
		if (!s.has("tmp.s1.over")) {
			s.set("tmp.s1.over");
			s.fade(26, 40, 30, s.has("s1.free") ? "s1.over" : "");
			s.after(40, s::next);
		}
	}

	// --- After -----------------------------------------------------------------------------------------------------------------

	private static void ends(VoyageSession s) {
		boards(s);
		Sea.ashore(s);
		Wildlife.quiet(s, false);
		s.dismiss("s1.calf");
		s.dismiss("s1.below");
		Kit.hands(s, false);

		if (s.has("s1.free")) {
			s.tp(Where.map(534.4, 76.0, 442.6, 110.0F));
			s.hour(5.3);
			Actor bo = s.cast("bo", BO_SEAT);
			bo.pose(Actor.Pose.SIT).hold("").act("mend");
			bo.talk = "";
			bo.talks = false;
			s.music("music.voyage_mistwharf");
			Side.spot(s, "s1.sit", SEAT.at().add(0.0, 0.5, 0.0)).text("s1.sit").radius(1.0F).reach(3.6F).then(x -> {
				x.unspot("s1.sit");
				Sit.down(x, SEAT);
				x.after(20, () -> x.actor("bo").act("eat"));
				x.after(56, () -> {
					x.actor("bo").act("");
					x.talk("s1.end.free", () -> {
						Sit.up(x, Where.map(532.8, 76.0, 443.7, -90.0F));
						x.after(20, x::next);
					}, "bo");
				});
			});
			return;
		}

		s.tp(Where.map(537.2, 76.0, 441.2, 0.0F));
		Actor calf = s.cast("s1.calf", "calf", new Where(Where.PLANET, new Vec3(536.6, 74.6, 451.4), 90.0F));
		calf.attentive = false;
		calf.name = "";
		calf.roll = 14.0F;
		calf.act("dead");
		Actor bo = s.cast("bo", Where.map(536.6, 76.0, 445.6, 180.0F));
		bo.act("").hold("");
		bo.talk = "";
		String[] looks = {"fisher:4", "woman:6", "old:2", "man:9", "fisher:11", "woman:3"};
		double[][] at = {{533.0, 445.2}, {534.6, 447.0}, {538.6, 447.0}, {540.2, 445.8}, {531.9, 445.4}, {541.4, 444.0}};

		for (int i = 0; i < looks.length; i++) {
			Actor one = s.cast("s1.folk." + i, looks[i], Where.map(at[i][0], 76.0, at[i][1], i * 37 % 50 - 25));
			one.name = "";
			one.attentive = i % 3 == 1;

			one.hold(List.of("knife", "bucket", "lantern").get(i % 3));
		}

		Actor kid = s.cast("s1.kid", "child:5", Where.map(535.4, 76.0, 445.2, -20.0F));
		kid.named("who.s1.kid");
	}

	private static void ending(VoyageSession s) {
		if (s.has("s1.free") || s.has("tmp.s1.told")) {
			return;
		}

		Actor bo = s.actor("bo");

		if (bo != null && s.age() > 60 && (s.near(bo.pos(), 4.0) || s.age() > 400) && !s.talking()) {
			s.set("tmp.s1.told");
			s.sound("voyage.singer_call", new Vec3(560.0, 70.0, 500.0), 4.0F, 0.66F);
			s.after(50, () -> s.talk("s1.end.landed", () -> {
				s.fade(20, 20, 30, "");
				s.after(22, s::next);
			}, "bo", "s1.kid"));
		}
	}

	/** (From both talks.) */
	public static void lamp(VoyageSession s) {
		if (s.has("up.lamp2")) {
			s.give(130);
			return;
		}

		s.set(s.has("up.lamp") ? "up.lamp2" : "up.lamp");
		s.toast("item", "item.s1.lamp");
		s.sound("voyage.ui_item");
	}
}
