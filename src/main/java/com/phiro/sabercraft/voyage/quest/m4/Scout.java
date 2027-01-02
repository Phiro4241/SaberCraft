package com.phiro.sabercraft.voyage.quest.m4;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: what there is to see of the fort from the wreck above it, and how near the view is to it.
 * The server ({@link Watch}) and the glass at the player's eyes reckon with the same boxes, laid round
 * what can really be made out from up there (measured by {@code PlanetPreview --scout}): the whole of a
 * thing counts, not a point in it.
 */
public final class Scout {
	/** The flags of what is known already: with the id of a thing after it. */
	public static final String SAW = "m4.saw.";
	/** So far beside a thing (degrees) it still counts as looked at; so far off the glass begins to stir. */
	public static final double ON = 1.3;
	public static final double NEAR = 7.0;
	/** How long (ticks) the view has to rest on a thing. */
	public static final int REST = 24;
	/** How many weak spots he needs besides the ways in. */
	public static final int WEAK = 3;

	/** One thing to be found: a way in or a weak spot; where a mark is put on it, the boxes round it (map). */
	public record Thing(String id, boolean way, Vec3 mark, List<AABB> boxes) {
		public String flag() {
			return SAW + this.id;
		}

		/** By how many degrees a view goes past it. */
		public double off(Vec3 eye, Vec3 view) {
			double off = 180.0;

			for (AABB box : this.boxes) {
				off = Math.min(off, Scout.off(eye, view, box));
			}

			return off;
		}

		/** How large it looks from there (blocks across for every block of distance). */
		private double large(Vec3 eye) {
			AABB box = this.boxes.getFirst();
			return box.getSize() / Math.max(1.0, box.getCenter().distanceTo(eye));
		}
	}

	/** What a view is on or nearest to, and by how many degrees it goes past it. */
	public record Look(@Nullable Thing thing, double off) {
		public boolean on() {
			return this.thing != null && this.off <= ON;
		}
	}

	/** Three of the weak spots are enough; of what there is to see in each, the first box is what one recognises it by. */
	public static final List<Thing> THINGS = List.of(
			way("crane", at(384.0, 123.0, 91.0), box(368, 121, 88.5, 401, 125, 94.5), box(374, 105, 89, 379, 121, 94), box(381, 117, 94, 384, 122, 97)),
			way("gate", at(382.5, 114.0, 112.5), box(383, 106, 107, 387, 119, 118), box(373, 106, 108, 383, 109, 118)),
			way("cliff", at(367.5, 111.5, 135.5), box(365, 107, 134, 372, 114, 137), box(362, 104, 132, 370, 109, 139)),
			weak("power", at(388.0, 109.5, 75.5), box(385, 103, 73, 392, 110, 79)),
			weak("shed", at(396.0, 107.5, 78.5), box(393, 104, 76, 400, 109, 82)),
			weak("mess", at(416.5, 126.0, 91.0), box(414.5, 117, 88.5, 418.5, 130, 93.5)),
			weak("magnet", at(408.0, 118.0, 112.0), box(405, 119, 101, 411, 123.5, 124), box(405.5, 113.5, 109.5, 410.5, 119, 114.5)),
			weak("captain", at(410.5, 107.6, 109.4), box(407, 106, 107.4, 414, 108.2, 111.2)),
			weak("wall", at(391.8, 119.6, 114.0), box(390.4, 118, 110.4, 393.2, 120.2, 117.6)));

	/**
	 * A small mark with a name on a place of the fort, for whoever may see it there: what was found out through the glass is marked where
	 * it is of use, as long as it is.
	 *
	 * @param name   its text: {@code mark.m4.<name>}
	 * @param stages the stages of the mission it is there in
	 * @param needs  a flag without which it is not there (empty: none)
	 * @param done   a flag with which it is not there any more (empty: none)
	 * @param who    on that person instead of a place, or null
	 */
	public record Mark(String name, Set<String> stages, String needs, String done, Vec3 at, @Nullable String who) {
	}

	private static final Set<String> HOUSE = Set.of("inside", "cells", "up");

	public static final List<Mark> MARKS = List.of(
			new Mark("crane", Set.of("out"), SAW + "crane", "", at(378.6, 107.2, 97.0), null),
			new Mark("cliff", Set.of("out"), SAW + "cliff", "", at(366.0, 108.8, 135.0), null),
			new Mark("gate", Set.of("out"), SAW + "gate", "", at(371.5, 107.4, 120.5), null),
			new Mark("wall", Set.of("out", "lift", "cliff"), SAW + "wall", "", Vec3.ZERO, "g.wall.1"),
			new Mark("wall", Set.of("out", "lift", "cliff"), SAW + "wall", "", Vec3.ZERO, "g.wall.2"),
			new Mark("power", HOUSE, SAW + "power", "m4.power", at(415.4, 107.1, 128.4), null),
			new Mark("mess", HOUSE, SAW + "mess", "m4.stew", at(413.0, 107.0, 92.8), null),
			new Mark("shed", HOUSE, SAW + "shed", "m4.shed", at(397.2, 105.1, 81.6), null),
			new Mark("captain", HOUSE, SAW + "captain", "m4.log", at(434.6, 119.16, 112.5), null),
			new Mark("magnet", Set.of("stroud2"), SAW + "magnet", "tmp.magnet", at(408.0, 107.6, 112.0), null),
			// The two ways out of the yard, while there are two.
			new Mark("go", Set.of("gate"), "", "tmp.up", at(383.0, 107.4, 112.5), null),
			new Mark("hale", Set.of("gate"), "", "tmp.up", at(389.6, 107.6, 108.4), null));

	private Scout() {
	}

	private static AABB box(double x0, double y0, double z0, double x1, double y1, double z1) {
		return new AABB(x0, y0, z0, x1, y1, z1);
	}

	private static Vec3 at(double x, double y, double z) {
		return new Vec3(x, y, z);
	}

	private static Thing way(String id, Vec3 mark, AABB... boxes) {
		return new Thing(id, true, mark, List.of(boxes));
	}

	private static Thing weak(String id, Vec3 mark, AABB... boxes) {
		return new Thing(id, false, mark, List.of(boxes));
	}

	public static @Nullable Thing thing(String id) {
		for (Thing thing : THINGS) {
			if (thing.id.equals(id)) {
				return thing;
			}
		}

		return null;
	}

	/** What the view is on (of several: the smallest, that is what one looks at), else what it is nearest to; only of those that count. */
	public static Look look(Vec3 eye, Vec3 view, Predicate<Thing> counts) {
		Thing best = null;
		double least = 180.0;

		for (Thing thing : THINGS) {
			if (!counts.test(thing)) {
				continue;
			}

			double off = thing.off(eye, view);
			boolean nearer = best == null || (off <= ON && least <= ON ? thing.large(eye) < best.large(eye) : off < least);

			if (nearer) {
				best = thing;
				least = off;
			}
		}

		return new Look(best, least);
	}

	/** The next one to be found there. (Whoever looks right at something known does not mean what lies a little beside it.) */
	public static Look next(Vec3 eye, Vec3 view, Predicate<Thing> known) {
		Look next = look(eye, view, thing -> !known.test(thing));
		boolean at = next.on() && next.off > 0.0 && THINGS.stream().anyMatch(thing -> known.test(thing) && thing.off(eye, view) <= 0.0);
		return at ? new Look(next.thing, ON + 0.01) : next;
	}

	/** By how many degrees a view goes past the nearest side of a box; 0 if it meets it. */
	public static double off(Vec3 eye, Vec3 view, AABB box) {
		if (box.contains(eye)) {
			return 0.0;
		}

		// Back and forth between the line of sight and the box: that ends where they are nearest to each other.
		double far = Math.max(0.1, box.getCenter().subtract(eye).dot(view));
		double off = 180.0;

		for (int i = 0; i < 12; i++) {
			Vec3 on = eye.add(view.scale(far));
			Vec3 near = new Vec3(Mth.clamp(on.x, box.minX, box.maxX), Mth.clamp(on.y, box.minY, box.maxY), Mth.clamp(on.z, box.minZ, box.maxZ));
			Vec3 way = near.subtract(eye);
			double along = way.dot(view);
			off = Math.min(off, Math.toDegrees(Math.acos(Mth.clamp(along / Math.max(1.0E-4, way.length()), -1.0, 1.0))));
			far = Math.max(0.1, along);
		}

		return off < 0.02 ? 0.0 : off;
	}
}
