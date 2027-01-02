package com.phiro.sabercraft.client.voyage.ui;

import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: something large on a rope in the fog: winding it in draws the rope tight, letting go
 * eases it. When the thing below pulls, one gives; when it rests, one takes. Too tight, and the rope
 * runs out again a good way.
 */
final class HookGame extends GameSheet {
	private float far = 0.78F;
	private float tight = 0.4F;
	private boolean winding;
	private float slips = -1.0F;
	private int slipped;
	private float drum;
	/** How hard it pulls (0..1), what it will do next and when. */
	private float pull;
	private float wants;
	private float until = 1.6F;
	private float sway;
	private float ease = 1.0F;

	HookGame(CompoundTag tag) {
		super(tag);
	}

	@Override
	protected float wide() {
		return 400.0F;
	}

	@Override
	protected String[] hints() {
		return new String[] {Words.of("game.space"), Words.of("game.hook.wind")};
	}

	@Override
	protected boolean key(int key) {
		if (go(key) || key == GLFW.GLFW_KEY_W || key == GLFW.GLFW_KEY_E) {
			this.winding = true;
			this.touched = true;
			return true;
		}

		return false;
	}

	@Override
	protected void keyUp(int key) {
		if (go(key) || key == GLFW.GLFW_KEY_W || key == GLFW.GLFW_KEY_E) {
			this.winding = false;
		}
	}

	@Override
	protected boolean grab(float x, float y, int button) {
		this.winding = true;
		this.touched = true;
		return true;
	}

	@Override
	protected void letGo(float x, float y) {
		this.winding = false;
	}

	private void live() {
		float dt = this.passed;

		if (this.over()) {
			this.pull *= 0.95F;
			this.far = Math.max(-0.12F, this.far - dt * 0.12F);
			this.tight += (0.4F - this.tight) * dt * 2.0F;
			return;
		}

		this.until -= dt;

		if (this.until <= 0.0F) {
			boolean calm = this.wants > 0.3F;
			this.wants = calm ? 0.06F : 0.55F + 0.12F * this.level + this.random.nextFloat() * 0.15F;
			this.until = calm ? 1.7F + this.random.nextFloat() * 1.4F : 1.1F + this.level * 0.2F + this.random.nextFloat() * 0.7F;
		}

		this.pull += (this.wants - this.pull) * Math.min(1.0F, dt * 3.4F);
		this.sway += dt * (0.6F + this.pull * 2.4F);

		if (this.slips >= 0.0F) {
			this.slips += dt;
			this.far = Math.min(0.92F, this.far + dt * 0.34F);
			this.tight += (0.25F - this.tight) * dt * 6.0F;
			this.drum -= dt * 900.0F;

			if (this.slips > 0.6F) {
				this.slips = -1.0F;
			}

			return;
		}

		boolean winds = this.winding && this.touched;
		float up = winds ? (0.34F + this.pull * 0.95F) * this.ease : -0.62F + this.pull * 0.28F;
		this.tight = Math.clamp(this.tight + up * dt, 0.06F, 1.05F);

		if (winds) {
			float speed = 0.052F + 0.05F * Math.min(1.0F, this.tight / 0.5F) - this.pull * 0.035F;
			this.far -= dt * speed * (1.5F - this.level * 0.12F);
			this.drum += dt * 260.0F;
		} else if (this.touched) {
			this.far = Math.min(0.92F, this.far + dt * (0.008F + 0.045F * this.pull));
			this.drum -= dt * 160.0F * this.pull;
		}

		if (this.tight >= 1.0F) {
			this.slips = 0.0F;
			this.host.sound("voyage.rope_creak", 0.9F, 1.5F);

			if (++this.slipped % 2 == 0) {
				this.fail();
				this.ease *= 0.84F;
			}
		}

		if (this.far <= 0.05F) {
			this.win();
		}
	}

	@Override
	protected void tick() {
		if (this.winding && !this.over() && this.slips < 0.0F && Math.round(this.time * 20.0F) % 7 == 0) {
			this.host.sound("voyage.winch", 0.22F, 0.8F + this.tight * 0.5F);
		}
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		this.live();
		float meter = 26.0F;
		float w1 = x1 - meter - 8.0F;
		float fog = y0 + (y1 - y0) * 0.30F;
		ink.clip(x0, y0, w1, y1);
		ink.fall(x0, y0, w1, fog, Ink.tone(0x0A1B24, 1.0F), Ink.tone(0x1D4C52, 1.0F));
		ink.fall(x0, fog, w1, y1, Ink.tone(0x2A7A78, 1.0F), Ink.tone(0x03151A, 1.0F));

		for (int i = 0; i < 26; i++) {
			ink.spot(x0 + part(i * 3 + 60) * (w1 - x0), y0 + part(i * 3 + 61) * (fog - y0) * 0.7F, 0.5F, Ink.tone(SALT, 0.3F + 0.3F * (float) Math.sin(this.time + i)));
		}

		float boat = x0 + (w1 - x0) * 0.24F;
		float rock = (float) Math.sin(this.time * 1.3F) * 1.2F + this.tight * 3.0F;
		float hx = boat + 25.0F;
		float hy = fog - 9.0F + rock;
		// What hangs on it: a shadow, larger the nearer it comes.
		float deep = fog + 12.0F + (y1 - fog - 20.0F) * Math.max(0.0F, this.far);
		float bx = x0 + (w1 - x0) * (0.58F + 0.17F * (float) Math.sin(this.sway)) + this.pull * 10.0F;
		float size = (1.0F - 0.35F * Math.max(0.0F, this.far)) * (y1 - y0) * 0.24F;
		this.beast(bx, deep, size);
		// The rope.
		float slack = Math.max(0.0F, 0.75F - this.tight) * 34.0F;
		float tremble = this.tight > 0.75F ? (float) Math.sin(this.time * 80.0F) * (this.tight - 0.75F) * 5.0F : 0.0F;
		int tone = Ink.mix(0xE8D9AE, RUST, Math.clamp((this.tight - 0.72F) * 4.0F, 0.0F, 1.0F));
		float px = hx;
		float py = hy;

		for (int i = 1; i <= 16; i++) {
			float t = i / 16.0F;
			float nx = hx + (bx - size * 0.55F - hx) * t + (float) Math.sin(t * Math.PI) * tremble;
			float ny = hy + (deep - hy) * t + (float) Math.sin(t * Math.PI) * slack;
			ink.line(px, py, nx, ny, 1.1F + this.tight * 0.5F, Ink.tone(tone, ny > fog ? 0.75F : 1.0F));
			px = nx;
			py = ny;
		}

		// The fog's surface before it, and the boat on it.
		for (int band = 0; band < 3; band++) {
			for (int i = 0; i < 24; i++) {
				float a = x0 + (w1 - x0) * i / 24.0F;
				float b = x0 + (w1 - x0) * (i + 1) / 24.0F;
				float ya = fog + band * 5.0F + (float) Math.sin(a * 0.05F + this.time * (0.8F + band * 0.3F) + band * 2.0F) * 2.4F;
				float yb = fog + band * 5.0F + (float) Math.sin(b * 0.05F + this.time * (0.8F + band * 0.3F) + band * 2.0F) * 2.4F;
				ink.quad(a, ya, Ink.tone(0x9FF0E4, 0.24F), b, yb, Ink.tone(0x9FF0E4, 0.24F), b, yb + 15.0F, Ink.tone(0x6FD8CC, 0.0F), a, ya + 15.0F, Ink.tone(0x6FD8CC, 0.0F));
			}
		}

		ink.push().move(boat, fog - 2.0F + rock).turn(this.tight * 5.0F + (float) Math.sin(this.time * 1.1F) * 1.6F);
		ink.area(new float[] {-30.0F, -8.0F, 28.0F, -9.0F, 21.0F, 3.0F, -22.0F, 3.0F}, Ink.tone(0x0B1A1C, 1.0F));
		ink.path(new float[] {-30.0F, -8.0F, 28.0F, -9.0F, 21.0F, 3.0F, -22.0F, 3.0F}, true, 0.8F, Ink.tone(SALT, 0.45F));
		ink.line(-14.0F, -8.0F, -14.0F, -25.0F, 1.4F, Ink.tone(0x0B1A1C, 1.0F));
		ink.glow(-14.0F, -27.0F, 26.0F, Ink.tone(LAMP, 0.55F));
		ink.spot(-14.0F, -27.0F, 2.2F, Ink.tone(0xFFE9B8, 1.0F));
		// Someone at the drum.
		ink.line(6.0F, -9.0F, 9.0F - this.tight * 6.0F, -20.0F, 3.4F, Ink.tone(0x0B1A1C, 1.0F));
		ink.spot(9.6F - this.tight * 6.5F, -23.0F, 2.6F, Ink.tone(0x0B1A1C, 1.0F));
		ink.push().move(17.0F, -12.0F).turn(this.drum);
		ink.spot(0.0F, 0.0F, 5.2F, Ink.tone(0x4A3A20, 1.0F));
		ink.ring(0.0F, 0.0F, 5.2F, 1.0F, Ink.tone(LAMP, 0.9F));
		ink.line(0.0F, 0.0F, 7.4F, 0.0F, 1.2F, Ink.tone(LAMP, 1.0F));
		ink.pop();
		ink.pop();
		ink.unclip();
		ink.frame(x0, y0, w1, y1, Ink.tone(SALT, 0.34F));

		// How tight the rope is: a glass that fills; the marks say where it holds.
		float mx = x1 - meter + 6.0F;
		float mh = y1 - y0;
		ink.glass(mx, y0, x1, y1, 4.0F, Ink.tone(0x0B2C32, 0.9F), Ink.tone(0x041418, 0.95F));
		ink.fall(mx + 2.0F, y0 + 2.0F, x1 - 2.0F, y0 + mh * 0.18F, Ink.tone(RUST, 0.55F), Ink.tone(RUST, 0.12F));
		float top = y1 - 2.0F - (mh - 4.0F) * Math.min(1.0F, this.tight);
		ink.fall(mx + 4.0F, top, x1 - 4.0F, y1 - 2.0F, Ink.tone(tone == 0xE8D9AE ? LAMP : tone, 1.0F), Ink.tone(EMBER, 0.55F));
		ink.glow((mx + x1) / 2.0F, top, 12.0F, Ink.tone(tone, 0.6F));

		for (int i = 1; i < 10; i++) {
			ink.across(mx, mx + (i % 5 == 0 ? 6.0F : 3.0F), y0 + mh * i / 10.0F, Ink.tone(SALT, 0.55F));
		}

		ink.edge(mx, y0, x1, y1, 4.0F, Ink.tone(this.tight > 0.82F ? RUST : SALT, 0.6F));
	}

	private void beast(float x, float y, float s) {
		Ink ink = this.ink;
		float beat = (float) Math.sin(this.time * (1.6F + this.pull * 5.0F));
		int dark = Ink.tone(0x041A1E, 0.88F);
		ink.glow(x, y, s * 1.7F, Ink.tone(0x7FF4E4, 0.14F + 0.22F * this.pull));
		ink.push().move(x, y).turn(-12.0F + 26.0F * this.pull);
		// A long body, two wings, a tail; a row of lights along its side.
		ink.area(new float[] {-s * 0.62F, 0.0F, -s * 0.30F, -s * 0.24F, s * 0.28F, -s * 0.22F, s * 0.78F, 0.0F, s * 0.28F, s * 0.24F, -s * 0.30F, s * 0.24F}, dark);
		ink.area(new float[] {-s * 0.12F, -s * 0.1F, s * 0.26F, -s * 0.1F, s * 0.34F, -s * (0.56F + 0.16F * beat), s * 0.10F, -s * (0.50F + 0.14F * beat)}, dark);
		ink.area(new float[] {-s * 0.12F, s * 0.1F, s * 0.26F, s * 0.1F, s * 0.34F, s * (0.56F - 0.16F * beat), s * 0.10F, s * (0.50F - 0.14F * beat)}, dark);
		ink.area(new float[] {s * 0.70F, 0.0F, s * 1.08F, -s * (0.24F + 0.1F * beat), s * 0.96F, 0.0F, s * 1.08F, s * (0.24F - 0.1F * beat)}, dark);

		for (int i = 0; i < 6; i++) {
			ink.spot(-s * 0.36F + i * s * 0.17F, 0.0F, s * 0.022F, Ink.tone(0x9FF8EA, 0.45F + 0.5F * this.pull));
		}

		ink.spot(-s * 0.44F, -s * 0.06F, s * 0.04F, Ink.tone(0xFFF0C8, 0.95F));
		ink.pop();

		if (this.pull > 0.35F) {
			for (int i = 0; i < 3; i++) {
				float t = (this.time * 1.4F + i / 3.0F) % 1.0F;
				ink.arc(x + s * 0.2F, y, s * (0.8F + t * 0.8F), -30.0F, 30.0F, 0.9F, Ink.tone(0x9FF8EA, 0.5F * (1.0F - t) * this.pull));
			}
		}
	}

	@Override
	public void solveForTest() {
		this.far = 0.04F;
		this.touched = true;
	}
}
