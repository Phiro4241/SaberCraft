package com.phiro.sabercraft.client.interior;

import org.joml.Vector3f;

/** Phase 34: what the people of the second chapter share with the first one's crew: its sabers and its droids. */
public final class CrewActors {
	private CrewActors() {
	}

	/** A plain saber's blade along y, a white core in its colour's glow. */
	public static void blade(MeshBuilder b, float from, float to, int colour) {
		CrewModels.blade(b, from, to, colour);
		b.layer(MeshBuilder.Layer.SOLID).worldLight().white().twoSided(false).noLight();
	}

	/**
	 * The ring saber as chapter one's boss has it: held by a fist at {@code fist}, its grip along
	 * {@code grip}, its first blade at rest along {@code blade}, the ring turned by {@code angle}
	 * (radians); {@code first} and {@code second}: how far the blades are out, {@code blur}: how much
	 * of a disc they draw while the ring spins. {@code eye}: the camera in the pen's base space.
	 */
	public static void ringSaber(MeshBuilder b, float[] fist, float[] grip, float[] blade, float angle, float first, float second, int colour, float blur, Vector3f eye) {
		InquisitorSaber.EYE.set(eye);
		InquisitorSaber.Hold at = InquisitorSaber.of(fist, grip, blade);
		float[] a = at.a();
		float out = InquisitorSaber.HAND;
		InquisitorSaber.draw(b, at.moved(a[0] * out, a[1] * out, a[2] * out), angle, first, second, colour, blur, 0.0F);
	}

	/** The astromech of chapter one. */
	public static void astromech(MeshBuilder b) {
		StoryModels.astromech(b);
	}

	/** The mouse droid of chapter one. */
	public static void mouse(MeshBuilder b) {
		StoryModels.mouse(b);
	}
}
