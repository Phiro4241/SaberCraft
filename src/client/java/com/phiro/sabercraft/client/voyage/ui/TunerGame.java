package com.phiro.sabercraft.client.voyage.ui;

import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: somewhere in the noise is a voice: two dials bend the bright line until it lies on the
 * pale one. The nearer, the slower the beating between the two tones and the clearer the voice.
 */
final class TunerGame extends GameSheet {
	private static final int LONG = 150;
	/** Pitch and strength (0..1): what is wanted, and where the dials stand. */
	private final float[] want = new float[2];
	private final float[] at = new float[2];
	private final float[] turns = new float[2];
	private final int dials;
	private int held = -1;
	private float locked;
	private float beat;
	private float drift;

	TunerGame(CompoundTag tag) {
		super(tag);
		this.dials = this.level < 2 ? 1 : 2;

		for (int i = 0; i < 2; i++) {
			this.want[i] = 0.15F + this.random.nextFloat() * 0.7F;
			this.at[i] = this.want[i] > 0.5F ? this.random.nextFloat() * 0.18F + 0.02F : 0.98F - this.random.nextFloat() * 0.18F;
		}

		if (this.dials == 1) {
			this.at[1] = this.want[1];
		}
	}

	@Override
	protected String[] hints() {
		return this.dials == 1 ? new String[] {"A D", Words.of("game.tuner.pitch")} : new String[] {"A D", Words.of("game.tuner.pitch"), "W S", Words.of("game.tuner.loud")};
	}

	private float off() {
		float o = Math.abs(this.at[0] - this.want[0] - this.drift);
		return this.dials == 1 ? o : Math.max(o, Math.abs(this.at[1] - this.want[1]) * 0.55F);
	}

	private float near() {
		return 0.016F + (3 - this.level) * 0.006F;
	}

	@Override
	protected boolean key(int key) {
		switch (key) {
			case GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_LEFT -> this.turns[0] = -1;
			case GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_RIGHT -> this.turns[0] = 1;
			case GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_DOWN -> this.turns[1] = -1;
			case GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_UP -> this.turns[1] = 1;
			default -> {
				return go(key);
			}
		}

		this.touched = true;
		return true;
	}

	@Override
	protected void keyUp(int key) {
		switch (key) {
			case GLFW.GLFW_KEY_A, GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_D, GLFW.GLFW_KEY_RIGHT -> this.turns[0] = 0;
			case GLFW.GLFW_KEY_S, GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_W, GLFW.GLFW_KEY_UP -> this.turns[1] = 0;
			default -> {
			}
		}
	}

	private float[] knob(int i, float x0, float y0, float x1, float y1) {
		float r = Math.min(27.0F, (y1 - y0) * 0.17F);
		float cx = this.dials == 1 ? (x0 + x1) / 2.0F : i == 0 ? x0 + (x1 - x0) * 0.32F : x0 + (x1 - x0) * 0.68F;
		return new float[] {cx, y1 - r - 5.0F, r};
	}

	private float[] room = new float[4];

	@Override
	protected boolean grab(float x, float y, int button) {
		for (int i = 0; i < this.dials; i++) {
			float[] k = this.knob(i, this.room[0], this.room[1], this.room[2], this.room[3]);

			if (Math.hypot(x - k[0], y - k[1]) < k[2] + 8.0F) {
				this.held = i;
				this.touched = true;
				return true;
			}
		}

		return true;
	}

	@Override
	protected void drag(float x, float y, float dx, float dy) {
		if (this.held >= 0 && !this.over()) {
			this.at[this.held] = Math.clamp(this.at[this.held] + (dx - dy) * 0.0042F, 0.0F, 1.0F);
		}
	}

	@Override
	protected void letGo(float x, float y) {
		this.held = -1;
	}

	@Override
	protected boolean wheel(float x, float y, float turns) {
		int i = 0;

		if (this.dials == 2) {
			float[] k = this.knob(1, this.room[0], this.room[1], this.room[2], this.room[3]);
			i = Math.hypot(x - k[0], y - k[1]) < k[2] + 14.0F ? 1 : 0;
		}

		if (!this.over()) {
			this.touched = true;
			this.at[i] = Math.clamp(this.at[i] + turns * 0.012F, 0.0F, 1.0F);
		}

		return true;
	}

	@Override
	protected void tick() {
		float off = this.off();
		this.beat += 1.0F;

		if (!this.over() && this.beat > 7.0F) {
			this.beat = 0.0F;
			// Two tones: the one looked for, and one's own.
			this.host.note("tone", 0.6F + this.want[0] * 0.8F, 0.16F + 0.24F * Math.max(0.0F, 1.0F - off * 6.0F));
			this.host.note("tone", 0.6F + this.at[0] * 0.8F, 0.22F);
		}
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		this.room = new float[] {x0, y0, x1, y1};

		if (!this.over()) {
			for (int i = 0; i < this.dials; i++) {
				this.at[i] = Math.clamp(this.at[i] + this.turns[i] * this.passed * 0.16F, 0.0F, 1.0F);
			}

			// (On the highest step the voice wanders a little.)
			this.drift = this.level == 3 ? 0.03F * (float) Math.sin(this.time * 0.35F) : 0.0F;
		}

		float off = this.off();
		boolean on = off < this.near();
		this.locked = this.over() ? 1.0F : Math.clamp(this.locked + (on ? this.passed / 1.1F : -this.passed / 0.5F), 0.0F, 1.0F);

		if (this.locked >= 1.0F && !this.over()) {
			this.win();
		}

		float[] k0 = this.knob(0, x0, y0, x1, y1);
		float low = k0[1] - k0[2] - 11.0F;
		float mid = (y0 + low) / 2.0F;
		float high = (low - y0) * 0.36F;
		// The pane.
		ink.glass(x0, y0, x1, low, 6.0F, Ink.tone(0x0A2F31, 0.95F), Ink.tone(0x041517, 0.95F));

		for (int i = 1; i < 12; i++) {
			ink.down(x0 + (x1 - x0) * i / 12.0F, y0 + 2.0F, low - 2.0F, Ink.tone(TEAL, i == 6 ? 0.18F : 0.07F));
		}

		for (int i = 1; i < 6; i++) {
			ink.across(x0 + 2.0F, x1 - 2.0F, y0 + (low - y0) * i / 6.0F, Ink.tone(TEAL, i == 3 ? 0.18F : 0.07F));
		}

		float clear = Math.clamp(1.0F - off * 5.0F, 0.0F, 1.0F);
		float[] pale = new float[LONG * 2];
		float[] mine = new float[LONG * 2];
		double run = this.time * 2.2;

		for (int i = 0; i < LONG; i++) {
			float t = i / (LONG - 1.0F);
			float x = x0 + 4.0F + t * (x1 - x0 - 8.0F);
			float fade = (float) Math.sin(Math.PI * Math.clamp(t * 1.06 - 0.03, 0.0, 1.0));
			fade = 0.25F + 0.75F * (float) Math.sqrt(Math.max(0.0F, fade));
			float noise = (part((int) (t * 311) + (int) (this.time * 20.0F) * 977) - 0.5F) * (1.0F - clear) * 0.55F;
			pale[i * 2] = x;
			pale[i * 2 + 1] = mid - high * fade * (wave(t, this.want[0] + this.drift, this.want[1], run) + noise);
			mine[i * 2] = x;
			mine[i * 2 + 1] = mid - high * fade * wave(t, this.at[0], this.at[1], run);
		}

		ink.path(pale, false, 2.4F, Ink.tone(SALT, 0.15F + 0.25F * clear));
		ink.path(pale, false, 1.0F, Ink.tone(SALT, 0.35F + 0.35F * clear));
		int tone = Ink.mix(TEAL, 0xFFD58A, this.locked);
		ink.path(mine, false, 4.0F, Ink.tone(tone, 0.22F));
		ink.path(mine, false, 1.3F, Ink.tone(tone, 1.0F));
		ink.edge(x0, y0, x1, low, 6.0F, Ink.tone(on ? LAMP : SALT, 0.45F + 0.5F * this.locked));

		// How sure it is: a bow of light that closes.
		if (this.locked > 0.01F) {
			ink.arc((x0 + x1) / 2.0F, y0 + 13.0F, 7.0F, -90.0F, -90.0F + 360.0F * this.locked, 1.4F, Ink.tone(LAMP, 1.0F));
		}

		for (int i = 0; i < this.dials; i++) {
			this.dialKnob(i, x0, y0, x1, y1);
		}
	}

	private static float wave(float t, float pitch, float loud, double run) {
		double f = 9.0 + pitch * 34.0;
		return (float) ((0.35 + 0.65 * loud) * (Math.sin((t - 0.5) * f + run) * 0.72 + Math.sin((t - 0.5) * f * 2.0 + run * 1.7) * 0.28 * Math.sin(t * 9.0 + run * 0.3)));
	}

	private void dialKnob(int i, float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		float[] k = this.knob(i, x0, y0, x1, y1);
		float r = k[2];
		float near = this.lit("knob." + i, this.held == i || this.turns[i] != 0.0F || Math.hypot(this.mx - k[0], this.my - k[1]) < r + 4.0F);
		ink.disc(k[0], k[1], r, Ink.tone(0x1D4649, 1.0F), Ink.tone(0x0A2226, 1.0F));
		ink.ring(k[0], k[1], r, 0.9F, Ink.mix(Ink.tone(SALT, 0.55F), Ink.tone(LAMP, 1.0F), near));

		for (int n = 0; n <= 20; n++) {
			double a = Math.toRadians(135 + n * 13.5);
			float l = n % 5 == 0 ? 4.0F : 2.2F;
			boolean past = n / 20.0F <= this.at[i];
			ink.line(k[0] + (r + 2.0F) * (float) Math.cos(a), k[1] + (r + 2.0F) * (float) Math.sin(a), k[0] + (r + 2.0F + l) * (float) Math.cos(a), k[1] + (r + 2.0F + l) * (float) Math.sin(a), 0.8F,
					Ink.tone(past ? LAMP : SALT, past ? 0.9F : 0.35F));
		}

		// Ribs round its edge turn with it.
		for (int n = 0; n < 24; n++) {
			double a = Math.toRadians(135 + this.at[i] * 270.0F + n * 15.0F);
			ink.line(k[0] + r * 0.84F * (float) Math.cos(a), k[1] + r * 0.84F * (float) Math.sin(a), k[0] + r * 0.97F * (float) Math.cos(a), k[1] + r * 0.97F * (float) Math.sin(a), 0.7F, Ink.tone(SALT, 0.22F));
		}

		double a = Math.toRadians(135 + this.at[i] * 270.0F);
		ink.disc(k[0], k[1], r * 0.66F, Ink.tone(0x29585A, 1.0F), Ink.tone(0x123438, 1.0F));
		ink.line(k[0] + r * 0.2F * (float) Math.cos(a), k[1] + r * 0.2F * (float) Math.sin(a), k[0] + r * 0.78F * (float) Math.cos(a), k[1] + r * 0.78F * (float) Math.sin(a), 1.8F, Ink.tone(0xFFE2A8, 1.0F));
		Icons.draw(ink, i == 0 ? "tune" : "resonance", k[0] + r + 9.0F, k[1] + r - 10.0F, 9.0F, Ink.tone(DIM, 1.0F), this.time);
	}

	@Override
	public void solveForTest() {
		this.at[0] = this.want[0] + this.drift;
		this.at[1] = this.want[1];
	}
}
