package com.phiro.sabercraft.voyage.quest.m8;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Companions;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.Lamps;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.force.Movable;

/**
 * Phase 34: every lamp of the town goes out at once. Those who shot at each other a minute ago stand
 * back to back on the square; and the player learns what a blade is good for besides. Then through
 * the dark from lamp to lamp, each with somebody beside it.
 */
final class Darkness {
	static final Vec3 MIDDLE = new Vec3(283.0, 87.0, 237.8);
	/** Those who stand in the ring: look, what they hold. The helmets among them are no accident. */
	private static final String[][] RING = {{"woman:5", "broom"}, {"storm:3", "rifle"}, {"docker:6", "hammer"}, {"old:4", "lantern"}, {"storm:8", "rifle"}, {"child:12", "doll"}, {"farmer:1", "hammer"}, {"storm:12", "rifle"}, {"woman:7", ""}};
	private static final double WIDE = 2.7;
	private static final int JAWS = 7;

	private Darkness() {
	}

	static void stages(Quest quest) {
		Night.at(quest, "dark", 21.8, Night.KNEE)
				.at(s -> new Where(Where.PLANET, MIDDLE, 90.0F))
				.armed()
				.music("none")
				.enter(Darkness::ring)
				.words(s -> s.has("skill.lamplight") ? "light" : "still")
				.tick(Darkness::holds)
				.until(s -> s.has("tmp.m8.seen") && !s.talking());

		Night.at(quest, "relight", 22.1, Night.KNEE)
				.at(s -> new Where(Where.PLANET, MIDDLE, 90.0F))
				.armed()
				.music("music.voyage_creatures")
				.goal(Darkness::way)
				.enter(Darkness::out)
				.part("lit", s -> burning(s) >= wanted(s))
				.part("wreck", s -> s.has("m8.beam"), s -> s.near(Where.of("town.lamp.4").at(), 16.0))
				.tick(Darkness::lights)
				.until(s -> s.has("tmp.m8.lit") && !s.talking());
	}

	// --- The ring ------------------------------------------------------------------------------------------------------

	private static Where place(double i, double wide) {
		double angle = Math.PI * 2.0 * i / RING.length + 0.2;
		double x = MIDDLE.x + Math.cos(angle) * wide;
		double z = MIDDLE.z + Math.sin(angle) * wide;
		return Where.map(x, 87.0, z, Where.look(MIDDLE, new Vec3(x, 87.0, z)));
	}

	private static void ring(VoyageSession s) {
		Town.clear(s);
		Night.rest(s);
		Night.lamps(s, false);
		s.show("town.damaged", true);
		s.unset("tmp.lamp");
		Lamps.fill(s, 0.0F);

		for (int i = 0; i < RING.length; i++) {
			Actor one = Town.thing(s, "m8.ring." + i, RING[i][0], place(i, WIDE));
			one.hold(RING[i][1]);
			one.act(RING[i][0].startsWith("child") ? "cower" : "");
		}

		// (Those who fought here a moment ago stand a step before the others, in the gaps between them.)
		int more = 0;

		for (Actor one : List.copyOf(s.actors())) {
			if (one.side == Actor.Side.FRIEND && !one.quest.equals(Afternoon.ID) && Where.PLANET.equals(one.place) && one.distance(MIDDLE) < 4.6) {
				Where gap = place(more++ * 2 + 0.5, WIDE + 1.1);
				one.at(gap);

				if (one.brain instanceof com.phiro.sabercraft.voyage.fight.Foe foe) {
					foe.post(gap.at(), gap.yaw());
				}
			}
		}

		if (s.has("c2.denn.free")) {
			Actor denn = s.cast("denn", "denn:bare", new Where(Where.PLANET, MIDDLE.add(-1.2, 0.0, 1.1), 60.0F));
			denn.hold("rifle");
		}

		List<Actor> jaws = Fights.pack(s, "m8.dark", "fogjaw", JAWS, new Where(Where.PLANET, MIDDLE.add(-9.0, 0.0, 2.0), 0.0F));

		for (int i = 0; i < jaws.size(); i++) {
			double angle = Math.PI * 2.0 * i / jaws.size() + 0.5;
			Vec3 at = round(s, null, angle, 9.5);
			jaws.get(i).at(new Where(Where.PLANET, at == null ? MIDDLE.add(Math.cos(angle) * 5.4, 0.0, Math.sin(angle) * 5.4) : at, 0.0F));
			Fights.calm(jaws.get(i));
			jaws.get(i).safe = true;
		}

		if (s.has("skill.lamplight") && !s.restored()) {
			// (Known from an earlier time through: no lesson, only the moment.)
			s.unset("m8.memory");
		}

		s.sound("voyage.lamp_out", MIDDLE, 2.0F, 0.7F);
		s.after(16, () -> s.sound("voyage.lamp_out", MIDDLE.add(8.0, 0.0, 6.0), 2.0F, 0.6F));
		s.after(30, () -> s.sound("voyage.lamp_out", MIDDLE.add(-10.0, 0.0, 8.0), 2.0F, 0.5F));

		if (s.has("m8.memory")) {
			s.after(30, () -> lesson(s));
			return;
		}

		s.after(66, () -> s.bark("m8.ring.1", "m8.dark.1"));
		s.after(126, () -> s.bark("m8.ring.0", "m8.dark.2"));
		s.after(190, () -> s.sound("voyage.jaw_growl", MIDDLE.add(-6.0, 1.0, 3.0), 1.6F, 0.7F));
		s.after(206, () -> s.bark("m8.ring.4", "m8.dark.3"));
		s.after(262, () -> drags(s));
		s.after(330, () -> s.bark("m8.ring.2", "m8.dark.4"));
		s.after(400, () -> {
			s.set("m8.memory");
			s.film("m8.memory", Darkness::lesson);
		});
	}

	/** A place on the ring round them, as far out as there is room (and a straight way there from {@code from}), or null. */
	private static @Nullable Vec3 round(VoyageSession s, @Nullable Vec3 from, double angle, double far) {
		var ways = s.ways(Where.PLANET);

		for (double out = far; out > 4.6; out -= 0.7) {
			double x = MIDDLE.x + Math.cos(angle) * out;
			double z = MIDDLE.z + Math.sin(angle) * out;
			double floor = ways.floor(x, MIDDLE.y + 0.3, z, 1.4);

			if (!Double.isNaN(floor) && ways.straight(from == null ? MIDDLE : from, new Vec3(x, floor, z))) {
				return new Vec3(x, floor, z);
			}
		}

		return null;
	}

	/** One of the helmets is pulled out of the ring by the leg; the woman with the broom does not let go of him. */
	private static void drags(VoyageSession s) {
		Actor soldier = s.actor("m8.ring.1");
		Actor woman = s.actor("m8.ring.0");

		if (soldier == null || woman == null) {
			return;
		}

		s.sound("voyage.jaw_bite", soldier.pos(), 1.6F, 0.9F);
		soldier.pose(Actor.Pose.DOWN);
		soldier.hold("");
		Vec3 off = soldier.pos().subtract(MIDDLE).normalize();
		soldier.x += off.x * 0.9;
		soldier.z += off.z * 0.9;
		woman.lookAt(soldier.pos(), 180.0F, true);
		woman.hold("");
		woman.pose(Actor.Pose.KNEEL).act("handhold");
		s.after(20, () -> s.bark(woman.key, "m8.dark.hold"));
	}

	private static void lesson(VoyageSession s) {
		s.set("skill.lamplight");
		s.set("hinted.skill.lamplight");
		s.hint("hint.skill.lamplight");
		s.every("m8.hint", 1);
	}

	private static void holds(VoyageSession s) {
		if (s.has("tmp.m8.shone")) {
			return;
		}

		prowl(s);

		if (!s.has("skill.lamplight") || !s.has("m8.memory")) {
			Fights.truce(s, 40);
			return;
		}

		if (s.every("m8.hint", 220)) {
			s.hint("hint.skill.lamplight");
		}

		if (Force.shines(s, MIDDLE)) {
			shone(s);
		}
	}

	/** They go round and round, a little nearer each time. */
	private static void prowl(VoyageSession s) {
		double ring = Math.max(5.4, 9.4 - s.age() * 0.008);

		for (int i = 0; i < JAWS; i++) {
			Actor jaw = s.actor("m8.dark." + i);

			if (jaw != null && !jaw.walking()) {
				double angle = Math.atan2(jaw.z - MIDDLE.z, jaw.x - MIDDLE.x) + 0.7;
				Vec3 next = round(s, jaw.pos(), angle, ring + i % 3 * 0.9);

				// (No room on that side: back the other way.)
				if (next == null) {
					next = round(s, jaw.pos(), angle - 1.4, ring + i % 3 * 0.9);
				}

				if (next != null) {
					s.walk(jaw, new Where(Where.PLANET, next, Float.NaN), 1.5, null);
				}
			}
		}

		if (s.every("m8.growl", 64)) {
			Actor jaw = s.actor("m8.dark." + s.random.nextInt(JAWS));

			if (jaw != null) {
				s.sound(s.random.nextInt(3) == 0 ? "voyage.jaw_bark" : "voyage.jaw_growl", jaw.eye(), 1.0F, 0.7F + s.random.nextFloat() * 0.2F);
			}
		}
	}

	/** The light goes over the square, and nothing with teeth stays in it. */
	private static void shone(VoyageSession s) {
		s.set("tmp.m8.shone");

		for (int i = 0; i < JAWS; i++) {
			Actor jaw = s.actor("m8.dark." + i);

			if (jaw != null) {
				Fights.calm(jaw);
				s.sound("voyage.jaw_yelp", jaw.eye(), 1.0F, 0.8F + i * 0.06F);
				flees(s, jaw, 15.0, 3);
			}
		}

		Lamps.fill(s, 1.0F);

		for (int i = 0; i < RING.length; i++) {
			Actor one = s.actor("m8.ring." + i);

			if (one != null && one.pose == Actor.Pose.STAND) {
				s.after(24 + i * 3, () -> one.lookAt(s.eye(), 90.0F, true));
			}
		}

		s.after(90, () -> s.talk("m8.square", () -> s.set("tmp.m8.seen"), "m8.ring.0", "m8.ring.1", "m8.ring.4"));
	}

	/** Away from the light, and on until nobody sees them any more. */
	private static void flees(VoyageSession s, Actor jaw, double far, int more) {
		s.walk(jaw, Town.away(s, jaw.pos(), MIDDLE, far), 6.0, () -> {
			if (more > 0 && Battle.watched(s, jaw.pos())) {
				flees(s, jaw, 9.0, more - 1);
			} else {
				s.dismiss(jaw.key);
			}
		});
	}

	// --- From lamp to lamp -----------------------------------------------------------------------------------------------

	private static final Plea.Case HEDDA = new Plea.Case("hedda", "old:9", "broom", Where.map(280.9, 88.0, 291.6, 0.0F), Where.map(280.4, 88.0, 285.4, 0.0F), 2, Where.map(277.4, 88.0, 294.6, -130.0F));
	private static final Plea.Case NURSE = new Plea.Case("carrier", "man:8", "", Where.map(272.6, 87.0, 246.0, 0.0F), Where.of("town.medic"), 2, Where.map(270.0, 87.0, 249.4, -140.0F));

	private static int wanted(VoyageSession s) {
		return Town.LAMPS;
	}

	private static int burning(VoyageSession s) {
		return Lamps.lit(s, "town.lamp.", Town.LAMPS);
	}

	private static void out(VoyageSession s) {
		Night.rest(s);
		Town.clear(s, "denn");
		Lamps.fill(s, 1.0F);
		s.set("tmp.lamp");
		s.showNow("town.lamps.out", true);

		for (int i = 1; i <= Town.LAMPS; i++) {
			// Those filled in the afternoon only want a spark: people have lit two of them already.
			Lamps.put(s, Town.lamp(i), s.has("m8.relit." + i) || s.has("c2.lamps") && (i == 1 || i == 3));
		}

		if (Night.help(s)) {
			Lamps.light(s, Town.lamp(1), true);
		}

		Companions.follow(s, "mira");
		stall(s);

		if (!s.has("c2.gate")) {
			// Those who stand before a shut gate, on the stairs.
			for (int i = 0; i < 6; i++) {
				Actor one = Town.thing(s, "m8.stairs." + i, List.of("woman:3", "old:5", "man:4", "child:5", "farmer:2", "woman:8").get(i), Town.ground(s, 243.2 - i * 0.7, 100.0, 237.4 + i % 3 * 0.9, 90.0F));
				one.act(i % 2 == 0 ? "beckon" : "knock");
			}

			s.cast("tarn", Where.map(225.4, 100.0, 238.2, -90.0F)).act("think").talks = false;
		} else {
			Actor tarn = s.cast("tarn", Where.map(256.4, 91.0, 238.8, -60.0F));
			tarn.hold("lantern");
			tarn.act("beckon").talks = false;
		}

		Fights.pack(s, "m8.p1", "fogjaw", Night.many(s, 2), Where.map(283.4, 86.0, 266.8, 0.0F));
	}

	/** The stall of the two: its roof lies on what holds the lamp; pulled aside, the lamp can be reached. */
	private static void stall(VoyageSession s) {
		Vec3 lamp = Where.of(Town.lamp(4)).at();

		if (s.has("m8.beam")) {
			return;
		}

		Vec3 stands = new Vec3(lamp.x + 1.6, 86.0, lamp.z - 2.8);
		Vec3 tied = new Vec3(lamp.x + 0.6, 87.0, lamp.z + 0.7);
		Actor nilo = s.cast("nilo", new Where(Where.PLANET, stands, Where.look(stands, tied)));
		// (He has a rope round one of its beams.)
		nilo.pulls("haul", tied).talks = false;
		s.cast("bexa", Where.map(lamp.x + 3.6, 86.0, lamp.z - 0.6, 90.0F)).act("handsup").talks = false;
		Movable beam = Force.movable(s, "m8.roof", "prop:stall_burnt", Where.map(lamp.x + 0.4, 86.0, lamp.z + 1.4, 30.0F), 1.4).size(1.0, 1.6);
		beam.actor.attentive = false;
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		Vec3 best = null;

		for (int i = 1; i <= Town.LAMPS; i++) {
			Vec3 at = Where.of(Town.lamp(i)).at().add(0.0, 2.6, 0.0);

			if (!Lamps.lit(s, Town.lamp(i)) && (best == null || s.pos().distanceToSqr(at) < s.pos().distanceToSqr(best))) {
				best = at;
			}
		}

		return best;
	}

	private static void lights(VoyageSession s) {
		if (s.has("tmp.m8.end")) {
			return;
		}

		for (int i = 1; i <= Town.LAMPS; i++) {
			if (Lamps.lit(s, Town.lamp(i)) && !s.has("m8.relit." + i)) {
				s.set("m8.relit." + i);
				s.count("m8.relit", burning(s));

				if (s.age() > 20) {
					comes(s, i);
				}
			}
		}

		roof(s);

		if (s.near(HEDDA.at().at(), 24.0)) {
			Plea.begin(s, HEDDA);
		}

		if (s.near(NURSE.at().at(), 20.0) && s.age() > 100) {
			Plea.begin(s, NURSE);
		}

		Plea.tick(s, HEDDA);
		Plea.tick(s, NURSE);

		if (s.has("m8.saved.hedda") && s.has("c2.denn.free") && !s.has("m8.button")) {
			s.set("m8.button");
			Actor denn = s.cast("denn", "denn:bare", Where.map(280.4, 88.0, 283.6, 0.0F));
			s.walk(denn, Where.map(280.6, 88.0, 288.6, 0.0F), 4.2, () -> s.bark("denn", "m8.relight.denn"));
			s.after(110, () -> s.overhear("m8.plea.hedda", "m8.relight.button"));
		}

		// Never long without somebody after one, never more than two at once.
		if (s.every("m8.more", 300) && s.age() > 200 && Fights.alive(s, "m8.p2") == 0 && burning(s) < wanted(s)) {
			Vec3 behind = Town.near(s, s.pos(), 13.0, 180.0F) instanceof Where at ? at.at() : null;

			if (behind != null && !Lamps.safe(s, behind)) {
				Fights.wave(s, "m8.p2", "fogjaw", 2, List.of(new Where(Where.PLANET, behind, 0.0F)));
			}
		}

		if (burning(s) >= wanted(s)) {
			s.set("tmp.m8.end");
			s.music("none");
			s.after(50, () -> s.bark("mira", "m8.relight.end"));
			s.after(120, () -> Night.bell(s, 3));
			s.after(214, () -> s.bark("mira", s.has("c2.bell") ? "m8.relight.bell" : "m8.relight.bellb"));
			s.after(270, () -> s.set("tmp.m8.lit"));
		}
	}

	/** What a lamp that burns again brings. */
	private static void comes(VoyageSession s, int lamp) {
		s.sound("voyage.crowd_cheer", Where.of(Town.lamp(lamp)).at(), 0.5F, 1.2F);

		if (lamp == 6) {
			if (s.has("c2.gate")) {
				s.after(24, () -> s.bark("tarn", "m8.relight.tarn"));
			} else {
				s.set("m8.gate.late");
				s.showNow("upper.gate.shut", false);
				s.sound("voyage.door_heavy", Where.of("upper.gate").at(), 2.0F, 0.7F);
				s.after(20, () -> s.overhear("tarn", "m8.relight.late"));

				for (int i = 0; i < 6; i++) {
					Actor one = s.actor("m8.stairs." + i);

					if (one != null) {
						s.after(20 + i * 8, () -> s.walk(one, Where.of("upper.square"), 3.8, () -> s.dismiss(one.key)));
					}
				}
			}
		} else if (burning(s) < wanted(s)) {
			int count = burning(s);
			s.after(16, () -> s.bark("me", "m8.relit." + count));
		}
	}

	/** The roof comes down where he had just wanted to go. She calls him by his name. */
	private static void roof(VoyageSession s) {
		if (s.has("m8.beam")) {
			return;
		}

		Actor nilo = s.actor("nilo");
		Actor bexa = s.actor("bexa");
		Movable roof = Force.movable(s, "m8.roof");

		if (nilo == null || bexa == null || roof == null) {
			return;
		}

		if (!s.has("tmp.m8.name") && s.near(nilo.pos(), 11.0)) {
			s.set("tmp.m8.name");
			s.sound("voyage.wood_break", nilo.pos().add(0.0, 3.0, 0.0), 1.2F, 0.7F);
			s.bark("bexa", "m8.relight.nilo");
			nilo.act("").hold("");
			bexa.act("beckon");
			s.walk(bexa, Where.map(nilo.x + 0.9, 86.0, nilo.z + 0.2, 100.0F), 6.0, () -> {
				s.walk(nilo, Where.map(bexa.x + 1.3, 86.0, bexa.z - 0.9, 100.0F), 5.0, null);
				s.after(8, () -> {
					Vec3 at = nilo.pos();
					s.sound("voyage.wood_break", at, 2.0F, 0.6F);
					s.effect("dust", at.add(-0.8, 0.4, 0.4), 2.4);
					s.shake(0.4, 14);
				});
			});
			s.after(70, () -> s.bark("nilo", "m8.relight.nilo2"));
			s.after(140, () -> s.hint("hint.m8.roof"));
		}

		if (roof.actor.distance(Where.of(Town.lamp(4)).at()) > 3.6) {
			s.set("m8.beam");
			s.sound("voyage.wood_break", roof.actor.pos(), 1.0F, 1.0F);
			s.after(10, () -> s.bark("bexa", "m8.relight.bexa"));
		}
	}

	// --- The film --------------------------------------------------------------------------------------------------------

	/** Where they stop, on the way to the ship: a street that is no more. */
	private static final Vec3 ROAD = new Vec3(306.6, 84.0, 346.2);
	private static final double[][] LAMPS = {{308.9, 344.9}, {317.5, 347.5}, {326.0, 351.5}};

	/** Another night, another fog, one lamp; seen from very far down. (The small one only ever from behind.) */
	static Film film() {
		Film film = Film.of("m8.memory").stand(s -> new Where(Where.PLANET, ROAD.add(-7.6, 0.0, 0.4), -80.0F)).end(s -> new Where(Where.PLANET, MIDDLE, 90.0F)).music("none");
		film.at(0, s -> {
			s.tideHold(1.25F);
			s.tideNow();
			s.hour(18.0);
			s.sound("voyage.fog_wind", null, 0.7F, 0.8F);

			for (int i = 0; i < LAMPS.length; i++) {
				Town.thing(s, "m8.then.lamp." + i, "lamp:0", Where.map(LAMPS[i][0], 84.0, LAMPS[i][1], 0.0F)).state = 1;
			}

			Actor boy = Town.thing(s, "m8.then.boy", "child:2", new Where(Where.PLANET, ROAD, -75.0F));
			boy.named("who.m6.boy");
			boy.hold("lantern");
			boy.act("handhold");
			Actor small = Town.thing(s, "m8.then.small", "child:7", new Where(Where.PLANET, ROAD.add(0.5, 0.0, 0.8), -75.0F));
			small.scale = 0.72F;
			small.act("handhold");
			boy.ride(Town.line(ROAD.add(-3.4, 0.0, -0.7), ROAD.add(0.4, 0.0, 0.0), 96), null);
			small.ride(Town.line(ROAD.add(-3.5, 0.0, 0.05), ROAD.add(0.3, 0.0, 0.75), 96), null);
		});
		film.shot(96, Point.at(301.4, 84.8, 347.0), Point.at(310.0, 85.4, 346.2), Point.at(303.4, 84.8, 347.5), Point.at(311.0, 85.4, 346.6)).fov(0.8).grey(0.45).fadeIn(20).white().without()
				.show(62, s -> {
					// The first of the lamps behind them, or the last one before them: it goes out.
					Actor lamp = s.actor("m8.then.lamp.2");

					if (lamp != null) {
						lamp.state = 2;
						s.sound("voyage.lamp_out", lamp.pos().add(0.0, 3.0, 0.0), 1.2F, 0.9F);
					}
				});
		film.shot(66, Point.at(306.3, 84.95, 348.5), Point.at(306.6, 85.1, 346.2), Point.at(306.3, 84.95, 348.4), Point.at(306.6, 85.1, 346.2)).fov(0.66).grey(0.45).without()
				.at(0, s -> {
					stop(s, "m8.then.boy", ROAD.add(-0.1, 0.0, 0.0), 0.0F);
					stop(s, "m8.then.small", ROAD.add(0.5, 0.0, 0.8), 150.0F);
				})
				.say(4, "me", "m8.memory.1");
		// He goes down on one knee, so that it is not so far.
		film.shot(100, Point.at(306.35, 84.85, 348.1), Point.at(306.65, 84.85, 346.2), Point.at(306.4, 84.85, 348.0), Point.at(306.65, 84.85, 346.2)).fov(0.62).grey(0.4).without()
				.at(0, s -> {
					Actor boy = s.actor("m8.then.boy");

					if (boy != null) {
						boy.pose(Actor.Pose.KNEEL).act("");
						boy.yaw = -14.0F;
						boy.headYaw = -18.0F;
					}
				})
				.say(8, "m8.then.boy", "m8.memory.2");
		film.shot(120, Point.at(306.2, 84.7, 348.3), Point.at(306.6, 85.3, 346.2), Point.at(306.2, 84.7, 348.2), Point.at(306.6, 85.55, 346.2)).fov(0.7).grey(0.3).without()
				.at(6, s -> {
					Actor boy = s.actor("m8.then.boy");

					if (boy != null) {
						boy.pose(Actor.Pose.STAND).act("handsup");
					}
				})
				.show(26, s -> s.sound("voyage.lamp_on", ROAD.add(0.0, 1.4, 0.0), 0.8F, 1.2F))
				.say(16, "m8.then.boy", "m8.memory.3")
				.fadeOut(26).white()
				.at(119, s -> {
					s.dismiss("m8.then.boy");
					s.dismiss("m8.then.small");

					for (int i = 0; i < LAMPS.length; i++) {
						s.dismiss("m8.then.lamp." + i);
					}

					s.hour(21.8);
					s.tideFree();
					s.tideNow();
				});
		return film;
	}

	private static void stop(VoyageSession s, String key, Vec3 at, float yaw) {
		Actor one = s.actor(key);

		if (one != null) {
			one.endRide();
			one.at(new Where(Where.PLANET, at, yaw));
		}
	}
}
