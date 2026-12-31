package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.ability.SaberAbilities;
import com.phiro.sabercraft.ability.SaberAbility;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.voyage.fight.FightData;
import com.phiro.sabercraft.voyage.fight.Foe;
import com.phiro.sabercraft.voyage.fight.Fx;
import com.phiro.sabercraft.voyage.fight.Senses;
import com.phiro.sabercraft.voyage.force.EchoPoint;
import com.phiro.sabercraft.voyage.force.EchoScene;
import com.phiro.sabercraft.voyage.force.ForceData;
import com.phiro.sabercraft.voyage.force.Lever;
import com.phiro.sabercraft.voyage.force.Movable;

/**
 * Phase 34: what the player can do beyond the saber, and what of the world answers to it. Each
 * needs its flag: {@code skill.push skill.pull skill.leap skill.lamplight skill.echo}; while
 * {@code tmp.silence} is set nothing of it works. Upgrades: {@code up.push2} (push and pull further,
 * wider, sooner), {@code up.leap2} (the leap higher, further, sooner).
 *
 * <pre>
 * Force.movable(s, "m5.crate", "crate:2", Where.of("ruins.crate"), 1).to("ruins.plate", x -> x.set("m5.plate"));
 * Force.movable(s, "m5.slab", "slab", Where.of("ruins.slab"), 2).size(1.4, 0.6).rail(new Vec3(0, 3, 0).add(..), x -> ..).sinks(0.6);
 * Force.lever(s, "m9.latch", Where.of("dusk.latch"), x -> x.next());
 * Force.echo(s, "m2.gallery", Where.of("light.gallery"), e -> e.figure(...).say(...));
 * Force.ledge(s, "ruins.leap1", "ruins.leap2");
 * </pre>
 */
public final class Force implements Feature {
	/** The player's hand is out without a key: 1 stretched out, 2 against a great weight (told to the client; films, and what follows on them). */
	public static final String HAND = "tmp.hand";
	private static final float PUSH_COST = 20.0F;
	private static final float PULL_COST = 14.0F;
	private static final float LEAP_COST = 14.0F;
	private static final float LAMP_COST = 24.0F;
	/** What holding a thing of weight 1 takes (a tick); lighter ones nothing. */
	private static final float HOLD_COST = 0.12F;
	private static final int PUSH_PAUSE = 100;
	private static final int PULL_PAUSE = 60;
	private static final int LEAP_PAUSE = 44;
	/** So much of it is left at most once one has landed. */
	private static final int LEAP_LANDED = 8;
	private static final int LAMP_PAUSE = 180;
	/** How long the blade is held up before it shines. */
	private static final int LAMP_HOLD = 9;
	private static final double LAMP_REACH = 9.0;

	// --- What answers to it ------------------------------------------------------------------------------------------

	/**
	 * A thing the Force moves (see {@link Movable}: give it its size, its place, its rail). It
	 * stands there as an actor of that look until its quest is over. {@code weight}: 1 a crate.
	 */
	public static Movable movable(VoyageSession s, String id, String look, Where where, double weight) {
		Movable movable = new Movable(id, s.cast(id, look, where), weight, where, s.current());
		ForceData.of(s).movables.put(id, movable);
		return movable;
	}

	public static @Nullable Movable movable(VoyageSession s, String id) {
		return ForceData.of(s).movables.get(id);
	}

	/** Something of the map that moves when it is pulled or pushed (a lever, a latch): a faint light marks it. */
	public static Lever lever(VoyageSession s, String id, Where where, Consumer<VoyageSession> then) {
		Lever lever = new Lever(id, where, s.current(), then);
		ForceData.of(s).levers.put(id, lever);
		return lever;
	}

	/** It answers no more. */
	public static void unlever(VoyageSession s, String id) {
		ForceData.of(s).levers.remove(id);
	}

	/**
	 * A place that remembers (see {@link EchoScene} for what can be played there). Nobody notices
	 * it without {@code skill.echo}; once heard ({@code echo.<id>}) it is quiet.
	 */
	public static EchoPoint echo(VoyageSession s, String id, Where where, Consumer<EchoScene> scene) {
		EchoPoint point = new EchoPoint(id, where, s.current(), scene);
		ForceData.of(s).echoes.put(id, point);
		return point;
	}

	/** Whether an echo is being listened to. */
	public static boolean listening(VoyageSession s) {
		return ForceData.of(s).scene != null;
	}

	/** Ledges the leap finds: they glow when one looks at them. (Marks of the map with {@code leap} in their name always do.) */
	public static void ledge(VoyageSession s, String... marks) {
		for (String mark : marks) {
			ForceData.of(s).ledges.add(Where.of(mark).at());
		}
	}

	public static void ledge(VoyageSession s, Vec3 at) {
		ForceData.of(s).ledges.add(at);
	}

	public static void noLedge(VoyageSession s, Vec3 at) {
		ForceData.of(s).ledges.remove(at);
	}

	/** Whether the light of the blade held up falls on that place. */
	public static boolean shines(VoyageSession s, Vec3 at) {
		return ForceData.of(s).shining >= 0 && at.distanceToSqr(s.pos()) < 36.0;
	}

	public static String music(VoyageSession s) {
		EchoScene scene = ForceData.of(s).scene;
		return scene == null ? "" : scene.music();
	}

	/** Whether the player has it and it answers now. */
	private static boolean can(VoyageSession s, String skill) {
		return s.has("skill." + skill) && !s.has("tmp.silence") && !s.filming() && !s.talking() && !s.failing();
	}

	private static void fails(VoyageSession s) {
		s.sound("voyage.force_fail", null, 0.6F, 1.0F);
	}

	// --- Push and pull ---------------------------------------------------------------------------------------------------

	private static double range(VoyageSession s) {
		return s.has("up.push2") ? 11.0 : 8.0;
	}

	private static double grasp(VoyageSession s) {
		return s.has("up.push2") ? 20.0 : 15.0;
	}

	private static void push(VoyageSession s) {
		ForceData d = ForceData.of(s);
		Movable held = d.held;

		if (!can(s, "push") || held == null && s.time() < d.pushAt || !SaberAbilities.draw(s.player(), held == null ? PUSH_COST : PUSH_COST * 0.5F)) {
			fails(s);
			return;
		}

		Vec3 look = s.player().getLookAngle();
		Vec3 eye = s.eye();
		double range = range(s);

		if (held != null) {
			// What one holds is thrown.
			letGo(s);
			held.push(s, look, 1.0);
		} else {
			double wide = s.has("up.push2") ? 0.62 : 0.74;

			for (Actor actor : s.around(eye, range + 1.0)) {
				Vec3 to = actor.pos().add(0.0, actor.height * actor.scale * 0.5, 0.0).subtract(eye);
				double off = Math.max(0.0, to.length() - actor.radius * actor.scale);

				if (actor.safe || actor.brain == null || actor.side == Actor.Side.FRIEND || actor.down() || off > range || off > 1.6 && to.normalize().dot(look) < wide
						|| !Senses.clear(s, eye, actor.eye()) && !Senses.clear(s, eye, eye.add(to))) {
					continue;
				}

				float strength = (float) (1.0 - 0.55 * off / range) * (s.has("up.push2") ? 1.25F : 1.0F);
				Brain brain = actor.brain;
				s.asQuest(actor.quest, () -> brain.force(s, actor, true, Math.min(1.0F, strength)));
			}

			for (Movable movable : d.movables.values()) {
				Vec3 to = movable.middle().subtract(eye);

				if (movable.free() && to.length() < range + 1.0 && to.normalize().dot(look) > 0.86 && open(s, eye, movable)) {
					movable.push(s, look, 1.0 - 0.6 * to.length() / (range + 1.0));
				}
			}
		}

		Lever lever = lever(s, d, true);

		if (lever != null) {
			lever.work(s);
		}

		int pause = s.has("up.push2") ? PUSH_PAUSE * 2 / 3 : PUSH_PAUSE;
		d.pushAt = s.time() + pause;
		SaberAbilities.showCooldown(s.player(), SaberAbility.PUSH, pause, pause);
		FightData.of(s).count("push");
		s.sound("voyage.force_push");
		s.shake(0.5, 6);
		Fx.draw(s, "gust", eye.add(look.scale(0.8)).subtract(0.0, 0.35, 0.0), eye.add(look.scale(range)).subtract(0.0, 0.35, 0.0), s.has("up.push2") ? 3.4 : 2.6, 9, 0xCFE4F4);
	}

	private static void pull(VoyageSession s) {
		ForceData d = ForceData.of(s);
		aim(s, d);

		if (d.held != null) {
			return;
		}

		if (!can(s, "pull") || d.aimed == null) {
			if (s.has("skill.pull")) {
				fails(s);
			}

			return;
		}

		boolean foe = d.aimed instanceof Actor;

		if (foe && s.time() < d.pullAt || !SaberAbilities.draw(s.player(), d.aimed instanceof Movable movable ? (float) (6.0 * movable.weight) : PULL_COST)) {
			fails(s);
			return;
		}

		s.sound("voyage.force_pull");
		FightData.of(s).count("pull");

		if (d.aimed instanceof Movable movable) {
			d.held = movable;
			double off = movable.middle().distanceTo(s.eye());
			d.reach = Math.clamp(off, 2.4 + movable.actor.radius, 4.2 + movable.actor.radius);
			movable.grip(s);
		} else if (d.aimed instanceof Lever lever) {
			Fx.draw(s, "tug", lever.at(), s.eye(), 0.3, 10, 0xCFE4F4);
			lever.work(s);
		} else if (d.aimed instanceof Actor actor && actor.brain != null) {
			Fx.draw(s, "tug", actor.eye(), s.eye(), 0.5, 10, 0xCFE4F4);
			s.asQuest(actor.quest, () -> actor.brain.force(s, actor, false, 0.9F));
			int pause = s.has("up.push2") ? PULL_PAUSE * 2 / 3 : PULL_PAUSE;
			d.pullAt = s.time() + pause;
			SaberAbilities.showCooldown(s.player(), SaberAbility.PULL, pause, pause);
		}
	}

	private static void letGo(VoyageSession s) {
		ForceData d = ForceData.of(s);

		if (d.held != null) {
			d.held.release();
			d.held = null;
		}
	}

	private static @Nullable Lever lever(VoyageSession s, ForceData d, boolean push) {
		Lever best = null;
		double nearest = 1.0;
		Vec3 eye = s.eye();
		Vec3 look = s.player().getLookAngle();

		for (Lever lever : d.levers.values()) {
			Vec3 to = lever.at().subtract(eye);

			if (lever.takes(push) && lever.where.place().equals(s.place()) && to.length() < (push ? Math.min(lever.range(), range(s) + 3.0) : lever.range())) {
				double off = beside(to, look, 0.6);

				if (off < nearest && Senses.clear(s, eye, lever.at().add(eye.subtract(lever.at()).normalize().scale(0.7)))) {
					nearest = off;
					best = lever;
				}
			}
		}

		return best;
	}

	/** How far beside the look a body is (0 in it, 1 as far as still counts). */
	private static double beside(Vec3 to, Vec3 look, double radius) {
		double along = to.dot(look);

		if (along <= 0.0) {
			return 9.0;
		}

		double off = Math.max(0.0, to.subtract(look.scale(along)).length() - radius);
		return off / (0.45 + to.length() * 0.055);
	}

	private static boolean open(VoyageSession s, Vec3 eye, Movable movable) {
		Vec3 middle = movable.middle();
		// (A slab lies in the wall it belongs to.)
		double room = Math.max(movable.actor.radius, movable.actor.height * 0.5) * 1.5 + 0.2;
		Vec3 to = eye.subtract(middle);
		return to.length() < room || Senses.clear(s, eye, middle.add(to.normalize().scale(room)));
	}

	/** What a pull would take now. */
	private static void aim(VoyageSession s, ForceData d) {
		d.aimed = null;
		Vec3 eye = s.eye();
		Vec3 look = s.player().getLookAngle();
		double nearest = 1.0;
		double grasp = grasp(s);

		for (Movable movable : d.movables.values()) {
			Vec3 to = movable.middle().subtract(eye);

			if (movable.free() && !movable.actor.hidden && movable.actor.place.equals(s.place()) && to.length() < grasp) {
				double off = beside(to, look, movable.actor.radius) + to.length() * 0.004;
				// (What has to be brought somewhere is rather meant than somebody who runs across in front of it.)
				double meant = movable.wanted() && off < 0.5 ? off - 0.3 : off;

				if (meant < nearest && open(s, eye, movable)) {
					nearest = meant;
					d.aimed = movable;
				}
			}
		}

		Lever lever = lever(s, d, false);

		if (lever != null && beside(lever.at().subtract(eye), look, 0.6) < nearest) {
			nearest = beside(lever.at().subtract(eye), look, 0.6);
			d.aimed = lever;
		}

		for (Actor actor : s.around(eye, grasp)) {
			if (actor.safe || actor.down() || actor.hidden || actor.brain == null || actor.side != Actor.Side.ENEMY && actor.side != Actor.Side.WILD) {
				continue;
			}

			Vec3 to = actor.pos().add(0.0, actor.height * actor.scale * 0.55, 0.0).subtract(eye);
			// (Of two in one line the nearer: whoever stands behind a load is not meant.)
			double off = beside(to, look, actor.radius * actor.scale + 0.25) + (to.length() < 3.0 ? 0.1 : 0.0) + to.length() * 0.004;

			if (off < nearest && Senses.clear(s, eye, actor.eye())) {
				nearest = off;
				d.aimed = actor;
			}
		}
	}

	// --- The leap ----------------------------------------------------------------------------------------------------------

	private static void leap(VoyageSession s) {
		ForceData d = ForceData.of(s);

		if (!can(s, "leap") || s.time() < d.leapAt - 4 || !SaberAbilities.draw(s.player(), LEAP_COST)) {
			return;
		}

		int pause = s.has("up.leap2") ? LEAP_PAUSE / 2 : LEAP_PAUSE;
		d.leapAt = s.time() + pause;
		d.leaping = true;
		d.leaptAt = s.time();
		SaberAbilities.showCooldown(s.player(), SaberAbility.JUMP, pause, pause);
		s.effect("dust", s.pos(), 0.6);
		FightData.of(s).count("leap");
	}

	// --- The blade as a lamp -------------------------------------------------------------------------------------------------

	private static void lamplight(VoyageSession s, ForceData d) {
		if (d.lampSince < 0) {
			d.shining = -1;
			return;
		}

		if (!can(s, "lamplight") || !Kit.drawn(s)) {
			d.lampSince = -1;
			d.shining = -1;
			return;
		}

		if (d.shining < 0 && s.time() - d.lampSince >= LAMP_HOLD) {
			if (s.time() < d.lampAt || !SaberAbilities.draw(s.player(), LAMP_COST)) {
				fails(s);
				d.lampSince = -1;
				return;
			}

			d.shining = s.time();
			d.lampAt = s.time() + LAMP_PAUSE;
			SaberAbilities.showCooldown(s.player(), SaberAbility.GRIP, LAMP_PAUSE, LAMP_PAUSE);
			s.sound("voyage.force_lamplight");
			Fx.draw(s, "pulse", s.eye().add(0.0, 0.5, 0.0), s.pos(), LAMP_REACH, 16, 0xFFF0C8);
			Fx.send(s, "shine", s.eye(), 0);
			FightData.of(s).count("lamplight");

			for (Actor actor : s.around(s.pos(), LAMP_REACH)) {
				if (actor.brain instanceof Foe foe && !actor.down() && actor.side != Actor.Side.FRIEND && Senses.clear(s, s.eye(), actor.eye())) {
					// Beasts of the fog most; people are dazzled when they look.
					foe.dazzle(s, actor.side == Actor.Side.WILD ? 64 : 34);
				}
			}
		}
	}

	// --- Echoes ------------------------------------------------------------------------------------------------------------------

	private static void echoes(VoyageSession s, ForceData d) {
		EchoScene scene = d.scene;

		if (scene != null) {
			if (scene.tick(s) || s.failing()) {
				endEcho(s, d);
			}

			return;
		}

		if (s.time() % 10 != 0) {
			return;
		}

		for (EchoPoint point : List.copyOf(d.echoes.values())) {
			String spot = "echo." + point.id;
			boolean ready = s.has("skill.echo") && !s.has("tmp.silence") && (!s.has(spot) || point.again()) && !s.filming();

			if (s.spot(spot) == null && ready && s.on(point.where.place()) && s.near(point.where.at(), 24.0)) {
				s.asQuest(point.quest(), () -> s.spot(new Spot(spot, point.where.place(), point.where.at().add(0.0, 1.2, 0.0)).text("echo").radius(1.0F).reach(3.4F).hold(14).secret()
						.then(session -> listen(session, point))));
			} else if (s.spot(spot) != null && !ready) {
				s.unspot(spot);
			}
		}
	}

	private static void listen(VoyageSession s, EchoPoint point) {
		ForceData d = ForceData.of(s);

		if (d.scene != null) {
			return;
		}

		if (s.threatened()) {
			s.hint("fight.no_echo");
			return;
		}

		d.scene = point.open();
		FightData.of(s).count("echo");
		s.sound("voyage.force_echo");
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("on", true);
		VoyageSession.put(tag, s.world(point.where.at()));
		s.cue("echo", tag);
		Spot spot = s.spot("echo." + point.id);

		if (spot != null) {
			spot.text("echo_end").hold(14).then(session -> endEcho(session, d));
		}
	}

	private static void endEcho(VoyageSession s, ForceData d) {
		EchoScene scene = d.scene;

		if (scene == null) {
			return;
		}

		d.scene = null;
		s.unspot("echo." + scene.id());
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("on", false);
		s.cue("echo", tag);
		scene.end(s);
	}

	// --- Every tick -----------------------------------------------------------------------------------------------------------------

	@Override
	public void tick(VoyageSession s) {
		ForceData d = ForceData.of(s);
		d.movables.values().removeIf(movable -> s.actor(movable.id) != movable.actor);

		if (s.time() % 20 == 0) {
			d.levers.values().removeIf(lever -> !lever.quest().isEmpty() && !s.active(lever.quest()));
			d.echoes.values().removeIf(point -> !point.quest().isEmpty() && !s.active(point.quest()));
		}

		if (d.held != null) {
			Movable held = d.held;
			boolean gone = !d.movables.containsValue(held) || !held.held() || !can(s, "pull") || held.middle().distanceTo(s.eye()) > grasp(s) + 6.0;

			if (gone || held.weight >= 0.8 && !SaberAbilities.draw(s.player(), (float) (HOLD_COST * held.weight))) {
				letGo(s);
			}
		}

		for (Movable movable : List.copyOf(d.movables.values())) {
			Vec3 want = null;

			if (movable == d.held) {
				want = s.eye().add(s.player().getLookAngle().scale(d.reach));
			}

			movable.tick(s, want);
		}

		if (d.leaping) {
			s.player().resetFallDistance();

			if (s.time() - d.leaptAt > 6 && (s.player().onGround() || s.player().isInWater()) || s.time() - d.leaptAt > 200) {
				d.leaping = false;
				// (With ground underfoot one has one's strength back soon: whoever goes from deck to deck must not find it missing in the air.)
				int left = (int) (d.leapAt - s.time());

				if (left > LEAP_LANDED) {
					d.leapAt = s.time() + LEAP_LANDED;
					SaberAbilities.showCooldown(s.player(), SaberAbility.JUMP, LEAP_LANDED, s.has("up.leap2") ? LEAP_PAUSE / 2 : LEAP_PAUSE);
				}
			}
		}

		lamplight(s, d);
		echoes(s, d);

		if (s.time() % 3 == 0) {
			if (s.has("skill.pull") || s.has("skill.push")) {
				aim(s, d);
			}

			tell(s, d);
		}
	}

	private static List<Vec3> ledges(VoyageSession s, ForceData d) {
		List<Vec3> near = new ArrayList<>();

		if (!s.has("skill.leap") || s.has("tmp.silence")) {
			return near;
		}

		for (Vec3 at : d.ledges) {
			if (at.distanceToSqr(s.pos()) < 24.0 * 24.0) {
				near.add(at);
			}
		}

		if (s.on(Where.PLANET)) {
			for (OsmaraMap.Mark mark : Marks.LEAPS) {
				if (mark.at().distanceToSqr(s.pos()) < 24.0 * 24.0) {
					near.add(mark.at());
				}
			}
		}

		return near;
	}

	/** The marks of the map that are ledges (read once). */
	private static final class Marks {
		static final List<OsmaraMap.Mark> LEAPS = OsmaraMap.get().marks().stream().filter(mark -> mark.name().contains("leap")).toList();
	}

	/** What the screen shows of it: levers, ledges, echoes near by; what a pull would take. */
	private static void tell(VoyageSession s, ForceData d) {
		CompoundTag tag = new CompoundTag();
		ListTag marks = new ListTag();

		for (Lever lever : d.levers.values()) {
			if (lever.ready() && lever.where.place().equals(s.place()) && s.near(lever.at(), 24.0)) {
				marks.add(mark(s, "lever", lever.at(), d.aimed == lever ? 1 : 0));
			}
		}

		for (EchoPoint point : d.echoes.values()) {
			if (s.has("skill.echo") && (!s.has("echo." + point.id) || point.again()) && s.on(point.where.place()) && s.near(point.where.at(), 40.0)) {
				marks.add(mark(s, "echo", point.where.at(), d.scene != null ? 1 : 0));
			}
		}

		for (Vec3 at : ledges(s, d)) {
			marks.add(mark(s, "ledge", at, 0));
		}

		tag.put("marks", marks);
		tag.putInt("aim", d.held != null ? d.held.actor.id : d.aimed instanceof Movable movable ? movable.actor.id : 0);
		tag.putBoolean("held", d.held != null);
		tag.putInt("leap", Math.max(0, d.leapAt - s.time()) > 0 ? 1 : 0);
		String now = tag.toString();

		if (!now.equals(d.told) || s.time() % 60 == 0) {
			d.told = now;
			s.cue("force", tag);
		}
	}

	private static CompoundTag mark(VoyageSession s, String kind, Vec3 at, int value) {
		CompoundTag tag = new CompoundTag();
		tag.putString("kind", kind);
		tag.putInt("value", value);
		VoyageSession.put(tag, s.world(at));
		return tag;
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		if (!action.equals("force")) {
			return false;
		}

		ForceData d = ForceData.of(s);

		switch (text) {
			case "push" -> push(s);
			case "pull" -> pull(s);
			case "release" -> letGo(s);
			case "leap" -> leap(s);
			case "lamp" -> d.lampSince = s.time();
			case "lamp.off" -> d.lampSince = -1;
			default -> {
			}
		}

		return true;
	}
}
