package com.phiro.sabercraft.gametest;

import java.util.function.IntSupplier;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.vehicle.Glass;

/**
 * Phase 34: searches the fort through the field glass as somebody does who has never seen it: row by row over what lies before them, with
 * the keys or with the mouse. It knows no place of any of the things, only what everybody sees: how narrow the ring in the middle has
 * become and whether it fills. Where it stirs, it feels its way to where the ring is narrowest and holds still.
 */
final class VoyageScout {
	/** From where to where a row goes (the side of the wreck towards the fort), and how high the rows lie. */
	private static final float LEFT = -150.0F;
	private static final float RIGHT = 35.0F;
	private static final float[] ROWS = {40.0F, 24.0F, 54.0F, 10.0F, 66.0F, 32.0F, 47.0F, 17.0F};
	private static final int[] KEYS = {GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_S};

	private final ClientGameTestContext context;
	private final boolean mouse;
	private final IntSupplier found;
	private int ticks;
	private int limit;

	private record See(float yaw, float pitch, int warm, int rest, boolean up) {
	}

	VoyageScout(ClientGameTestContext context, boolean mouse, IntSupplier found) {
		this.context = context;
		this.mouse = mouse;
		this.found = found;
	}

	private See see() {
		return this.context.computeOnClient(client -> {
			String[] words = Glass.forTest().split(" ");
			boolean up = words.length > 4;
			return new See(client.player.getYRot(), client.player.getXRot(), up ? Integer.parseInt(words[2]) : 0, up ? Integer.parseInt(words[4]) : 0, up);
		});
	}

	/** Turns for a tick: -1, 0 or 1 across and down; how fast, for a hand on a mouse. */
	private void turn(int x, int y, double fast) {
		if (this.mouse) {
			this.context.getInput().moveCursor(x * fast, y * fast);
		} else {
			boolean[] down = {x < 0, x > 0, y < 0, y > 0};

			for (int i = 0; i < KEYS.length; i++) {
				if (down[i]) {
					this.context.getInput().holdKey(KEYS[i]);
				} else {
					this.context.getInput().releaseKey(KEYS[i]);
				}
			}
		}

		this.context.waitTick();
		this.ticks++;
	}

	/** Searches until {@code enough} are found or the time is over; returns how many were. */
	int search(int seconds, int enough) {
		this.limit = seconds * 20;
		int row = 0;
		boolean right = true;

		while (this.ticks < this.limit && this.found.getAsInt() < enough && this.see().up) {
			float pitch = ROWS[row % ROWS.length];
			this.level(pitch);
			this.row(right ? RIGHT : LEFT, pitch, enough);
			right = !right;
			row++;
		}

		this.turn(0, 0, 0.0);
		SaberCraft.LOGGER.info("PLAY scouted {} in {} s, {} rows", this.found.getAsInt(), this.ticks / 20, row);
		return this.found.getAsInt();
	}

	private void level(float pitch) {
		for (int i = 0; i < 160 && Math.abs(this.see().pitch - pitch) > 2.5F; i++) {
			this.turn(0, this.see().pitch < pitch ? 1 : -1, 22.0);
		}
	}

	private void row(float to, float pitch, int enough) {
		int tired = 0;

		while (this.ticks < this.limit) {
			See see = this.see();
			float left = to - Mth.wrapDegrees(see.yaw);

			if (Math.abs(left) < 3.0F || !see.up) {
				return;
			}

			if (see.warm > 22 && tired <= 0) {
				if (this.feel()) {
					if (this.found.getAsInt() >= enough) {
						return;
					}

					this.level(pitch);
				}

				// (Found or not: on past it.)
				tired = 26;
				continue;
			}

			tired--;
			this.turn(left > 0.0F ? 1 : -1, 0, 26.0);
		}
	}

	/** To where the ring is narrowest: a little to one side, and back if that was wrong; then up and down; until it fills. */
	private boolean feel() {
		int before = this.found.getAsInt();
		int began = this.ticks;
		int[][] ways = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
		int way = 0;
		int bad = 0;

		while (this.ticks - began < 260 && this.found.getAsInt() == before) {
			See see = this.see();

			if (see.rest > 0) {
				// It fills: hold still.
				this.turn(0, 0, 0.0);
				continue;
			}

			this.turn(ways[way][0], ways[way][1], 9.0);
			this.turn(ways[way][0], ways[way][1], 9.0);
			int now = this.see().warm;

			if (now <= see.warm) {
				way = (way + (++bad % 3 == 0 ? 1 : now < see.warm ? 2 : 1)) % 4;
			}

			if (now == 0) {
				return false;
			}
		}

		return this.found.getAsInt() > before;
	}
}
