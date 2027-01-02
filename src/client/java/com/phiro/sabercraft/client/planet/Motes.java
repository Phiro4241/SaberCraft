package com.phiro.sabercraft.client.planet;

import org.joml.Vector3f;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;

/**
 * Phase 34: the small life in the air round the player: streaks of salt in a storm, slow flakes when
 * the wind only just begins, dust in rooms, sparks of plankton in the fog, a feather now and then.
 * Most of it is not simulated: where a mote is follows from its number and the time alone, in a box
 * that goes along with the eye, so there is nothing to keep and it costs the same everywhere.
 */
final class Motes {
	private static float brightness = 1.0F;
	private static float roof = 1.0F;

	private static final Vector3f UP = new Vector3f(0.0F, 1.0F, 0.0F);

	private Motes() {
	}

	static void tick(Minecraft client) {
		ClientLevel level = client.level;

		if (level == null || client.player == null) {
			return;
		}

		Vec3 eye = client.gameRenderer.mainCamera().position();
		brightness += (Puffs.brightness(level, eye) - brightness) * 0.1F;
		// (Also rooms nobody named, caves and roofs keep the storm out.)
		boolean open = eye.y + 1.0 > level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(eye.x), Mth.floor(eye.z));
		roof += Mth.clamp((open ? 1.0F : 0.0F) - roof, -0.08F, 0.08F);
		BlockPos origin = OsmaraClient.origin();
		RandomSource random = level.getRandom();

		if (origin == null || client.isPaused() || OsmaraClient.space()) {
			return;
		}

		double hour = OsmaraClient.hour(1.0F);
		double mx = eye.x - origin.getX();
		double mz = eye.z - origin.getZ();

		// A gull was here: by day, over the town and the shore.
		if (open && hour > 6.0 && hour < 19.5 && mx < 380.0 && mz < 420.0 && random.nextInt(900) == 0 && OsmaraClient.weather(1.0F) < 0.4F) {
			Puffs.add(eye.add(random.nextGaussian() * 6.0, 7.0 + random.nextDouble() * 4.0, random.nextGaussian() * 6.0), EffectsTiles.FEATHER).size(0.09, 0.09).life(260)
					.speed(0.03, -0.03, 0.02).gravity(0.0016).drag(0.96).turn(random.nextInt(360), 3.5).in(10).colour(0xF4F0E6).lit(level).bounce();
		}
	}

	/** Where mote i of a kind is now, in a box round the eye that goes round at its walls. */
	private static double wrap(double base, double moved, double eye, double box) {
		double v = base * box + moved - eye;
		return v - Math.floor(v / box + 0.5) * box;
	}

	private static float hash(int i, int salt) {
		int h = i * 374761393 + salt * 668265263;
		h = (h ^ h >>> 13) * 1274126177;
		return ((h ^ h >>> 16) & 0xFFFFFF) / 16777216.0F;
	}

	static void draw(MeshBuilder b, float partial, Vec3 eye, Frustum frustum) {
		Minecraft client = Minecraft.getInstance();

		if (client.level == null || OsmaraClient.space()) {
			return;
		}

		Camera camera = client.gameRenderer.mainCamera();
		Vector3f right = new Vector3f(camera.leftVector()).negate();
		Vector3f up = new Vector3f(camera.upVector());
		Vector3f ahead = new Vector3f(camera.forwardVector());
		double seconds = client.level.getGameTime() % 72000L / 20.0 + partial / 20.0;
		float weather = OsmaraClient.weather(partial);
		float out = Math.min(Weather.outside(partial), roof);
		float tide = OsmaraClient.tide(partial);
		float under = tide > 0.0F ? (float) Mth.clamp((tide - eye.y) / 4.0, 0.0, 1.0) : 0.0F;
		float night = 1.0F - Mth.clamp((OsmaraSky.number(OsmaraClient.hour(partial), 0) - 0.34F) / 0.4F, 0.0F, 1.0F);
		double wind = Weather.wind(partial);
		Pen pen = new Pen(b, eye, right, up, ahead);
		b.shadedAs(UP);

		// A salt storm: long streaks that fly by.
		int streaks = weather > 0.25F && out > 0.05F ? Puffs.count(230.0 * (weather - 0.2)) : 0;

		for (int i = 0; i < streaks; i++) {
			double quick = 1.0 + hash(i, 5) * 0.7;
			double moved = wind * quick;
			double x = wrap(hash(i, 1), moved * Weather.WAY.x, eye.x, 24.0);
			double z = wrap(hash(i, 2), moved * Weather.WAY.z, eye.z, 24.0);
			double y = wrap(hash(i, 3), -moved * 0.07 + Math.sin(seconds * 2.0 + i) * 0.3, eye.y, 14.0);
			float a = 0.62F * Math.min(1.0F, weather * 1.2F) * out * edge(x, y, z, 12.0, 7.0);
			pen.streak(x, y, z, Weather.WAY.x, -0.06, Weather.WAY.z, 0.5 + weather * 1.1 * quick, 0.03 + 0.03 * hash(i, 4), EffectsTiles.MIST,
					Puffs.shade(0xFFF6E2, brightness * 0.5F + 0.45F), a);
		}

		// Salt that falls gently: the wind before and after a storm, and quiet cold hours.
		float snow = out * (1.0F - under) * Mth.clamp(weather < 0.3F ? weather * 7.0F : 1.6F - weather * 2.0F, 0.0F, 1.0F);
		int flakes = snow > 0.02F ? Puffs.count(150.0 * snow) : 0;

		for (int i = 0; i < flakes; i++) {
			double x = wrap(hash(i, 11), wind * 0.35 * Weather.WAY.x + Math.sin(seconds * 0.7 + i) * 0.5, eye.x, 20.0);
			double z = wrap(hash(i, 12), wind * 0.35 * Weather.WAY.z + Math.cos(seconds * 0.6 + i * 1.7) * 0.5, eye.z, 20.0);
			double y = wrap(hash(i, 13), -seconds * (0.55 + 0.35 * hash(i, 14)), eye.y, 13.0);
			pen.dot(x, y, z, 0.022 + 0.022 * hash(i, 15), seconds * 40.0 * (hash(i, 16) - 0.5) + i, EffectsTiles.FLAKE, Puffs.shade(0xFFFFFF, brightness * 0.7F + 0.3F),
					0.85F * edge(x, y, z, 10.0, 6.5), false);
		}

		// Dust in a room: hangs and shines a little.
		float in = 1.0F - Weather.outside(partial);
		int dust = in > 0.05F ? Puffs.count(70.0 * in) : 0;

		for (int i = 0; i < dust; i++) {
			double x = wrap(hash(i, 21), Math.sin(seconds * 0.13 + i * 2.1) * 0.8 + seconds * 0.03, eye.x, 9.0);
			double z = wrap(hash(i, 22), Math.cos(seconds * 0.11 + i * 1.3) * 0.8, eye.z, 9.0);
			double y = wrap(hash(i, 23), -seconds * 0.025 + Math.sin(seconds * 0.21 + i) * 0.25, eye.y, 6.0);
			float a = (0.08F + 0.42F * brightness) * (0.6F + 0.4F * (float) Math.sin(seconds * (0.5 + hash(i, 25)) + i)) * edge(x, y, z, 4.5, 3.0);
			pen.dot(x, y, z, 0.007 + 0.008 * hash(i, 24), 0.0, EffectsTiles.DOT, 0xFFE9C4, a, true);
		}

		// Far glints of salt in the light of the day.
		int glints = out > 0.5F && night < 0.5F && under < 0.1F && weather < 0.3F ? Puffs.count(26.0) : 0;

		for (int i = 0; i < glints; i++) {
			double x = wrap(hash(i, 31), wind * 0.8 * Weather.WAY.x, eye.x, 26.0);
			double z = wrap(hash(i, 32), wind * 0.8 * Weather.WAY.z, eye.z, 26.0);
			double y = wrap(hash(i, 33), Math.sin(seconds * 0.4 + i) * 0.7, eye.y, 12.0);
			float blink = (float) Math.max(0.0, Math.sin(seconds * (1.1 + hash(i, 34)) + i * 3.0) - 0.55) * 2.2F;
			pen.dot(x, y, z, 0.016, 0.0, EffectsTiles.DOT, 0xFFF4DC, 0.6F * blink * edge(x, y, z, 13.0, 6.0), true);
		}

		if (under > 0.02F) {
			// In the fog: sparks of plankton that breathe, thin veils that drift by.
			int sparks = Puffs.count(140.0 * under * (0.15 + 0.85 * night));

			for (int i = 0; i < sparks; i++) {
				double x = wrap(hash(i, 41), Math.sin(seconds * 0.21 + i * 1.9) * 1.1 + seconds * 0.16, eye.x, 24.0);
				double z = wrap(hash(i, 42), Math.cos(seconds * 0.17 + i * 2.7) * 1.1 + seconds * 0.07, eye.z, 24.0);
				double y = wrap(hash(i, 43), seconds * 0.05 + Math.sin(seconds * 0.33 + i) * 0.5, eye.y, 12.0);

				if (eye.y + y > tide) {
					continue;
				}

				float breath = 0.35F + 0.65F * (float) Math.pow(0.5 + 0.5 * Math.sin(seconds * (0.7 + 0.8 * hash(i, 44)) + i * 5.0), 2.0);
				double far = Math.sqrt(x * x + y * y + z * z);
				float a = breath * under * edge(x, y, z, 12.0, 6.0) * (float) Math.exp(-far * 0.09);
				pen.dot(x, y, z, 0.03 + 0.05 * hash(i, 45), 0.0, EffectsTiles.DOT, hash(i, 46) < 0.8F ? 0x7CF2DC : 0xBFD8FF, a, true);
			}

			int veils = Puffs.count(13.0 * under);
			int colour = OsmaraSky.lerp(0.25F, OsmaraSky.tideColour(OsmaraClient.hour(partial)), 0xFFFFFF);

			for (int i = 0; i < veils; i++) {
				double x = wrap(hash(i, 51), seconds * (0.35 + 0.3 * hash(i, 54)), eye.x, 26.0);
				double z = wrap(hash(i, 52), seconds * 0.2 * (hash(i, 55) - 0.3), eye.z, 26.0);
				double y = wrap(hash(i, 53), Math.sin(seconds * 0.1 + i) * 0.8, eye.y, 8.0);
				double far = Math.sqrt(x * x + y * y + z * z);
				float a = 0.10F * under * edge(x, y, z, 13.0, 4.0) * (float) Mth.clamp((far - 2.0) / 4.0, 0.0, 1.0);
				pen.dot(x, y, z, 2.2 + 2.0 * hash(i, 56), seconds * 4.0 * (hash(i, 57) - 0.5) + i * 50.0, i % 2 == 0 ? EffectsTiles.PUFF_C : EffectsTiles.MIST, colour, a, false);
			}
		}

		b.white().shadedAs(null);
	}

	/** Fades at the walls of the box and close to the eye. */
	private static float edge(double x, double y, double z, double side, double high) {
		double a = Math.min(Math.min(side - Math.abs(x), side - Math.abs(z)) / (side * 0.25), (high - Math.abs(y)) / (high * 0.25));
		return (float) (Mth.clamp(a, 0.0, 1.0) * Mth.clamp((x * x + y * y + z * z) * 1.5 - 0.1, 0.0, 1.0));
	}

	private record Pen(MeshBuilder b, Vec3 eye, Vector3f right, Vector3f up, Vector3f ahead) {
		private boolean seen(double x, double y, double z, double size) {
			return x * this.ahead.x + y * this.ahead.y + z * this.ahead.z > -size;
		}

		private void paint(int tile, int colour, float a, boolean light, Vector3f o, Vector3f du, Vector3f dv) {
			this.b.fit(tile);

			if (light) {
				this.b.layer(MeshBuilder.Layer.LIGHT).fullBright().colour(Puffs.shade(colour, Mth.clamp(a, 0.0F, 1.0F)));
			} else {
				this.b.layer(MeshBuilder.Layer.HOLO).fullBright().colourAlpha((int) (Mth.clamp(a, 0.0F, 1.0F) * 255.0F) << 24 | colour);
			}

			this.b.rect(o, du, dv);
		}

		void dot(double x, double y, double z, double size, double degrees, int tile, int colour, float a, boolean light) {
			if (a < 0.01F || !this.seen(x, y, z, size)) {
				return;
			}

			float turn = (float) degrees * Mth.DEG_TO_RAD;
			float c = Mth.cos(turn) * (float) size;
			float s = Mth.sin(turn) * (float) size;
			Vector3f du = new Vector3f(this.right.x * c + this.up.x * s, this.right.y * c + this.up.y * s, this.right.z * c + this.up.z * s);
			Vector3f dv = new Vector3f(this.up.x * c - this.right.x * s, this.up.y * c - this.right.y * s, this.up.z * c - this.right.z * s);
			Vector3f o = new Vector3f((float) (this.eye.x + x), (float) (this.eye.y + y), (float) (this.eye.z + z)).sub(du).add(dv);
			this.paint(tile, colour, a, light, o, du.mul(2.0F), dv.mul(-2.0F));
		}

		void streak(double x, double y, double z, double wx, double wy, double wz, double length, double width, int tile, int colour, float a) {
			if (a < 0.01F || !this.seen(x, y, z, length)) {
				return;
			}

			Vector3f dv = new Vector3f((float) wx, (float) wy, (float) wz).normalize((float) length);
			Vector3f du = new Vector3f((float) x, (float) y, (float) z).cross(dv);

			if (du.lengthSquared() < 1.0E-8F) {
				return;
			}

			du.normalize((float) width);
			Vector3f o = new Vector3f((float) (this.eye.x + x), (float) (this.eye.y + y), (float) (this.eye.z + z)).sub(du).add(dv);
			this.paint(tile, colour, a, false, o, du.mul(2.0F), dv.mul(-2.0F));
		}
	}
}
