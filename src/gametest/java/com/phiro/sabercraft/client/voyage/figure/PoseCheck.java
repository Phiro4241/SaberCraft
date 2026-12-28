package com.phiro.sabercraft.client.voyage.figure;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.voyage.OfflineActor;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Gestures;

/**
 * Development tool, Phase 34: whether a body cuts into itself. Every act and every gesture is gone through standing and sitting;
 * how deep hands and forearms are in the head, in the trunk and in each other is told where it is more than one sees.
 */
public final class PoseCheck {
	private static final String[] ACTS = {"", "talk", "talk.ask", "talk.loud", "talk.low", "talk.sad", "talk.warm", "listen", "laugh", "shrug", "nod", "shakehead", "point", "wave", "think", "crossed", "hips", "read", "write",
			"type", "tinker", "repair", "weld", "hammer", "sweep", "scrub", "steer", "drink", "eat", "cook", "pour", "serve", "carry", "push", "fish", "mend", "crank", "play", "sing", "dance", "pray", "light", "lookout",
			"sleep", "cry", "hug", "cower", "handsup", "hum", "count", "salute", "kneelhurt", "sit_floor", "whistle", "paint", "open", "touch", "knock", "beckon", "stretch", "warm", "smoke", "trade", "weigh"};

	private PoseCheck() {
	}

	/** Whether there is a thing of that name for the hand. */
	public static boolean knows(String thing) {
		return Things.of(thing) != null;
	}

	private static void none(OfflineActor actor) {
		actor.draw(new MeshBuilder((layer, p, nx, ny, nz, colours, mode, fixed, anim, samples) -> {
		}), 0, Vec3.ZERO);
	}

	/** How deep a point of the rig's space is in a box fastened to a bone; 0: it is not in it. */
	private static float depth(float[] m, int bone, float x, float y, float z, float w, float y0, float y1, float d) {
		int o = bone * Rig.N;
		float dx = x - m[o + 9];
		float dy = y - m[o + 10];
		float dz = z - m[o + 11];
		float lx = m[o] * dx + m[o + 1] * dy + m[o + 2] * dz;
		float ly = m[o + 3] * dx + m[o + 4] * dy + m[o + 5] * dz;
		float lz = m[o + 6] * dx + m[o + 7] * dy + m[o + 8] * dz;
		return Math.max(0.0F, Math.min(Math.min(w - Math.abs(lx), d - Math.abs(lz)), Math.min(ly - y0, y1 - ly)));
	}

	/** The deepest of the points of a hand or a forearm. */
	private static float deepest(Motion m, int bone, float half, float from, float to, boolean palm, java.util.function.ToDoubleFunction<float[]> depth) {
		float[] r = m.rig.m;
		int o = bone * Rig.N;
		double worst = 0.0;

		for (int i = 0; i <= 4; i++) {
			float along = from + (to - from) * i / 4.0F;

			for (int a = -1; a <= 1; a++) {
				for (int b = -1; b <= 1; b++) {
					// (A palm runs along z, a forearm down y.)
					float x = a * half;
					float y = palm ? b * half : -along;
					float z = palm ? along : b * half;
					worst = Math.max(worst, depth.applyAsDouble(new float[] {r[o] * x + r[o + 3] * y + r[o + 6] * z + r[o + 9], r[o + 1] * x + r[o + 4] * y + r[o + 7] * z + r[o + 10],
							r[o + 2] * x + r[o + 5] * y + r[o + 8] * z + r[o + 11]}));
				}
			}
		}

		return (float) worst;
	}

	private record Case(String act, String held, float seconds, boolean show) {
	}

	public static int run(String look, float most) {
		List<Case> cases = new ArrayList<>();

		for (String act : ACTS) {
			cases.add(new Case(act, act.equals("drink") ? "mug" : "", 8.0F, false));
		}

		for (Gestures.Gesture gesture : Gestures.all()) {
			if (!gesture.acts()) {
				cases.add(new Case("!" + gesture.name(), gesture.thing() ? "cup" : "", gesture.seconds() + 0.4F, true));
			}
		}

		int bad = 0;

		for (Case one : cases) {
			for (Actor.Pose pose : new Actor.Pose[] {Actor.Pose.STAND, Actor.Pose.SIT}) {
				Figures.testTable = pose == Actor.Pose.SIT ? 0.77F : 1.0F;
				OfflineActor actor = new OfflineActor(look, 7, 100.0F);
				actor.pose = pose;
				actor.act = "listen";
				actor.held = "";

				for (int i = 0; i < 40; i++) {
					actor.frame(0.025F);
					none(actor);
				}

				actor.act = one.act;
				actor.held = one.held;
				actor.actAge = 0.0F;
				float[] worst = new float[4];
				float[] at = new float[4];

				for (float t = 0.0F; t < one.seconds; t += 0.05F) {
					actor.frame(0.05F);
					none(actor);
					Motion m = (Motion) actor.view.kept;
					Build b = m.b;
					float[] r = m.rig.m;

					for (int side = 0; side < 2; side++) {
						int palm = side == 0 ? Rig.PALM_R : Rig.PALM_L;
						int fore = palm - 1;
						int otherPalm = side == 0 ? Rig.PALM_L : Rig.PALM_R;
						float hand = b.handW * 0.8F;
						java.util.function.ToDoubleFunction<float[]> head = p -> depth(r, Rig.HEAD, p[0], p[1], p[2], b.headW, 0.0F, b.headH, b.headD);
						java.util.function.ToDoubleFunction<float[]> trunk = p -> depth(r, Rig.CHEST, p[0], p[1], p[2], b.chestW, -b.torso * 0.42F, b.torso * 0.5F, b.chestD);
						float[] now = {Math.max(deepest(m, palm, hand, -0.05F, 0.07F, true, head), deepest(m, fore, b.foreW * 0.8F, 0.08F, b.fore, false, head)), deepest(m, palm, hand, -0.05F, 0.07F, true, trunk),
								deepest(m, fore, b.foreW * 0.8F, 0.1F, b.fore, false, trunk),
								deepest(m, palm, hand * 0.8F, -0.04F, 0.05F, true, p -> {
									int o = otherPalm * Rig.N;
									float dx = p[0] - r[o + 9];
									float dy = p[1] - r[o + 10];
									float dz = p[2] - r[o + 11];
									float lx = r[o] * dx + r[o + 1] * dy + r[o + 2] * dz;
									float ly = r[o + 3] * dx + r[o + 4] * dy + r[o + 5] * dz;
									float lz = r[o + 6] * dx + r[o + 7] * dy + r[o + 8] * dz;
									return Math.max(0.0F, Math.min(hand - Math.abs(lx), Math.min(hand - Math.abs(ly), 0.055F - Math.abs(lz))));
								})};

						for (int i = 0; i < 4; i++) {
							if (now[i] > worst[i]) {
								worst[i] = now[i];
								at[i] = t;
							}
						}
					}
				}

				if (worst[0] > most || worst[1] > most * 1.6F || worst[2] > most * 2.4F || worst[3] > most * 1.4F) {
					bad++;
					System.out.printf(Locale.ROOT, "%-14s %-5s head %.3f (%.1f s)  hand in trunk %.3f (%.1f s)  arm in trunk %.3f (%.1f s)  hand in hand %.3f (%.1f s)%n", one.act, pose, worst[0], at[0], worst[1], at[1], worst[2],
							at[2], worst[3], at[3]);
				}
			}
		}

		System.out.println(bad + " of " + cases.size() * 2 + " cut into themselves (" + look + ")");
		return bad;
	}
}
