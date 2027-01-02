package com.phiro.sabercraft.voyage.quest.m6;

import java.util.Comparator;
import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Help;
import com.phiro.sabercraft.voyage.Route;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what is still there. Outside, in the empty streets, things for whoever stops at them; in the
 * house twelve of them, four of which are enough. Nobody has to find any particular one.
 */
public final class House {
	/** {@code id}: what is said about it stands under {@code m6.thing.<id>} or {@code m6.look.<id>}. */
	private record Thing(String id, Vec3 at) {
	}

	private static final List<Thing> INSIDE = List.of(
			new Thing("hooks", new Vec3(297.3, 86.0, 360.2)),
			new Thing("table", new Vec3(303.6, 85.9, 355.9)),
			new Thing("cup", new Vec3(305.2, 86.0, 363.42)),
			new Thing("drawings", new Vec3(297.3, 91.1, 360.4)),
			new Thing("wash", new Vec3(292.6, 91.0, 366.2)),
			new Thing("beds", new Vec3(308.2, 90.6, 365.9)),
			new Thing("slate", new Vec3(299.7, 95.3, 365.0)),
			new Thing("tea", new Vec3(306.9, 86.7, 360.7)),
			new Thing("theatre", new Vec3(295.6, 98.6, 361.8)),
			new Thing("scope", new Vec3(306.9, 99.2, 359.6)),
			new Thing("cradle", new Vec3(290.7, 94.6, 364.0)),
			new Thing("hideout", new Vec3(288.7, 85.7, 354.1)));
	private static final List<Thing> OUTSIDE = List.of(
			new Thing("feast", new Vec3(280.7, 85.0, 334.2)),
			new Thing("trunk", new Vec3(298.55, 84.6, 333.1)),
			new Thing("bread", new Vec3(281.4, 85.1, 345.2)),
			new Thing("lamps", new Vec3(318.2, 85.0, 361.4)),
			new Thing("luggage", new Vec3(324.9, 84.7, 331.8)),
			new Thing("view", new Vec3(350.4, 99.9, 342.0)),
			new Thing("ash", new Vec3(356.4, 85.6, 359.5)),
			new Thing("case", new Vec3(356.5, 84.4, 360.9)));
	private static final int ENOUGH = 4;

	private House() {
	}

	// --- The streets --------------------------------------------------------------------------------------------------------

	public static void streets(VoyageSession s) {
		for (Thing thing : OUTSIDE) {
			if (!s.has("m6.look." + thing.id)) {
				look(s, "m6.look." + thing.id, thing.at, x -> x.add("m6.looks", 1));
			}
		}
	}

	private static void look(VoyageSession s, String key, Vec3 at, java.util.function.Consumer<VoyageSession> then) {
		s.spot(key, at).text("m6.look").radius(0.9F).reach(3.4F).then(x -> {
			x.unspot(key);
			x.set(key);
			x.bark("me", key);
			then.accept(x);
		});
	}

	// --- The house -----------------------------------------------------------------------------------------------------------

	/** Everything one has not looked at yet. */
	public static void things(VoyageSession s) {
		for (Thing thing : INSIDE) {
			if (!s.has("m6.thing." + thing.id)) {
				look(s, "m6.thing." + thing.id, thing.at, House::seen);
			}
		}

		if (!s.has("m6.wennas.cup")) {
			// A cup at the end of the table, by the cold stove, and it steams.
			Actor cup = s.cast("m6.cup", "prop:cups:2", Where.map(305.2, 85.76, 363.42, 0.0F));
			cup.attentive = false;
		}
	}

	private static void seen(VoyageSession s) {
		int seen = s.add("m6.things", 1);

		if (seen == 2) {
			// Over one's head.
			s.after(170, () -> steps(s));
		}
	}

	/** Two steps on the boards above. */
	private static void steps(VoyageSession s) {
		Vec3 above = s.pos().add(1.5, 4.6, 1.0);
		s.sound("voyage.house_creak", above, 1.0F, 0.9F);
		s.after(16, () -> s.sound("voyage.house_creak", above.add(0.9, 0.0, 0.4), 0.9F, 1.05F));
		s.after(46, () -> s.bark("me", "m6.creak"));
	}

	public static boolean enough(VoyageSession s) {
		return s.count("m6.things") >= ENOUGH;
	}

	/** Whoever finds nothing more is shown the nearest of what is left. */
	public static @Nullable Vec3 next(VoyageSession s) {
		if (Help.level(s, step(s)) == 0) {
			return null;
		}

		return INSIDE.stream().filter(thing -> !s.has("m6.thing." + thing.id)).map(Thing::at).min(Comparator.comparingDouble(at -> at.distanceTo(s.pos()))).map(at -> Route.to(s, at)).orElse(null);
	}

	private static String step(VoyageSession s) {
		return "house" + s.count("m6.things");
	}

	public static void tick(VoyageSession s) {
		Help.think(s, step(s), 500, "m6.think.house");
		Actor cup = s.actor("m6.cup");

		if (cup != null && s.every("m6.steam", 34) && s.pos().distanceTo(cup.pos()) < 7.0) {
			s.effect("steam", cup.pos().add(0.0, 0.16, 0.0), 0.12);
		}

		if (s.every("m6.creaks", 300 + s.random.nextInt(200))) {
			s.sound("voyage.house_creak", s.pos().add(s.random.nextDouble() * 10.0 - 5.0, 3.0, s.random.nextDouble() * 10.0 - 5.0), 0.5F, 0.8F + s.random.nextFloat() * 0.3F);
		}
	}

	/** The house in its own time again, by night, with the three lamps somebody has lit. */
	public static void now(VoyageSession s) {
		s.showNow("house.night22", false);
		s.show("oldquay.open", true);
		s.show("house.candle", true);
	}
}
