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
import com.phiro.sabercraft.voyage.force.Movable;

/**
 * Phase 34: every lamp of the town goes out at once. Those who shot at each other a minute ago stand
 * back to back on the square; and the player learns what a blade is good for besides. Then through
 * the dark from lamp to lamp, each with somebody beside it.
 */
final class Darkness {
	static final Vec3 MIDDLE = new Vec3(281.2, 87.0, 240.4);
	/** Those who stand in the ring: look, what they hold. The helmets among them are no accident. */
	private static final String[][] RING = {{"woman:5", "broom"}, {"storm:3", "rifle"}, {"docker:6", "hammer"}, {"old:4", "lantern"}, {"storm:8", "rifle"}, {"child:2", "doll"}, {"farmer:1", "hammer"}, {"storm:12", "rifle"}, {"woman:7", ""}};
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

	private static Where place(int i) {
		double angle = Math.PI * 2.0 * i / RING.length + 0.2;
		double x = MIDDLE.x + Math.cos(angle) * WIDE;
		double z = MIDDLE.z + Math.sin(angle) * WIDE;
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
			Actor one = Town.thing(s, "m8.ring." + i, RING[i][0], place(i));
			one.hold(RING[i][1]);
			one.act(RING[i][0].startsWith("child") ? "cower" : "");
		}

		if (s.has("c2.denn.free")) {
			Actor denn = s.cast("denn", "denn:bare", new Where(Where.PLANET, MIDDLE.add(-1.2, 0.0, 1.1), 60.0F));
			denn.hold("rifle");
		}

		List<Actor> jaws = Fights.pack(s, "m8.dark", "fogjaw", JAWS, new Where(Where.PLANET, MIDDLE.add(-9.0, 0.0, 2.0), 0.0F));

		for (int i = 0; i < jaws.size(); i++) {
			double angle = Math.PI * 2.0 * i / jaws.size() + 0.5;
			Where at = ground(s, MIDDLE.add(Math.cos(angle) * 9.5, 0.0, Math.sin(angle) * 9.5));
			jaws.get(i).at(at);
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

	private static Where ground(VoyageSession s, Vec3 at) {
		double floor = s.ways(Where.PLANET).floor(at.x, at.y + 0.5, at.z, 2.5);
		return Where.map(at.x, Double.isNaN(floor) ? at.y : floor, at.z, 0.0F);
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
		woman.pose(Actor.Pose.KNEEL).act("haul");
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
				double far = ring + i % 3 * 0.9;
				s.walk(jaw, ground(s, MIDDLE.add(Math.cos(angle) * far, 0.0, Math.sin(angle) * far)), 1.5, null);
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
				Vec3 way = jaw.pos().subtract(MIDDLE).normalize();
				Fights.calm(jaw);
				s.sound("voyage.jaw_yelp", jaw.eye(), 1.0F, 0.8F + i * 0.06F);
				s.walk(jaw, ground(s, jaw.pos().add(way.x * 16.0, 0.0, way.z * 16.0)), 6.0, () -> s.dismiss(jaw.key));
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

	// --- From lamp to lamp -----------------------------------------------------------------------------------------------

	private static final Plea.Case HEDDA = new Plea.Case("hedda", "old:9", "broom", Where.map(281.8, 88.0, 291.4, 0.0F), Where.map(280.4, 88.0, 286.2, 0.0F), 2);
	private static final Plea.Case NURSE = new Plea.Case("carrier", "man:8", "", Where.map(272.6, 87.0, 246.0, 0.0F), Where.of("town.medic"), 2);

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
				Actor one = Town.thing(s, "m8.stairs." + i, List.of("woman:3", "old:5", "man:4", "child:5", "farmer:2", "woman:8").get(i), Where.map(243.2 - i * 0.7, 98.0, 237.4 + i % 3 * 0.9, 90.0F));
				one.act(i % 2 == 0 ? "beckon" : "knock");
			}

			s.cast("tarn", Where.map(225.4, 100.0, 238.2, -90.0F)).act("think");
		} else {
			Actor tarn = s.cast("tarn", Where.map(256.4, 91.0, 238.8, -60.0F));
			tarn.hold("lantern");
			tarn.act("beckon");
		}

		Fights.pack(s, "m8.p1", "fogjaw", Night.many(s, 2), Where.map(283.4, 86.0, 266.8, 0.0F));
	}

	/** The stall of the two: its roof lies on what holds the lamp; pulled aside, the lamp can be reached. */
	private static void stall(VoyageSession s) {
		Vec3 lamp = Where.of(Town.lamp(4)).at();

		if (s.has("m8.beam")) {
			return;
		}

		Actor nilo = s.cast("nilo", Where.map(lamp.x + 1.6, 86.0, lamp.z - 2.8, 150.0F));
		nilo.act("haul");
		s.cast("bexa", Where.map(lamp.x + 3.6, 86.0, lamp.z - 0.6, 90.0F)).act("handsup");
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
			Actor denn = s.cast("denn", "denn:bare", Where.map(284.2, 88.0, 287.6, 30.0F));
			s.walk(denn, Where.map(281.0, 88.0, 288.0, 160.0F), 4.2, () -> s.bark("denn", "m8.relight.denn"));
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
				s.sound("voyage.door_heavy", Where.of("town.upper.gate").at(), 2.0F, 0.7F);
				s.after(20, () -> s.overhear("tarn", "m8.relight.late"));

				for (int i = 0; i < 6; i++) {
					Actor one = s.actor("m8.stairs." + i);

					if (one != null) {
						s.after(20 + i * 8, () -> s.walk(one, Where.of("town.upper.square"), 3.8, () -> s.dismiss(one.key)));
					}
				}
			}
		} else if (lamp != 4) {
			s.after(16, () -> s.bark("me", "m8.relit." + lamp));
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
			bexa.act("haul");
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

	private static final Vec3 ROAD = new Vec3(343.0, 84.0, 361.2);

	/** Another night, another fog, one lamp; seen from very far down. */
	static Film film() {
		Film film = Film.of("m8.memory").stand(s -> new Where(Where.PLANET, ROAD.add(-7.0, 0.0, 2.4), -90.0F)).end(s -> new Where(Where.PLANET, MIDDLE, 90.0F)).music("none");
		film.at(0, s -> {
			s.tideHold(1.27F);
			s.tideNow();
			s.sound("voyage.fog_wind", null, 0.7F, 0.8F);
			Actor boy = Town.thing(s, "m8.then.boy", "child:2", new Where(Where.PLANET, ROAD, -90.0F));
			boy.named("who.m6.boy");
			boy.hold("lantern");
			boy.act("handhold");
			Actor small = Town.thing(s, "m8.then.small", "child:7", new Where(Where.PLANET, ROAD.add(-0.15, 0.0, 0.62), -90.0F));
			small.scale = 0.72F;
			small.act("handhold");
			boy.ride(Town.line(ROAD.add(-1.6, 0.0, 0.0), ROAD.add(2.2, 0.0, 0.0), 86), null);
			small.ride(Town.line(ROAD.add(-1.75, 0.0, 0.62), ROAD.add(2.05, 0.0, 0.62), 86), null);
		});
		film.shot(86, Point.at(339.0, 84.8, 362.6), Point.at(345.4, 85.1, 361.2), Point.at(341.4, 84.8, 362.5), Point.at(347.4, 85.1, 361.2)).fov(0.86).grey(0.45).fadeIn(20).white().without();
		film.shot(66, Point.at(346.1, 85.5, 361.0), Point.at(345.05, 84.95, 361.85), Point.at(346.0, 85.45, 361.1), Point.at(345.05, 84.95, 361.85)).fov(0.66).grey(0.45).without()
				.at(0, s -> {
					stop(s, "m8.then.boy", 0.0, -30.0F);
					stop(s, "m8.then.small", 0.62, -140.0F);
				})
				.say(4, "me", "m8.memory.1");
		// He goes down on one knee, so that it is not so far.
		film.shot(100, Point.at(344.4, 84.95, 362.4), Point.at(345.3, 85.1, 361.1), Point.at(344.5, 84.95, 362.3), Point.at(345.3, 85.1, 361.1)).fov(0.66).grey(0.4).without()
				.at(0, s -> {
					Actor boy = s.actor("m8.then.boy");

					if (boy != null) {
						boy.pose(Actor.Pose.KNEEL).act("");
						boy.yaw = 20.0F;
						boy.headYaw = 20.0F;
					}
				})
				.say(8, "m8.then.boy", "m8.memory.2");
		film.shot(120, Point.at(344.9, 84.8, 361.95), Point.at(345.4, 85.5, 361.0), Point.at(344.95, 84.8, 361.85), Point.at(345.3, 86.3, 361.0)).fov(0.7).grey(0.3).without()
				.at(14, s -> {
					Actor boy = s.actor("m8.then.boy");

					if (boy != null) {
						boy.pose(Actor.Pose.STAND).act("light");
					}
				})
				.show(26, s -> s.sound("voyage.lamp_on", ROAD.add(2.2, 2.0, 0.0), 0.8F, 1.2F))
				.say(16, "m8.then.boy", "m8.memory.3")
				.fadeOut(26).white()
				.at(119, s -> {
					s.dismiss("m8.then.boy");
					s.dismiss("m8.then.small");
					s.tideFree();
					s.tideNow();
				});
		return film;
	}

	private static void stop(VoyageSession s, String key, double side, float yaw) {
		Actor one = s.actor(key);

		if (one != null) {
			one.endRide();
			one.at(new Where(Where.PLANET, ROAD.add(2.2, 0.0, side), yaw));
		}
	}
}
