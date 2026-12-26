package com.phiro.sabercraft.client.voyage.ui;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.planet.FogSea;
import com.phiro.sabercraft.client.voyage.ActorModels;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: what lies about on the coast to be found, and the flame of a lamp somebody lit. Each has a
 * glint of its own that catches the eye from a few steps away and never shines through anything.
 */
public final class FindModels {
	private static final int[] CRYSTALS = {0x57A8FF, 0xB070FF, 0xFFD24A, 0xFF5040, 0xF4F8FF, 0x8FA6A4};

	private FindModels() {
	}

	public static void init() {
		ActorModels.add("find", 42.0F, FindModels::draw);
	}

	private static void draw(MeshBuilder b, ActorView a, int detail) {
		int colour = CRYSTALS[Math.floorMod(Math.round(a.progress() * 16.0F), CRYSTALS.length)];
		float time = a.time + Math.floorMod(a.seed(), 97) * 0.31F;

		switch (a.variant) {
			case "flame" -> {
				if (a.state() == 1) {
					FogSea.flame(new Vec3(a.x, a.y, a.z));
					flame(b, time);
				}

				return;
			}
			case "crate" -> {
				float to = a.state() == 1 ? 1.0F : 0.0F;
				float passed = a.memory[2] == 0.0F ? 10.0F : Math.clamp(a.time - a.memory[1], 0.0F, 0.2F);
				a.memory[1] = a.time;
				a.memory[2] = 1.0F;
				a.memory[0] += (to - a.memory[0]) * (1.0F - (float) Math.exp(-passed * 6.0F));
				crate(b, a.memory[0], detail);

				if (a.state() != 1) {
					glint(b, 0.0F, 0.52F, 0.30F, 0xFFC070, time, 0.7F);
				}

				return;
			}
			case "shell" -> {
				shell(b, detail, time);
				glint(b, 0.05F, 0.24F, 0.0F, 0x7FF4E4, time, 1.0F);
			}
			case "part" -> {
				part(b, detail);
				glint(b, 0.08F, 0.13F, 0.0F, 0xFFC878, time, 0.9F);
			}
			case "crystal" -> {
				crystal(b, colour, detail, time);
				glint(b, 0.0F, 0.30F, 0.0F, colour, time, 1.1F);
			}
			case "bottle" -> {
				bottle(b, detail);
				glint(b, 0.0F, 0.16F, 0.0F, 0x9FF0D8, time, 1.0F);
			}
			case "pad" -> {
				pad(b, detail, time);
				glint(b, 0.08F, 0.16F, 0.0F, 0x9FD8FF, time, 0.8F);
			}
			case "core" -> {
				core(b, detail, time);
				glint(b, 0.0F, 0.26F, 0.0F, 0x6FF0E0, time, 1.0F);
			}
			default -> {
				credits(b, detail);
				glint(b, 0.05F, 0.17F, 0.05F, 0xFFD070, time, 0.8F);
			}
		}
	}

	/** A star that opens and closes every few seconds, and a breath of light round it. */
	private static void glint(MeshBuilder b, float x, float y, float z, int colour, float time, float much) {
		float breath = 0.5F + 0.5F * (float) Math.sin(time * 1.7F);
		shine(b, EffectsTiles.DOT, x, y - 0.04F, z, 0.36F * much, shade(colour, 0.16F + 0.12F * breath), 0.0F);
		float beat = time % 3.4F;

		if (beat < 0.7F) {
			float open = (float) Math.sin(beat / 0.7F * Math.PI);
			shine(b, EffectsTiles.STAR, x, y + 0.03F, z, (0.10F + 0.20F * open) * much, shade(0xFFFFFF, open), beat * 50.0F);
			shine(b, EffectsTiles.DOT, x, y + 0.03F, z, 0.28F * open * much, shade(colour, 0.6F * open), 0.0F);
		}

		float rise = time * 0.45F % 1.0F;
		float side = (float) Math.sin(time * 1.3F) * 0.07F;
		shine(b, EffectsTiles.DOT, x + side, y + rise * 0.42F, z - side, 0.03F, shade(colour, (float) Math.sin(rise * Math.PI)), 0.0F);
		b.layer(Layer.SOLID).worldLight().white();
	}

	private static void shine(MeshBuilder b, int tile, float x, float y, float z, float r, int colour, float turned) {
		b.push().layer(Layer.LIGHT).fullBright().twoSided(true).fit(tile).colour(colour).translate(x, y, z);

		for (int i = 0; i < 2; i++) {
			b.push().rotateY(45.0F + i * 90.0F).rotateZ(turned);
			b.quad(new Vector3f(-r, r, 0.0F), new Vector3f(r, r, 0.0F), new Vector3f(r, -r, 0.0F), new Vector3f(-r, -r, 0.0F), 0.0F, 0.0F, 1.0F, 1.0F, new Vector3f(0.0F, 0.0F, 1.0F));
			b.pop();
		}

		b.twoSided(false).pop();
	}

	private static int shade(int rgb, float much) {
		float f = Math.clamp(much, 0.0F, 1.0F);
		return 0xFF000000 | Math.round((rgb >> 16 & 255) * f) << 16 | Math.round((rgb >> 8 & 255) * f) << 8 | Math.round((rgb & 255) * f);
	}

	/** A green bottle on its side, half in the sand, something rolled up in it. */
	private static void bottle(MeshBuilder b, int detail) {
		int n = detail > 0 ? 10 : 6;
		b.push().layer(Layer.SOLID).worldLight().translate(0.0, 0.05, 0.0).rotateY(35.0F).rotateX(8.0F);
		b.fit(ShipsTiles.PONTOON).colour(0x5E9C84);
		b.can(new Vector3f(0.0F, 0.0F, -0.14F), new Vector3f(0.0F, 0.0F, 0.20F), 0.052F, 0.052F, n, 1.0F, true, false);
		b.can(new Vector3f(0.0F, 0.0F, 0.06F), new Vector3f(0.0F, 0.0F, 0.07F), 0.052F, 0.020F, n, 1.0F, false, false);
		b.can(new Vector3f(0.0F, 0.0F, 0.13F), new Vector3f(0.0F, 0.0F, 0.06F), 0.020F, 0.020F, n, 1.0F, false, true);
		b.fit(ShipsTiles.CANVAS).colour(0xE9DDBF);
		b.can(new Vector3f(0.0F, 0.0F, 0.17F), new Vector3f(0.0F, 0.0F, 0.055F), 0.013F, 0.015F, 6, 1.0F, false, true);
		b.white().pop();
	}

	/** A shell as long as a hand: a coil that opens into a wide mouth, a brass rim round it that somebody has set there. */
	private static void shell(MeshBuilder b, int detail, float time) {
		b.push().layer(Layer.SOLID).worldLight().white().translate(0.0, 0.075, 0.0).rotateY(28.0F).rotateZ(16.0F);
		int steps = detail > 1 ? 26 : detail > 0 ? 14 : 8;
		int sides = detail > 1 ? 8 : 5;
		Vector3f before = null;
		Vector3f[] ring = null;

		// A tube wound into a coil that grows as it goes; every other step stands out a little: its ribs.
		for (int i = 0; i <= steps; i++) {
			float t = i / (float) steps;
			double a = t * Math.PI * 3.7;
			float far = 0.012F + 0.115F * t * t;
			float r = (0.012F + 0.080F * t * t) * (i % 2 == 0 ? 1.0F : 0.90F);
			float cx = (float) Math.cos(a);
			float cy = (float) Math.sin(a);
			Vector3f at = new Vector3f(cx * far, cy * far + 0.03F, 0.055F - 0.06F * t);
			Vector3f[] next = new Vector3f[sides];

			for (int k = 0; k < sides; k++) {
				double c = k * Math.PI * 2.0 / sides;
				float out = (float) Math.cos(c) * r;
				next[k] = new Vector3f(at.x + cx * out, at.y + cy * out, at.z + (float) Math.sin(c) * r * 0.85F);
			}

			if (ring != null) {
				b.fit(ShipsTiles.CANVAS);

				for (int k = 0; k < sides; k++) {
					int n = (k + 1) % sides;
					Vector3f away = new Vector3f(next[k]).add(next[n]).mul(0.5F).sub(at);
					boolean outside = k == 0 || k == sides - 1;
					b.colour(i % 4 < 2 ? outside ? 0xFFFFE9D2 : 0xFFF4D8C0 : outside ? 0xFFE8A58C : 0xFFD99A84);
					b.quad(ring[k], ring[n], next[n], next[k], 0.0F, 0.0F, 1.0F, 1.0F, away);
				}
			}

			ring = next;
			before = at;
		}

		if (before != null) {
			// Its mouth: mother of pearl with a light in it, in time with a voice nobody hears yet.
			double a = Math.PI * 3.7;
			Vector3f out = new Vector3f((float) -Math.sin(a), (float) Math.cos(a), -0.1F).normalize();
			b.fit(ShipsTiles.BRASS).white().can(before, new Vector3f(out).mul(0.022F), 0.092F, 0.098F, detail > 1 ? 12 : 7, 2.0F, true, true);
			float voice = 0.55F + 0.25F * (float) Math.sin(time * 5.0F) * (float) Math.sin(time * 1.9F);
			Vector3f mouth = new Vector3f(before).add(new Vector3f(out).mul(0.024F));
			b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(shade(0x8FF6E8, voice)).can(mouth, new Vector3f(out).mul(0.004F), 0.074F, 0.070F, detail > 1 ? 12 : 7, 1.0F, false, true);
		}

		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A piece of a hilt on an oily cloth. */
	private static void part(MeshBuilder b, int detail) {
		b.push().layer(Layer.SOLID).worldLight().rotateY(-24.0F);
		b.fit(ShipsTiles.CANVAS).colour(0xFF7A5C46).prism(new float[] {-0.21F, -0.13F, -0.17F, 0.12F, 0.03F, 0.15F, 0.22F, 0.10F, 0.18F, -0.14F}, 0.0F, 0.014F, true, false);
		b.fit(ShipsTiles.PLATE).colour(0xFFDCE2E4);
		Vector3f x = new Vector3f(1.0F, 0.0F, 0.0F);
		int n = detail > 1 ? 12 : 7;
		can(b, -0.15F, 0.07F, 0.040F, 0.040F, n);
		b.fit(ShipsTiles.BRASS).white();
		can(b, -0.08F, 0.02F, 0.049F, 0.049F, n);
		b.fit(ShipsTiles.PLATE).colour(0xFF4A5458);
		can(b, -0.06F, 0.12F, 0.036F, 0.036F, n);

		for (int i = 0; i < 3 && detail > 0; i++) {
			b.fit(ShipsTiles.PLATE).colour(0xFFDCE2E4);
			can(b, -0.045F + i * 0.036F, 0.016F, 0.043F, 0.043F, n);
		}

		b.fit(ShipsTiles.PLATE).colour(0xFFDCE2E4);
		can(b, 0.06F, 0.05F, 0.040F, 0.054F, n);
		b.fit(ShipsTiles.BRASS).white();
		can(b, 0.11F, 0.018F, 0.056F, 0.056F, n);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(0xFFFFB45A).box(-0.005, 0.098, -0.010, 0.022, 0.108, 0.010);
		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	private static void can(MeshBuilder b, float x, float length, float r0, float r1, int sides) {
		b.can(new Vector3f(x, 0.062F, 0.0F), new Vector3f(length, 0.0F, 0.0F), r0, r1, sides, 2.0F, true, true);
	}

	/** Crystals grown out of a lump of stone: one large, some small. */
	private static void crystal(MeshBuilder b, int colour, int detail, float time) {
		b.push().layer(Layer.SOLID).worldLight().fit(ShipsTiles.ROCK).colour(0xFF9A9288);
		b.prism(new float[] {-0.16F, -0.07F, -0.12F, 0.09F, 0.02F, 0.14F, 0.15F, 0.06F, 0.13F, -0.09F, -0.02F, -0.14F}, 0.0F, 0.055F, true, false);
		b.colour(0xFFB4ACA0).prism(new float[] {-0.09F, -0.05F, -0.06F, 0.07F, 0.05F, 0.08F, 0.09F, -0.03F, 0.01F, -0.09F}, 0.055F, 0.09F, true, false);
		float beat = 0.74F + 0.18F * (float) Math.sin(time * 1.7F);
		shard(b, 0.0F, 0.0F, 0.05F, 0.26F, 5.0F, 12.0F, colour, beat);

		if (detail > 0) {
			shard(b, 0.07F, 0.03F, 0.030F, 0.14F, 26.0F, 80.0F, colour, beat * 0.85F);
			shard(b, -0.07F, 0.02F, 0.027F, 0.12F, 24.0F, 200.0F, colour, beat * 0.8F);
			shard(b, 0.0F, -0.08F, 0.024F, 0.10F, 30.0F, 300.0F, colour, beat * 0.75F);
		}

		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	private static void shard(MeshBuilder b, float x, float z, float r, float high, float lean, float turned, int colour, float bright) {
		b.push().translate(x, 0.05, z).rotateY(turned).rotateX(lean);
		int inner = shade(mix(colour, 0xFFFFFF, 0.25F), bright);
		int outer = shade(colour, bright * 0.9F);
		b.layer(Layer.GLOW).fullBright().fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE);
		Vector3f tip = new Vector3f(r * 0.2F, high, 0.0F);

		for (int i = 0; i < 6; i++) {
			double a = i * Math.PI / 3.0;
			double c = (i + 1) * Math.PI / 3.0;
			Vector3f p = new Vector3f((float) Math.cos(a) * r, 0.0F, (float) Math.sin(a) * r);
			Vector3f q = new Vector3f((float) Math.cos(c) * r, 0.0F, (float) Math.sin(c) * r);
			Vector3f pu = new Vector3f(p.x * 1.06F, high * 0.72F, p.z * 1.06F);
			Vector3f qu = new Vector3f(q.x * 1.06F, high * 0.72F, q.z * 1.06F);
			float side = i % 3 == 0 ? 1.0F : i % 3 == 1 ? 0.72F : 0.52F;
			b.colour(shadeOf(i % 2 == 0 ? inner : outer, side));
			Vector3f away = new Vector3f(p).add(q).normalize();
			b.quad(pu, qu, q, p, 0.0F, 0.0F, 1.0F, 1.0F, away);
			b.colour(shadeOf(inner, side));
			b.polyFacing(java.util.List.of(pu, qu, tip), new Vector3f(away.x, 0.6F, away.z));
		}

		b.pop();
	}

	private static int shadeOf(int argb, float f) {
		return shade(argb & 0xFFFFFF, f);
	}

	private static int mix(int a, int c, float t) {
		return Math.round((a >> 16 & 255) + ((c >> 16 & 255) - (a >> 16 & 255)) * t) << 16 | Math.round((a >> 8 & 255) + ((c >> 8 & 255) - (a >> 8 & 255)) * t) << 8
				| Math.round((a & 255) + ((c & 255) - (a & 255)) * t);
	}

	/** A datapad leaning on a stone, its screen still counting. */
	private static void pad(MeshBuilder b, int detail, float time) {
		b.push().layer(Layer.SOLID).worldLight().rotateY(18.0F);
		b.fit(ShipsTiles.ROCK).colour(0xFFB0A898).box(-0.10, 0.0, -0.13, 0.08, 0.075, -0.02);
		b.translate(0.0, 0.0, 0.06).rotateX(32.0F);
		b.fit(ShipsTiles.PLATE).colour(0xFF56646A).box(-0.12, 0.0, -0.19, 0.12, 0.022, 0.05);
		b.fit(ShipsTiles.BRASS).white().box(-0.125, -0.002, 0.028, 0.125, 0.026, 0.054);
		b.fit(ShipsTiles.PLATE).colour(0xFF101C20).box(-0.10, 0.022, -0.175, 0.10, 0.026, 0.018);
		b.layer(Layer.GLOW).fullBright().fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE);
		int rows = detail > 1 ? 6 : 3;

		for (int i = 0; i < rows; i++) {
			float long_ = 0.05F + 0.12F * (0.5F + 0.5F * (float) Math.sin(i * 2.3F + Math.floor(time * 0.8F) * 1.7F));
			float z = -0.160F + i * 0.165F / rows;
			b.colour(shade(i == 0 ? 0xFFC070 : 0x8FE8FF, 0.75F)).box(-0.085, 0.026, z, -0.085 + long_, 0.028, z + 0.010);
		}

		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The memory core of a machine: a knob of brass and glass with a slow light in it. */
	private static void core(MeshBuilder b, int detail, float time) {
		int n = detail > 1 ? 10 : 6;
		b.layer(Layer.SOLID).worldLight().fit(ShipsTiles.BRASS).white();
		b.can(new Vector3f(0.0F, 0.0F, 0.0F), new Vector3f(0.0F, 0.05F, 0.0F), 0.10F, 0.09F, n, 2.0F, false, true);
		b.can(new Vector3f(0.0F, 0.17F, 0.0F), new Vector3f(0.0F, 0.04F, 0.0F), 0.09F, 0.05F, n, 2.0F, true, true);

		for (int i = 0; i < 4; i++) {
			double a = i * Math.PI / 2.0;
			float x = (float) Math.cos(a) * 0.082F;
			float z = (float) Math.sin(a) * 0.082F;
			b.box(x - 0.009, 0.05, z - 0.009, x + 0.009, 0.17, z + 0.009);
		}

		float beat = 0.6F + 0.3F * (float) Math.sin(time * 2.1F);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP).colour(shade(0x7FF4E4, beat)).can(new Vector3f(0.0F, 0.05F, 0.0F), new Vector3f(0.0F, 0.12F, 0.0F), 0.062F, 0.062F, n, 1.0F, false, false);
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A small purse, untied; some of what was in it lies before it. */
	private static void credits(MeshBuilder b, int detail) {
		int n = detail > 1 ? 9 : 6;
		b.push().layer(Layer.SOLID).worldLight().fit(ShipsTiles.LEATHER).colour(0xFFFFD0A0);
		b.can(new Vector3f(0.0F, 0.0F, -0.03F), new Vector3f(0.0F, 0.07F, 0.0F), 0.085F, 0.095F, n, 2.0F, false, false);
		b.can(new Vector3f(0.0F, 0.07F, -0.03F), new Vector3f(0.0F, 0.05F, 0.0F), 0.095F, 0.035F, n, 2.0F, false, false);
		b.fit(ShipsTiles.ROPE).white().can(new Vector3f(0.0F, 0.118F, -0.03F), new Vector3f(0.0F, 0.012F, 0.0F), 0.042F, 0.042F, n, 2.0F, true, true);
		b.fit(ShipsTiles.LEATHER).colour(0xFFE8B888).can(new Vector3f(0.0F, 0.128F, -0.03F), new Vector3f(0.01F, 0.04F, 0.0F), 0.030F, 0.062F, n, 2.0F, false, false);
		float[][] at = {{0.10F, 0.07F, 20.0F}, {0.15F, 0.02F, 70.0F}, {0.04F, 0.11F, 110.0F}, {-0.06F, 0.10F, 40.0F}, {0.11F, 0.075F, 80.0F}};

		for (int i = 0; i < (detail > 0 ? 5 : 2); i++) {
			b.push().translate(at[i][0], i == 4 ? 0.012F : 0.0F, at[i][1]).rotateY(at[i][2]);
			b.fit(ShipsTiles.BRASS).colour(i % 2 == 0 ? 0xFFFFE0A0 : 0xFFE4ECF0).box(-0.034, 0.0, -0.018, 0.034, 0.012, 0.018);
			b.pop();
		}

		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A chest with iron corners; {@code open}: 0 shut, 1 its lid stands up. */
	private static void crate(MeshBuilder b, float open, int detail) {
		b.push().layer(Layer.SOLID).worldLight().white();
		b.fit(ShipsTiles.CRATE).box(-0.42, 0.0, -0.27, 0.42, 0.36, 0.27, open > 0.02F ? MeshBuilder.ALL & ~MeshBuilder.UP : MeshBuilder.ALL);
		b.fit(ShipsTiles.PLATE).colour(0xFF8A9498);

		if (detail > 0) {
			for (int sx = -1; sx <= 1; sx += 2) {
				b.box(sx * 0.40 - 0.03, 0.0, -0.285, sx * 0.40 + 0.03, 0.37, 0.285, MeshBuilder.ALL & ~MeshBuilder.UP);
			}

			b.fit(ShipsTiles.BRASS).white().box(-0.05, 0.24, 0.26, 0.05, 0.35, 0.295);
		}

		if (open > 0.02F) {
			// What is in it: dark, and a warm light on the cloth.
			b.fit(ShipsTiles.CANVAS).colour(0xFF7A3A30).box(-0.39, 0.10, -0.24, 0.39, 0.20, 0.24, MeshBuilder.UP);
			b.fit(ShipsTiles.PLANK).colour(0xFF4A3A2C);
			b.twoSided(true);
			b.rect(-0.40F, 0.36F, -0.25F, 0.80F, 0.0F, 0.0F, 0.0F, -0.26F, 0.0F);
			b.rect(-0.40F, 0.36F, 0.25F, 0.80F, 0.0F, 0.0F, 0.0F, -0.26F, 0.0F);
			b.rect(-0.40F, 0.36F, -0.25F, 0.0F, 0.0F, 0.50F, 0.0F, -0.26F, 0.0F);
			b.rect(0.40F, 0.36F, -0.25F, 0.0F, 0.0F, 0.50F, 0.0F, -0.26F, 0.0F);
			b.twoSided(false);
		}

		b.push().translate(0.0, 0.36, -0.27).rotateX(-104.0F * open);
		b.fit(ShipsTiles.CRATE).white().box(-0.43, 0.0, -0.01, 0.43, 0.10, 0.55);
		b.fit(ShipsTiles.PLATE).colour(0xFF8A9498).box(-0.44, -0.004, -0.018, -0.36, 0.112, 0.562).box(0.36, -0.004, -0.018, 0.44, 0.112, 0.562);
		b.fit(ShipsTiles.BRASS).white().box(-0.04, -0.05, 0.545, 0.04, 0.06, 0.575);
		b.pop();
		b.pop();
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A flame as large as a hand behind the glass of a lamp. Zero: the middle of the lamp's head. */
	private static void flame(MeshBuilder b, float time) {
		float f = 0.92F + 0.08F * (float) Math.sin(time * 11.0F) * (float) Math.sin(time * 4.7F);
		b.layer(Layer.GLOW).fullBright().fit(com.phiro.sabercraft.client.interior.InteriorAtlas.WHITE);
		// The panes of the lantern it stands in are dark in the model, so the light lies on them: brightest below, where the flame is.
		int[] bands = {0xFFE9B4, 0xFFF2CC, 0xFFDC98, 0xFFC26C, 0xEFA24C, 0xD48238};
		float high = 0.332F / bands.length;

		for (int i = 0; i < bands.length; i++) {
			float r0 = 0.136F + 0.027F * i / bands.length;
			float r1 = 0.136F + 0.027F * (i + 1) / bands.length;
			float beat = i < 3 ? f : 0.9F + (f - 0.9F) * 2.0F;
			b.colour(shade(bands[i], beat));
			b.can(new Vector3f(0.0F, -0.17F + high * i, 0.0F), new Vector3f(0.0F, high, 0.0F), r0, r1, 12, 1.0F, false, false);
		}

		shine(b, EffectsTiles.DOT, 0.0F, 0.0F, 0.0F, 0.95F, shade(0xFFB860, 0.6F * f), 0.0F);
		shine(b, EffectsTiles.DOT, 0.0F, 0.0F, 0.0F, 0.45F, shade(0xFFE0A0, 0.8F * f), 0.0F);
		b.layer(Layer.SOLID).worldLight().white();
	}

	static void preview(MeshBuilder b) {
		b.scale(4.0F, 4.0F, 4.0F);
		shell(b, 2, 0.3F);
		b.translate(0.5, 0.0, 0.0);
		part(b, 2);
		b.translate(0.5, 0.0, 0.0);
		crystal(b, CRYSTALS[1], 2, 0.8F);
		b.translate(0.5, 0.0, 0.0);
		pad(b, 2, 1.0F);
		b.translate(-1.5, 0.0, 0.6);
		core(b, 2, 0.8F);
		b.translate(0.5, 0.0, 0.0);
		credits(b, 2);
		b.translate(0.5, 0.0, 0.0);
		glint(b, 0.0F, 0.2F, 0.0F, 0x7FF4E4, 0.35F, 1.0F);
		b.translate(0.4, 0.1, 0.0);
		flame(b, 1.0F);
	}

	static void previewCrate(MeshBuilder b) {
		crate(b, 0.0F, 2);
		b.translate(1.2, 0.0, 0.0);
		crate(b, 1.0F, 2);
	}
}
