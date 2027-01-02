package com.phiro.sabercraft.client.voyage.figure;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.interior.CrewActors;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.ActorView;
import com.phiro.sabercraft.client.voyage.fight.HeldBlades;

/**
 * Phase 34: everyone who walks on two legs in the second chapter. A look is a body ({@link Build})
 * dressed once by {@link Wardrobe}; every actor has a {@link Motion} of its own that moves it.
 *
 * <p>A new look: a method in {@link Looks} (or {@link Crowds}) that makes a {@link FigureModel}, put
 * into its table. A new act: a case in {@link Acts}. A new thing to hold: an entry in {@link Things}.
 */
public final class Figures {
	/** Makes a look from what stands after its name's colon. */
	@FunctionalInterface
	interface Maker {
		FigureModel make(String variant);
	}

	private static final Map<String, Maker> MAKERS = new HashMap<>();
	private static final Map<String, FigureModel> MODELS = new HashMap<>();
	static final FigureModel.Pen PEN = new FigureModel.Pen();
	private static @Nullable BlockAndLightGetter level;
	private static BlockPos corner = BlockPos.ZERO;

	private Figures() {
	}

	/** Makes all looks known to {@link ActorModels}. */
	public static void init() {
		Looks.all(MAKERS);

		for (String name : MAKERS.keySet()) {
			ActorModels.add(name, Figures::draw);
		}

		ActorModels.add("echo", Figures::draw);
		// laid:helm: something people hold, lying on the floor by itself.
		ActorModels.add("laid", Figures::laid);
		Droids.init();
		Voices.init();
	}

	/** The level that lights them (none in the offline preview: then each block lights what is in it). */
	public static void level(@Nullable BlockAndLightGetter in, BlockPos origin) {
		level(in, origin, 0);
	}

	/** The same, but nobody is darker than in that block light (a ship's rooms have a least light of their own). */
	public static void level(@Nullable BlockAndLightGetter in, BlockPos origin, int light) {
		level = in;
		corner = origin;
		least = light;
	}

	private static int least;
	private static boolean dimmed;

	/** Whether what is drawn is dimmed with a ship's rooms later (it is part of them) or has to be dimmed here. */
	public static void dimmed(boolean here) {
		dimmed = here;
	}

	/** The light of the ship's drawn room somebody stands in, or null: then the blocks light them. */
	public static float @Nullable [] room(ActorView a) {
		return level == null ? null : com.phiro.sabercraft.client.interior.InteriorScene.roomLight(corner.getX() + a.x, corner.getY() + a.y + Math.min(1.1F, a.def.height() * 0.6F) * a.def.scale(),
				corner.getZ() + a.z, dimmed);
	}

	/** The names of all looks (for the contact sheets). */
	public static Iterable<String> looks() {
		return new java.util.TreeSet<>(MAKERS.keySet());
	}

	static FigureModel model(String look) {
		FigureModel model = MODELS.get(look);

		if (model == null) {
			int colon = look.indexOf(':');
			String name = colon < 0 ? look : look.substring(0, colon);
			Maker maker = MAKERS.get(name);

			if (maker == null) {
				SaberCraft.LOGGER.warn("Voyage: no look {}", look);
				maker = MAKERS.get("man");
			}

			model = maker.make(colon < 0 ? "" : look.substring(colon + 1));
			MODELS.put(look, model);
		}

		return model;
	}

	/** Whether a look has a person's bones (others are {@link Machine}s, beasts and the like). */
	public static boolean has(String look) {
		int colon = look.indexOf(':');
		return MAKERS.containsKey(colon < 0 ? look : look.substring(0, colon));
	}

	/** How tall a look is, and how broad with its arms (blocks; for {@code Folk}). */
	public static float[] size(String look) {
		Build b = model(look).build;
		return new float[] {b.height(), (b.shoulderX() + b.armW) * 2.0F};
	}

	/** How many quads a look has at each detail (for the preview). */
	public static int quads(String look, int detail) {
		return model(look).details[detail].length;
	}

	/** Drawn by {@link ActorScene}: the pen stands at the feet, turned the way it looks. */
	static void draw(MeshBuilder b, ActorView a, int detail) {
		boolean echo = a.model.equals("echo");
		Motion m = motion(a);
		m.update(a);
		boolean whirls = m.whirl != 0.0F;

		if (whirls) {
			b.push().rotateY(m.whirl);
		}

		FigureModel.Pen pen = PEN;
		pen.take(b, m.rig.m, Rig.COUNT);
		pen.light = light(a, m.b.height() * 0.6F, m.at);
		pen.time = m.t;
		pen.seed = m.seed;
		pen.echo = echo;
		pen.tall = m.b.height() * a.def.scale();

		if (echo) {
			Vec3 eye = ActorScene.eye();
			pen.eyeX = (float) eye.x;
			pen.eyeY = (float) eye.y;
			pen.eyeZ = (float) eye.z;
			// It wavers now and then, as something half remembered does.
			pen.echoStrength = 0.86F + 0.14F * m.wander(m.t * 1.7F, 101) - 0.35F * Motion.step(0.72F, 0.9F, m.wander(m.t * 0.6F, 102));
			// (Over 1: one that has to be seen before a bright floor.)
			pen.echoStrength *= Math.max(1.0F, a.progress());
			// (State 64: no memory, but somebody sent here as light: cold, and strong enough for a dark sky.)
			pen.sent = (a.state() & 64) != 0;

			if (pen.sent) {
				pen.echoStrength = 2.3F - 1.1F * Motion.step(0.86F, 0.94F, m.wander(m.t * 1.3F, 102));
			}
		}

		pen.groups = groups(m, a);
		m.model.draw(b, pen, detail);

		boolean roped = Ropes.pulls(m.act) && Ropes.draw(b, m, a);

		if (m.held.equals("cart")) {
			Ropes.cart(b);
		}

		// (Both hands are on the rope then.)
		if (m.right != null && !roped) {
			thing(b, m, m.right, -1, pen, detail);
		}

		if (m.left != null && !roped) {
			thing(b, m, m.left, 1, pen, detail);
		}

		if (detail > 0) {
			Sparks.draw(b, m, pen, detail);
		}

		if (m.laid != null) {
			laid(b, m, a, pen, detail);
		}

		if (whirls) {
			b.pop();
		}
	}

	private static Motion motion(ActorView a) {
		if (a.kept instanceof Motion kept) {
			return kept;
		}

		String look = a.model.equals("echo") ? a.variant : a.def.look();
		Motion m = new Motion(model(look), seed(look, a));
		a.kept = m;
		return m;
	}

	/** Where somebody's hand is just now (side -1: the right one), in their place's own coordinates; the middle of who has none. */
	public static Vec3 palm(ActorView a, int side) {
		if (!has(a.def.look())) {
			return new Vec3(a.x, a.y + a.def.height() * 0.5, a.z);
		}

		Motion m = motion(a);
		m.update(a);
		int o = (side < 0 ? Rig.PALM_R : Rig.PALM_L) * Rig.N + 9;
		org.joml.Vector3f p = new org.joml.Vector3f(m.rig.m[o], m.rig.m[o + 1], m.rig.m[o + 2]).mul(a.def.scale());
		p.rotateZ(a.roll * Mth.DEG_TO_RAD).rotateX(a.pitch * Mth.DEG_TO_RAD).rotateY(-a.yaw * Mth.DEG_TO_RAD);
		return new Vec3(a.x + p.x, a.y + p.y, a.z + p.z);
	}

	/** Where a point of what the right hand holds is just now (that thing's own measure), in their place's own coordinates. */
	public static Vec3 held(ActorView a, float x, float y, float z) {
		Motion m = motion(a);
		m.update(a);
		float[] w = m.rig.m;
		int o = Rig.ITEM_R * Rig.N;
		org.joml.Vector3f p = new org.joml.Vector3f(w[o] * x + w[o + 3] * y + w[o + 6] * z + w[o + 9], w[o + 1] * x + w[o + 4] * y + w[o + 7] * z + w[o + 10],
				w[o + 2] * x + w[o + 5] * y + w[o + 8] * z + w[o + 11]).mul(a.def.scale());
		p.rotateZ(a.roll * Mth.DEG_TO_RAD).rotateX(a.pitch * Mth.DEG_TO_RAD).rotateY(-a.yaw * Mth.DEG_TO_RAD);
		return new Vec3(a.x + p.x, a.y + p.y, a.z + p.z);
	}

	/** Its own number: from what stands after the look's last colon, else from its key. */
	private static int seed(String look, ActorView a) {
		int colon = look.lastIndexOf(':');

		if (colon >= 0) {
			try {
				return Integer.parseInt(look.substring(colon + 1)) * 7717 + look.charAt(0);
			} catch (NumberFormatException e) {
				return look.hashCode();
			}
		}

		return a.def.key().hashCode();
	}

	private static int groups(Motion m, ActorView a) {
		Stance s = m.shown();
		int groups = 1 << FigureModel.ALWAYS;
		groups |= s.v[Stance.LIDS] > 0.5F ? 1 << FigureModel.LIDS : 0;
		groups |= s.v[Stance.MOUTH] > 0.5F ? 1 << FigureModel.SPEAKS : 1 << FigureModel.SILENT;
		// (Whoever holds something in the hand has it shut.)
		boolean right = s.v[Stance.HAND_R + Stance.OPEN] > 0.5F && (m.right == null || m.right.carry > 1 || m.right.hold == Things.Hold.PALM);
		boolean left = s.v[Stance.HAND_L + Stance.OPEN] > 0.5F && m.left == null;
		groups |= 1 << (right ? FigureModel.OPEN_R : FigureModel.FIST_R) | 1 << (left ? FigureModel.OPEN_L : FigureModel.FIST_L);
		groups |= (a.state() & 1) != 0 ? 1 << FigureModel.EXTRA_1 : 1 << FigureModel.EXTRA_2;
		return groups;
	}

	/**
	 * How high the ground is under a point of the place (its own coordinates), between {@code up} above
	 * and {@code down} below it; NaN where there is none.
	 */
	public static double floor(double x, double y, double z, double up, double down, BlockPos.MutableBlockPos at) {
		BlockAndLightGetter in = level;

		if (in == null) {
			return y;
		}

		int bx = Mth.floor(corner.getX() + x);
		int bz = Mth.floor(corner.getZ() + z);
		double top = corner.getY() + y + up;

		for (int by = Mth.floor(top); by >= Mth.floor(top - up - down) - 1; by--) {
			at.set(bx, by, bz);
			var shape = in.getBlockState(at).getCollisionShape(in, at);

			if (!shape.isEmpty()) {
				double h = by + shape.max(net.minecraft.core.Direction.Axis.Y);

				if (h <= top + 1.0E-3) {
					return h - corner.getY() < y - down ? Double.NaN : h - corner.getY();
				}
			}
		}

		return Double.NaN;
	}

	/** How far something thin flies from a point of the place (its own coordinates) along {@code way} before it meets something solid: at most {@code far}. */
	public static double reach(Vec3 from, Vec3 way, double far) {
		if (level == null) {
			return far;
		}

		Vec3 a = from.add(corner.getX(), corner.getY(), corner.getZ());
		var hit = level.clip(new net.minecraft.world.level.ClipContext(a, a.add(way.scale(far)), net.minecraft.world.level.ClipContext.Block.COLLIDER,
				net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
		return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? far : hit.getLocation().distanceTo(a);
	}

	/** What {@link #table} answers without a world, for the contact sheets (NaN: nothing stands there). */
	public static float testTable = Float.NaN;

	/** How high something stands before an actor that a hand can be laid on ({@code x} to their left, {@code z} ahead, a stance's measure), or NaN. */
	static float table(ActorView a, float x, float z, boolean sits, BlockPos.MutableBlockPos at) {
		if (level == null) {
			return testTable;
		}

		float scale = a.def.scale();
		double yaw = a.yaw * Mth.DEG_TO_RAD;
		double wx = a.x + (Math.cos(yaw) * x - Math.sin(yaw) * z) * scale;
		double wz = a.z + (Math.sin(yaw) * x + Math.cos(yaw) * z) * scale;
		double top = floor(wx, a.y, wz, (sits ? 1.0 : 1.3) * scale, -0.58 * scale, at);
		return Double.isNaN(top) ? Float.NaN : (float) ((top - a.y) / scale);
	}

	/** What {@link #edge} answers without a world. */
	public static boolean testEdge;

	/** Whether there is nothing under the feet of somebody who sits: on the edge of something, their legs hang over it. */
	static boolean edge(ActorView a, BlockPos.MutableBlockPos at) {
		if (level == null) {
			return testEdge;
		}

		float scale = a.def.scale();
		double yaw = a.yaw * Mth.DEG_TO_RAD;

		for (int side = -1; side <= 1; side += 2) {
			double wx = a.x + (Math.cos(yaw) * side * 0.12 - Math.sin(yaw) * 0.5) * scale;
			double wz = a.z + (Math.sin(yaw) * side * 0.12 + Math.cos(yaw) * 0.5) * scale;

			if (!Double.isNaN(floor(wx, a.y, wz, 0.42, 0.3, at))) {
				return false;
			}
		}

		return true;
	}

	/** What they have put down: it lies (or stands) there, however they turn. */
	private static void laid(MeshBuilder b, Motion m, ActorView a, FigureModel.Pen pen, int detail) {
		int o = (m.laidSide < 0 ? Rig.ITEM_R : Rig.ITEM_L) * Rig.N;
		float[] w = m.rig.m;
		float[] was = java.util.Arrays.copyOfRange(w, o, o + Rig.N);
		FigureModel model = m.laid.model(m.laidSide);
		System.arraycopy(m.laidAt(model.lowest()), 0, w, o, Rig.N);
		pen.take(b, w, Rig.COUNT);
		int groups = pen.groups;
		pen.groups = 1;
		model.draw(b, pen, detail);
		pen.groups = groups;
		System.arraycopy(was, 0, w, o, Rig.N);
	}

	/** One light for the whole figure, soft from block to block. */
	public static int light(ActorView a, float height, BlockPos.MutableBlockPos at) {
		BlockAndLightGetter in = level;

		if (in == null) {
			return -2;
		}

		float up = Math.min(1.1F, height) * a.def.scale();
		double x = a.x - 0.5;
		double z = a.z - 0.5;
		int x0 = Mth.floor(x);
		int z0 = Mth.floor(z);
		float fx = (float) (x - x0);
		float fz = (float) (z - z0);
		int y = Mth.floor(a.y + up);
		float block = 0.0F;
		float sky = 0.0F;
		float all = 0.0F;

		for (int i = 0; i < 4; i++) {
			float w = ((i & 1) == 0 ? 1.0F - fx : fx) * ((i & 2) == 0 ? 1.0F - fz : fz);

			if (w < 0.02F) {
				continue;
			}

			at.set(corner.getX() + x0 + (i & 1), corner.getY() + y, corner.getZ() + z0 + (i >> 1));
			int lb = Math.max(least, in.getBrightness(LightLayer.BLOCK, at));
			int ls = in.getBrightness(LightLayer.SKY, at);

			// (A solid block beside it is no shadow.)
			if (lb <= least && ls == 0 && in.getBlockState(at).canOcclude()) {
				continue;
			}

			block += lb * w;
			sky += ls * w;
			all += w;
		}

		if (all <= 0.0F) {
			return LightCoordsUtil.pack(3, 0);
		}

		return Math.round(block / all * 16.0F) | Math.round(sky / all * 16.0F) << 16;
	}

	// --- What is in the hands ---------------------------------------------------------------------------------

	private static final float[] FIST = new float[3];
	private static final float[] GRIP = new float[3];
	private static final float[] SIDE = new float[3];

	/** The same thing somebody held a moment ago, where they put it down: its lowest point on the ground. */
	private static void laid(MeshBuilder b, ActorView a, int detail) {
		Things.Thing thing = Things.of(a.variant);

		if (thing == null) {
			return;
		}

		if (thing.hold == Things.Hold.RING) {
			laidRing(b, a, thing);
			return;
		}

		java.util.Arrays.fill(LAID, 0.0F);

		for (int bone = 0; bone < Rig.COUNT; bone++) {
			LAID[bone * Rig.N] = 1.0F;
			LAID[bone * Rig.N + 4] = 1.0F;
			LAID[bone * Rig.N + 8] = 1.0F;
			LAID[bone * Rig.N + 10] = -thing.model(-1).lowest();
		}

		FigureModel.Pen pen = PEN;
		pen.take(b, LAID, Rig.COUNT);
		pen.light = light(a, 0.3F, new BlockPos.MutableBlockPos());
		pen.echo = false;
		pen.sent = false;
		pen.groups = 1;
		pen.tall = 0.5F;
		thing.model(-1).draw(b, pen, detail);
	}

	/** A ring saber on the floor: it rests on the end of its grip and on the edge of the ring. Its blades stand out of it as far as the actor's progress says. */
	private static void laidRing(MeshBuilder b, ActorView a, Things.Thing thing) {
		float up = a.progress() > 0.0F ? Math.min(1.0F, a.progress()) * 0.12F : 0.0F;
		FIST[0] = 0.0F;
		FIST[1] = 0.19F - 0.105F * 0.595F + up;
		FIST[2] = -0.105F * 0.804F;
		GRIP[0] = 0.0F;
		GRIP[1] = 0.595F;
		GRIP[2] = 0.804F;
		SIDE[0] = 1.0F;
		SIDE[1] = 0.0F;
		SIDE[2] = 0.0F;
		Vec3 eye = ActorScene.eye();
		float lit = thing.is("ringstaff") ? 0.0F : Mth.clamp(a.progress(), 0.0F, 1.0F);

		if (lit > 0.02F) {
			ActorScene.shine(b, 0.0F, 0.25F, 0.0F, thing.colour, 5.0, 0.9 * lit);
		}

		CrewActors.ringSaber(b, FIST, GRIP, SIDE, 0.0F, lit, lit, thing.colour, 0.0F, new Vector3f((float) eye.x, (float) eye.y, (float) eye.z));
	}

	private static final float[] LAID = new float[Rig.COUNT * Rig.N];

	private static void thing(MeshBuilder b, Motion m, Things.Thing thing, int side, FigureModel.Pen pen, int detail) {
		if (thing.hold == Things.Hold.RING) {
			ring(b, m, thing, side, pen);
			return;
		}

		int groups = pen.groups;
		pen.groups = 1;
		thing.model(side).draw(b, pen, detail);
		pen.groups = groups;

		if (thing.hold == Things.Hold.SABER) {
			float out = m.bladeOut;

			if (out > 0.02F) {
				int o = (side < 0 ? Rig.ITEM_R : Rig.ITEM_L) * Rig.N;
				float[] w = m.rig.m;
				b.push().translate(w[o + 9], w[o + 10], w[o + 11]).basis(new Vector3f(w[o], w[o + 1], w[o + 2]), new Vector3f(w[o + 3], w[o + 4], w[o + 5]),
						new Vector3f(w[o + 6], w[o + 7], w[o + 8]));
				float hum = 1.0F + 0.012F * Mth.sin(m.t * 31.0F);

				if (pen.echo) {
					b.layer(MeshBuilder.Layer.GLOW).fullBright().colourAlpha(0x90FFF2D0).fit(0).box(-0.018F, 0.11F, -0.018F, 0.018F, 0.11F + Things.BLADE * out, 0.018F);
				} else {
					CrewActors.blade(b, 0.11F, 0.11F + Things.BLADE * out * hum, thing.colour);
					ActorScene.shine(b, 0.0F, 0.11F + Things.BLADE * out * 0.55F, 0.0F, thing.colour, 6.0, 0.95 * out);
				}

				b.pop();
			}
		} else if (thing.name.startsWith("lantern")) {
			int o = (side < 0 ? Rig.ITEM_R : Rig.ITEM_L) * Rig.N;
			float[] w = m.rig.m;
			ActorScene.shine(b, w[o + 9], w[o + 10] - 0.27F, w[o + 11], thing.colour == 0 ? 0xFFB46C : thing.colour, 6.5, 0.8);
		}
	}

	private static void ring(MeshBuilder b, Motion m, Things.Thing thing, int side, FigureModel.Pen pen) {
		int o = (side < 0 ? Rig.ITEM_R : Rig.ITEM_L) * Rig.N;
		float[] w = m.rig.m;

		for (int i = 0; i < 3; i++) {
			FIST[i] = w[o + 9 + i];
			GRIP[i] = w[o + 3 + i];
			SIDE[i] = w[o + 6 + i];
		}

		Vec3 eye = ActorScene.eye();
		boolean spins = m.act.equals("windup.spin") || m.act.equals("strike.spin") || m.act.equals("windup.whirl") || m.act.equals("strike.whirl") || m.act.equals("cast");
		m.spin += ((spins ? 22.0F : 0.0F) - m.spin) * Math.min(1.0F, m.dt * 5.0F);
		m.ringAngle = (m.ringAngle + m.spin * m.dt) % Mth.TWO_PI;

		if (m.spin < 0.5F) {
			// It comes to rest with a blade where the hold wants it.
			m.ringAngle += (Math.round(m.ringAngle / Mth.PI) * Mth.PI - m.ringAngle) * Math.min(1.0F, m.dt * 8.0F);
		}

		float left = HeldBlades.length(0.0F);
		boolean lit = !thing.is("ringstaff") && left > 0.0F && !HeldBlades.dim();

		if (m.act.equals("lock") && m.spin < 0.5F) {
			HeldBlades.ring(b, Vec3.atLowerCornerOf(ActorScene.origin()), FIST, GRIP, SIDE, 0.105F, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
			m.ringAngle = 0.0F;
		}


		if (lit && m.bladeOut > 0.1F) {
			ActorScene.shine(b, FIST[0], FIST[1], FIST[2], thing.colour, 6.5, 1.1 * m.bladeOut);
		}

		float blur = Mth.clamp((m.spin - 6.0F) / 14.0F, 0.0F, 1.0F);
		CrewActors.ringSaber(b, FIST, GRIP, SIDE, m.ringAngle, lit ? m.bladeOut * left : 0.0F, lit ? Mth.clamp(m.bladeOut * 1.6F - 0.6F, 0.0F, 1.0F) * left : 0.0F, thing.colour, lit ? blur : 0.0F,
				new Vector3f((float) eye.x, (float) eye.y, (float) eye.z));
	}
}
