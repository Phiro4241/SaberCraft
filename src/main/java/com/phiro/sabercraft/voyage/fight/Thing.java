package com.phiro.sabercraft.voyage.fight;

import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: a thing that can be struck to pieces: it does nothing but break. */
public final class Thing implements Brain {
	private final @Nullable Consumer<VoyageSession> then;

	public Thing(@Nullable Consumer<VoyageSession> then) {
		this.then = then;
	}

	@Override
	public void tick(VoyageSession s, Actor actor) {
	}

	@Override
	public float struck(VoyageSession s, Actor actor, Hit hit) {
		actor.react(1, Body.yaw(hit.from().x - actor.x, hit.from().z - actor.z), s.time());
		s.effect("sparks", actor.pos().add(0.0, actor.height * actor.scale * 0.6, 0.0), 0.8);
		return hit.damage();
	}

	@Override
	public void fell(VoyageSession s, Actor actor, Hit hit) {
		s.fall(actor);
		actor.remember("fell", 0.0);
		s.effect("sparks", actor.pos().add(0.0, actor.height * actor.scale * 0.5, 0.0), 1.6);
		s.sound("voyage.coupling_burst", actor.pos(), 1.0F, 1.0F);

		if (this.then != null) {
			this.then.accept(s);
		}
	}
}
