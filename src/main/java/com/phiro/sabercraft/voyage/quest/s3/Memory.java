package com.phiro.sabercraft.voyage.quest.s3;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: what the five memories share: the berth as it was, and the way into it and out again. */
final class Memory {
	/** The stones of the berth. */
	static final double F = 84.0;

	private Memory() {
	}

	/** A stage that is a memory: nothing else holds in it, and nothing on the screen says what to do but he himself. */
	static Quest.Stage stage(Quest quest, String id, int core, double hour, Where at) {
		return quest.stage(id).at(s -> at).held().empty().silent().hour(hour, true)
				.enter(s -> {
					s.showNow("oldquay.then", true);
					s.showNow("oldquay.lamp.lit", true);
					s.showNow("house.lit", hour > 17.0);

					if (!s.restored()) {
						s.tp(at);
					}

					Droid.in(s, core);
					s.tideNow();
					s.fade(0, 26, 30, "");
				})
				.tick(Droid::tick)
				.leave(s -> {
					Droid.out(s);
					s.showNow("oldquay.then", false);
					s.showNow("oldquay.lamp.lit", false);
					s.showNow("house.lit", false);

					for (Actor actor : java.util.List.copyOf(s.actors())) {
						if (actor.quest.equals("s3") && actor.key.startsWith("s3.")) {
							s.dismiss(actor.key);
						}
					}
				});
	}

	/** Into black, and what he saw next: the film shows it and leaves one where the core lay. */
	static void ends(VoyageSession s, String film) {
		if (s.has("tmp.s3.ends")) {
			return;
		}

		s.set("tmp.s3.ends");
		s.fade(18, 30, 0, "");
		s.sound("voyage.force_echo", null, 0.7F, 0.6F);
		s.after(20, () -> {
			s.unset("tmp.s3.ends");
			s.film(film, VoyageSession::next);
		});
	}

	/** Somebody (or something) of then; the label is what he calls them. */
	static Actor figure(VoyageSession s, String key, String look, double x, double z, float yaw, String label, int number) {
		Actor actor = s.cast(key, look, Where.map(x, F, z, yaw));
		actor.attentive = false;
		actor.name = label.isEmpty() ? "" : "s3.tag." + label;
		actor.state = number;
		// (What is to be done with them says so itself; whoever is to be spoken to has a talk of the stage's.)
		actor.talks = false;
		return actor;
	}

	static Actor crate(VoyageSession s, String key, int variant, double x, double y, double z, float yaw) {
		Actor crate = s.cast(key, "prop:crate_wood:" + variant, new Where(Where.PLANET, new Vec3(x, y, z), yaw));
		crate.attentive = false;
		crate.name = "";
		return crate;
	}

	/** Turned towards that yaw by so much at most. */
	static void turns(Actor actor, float yaw, float most) {
		actor.yaw += Math.clamp(net.minecraft.util.Mth.wrapDegrees(yaw - actor.yaw), -most, most);
		actor.headYaw = actor.yaw;
	}
}
