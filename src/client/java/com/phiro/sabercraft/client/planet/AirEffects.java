package com.phiro.sabercraft.client.planet;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.VoyageEffects;

/**
 * Phase 34: the effects the story can show by name ({@code s.effect(name, at, size)}): dust sparks
 * blast splash steam spray saltburst glow ring lampflare debris leaves embers bubble fogpuff
 * shockwave. Size 1 is about as large as a person.
 */
public final class AirEffects {
	private static final int[] CLOUDS = {EffectsTiles.PUFF_A, EffectsTiles.PUFF_B, EffectsTiles.PUFF_C};
	private static final int SALT = 0xEADFC8;
	private static final int DUST = 0xBFAE8E;

	private AirEffects() {
	}

	static void init() {
		ActorScene.layer(PlainSea::draw);
		ActorScene.layer(Surges::draw);
		ActorScene.layer(Motes::draw);
		ActorScene.layer(Puffs::draw);
		VoyageEffects.add("dust", (level, at, size) -> cloud(level, at, size, 9, DUST, 0.55, 0.05, 26, 0.0));
		VoyageEffects.add("rubble", AirEffects::rubble);
		VoyageEffects.add("smoke", AirEffects::smoke);
		VoyageEffects.add("sparks", AirEffects::sparks);
		VoyageEffects.add("flame", AirEffects::flame);
		VoyageEffects.add("blast", AirEffects::blast);
		VoyageEffects.add("splash", AirEffects::splash);
		VoyageEffects.add("steam", AirEffects::steam);
		VoyageEffects.add("spray", AirEffects::spray);
		VoyageEffects.add("saltburst", AirEffects::saltburst);
		VoyageEffects.add("glow", (level, at, size) -> {
			Puffs.add(at, EffectsTiles.DOT).light().size(size * 0.7, size * 1.1).life(34).in(9).colour(0xFFD9A0).alpha(0.9);
			Shine.flash(at, 0xFFD9A0, 3.0 + size * 2.0, 0.7, 34);
		});
		// (Light from far below that shines through the top of the fog.)
		VoyageEffects.add("deeplight", AirEffects::deeplight);
		// (Red light and heat out of a shaft, with sparks in it: something below burns.)
		VoyageEffects.add("furnace", AirEffects::furnace);
		VoyageEffects.add("ring", (level, at, size) -> Puffs.add(at, EffectsTiles.RING).light().size(size * 0.2, size * 1.8).life(24).in(2).colour(0xBFEFE6).alpha(0.8));
		VoyageEffects.add("lampflare", AirEffects::lampflare);
		VoyageEffects.add("glint", AirEffects::glint);
		VoyageEffects.add("debris", AirEffects::debris);
		VoyageEffects.add("leaves", AirEffects::leaves);
		VoyageEffects.add("embers", AirEffects::embers);
		VoyageEffects.add("bubble", AirEffects::bubbles);
		VoyageEffects.add("fogpuff", AirEffects::fogpuff);
		VoyageEffects.add("shockwave", AirEffects::shockwave);
		VoyageEffects.add("mist", (level, at, size) -> cloud(level, at, size * 1.5, 14, 0xDCE6E6, 0.4, 0.035, 34, 0.006));
		VoyageEffects.add("electric", AirEffects::electric);
		VoyageEffects.add("lifted", AirEffects::lifted);
	}

	/** A great light far below: many soft shines on each other, each turned a little further, so that no corner is left. */
	private static void deeplight(ClientLevel level, Vec3 at, double size) {
		int n = 18;

		for (int i = 0; i < n; i++) {
			double wide = size * (0.35 + 0.65 * i / (n - 1.0));
			Puffs.add(at.add(0.0, i * 0.02, 0.0), EffectsTiles.DOT).light().flat().size(wide * 0.8, wide).life(90).in(40).turn(i * 37.0, i % 2 == 0 ? 0.12 : -0.12).colour(0x6FE6D8).alpha(0.09);
		}
	}

	private static void furnace(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();

		for (int i = 0; i < 5; i++) {
			Puffs.add(at.add(0.0, i * size * 0.22, 0.0), EffectsTiles.DOT).light().flat().size(size * (1.9 - i * 0.2), size * (2.0 - i * 0.2)).life(36).in(12).turn(random.nextInt(360), 0.2).colour(0xFF5A28).alpha(0.16 - i * 0.022);
		}

		for (int i = Puffs.count(6); i > 0; i--) {
			Puffs.add(at.add(spread(random) * size * 0.6, 0.0, spread(random) * size * 0.6), EffectsTiles.DOT).light().speed(spread(random) * 0.01, 0.05 + random.nextDouble() * 0.06, spread(random) * 0.01).drag(0.985)
					.size(0.05, 0.02).life(34 + random.nextInt(20)).in(3).colour(0xFFB060).alpha(0.9);
		}

		Shine.flash(at.add(0.0, size * 0.5, 0.0), 0xFF5A28, 4.0 + size * 2.6, 0.9, 34);
	}

	private static double spread(RandomSource random) {
		return random.nextDouble() * 2.0 - 1.0;
	}

	/** A cloud that swells and thins out: the ground of most of these. */
	static void cloud(ClientLevel level, Vec3 at, double size, int count, int colour, double alpha, double speed, int life, double lift) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(count);

		for (int i = 0; i < n; i++) {
			double a = random.nextDouble() * Math.PI * 2.0;
			double v = speed * (0.4 + random.nextDouble()) * Math.sqrt(size);
			Vec3 from = at.add(spread(random) * size * 0.35, random.nextDouble() * size * 0.3, spread(random) * size * 0.35);
			Puffs.add(from, CLOUDS[random.nextInt(3)]).speed(Math.cos(a) * v, lift + speed * 0.25 * random.nextDouble(), Math.sin(a) * v).drag(0.93)
					.size(size * (0.22 + 0.2 * random.nextDouble()), size * (0.7 + 0.5 * random.nextDouble())).life((int) (life * (0.7 + 0.6 * random.nextDouble()))).in(2)
					.turn(random.nextInt(360), spread(random) * 2.0).colour(colour).lit(level).alpha(alpha * (0.6 + 0.4 * random.nextDouble()));
		}
	}

	/** Masonry comes down: a wall of dust that rolls along the ground on all sides, and a tower of it that climbs and hangs there. */
	private static void rubble(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(12);

		for (int i = 0; i < n; i++) {
			double a = (i + random.nextDouble()) * Math.PI * 2.0 / n;
			double v = (0.16 + 0.10 * random.nextDouble()) * Math.sqrt(size);
			int tone = random.nextInt(3) == 0 ? 0xA79A84 : DUST;
			Puffs.add(at.add(Math.cos(a) * size * 0.25, 0.2 + random.nextDouble() * size * 0.12, Math.sin(a) * size * 0.25), CLOUDS[random.nextInt(3)]).speed(Math.cos(a) * v, 0.012 + 0.02 * random.nextDouble(), Math.sin(a) * v).drag(0.94)
					.size(size * 0.22, size * (0.55 + 0.35 * random.nextDouble())).life(58 + random.nextInt(40)).in(2).turn(random.nextInt(360), spread(random) * 1.2).colour(tone).lit(level, 0.42F).alpha(0.62);
		}

		n = Puffs.count(8);

		for (int i = 0; i < n; i++) {
			int tone = i % 2 == 0 ? 0xB3A68E : 0x968B78;
			Puffs.add(at.add(spread(random) * size * 0.4, random.nextDouble() * size * 0.5, spread(random) * size * 0.4), CLOUDS[random.nextInt(3)]).speed(spread(random) * 0.035, 0.05 + 0.07 * random.nextDouble(), spread(random) * 0.035).drag(0.96)
					.size(size * 0.3, size * (0.75 + 0.45 * random.nextDouble())).life(74 + random.nextInt(50)).in(3).turn(random.nextInt(360), spread(random) * 0.9).colour(tone).lit(level, 0.42F).alpha(0.60);
		}
	}

	/** What a fire leaves behind it: hangs there, spreads and is gone. */
	private static void smoke(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(3);

		for (int i = 0; i < n; i++) {
			int grey = 0x4A + random.nextInt(0x28);
			Puffs.add(at.add(spread(random) * 0.22 * size, spread(random) * 0.18 * size, spread(random) * 0.22 * size), CLOUDS[random.nextInt(3)]).speed(spread(random) * 0.02, 0.008 + spread(random) * 0.015, spread(random) * 0.02)
					.drag(0.98).size(size * 0.22, size * (0.75 + 0.55 * random.nextDouble())).life(38 + random.nextInt(26)).in(2).turn(random.nextInt(360), spread(random) * 1.4)
					.colour(grey << 16 | grey - 4 << 8 | grey - 9).alpha(0.55);
		}
	}

	/** A tongue of fire out of a torn place, for a moment: many of them, one after the other, are a fire. */
	private static void flame(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		Shine.flash(at, 0xFF8A40, 3.5 + 2.5 * Math.sqrt(size), 0.9, 9);
		Puffs.add(at, EffectsTiles.DOT).light().size(size * 1.1, size * 0.7).life(6).colour(0xE0702A).alpha(0.55);

		for (int i = 0; i < 2; i++) {
			Puffs.add(at.add(spread(random) * 0.2 * size, 0.1 * size, spread(random) * 0.2 * size), EffectsTiles.FLARE).light().speed(spread(random) * 0.03 * size, 0.05 * size, spread(random) * 0.03 * size)
					.size(size * (0.45 + 0.2 * random.nextDouble()), size * 0.16).life(5 + random.nextInt(4)).turn(random.nextInt(360), spread(random) * 9.0).colour(i == 0 ? 0xFFD890 : 0xFF8A34);
		}
	}

	private static void sparks(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		Shine.flash(at, 0xFFC070, 3.0 + 1.5 * Math.sqrt(size), 0.8, 8);
		int n = Puffs.count(16 * Math.sqrt(size) + 4);
		Puffs.add(at, EffectsTiles.STAR).light().size(0.5 * size, 0.1).life(5).colour(0xFFE2B0).turn(random.nextInt(90), 0.0);

		for (int i = 0; i < n; i++) {
			double v = 0.10 + 0.22 * random.nextDouble();
			Puffs.add(at, EffectsTiles.STREAK).light().speed(spread(random) * v * size, (random.nextDouble() * 1.1 - 0.15) * v * size, spread(random) * v * size).gravity(0.016).drag(0.95)
					.size(0.018, 0.008).stretch(1.6).life(9 + random.nextInt(16)).colour(i % 3 == 0 ? 0xFFF0C8 : 0xFFAE50).bounce();
		}
	}

	/** What lies about where the Force holds something great: small stones and dust leave the ground, hang there and turn. ({@code size}: how far round.) */
	private static void lifted(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(5);

		for (int i = 0; i < n; i++) {
			int grey = 0x5C + random.nextInt(0x26);
			Puffs.add(at.add(spread(random) * size, random.nextDouble() * 0.3, spread(random) * size * 0.6), EffectsTiles.SHARD).solid().speed(spread(random) * 0.004, 0.022 + 0.022 * random.nextDouble(), spread(random) * 0.004).drag(0.985)
					.size(0.045 + 0.06 * random.nextDouble(), 0.02).life(56 + random.nextInt(34)).turn(random.nextInt(360), spread(random) * 5.0).colour(grey << 16 | grey - 6 << 8 | grey - 14);
		}

		for (int i = 0; i < Puffs.count(7); i++) {
			Puffs.add(at.add(spread(random) * size, random.nextDouble() * 1.2, spread(random) * size * 0.6), EffectsTiles.DOT).light().speed(spread(random) * 0.006, 0.010 + 0.012 * random.nextDouble(), spread(random) * 0.006).drag(0.99)
					.size(0.022 + 0.02 * random.nextDouble(), 0.01).life(44 + random.nextInt(30)).in(8).colour(0xB9C8D2).alpha(0.7);
		}
	}

	/** A short circuit: a cold flash and thin blue sparks that fly out straight and are gone at once. */
	private static void electric(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		Shine.flash(at, 0x9CD4FF, 4.0 + 2.5 * Math.sqrt(size), 1.4, 5);
		int n = Puffs.count(14 * Math.sqrt(size) + 3);
		Puffs.add(at, EffectsTiles.STAR).light().size(0.55 * size, 0.15).life(4).colour(0xBFE6FF).turn(random.nextInt(90), 0.0);

		for (int i = 0; i < n; i++) {
			double v = 0.12 + 0.26 * random.nextDouble();
			Vec3 from = at.add(spread(random) * 0.2 * size, spread(random) * 0.3 * size, spread(random) * 0.2 * size);
			Puffs.add(from, EffectsTiles.STREAK).light().speed(spread(random) * v * Math.sqrt(size), spread(random) * v * Math.sqrt(size), spread(random) * v * Math.sqrt(size)).gravity(0.004).drag(0.86)
					.size(0.016, 0.006).stretch(1.9).life(5 + random.nextInt(9)).colour(i % 3 == 0 ? 0xF0FAFF : 0x7CC8FF).bounce();
		}
	}

	private static void blast(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		Shine.flash(at, 0xFFAA58, 6.0 + 6.0 * Math.sqrt(size), 2.4, 16);
		Puffs.add(at, EffectsTiles.DOT).light().size(size * 2.6, size * 1.2).life(9).colour(0xFFC078);
		Puffs.add(at, EffectsTiles.FLARE).light().size(size * 0.7, size * 1.9).life(7).colour(0xFFE6B8).turn(random.nextInt(360), 3.0);
		Puffs.add(at, EffectsTiles.FLARE).light().size(size * 0.5, size * 1.4).life(10).colour(0xFF8A3C).turn(random.nextInt(360), -4.0);
		Puffs.add(at, EffectsTiles.RING).light().size(size * 0.3, size * 2.6).life(8).colour(0xFFD8A8).alpha(0.16);
		int n = Puffs.count(9);

		for (int i = 0; i < n; i++) {
			// Fire that turns to smoke: a bright cloud on a dark one.
			Vec3 way = new Vec3(spread(random), spread(random) * 0.8 + 0.25, spread(random)).normalize().scale(0.10 * size * (0.4 + random.nextDouble()));
			Vec3 from = at.add(way.scale(2.0));
			float turn = random.nextInt(360);
			Puffs.add(from, CLOUDS[i % 3]).speed(way).drag(0.88).size(size * 0.35, size * (0.9 + 0.5 * random.nextDouble())).life(26 + random.nextInt(22)).colour(0x3A332E).alpha(0.75)
					.turn(turn, spread(random) * 2.0).gravity(-0.0014);
			Puffs.add(from, EffectsTiles.DOT).light().speed(way).drag(0.88).size(size * 0.55, size * 0.35).life(11 + random.nextInt(7)).colour(0xFF8C32).alpha(0.8);
		}

		sparks(level, at, size * 1.5);
		debris(level, at, size * 0.7);
	}

	private static void splash(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(12 * Math.sqrt(size) + 3);

		for (int i = 0; i < n; i++) {
			double a = random.nextDouble() * Math.PI * 2.0;
			double v = 0.05 + 0.08 * random.nextDouble();
			Puffs.add(at, EffectsTiles.DROP).speed(Math.cos(a) * v * size, 0.13 + 0.13 * random.nextDouble() * Math.sqrt(size), Math.sin(a) * v * size).gravity(0.018).drag(0.98)
					.size(0.16 * size, 0.26 * size).life(16 + random.nextInt(8)).turn(random.nextInt(360), spread(random) * 5.0).colour(0xDDEFEF).lit(level).alpha(0.8);
		}

		Puffs.add(at.add(0.0, 0.05, 0.0), EffectsTiles.RING).light().flat().size(size * 0.3, size * 1.5).life(18).colour(0x8FA8A8).alpha(0.4);
	}

	private static void steam(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(5);

		for (int i = 0; i < n; i++) {
			Puffs.add(at.add(spread(random) * 0.15 * size, 0.0, spread(random) * 0.15 * size), CLOUDS[random.nextInt(3)]).speed(spread(random) * 0.02 + 0.012, 0.07 + 0.05 * random.nextDouble(),
					spread(random) * 0.02 + 0.008).drag(0.97).size(size * 0.16, size * (0.7 + 0.5 * random.nextDouble())).life(34 + random.nextInt(24)).in(4)
					.turn(random.nextInt(360), spread(random) * 1.6).colour(0xF0F2F0).lit(level).alpha(0.36);
		}
	}

	private static void spray(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(9 * Math.sqrt(size) + 2);

		for (int i = 0; i < n; i++) {
			Puffs.add(at, i % 3 == 0 ? EffectsTiles.PUFF_C : EffectsTiles.DROP).speed(spread(random) * 0.07 * size, (0.10 + 0.14 * random.nextDouble()) * Math.sqrt(size), spread(random) * 0.07 * size)
					.gravity(0.012).drag(0.965).size(0.14 * size, 0.5 * size).life(18 + random.nextInt(12)).turn(random.nextInt(360), spread(random) * 4.0).colour(0xE8F2EE).lit(level).alpha(0.5);
		}
	}

	private static void saltburst(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		cloud(level, at, size * 1.3, 11, SALT, 0.75, 0.10, 30, 0.02);
		int n = Puffs.count(20 * Math.sqrt(size));

		for (int i = 0; i < n; i++) {
			double a = random.nextDouble() * Math.PI * 2.0;
			double v = (0.05 + 0.13 * random.nextDouble()) * Math.sqrt(size);
			Puffs.add(at, EffectsTiles.FLAKE).speed(Math.cos(a) * v, 0.12 + 0.18 * random.nextDouble() * Math.sqrt(size), Math.sin(a) * v).gravity(0.017).drag(0.97)
					.size(0.03 + 0.05 * random.nextDouble(), 0.03).life(24 + random.nextInt(20)).turn(random.nextInt(360), spread(random) * 14.0).colour(0xFFFBF2).lit(level).bounce();
		}
	}

	/** The sun in a piece of glass, far away. */
	private static void glint(ClientLevel level, Vec3 at, double size) {
		Puffs.add(at, EffectsTiles.STAR).light().size(size * 0.5, size * 2.2).life(9).in(2).colour(0xFFFFFF);
		Puffs.add(at, EffectsTiles.DOT).light().size(size * 0.8, size * 1.1).life(7).in(2).colour(0xFFFFF0).alpha(0.9);
	}

	private static void lampflare(ClientLevel level, Vec3 at, double size) {
		Shine.flash(at, 0xFFD9A0, 5.0 + 4.0 * size, 1.5, 18);
		Puffs.add(at, EffectsTiles.DOT).light().size(size * 3.0, size * 3.6).life(16).in(2).colour(0xFFCE8A).alpha(0.8);
		Puffs.add(at, EffectsTiles.STAR).light().size(size * 1.2, size * 1.9).life(13).in(2).colour(0xFFF2D8);
		Puffs.add(at, EffectsTiles.RING).light().size(size * 0.4, size * 4.0).life(18).colour(0xFFD9A0).alpha(0.35);
	}

	private static void debris(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(10 * Math.sqrt(size) + 2);

		for (int i = 0; i < n; i++) {
			double v = (0.07 + 0.16 * random.nextDouble()) * Math.sqrt(size);
			Puffs.add(at, EffectsTiles.SHARD).solid().speed(spread(random) * v, 0.08 + 0.18 * random.nextDouble() * Math.sqrt(size), spread(random) * v).gravity(0.022).drag(0.985)
					.size((0.05 + 0.09 * random.nextDouble()) * Math.sqrt(size), 0.03).life(40 + random.nextInt(30)).turn(random.nextInt(360), spread(random) * 22.0)
					.colour(i % 2 == 0 ? 0x8A8278 : 0x6A5644).bounce();
		}
	}

	private static void leaves(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(9 * size);

		for (int i = 0; i < n; i++) {
			Puffs.add(at.add(spread(random) * size, random.nextDouble() * size, spread(random) * size), EffectsTiles.LEAF).speed(0.03 + spread(random) * 0.03, 0.02 * random.nextDouble(), 0.02 + spread(random) * 0.03)
					.gravity(0.0016).drag(0.96).size(0.09 + 0.05 * random.nextDouble(), 0.09).life(80 + random.nextInt(60)).in(4).turn(random.nextInt(360), spread(random) * 7.0)
					.colour(i % 3 == 0 ? 0x8E7E4A : 0x5E7A5C).lit(level).bounce();
		}
	}

	private static void embers(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(7 * size);

		for (int i = 0; i < n; i++) {
			Puffs.add(at.add(spread(random) * 0.3 * size, 0.0, spread(random) * 0.3 * size), EffectsTiles.DOT).light().speed(spread(random) * 0.02 + 0.01, 0.03 + 0.05 * random.nextDouble(), spread(random) * 0.02)
					.gravity(-0.0008).drag(0.975).size(0.028 + 0.02 * random.nextDouble(), 0.008).life(36 + random.nextInt(40)).colour(i % 2 == 0 ? 0xFF9A3C : 0xFF6A28);
		}
	}

	private static void bubbles(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		int n = Puffs.count(6 * size);

		for (int i = 0; i < n; i++) {
			double r = 0.04 + 0.07 * random.nextDouble();
			Puffs.add(at.add(spread(random) * 0.3 * size, spread(random) * 0.2 * size, spread(random) * 0.3 * size), EffectsTiles.BUBBLE).speed(spread(random) * 0.012, 0.03 + 0.03 * random.nextDouble(), spread(random) * 0.012)
					.drag(0.99).size(r, r * 1.3).life(26 + random.nextInt(24)).in(3).colour(0xD8F4F0).alpha(0.8);
		}
	}

	private static void fogpuff(ClientLevel level, Vec3 at, double size) {
		int colour = OsmaraSky.tideColour(OsmaraClient.hour(1.0F));
		RandomSource random = level.getRandom();
		int n = Puffs.count(8);

		for (int i = 0; i < n; i++) {
			double a = random.nextDouble() * Math.PI * 2.0;
			double v = 0.05 * (0.4 + random.nextDouble()) * Math.sqrt(size);
			Puffs.add(at.add(spread(random) * size * 0.3, spread(random) * size * 0.2, spread(random) * size * 0.3), i % 3 == 0 ? EffectsTiles.MIST : CLOUDS[random.nextInt(3)])
					.speed(Math.cos(a) * v, 0.012, Math.sin(a) * v).drag(0.95).size(size * 0.4, size * 1.3).life(44 + random.nextInt(24)).in(5).turn(random.nextInt(360), spread(random)).colour(colour).alpha(0.5);
		}
	}

	private static void shockwave(ClientLevel level, Vec3 at, double size) {
		RandomSource random = level.getRandom();
		Puffs.add(at.add(0.0, 0.08, 0.0), EffectsTiles.RING).light().flat().size(size * 0.4, size * 4.2).life(14).colour(0xFFFFFF).alpha(0.7);
		Puffs.add(at, EffectsTiles.RING).light().size(size * 0.3, size * 2.6).life(9).colour(0xE0F0FF).alpha(0.5);
		int n = Puffs.count(20);

		for (int i = 0; i < n; i++) {
			double a = i * Math.PI * 2.0 / n + random.nextDouble() * 0.2;
			double v = 0.30 * Math.sqrt(size);
			Puffs.add(at.add(Math.cos(a) * 0.4 * size, 0.12, Math.sin(a) * 0.4 * size), CLOUDS[i % 3]).speed(Math.cos(a) * v, 0.015, Math.sin(a) * v).drag(0.88).size(size * 0.25, size * 0.75)
					.life(18 + random.nextInt(10)).turn(random.nextInt(360), 2.0).colour(DUST).lit(level).alpha(0.5);
		}
	}
}
