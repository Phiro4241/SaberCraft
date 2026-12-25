package com.phiro.sabercraft.client.voyage.ui;

import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: a door's lock: rings that turn, each with a gap. The tip goes one ring further in when it
 * is let go as the gap passes. A miss only sends it one ring back.
 */
final class SliceGame extends GameSheet {
	private final int rings;
	private final float[] angle;
	private final float[] speed;
	private final float[] gap;
	private int in;
	private int misses;
	private float hit = 9.0F;
	private float miss = 9.0F;
	/** Where the tip is (rings in), softly. */
	private float tip;

	SliceGame(CompoundTag tag) {
		super(tag);
		this.rings = 3 + Math.max(0, this.level - 1) + (this.level > 0 ? 0 : -1);
		this.angle = new float[this.rings];
		this.speed = new float[this.rings];
		this.gap = new float[this.rings];

		for (int i = 0; i < this.rings; i++) {
			this.angle[i] = this.random.nextFloat() * 360.0F;
			this.speed[i] = (i % 2 == 0 ? 1 : -1) * (62.0F + this.level * 13.0F + i * 11.0F + this.random.nextFloat() * 16.0F);
			this.gap[i] = 62.0F - this.level * 7.0F - i * 2.0F;
		}
	}

	@Override
	protected float wide() {
		return 300.0F;
	}

	@Override
	protected String[] hints() {
		return new String[] {Words.of("game.space"), Words.of("game.slice.go")};
	}

	private void strike() {
		if (this.over()) {
			return;
		}

		this.touched = true;
		float off = Math.abs(turned(this.angle[this.in], -90.0F));

		if (off < this.gap[this.in] / 2.0F + 3.0F) {
			this.hit = 0.0F;
			this.good(0.8F + this.in * 0.14F);

			if (++this.in == this.rings) {
				this.win();
			}
		} else {
			this.miss = 0.0F;
			this.host.sound("voyage.grate", 0.35F, 1.4F);
			this.in = Math.max(0, this.in - 1);

			if (++this.misses % 4 == 0) {
				this.fail();

				// (The lock grows tired, too.)
				for (int i = 0; i < this.rings; i++) {
					this.speed[i] *= 0.86F;
					this.gap[i] *= 1.12F;
				}
			}
		}
	}

	@Override
	protected boolean key(int key) {
		if (go(key) || key == GLFW.GLFW_KEY_E) {
			this.strike();
			return true;
		}

		return false;
	}

	@Override
	protected boolean grab(float x, float y, int button) {
		this.strike();
		return true;
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		this.hit += this.passed;
		this.miss += this.passed;
		float cx = (x0 + x1) / 2.0F;
		float cy = (y0 + y1) / 2.0F;
		float out = Math.min(x1 - x0, y1 - y0) / 2.0F - 7.0F;
		float core = out * 0.2F;
		float step = (out - core) / this.rings;
		float shake = this.miss < 0.3F ? (float) Math.sin(this.miss * 90.0F) * (0.3F - this.miss) * 9.0F : 0.0F;
		cx += shake;
		// The housing.
		ink.disc(cx, cy, out + 6.0F, Ink.tone(0x0B2B30, 0.9F), Ink.tone(0x051418, 0.9F));
		ink.ring(cx, cy, out + 6.0F, 0.9F, Ink.tone(SALT, 0.5F));

		for (int i = 0; i < 60; i++) {
			double a = Math.toRadians(i * 6);
			float l = i % 5 == 0 ? 3.2F : 1.6F;
			ink.line(cx + (out + 5.4F) * (float) Math.cos(a), cy + (out + 5.4F) * (float) Math.sin(a), cx + (out + 5.4F - l) * (float) Math.cos(a), cy + (out + 5.4F - l) * (float) Math.sin(a), 0.6F,
					Ink.tone(SALT, 0.35F));
		}

		for (int i = 0; i < this.rings; i++) {
			boolean done = i < this.in;
			boolean now = i == this.in && !this.over();

			if (!done && !this.over()) {
				this.angle[i] = (this.angle[i] + this.speed[i] * this.passed) % 360.0F;
			} else {
				// (Behind the tip the gaps stay open.)
				this.angle[i] += turned(this.angle[i], -90.0F) * (1.0F - (float) Math.exp(-this.passed * 10.0F));
			}

			float r = out - step * (i + 0.5F);
			float half = this.gap[i] / 2.0F;
			float lit = this.lit("ring." + i, now);
			int tone = done ? Ink.tone(LAMP, 0.75F) : Ink.mix(Ink.tone(0x4B7C7E, 0.75F), Ink.tone(0xBFE9DF, 0.95F), lit);
			ink.arc(cx, cy, r, this.angle[i] + half, this.angle[i] + 360.0F - half, step * 0.52F, Ink.tone(tone & 0xFFFFFF, (tone >>> 24) / 255.0F * 0.35F));
			ink.arc(cx, cy, r + step * 0.26F, this.angle[i] + half, this.angle[i] + 360.0F - half, 0.9F, tone);
			ink.arc(cx, cy, r - step * 0.26F, this.angle[i] + half, this.angle[i] + 360.0F - half, 0.9F, tone);

			for (int e = -1; e <= 1; e += 2) {
				double a = Math.toRadians(this.angle[i] + e * half);
				ink.line(cx + (r - step * 0.26F) * (float) Math.cos(a), cy + (r - step * 0.26F) * (float) Math.sin(a), cx + (r + step * 0.26F) * (float) Math.cos(a), cy + (r + step * 0.26F) * (float) Math.sin(a), 0.9F, tone);
			}

			if (now) {
				boolean open = Math.abs(turned(this.angle[i], -90.0F)) < half;
				ink.arc(cx, cy, r, this.angle[i] - half, this.angle[i] + half, step * 0.5F, Ink.tone(LAMP, open ? 0.34F : 0.12F));
			}
		}

		// The heart of it.
		float heart = this.glory();
		ink.glow(cx, cy, core * (1.6F + heart * 4.0F), Ink.tone(LAMP, 0.25F + 0.6F * heart));
		ink.spot(cx, cy, core * 0.62F, Ink.mix(Ink.tone(0x17383B, 1.0F), Ink.tone(0xFFE2A8, 1.0F), heart));
		ink.ring(cx, cy, core * 0.62F, 0.8F, Ink.tone(SALT, 0.6F));
		// The tip, from above.
		this.tip += (this.in - this.tip) * (1.0F - (float) Math.exp(-this.passed * 14.0F));
		float y = cy - out - 5.0F + step * this.tip;
		ink.line(cx, cy - out - 12.0F, cx, y, 2.6F, Ink.tone(0x22403F, 1.0F));
		ink.line(cx, cy - out - 12.0F, cx, y, 1.0F, Ink.tone(LAMP, 1.0F));
		ink.area(new float[] {cx - 3.4F, y - 1.5F, cx + 3.4F, y - 1.5F, cx, y + 4.0F}, Ink.tone(0xFFE2A8, 1.0F));
		float spark = Math.max(0.0F, 1.0F - this.hit / 0.35F);
		ink.glow(cx, y + 3.0F, 6.0F + 14.0F * spark, Ink.tone(LAMP, 0.45F + 0.5F * spark));
	}

	@Override
	public void solveForTest() {
		while (!this.over()) {
			this.angle[this.in] = -90.0F;
			this.strike();
		}
	}
}
