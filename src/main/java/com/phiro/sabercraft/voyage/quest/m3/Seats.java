package com.phiro.sabercraft.voyage.quest.m3;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.area.flats.Ship;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: the room with the small seats, and what it remembers of one afternoon. */
public final class Seats {
	/** Who sits where: the row, the side, the seat of the two. The last is the smallest. */
	private static final int[][] KIDS = {{0, -1, 0, 1}, {0, 1, 0, 4}, {0, 1, 1, 6}, {1, -1, 1, 3}, {2, 1, 0, 2}, {3, -1, 0, 8}, {4, -1, 1, 5}, {5, 1, 1, 9}, {6, 1, 1, 7}};

	private Seats() {
	}

	/** A seat (its cushion). */
	static Where seat(int row, int side, int which) {
		return new Where(Where.PLANET, Ship.BOW.at(13.95 + row * 1.5, side * 2.3 + (which == 0 ? -0.31 : 0.31), Ship.MAIN + 0.44), Ship.BOW.yaw(true));
	}

	private static Where aisle(double u, double s, boolean toNose) {
		return new Where(Where.PLANET, Ship.BOW.at(u, s, Ship.MAIN + 0.05), Ship.BOW.yaw(toNose));
	}

	/** Where the traces are laid out: on the floor before the first row. */
	public static Vec3 floor() {
		return Ship.BOW.at(12.9, 0.1, Ship.MAIN + 0.4);
	}

	public static Where front() {
		return aisle(11.6, 0.0, false);
	}

	public static void echo(VoyageSession s) {
		Force.echo(s, "m3.seats", aisle(13.2, 0.0, false), e -> {
			for (int i = 0; i < KIDS.length; i++) {
				int[] kid = KIDS[i];
				String name = "k" + i;
				e.figure(name, "child:" + kid[3], seat(kid[0], kid[1], kid[2])).pose(0, name, Actor.Pose.SIT);
			}

			e.figure("she", "ilyra", aisle(14.4, 0.25, false)).hold(0, "she", "lantern");
			e.music("music.voyage_lullaby");
			e.say(24, "she", "m3.seats.1");
			e.say(84, "k0", "m3.seats.2").say(102, "k1", "m3.seats.3").say(120, "k2", "m3.seats.4").say(160, "k3", "m3.seats.5");
			e.walk(150, "she", aisle(21.4, 0.9, false), 0.95);
			e.say(196, "k4", "m3.seats.6").say(236, "k5", "m3.seats.7").say(272, "k7", "m3.seats.8");
			e.act(318, "she", "listen").say(326, "she", "m3.seats.9").say(376, "k8", "m3.seats.10");
			e.pose(420, "she", Actor.Pose.KNEEL).face(420, "she", "k8").say(430, "she", "m3.seats.11").act(446, "she", "mend").sound(470, "voyage.cloth_flap", seat(6, 1, 1));
			e.say(530, "k8", "m3.seats.12").act(560, "she", "").say(588, "she", "m3.seats.13").say(646, "k8", "m3.seats.14").say(706, "she", "m3.seats.15").say(772, "k8", "m3.seats.16");
			e.act(790, "she", "cower");
			e.lasts(860);
		});
	}
}
