package com.phiro.sabercraft.voyage;

import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.folk.Life;
import com.phiro.sabercraft.voyage.folk.Soul;
import com.phiro.sabercraft.voyage.folk.Watch;

/**
 * Phase 34: The people of the coast: their day, their talk, what they make of the player. Who is
 * where at which hour stands in {@code assets/sabercraft/life/days.txt}, the rounds of those
 * without a name in {@code loops.txt}, what they say in {@code voyage/res_*.txt}.
 *
 * <p>A quest that needs one of them just takes them: {@code s.cast("sefa", "town.quay")} (or
 * {@code stage.enter}); from then on they are the quest's, and {@code s.dismiss("sefa")} or the end
 * of the quest gives them back: they walk to wherever the hour has them. The crew of the ship is
 * kept the same way. A stage with {@code life = false} has the streets for itself (all go home).
 */
public final class Residents implements Feature {
	private static final String SHIP = "falcon";

	public Residents() {
		Watch.hooks();
	}

	// --- For quests -----------------------------------------------------------------------------------------------

	/** Nobody without a name about, but those with one go on with their day (until told otherwise). */
	public static void quiet(VoyageSession s, boolean on) {
		Life.of(s).quiet = on;
	}

	/** So many without a name near the player at most; -1: as the hour has it. */
	public static void crowd(VoyageSession s, int most) {
		Life.of(s).most = most;
	}

	/** Everybody runs into their houses and stays there. */
	public static void alarm(VoyageSession s, boolean on) {
		Life.of(s).alarm = on;
	}

	/** Something terrible there: whoever is within {@code radius} runs or cowers, for so long at least. */
	public static void scare(VoyageSession s, Vec3 at, double radius, int ticks) {
		Life.of(s).scare(s, at, radius, ticks);
	}

	/** Everyone at once where the hour has them: behind black, after the clock was set. */
	public static void settle(VoyageSession s) {
		Life.of(s).settle(s);
	}

	/** Where someone would be now by themselves, or null: nowhere. */
	public static @Nullable Where where(VoyageSession s, String who) {
		return Life.of(s).wouldBe(s, who);
	}

	/** Whether someone goes back to a day of their own when nobody needs them any more. */
	public static boolean keeps(VoyageSession s, String key) {
		return People.resident(key) || Life.has(s, key);
	}

	/** Who is about and what it costs (for tests). */
	public static String tell(VoyageSession s) {
		return Life.of(s).tell(s);
	}

	/** Those near the player, the nearest first. */
	public static List<Soul> near(VoyageSession s, double radius) {
		return Life.of(s).near(s, radius);
	}

	// --- The feature -----------------------------------------------------------------------------------------------

	@Override
	public void begin(VoyageSession s) {
		Life.of(s).begin(s);
		this.ship(s);
	}

	@Override
	public void tick(VoyageSession s) {
		Life.of(s).tick(s);

		if (s.time() % 20 == 9) {
			this.ship(s);
		}
	}

	@Override
	public boolean talk(VoyageSession s, Actor actor) {
		return Life.of(s).talk(s, actor);
	}

	@Override
	public boolean speaks(VoyageSession s, Actor actor) {
		return Life.of(s).speaks(s, actor);
	}

	/** The ship lies in the dock between the quests ({@code falcon.landed}). */
	private void ship(VoyageSession s) {
		Actor ship = s.actor(SHIP);
		boolean landed = s.has("falcon.landed");

		if (ship == null && landed && Where.known("town.dock.pad")) {
			ship = s.cast(SHIP, SHIP, Where.of("town.dock.pad"));
			ship.quest = "";
			ship.state = 1;
			ship.attentive = false;
			ship.remember("folk.ship", 1.0);
		} else if (ship != null && !landed && ship.quest.isEmpty() && ship.memory("folk.ship") > 0.0) {
			s.remove(ship);
		}
	}
}
