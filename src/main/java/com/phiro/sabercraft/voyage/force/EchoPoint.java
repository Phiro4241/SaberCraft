package com.phiro.sabercraft.voyage.force;

import java.util.function.Consumer;

import com.phiro.sabercraft.voyage.Where;

/** Phase 34: a place that remembers something: it shimmers until one has listened. */
public final class EchoPoint {
	public final String id;
	public final Where where;
	final String quest;
	final Consumer<EchoScene> scene;
	private boolean again;

	public EchoPoint(String id, Where where, String quest, Consumer<EchoScene> scene) {
		this.id = id;
		this.where = where;
		this.quest = quest;
		this.scene = scene;
	}

	/** One can listen to it as often as one likes. */
	public EchoPoint often() {
		this.again = true;
		return this;
	}

	public boolean again() {
		return this.again;
	}

	public String quest() {
		return this.quest;
	}

	/** What is played there, ready to begin. */
	public EchoScene open() {
		EchoScene open = new EchoScene(this);
		this.scene.accept(open);
		return open;
	}
}
