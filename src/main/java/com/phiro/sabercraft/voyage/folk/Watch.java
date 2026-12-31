package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.Hooks;
import com.phiro.sabercraft.voyage.Kit;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the patrols of the Empire in the streets: who draws a blade before their eyes is told to
 * put it away, then asked (conversation {@code watch.search}); who does not is shot at. A soldier who has found the
 * blade on somebody and let them go does as they are ordered: a minute later all patrols know the face, and for some
 * minutes they shoot at sight.
 */
public final class Watch {
	private static final double SEES = 15.0;
	/** What a soldier gives whom they let go before calling the others (ticks), and how long those then look out. */
	private static final int HEAD_START = 1200;
	private static final int WANTED = 3600;

	private enum State {
		CALM, WARNS, COMES, ASKS
	}

	private final Life life;
	private State state = State.CALM;
	private int since;
	private @Nullable Soul first;
	private List<Soul> squad = new ArrayList<>();
	/** No patrol comes before that. */
	private int rest;
	/** They have asked once: not again so soon. */
	private int asked = -99999;
	private boolean fight;
	/** All patrols have been told of the player: from then, until then. */
	private int wantedFrom = -1;
	private int wantedUntil = -1;
	private boolean told;

	Watch(Life life) {
		this.life = life;
	}

	/** What the conversations of the patrols can have done. */
	public static void hooks() {
		Hooks.on("watch.fight", s -> Life.of(s).watch.fight = true);
		Hooks.on("watch.report", s -> {
			Watch watch = Life.of(s).watch;
			watch.wantedFrom = s.time() + HEAD_START;
			watch.wantedUntil = watch.wantedFrom + WANTED;
			watch.told = false;
		});
	}

	/** Whether patrols go their round now. */
	boolean rests(VoyageSession s) {
		return s.time() < this.rest;
	}

	/** Leaves the player alone for so long (after a fight, for a quest). */
	void rest(VoyageSession s, int ticks) {
		this.rest = Math.max(this.rest, s.time() + ticks);
	}

	private void calm(VoyageSession s) {
		for (Soul soul : this.squad) {
			if (!soul.lent) {
				soul.held = s.time() + 20;
				soul.a.act("");

				if (soul.leader == null) {
					soul.now = null;
				}
			}
		}

		this.state = State.CALM;
		this.squad = new ArrayList<>();
		this.first = null;
	}

	/** Whether the patrols shoot at sight now. */
	private boolean wanted(int now) {
		return now >= this.wantedFrom && now < this.wantedUntil;
	}

	void tick(VoyageSession s) {
		int now = s.time();

		if (this.wanted(now) && !this.told) {
			this.told = true;
			s.sound("voyage.comm_in");
			s.hint("hint.wanted");
		}

		if (this.state == State.CALM) {
			if (now % 5 == 2 && (Kit.drawn(s) || this.wanted(now)) && s.on(Where.PLANET) && !s.talking() && !s.filming() && !s.threatened() && !this.life.sport && !this.life.indoors(s) && !this.life.quiet) {
				this.look(s, now);
			}

			return;
		}

		Soul first = this.first;

		if (first == null || first.lent || this.life.soul(first.key) != first || s.filming() || this.life.indoors(s)) {
			this.calm(s);
			return;
		}

		int age = now - this.since;
		double far = first.a.distance(s.pos());

		if (far > 34.0) {
			// Got away.
			this.asked = now;
			s.add("c2.feared", 1);
			this.life.chatter.say(s, first, "watch.lost");
			this.calm(s);
			return;
		}

		for (Soul soul : this.squad) {
			if (!soul.lent) {
				soul.held = now + 40;

				if (this.state != State.COMES || soul != first) {
					soul.face(s.pos(), 10.0F);
				}

				soul.a.lookAt(s.eye(), 14.0F, false);
			}
		}

		switch (this.state) {
			case WARNS -> {
				if (age == 14) {
					this.squad.forEach(soul -> soul.a.act(soul.kind().equals("officer") ? "point" : "aim"));
				}

				if (!Kit.drawn(s) && age > 24) {
					if (now - this.asked < 6000) {
						this.life.chatter.say(s, first, "watch.better");
						this.calm(s);
						return;
					}

					this.squad.forEach(soul -> soul.a.act(soul == first ? "" : "guard"));
					this.state = State.COMES;
					this.since = now;
					this.come(s, first, now);
				} else if (age == 100) {
					this.life.chatter.say(s, first, "watch.last");
				} else if (age > 190) {
					this.strike(s);
				}
			}
			case COMES -> {
				if (Kit.drawn(s)) {
					this.state = State.WARNS;
					this.since = now - 60;
					first.walker.elsewhere();
					first.a.stop();
					this.squad.forEach(soul -> soul.a.act("aim"));
					return;
				}

				if (far < 3.6 && !s.talking() && s.player().onGround()) {
					first.walker.elsewhere();
					first.a.stop();
					first.a.act("");
					this.state = State.ASKS;
					this.since = now;
					this.asked = now;
					this.fight = false;
					s.talk("watch.search", first.key);
				} else if (!first.walker.busy() && age % 20 == 0) {
					this.come(s, first, now);
				} else if (age % 160 == 80) {
					this.life.chatter.say(s, first, "watch.stop");
				} else if (age > 460) {
					s.add("c2.feared", 1);
					this.asked = now;
					this.life.chatter.say(s, first, "watch.lost");
					this.calm(s);
				}
			}
			case ASKS -> {
				if (!s.talking()) {
					if (this.fight) {
						this.strike(s);
					} else {
						this.calm(s);
					}
				}
			}
			case CALM -> {
			}
		}
	}

	private void come(VoyageSession s, Soul soul, int now) {
		Vec3 way = soul.a.pos().subtract(s.pos());
		double l = Math.max(0.1, Math.hypot(way.x, way.z));
		Vec3 at = s.pos().add(way.x / l * 2.0, 0.0, way.z / l * 2.0);
		double floor = s.ways(Where.PLANET).floor(at.x, at.y, at.z, 1.2);

		if (l > 2.6 && !Double.isNaN(floor)) {
			Vec3 goal = new Vec3(at.x, floor, at.z);
			soul.walker.go(s, new Place("watch." + now, new Where(Where.PLANET, goal, Where.look(goal, s.pos())), Place.Kind.STAND), 2.0, Stop.Acted.NONE, null);
		}
	}

	private void look(VoyageSession s, int now) {
		for (Soul soul : this.life.near(s, SEES)) {
			if (!soul.soldier() || soul.lent || soul.kept || !Sight.clear(s, soul.a.eye(), s.eye())) {
				continue;
			}

			// (Not behind their backs, unless very near.)
			double rad = Math.toRadians(soul.a.yaw);
			Vec3 to = s.pos().subtract(soul.a.pos());

			if (-Math.sin(rad) * to.x + Math.cos(rad) * to.z < 0.0 && to.length() > 5.0) {
				continue;
			}

			Soul first = soul.leader != null && this.life.soul(soul.leader.key) == soul.leader ? soul.leader : soul;
			this.first = first;
			this.squad = new ArrayList<>();

			for (Soul other : this.life.near(s, SEES + 12.0)) {
				if (other.soldier() && !other.lent && !other.kept && other.a.distance(first.a.pos()) < 14.0) {
					this.squad.add(other);

					if (other.leader == null) {
						other.walker.elsewhere();
						other.now = null;
					}

					other.a.stop();
					other.a.act("");
					other.mood = Soul.Mood.NONE;
					other.a.react(8, other.a.yaw, now);
				}
			}

			if (!this.squad.contains(first)) {
				this.squad.add(first);
			}

			if (this.wanted(now)) {
				// (They know the face: no questions.)
				this.wantedUntil = now;
				this.life.chatter.say(s, first, "watch.wanted");
				this.strike(s, List.copyOf(this.squad));
				this.squad = new ArrayList<>();
				this.first = null;
				return;
			}

			this.state = State.WARNS;
			this.since = now;
			this.life.chatter.say(s, first, now - this.asked < 6000 ? "watch.again" : "watch.blade");
			return;
		}
	}

	/** Enough of it: they shoot. */
	private void strike(VoyageSession s) {
		Soul first = this.first;
		List<Soul> squad = List.copyOf(this.squad);

		if (first != null) {
			this.life.chatter.say(s, first, "watch.fire");
		}

		this.state = State.CALM;
		this.squad = new ArrayList<>();
		this.first = null;
		this.strike(s, squad);
	}

	/** These soldiers go for the player, now. */
	void strike(VoyageSession s, List<Soul> squad) {
		this.rest(s, 14000);
		s.add("c2.feared", 2);
		s.set("c2.watch.fought");
		String group = "watch." + s.time();

		for (Soul soul : squad) {
			if (soul.lent) {
				continue;
			}

			Actor a = soul.a;
			this.life.crowd.lend(soul);
			Fights.attack(Fights.group(Fights.foe(s, a.key, soul.kind().equals("officer") ? "officer" : soul.kind().equals("scout") ? "scout" : "storm", a.look, a.where()), group));
		}

		this.life.minds.scare(s, s.pos(), 34.0, 200);
	}
}
