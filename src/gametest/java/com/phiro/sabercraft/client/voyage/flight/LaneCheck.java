package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.IntStream;

import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: nothing that flies in the sortie goes through a star destroyer or through the walls of the wreck: neither
 * the boats when they leave, nor those who escort them, nor the enemy. The whole sortie is flown without the game, and
 * every ship is looked at in every tick with its wings, not only its middle. And the large ones keep order: all turned the
 * same way, level, none of them on the way, and they fire now and then, not all the time.
 */
public final class LaneCheck {
	/** Half as wide as it is, for the player's side and for what is large. */
	private static double wide(Ship ship) {
		return switch (ship.kind) {
			case BOAT -> 12.0;
			case MATE -> 8.0;
			case ANGLER -> 7.0;
			// (A wing of theirs may brush the edge of the trench.)
			default -> 0.8;
		};
	}

	private static final class Stay {
		int ticks;
		/** (A small one may brush an edge.) */
		int most = 2;
		String where = "";
	}

	private static List<String> fly(String fight, long seed) {
		FlightPreview play = new FlightPreview(fight + "@1.0@" + seed);
		SortieBattle b = (SortieBattle) play.battle;
		Map<Integer, Stay> in = new HashMap<>();
		List<String> out = new ArrayList<>();
		int open = 0;
		int fired = 0;

		while (b.outcome == Battle.Outcome.GOING && b.time < 16000) {
			play.on(1, false, false);

			for (Ship ship : b.ships) {
				if (ship.dead || ship.dying > 0 || ship.kind == Ship.Kind.LOCK || ship.kind == Ship.Kind.WINCH || ship.kind == Ship.Kind.REED || ship.kind == Ship.Kind.CLEANER) {
					continue;
				}

				Vec3 at = ship.pos();
				double r = wide(ship) * 0.7;

				for (int i = 0; i < b.hulks.size(); i++) {
					// (The last of them is the wreck: whoever is on the way through it has walls and doors of its own.)
					boolean wreck = i == b.hulks.size() - 1;

					if (wreck && (ship.mode == Ship.Mode.LANE && ship.kind == Ship.Kind.SPRAT || ship.kind == Ship.Kind.MATE)) {
						continue;
					}

					if (b.hulks.get(i).touch(at, r) != null) {
						Stay stay = in.computeIfAbsent(ship.id, k -> new Stay());

						if (++stay.ticks == 1) {
							stay.most = ship.kind == Ship.Kind.SPRAT ? 4 : 2;
							stay.where = String.format(Locale.ROOT, "%s %d %s in %s at stage %d.%d, tick %d, %.0f %.0f %.0f", ship.kind, ship.number, ship.mode, wreck ? "the wreck" : "destroyer " + i, b.stage + 1, b.phase, b.time, at.x, at.y, at.z);
						}
					}
				}
			}

			open++;
			fired += b.watch.flying() > 0 ? 1 : 0;
		}

		in.values().stream().filter(s -> s.ticks > s.most).forEach(s -> out.add(fight + " " + seed + ": " + s.where + " for " + s.ticks));

		if (fired > open * 0.55) {
			out.add(fight + " " + seed + ": shots of the large ones in the air " + fired + " of " + open + " ticks");
		}

		if (b.outcome == Battle.Outcome.GOING) {
			out.add(fight + " " + seed + ": it does not end");
		}

		return out;
	}

	/** Everything that is wrong, and how many flights there were; the number of faults. */
	public static int all(Consumer<String> say) {
		List<String> wrong = new ArrayList<>();

		for (double[] ship : Watch.SHIPS) {
			if (ship[3] != Watch.SHIPS[0][3]) {
				wrong.add("one of the large ones is turned another way than the first");
			}

			if (Math.abs(ship[0]) < 700.0) {
				wrong.add("one of the large ones lies on the way");
			}
		}

		String[] fights = {"convoy", "codes0", "convoy", "wreck", "wreck", "relay"};
		IntStream.range(0, fights.length).parallel().mapToObj(i -> fly(fights[i], 11 + i * 7)).toList().forEach(wrong::addAll);
		wrong.forEach(say);
		say.accept(fights.length + " flights, " + wrong.size() + " faults");
		return wrong.size();
	}

	/** Whether somebody that wide is inside one of the large ships of a film (0: whole, 1: its greater part, 2: its bow). */
	public static boolean inside(Vec3 at, double wide, Vec3 hulk, float yaw, double scale, int part) {
		Hulk hull = new Hulk(hulk, -yaw, scale, Hulk.DESTROYER);
		double turn = Math.toRadians(-yaw);
		Vec3 d = at.subtract(hulk).scale(1.0 / scale);
		double along = d.x * Math.sin(turn) + d.z * Math.cos(turn);
		return !(part == 1 && along > 64.0 + wide || part == 2 && along < 68.0 - wide) && hull.touch(at, wide) != null;
	}

	public static void main(String[] args) {
		System.exit(all(System.out::println) == 0 ? 0 : 1);
	}
}
