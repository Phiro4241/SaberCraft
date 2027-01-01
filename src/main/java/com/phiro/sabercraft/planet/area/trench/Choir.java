package com.phiro.sabercraft.planet.area.trench;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.prop.TrenchProps;

/**
 * Phase 34: the Choir: a cave as large as a cathedral under a cracked vault, in it a round floor with an inlay in
 * seven parts, the ring of 28 singing pillars (one of them broken), five great pillars, rings of seats, a gallery with
 * the old people's reliefs, and in the south the abyss with four round platforms before the edge.
 *
 * <p>Angles are degrees from the south (z+) towards the east (x+).
 */
public final class Choir {
	static final double CX = 690.5;
	static final double CZ = 360.5;
	/** The feet on the floor. */
	static final int Y = 16;
	static final double RING = 24.6;
	static final double GREAT = 18.8;
	/** Where the seats end and the gallery begins; the gallery's height; where its wall stands. */
	private static final double GALLERY = 37.2;
	private static final int HIGH = 21;
	private static final double WALL = 41.6;
	/** How far from the middle the plates before the great pillars rise. */
	public static final double RISE = 12.4;
	/** The pillar that is broken. */
	static final int BROKEN = 27;
	private static final double[] AISLES = {180, 128.6, 231.4, 77.1, 282.9};
	private static final double[] PLATES = {-39, -13, 13, 39};
	private static final double PLATE = 33.6;

	private static final BlockState STONE = OsmaraBlocks.CHOIR_STONE.state();
	private static final Canvas.Paint MASONRY = Canvas.worn(41, 0.06F, OsmaraBlocks.CHOIR_STONE, OsmaraBlocks.CHOIR_RELIEF, OsmaraBlocks.CHOIR_FLOOR);
	private static final Canvas.Paint FLOOR = Canvas.worn(42, 0.10F, OsmaraBlocks.CHOIR_FLOOR, OsmaraBlocks.CHOIR_STONE);

	private Choir() {
	}

	static double x(double angle, double r) {
		return CX + Math.sin(Math.toRadians(angle)) * r;
	}

	static double z(double angle, double r) {
		return CZ + Math.cos(Math.toRadians(angle)) * r;
	}

	/** The yaw with which one looks from a place at that angle to the middle. */
	static float in(double angle) {
		return (float) (180.0 - angle);
	}

	static float out(double angle) {
		return (float) -angle;
	}

	private static double angle(double x, double z) {
		return Math.toDegrees(Math.atan2(x - CX, z - CZ));
	}

	private static double between(double a, double b) {
		double d = Math.abs(a - b) % 360.0;
		return d > 180.0 ? 360.0 - d : d;
	}

	// --- The cave --------------------------------------------------------------------------------------

	/** The abyss seen from above, negative inside. */
	private static double abyss(double x, double z) {
		double k = Math.hypot((x - 690.0) / 31.0, (z - 397.0) / 24.0);
		double edge = 27.6 + Rock.cloud(x * 3.0, z * 3.0, 9.0) * 1.8 - Math.hypot(x - CX, z - CZ);
		return Math.max((k - 1.0) * 26.0, edge);
	}

	private static double hall(double x, double y, double z) {
		double up = Math.max(0.0, y - 15.0) / 38.0;
		double main = (Math.pow(Math.pow(Math.hypot(x - CX, z - CZ) / 43.6, 2.6) + Math.pow(up, 2.5), 0.4) - 1.0) * 40.0;
		main = Math.max(main, 15.0 - y);
		double side = Math.hypot((x - 690.0) / 31.0, (z - 397.0) / 24.0);
		double deep = (Math.pow(Math.pow(side, 2.4) + Math.pow(Math.max(0.0, y - 15.0) / 29.0, 2.4), 1.0 / 2.4) - 1.0) * 26.0;
		deep = Math.max(deep, 3.0 - y);

		if (y < Y) {
			deep = Math.max(deep, abyss(x, z));
		}

		return Math.min(main, deep) + Rock.rough(x, y, z) * (y < Y ? 1.2 : 2.3);
	}

	/** The crack in the vault: how far a column lies outside it. */
	private static double crack(double x, double z) {
		double dx = x - 692.0;
		double dz = z - 353.0;
		double along = dx * 0.93 - dz * 0.36;
		double across = dx * 0.36 + dz * 0.93 + Math.sin(along * 0.33) * 1.7;
		double wide = 4.0 * Math.sqrt(Math.max(0.0, 1.0 - along * along / 420.0)) + Rock.cloud(x * 2.0, z * 2.0, 7.0) * 1.1;
		return Math.abs(across) - (along * along > 420.0 ? -1.0 : wide);
	}

	static void cave(Canvas c) {
		Rock.cave(c, 640, 1, 308, 742, 66, 430, 5.5, Choir::hall);
		// The crack, from the vault up to the open air.
		Rock.carve(c, 666, 38, 336, 720, 68, 372, (x, y, z) -> crack(x, z) - Math.max(0.0, 46.0 - y) * 0.25);
		Rock.silt(c, 664, 2, 384, 716, 14, 424, 0.55, 3);
	}

	// --- The rings -------------------------------------------------------------------------------------

	/** The feet's height on the rings at a distance from the middle (halves are slabs). */
	private static double ring(double r) {
		return r < 21.8 ? Y : r < 22.8 ? Y + 0.5 : r < 26.9 ? Y + 1 : r < 28.6 ? Y : r < 30.7 ? Y + 1 : r < 32.9 ? Y + 2 : r < 35.1 ? Y + 3 : r < GALLERY ? Y + 4 : HIGH;
	}

	/** The same on an aisle: a stair. */
	private static double aisle(double r) {
		return r < 21.8 ? Y : r < 22.8 ? Y + 0.5 : r < 28.6 ? Y + 1 : Math.min(HIGH, Math.floor((Y + 1 + (r - 28.0) * 4.0 / 9.0) * 2.0) / 2.0);
	}

	private static void rings(Canvas c) {
		for (int x = 646; x <= 736; x++) {
			for (int z = 316; z <= 404; z++) {
				double r = Math.hypot(x + 0.5 - CX, z + 0.5 - CZ);

				if (r > 42.4 || r > 26.0 && abyss(x + 0.5, z + 0.5) < 0.0) {
					continue;
				}

				double a = angle(x + 0.5, z + 0.5);
				double off = 99.0;
				double wide = 1.6;

				for (int i = 0; i < AISLES.length; i++) {
					double b = between(a, AISLES[i]);

					if (b < 60.0 && r * Math.sin(Math.toRadians(b)) < off) {
						off = r * Math.sin(Math.toRadians(b));
						wide = i == 0 ? 2.6 : 1.6;
					}
				}

				boolean way = off < wide;
				double feet = way ? aisle(r) : ring(r);
				int f = (int) Math.floor(feet);

				// Where the seats broke away.
				if (!way && r > 28.6 && r < GALLERY && Rock.cloud(x * 1.7 + 31, z * 1.7, 9.0) > 0.40) {
					feet = f = Math.max(Y, f - 1);
				}

				for (int y = f; y < f + 5; y++) {
					if (!c.isAir(x, y, z) && r < WALL - 0.5) {
						c.air(x, y, z);
					}
				}

				for (int y = f - 2; y > 2 && c.open(x, y, z); y--) {
					c.set(x, y, z, y > f - 4 ? STONE : Rock.stone(x, y, z));
				}

				BlockState top;

				if (r < 21.8) {
					// Slabs of stone in seven times two parts, a joint of smooth stone between the rings.
					double seam = Math.min(Math.abs(r - 5.4), Math.min(Math.abs(r - 11.2), Math.abs(r - 16.4)));
					top = seam < 0.55 ? STONE : FLOOR.at(x, f - 1, z);
				} else if (r > 26.9 && r < 28.6 && !way) {
					top = OsmaraBlocks.CHOIR_RELIEF.state();
				} else {
					double front = r - (r < 26.9 ? 22.8 : r < 30.7 ? 28.6 : r < 32.9 ? 30.7 : r < 35.1 ? 32.9 : r < GALLERY ? 35.1 : GALLERY);
					top = way ? FLOOR.at(x, f - 1, z) : front < 1.0 ? MASONRY.at(x, f - 1, z) : FLOOR.at(x, f - 1, z);
				}

				c.set(x, f - 1, z, top);

				if (feet - f > 0.25) {
					c.set(x, f, z, OsmaraBlocks.CHOIR.slab());
				}
			}
		}

		// Silt that came in with every night's fog, most of it in the north west.
		for (int x = 650; x <= 731; x++) {
			for (int z = 320; z <= 400; z++) {
				double r = Math.hypot(x + 0.5 - CX, z + 0.5 - CZ);
				double p = Rock.cloud(x + 70, z, 13.0) + Math.max(0.0, r - 27.0) * 0.012 - (r < 23.0 ? 0.6 : 0.0) + (x < 684 && z < 356 ? 0.1 : 0.0);

				if (p > 0.24 && r < WALL) {
					int y = c.top(x, z, 24);

					if (y >= Y - 1 && c.isAir(x, y + 1, z) && !(c.get(x, y, z).getBlock() instanceof net.minecraft.world.level.block.SlabBlock)) {
						if (p > 0.36) {
							c.set(x, y, z, OsmaraBlocks.DEEP_SILT);
						}

						c.set(x, y + 1, z, OsmaraBlocks.layer(Math.min(5, 1 + (int) ((p - 0.24) * 12.0))));
					}
				}
			}
		}
	}

	// --- The gallery's wall ----------------------------------------------------------------------------

	/** What stands in the niches behind the pillars (by the pillar before it): 1-7 a relief, 10 a figure, 11 one that fell, 12 nothing, 13 broken in. */
	private static int niche(int k) {
		return switch (k) {
			case 20 -> 1;
			case 19 -> 2;
			case 17 -> 3;
			case 16 -> 4;
			case 11 -> 5;
			case 6 -> 6;
			case 5 -> 7;
			case 15, 12, 21 -> 10;
			case 18 -> 11;
			case 22, 4 -> 13;
			default -> 12;
		};
	}

	private static void gallery(Canvas c) {
		double pitch = 360.0 / TrenchProps.SINGERS;

		for (int x = 640; x <= 741; x++) {
			for (int z = 310; z <= 392; z++) {
				double r = Math.hypot(x + 0.5 - CX, z + 0.5 - CZ);

				if (r < WALL - 1.0 || r > WALL + 4.0) {
					continue;
				}

				double a = Math.floorMod((int) Math.round(angle(x + 0.5, z + 0.5) * 100.0), 36000) / 100.0;

				if (between(a, 0.0) < 58.0) {
					continue;
				}

				int k = (int) Math.floor(a / pitch);
				// (From the middle of a pier, in blocks along the wall: the piers stand behind the pillars' gaps.)
				double side = (a / pitch - k - 0.5) * pitch * Math.PI / 180.0 * WALL;
				int kind = niche(k);

				if (kind == 13) {
					continue;
				}

				boolean pier = Math.abs(side) > 3.3;
				double crumble = 30.0 + Rock.cloud(x * 1.3, z * 1.3, 11.0) * 6.0;

				for (int y = HIGH - 1; y <= 34 && y < crumble; y++) {
					int h = y - HIGH;

					if (r < WALL) {
						// Pilasters and the cornice stand out one block.
						if (pier && h < 8 || h == 8) {
							c.set(x, y, z, h == 8 ? OsmaraBlocks.CHOIR_RELIEF.state() : h == 0 || h == 7 ? STONE : OsmaraBlocks.CHOIR_PILLAR.state());
						}

						continue;
					}

					double arch = Math.sqrt(Math.max(0.0, 9.6 - side * side)) + 3.9;

					if (!pier && h >= 0 && h < arch && h < 7 && r < WALL + 2.2) {
						c.air(x, y, z);
					} else if (h <= 9) {
						c.set(x, y, z, MASONRY.at(x, y, z));
					}
				}
			}
		}

		for (int k = 0; k < TrenchProps.SINGERS; k++) {
			double a = (k + 0.5) * pitch;
			int kind = niche(k);

			if (between(a, 0.0) < 60.0 || k == 13 || k == 14) {
				continue;
			}

			double px = x(a, WALL + 1.3);
			double pz = z(a, WALL + 1.3);

			if (kind >= 1 && kind <= 7) {
				c.prop("relief", px, HIGH + 1.2, pz, in(a), kind - 1);
				Rock.glow(c, x(a, WALL - 0.6), HIGH + 1.5, z(a, WALL - 0.6), 6);
			} else if (kind == 10) {
				c.prop("statue", x(a, WALL + 0.9), HIGH, z(a, WALL + 0.9), in(a), k);
			} else if (kind == 11) {
				c.prop("statue_fallen", x(a, WALL - 1.6), HIGH, z(a, WALL - 1.6), in(a) + 25, k);
			}
		}
	}

	// --- The gate, the balcony ------------------------------------------------------------------------

	private static void gate(Canvas c) {
		int x = 690;
		// The passage through the shell, five wide and eight high, with a pointed top.
		c.fill(x - 5, HIGH - 1, 311, x + 5, HIGH + 11, 319, (px, py, pz) -> Math.abs(px - x) <= 2 && py >= HIGH && py < HIGH + 8 ? null : MASONRY.at(px, py, pz));

		for (int z = 306; z <= 320; z++) {
			for (int dx = -2; dx <= 2; dx++) {
				for (int y = HIGH; y < HIGH + 8 - Math.max(0, Math.abs(dx) - 0); y++) {
					c.air(x + dx, y, z);
				}

				c.set(x + dx, HIGH - 1, z, FLOOR.at(x + dx, HIGH - 1, z));
			}
		}

		// The front: a frame in three steps, a great ring over the door.
		for (int dx = -9; dx <= 9; dx++) {
			for (int y = HIGH - 5; y <= HIGH + 15; y++) {
				int up = y - HIGH;
				double ring = Math.hypot(dx, up - 10.5);
				int m = Math.abs(dx);

				if (m <= 2 && up >= 0 && up < 8 - m) {
					continue;
				}

				if (m >= 8 && up > 11 || m == 9 && Noise.hash(dx, y, 0, 91) < 0.3F) {
					continue;
				}

				BlockState s = m == 3 || m == 6 ? OsmaraBlocks.CHOIR_PILLAR.state() : ring > 2.2 && ring < 3.4 ? OsmaraBlocks.CHOIR_RELIEF.state() : MASONRY.at(x + dx, y, 310);
				c.set(x + dx, y, 311, s);

				if (m >= 6 || up > 8 && ring > 3.6) {
					c.set(x + dx, y, 310, s);
				}

				if (m >= 8 && up < 9) {
					c.set(x + dx, y, 309, STONE);
				}
			}
		}

		// The steps before it, down to the forest's floor.
		for (int z = 309; z >= 299; z--) {
			double feet = HIGH - (309 - z) * 0.5;
			int half = 4 + (309 - z) / 3;

			for (int dx = -half; dx <= half; dx++) {
				int f = (int) Math.floor(feet);

				if (Math.abs(dx) >= half - 1 && Noise.hash(dx, f, z, 93) < 0.4F) {
					continue;
				}

				if (c.top(x + dx, z, HIGH + 3) >= f) {
					continue;
				}

				c.down(x + dx, f - 1, z, (px, py, pz) -> py == f - 1 ? FLOOR.at(px, py, pz) : STONE);

				if (feet - f > 0.25) {
					c.set(x + dx, f, z, OsmaraBlocks.CHOIR.slab());
				}
			}
		}

		// Its two leaves: shut from the beginning, open when the stones have rung.
		c.fill(x - 2, HIGH, 314, x + 2, HIGH + 7, 315, (px, py, pz) -> py >= HIGH + 8 - Math.abs(px - x) ? null
				: px == x ? OsmaraBlocks.CHOIR_PILLAR.state() : (py - HIGH) % 3 == 1 ? OsmaraBlocks.CHOIR_RELIEF.state() : STONE);
		c.overlay("choir.gate.open", () -> {
			c.fill(x - 2, HIGH, 314, x + 2, HIGH + 7, 315, (px, py, pz) -> py >= HIGH + 8 - Math.abs(px - x) || Math.abs(px - x) == 2 && py < HIGH + 6 ? null : Blocks.AIR.defaultBlockState());
			Rock.glow(c, x, HIGH + 3, 312, 8);
		});
		// For later: what blocks it again.
		c.overlay("choir.gate.fallen", () -> {
			c.fill(x - 2, HIGH, 314, x + 2, HIGH + 7, 315, (px, py, pz) -> py >= HIGH + 8 - Math.abs(px - x) || Math.abs(px - x) == 2 && py < HIGH + 6 ? null : Blocks.AIR.defaultBlockState());
			c.fill(x - 2, HIGH, 312, x + 2, HIGH + 5, 316, (px, py, pz) -> py - HIGH > 4.6 - Math.abs(pz - 314) * 0.9 - Noise.hash(px, 0, pz, 94) * 1.5 ? Blocks.AIR.defaultBlockState()
					: Rock.stone(px, py, pz));
			c.prop("rubble_big", x - 0.5, HIGH, 310.6, 20);
		});
		c.prop("statue", x - 6.5, c.ground(x - 6.5, 308.6, HIGH), 308.6, 180, 3);
		c.prop("statue", x + 7.5, HIGH, 308.6, 180, 9);
		c.mark("choir.gate", x + 0.5, HIGH, 308.5, 0);
		c.mark("choir.gate.in", x + 0.5, HIGH, 321.5, 0);
	}

	private static void balcony(Canvas c) {
		// From a doorway high in the eastern wall a stair along the wall down to the gallery.
		double from = 101.0;
		double turn = 109.0;
		double to = 143.0;

		for (int x = 715; x <= 737; x++) {
			for (int z = 322; z <= 372; z++) {
				double r = Math.hypot(x + 0.5 - CX, z + 0.5 - CZ);
				double a = angle(x + 0.5, z + 0.5);

				if (r < 36.9 || r > WALL + 1.6 || a < 90.0 || a > to || a < turn && r < 36.9 || a >= turn && r < 38.6) {
					continue;
				}

				double feet = a <= turn ? 29.0 : Math.floor((29.0 - (a - turn) / (to - turn) * 8.0) * 2.0) / 2.0;
				int f = (int) Math.floor(feet);

				if (f <= HIGH && feet <= HIGH) {
					continue;
				}

				for (int y = f; y < f + 6; y++) {
					if (r < WALL + 0.6 && !c.isAir(x, y, z)) {
						c.air(x, y, z);
					}
				}

				c.set(x, f - 1, z, FLOOR.at(x, f - 1, z));

				if (feet - f > 0.25) {
					c.set(x, f, z, OsmaraBlocks.CHOIR.slab());
				}

				// Under the balcony a vault, under the stair masonry.
				for (int y = f - 2; y >= HIGH; y--) {
					if (a > turn || r > 40.6 || y > 26 - (int) Math.max(0.0, r - 37.0) && r > 38.0) {
						c.set(x, y, z, MASONRY.at(x, y, z));
					}
				}

				// A low rim of stones, some gone.
				boolean rim = a <= turn ? r < 37.8 : r < 39.4;

				if (rim && Noise.hash(x, 5, z, 95) > 0.22F) {
					c.set(x, f, z, feet - f > 0.25 ? STONE : a <= turn ? OsmaraBlocks.CHOIR.slab() : OsmaraBlocks.CHOIR.slab());
				}
			}
		}

		c.mark("choir.balcony", x(from, 39.4), 29, z(from, 39.4), in(from));
	}

	// --- The pillars -----------------------------------------------------------------------------------

	private static void pillar(Canvas c, String id, int k, double px, double py, double pz, float yaw) {
		double height = TrenchProps.singerHeight(k);
		int parts = (int) Math.ceil(height / TrenchProps.SINGER_PART);

		for (int i = 0; i < parts; i++) {
			c.prop(id, px, py + i * TrenchProps.SINGER_PART - (i == 0 ? 0.0 : TrenchProps.SINGER_SINK), pz, yaw, k + 64 * i);
		}

		if (id.equals("singer")) {
			double r = TrenchProps.singerRadius(k) * (k >= TrenchProps.SINGERS ? 0.95 : 1.05);
			c.solid(new AABB(px - r, py, pz - r, px + r, py + height * 0.9, pz + r));
		}
	}

	private static void pillars(Canvas c) {
		for (int k = 0; k < TrenchProps.SINGERS; k++) {
			double a = (k + 0.5) * 360.0 / TrenchProps.SINGERS;
			double px = x(a, RING);
			double pz = z(a, RING);

			// A plinth.
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					int bx = (int) Math.floor(px) + dx;
					int bz = (int) Math.floor(pz) + dz;

					for (int y = Y; y > 8 && c.open(bx, y, bz); y--) {
						c.set(bx, y, bz, y == Y ? STONE : Rock.stone(bx, y, bz));
					}

					c.set(bx, Y, bz, dx == 0 && dz == 0 ? OsmaraBlocks.CHOIR_PILLAR.state() : STONE);

					if (!c.isAir(bx, Y + 1, bz)) {
						c.air(bx, Y + 1, bz);
					}
				}
			}

			if (k == BROKEN) {
				c.prop("singer_broken", px, Y + 1, pz, in(a), k);
				c.prop("singer_fallen", x(a - 9, 20.6), Y, z(a - 9, 20.6), 72, 0);
				c.mark("choir.missing", x(a, RING - 2.4), Y + 1, z(a, RING - 2.4), out(a));
				continue;
			}

			int number = k;
			pillar(c, "singer", k, px, Y + 1, pz, in(a));
			c.overlay("choir.awake", () -> {
				pillar(c, "singer_lit", number, px, Y + 1, pz, in(a));
				Rock.glow(c, x(a, RING - 1.4), Y + 3, z(a, RING - 1.4), 11);

				if (number % 2 == 0) {
					Rock.glow(c, x(a, RING - 1.4), Y + 11, z(a, RING - 1.4), 11);
				}
			});
			c.mark("choir.echo." + (k + 1), x(a, 21.0), Y, z(a, 21.0), in(a));
		}

		for (int i = 0; i < 5; i++) {
			double a = 162.0 - i * 72.0;
			double px = x(a, GREAT);
			double pz = z(a, GREAT);
			int k = TrenchProps.SINGERS + i;
			// Its foot: a round step.
			c.disc(px, Y, pz, 2.1, (bx, by, bz) -> OsmaraBlocks.CHOIR.slab());
			c.disc(px, Y - 1, pz, 2.6, (bx, by, bz) -> STONE);
			pillar(c, "singer", k, px, Y + 0.5, pz, in(a));
			int number = i + 1;

			for (String overlay : new String[] {"choir.awake", "choir.tone." + number}) {
				c.overlay(overlay, () -> {
					pillar(c, "singer_lit", k, px, Y + 0.5, pz, in(a));
					Rock.glow(c, x(a, GREAT - 2.6), Y + 2, z(a, GREAT - 2.6), 12);
					Rock.glow(c, x(a, GREAT - 2.6), Y + 9, z(a, GREAT - 2.6), 12);
				});
			}

			c.mark("choir.pillar." + number, x(a, GREAT - 3.0), Y, z(a, GREAT - 3.0), out(a));
		}
	}

	/** Water in the channel, but only where it is held on every side: nowhere does it run out over the floor or the edge. */
	private static void channel(Canvas c) {
		java.util.Set<Long> cells = new java.util.HashSet<>();

		for (int x = 660; x <= 721; x++) {
			for (int z = 330; z <= 392; z++) {
				double r = Math.hypot(x + 0.5 - CX, z + 0.5 - CZ);

				if (r > 26.9 && r < 28.6 && c.isAir(x, Y, z) && !c.isAir(x, Y - 1, z)) {
					cells.add(cell(x, z));
				}
			}
		}

		boolean open = true;

		while (open) {
			open = cells.removeIf(at -> {
				int x = (int) (at >> 32);
				int z = (int) (long) at;
				return runs(c, cells, x + 1, z) || runs(c, cells, x - 1, z) || runs(c, cells, x, z + 1) || runs(c, cells, x, z - 1);
			});
		}

		cells.forEach(at -> c.water((int) (at >> 32), Y, (int) (long) at));
	}

	private static long cell(int x, int z) {
		return (long) x << 32 | z;
	}

	private static boolean runs(Canvas c, java.util.Set<Long> cells, int x, int z) {
		return c.isAir(x, Y, z) && !cells.contains(cell(x, z));
	}

	private static void inlay(Canvas c, String id, double up) {
		int p = TrenchProps.PATCH;

		for (int i = 0; i < 7; i++) {
			for (int j = 0; j < 7; j++) {
				double px = CX + (i - 3) * p;
				double pz = CZ + (j - 3) * p;

				if (Math.hypot(px - CX, pz - CZ) < 25.0) {
					c.prop(id, px, Y + up, pz, 0, i + j * 7);
				}
			}
		}
	}

	// --- The abyss -------------------------------------------------------------------------------------

	private static void platforms(Canvas c) {
		for (int i = 0; i < 4; i++) {
			double px = x(PLATES[i], PLATE);
			double pz = z(PLATES[i], PLATE);
			int seed = i;
			// A needle of rock with a round plate on it.
			Rock.mass(c, (int) px - 6, 2, (int) pz - 6, (int) px + 6, Y - 3, (int) pz + 6,
					(x, y, z) -> Math.hypot(x - px, z - pz) - 1.7 - Math.abs(y - 9.0) * 0.16 - Rock.rough(x, y, z) * 0.7);
			plate(c, px, pz, Y - 1, seed);
			c.overlay("choir.sunk." + (i + 1), () -> {
				c.cylinder(px, Y - 5, pz, 4.6, Y + 1, (x, y, z) -> c.isAir(x, y, z) || Math.hypot(x + 0.5 - CX, z + 0.5 - CZ) < 28.4 ? null : Blocks.AIR.defaultBlockState());
				plate(c, px, pz, Y - 4, seed);
			});
			c.mark("choir.plate." + (i + 1), px, Y, pz, in(PLATES[i]));
		}
	}

	private static void plate(Canvas c, double px, double pz, int y, int seed) {
		c.disc(px, y, pz, 3.9, (x, yy, z) -> {
			double r = Math.hypot(x + 0.5 - px, z + 0.5 - pz);
			return r > 3.2 && Noise.hash(x, seed, z, 96) < 0.25F ? null : r > 2.7 ? OsmaraBlocks.CHOIR_RELIEF.state() : r < 0.8 ? OsmaraBlocks.CHOIR_PILLAR.state() : FLOOR.at(x, yy, z);
		});
		c.disc(px, y - 1, pz, 2.9, MASONRY);
	}

	/**
	 * Before each great pillar the floor can rise: a round step and a plate on it, two blocks high, out of a wave's way. One sees where it
	 * will: the plate lies in a ring of old metal, its top level with the floor.
	 */
	private static void rises(Canvas c) {
		for (int i = 0; i < 5; i++) {
			double a = 162.0 - i * 72.0;
			double px = x(a, RISE);
			double pz = z(a, RISE);
			int seed = 20 + i;
			Canvas.Paint top = (x, y, z) -> {
				double r = Math.hypot(x + 0.5 - px, z + 0.5 - pz);
				return r < 0.8 ? OsmaraBlocks.CHOIR_PILLAR_LIT.state() : r > 1.9 && Noise.hash(x, seed, z, 96) < 0.4F ? OsmaraBlocks.CHOIR_SCRIPT.state() : FLOOR.at(x, Y + 1, z);
			};
			c.disc(px, Y - 1, pz, 3.7, (x, y, z) -> {
				double r = Math.hypot(x + 0.5 - px, z + 0.5 - pz);
				return r > 2.7 ? OsmaraBlocks.CHOIR_RELIEF.state() : r < 0.8 ? OsmaraBlocks.CHOIR_PILLAR.state() : top.at(x, y, z);
			});

			// (In four pieces that hang outside of what the plate takes up.)
			for (int q = 0; q < 4; q++) {
				c.prop("choir_socket", px + TrenchProps.socketX(q), Y, pz + TrenchProps.socketZ(q), 0, q);
			}

			c.overlay("choir.rise." + (i + 1), () -> {
				c.disc(px, Y, pz, 3.7, (x, y, z) -> Math.hypot(x + 0.5 - px, z + 0.5 - pz) > 2.7 ? OsmaraBlocks.CHOIR_RELIEF.state() : STONE);
				c.disc(px, Y + 1, pz, 2.7, top);
				Rock.glow(c, px, Y + 3, pz, 11);
			});
		}
	}

	private static void depth(Canvas c) {
		// Black water at the bottom, and a way up along the western cliff for who falls.
		for (int x = 655; x <= 724; x++) {
			for (int z = 372; z <= 426; z++) {
				for (int y = 3; y <= 5; y++) {
					if (c.isAir(x, y, z) || c.get(x, y, z).is(Blocks.SNOW)) {
						c.water(x, y, z);
					}
				}
			}
		}

		Rock.ledge(c, 1.6, 4, 9.0, (x, y, z) -> null, OsmaraBlocks.QUAY.slab(), 680, 6, 393, 672, 6.5, 396, 664, 9.5, 393, 660.5, 13, 386, 660, 17, 379.5, 665.5, 17, 377.0);
		c.overlay("choir.singer", () -> {
			// So that one sees who has come up behind the broken edge, and who stands in front of it.
			for (int y = 11; y <= 32; y += 7) {
				Rock.glow(c, 683.0, y, 392.6, 15);
				Rock.glow(c, 697.0, y, 392.6, 15);
				Rock.glow(c, 690.0, y + 3, 389.6, 15);
			}

			for (int y = 8; y <= 32; y += 8) {
				Rock.glow(c, 690.0, y, 402.4, 15);
			}

			Rock.glow(c, 693.0, 20, 371.6, 12);
			Rock.glow(c, 687.0, 20, 379.6, 12);
			Rock.glow(c, 685.6, 20, 389.6, 12);
			Rock.glow(c, 685.0, 17, 398.4, 15);
		});
		c.mark("choir.depth", 679.5, c.ground(679.5, 393.3, 10), 393.3, 180);
	}

	// --- Light and air ---------------------------------------------------------------------------------

	private static void air(Canvas c) {
		// Mist, thin as water, over the floor.
		int n = 0;

		for (double[] m : new double[][] {{0, 0}, {30, 10.5}, {95, 9}, {160, 12}, {222, 10}, {290, 11}, {345, 12}, {12, 22}, {60, 21}, {118, 22}, {170, 23}, {212, 21}, {262, 22}, {318, 21}}) {
			c.prop("mist", x(m[0], m[1]), Y + 0.16 + (n % 3) * 0.13, z(m[0], m[1]), n * 47, n++);
		}

		for (double[] m : new double[][] {{0, 38, 7}, {-30, 36, 7.4}, {30, 37, 7.2}, {-12, 49, 6.7}, {16, 51, 7.6}, {-50, 38, 7}, {48, 39, 6.8}}) {
			c.prop("mist", x(m[0], m[1]), m[2], z(m[0], m[1]), n * 31, 16 + n++);
			Rock.glow(c, x(m[0], m[1]), m[2] + 1, z(m[0], m[1]), 8);
		}

		// The light that falls through the crack, in leaves along it.
		for (int i = 0; i < 5; i++) {
			double along = -14 + i * 7;
			double px = 692.0 + along * 0.93 + Math.sin(along * 0.33) * -0.6;
			double pz = 353.0 - along * 0.36 - Math.sin(along * 0.33) * 1.6;

			for (int k = 0; k < 5; k++) {
				c.prop("light_shaft", px, Y + k * 7, pz, 21, k + 8 * i);
			}
		}

		for (int i = 0; i < 12; i++) {
			double a = i * 31;
			double r = 5 + i * 37 % 19;
			c.prop("motes", x(a, r), Y + 2 + i * 5 % 13, z(a, r), a > 180 ? 40 : 0, i);
		}

		// A faint shine of the stones themselves, so that one never stands in the dark: on the floor, behind the pillars along
		// the seats, on the gallery, under the vault. (In here no fog ever comes, so it may be brighter than out in the canyon.)
		for (int i = 0; i < 7; i++) {
			double a = i * 360.0 / 7.0;
			Rock.glow(c, x(a, 13.0), Y + 4, z(a, 13.0), 12);
			Rock.glow(c, x(a + 25, 15.0), Y + 27, z(a + 25, 15.0), 14);
			Rock.glow(c, x(a + 12, 30.0), Y + 21, z(a + 12, 30.0), 14);
		}

		for (int i = 0; i < 14; i++) {
			double a = (i + 0.5) * 360.0 / 14.0;
			Rock.glow(c, x(a, 22.0), Y + (i % 2 == 0 ? 4 : 12), z(a, 22.0), 12);
			Rock.glow(c, x(a, 33.5), Y + (i % 2 == 0 ? 8 : 14), z(a, 33.5), 14);

			if (between(a, 0.0) > 60.0) {
				Rock.glow(c, x(a, 39.6), HIGH + 4, z(a, 39.6), 13);
			}
		}

		// (The bank before the edge, where people stand and talk.)
		for (int a = -48; a <= 48; a += 16) {
			Rock.glow(c, x(a, a % 32 == 0 ? 19.5 : 27.0), Y + 5, z(a, a % 32 == 0 ? 19.5 : 27.0), 12);
		}

		// Over the abyss.
		for (double[] m : new double[][] {{0, 42, 12}, {-34, 44, 14}, {34, 44, 13}, {-16, 50, 20}, {18, 52, 19}, {0, 47, 28}, {-28, 38, 9}, {28, 38, 9}, {0, 54, 10}}) {
			Rock.glow(c, x(m[0], m[1]), m[2], z(m[0], m[1]), 14);
		}
	}

	private static void things(Canvas c) {
		// The stone he sits on: a drum of the broken pillar.
		c.disc(690.5, Y, 376.5, 1.4, (x, y, z) -> OsmaraBlocks.CHOIR.slab());
		c.mark("choir.stone", 690.5, Y, 378.3, 180);
		c.mark("choir.jorin", 690.5, Y, 374.0, 0);
		c.mark("choir.thorne", 694.5, Y, 357.5, 40);
		// (On the edge of the step, the feet over the one below.)
		c.mark("choir.thorne.seat", 705.72, Y + 0.5, 335.88, 0);
		c.disc(x(150, 31.2), Y + 2, z(150, 31.2), 1.0, (x, y, z) -> STONE);
		c.mark("choir.wenna", x(212, 30), Y + 1, z(212, 30), in(212));
		c.mark("choir.middle", CX, Y, CZ, 0);
		c.mark("choir.edge", x(-3, 25.6), Y + 1, z(-3, 25.6), 0);
		c.mark("choir.way", CX, Y + 1, 336.5, 0);
		c.mark("choir.gallery.west", x(270, 39), HIGH, z(270, 39), in(270));
		c.mark("choir.gallery.east", x(82, 39), HIGH, z(82, 39), in(82));
		c.mark("travel.choir", CX, HIGH, 323.5, 0);

		for (int side = -1; side <= 1; side += 2) {
			for (double r : new double[] {30.2, 35.6}) {
				double px = CX + side * 3.6;
				double pz = CZ - r;
				double y = c.ground(px, pz, 26);
				c.prop(r > 33 && side > 0 ? "bowl_dead" : "bowl_flame", px, y, pz, 0, side + 5);

				if (!(r > 33 && side > 0)) {
					Rock.glow(c, px, y + 2, pz, 8);
				}
			}
		}
	}

	private static void later(Canvas c) {
		c.overlay("choir.gate.lamps", () -> {
			// Lanterns before the gate and by the wall, left by whoever was there last.
			Building.lamp(c, "lantern", 679.4, 20.0, 307.6, 20.0F, 1);
			Building.lamp(c, "lantern", 690.4, 21.0, 303.4, 80.0F, 0);
			Rock.glow(c, 680.0, 22, 306.0, 13);
			Rock.glow(c, 688.0, 23, 306.4, 12);
			Rock.glow(c, 675.0, 23, 304.0, 13);
			Rock.glow(c, 668.0, 23, 306.0, 11);
			Rock.glow(c, 663.4, 23, 317.4, 13);
		});
		c.overlay("choir.lamps", () -> {
			// Somebody has put a lantern beside whoever sits there; and what light there is at the broken edge.
			Building.lamp(c, "lantern", 675.7, 17.0, 335.3, 20.0F, 1);
			Rock.glow(c, 675.6, 18, 336.2, 11);
			Rock.glow(c, 705.0, 18, 336.0, 8);
			Building.lamp(c, "lantern", 690.9, 16.0, 384.6, 70.0F, 0);
			Rock.glow(c, 690.0, 18, 385.4, 11);
			Rock.glow(c, 685.4, 18, 386.4, 11);
			Rock.glow(c, 683.4, 15, 391.4, 10);
			Rock.glow(c, 683.4, 18, 391.0, 9);
			Rock.glow(c, 688.0, 20, 382.0, 9);
		});
		c.overlay("choir.awake", () -> {
			inlay(c, "choir_inlay_lit", 0.03);
			c.fill(646, HIGH, 316, 736, HIGH + 8, 392, (x, y, z) -> c.get(x, y, z) == OsmaraBlocks.CHOIR_PILLAR.state() && Noise.hash(x, 0, z, 97) < 0.7F ? OsmaraBlocks.CHOIR_PILLAR_LIT.state()
					: OsmaraBlocks.cubeOf(c.get(x, y, z)) == OsmaraBlocks.CHOIR_STONE && Noise.hash(x, y, z, 98) < 0.10F ? OsmaraBlocks.CHOIR_SCRIPT.state() : null);

			for (int i = 0; i < 7; i++) {
				c.prop("motes_gold", x(i * 51.4, 12), Y + 3 + i % 3 * 4, z(i * 51.4, 12), i * 30, i);
				Rock.glow(c, x(i * 51.4, 8), Y + 2, z(i * 51.4, 8), 13);
				Rock.glow(c, x(i * 51.4, 36), HIGH + 3, z(i * 51.4, 36), 8);
			}
		});
		// A lamp on the floor before the drum, for somebody who has been waiting there.
		c.overlay("choir.lamp", () -> {
			com.phiro.sabercraft.planet.Building.lamp(c, "lantern", 691.8, Y, 379.3, 20);
			Rock.glow(c, 690.5, Y + 2, 379.5, 13);
		});
		c.overlay("choir.light", () -> {
			// The first water, in the channel round the ring and between the seats.
			channel(c);

			for (int i = 0; i < 5; i++) {
				double along = -14 + i * 7;
				double px = 692.0 + along * 0.93;
				double pz = 353.0 - along * 0.36 - Math.sin(along * 0.33) * 1.6;

				for (int k = 0; k < 5; k++) {
					c.prop("light_shaft_gold", px + 0.4, Y + k * 7 + 0.1, pz + 0.3, 21, k + 8 * i);
				}

				Rock.glow(c, px, Y + 1, pz, 14);
				Rock.glow(c, px, Y + 12, pz, 13);
				Rock.glow(c, px, Y + 24, pz, 13);
			}

			// (Daylight on the floor and up the steps.)
			for (int i = 0; i < 14; i++) {
				Rock.glow(c, x(i * 25.7 + 5, 17.5), Y + 3, z(i * 25.7 + 5, 17.5), 14);

				if (i % 2 == 0) {
					Rock.glow(c, x(i * 25.7 + 9, 10.5), Y + 4, z(i * 25.7 + 9, 10.5), 14);
					Rock.glow(c, x(i * 25.7 + 9, 31), Y + 7, z(i * 25.7 + 9, 31), 14);
				}
			}

			for (int i = 0; i < 6; i++) {
				Rock.glow(c, x(i * 60, 26), Y + 8, z(i * 60, 26), 14);
				c.prop("motes_gold", x(i * 60, 8), Y + 2 + i, z(i * 60, 8), i * 30, i + 8);
			}
		});
		// A wall that gives way: from the lift's foot straight onto the gallery.
		c.overlay("choir.wall.broken", () -> {
			smashed(c);
			// (The rock begins at 321: the lift's posts, its floor and the lamp before it are none.)
			Rock.passage(c, (x, y, z) -> z > 320, 2.8, 5.0, 0.8, 657, 21, 321, 661, 21, 327, 664.5, 21, 333);
			// (What broke open there still glows, and shows the way.)
			Rock.glows(c, 651, 20, 318, 669, 28, 335, 0.3F);
			Rock.glow(c, 657.6, 23, 321.4, 12);
			Rock.glow(c, 659.4, 23, 324.6, 13);
			Rock.glow(c, 662.6, 23, 329.6, 13);
		});
	}

	/** What stood before that wall when it gave way: the wagon of salt and the winch lie about in pieces. */
	private static void smashed(Canvas c) {
		for (OsmaraMap.Prop p : c.props()) {
			if (p.x() > 657 && p.x() < 662 && p.z() > 319 && p.z() < 323 && (p.type().id.equals("salt_wagon") || p.type().id.equals("winch"))) {
				c.unhang(BlockPos.of(p.cell()), prop -> prop == p);
			}
		}

		for (int x = 656; x <= 663; x++) {
			for (int z = 319; z <= 323; z++) {
				for (int y = Descent.FOOT; y <= Descent.FOOT + 3; y++) {
					if (c.get(x, y, z).is(Blocks.BARRIER)) {
						c.air(x, y, z);
					}
				}
			}
		}

		// (At the sides: the way through is open.)
		c.prop("salt_heap", 659.2, Descent.FOOT, 319.9, 30, 0);
		c.prop("scrap_heap", 654.6, Descent.FOOT, 319.8, 70, 3);
	}

	static void build(Canvas c) {
		rings(c);
		gallery(c);
		gate(c);
		balcony(c);
		platforms(c);
		depth(c);
		pillars(c);
		rises(c);

		// (Nothing may hang on the cells where people stand.)
		for (double[] at : new double[][] {{CX, CZ}, {690.5, 374.0}, {x(4.5 * 360.0 / TrenchProps.SINGERS, 21.0), z(4.5 * 360.0 / TrenchProps.SINGERS, 21.0)},
				{x(16.5 * 360.0 / TrenchProps.SINGERS, 21.0), z(16.5 * 360.0 / TrenchProps.SINGERS, 21.0)}}) {
			c.fill((int) at[0], Y, (int) at[1], (int) at[0], Y + 1, (int) at[1], Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 0));
		}

		inlay(c, "choir_inlay", 0.015);
		things(c);
		air(c);
		later(c);
		c.zone("area.choir", 640, 0, 314, 742, 46, 430, false);
		c.zone("in.choir", 648, 2, 317, 735, 50, 424, true);
	}
}
