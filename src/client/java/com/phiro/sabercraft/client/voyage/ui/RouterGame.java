package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: power has to find its way: six-sided plates with a piece of cable each are turned until
 * the light from the left reaches every lamp on the right. A fuse burns meanwhile; if it goes out,
 * one begins with a longer one.
 */
final class RouterGame extends GameSheet {
	private final int across;
	private final int down;
	/** The ends of the cable of each plate (six bits, 0 to the right, clockwise) and how far it was turned (sixths). */
	private final int[] cable;
	private final int[] turn;
	private final float[] shown;
	private final int source;
	private final List<Integer> lamps = new ArrayList<>();
	private boolean[] lit;
	/** When the light came to a plate. */
	private final float[] since;
	private float longest;
	private float left;

	RouterGame(CompoundTag tag) {
		super(tag);
		this.across = 4 + this.level;
		this.down = this.level < 2 ? 3 : 4;
		int n = this.across * this.down;
		this.cable = new int[n];
		this.turn = new int[n];
		this.shown = new float[n];
		this.since = new float[n];
		this.source = this.down / 2 * this.across;
		this.make();
		this.longest = this.level == 0 ? 0.0F : 100.0F - this.level * 15.0F;
		this.left = this.longest;
		this.lit = this.flow();
	}

	/** The plate next to another one in one of six directions, or -1. */
	private int next(int i, int way) {
		int x = i % this.across;
		int y = i / this.across;
		boolean odd = y % 2 == 1;
		int nx = switch (way) {
			case 0 -> x + 1;
			case 3 -> x - 1;
			case 1, 5 -> odd ? x + 1 : x;
			default -> odd ? x : x - 1;
		};
		int ny = way == 0 || way == 3 ? y : way < 3 ? y + 1 : y - 1;
		return nx < 0 || ny < 0 || nx >= this.across || ny >= this.down ? -1 : nx + ny * this.across;
	}

	/** Cables from the source to every lamp, then all plates turned at random. */
	private void make() {
		List<Integer> rows = new ArrayList<>();

		for (int y = 0; y < this.down; y++) {
			rows.add(y);
		}

		Collections.shuffle(rows, this.random);

		for (int k = 0; k < Math.min(this.down, 1 + this.level); k++) {
			this.lamps.add(rows.get(k) * this.across + this.across - 1);
		}

		boolean[] reached = new boolean[this.cable.length];
		reached[this.source] = true;

		for (int lamp : this.lamps) {
			// A crooked way from the lamp back to what the light reaches already.
			int[] from = new int[this.cable.length];
			Arrays.fill(from, -1);
			List<Integer> open = new ArrayList<>(List.of(lamp));
			from[lamp] = lamp;
			int found = reached[lamp] ? lamp : -1;

			while (found < 0) {
				int i = open.remove(this.random.nextInt(open.size()));
				List<Integer> ways = new ArrayList<>(List.of(0, 1, 2, 3, 4, 5));
				Collections.shuffle(ways, this.random);

				for (int way : ways) {
					int to = this.next(i, way);

					if (to >= 0 && from[to] < 0 && found < 0) {
						from[to] = i;
						open.add(to);

						if (reached[to]) {
							found = to;
						}
					}
				}
			}

			for (int i = found; i != lamp; i = from[i]) {
				reached[i] = true;

				for (int way = 0; way < 6; way++) {
					if (this.next(i, way) == from[i]) {
						this.cable[i] |= 1 << way;
						this.cable[from[i]] |= 1 << (way + 3) % 6;
					}
				}
			}

			reached[lamp] = true;
		}

		this.cable[this.source] |= 1 << 3;
		this.lamps.forEach(lamp -> this.cable[lamp] |= 1);

		for (int i = 0; i < this.cable.length; i++) {
			if (this.cable[i] == 0) {
				this.cable[i] = 1 | 1 << 1 + this.random.nextInt(3);
			}

			this.turn[i] = i == this.source ? 0 : this.random.nextInt(6);
			this.shown[i] = this.turn[i] * 60.0F;
		}
	}

	private int ends(int i) {
		int t = Math.floorMod(this.turn[i], 6);
		return (this.cable[i] << t | this.cable[i] >> 6 - t) & 63;
	}

	/** Where the light comes to. */
	private boolean[] flow() {
		boolean[] out = new boolean[this.cable.length];
		Deque<Integer> open = new ArrayDeque<>();

		if ((this.ends(this.source) & 1 << 3) != 0) {
			out[this.source] = true;
			open.add(this.source);
		}

		while (!open.isEmpty()) {
			int i = open.poll();

			for (int way = 0; way < 6; way++) {
				int to = this.next(i, way);

				if ((this.ends(i) & 1 << way) != 0 && to >= 0 && !out[to] && (this.ends(to) & 1 << (way + 3) % 6) != 0) {
					out[to] = true;
					this.since[to] = this.since[i] + 0.09F;
					open.add(to);
				}
			}
		}

		return out;
	}

	private boolean burns(int lamp) {
		return this.lit[lamp] && (this.ends(lamp) & 1) != 0;
	}

	private void turn(int i, int way) {
		if (this.over() || i == this.source) {
			return;
		}

		this.touched = true;
		this.turn[i] += way;
		this.host.sound("voyage.ui_tick", 0.5F, 0.75F + this.random.nextFloat() * 0.1F);
		long before = this.lamps.stream().filter(this::burns).count();
		this.since[this.source] = this.time;
		this.lit = this.flow();
		long now = this.lamps.stream().filter(this::burns).count();

		if (now > before) {
			this.good(0.9F + now * 0.12F);
		}

		if (now == this.lamps.size()) {
			this.win();
		}
	}

	@Override
	protected String[] hints() {
		return new String[] {"Q E", Words.of("game.turn")};
	}

	@Override
	protected boolean key(int key) {
		if (key == GLFW.GLFW_KEY_Q || key == GLFW.GLFW_KEY_E) {
			if (this.at.startsWith("plate.")) {
				this.turn(Integer.parseInt(this.at.substring(6)), key == GLFW.GLFW_KEY_Q ? -1 : 1);
			} else {
				this.focus(this.first());
			}

			return true;
		}

		return false;
	}

	@Override
	protected String first() {
		return "plate." + (this.source + 1);
	}

	@Override
	protected boolean grab(float x, float y, int button) {
		return false;
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;

		if (this.longest > 0.0F && !this.over() && this.touched) {
			this.left -= this.passed;

			if (this.left <= 0.0F) {
				this.fail();
				this.longest *= 1.5F;
				this.left = this.longest;
			}
		}

		if (this.longest > 0.0F) {
			this.fuse(x0 + 2.0F, x1 - 2.0F, y0, this.left / this.longest);
			y0 += 6.0F;
		}

		float edge = 25.0F;
		float r = Math.min((x1 - x0 - edge * 2.0F) / (this.across + 0.5F) / 1.732F, (y1 - y0) / (this.down * 1.5F + 0.5F));
		float w = r * 1.732F;
		float ox = (x0 + x1) / 2.0F - w * (this.across + 0.5F) / 2.0F + w / 2.0F;
		float oy = (y0 + y1) / 2.0F - r * (this.down * 1.5F + 0.5F) / 2.0F + r;

		// The way in, and the lamps.
		float sy = oy + this.source / this.across * r * 1.5F;
		float sx = ox + (this.source / this.across % 2 == 1 ? w / 2.0F : 0.0F) - w / 2.0F;
		ink.line(x0, sy, sx, sy, 3.2F, Ink.tone(LAMP, 0.28F));
		ink.line(x0, sy, sx, sy, 1.4F, Ink.tone(0xFFE2A8, 1.0F));
		this.lamp(x0 + 4.0F, sy, 4.0F, 1.0F);

		for (int i = 0; i < this.cable.length; i++) {
			float x = ox + i % this.across * w + (i / this.across % 2 == 1 ? w / 2.0F : 0.0F);
			float y = oy + i / this.across * r * 1.5F;
			this.plate(i, x, y, r * 0.95F, w);
		}

		for (int lamp : this.lamps) {
			float x = ox + (this.across - 1) * w + (lamp / this.across % 2 == 1 ? w / 2.0F : 0.0F) + w / 2.0F;
			float y = oy + lamp / this.across * r * 1.5F;
			float on = this.lit("lamp." + lamp, this.burns(lamp));
			ink.line(x, y, x1 - 8.0F, y, 1.2F, Ink.mix(Ink.tone(SALT, 0.3F), Ink.tone(0xFFE2A8, 1.0F), on));
			this.lamp(x1 - 6.0F, y, 4.0F, on);
		}
	}

	private void plate(int i, float x, float y, float r, float w) {
		Ink ink = this.ink;
		boolean fixed = i == this.source;
		boolean at = !fixed && this.box("plate." + i, x - w * 0.46F, y - r * 0.78F, x + w * 0.46F, y + r * 0.78F, () -> this.turn(i, 1));
		float near = this.lit("near." + i, at && !this.over());
		this.shown[i] += (this.turn[i] * 60.0F - this.shown[i]) * (1.0F - (float) Math.exp(-this.passed * 18.0F));
		float on = this.lit("on." + i, this.lit[i] && this.time >= this.since[i]);
		float[] rim = new float[12];

		for (int k = 0; k < 6; k++) {
			rim[k * 2] = x + r * (float) Math.cos(Math.toRadians(k * 60 + 30));
			rim[k * 2 + 1] = y + r * (float) Math.sin(Math.toRadians(k * 60 + 30));
		}

		ink.area(rim, Ink.mix(Ink.tone(0x0D2F35, 0.85F), Ink.tone(0x2A3A33, 0.92F), on));
		ink.path(rim, true, 0.8F + near * 0.6F, Ink.mix(Ink.tone(fixed ? DIM : SALT, 0.34F), Ink.tone(LAMP, 1.0F), near));

		if (!fixed) {
			// (Bolts: this one can be turned.)
			for (int k = 0; k < 6; k += 2) {
				double a = Math.toRadians(k * 60 + 30 + this.shown[i]);
				ink.spot(x + r * 0.82F * (float) Math.cos(a), y + r * 0.82F * (float) Math.sin(a), Math.max(0.5F, r * 0.035F), Ink.tone(SALT, 0.35F));
			}
		}

		ink.push().move(x, y).turn(this.shown[i]);
		float reach = w * 0.5F;
		float thick = Math.max(1.6F, r * 0.17F);

		for (int pass = 0; pass < 3; pass++) {
			float t = pass == 0 ? thick * 2.1F : pass == 1 ? thick : thick * 0.42F;
			int tone = pass == 0 ? Ink.tone(LAMP, 0.26F * on) : pass == 1 ? Ink.mix(Ink.tone(0x4E7F80, 1.0F), Ink.tone(0xE8A23E, 1.0F), on) : Ink.mix(Ink.tone(0x86B0AD, 0.8F), Ink.tone(0xFFF3D2, 1.0F), on);

			for (int way = 0; way < 6; way++) {
				if ((this.cable[i] & 1 << way) != 0) {
					double a = Math.toRadians(way * 60);
					ink.line(0.0F, 0.0F, reach * (float) Math.cos(a), reach * (float) Math.sin(a), t, tone);
				}
			}

			ink.spot(0.0F, 0.0F, t * 0.62F, tone);
		}

		ink.pop();
	}

	@Override
	public void solveForTest() {
		for (int i = 0; i < this.turn.length && !this.over(); i++) {
			if (Math.floorMod(this.turn[i], 6) != 0) {
				this.turn(i, -Math.floorMod(this.turn[i], 6));
			}
		}
	}
}
