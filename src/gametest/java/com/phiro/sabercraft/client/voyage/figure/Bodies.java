package com.phiro.sabercraft.client.voyage.figure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.voyage.OfflineActor;
import com.phiro.sabercraft.voyage.Actor;

/**
 * Development tool, Phase 34: whether the bodies of two actors are in each other, as they are drawn: the pieces of each
 * (head, chest, forearms, thighs, shins) as they hold them in what they do, against the pieces of the other. Those that are
 * no people (most droids, beasts) count as round as they are said to be.
 */
public final class Bodies {
	/** At which moments of an act one looks (seconds after it began). */
	private static final float[] MOMENTS = {1.6F, 2.7F, 4.1F};
	private static final Map<String, List<List<PoseCheck.Part>>> KNOWN = new HashMap<>();

	private Bodies() {
	}

	private static List<List<PoseCheck.Part>> shape(Actor a) {
		return KNOWN.computeIfAbsent(a.look + '|' + a.pose + '|' + a.act + '|' + a.held + '|' + a.state, key -> {
			OfflineActor actor = new OfflineActor(a.look, 7, 100.0F);
			actor.pose = a.pose;
			actor.act = a.act;
			actor.held = a.held;
			actor.state = a.state;
			List<List<PoseCheck.Part>> all = new java.util.ArrayList<>();
			int at = 0;

			for (float t = 0.0F; at < MOMENTS.length; t += 0.1F) {
				actor.frame(0.1F);
				List<PoseCheck.Part> parts = PoseCheck.parts(actor);

				if (t >= MOMENTS[at]) {
					all.add(parts);
					at++;
				}
			}

			return all;
		});
	}

	/** How deep they are in each other at the worst moment (blocks), 0: not at all; and with what. */
	public record Clash(float deep, String what) {
	}

	public static final Clash NONE = new Clash(0.0F, "");

	public static Clash clash(Actor a, Actor b) {
		double off = Math.hypot(a.x - b.x, a.z - b.z);

		if (off > 2.6 || Math.abs(a.y - b.y) > 2.4) {
			return NONE;
		}

		List<List<PoseCheck.Part>> one = shape(a);
		List<List<PoseCheck.Part>> two = shape(b);

		if (one.getFirst().isEmpty() || two.getFirst().isEmpty()) {
			// (Something round among them.)
			boolean level = a.y < b.y + b.height * b.scale - 0.05 && b.y < a.y + a.height * a.scale - 0.05;
			float deep = level ? (float) ((a.radius * a.scale + b.radius * b.scale) * 0.8 - off) : 0.0F;
			return deep > 0.0F ? new Clash(deep, "body") : NONE;
		}

		Clash worst = NONE;

		for (int i = 0; i < MOMENTS.length; i++) {
			worst = deeper(worst, points(a, one.get(i), b, two.get(i)));
			worst = deeper(worst, points(b, two.get(i), a, one.get(i)));
		}

		return worst;
	}

	private static Clash deeper(Clash one, Clash two) {
		return two.deep > one.deep ? two : one;
	}

	/** The points of one's pieces in the pieces of the other. */
	private static Clash points(Actor a, List<PoseCheck.Part> from, Actor b, List<PoseCheck.Part> in) {
		double ca = Math.cos(Math.toRadians(a.yaw));
		double sa = Math.sin(Math.toRadians(a.yaw));
		double cb = Math.cos(Math.toRadians(b.yaw));
		double sb = Math.sin(Math.toRadians(b.yaw));
		Clash worst = NONE;

		for (PoseCheck.Part part : from) {
			for (int k = 0; k < 75; k++) {
				double[] p = part.at(k % 3 - 1, k / 15 / 2.0 - 1.0, k / 3 % 5 / 2.0 - 1.0, 0.0);
				double x = a.x + a.scale * (ca * p[0] - sa * p[2]) - b.x;
				double y = a.y + a.scale * p[1] - b.y;
				double z = a.z + a.scale * (sa * p[0] + ca * p[2]) - b.z;
				double lx = (cb * x + sb * z) / b.scale;
				double ly = y / b.scale;
				double lz = (-sb * x + cb * z) / b.scale;

				for (PoseCheck.Part other : in) {
					float deep = other.depth(lx, ly, lz) * b.scale;

					if (deep > worst.deep) {
						worst = new Clash(deep, part.name() + " in " + other.name());
					}
				}
			}
		}

		return worst;
	}

	/** The lowest and the highest point of somebody as drawn, over the place they are set to. */
	public static float[] reach(Actor a) {
		float low = Float.MAX_VALUE;
		float high = -Float.MAX_VALUE;

		for (List<PoseCheck.Part> parts : shape(a)) {
			for (PoseCheck.Part part : parts) {
				for (int k = 0; k < 8; k++) {
					double[] p = part.at((k & 1) * 2 - 1, (k >> 1 & 1) * 2 - 1, (k >> 2 & 1) * 2 - 1, 0.0);
					low = Math.min(low, (float) p[1] * a.scale);
					high = Math.max(high, (float) p[1] * a.scale);
				}
			}
		}

		return new float[] {low, Mth.clamp(high, low, 9.0F)};
	}
}
