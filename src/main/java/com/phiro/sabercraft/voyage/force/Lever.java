package com.phiro.sabercraft.voyage.force;

import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: a place of the world the Force can work on from afar: a lever, a latch, a counterweight. It is drawn as a faint light. */
public final class Lever {
	public final String id;
	public final Where where;
	final String quest;
	private final Consumer<VoyageSession> then;
	private boolean pulls = true;
	private boolean pushes = true;
	private boolean again;
	private boolean used;
	private double range = 16.0;

	public Lever(String id, Where where, String quest, Consumer<VoyageSession> then) {
		this.id = id;
		this.where = where;
		this.quest = quest;
		this.then = then;
	}

	/** Only a pull moves it. */
	public Lever pull() {
		this.pushes = false;
		return this;
	}

	/** Only a push moves it. */
	public Lever push() {
		this.pulls = false;
		return this;
	}

	/** It can be moved again and again. */
	public Lever again() {
		this.again = true;
		return this;
	}

	/** From how far (16). */
	public Lever range(double range) {
		this.range = range;
		return this;
	}

	public String quest() {
		return this.quest;
	}

	public Vec3 at() {
		return this.where.at();
	}

	public boolean ready() {
		return !this.used;
	}

	public double range() {
		return this.range;
	}

	public boolean takes(boolean push) {
		return !this.used && (push ? this.pushes : this.pulls);
	}

	/** It moves. */
	public void work(VoyageSession s) {
		this.used = !this.again;
		s.sound("voyage.grate", this.at(), 0.7F, 1.3F);
		s.effect("dust", this.at(), 0.4);
		s.asQuest(this.quest, () -> this.then.accept(s));
	}
}
