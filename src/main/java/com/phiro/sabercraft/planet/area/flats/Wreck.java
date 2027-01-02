package com.phiro.sabercraft.planet.area.flats;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.flats.Ship.Part;

import static com.phiro.sabercraft.planet.area.flats.Ship.BAY0;
import static com.phiro.sabercraft.planet.area.flats.Ship.BOW;
import static com.phiro.sabercraft.planet.area.flats.Ship.MAIN;
import static com.phiro.sabercraft.planet.area.flats.Ship.STERN;
import static com.phiro.sabercraft.planet.area.flats.Ship.UPPER;

/**
 * Phase 34: the great wreck: the pieces of its smooth skin, floors and walls the client draws ({@code WreckModels}), and the ramp, stairs and ladder one goes up
 * by. What is solid of it: {@link WreckBody}. What stands in the rooms: {@link WreckRooms}.
 */
final class Wreck {
	/** The feet on the salt. */
	static final int GROUND = 52;

	private Wreck() {
	}

	static void build(Canvas c) {
		WreckBody.build(c);
		panels(c);
		nave(c);
		skin(c);
		ramp(c);
		stairs(c);
		ladder(c);
	}

	/** Floors, bulkheads, lining, the salt on the floors: their props. (What one stands on and bumps into: {@link WreckBody}.) */
	private static void panels(Canvas c) {
		for (int i = 0; i < Decks.PANELS.size(); i++) {
			Vec3 foot = Decks.foot(Decks.PANELS.get(i));

			if (!c.prop("wreck_panel", foot.x, foot.y, foot.z, 0, i)) {
				com.phiro.sabercraft.SaberCraft.LOGGER.warn("Wreck: no room for panel {} at {}", Decks.PANELS.get(i), foot);
			}
		}
	}

	// --- What one goes up by -----------------------------------------------------------------------

	/** Fills a column with steps: solid below a height in half blocks. */
	private static void step(Canvas c, int x, int z, double feet, int from, Canvas.Paint under, boolean slab) {
		int f = (int) Math.floor(feet);

		for (int y = f + (feet - f > 0.25 ? 1 : 0); y < f + 4; y++) {
			if (!c.isAir(x, y, z)) {
				c.air(x, y, z);
			}
		}

		for (int y = from; y < f; y++) {
			c.set(x, y, z, under.at(x, y, z));
		}

		if (feet - f > 0.25) {
			c.set(x, f, z, slab ? OsmaraBlocks.STEEL.slab() : OsmaraBlocks.layer(4));
		}
	}

	/** The passengers' ramp on the north side: it was let down, properly. Half a block a step, from the salt to the threshold. */
	private static void ramp(Canvas c) {
		Vec3 sill = BOW.at((Ship.DOOR0 + Ship.DOOR1) / 2.0, -Ship.wide((Ship.DOOR0 + Ship.DOOR1) / 2.0, MAIN), MAIN);
		int x0 = (int) Math.round(BOW.at(Ship.DOOR0, 0.0, MAIN).x);
		int z0 = (int) Math.floor(sill.z);
		double top = Math.floor(sill.y * 2.0) / 2.0;

		for (int k = 0; top - k * 0.5 > GROUND; k++) {
			for (int x = x0; x < x0 + 3; x++) {
				double feet = top - k * 0.5;
				step(c, x, z0 - k, feet, GROUND - 1, Canvas.mix(1, OsmaraBlocks.HULL_GREY), true);
			}
		}
	}

	/** In the hold, along its front wall: from the salt up to the walk at the port side, half a block a step. */
	private static void stairs(Canvas c) {
		int x0 = (int) Math.ceil(STERN.at(BAY0 + Decks.WALL, 0.0, 0.0).x);
		double top = STERN.height(x0 + 1.0, STERN.at(BAY0, -4.0, 0.0).z, MAIN);
		int z0 = (int) Math.floor(STERN.at(BAY0, -3.9, MAIN).z);
		double feet = Math.floor(top * 2.0) / 2.0;

		for (int k = 0; feet - k * 0.5 > GROUND; k++) {
			for (int x = x0; x < x0 + 2; x++) {
				step(c, x, z0 + k, feet - k * 0.5, GROUND - 1, Canvas.mix(1, OsmaraBlocks.HULL_GREY), true);
			}
		}
	}

	/** At the back of the great cabin's rear wall, where the ship is torn: up to the walk under the roof. */
	private static void ladder(Canvas c) {
		Vec3 low = BOW.at(Decks.AFT + 0.55, Decks.LADDER, MAIN);
		int x = (int) Math.floor(low.x);
		int z = (int) Math.floor(low.z);
		int to = (int) Math.floor(BOW.height(x - 0.3, z + 0.5, UPPER));

		for (int y = (int) Math.floor(low.y) + 1; y <= to; y++) {
			c.set(x, y, z, OsmaraBlocks.CLIMB.full());
		}
	}

	// --- The open frames ---------------------------------------------------------------------------

	private static void nave(Canvas c) {
		for (int i = 0; i < Ship.FRAMES; i++) {
			// Its pieces hang on cells inside of it.
			for (int piece = 0; piece < Ship.FRAME_PIECES; piece++) {
				Vec3 foot = Ship.frameFoot(i, piece);
				c.prop("wreck_frame", foot.x, foot.y, foot.z, 0, i * 16 + piece);
			}
		}

		// What is left of the plates and the long bars between the frames.
		for (int bay = 0; bay < Ship.FRAMES - 1; bay++) {
			for (int side = -1; side <= 1; side += 2) {
				for (int k = 0; k < 3; k++) {
					Vec3 foot = Ship.bayFoot(bay, side, k);
					c.prop("wreck_bay", foot.x, foot.y, foot.z, 0, bay * 8 + k * 2 + (side > 0 ? 1 : 0));
				}
			}
		}
	}

	/** The smooth skin of the closed parts, in pieces. */
	private static void skin(Canvas c) {
		for (Part p : new Part[] {BOW, STERN}) {
			for (int piece = 0; piece < Ship.pieces(p); piece++) {
				Vec3 foot = Ship.pieceFoot(p, piece);

				if (foot != null) {
					c.prop("wreck_skin", foot.x, foot.y, foot.z, 0, piece * 4 + p.index);
				}
			}
		}
	}
}
