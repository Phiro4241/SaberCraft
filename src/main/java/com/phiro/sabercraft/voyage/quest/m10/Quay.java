package com.phiro.sabercraft.voyage.quest.m10;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.quest.m9.Dusk;

/** Phase 34: the quay before it: who stands there, who comes along, a book to sign, a boat, somebody running. */
public final class Quay {
	static final String ID = "m10";
	/** How high the fog stands all that day, and where the player's boat lies on it. */
	static final float TIDE = 0.75F;
	static final Vec3 BOAT = new Vec3(348.0, VoyageSession.tideHeight(TIDE) + 0.3, 292.4);
	private static final Vec3 OTHER = new Vec3(351.2, VoyageSession.tideHeight(TIDE) + 0.3, 287.4);

	private Quay() {
	}

	/** Whether Elin is the one who was taken (else it is Wenna). */
	static boolean elinTaken(VoyageSession s) {
		return !s.has("c2.taken.wenna");
	}

	/** Whether he comes along in the second boat: only while his daughter is over there. */
	static boolean haleRides(VoyageSession s) {
		return Dusk.here(s, "hale") && elinTaken(s);
	}

	public static void stages(Quest quest) {
		quest.stage("farewell")
				.at(s -> Where.map(331.5, 86.0, 264.0, -90.0F))
				.goal(Quay::way)
				.hour(5.3, true)
				.tide(TIDE)
				.weather(0.25F)
				.music("music.voyage_farewell")
				.enter(Quay::people)
				.tick(Quay::tick)
				.talk("sefa", "m10.sefa")
				.talk("dax", "m10.dax")
				.talk("kestrel", "m10.kestrel")
				.talk("rorrak", "m10.rorrak")
				.talk("tamsin", "m10.tamsin")
				.talk("hale", "m10.hale")
				.talk("elin", "m10.elin")
				.talk("wenna", "m10.wenna")
				.talk("mira", "m10.mira")
				.talk("bo", "m10.bo")
				.talk("oswin", "m10.oswin")
				.talk("oda", "m10.oda")
				.talk("pip", "m10.pip")
				.use("m10.boat", s -> s.talk(s.has("m10.out") ? "m10.boat" : "m10.boat.first"))
				.part("sefa", "m10.out")
				.part("boat", "tmp.m10.off")
				.until(s -> s.has("m10.out") && s.has("tmp.m10.off") && !s.talking());
	}

	/** To the book first; then to the head of the slipway, down it, and to the boat. */
	private static Vec3 way(VoyageSession s) {
		if (!s.has("m10.out")) {
			Actor sefa = s.actor("sefa");
			return sefa == null ? null : sefa.pos().add(0.0, 2.3, 0.0);
		}

		Vec3 me = s.pos();
		return me.y > 82.0 && !s.near("town.slip.top", 7.0) && me.z < 276.0 ? Where.of("town.slip.top").at().add(0.0, 1.6, 0.0)
				: me.y > 79.5 ? Where.of("town.slip.middle").at().add(0.0, 1.6, 0.0) : BOAT.add(0.0, 1.8, 0.0);
	}

	private static void people(VoyageSession s) {
		if (s.has("c2.lamp.lit")) {
			s.show("town.quay.lamp.lit", true);
		}

		// By the lamp: those who stay.
		s.cast("dax", Where.map(343.65, 88.0, 264.5, 90.0F)).act("crossed");
		Actor sefa = s.cast("sefa", Where.map(338.4, 86.0, 262.8, 100.0F));
		sefa.hold("book");
		sefa.act("write");
		s.cast("mira", Where.map(335.6, 86.0, 266.0, -120.0F)).act("think");
		s.cast("oda", Where.map(329.4, 86.0, 266.0, -80.0F)).act("crossed");

		if (!s.has("c2.oswin.dead")) {
			s.cast("oswin", Where.map(328.6, 86.0, 262.4, -70.0F)).hold("rope");
		}

		if (elinTaken(s)) {
			s.cast("wenna", Where.map(347.6, 86.0, 266.0, -90.0F)).act("listen");
		} else {
			s.cast("elin", Where.map(342.05, 86.0, 266.5, 90.0F)).pose(Actor.Pose.SIT).act("count");
		}

		if (Dusk.here(s, "hale") && !haleRides(s)) {
			s.cast("hale", "town.quay.bench.seat").pose(Actor.Pose.SIT);
		}

		// By the boats: those who come along.
		s.cast("bo", Where.map(344.6, 65.5, 289.6, -60.0F)).act("lookout");
		s.cast("kestrel", Where.map(348.6, 65.5, 288.4, -110.0F)).hold("spoon");
		s.cast("rorrak", Where.map(346.7, 66.0, 288.5, -90.0F)).act("think");
		s.cast("m31", Where.map(345.6, 66.0, 288.4, -70.0F));

		if (Dusk.here(s, "tamsin")) {
			s.cast("tamsin", Where.map(342.4, 66.0, 291.6, -100.0F)).hold("rope");
		}

		if (haleRides(s)) {
			s.cast("hale", Where.map(346.4, 65.5, 289.8, -130.0F));
		}

		boat(s, "m10.own", BOAT, -90.0F);
		boat(s, "m10.other", OTHER, -90.0F);
	}

	static Actor boat(VoyageSession s, String key, Vec3 at, float yaw) {
		Actor boat = s.cast(key, "fogboat", new Where(Where.PLANET, at, yaw));
		boat.attentive = false;
		return boat;
	}

	private static void tick(VoyageSession s) {
		Vec3 me = s.pos();

		if (s.has("m10.out") && !s.has("m10.shell")) {
			Actor pip = s.actor("pip");

			if (!s.has("tmp.m10.pip") && me.y < 72.0 && me.x > 334.0) {
				// Heard before he is seen: down the whole slipway.
				s.set("tmp.m10.pip");
				pip = s.cast("pip", Where.map(327.5, 78.0, 279.5, -110.0F));
				pip.hold("shell");
				s.sound("voyage.steps_crowd", pip.pos(), 1.0F, 1.5F);
			}

			if (pip != null && s.has("tmp.m10.pip") && !s.talking()) {
				if (pip.distance(me) < 2.7) {
					pip.stop();
					s.talk("m10.pip", "pip");
				} else if (s.every("m10.runs", 12) && pip.distance(me) > 2.6) {
					Vec3 to = me.add(pip.pos().subtract(me).normalize().scale(1.9));
					s.walk(pip, new Where(Where.PLANET, new Vec3(to.x, me.y, to.z), Float.NaN), 5.0, null);
				}
			}
		}

		if (s.has("m10.shell")) {
			Actor pip = s.actor("pip");

			if (pip == null) {
				pip = s.cast("pip", Where.map(343.5, 66.0, 289.5, -80.0F));
			}

			if (!s.talking()) {
				pip.hold("");
			}

			if (s.has("m10.out") && s.spot("m10.boat") == null) {
				s.spot("m10.boat", BOAT.add(0.0, 0.7, 0.0)).text("m10.boat").radius(1.6F).reach(4.6F);
			}
		}
	}
}
