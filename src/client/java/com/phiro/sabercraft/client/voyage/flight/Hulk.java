package com.phiro.sabercraft.client.voyage.flight;

import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: a large ship or the relay as something to bump into: boxes and drums in its own measure, turned
 * about the upright axis and made larger.
 */
final class Hulk {
	/** x0 y0 z0 x1 y1 z1. */
	static final double[][] CRUISER = {{-16, -11, -86, 16, 12, -42}, {-7.4, -7, -44, 7.4, 7.5, 38}, {-24, -5.4, 38, 24, 5.6, 48}, {-31, -4.6, 48, 31, 5.0, 78}, {-3, -30, -26, 3, -6, 26}, {-9, 11, -80, 9, 16, -50}, {-5.5, 15, -76, 5.5, 21, -60},
			{-2.2, 20, -73, 2.2, 27, -67}, {-12, 26, -75, 12, 30.5, -63}};
	/** With its bow torn off. */
	static final double[][] WRECK = {{-16, -11, -84, 16, 12, -42}, {-7.4, -7, -44, 7.4, 7.5, 38}, {-24, -5.4, 38, 24, 5.6, 48}, {-30, -4.6, 48, 30, 5.0, 66}, {-3, -30, -26, 3, -6, 26}, {-9, 11, -80, 9, 16, -50}, {-5.5, 15, -76, 5.5, 21, -60},
			{-2.2, 20, -73, 2.2, 27, -67}, {-12, 26, -75, 12, 30.5, -63}};
	/** Drums along z: r0 (hollow) r1 z0 z1. */
	static final double[][] STATION = {{8, 46, -96, -84}, {0, 58, -84, 60}, {0, 50, 60, 74}, {0, 40, 74, 92}, {13, 31, 92, 110}, {13, 23, 110, 131}, {103, 113, -46, -34}, {79, 89, 18, 30}};

	final Vec3 at;
	final double scale;
	/** Turned right round (its bow to -z)? */
	private final double cos;
	private final double sin;
	private final double[][] parts;

	Hulk(Vec3 at, double turn, double scale, double[][] parts) {
		this.at = at;
		this.scale = scale;
		this.cos = Math.cos(Math.toRadians(turn));
		this.sin = Math.sin(Math.toRadians(turn));
		this.parts = parts;
	}

	private Vec3 in(Vec3 p) {
		Vec3 d = p.subtract(this.at).scale(1.0 / this.scale);
		return new Vec3(d.x * this.cos - d.z * this.sin, d.y, d.x * this.sin + d.z * this.cos);
	}

	private Vec3 out(double x, double y, double z) {
		return new Vec3(x * this.cos + z * this.sin, y, -x * this.sin + z * this.cos);
	}

	/** Whether a point (with that much room) is in it: the shortest way out, or null. */
	@org.jspecify.annotations.Nullable Vec3 touch(Vec3 world, double room) {
		Vec3 p = this.in(world);
		double m = room / this.scale;

		for (double[] q : this.parts) {
			if (q.length == 6) {
				if (p.x > q[0] - m && p.x < q[3] + m && p.y > q[1] - m && p.y < q[4] + m && p.z > q[2] - m && p.z < q[5] + m) {
					double[] way = {p.x - q[0] + m, q[3] + m - p.x, p.y - q[1] + m, q[4] + m - p.y, p.z - q[2] + m, q[5] + m - p.z};
					int k = 0;

					for (int i = 1; i < 6; i++) {
						if (way[i] < way[k]) {
							k = i;
						}
					}

					double d = way[k] * this.scale * (k % 2 == 0 ? -1.0 : 1.0);
					return k < 2 ? this.out(d, 0.0, 0.0) : k < 4 ? this.out(0.0, d, 0.0) : this.out(0.0, 0.0, d);
				}
			} else {
				double r = Math.hypot(p.x, p.y);

				if (r > q[0] - m && r < q[1] + m && p.z > q[2] - m && p.z < q[3] + m) {
					double[] way = {q[0] > 0.0 ? r - q[0] + m : 1.0E9, q[1] + m - r, p.z - q[2] + m, q[3] + m - p.z};
					int k = 1;

					for (int i = 0; i < 4; i++) {
						if (way[i] < way[k]) {
							k = i;
						}
					}

					double d = way[k] * this.scale;
					double ux = r < 1.0E-3 ? 1.0 : p.x / r;
					double uy = r < 1.0E-3 ? 0.0 : p.y / r;
					return k == 0 ? this.out(-ux * d, -uy * d, 0.0) : k == 1 ? this.out(ux * d, uy * d, 0.0) : this.out(0.0, 0.0, k == 2 ? -d : d);
				}
			}
		}

		return null;
	}
}
