package com.phiro.sabercraft.voyage.fight;

import java.util.Comparator;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.Pits;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: nobody has to stay in the water, or at the bottom of a pit: whoever finds no way out stands where it was dry again. */
final class Ashore {
	/** Deeper than this it is no wading any more. */
	private static final double DEEP = 0.6;
	/** How long (ticks) one is left in the water where there is no edge to climb over, and where there is one. */
	private static final int LOST = 130;
	private static final int LAZY = 500;
	/** How long (ticks) one lies at the bottom of a pit without a way up. */
	private static final int PIT = 90;
	/** How far off and how far above the water an edge may be. */
	private static final int REACH = 9;
	private static final double EDGE = 1.2;

	private Ashore() {
	}

	static void tick(VoyageSession s) {
		FightData d = FightData.of(s);
		ServerPlayer player = s.player();

		if (s.filming() || s.failing() || player.isSpectator() || player.getVehicle() != null) {
			d.wet = 0;
			return;
		}

		double deep = player.getFluidHeight(FluidTags.WATER);

		if (deep < DEEP) {
			if (s.on(Where.PLANET) && Pits.holds(s.pos(), s.has("skill.leap"))) {
				if (player.onGround() && ++d.wet % PIT == 0) {
					back(s, player, d);
				}

				return;
			}

			if (player.onGround()) {
				d.wet = 0;

				if (deep <= 0.0 && s.time() % 8 == 0 && firm(player, player.getBoundingBox())) {
					d.dry = new Where(s.place(), s.pos(), player.getYRot());
				}
			}

			return;
		}

		d.wet++;

		if (d.wet < LOST || d.wet % 10 != 0 || d.wet < LAZY && edge(player, deep)) {
			return;
		}

		back(s, player, d);
	}

	private static void back(VoyageSession s, ServerPlayer player, FightData d) {
		Where dry = d.dry;
		Where back = dry != null && dry.place().equals(s.place()) && stands(s, player, dry) ? dry : near(s, player);

		if (back == null) {
			return;
		}

		d.wet = 0;
		s.fade(8, 10, 12, "");
		s.after(10, () -> {
			if (!s.filming()) {
				s.tp(back);
				player.setAirSupply(player.getMaxAirSupply());
			}
		});
	}

	/** The nearest named place of the map (whoever came back into the game down there has stood nowhere else yet). */
	private static @Nullable Where near(VoyageSession s, ServerPlayer player) {
		if (!s.on(Where.PLANET)) {
			return null;
		}

		return OsmaraMap.get().marks().stream().map(mark -> Where.of(mark.name())).filter(where -> !Pits.holds(where.at(), false) && s.near(where.at(), 64.0) && stands(s, player, where))
				.min(Comparator.comparingDouble(where -> where.at().distanceToSqr(s.pos()))).orElse(null);
	}

	/** Whether one could stand there still. */
	private static boolean stands(VoyageSession s, ServerPlayer player, Where where) {
		Vec3 by = where.at().subtract(s.pos());
		AABB there = player.getBoundingBox().move(by);
		return firm(player, there) && player.level().noBlockCollision(player, there.deflate(0.05).move(0.0, 0.05, 0.0));
	}

	/** Real ground, nothing that moves on. */
	private static boolean firm(ServerPlayer player, AABB box) {
		return !player.level().noBlockCollision(player, new AABB(box.minX, box.minY - 0.1, box.minZ, box.maxX, box.minY + 0.05, box.maxZ));
	}

	/** Whether there is an edge near that one gets over by oneself. */
	private static boolean edge(ServerPlayer player, double deep) {
		double top = player.getY() + deep;
		AABB box = player.getBoundingBox();

		for (int r = 1; r <= REACH; r++) {
			for (int i = 0; i < 16; i++) {
				AABB there = box.move(Math.sin(i * Math.PI / 8.0) * r, 0.0, Math.cos(i * Math.PI / 8.0) * r);

				for (double y = top - 0.4; y <= top + EDGE; y += 0.2) {
					AABB at = there.move(0.0, y - box.minY, 0.0);

					if (firm(player, at) && player.level().noBlockCollision(player, at.move(0.0, 0.06, 0.0))) {
						return true;
					}
				}
			}
		}

		return false;
	}
}
