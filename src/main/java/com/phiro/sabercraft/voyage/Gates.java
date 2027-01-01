package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Slides;

/**
 * Phase 34: what stands on the planet while its doors and floors are on their way ({@link Slides}). Whatever opens gives its blocks
 * back at once, and the client draws (and holds against the player) what is still moving; whatever shuts gets its blocks once it has
 * arrived, and only when nobody stands in it. Nothing moves when a film is skipped, a stage begins again or a file is loaded:
 * then it all is as it should be.
 */
final class Gates {
	/** Further off than that nobody sees it. */
	private static final double FAR = 96.0;
	/** Somebody of the story in the way is waited for so long. */
	private static final int PATIENCE = 60;

	/** One that is on its way. */
	private static final class Run {
		final Slides.Kind kind;
		final List<Slides.Leaf> leaves;
		final boolean opens;
		final Vec3 middle;
		double age;
		int waited;

		Run(Slides.Kind kind, List<Slides.Leaf> leaves, boolean opens, double age) {
			this.kind = kind;
			this.leaves = leaves;
			this.opens = opens;
			this.age = age;
			AABB all = leaves.getFirst().opening;

			for (Slides.Leaf leaf : leaves) {
				all = all.minmax(leaf.opening);
			}

			this.middle = all.getCenter();
		}

		double open() {
			return Slides.open(this.kind, this.opens, this.age);
		}
	}

	private final VoyageSession s;
	/** What the world shows now (null: nothing was shown yet). */
	private @Nullable Set<String> shown;
	private final Map<String, Run> runs = new HashMap<>();
	/** What has to be as it should be at once. */
	private final Set<String> sudden = new HashSet<>();
	private boolean allSudden;

	Gates(VoyageSession s) {
		this.s = s;
	}

	/** This overlay comes or goes without being seen to. */
	void sudden(String overlay) {
		this.sudden.add(overlay);
	}

	/** Whatever is on its way has arrived, and what changes next is not seen changing. */
	void allSudden() {
		this.allSudden = true;
	}

	boolean busy() {
		return !this.runs.isEmpty();
	}

	/** What is to be seen in the world now, when it should be like this; null: it stays as it is. */
	@Nullable Set<String> shows(Set<String> wanted) {
		Set<String> before = this.shown;
		Set<String> now = new TreeSet<>(wanted);

		if (before == null || this.allSudden) {
			this.runs.clear();
		} else {
			for (String name : Slides.all()) {
				this.decide(name, wanted.contains(name), before, wanted, now);
			}
		}

		this.sudden.clear();
		this.allSudden = false;

		if (now.equals(before)) {
			return null;
		}

		this.shown = Collections.unmodifiableSet(now);
		return this.shown;
	}

	/** What the world shows (for whoever asks before anything was: as it should be). */
	Set<String> shown(Set<String> wanted) {
		return this.shown == null ? wanted : this.shown;
	}

	boolean stands(String overlay, Set<String> wanted) {
		return !this.runs.containsKey(overlay) && this.shown(wanted).contains(overlay);
	}

	private void decide(String name, boolean wanted, Set<String> before, Set<String> wantedNow, Set<String> now) {
		Slides.Kind kind = Slides.kind(name);
		boolean stands = before.contains(name);
		Run run = this.runs.get(name);

		if (this.sudden.contains(name)) {
			this.runs.remove(name);
			return;
		}

		if (run != null && !run.opens) {
			// It was about to shut.
			if (wanted == stands) {
				this.begin(name, kind, run.leaves, true, Slides.age(kind, true, run.open()), null);
			} else if (run.age < kind.closes() || this.within(run)) {
				hold(name, stands, now);
			} else {
				this.runs.remove(name);
				this.ends(run);
			}

			return;
		}

		if (wanted == stands) {
			return;
		}

		boolean opens = wanted != kind.shuts();
		double open = run == null ? opens ? 0.0 : 1.0 : run.open();
		// (What opens is looked at as it stood, what shuts as it will stand.)
		Set<String> others = opens ? before : wantedNow;
		List<Slides.Leaf> leaves = run == null ? Slides.leaves(name, others) : run.leaves;
		this.runs.remove(name);

		if (leaves.isEmpty() || !this.seen(leaves)) {
			return;
		}

		this.begin(name, kind, leaves, opens, Slides.age(kind, opens, open), run == null ? others : null);

		if (!opens) {
			hold(name, stands, now);
		}
	}

	private static void hold(String name, boolean stands, Set<String> now) {
		if (stands) {
			now.add(name);
		} else {
			now.remove(name);
		}
	}

	/** others: what else is shown where it moves (null: as the client knows from before, when it turns round on its way). */
	private void begin(String name, Slides.Kind kind, List<Slides.Leaf> leaves, boolean opens, double age, @Nullable Set<String> others) {
		Run run = new Run(kind, leaves, opens, age);
		this.runs.put(name, run);
		CompoundTag tag = new CompoundTag();
		tag.putString("what", name);
		tag.putBoolean("opens", opens);
		tag.putDouble("age", age);

		if (others != null) {
			tag.putString("others", String.join(" ", others.stream().filter(other -> Slides.kind(other) != null).toList()));
		}

		this.s.cue("slide", tag);

		if (!kind.runs().isEmpty()) {
			this.s.sound(kind.runs(), run.middle, 0.8F, kind.pitch());
		}

		if (stone(kind)) {
			this.dust(run, 1.0);
		}
	}

	private static boolean stone(Slides.Kind kind) {
		return kind.ends().equals("voyage.stone_ends") && !kind.floor();
	}

	/** Stone on stone: it comes out of the joints. */
	private void dust(Run run, double much) {
		for (Slides.Leaf leaf : run.leaves) {
			this.s.effect("dust", new Vec3(leaf.box.getCenter().x, leaf.box.minY + 0.2, leaf.box.getCenter().z), much);
		}
	}

	private void ends(Run run) {
		if (!run.kind.ends().isEmpty()) {
			this.s.sound(run.kind.ends(), run.middle, run.opens ? 0.6F : 1.0F, run.opens ? run.kind.pitch() * 1.1F : run.kind.pitch());
		}

		if (stone(run.kind)) {
			this.dust(run, 1.4);
		}

		if (!run.opens && !run.kind.floor() && run.middle.distanceTo(this.s.pos()) < 24.0) {
			int cells = run.leaves.stream().mapToInt(leaf -> leaf.cells.size()).sum();
			this.s.shake(Math.min(0.45, 0.08 + cells * 0.012), 7);
		}
	}

	private boolean seen(List<Slides.Leaf> leaves) {
		if (!Where.PLANET.equals(this.s.place())) {
			return false;
		}

		Vec3 eye = this.s.pos();

		for (Slides.Leaf leaf : leaves) {
			if (leaf.opening.distanceToSqr(eye) < FAR * FAR) {
				return true;
			}
		}

		return false;
	}

	/** Once a tick, before the world is shown. */
	void tick() {
		for (Map.Entry<String, Run> entry : List.copyOf(this.runs.entrySet())) {
			Run run = entry.getValue();

			if (!run.opens && !run.kind.floor() && run.age < run.kind.closes() && this.stopped(run)) {
				continue;
			}

			double before = run.open();
			run.age = Math.min(run.kind.ticks(run.opens), run.age + 1.0);

			if (run.kind.floor()) {
				this.carries(run, before);
			}

			if (run.opens && run.age >= run.kind.opens()) {
				this.runs.remove(entry.getKey());
				this.ends(run);
			}
		}
	}

	/** Whether it waits half shut, because a player is still on the way through. */
	private boolean stopped(Run run) {
		double next = Slides.open(run.kind, false, run.age + 1.0);

		for (Slides.Leaf leaf : run.leaves) {
			if (next < leaf.gap && this.players(leaf.opening)) {
				return true;
			}
		}

		return false;
	}

	/** Whether somebody stands where its blocks would be. */
	private boolean within(Run run) {
		if (run.kind.floor()) {
			return false;
		}

		for (Slides.Leaf leaf : run.leaves) {
			if (this.players(leaf.opening)) {
				return true;
			}
		}

		if (++run.waited > PATIENCE) {
			return false;
		}

		for (Actor actor : this.s.actors()) {
			if (!actor.hidden && !actor.down() && actor.place.equals(Where.PLANET)) {
				AABB body = new AABB(actor.x - 0.3, actor.y + 0.1, actor.z - 0.3, actor.x + 0.3, actor.y + 1.7, actor.z + 0.3);

				if (run.leaves.stream().anyMatch(leaf -> leaf.opening.intersects(body))) {
					return true;
				}
			}
		}

		return false;
	}

	private boolean players(AABB opening) {
		AABB there = opening.move(Vec3.atLowerCornerOf(this.s.origin(Where.PLANET))).deflate(0.02);

		for (ServerPlayer player : this.s.level(Where.PLANET).players()) {
			if (!player.isSpectator() && player.getBoundingBox().intersects(there)) {
				return true;
			}
		}

		return false;
	}

	/** A floor takes along whoever of the story stands on it. (The player's own client does that for them.) */
	private void carries(Run run, double before) {
		double open = run.open();
		Collection<Actor> actors = new ArrayList<>(this.s.actors());

		for (Slides.Leaf leaf : run.leaves) {
			List<AABB> was = leaf.solid(before);
			List<AABB> is = leaf.solid(open);

			for (Actor actor : actors) {
				if (actor.hidden || !actor.place.equals(Where.PLANET)) {
					continue;
				}

				double top = over(was, actor, Double.NaN);
				double floor = leaf.box.minY;
				double stood = Double.isNaN(top) ? floor : top;

				if (Math.abs(actor.y - stood) < 0.3) {
					double to = over(is, actor, floor);

					if (!Double.isNaN(top) || to > floor) {
						actor.y = to;
					}
				}
			}
		}
	}

	private static double over(List<AABB> boxes, Actor actor, double none) {
		double top = none;

		for (AABB box : boxes) {
			if (actor.x > box.minX - 0.2 && actor.x < box.maxX + 0.2 && actor.z > box.minZ - 0.2 && actor.z < box.maxZ + 0.2 && !(top > box.maxY)) {
				top = box.maxY;
			}
		}

		return top;
	}
}
