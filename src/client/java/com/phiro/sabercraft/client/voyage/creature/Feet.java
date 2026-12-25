package com.phiro.sabercraft.client.voyage.creature;

import net.minecraft.util.Mth;

/**
 * Phase 34: feet that stand where they stand: each stays on its spot of the ground until its turn
 * comes, then swings to where it will be needed next. For beasts with stilts and for those with many
 * legs, at any speed, sideways and while turning.
 */
final class Feet {
	final int count;
	private final float[] homeX;
	private final float[] homeZ;
	/** (May be changed while it goes: from a walk to a gallop.) */
	final float[] offset;
	private final double[] x;
	private final double[] y;
	private final double[] z;
	private final double[] fromX;
	private final double[] fromY;
	private final double[] fromZ;
	private final double[] floor;
	private final int[] cycle;
	/** On the ground: below 0, else how far through the air (0..1). */
	private final float[] swing;
	private float phase;
	private boolean begun;
	/** Where they are in the beast's own space, and how high in the air (0..1). */
	final float[] ox;
	final float[] oy;
	final float[] oz;
	final float[] air;
	/** A foot that came down in this frame. */
	final boolean[] landed;
	/** How much of its time a foot stands, how far a step goes (own blocks), how high it lifts; how far from home it may stand. */
	float duty = 0.7F;
	float stride = 1.0F;
	float lift = 0.2F;
	float slack = 0.12F;
	/** Swings a second at least; how many may be in the air when it only shifts its weight. */
	float quick = 3.2F;
	int together = 1;
	/** How far ahead of its home a foot is set (in half steps). */
	float lead = 1.0F;

	/** Where each foot belongs (own space) and when in the round of steps it is its turn (0..1). */
	Feet(float[] homeX, float[] homeZ, float[] offset) {
		this.count = homeX.length;
		this.homeX = homeX;
		this.homeZ = homeZ;
		this.offset = offset;
		this.x = new double[this.count];
		this.y = new double[this.count];
		this.z = new double[this.count];
		this.fromX = new double[this.count];
		this.fromY = new double[this.count];
		this.fromZ = new double[this.count];
		this.floor = new double[this.count];
		this.cycle = new int[this.count];
		this.swing = new float[this.count];
		this.ox = new float[this.count];
		this.oy = new float[this.count];
		this.oz = new float[this.count];
		this.air = new float[this.count];
		this.landed = new boolean[this.count];
	}

	private static double ground(Beast b, double x, double z, double or) {
		double h = b.floor(x, z, 1.3 * b.scale, 1.6 * b.scale);
		return Double.isNaN(h) ? or : h;
	}

	/** One frame; {@code wide} and {@code far}: how much further out and to the front and back they stand than at home. */
	void step(Beast b, float wide, float far) {
		float speed = b.speed;
		float radius = 0.0F;

		for (int i = 0; i < this.count; i++) {
			radius = Math.max(radius, Math.abs(this.homeX[i]) + Math.abs(this.homeZ[i]));
		}

		float turning = b.turn * Mth.DEG_TO_RAD;
		float all = speed + Math.abs(turning) * radius * 0.7F;
		boolean moves = all > 0.09F;
		float rate = Math.min(all / this.stride, 6.0F);

		if (moves) {
			this.phase += rate * b.dt;
		}

		int up = 0;

		for (int i = 0; i < this.count; i++) {
			up += this.swing[i] >= 0.0F ? 1 : 0;
		}

		for (int i = 0; i < this.count; i++) {
			float hx = this.homeX[i] * wide;
			float hz = this.homeZ[i] * far;
			double homeX = b.x + b.worldX(hx, hz);
			double homeZ = b.z + b.worldZ(hx, hz);
			this.landed[i] = false;

			if (!this.begun || Math.abs(this.x[i] - homeX) + Math.abs(this.z[i] - homeZ) > 5.0 * b.scale + 1.0) {
				this.x[i] = homeX;
				this.z[i] = homeZ;
				this.y[i] = ground(b, homeX, homeZ, b.y);
				this.floor[i] = this.y[i];
				this.swing[i] = -1.0F;
				this.cycle[i] = Mth.floor(this.phase + this.offset[i] + 1.0F - this.duty);
			}

			double dx = homeX - this.x[i];
			double dz = homeZ - this.z[i];
			double off = Math.sqrt(dx * dx + dz * dz) / b.scale;

			if (this.swing[i] < 0.0F) {
				int turn = Mth.floor(this.phase + this.offset[i] + 1.0F - this.duty);
				boolean go = moves ? turn != this.cycle[i] : off > this.slack && up < this.together;

				if (go || off > this.stride * 0.9F + this.slack) {
					this.cycle[i] = turn;
					this.swing[i] = 0.0F;
					this.fromX[i] = this.x[i];
					this.fromY[i] = this.y[i];
					this.fromZ[i] = this.z[i];
					up++;
				}
			}

			if (this.swing[i] >= 0.0F) {
				// Where it will be needed: half the time it then stands ahead of home.
				float ahead = moves ? Math.min(this.duty / Math.max(0.2F, rate) * 0.5F, 0.7F) * this.lead : 0.0F;
				float a = turning * ahead;
				float tx = hx * Mth.cos(a) - hz * Mth.sin(a);
				float tz = hx * Mth.sin(a) + hz * Mth.cos(a);
				double toX = b.x + b.worldX(tx, tz) + b.vx * ahead;
				double toZ = b.z + b.worldZ(tx, tz) + b.vz * ahead;
				float before = this.swing[i];
				this.swing[i] += Math.max(this.quick, moves ? rate / (1.0F - this.duty) : 0.0F) * b.dt;
				float s = Math.min(1.0F, this.swing[i]);

				if (before == 0.0F || before < 0.6F && s >= 0.6F) {
					this.floor[i] = ground(b, toX, toZ, b.y);
				}

				float k = Beast.smooth(s);
				this.x[i] = this.fromX[i] + (toX - this.fromX[i]) * k;
				this.z[i] = this.fromZ[i] + (toZ - this.fromZ[i]) * k;
				// Up quickly, a short float, down on the spot.
				float high = Mth.sin(Mth.PI * (float) Math.pow(s, 0.8));
				this.air[i] = high;
				this.y[i] = this.fromY[i] + (this.floor[i] - this.fromY[i]) * k + high * this.lift * b.scale * (moves ? Math.min(1.0F, 0.45F + speed / this.stride * 0.6F) : 0.4F);

				if (this.swing[i] >= 1.0F) {
					this.swing[i] = -1.0F;
					this.air[i] = 0.0F;
					this.landed[i] = true;
					up--;
				}
			}

			this.own(b, i);
		}

		this.begun = true;
	}

	private void own(Beast b, int i) {
		float r = b.yaw * Mth.DEG_TO_RAD;
		float s = Mth.sin(r);
		float c = Mth.cos(r);
		float dx = (float) (this.x[i] - b.x) / b.scale;
		float dz = (float) (this.z[i] - b.z) / b.scale;
		this.ox[i] = dx * c + dz * s;
		this.oz[i] = -dx * s + dz * c;
		this.oy[i] = (float) (this.y[i] - b.y) / b.scale;
	}

	/** They hang in the air (carried, thrown, on its back): next time they stand they begin anew. */
	void free() {
		this.begun = false;
	}

	/** How much higher or lower than the beast's place its feet stand on the whole. */
	float ground() {
		float sum = 0.0F;

		for (int i = 0; i < this.count; i++) {
			sum += (float) (this.oy[i] - this.air[i] * this.lift);
		}

		return Mth.clamp(sum / this.count, -1.0F, 1.0F);
	}

	float phase() {
		return this.phase;
	}
}
