package com.phiro.sabercraft.voyage.quest.s6;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Finds;
import com.phiro.sabercraft.voyage.Ground;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: a trail of boots over the dunes, from a fighter that came down to somebody who paints; and two others who read it. */
public final class Boots {
	/** From the fighter over the cold box to the birds' street. */
	private static final double[][] WAY = {{527.0, 51.5}, {520.1, 47.7}, {513.3, 44.0}, {507.5, 41.5}, {503.4, 37.9}, {499.4, 36.2}, {491.2, 34.5}, {480.5, 33.5}, {466.5, 33.5}, {452.5, 33.5}, {443.5, 33.0}, {439.4, 30.0}, {435.0, 27.2}};
	/** Somebody else's, from the cold box to nowhere. */
	private static final double[][] OTHER = {{503.6, 33.0}, {508.4, 29.6}, {514.4, 27.2}, {520.8, 26.4}};
	private static final double STEP = 2.1;
	private static final double SEEN = 22.0;
	/** Where each print lies (the land is always the same). */
	private static final Map<String, double[]> LIES = new ConcurrentHashMap<>();
	public static final Where PAINTS = Where.map(431.3, 66.0, 25.5, 178.0F);
	static final Where DOCK = Where.map(328.4, 80.0, 230.0, 32.0F);

	private Boots() {
	}

	private static double length(double[][] way) {
		double sum = 0.0;

		for (int i = 0; i + 1 < way.length; i++) {
			sum += Math.hypot(way[i + 1][0] - way[i][0], way[i + 1][1] - way[i][1]);
		}

		return sum;
	}

	/** x, z and the way they walk. */
	private static double[] at(double[][] way, double along) {
		for (int i = 0; i + 1 < way.length; i++) {
			double dx = way[i + 1][0] - way[i][0];
			double dz = way[i + 1][1] - way[i][1];
			double far = Math.hypot(dx, dz);

			if (along <= far || i + 2 == way.length) {
				double t = Math.min(1.0, along / far);
				return new double[] {way[i][0] + dx * t, way[i][1] + dz * t, Math.toDegrees(Math.atan2(-dx, dz))};
			}

			along -= far;
		}

		return new double[] {way[0][0], way[0][1], 0.0};
	}

	private static Vec3 ground(VoyageSession s, double x, double z) {
		double top = Ground.at(x, z);
		double floor = s.ways(Where.PLANET).floor(x, top + 1.0, z, 4.0);
		return new Vec3(x, Double.isNaN(floor) ? top : floor, z);
	}

	/** What of the two trails is near enough to be seen lies there: from the start, whether one knows yet whose they are or not. */
	public static void prints(VoyageSession s) {
		if (s.time() % 10 == 2 && s.on(Where.PLANET)) {
			lay(s, "s6.boot.", WAY, 0);
			lay(s, "s6.left.", OTHER, 1);
		}
	}

	/** The player follows them. */
	public static void trail(VoyageSession s) {
		prints(s);

		if (s.time() % 10 != 2 || !s.on(Where.PLANET)) {
			return;
		}

		double[] end = at(OTHER, length(OTHER));

		if (!s.has("s6.a.left") && s.near(new Vec3(end[0], s.pos().y, end[1]), 4.0)) {
			s.set("s6.a.left");
			Finds.say(s, "s6.a.left");
		}

		if (!s.has("s6.a.box") && s.near("wilds.coldbox", 4.5)) {
			s.set("s6.a.box");
			Finds.say(s, "s6.a.box");
		}
	}

	private static void lay(VoyageSession s, String prefix, double[][] way, int variant) {
		int n = (int) (length(way) / STEP);

		for (int i = 0; i <= n; i++) {
			double[] p = at(way, i * STEP);
			String key = prefix + i;
			double off = Math.hypot(p[0] - s.pos().x, p[1] - s.pos().z);

			if (off < SEEN && s.actor(key) == null) {
				// (Every few steps they stood still and turned round.)
				float yaw = (float) p[2] + (i % 7 == 6 ? 150.0F : 0.0F);
				double[] flat = LIES.computeIfAbsent(key, k -> flat(p[0], p[1], yaw));

				if (flat.length == 0) {
					continue;
				}

				Actor print = s.cast(key, "prop:w_boots:" + variant, new Where(Where.PLANET, new Vec3(flat[0], Ground.seen(flat[0], flat[1]), flat[1]), yaw));
				print.attentive = false;
				print.name = "";
			} else if (off > SEEN + 6.0 && s.actor(key) != null) {
				s.dismiss(key);
			}
		}
	}

	/** Prints are seen where the ground is level under both feet: the nearest such place, or nothing (there the wind was). */
	private static double[] flat(double x, double z, float yaw) {
		for (double far = 0.0; far < 1.5; far += 0.25) {
			for (int k = 0; k < (far == 0.0 ? 1 : 12); k++) {
				double px = x + Math.cos(k * Math.PI / 6.0) * far;
				double pz = z + Math.sin(k * Math.PI / 6.0) * far;

				if (level(px, pz, yaw)) {
					return new double[] {px, pz};
				}
			}
		}

		return new double[0];
	}

	private static boolean level(double x, double z, float yaw) {
		double y = Ground.seen(x, z);
		double a = Math.toRadians(yaw);

		for (int i = 0; i < 6; i++) {
			double along = i < 3 ? -0.36 + (i - 1) * 0.24 : 0.36 + (i - 4) * 0.24;
			double side = i < 3 ? 0.15 : -0.15;

			if (Math.abs(Ground.seen(x + Math.cos(a) * side - Math.sin(a) * along, z + Math.sin(a) * side + Math.cos(a) * along) - y) > 0.03) {
				return false;
			}
		}

		return true;
	}

	/** The nearest step of the trail before one, for whoever has lost it. */
	public static Vec3 ahead(VoyageSession s) {
		double best = Double.MAX_VALUE;
		double found = 0.0;

		for (double a = 0.0; a < length(WAY); a += STEP) {
			double[] p = at(WAY, a);
			double off = Math.hypot(p[0] - s.pos().x, p[1] - s.pos().z);

			if (off < best) {
				best = off;
				found = a;
			}
		}

		double[] p = at(WAY, Math.min(length(WAY), found + 12.0));
		return ground(s, p[0], p[1]).add(0.0, 1.0, 0.0);
	}

	// --- Who made it ---------------------------------------------------------------------------------------------------------------

	public static Actor vesko(VoyageSession s, Where where, String name) {
		Actor vesko = s.cast("vesko", "man:5", where).named(name);
		vesko.hold("");
		vesko.act("paint");
		return vesko;
	}

	// --- Who else reads it ------------------------------------------------------------------------------------------------------------

	public static void scouts(VoyageSession s) {
		Actor one = s.cast("s6.scout", "scout", Where.map(441.5, 62.9, 32.5, 90.0F)).named("who.s6.scout");
		Actor two = s.cast("s6.scout2", "scout", Where.map(443.6, 62.4, 33.4, 90.0F)).named("who.s6.scout2");
		one.hold("");
		two.hold("rifle");
		s.walk(one, Where.map(434.4, 66.0, 27.6, 100.0F), 1.5, null);
		s.walk(two, Where.map(436.2, 66.0, 28.8, 100.0F), 1.5, null);
	}

	/** They stop a few steps before whoever stands in their way, not under their nose. */
	public static void halt(VoyageSession s) {
		if (s.has("s6.scouts.gone")) {
			return;
		}

		for (String key : List.of("s6.scout", "s6.scout2")) {
			Actor actor = s.actor(key);

			if (actor != null && actor.walking() && s.near(actor.pos(), key.equals("s6.scout") ? 2.7 : 3.8)) {
				actor.stop();
				actor.lookAt(s.eye(), 180.0F, true);
			}
		}
	}

	public static void leave(VoyageSession s) {
		for (String key : List.of("s6.scout", "s6.scout2")) {
			Actor actor = s.actor(key);

			if (actor != null) {
				s.walk(actor, Where.map(447.0, 60.8, 33.5, -90.0F), 1.9, () -> s.dismiss(key));
			}
		}
	}

	public static void fight(VoyageSession s) {
		for (String key : List.of("s6.scout", "s6.scout2")) {
			Actor actor = s.actor(key);

			if (actor != null) {
				Where where = actor.where();
				s.dismiss(key);
				Fights.attack(Fights.group(Fights.foe(s, key + ".foe", "scout", where), "s6.scouts"));
			}
		}
	}
}
