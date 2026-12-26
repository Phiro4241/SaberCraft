package com.phiro.sabercraft.client.voyage.quest;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.planet.Puffs;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageSounds;
import com.phiro.sabercraft.planet.Gale;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: the gusts of {@link Gale} for the one who plays: while the server says that it blows (the cue {@code gale}, told again
 * and again), in the zones {@code gale.*} of the map. First a whistling and dust that flies past, then the push. The client moves
 * its own player, so the push is here and as even as walking.
 */
public final class GaleClient {
	private static final double HEARD = 14.0;
	private static int left;

	private GaleClient() {
	}

	public static void init() {
		VoyageClient.on("gale", tag -> left = tag.getIntOr("ticks", 0));
		ClientTickEvents.START_CLIENT_TICK.register(GaleClient::tick);
	}

	/** How strong it blows now (0 to 1), and how clearly it is told before: for what flutters. */
	public static double force(@Nullable ClientLevel level, float partial) {
		return left <= 0 || level == null ? 0.0 : Gale.force(level.getGameTime() + (double) partial);
	}

	public static double sign(@Nullable ClientLevel level, float partial) {
		return left <= 0 || level == null ? 0.0 : Gale.sign(level.getGameTime() + (double) partial);
	}

	/** Whether the player stands where the gusts push, and a gust is near or there. */
	public static boolean threatens(Minecraft client) {
		LocalPlayer player = client.player;
		return player != null && client.level != null && sign(client.level, 0.0F) > 0.0 && zone(player.position(), 0.0);
	}

	private static boolean zone(Vec3 world, double around) {
		Vec3 at = Osmara.toMap(world);

		for (OsmaraMap.Zone zone : OsmaraMap.get().zones()) {
			if (zone.name().startsWith("gale.")) {
				AABB box = zone.box();

				if ((around > 0.0 ? box.inflate(around) : box).contains(at)) {
					return true;
				}
			}
		}

		return false;
	}

	private static void tick(Minecraft client) {
		if (left <= 0) {
			return;
		}

		LocalPlayer player = client.player;
		ClientLevel level = client.level;

		if (player == null || level == null || !Osmara.is(level)) {
			left = 0;
			return;
		}

		if (client.isPaused()) {
			return;
		}

		left--;

		if (FilmPlayer.running() || !zone(player.position(), HEARD)) {
			return;
		}

		long time = level.getGameTime();
		double sign = Gale.sign(time);
		double force = Gale.force(time);

		if (Math.floorMod(time, Gale.ROUND) == Gale.CALM + 1) {
			VoyageSounds.play("voyage.wind_high", 1.5F, 1.15F, player.position().add(Gale.WAY.scale(-6.0)).add(0.0, 2.0, 0.0));
		} else if (Math.floorMod(time, Gale.ROUND) == Gale.CALM + Gale.SIGN - 4) {
			VoyageSounds.play("voyage.wind_high", 1.8F, 0.8F, player.position().add(Gale.WAY.scale(-3.0)).add(0.0, 1.0, 0.0));
		}

		if (sign > 0.0) {
			streaks(level, player.position(), sign, force);
		}

		if (force <= 0.0 || !zone(player.position(), 0.0) || player.isShiftKeyDown() || player.onClimbable() || player.isSpectator() || player.getAbilities().flying || player.isPassenger()) {
			return;
		}

		BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();

		if (Gale.lee(player.position(), pos -> level.getBlockState(cell.set(pos)).isCollisionShapeFullBlock(level, cell))) {
			return;
		}

		player.setDeltaMovement(player.getDeltaMovement().add(Gale.push(force, player.onGround())));
	}

	/** Dust and grains of salt that fly past, along the way it will push: few and slow first, then many and fast. */
	private static void streaks(ClientLevel level, Vec3 around, double sign, double force) {
		RandomSource random = level.getRandom();
		double fast = 0.25 + 0.35 * sign + 0.5 * force;

		for (int i = Puffs.count(1.0 + 3.0 * sign + 5.0 * force); i > 0; i--) {
			double side = random.nextDouble() * 9.0 - 4.5;
			Vec3 from = around.add(Gale.WAY.scale(-7.0 + random.nextDouble() * 4.0)).add(-Gale.WAY.z * side, 0.1 + random.nextDouble() * 3.4, Gale.WAY.x * side);

			if (!level.getBlockState(BlockPos.containing(from)).isAir()) {
				continue;
			}

			Puffs.add(from, EffectsTiles.DOT).speed(Gale.WAY.x * fast, (random.nextDouble() - 0.5) * 0.03, Gale.WAY.z * fast).size(0.02 + 0.014 * force, 0.02).life((int) (9.0 / fast)).colour(0xE8DCC4).alpha(0.5 + 0.4 * sign)
					.lit(level).stretch(3.0 + 3.0 * force).drag(1.0).in(3);
		}
	}
}
