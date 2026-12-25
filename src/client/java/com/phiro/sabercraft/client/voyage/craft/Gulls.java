package com.phiro.sabercraft.client.voyage.craft;

import org.joml.Vector3f;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;

/** Phase 34: a flock of the harbour's gulls (six wings each) that circles in the wind; zero: the middle of their circle. */
final class Gulls {
	private Gulls() {
	}

	static void draw(MeshBuilder b, int count, int detail, float seconds, int seed) {
		b.layer(Layer.SOLID).worldLight().fit(InteriorAtlas.WHITE).twoSided(true);

		for (int i = 0; i < Math.min(14, count); i++) {
			double k = i * 2.399 + seed;
			double r = 7.0 + 5.5 * Math.sin(k * 1.7) + 2.5 * Math.sin(seconds * 0.23 + k);
			double turn = seconds * (0.42 + 0.06 * Math.sin(k * 3.1)) + k;
			double x = Math.cos(turn) * r + 4.0 * Math.sin(seconds * 0.11 + i * 0.3);
			double z = Math.sin(turn) * r + 4.0 * Math.cos(seconds * 0.09 + i * 0.3);
			double y = 3.0 * Math.sin(k * 5.3) + 1.6 * Math.sin(seconds * 0.5 + k * 2.0);
			// They beat their wings in bursts and glide between.
			double burst = Math.sin(seconds * 0.7 + k * 4.0);
			float beat = burst > 0.1 ? (float) Math.sin(seconds * 15.0 + k) * 32.0F : 9.0F;
			b.push().translate(x, y, z).rotateY((float) -Math.toDegrees(turn)).rotateZ(16.0F);
			b.colour(0xF0EEE6).box(-0.05, -0.05, -0.26, 0.05, 0.05, 0.22);

			if (detail > 0) {
				b.colour(0xE0A048).box(-0.02, -0.02, 0.22, 0.02, 0.01, 0.33);
				b.colour(0x8E979C).box(-0.07, -0.01, -0.42, 0.07, 0.0, -0.24);
			}

			for (int side = -1; side <= 1; side += 2) {
				for (int w = 0; w < (detail > 0 ? 3 : 1); w++) {
					float a = (float) Math.toRadians(beat * (1.0F - w * 0.28F) + w * 7.0F);
					float span = 0.62F - w * 0.14F;
					float z0 = 0.13F - w * 0.13F;
					Vector3f root = new Vector3f(side * 0.04F, 0.02F, z0);
					Vector3f back = new Vector3f(side * 0.04F, 0.02F, z0 - 0.13F);
					Vector3f tip = new Vector3f(side * (0.04F + span * (float) Math.cos(a)), 0.02F + span * (float) Math.sin(a), z0 - 0.10F);
					Vector3f tipBack = new Vector3f(tip).add(-side * 0.08F, 0.0F, -0.08F);
					b.colour(w == 0 ? 0xE8E6DE : 0xB9BFC2).quad(root, tip, tipBack, back, 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
				}
			}

			b.pop();
		}

		b.twoSided(false).white();
	}
}
