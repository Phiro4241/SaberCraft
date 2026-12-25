package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: who belongs together: they share what they know of the player, take turns with their
 * shots and blows, and are cleared together ({@code Fights.cleared}).
 */
public final class Squad {
	/** How far they are roused. */
	public enum Alarm {
		CALM, SEARCH, ALARM
	}

	/** Ticks between any two shots of a squad, unseen until they search, searching until they give up. */
	static final int VOLLEY = 9;
	static final int LOSE = 160;
	static final int SEARCH = 700;

	public final String id;
	public final List<Foe> men = new ArrayList<>();
	/** How many ever belonged to it. */
	public int size;
	public Alarm alarm = Alarm.CALM;
	/** Where they think the player is, and since when they do not see them any more. */
	public @Nullable Vec3 last;
	public int seenAt = -10000;
	/** Help was called for (once). */
	public boolean called;
	/** How often they were roused: they look more closely afterwards. */
	public int level;
	boolean cleared;

	final FightData data;
	/** How many are still to come. */
	private int expected;

	Squad(String id, FightData data) {
		this.id = id;
		this.data = data;
	}

	/** More of them (or fewer) are on their way. */
	public void expect(int more) {
		this.expected = Math.max(0, this.expected + more);
		this.cleared = false;
	}

	public int expected() {
		return this.expected;
	}

	/** Counts as beaten. */
	public void clear(VoyageSession s) {
		if (!this.cleared) {
			this.cleared = true;
			this.alarm = Alarm.CALM;
			s.set("tmp.cleared." + this.id);
		}
	}

	public int alive() {
		int alive = 0;

		for (Foe foe : this.men) {
			if (!foe.actor.down()) {
				alive++;
			}
		}

		return alive;
	}

	/** Someone saw the player: everyone within a call's distance knows. */
	public void rouse(VoyageSession s, Vec3 at) {
		if (this.alarm != Alarm.ALARM) {
			this.level++;
			FightData.of(s).count("alarm");
		}

		this.alarm = Alarm.ALARM;
		this.last = at;
		this.seenAt = s.time();
	}

	/** Something is wrong there: they go and look. */
	public void search(VoyageSession s, Vec3 at) {
		if (this.alarm == Alarm.CALM) {
			this.alarm = Alarm.SEARCH;
			this.seenAt = s.time() - LOSE;
		}

		this.last = at;
	}

	void tick(VoyageSession s) {
		this.men.removeIf(foe -> s.actor(foe.actor.key) != foe.actor);
		int unseen = s.time() - this.seenAt;

		if (this.alarm == Alarm.ALARM && unseen > LOSE) {
			this.alarm = Alarm.SEARCH;
		} else if (this.alarm == Alarm.SEARCH && unseen > LOSE + SEARCH * s.difficulty().search) {
			this.alarm = Alarm.CALM;
			this.last = null;

			for (Foe foe : this.men) {
				foe.suspicion = 0.0F;
			}
		}

		if (this.size > 0 && this.expected == 0 && this.alive() == 0 && !this.id.equals("friends")) {
			this.clear(s);
		}
	}

	/** Whether one of them may shoot now, so that the bolts come one after another (whoever they are with). */
	boolean volley(VoyageSession s) {
		if (s.time() - this.data.volleyAt < s.difficulty().ticks(VOLLEY, s.difficulty().cooldown)) {
			return false;
		}

		this.data.volleyAt = s.time();
		return true;
	}

	/** How many are at close quarters with someone just now. */
	int pressing(Actor except) {
		int pressing = 0;

		for (Squad squad : this.data.squads.values()) {
			for (Foe foe : squad.men) {
				if (foe.actor != except && !foe.actor.down() && foe.pressing && foe.friendly() == (except.side == Actor.Side.FRIEND)) {
					pressing++;
				}
			}
		}

		return pressing;
	}
}
