package com.phiro.sabercraft.voyage.folk;

import java.util.List;
import java.util.Set;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Folk;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.Room;
import com.phiro.sabercraft.voyage.Vehicles;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Ways;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what people make of what the player does: a drawn blade, a fight, being run into or
 * stared at, a speeder in the market; and of the weather and the cats.
 */
final class Minds {
	private static final double BLADE = 9.5;
	/** So near to somebody there is no room for the elbows of one who ducks. */
	private static final double TIGHT = 1.35;
	/** So near somebody who is after the player has to be for others to run. */
	private static final double FEARED = 34.0;
	/** Those who have seen worse: they take cover, but do not lie on the ground with their hands over their ears. */
	private static final Set<String> BRAVE = Set.of("rorrak", "dax", "kestrel", "tamsin", "hale", "sefa", "marl", "bo", "rusk", "kesh");

	private final Life life;
	private boolean drawn;
	private int drawnSince;
	/** Those who have minded this drawing of it. */
	private int waved;
	private boolean danger;
	private int dangerUntil = -1;
	/** Shots have only just been fired: until then everybody has reason enough. */
	private int scaredUntil = -1;
	private Vec3 dangerAt = Vec3.ZERO;
	private Vec3 before = Vec3.ZERO;
	private double pace;
	private @Nullable Soul stared;
	private int staredAt;
	private float weather;
	private int reckless;

	Minds(Life life) {
		this.life = life;
	}

	/** Something frightening there: whoever is near runs for a door or crouches down, for so long at least. */
	void scare(VoyageSession s, Vec3 at, double radius, int ticks) {
		int now = s.time();
		this.dangerAt = at;
		this.dangerUntil = Math.max(this.dangerUntil, now + ticks);
		this.scaredUntil = now + 60;

		for (Soul soul : this.life.near(s, 90.0)) {
			if (soul.a.distance(at) < radius) {
				this.flee(s, soul, now);
			}
		}
	}

	boolean danger() {
		return this.danger;
	}

	/** Whether somebody has that one to fear: not from far off, and not from down in the fog while they stand on the quay. */
	private static boolean near(Actor hunter, Soul soul) {
		return hunter.distance(soul.a.pos()) < FEARED && Math.abs(hunter.y - soul.a.y) < 11.0;
	}

	private static boolean scared(Soul soul) {
		return soul.mood == Soul.Mood.FLEE || soul.mood == Soul.Mood.COWER;
	}

	/**
	 * Whether somebody still has a reason to run or to duck. If not (nobody is after the player any more, or only far away), whoever is spoken to answers like at any
	 * other time ({@link #calms}).
	 */
	boolean afraid(VoyageSession s, Soul soul) {
		if (!scared(soul)) {
			return false;
		}

		Actor hunter = Fights.hunter(s);
		return hunter != null && near(hunter, soul) || s.time() < this.scaredUntil;
	}

	/** Nothing to fear any more: back to themselves. */
	void calms(VoyageSession s, Soul soul) {
		if (scared(soul)) {
			this.ends(soul);
			soul.held = s.time() + 40;
		}
	}

	private void ends(Soul soul) {
		soul.mood = Soul.Mood.NONE;
		soul.moodUntil = 0;

		if (soul.a.pose == Actor.Pose.CROUCH) {
			soul.a.pose = Actor.Pose.STAND;
		}

		soul.a.act("");
	}

	private void flee(VoyageSession s, Soul soul, int now) {
		if (soul.lent || soul.kept || soul.soldier() || soul.droid() && !soul.named || soul.mood == Soul.Mood.FLEE || soul.mood == Soul.Mood.COWER || soul.a.down()
				|| soul.walker.climbs(s)) {
			// (Nobody ducks half way up a ladder: up or down first.)
			return;
		}

		if (soul.a.pose == Actor.Pose.LIE || !soul.a.place.equals(s.place())) {
			return;
		}

		if (Life.told != null) {
			Actor hunter = Fights.hunter(s);
			Life.told.accept(soul.key + " takes fright at " + (hunter == null ? "nothing" : hunter.key + " (" + hunter.look + ", " + hunter.quest + ") " + hunter.pos()) + ", " + (int) soul.a.distance(s.pos()) + " from the player at " + s.pos());
		}

		soul.leader = null;
		soul.leaves = false;
		soul.held = 0;
		soul.now = null;
		soul.moodStep = 0;
		Place at = soul.walker.at();
		boolean inside = at != null && Life.inside(at);
		Place door = inside ? null : this.life.crowd.nearest(soul.a.pos(), 60.0);

		if (door == null || inside || s.random.nextInt(6) == 0 && !soul.child()) {
			// (Whoever ducks where they are keeps their place: nobody else sits down on that chair meanwhile.)
			soul.walker.elsewhere();
			soul.a.stop();
			soul.mood = Soul.Mood.COWER;
			soul.moodUntil = now + 160 + s.random.nextInt(120);
			return;
		}

		this.life.leave(soul);
		soul.mood = Soul.Mood.FLEE;
		soul.moodUntil = now + 300 + s.random.nextInt(260);
		soul.a.react(8, soul.a.yaw, now);
		soul.walker.go(s, door, 4.3 + s.random.nextFloat() * 0.8, Stop.Acted.NONE, null);

		if (s.every("life.scream", 30)) {
			this.life.chatter.say(s, soul, soul.child() ? "react.flee.child" : "react.flee");
		}
	}

	private static boolean ducks(Actor a) {
		return a.act.equals("cower") || a.act.equals("clutch") || BRAVE.contains(a.key) && a.pose == Actor.Pose.CROUCH;
	}

	/** Bent down with the hands over the ears; where many crowd together and there is no room for one's elbows, upright with the arms about oneself. */
	private void duck(VoyageSession s, Actor a) {
		if (a.act.equals("clutch")) {
			return;
		}

		if (BRAVE.contains(a.key)) {
			// (Out of the line of fire, but with open eyes.)
			if (a.pose == Actor.Pose.STAND) {
				a.act("");
				a.pose = Actor.Pose.CROUCH;
			}

			return;
		}

		boolean tight = false;
		boolean droid = Folk.droid(a.look);

		for (Actor other : s.actors()) {
			tight |= !droid && other != a && Room.body(other) && other.place.equals(a.place) && !other.walking() && Math.abs(other.y - a.y) < 1.2 && Math.hypot(other.x - a.x, other.z - a.z) < TIGHT;
		}

		// (Whoever ducks already has a moment to get out of the way first.)
		int since = tight && a.act.equals("cower") ? (int) a.memory("tight") + 1 : 0;
		a.remember("tight", since);
		a.act(tight && (since == 0 || since > 15) ? "clutch" : "cower");
	}

	/** Looks up for a moment. */
	void look(VoyageSession s, Soul soul, int ticks) {
		if (!soul.free(s.time()) || soul.leader != null || soul.walker.climbs(s)) {
			return;
		}

		soul.mood = Soul.Mood.LOOK;
		soul.moodUntil = s.time() + ticks;
		soul.moodStep = 0;

		if (soul.walker.busy()) {
			soul.walker.elsewhere();
			soul.a.stop();
		}
	}

	private void back(VoyageSession s, Soul soul) {
		if (soul.a.pose != Actor.Pose.STAND || soul.a.place.equals(Where.FALCON)) {
			this.look(s, soul, 90);
			return;
		}

		soul.walker.elsewhere();
		soul.a.stop();
		soul.mood = Soul.Mood.BACK;
		soul.moodStep = 0;
		soul.moodUntil = s.time() + 100 + s.random.nextInt(60);
		soul.a.act("");
	}

	void tick(VoyageSession s) {
		int now = s.time();
		Vec3 me = s.pos();
		this.pace = this.pace * 0.7 + (this.life.fresh < 3 ? 0.0 : Math.hypot(me.x - this.before.x, me.z - this.before.z)) * 0.3;
		this.before = me;

		if (s.filming()) {
			return;
		}

		// A fight: everybody runs.
		boolean fight = s.threatened() && !this.life.sport;

		if (fight && !this.danger) {
			this.danger = true;
			this.dangerAt = me;

			if (this.life.near(s, 40.0).stream().filter(soul -> !soul.named).count() > 4) {
				s.sound("voyage.crowd_panic", me.add(0.0, 2.0, 0.0), 0.9F, 1.0F);
			}
		} else if (!fight && this.danger && now > this.dangerUntil) {
			this.danger = false;
		}

		if (fight) {
			this.dangerUntil = Math.max(this.dangerUntil, now + 120);
			Actor hunter = now % 8 == 0 ? Fights.hunter(s) : null;

			if (hunter != null) {
				for (Soul soul : this.life.near(s, 34.0)) {
					if (near(hunter, soul)) {
						this.flee(s, soul, now);
					}
				}
			}

			return;
		}

		if (now % 5 != 1 || s.talking()) {
			return;
		}

		boolean riding = Vehicles.riding(s);
		boolean blade = !riding && Kit.drawn(s) && !s.on(Where.FALCON);

		if (blade != this.drawn) {
			this.drawn = blade;
			this.drawnSince = now;
			this.waved = 0;
		}

		// (On a night when everybody fights nobody minds.)
		if (blade && !this.life.quiet && now - this.drawnSince > 6) {
			this.blade(s, now);
		}

		if (riding && this.pace > 0.22) {
			this.ridden(s, now, me);
		} else {
			this.bump(s, now, me);
			this.stare(s, now);
		}

		if (now % 40 == 1) {
			this.weather(s);
			this.cats(s, now);
			this.wants(s, now);
		}
	}

	/** Whoever has something new to say looks for the player's eye: a small light over them, a wave now and then. */
	private void wants(VoyageSession s, int now) {
		for (Soul soul : this.life.near(s, 14.0)) {
			if (!soul.named || soul.lent || soul.kept) {
				continue;
			}

			boolean wants = soul.a.pose != Actor.Pose.LIE && soul.mood == Soul.Mood.NONE && Talks.wants(s, this.life, soul.key);
			soul.a.mark = wants ? 3 : 0;

			if (wants && now - soul.beckoned > 2400 && soul.free(now) && !soul.walker.busy() && !soul.droid() && soul.a.pose == Actor.Pose.STAND && soul.a.distance(s.pos()) < 7.5
					&& !this.life.chatter.on() && Sight.clear(s, soul.a.eye(), s.eye()) && s.every("life.beckon", 700)) {
				soul.beckoned = now;
				soul.held = now + 48;
				soul.actUntil = now + 48;
				soul.face(s.pos(), 180.0F);
				soul.act(new Stop.Acted("wave", soul.a.held));
				this.life.chatter.say(s, soul, "beckon");
				return;
			}
		}
	}

	private void blade(VoyageSession s, int now) {
		for (Soul soul : this.life.near(s, BLADE)) {
			if (soul.minded >= this.drawnSince || soul.lent || soul.soldier() || !soul.free(now) || soul.leader != null) {
				continue;
			}

			// (One after the other, not all at once.)
			if (s.random.nextInt(4) != 0 || !Sight.clear(s, soul.a.eye(), s.eye())) {
				continue;
			}

			soul.minded = now;
			this.waved++;

			if (soul.droid()) {
				this.look(s, soul, 60);
				continue;
			}

			soul.a.react(8, soul.a.yaw, now);

			if (soul.child() || soul.named || s.random.nextInt(3) == 0) {
				this.look(s, soul, 90 + s.random.nextInt(80));
			} else {
				this.back(s, soul);
			}

			if (s.every("life.blade", 110)) {
				this.life.chatter.say(s, soul, soul.child() ? "react.blade.child" : "react.blade");
			}
		}

		// Long enough among people: it gets about.
		if (this.waved >= 5 && now - this.drawnSince > 300 && s.count("c2.blade.day") != s.progress().day + 1 && !s.zone("area.").isEmpty()) {
			s.count("c2.blade.day", s.progress().day + 1);
			s.add("c2.feared", 1);
		}
	}

	private void bump(VoyageSession s, int now, Vec3 me) {
		if (this.pace < 0.1) {
			return;
		}

		for (Soul soul : this.life.near(s, 0.95)) {
			if (Math.abs(soul.a.y - me.y) > 1.2 || now - soul.bumped < 90 || soul.lent || soul.a.pose != Actor.Pose.STAND || soul.held >= now) {
				continue;
			}

			soul.bumped = now;
			soul.bumps++;
			Vec3 way = soul.a.pos().subtract(me);
			soul.a.react(this.pace > 0.24 ? 2 : 1, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), now);

			if (this.pace > 0.16 || soul.bumps > 2) {
				this.life.chatter.say(s, soul, soul.soldier() ? "react.bump.troop" : soul.droid() ? "react.bump.droid" : soul.bumps > 2 ? "react.bump.again" : "react.bump");

				if (soul.leader == null && !soul.soldier() && soul.mood == Soul.Mood.NONE && !soul.walker.busy()) {
					this.look(s, soul, 50);
				}
			}

			return;
		}
	}

	private void stare(VoyageSession s, int now) {
		Vec3 eye = s.eye();
		Vec3 look = s.player().getLookAngle();
		Soul found = null;

		for (Soul soul : this.life.near(s, 4.6)) {
			Vec3 to = soul.a.eye().subtract(eye);
			double d = to.length();

			if (d > 0.5 && (to.x * look.x + to.y * look.y + to.z * look.z) / d > 0.975 && soul.free(now) && !soul.walker.busy()) {
				found = soul;
				break;
			}
		}

		if (found != this.stared) {
			this.stared = found;
			this.staredAt = now;
			return;
		}

		if (found != null && now - this.staredAt > 110 && now - found.spoke > 700 && s.every("life.stare", 300)) {
			this.staredAt = now;
			found.face(s.pos(), 60.0F);
			this.life.chatter.say(s, found, found.child() ? "react.stare.child" : found.soldier() ? "react.stare.troop" : found.droid() ? "react.stare.droid" : "react.stare");
			this.look(s, found, 60);
		}
	}

	/** The speeder where people walk: out of the way. */
	private void ridden(VoyageSession s, int now, Vec3 me) {
		double yaw = Math.toRadians(s.player().getVisualRotationYInDegrees());
		Vec3 way = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));

		for (Soul soul : this.life.near(s, 7.0)) {
			Vec3 to = soul.a.pos().subtract(me);
			double ahead = to.x * way.x + to.z * way.z;
			double side = to.x * -way.z + to.z * way.x;

			if (soul.soldier() && !soul.lent && s.every("life.speeder.troop", 500)) {
				this.life.chatter.say(s, soul, "react.speeder.troop");
			}

			if (ahead < -1.0 || Math.abs(side) > 2.4 || soul.mood != Soul.Mood.NONE && soul.mood != Soul.Mood.LOOK || soul.lent || soul.a.pose != Actor.Pose.STAND || soul.soldier()) {
				continue;
			}

			double k = side >= 0.0 ? 1.0 : -1.0;
			Vec3 goal = soul.a.pos().add(-way.z * k * 2.1, 0.0, way.x * k * 2.1);
			Ways ways = s.ways(Where.PLANET);
			double floor = ways.floor(goal.x, goal.y, goal.z, 0.8);

			if (Double.isNaN(floor) || !ways.straight(soul.a.pos(), new Vec3(goal.x, floor, goal.z))) {
				continue;
			}

			soul.leader = null;
			soul.walker.elsewhere();
			soul.mood = Soul.Mood.DODGE;
			soul.moodStep = 0;
			soul.moodUntil = now + 70;
			soul.a.pose = Actor.Pose.STAND;
			soul.a.act("");
			soul.a.react(8, soul.a.yaw, now);
			soul.a.walk(List.of(new Vec3(goal.x, floor, goal.z)), 5.0F, Float.NaN, null);
			this.reckless++;

			if (s.every("life.speeder", 60)) {
				this.life.chatter.say(s, soul, soul.kind().equals("child") ? "react.speeder.child" : "react.speeder");
			}

			if (this.reckless == 6) {
				s.set("c2.speeding");
			}
		}
	}

	private void weather(VoyageSession s) {
		float now = s.weather();

		if (now > 0.35F && this.weather <= 0.35F && s.on(Where.PLANET)) {
			for (Soul soul : this.life.near(s, 22.0)) {
				if (soul.free(s.time()) && !soul.droid() && !soul.soldier() && s.every("life.rain", 200)) {
					this.life.chatter.say(s, soul, "react.rain");
				}
			}
		}

		if (now > 0.6F) {
			for (Soul soul : this.life.near(s, 90.0)) {
				if (!soul.named && !soul.leaves && !soul.kept && soul.leader == null && soul.free(s.time()) && !soul.droid() && !soul.soldier() && soul.now != null
						&& !Life.inside(soul.now.place()) && s.random.nextInt(4) == 0) {
					soul.speed = 3.0;
					this.life.crowd.home(s, soul);
				}
			}
		}

		this.weather = now;
	}

	private void cats(VoyageSession s, int now) {
		if (!s.on(Where.PLANET) || s.random.nextInt(3) != 0) {
			return;
		}

		for (Actor cat : s.actors()) {
			if (!cat.look.startsWith("cat") || cat.hidden || cat.walking() || cat.distance(s.pos()) > 24.0) {
				continue;
			}

			for (Soul soul : this.life.near(s, 28.0)) {
				double d = soul.a.distance(cat.pos());

				if (d < 3.4 && d > 0.7 && soul.free(now) && !soul.walker.busy() && soul.leader == null && !soul.soldier() && !soul.droid() && soul.a.pose == Actor.Pose.STAND
						&& now - soul.minded > 1200) {
					soul.minded = now;
					soul.mood = Soul.Mood.CAT;
					soul.moodStep = 0;
					soul.moodUntil = now + 110;
					soul.a.remember("cat.x", cat.x);
					soul.a.remember("cat.y", cat.y);
					soul.a.remember("cat.z", cat.z);

					if (s.every("life.cat", 500)) {
						this.life.chatter.say(s, soul, "react.cat");
						s.sound("voyage.cat_meow", cat.eye(), 0.6F, 1.05F);
					}

					return;
				}
			}
		}
	}

	// --- What they do then ----------------------------------------------------------------------------------------------

	/** One tick of someone who is out of their day for a moment. */
	void go(VoyageSession s, Soul soul, int now) {
		Actor a = soul.a;
		soul.moodStep++;

		switch (soul.mood) {
			case LOOK -> {
				if (a.pose == Actor.Pose.STAND) {
					soul.face(s.pos(), 9.0F);
				}

				if (soul.moodStep == 1) {
					a.act(soul.child() ? "" : s.random.nextBoolean() ? "crossed" : "");
				}
			}
			case BACK -> {
				soul.face(s.pos(), 11.0F);

				if (soul.moodStep > 5 && soul.moodStep < 26 && a.distance(s.pos()) < 7.0) {
					Vec3 away = a.pos().subtract(s.pos());
					double l = Math.max(0.1, Math.hypot(away.x, away.z));
					double x = a.x + away.x / l * 0.065;
					double z = a.z + away.z / l * 0.065;
					Ways ways = s.ways(a.place);
					double floor = ways.floor(x + away.x / l * 0.4, a.y, z + away.z / l * 0.4, 0.3);
					double under = ways.floor(x, a.y, z, 0.3);

					if (!Double.isNaN(floor) && !Double.isNaN(under)) {
						a.x = x;
						a.z = z;
						a.y = under;
						a.driven = 0.065F;
					}
				} else if (soul.moodStep == 28) {
					a.act(s.random.nextInt(3) == 0 ? "handsup" : "crossed");
				}
			}
			case DODGE -> {
				if (!a.walking()) {
					soul.face(s.pos(), 14.0F);

					if (a.act.isEmpty() && soul.moodStep > 14) {
						a.act("shakehead");
					}
				}
			}
			case FLEE -> {
				if (!soul.walker.busy() && soul.moodStep > 5) {
					if (soul.walker.at() == null) {
						soul.mood = Soul.Mood.COWER;
						soul.moodUntil = now + 200;
					} else if (!ducks(a) && !a.act.equals("lookout") && this.life.apart(s, soul)) {
						// (Others have run to the same door: a step on, not into them.)
						soul.moodStep = 1;
					} else if (soul.moodUntil - now < 60 && !a.act.equals("lookout")) {
						a.act("lookout");
					} else if (soul.moodUntil - now >= 60) {
						this.duck(s, a);
					}
				}
			}
			case COWER -> {
				this.duck(s, a);
			}
			case CAT -> {
				Vec3 cat = new Vec3(a.memory("cat.x"), a.memory("cat.y"), a.memory("cat.z"));
				soul.face(cat, 12.0F);

				if (soul.moodStep == 12) {
					a.pose = Actor.Pose.CROUCH;
					a.act("beckon");
				} else if (soul.moodUntil - now == 14) {
					a.pose = Actor.Pose.STAND;
					a.act("");
				}
			}
			case NONE -> {
			}
		}

		boolean scared = scared(soul);

		if (scared && now >= this.dangerUntil && soul.moodUntil > now + 90) {
			// (It is over: they do not wait behind their doors for half a minute more.)
			soul.moodUntil = now + 30 + s.random.nextInt(60);
		}

		if (now < soul.moodUntil || scared && now < this.dangerUntil) {
			return;
		}

		this.ends(soul);
		// Back to what it was about.
		Stop stop = soul.now;
		soul.now = null;
		soul.next = Math.max(0, soul.next - 1);

		if (stop != null && stop.place().equals(soul.walker.at()) && a.pos().distanceToSqr(stop.place().at()) < 0.04) {
			soul.now = stop;
			soul.next++;
			soul.actUntil = 0;
			soul.walker.turnBack();
		}

		if (scared) {
			soul.held = now + s.random.nextInt(60);

			if (this.dangerAt.distanceTo(a.pos()) < 40.0 && s.every("life.after", 160)) {
				this.life.chatter.say(s, soul, "react.after");
			}
		}
	}
}
