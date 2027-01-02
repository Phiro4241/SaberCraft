package com.phiro.sabercraft.voyage.folk;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Folk;

/** Phase 34: someone who lives here, as the residents keep them: with a name and a day, or without one and on a round. */
public final class Soul {
	/** What has taken them out of their day for a moment. */
	enum Mood {
		NONE,
		/** Stands and looks at the player. */
		LOOK,
		/** Goes a few steps back, still looking. */
		BACK,
		/** Jumps out of the way. */
		DODGE,
		/** Runs to the nearest door, and stays behind it. */
		FLEE,
		/** Crouches where they are. */
		COWER,
		/** Bends down to a cat. */
		CAT
	}

	public final String key;
	public final Actor a;
	public final Walker walker;
	final boolean named;
	/** What they hold when nothing else is said (from their kind). */
	final String holds;
	double speed = 1.35;

	// Their day or round.
	@Nullable Day day;
	Day.@Nullable Entry entry;
	@Nullable Loop loop;
	List<Stop> stops = List.of();
	int next;
	@Nullable Stop now;
	int until;
	int actUntil;
	/** They stand there and listen, talk or are asked: nothing of their own until then. */
	int held;
	/** A quest or something else has them. */
	boolean lent;

	// Without a name.
	/** Goes with that one: so far to the side, so far behind. */
	@Nullable Soul leader;
	double side;
	double back;
	double goalX;
	double goalZ;
	/** Still coming up to where they are to stand. */
	boolean settles;
	/** A step aside, where somebody stands already in the place they would have beside the other. */
	double asideX;
	double asideZ;
	/** The way the other one went last (theirs while both stand), and where that one stood still. */
	double heading;
	@Nullable Vec3 stood;
	/** So long the one who leads may still take to turn to the way they set off on. */
	int turns;
	/** Where they came along (only while somebody follows). */
	final List<Vec3> trail = new ArrayList<>();
	/** On their way home, to be gone behind that door. */
	boolean leaves;
	int ends;
	/** Kept by something else (a small event): the crowd leaves it alone. */
	boolean kept;

	// What they make of things.
	Mood mood = Mood.NONE;
	int moodUntil;
	int moodStep;
	/** When they last minded the blade, a bump, a stare; when they last said something. */
	int minded = -9999;
	int bumped = -9999;
	int bumps;
	int stared;
	int spoke = -9999;
	/** When they last waved the player over. */
	int beckoned = -9999;
	int lastSeen;

	Soul(Actor a, boolean named) {
		this.key = a.key;
		this.a = a;
		this.named = named;
		this.holds = a.held;
		this.walker = new Walker(a);
	}

	/** The kind without its number ({@code docker}). */
	String kind() {
		int colon = this.a.look.indexOf(':');
		return colon < 0 ? this.a.look : this.a.look.substring(0, colon);
	}

	boolean soldier() {
		String kind = this.kind();
		return kind.equals("storm") || kind.equals("officer") || kind.equals("scout") || kind.equals("shock");
	}

	boolean droid() {
		return Folk.droid(this.a.look);
	}

	/** Too heavy for stairs and house doors: stays on the floor it works on. */
	boolean heavy() {
		return this.kind().equals("lifter");
	}

	boolean child() {
		String kind = this.kind();
		return kind.equals("child") || kind.equals("pip") || kind.equals("elin");
	}

	/** Free to look up, answer, be spoken to: awake, not in a hurry, nothing else on. */
	boolean free(int now) {
		return !this.lent && !this.kept && this.mood == Mood.NONE && this.held < now && !this.leaves && this.a.pose != Actor.Pose.LIE && !this.a.down();
	}

	void act(Stop.Acted acted) {
		this.a.act(acted.act());
		this.a.hold(acted.held().isEmpty() ? this.holds : acted.held().equals("_") ? "" : acted.held());
	}

	/** Turns the body towards a point. */
	void face(Vec3 at, float degrees) {
		float goal = (float) Math.toDegrees(Math.atan2(this.a.x - at.x, at.z - this.a.z));
		this.a.yaw = Mth.approachDegrees(this.a.yaw, goal, degrees);
		this.a.headYaw = Mth.approachDegrees(this.a.headYaw, goal, degrees * 1.4F);
	}
}
