package com.phiro.sabercraft.client.planet;

import java.util.function.BiPredicate;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.planet.Surge;

/** Development tool: the skin of water of {@link Surges} for the preview without a game. */
public final class SurgePeek {
	private SurgePeek() {
	}

	public static void paint(MeshBuilder b, Surge surge, double surface, BiPredicate<Double, Double> wet) {
		int wetCells = 0;

		for (double x = surge.x() - 24; x < surge.x() + 24; x++) {
			wetCells += wet.test(x, surge.z()) ? 1 : 0;
		}

		Surges.paint(b, new Surges.Skin(surge.x(), surge.z(), surface, wet, 0.55F), surge.waves(1.0), 7.0);
		System.out.println("  " + wetCells + " wet of 48, " + b.quads() + " faces of water");
	}
}
