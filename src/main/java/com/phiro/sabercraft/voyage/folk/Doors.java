package com.phiro.sabercraft.voyage.folk;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: wooden doors open for whoever walks up to them near the player, and fall shut behind
 * them; never on somebody who has stopped in the doorway. What the player opened by hand stays as it is.
 */
final class Doors {
	private static final double NEAR = 46.0;
	private static final int STAYS = 14;

	/** The doors somebody of ours opened (the foot's cell in the world), and until when they are held. */
	private final Map<BlockPos, Integer> open = new HashMap<>();

	void tick(VoyageSession s) {
		if (!s.on(Where.PLANET)) {
			this.open.clear();
			return;
		}

		ServerLevel level = s.level();
		Vec3 me = s.pos();
		int now = s.time();

		for (Actor a : s.actors()) {
			if (a.moved < 0.01F || a.hidden || !a.place.equals(Where.PLANET) || a.side == Actor.Side.WILD || a.brain instanceof com.phiro.sabercraft.voyage.fight.Foe foe && !foe.hands() || a.solid || a.distance(me) > NEAR) {
				continue;
			}

			double rad = Math.toRadians(a.yaw);
			double ahead = 0.55 + a.moved * 9.0;
			this.at(s, level, a, a.x, a.z, now);
			this.at(s, level, a, a.x - Math.sin(rad) * ahead, a.z + Math.cos(rad) * ahead, now);
		}

		if (this.open.isEmpty() || now % 3 != 0) {
			return;
		}

		for (Iterator<Map.Entry<BlockPos, Integer>> all = this.open.entrySet().iterator(); all.hasNext();) {
			Map.Entry<BlockPos, Integer> one = all.next();
			BlockPos pos = one.getKey();
			BlockState state = level.getBlockState(pos);

			if (!(state.getBlock() instanceof DoorBlock door) || !state.getValue(DoorBlock.OPEN)) {
				all.remove();
			} else if (one.getValue() < now && s.world(me).distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5) > 1.7 && !within(s, pos)) {
				door.setOpen(null, level, state, pos, false);
				all.remove();
			}
		}
	}

	/** Whether somebody stands in that doorway, or so close to it that the door would hit them. */
	private static boolean within(VoyageSession s, BlockPos pos) {
		Vec3 door = s.local(Vec3.atBottomCenterOf(pos));

		for (Actor a : s.actors()) {
			if (!a.hidden && a.place.equals(Where.PLANET) && Math.abs(a.y - door.y) < 1.5 && Math.max(Math.abs(a.x - door.x), Math.abs(a.z - door.z)) < 0.5 + a.radius * a.scale) {
				return true;
			}
		}

		return false;
	}

	private void at(VoyageSession s, ServerLevel level, Actor a, double x, double z, int now) {
		BlockPos pos = BlockPos.containing(s.world(new Vec3(x, a.y + 0.1, z)));
		BlockState state = level.getBlockState(pos);

		if (!Ways.door(state)) {
			return;
		}

		if (state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER) {
			pos = pos.below();
			state = level.getBlockState(pos);

			if (!Ways.door(state)) {
				return;
			}
		}

		if (!state.getValue(DoorBlock.OPEN)) {
			((DoorBlock) state.getBlock()).setOpen(null, level, state, pos, true);
			this.open.put(pos.immutable(), now + STAYS);
			// (The other wing of a double door goes with it.)
			Direction side = state.getValue(DoorBlock.FACING).getClockWise();

			for (int k = -1; k <= 1; k += 2) {
				BlockPos other = pos.relative(side, k);
				BlockState wing = level.getBlockState(other);

				if (Ways.door(wing) && wing.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER && wing.getValue(DoorBlock.HINGE) != state.getValue(DoorBlock.HINGE)
						&& wing.getValue(DoorBlock.FACING) == state.getValue(DoorBlock.FACING) && !wing.getValue(DoorBlock.OPEN)) {
					((DoorBlock) wing.getBlock()).setOpen(null, level, wing, other, true);
					this.open.put(other.immutable(), now + STAYS);
				}
			}
		} else if (this.open.containsKey(pos)) {
			this.open.put(pos.immutable(), now + STAYS);
		}
	}

	/** The next door to a point (map space) within reach, shut or open; null: none. */
	static @org.jspecify.annotations.Nullable Vec3 near(VoyageSession s, Vec3 at, int reach) {
		BlockPos middle = BlockPos.containing(s.world(at));
		double best = Double.MAX_VALUE;
		Vec3 found = null;

		for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-reach, 0, -reach), middle.offset(reach, 1, reach))) {
			if (Ways.door(s.level().getBlockState(pos))) {
				double d = Mth.square(pos.getX() - middle.getX()) + Mth.square(pos.getZ() - middle.getZ());

				if (d < best) {
					best = d;
					found = s.local(Vec3.atBottomCenterOf(pos));
				}
			}
		}

		return found;
	}
}
