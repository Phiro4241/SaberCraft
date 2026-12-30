package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.vehicle.Craft;

/**
 * Phase 34: ships that come, go and pass over the towns, the wheels of the wind farms, flocks of gulls and
 * the bells of the tide. Everything only near the player, never more than ten actors. Quests land and
 * start ships of their own with {@link #land}, {@link #leave} and {@link #fly}.
 *
 * <p>Marks: {@code lane.1..4} (a point of the lane, yaw: the way it goes), {@code town.dock.pad2} (yaw: the
 * nose of what stands there), {@code spin.wind.N} (the hub of a wheel, yaw: where it looks),
 * {@code gulls.N} (they circle over it), {@code town.tower.bell}. What is not there is left out.
 */
public final class Skies implements Feature {
	/** The flag that ends the Empire's ships in the sky. */
	public static final String FREE = "sky.free";
	private static final String PAD = "town.dock.pad2";
	private static final int LANES = 4;
	private static final int WHEELS = 24;
	private static final int FLOCKS = 8;

	/** A ship on its way, led by this feature. */
	private static final class Flown {
		final Actor ship;
		final Track track;
		/** The yaw it turns to where it is slow, NaN: none. */
		final float endYaw;
		final @Nullable Runnable then;
		float age;
		/** It waits there (ticks of its track) while someone stands below. */
		float hold = Float.NaN;
		int waited;
		@Nullable Vec3 pad;
		boolean lands;
		boolean leaves;
		boolean gone;
		float turn;
		Vec3 speed = Vec3.ZERO;

		Flown(Actor ship, Track track, float endYaw, @Nullable Runnable then) {
			this.ship = ship;
			this.track = track;
			this.endYaw = endYaw;
			this.then = then;
		}
	}

	private static final class Sky {
		final List<Flown> flown = new ArrayList<>();
		final List<String> wheels = new ArrayList<>();
		final List<String> flocks = new ArrayList<>();
		boolean quiet;
		int next = 60;
		int number;
		/** The ship at the second pad: how long it still stands there (ticks). */
		String docked = "";
		int stands;
		int dock = 200;
		float tide = -1.0F;
		/** Strokes of the bell still to come, and which. */
		int strokes;
		String bell = "";
		int until;
	}

	private static Sky sky(VoyageSession s) {
		return s.data(Sky.class, Sky::new);
	}

	// --- For quests ----------------------------------------------------------------------------------

	/** No ships of the harbour's day in the sky (a raid, a quiet scene): true for as long as the session is not put back. */
	public static void quiet(VoyageSession s, boolean on) {
		Sky sky = sky(s);
		sky.quiet = on;

		if (on) {
			for (Flown f : List.copyOf(sky.flown)) {
				if (f.ship.key.startsWith("sky.")) {
					sky.flown.remove(f);
					s.remove(f.ship);
				}
			}

			if (!sky.docked.isEmpty()) {
				s.dismiss(sky.docked);
				sky.docked = "";
			}
		}
	}

	/** Whether nobody of the harbour's day has the second pad; if so nobody comes there for so many ticks (a quest or a small event has it). */
	public static boolean pad(VoyageSession s, int ticks) {
		Sky sky = sky(s);

		if (!sky.docked.isEmpty()) {
			return false;
		}

		sky.dock = Math.max(sky.dock, ticks);
		return true;
	}

	/** Flies a ship along a track as a ship does (leans into turns, keeps its nose up); at its end it turns to endYaw (NaN: not). */
	public static void fly(VoyageSession s, Actor ship, Track track, float endYaw, @Nullable Runnable then) {
		start(s, ship, new Flown(ship, track, endYaw, then));
	}

	private static Flown start(VoyageSession s, Actor ship, Flown flown) {
		Sky sky = sky(s);
		sky.flown.removeIf(f -> f.ship == ship);
		ship.stop();
		ship.state = ship.state & ~5 | 2;
		sky.flown.add(flown);
		step(s, flown);
		return flown;
	}

	/**
	 * A ship comes down from the sky (or from where it flies now) onto a pad, its nose along the pad's yaw;
	 * then {@code then}. It waits over the pad while the player stands below.
	 */
	public static void land(VoyageSession s, Actor ship, Where pad, @Nullable Runnable then) {
		Vec3 p = pad.at();
		boolean flying = (ship.state & 2) != 0 && ship.pos().distanceTo(p) > 40.0 && ship.pos().distanceTo(p) < 420.0;
		double[] way = open(p, Float.NaN);
		double quick = quick(ship);
		Track track;
		Vec3 over = p.add(0.0, 11.0, 0.0);
		Vec3 near;

		if (flying) {
			Vec3 from = ship.pos();
			Vec3 back = new Vec3(from.x - p.x, 0.0, from.z - p.z).normalize();
			near = p.add(back.x * 34.0, 20.0, back.z * 34.0);
			double far = from.distanceTo(near);
			track = Track.from(from.x, from.y, from.z).to(ticks(far, 1.5 * quick), near.x, near.y, near.z);
		} else {
			Vec3 from = p.add(way[0] * 270.0, 98.0, way[1] * 270.0);
			Vec3 mid = p.add(way[0] * 112.0 - way[1] * 16.0, 44.0, way[1] * 112.0 + way[0] * 16.0);
			near = p.add(way[0] * 32.0, 19.0, way[1] * 32.0);
			track = Track.from(from.x, from.y, from.z).to(ticks(170.0, 2.3 * quick), mid.x, mid.y, mid.z).to(ticks(84.0, 1.35 * quick), near.x, near.y, near.z);
		}

		track.to((int) (62 / quick), over.x, over.y, over.z);
		int arrives = track.length();
		// It turns over the pad.
		float comes = Where.look(near, over);
		track.rest(Math.max(16, (int) (Math.abs(Mth.wrapDegrees(comes - pad.yaw())) / 1.7F) + 14));
		track.to((int) (78 / quick), p.x, p.y, p.z);
		Flown f = start(s, ship, new Flown(ship, track, pad.yaw(), then));
		f.pad = p;
		f.lands = true;
		f.hold = arrives + 8.0F;
	}

	/** A ship starts from where it stands and flies off (towards yaw, NaN: where the sky is open); it is gone then. */
	public static void leave(VoyageSession s, Actor ship, float yaw, @Nullable Runnable then) {
		Vec3 p = ship.pos();
		double[] way = open(p, yaw);
		double quick = quick(ship);
		Track track = Track.from(p.x, p.y, p.z).rest(24).to((int) (64 / quick), p.x, p.y + 13.0, p.z);
		float to = (float) Math.toDegrees(Math.atan2(-way[0], way[1]));
		track.rest(Math.max(6, (int) (Math.abs(Mth.wrapDegrees(to - ship.yaw)) / 1.7F)));
		track.to((int) (58 / quick), p.x + way[0] * 46.0, p.y + 25.0, p.z + way[1] * 46.0).to((int) (74 / quick), p.x + way[0] * 210.0, p.y + 70.0, p.z + way[1] * 210.0)
				.to((int) (86 / quick), p.x + way[0] * 560.0, p.y + 175.0, p.z + way[1] * 560.0);
		Flown f = start(s, ship, new Flown(ship, track, to, then));
		f.pad = p;
		f.leaves = true;
		s.sound(ship.look.equals("falcon") ? "voyage.falcon_start" : "voyage.ship_start", p.add(0.0, 2.0, 0.0), 4.0F, 1.0F);
	}

	private static int ticks(double far, double speed) {
		return Math.max(20, (int) (far / speed));
	}

	private static double quick(Actor ship) {
		return switch (Craft.kind(ship.look)) {
			case "falcon" -> 1.15;
			case "freighter" -> 0.75;
			case "xwing", "tie", "petrel" -> 1.4;
			default -> 1.0;
		};
	}

	/** The way (x, z) out from a place over which the land lies lowest; yaw: that one if it is given. */
	private static double[] open(Vec3 from, float yaw) {
		if (!Float.isNaN(yaw)) {
			double a = Math.toRadians(yaw);
			return new double[] {-Math.sin(a), Math.cos(a)};
		}

		OsmaraMap map = OsmaraMap.get();
		double best = Double.POSITIVE_INFINITY;
		double[] way = {1.0, 0.0};

		for (int i = 0; i < 16; i++) {
			double a = Math.PI * i / 8.0;
			double x = Math.cos(a);
			double z = Math.sin(a);
			double cost = 0.0;

			for (int d = 12; d <= 160; d += 8) {
				double high = map.surface((int) (from.x + x * d), (int) (from.z + z * d)) - from.y;
				cost += high * 0.05 + Math.max(0.0, high - 6.0 - d * 0.25) * 4.0;
			}

			if (cost < best) {
				best = cost;
				way = new double[] {x, z};
			}
		}

		return way;
	}

	/** One tick of a ship's flight. Returns whether it has arrived. */
	private static boolean step(VoyageSession s, Flown f) {
		Actor a = f.ship;
		int end = f.track.length();

		if (f.lands && f.age >= f.hold && f.age < f.hold + 2.0F && f.pad != null && f.waited < 900) {
			Vec3 pos = s.pos();
			double flat = Math.hypot(pos.x - f.pad.x, pos.z - f.pad.z);

			if (flat < (a.look.equals("falcon") ? 16.0 : 9.0) && pos.y < f.pad.y + 9.0 && !s.filming()) {
				f.waited++;
				f.age -= 1.0F;
			}
		}

		Vec3 at = f.track.at(f.age);
		Vec3 step = f.track.at(Math.min(end, f.age + 1.0F)).subtract(f.track.at(Math.max(0.0F, f.age - 1.0F))).scale(0.5);
		double flat = step.horizontalDistance();
		boolean slow = flat < 0.30;
		float want = !slow ? (float) Math.toDegrees(Math.atan2(-step.x, step.z)) : Float.isNaN(f.endYaw) ? a.yaw : f.endYaw;

		if (f.age == 0.0F && !slow && !f.leaves && a.moved == 0.0F) {
			a.yaw = want;
		}

		float most = slow ? 1.7F : 3.2F;
		float turn = Mth.clamp(Mth.wrapDegrees(want - a.yaw) * 0.10F, -most, most);
		f.turn += Mth.clamp(turn - f.turn, -0.14F, 0.14F);
		a.yaw = Mth.wrapDegrees(a.yaw + f.turn);
		a.headYaw = a.yaw;
		// The nose: along its way, up when it slows down, down when it gains speed.
		double gain = flat - f.speed.horizontalDistance();
		double nose = -Math.toDegrees(Math.atan2(step.y, Math.max(0.6, flat))) * Math.min(1.0, flat / 0.8) * 0.8 + gain * 260.0;
		a.pitch += (float) (Mth.clamp(nose, -24.0, 20.0) - a.pitch) * 0.08F;
		a.roll += (Mth.clamp(f.turn * 11.0F * (float) Math.min(1.0, flat), -38.0F, 38.0F) - a.roll) * 0.09F;
		f.speed = step;
		a.x = at.x;
		a.y = at.y;
		a.z = at.z;
		a.moved = (float) Math.max(step.length(), 0.001);

		if (f.pad != null) {
			ground(s, f, end);
		}

		if (f.age >= end) {
			a.moved = 0.0F;
			a.pitch = f.lands ? 0.0F : a.pitch;
			a.roll = f.lands ? 0.0F : a.roll;
			return true;
		}

		f.age += 1.0F;
		return false;
	}

	/** Legs, dust and noise near the pad. */
	private static void ground(VoyageSession s, Flown f, int end) {
		Actor a = f.ship;
		double high = a.y - f.pad.y;
		boolean near = high < 24.0 && Math.hypot(a.x - f.pad.x, a.z - f.pad.z) < 60.0;
		boolean out = f.lands ? near : high < 8.0 && f.age < end * 0.5F;
		a.state = a.state & ~4 | (out ? 4 : 0);
		a.progress = f.leaves && f.age < 90.0F ? Math.min(1.0F, f.age / 24.0F) : near ? 0.55F : 0.0F;
		double player = s.pos().distanceTo(a.pos());

		if (near && high < 9.0 && high > 0.05 && player < 120.0 && s.age() % 5 == 0) {
			double r = a.look.equals("falcon") ? 9.0 : 5.0;
			double angle = s.random.nextDouble() * Math.PI * 2.0;
			s.effect("dust", f.pad.add(Math.cos(angle) * r, 0.2, Math.sin(angle) * r), 1.2 + (9.0 - high) * 0.22);
		}

		boolean falcon = a.look.equals("falcon");

		if (f.lands && Math.round(f.age) == end - 78) {
			s.sound(falcon ? "voyage.falcon_land" : "voyage.ship_land", f.pad.add(0.0, 3.0, 0.0), 4.0F, 1.0F);
		}

		if (f.lands && f.age >= end) {
			a.state = a.state & ~6;
			a.progress = 0.0F;

			if (player < 60.0) {
				s.effect("steam", f.pad.add(falcon ? 5.0 : 2.4, 0.6, -3.0), 1.4);
				s.effect("steam", f.pad.add(falcon ? -5.0 : -2.4, 0.6, 2.0), 1.4);
				s.shake(0.22 * (1.0 - player / 60.0), 12);
			}
		}
	}

	// --- By themselves -------------------------------------------------------------------------------

	@Override
	public void tick(VoyageSession s) {
		Sky sky = sky(s);

		for (Flown f : List.copyOf(sky.flown)) {
			if (s.actor(f.ship.key) != f.ship) {
				sky.flown.remove(f);
				continue;
			}

			if (step(s, f)) {
				sky.flown.remove(f);

				if (f.leaves || f.gone) {
					s.remove(f.ship);
				}

				if (f.then != null) {
					f.then.run();
				}
			}
		}

		if (!s.on(Where.PLANET)) {
			sky.next = 60;
			return;
		}

		this.bells(s, sky);

		if (s.age() % 20 == 0) {
			this.wheels(s, sky);
			pennants(s);
			this.flocks(s, sky);
		}

		if (sky.quiet || s.filming()) {
			return;
		}

		this.lanes(s, sky);
		this.dock(s, sky);
	}

	private int ships(VoyageSession s) {
		int n = 0;

		for (Actor a : s.actors()) {
			if (a.key.startsWith("sky.ship")) {
				n++;
			}
		}

		return n;
	}

	private static boolean night(VoyageSession s) {
		return s.hour() < 5.0 || s.hour() > 21.0;
	}

	/** Now and then one passes on a lane near the player. */
	private void lanes(VoyageSession s, Sky sky) {
		if (--sky.next > 0) {
			return;
		}

		sky.next = (night(s) ? 1100 : 520) + s.random.nextInt(700);
		Where lane = null;
		double nearest = 330.0;

		for (int i = 1; i <= LANES; i++) {
			if (!Where.known("lane." + i)) {
				continue;
			}

			Where w = Where.of("lane." + i);
			double a = Math.toRadians(w.yaw());
			Vec3 d = s.pos().subtract(w.at());
			double beside = Math.abs(d.x * Math.cos(a) + d.z * Math.sin(a)) + 60.0 * s.random.nextDouble();

			if (beside < nearest) {
				nearest = beside;
				lane = w;
			}
		}

		if (lane == null || this.ships(s) >= 4 || s.tide() > 1.05F) {
			return;
		}

		int kind = s.random.nextInt(100);
		boolean empire = !s.has(FREE);
		double a = Math.toRadians(lane.yaw());
		Vec3 way = new Vec3(-Math.sin(a), 0.0, Math.cos(a));
		// It passes where the player is, not where the mark is.
		double along = Mth.clamp(s.pos().subtract(lane.at()).dot(way), -260.0, 260.0);
		Vec3 middle = lane.at().add(way.scale(along));

		if (empire && kind < 12) {
			for (int i = 0; i < 2; i++) {
				this.pass(s, sky, "tie", middle.add(way.z * (i * 9 - 4), i * 2 - 6, -way.x * (i * 9 - 4)), way.scale(-1.0), 4.2, 0.9);
			}

			s.after(30, () -> s.passes("voyage.tie_pass", s.pos().add(way.x * 10.0, 14.0, way.z * 10.0), 1.0F, 1.0F));
		} else if (empire && kind < 25) {
			this.pass(s, sky, "shuttle", middle, way, 1.5, 0.6);
		} else if (kind < 62) {
			this.pass(s, sky, "freighter:" + s.random.nextInt(24), middle, way, 0.95, 0.5);
		} else {
			this.pass(s, sky, "skiff:" + s.random.nextInt(12), middle.add(0.0, -14.0, 0.0), s.random.nextBoolean() ? way : way.scale(-1.0), 1.5, 1.0);
		}
	}

	/** For the tests: two of the Empire's fighters come by over the player now, with their sound. */
	public static void passForTest(VoyageSession s) {
		Skies skies = new Skies();

		for (int i = 0; i < 2; i++) {
			skies.pass(s, sky(s), "tie", s.pos().add(i * 9 - 4, i * 2 - 6, 0.0), new Vec3(0.0, 0.0, 1.0), 4.2, 0.9);
		}

		s.after(30, () -> s.passes("voyage.tie_pass", s.pos().add(0.0, 14.0, 10.0), 1.0F, 1.0F));
	}

	/** One goes by: from far on this side to far on that one. */
	private void pass(VoyageSession s, Sky sky, String look, Vec3 middle, Vec3 way, double speed, double sway) {
		double far = 330.0;
		double side = (s.random.nextDouble() - 0.5) * 36.0 * sway;
		double up = Math.max(0.0, OsmaraMap.get().surface((int) middle.x, (int) middle.z) + 34.0 - middle.y) + s.random.nextDouble() * 10.0;
		Vec3 a = middle.add(-way.x * far + way.z * side, up + 6.0, -way.z * far - way.x * side);
		Vec3 b = middle.add(-way.x * 90.0 + way.z * side * 0.3, up, -way.z * 90.0 - way.x * side * 0.3);
		Vec3 c = middle.add(way.x * 90.0 - way.z * side * 0.5, up + 1.0, way.z * 90.0 + way.x * side * 0.5);
		Vec3 d = middle.add(way.x * far - way.z * side, up + 14.0, way.z * far + way.x * side);
		String key = "sky.ship" + sky.number++;
		Actor ship = s.cast(key, look, Where.map(a.x, a.y, a.z, (float) Math.toDegrees(Math.atan2(-way.x, way.z))));
		ship.attentive = false;
		Track track = Track.from(a.x, a.y, a.z).to(ticks(far - 90.0, speed), b.x, b.y, b.z).to(ticks(180.0, speed), c.x, c.y, c.z).to(ticks(far - 90.0, speed), d.x, d.y, d.z);
		Flown f = start(s, ship, new Flown(ship, track, Float.NaN, null));
		f.gone = true;

		if (look.startsWith("freighter") && middle.distanceTo(s.pos()) < 110.0) {
			s.after(ticks(far - 90.0, speed), () -> s.passes("voyage.freighter_pass", s.pos().add(0.0, 12.0, 0.0), 0.8F, 0.9F + s.random.nextFloat() * 0.2F));
		}
	}

	/** Small ones land at the second pad, stand there for a while and go on. */
	private void dock(VoyageSession s, Sky sky) {
		if (!Where.known(PAD)) {
			return;
		}

		Where pad = Where.of(PAD);
		double far = s.pos().distanceTo(pad.at());

		if (sky.docked.isEmpty()) {
			if (--sky.dock > 0 || far > 190.0 || this.ships(s) >= 4 || s.tide() > 1.05F) {
				return;
			}

			boolean empire = !s.has(FREE) && s.random.nextInt(5) == 0;
			String look = empire ? "shuttle" : s.random.nextInt(3) == 0 ? "freighter:" + (s.random.nextInt(8) * 3 + 2) : "skiff:" + s.random.nextInt(12);
			sky.docked = "sky.ship" + sky.number++;
			Actor ship = s.cast(sky.docked, look, pad);
			ship.attentive = false;

			// Now and then one stands there already when the player comes to the town.
			if (sky.stands == 0 && s.age() < 400) {
				sky.stands = 900 + s.random.nextInt(1200);
				return;
			}

			sky.stands = -1;
			land(s, ship, pad, () -> sky.stands = 1100 + s.random.nextInt(1500));
			return;
		}

		Actor ship = s.actor(sky.docked);

		if (ship == null) {
			sky.docked = "";
			sky.dock = 700 + s.random.nextInt(900);
		} else if (far > 330.0) {
			s.remove(ship);
		} else if (sky.stands > 0 && --sky.stands == 0) {
			sky.stands = -1;
			sky.docked = "";
			sky.dock = 1000 + s.random.nextInt(1200);
			leave(s, ship, Float.NaN, null);
		}
	}

	/** The red pennants along the way up the lighthouse's rock: one actor for all of them, wherever one can see them from. */
	private static void pennants(VoyageSession s) {
		Actor there = s.actor("sky.pennants");
		boolean near = s.near("light.foot", there == null ? 180.0 : 210.0);

		if (near && there == null) {
			s.cast("sky.pennants", "pennants:light", Where.of("light.foot").facing(0.0F)).attentive = false;
		} else if (!near && there != null) {
			s.dismiss("sky.pennants");
		}
	}

	/** The wheels of the wind farms: the nearest five. */
	private void wheels(VoyageSession s, Sky sky) {
		List<String> want = nearest(s, "spin.wind.", WHEELS, 5, 300.0);

		for (String mark : List.copyOf(sky.wheels)) {
			if (!want.contains(mark)) {
				s.dismiss("sky." + mark);
				sky.wheels.remove(mark);
			}
		}

		for (String mark : want) {
			if (!sky.wheels.contains(mark) || s.actor("sky." + mark) == null) {
				int number = Integer.parseInt(mark.substring(10));
				Actor wheel = s.cast("sky." + mark, "windwheel:" + number % 4, Where.of(mark));
				wheel.attentive = false;

				if (!sky.wheels.contains(mark)) {
					sky.wheels.add(mark);
				}
			}
		}
	}

	private void flocks(VoyageSession s, Sky sky) {
		List<String> want = night(s) || s.tide() > 0.9F && s.hour() > 12.0 ? List.of() : nearest(s, "gulls.", FLOCKS, 1, 150.0);

		for (String mark : List.copyOf(sky.flocks)) {
			if (!want.contains(mark)) {
				s.dismiss("sky." + mark);
				sky.flocks.remove(mark);
			}
		}

		for (String mark : want) {
			if (!sky.flocks.contains(mark)) {
				Actor flock = s.cast("sky." + mark, "gulls:" + (6 + s.random.nextInt(6)), Where.of(mark).plus(0.0, 17.0, 0.0));
				flock.attentive = false;
				sky.flocks.add(mark);
			}
		}
		// (What one hears of them now and then is up to the client: VoyageBirds.)
	}

	private static List<String> nearest(VoyageSession s, String prefix, int most, int count, double range) {
		List<String> found = new ArrayList<>();

		for (int i = 1; i <= most; i++) {
			if (Where.known(prefix + i) && Where.of(prefix + i).at().distanceTo(s.pos()) < range) {
				found.add(prefix + i);
			}
		}

		found.sort(java.util.Comparator.comparingDouble(m -> Where.of(m).at().distanceToSqr(s.pos())));
		return found.size() > count ? new ArrayList<>(found.subList(0, count)) : found;
	}

	/** Seven strokes when the fog begins to rise, then one more; three low ones when it has gone. */
	private void bells(VoyageSession s, Sky sky) {
		float tide = s.tide();
		float before = sky.tide;
		sky.tide = tide;

		if (before >= 0.0F && Math.abs(tide - before) < 0.02F && sky.strokes == 0) {
			if (before == 0.0F && tide > 0.0F) {
				sky.strokes = 8;
				sky.bell = "voyage.bell";
				sky.until = 0;
			} else if (before > 0.0F && tide == 0.0F) {
				sky.strokes = 3;
				sky.bell = "voyage.bell_low";
				sky.until = 0;
			}
		}

		if (sky.strokes <= 0 || --sky.until > 0) {
			return;
		}

		sky.strokes--;
		boolean extra = sky.strokes == 0 && sky.bell.equals("voyage.bell");
		// (The last one after a pause: it is for someone who is no longer there.)
		sky.until = sky.strokes == 1 && sky.bell.equals("voyage.bell") ? 110 : 46;

		if (!Where.known("town.tower.bell")) {
			return;
		}

		Vec3 bell = Where.of("town.tower.bell").at();
		double far = bell.distanceTo(s.pos());
		String sound = extra ? "voyage.bell_extra" : sky.bell;

		if (far < 60.0) {
			s.sound(sound, bell, 5.0F, 1.0F);
		} else if (far < 520.0) {
			// From afar: out of its direction, soft.
			Vec3 way = bell.subtract(s.pos()).normalize().scale(10.0);
			s.sound(sound, s.pos().add(way), (float) (0.75 * (1.0 - far / 560.0)), 0.97F);
		}
	}
}
