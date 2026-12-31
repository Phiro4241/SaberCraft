package com.phiro.sabercraft.voyage.force;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Voices;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: what a place remembers, played round the player, who may walk about in it: pale figures,
 * what they do and say. All times in ticks from its beginning.
 *
 * <pre>
 * Force.echo(s, "m2.gallery", Where.of("light.gallery"), e -> e
 *         .figure("woman", "ilyra", "light.rail").act(0, "woman", "lookout")
 *         .say(30, "woman", "m2.echo1.a")
 *         .walk(90, "woman", "light.door", 1.2)
 *         .leave(150, "woman")
 *         .then(session -> session.set("m2.heard")));
 * </pre>
 *
 * It ends by itself (the last thing in it, and a little), when the player goes away, or lets go of
 * it (the use key at its place). Then the flag {@code echo.<id>} is set and {@code then} is called.
 */
public final class EchoScene {
	/** ({@code says}: the line said in it, or empty.) */
	private record Step(int at, Consumer<VoyageSession> what, String says) {
	}

	/** How many ticks a figure takes to appear and to fade ({@link Actor#progress}: how much of it is there). */
	private static final int FADE = 14;

	final EchoPoint point;
	private final List<Step> steps = new ArrayList<>();
	private final List<String> figures = new ArrayList<>();
	private final List<String> leaving = new ArrayList<>();
	private int last;
	private int lasts;
	private int resonance = 1;
	private String music = "";
	private @Nullable Consumer<VoyageSession> then;
	int age;

	EchoScene(EchoPoint point) {
		this.point = point;
	}

	private EchoScene step(int at, int long_, Consumer<VoyageSession> what) {
		return this.step(at, long_, what, "");
	}

	private EchoScene step(int at, int long_, Consumer<VoyageSession> what, String says) {
		this.steps.add(new Step(at, what, says));
		this.last = Math.max(this.last, at + long_);
		return this;
	}

	/** Between the words of one and the next. */
	private static final int BREATH = 7;

	/**
	 * Nobody speaks into another's words: where a recording takes longer than the scene leaves it, everything from the next line on
	 * comes so much later (also its end).
	 */
	void settle() {
		List<Step> lines = new ArrayList<>(this.steps.stream().filter(step -> !step.says.isEmpty()).sorted(java.util.Comparator.comparingInt(Step::at)).toList());
		int later = 0;

		for (int i = 0; i < lines.size(); i++) {
			int at = lines.get(i).at + later;
			int spoken = Voices.ticks(lines.get(i).says);

			if (spoken == 0) {
				continue;
			}

			if (i + 1 < lines.size()) {
				int next = lines.get(i + 1).at + later;
				int more = at + spoken + BREATH - next;

				if (more > 0) {
					this.steps.replaceAll(step -> step.at >= next ? new Step(step.at + more, step.what, step.says) : step);
					this.last += more;
					this.lasts += this.lasts > 0 ? more : 0;
					later += more;
				}
			} else if (this.lasts > 0) {
				this.lasts = Math.max(this.lasts, at + spoken + BREATH + FADE);
			} else {
				this.last = Math.max(this.last, at + spoken);
			}
		}
	}

	/** For the tests: when each line begins, and when the scene is over ({@code ""}). */
	List<java.util.Map.Entry<String, Integer>> linesForTest() {
		List<java.util.Map.Entry<String, Integer>> lines = new ArrayList<>();
		this.steps.stream().filter(step -> !step.says.isEmpty()).sorted(java.util.Comparator.comparingInt(Step::at)).forEach(step -> lines.add(java.util.Map.entry(step.says, step.at)));
		lines.add(java.util.Map.entry("", this.lasts > 0 ? this.lasts : this.last));
		return lines;
	}

	private String key(String name) {
		return "echo." + this.point.id + "." + name;
	}

	private void with(VoyageSession s, String name, Consumer<Actor> what) {
		Actor actor = s.actor(this.key(name));

		if (actor != null) {
			what.accept(actor);
		}
	}

	/** Someone who is there from the beginning ({@code look}: as any actor's; it is drawn as a memory). */
	public EchoScene figure(String name, String look, String mark) {
		return this.enter(0, name, look, Where.of(mark));
	}

	public EchoScene figure(String name, String look, Where where) {
		return this.enter(0, name, look, where);
	}

	/** Someone who appears later. */
	public EchoScene enter(int at, String name, String look, Where where) {
		return this.step(at, 20, s -> {
			Actor actor = s.cast(this.key(name), "echo:" + look, where);
			actor.name = "";
			actor.attentive = false;
			actor.safe = true;
			actor.progress = 0.0F;
			this.figures.add(name);
		});
	}

	/** They fade. */
	public EchoScene leave(int at, String name) {
		return this.step(at, FADE, s -> this.leaving.add(name));
	}

	public EchoScene act(int at, String name, String act) {
		return this.step(at, 30, s -> this.with(s, name, actor -> actor.act(act)));
	}

	public EchoScene pose(int at, String name, Actor.Pose pose) {
		return this.step(at, 20, s -> this.with(s, name, actor -> actor.pose(pose)));
	}

	public EchoScene hold(int at, String name, String held) {
		return this.step(at, 0, s -> this.with(s, name, actor -> actor.hold(held)));
	}

	/** They go there ({@code speed} blocks a second). */
	public EchoScene walk(int at, String name, String mark, double speed) {
		return this.walk(at, name, Where.of(mark), speed);
	}

	public EchoScene walk(int at, String name, Where to, double speed) {
		return this.step(at, 40, s -> this.with(s, name, actor -> s.walk(actor, to, speed, null)));
	}

	/** They turn to someone else of the scene. */
	public EchoScene face(int at, String name, String other) {
		return this.step(at, 0, s -> this.with(s, name, actor -> this.with(s, other, to -> {
			actor.yaw = Where.look(actor.pos(), to.pos());
			actor.headYaw = actor.yaw;
		})));
	}

	/** They say a line ({@code key} of a script); it stands over them. */
	public EchoScene say(int at, String name, String key) {
		return this.step(at, 70, s -> s.bark(this.key(name), key), key);
	}

	/** A voice without a body. */
	public EchoScene voice(int at, String who, String key) {
		return this.step(at, 70, s -> s.radio(who, key), key);
	}

	public EchoScene sound(int at, String id) {
		return this.step(at, 10, s -> s.sound(id, this.point.where.at(), 1.0F, 1.0F));
	}

	public EchoScene sound(int at, String id, Where where) {
		return this.step(at, 10, s -> s.sound(id, where.at(), 1.0F, 1.0F));
	}

	/** Anything else. (Not what the story needs: a scene let go of leaves it out. That belongs into {@link #then}.) */
	public EchoScene at(int at, Consumer<VoyageSession> what) {
		return this.step(at, 0, what);
	}

	/** The piece played while it lasts. */
	public EchoScene music(String piece) {
		this.music = piece;
		return this;
	}

	/** How long it goes on (by itself: until its last line is read). */
	public EchoScene lasts(int ticks) {
		this.lasts = ticks;
		return this;
	}

	/** What one gains by it the first time (1). */
	public EchoScene gives(int resonance) {
		this.resonance = resonance;
		return this;
	}

	public EchoScene then(Consumer<VoyageSession> then) {
		this.then = then;
		return this;
	}

	// --- Played ---------------------------------------------------------------------------------------------------

	/** One tick; true: it is over. */
	public boolean tick(VoyageSession s) {
		if (this.age == 0) {
			this.settle();
		}

		int now = this.age++;

		for (Step step : List.copyOf(this.steps)) {
			if (step.at == now) {
				s.asQuest(this.point.quest, () -> step.what.accept(s));
			}
		}

		for (String name : List.copyOf(this.figures)) {
			Actor actor = s.actor(this.key(name));

			if (actor == null) {
				this.figures.remove(name);
			} else if (this.leaving.contains(name) || now > this.end() - FADE) {
				actor.progress = Math.max(0.0F, actor.progress - 1.0F / FADE);

				if (actor.progress <= 0.0F) {
					s.dismiss(actor.key);
					this.figures.remove(name);
				}
			} else {
				actor.progress = Math.min(1.0F, actor.progress + 1.0F / FADE);
			}
		}

		Vec3 at = this.point.where.at();
		return now >= this.end() || !s.on(this.point.where.place()) || s.pos().distanceToSqr(at) > 22.0 * 22.0;
	}

	public String music() {
		return this.music;
	}

	public String id() {
		return this.point.id;
	}

	private int end() {
		return this.lasts > 0 ? this.lasts : this.last + 30;
	}

	/** Over, or let go of. */
	public void end(VoyageSession s) {
		for (String name : this.figures) {
			s.dismiss(this.key(name));
		}

		this.figures.clear();
		boolean first = !s.has("echo." + this.point.id);
		s.set("echo." + this.point.id);

		if (first && this.resonance > 0) {
			s.resonance(this.resonance);
		}

		if (this.then != null) {
			s.asQuest(this.point.quest, () -> this.then.accept(s));
		}
	}
}
