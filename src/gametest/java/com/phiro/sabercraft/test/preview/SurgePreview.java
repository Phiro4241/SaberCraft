package com.phiro.sabercraft.test.preview;

import java.util.List;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.Surge;
import com.phiro.sabercraft.voyage.Track;

/**
 * Development tool: the water over and round one of the great singers so many ticks after it has set out on its way
 * ({@code --surge sea,150} beside a boat at a place, {@code --surge pool,90} in the black water under the choir). The
 * swimmer itself is added to those who stand in the picture.
 */
final class SurgePreview {
	static Surge surge;
	static double surface;

	private SurgePreview() {
	}

	/** Runs it to that tick; returns who has to stand in the picture. */
	static String run(String[] spec, double tide) {
		int ticks = Integer.parseInt(spec[1]);
		boolean sea = spec[0].equals("sea");
		Track track;
		double tilt0 = 0.0;
		double tilt1 = 0.0;

		if (sea) {
			double x = Double.parseDouble(spec[2]);
			double z = Double.parseDouble(spec[3]);
			double side = spec.length > 4 ? Double.parseDouble(spec[4]) : 1.0;
			surface = tide;
			track = com.phiro.sabercraft.voyage.quest.m10.Crossing.past(new Vec3(x, tide + 0.3, z), side);
		} else {
			surface = 5.89;
			track = Track.from(690.0, -36.0, 412.0).to(44, 690.0, -27.0, 411.5).to(66, 690.0, -17.0, 411.0).to(40, 690.0, -7.0, 411.0).to(70, 690.0, 11.0, 412.0).to(60, 690.0, 21.0, 414.6);
			tilt0 = -74.0;
			tilt1 = -70.0;
		}

		surge = new Surge(sea ? Surge.Kind.SEA : Surge.Kind.POOL, Surge.Body.SINGER);
		Vec3 at = Vec3.ZERO;
		float yaw = sea ? -90.0F : 180.0F;
		float pitch = 0.0F;
		StringBuilder beats = new StringBuilder();

		for (int i = 0; i <= ticks; i++) {
			at = track.at(i);
			Vec3 next = track.at(i + 1).subtract(at);

			if (sea) {
				yaw = (float) Math.toDegrees(Math.atan2(-next.x, next.z));
				pitch = (float) -Math.toDegrees(Math.atan2(next.y, Math.hypot(next.x, next.z)));
			} else {
				pitch = (float) (i < 150 ? tilt0 + (tilt1 - tilt0) * i / 150.0 : -70.0 + 56.0 * Math.min(1.0, (i - 150.0) / 180.0));
			}

			Surge.Beat beat = surge.tick(at.x, at.y, at.z, yaw, pitch, surface);

			if (beat != null) {
				beats.append(' ').append(beat).append('@').append(i);
			}
		}

		System.out.printf("surge %s at %d: middle %.1f %.1f %.1f, %.1f over the surface, power %.2f,%s; hole %.1f %.1f half %.1f girth %.1f; %d waves%n", spec[0], ticks, at.x, at.y, at.z, surge.high(), surge.power(), beats, surge.x(), surge.z(),
				surge.half(), surge.girth(), surge.waves(1.0).size());

		for (Surge.Wave w : surge.waves(1.0)) {
			System.out.printf("  hump %.2f wide %.1f froth %.2f, ring %.1f broad %.1f high %.2f froth %.2f%n", w.hump(), w.wide(), w.humpFroth(), w.ring(), w.broad(), w.crest(), w.froth());
		}

		return String.format(java.util.Locale.ROOT, "singer,,-,,2,%.3f,%.3f,%.3f,%.2f,%.2f", at.x, at.y, at.z, yaw, pitch);
	}

	static List<Surge.Wave> waves() {
		return surge == null ? List.of() : surge.waves(1.0);
	}

	static boolean pool() {
		return surge != null && surge.kind() == Surge.Kind.POOL;
	}

	/** Whether there is water in the map there. */
	static boolean wet(double x, double z) {
		return OsmaraMap.get().at((int) Math.floor(x), (int) Math.floor(surface - 0.5), (int) Math.floor(z)).is(net.minecraft.world.level.block.Blocks.WATER);
	}
}
