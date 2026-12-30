package com.phiro.sabercraft.client.render;

/** What was drawn of a piece of the world, and how fresh what it was drawn from was: the higher, the fresher. */
public interface Stamped {
	long sabercraft$stamp();

	void sabercraft$stamp(long stamp);
}
