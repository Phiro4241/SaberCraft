package com.phiro.sabercraft.planet.area.ribs;

import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: Rib Valley, part by part. */
public final class Valley {
	private Valley() {
	}

	public static void build(Canvas c) {
		Head.ground(c);
		Cave.build(c);
		Skeleton.build(c);
		Head.build(c);
		Hunters.build(c);
		dry(c);
		marks(c);
	}

	/** The land's own specks of algae look like tiles here: this bowl has been dry for long. */
	private static void dry(Canvas c) {
		for (int x = 521; x < 689; x++) {
			for (int z = 567; z < 729; z++) {
				int y = c.top(x, z);

				while (y > 40 && (c.open(x, y, z) || c.get(x, y, z).is(net.minecraft.world.level.block.Blocks.BARRIER))) {
					y--;
				}

				for (int k = y; k > y - 3; k--) {
					if (c.get(x, k, z) == com.phiro.sabercraft.planet.OsmaraBlocks.ALGAE_CRUST.state()) {
						c.set(x, k, z, com.phiro.sabercraft.planet.OsmaraBlocks.SHELL_GRIT);
					}
				}
			}
		}
	}

	static void mark(Canvas c, String name, double x, double z, int from, float yaw) {
		c.mark(name, x, c.ground(x, z, from), z, yaw);
	}

	private static void marks(Canvas c) {
		mark(c, "travel.ribvalley", 594.5, 588.5, 80, 38);
		mark(c, "ribs.skull", 570.5, 590.5, 70, 0);
		mark(c, "ribs.cave", 566.5, 625.5, 37, 20);
		mark(c, "ribs.cave.pool", 566.5, 631.5, 37, 80);
		mark(c, "ribs.camp", 626.5, 616.5, 60, -90);
		mark(c, "ribs.fire", 631.5, 616.5, 60, 180);
		mark(c, "ribs.tent", 637.5, 612.5, 60, 60);
		mark(c, "ribs.garden", 640.5, 670.5, 60, 0);
		mark(c, "ribs.den", 600.5, 684.5, 60, 0);

		for (int i = 1; i <= 4; i++) {
			double along = Leviathan.ribAt(i * 3 - 2) + 2.5;
			Vec3 at = Leviathan.spine(along);
			Vec3 way = Leviathan.way(along);
			mark(c, "ribs.arch." + i, Math.floor(at.x) + 0.5, Math.floor(at.z) + 0.5, 48, (float) Math.toDegrees(Math.atan2(-way.x, way.z)));
		}

		mark(c, "jaws.r1", 606.5, 694.5, 60, 0);
		mark(c, "jaws.r2", 652.5, 616.5, 60, 0);
		mark(c, "find.ribs.1", 648.5, 622.5, 60, 0);
		mark(c, "find.ribs.2", 611.5, 651.5, 40, 0);
		mark(c, "find.ribs.3", 634.5, 676.5, 60, 0);
		mark(c, "find.ribs.4", 662.5, 690.5, 60, 0);
		mark(c, "find.ribs.5", 559.5, 627.5, 37, 0);
		c.zone("area.ribvalley", 520, 0, 566, 690, 120, 730, false);
	}
}
