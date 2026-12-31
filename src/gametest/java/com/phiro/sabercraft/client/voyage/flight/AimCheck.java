package com.phiro.sabercraft.client.voyage.flight;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;

/**
 * Phase 34: whether one hits a fighter that flies across in front of one: with the guns of the sortie, without the game.
 * Shooting well has to hit, following it with the sight (a little late, as a hand is) most of the time, and somebody who
 * does this for the first time often enough; and shooting well does more harm.
 */
public final class AimCheck {
	/** A way to aim: at the point where the bolt meets it or at the ship itself, so many ticks late, so many degrees beside it, and how many volleys of a hundred have to hit at the least. */
	private record Hand(String name, boolean ahead, int late, double beside, int least) {
	}

	private static final Hand[] HANDS = {new Hand("well", true, 0, 0.0, 78), new Hand("at the mark, late", true, 3, 1.0, 70), new Hand("at the ship, late", false, 3, 1.0, 65), new Hand("for the first time", false, 6, 2.5, 35)};
	private static final double[] FAR = {45.0, 90.0, 150.0};
	private static final double[] SPEEDS = {1.6, 3.0, 4.4};

	private AimCheck() {
	}

	private static double[] turned(Vec3 d) {
		return new double[] {Math.toDegrees(Math.atan2(-d.x, d.z)), -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)))};
	}

	private static Field field(String name) throws ReflectiveOperationException {
		Field f = PilotBattle.class.getDeclaredField(name);
		f.setAccessible(true);
		return f;
	}

	/** Volleys, those that hit, and the harm they did. */
	private static double[] shoot(Hand hand, double far, double speed) throws ReflectiveOperationException {
		Method guns = PilotBattle.class.getDeclaredMethod("guns", Battle.Input.class);
		Method bolts = Battle.class.getDeclaredMethod("bolts");
		guns.setAccessible(true);
		bolts.setAccessible(true);
		Field shots = field("shots");
		Field yaw = field("aimYaw");
		Field pitch = field("aimPitch");
		Random r = new Random(5);
		double[] sum = new double[3];

		for (int run = 0; run < 8; run++) {
			SortieBattle b = (SortieBattle) new FlightPreview("convoy@1.0@" + run).battle;
			b.ships.clear();
			b.hulks.clear();
			Ship ship = new Ship(Ship.Kind.SPRAT, true, Vec3.ZERO, 0.0F, 0.0F);
			ship.health = 1.0E6F;
			b.ships.add(ship);
			Vec3 me = b.me.pos();
			double x = (r.nextDouble() - 26.0) * speed;
			double y = 6.0 + r.nextDouble() * 10.0;
			double z = far;
			double turn = (r.nextDouble() - 0.5) * 0.03;
			double way = 0.0;
			double beside = 0.0;
			double over = 0.0;
			Deque<double[]> eyes = new ArrayDeque<>();

			for (int i = 0; i < 75; i++) {
				b.time++;
				me = me.add(0.0, 0.0, 1.6);
				b.me.keep();
				b.me.x = me.x;
				b.me.y = me.y;
				b.me.z = me.z;
				ship.keep();
				way += turn;
				x += speed * Math.cos(way);
				z += speed * Math.sin(way);
				y += 0.2;
				ship.x = me.x + x;
				ship.y = me.y + y;
				ship.z = me.z + z;

				if (i == 0) {
					ship.keep();
				}

				Vec3 goal = hand.ahead ? Battle.meet(b.me.pos(), ship.pos(), ship.moved(), PilotBattle.GUN) : ship.pos();
				eyes.addLast(turned(goal.subtract(b.eye(1.0F).at())));

				while (eyes.size() > hand.late + 1) {
					eyes.removeFirst();
				}

				beside = beside * 0.85 + r.nextGaussian() * hand.beside * 0.527;
				over = over * 0.85 + r.nextGaussian() * hand.beside * 0.527;
				b.me.yaw = (float) (eyes.getFirst()[0] + beside);
				b.me.pitch = (float) (eyes.getFirst()[1] + over);
				yaw.setFloat(b, b.me.yaw);
				pitch.setFloat(b, b.me.pitch);
				b.heat = 0.0F;
				b.hot = false;
				int fired = shots.getInt(b);
				float health = ship.health;
				guns.invoke(b, new Battle.Input(b.me.yaw, b.me.pitch, 1.0F, 0.0F, false, false, i > 8 && i < 58, false, false));
				sum[0] += shots.getInt(b) - fired;
				bolts.invoke(b);

				if (ship.health < health) {
					sum[1]++;
					sum[2] += health - ship.health;
				}
			}
		}

		return sum;
	}

	/** How it went, line by line; the number of faults (their lines begin with FAULT). */
	public static int all(Consumer<String> say) {
		int faults = 0;
		List<Double> harm = new ArrayList<>();

		try {
			for (Hand hand : HANDS) {
				double[] whole = new double[3];
				StringBuilder line = new StringBuilder();

				for (double far : FAR) {
					for (double speed : SPEEDS) {
						double[] one = shoot(hand, far, speed);
						line.append(String.format(Locale.ROOT, " %.0f/%.1f: %.0f%%", far, speed, 100.0 * one[1] / one[0]));

						for (int i = 0; i < 3; i++) {
							whole[i] += one[i];
						}
					}
				}

				double hits = 100.0 * whole[1] / whole[0];
				harm.add(whole[2] / Math.max(1.0, whole[0]));
				boolean fault = hits < hand.least;
				faults += fault ? 1 : 0;
				say.accept((fault ? "FAULT " : "") + "aimed " + hand.name + ": " + Math.round(hits) + " of 100 volleys hit, " + Math.round(harm.getLast()) + " each;" + line);
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}

		if (harm.getFirst() < harm.getLast() * 1.5) {
			faults++;
			say.accept("FAULT it is hardly worth while to aim well");
		}

		return faults;
	}

	public static void main(String[] args) {
		System.exit(all(System.out::println) == 0 ? 0 : 1);
	}
}
