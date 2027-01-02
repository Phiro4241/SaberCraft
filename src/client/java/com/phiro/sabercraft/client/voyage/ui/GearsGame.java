package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: a music box with its wheels in disorder: each wheel plays its own piece of the tune, the
 * strip above shows how it went. Two wheels change places until it plays from beginning to end.
 */
final class GearsGame extends GameSheet {
	/** The tune in pieces: note (half tones from A) and length (beats) in turn. */
	private static final float[][] FOUR = {{0, 1, 5, 1, 3, 0.5F, 0, 0.5F, -2, 1}, {-4, 1, -2, 1, 0, 2}, {0, 1, 5, 1, 7, 0.5F, 8, 0.5F, 7, 1}, {5, 0.5F, 3, 0.5F, 0, 1, -7, 2}};
	private static final float[][] FIVE = {{0, 1, 5, 1}, {3, 0.5F, 0, 0.5F, -2, 1}, {-4, 1, -2, 1, 0, 2}, {0, 1, 5, 1, 7, 0.5F, 8, 0.5F, 7, 1}, {5, 0.5F, 3, 0.5F, 0, 1, -7, 2}};
	private static final float[][] SIX = {{0, 1, 5, 1}, {3, 0.5F, 0, 0.5F, -2, 1}, {-4, 1, -2, 1, 0, 2}, {0, 1, 5, 1, 7, 0.5F}, {8, 0.5F, 7, 1, 5, 0.5F}, {3, 0.5F, 0, 1, -7, 2}};
	private static final float BEAT = 0.36F;

	private final float[][] pieces;
	/** Which piece sits on each axle. */
	private final int[] on;
	private final float[] slide;
	private int taken = -1;
	/** Beats since it began to play (below 0: silent). */
	private float plays = -1.0F;
	private int note = -1;
	private float spin;
	private boolean right;
	private float wait = -1.0F;

	GearsGame(CompoundTag tag) {
		super(tag);
		this.pieces = this.level < 2 ? FOUR : this.level == 2 ? FIVE : SIX;
		List<Integer> order = new ArrayList<>();

		for (int i = 0; i < this.pieces.length; i++) {
			order.add(i);
		}

		int fixed = this.level == 0 ? 1 : 0;

		do {
			Collections.shuffle(order.subList(fixed, order.size()), this.random);
		} while (java.util.stream.IntStream.range(fixed, order.size()).filter(i -> order.get(i) == i).count() > (order.size() > 4 ? 1 : 0));

		this.on = order.stream().mapToInt(Integer::intValue).toArray();
		this.slide = new float[this.on.length];
	}

	private static float beats(float[] piece) {
		float sum = 0.0F;

		for (int i = 1; i < piece.length; i += 2) {
			sum += piece[i];
		}

		return sum;
	}

	@Override
	protected float wide() {
		return 470.0F;
	}

	@Override
	protected float high() {
		return 290.0F;
	}

	@Override
	protected String[] hints() {
		return new String[] {Words.of("game.space"), Words.of("game.gears.play")};
	}

	private void take(int i) {
		if (this.over() || this.right) {
			return;
		}

		this.touched = true;

		if (this.taken < 0) {
			this.taken = i;
			this.host.note("pin", 0.9F, 0.5F);
			return;
		}

		if (this.taken != i) {
			int other = this.on[i];
			this.on[i] = this.on[this.taken];
			this.on[this.taken] = other;
			// (Each glides to where it belongs now.)
			this.slide[i] = this.taken - i;
			this.slide[this.taken] = i - this.taken;
			this.host.sound("voyage.ui_tick", 0.6F, 0.7F);
			this.plays = -1.0F;
			this.right = java.util.stream.IntStream.range(0, this.on.length).allMatch(k -> this.on[k] == k);

			if (this.right) {
				this.wait = 0.55F;
			}
		}

		this.taken = -1;
	}

	private void begin() {
		if (!this.over()) {
			this.touched = true;
			this.plays = 0.0F;
			this.note = -1;
		}
	}

	@Override
	protected boolean key(int key) {
		if (key == GLFW.GLFW_KEY_SPACE) {
			if (!this.right) {
				if (this.plays >= 0.0F) {
					this.plays = -1.0F;
				} else {
					this.begin();
				}
			}

			return true;
		}

		return false;
	}

	@Override
	protected String first() {
		return "gear.0";
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		int n = this.on.length;

		if (this.wait > 0.0F) {
			this.wait -= this.passed;

			if (this.wait <= 0.0F) {
				this.begin();
			}
		}

		float all = 0.0F;

		for (float[] piece : this.pieces) {
			all += beats(piece);
		}

		this.run(all);
		float strip = Math.clamp((y1 - y0) * 0.28F, 34.0F, 60.0F);
		float unit = (x1 - x0 - 12.0F) / all;
		float lx = x0 + 6.0F;
		// The strip: stiff paper with holes.
		ink.glass(x0, y0, x1, y0 + strip, 3.0F, Ink.tone(0xD9CDA8, 0.92F), Ink.tone(0xB9A97E, 0.92F));

		for (int k = 0; k < (x1 - x0) / 8.0F - 1; k++) {
			ink.spot(x0 + 5.0F + k * 8.0F, y0 + 2.6F, 0.9F, Ink.tone(0x2B2A20, 0.45F));
			ink.spot(x0 + 5.0F + k * 8.0F, y0 + strip - 2.6F, 0.9F, Ink.tone(0x2B2A20, 0.45F));
		}

		float[] from = new float[n + 1];
		float at = 0.0F;

		for (int i = 0; i < n; i++) {
			from[i] = at;
			float b = at;

			for (int k = 0; k < this.pieces[i].length; k += 2) {
				float hy = y0 + strip / 2.0F - this.pieces[i][k] / 8.0F * (strip / 2.0F - 7.0F);
				float hx = lx + b * unit;
				float w = this.pieces[i][k + 1] * unit;
				boolean now = this.plays >= b && this.plays < b + this.pieces[i][k + 1];
				ink.fill(hx + 1.0F, hy - 1.7F, hx + w - 2.0F, hy + 1.7F, now ? Ink.tone(0xE8882A, 1.0F) : Ink.tone(0x1C2422, 0.88F));
				b += this.pieces[i][k + 1];
			}

			at = b;

			if (i > 0) {
				for (float d = y0 + 5.0F; d < y0 + strip - 5.0F; d += 4.0F) {
					ink.down(lx + from[i] * unit - 0.6F, d, d + 2.0F, Ink.tone(0x2B2A20, 0.55F));
				}
			}
		}

		from[n] = at;

		if (this.plays >= 0.0F) {
			float hx = lx + Math.min(this.plays, all) * unit;
			ink.line(hx, y0 - 1.0F, hx, y0 + strip + 1.0F, 1.0F, Ink.tone(0xE8882A, 0.95F));
		}

		// The wheels, each below its part of the strip.
		float gy = (y0 + strip + y1) / 2.0F + 2.0F;
		float room = (y1 - y0 - strip) / 2.0F - 7.0F;
		ink.line(x0 + 2.0F, gy, x1 - 2.0F, gy, 3.0F, Ink.tone(0x2A3F40, 1.0F));
		ink.line(x0 + 2.0F, gy - 0.8F, x1 - 2.0F, gy - 0.8F, 0.8F, Ink.tone(SALT, 0.35F));
		float most = (x1 - x0) / n / 2.0F - 2.5F;
		float step = (x1 - x0) / n;

		for (int pass = 0; pass < 2; pass++) {
			for (int i = 0; i < n; i++) {
				if (pass == 1 == (i == this.taken)) {
					float gx = x0 + (i + 0.5F) * step;
					this.gear(i, gx, gy, Math.min(room, most), lx + (from[i] + from[i + 1]) / 2.0F * unit, y0 + strip, step);
				}
			}
		}
	}

	private void run(float all) {
		if (this.plays < 0.0F) {
			return;
		}

		this.plays += this.passed / BEAT;
		this.spin += this.passed * 70.0F;
		float b = 0.0F;
		int k = 0;

		for (int i = 0; i < this.on.length; i++) {
			float[] piece = this.pieces[this.on[i]];

			for (int m = 0; m < piece.length; m += 2) {
				if (this.plays >= b && k > this.note) {
					this.note = k;
					this.host.note("box", (float) Math.pow(2.0, (piece[m] + 3.0F) / 12.0), 0.85F);
				}

				b += piece[m + 1];
				k++;
			}
		}

		if (this.plays >= all + 0.6F) {
			this.plays = -1.0F;

			if (this.right) {
				this.win();
			}
		}
	}

	/** Whether the wheel on that axle plays now. */
	private boolean sounds(int axle) {
		float b = 0.0F;

		for (int i = 0; i < axle; i++) {
			b += beats(this.pieces[this.on[i]]);
		}

		return this.plays >= b && this.plays < b + beats(this.pieces[this.on[axle]]);
	}

	private void gear(int i, float x, float y, float most, float part, float above, float step) {
		Ink ink = this.ink;
		int piece = this.on[i];
		float r = most * (0.74F + 0.065F * beats(this.pieces[piece]));
		boolean now = this.plays >= 0.0F && this.sounds(i);
		boolean fits = piece == i;
		boolean at = this.box("gear." + i, x - step / 2.0F + 1.0F, y - most - 3.0F, x + step / 2.0F - 1.0F, y + most + 3.0F, () -> this.take(i));
		boolean taken = this.taken == i;
		float near = this.lit("near." + i, (at || taken) && !this.over());
		// A thread up to its part of the strip.
		ink.line(x, y - most - 2.0F, Ink.tone(SALT, 0.25F), part, above + 1.0F, Ink.tone(SALT, 0.10F), 0.7F);
		this.slide[i] *= (float) Math.exp(-this.passed * 9.0F);
		x += this.slide[i] * step;
		y -= (taken ? 5.0F + (float) Math.sin(this.time * 5.0F) * 0.8F : 0.0F) + Math.abs((float) Math.sin(this.slide[i] * Math.PI)) * 8.0F;
		float shake = now && !fits ? (float) Math.sin(this.time * 70.0F) * 0.7F : 0.0F;
		x += shake;
		float bright = this.lit("now." + i, now);
		int brass = Ink.mix(0x8A6A34, 0xD9A24A, 0.35F + 0.65F * Math.max(bright, near * 0.5F));

		if (near + bright > 0.01F) {
			ink.glow(x, y, r * 1.55F, Ink.tone(now && !fits ? RUST : LAMP, 0.30F * Math.max(near, bright)));
		}

		int teeth = 14 + piece % 3 * 2;
		float turn = (i % 2 == 0 ? 1 : -1) * (this.spin + piece * 7.0F);
		ink.push().move(x, y).turn(turn);

		for (int k = 0; k < teeth; k++) {
			ink.push().turn(k * 360.0F / teeth);
			ink.quad(r * 0.93F, -r * 0.085F, Ink.tone(brass, 1.0F), r * 1.08F, -r * 0.05F, Ink.tone(brass, 1.0F), r * 1.08F, r * 0.05F, Ink.tone(brass, 1.0F), r * 0.93F, r * 0.085F, Ink.tone(brass, 1.0F));
			ink.pop();
		}

		ink.pop();
		ink.disc(x, y, r * 0.96F, Ink.tone(Ink.mix(brass, 0xFFE9B8, 0.18F), 1.0F), Ink.tone(Ink.mix(brass, 0x000000, 0.25F), 1.0F));
		ink.disc(x, y, r * 0.80F, Ink.tone(0x15302F, 1.0F), Ink.tone(0x0D2222, 1.0F));
		ink.ring(x, y, r * 0.80F, 0.7F, Ink.tone(0x2B2010, 0.8F));
		// Its piece of the tune as pins.
		float b = 0.0F;
		float all = beats(this.pieces[piece]);
		float w = r * 1.12F;

		for (int k = 0; k < this.pieces[piece].length; k += 2) {
			float length = this.pieces[piece][k + 1] / all * w;
			float px = x - w / 2.0F + b / all * w;
			float py = y - this.pieces[piece][k] / 8.0F * r * 0.42F;
			ink.line(px + 1.0F, py, px + length - 1.0F, py, 2.1F, Ink.tone(now ? fits ? 0xFFE9B8 : 0xFFB4A0 : 0xE8D9AE, 1.0F));
			b += this.pieces[piece][k + 1];
		}

		this.lamp(x, y + most + 4.5F, 1.6F, this.over() || now && fits ? 1.0F : 0.0F);
	}

	@Override
	public void solveForTest() {
		for (int i = 0; i < this.on.length; i++) {
			for (int k = i + 1; k < this.on.length; k++) {
				if (this.on[i] != i && this.on[k] == i) {
					this.taken = -1;
					this.take(i);
					this.take(k);
				}
			}
		}
	}
}
