package com.phiro.sabercraft.planet.area.lighthouse;

import net.minecraft.world.level.block.Blocks;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;

/**
 * Phase 34: the causeway to the sea stack: high stone arches from a small stack in the west, most of
 * them fallen. What still stands can be crossed by jumping; what lies below is soft with salt.
 */
final class Causeway {
	/** The deck's line (map space) and its floor's cell. */
	private static final double AX = 436.0;
	private static final double AZ = 208.5;
	private static final double BX = 459.5;
	private static final double BZ = 221.5;
	static final int FLOOR = 77;
	private static final double LENGTH = Math.hypot(BX - AX, BZ - AZ);
	private static final double DX = (BX - AX) / LENGTH;
	private static final double DZ = (BZ - AZ) / LENGTH;
	private static final Paint STONE = Canvas.worn(4711, 0.22F, OsmaraBlocks.QUAY_BLOCK, OsmaraBlocks.QUAY, Blocks.CRACKED_NETHER_BRICKS, OsmaraBlocks.BARNACLE_STONE);
	private static final Paint DECK = Canvas.worn(4712, 0.3F, OsmaraBlocks.COBBLES, OsmaraBlocks.QUAY, OsmaraBlocks.SALT_DIRTY);

	private Causeway() {
	}

	/** A point on the deck: {@code t} blocks along it, {@code s} to its right. */
	private static double[] at(double t, double s) {
		return new double[] {AX + DX * t - DZ * s, AZ + DZ * t + DX * s};
	}

	private static boolean gone(double t, double s, int x, int z) {
		double fray = (Noise.hash(x, 3, z, 71) - 0.5) * 1.1;

		if (t > 6.6 + fray && t < 9.7 + fray * 0.4) {
			return true;
		}

		if (t > 13.2 + fray * 0.4 && t < 17.8 + fray * 0.4) {
			return true;
		}

		// The last arch: only a strip on the right side holds.
		return t > 20.9 + fray * 0.4 && t < 23.6 + fray * 0.3;
	}

	static void build(Canvas c, Rock rock) {
		// Where the salt lies deep: under every gap.
		rock.drift(442.5, 212.0, 5.0, 5.5, 3.2, 70);
		rock.drift(449.5, 216.5, 5.5, 5.0, 3.4, 70);
		rock.drift(454.0, 214.0, 4.5, 4.5, 3.0, 70);
		double[] piers = {4.6, 11.4, 19.3, LENGTH + 1.5};

		for (int x = 430; x <= 463; x++) {
			for (int z = 202; z <= 228; z++) {
				double px = x + 0.5 - AX;
				double pz = z + 0.5 - AZ;
				double t = px * DX + pz * DZ;
				double s = -px * DZ + pz * DX;

				if (t < -4.0 || t > LENGTH - 0.5 || Math.abs(s) > 2.6) {
					continue;
				}

				boolean edge = Math.abs(s) > 1.9;
				boolean gone = gone(t, s, x, z);

				if (t < 0.8) {
					// On the small stack: the way lies on its rock.
					c.clear(x, FLOOR + 1, z, x, FLOOR + 5, z);
					c.set(x, FLOOR, z, edge ? STONE.at(x, FLOOR, z) : DECK.at(x, FLOOR, z));
					c.down(x, FLOOR - 1, z, STONE);
				} else {
					double under = under(t, piers);

					for (int y = FLOOR; y >= 50; y--) {
						boolean pier = under < 0;

						if (pier ? !c.open(x, y, z) : y < under) {
							break;
						}

						// A broken arch frays downwards: its lower stones held longest at the piers.
						if (!gone || pier && y < FLOOR - 1 || y < FLOOR - 1 && Math.min(Math.abs(t - piers[0]), Math.min(Math.abs(t - piers[1]), Math.abs(t - piers[2]))) < 3.1 && Noise.hash(x, y, z, 72) < 0.55) {
							c.set(x, y, z, y == FLOOR && !edge ? DECK.at(x, y, z) : STONE.at(x, y, z));
						}
					}
				}

				// What is left of the parapet.
				if (edge && !gone && !(t < 3.0 && s > 0) && Noise.hash(x, 5, z, 73) < 0.72) {
					c.set(x, FLOOR + 1, z, Noise.hash(x, 6, z, 74) < 0.5 ? OsmaraBlocks.QUAY_BLOCK.state() : OsmaraBlocks.QUAY.wall.defaultBlockState());
				}
			}
		}

		// (Single stones that nothing holds any more have fallen as well.)
		for (int x = 436; x <= 475; x++) {
			for (int z = 200; z <= 226; z++) {
				for (int y = 50; y <= FLOOR + 1; y++) {
					if (!c.open(x, y, z) && c.open(x - 1, y, z) && c.open(x + 1, y, z) && c.open(x, y - 1, z) && c.open(x, y + 1, z) && c.open(x, y, z - 1) && c.open(x, y, z + 1)) {
						c.set(x, y, z, Blocks.AIR);
					}
				}
			}
		}

		// A mast somebody laid over the widest gap.
		double[] a = at(12.4, -0.6);
		double[] b = at(18.6, 0.5);
		c.line(a[0], FLOOR + 0.5, a[1], b[0], FLOOR + 0.5, b[1], 0.0, (x, y, z) -> c.open(x, y, z) ? Blocks.CRIMSON_HYPHAE.defaultBlockState() : null);
		// The stairs up the small stack: two flights along its south side; the lowest steps have fallen, so nobody takes them for the way up.
		Building.stairs(c, OsmaraBlocks.QUAY, STONE, null, 2, new int[] {437, 63, 217}, new int[] {432, 67, 217}, new int[] {432, 67, 214}, new int[] {440, 75, 214}, new int[] {440, 78, 210});
		c.fill(431, 56, 209, 439, 71, 213, (x, y, z) -> c.open(x, y, z) ? rock.like(x, y, z) : null);
		c.fill(440, FLOOR, 209, 441, FLOOR, 211, DECK);
		c.clear(438, FLOOR + 1, 208, 441, FLOOR + 3, 211);

		// Stones of the fallen arches on the floor below, half drowned in salt.
		for (double[] p : new double[][] {{440.5, 218.5}, {446.0, 208.0}, {452.5, 220.5}, {457.0, 211.5}}) {
			c.prop("rubble_big", p[0], c.ground(p[0], p[1], 74) - 0.15, p[1], (float) (p[0] * 37 % 360));
		}
	}

	/** The arch's underside over a point of the line: a height, or -1 where a pier stands. */
	private static double under(double t, double[] piers) {
		double before = -3.0;

		for (double pier : piers) {
			if (Math.abs(t - pier) < 1.5) {
				return -1;
			}

			if (t < pier) {
				double from = before + 1.5;
				double to = pier - 1.5;
				double u = (t - (from + to) / 2) / ((to - from) / 2);
				return 69.5 + 5.6 * Math.sqrt(Math.max(0.0, 1.0 - u * u));
			}

			before = pier;
		}

		return 74.5;
	}
}
