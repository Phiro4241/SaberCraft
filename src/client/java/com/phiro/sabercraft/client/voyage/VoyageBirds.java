package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the birds one hears without anybody meaning them. All of them wait for one turn, so that never several
 * start by themselves at once: a few voices with long, uneven gaps, then nothing at all for minutes. Each comes from
 * somewhere else than the one before, near or far, sometimes one far away answers. They are soft, and they keep quiet
 * while somebody speaks, in films, in fights, in a storm and in the fog, and for a good while after one has arrived.
 * (What a bird cries because the player has frightened it is not theirs: {@code Wildlife}.)
 */
final class VoyageBirds {
	/** So long nothing at first (ticks): least, and so much more by chance. */
	private static final int FIRST = 900;
	private static final int FIRST_MORE = 1900;
	/** Between two voices of a spell. */
	private static final int GAP = 380;
	private static final int GAP_MORE = 1500;
	/** Between two spells. */
	private static final int REST = 2600;
	private static final int REST_MORE = 4800;
	/** Never closer to where the last one came from (radians). */
	private static final double ASIDE = 1.1;

	/** How likely it is here and now, 0 to 1. */
	private interface Level {
		float of(VoyageAmbience.Around a);
	}

	/** A voice: its sound, how loud at its place, from how far, how high over the ear, where it belongs. */
	private record Kind(String sound, float volume, double from, double to, double low, double high, Level level) {
	}

	/** One bird now: from where (measured from the ear), and after how many ticks. */
	record Voice(String sound, float volume, Vec3 way, float pitch, int after) {
	}

	private static float water(VoyageAmbience.Around a) {
		return Math.max(a.near(0.0, 42.0, "quarter.quay", "quarter.dock"), a.near(0.0, 34.0, "area.lighthouse", "area.oldquay"));
	}

	private static float roofs(VoyageAmbience.Around a) {
		return Math.max(a.near(0.0, 16.0, "quarter.houses", "quarter.market", "area.uppertown"), a.near(0.0, 16.0, "area.farms", "area.mistwharf"));
	}

	/** Out in the open country. */
	private static float land(VoyageAmbience.Around a) {
		return 1.0F - a.near(0.0, 30.0, "area.keelhaven", "area.dusk", "area.fort");
	}

	private static final List<Kind> KINDS = List.of(
			new Kind("gull", 0.58F, 14.0, 30.0, 4.0, 16.0, a -> 0.8F * water(a) * a.day(6.5, 18.5)),
			new Kind("gull_far", 0.85F, 34.0, 70.0, 6.0, 26.0, a -> 0.6F * a.near(0.0, 70.0, "area.keelhaven", "area.lighthouse", "area.oldquay") * a.day(5.8, 19.0)),
			new Kind("bird_chirr", 0.6F, 9.0, 24.0, 3.0, 9.0, a -> Math.max(roofs(a), 0.25F * land(a)) * a.day(5.4, 18.8)),
			new Kind("bird_whistle", 0.75F, 24.0, 52.0, 2.0, 18.0,
					a -> land(a) * (1.0F - 0.5F * a.canyon) * (0.4F + 0.6F * Math.max(a.day(4.8, 8.0), a.day(16.5, 20.0))) * a.day(4.8, 20.0)),
			new Kind("bird_wings", 0.55F, 5.0, 13.0, 2.0, 6.0, a -> 0.4F * Math.max(0.4F * land(a), Math.max(water(a), roofs(a))) * a.day(6.0, 19.0)),
			new Kind("bird_dusk", 0.7F, 22.0, 46.0, 2.0, 12.0, a -> 0.9F * Math.max(a.day(18.6, 22.8), 0.6F * a.day(3.6, 5.6)) * (1.0F - a.near(0.0, 10.0, "area.dusk", "area.fort"))));

	private final RandomSource random;
	private int pause;
	/** So many more voices before the next rest. */
	private int left;
	private double turn;
	private @Nullable Kind last;

	VoyageBirds(RandomSource random) {
		this.random = random;
		this.arrive();
	}

	/** Somebody has just come into the world, or back into it. */
	void arrive() {
		this.pause = FIRST + this.random.nextInt(FIRST_MORE);
		this.left = this.spell();
		this.turn = this.random.nextDouble() * Math.PI * 2.0;
		this.last = null;
	}

	private int spell() {
		return 1 + this.random.nextInt(3) + (this.random.nextInt(4) == 0 ? 1 : 0);
	}

	/**
	 * One tick. Mostly: nothing.
	 *
	 * @param quiet whether a bird would disturb just now (it waits a little longer then)
	 */
	List<Voice> tick(VoyageAmbience.Around a, boolean quiet, List<Vec3> seen) {
		if (--this.pause > 0) {
			return List.of();
		}

		// (In the fog, in a storm and deep in a house: later.)
		float calm = a.outside(0.15F) * (1.0F - Mth.clamp((a.weather - 0.2F) / 0.3F, 0.0F, 1.0F)) * (a.tide < 42.0F || a.y > a.tide + 14.0 ? 1.0F : 0.0F);
		Kind kind = quiet || calm < 0.3F ? null : this.choose(a);

		if (kind == null) {
			this.pause = 140 + this.random.nextInt(260);
			return List.of();
		}

		List<Voice> voices = new ArrayList<>();
		voices.add(this.voice(kind, kind.volume() * calm, seen, 0));

		// Now and then one answers, from farther away and from another side.
		if (!kind.sound().equals("bird_wings") && this.random.nextInt(4) == 0) {
			Kind far = kind.sound().equals("gull") ? KINDS.get(1) : kind;
			voices.add(this.voice(far, far.volume() * calm * 0.6F, List.of(), 30 + this.random.nextInt(70)));
		}

		this.last = kind;
		// (Short gaps are likelier than long ones, but none is ever as long as the one before.)
		double r = this.random.nextDouble();

		if (--this.left > 0) {
			this.pause = GAP + (int) (GAP_MORE * r * r);
		} else {
			this.pause = REST + (int) (REST_MORE * r);
			this.left = this.spell();
		}

		return voices;
	}

	private @Nullable Kind choose(VoyageAmbience.Around a) {
		float[] levels = new float[KINDS.size()];
		float all = 0.0F;

		for (int i = 0; i < levels.length; i++) {
			float level = KINDS.get(i).level().of(a);
			levels[i] = level < 0.06F ? 0.0F : KINDS.get(i) == this.last ? level * 0.25F : level;
			all += levels[i];
		}

		// (Where hardly any belong it is mostly silent.)
		if (all <= 0.0F || this.random.nextFloat() > all * 2.5F) {
			return null;
		}

		float at = this.random.nextFloat() * all;

		for (int i = 0; i < levels.length; i++) {
			at -= levels[i];

			if (at < 0.0F && levels[i] > 0.0F) {
				return KINDS.get(i);
			}
		}

		return null;
	}

	/** @param seen the birds one can see (measured from the ear): a near cry is rather one of them */
	private Voice voice(Kind kind, float volume, List<Vec3> seen, int after) {
		Vec3 way = null;

		if (kind.sound().equals("gull") && !seen.isEmpty() && this.random.nextInt(3) != 0) {
			way = seen.get(this.random.nextInt(seen.size()));

			if (Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(way.z, way.x) - this.turn))) < Math.toDegrees(ASIDE)) {
				way = null;
			}
		}

		if (way == null) {
			double to = this.turn + ASIDE + this.random.nextDouble() * (Math.PI * 2.0 - 2.0 * ASIDE);
			double far = kind.from() + (kind.to() - kind.from()) * this.random.nextDouble();
			way = new Vec3(Math.cos(to) * far, kind.low() + (kind.high() - kind.low()) * this.random.nextDouble(), Math.sin(to) * far);
		}

		this.turn = Math.atan2(way.z, way.x);
		return new Voice(kind.sound(), volume * (0.55F + 0.45F * this.random.nextFloat()), way, 0.93F + 0.14F * this.random.nextFloat(), after);
	}

	/** Where birds are to be seen now, near enough to be heard, measured from the ear. */
	static List<Vec3> seen(Vec3 ear) {
		List<Vec3> list = new ArrayList<>();

		for (ActorView actor : ActorScene.actors()) {
			if (actor.model.equals("gulls") || actor.model.equals("gull")) {
				Vec3 way = new Vec3(actor.x, actor.y, actor.z).subtract(ear);

				if (way.length() < 34.0) {
					list.add(way);
				}
			}
		}

		return list;
	}

	/** Whether nobody wants to hear a bird just now. */
	static boolean quiet(Minecraft client) {
		return FilmPlayer.running() || VoyageMusic.fighting() || VoyageHud.speaking() || client.gui.screen() instanceof TalkScreen || !VoyageClient.state().getStringOr("place", "").equals(Where.PLANET);
	}
}
