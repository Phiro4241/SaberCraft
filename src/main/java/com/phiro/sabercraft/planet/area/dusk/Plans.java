package com.phiro.sabercraft.planet.area.dusk;

import java.util.List;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Canvas.Paint;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.area.dusk.Soft.Plan;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Phase 34: where everything in the station lies: its middle, its storeys (the feet's heights) and the ground plans of its rooms. */
final class Plans {
	/** The middle of the great round hall; everything else lies round it. */
	static final double X = 668.0;
	static final double Z = 66.0;
	static final int LOW = 130;
	static final int GROUND = 140;
	static final int UPPER = 148;
	static final int DECK = 156;
	static final int TOP = 158;
	/** The great hall, its wall, the round corridor, the drum's outside. */
	static final double HALL = 15.0;
	static final double RING_IN = 17.0;
	static final double RING_OUT = 21.0;
	static final double DRUM = 23.0;
	/** The reactor: the pit, the walk round it, the corridor behind its wall. */
	static final double PIT = 9.5;
	static final double WALK = 17.5;
	static final double LOW_IN = 21.0;
	static final double LOW_OUT = 24.3;

	static final Plan DRUM_PLAN = Plan.circle(X, Z, DRUM);
	static final Plan LOBBY = Plan.cells(656, 86, 680, 105, 8);
	static final Plan WARD = Plan.cells(618, 48, 642, 85, 7);
	static final Plan PLAY = Plan.circle(629.5, 40.0, 6.5);
	static final Plan QUIET = Plan.circle(629.5, 92.5, 5.0);
	static final Plan LAB = Plan.cells(657, 23, 679, 41, 6);
	static final Plan CONTROL = Plan.cells(658, 26, 678, 41, 7);
	static final Plan ARCHIVE = Plan.cells(635, 17, 651, 31, 6);
	static final Plan STAFF = Plan.cells(686, 27, 708, 47, 6);
	static final Plan OFFICE = Plan.circle(694.0, 38.0, 8.0);
	static final Plan CHILD = Plan.circle(706.0, 30.0, 4.0);
	static final Plan LOUNGE = Plan.circle(639.0, 66.0, 6.0);
	static final Plan HANGAR = Plan.cells(700, 54, 724, 85, 5);
	static final Plan STAIR_A = Plan.circle(689.0, 89.0, 7.0);
	static final Plan STAIR_B = Plan.circle(647.0, 43.0, 7.0);
	static final Plan PAD = Plan.circle(712.0, 99.0, 11.0);
	static final Plan OBSERVATION = Plan.circle(X, Z, 12.0);

	static final Plan PUMPS = Plan.circle(647.0, 88.5, 6.0);
	static final Plan CELLS = Plan.cells(629, 59, 642, 74, 2);
	static final Plan LAUNDRY = Plan.cells(611, 45, 626, 56, 4);
	static final Plan SERVICE = Plan.cells(700, 88, 713, 99, 4);

	/** What stands on the ground, with its walls. */
	static final List<Plan> SHELLS = List.of(DRUM_PLAN, LOBBY.grow(2), WARD.grow(2), PLAY.grow(2), QUIET.grow(2), LAB.grow(2), ARCHIVE.grow(2), STAFF.grow(2),
			HANGAR.grow(2), STAIR_A.grow(2.2), STAIR_B.grow(2.2));

	private Plans() {
	}

	/** How far outside of all the buildings a cell lies. */
	static double outside(int x, int z) {
		double least = 999.0;

		for (Plan plan : SHELLS) {
			least = Math.min(least, plan.cell(x, z));
		}

		return least;
	}

	static double x(double angle, double r) {
		return Soft.px(X, angle, r);
	}

	static double z(double angle, double r) {
		return Soft.pz(Z, angle, r);
	}

	// --- Materials of the rooms ----------------------------------------------------------------------

	/** A pale floor. */
	static final Paint PALE = Canvas.mix(9001, Blocks.CONCRETE.white());
	/** The same in plates of three by three, cool and warm white in turn, so that a wide floor has a measure. */
	static final Paint PLATES = (x, y, z) -> plate(x, z);

	static BlockState plate(int x, int z) {
		return (Math.floorDiv(x, 3) + Math.floorDiv(z, 3) & 1) == 0 ? Blocks.CONCRETE.white().defaultBlockState() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
	}

	static final Paint DARK_FLOOR = Canvas.mix(9002, OsmaraBlocks.IMP_FLOOR);
	static final Paint TILE = Canvas.mix(9003, OsmaraBlocks.WARD_TILE);

	/** Walls one likes to look at: a grey skirting, white above, one band of colour. */
	static Paint soft(int y, Object band) {
		return (px, py, pz) -> py < y || py == y ? OsmaraBlocks.IMP_PANEL.state() : py == y + 1 && band != null ? Canvas.state(band) : Blocks.SMOOTH_QUARTZ.defaultBlockState();
	}

	/** Tiled as high as one reaches. */
	static Paint tiled(int y) {
		return (px, py, pz) -> py == y + 1 ? OsmaraBlocks.WARD_TILE_STRIPE.state() : py <= y + 2 ? OsmaraBlocks.WARD_TILE.state() : Blocks.SMOOTH_QUARTZ.defaultBlockState();
	}

	/** What is behind the white: dark plates, ducts, a machine here and there. */
	static Paint bare(int seed) {
		return Canvas.worn(seed, 0.2F, OsmaraBlocks.IMP_PANEL_DARK, OsmaraBlocks.MACHINE, OsmaraBlocks.IMP_PANEL);
	}
}
