package com.phiro.sabercraft.client.interior;

import static com.phiro.sabercraft.interior.DestroyerInterior.*;

import org.joml.Vector3f;

import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.Skin.Surface;
import com.phiro.sabercraft.client.interior.tiles.ImperiumTiles;

/**
 * Phase 34: what hangs on the star destroyer's walls and ceilings and is painted on its decks: signs
 * over the doors, duty screens, cabinets, pipes and ducts, lanes and bay numbers in the hangar, its
 * upper walkway and crane, the laboratory's shelves, the numbers over the cells; the lamps' beams in
 * the air and their reflection in the polished floors. All of it is flat on a wall, or over one's
 * head: nobody bumps into it, it hides nobody and covers no way.
 */
final class DestroyerFittings {
	/** The words of the signs, German and English. */
	static final String[][] WORDS = {{"HANGAR", "HANGAR"}, {"SEKTION 4", "SECTION 4"}, {"FLUGKONTROLLE", "FLIGHT CONTROL"}, {"WAFFEN", "ARMORY"}, {"ZELLEN", "CELLS"},
			{"REAKTOR", "REACTOR"}, {"LIFT", "LIFT"}, {"LABOR", "LAB"}, {"SCHLEUSE", "AIRLOCK"}, {"KEIN ZUTRITT", "NO ENTRY"}, {"1", "1"}, {"2", "2"}, {"3", "3"}};
	private static final int COOL = 0xFFB8D4FF;
	private static final int AMBER = 0xFFFFC26A;
	private static final int RED = 0xFFFF6048;
	private static final float H = HANGAR + 1;
	private static final float R = REACTOR_BOTTOM;
	/** How far a thing on a wall stands off it. */
	private static final float OFF = 0.006F;

	private DestroyerFittings() {
	}

	static void build(MeshBuilder b) {
		b.layer(Layer.SOLID).worldLight().white().anim(0).twoSided(false);
		signs(b);
		corridor(b);
		hangar(b);
		control(b);
		armory(b);
		cells(b);
		lab(b);
		works(b);
		nest(b);
		b.layer(Layer.SOLID).worldLight().white().anim(0).twoSided(false);
	}

	// --- Light on the floor and in the air -------------------------------------------------------------

	/** The band of light of a wall, mirrored in the polished floor before it. */
	static void sheen(MeshBuilder b, Surface s, VirtualPlot plot) {
		int colour = Mesh.scale(DestroyerLook.of(s).strip, 0.2F, false) | 0xFF000000;

		for (Direction side : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
			if (!plot.solid(s.x() + side.getStepX(), s.y() + 2, s.z() + side.getStepZ())) {
				continue;
			}

			b.layer(Layer.LIGHT).fullBright().colour(colour).fit(ImperiumTiles.SHEEN);
			float y = s.y() + Skin.EPS * (side.getAxis() == Direction.Axis.X ? 3 : 4);

			switch (side) {
				case NORTH -> b.rect(s.x(), y, s.z(), 1, 0, 0, 0, 0, 1);
				case SOUTH -> b.rect(s.x() + 1, y, s.z() + 1, -1, 0, 0, 0, 0, -1);
				case WEST -> b.rect(s.x(), y, s.z() + 1, 0, 0, -1, 1, 0, 0);
				default -> b.rect(s.x() + 1, y, s.z(), 0, 0, 1, -1, 0, 0);
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The beam of a lamp in a ceiling, faint in the ship's air. */
	static void beam(MeshBuilder b, Surface s) {
		boolean hall = s.in("hangar");
		float wide = hall ? 2.6F : 1.5F;
		float tall = Math.min(hall ? 9.0F : 2.6F, s.height() + 0.9F);
		// (A little beside the middle: the frames of the doors stand just there.)
		float x = s.x() + 0.53F;
		float y = s.y() + 1 - Skin.EPS * 3;
		float z = s.z() + 0.53F;
		int colour = Mesh.scale(DestroyerLook.lampColour(s), hall ? 0.1F : 0.13F, false) | 0xFF000000;
		b.layer(Layer.LIGHT).fullBright().colour(colour).fit(ImperiumTiles.BEAM).twoSided(true);
		b.rect(x - wide * 0.5F, y, z, wide, 0, 0, 0, -tall, 0);
		b.rect(x, y, z - wide * 0.5F, 0, 0, wide, 0, -tall, 0);
		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	// --- Things on walls ---------------------------------------------------------------------------------

	/** The pen at a wall: x to the right as one looks at it, y up, z out into the room; (at, y) is the middle of its foot. */
	private static MeshBuilder on(MeshBuilder b, Direction wall, float plane, float at, float y) {
		b.push();

		return switch (wall) {
			case NORTH -> b.translate(at, y, plane);
			case SOUTH -> b.translate(at, y, plane).rotateY(180.0F);
			case WEST -> b.translate(plane, y, at).rotateY(90.0F);
			default -> b.translate(plane, y, at).rotateY(-90.0F);
		};
	}

	/** A flat thing on a wall: its sides of steel, its face a tile. */
	private static void panel(MeshBuilder b, float wide, float tall, float deep, int tile) {
		b.layer(Layer.SOLID).worldLight().tile(ImperiumTiles.FRAME, 1.0F);
		b.box(-wide * 0.5F, 0, OFF, wide * 0.5F, tall, deep, MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.UP | MeshBuilder.DOWN);
		b.fit(tile).rect(-wide * 0.5F, tall, deep, wide, 0, 0, 0, -tall, 0);
	}

	/** A duty screen in its frame. */
	private static void screen(MeshBuilder b, Direction wall, float plane, float at, float y, float wide, float tall, int tile) {
		on(b, wall, plane, at, y);
		panel(b, wide, tall, 0.07F, InteriorAtlas.IMP_BLACK);
		b.layer(Layer.GLOW).fullBright().anim(InteriorScene.ANIM_SCREEN).fit(tile);
		b.rect(-wide * 0.5F + 0.05F, tall - 0.05F, 0.075F, wide - 0.1F, 0, 0, 0, -tall + 0.1F, 0);
		b.layer(Layer.SOLID).worldLight().white().anim(0).pop();
	}

	private static void cabinet(MeshBuilder b, Direction wall, float plane, float at, float y, float wide, float tall, float deep, int tile) {
		on(b, wall, plane, at, y);
		panel(b, wide, tall, deep, tile);
		b.pop();
	}

	/** A sign: lit letters on a dark plate. */
	private static void sign(MeshBuilder b, Direction wall, float plane, float at, float y, int word, int colour, float size) {
		Vector3f out = new Vector3f(-wall.getStepX(), 0, -wall.getStepZ());
		Vector3f right = new Vector3f(-wall.getStepZ(), 0, wall.getStepX());
		Vector3f middle = wall.getAxis() == Direction.Axis.Z ? new Vector3f(at, y, plane) : new Vector3f(plane, y, at);
		FalconSigns.plate(b, middle.add(new Vector3f(out).mul(0.02F)), right, out, FalconSigns.word(WORDS[word]), colour, size);
	}

	/** Painted on a wall through a stencil. */
	private static void stencil(MeshBuilder b, Direction wall, float plane, float at, float y, float wide, float tall, int tile, float u0, float v0, float u1, float v1, int colour) {
		on(b, wall, plane, at, y);
		b.layer(Layer.SOLID).worldLight().colour(colour).fit(tile, u0, v0, u1, v1);
		// (Clear of the faint glow some walls carry two steps before them.)
		b.rect(-wide * 0.5F, tall, OFF + 0.010F, wide, 0, 0, 0, -tall, 0);
		b.white().pop();
	}

	/** A lamp in a cage on a wall. */
	private static void bulkhead(MeshBuilder b, Direction wall, float plane, float at, float y, int colour) {
		on(b, wall, plane, at, y);
		b.layer(Layer.SOLID).worldLight().tile(ImperiumTiles.FRAME, 1.0F);
		b.box(-0.2F, 0.0F, OFF, 0.2F, 0.22F, 0.05F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
		b.layer(Layer.GLOW).fullBright().colour(colour).fit(InteriorAtlas.WHITE);
		b.box(-0.15F, 0.04F, 0.051F, 0.15F, 0.18F, 0.11F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
		b.layer(Layer.SOLID).worldLight().white().tile(ImperiumTiles.FRAME, 1.0F);

		for (float x : new float[] {-0.1F, 0.0F, 0.1F}) {
			b.box(x - 0.012F, 0.0F, 0.05F, x + 0.012F, 0.22F, 0.13F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
		}

		b.pop();
	}

	/** A thing of the second chapter's rooms, set down here; its own middle on the floor or the back of its block at a wall. */
	static void thing(MeshBuilder b, String id, int variant, float x, float y, float z, float yaw, float scale) {
		com.phiro.sabercraft.client.planet.PropModels.Model model = com.phiro.sabercraft.client.planet.PropModels.of(id);

		if (model == null) {
			throw new IllegalArgumentException("No model for " + id);
		}

		b.layer(Layer.SOLID).worldLight().white().anim(0).twoSided(false);
		b.push().translate(x, y, z).rotateY(yaw).scale(scale, scale, scale);
		model.draw(b, variant);
		b.pop();
		b.layer(Layer.SOLID).worldLight().white().anim(0).twoSided(false);
	}

	/** The same on a wall: (at, y) the middle of its foot. */
	static void hung(MeshBuilder b, String id, int variant, Direction wall, float plane, float at, float y, float scale) {
		// (Such things lean their back against the edge of their block, half a block behind their middle.)
		float off = 0.5F * scale + OFF;

		switch (wall) {
			case NORTH -> thing(b, id, variant, at, y, plane + off, 0.0F, scale);
			case SOUTH -> thing(b, id, variant, at, y, plane - off, 180.0F, scale);
			case WEST -> thing(b, id, variant, plane + off, y, at, 90.0F, scale);
			default -> thing(b, id, variant, plane - off, y, at, -90.0F, scale);
		}
	}

	/** Kestrel's nest: what somebody brings into a store room who has lived in it for weeks. */
	private static void nest(MeshBuilder b) {
		float south = (float) HIDDEN.maxZ;
		float north = (float) HIDDEN.minZ;
		float west = (float) HIDDEN.minX;
		hung(b, "photos", 2, Direction.WEST, west, -3.4F, H + 1.2F, 0.8F);
		hung(b, "notices", 1, Direction.SOUTH, south, 18.0F, H + 1.35F, 0.8F);
		hung(b, "tool_rack", 0, Direction.SOUTH, south, 20.6F, H + 1.05F, 0.8F);
		thing(b, "cups", 1, 22.5F, H + 1.0F, -4.45F, 40.0F, 0.75F);
		thing(b, "radio", 0, 21.5F, H + 2.0F, -5.6F, -30.0F, 0.7F);
		thing(b, "lamp_table", 0, 18.72F, H + 0.84F, -1.28F, 0.0F, 0.6F);
		// A blanket over the foot of the cot.
		thing(b, "found_blanket", 0, 15.6F, H + 0.455F, -5.5F, 90.0F, 1.0F);
	}

	// --- Signs ---------------------------------------------------------------------------------------------

	private static void signs(MeshBuilder b) {
		// The corridor between the hangar and the lift.
		sign(b, Direction.NORTH, HANGAR_Z1 + 1, CX + 0.5F, H + 4.55F, 0, COOL, 0.055F);
		sign(b, Direction.SOUTH, HANGAR_Z1, CX + 0.5F, H + 4.75F, 1, COOL, 0.075F);
		sign(b, Direction.EAST, CX + 4, -12.5F, H + 3.62F, 3, AMBER, 0.045F);
		sign(b, Direction.EAST, CX + 4, LOBBY_Z0 + 1.5F, H + 3.62F, 5, COOL, 0.05F);
		sign(b, Direction.WEST, CX - 3, DETENTION_DOOR_Z0 + 1.0F, H + 3.72F, 4, RED, 0.04F);
		sign(b, Direction.SOUTH, LIFT_Z0 - 0.1F, CX + 0.5F, H + 4.62F, 6, COOL, 0.05F);
		// The flight control room's door, from both sides.
		sign(b, Direction.WEST, HANGAR_X0 + 1, -38.5F, H + 3.75F, 2, COOL, 0.05F);
		sign(b, Direction.EAST, HANGAR_X0, -38.5F, H + 3.75F, 0, COOL, 0.05F);
		// The airlock.
		sign(b, Direction.SOUTH, (float) AIRLOCK.minZ - 1, 6.5F, H + 2.62F, 8, AMBER, 0.035F);
	}

	// --- The rooms --------------------------------------------------------------------------------------------

	private static void corridor(MeshBuilder b) {
		float west = CX - 3;
		float east = CX + 4;
		// Duty screens between the frames, clear of the tall lamps (see DestroyerLook.slots).
		screen(b, Direction.WEST, west, -9.0F, H + 1.2F, 1.1F, 0.72F, ImperiumTiles.WALL_SCREEN);
		screen(b, Direction.EAST, east, -3.0F, H + 1.2F, 1.1F, 0.72F, ImperiumTiles.WALL_SCREEN);
		screen(b, Direction.EAST, east, 4.6F, H + 1.2F, 1.1F, 0.72F, InteriorAtlas.IMP_SCREEN_TACTICAL_GLOW);
		// Stencils of the section on the wainscot.
		stencil(b, Direction.WEST, west, -13.4F, H + 1.15F, 0.9F, 0.9F, ImperiumTiles.NUMBER, 0.0F, 0.0F, 0.5F, 0.5F, 0xFF3A4250);
		// A duct under the ceiling's middle, joints every three blocks. (Beside the lamps.)
		b.tile(ImperiumTiles.FRAME, 1.0F);
		float y = HANGAR + 5.7F;
		b.box(CX - 1.6F, y, HANGAR_Z1 + 1.0F, CX - 1.0F, y + 0.3F, LOBBY_Z1 + 1, MeshBuilder.DOWN | MeshBuilder.EAST | MeshBuilder.WEST);
		b.box(CX + 2.0F, y, HANGAR_Z1 + 1.0F, CX + 2.6F, y + 0.3F, LOBBY_Z1 + 1, MeshBuilder.DOWN | MeshBuilder.EAST | MeshBuilder.WEST);
	}

	private static void hangar(MeshBuilder b) {
		float x0 = HANGAR_X0 + 1;
		float x1 = HANGAR_X1;
		float z0 = HANGAR_Z0 + 1;
		float z1 = HANGAR_Z1;
		float y = H + Skin.EPS * 6;
		// Lanes on the deck: round the opening in the floor, from the corridor's door to it, to the flight control room.
		b.layer(Layer.SOLID).worldLight();
		lane(b, FIELD_X0 - 3, FIELD_Z0 - 3, FIELD_X1 + 4, FIELD_Z0 - 3, y);
		lane(b, FIELD_X0 - 3, FIELD_Z1 + 4, FIELD_X1 + 4, FIELD_Z1 + 4, y);
		lane(b, FIELD_X0 - 3, FIELD_Z0 - 2, FIELD_X0 - 3, FIELD_Z1 + 4, y);
		lane(b, FIELD_X1 + 4, FIELD_Z0 - 2, FIELD_X1 + 4, FIELD_Z1 + 4, y);

		for (float x : new float[] {CX - 3, CX + 4}) {
			lane(b, x, -24, x, z1, y);
		}

		for (int z : new int[] {-42, -36}) {
			lane(b, x0, z, FIELD_X0 - 3, z, y);
		}

		// The fighters' bays: their numbers on the deck under the racks and on the walls.
		int bay = 0;

		for (int z : DestroyerRooms.tieZ()) {
			float u = (bay & 1) * 0.5F;
			float v = (bay >> 1 & 1) * 0.5F;
			b.colour(0xFFC8A448).fit(ImperiumTiles.NUMBER, u, v, u + 0.5F, v + 0.5F);

			for (int x : DestroyerRooms.TIE_X) {
				b.rect(x - 0.7F, y + 0.002F, z - 0.7F, 2.4F, 0, 0, 0, 0, 2.4F);
			}

			b.white();
			stencil(b, Direction.EAST, x1, z + 0.5F, H + 6.2F, 2.6F, 2.6F, ImperiumTiles.NUMBER, u, v, u + 0.5F, v + 0.5F, 0xFF48505E);

			if (z < -60 || z > -33) {
				stencil(b, Direction.WEST, x0, z + 0.5F, H + 6.2F, 2.6F, 2.6F, ImperiumTiles.NUMBER, u, v, u + 0.5F, v + 0.5F, 0xFF48505E);
			}

			bay++;
		}

		// The upper walkway along both walls: brackets, grating, a rail, lamps under it.
		float deck = H + 9.0F;

		for (int side = 0; side < 2; side++) {
			float wall = side == 0 ? x0 : x1;
			float in = side == 0 ? 1.0F : -1.0F;
			float edge = wall + in * 1.15F;
			float a = Math.min(wall + in * 0.46F, edge);
			float e = Math.max(wall + in * 0.46F, edge);
			b.tile(InteriorAtlas.IMP_FLOOR_GRATE, 1.0F);
			b.box(a, deck, z0 + 0.5F, e, deck + 0.06F, z1 - 0.5F, MeshBuilder.UP | MeshBuilder.DOWN);
			b.tile(ImperiumTiles.FRAME, 1.0F);
			b.box(edge - 0.06F, deck - 0.14F, z0 + 0.5F, edge + 0.06F, deck + 0.12F, z1 - 0.5F, MeshBuilder.ALL);
			b.box(edge - 0.025F, deck + 1.0F, z0 + 0.5F, edge + 0.025F, deck + 1.06F, z1 - 0.5F, MeshBuilder.ALL);
			b.box(edge - 0.015F, deck + 0.56F, z0 + 0.5F, edge + 0.015F, deck + 0.59F, z1 - 0.5F, MeshBuilder.ALL);

			for (int z = HANGAR_Z0 + 4; z < HANGAR_Z1; z += 6) {
				b.box(edge - 0.03F, deck + 0.12F, z - 0.03F, edge + 0.03F, deck + 1.0F, z + 0.03F, MeshBuilder.ALL & ~MeshBuilder.UP & ~MeshBuilder.DOWN);
				b.box(edge - 0.03F, deck + 0.12F, z + 2.97F, edge + 0.03F, deck + 1.0F, z + 3.03F, MeshBuilder.ALL & ~MeshBuilder.UP & ~MeshBuilder.DOWN);
				b.pipe(0.06F, 5, wall + in * 0.1F, deck - 1.1F, z + 3.0F, edge, deck - 0.1F, z + 3.0F);
				b.layer(Layer.GLOW).fullBright().colour(0xFFFFD9A0).fit(InteriorAtlas.WHITE);
				b.box(edge - 0.1F, deck - 0.2F, z + 2.7F, edge + 0.1F, deck - 0.145F, z + 3.3F, MeshBuilder.ALL & ~MeshBuilder.UP);
				b.layer(Layer.SOLID).worldLight().white().tile(ImperiumTiles.FRAME, 1.0F);
			}
		}

		// The gate in the far wall: two heavy leaves, a striped sill and lintel, warning lamps.
		float gx0 = CX - 8.5F;
		float gx1 = CX + 9.5F;
		float front = z0 + 0.5F;
		b.tile(ImperiumTiles.CEILING_PLAIN, 2.25F).colour(0xFFC8CCD4);

		for (float gx = gx0; gx < gx1 - 0.1F; gx += 2.25F) {
			b.box(gx + 0.06F, H + 0.5F, z0 + 0.1F, gx + 2.19F, H + 10.0F, front + 0.1F, MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.SOUTH | MeshBuilder.UP);
		}

		b.white().tile(InteriorAtlas.IMP_HAZARD, 1.0F);
		b.box(gx0 - 0.2F, H, z0 + 0.1F, gx1 + 0.2F, H + 0.5F, front + 0.2F, MeshBuilder.ALL & ~MeshBuilder.DOWN & ~MeshBuilder.NORTH);
		b.box(gx0 - 0.2F, H + 10.0F, z0 + 0.1F, gx1 + 0.2F, H + 10.6F, front + 0.25F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
		b.tile(ImperiumTiles.FRAME, 1.0F);
		b.box(gx0 - 1.0F, H, z0 + 0.1F, gx0 - 0.2F, H + 11.0F, front + 0.35F, MeshBuilder.ALL & ~MeshBuilder.NORTH & ~MeshBuilder.DOWN);
		b.box(gx1 + 0.2F, H, z0 + 0.1F, gx1 + 1.0F, H + 11.0F, front + 0.35F, MeshBuilder.ALL & ~MeshBuilder.NORTH & ~MeshBuilder.DOWN);
		b.layer(Layer.GLOW).fullBright().anim(InteriorScene.ANIM_SLOW).colour(0xFFFFA040).fit(InteriorAtlas.WHITE);

		for (float gx : new float[] {gx0 - 0.6F, gx1 + 0.6F}) {
			for (int i = 0; i < 3; i++) {
				b.box(gx - 0.14F, H + 3.0F + i * 3.0F, front + 0.355F, gx + 0.14F, H + 3.5F + i * 3.0F, front + 0.42F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
			}
		}

		b.layer(Layer.SOLID).worldLight().white().anim(0);

		// A crane across the hall, its hook drawn up. (Clear of the racks: over the corridor's door.)
		float cy = HANGAR_TOP - 0.75F;
		b.tile(ImperiumTiles.FRAME_LIGHT, 2.0F).colour(0xFFD8B868);
		b.box(x0 + 0.5F, cy, -21.4F, x1 - 0.5F, cy + 0.7F, -20.9F, MeshBuilder.ALL);
		b.box(x0 + 0.5F, cy, -19.9F, x1 - 0.5F, cy + 0.7F, -19.4F, MeshBuilder.ALL);
		b.white().tile(ImperiumTiles.FRAME, 1.0F);
		b.box(CX + 8.0F, cy - 0.5F, -21.5F, CX + 10.4F, cy - 0.02F, -19.3F, MeshBuilder.ALL);
		b.tile(InteriorAtlas.IMP_BLACK, 1.0F);
		b.box(CX + 9.0F, cy - 2.4F, -20.5F, CX + 9.06F, cy - 0.5F, -20.44F, MeshBuilder.ALL & ~MeshBuilder.UP & ~MeshBuilder.DOWN);
		b.box(CX + 9.34F, cy - 2.4F, -20.5F, CX + 9.4F, cy - 0.5F, -20.44F, MeshBuilder.ALL & ~MeshBuilder.UP & ~MeshBuilder.DOWN);
		b.tile(ImperiumTiles.FRAME, 1.0F).colour(0xFFD8B868);
		b.box(CX + 8.9F, cy - 2.9F, -20.65F, CX + 9.5F, cy - 2.4F, -20.29F, MeshBuilder.ALL);
		b.white();
		b.pipe(0.05F, 5, CX + 9.2F, cy - 2.9F, -20.47F, CX + 9.2F, cy - 3.2F, -20.47F, CX + 9.45F, cy - 3.35F, -20.47F, CX + 9.45F, cy - 3.1F, -20.47F);

		// Cabinets, dials and hoses between the ribs of the east wall; the same at the walls' south ends.
		for (int z : new int[] {-58, -46, -40, -22}) {
			cabinet(b, Direction.EAST, x1, z + 1.0F, H + 0.55F, 1.5F, 1.5F, 0.24F, ImperiumTiles.BREAKER);
			cabinet(b, Direction.EAST, x1, z - 0.9F, H + 0.9F, 1.1F, 1.1F, 0.14F, ImperiumTiles.GAUGE_PANEL);
			bulkhead(b, Direction.EAST, x1, z + 1.0F, H + 2.5F, 0xFFFFD090);
			b.tile(InteriorAtlas.IMP_PIPE, 1.0F);
			b.pipe(0.07F, 6, x1 - 0.1F, H + 2.0F, z - 0.9F, x1 - 0.1F, H + 3.4F, z - 0.9F);
			b.pipe(0.07F, 6, x1 - 0.1F, H + 2.05F, z + 1.3F, x1 - 0.1F, H + 3.4F, z + 1.3F);
		}

		// Lamps along the edge of the opening: they show where the floor ends.
		b.layer(Layer.GLOW).fullBright().anim(InteriorScene.ANIM_SLOW).colour(0xFF8CC0FF).fit(InteriorAtlas.WHITE);

		for (int x = FIELD_X0; x <= FIELD_X1; x += 3) {
			for (float z : new float[] {FIELD_Z0 - 0.7F, FIELD_Z1 + 1.3F}) {
				b.box(x + 0.32F, H + 0.25F, z - 0.13F, x + 0.68F, H + 0.3F, z + 0.13F, MeshBuilder.ALL & ~MeshBuilder.DOWN);
			}
		}

		b.layer(Layer.SOLID).worldLight().white().anim(0);
	}

	/** A yellow lane along x or z. */
	private static void lane(MeshBuilder b, float x0, float z0, float x1, float z1, float y) {
		b.fit(ImperiumTiles.LINE_YELLOW);
		boolean along = Math.abs(x1 - x0) > Math.abs(z1 - z0);
		int n = Math.round(along ? x1 - x0 : z1 - z0);

		for (int i = 0; i < n; i++) {
			if (along) {
				b.rect(x0 + i, y, z0 - 0.5F, 1, 0, 0, 0, 0, 1);
			} else {
				b.rect(x0 - 0.5F, y, z0 + i + 1, 0, 0, -1, 1, 0, 0);
			}
		}
	}

	private static void control(MeshBuilder b) {
		float west = CONTROL_X0 + 1;
		// Over the long desk: a beam with reading lamps; a duct along the back wall.
		b.tile(ImperiumTiles.FRAME, 1.0F);
		b.box(HANGAR_X0 - 1.7F, H + 4.2F, -57.0F, HANGAR_X0 - 1.35F, H + 4.4F, -41.0F, MeshBuilder.ALL);
		b.box(west + 0.02F, H + 4.1F, -57.5F, west + 0.5F, H + 4.5F, -36.5F, MeshBuilder.ALL & ~MeshBuilder.WEST);

		for (float z = -56.0F; z < -41.0F; z += 2.5F) {
			b.tile(ImperiumTiles.FRAME, 1.0F);
			b.box(HANGAR_X0 - 1.56F, H + 4.4F, z - 0.02F, HANGAR_X0 - 1.49F, H + 5.0F, z + 0.05F, MeshBuilder.ALL & ~MeshBuilder.UP);
			b.layer(Layer.GLOW).fullBright().colour(0xFFD8E6FF).fit(InteriorAtlas.WHITE);
			b.box(HANGAR_X0 - 1.66F, H + 4.16F, z - 0.5F, HANGAR_X0 - 1.39F, H + 4.2F, z + 0.5F, MeshBuilder.ALL & ~MeshBuilder.UP);
			b.layer(Layer.SOLID).worldLight().white();
		}

		screen(b, Direction.NORTH, -57.0F, CONTROL_X0 + 5.0F, H + 1.1F, 2.6F, 1.5F, ImperiumTiles.WALL_SCREEN);
		stencil(b, Direction.SOUTH, -36.0F, CONTROL_X0 + 6.0F, H + 1.1F, 0.9F, 0.9F, ImperiumTiles.NUMBER, 0.5F, 0.0F, 1.0F, 0.5F, 0xFF3A4250);
	}

	private static void armory(MeshBuilder b) {
		float north = (float) ARMORY.minZ;
		float south = (float) ARMORY.maxZ;
		// A shelf light over the racks, a small green lamp on every rifle that is charged.
		b.tile(ImperiumTiles.FRAME, 1.0F);
		b.box(47.0F, H + 2.02F, north + OFF, 54.0F, H + 2.12F, north + 0.5F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
		b.layer(Layer.GLOW).fullBright().colour(0xFFE4ECFF).fit(InteriorAtlas.WHITE);
		b.box(47.2F, H + 1.98F, north + 0.3F, 53.8F, H + 2.02F, north + 0.42F, MeshBuilder.ALL & ~MeshBuilder.UP);

		int n = 0;

		for (float x = 47.35F; x < 53.8F; x += 0.52F) {
			b.colour(n++ % 5 == 3 ? 0xFFFF9040 : 0xFF60FF90);
			b.box(x - 0.02F, H + 1.0F, north + 0.291F, x + 0.02F, H + 1.04F, north + 0.3F, MeshBuilder.SOUTH);
		}

		b.layer(Layer.SOLID).worldLight().white();
		// The south wall: gauges of the charging plant, an issue list, a stencil.
		screen(b, Direction.SOUTH, south, 52.5F, H + 1.1F, 1.3F, 0.85F, ImperiumTiles.WALL_SCREEN);
		cabinet(b, Direction.SOUTH, south, 46.6F, H + 0.5F, 1.0F, 1.45F, 0.16F, ImperiumTiles.BREAKER);
		stencil(b, Direction.SOUTH, south, 50.9F, H + 1.15F, 0.9F, 0.9F, ImperiumTiles.NUMBER, 0.0F, 0.5F, 0.5F, 1.0F, 0xFF8A3A30);
		// Pipes under the ceiling.
		b.tile(InteriorAtlas.IMP_PIPE, 1.0F);
		b.pipe(0.12F, 7, 45.4F, H + 4.0F, south - 0.5F, 55.6F, H + 4.0F, south - 0.5F);
		b.pipe(0.08F, 6, 45.4F, H + 3.75F, south - 0.35F, 55.6F, H + 3.75F, south - 0.35F);
	}

	private static void cells(MeshBuilder b) {
		// The number over every cell, a lamp beside it; a red line on the floor one does not cross.
		for (int i = 0; i < CELLS.length; i++) {
			float middle = (CELLS[i][0] + CELLS[i][1] + 1) * 0.5F;
			sign(b, Direction.NORTH, CELL_FRONT + 1, middle, H + 3.5F, 10 + i, RED, 0.06F);
		}

		b.layer(Layer.SOLID).worldLight().colour(0xFFB03428).fit(ImperiumTiles.LINE_YELLOW);
		float y = H + Skin.EPS * 6;

		for (int x = (int) DETENTION.minX; x < DETENTION.maxX; x++) {
			b.rect(x, y, CELL_FRONT + 1.55F, 1, 0, 0, 0, 0, 0.5F);
		}

		b.white();
		float south = (float) DETENTION.maxZ;
		float west = (float) DETENTION.minX;
		float east = (float) DETENTION.maxX;
		bulkhead(b, Direction.WEST, west, 5.5F, H + 1.7F, 0xFFFFE0C0);
		bulkhead(b, Direction.SOUTH, south, 31.5F, H + 1.7F, 0xFFFFE0C0);
		screen(b, Direction.SOUTH, south, 29.6F, H + 1.1F, 1.2F, 0.8F, ImperiumTiles.WALL_SCREEN);
		cabinet(b, Direction.WEST, west, 8.2F, H + 0.5F, 1.1F, 1.5F, 0.14F, ImperiumTiles.BREAKER);
		stencil(b, Direction.EAST, east, 7.7F, H + 1.05F, 0.8F, 0.8F, ImperiumTiles.NUMBER, 0.5F, 0.5F, 1.0F, 1.0F, 0xFFB8493A);
		// Two watching eyes under the ceiling.
		for (float[] at : new float[][] {{west + 0.45F, south - 0.45F}, {east - 0.45F, CELL_FRONT + 1.5F}}) {
			b.tile(ImperiumTiles.FRAME, 1.0F);
			b.cylinder(new Vector3f(at[0], H + 3.55F, at[1]), new Vector3f(0, 0.45F, 0), 0.05F, 0.05F, 6, 1.0F, false, false);
			b.fit(InteriorAtlas.IMP_BLACK);
			b.sphere(new Vector3f(at[0], H + 3.5F, at[1]), 0.16F, 10, 6);
			b.layer(Layer.GLOW).fullBright().anim(InteriorScene.ANIM_SLOW).colour(0xFFFF4838).fit(InteriorAtlas.WHITE);
			b.box(at[0] - 0.03F, H + 3.31F, at[1] - 0.03F, at[0] + 0.03F, H + 3.335F, at[1] + 0.03F, MeshBuilder.ALL & ~MeshBuilder.UP);
			b.layer(Layer.SOLID).worldLight().white().anim(0);
		}
	}

	private static void lab(MeshBuilder b) {
		float x0 = (float) LAB.minX;
		float x1 = (float) LAB.maxX;
		float south = (float) LAB.maxZ;
		// Shelves of samples behind glass on the south and the west wall.
		samples(b, Direction.SOUTH, south, 40.4F, 3.0F);
		samples(b, Direction.SOUTH, south, 48.4F, 3.0F);
		samples(b, Direction.WEST, x0, 47.5F, 2.6F);
		screen(b, Direction.EAST, x1, 48.5F, R + 1.05F, 1.6F, 1.0F, ImperiumTiles.WALL_SCREEN);
		screen(b, Direction.SOUTH, south, 44.5F, R + 1.05F, 1.5F, 0.9F, InteriorAtlas.IMP_SCREEN_TACTICAL_GLOW);
		cabinet(b, Direction.EAST, x1, 50.8F, R + 0.9F, 1.1F, 1.1F, 0.12F, ImperiumTiles.GAUGE_PANEL);
		// Ducts under the ceiling, towards the machine in the middle.
		float cx = (float) TRACKER_X;
		float cz = (float) TRACKER_Z;
		b.tile(InteriorAtlas.IMP_PIPE, 1.0F);
		b.pipe(0.2F, 8, x0 + 0.1F, R + 4.35F, cz, cx - 1.3F, R + 4.35F, cz);
		b.pipe(0.2F, 8, cx + 1.3F, R + 4.35F, cz, x1 - 0.1F, R + 4.35F, cz);
		// A ring of light over it, and a striped ring on the floor round it.
		b.tile(ImperiumTiles.FRAME_LIGHT, 1.0F);
		b.cylinder(new Vector3f(cx, R + 4.25F, cz), new Vector3f(0, 0.5F, 0), 1.45F, 1.45F, 24, 6.0F, true, false);
		b.layer(Layer.GLOW).fullBright().colour(0xFFC8F4F4).fit(InteriorAtlas.WHITE);
		b.ring(cx, R + 4.24F, cz, 0.95F, 1.3F, 24, false);
		b.layer(Layer.SOLID).worldLight().white();
	}

	/** A flat glazed shelf: three boards, phials that glow faintly, each row of another colour. */
	private static void samples(MeshBuilder b, Direction wall, float plane, float at, float wide) {
		on(b, wall, plane, at, R + 0.95F);
		float tall = 1.0F;
		float deep = 0.2F;
		b.layer(Layer.SOLID).worldLight().fit(InteriorAtlas.IMP_BLACK);
		b.rect(-wide * 0.5F, tall, OFF + 0.004F, wide, 0, 0, 0, -tall, 0);
		b.tile(ImperiumTiles.FRAME_LIGHT, 1.0F);
		b.box(-wide * 0.5F - 0.05F, -0.05F, OFF, -wide * 0.5F, tall + 0.05F, deep, MeshBuilder.ALL & ~MeshBuilder.NORTH);
		b.box(wide * 0.5F, -0.05F, OFF, wide * 0.5F + 0.05F, tall + 0.05F, deep, MeshBuilder.ALL & ~MeshBuilder.NORTH);
		b.box(-wide * 0.5F, tall, OFF, wide * 0.5F, tall + 0.05F, deep, MeshBuilder.UP | MeshBuilder.DOWN | MeshBuilder.SOUTH);
		b.box(-wide * 0.5F, -0.05F, OFF, wide * 0.5F, 0.0F, deep, MeshBuilder.UP | MeshBuilder.DOWN | MeshBuilder.SOUTH);
		int[] colours = {0xFF58E8D0, 0xFF7CB8FF, 0xFFFFB868};

		for (int row = 0; row < 3; row++) {
			float y = row * 0.33F;

			if (row > 0) {
				b.tile(ImperiumTiles.FRAME, 1.0F);
				b.box(-wide * 0.5F, y - 0.025F, OFF, wide * 0.5F, y, deep - 0.05F, MeshBuilder.UP | MeshBuilder.DOWN | MeshBuilder.SOUTH);
			}

			for (float x = -wide * 0.5F + 0.16F; x < wide * 0.5F - 0.1F; x += 0.21F) {
				int seed = Math.round(x * 100.0F) * 31 + row * 17;
				float h = 0.13F + Math.floorMod(seed, 5) * 0.02F;

				if (Math.floorMod(seed, 7) == 2) {
					continue;
				}

				b.layer(Layer.GLOW).fullBright().colour(Mesh.scale(colours[row], 0.35F + Math.floorMod(seed, 4) * 0.12F, false)).fit(InteriorAtlas.WHITE);
				b.box(x - 0.035F, y + 0.02F, 0.06F, x + 0.035F, y + h, 0.12F, MeshBuilder.EAST | MeshBuilder.WEST | MeshBuilder.SOUTH | MeshBuilder.UP);
				b.layer(Layer.SOLID).worldLight().white().tile(InteriorAtlas.IMP_METAL_LIGHT, 1.0F);
				b.box(x - 0.045F, y + h, 0.05F, x + 0.045F, y + h + 0.03F, 0.13F, MeshBuilder.ALL & ~MeshBuilder.NORTH);
			}
		}

		b.layer(Layer.GLOW).fullBright().colour(0xFFD0F0F0).fit(InteriorAtlas.WHITE);
		b.box(-wide * 0.5F + 0.05F, tall - 0.03F, 0.12F, wide * 0.5F - 0.05F, tall - 0.005F, 0.17F, MeshBuilder.SOUTH | MeshBuilder.DOWN);
		b.layer(Layer.GLASS).worldLight().colourAlpha(0x28D0F0FF).fit(InteriorAtlas.IMP_GLASS);
		b.rect(-wide * 0.5F, tall, deep - 0.02F, wide, 0, 0, 0, -tall, 0);
		b.layer(Layer.SOLID).worldLight().white().pop();
	}

	private static void works(MeshBuilder b) {
		float west = (float) MAINTENANCE.minX;
		float east = (float) MAINTENANCE.maxX;
		// Dials, cabinets and lamps in cages round the maintenance room.
		cabinet(b, Direction.WEST, west, 0.4F, H + 0.8F, 1.1F, 1.1F, 0.12F, ImperiumTiles.GAUGE_PANEL);
		cabinet(b, Direction.EAST, east, -4.4F, H + 0.45F, 1.2F, 1.6F, 0.16F, ImperiumTiles.BREAKER);
		cabinet(b, Direction.EAST, east, 3.4F, H + 0.8F, 1.1F, 1.1F, 0.12F, ImperiumTiles.GAUGE_PANEL);
		bulkhead(b, Direction.WEST, west, -2.6F, H + 1.8F, 0xFFFFC880);
		bulkhead(b, Direction.EAST, east, -1.6F, H + 1.8F, 0xFFFFC880);
		bulkhead(b, Direction.EAST, east, 6.0F, H + 1.8F, 0xFFFFC880);
		bulkhead(b, Direction.NORTH, (float) MAINTENANCE.minZ, 4.6F, H + 1.9F, 0xFFFFC880);
		// Pipes down the west wall with a valve; their shadows make the wall deep.
		b.tile(InteriorAtlas.IMP_PIPE, 1.0F);
		b.pipe(0.08F, 6, west + 0.12F, H, 1.9F, west + 0.12F, H + 3.0F, 1.9F);
		b.pipe(0.06F, 6, west + 0.1F, H, 2.15F, west + 0.1F, H + 3.0F, 2.15F);
		b.pipe(0.08F, 6, east - 0.12F, H, -6.6F, east - 0.12F, H + 3.0F, -6.6F);
		b.pipe(0.05F, 6, east - 0.09F, H, -6.3F, east - 0.09F, H + 3.0F, -6.3F);
		// The hidden room: somebody has hung a cloth over the pipes, a string of small lamps.
		float south = (float) HIDDEN.maxZ;
		float north = (float) HIDDEN.minZ;
		b.pipe(0.09F, 6, 14.0F, H + 2.7F, south - 0.14F, 23.0F, H + 2.7F, south - 0.14F);
		b.pipe(0.06F, 6, 14.0F, H + 2.52F, south - 0.1F, 23.0F, H + 2.52F, south - 0.1F);
		cabinet(b, Direction.NORTH, north, 20.0F, H + 0.8F, 1.0F, 1.0F, 0.12F, ImperiumTiles.GAUGE_PANEL);
		bulkhead(b, Direction.SOUTH, south, 21.5F, H + 1.7F, 0xFFFFC880);
		Vector3f last = new Vector3f(14.06F, H + 2.5F, north + 0.25F);

		for (int i = 1; i <= 4; i++) {
			Vector3f next = new Vector3f(14.06F + i * 2.2F, H + 2.5F, north + 0.25F);
			b.tile(InteriorAtlas.IMP_BLACK, 1.0F);
			b.cable(last, next, 0.22F, 0.012F);

			for (int k = 1; k < 4; k++) {
				float t = k / 4.0F;
				float y = H + 2.5F - 0.22F * 4.0F * t * (1.0F - t);
				b.layer(Layer.GLOW).fullBright().colour(0xFFFFC070).fit(InteriorAtlas.WHITE);
				float x = Mth.lerp(t, last.x, next.x);
				b.box(x - 0.025F, y - 0.08F, north + 0.225F, x + 0.025F, y - 0.02F, north + 0.275F);
				b.layer(Layer.SOLID).worldLight().white();
			}

			last = next;
		}
	}
}
