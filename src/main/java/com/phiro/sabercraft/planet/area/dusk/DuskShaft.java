package com.phiro.sabercraft.planet.area.dusk;

import static com.phiro.sabercraft.planet.area.dusk.Plans.GROUND;
import static com.phiro.sabercraft.planet.area.dusk.Plans.TOP;
import static com.phiro.sabercraft.planet.area.dusk.Plans.X;
import static com.phiro.sabercraft.planet.area.dusk.Plans.Z;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.area.fort.Lamps;
import net.minecraft.world.level.block.Blocks;

/**
 * Phase 34: the shaft on the drum's axis. The uppermost room, the great hall and the reactor lie exactly over each other: a hatch in the floor up there, one in
 * the floor of the hall, and a pipe in five pieces that waits in the ceiling between them. When the hatch is released the pipe runs down through the hall and
 * locks over the reactor's column: from above one looks through it into the fire.
 */
public final class DuskShaft {
	/** Where each piece of the pipe ends up (its foot), and where it waits. */
	public static final double[] PIPE = {153.0, 149.0, 145.0, 141.0, 137.0};
	public static final double WAITS = 153.0;
	/** The lever that releases it all, at the hatch's northern edge. */
	public static final double LEVER_X = X + 0.52;
	public static final double LEVER_Z = Z - 2.05;

	private DuskShaft() {
	}

	static void build(Canvas c) {
		shut(c, TOP);
		shut(c, GROUND);
		c.prop("dusk_release", LEVER_X, TOP, LEVER_Z, 0.0F, 0);
	}

	/** The four by four cells in the middle of a floor. */
	private static void middle(Canvas c, int y, boolean open) {
		for (int x = -2; x < 2; x++) {
			for (int z = -2; z < 2; z++) {
				boolean corner = (x == -2 || x == 1) && (z == -2 || z == 1);
				int px = (int) X + x;
				int pz = (int) Z + z;

				if (open && !corner) {
					c.air(px, y, pz);
				} else {
					// (What one sees there is the hatch's ring and its segments.)
					c.set(px, y, pz, Blocks.BARRIER.defaultBlockState());
				}
			}
		}
	}

	private static void shut(Canvas c, int floor) {
		middle(c, floor - 1, false);
		c.prop("dusk_iris", X, floor, Z, 0.0F, 0);
	}

	private static void hatch(Canvas c, int floor, int variant) {
		middle(c, floor - 1, true);
		Lamps.remove(c, X, floor, Z, 0);
		c.prop("dusk_iris", X, floor, Z, 0.0F, variant);
	}

	/** Both hatches open, and under the lower one the reactor's lid. */
	private static void opened(Canvas c, int variant, boolean upper, boolean lower) {
		if (upper) {
			hatch(c, TOP, variant);
			Lamps.remove(c, LEVER_X, TOP, LEVER_Z, 0);
			c.prop("dusk_release", LEVER_X, TOP, LEVER_Z, 0.0F, variant);
		}

		if (lower) {
			hatch(c, GROUND, variant);

			for (int x = -2; x < 2; x++) {
				for (int z = -2; z < 2; z++) {
					for (int y = 135; y < GROUND - 1; y++) {
						c.air((int) X + x, y, (int) Z + z);
					}
				}
			}

			// The cage waits under the ceiling; the pipe goes through its hub.
			Lamps.remove(c, X, DuskHeart.CAGE_UP + 6.0, Z, 0);
			c.prop("dusk_cage_lid", X, DuskHeart.CAGE_UP + 6.0, Z, 0.0F, 2);
		}
	}

	static void changes(Canvas c) {
		// On their way (the pieces that move are drawn by themselves, see voyage.quest.m9.Shaft).
		c.overlay("dusk.hatch.moves", () -> opened(c, 2, true, false));
		c.overlay("dusk.pipe.moves", () -> opened(c, 2, false, true));
		c.overlay("dusk.hatch", () -> {
			opened(c, 1, true, true);

			for (int n = 0; n < PIPE.length; n++) {
				for (int i = 0; i < 8; i++) {
					double angle = i * 45.0;
					c.prop("dusk_conduit", Plans.x(angle, 2.0), PIPE[n], Plans.z(angle, 2.0), Soft.yaw(angle), n);
				}
			}
		});
		c.overlay("dusk.core.loose", () -> stand(c, 2));
		c.overlay("dusk.core.gone", () -> stand(c, 1));
	}

	private static void stand(Canvas c, int variant) {
		Lamps.remove(c, X, TOP, Z - 7.4, 0);
		c.prop("dusk_core", X, TOP, Z - 7.4, 0.0F, variant);
	}
}
