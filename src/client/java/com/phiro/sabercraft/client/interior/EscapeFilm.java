package com.phiro.sabercraft.client.interior;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.voyage.flight.Blaze;
import com.phiro.sabercraft.interior.DestroyerInterior;

/**
 * Phase 24: the end of the Tenebris, seen from outside (played by
 * {@link com.phiro.sabercraft.client.story.StoryCinema}, drawn far from every plot like the
 * arrival, {@link ArrivalFilm}, whose stars and ship it shares), in four shots:
 *
 * <ol>
 * <li>Out of the hangar: the Falcon drops out of the opening under the bow, its engines flare and it
 * races off; the first blasts break out of the hull.</li>
 * <li>The chase: ahead of the Falcon looking back: behind it the Tenebris, blast after blast along
 * its back, the reactor's fire breaking through amidships.</li>
 * <li>The end: far away, the Falcon coming towards the camera; a chain of blasts, then the core:
 * a white flash, a fireball as large as the ship, a ring of fire racing out, the wreck torn
 * apart.</li>
 * <li>The jump: beside the Falcon as the ring comes; it stretches into a line of light and is
 * gone a moment before the ring sweeps through where it was. The camera turns to what is left of the
 * Tenebris: two halves that burn and drift apart.</li>
 * </ol>
 *
 * <p>Also the short look from outside in the film of her flight ({@link #tieCamera}): her TIE drops
 * out of the hangar and screams off into space, a blast on the hull behind it.
 *
 * <p>Everything is in scene space as in the arrival: the Tenebris at its origin ({@link FilmShips}), its bow to -z.
 */
public final class EscapeFilm {
	/** How long the film is (ticks). */
	public static final int LENGTH = 440;
	/** When each shot starts (ticks). */
	public static final int[] CUTS = {0, 100, 200, 320};
	/** The film's moments (ticks): the core goes, the wreck is gone, the jump, the ring's speed (blocks a tick). */
	public static final int CORE = 262;
	static final int WRECK = 266;
	public static final int JUMP = 360;
	/** When the ring sweeps through where the Falcon was. */
	static final int SWEEP = 371;
	/** How long the look at her TIE leaving is (ticks, the part of her film drawn out here). */
	public static final int TIE_SHOT = 60;

	/** The Falcon's way (time, x, y, z) and roll. */
	private static final float[][] FALCON = {
			{0, 0, -2, 7}, {14, 0, -10, 5}, {34, 2, -19, -6}, {70, 12, -27, -62}, {100, 28, -30, -128}, {150, 44, -31, -192},
			{200, 64, -31, -250}, {260, 98, -28, -326}, {320, 140, -25, -412}, {360, 170, -23, -470}};
	private static final float[][] ROLL = {{0, 0}, {30, 0}, {50, -18}, {80, 10}, {110, -6}, {170, 14}, {230, -8}, {300, 0}, {360, 0}};

	/** The cameras: where (null: relative to the Falcon), and what they look at. */
	private static final float[][] CAMERA_FIRST = {{0, -19, -24, 40}, {38, -10, -28, 15}, {60, 0, -30, -23}, {80, 9, -33, -58}, {100, 20, -35, -106}};
	private static final float[][] CAMERA_WIDE = {{200, 142, 2, -326}, {262, 116, 5, -246}, {320, 110, 9, -232}};

	/** Her TIE in the look from outside: its way (time, x, y, z) and the camera's. */
	private static final float[][] TIE = {{0, 0, -4, 5}, {10, 0.5F, -12, 3}, {25, 6, -21, -10}, {40, 17, -27, -32}, {60, 38, -33, -72}};

	/** A blast on the hull before the core: when, where, which way it bursts, how large. */
	private record Blast(float time, Vector3f at, Vector3f out, float size, long seed) {
	}

	private static final List<Blast> BLASTS = new ArrayList<>();
	/** Fires that burn on in the two halves: in which one, where (scene space as she lay whole), which way, how large. */
	private static final List<Blast> EMBERS = new ArrayList<>();
	/** The pieces of the wreck: start (x, y, z), way per tick (x, y, z), size, turn per tick. */
	private static final float[][] WRECKAGE = new float[110][];

	static {
		Random random = new Random(1977L);

		// A few on the belly as the Falcon leaves (seen from below).
		for (float t : new float[] {16, 30, 46, 62, 80, 94}) {
			float z = -66.0F + random.nextFloat() * 110.0F;
			float x = (random.nextBoolean() ? 1.0F : -1.0F) * (16.0F + random.nextFloat() * Math.max(2.0F, FilmShips.half(z) * 0.75F - 16.0F));
			blast(t, x, z, false, 5.0F + random.nextFloat() * 4.0F, random);
		}

		// Then more and more along the back.
		for (int i = 0; i < 34; i++) {
			float t = 104.0F + i * 4.6F + random.nextFloat() * 3.0F;
			float z = -130.0F + random.nextFloat() * 236.0F;
			blast(t, (random.nextFloat() * 2.0F - 1.0F) * FilmShips.half(z) * 0.85F, z, true, 6.0F + random.nextFloat() * 7.0F + i * 0.35F, random);
		}

		// The chain before the core: along the line where she breaks.
		for (int i = 0; i < 9; i++) {
			float side = i % 2 == 0 ? 1.0F : -1.0F;
			float z = FilmShips.BREAK.z + (random.nextFloat() - 0.5F) * 18.0F;
			blast(236.0F + i * 2.8F, side * i / 9.0F * FilmShips.half(z), z, true, 15.0F + i * 1.2F, random);
		}

		for (int i = 0; i < 15; i++) {
			// (Most of them where she broke, on both sides of the gap.)
			boolean bow = i % 3 == 0;
			float z = i < 9 ? FilmShips.BREAK.z + (bow ? -14.0F : 4.0F) + (random.nextFloat() - 0.5F) * 8.0F : bow ? -75.0F - random.nextFloat() * 50.0F : -20.0F + random.nextFloat() * 120.0F;
			float x = (random.nextFloat() * 2.0F - 1.0F) * FilmShips.half(z) * 0.8F;
			Vector3f at = FilmShips.hull(x, z, true);
			Vector3f out = new Vector3f(0.0F, 1.0F, 0.0F);

			if (i < 9) {
				at.y = Mth.lerp(random.nextFloat(), FilmShips.hull(x, z, false).y, at.y);
				out = new Vector3f(0.0F, 0.35F, bow ? 1.0F : -1.0F).normalize();
			}

			EMBERS.add(new Blast(bow ? 1.0F : 0.0F, at, out, 7.0F + random.nextFloat() * 8.0F, 300L + i));
		}

		for (int i = 0; i < WRECKAGE.length; i++) {
			float z = FilmShips.BREAK.z + (float) random.nextGaussian() * 34.0F;
			float half = FilmShips.half(Math.max(-150.0F, z));
			float x = (random.nextFloat() * 2.0F - 1.0F) * half;
			float y = FilmShips.LIFT + (float) random.nextGaussian() * 8.0F;
			Vector3f out = new Vector3f(x * 0.8F, (y - FilmShips.LIFT) * 1.6F, (z - FilmShips.BREAK.z) * 0.9F).normalize().mul(0.25F + random.nextFloat() * random.nextFloat() * 2.4F);
			float s = random.nextFloat();
			WRECKAGE[i] = new float[] {x, y, z, out.x, out.y, out.z, 0.7F + s * s * s * 3.6F, (random.nextFloat() - 0.5F) * 7.0F};
		}
	}

	private static int drawn;

	private static void blast(float time, float x, float z, boolean top, float size, Random random) {
		BLASTS.add(new Blast(time, FilmShips.hull(x, z, top), new Vector3f((random.nextFloat() - 0.5F) * 0.5F, top ? 1.0F : -1.0F, (random.nextFloat() - 0.5F) * 0.5F).normalize(), size, BLASTS.size() + 1L));
	}

	private EscapeFilm() {
	}

	// --- The camera ------------------------------------------------------------------------------

	/** The camera at that time (scene space). */
	public static ArrivalFilm.Shot camera(float t) {
		int shot = shot(t);
		Vec3 f = falcon(Math.min(t, JUMP));
		Vec3 cam;
		Vec3 look;

		switch (shot) {
			case 0 -> {
				float[] at = ArrivalFilm.track(CAMERA_FIRST, t, new float[3]);
				cam = new Vec3(at[0], at[1], at[2]);
				// At the opening first, then on the Falcon as it comes out.
				float k = Mth.clamp((t - 6.0F) / 20.0F, 0.0F, 1.0F);
				look = new Vec3(0.0, -4.0, 6.0).lerp(f.add(0.0, 1.0, 0.0), k * k * (3.0F - 2.0F * k));
			}
			case 1 -> {
				// Ahead of it, looking back past it at the burning ship.
				float u = (t - 100.0F) / 100.0F;
				cam = f.add(9.0 - u * 3.0, 3.5 + u * 1.5, -17.0 + u * 2.0);
				look = f.add(0.0, 1.0, 0.0).lerp(new Vec3(0.0, 12.0, 0.0), 0.12 + u * 0.08);
			}
			case 2 -> {
				float[] at = ArrivalFilm.track(CAMERA_WIDE, t, new float[3]);
				cam = new Vec3(at[0], at[1], at[2]);
				look = new Vec3(16.0, 10.0, -40.0);
			}
			default -> {
				// Ahead of it, looking back past it at the fire and the ring that comes; it jumps past the camera,
				// which then nears what is left of her a little.
				Vec3 still = falcon(Math.min(t, JUMP - 2));
				Vec3 d = heading(FALCON, JUMP);
				Vec3 side = new Vec3(-d.z, 0.0, d.x).normalize();
				float k = smooth((t - TURN) / 40.0F);
				Vec3 wreck = new Vec3(4.0, 14.0, -30.0);
				cam = still.add(d.scale(14.0)).add(side.scale(10.0)).add(0.0, 3.2, 0.0);
				Vec3 back = wreck.subtract(cam).normalize();
				Vec3 near = still.add(0.0, 1.0, 0.0).subtract(cam).normalize();
				cam = cam.add(back.scale(70.0 * smooth((t - TURN) / 110.0F)));
				look = cam.add(near.lerp(back, Mth.lerp(k, 0.45F, 0.96F)));
			}
		}

		float shake = shake(t);

		if (shake > 0.0F) {
			cam = cam.add(Mth.sin(t * 2.9F) * shake, Mth.sin(t * 3.7F + 1.0F) * shake, Mth.sin(t * 2.3F + 2.0F) * shake * 0.6F);
		}

		return look(cam, look);
	}

	/** When the camera starts to turn back to her after the jump. */
	private static final float TURN = 366.0F;

	/** How hard the camera shakes then (the core's blast, the ring sweeping past). */
	private static float shake(float t) {
		float s = 0.0F;

		if (t >= CORE && t < CORE + 30) {
			s = Math.max(s, 1.2F * (1.0F - (t - CORE) / 30.0F));
		}

		if (t >= SWEEP && t < SWEEP + 20) {
			s = Math.max(s, 0.45F * (1.0F - (t - SWEEP) / 20.0F));
		}

		if (t < 30.0F) {
			s = Math.max(s, 0.12F);
		}

		return s;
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

	/** Where the Falcon's model stands at that time (scene space); after the jump far ahead. */
	static Vec3 falcon(float t) {
		float[] at = ArrivalFilm.track(FALCON, Math.min(t, JUMP), new float[3]);
		Vec3 p = new Vec3(at[0], at[1], at[2]);

		if (t > JUMP) {
			// Into hyperspace: gone ahead in a moment.
			Vec3 d = heading(FALCON, JUMP);
			float k = Math.min(1.0F, (t - JUMP) / 6.0F);
			p = p.add(d.scale(900.0 * k * k));
		}

		return p;
	}

	/** The way something moves at that time on its track (length 1). */
	private static Vec3 heading(float[][] keys, float t) {
		float[] a = ArrivalFilm.track(keys, Math.max(keys[0][0], t - 1.0F), new float[3]);
		float[] b = ArrivalFilm.track(keys, Math.min(keys[keys.length - 1][0], t + 1.0F), new float[3]);
		Vec3 d = new Vec3(b[0] - a[0], b[1] - a[1], b[2] - a[2]);

		if (d.lengthSqr() < 1.0E-6) {
			float[] c = ArrivalFilm.track(keys, keys[keys.length - 2][0], new float[3]);
			float[] e = keys[keys.length - 1];
			d = new Vec3(e[1] - c[0], e[2] - c[1], e[3] - c[2]);
		}

		return d.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 0.0, -1.0) : d.normalize();
	}

	/** A camera at that point looking at another. */
	private static ArrivalFilm.Shot look(Vec3 cam, Vec3 at) {
		Vec3 d = at.subtract(cam);
		double flat = Math.sqrt(d.x * d.x + d.z * d.z);
		float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(d.y, flat));
		return new ArrivalFilm.Shot(cam, yaw, pitch);
	}

	/** Her TIE leaving, from outside: the camera under the hull as it drops out and screams past. */
	public static ArrivalFilm.Shot tieCamera(float t) {
		Vec3 cam = new Vec3(11.0 - t * 0.04, -22.0, -6.0 - t * 0.05);
		Vec3 at = tie(t);
		float k = Mth.clamp((t - 2.0F) / 10.0F, 0.0F, 1.0F);
		Vec3 look = new Vec3(0.0, -5.0, 6.0).lerp(at, k);
		return look(cam, look);
	}

	/** Where her TIE is in the look from outside (scene space). */
	static Vec3 tie(float t) {
		float[] at = ArrivalFilm.track(TIE, Mth.clamp(t, 0.0F, TIE_SHOT), new float[3]);
		return new Vec3(at[0], at[1], at[2]);
	}

	// --- Her TIE in the hangar ---------------------------------------------------------------------

	/** Her film's moments (ticks): it lifts off, glides over the field, drops through it. */
	public static final int TIE_LIFT = 192;
	static final int TIE_GLIDE = 212;
	static final int TIE_DIVE = 236;
	public static final int TIE_GONE = 256;

	/**
	 * Phase 24: where her TIE is in the hangar (plot space) at that time of her film, and how it is
	 * turned: {x, y, z, heading, pitch, roll, engines 0..1}; parked before it lifts (a negative time:
	 * no film runs), null once it is gone through the field.
	 */
	public static float @Nullable [] hangarTie(float t) {
		Vec3 park = DestroyerInterior.ESCAPE_TIE;
		float x = (float) park.x;
		float y = (float) park.y;
		float z = (float) park.z;

		if (t < TIE_LIFT) {
			return new float[] {x, y, z, -90.0F, 0.0F, 0.0F, t > TIE_LIFT - 14 ? 0.4F : 0.0F};
		}

		if (t >= TIE_GONE) {
			return null;
		}

		if (t < TIE_GLIDE) {
			// Up off its wings, rocking a little.
			float u = smooth((t - TIE_LIFT) / (TIE_GLIDE - TIE_LIFT));
			return new float[] {x, y + 1.9F * u, z, -90.0F, Mth.sin(t * 0.4F) * 2.0F * u, Mth.sin(t * 0.3F) * 3.0F * u, 0.5F + 0.3F * u};
		}

		if (t < TIE_DIVE) {
			// Across to the middle of the field, banking into it.
			float u = smooth((t - TIE_GLIDE) / (TIE_DIVE - TIE_GLIDE));
			float gx = DestroyerInterior.FIELD_X0 + 9.0F;
			return new float[] {Mth.lerp(u, x, gx), y + 1.9F - 0.4F * u, Mth.lerp(u, z, z + 1.0F), -90.0F, -6.0F * u, Mth.sin(u * Mth.PI) * -16.0F, 0.85F};
		}

		// Nose down and through the field, faster and faster.
		float u = (t - TIE_DIVE) / (TIE_GONE - TIE_DIVE);
		float gx = DestroyerInterior.FIELD_X0 + 9.0F;
		float drop = 18.0F * u * u;
		return new float[] {gx + 2.5F * u, y + 1.5F - drop, z + 1.0F, -90.0F, -6.0F - 74.0F * smooth(Math.min(1.0F, u * 2.0F)), 0.0F, 1.0F};
	}

	private static float smooth(float u) {
		float x = Mth.clamp(u, 0.0F, 1.0F);
		return x * x * (3.0F - 2.0F * x);
	}

	/** Draws her TIE in the hangar (plot space) into the moving parts. */
	public static void drawHangarTie(MeshBuilder b, float[] at) {
		if (at[1] < DestroyerInterior.HANGAR - 5.0F) {
			return;
		}

		b.push().translate(at[0], at[1], at[2]).rotateY(at[3]).rotateX(at[4]).rotateZ(at[5]);
		DestroyerRooms.tie(b, 0.0F, 0.0F, 0.0F);

		if (at[6] > 0.0F) {
			// The engines' glow at the back of the ball.
			int glow = ArrivalFilm.argb(1.0F, 0.95F * at[6], 0.45F * at[6], 0.25F * at[6]);
			b.layer(Layer.GLOW).fullBright().twoSided(true).colour(glow).fit(InteriorAtlas.WHITE);
			b.rect(-0.35F, 0.35F, 1.27F, 0.7F, 0.0F, 0.0F, 0.0F, -0.7F, 0.0F);
			b.layer(Layer.SOLID).worldLight().white().twoSided(false);
		}

		b.pop();
	}

	// --- Drawing ---------------------------------------------------------------------------------

	/** Draws the film's scene at that time ({@code scene}: its origin relative to the camera). */
	public static void submit(PoseStack poseStack, SubmitNodeCollector collector, Vec3 scene, float t) {
		FilmStage.Level stage = new FilmStage.Level(poseStack, collector, scene, camera(t), t / 20.0F);
		paint(stage, t);
		stage.end();
		drawn++;
	}

	/** Her TIE leaving, from outside: the Tenebris, the TIE dropping out of the hangar, a blast behind it. */
	public static void submitTie(PoseStack poseStack, SubmitNodeCollector collector, Vec3 scene, float t) {
		FilmStage.Level stage = new FilmStage.Level(poseStack, collector, scene, tieCamera(t), t / 20.0F);
		paintTie(stage, t);
		stage.end();
		drawn++;
	}

	private static Blaze blaze(FilmStage stage, MeshBuilder b) {
		ArrivalFilm.Shot eye = stage.eye();
		return new Blaze(b, eye.position().toVector3f(), eye.yaw(), eye.pitch());
	}

	/** Phase 34: the end of the Tenebris at that time. */
	public static void paint(FilmStage stage, float t) {
		FilmShips.sky(stage);
		// (Her halves are made while the picture is still black.)
		FilmShips.halves(stage);

		if (t < WRECK) {
			FilmShips.tenebris(stage);
		} else {
			FilmShips.broken(stage, t - WRECK);
		}

		MeshBuilder b = stage.pen();
		b.space(com.phiro.sabercraft.client.voyage.flight.SpaceSky.SUN, 0.34F);
		Blaze blaze = blaze(stage, b);

		// The Falcon (until it is a line of light).
		if (t < JUMP + 6) {
			Vec3 at = falcon(t);
			Vec3 d = heading(FALCON, Math.min(t, JUMP));
			float heading = (float) Math.toDegrees(Math.atan2(-d.x, -d.z));
			float pitch = (float) Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
			float roll = ArrivalFilm.track(ROLL, Math.min(t, JUMP), new float[1])[0];
			float k = Mth.clamp((t - JUMP) / 6.0F, 0.0F, 1.0F);
			FilmShips.falcon(b, at, heading, pitch, roll, 1.0F + 40.0F * k, 1.0F - 0.6F * k, t < 10.0F ? 0.5F + t / 20.0F : 1.0F, t / 20.0F);

			if (t > 10.0F && t < 40.0F) {
				// Its engines flare as it races off.
				float flare = 1.0F - Math.abs(t - 25.0F) / 15.0F;
				Vector3f tail = new Vector3f((float) (at.x - d.x * 5.4), (float) (at.y - d.y * 5.4) + ArrivalFilm.FALCON_MIDDLE, (float) (at.z - d.z * 5.4));
				blaze.shine(tail, 7.0F, 0x78B4FF, 0.8F * flare);
			}
		}

		blasts(blaze, t);
		core(b, blaze, t);
		jumpFlash(b, blaze, t);
		blaze.end();
	}

	/** Phase 34: her TIE at that time. */
	public static void paintTie(FilmStage stage, float t) {
		FilmShips.sky(stage);
		FilmShips.tenebris(stage);
		MeshBuilder b = stage.pen();
		Blaze blaze = blaze(stage, b);
		Vec3 at = tie(t);
		Vec3 d = heading(TIE, Mth.clamp(t, 0.0F, TIE_SHOT));
		float heading = (float) Math.toDegrees(Math.atan2(-d.x, -d.z));
		float pitch = (float) Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
		FilmShips.tie(b, at, heading, pitch, Mth.sin(t * 0.12F) * 25.0F, 0.72F, 1.0F, t / 20.0F);

		// A blast breaks out of the hull behind it (the reactor's fire has reached the hangar deck).
		Vector3f down = new Vector3f(0.0F, -1.0F, 0.0F);
		blaze.burst(FilmShips.hull(-3.0F, -116.0F, false), down, 9.0F, t - 29.0F, 5L);
		blaze.burst(FilmShips.hull(9.0F, -96.0F, false), down, 7.0F, t - 42.0F, 6L);
		blaze.end();
	}

	/** The blasts along the hull so far: each leaves a fire burning. Amidships the reactor's fire breaks through. */
	private static void blasts(Blaze blaze, float t) {
		if (t >= WRECK) {
			return;
		}

		for (Blast blast : BLASTS) {
			float age = t - blast.time;

			if (age >= 0.0F) {
				blaze.burst(blast.at, blast.out, blast.size, age, blast.seed);

				if (age > 10.0F) {
					blaze.burn(blast.at, blast.out, blast.size * 0.55F, t, Math.min(1.0F, (age - 10.0F) / 14.0F), blast.seed);
				}
			}
		}

		if (t > 140.0F) {
			float k = Math.min(1.0F, (t - 140.0F) / 110.0F);
			float flicker = 0.86F + 0.14F * Mth.sin(t * 0.9F);
			Vector3f up = new Vector3f(0.0F, 1.0F, 0.0F);

			// Along the line where she will break the fire eats its way outwards.
			for (int i = -6; i <= 6; i++) {
				float far = Math.abs(i) / 6.0F;
				float here = Mth.clamp((k - far * 0.75F) * 4.0F, 0.0F, 1.0F);
				float z = FilmShips.BREAK.z + Mth.sin(i * 2.4F) * 6.0F;
				Vector3f at = FilmShips.hull(i / 6.5F * FilmShips.half(z), z, true);
				blaze.burn(at, up, (9.0F + 9.0F * k) * (1.0F - 0.45F * far), t + i * 5.0F, here, 100L + i);
				blaze.shine(at, (18.0F + 24.0F * k) * here, 0xFFB060, 0.55F * here * flicker);
			}

			blaze.shine(new Vector3f(FilmShips.BREAK), 30.0F + 70.0F * k, 0xFF9A48, 0.5F * k * flicker);
		}
	}

	/** The core: the flash, the fireball as large as the ship, the ring racing out, the halves of her and their wreckage. */
	private static void core(MeshBuilder b, Blaze blaze, float t) {
		float age = t - CORE;

		if (age < 0.0F) {
			return;
		}

		Vector3f middle = new Vector3f(FilmShips.BREAK);
		blaze.core(middle, 118.0F, age, 128.0F, 9L);

		// The ring: tilted a little, so that it sweeps through where the Falcon flew.
		Vec3 away = falcon(JUMP).subtract(middle.x, middle.y, middle.z);
		float far = (float) away.length();
		float radius = 20.0F + (far - 20.0F) * age / (SWEEP - CORE);
		float fade = Mth.clamp(1.0F - (age - 90.0F) / 70.0F, 0.0F, 1.0F);
		Vector3f to = away.normalize().toVector3f();
		Vector3f normal = new Vector3f(to).cross(new Vector3f(0.0F, 1.0F, 0.0F).cross(to)).normalize().rotateAxis(0.55F, to.x, to.y, to.z);
		blaze.ring(middle, normal, radius, 14.0F + radius * 0.07F, fade * (0.55F + 0.45F * Math.max(0.0F, 1.0F - age / 60.0F)), 0xA8CCFF, 3L);
		blaze.ring(middle, normal, radius * 0.86F, 10.0F + radius * 0.06F, fade * 0.55F, 0xFF9A50, 4L);

		if (t < WRECK) {
			return;
		}

		float w = t - WRECK;

		for (Blast ember : EMBERS) {
			Matrix4f place = ember.time > 0.5F ? FilmShips.bow(w) : FilmShips.stern(w);
			Vector3f at = place.transformPosition(new Vector3f(ember.at));
			Vector3f out = place.transformDirection(new Vector3f(ember.out));
			blaze.burn(at, out, ember.size, t, Mth.clamp(1.1F - w / 260.0F, 0.0F, 1.0F), ember.seed);
		}

		// More of her goes up after it.
		for (int i = 0; i < 9; i++) {
			Blast ember = EMBERS.get((i * 4 + 1) % EMBERS.size());
			Matrix4f place = ember.time > 0.5F ? FilmShips.bow(w) : FilmShips.stern(w);
			blaze.burst(place.transformPosition(new Vector3f(ember.at)), place.transformDirection(new Vector3f(ember.out)), 12.0F + i % 3 * 5.0F, w - 34.0F - i * 15.0F, 60L + i);
		}

		for (float[] piece : WRECKAGE) {
			blaze.chip(new Vector3f(piece[0] + piece[3] * w, piece[1] + piece[4] * w, piece[2] + piece[5] * w), piece[6], piece[7] * w, 0.7F * Math.max(0.0F, 1.0F - w / 60.0F));
		}
	}

	/** The jump: a flash where the Falcon went, a line of light fading ahead of it. */
	private static void jumpFlash(MeshBuilder b, Blaze blaze, float t) {
		float age = t - JUMP;

		if (age < 0.0F || age > 26.0F) {
			return;
		}

		Vec3 at = falcon(JUMP);
		Vec3 d = heading(FALCON, JUMP);
		Vector3f middle = new Vector3f((float) at.x, (float) at.y + ArrivalFilm.FALCON_MIDDLE, (float) at.z);
		float k = 1.0F - age / 26.0F;
		blaze.flare(middle, 2.0F + age * 0.25F, 0xDCEBFF, k * k * k, 15.0F);
		blaze.shine(middle, 7.0F, 0x6FA8FF, k * k * 0.8F);
		Vector3f along = d.toVector3f().mul(500.0F * Math.min(1.0F, age / 4.0F));
		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(Blaze.shade(0x8CC0FF, k));

		for (int i = 0; i < 2; i++) {
			Vector3f side = i == 0 ? new Vector3f(0.0F, 0.9F, 0.0F) : new Vector3f(along).cross(new Vector3f(0.0F, 1.0F, 0.0F)).normalize(0.9F);
			Vector3f end = new Vector3f(middle).add(along);
			b.quad(new Vector3f(middle).add(side), new Vector3f(end).add(side), new Vector3f(end).sub(side), new Vector3f(middle).sub(side), 0.0F, 0.0F, 1.0F, 1.0F, i == 0 ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F));
		}

		b.twoSided(false);
	}

	/** Only for tests: where the camera and the Falcon are at that time. */
	public static String describeForTest(float t) {
		ArrivalFilm.Shot shot = camera(t);
		return "camera " + shot.position() + " yaw " + shot.yaw() + " pitch " + shot.pitch() + ", falcon " + falcon(t);
	}

	/** Only for tests: how many frames were drawn. */
	public static int drawnForTest() {
		return drawn;
	}
}
