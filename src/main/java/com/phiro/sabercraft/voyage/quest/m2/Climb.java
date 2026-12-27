package com.phiro.sabercraft.voyage.quest.m2;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Gale;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.Track;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m1.Harbour;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/** Phase 34: the second mission, third part: over the dry sea to the lighthouse, and up its rock. */
public final class Climb {
	private static final double OUT = 13.4;
	private static final double UP = 14.2;
	/** The basket: level with the crane's deck above, and on its pad on the forecourt (its beams lie on the stone, its boards a little higher). */
	static final Vec3 EDGE = new Vec3(com.phiro.sabercraft.planet.area.lighthouse.Climb.LIFT_X, 112.0, com.phiro.sabercraft.planet.area.lighthouse.Climb.LIFT_Z);
	static final Vec3 LOW = new Vec3(com.phiro.sabercraft.planet.area.lighthouse.Climb.LIFT_X, 56.36, com.phiro.sabercraft.planet.area.lighthouse.Climb.LIFT_Z);
	static final String BASKET = "m2.basket";
	/** The way up, piece by piece. */
	private static final List<String> FIRST = List.of("light.climb.1", "light.climb.2", "light.climb.3");
	private static final List<String> SECOND = List.of("light.climb.4", "light.climb.5", "light.climb.6", "light.climb.7");
	private static final List<String> LAST = List.of("light.climb.8", "light.climb.9", "light.climb.10", "light.top");
	/** After so many falls the gusts stop. */
	private static final int MERCY = 3;
	/** How long somebody may look for the next piece before one is told what it looks like (ticks). */
	private static final int LOST = 900;
	/** The cart in the mud, beside the way to the lighthouse. */
	private static final double[] CART = {367.4, 238.6};
	/** Where the old woman sweeps. */
	static final Where SWEEPS = Where.map(461.4, 112.0, 230.8, -70.0F);

	private Climb() {
	}

	private static Vec3 ground(double x, double z) {
		return new Vec3(x, OsmaraMap.get().surface(Mth.floor(x), Mth.floor(z)) + 1.0, z);
	}

	public static void stages(Quest quest) {
		quest.stage("out")
				.at(s -> Where.map(318.0, 86.0, 272.0, 90.0F))
				.goal("travel.lighthouse")
				.hour(OUT, true)
				.tide(0.0F)
				.music("music.voyage_basin")
				.enter(s -> {
					Harbour.docked(s);
					Vehicles.park(s, Where.map(314.9, 86.0, 273.5, 90.0F));
					cart(s);
					basket(s, LOW);
					s.after(200, () -> s.radio("dax", "m2.out.dax"));
					s.after(60, () -> {
						if (!Vehicles.riding(s)) {
							s.hint("hint.speeder.call");
						}
					});
				})
				.tick(Climb::over)
				.talk("hanne", s -> s.has("m2.cart.done") ? null : "m2.cart")
				.until(s -> s.near("travel.lighthouse", 13.0) || s.near("light.foot", 9.0));

		quest.stage("foot")
				.at(s -> Where.of("light.foot"))
				.goal(s -> way(s, FIRST))
				.held()
				.hour(UP, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					basket(s, LOW);
					gifts(s);
					sweeps(s);

					if (!s.has("m2.arrived")) {
						Vehicles.off(s);
						s.film("m2.arrive", x -> x.set("m2.arrived"));
					}
				})
				.tick(s -> {
					wind(s);
					lost(s, FIRST);

					if (s.age() == 160) {
						s.radio("dax", "m2.climb.dax");
					}

					if (!s.has("tmp.gap") && s.near("light.climb.1", 5.0)) {
						s.set("tmp.gap");
						s.hint("m2.hint.gap");
					}

					if (!s.has("tmp.net") && s.near("light.climb.2", 3.0)) {
						s.set("tmp.net");
						s.hint("m2.hint.net");
					}
				})
				.until(s -> s.count("tmp.way") >= FIRST.size() || s.pos().y > 88.0);

		quest.stage("ledge")
				.at("light.climb.3")
				.goal(s -> way(s, SECOND))
				.held()
				.hour(UP, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					basket(s, LOW);
					sweeps(s);
					s.after(60, () -> s.radio("dax", "m2.climb.dax3"));
				})
				.tick(s -> {
					wind(s);
					lost(s, SECOND);

					if (!s.has("tmp.birds") && s.pos().y > 89.0) {
						s.set("tmp.birds");
						birds(s);
					}
				})
				.until(s -> s.count("tmp.way") >= SECOND.size() || s.pos().y > 101.0);

		quest.stage("last")
				.at("light.climb.7")
				.goal(s -> way(s, LAST))
				.held()
				.hour(UP, true)
				.tide(0.0F)
				.music("music.voyage_lighthouse")
				.enter(s -> {
					basket(s, LOW);
					sweeps(s);
					s.after(90, () -> s.radio("dax", "m2.climb.dax2"));
				})
				.tick(s -> {
					wind(s);
					lost(s, LAST);

					if (!s.has("tmp.seen") && s.pos().y > 100.0) {
						s.set("tmp.seen");
						s.radio("kestrel", "m2.climb.kestrel");
					}
				})
				.until(s -> s.pos().y > 111.0 && (s.near("light.top", 5.0) || s.near("light.door", 9.0)));
	}

	// --- Across ---------------------------------------------------------------------------------------------------------------

	private static void cart(VoyageSession s) {
		if (s.has("m2.cart.done")) {
			return;
		}

		Vec3 at = ground(CART[0], CART[1]);
		Actor hanne = s.cast("hanne", "farmer:6", new Where(Where.PLANET, at.add(1.7, 0.0, 1.0), 40.0F));
		hanne.named("who.hanne");
		hanne.act("push");
		Actor cart = s.cast("m2.cart", "crate:2", new Where(Where.PLANET, at.add(0.0, -0.35, 0.0), 200.0F));
		cart.attentive = false;
		cart.roll = 14.0F;
		Actor load = s.cast("m2.cart.load", "crate:0", new Where(Where.PLANET, at.add(-0.1, 0.5, 0.1), 190.0F));
		load.attentive = false;
		load.scale = 0.7F;
		load.roll = 14.0F;
	}

	private static void over(VoyageSession s) {
		Vec3 at = ground(CART[0], CART[1]);

		if (!s.has("tmp.hey") && !s.has("m2.cart.done") && s.pos().distanceTo(at) < 34.0) {
			s.set("tmp.hey");
			s.radio("hanne", "m2.cart.hey");
			Actor hanne = s.actor("hanne");

			if (hanne != null) {
				hanne.act("wave");
			}
		}

		// Two push, and then it is out of the mud.
		if (s.has("tmp.cart") && !s.has("tmp.wheel") && !s.talking()) {
			s.set("tmp.wheel");
			s.actor("hanne").act("push");
			s.spot("m2.wheel", at.add(-0.4, 0.6, -0.6)).text("m2.wheel").radius(1.1F).hold(46).then(x -> {
				x.unspot("m2.wheel");
				x.set("m2.cart.done");
				x.shake(0.25, 8);
				x.sound("voyage.rope_creak", at, 1.0F, 0.9F);
				x.effect("dust", at, 1.2);

				for (String key : List.of("m2.cart", "m2.cart.load")) {
					Actor part = x.actor(key);

					if (part != null) {
						part.roll = 0.0F;
						part.at(new Where(Where.PLANET, part.pos().add(0.3, 0.35, 0.5), part.yaw));
					}
				}

				x.bark("hanne", "m2.cart.done");
				x.after(50, () -> x.talk("m2.cart.after", () -> x.actor("hanne").act("wave"), "hanne"));
			});
		}

		if (!s.has("tmp.quiet") && s.near("travel.lighthouse", 60.0)) {
			s.set("tmp.quiet");
			s.radio("kestrel", "m2.out.kestrel");
		}
	}

	/** The basket on its rope. */
	static void basket(VoyageSession s, Vec3 at) {
		Actor basket = s.cast(BASKET, "lift", new Where(Where.PLANET, at, 90.0F));
		basket.attentive = false;
		basket.state = Craft.wheel(com.phiro.sabercraft.planet.area.lighthouse.Climb.WHEEL);
	}

	private static void gifts(VoyageSession s) {
		s.spot("m2.gifts", LOW.add(-0.6, 0.6, 0.9)).text("m2.gifts").hold(12).then(x -> {
			x.unspot("m2.gifts");
			x.set("m2.gifts");
			Finds.say(x, "m2.thought.gifts");
			x.after(120, () -> x.spot("m2.lift", LOW.add(0.9, 1.0, -0.9)).text("m2.basket").hold(12).then(y -> {
				y.unspot("m2.lift");
				Finds.say(y, "m2.thought.basket");
			}));
		});
	}

	private static void sweeps(VoyageSession s) {
		s.cast("wenna", SWEEPS).act("sweep").hold("broom");
	}

	// --- Up -------------------------------------------------------------------------------------------------------------------------

	/** The next place on the way up. */
	private static Vec3 way(VoyageSession s, List<String> way) {
		int n = s.count("tmp.way");

		// (Whoever finds a way of their own past one of them is as far as they are.)
		for (int i = way.size() - 1; i >= n; i--) {
			if (s.near(way.get(i), 2.6)) {
				n = i + 1;
				s.count("tmp.way", n);
				s.set("tmp.rest." + way.get(i));
			}
		}

		return Where.of(way.get(Math.min(n, way.size() - 1))).at();
	}

	/** Whoever has stood about for a while is told what the next piece of the way looks like. */
	private static void lost(VoyageSession s, List<String> way) {
		int n = Math.min(s.count("tmp.way"), way.size() - 1);

		if (s.count("tmp.lost.at") != n + 1) {
			s.count("tmp.lost.at", n + 1);
			s.timer("tmp.lost", LOST);
			s.unset("tmp.lost.told");
		} else if (!s.has("tmp.lost.told") && !s.timer("tmp.lost")) {
			s.set("tmp.lost.told");
			s.radio("dax", "m2.climb.way." + way.get(n).substring(way.get(n).lastIndexOf('.') + 1));
		}
	}

	/**
	 * The gusts along the gallery and on the last stairs ({@link Gale}; the client blows them): what one has to know is told at the
	 * first ones. And whoever has fallen far down is brought back to where the way was last a floor, so that nobody climbs all of it twice.
	 */
	private static void wind(VoyageSession s) {
		boolean fell = s.restored() && !s.has("tmp.fell");
		double drop = s.player().fallDistance;

		if (fell) {
			s.set("tmp.fell");
		}

		if (s.has("tmp.falls") && s.player().onGround()) {
			s.unset("tmp.falls");
			fell = true;
			Where rest = rest(s);

			if (rest != null) {
				s.fade(4, 14, 12, "");
				s.after(8, () -> s.tp(rest));
			}
		} else if (drop > 7.0) {
			s.set("tmp.falls");
		} else if (s.player().onClimbable()) {
			s.unset("tmp.falls");
		}

		if (fell && s.add("help.m2.climb", 1) == MERCY) {
			s.after(70, () -> s.radio("dax", "m2.climb.calm"));
		}

		// (After some falls it has blown itself out.)
		if (s.count("help.m2.climb") >= MERCY) {
			return;
		}

		if (s.every("tmp.gale", 20)) {
			CompoundTag tag = new CompoundTag();
			tag.putInt("ticks", 60);
			s.cue("gale", tag);
		}

		if (Math.floorMod(s.level().getGameTime(), Gale.ROUND) == Gale.CALM + 2 && s.in("gale.") && s.add("tmp.gusts", 1) < 3) {
			s.hint("m2.hint.wind");
		}
	}

	/** Where whoever fell goes on: the last floor of the way they had reached, or null: they have landed on it, or are not much below. */
	private static @Nullable Where rest(VoyageSession s) {
		Where best = null;

		for (String mark : List.of("light.climb.3", "light.climb.4", "light.climb.7", "light.climb.9")) {
			Where rest = Where.of(mark);
			boolean reached = s.at("m2.last") && !mark.equals("light.climb.9") || s.at("m2.ledge") && mark.equals("light.climb.3") || s.has("tmp.rest." + mark);

			if (reached) {
				best = rest;
			}
		}

		return best != null && s.pos().y < best.at().y - 16.0 ? best : null;
	}

	private static void birds(VoyageSession s) {
		Vec3 from = Where.of("light.climb.7").at();
		s.sound("voyage.gull", from, 1.8F, 1.1F);
		s.sound("voyage.gull", s.pos().add(0.0, 2.0, 0.0), 1.4F, 0.9F);

		for (int i = 0; i < 2; i++) {
			String key = "m2.birds." + i;
			Actor flock = s.cast(key, "gulls:" + (7 + i * 4), new Where(Where.PLANET, from.add(-1.0, 0.5, i * 1.6), 90.0F));
			flock.attentive = false;
			flock.ride(Track.from(from.x - 1.0, from.y + 0.5, from.z + i * 1.6).to(14, from.x - 5.0, from.y + 2.5, from.z - 1.0 + i).to(40, from.x - 24.0, from.y + 13.0, from.z - 12.0 + i * 9.0)
					.to(80, from.x - 52.0, from.y + 26.0, from.z + 14.0 + i * 20.0), () -> s.dismiss(key));
		}
	}

	// --- Films ---------------------------------------------------------------------------------------------------------------

	public static List<Film> films() {
		Film arrive = Film.of("m2.arrive")
				.stand("light.foot")
				.end(s -> Where.of("light.foot"))
				// A rock, and somebody has built a house on it.
				.shot(130, Point.at(412.0, 60.0, 252.0), Point.at(462.0, 92.0, 228.0), Point.at(424.0, 61.5, 243.0), Point.at(464.0, 104.0, 228.0))
				.free().fadeIn(10)
				.show(20, s -> s.sound("voyage.wind_high", null, 0.7F, 0.9F))
				// The way that is not there any more.
				.shot(96, Point.at(437.0, 88.0, 199.0), Point.at(449.0, 78.0, 214.0), Point.at(441.0, 86.0, 201.0), Point.at(452.0, 79.0, 217.0))
				.free().without()
				.show(30, s -> s.sound("voyage.gull", new Vec3(446.0, 84.0, 208.0), 1.6F, 0.95F))
				// And the one that is: stairs, a net, a boat on ropes, a tower of timber, all along the red pennants.
				.shot(150, Point.at(431.0, 62.0, 247.0), Point.at(453.0, 62.0, 240.0), Point.at(433.0, 86.0, 250.0), Point.at(456.0, 84.0, 234.0))
				.free().without()
				// Up there, behind the crane, somebody sweeps.
				.shot(130, Point.at(437.0, 115.2, 233.0), Point.at(461.4, 112.9, 230.8), Point.at(442.0, 114.6, 232.2), Point.at(461.4, 112.9, 230.8))
				.free().without().fov(0.6, 0.45)
				.at(0, Climb::sweeps);

		Film top = Film.of("m2.top")
				.stand(s -> Where.map(457.4, 112.0, 230.6, -90.0F))
				.end(s -> Where.map(458.6, 112.0, 230.6, -90.0F))
				.music("none")
				.shot(110, Point.at(457.6, 113.0, 232.3), Point.at(461.4, 113.1, 230.8), Point.at(458.0, 113.1, 231.8), Point.at(461.4, 113.1, 230.8))
				.fadeIn(8).without()
				.at(0, Climb::sweeps)
				.show(10, s -> s.sound("voyage.salt_crunch", SWEEPS.at(), 0.8F, 0.9F))
				.show(34, s -> s.sound("voyage.salt_crunch", SWEEPS.at(), 0.8F, 1.0F))
				.show(58, s -> s.sound("voyage.salt_crunch", SWEEPS.at(), 0.8F, 0.92F))
				// The broom stops.
				.at(84, s -> s.actor("wenna").act(""))
				.shot(100, Point.at(463.2, 113.5, 231.9), Point.at(461.2, 113.35, 230.9), Point.at(463.0, 113.5, 231.8), Point.at(461.2, 113.35, 230.9))
				.fov(0.75)
				.say(22, "wenna", "m2.top.1");
		return List.of(arrive, top);
	}
}
