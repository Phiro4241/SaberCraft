package com.phiro.sabercraft.client.interior;

import static com.phiro.sabercraft.interior.DestroyerInterior.*;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.Skin.Surface;
import com.phiro.sabercraft.client.interior.tiles.ImperiumTiles;
import com.phiro.sabercraft.interior.InteriorPlan;

import org.jspecify.annotations.Nullable;

/**
 * Phase 34: how each part of the star destroyer is clad: the ship's corridors and halls in light
 * plates with a band of light and tall lamps, the cell block in heavy dark steel, the laboratory in
 * pale enamel, the maintenance rooms in bare ribbed steel; and where its ceilings have lamps.
 */
enum DestroyerLook {
	SHIP(0xFFC0D0F0, 0.2F, 0.215F, 0.25F),
	HALL(0xFFC0D0F0, 0.24F, 0.255F, 0.29F),
	CELLS(0xFFFF6A50, 0.17F, 0.165F, 0.185F),
	LAB(0xFFBCEBF0, 0.24F, 0.28F, 0.3F),
	WORKS(0xFFE8B070, 0.2F, 0.185F, 0.165F),
	REACTOR(0xFF90B0F0, 0.15F, 0.185F, 0.27F);

	/** The colour of its band of light. */
	final int strip;
	/** The light that is everywhere in it. */
	final float[] ambient;

	DestroyerLook(int strip, float r, float g, float b) {
		this.strip = strip;
		this.ambient = new float[] {r, g, b};
	}

	static DestroyerLook of(Surface s) {
		return of(s.room());
	}

	static DestroyerLook of(InteriorPlan.@Nullable Room room) {
		return room == null ? SHIP : switch (room.id()) {
			case "detention" -> CELLS;
			case "lab" -> LAB;
			case "maintenance", "airlock", "hidden_room", "service", "vent" -> WORKS;
			case "reactor" -> REACTOR;
			case "hangar", "bridge", "flight_control" -> HALL;
			default -> SHIP;
		};
	}

	/** The plate of a wall's block that is not its band of light. */
	int tile(Surface s, boolean left, int strip) {
		int h = s.height();
		int along = s.along();

		switch (this) {
			case CELLS -> {
				return ImperiumTiles.CELL;
			}
			case LAB -> {
				return h == 0 ? ImperiumTiles.CLINIC_LOW : ImperiumTiles.CLINIC;
			}
			case WORKS -> {
				return h == 0 && Math.floorMod(along, 7) == 3 ? ImperiumTiles.LOUVRE : h == 1 && Math.floorMod(along, 11) == 5 ? ImperiumTiles.BREAKER : ImperiumTiles.WORKS;
			}
			default -> {
			}
		}

		if (h > strip) {
			return Math.floorMod(h - strip, 2) == 1 ? ImperiumTiles.HIGH_LOW : ImperiumTiles.HIGH_TOP;
		}

		if (h == 0) {
			return Math.floorMod(along, 8) == 3 ? ImperiumTiles.LOUVRE : left ? ImperiumTiles.LOW_A : ImperiumTiles.LOW_B;
		}

		if (h == 1 && this.slots(s)) {
			return ImperiumTiles.SLOTS;
		}

		if (h == 1 && Math.floorMod(along, 9) == 4) {
			return ImperiumTiles.ACCESS;
		}

		return left ? ImperiumTiles.MID_A : ImperiumTiles.MID_B;
	}

	/** Whether a wall has the tall lamps there: now and then along the corridors and the hall's walls. */
	private boolean slots(Surface s) {
		return this == SHIP && Math.floorMod(s.along(), 6) < 2 || this == HALL && Math.floorMod(s.along(), 12) < 2;
	}

	/** What glows on that plate. */
	void extra(MeshBuilder b, Surface s) {
		if (s.height() != 1 || this != SHIP && this != HALL) {
			return;
		}

		if (this.slots(s)) {
			b.layer(Layer.GLOW).fullBright().colour(0xFFCCDAF4).fit(ImperiumTiles.SLOTS_GLOW);
		} else if (Math.floorMod(s.along(), 9) == 4) {
			b.layer(Layer.GLOW).fullBright().anim(InteriorScene.ANIM_SLOW).fit(ImperiumTiles.ACCESS_GLOW);
		} else {
			return;
		}

		Skin.face(b, s, Skin.EPS * 2);
		b.layer(Layer.SOLID).worldLight().white().anim(0);
	}

	/** Whether a ceiling has a lamp there besides those of the plan. */
	static boolean lamp(Surface s) {
		if (s.room() == null) {
			return false;
		}

		int x = s.x();
		int z = s.z();

		return switch (s.room().id()) {
			case "maintenance" -> (x == 4 || x == 9) && Math.floorMod(z, 6) == 2;
			case "hidden_room" -> x == 18 && z == -4;
			case "armory" -> (x == 48 || x == 52) && (z == -11 || z == -6);
			case "detention" -> x == 30 && (z == 3 || z == 8) || z == 5 && (x == 27 || x == 33) || z == 0 && (x == 27 || x == 31 || x == 34);
			case "lab" -> (x == 41 || x == 47) && (z == 42 || z == 49);
			case "hangar_corridor" -> x == CX && Math.floorMod(z, 3) == 0;
			case "flight_control" -> Math.floorMod(z, 4) == 1 && (x == CONTROL_X0 + 3 || x == CONTROL_X0 + 7);
			case "conference", "sensor_room" -> Math.floorMod(x, 5) == 2 && Math.floorMod(z, 5) == 2;
			case "command_corridor" -> x == CX && Math.floorMod(z, 4) == 2;
			default -> false;
		};
	}

	static int lampColour(Surface s) {
		return switch (of(s)) {
			case WORKS -> 0xFFE8C890;
			case CELLS -> 0xFFD0D0D8;
			case LAB -> 0xFFD4F0F0;
			default -> 0xFFD0DCF4;
		};
	}
}
