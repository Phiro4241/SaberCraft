package com.phiro.sabercraft.client.interior;

import java.util.List;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.flight.Blaze;
import com.phiro.sabercraft.client.voyage.flight.SpaceSky;

/**
 * Phase 20: the Falcon's arrival at the Tenebris as a short film (played by
 * {@link com.phiro.sabercraft.client.story.StoryCinema}), in four shots:
 *
 * <ol>
 * <li>Out of hyperspace: a flash, the Falcon shrinks from a streak of light to a ship and flies on
 * towards the Tenebris, whose bow fills the background.</li>
 * <li>Under the hull: from below and behind, the Falcon ducks under the edge of the hull, which
 * spans the whole sky above it (the Tenebris is drawn about 25 Falcons long).</li>
 * <li>The approach: from outside, the Falcon swings round and slides sideways under the edge to
 * the old maintenance airlock.</li>
 * <li>Docking: close by the hull, the docking collar reaches out, the clamps close, the light turns
 * green; then black.</li>
 * </ol>
 *
 * <p>Everything here is in scene space: the Tenebris at its origin ({@link FilmShips}), its bow to -z. The film is drawn far from every ship's plot
 * (see {@code StoryCinema}), and only on this client: the player stays where they were in the
 * Falcon meanwhile.
 */
public final class ArrivalFilm {
	/** How long the film is (ticks). */
	public static final int LENGTH = 460;
	/** When each shot starts (ticks). */
	public static final int[] CUTS = {0, 115, 235, 350};

	// The film's moments (ticks).
	static final int COLLAR_OUT = 358;
	static final int COLLAR_IN = 388;
	static final int CLAMPED = 390;
	static final int GREEN = 398;

	/** The place where the Falcon hangs at the lock. */
	private static final Vec3 DOCK = FilmShips.port(FilmShips.HOUSING + 1.35F + FilmShips.SIDE, -1.125F, 0.0F);
	private static final Vec3 BEFORE = FilmShips.port(FilmShips.HOUSING + 4.4F + FilmShips.SIDE, -1.6F, 0.6F);
	private static final float TURNED = 360.0F + FilmShips.PORT_TURN;

	/** Where the Falcon's model stands (time, x, y, z): out of hyperspace, under the hull, round, docked. */
	private static final float[][] FALCON = {
			{0, 60, 4, -222}, {10, 54, 3.5F, -200}, {40, 47, 3, -168}, {115, 38, -1, -110}, {175, 33, -6, -48}, {235, 44, -5.5F, 0},
			{268, 60, -1.0F, 14}, {300, 72, 4.0F, 24}, at(328, BEFORE), at(350, DOCK), at(460, DOCK)};
	/** Which way it points (degrees round y; 180 = nose to +z, 360 = nose to -z), and how it banks. */
	private static final float[][] HEADING = {{0, 180}, {235, 182}, {258, 205}, {300, 352}, {325, TURNED}, {460, TURNED}};
	private static final float[][] ROLL = {{0, 0}, {110, 0}, {150, -8}, {200, 6}, {235, 0}, {262, -20}, {292, 14}, {325, 0}, {460, 0}};

	/** The camera of each shot: where it is (the second and the third: beside the Falcon). */
	private static final float[][][] CAMERA = {
			{{0, 74, 11.0F, -216}, {20, 69, 9.5F, -210}, {115, 52, 3.0F, -166}},
			{{115, 9, -5.5F, -21}, {235, 13, -7.5F, -17}},
			{{235, 18, -4.5F, 7}, {300, 21, -3.0F, 12}, {350, 18, -0.5F, 13}},
			{at(350, FilmShips.port(5.4F, -6.0F, -17.5F)), at(460, FilmShips.port(5.0F, -5.2F, -14.0F))}};
	private static final float[][] LOOK_FIRST = {{0, 52, 3, -190}, {30, 46, 4, -165}, {75, 36, 6, -120}, {115, 30, 8, -90}};
	private static final float[][] LOOK_LAST = {at(350, FilmShips.port(1.6F, -0.2F, 0.0F)), at(460, FilmShips.port(1.5F, 0.0F, 0.0F))};

	/** The Falcon's saucer's middle above the model's ground. */
	static final float FALCON_MIDDLE = 1.125F;
	private static int drawn;

	private static float[] at(float time, Vec3 place) {
		return new float[] {time, (float) place.x, (float) place.y, (float) place.z};
	}

	private ArrivalFilm() {
	}

	/** Where the camera is and looks at a time of the film. */
	public record Shot(Vec3 position, float yaw, float pitch) {
	}

	// --- The camera ------------------------------------------------------------------------------

	/** The camera at that time (scene space). */
	public static Shot camera(float t) {
		int shot = shot(t);
		float[] at = track(CAMERA[shot], t, new float[3]);
		float[] look;

		switch (shot) {
			case 0 -> look = track(LOOK_FIRST, t, new float[3]);
			case 1 -> {
				// Under the hull with it: a little lower, looking up past it at the belly of the Tenebris.
				Vec3 f = falcon(t);
				beside(at, f);
				look = new float[] {(float) f.x - 4.0F, (float) f.y + 5.0F, (float) f.z + 12.0F};
			}
			case 2 -> {
				// Outside, beside it, as it swings round and slides up to the lock.
				Vec3 f = falcon(t);
				beside(at, f);
				float k = Mth.clamp((t - 296.0F) / 44.0F, 0.0F, 1.0F);
				k = k * k * (3.0F - 2.0F * k);
				Vec3 lock = FilmShips.port(5.0F, 0.6F, 0.0F);
				look = new float[] {Mth.lerp(k, (float) f.x - 2.0F, (float) lock.x), Mth.lerp(k, (float) f.y + 2.5F, (float) lock.y), Mth.lerp(k, (float) f.z, (float) lock.z)};
			}
			default -> look = track(LOOK_LAST, t, new float[3]);
		}

		// A jolt out of hyperspace, a small one as the clamps close.
		float shake = t < 14.0F ? 0.35F * (1.0F - t / 14.0F) : t >= CLAMPED && t < CLAMPED + 12 ? 0.08F * (1.0F - (t - CLAMPED) / 12.0F) : 0.0F;

		if (shake > 0.0F) {
			at[0] += Mth.sin(t * 2.7F) * shake;
			at[1] += Mth.sin(t * 3.9F + 1.0F) * shake;
			at[2] += Mth.sin(t * 2.1F + 2.0F) * shake * 0.5F;
		}

		double dx = look[0] - at[0];
		double dy = look[1] - at[1];
		double dz = look[2] - at[2];
		float yaw = (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG);
		float pitch = (float) (-Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
		return new Shot(new Vec3(at[0], at[1], at[2]), yaw, pitch);
	}

	private static void beside(float[] at, Vec3 f) {
		at[0] += (float) f.x;
		at[1] += (float) f.y;
		at[2] += (float) f.z;
	}

	/** Which shot runs at that time. */
	public static int shot(float t) {
		int shot = 0;

		for (int i = 1; i < CUTS.length; i++) {
			if (t >= CUTS[i]) {
				shot = i;
			}
		}

		return shot;
	}

	/** Where the Falcon's model stands at that time (scene space). */
	static Vec3 falcon(float t) {
		float[] at = track(FALCON, t, new float[3]);
		return new Vec3(at[0], at[1], at[2]);
	}

	/**
	 * A smooth way through keys (time, then values): cubic Hermite curves with Catmull-Rom slopes.
	 * The first key keeps the speed it starts with; a key where the values hold (the same as the
	 * next or the one before) and the last key are still.
	 */
	static float[] track(float[][] keys, float t, float[] out) {
		int n = keys.length;
		int dims = keys[0].length - 1;

		if (t <= keys[0][0] || n == 1) {
			System.arraycopy(keys[0], 1, out, 0, dims);
			return out;
		} else if (t >= keys[n - 1][0]) {
			System.arraycopy(keys[n - 1], 1, out, 0, dims);
			return out;
		}

		int i = 0;

		while (keys[i + 1][0] < t) {
			i++;
		}

		float h = keys[i + 1][0] - keys[i][0];
		float s = (t - keys[i][0]) / h;
		float s2 = s * s;
		float s3 = s2 * s;
		float h00 = 2.0F * s3 - 3.0F * s2 + 1.0F;
		float h10 = s3 - 2.0F * s2 + s;
		float h01 = -2.0F * s3 + 3.0F * s2;
		float h11 = s3 - s2;

		for (int d = 1; d <= dims; d++) {
			out[d - 1] = h00 * keys[i][d] + h10 * h * slope(keys, i, d) + h01 * keys[i + 1][d] + h11 * h * slope(keys, i + 1, d);
		}

		return out;
	}

	private static float slope(float[][] keys, int i, int d) {
		int n = keys.length;

		if (i == n - 1 || holds(keys, i, i + 1) || i > 0 && holds(keys, i - 1, i)) {
			return 0.0F;
		} else if (i == 0) {
			return (keys[1][d] - keys[0][d]) / (keys[1][0] - keys[0][0]);
		}

		return (keys[i + 1][d] - keys[i - 1][d]) / (keys[i + 1][0] - keys[i - 1][0]);
	}

	private static boolean holds(float[][] keys, int a, int b) {
		for (int d = 1; d < keys[a].length; d++) {
			if (Math.abs(keys[a][d] - keys[b][d]) > 1.0E-4F) {
				return false;
			}
		}

		return true;
	}

	// --- Drawing ---------------------------------------------------------------------------------

	/**
	 * Draws the film's scene at that time: {@code scene} is where the scene's origin is, relative to
	 * the camera (the pose stack is the camera's).
	 */
	public static void submit(PoseStack poseStack, SubmitNodeCollector collector, Vec3 scene, float t) {
		FilmStage.Level stage = new FilmStage.Level(poseStack, collector, scene, camera(t), t / 20.0F);
		paint(stage, t);
		stage.end();
		drawn++;
	}

	/** Phase 34: the scene at that time. */
	public static void paint(FilmStage stage, float t) {
		FilmShips.sky(stage);
		FilmShips.tenebris(stage);
		Shot eye = stage.eye();
		MeshBuilder b = stage.pen();
		Blaze blaze = new Blaze(b, eye.position().toVector3f(), eye.yaw(), eye.pitch());

		// The Falcon: a streak of light at first, then the ship.
		Vec3 at = falcon(t);
		float stretch = t < 9.0F ? 1.0F + 9.0F * (float) Math.pow(1.0F - t / 9.0F, 2.0) : 1.0F;
		float power = t < 300.0F ? 1.0F : t < 350.0F ? Mth.lerp((t - 300.0F) / 50.0F, 1.0F, 0.45F) : Math.max(0.05F, 0.45F - (t - 350.0F) / 90.0F);

		if (t > 2.5F) {
			FilmShips.falcon(b, at, track(HEADING, t, new float[1])[0], 0.0F, track(ROLL, t, new float[1])[0], stretch, 1.0F, power, t / 20.0F);
		}

		flash(b, blaze, at, t);
		lock(b, blaze, t);
		blaze.end();
	}

	/** Out of hyperspace: a flash round the Falcon and a fading line of light behind it. */
	private static void flash(MeshBuilder b, Blaze blaze, Vec3 at, float t) {
		if (t >= 16.0F) {
			return;
		}

		float k = 1.0F - t / 16.0F;
		Vector3f middle = new Vector3f((float) at.x, (float) at.y + FALCON_MIDDLE, (float) at.z);
		blaze.flare(middle, 9.0F + t * 0.6F, 0xE8F2FF, k * k, 20.0F);
		blaze.shine(middle, 22.0F, 0x7FB0FF, k * k);
		// The line it came along (from the far side, behind it).
		float length = 260.0F * k * k;
		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(Blaze.shade(0x9CC6FF, k));

		for (int i = 0; i < 2; i++) {
			Vector3f side = i == 0 ? new Vector3f(3.4F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.5F, 0.0F);
			Vector3f end = new Vector3f(middle).add(0.0F, 0.0F, -length);
			b.quad(new Vector3f(end).add(side), new Vector3f(middle).add(side), new Vector3f(middle).sub(side), new Vector3f(end).sub(side), 0.0F, 0.0F, 1.0F, 1.0F, i == 0 ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F));
		}

		b.twoSided(false);
	}

	/**
	 * At the old lock: its lamps (amber, blinking while the Falcon comes, then green), the collar that reaches out from
	 * it to the Falcon and is clamped there, and the steam it lets off.
	 */
	private static void lock(MeshBuilder b, Blaze blaze, float t) {
		float face = FilmShips.HOUSING;
		float gap = 1.35F;
		float out = Mth.clamp((t - COLLAR_OUT) / (float) (COLLAR_IN - COLLAR_OUT), 0.0F, 1.0F);
		out = out * out * (3.0F - 2.0F * out);
		boolean green = t >= GREEN;
		boolean on = green || (int) (t / 6.0F) % 2 == 0;
		int lamp = green ? 0x5CFF7C : on ? 0xFFA032 : 0x4A2C10;
		b.space(SpaceSky.SUN, 0.34F);
		b.push().translate(FilmShips.PORT.x, FilmShips.PORT.y, FilmShips.PORT.z).rotateY(FilmShips.PORT_TURN);
		b.layer(Layer.SOLID).worldLight();
		// The ring round the opening, its bolts, the door behind it.
		b.colour(0x6E747E).fit(ShipsTiles.PLATE).can(new Vector3f(face - 0.05F, 0.0F, 0.0F), new Vector3f(0.34F, 0.0F, 0.0F), 1.36F, 1.30F, 20, 6.0F, false, false);
		b.colour(0x9298A2).fit(ShipsTiles.PLATE);
		hoop(b, face + 0.29F, 1.04F, 1.30F, 20);
		b.colour(0x3A3E46).fit(ShipsTiles.CAPITAL_TRENCH).cylinder(new Vector3f(face + 0.02F, 0.0F, 0.0F), new Vector3f(0.02F, 0.0F, 0.0F), 1.05F, 1.05F, 20, 1.0F, false, true);

		for (int i = 0; i < 10; i++) {
			double a = Math.PI * 2.0 * (i + 0.5) / 10.0;
			float y = (float) Math.sin(a) * 1.17F;
			float z = (float) Math.cos(a) * 1.17F;
			b.colour(0x454A52).fit(ShipsTiles.PLATE).box(face + 0.28, y - 0.07, z - 0.07, face + 0.36, y + 0.07, z + 0.07);
		}

		float reach = gap * out;

		if (reach > 0.04F) {
			// The collar in two parts, one sliding out of the other, folds between its rings.
			float half = reach * 0.55F;
			b.colour(0x7C828C).tile(ShipsTiles.CAPITAL_TRENCH, 1.0F).can(new Vector3f(face + 0.25F, 0.0F, 0.0F), new Vector3f(half, 0.0F, 0.0F), 1.00F, 1.00F, 20, 6.0F, false, false);
			b.colour(0x565B64).tile(ShipsTiles.PLATE, 1.0F).can(new Vector3f(face + 0.25F + half, 0.0F, 0.0F), new Vector3f(Math.max(0.03F, reach - half - 0.25F), 0.0F, 0.0F), 0.90F, 0.90F, 20, 6.0F, false, false);

			for (int i = 0; i < 3; i++) {
				b.colour(0x9AA0AA).fit(ShipsTiles.PLATE).can(new Vector3f(face + 0.22F + (reach - 0.10F) * (i + 1) / 3.0F, 0.0F, 0.0F), new Vector3f(0.10F, 0.0F, 0.0F), 1.07F, 1.07F, 20, 6.0F, true, true);
			}

			b.layer(Layer.GLOW).fullBright().fit(InteriorAtlas.WHITE).colour(lamp).can(new Vector3f(face + 0.25F + reach * 0.5F, 0.0F, 0.0F), new Vector3f(0.07F, 0.0F, 0.0F), 1.085F, 1.085F, 20, 1.0F, false, false);
			b.layer(Layer.SOLID).worldLight();
			// Four claws that close over the Falcon's own ring.
			float shut = Mth.clamp((t - COLLAR_IN + 4.0F) / (CLAMPED - COLLAR_IN + 4.0F), 0.0F, 1.0F);

			for (int i = 0; i < 4; i++) {
				b.push().rotateX(45.0F + i * 90.0F).translate(face + 0.2 + reach, 1.10, 0.0).rotateZ(-38.0F * (1.0F - shut) + 4.0F);
				b.colour(0xC88A2C).fit(ShipsTiles.PLATE_PAINT).box(-0.34, -0.04, -0.17, 0.26, 0.12, 0.17);
				b.colour(0x40444C).box(0.18, -0.22, -0.13, 0.28, 0.06, 0.13);
				b.pop();
			}
		}

		for (int i = 0; i < 4; i++) {
			float y = i < 2 ? 1.28F : -1.28F;
			float z = i % 2 == 0 ? -1.72F : 1.72F;
			b.layer(Layer.SOLID).worldLight().colour(0x3C4048).fit(ShipsTiles.PLATE).box(face, y - 0.15, z - 0.26, face + 0.08, y + 0.15, z + 0.26);
			b.layer(Layer.GLOW).fullBright().fit(InteriorAtlas.WHITE).colour(lamp).box(face + 0.05, y - 0.09, z - 0.19, face + 0.13, y + 0.09, z + 0.19);
		}

		b.layer(Layer.SOLID).worldLight().white();
		b.pop();

		if (on) {
			for (int i = 0; i < 4; i++) {
				Vec3 at = FilmShips.port(face + 0.25F, i < 2 ? 1.28F : -1.28F, i % 2 == 0 ? -1.72F : 1.72F);
				blaze.shine(at.toVector3f(), 0.95F, lamp, 0.55F);
			}
		}

		for (int i = 0; i < 5; i++) {
			float angle = i * 1.256F + 0.4F;
			Vector3f way = new Vector3f(FilmShips.PORT_ON).mul(Mth.cos(angle)).add(0.0F, Mth.sin(angle), 0.0F);
			Vec3 at = FilmShips.port(face + 0.25F + gap, Mth.sin(angle) * 1.05F, Mth.cos(angle) * 1.05F);
			blaze.steam(at.toVector3f(), way, 0.95F, t - CLAMPED - i % 2, 34.0F, 11L + i);
			blaze.steam(at.toVector3f(), way, 0.4F, t - COLLAR_OUT - i * 2, 14.0F, 31L + i);
		}
	}

	/** A flat ring that faces out of the lock. */
	private static void hoop(MeshBuilder b, float x, float inner, float outer, int parts) {
		for (int i = 0; i < parts; i++) {
			double a0 = Math.PI * 2.0 * i / parts;
			double a1 = Math.PI * 2.0 * (i + 1) / parts;
			b.polyFacing(List.of(new Vector3f(x, (float) Math.sin(a0) * inner, (float) Math.cos(a0) * inner), new Vector3f(x, (float) Math.sin(a1) * inner, (float) Math.cos(a1) * inner),
					new Vector3f(x, (float) Math.sin(a1) * outer, (float) Math.cos(a1) * outer), new Vector3f(x, (float) Math.sin(a0) * outer, (float) Math.cos(a0) * outer)), new Vector3f(1.0F, 0.0F, 0.0F));
		}
	}

	// --- Helpers ---------------------------------------------------------------------------------

	static MeshBuilder builder(Mesh mesh) {
		return new MeshBuilder((layer, xyzuv, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> mesh.add(xyzuv, nx, ny, nz, colours,
				lightMode, fixedLight, anim, samples));
	}

	static void submit(SubmitNodeCollector collector, PoseStack poseStack, Layer layer, Mesh mesh) {
		if (mesh.isEmpty()) {
			return;
		}

		boolean alpha = layer == Layer.GLASS || layer == Layer.HOLO;
		collector.submitCustomGeometry(poseStack, InteriorScene.renderType(layer), (pose, buffer) -> mesh.emit(pose, buffer, (anim, quad) -> 1.0F, alpha));
	}

	static int argb(float a, float r, float g, float b) {
		return Math.round(Mth.clamp(a, 0.0F, 1.0F) * 255.0F) << 24 | Math.round(Mth.clamp(r, 0.0F, 1.0F) * 255.0F) << 16
				| Math.round(Mth.clamp(g, 0.0F, 1.0F) * 255.0F) << 8 | Math.round(Mth.clamp(b, 0.0F, 1.0F) * 255.0F);
	}

	/** Only for tests: where the camera and the Falcon are at that time. */
	public static String describeForTest(float t) {
		Shot shot = camera(t);
		return "camera " + shot.position() + " yaw " + shot.yaw() + " pitch " + shot.pitch() + ", falcon " + falcon(t);
	}

	/** Only for tests: how many frames of the film were drawn. */
	public static int drawnForTest() {
		return drawn;
	}
}
