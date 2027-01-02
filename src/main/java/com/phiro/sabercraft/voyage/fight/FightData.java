package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/** Phase 34: what the fights of one session keep. Gone (and made anew) whenever the player is put back. */
public final class FightData {
	/** How many ways may be searched for in a tick, and how many places each may look at. */
	private static final int PATHS = 1;

	/** Something heard: where, how far off one hears it, when. */
	public record Noise(Vec3 at, double radius, int time) {
	}

	/** A bolt between two actors (nobody of flesh in its way): it arrives at its tick. */
	record Tracer(Actor by, Actor to, float damage, boolean hits, int arrives) {
	}

	public final Map<String, Squad> squads = new LinkedHashMap<>();
	public final List<Vec3> cover = new ArrayList<>();
	/** Someone fights at the player's side. */
	public boolean friends;
	boolean drawn = true;
	/** Where the blow that hurts just now comes from. */
	@Nullable Vec3 hurtFrom;
	/** When something last hurt the player. */
	int hurtAt = -1000;
	String music = "";
	int musicUntil;
	int volleyAt = -100;
	public final List<Noise> noises = new ArrayList<>();
	final List<Tracer> tracers = new ArrayList<>();
	/** Beaten ones still falling. */
	final Map<Actor, Body> falling = new LinkedHashMap<>();
	/** The way the player goes (smoothed, a tick), for whoever aims at them. */
	public Vec3 aimWay = Vec3.ZERO;
	private @Nullable Vec3 aimFrom;
	private int stepped;

	// The player's strokes.
	int lastStroke = -100;
	/** The last one came straight after another: it finds its mark, but no blade moved like that catches a bolt. */
	boolean hasty;
	int row;
	/** After a perfect parry: strokes until then answer it ({@code up.riposte}). */
	int riposteUntil = -100;
	@Nullable SaberThrow thrown;
	/** The guard and the dodge without a blade ({@code tmp.fists}): since when, or -1. */
	int braceSince = -1;
	int braceBefore = -100;
	int slipAt = -100;

	// The Focus.
	public float focus = 1.0F;
	public int focusTicks;
	/** Ticks somebody has been after the player without a pause. */
	int fought;

	// Being seen.
	float seen;
	/** When the last blow of anyone fell on the player: the next begins its own a moment later. */
	int blowAt = -100;
	/** No bolts from ordinary fighters before that (a phase, a film just over). */
	public int truceUntil;

	public @Nullable Boss boss;
	public @Nullable Actor bossActor;
	public String bossName = "";
	/** Counted for the tests: damage taken, blows by what became of them. */
	public float damage;
	public final Map<String, Integer> tally = new LinkedHashMap<>();
	/** Fought with bare hands a tick ago. */
	boolean bare;
	public long nanos;
	/** The most any one tick took, and how many took more than two thousandths of a second. */
	public long worst;
	public int slow;
	private long nanosBefore;
	public int countedFrom;
	private int pathsAt = -1;
	private int paths;
	String told = "";
	int healing;
	int healAt;
	/** Where the player last stood on dry ground, and for how long (ticks) they have been in deep water. */
	@Nullable Where dry;
	int wet;

	public boolean isHasty() {
		return this.hasty;
	}

	public static FightData of(VoyageSession s) {
		return s.data(FightData.class, FightData::new);
	}

	public void count(String what) {
		this.tally.merge(what, 1, Integer::sum);
	}

	/** Whether one more way may be searched for in this tick. */
	boolean mayPath(VoyageSession s) {
		if (this.pathsAt != s.time()) {
			this.pathsAt = s.time();
			this.paths = 0;
		}

		return this.paths++ < PATHS;
	}

	/** Where the player went since the last tick, smoothed; a jump (put somewhere) starts afresh. And what one hears of it. */
	void follow(VoyageSession s) {
		Vec3 me = s.pos();
		Vec3 from = this.aimFrom;
		this.aimFrom = me;

		if (from == null || from.distanceToSqr(me) > 2.25) {
			this.aimWay = Vec3.ZERO;
		} else {
			this.aimWay = this.aimWay.scale(0.55).add(me.subtract(from).scale(0.45));
		}

		double speed = Math.hypot(this.aimWay.x, this.aimWay.z);
		this.noises.removeIf(noise -> s.time() - noise.time > 12);

		if (++this.stepped >= 8 && s.player().onGround() && speed > 0.03 && s.player().getVehicle() == null) {
			this.stepped = 0;
			double radius = s.player().isShiftKeyDown() ? 1.2 : s.player().isSprinting() ? 10.0 : 5.5;
			this.noises.add(new Noise(me, radius, s.time()));
		}
	}

	/** Moves those who are beaten down to the ground. */
	void settle(VoyageSession s) {
		for (Iterator<Map.Entry<Actor, Body>> it = this.falling.entrySet().iterator(); it.hasNext();) {
			Map.Entry<Actor, Body> entry = it.next();
			Actor actor = entry.getKey();
			Body body = entry.getValue();

			if (s.actor(actor.key) != actor) {
				it.remove();
			} else if (body.tick(s, actor, 0.0, 0.0)) {
				s.remove(actor);
				it.remove();
			} else if (!body.thrown()) {
				actor.driven = 0.0F;
				it.remove();
			}
		}
	}

	public Squad squad(String name) {
		return this.squads.computeIfAbsent(name, id -> new Squad(id, this));
	}

	/** (For the tests: what the last tick cost.) */
	void measure() {
		long took = this.nanos - this.nanosBefore;
		this.nanosBefore = this.nanos;
		this.worst = Math.max(this.worst, took);
		this.slow += took > 2_000_000L ? 1 : 0;
	}

	public void countAnew(int now) {
		this.tally.clear();
		this.damage = 0.0F;
		this.nanos = 0L;
		this.nanosBefore = 0L;
		this.worst = 0L;
		this.slow = 0;
		this.countedFrom = now;
	}
}
