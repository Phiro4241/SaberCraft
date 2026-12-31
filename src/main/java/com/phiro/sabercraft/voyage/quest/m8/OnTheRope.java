package com.phiro.sabercraft.voyage.quest.m8;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Quest;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;
import com.phiro.sabercraft.voyage.fight.Battle;

/**
 * Phase 34: the fog comes through the cellar wall, so the children have to go to the only place that
 * is tight: across the town, one behind the other, each with a hand on one rope. They go on as long
 * as somebody with a light is by; what lives in the fog always comes where the light is not.
 */
final class OnTheRope {
	private static final Where START = Where.map(291.6, 86.0, 270.6, 180.0F);
	/** The way: from the cantina over the market and the square, round the handcart, through the gaps in what bars the street, through the gatehouse, down to the ship. */
	private static final List<Vec3> WAY = List.of(
			new Vec3(291.5, 86.0, 271.4), new Vec3(289.4, 86.0, 263.0), new Vec3(274.5, 86.0, 255.5), new Vec3(277.4, 87.0, 243.5), new Vec3(278.4, 87.0, 241.3),
			new Vec3(280.6, 87.0, 240.9), new Vec3(286.8, 87.0, 242.2), new Vec3(289.4, 87.0, 242.6), new Vec3(290.6, 86.5, 241.3), new Vec3(292.5, 86.0, 239.4),
			new Vec3(295.5, 86.0, 238.5), new Vec3(299.6, 86.0, 239.5), new Vec3(301.5, 86.0, 238.5), new Vec3(305.4, 83.0, 232.9), new Vec3(311.4, 80.0, 229.4));
	private static final String[] LOOKS = {"elin", "child:3", "child:8", "pip", "child:11", "child:5", "child:14", "merrit"};
	private static final double APART = 1.35;
	/** How long the rope is between two of them. */
	private static final double PIECE = 1.5;
	private static final double SPEED = 0.098;
	/** Where along the way something comes (share of it), and after which of them. */
	private static final double[][] COMES = {{0.16, 6}, {0.36, 2}, {0.55, 5}, {0.74, 6}};

	/** The line: its way as points, how long it is, how far its head has come. */
	private static final class Line {
		final List<Vec3> points = new ArrayList<>();
		final List<Double> at = new ArrayList<>();
		double length;
		double head;
		int still;

		void add(Vec3 point) {
			if (!this.points.isEmpty()) {
				double step = this.points.getLast().distanceTo(point);

				if (step < 0.05) {
					return;
				}

				this.length += step;
			}

			this.points.add(point);
			this.at.add(this.length);
		}

		Vec3 point(double along) {
			double want = Mth.clamp(along, 0.0, this.length);

			for (int i = 1; i < this.points.size(); i++) {
				if (this.at.get(i) >= want) {
					double from = this.at.get(i - 1);
					return this.points.get(i - 1).lerp(this.points.get(i), (want - from) / Math.max(0.01, this.at.get(i) - from));
				}
			}

			return this.points.getLast();
		}
	}

	private OnTheRope() {
	}

	static void stages(Quest quest) {
		Night.at(quest, "rope", 23.0, Night.KNEE)
				.at(s -> START)
				.armed()
				.music("music.voyage_tide")
				.goal(OnTheRope::way)
				.enter(OnTheRope::begin)
				.words(s -> s.has("tmp.m8.go") ? "go" : "cellar")
				.tick(OnTheRope::tick)
				.until(s -> s.has("tmp.m8.there") && !s.talking());
	}

	private static void begin(VoyageSession s) {
		Town.clear(s);
		Night.lamps(s, true);
		s.show("town.checkpoint.gone", s.has("w.town.checkpoint.gone"));

		if (s.restored()) {
			line(s);
			s.set("tmp.m8.go");
			return;
		}

		Actor merrit = s.cast("merrit", Where.map(290.8, 86.0, 270.8, 180.0F));
		merrit.hold("lantern");
		s.cast("elin", Where.map(292.0, 86.0, 271.5, 160.0F)).act("count");
		s.after(20, () -> s.sound("voyage.children_far", Where.of("town.cantina.door").at(), 1.8F, 1.0F));
	}

	/** The line, laid out and with everyone on it as soon as it is asked for. */
	private static Line line(VoyageSession s) {
		Line line = s.data(Line.class, Line::new);

		if (!line.points.isEmpty()) {
			return line;
		}

		var ways = s.ways(Where.PLANET);
		Vec3 from = WAY.getFirst();
		line.add(from);

		for (Vec3 to : WAY.subList(1, WAY.size())) {
			List<Vec3> found = ways.loaded(from.x, from.z) && ways.loaded(to.x, to.z) ? ways.find(from, to, 12000) : null;

			if (found == null) {
				line.add(to);
			} else {
				found.forEach(line::add);
			}

			from = to;
		}

		// (The last of them where it begins, by the door.)
		line.head = (LOOKS.length - 1) * APART + 0.1;

		for (int i = 0; i < LOOKS.length; i++) {
			Actor one = LOOKS[i].contains(":") ? s.cast(key(i), LOOKS[i], START) : s.cast(key(i), START);
			one.attentive = false;
			one.talks = false;
			one.side = Actor.Side.FRIEND;
			one.safe = false;
			one.health(Night.help(s) ? 80.0F : 44.0F);
			one.hold(i == LOOKS.length - 1 ? "line+lantern" : "line");
		}

		place(s, line, true);
		return line;
	}

	private static String key(int i) {
		return LOOKS[i].contains(":") ? "m8.kid." + i : LOOKS[i];
	}

	private static @Nullable Vec3 way(VoyageSession s) {
		if (!s.has("tmp.m8.go")) {
			return START.at().add(0.0, 2.4, 0.0);
		}

		for (int i = 0; i < LOOKS.length; i++) {
			if (s.has("tmp.m8.after." + i) && s.actor(key(i)) instanceof Actor one) {
				return one.pos().add(0.0, 2.0, 0.0);
			}
		}

		return WAY.getLast().add(0.0, 2.0, 0.0);
	}

	/** The one rope, from the first hand to the last: it begins and ends in a fist. */
	private static void rope(VoyageSession s) {
		StringBuilder look = new StringBuilder("line:" + PIECE + "~");

		for (int i = 0; i < LOOKS.length; i++) {
			look.append(i == 0 ? "" : ">").append(key(i)).append("^r");
		}

		Actor first = s.actor(key(LOOKS.length / 2));

		if (first != null) {
			Actor rope = s.actor("m8.rope.line");

			if (rope == null) {
				rope = Town.thing(s, "m8.rope.line", look.toString(), first.where());
			}

			rope.x = first.x;
			rope.y = first.y;
			rope.z = first.z;
		}
	}

	/** Everyone at their place on the rope. */
	private static void place(VoyageSession s, Line line, boolean jump) {
		for (int i = 0; i < LOOKS.length; i++) {
			Actor one = s.actor(key(i));

			if (one == null || one.down()) {
				continue;
			}

			Vec3 at = line.point(line.head - i * APART);
			Vec3 ahead = line.point(line.head - i * APART + 0.7);
			// (On the stairs the line is above or below their feet: only how far they get counts for the legs.)
			double step = Math.hypot(at.x - one.x, at.z - one.z);
			// (The line is drawn straight from step to step: their feet are on the stairs, also where they stop.)
			double floor = s.ways(Where.PLANET).ground(at.x, at.y, at.z, 0.62);
			floor = Double.isNaN(floor) ? s.ways(Where.PLANET).ground(at.x, at.y, at.z, 1.1) : floor;
			double y = Double.isNaN(floor) ? at.y : floor;
			one.x = at.x;
			one.y = jump ? y : one.y + Mth.clamp(y - one.y, -0.1, 0.1);
			one.z = at.z;
			one.driven = jump ? 0.0F : (float) step;

			if (ahead.distanceToSqr(at) > 0.01) {
				one.yaw = Mth.approachDegrees(one.yaw, Where.look(at, ahead), jump ? 360.0F : 14.0F);
				one.headYaw = one.yaw;
			}
		}

		rope(s);
	}

	private static void tick(VoyageSession s) {
		if (!s.has("tmp.m8.go")) {
			if (s.near(START.at(), 6.0) && !s.has("tmp.m8.asked") && !s.talking()) {
				s.set("tmp.m8.asked");
				s.talk("m8.rope", () -> s.unseen(() -> {
					line(s);
					s.set("tmp.m8.go");
					s.music("music.voyage_lullaby");
					s.hint("hint.m8.rope");
				}), "merrit", "elin");
			}

			return;
		}

		if (s.has("tmp.m8.last")) {
			return;
		}

		Line line = line(s);
		boolean threatened = false;

		for (int c = 0; c < COMES.length; c++) {
			if (line.head / line.length > COMES[c][0] && !s.has("tmp.m8.came." + c)) {
				s.set("tmp.m8.came." + c);
				comes(s, c, (int) COMES[c][1]);
			}

			threatened |= watched(s, c, (int) COMES[c][1]);
		}

		for (int i = 0; i < LOOKS.length; i++) {
			Actor one = s.actor(key(i));

			if (one != null && one.down()) {
				s.fail("fail.m8.rope");
				return;
			}

			if (one != null) {
				one.act(threatened ? i % 3 == 0 ? "hug" : "cower" : "");
			}
		}

		// They only go where somebody with a light goes with them.
		boolean by = s.near(line.point(line.head - LOOKS.length * APART * 0.5), 13.0);

		if (!threatened && by) {
			line.head = Math.min(line.length, line.head + SPEED);
			line.still = 0;
		} else if (!by && !threatened && ++line.still == 100) {
			line.still = -300;
			s.overhear("elin", "m8.rope.wait");
		}

		place(s, line, false);

		// (How far they are, in tenths of the way.)
		if (s.count("tmp.m8.along") != (int) (line.head / line.length * 10.0)) {
			s.count("tmp.m8.along", (int) (line.head / line.length * 10.0));
		}

		if (s.every("m8.rope.song", 260) && !threatened && line.head / line.length > 0.2) {
			s.sound("voyage.lullaby_hum", line.point(line.head), 0.9F, 1.35F);
		}

		if (line.head >= line.length - 0.05) {
			s.set("tmp.m8.last");
			// (Black for a moment: they are aboard, and the player stands before the ramp.)
			s.unseen(() -> s.set("tmp.m8.there"));
		}
	}

	private static void comes(VoyageSession s, int number, int after) {
		Actor one = s.actor(key(after));

		if (one == null) {
			return;
		}

		Vec3 me = s.pos();
		Vec3 away = one.pos().subtract(me);
		Where from = null;

		// (From where the player does not look just now.)
		for (float turn : new float[] {away.lengthSqr() < 1.0 ? 180.0F : 160.0F, -140.0F, 110.0F, -110.0F, 180.0F}) {
			Where there = Town.near(s, one.pos(), 9.5, turn);

			if (there != null && (from == null || Battle.watched(s, from.at()) && !Battle.watched(s, there.at()))) {
				from = there;
			}
		}

		Where place = from == null ? new Where(Where.PLANET, one.pos().add(6.0, 0.0, 0.0), 0.0F) : from;
		int count = number == 0 || Night.help(s) ? 1 : 2;

		for (int i = 0; i < count; i++) {
			String key = "m8.r" + number + "." + i;
			// (One after the other out of the same corner.)
			s.after(i * 14, () -> Fights.prey(Fights.group(Fights.creature(s, key, "fogjaw", place), "m8.r" + number), one));
		}

		s.set("tmp.m8.after." + after);
		s.overhear(one.key, "m8.rope.cry." + (number + 1));
	}

	/** Whether something is still near that one. */
	private static boolean watched(VoyageSession s, int number, int after) {
		if (!s.has("tmp.m8.came." + number) || s.has("tmp.m8.off." + number)) {
			return false;
		}

		Actor one = s.actor(key(after));
		boolean near = false;

		for (Actor other : List.copyOf(s.actors())) {
			if (other.key.startsWith("m8.r" + number + ".") && !other.down() && other.side == Actor.Side.WILD) {
				near |= one != null && other.distance(one.pos()) < 12.0;
			}
		}

		if (near && !(one != null && Night.light(s, one.pos()))) {
			s.count("tmp.m8.calm." + number, 0);
			return true;
		}

		// In the light, or gone: a moment longer, then on.
		if (s.add("tmp.m8.calm." + number, 1) < (near ? 46 : 16)) {
			return true;
		}

		s.set("tmp.m8.off." + number);
		s.unset("tmp.m8.after." + after);

		for (Actor other : List.copyOf(s.actors())) {
			if (other.key.startsWith("m8.r" + number + ".") && !other.down()) {
				Fights.prey(other, null);
				Fights.calm(other);
				other.safe = true;
				Town.leaves(s, other, s.pos(), 14.0, 6.0, 3);
			}
		}

		return false;
	}
}
