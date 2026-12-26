package com.phiro.sabercraft.planet.area.flats;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: the Salt Flats, part by part. */
public final class Flats {
	private Flats() {
	}

	public static void build(Canvas c) {
		Land.build(c);
		Wreck.build(c);
		WreckRooms.build(c);
		Camp.build(c);
		Field.build(c);
		way(c);
		places(c);
	}

	private static void way(Canvas c) {
		double[] p = Way.INSIDE;

		for (int i = 0; i * 2 < p.length; i++) {
			double x = p[i * 2];
			double z = p[i * 2 + 1];
			double nx = i * 2 + 3 < p.length ? p[i * 2 + 2] : Way.OUTSIDE[0];
			double nz = i * 2 + 3 < p.length ? p[i * 2 + 3] : Way.OUTSIDE[1];
			c.mark("chase.m3." + i, x, c.ground(x, z, 54), z, (float) Math.toDegrees(Math.atan2(x - nx, nz - z)));
		}
	}

	private static void places(Canvas c) {
		c.mark("flats.camp", 334.5, c.ground(334.5, 508.5), 508.5, 150);
		c.mark("flats.well", 346.5, c.ground(346.5, 501.5), 501.5, 90);
		c.mark("herd.f1", 366.5, c.ground(366.5, 608.5), 608.5, 60);
		c.mark("herd.f2", 418.5, c.ground(418.5, 551.5), 551.5, 0);
		c.mark("herd.f3", 312.5, c.ground(312.5, 616.5), 616.5, -90);
		double[][] finds = {{313.5, 520.5}, {338.5, 598.5}, {380.5, 528.5}, {397.5, 619.5}, {452.5, 611.5}, {410.5, 496.5}, {306.5, 561.5}};

		for (int i = 0; i < finds.length; i++) {
			c.mark("find.flats." + (i + 1), finds[i][0], c.ground(finds[i][0], finds[i][1], i == 5 ? Plain.TOP + 1 : 70), finds[i][1], 0);
		}

		c.mark("crabs.f1", 306.5, c.ground(306.5, 633.5), 633.5, 0);
		c.mark("crabs.f2", 462.5, c.ground(462.5, 602.5), 602.5, 0);
		c.mark("crabs.f3", 422.5, c.ground(422.5, 487.5), 487.5, 0);
		c.zone("area.saltflats", 300, 0, 480, 470, 120, 640, false);
	}
}
