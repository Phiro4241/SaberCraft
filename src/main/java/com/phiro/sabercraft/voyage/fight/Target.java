package com.phiro.sabercraft.voyage.fight;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;

/** Phase 34: whom a fighter has in mind: the player ({@code actor} null) or another actor. */
public record Target(@Nullable Actor actor) {
	public static final Target PLAYER = new Target(null);

	public boolean player() {
		return this.actor == null;
	}

	public Vec3 pos(VoyageSession s) {
		return this.actor == null ? s.pos() : this.actor.pos();
	}

	public Vec3 chest(VoyageSession s) {
		return this.actor == null ? s.pos().add(0.0, s.player().isShiftKeyDown() ? 0.9 : 1.15, 0.0) : this.actor.pos().add(0.0, this.actor.height * this.actor.scale * 0.65, 0.0);
	}

	public Vec3 eye(VoyageSession s) {
		return this.actor == null ? s.eye() : this.actor.eye();
	}

	public double radius() {
		return this.actor == null ? 0.3 : this.actor.radius * this.actor.scale;
	}

	/** Whether they are still about and on their feet. */
	public boolean stands(VoyageSession s) {
		return this.actor == null || !this.actor.down() && !this.actor.hidden && s.actor(this.actor.key) == this.actor && this.actor.place.equals(s.place());
	}
}
