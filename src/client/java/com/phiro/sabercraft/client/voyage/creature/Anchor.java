package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.tiles.CreaturesTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;
import com.phiro.sabercraft.client.voyage.ActorView;

/**
 * Phase 34: what the rails of the hall hang on: a winch of white enamel bolted to the floor, a taut
 * cable from it up under the ceiling. Holds {@code rail:<y>:<in>}: how high its cable goes (in the
 * place it is in) and how far towards where it faces. State bit 1: it lies open (its collar glows
 * like embers instead of cold blue). Down: broken, the cable gone.
 */
final class Anchor extends Beast {
	private static final int BASE = 0;
	private static final int HEAD = 1;
	private static final int SHELL = 2;
	private static final int CABLE = 6;
	private static final int LOOSE = 7;
	private static final int COUNT = 8;

	private static final int COLD = 0;
	private static final int OPEN = 1;
	private static final int WOUND = 2;

	private static final int HELD = 1;
	private static final int TORN = 2;

	private static Hide hide;

	private float open;
	private String held = "";
	private double top = Double.NaN;
	private float in;

	Anchor(ActorView a) {
		super(a, COUNT);

		if (hide == null) {
			hide = make();
		}
	}

	@Override
	Hide hide() {
		return hide;
	}

	@Override
	float lightAt() {
		return 0.9F;
	}

	private static Hide make() {
		return Sculptor.make(s -> {
			int n = s.fine(18, 12, 7);
			// (The bones stand upright: z is up.)
			s.tile(CreaturesTiles.WARD_DARK).tint(0xB4B8C0).solid();
			s.tube(n, 0.6F).ring(BASE, 0.0F, 0.74F).ring(BASE, 0.09F, 0.74F).ring(BASE, 0.14F, 0.66F).ring(BASE, 0.2F, 0.5F).ring(BASE, 0.34F, 0.4F).ring(HEAD, 0.3F, 0.32F, 0.7F).ring(HEAD, 0.62F, 0.3F).ring(HEAD, 0.72F, 0.38F).ring(HEAD, 0.98F, 0.34F)
					.ring(HEAD, 1.1F, 0.2F).ring(HEAD, 1.24F, 0.16F).done().caps(true, true);

			// The core one sees when it lies open.
			s.tile(CreaturesTiles.WARD_GLOW).both(true);
			s.glow(COLD, 0x9CD8FF, 0.9F).tube(n, 0.3F).ring(HEAD, 0.4F, 0.325F).ring(HEAD, 0.55F, 0.325F).done();
			s.glow(OPEN, 0xFF8A3C, 1.0F).tube(n, 0.3F).ring(HEAD, 0.34F, 0.33F).ring(HEAD, 0.6F, 0.335F).done();
			s.solid();

			for (int i = 0; i < 4; i++) {
				int bone = SHELL + i;
				// Four shells round it; they fold away.
				s.tile(CreaturesTiles.WARD_SHELL).tint(0xFFFFFF, 0xC8CED6).both(true);
				s.surface(s.fine(6, 4, 2), s.fine(5, 3, 2), 1.0F, 1.0F, (u, v, out) -> {
					float a = (u - 0.5F) * 1.42F;
					float r = 0.45F + 0.06F * Mth.sin(v * Mth.PI) - v * 0.1F;
					out[0] = Mth.sin(a) * r;
					out[1] = v * 0.78F;
					out[2] = Mth.cos(a) * r - 0.45F;
					out[3] = bone;
				});

				if (s.near()) {
					s.tile(CreaturesTiles.WARD_ROD).tint(0x9AA0AA).solid();
					float a = (i + 0.5F) * Mth.HALF_PI;
					s.tube(6, 0.3F).ring(BASE, Mth.sin(a) * 0.62F, Mth.cos(a) * 0.62F, 0.08F, 0.05F, 0.05F, 0.05F).ring(BASE, Mth.sin(a) * 0.62F, Mth.cos(a) * 0.62F, 0.17F, 0.05F, 0.05F, 0.05F).done().caps(false, true);
				}
			}

			s.solid().when(HELD).tile(CreaturesTiles.WARD_ROD).tint(0xA8AEB8).tube(s.fine(6, 5, 4), 1.2F).ring(CABLE, 0.0F, 0.05F).ring(CABLE, 1.0F, 0.05F).done();
			s.when(TORN).tile(CreaturesTiles.WARD_ROD).tint(0x80868E).tube(s.fine(6, 5, 4), 0.5F).ring(HEAD, 0.0F, 0.0F, 1.2F, 0.05F, 0.05F, 0.05F).ring(LOOSE, 0.0F, 0.0F, 0.35F, 0.048F, 0.048F, 0.048F).ring(LOOSE, 0.05F, -0.25F, 0.7F, 0.044F, 0.044F, 0.044F)
					.ring(LOOSE, 0.0F, -0.62F, 0.82F, 0.04F, 0.04F, 0.04F).ring(LOOSE, -0.1F, -0.95F, 0.62F, 0.03F, 0.03F, 0.03F).done();
			s.tile(CreaturesTiles.GLOW_CRACK).glow(WOUND, 0xFFA04A, 1.0F).both(true).tube(n, 0.5F).ring(HEAD, 0.62F, 0.31F).ring(HEAD, 0.73F, 0.39F).ring(HEAD, 0.97F, 0.35F).done();
			s.tile(PeopleTiles.GLOW_SOFT).glow(WOUND, 0xFFB060, 0.7F).both(true).picture(LOOSE, -0.1F, -0.95F, 0.62F, 0.0F, 0.0F, 1.0F, 0.22F, 0.22F);
			s.when(0).solid();
		});
	}

	@Override
	void pose(ActorView a) {
		if (!a.held().equals(this.held)) {
			this.held = a.held();
			this.top = Double.NaN;
			this.in = 0.0F;
			String[] parts = this.held.split(":");

			if (parts.length > 1 && parts[0].equals("rail")) {
				try {
					this.top = Double.parseDouble(parts[1]);
					this.in = parts.length > 2 ? Float.parseFloat(parts[2]) : 0.0F;
				} catch (NumberFormatException e) {
					this.top = Double.NaN;
				}
			}
		}

		Bones b = this.bones;
		float t = this.t;
		this.open = this.to(this.open, (a.state() & 1) != 0 || this.dead, 2.2F, 2.0F);
		float shake = this.hit * sin(t * 60.0F) * 1.6F;
		b.one(BASE, 0.0F, 0.0F, 0.0F);
		b.pitch(BASE, -90.0F);
		b.child(BASE, HEAD, 0.0F, 0.0F, 0.0F);
		b.pitch(HEAD, shake + this.down * 13.0F);
		b.yaw(HEAD, shake * 0.6F + this.down * 9.0F);

		for (int i = 0; i < 4; i++) {
			b.one(SHELL + i, 0.0F, 0.24F, 0.0F);
			b.yaw(SHELL + i, i * 90.0F + 45.0F);
			b.child(SHELL + i, SHELL + i, 0.0F, 0.0F, 0.45F);
			b.pitch(SHELL + i, smooth(this.open) * (62.0F + 4.0F * sin(t * 1.7F + i)) + this.down * 24.0F);
		}

		float[] p = new float[3];
		b.point(HEAD, 0.0F, 0.0F, 1.2F, p);
		boolean cable = !this.dead && !Double.isNaN(this.top);

		if (cable) {
			float high = (float) (this.top - a.y);
			// (Under load: it hums.)
			float hum = sin(t * 31.0F) * 0.006F;
			float far = b.aim(CABLE, p[0] + hum, p[1], p[2], 0.0F, high, this.in, 0.0F, 0.0F, 1.0F);
			b.scale(CABLE, 1.0F, 1.0F, far);
		} else {
			b.one(CABLE, 0.0F, 0.0F, 0.0F);
		}

		b.child(HEAD, LOOSE, 0.0F, 0.0F, 1.0F);
		b.roll(LOOSE, sin(t * 1.3F) * 6.0F);
		Hide.Look look = this.look;
		look.groups = 1 | (cable ? 1 << HELD : 1 << TORN);
		look.bright[COLD] = (1.0F - this.open) * 0.8F;
		look.deep[COLD] = 0.3F;
		look.rate[COLD] = 0.4F;
		look.bright[OPEN] = this.dead ? 0.0F : this.open;
		look.deep[OPEN] = 0.5F;
		look.rate[OPEN] = 1.1F;
		look.bright[WOUND] = this.dead ? 0.5F + 0.5F * Sculptor.hash(this.seed, Mth.floor(t * 12.0F)) : Math.max(0.0F, 0.8F - a.health() * 0.8F);
	}
}
