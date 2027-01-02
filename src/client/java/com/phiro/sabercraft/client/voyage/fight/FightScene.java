package com.phiro.sabercraft.client.voyage.fight;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.voyage.fight.Foe;

/**
 * Phase 34: what of a fight is drawn in the world beside the figures: bolts between others, waves
 * along the ground, the ground a blow will hit, a thrown blade, the line of a long rifle, shields,
 * the small light when a blow begins.
 */
final class FightScene {
	/** Something drawn for a while. */
	private static final class Drawn {
		final String what;
		final Vec3 from;
		final Vec3 to;
		final double size;
		final int ticks;
		final int colour;
		int age;

		Drawn(String what, Vec3 from, Vec3 to, double size, int ticks, int colour) {
			this.what = what;
			this.from = from;
			this.to = to;
			this.size = size;
			this.ticks = ticks;
			this.colour = colour;
		}
	}

	private static final List<Drawn> ALL = new ArrayList<>();

	private FightScene() {
	}

	static void init() {
		VoyageClient.on("draw", FightScene::take);
		ActorScene.layer(FightScene::draw);
	}

	private static void take(CompoundTag tag) {
		Vec3 from = VoyageClient.at(tag);

		if (tag.getStringOr("what", "").equals("disc.off")) {
			ALL.removeIf(drawn -> drawn.what.equals("disc"));
		} else if (from != null) {
			ALL.add(new Drawn(tag.getStringOr("what", ""), from, new Vec3(tag.getDoubleOr("tx", from.x), tag.getDoubleOr("ty", from.y), tag.getDoubleOr("tz", from.z)),
					tag.getDoubleOr("size", 1.0), Math.max(1, tag.getIntOr("ticks", 10)), tag.getIntOr("colour", 0xFFFFFF)));
		}
	}

	static void clear() {
		ALL.clear();
	}

	static void tick(Minecraft client) {
		ALL.removeIf(drawn -> ++drawn.age > drawn.ticks);
	}

	static void leapt(Vec3 at) {
		ALL.add(new Drawn("ring", at.add(0.0, 0.1, 0.0), at, 1.6, 8, 0x9CC8E8));
		FightFx.sound("voyage.force_leap", 0.9F, 1.0F, null);
	}

	private static void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		for (Drawn drawn : ALL) {
			Vec3 from = drawn.from.subtract(corner);
			Vec3 to = drawn.to.subtract(corner);
			float t = Mth.clamp((drawn.age + partial) / drawn.ticks, 0.0F, 1.0F);

			switch (drawn.what) {
				case "bolt" -> {
					Vec3 head = from.lerp(to, t);
					double length = from.distanceTo(to);
					Vec3 tail = from.lerp(to, Math.max(0.0, t - 1.6 / Math.max(1.0, length)));
					streak(b, tail, head, eye, 0.045F, 0xFF000000 | drawn.colour);
					streak(b, tail.lerp(head, 0.2), head, eye, 0.018F, 0xFFFFFFFF);
				}
				case "ring" -> wave(b, from, (float) drawn.size * (1.0F - (1.0F - t) * (1.0F - t)), (1.0F - t) * 0.8F, drawn.colour, 0.35F);
				// A shock wave that runs outwards evenly: where it is drawn it hits.
				case "wave" -> wave(b, from, (float) drawn.size * t, Math.min(1.0F, (1.0F - t) * 3.0F), drawn.colour, 0.6F);
				case "zone" -> zone(b, from, to, (float) drawn.size, t, drawn.colour);
				case "throw" -> blade(b, from, to, drawn.age + partial, partial, eye, drawn.colour);
				case "disc" -> disc(b, com.phiro.sabercraft.voyage.fight.RingDuelist.path(from, to, drawn.age + partial), 0.55F, 0xFF2A22, drawn.age + partial);
				case "shield" -> {
					Vec3 at = from.lerp(to, t);
					disc(b, at, 0.5F, drawn.colour, drawn.age + partial);
				}
				case "salt" -> {
					// A lump thrown in a high bow, crumbs behind it.
					for (int i = 0; i < 4; i++) {
						float at = Math.max(0.0F, t - i * 0.03F);
						Vec3 p = from.lerp(to, at).add(0.0, from.distanceTo(to) * 0.9 * at * (1.0F - at), 0.0);
						glow(b, (i == 0 ? 0xF0000000 : 0x60000000) | drawn.colour).sphere(v(p), (float) drawn.size * (1.0F - i * 0.2F), 7, 5);
						b.white();
					}
				}
				case "gust" -> gust(b, from, to, (float) drawn.size, t, eye, drawn.colour);
				case "tug" -> {
					// Runs from there to the hand.
					for (int i = 0; i < 5; i++) {
						float at = Math.max(0.0F, t * 1.4F - i * 0.1F);

						if (at < 1.0F) {
							ringAt(b, from.lerp(to, at), to.subtract(from).normalize(), (float) drawn.size * (1.0F - at * 0.6F), 0.03F, Math.round((1.0F - t) * 170.0F) << 24 | drawn.colour);
						}
					}
				}
				case "plate.comes", "plate.holds", "plate.sinks", "plate.link" -> plate(b, drawn.what, from, to, (float) drawn.size, drawn.age + partial, drawn.ticks, eye, drawn.colour);
				case "pulse" -> pulse(b, from, (float) drawn.size, t, drawn.colour);
				default -> {
				}
			}
		}

		for (ActorView actor : ActorScene.actors()) {
			int state = actor.state();

			if ((state & Foe.LASER) != 0) {
				line(b, actor, (state & Foe.WARNED) != 0, eye, corner);
			} else if ((state & Foe.WARNED) != 0 && actor.distance < 24.0) {
				glint(b, actor, (state & Foe.BREAKS) != 0, eye);
			}

			if ((state & Foe.SHIELD) != 0) {
				shield(b, actor);
			}
		}
	}

	private static MeshBuilder glow(MeshBuilder b, int argb) {
		return b.layer(MeshBuilder.Layer.GLOW).fullBright().noLight().twoSided(true).fit(InteriorAtlas.WHITE).colourAlpha(argb);
	}

	/** A strip from one point to another turned to the eye. */
	static void streak(MeshBuilder b, Vec3 from, Vec3 to, Vec3 eye, float half, int argb) {
		Vec3 way = to.subtract(from);

		if (way.lengthSqr() < 1.0E-6) {
			return;
		}

		Vec3 side = way.cross(eye.subtract(from)).normalize().scale(half);
		glow(b, argb);
		b.poly(List.of(v(from.add(side)), v(from.subtract(side)), v(to.subtract(side)), v(to.add(side))));
		b.white();
	}

	private static Vector3f v(Vec3 at) {
		return new Vector3f((float) at.x, (float) at.y, (float) at.z);
	}

	static void ring(MeshBuilder b, Vec3 at, float radius, float wide, int argb) {
		if (argb >>> 24 > 3) {
			glow(b, argb).ring((float) at.x, (float) at.y + 0.04F, (float) at.z, Math.max(0.01F, radius - wide), radius, 28, true);
			b.white();
		}
	}

	/** A ring that stands across a way. */
	private static void ringAt(MeshBuilder b, Vec3 at, Vec3 way, float radius, float wide, int argb) {
		if (argb >>> 24 < 4 || radius < 0.02F) {
			return;
		}

		Vec3 side = Math.abs(way.y) > 0.95 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(-way.z, 0.0, way.x).normalize();
		Vec3 up = side.cross(way).normalize();
		glow(b, argb);
		int segments = 20;

		for (int i = 0; i < segments; i++) {
			float a0 = i * Mth.TWO_PI / segments;
			float a1 = (i + 1) * Mth.TWO_PI / segments;
			Vec3 d0 = side.scale(Mth.cos(a0)).add(up.scale(Mth.sin(a0)));
			Vec3 d1 = side.scale(Mth.cos(a1)).add(up.scale(Mth.sin(a1)));
			b.poly(List.of(v(at.add(d0.scale(radius))), v(at.add(d1.scale(radius))), v(at.add(d1.scale(radius - wide))), v(at.add(d0.scale(radius - wide)))));
		}

		b.white();
	}

	/** The push: rings of pressed air that run ahead and widen. */
	private static void gust(MeshBuilder b, Vec3 from, Vec3 to, float size, float t, Vec3 eye, int rgb) {
		Vec3 way = to.subtract(from).normalize();

		for (int i = 0; i < 4; i++) {
			float at = t * 1.25F - i * 0.11F;

			if (at > 0.02F && at < 1.0F) {
				int alpha = Math.round((1.0F - at) * (i == 0 ? 190.0F : 90.0F));
				ringAt(b, from.lerp(to, at), way, 0.25F + size * at, i == 0 ? 0.09F : 0.05F, alpha << 24 | rgb);
			}
		}
	}

	/** A ring on the ground. */
	private static void wave(MeshBuilder b, Vec3 at, float radius, float much, int rgb, float wide) {
		int alpha = Math.round(Mth.clamp(much, 0.0F, 1.0F) * 255.0F);

		if (alpha < 6 || radius < 0.05F) {
			return;
		}

		glow(b, alpha << 24 | rgb).ring((float) at.x, (float) at.y + 0.06F, (float) at.z, Math.max(0.01F, radius - wide * 0.4F), radius, 36, true);
		glow(b, alpha / 3 << 24 | rgb).ring((float) at.x, (float) at.y + 0.05F, (float) at.z, Math.max(0.01F, radius - wide), radius, 36, true);
		// A low wall of light, so that one sees it from the side.
		glow(b, alpha / 3 << 24 | rgb).arcWall((float) at.x, (float) at.z, radius, 0.0F, 360.0F, (float) at.y, (float) at.y + 0.35F, 36, true);
		b.white();
	}

	/** The ground a blow will hit: a piece of a disc towards a point (its angle: 35 degrees to each side), or the whole one. */
	private static void zone(MeshBuilder b, Vec3 at, Vec3 to, float radius, float t, int rgb) {
		float in = Math.min(1.0F, t * 6.0F) * (t > 0.92F ? (1.0F - t) / 0.08F : 1.0F);
		Vec3 way = to.subtract(at);
		boolean all = way.horizontalDistanceSqr() < 0.01;
		float middle = all ? 0.0F : (float) Math.toDegrees(Math.atan2(way.z, way.x));
		float half = all ? 180.0F : 35.0F;
		int segments = all ? 36 : 12;
		sector(b, at, 0.0F, radius, middle - half, middle + half, segments, Math.round(46 * in) << 24 | rgb);
		sector(b, at, 0.0F, radius * t, middle - half, middle + half, segments, Math.round(60 * in) << 24 | rgb);
		sector(b, at, radius - 0.07F, radius, middle - half, middle + half, segments, Math.round(200 * in) << 24 | rgb);
	}

	private static void sector(MeshBuilder b, Vec3 at, float inner, float outer, float a0, float a1, int segments, int argb) {
		if (argb >>> 24 < 4) {
			return;
		}

		glow(b, argb);
		float y = (float) at.y + 0.05F;

		for (int i = 0; i < segments; i++) {
			float t0 = Mth.lerp(i / (float) segments, a0, a1) * Mth.DEG_TO_RAD;
			float t1 = Mth.lerp((i + 1) / (float) segments, a0, a1) * Mth.DEG_TO_RAD;
			Vector3f o0 = new Vector3f((float) at.x + Mth.cos(t0) * outer, y, (float) at.z + Mth.sin(t0) * outer);
			Vector3f o1 = new Vector3f((float) at.x + Mth.cos(t1) * outer, y, (float) at.z + Mth.sin(t1) * outer);
			Vector3f i0 = new Vector3f((float) at.x + Mth.cos(t0) * inner, y, (float) at.z + Mth.sin(t0) * inner);
			Vector3f i1 = new Vector3f((float) at.x + Mth.cos(t1) * inner, y, (float) at.z + Mth.sin(t1) * inner);
			b.polyFacing(inner > 0.0F ? List.of(i0, i1, o1, o0) : List.of(i0, o1, o0), new Vector3f(0.0F, 1.0F, 0.0F));
		}

		b.white();
	}

	/** The player's blade on its way out and back (the same way as on the server). */
	private static void blade(MeshBuilder b, Vec3 from, Vec3 far, float age, float partial, Vec3 eye, int rgb) {
		Minecraft client = Minecraft.getInstance();
		Vec3 hand = client.player == null ? eye : client.player.getEyePosition(partial).subtract(Vec3.atLowerCornerOf(ActorScene.origin())).subtract(0.0, 0.4, 0.0);
		float out = 11.0F;
		float back = 10.0F;
		Vec3 at;

		if (age < out) {
			double t = age / out;
			at = from.lerp(far, 1.0 - (1.0 - t) * (1.0 - t));
		} else {
			double t = Math.min(1.0, (age - out) / back);
			at = far.lerp(hand, t * t);
		}

		for (int trail = 3; trail >= 0; trail--) {
			float a = (age - trail * 0.35F) * 1.25F;
			Vec3 along = new Vec3(Mth.cos(a), 0.12, Mth.sin(a));
			int alpha = trail == 0 ? 255 : 110 / trail;
			streak(b, at, at.add(along.scale(1.0)), eye, 0.06F, alpha << 24 | rgb);

			if (trail == 0) {
				streak(b, at, at.add(along.scale(0.98)), eye, 0.024F, 0xFFFFFFFF);
				streak(b, at, at.subtract(along.scale(0.28)), eye, 0.03F, 0xFF8A8A90);
			}
		}
	}

	/** The floor before a singing stone: where it will rise, that it holds, that it is about to sink, and what binds it to its stone. */
	private static void plate(MeshBuilder b, String what, Vec3 at, Vec3 stone, float radius, float age, int ticks, Vec3 eye, int rgb) {
		float t = Mth.clamp(age / ticks, 0.0F, 1.0F);

		switch (what) {
			case "plate.comes" -> {
				// The light comes out of the stone, runs round the edge, and fills it.
				Vec3 way = at.subtract(stone);
				Vec3 edge = at.subtract(way.normalize().scale(radius));
				float runs = Math.min(1.0F, t * 3.0F);
				Vec3 up = new Vec3(0.0, 0.07, 0.0);
				streak(b, stone.add(up), stone.lerp(edge, runs).add(up), eye, 0.07F, 0xE0000000 | rgb);
				float round = Mth.clamp((t - 0.3F) / 0.4F, 0.0F, 1.0F) * 180.0F;
				float from = (float) Math.toDegrees(Math.atan2(-way.z, -way.x));

				if (round > 1.0F) {
					sector(b, at.add(0.0, 0.02, 0.0), radius - 0.12F, radius, from - round, from + round, 30, 0xE8000000 | rgb);
					sector(b, at, 0.0F, radius, from - round, from + round, 30, Math.round(70.0F * t) << 24 | rgb);
				}
			}
			case "plate.holds" -> {
				float in = 0.85F + 0.15F * Mth.sin(age * 0.2F);
				sector(b, at.add(0.0, 0.01, 0.0), radius - 0.16F, radius - 0.04F, 0.0F, 360.0F, 40, Math.round(210.0F * in) << 24 | rgb);
			}
			case "plate.sinks" -> {
				// Faster and faster.
				boolean on = Mth.sin(age * age * 0.022F + age * 0.35F) > -0.1F;

				if (on) {
					sector(b, at.add(0.0, 0.01, 0.0), radius - 0.3F, radius - 0.04F, 0.0F, 360.0F, 40, 0xF0000000 | rgb);
					sector(b, at, 0.0F, radius, 0.0F, 360.0F, 40, 0x38000000 | rgb);
				}
			}
			default -> {
				float out = 1.0F - t;
				Vec3 edge = at.add(stone.subtract(at).multiply(1.0, 0.0, 1.0).normalize().scale(radius));

				for (int i = 0; i < 3; i++) {
					float head = t * 1.6F - i * 0.22F;

					if (head > 0.0F && head < 1.3F) {
						Vec3 to = edge.lerp(stone, Math.min(1.0F, head));
						streak(b, edge.lerp(stone, Mth.clamp(head - 0.3F, 0.0F, 1.0F)), to, eye, 0.06F, Math.round(230.0F * Math.min(1.0F, out * 2.0F)) << 24 | rgb);
					}
				}

				sector(b, at.add(0.0, 0.01, 0.0), 0.0F, radius, 0.0F, 360.0F, 40, Math.round(60.0F * out) << 24 | rgb);
			}
		}
	}

	/** A ring of light lying in the air, whirling. */
	private static void disc(MeshBuilder b, Vec3 at, float radius, int rgb, float age) {
		float x = (float) at.x;
		float y = (float) at.y + Mth.sin(age * 0.9F) * 0.04F;
		float z = (float) at.z;
		glow(b, 0x50000000 | rgb).ring(x, y, z, radius - 0.12F, radius + 0.12F, 28, true);
		glow(b, 0xFF000000 | rgb).ring(x, y, z, radius - 0.05F, radius + 0.05F, 28, true);
		glow(b, 0xC0000000 | rgb).arcWall(x, z, radius, 0.0F, 360.0F, y - 0.04F, y + 0.04F, 28, false);
		glow(b, 0xFFFFFFFF).ring(x, y + 0.005F, z, radius - 0.018F, radius + 0.018F, 28, true);
		glow(b, 0xD0FFFFFF).arcWall(x, z, radius + 0.004F, 0.0F, 360.0F, y - 0.014F, y + 0.014F, 28, false);
		b.white();
	}

	/** Light that goes out from a point in all directions. */
	private static void pulse(MeshBuilder b, Vec3 at, float size, float t, int rgb) {
		float r = size * (1.0F - (1.0F - t) * (1.0F - t));
		int alpha = Math.round((1.0F - t) * 90.0F);

		if (alpha > 3) {
			glow(b, alpha << 24 | rgb).sphere(v(at), r, 24, 12);
			b.white();
			wave(b, at.subtract(0.0, 1.5, 0.0), r, (1.0F - t) * 0.7F, rgb, 0.8F);
		}
	}

	/** The line of a long rifle: thin while it follows, bright once it stands still. */
	private static void line(MeshBuilder b, ActorView actor, boolean locked, Vec3 eye, Vec3 corner) {
		Minecraft client = Minecraft.getInstance();
		float s = actor.def.scale();
		float yaw = actor.yaw * Mth.DEG_TO_RAD;
		Vec3 look = Vec3.directionFromRotation(actor.headPitch, actor.head);
		Vec3 from = new Vec3(actor.x, actor.y + actor.def.height() * s * 0.76, actor.z).add(-Mth.sin(yaw) * 0.6, 0.0, Mth.cos(yaw) * 0.6);
		// (The look is from the eyes; the line leaves the barrel just under them.)
		Vec3 end = new Vec3(actor.x, actor.y + actor.def.height() * s * 0.88, actor.z).add(look.scale(70.0));
		var hit = client.level.clip(new ClipContext(from.add(corner), end.add(corner), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, client.player));
		end = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation().subtract(corner);
		float flicker = 0.8F + 0.2F * Mth.sin(actor.time * 40.0F);
		beam(b, from, end, eye, locked ? 0.022F : 0.009F, Math.round((locked ? 235 : 120) * flicker) << 24 | (locked ? 0xFF5038 : 0xE83020));

		if (hit.getType() != HitResult.Type.MISS) {
			star(b, end, eye, locked ? 0.12F : 0.07F, 0xE0000000 | 0xFF5038);
		}
	}

	/** A line of light that stays thin where it passes close by the eye. */
	private static void beam(MeshBuilder b, Vec3 from, Vec3 to, Vec3 eye, float half, int argb) {
		Vec3 way = to.subtract(from);
		double length = way.length();

		if (length < 0.01) {
			return;
		}

		Vec3 one = way.scale(1.0 / length);
		double near = Mth.clamp(eye.subtract(from).dot(one), 0.0, length);
		double[] at = {0.0, near - 9.0, near - 5.0, near - 3.0, near - 1.6, near - 0.7, near, near + 0.7, near + 1.6, near + 3.0, near + 5.0, near + 9.0, length};
		glow(b, argb);
		double before = 0.0;

		for (double next : at) {
			double until = Mth.clamp(next, before, length);

			if (until - before > 0.01) {
				Vec3 a = from.add(one.scale(before));
				Vec3 c = from.add(one.scale(until));
				Vec3 side = one.cross(eye.subtract(a.add(c).scale(0.5))).normalize();
				Vec3 s0 = side.scale(Math.min(half, 0.0028 * a.distanceTo(eye)));
				Vec3 s1 = side.scale(Math.min(half, 0.0028 * c.distanceTo(eye)));
				b.poly(List.of(v(a.add(s0)), v(a.subtract(s0)), v(c.subtract(s1)), v(c.add(s1))));
				before = until;
			}
		}

		b.white();
	}

	/** A blow begins: a small star at the hand; reddish when no guard holds it. */
	private static void glint(MeshBuilder b, ActorView actor, boolean breaks, Vec3 eye) {
		float t = actor.progress();
		float much = breaks ? 0.55F + 0.45F * Mth.sin(t * 9.0F) : Mth.clamp(1.0F - t * 2.4F, 0.0F, 1.0F);

		if (much <= 0.02F) {
			return;
		}

		float s = actor.def.scale();
		float yaw = actor.yaw * Mth.DEG_TO_RAD;
		double r = actor.def.radius() * s + 0.15;
		Vec3 at = new Vec3(actor.x - Mth.sin(yaw) * r - Mth.cos(yaw) * 0.3, actor.y + actor.def.height() * s * 0.82, actor.z + Mth.cos(yaw) * r - Mth.sin(yaw) * 0.3);
		star(b, at, eye, (breaks ? 0.34F : 0.24F) * (0.6F + 0.4F * much), Math.round(much * 255.0F) << 24 | (breaks ? 0xFF6A30 : 0xF4F0D8));
	}

	/** A point of light with thin rays, soft towards its edge. */
	static void star(MeshBuilder b, Vec3 at, Vec3 eye, float size, int argb) {
		Vec3 to = eye.subtract(at).normalize();
		Vec3 side = new Vec3(to.z, 0.0, -to.x).normalize();
		Vec3 up = to.cross(side);
		Vec3 one = side.add(up).normalize();
		Vec3 other = side.subtract(up).normalize();

		for (int i = 0; i < 3; i++) {
			// (Each a little shorter and brighter than the one behind it.)
			float share = 1.0F - 0.3F * i;
			int colour = faint(argb, 0.22F + 0.2F * i);
			ray(b, at, side, up, size * share, size * 0.05F, colour);
			ray(b, at, up, side, size * share, size * 0.05F, colour);
			ray(b, at, one, other, size * share * 0.5F, size * 0.045F, colour);
			ray(b, at, other, one, size * share * 0.5F, size * 0.045F, colour);
		}

		for (int i = 0; i < 5; i++) {
			float radius = size * (0.4F - 0.075F * i);
			List<Vector3f> round = new java.util.ArrayList<>();

			for (int k = 0; k < 12; k++) {
				double angle = k * Math.PI / 6.0;
				round.add(v(at.add(side.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius))));
			}

			glow(b, faint(argb, 0.07F + 0.06F * i)).poly(round);
		}

		b.white();
	}

	private static int faint(int argb, float share) {
		return Math.round((argb >>> 24) * share) << 24 | argb & 0xFFFFFF;
	}

	/** One ray both ways, pointed at its ends. */
	private static void ray(MeshBuilder b, Vec3 at, Vec3 along, Vec3 across, float length, float half, int argb) {
		glow(b, argb).poly(List.of(v(at.add(along.scale(length))), v(at.add(across.scale(half))), v(at.subtract(along.scale(length))), v(at.subtract(across.scale(half)))));
	}

	/** The shield on an arm: a curved pane of light in front. */
	private static void shield(MeshBuilder b, ActorView actor) {
		float s = actor.def.scale();
		float hurt = actor.react() == 6 && actor.reactAge < 6.0F ? 1.0F - actor.reactAge / 6.0F : 0.0F;
		float middle = actor.yaw + 90.0F;
		float y0 = (float) actor.y + 0.28F * s;
		float y1 = (float) actor.y + 1.62F * s;
		int alpha = Math.round(70.0F + 130.0F * hurt);
		b.layer(MeshBuilder.Layer.HOLO).fullBright().noLight().twoSided(true).fit(InteriorAtlas.WHITE).colourAlpha(alpha << 24 | 0x7CB8F0);
		b.arcWall((float) actor.x, (float) actor.z, 0.72F * s, middle - 48.0F, middle + 48.0F, y0, y1, 8, false);
		glow(b, Math.round(150.0F + 100.0F * hurt) << 24 | 0xA8D4FF);
		b.arcWall((float) actor.x, (float) actor.z, 0.725F * s, middle - 48.0F, middle + 48.0F, y1 - 0.03F, y1, 8, false);
		b.arcWall((float) actor.x, (float) actor.z, 0.725F * s, middle - 48.0F, middle + 48.0F, y0, y0 + 0.03F, 8, false);
		b.arcWall((float) actor.x, (float) actor.z, 0.725F * s, middle - 48.0F, middle - 45.0F, y0, y1, 1, false);
		b.arcWall((float) actor.x, (float) actor.z, 0.725F * s, middle + 45.0F, middle + 48.0F, y0, y1, 1, false);
		b.white();
	}
}
