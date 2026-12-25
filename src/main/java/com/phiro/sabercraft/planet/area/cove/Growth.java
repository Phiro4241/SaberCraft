package com.phiro.sabercraft.planet.area.cove;

import net.minecraft.core.Direction;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;

/** Phase 34: what grows and drips in the cave: glowing algae low on the walls, wet films, hanging stone and the stone below it, curtains of flowstone. */
final class Growth {
	private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

	private Growth() {
	}

	static void build(Canvas c) {
		walls(c);
		stones(c);
	}

	/** Looks at every free cell beside the rock and lets something grow at few of them, the lower the more. */
	private static void walls(Canvas c) {
		for (int x = 56; x <= 118; x += 2) {
			for (int z = 424; z <= 484; z += 2) {
				for (int y = 66; y <= 96; y += 3) {
					if (!c.isAir(x, y, z) || c.land(x, z) < y + 4) {
						continue;
					}

					float h = Noise.hash(x, y, z, 8540);

					for (Direction side : SIDES) {
						int wx = x + side.getStepX();
						int wz = z + side.getStepZ();

						if (c.open(wx, y, wz) || c.open(wx, y + 1, wz) || c.open(wx, y - 1, wz) || c.open(wx + side.getClockWise().getStepX(), y, wz + side.getClockWise().getStepZ())
								|| c.open(wx - side.getClockWise().getStepX(), y, wz - side.getClockWise().getStepZ())) {
							continue;
						}

						float share = y < 77 ? 0.17F : y < 82 ? 0.05F : 0.03F;
						float yaw = Building.yaw(side.getOpposite());

						if (h < share) {
							c.prop("cove_algae", x + 0.5, y, z + 0.5, yaw, (int) (h * 99991));

							if (h < share * 0.6F) {
								Building.light(c, x + 0.5, y + 1, z + 0.5, 7);
							}
						} else if (h < share + 0.08F) {
							c.prop("cove_film", x + 0.5, y, z + 0.5, yaw, (int) (h * 99991));
						} else if (h > 0.975F && c.open(x, y + 3, z)) {
							c.prop("cove_flow", x + 0.5, y, z + 0.5, yaw, (int) (h * 99991));
						}

						break;
					}
				}
			}
		}
	}

	/** Hanging stone in groups, standing stone under some. The deck and the way out stay free. */
	private static void stones(Canvas c) {
		for (int i = 0; i < 120; i++) {
			int x = 58 + (int) (Noise.hash(i, 1, 0, 8541) * 58);
			int z = 425 + (int) (Noise.hash(i, 2, 0, 8541) * 42);
			boolean deck = x > 77 && x < 95 && z > 443;
			int y = x > 98 && z > 443 && z < 458 ? 86 : 79;

			if (!c.isAir(x, y, z) || c.land(x, z) < 96) {
				continue;
			}

			int up = y;

			while (up < 100 && c.open(x, up + 1, z)) {
				up++;
			}

			if (!c.isAir(x, up, z) || deck && Noise.hash(i, 3, 0, 8541) < 0.5F) {
				continue;
			}

			c.prop("cove_hang", x + 0.5, up, z + 0.5, i * 47 % 360, i);

			if (!deck && Noise.hash(i, 4, 0, 8541) < 0.22F && free(c, x, 77, z)) {
				c.prop("cove_stand", x + 0.5, c.ground(x + 0.5, z + 0.5, y), z + 0.5, i * 31 % 360, i);
			}
		}

		for (double[] p : new double[][] {{84.5, 460.5}, {91.0, 458.0}, {80.2, 456.0}, {88.4, 466.2}, {97.0, 463.4}, {82.0, 453.6}}) {
			Den.put(c, "cove_algae_floor", p[0], p[1], 72, 0, (int) (p[0] * 7));
			Den.put(c, "cove_puddle", p[0] + 0.8, p[1] + 0.6, 72, 40, (int) (p[1] * 3));
			Building.light(c, p[0], c.ground(p[0], p[1], 72) + 1, p[1], 7);
		}
	}

	private static boolean free(Canvas c, int x, int y, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				if (!c.isAir(x + dx, y, z + dz)) {
					return false;
				}
			}
		}

		return true;
	}
}
