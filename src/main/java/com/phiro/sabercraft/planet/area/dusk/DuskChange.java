package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.LOW;
import static com.phiro.sabercraft.planet.area.dusk.Plans.TOP;
import static com.phiro.sabercraft.planet.area.dusk.Plans.UPPER;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.fort.Lamps;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: the station's doors and what changes there (overlays). The doors 1 to {@link #DOORS} are shut as it is built; {@code dusk.door.N} opens one:
 * 1 the gate, 2 the staff entrance, 3 the great hall from the south, 4 the hall from the north, 5 the reactor (both sides), 6 the cells, 7 the ward,
 * 8 the quiet room, 9 the archive, 10 the observation room, 11 to 13 the three cells, 14 the hangar's way in (both storeys),
 * 15 the back tunnel.
 */
final class DuskChange {
	static final int DOORS = 15;

	private DuskChange() {
	}

	/** Cuts out or fills the door {@code n}. */
	private static void door(Canvas c, int n, Paint leaf) {
		int y = GROUND;

		switch (n) {
			case 1 -> c.fill(666, y, 106, 669, y + 3, 106, leaf);
			case 2 -> c.fill(709, y, 38, 709, y + 2, 40, leaf);
			case 3 -> DuskCore.portal(c, 90.0, 15.6, 16.9, 3.2, y, leaf);
			case 4 -> DuskCore.portal(c, 270.0, 15.6, 16.9, 2.4, y, leaf);
			case 5 -> {
				Soft.way(c, X, Z, 60.0, 18.4, 19.9, 1.6, LOW, LOW + 2, leaf);
				Soft.way(c, X, Z, 215.0, 18.4, 19.9, 1.6, LOW, LOW + 2, leaf);
			}
			case 6 -> c.fill(643, LOW, 64, 643, LOW + 2, 67, leaf);
			case 7 -> c.fill(636, y, 64, 636, y + 3, 67, leaf);
			case 8 -> c.fill(629, y, 87, 630, y + 2, 87, leaf);
			case 9 -> c.fill(654, y, 25, 654, y + 2, 27, leaf);
			case 10 -> Soft.way(c, X, Z, 47.6, 12.4, 13.7, 1.6, TOP, TOP + 2, leaf);
			case 11, 12, 13 -> c.fill(636, LOW, 61 + (n - 11) * 5, 636, LOW + 2, 62 + (n - 11) * 5, leaf);
			case 14 -> {
				c.fill(696, y, 63, 696, y + 2, 68, leaf);
				c.fill(696, UPPER, 63, 696, UPPER + 2, 68, leaf);
			}
			case 15 -> c.fill(714, LOW, 93, 714, LOW + 2, 95, leaf);
			default -> throw new IllegalArgumentException("No such door: " + n);
		}
	}

	/** Only empty cells. */
	private static Paint into(Canvas c, Paint paint) {
		return (x, y, z) -> c.open(x, y, z) ? paint.at(x, y, z) : null;
	}

	/** Shuts them all, each in the look of its place. */
	static void shut(Canvas c) {
		for (int n = 1; n <= DOORS; n++) {
			int foot = switch (n) {
				case 5, 6, 11, 12, 13, 15 -> LOW;
				case 10 -> TOP;
				default -> GROUND;
			};
			boolean dark = n >= 3 && n <= 5;
			boolean glass = n >= 11 && n <= 13;
			boolean two = n == 14;
			boolean gate = n == 1;
			door(c, n, into(c, (x, y, z) -> {
				int up = y >= UPPER && two ? y - UPPER : y - foot;
				return dark ? (up % 3 == 1 ? OsmaraBlocks.IMP_STRIP : up == 0 ? OsmaraBlocks.IMP_HAZARD : OsmaraBlocks.IMP_PANEL_DARK).state() : glass ? Blocks.STAINED_GLASS.lightBlue().defaultBlockState()
						: gate && up == 3 ? OsmaraBlocks.IMP_STRIP.state() : up == 1 ? OsmaraBlocks.WARD_TILE_STRIPE.state() : up == 0 ? OsmaraBlocks.IMP_PANEL.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
			}));
		}
	}

	static void build(Canvas c, Lamps lamps) {
		for (int n = 1; n <= DOORS; n++) {
			int door = n;
			c.overlay("dusk.door." + n, () -> door(c, door, Soft.AIR));
		}

		c.overlay("dusk.alarm", () -> {
			lamps.ring();
			lamps.redden("dusk_ceiling", "dusk_sconce");
		});
		c.overlay("dusk.dark", () -> lamps.out(0.86, 2));
		ways(c);
		hall(c);
		reactor(c);
		c.overlay("dusk.sealed", () -> seal(c));
		// The door to her shuttle; the middle of the glass floor slid aside, over the hall and the reactor.
		c.overlay("dusk.deck.north", () -> DuskHeart.deckDoor(c, Soft.AIR));
		c.overlay("dusk.hatch", () -> Soft.fill(c, Soft.Plan.circle(X, Z, 1.9), TOP - 1, TOP - 1, Blocks.AIR));
		c.overlay("dusk.core.gone", () -> Lamps.remove(c, X, TOP, Z - 7.4, 0));
	}

	// --- Ways in -------------------------------------------------------------------------------------

	private static void ways(Canvas c) {
		// The weak wall: broken inward, its stones on the laundry's floor.
		c.overlay("dusk.wall.broken", () -> {
			for (int x = 609; x <= 610; x++) {
				for (int z = 48; z <= 52; z++) {
					for (int y = LOW; y <= LOW + 3; y++) {
						double off = Math.hypot((z - 50) / 1.9, (y - LOW - 0.6) / 2.6);

						if (off < 1.0 + c.random(x, y, z, 77) * 0.35) {
							c.air(x, y, z);
						}
					}
				}
			}

			// (The loudspeaker that hung there.)
			Lamps.remove(c, 611.5, 133.6, 49.4, 0);
			c.prop("rubble_big", 612.8, LOW, 51.6, 40.0F, 1);
			c.prop("rubble", 612.4, LOW, 49.0, 0.0F, 0);
			c.prop("rubble", 607.4, LOW, 52.0, 80.0F, 1);
		});
		// A rope ladder from the gallery's window, which stands open now.
		c.overlay("dusk.rope", () -> {
			c.clear(654, UPPER, 97, 655, UPPER + 2, 98);
			Building.ladder(c, 653, GROUND, 97, Direction.WEST, UPPER + 1);
			c.prop("dusk_rope_ladder", 653.3, GROUND + 0.1, 97.5, 90.0F);
			c.prop("dusk_rope_ladder", 653.3, GROUND + 4.1, 97.5, 90.0F);
		});
		c.overlay("open.dusk.vent", () -> c.clear(645, GROUND + 1, 102, 646, GROUND + 2, 102));
		c.overlay("open.dusk.grate", () -> c.fill(666, LOW, 112, 669, LOW + 2, 112, Blocks.AIR));
	}

	// --- The great hall ------------------------------------------------------------------------------

	private static void hall(Canvas c) {
		for (int i = 0; i < 4; i++) {
			double angle = DuskHeart.ANCHORS[i];
			c.overlay("dusk.anchor." + (i + 1) + ".cut", () -> {
				double x = Plans.x(angle, DuskHeart.ANCHOR);
				double z = Plans.z(angle, DuskHeart.ANCHOR);
				Lamps.remove(c, x, GROUND, z, 0);
				Lamps.remove(c, x, GROUND + 8.0, z, 0);
				c.prop("dusk_anchor_cut", x, GROUND, z, Soft.yaw(angle + 180.0));

				for (double a : new double[] {angle - 11.25, angle + 11.25}) {
					double rx = Plans.x(a, DuskHeart.RAIL);
					double rz = Plans.z(a, DuskHeart.RAIL);
					Lamps.remove(c, rx, DuskHeart.RAIL_UP, rz, 0);
					c.prop("dusk_rail_cut", rx, DuskHeart.RAIL_UP, rz, Soft.yaw(a + (a < angle ? 0.0 : 180.0)));
				}
			});
		}

		c.overlay("dusk.warden.cage", () -> {
			DuskHeart.cageGone(c);
			DuskHeart.cage(c, GROUND, 0);
			Building.light(c, X, GROUND + 5, Z, 13);
		});
		// It is on its way, up or down.
		c.overlay("dusk.warden.lift", () -> DuskHeart.cageGone(c));
	}

	private static void reactor(Canvas c) {
		// Its column: only the frame (what burns in it moves, see the client's ReactorHeart), or dead for good.
		c.overlay("dusk.core.bare", () -> column(c, 1));
		c.overlay("dusk.core.dead", () -> column(c, 2));

		for (int i = 0; i < 5; i++) {
			double angle = DuskHeart.NODES[i];
			c.overlay("dusk.node." + (i + 1) + ".off", () -> {
				double x = Plans.x(angle, DuskHeart.NODE);
				double z = Plans.z(angle, DuskHeart.NODE);
				Lamps.remove(c, x, LOW, z, 0);
				c.prop("dusk_node_off", x, LOW, z, Soft.yaw(angle + 180.0));
				c.air((int) Math.floor(Plans.x(angle, DuskHeart.NODE - 1.4)), LOW + 2, (int) Math.floor(Plans.z(angle, DuskHeart.NODE - 1.4)));
			});
		}
	}

	private static void column(Canvas c, int variant) {
		for (int part = 0; part < 2; part++) {
			Lamps.remove(c, X, 120 + part * 8, Z, 0);
			c.prop("dusk_core_column", X, 120 + part * 8, Z, part * 24.0F, variant);
		}
	}

	// --- Shut for good -------------------------------------------------------------------------------

	private static void seal(Canvas c) {
		Paint bar = (x, y, z) -> (Math.floorMod(y, 3) == 0 ? OsmaraBlocks.IMP_HAZARD : OsmaraBlocks.IMP_PANEL_DARK).state();
		// Armour before every way out, and before the glass of the lobby and the ward.
		c.fill(666, GROUND, 107, 669, GROUND + 3, 107, bar);
		c.fill(710, GROUND, 38, 710, GROUND + 2, 40, bar);
		c.fill(704, GROUND, 87, 720, GROUND + 6, 87, bar);
		c.fill(609, LOW, 48, 609, LOW + 3, 52, bar);
		c.fill(715, LOW, 93, 715, LOW + 2, 95, bar);
		c.fill(666, LOW, 111, 669, LOW + 2, 111, bar);
		c.fill(645, GROUND + 1, 103, 646, GROUND + 2, 103, bar);
		c.fill(654, UPPER, 97, 654, UPPER + 2, 98, bar);
		Soft.each(Plans.LOBBY.grow(2.05), (x, z, d) -> {
			double in = Plans.LOBBY.cell(x, z);

			if (in >= 1.0 && z > 96) {
				for (int y = GROUND; y <= 150; y++) {
					if (c.isAir(x, y, z)) {
						c.set(x, y, z, bar.at(x, y, z));
					}
				}
			}
		});
		c.fill(616, GROUND + 1, 50, 616, GROUND + 4, 82, into(c, bar));
	}
}
