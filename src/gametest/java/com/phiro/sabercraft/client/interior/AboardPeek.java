package com.phiro.sabercraft.client.interior;

/** Lets the previews of the tests draw the Falcon's rooms (development tool, Phase 34). */
public final class AboardPeek {
	private AboardPeek() {
	}

	/** All rooms, and what moves in them as it is after so many seconds. */
	public static void rooms(MeshBuilder b, float seconds) {
		b.inside(true);
		FalconRooms.build(b);
		FalconRooms.animate(b, seconds);
		b.inside(false);
	}
}
