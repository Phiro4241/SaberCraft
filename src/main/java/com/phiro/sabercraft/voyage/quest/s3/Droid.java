package com.phiro.sabercraft.voyage.quest.s3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Voyage;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: inside a loading droid: taller, slow, no jumps, his arms before one's eyes and his words
 * below them ({@code DroidEye} on the client). It ends with the memory, whichever way that ends.
 */
final class Droid {
	static final String ON = "tmp.s3.droid";
	/** What the arms do (see {@code droidarms} on the client). */
	static final int IDLE = 0;
	static final int CARRY = 1;
	static final int ROPE = 2;
	static final int ONE_ARM = 3;
	static final int OUT = 4;
	private static final Identifier ID = SaberCraft.id("voyage_droid");
	private static final Set<UUID> NOW = new HashSet<>();

	private record Change(Holder<Attribute> what, double by) {
	}

	private static final Change[] BODY = {new Change(Attributes.SCALE, 0.07), new Change(Attributes.MOVEMENT_SPEED, -0.34), new Change(Attributes.JUMP_STRENGTH, -1.0)};

	private static final class Feet {
		@Nullable Vec3 last;
		double way;
		/** Where he stood last with the quay under him. */
		@Nullable Vec3 safe;
	}

	private Droid() {
	}

	/** Once, at the start: whoever is not in a memory any more has their own body. */
	static void watch() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (UUID id : Set.copyOf(NOW)) {
				ServerPlayer player = server.getPlayerList().getPlayer(id);
				VoyageSession session = player == null ? null : Voyage.session(player);

				if (player == null) {
					NOW.remove(id);
				} else if (session == null || !session.has(ON)) {
					body(player, false);
				}
			}

			if (server.getTickCount() % 100 == 0) {
				// The day's load: one a day.
				for (ServerPlayer player : server.getPlayerList().getPlayers()) {
					VoyageSession session = Voyage.session(player);

					if (session != null && session.has("tmp.s3.load") && session.count("s3.load.day") != session.progress().day + 1) {
						session.unset("tmp.s3.load");
					}
				}
			}
		});
	}

	private static void body(ServerPlayer player, boolean droid) {
		if (droid) {
			NOW.add(player.getUUID());
		} else {
			NOW.remove(player.getUUID());
		}

		for (Change change : BODY) {
			AttributeInstance attribute = player.getAttribute(change.what);

			if (attribute == null) {
				continue;
			}

			if (droid) {
				attribute.addOrUpdateTransientModifier(new AttributeModifier(ID, change.by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			} else {
				attribute.removeModifier(ID);
			}
		}
	}

	static void in(VoyageSession s, int core) {
		s.count("tmp.s3.core", core);
		s.count("tmp.s3.line", 0);
		s.set(ON);
		s.set("tmp.elsewhere");
		body(s.player(), true);
		Kit.hands(s, false);
		Actor arms = s.cast("s3.arms", "droidarms:" + (core > 3 ? 1 : 0), new Where(Where.PLANET, s.pos(), 0.0F));
		arms.attentive = false;
		arms.name = "";
		arms.state = IDLE;
		arms.progress = 0.0F;
		s.fresh(Feet.class, Feet::new);
	}

	static void out(VoyageSession s) {
		s.unset(ON);
		s.unset("tmp.elsewhere");
		s.count("tmp.s3.line", 0);
		body(s.player(), false);
	}

	/** Every tick of every memory: his arms come along, and one hears where he treads. */
	static void tick(VoyageSession s) {
		Vec3 me = s.pos();

		for (String key : new String[] {"s3.arms", "s3.load", "s3.rope"}) {
			Actor actor = s.actor(key);

			if (actor != null) {
				actor.x = me.x;
				actor.y = me.y;
				actor.z = me.z;
			}
		}

		Feet feet = s.data(Feet.class, Feet::new);

		if (feet.last != null) {
			double step = me.subtract(feet.last).horizontalDistance();
			feet.way += step < 2.0 ? step : 0.0;

			if (feet.way > 0.95) {
				feet.way = 0.0;
				s.sound("droid.step", me, 0.7F, 0.62F + s.random.nextFloat() * 0.08F);
			}
		}

		feet.last = me;

		if (s.player().onGround() && me.y > Memory.F - 0.1) {
			feet.safe = me;
		} else if (me.y < Memory.F - 0.7 && feet.safe != null) {
			// (It is a memory of the quay. Below its edge there is nothing of it.)
			Vec3 in = new Vec3(347.0 - feet.safe.x, 0.0, 362.0 - feet.safe.z);
			s.tp(new Where(Where.PLANET, feet.safe.add(in.scale(Math.min(1.0, 2.0 / Math.max(0.1, in.length())))), s.player().getYRot()));
			feet.last = null;
			line(s, 90);
		}
	}

	/** Whether he has gone a step within the last tick or two. */
	static boolean moves(VoyageSession s, Vec3 before) {
		return s.pos().subtract(before).horizontalDistance() > 0.03;
	}

	/** What he writes down (the text {@code s3.line.<n>}). */
	static void line(VoyageSession s, int n) {
		int now = s.count("tmp.s3.line");
		s.count("tmp.s3.line", now == n ? n + 1000 : n);
	}

	/** What he says aloud stands there too. */
	static void says(VoyageSession s, int n) {
		line(s, n);
		s.sound("voyage.voice_low_" + (1 + s.random.nextInt(4)), null, 0.6F, 0.62F);
	}

	/** The same with a number in it. */
	static void line(VoyageSession s, int n, int number) {
		s.count("tmp.s3.n", number);
		line(s, n);
	}

	static void arms(VoyageSession s, int state) {
		Actor arms = s.actor("s3.arms");

		if (arms != null) {
			arms.state = state;
		}
	}

	static void pulled(VoyageSession s, float far) {
		Actor arms = s.actor("s3.arms");

		if (arms != null) {
			arms.progress = far;
		}
	}

	/** He holds that prop in his arms ({@code crate_wood:1}); empty: nothing, but as if. */
	static void lifts(VoyageSession s, String prop) {
		arms(s, CARRY);

		if (!prop.isEmpty()) {
			Actor load = s.cast("s3.load", "carried:" + prop, new Where(Where.PLANET, s.pos(), 0.0F));
			load.attentive = false;
			load.name = "";
		}
	}

	static void empty(VoyageSession s) {
		arms(s, IDLE);
		s.dismiss("s3.load");
	}

	/** Which way the player looks along the ground. */
	static Vec3 ahead(VoyageSession s) {
		double rad = Math.toRadians(s.player().getYRot());
		return new Vec3(-Math.sin(rad), 0.0, Math.cos(rad));
	}
}
