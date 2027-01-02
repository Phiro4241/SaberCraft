package com.phiro.sabercraft.client.planet;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

import com.phiro.sabercraft.planet.Surge;
import com.phiro.sabercraft.planet.Swell;

/**
 * Phase 34: everything the painter of the planet's air (osmara_air.fsh) has to know for one picture:
 * where the eye is, the light of the hour, the height of the fog sea, the storm, the rooms the air
 * stays out of, lamps and great swimmers. Knows nothing of the running game, so the preview tool
 * paints the same air.
 */
public final class AirFrame {
	static final int ROOMS = 12;
	private static final int LAMPS = 20;
	private static final int BEASTS = 4;
	/** Bytes of the block "Air". */
	public static final int BYTES = 64 + 16 * (17 + ROOMS * 2 + LAMPS * 3 + BEASTS * 2 + Surge.MOST * 3);

	/** A box without fog and dust (the planet's map). */
	public record Room(double x0, double y0, double z0, double x1, double y1, double z1) {
	}

	/** A light: opening 0 shines all round, else half the angle of its beam in degrees. */
	public record Lamp(double x, double y, double z, float strength, int colour, float opening, float dx, float dy, float dz) {
	}

	/** A great swimmer: size is half its length, swing moves its tail (-1..1), strength 0..1. */
	public record Beast(double x, double y, double z, float size, float yaw, float swing, float strength) {
	}

	public double x;
	public double y;
	public double z;
	/** Seconds, 0 to {@link Swell#ROUND}. */
	public double seconds;
	public double hour = 12.0;
	/** Height of the fog sea, 0: none. */
	public float tide;
	public float weather;
	/** 0..1: colours fade to grey (films). */
	public float grey;
	/** Whether depth in the picture runs 0..1 (else -1..1). */
	public boolean zeroToOne = true;
	public boolean sky = true;
	/** Whether the sun in the picture throws rays across it: not where six pictures have to fit together all round. */
	public boolean rays = true;
	/** Size of a pixel in radians. */
	public float pixel = 0.002F;
	/** How far the wind has carried the dust. */
	public double wind;
	/** Strength of the curtains of light at night, 1: as ever. */
	public float curtains = 1.0F;
	/** How strong the fog shines at night, 1: as ever. */
	public float shine = 1.0F;
	public final List<Room> rooms = new ArrayList<>();
	public final List<Lamp> lamps = new ArrayList<>();
	public final List<Beast> beasts = new ArrayList<>();
	/** What has come up through the fog sea, and the waves that run away from it. */
	public final List<Surge.Wave> surges = new ArrayList<>();
	private final Matrix4f back = new Matrix4f();
	private final Matrix4f there = new Matrix4f();
	private float aspect = 1.0F;

	/** The camera: from the space round the eye (not turned, blocks) to the picture. */
	public void camera(Matrix4fc toPicture, float aspect) {
		this.there.set(toPicture);
		this.back.set(toPicture).invert();
		this.aspect = aspect;
	}

	/** The way to the sun by the hour: up in the east (+x), over the south, down in the west. */
	public static Vector4f sun(double hour) {
		double a = Math.toRadians(OsmaraSky.sun(hour));
		Vector4f v = new Vector4f((float) -Math.sin(a), (float) (Math.cos(a) * 0.88), (float) (Math.cos(a) * 0.47), 0.0F);
		return v;
	}

	/** The way to the large moon: opposite the sun, higher in the north. */
	public static Vector4f moon(double hour) {
		double a = Math.toRadians(OsmaraSky.sun(hour) + 160.0);
		return new Vector4f((float) -Math.sin(a), (float) (Math.cos(a) * 0.80), (float) (-Math.cos(a) * 0.60), 0.0F);
	}

	/** Writes the block for the shader. */
	public void write(ByteBuffer out) {
		int start = out.position();
		float strength = OsmaraSky.number(this.hour, 0);
		float day = Math.clamp((strength - 0.34F) / 0.6F, 0.0F, 1.0F);
		int light = OsmaraSky.rgb(this.hour, 2);
		int horizon = OsmaraSky.rgb(this.hour, 1);
		int zenith = OsmaraSky.rgb(this.hour, 0);
		int dawn = OsmaraSky.argb(this.hour, 5);
		int cloud = OsmaraSky.argb(this.hour, 4);
		float storm = this.weather;
		int dust = OsmaraSky.scale(0xBCA57F, 0.12F + 0.78F * strength * (0.3F + 0.7F * day));
		int closedHorizon = OsmaraSky.lerp(storm, horizon, dust);
		int closedZenith = OsmaraSky.lerp(storm * 0.92F, zenith, dust);
		Vector4f sun = sun(this.hour);
		Vector4f moon = moon(this.hour);
		float moonLight = Math.clamp((0.55F - strength) / 0.2F, 0.0F, 1.0F) * (1.0F - storm);

		this.back.get(out.position(), out);
		out.position(start + 64);
		put(out, (float) this.x, (float) this.y, (float) this.z, (float) this.seconds);
		put(out, this.zeroToOne ? 1.0F : 2.0F, this.zeroToOne ? 0.0F : -1.0F, this.pixel, this.sky ? 1.0F : 0.0F);
		put(out, sun.x, sun.y, sun.z, day);

		// The sun in the picture, for its rays.
		Vector4f seen = this.there.transform(new Vector4f(sun.x, sun.y, sun.z, 0.0F));
		float dawnAmount = (dawn >>> 24) / 255.0F * (1.0F - storm);
		float rays = 0.0F;
		float sx = 0.5F;
		float sy = 0.5F;

		if (this.rays && seen.w > 0.05F && sun.y > -0.09F) {
			sx = seen.x / seen.w * 0.5F + 0.5F;
			sy = seen.y / seen.w * 0.5F + 0.5F;
			float outside = Math.max(Math.max(-sx, sx - 1.0F), Math.max(-sy, sy - 1.0F));
			rays = (0.10F * day + 0.34F * dawnAmount) * Math.clamp(1.0F - outside / 0.45F, 0.0F, 1.0F) * (1.0F - 0.7F * storm)
					* Math.clamp((sun.y + 0.09F) / 0.07F, 0.0F, 1.0F) * (1.0F - this.grey);
		}

		put(out, sx, sy, rays, this.aspect);
		colour(out, OsmaraSky.lerp(0.45F, light, 0xFFF4DC), 1.0F - storm * 0.8F);
		put(out, moon.x, moon.y, moon.z, moonLight);
		colour(out, closedZenith, OsmaraSky.number(this.hour, 1) * (1.0F - storm));
		colour(out, closedHorizon, 0.0010F + 0.0007F * dawnAmount + 0.0004F * (1.0F - day));
		colour(out, dawn & 0xFFFFFF, dawnAmount);
		colour(out, cloud & 0xFFFFFF, 0.46F * (1.0F - storm * 0.8F));

		// The fog sea: milky in the day, glowing by itself at night.
		float glow = (1.0F - day) * this.shine;
		put(out, this.tide, 0.215F, 2.4F, 1.9F);
		int lit = OsmaraSky.lerp(0.16F, OsmaraSky.scale(OsmaraSky.lerp(0.30F, light, 0xE8F2EC), 0.10F + 0.90F * day * strength), horizon);
		int dark = OsmaraSky.lerp(0.24F, OsmaraSky.scale(OsmaraSky.lerp(0.45F, light, 0x74A8A8), 0.045F + 0.66F * day * strength), zenith);
		colour(out, OsmaraSky.lerp(storm * 0.6F, lit, dust), glow);
		int surges = this.tide > 0.0F ? Math.min(Surge.MOST, this.surges.size()) : 0;
		double highest = 0.0;

		for (int i = 0; i < surges; i++) {
			Surge.Wave w = this.surges.get(i);
			highest += Math.max(0.0, w.hump()) + w.crest() * (i == 0 ? 1.0 : 0.6);
		}

		colour(out, OsmaraSky.lerp(storm * 0.4F, dark, dust), (float) Math.min(highest, 4.5));
		colour(out, 0x2A8C8A, Math.clamp(glow * 1.6F - 0.6F, 0.0F, 1.0F) * (1.0F - storm * 0.7F));
		put(out, storm, (float) (this.wind % 4000.0), 0.0F, 0.0F);
		colour(out, dust, this.curtains * Math.clamp((OsmaraSky.number(this.hour, 1) - 0.4F) / 0.45F, 0.0F, 1.0F) * (1.0F - storm));
		int rooms = Math.min(ROOMS, this.rooms.size());
		int lamps = Math.min(LAMPS, this.lamps.size());
		int beasts = Math.min(BEASTS, this.beasts.size());
		put(out, rooms, lamps, beasts, surges);

		for (int i = 0; i < ROOMS; i++) {
			if (i < rooms) {
				Room r = this.rooms.get(i);
				put(out, (float) r.x0, (float) r.y0, (float) r.z0, 0.0F);
				put(out, (float) r.x1, (float) r.y1, (float) r.z1, 0.0F);
			} else {
				put(out, 0.0F, 0.0F, 0.0F, 0.0F);
				put(out, 0.0F, 0.0F, 0.0F, 0.0F);
			}
		}

		for (int i = 0; i < LAMPS; i++) {
			if (i < lamps) {
				Lamp l = this.lamps.get(i);
				put(out, (float) l.x, (float) l.y, (float) l.z, l.strength);
				colour(out, l.colour, l.opening <= 0.0F ? 0.0F : (float) Math.cos(Math.toRadians(l.opening)));
				put(out, l.dx, l.dy, l.dz, 0.035F);
			} else {
				put(out, 0.0F, 0.0F, 0.0F, 0.0F);
				put(out, 0.0F, 0.0F, 0.0F, 0.0F);
				put(out, 0.0F, 0.0F, 0.0F, 0.0F);
			}
		}

		for (int i = 0; i < BEASTS; i++) {
			if (i < beasts) {
				Beast b = this.beasts.get(i);
				double a = Math.toRadians(b.yaw);
				put(out, (float) b.x, (float) b.y, (float) b.z, b.size);
				put(out, (float) Math.cos(a), (float) Math.sin(a), b.swing, b.strength);
			} else {
				put(out, 0.0F, 0.0F, 0.0F, 0.0F);
				put(out, 1.0F, 0.0F, 0.0F, 0.0F);
			}
		}

		for (int i = 0; i < Surge.MOST; i++) {
			if (i < surges) {
				Surge.Wave w = this.surges.get(i);
				put(out, (float) w.x(), (float) w.z(), (float) w.wayX(), (float) w.wayZ());
				put(out, (float) w.half(), (float) w.hump(), (float) w.wide(), (float) w.humpFroth());
				put(out, (float) w.ring(), (float) w.broad(), (float) w.crest(), (float) w.froth());
			} else {
				put(out, 0.0F, 0.0F, 1.0F, 0.0F);
				put(out, 0.0F, 0.0F, 1.0F, 0.0F);
				put(out, 0.0F, 1.0F, 0.0F, 0.0F);
			}
		}
	}

	private void colour(ByteBuffer out, int rgb, float w) {
		int c = OsmaraSky.muted(rgb, this.grey);
		put(out, (c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, w);
	}

	private static void put(ByteBuffer out, float x, float y, float z, float w) {
		out.putFloat(x).putFloat(y).putFloat(z).putFloat(w);
	}
}
