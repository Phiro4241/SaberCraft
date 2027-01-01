package com.phiro.sabercraft.client.interior;

import java.util.List;
import java.util.Random;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.craft.Destroyer;
import com.phiro.sabercraft.client.voyage.craft.Falcon;
import com.phiro.sabercraft.client.voyage.craft.Ties;
import com.phiro.sabercraft.client.voyage.flight.SpaceSky;

/**
 * Phase 34: the ships in the first chapter's films out in space: the very ones one meets in the second chapter.
 * The Tenebris lies at the scene's zero, her bow to -z (160 before it, her stern 128 behind it), her edge 8 above it.
 */
public final class FilmShips {
	/** How large she is drawn, how far back and how high. */
	static final float SCALE = 0.90F;
	static final float AFT = 11.0F;
	static final float LIFT = 8.0F;
	/** The Falcon and the fighters beside her. */
	static final float CRAFT = 0.46F;
	/** The middle of the Falcon's locks above the ground it would stand on, and how far out they reach. */
	static final float LOCK = 3.95F;
	static final float SIDE = 11.94F * CRAFT;
	/** What the stars throw on the side the sun does not reach. */
	private static final float AMBIENT = 0.70F;
	/** Where she breaks in two (scene space). */
	static final Vector3f BREAK = new Vector3f(0.0F, LIFT + 4.0F, AFT - 66.0F * SCALE);

	/** The old lock in her edge (to +x), and the ways from it: out of the hull, along it to the stern. */
	static final float PORT_Z = 24.75F;
	static final Vector3f PORT = new Vector3f(half(PORT_Z), LIFT, PORT_Z);
	/** How far the edge is turned from the scene's z (degrees). */
	static final float PORT_TURN = (float) Math.toDegrees(Math.atan2(Destroyer.HALF, Destroyer.BOW - Destroyer.STERN));
	static final Vector3f PORT_OUT = new Vector3f(Mth.cos(PORT_TURN * Mth.DEG_TO_RAD), 0.0F, -Mth.sin(PORT_TURN * Mth.DEG_TO_RAD));
	static final Vector3f PORT_ON = new Vector3f(Mth.sin(PORT_TURN * Mth.DEG_TO_RAD), 0.0F, Mth.cos(PORT_TURN * Mth.DEG_TO_RAD));
	/** How far the lock's housing stands out of the edge. */
	static final float HOUSING = 0.85F;

	private FilmShips() {
	}

	/** Half her width at a place of the scene. */
	static float half(float z) {
		return Destroyer.half((AFT - z) / SCALE) * SCALE;
	}

	/** A place on her hull over (or under) a point of the scene; in the middle of her back it is the city's roof. */
	static Vector3f hull(float x, float z, boolean top) {
		float mx = -x / SCALE;
		float mz = (AFT - z) / SCALE;
		float y = top ? Destroyer.roof(mx, mz) : Destroyer.keel(mx, mz);

		if (top && Math.abs(mx) < Destroyer.city(mz)) {
			y = 25.5F;
		}

		return new Vector3f(x, LIFT + y * SCALE, z);
	}

	/** A place in front of the lock: so far out, up and along the hull to the stern. */
	static Vec3 port(float out, float up, float on) {
		return new Vec3(PORT.x + PORT_OUT.x * out + PORT_ON.x * on, PORT.y + up, PORT.z + PORT_OUT.z * out + PORT_ON.z * on);
	}

	// --- The sky -----------------------------------------------------------------------------------

	static void sky(FilmStage stage) {
		stage.sky("sky", FilmShips::stars);
	}

	private static void spot(MeshBuilder b, Vector3f way, float far, float size, int tile, int colour, float turn) {
		Vector3f side = Math.abs(way.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F).cross(way).normalize() : new Vector3f(1.0F, 0.0F, 0.0F).cross(way).normalize();
		Vector3f up = new Vector3f(way).cross(side).normalize();
		float c = Mth.cos(turn) * size;
		float s = Mth.sin(turn) * size;
		Vector3f u = new Vector3f(side).mul(c).add(new Vector3f(up).mul(s));
		Vector3f v = new Vector3f(side).mul(-s).add(new Vector3f(up).mul(c));
		Vector3f p = new Vector3f(way).mul(far);
		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(tile).colour(colour);
		b.quad(new Vector3f(p).sub(u).add(v), new Vector3f(p).add(u).add(v), new Vector3f(p).add(u).sub(v), new Vector3f(p).sub(u).sub(v), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(way).negate());
	}

	/** Stars, denser in the band of the galaxy, veils of far light in it, and the sun. */
	private static void stars(MeshBuilder b) {
		Random random = new Random(1313L);
		float far = 980.0F;
		// The dark behind it all (the sky of the world the film is drawn in does not show through).
		b.layer(Layer.SOLID).fullBright().twoSided(true).fit(InteriorAtlas.WHITE).colour(0x04050A).sphere(new Vector3f(), 1200.0F, 20, 12).twoSided(false);
		// The galaxy's plane, tilted across the sky.
		Vector3f pole = new Vector3f(0.42F, 0.80F, -0.43F).normalize();
		Vector3f one = new Vector3f(pole).cross(new Vector3f(0.0F, 0.0F, 1.0F)).normalize();
		Vector3f two = new Vector3f(pole).cross(one).normalize();

		for (int i = 0; i < 150; i++) {
			double a = Math.PI * 2.0 * (i + random.nextFloat()) / 150.0;
			Vector3f way = new Vector3f(one).mul((float) Math.cos(a)).add(new Vector3f(two).mul((float) Math.sin(a))).add(new Vector3f(pole).mul((float) random.nextGaussian() * 0.07F)).normalize();
			int colour = i % 4 == 0 ? 0x100B16 : i % 4 == 1 ? 0x080F18 : i % 4 == 2 ? 0x0B0E17 : 0x120D0F;
			spot(b, way, far, 110.0F + random.nextFloat() * 170.0F, EffectsTiles.DOT, colour, random.nextFloat() * 6.28F);
		}

		for (int i = 0; i < 1700; i++) {
			Vector3f way = new Vector3f((float) random.nextGaussian(), (float) random.nextGaussian(), (float) random.nextGaussian()).normalize();

			if (i % 2 == 0) {
				way.sub(new Vector3f(pole).mul(way.dot(pole) * (0.80F + 0.18F * random.nextFloat()))).normalize();
			}

			float k = random.nextFloat();
			float bright = 0.30F + 0.70F * k * k;
			float warm = random.nextFloat();
			int tint = warm < 0.14F ? 0xFFD2A8 : warm < 0.34F ? 0xBFD4FF : 0xF4F6FF;
			int colour = Math.round((tint >> 16 & 255) * bright) << 16 | Math.round((tint >> 8 & 255) * bright) << 8 | Math.round((tint & 255) * bright);
			spot(b, way, far, 2.2F + 3.4F * k * k, EffectsTiles.DOT, colour, 0.0F);

			if (k > 0.985F) {
				spot(b, way, far, 15.0F, EffectsTiles.STAR, tint & 0x7F7F7F, random.nextFloat() * 0.6F);
			}
		}

		Vector3f sun = new Vector3f(SpaceSky.SUN);
		spot(b, sun, far, 260.0F, EffectsTiles.DOT, 0x5A4A34, 0.0F);
		spot(b, sun, far, 90.0F, EffectsTiles.DOT, 0xE8D8B4, 0.0F);
		spot(b, sun, far, 120.0F, EffectsTiles.FLARE, 0xA89878, 0.4F);
		spot(b, sun, far, 34.0F, EffectsTiles.DOT, 0xFFFFFF, 0.0F);
	}

	// --- The Tenebris --------------------------------------------------------------------------------

	private static Matrix4f place() {
		return new Matrix4f().translate(0.0F, LIFT, AFT).rotateY((float) Math.PI).scale(SCALE);
	}

	/** (Lit as she lies there: the pen stands as the picture does.) */
	private static void whole(MeshBuilder b) {
		b.push().multiply(place());
		Destroyer.whole(b, 0.78F);
		b.pop();
		b.space(SpaceSky.SUN, AMBIENT);
		lock(b);
	}

	static void tenebris(FilmStage stage) {
		stage.still("tenebris", FilmShips::whole, new Matrix4f());
	}

	private static void stern(MeshBuilder b) {
		b.push().multiply(place());
		Destroyer.stern(b);
		b.pop();
	}

	private static void bow(MeshBuilder b) {
		b.push().multiply(place());
		Destroyer.bow(b);
		b.pop();
	}

	/** Her two halves are made before they are needed. */
	static void halves(FilmStage stage) {
		stage.ready("stern", FilmShips::stern);
		stage.ready("bow", FilmShips::bow);
	}

	/** Where her halves are so long after she broke (ticks): they drift apart and turn slowly, each round its own middle. */
	static Matrix4f stern(float age) {
		return new Matrix4f().translate(0.0F, LIFT - age * 0.020F, 60.0F + age * 0.16F).rotateX((float) Math.toRadians(1.0 + age * 0.045)).rotateZ((float) Math.toRadians(age * 0.06)).translate(0.0F, -LIFT, -60.0F);
	}

	static Matrix4f bow(float age) {
		return new Matrix4f().translate(age * 0.05F, LIFT + age * 0.045F, -105.0F - age * 0.30F).rotateX((float) Math.toRadians(-2.0 - age * 0.085)).rotateZ((float) Math.toRadians(-age * 0.11))
				.translate(0.0F, -LIFT, 105.0F);
	}

	static void broken(FilmStage stage, float age) {
		stage.still("stern", FilmShips::stern, stern(age));
		stage.still("bow", FilmShips::bow, bow(age));
	}

	// --- The old lock in her edge -----------------------------------------------------------------------

	/** The housing of the old maintenance lock between the plates of her edge, and what is fixed to the hull round it. */
	private static void lock(MeshBuilder b) {
		b.push().translate(PORT.x, PORT.y, PORT.z).rotateY(PORT_TURN);
		int steel = 0xB9BEC6;
		int dark = 0x6A6F78;
		b.layer(Layer.SOLID).worldLight();
		// The housing, its sides stepped back, and the plate round the opening.
		b.colour(steel).tile(ShipsTiles.WEDGE_FINE, 3.2F).box(-3.0, -1.86, -3.4, HOUSING - 0.25, 1.86, 3.4);
		b.colour(0xCBD0D7).tile(ShipsTiles.PLATE_PAINT, 2.2F).box(-1.0, -1.66, -2.3, HOUSING, 1.66, 2.3);
		b.colour(0xFFFFFF).tile(CommonTiles.HAZARD, 0.9F);
		b.box(HOUSING, -1.66, -2.3, HOUSING + 0.03, -1.50, 2.3).box(HOUSING, 1.50, -2.3, HOUSING + 0.03, 1.66, 2.3);
		b.colour(dark).tile(ShipsTiles.CAPITAL_TRENCH, 1.8F);
		b.box(-1.0, -1.5, -4.6, 0.25, 1.5, -3.4).box(-1.0, -1.5, 3.4, 0.25, 1.5, 4.6);
		// Louvres and boxes on it.
		b.white().fit(CommonTiles.LOUVRE);
		b.push().translate(HOUSING + 0.01, 0.0, 1.95).rotateY(90.0F).rect(-0.28F, -0.55F, 0.0F, 0.56F, 0.0F, 0.0F, 0.0F, 1.1F, 0.0F).pop();
		b.push().translate(HOUSING + 0.01, 0.0, -1.95).rotateY(90.0F).rect(-0.28F, -0.55F, 0.0F, 0.56F, 0.0F, 0.0F, 0.0F, 1.1F, 0.0F).pop();
		// Pipes along the seam on both sides, a ladder rail over the edge.
		b.colour(0x8C929B).fit(ShipsTiles.PLATE);

		for (int side = -1; side <= 1; side += 2) {
			b.pipe(0.16F, 6, 0.1F, -0.9F, side * 3.4F, 0.1F, -0.9F, side * 7.5F, -0.9F, -0.5F, side * 9.0F);
			b.pipe(0.11F, 6, 0.1F, -0.5F, side * 3.4F, 0.1F, -0.5F, side * 6.4F, -0.9F, -0.2F, side * 7.4F);
			b.pipe(0.09F, 6, 0.1F, 1.1F, side * 3.4F, 0.1F, 1.1F, side * 11.0F, -0.9F, 1.1F, side * 11.8F);

			for (float z = 4.2F; z < 11.0F; z += 1.7F) {
				b.box(-0.2, 0.98, side * z - 0.06, 0.16, 1.22, side * z + 0.06);
			}
		}

		// Plates, hatches and boxes on the armour over and under the lock: one sees from them how large she is.
		Random random = new Random(24L);

		for (int i = 0; i < 150; i++) {
			float z = (random.nextFloat() * 2.0F - 1.0F) * 26.0F;
			float in = 0.9F + random.nextFloat() * 15.0F;
			boolean up = i % 2 == 0;
			float s = 0.22F + random.nextFloat() * 0.85F;
			float rise = (up ? Destroyer.RISE : Destroyer.SINK) / Destroyer.HALF;
			// (Its height where the edge's plane rises or sinks inwards: across the hull, not along it.)
			float y = (Destroyer.EDGE * SCALE + in / Mth.cos(PORT_TURN * Mth.DEG_TO_RAD) * rise) * (up ? 1.0F : -1.0F);
			float h = (0.03F + random.nextFloat() * (i % 9 == 0 ? 0.34F : 0.09F)) * (up ? 1.0F : 0.45F);
			int kind = random.nextInt(5);
			b.colour(kind == 0 ? 0x969BA3 : kind < 3 ? 0xADB2BA : 0xBCC1C8).tile(kind == 0 ? ShipsTiles.CAPITAL_TRENCH : kind == 1 ? ShipsTiles.WEDGE_FINE : ShipsTiles.PLATE_PAINT, 1.6F);
			b.push().translate(-in, y, z).rotateZ(up ? -(float) Math.toDegrees(Math.atan(rise)) : (float) Math.toDegrees(Math.atan(rise)));
			b.box(-s, -0.4 - (up ? 0.0 : h), -s * (0.6F + random.nextFloat()), s, 0.4 + (up ? h : 0.0), s * (0.6F + random.nextFloat()));
			b.pop();
		}

		// Two work lamps that light the housing.
		for (int side = -1; side <= 1; side += 2) {
			b.layer(Layer.SOLID).worldLight().colour(0x4A4E55).fit(ShipsTiles.PLATE).pipe(0.05F, 4, 0.5F, 2.35F, side * 2.9F, 1.5F, 2.5F, side * 2.9F, 1.7F, 2.3F, side * 2.9F);
			b.box(1.5, 2.08, side * 2.9 - 0.2, 1.9, 2.3, side * 2.9 + 0.2);
			b.layer(Layer.GLOW).fullBright().colour(0xFFF0D0).fit(InteriorAtlas.WHITE).box(1.55, 2.05, side * 2.9 - 0.15, 1.85, 2.09, side * 2.9 + 0.15);
			b.layer(Layer.LIGHT).twoSided(true).fit(EffectsTiles.DOT).colour(0x6A5C42);
			b.rect(HOUSING + 0.05F, -1.9F, side * 2.9F - 2.6F, 0.0F, 0.0F, 5.2F, 0.0F, 4.6F, 0.0F);
			b.twoSided(false);
		}

		b.layer(Layer.SOLID).worldLight().white().fit(InteriorAtlas.WHITE);
		b.pop();
	}

	// --- The small ones ----------------------------------------------------------------------------------

	/**
	 * The Falcon: at a place of the scene (the ground it would stand on, as its tracks were always given), its nose where
	 * {@code heading} says (0: to -z), {@code stretch}: how much longer it is drawn from the nose back.
	 */
	static void falcon(MeshBuilder b, Vec3 at, float heading, float pitch, float roll, float stretch, float thin, float power, float seconds) {
		b.space(SpaceSky.SUN, AMBIENT);
		b.push().translate(at.x, at.y, at.z).rotateY(heading).rotateX(pitch).translate(0.0, ArrivalFilm.FALCON_MIDDLE, 0.0).rotateZ(roll).rotateY(180.0F);

		if (stretch != 1.0F || thin != 1.0F) {
			b.translate(0.0, 0.0, 17.0F * CRAFT).scale(thin, thin, stretch).translate(0.0, 0.0, -17.0F * CRAFT);
		}

		b.scale(CRAFT, CRAFT, CRAFT).translate(0.0, -LOCK, 0.0);
		Falcon.draw(b, 0.0F, 1.0F, power, true, 2, seconds);
		b.pop();
	}

	/** Her TIE, its window where the heading says. */
	static void tie(MeshBuilder b, Vec3 at, float heading, float pitch, float roll, float size, float power, float seconds) {
		b.space(SpaceSky.SUN, AMBIENT);
		b.push().translate(at.x, at.y, at.z).rotateY(heading).rotateX(pitch).rotateZ(roll).rotateY(180.0F).scale(size, size, size);
		Ties.fighter(b, 0, power, 2, seconds);
		b.pop();
	}

	/** Lights in a row (their places, their colour): small, each with its shine. */
	static void lamps(MeshBuilder b, List<Vector3f> at, int colour, float size) {
		for (Vector3f p : at) {
			b.layer(Layer.GLOW).fullBright().fit(InteriorAtlas.WHITE).colour(colour).box(p.x - size, p.y - size * 0.6F, p.z - size, p.x + size, p.y + size * 0.6F, p.z + size);
		}
	}
}
