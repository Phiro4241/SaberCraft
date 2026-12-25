package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: the Falcon's guns and the fighter, in the space above the planet.
 *
 * <p>The fight itself goes on in the player's client (nobody else sees it, so nothing has to wait for the
 * server). Here it is begun and ended, the player is held still in space meanwhile, and the client's word
 * of what happened calls whatever the story wants to do then. A lost fight begins again at its wave or
 * stage by itself, a little easier each time; also after leaving the game, as the wave is written down.
 */
public final class Flight implements Feature {
	/** Where the player is while they fight. */
	private static final Where HERE = Where.space(0.5, 120.0, 0.5, 0.0F);

	static final class Flying {
		@Nullable Fight now;
	}

	/** A fight that was asked for: what happens in it can be listened to. */
	public static final class Fight {
		private final String kind;
		private final String id;
		/** Whose it is: what happens in it happens in that quest (its end too, which is told from outside). */
		private final String quest;
		private final List<String> script;
		private final Runnable then;
		private final Map<String, List<Runnable>> on = new HashMap<>();
		private Where back;
		private String music = "voyage_space";
		private boolean begun;
		private boolean over;
		private int tries;

		private Fight(String quest, String kind, String id, List<String> script, Where back, Runnable then) {
			this.quest = quest;
			this.kind = kind;
			this.id = id;
			this.script = List.copyOf(script);
			this.back = back;
			this.then = then;
		}

		/**
		 * When something happens. At the guns: {@code wave.N}, {@code wave.N.done}, {@code ram}, {@code rammed}.
		 * In the fighter: {@code stage.N}, {@code stage.N.wave.M}, {@code stage.N.done}, {@code ram},
		 * {@code freighter.hit}, {@code freighter.lost}, {@code convoy.safe}, {@code canyon.in}, {@code canyon.out},
		 * {@code hunter}, {@code hunter.crash}, {@code core.in}, {@code core.hall}, {@code coupling.N} (N are left),
		 * {@code core.open}, {@code core.hit}, {@code escape}, {@code out}, {@code shield.gone}. In both:
		 * {@code kill.first}, {@code hull.low}, {@code lost}, {@code again}, {@code won}.
		 */
		public Fight on(String event, Runnable what) {
			this.on.computeIfAbsent(event, k -> new ArrayList<>()).add(what);
			return this;
		}

		/** Where the player is afterwards (else where they were before). */
		public Fight back(Where where) {
			this.back = where;
			return this;
		}

		public Fight music(String piece) {
			this.music = piece;
			return this;
		}

		/** How often it was lost. */
		public int tries() {
			return this.tries;
		}
	}

	private static Flying of(VoyageSession s) {
		return s.data(Flying.class, Flying::new);
	}

	// --- For the story ---------------------------------------------------------------------------------

	/**
	 * At the Falcon's upper guns. waves: one string each, as {@code "tie:3 left"} or
	 * {@code "tie:4 wait:6 ram:1 front"} (sides left right front behind above; wait: seconds until the next group).
	 */
	public static Fight turret(VoyageSession s, List<String> waves, Runnable then) {
		return begin(s, "turret", "turret", waves, then);
	}

	/**
	 * In the fighter. stages: one string each: {@code "fight tie:4 / tie:3 ram:1"} (waves between the strokes),
	 * {@code "escort 3 tie:3 left / tie:4"} (so many freighters), {@code "canyon tie:3"} (through the wreck, so many
	 * hunters), {@code "core 4 tie:2"} (into the station, so many couplings).
	 */
	public static Fight sortie(VoyageSession s, List<String> stages, Runnable then) {
		return begin(s, "sortie", "sortie", stages, then);
	}

	/** With a name of its own for the place it is taken up again at (if there is more than one of a kind). */
	public static Fight begin(VoyageSession s, String kind, String id, List<String> script, Runnable then) {
		Vehicles.off(s);
		Flying f = of(s);

		if (f.now != null) {
			halt(s, f);
		}

		Fight fight = new Fight(s.current(), kind, id, script, new Where(s.place(), s.pos(), s.player().getYRot()), then);
		f.now = fight;
		s.travel(HERE, () -> {
			if (f.now != fight) {
				return;
			}

			fight.begun = true;
			s.music(fight.music);
			CompoundTag tag = new CompoundTag();
			tag.putString("what", "start");
			tag.putString("kind", kind);
			tag.putString("script", String.join("\n", script));
			tag.putFloat("hard", switch (s.difficulty()) {
				case EASY -> 0.75F;
				case HARD -> 1.25F;
				default -> 1.0F;
			});
			tag.putInt("from", s.count("flight." + id));
			VoyageSession.put(tag, s.world(HERE.at()));
			s.cue("flight", tag);
		});
		return fight;
	}

	/** Whether the player fights up there now. */
	public static boolean flying(VoyageSession s) {
		return of(s).now != null;
	}

	// --- Within -----------------------------------------------------------------------------------------

	private static void halt(VoyageSession s, Flying f) {
		if (f.now != null) {
			s.music("");
		}

		f.now = null;
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "stop");
		s.cue("flight", tag);
		s.player().noPhysics = false;
	}

	@Override
	public void begin(VoyageSession s) {
		// (Everything the session kept is gone; the client is told.)
		CompoundTag tag = new CompoundTag();
		tag.putString("what", "stop");
		s.cue("flight", tag);
	}

	@Override
	public void end(VoyageSession s) {
		Flying f = of(s);

		if (f.now != null) {
			halt(s, f);
		}
	}

	@Override
	public void tick(VoyageSession s) {
		Fight fight = of(s).now;

		if (fight == null || !fight.begun) {
			return;
		}

		if (!s.on(Where.SPACE)) {
			halt(s, of(s));
			return;
		}

		// Nothing under the feet up here, and nothing that pulls.
		ServerPlayer player = s.player();
		player.noPhysics = true;
		player.setDeltaMovement(Vec3.ZERO);
		player.resetFallDistance();
		player.connection.resetFlyingTicks();

		if (s.pos().distanceToSqr(HERE.at()) > 16.0) {
			s.tp(HERE);
		}
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		if (!action.equals("flight")) {
			return false;
		}

		Flying f = of(s);
		Fight fight = f.now;

		if (fight == null || !fight.begun || fight.over || text.length() > 40) {
			return true;
		}

		String[] parts = text.split("\\.");

		if (parts.length == 2 && parts[0].equals(fight.kind.equals("turret") ? "wave" : "stage") && parts[1].matches("\\d{1,2}")) {
			s.count("flight." + fight.id, Math.max(0, Integer.parseInt(parts[1]) - 1));
		} else if (text.equals("again")) {
			fight.tries++;
		}

		for (Runnable run : List.copyOf(fight.on.getOrDefault(text, List.of()))) {
			s.asQuest(fight.quest, run);
		}

		if (text.equals("won") && f.now == fight) {
			fight.over = true;
			s.count("flight." + fight.id, 0);
			s.travel(fight.back, () -> {
				if (f.now == fight) {
					halt(s, f);
				}

				s.asQuest(fight.quest, fight.then);
			});
		}

		return true;
	}
}
