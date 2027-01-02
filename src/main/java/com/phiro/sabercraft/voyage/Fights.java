package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.fight.Battle;
import com.phiro.sabercraft.voyage.fight.Boss;
import com.phiro.sabercraft.voyage.fight.Crab;
import com.phiro.sabercraft.voyage.fight.FightData;
import com.phiro.sabercraft.voyage.fight.Focus;
import com.phiro.sabercraft.voyage.fight.Foe;
import com.phiro.sabercraft.voyage.fight.FoeKind;
import com.phiro.sabercraft.voyage.fight.Healing;
import com.phiro.sabercraft.voyage.fight.Jaw;
import com.phiro.sabercraft.voyage.fight.Probe;
import com.phiro.sabercraft.voyage.fight.Soldier;
import com.phiro.sabercraft.voyage.fight.Squad;
import com.phiro.sabercraft.voyage.fight.Strikes;
import com.phiro.sabercraft.voyage.fight.Thing;

/**
 * Phase 34: fighters and beasts: who sees whom, who strikes whom. Missions place them with
 * {@link #foe}, give them a round ({@link #patrol}) or a post ({@link #guard}), put them together
 * ({@link #group}: what one knows all know) and wait for {@link #cleared} (or the flag
 * {@code tmp.cleared.<group>}). What each kind can do and all numbers: {@link FoeKind}.
 *
 * <pre>
 * Fights.group(Fights.patrol(Fights.foe(s, "m4.a", "storm", Where.of("fort.yard1")), "fort.yard1", "fort.yard2"), "yard");
 * stage.until = s -> Fights.cleared(s, "yard");
 * </pre>
 */
public final class Fights implements Feature {
	public Fights() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, before, taken, blocked) -> {
			if (entity instanceof ServerPlayer player && !blocked && taken > 0.0F) {
				VoyageSession session = Voyage.session(player);

				if (session != null) {
					Battle.hurt(session, source, taken);
				}
			}
		});
	}

	/** The beasts among the kinds: they come out of the fog, whoever looks. */
	private static final Set<String> WILD = Set.of("fogjaw", "limecrab");

	// --- Placing them ------------------------------------------------------------------------------------------

	/**
	 * An enemy of a kind: {@code storm officer shock heavy scout elite thug gunman probe}, or a beast
	 * ({@code fogjaw limecrab}). It stands there on guard until told otherwise, in a group of its own.
	 */
	public static Actor foe(VoyageSession s, String key, String kind, Where where) {
		return foe(s, key, kind, "", where);
	}

	/** The same with another look ({@code docker:4}; empty: as the kind has it). */
	public static Actor foe(VoyageSession s, String key, String kind, String look, Where where) {
		FoeKind k = FoeKind.of(kind);
		boolean beast = WILD.contains(kind);
		Actor actor = s.cast(key, look.isEmpty() ? look(key, kind) : look, where);
		fit(actor, k, beast ? Actor.Side.WILD : Actor.Side.ENEMY);
		Foe foe = switch (kind) {
			case "probe" -> new Probe(actor, k);
			case "fogjaw" -> new Jaw(actor, k);
			case "limecrab" -> new Crab(actor, k);
			default -> new Soldier(actor, k);
		};
		join(s, foe, key);
		return actor;
	}

	private static void fit(Actor actor, FoeKind kind, Actor.Side side) {
		actor.health(kind.health()).side(side).hold(kind.held()).body(kind.radius(), kind.height());
		actor.attentive = false;
		actor.name = "";
	}

	private static void join(VoyageSession s, Foe foe, String group) {
		foe.actor.brain = foe;
		foe.squad = FightData.of(s).squad(group);
		foe.squad.men.add(foe);
		foe.squad.size++;
	}

	/** A beast of a kind ({@code fogjaw limecrab}). */
	public static Actor creature(VoyageSession s, String key, String kind, Where where) {
		return foe(s, key, kind, where);
	}

	/** A pack or a handful of one kind in one group round a point. */
	public static List<Actor> pack(VoyageSession s, String group, String kind, int count, Where where) {
		List<Actor> all = new ArrayList<>();

		for (int i = 0; i < count; i++) {
			Actor actor = foe(s, group + "." + i, kind, about(s, where, i, count));
			group(actor, group);
			all.add(actor);
		}

		return all;
	}

	/** Places round a point, on the ground. */
	private static Where about(VoyageSession s, Where where, int index, int count) {
		if (index == 0) {
			return where;
		}

		Ways ways = s.ways(where.place());
		Where seen = null;
		// (If the first of them begins out of the player's sight, so do the others.)
		boolean open = Battle.watched(s, where.at());

		for (int turn = 0; turn < 12; turn++) {
			double angle = (index + turn * 0.37) * Math.PI * 2.0 / Math.max(1, count - 1);
			double r = 1.6 + index % 2 * 0.9 + turn * 0.1;
			Vec3 at = where.at().add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r);
			double floor = ways.floor(at.x, at.y, at.z, 1.2);

			if (!Double.isNaN(floor)) {
				Where there = new Where(where.place(), new Vec3(at.x, floor, at.z), where.yaw());

				if (open || !Battle.watched(s, there.at())) {
					return there;
				}

				seen = seen == null ? there : seen;
			}
		}

		return seen == null ? where : seen;
	}

	/**
	 * Someone who fights on the player's side: a resident or whoever is about already by that key
	 * (else someone of the kind is made). They hold their place ({@link #post}) and shoot or strike
	 * at enemies who come; beaten they lie down (see {@link #then}).
	 */
	public static Actor ally(VoyageSession s, String key, String kind, Where where) {
		FoeKind k = FoeKind.of(kind);
		Actor actor = s.actor(key);

		if (actor == null) {
			actor = s.cast(key, k.look() + ":" + Math.floorMod(key.hashCode(), 997), where);
		}

		String name = actor.name;
		actor.rise();
		fit(actor, k, Actor.Side.FRIEND);
		actor.name = name;
		Foe foe = new Soldier(actor, k);
		foe.post(where.at(), where.yaw());
		join(s, foe, "friends");
		return actor;
	}

	/** A resident goes back to what they did before the fight. */
	public static void rest(VoyageSession s, Actor actor) {
		if (actor.brain instanceof Foe foe) {
			foe.squad.men.remove(foe);
			actor.brain = null;
		}

		actor.safe = true;
		actor.held = "";
		actor.act("");
		actor.side = Actor.Side.NEUTRAL;
		actor.health = actor.maxHealth;
		actor.pose = Actor.Pose.STAND;
		actor.state = 0;
	}

	/**
	 * A thing one can strike to pieces (a coupling, a rope, a chain): {@code health} points (a light
	 * stroke takes 5, a full one 10, a bolt sent back 10); then {@code then}, and it is down.
	 */
	public static Actor thing(VoyageSession s, String key, String look, Where where, float health, @Nullable Consumer<VoyageSession> then) {
		Actor actor = s.cast(key, look, where);
		actor.health(health);
		actor.attentive = false;
		actor.brain = new Thing(then);
		return actor;
	}

	private static @Nullable Foe brain(@Nullable Actor actor) {
		return actor != null && actor.brain instanceof Foe foe ? foe : null;
	}

	/** Walks round between these marks. */
	public static Actor patrol(Actor actor, String... marks) {
		List<Where> places = new ArrayList<>();

		for (String mark : marks) {
			places.add(Where.of(mark));
		}

		return patrol(actor, places);
	}

	public static Actor patrol(Actor actor, List<Where> places) {
		Foe foe = brain(actor);

		if (foe != null) {
			foe.patrol(places);
		}

		return actor;
	}

	/** Stays where it is, whatever it hears; in a fight too. */
	public static Actor guard(Actor actor) {
		Foe foe = brain(actor);

		if (foe != null) {
			foe.guard = true;
		}

		return actor;
	}

	/** Has its post there from now on (it goes there when all is calm). */
	public static Actor post(Actor actor, Where where) {
		Foe foe = brain(actor);

		if (foe != null) {
			foe.post(where.at(), where.yaw());
		}

		return actor;
	}

	/** Belongs to those: what one of them knows, all know; they are cleared together. */
	public static Actor group(Actor actor, String group) {
		Foe foe = brain(actor);

		if (foe != null) {
			Battle.regroup(foe, group);
		}

		return actor;
	}

	/** Goes for the player at once, wherever they are. */
	public static Actor attack(Actor actor) {
		Foe foe = brain(actor);

		if (foe != null) {
			foe.relentless = true;
		}

		return actor;
	}

	/** A fog creature goes for somebody else instead (null: the player again), until it is struck from near by or they are down. */
	public static Actor prey(Actor actor, @Nullable Actor prey) {
		if (actor.brain instanceof Jaw jaw) {
			jaw.prey(prey);
		}

		return actor;
	}

	/** Forgets the player (a truce). */
	public static Actor calm(Actor actor) {
		Foe foe = brain(actor);

		if (foe != null) {
			foe.calm();
			foe.squad.alarm = Squad.Alarm.CALM;
			foe.squad.last = null;
		}

		return actor;
	}

	/** How strong it is besides the difficulty: its health and how hard it hits (1: as its kind). */
	public static Actor tough(Actor actor, float health, float power) {
		actor.health(actor.maxHealth * health);
		Foe foe = brain(actor);

		if (foe != null) {
			foe.power = power;
		}

		return actor;
	}

	/** What happens when it is beaten. */
	public static Actor then(Actor actor, Consumer<VoyageSession> then) {
		Foe foe = brain(actor);

		if (foe != null) {
			foe.then = then;
		}

		return actor;
	}

	/**
	 * More of them come from these marks, one after another, straight for the player: {@code count}
	 * on Normal (from three on one fewer on Easy, one more on Hard). They belong to the group: it is
	 * cleared when they are beaten too.
	 */
	public static void wave(VoyageSession s, String group, String kind, int count, String... marks) {
		List<Where> places = new ArrayList<>();

		for (String mark : marks) {
			places.add(Where.of(mark));
		}

		wave(s, group, kind, count, places);
	}

	public static void wave(VoyageSession s, String group, String kind, int count, List<Where> places) {
		int all = count >= 3 ? count + s.difficulty().enemies : count;
		// From where the player does not look first.
		List<Where> order = new ArrayList<>(places);
		order.sort(java.util.Comparator.comparingInt(where -> Battle.watched(s, where.at()) ? 1 : 0));
		Squad squad = FightData.of(s).squad(group);
		squad.expect(all);
		s.unset("tmp.cleared." + group);

		for (int i = 0; i < all; i++) {
			int number = s.add("tmp.wave." + group, 1);
			Where where = order.get(i % order.size());
			int turn = i / order.size();
			// Beasts beside each other out of the fog; soldiers one after the other out of cover, this one first, else any other.
			List<Where> covers = new ArrayList<>(order);
			java.util.Collections.rotate(covers, -(i % order.size()));
			List<Where> from = WILD.contains(kind) ? List.of(about(s, where, turn, 6)) : covers;

			if (turn == 0) {
				come(s, group, number, kind, from, LURK);
			} else {
				s.after(turn * 14, () -> come(s, group, number, kind, from, LURK));
			}
		}
	}

	/** So long one of a wave waits (ticks) for the player to look away from where they begin. */
	private static final int LURK = 140;

	/** One of a wave begins: soldiers only where nobody looks just now, as long as that can be waited for. */
	private static void come(VoyageSession s, String group, int number, String kind, List<Where> covers, int patience) {
		String key = group + ".w" + number;
		Actor there = s.actor(key);

		Where where = covers.getFirst();

		if (there != null && !there.down()) {
			// (Already to be seen, see {@link #waiting}.)
			where = there.where();
		} else if (!WILD.contains(kind)) {
			// (Not right behind somebody's back either, if there is another place.)
			List<Where> free = covers.stream().filter(cover -> !taken(s, cover)).sorted(java.util.Comparator.comparingInt(cover -> cover.at().distanceTo(s.pos()) < 8.0 ? 1 : 0)).toList();
			Where hidden = free.stream().filter(cover -> s.room.unseen() || !Battle.watched(s, cover.at())).findFirst().orElse(null);

			if (hidden == null && patience > 0) {
				s.after(4, () -> come(s, group, number, kind, covers, patience - 4));
				return;
			}

			where = hidden != null ? hidden : !free.isEmpty() ? free.getFirst() : about(s, where, number, 6);
		}

		Actor actor = foe(s, key, kind, where);
		FightData.of(s).squad(group).expect(-1);
		attack(group(actor, group));

		if (there == null && WILD.contains(kind) && !s.room.unseen() && Battle.watched(s, where.at())) {
			outOfTheFog(s, actor);
		}
	}

	/** So far below the edge a beast is when it begins to come up, and so high it stands there. */
	private static final double DEEP = 2.7;
	private static final double HIGH = 1.1;

	/** A beast that would stand before the player's eyes all at once comes up over the nearest edge instead, out of the fog below it (if there is one). */
	private static void outOfTheFog(VoyageSession s, Actor actor) {
		Foe foe = brain(actor);
		Vec3 at = actor.pos();

		if (foe == null || !actor.place.equals(Where.PLANET) || s.fogHeight() < at.y - DEEP + HIGH) {
			return;
		}

		Ways ways = s.ways(actor.place);
		Vec3 corner = Vec3.atLowerCornerOf(s.origin(actor.place));

		for (double far = 1.0; far <= 8.0; far += 0.5) {
			for (int k = 0; k < 20; k++) {
				double dx = Math.cos(k * Math.PI / 10.0);
				double dz = Math.sin(k * Math.PI / 10.0);
				Vec3 low = at.add(dx * far, -DEEP, dz * far);

				if (low.add(0.0, DEEP, 0.0).distanceTo(s.pos()) < 3.0 || !s.level(actor.place).noCollision(new AABB(low.x - 0.35, low.y, low.z - 0.35, low.x + 0.35, at.y + 1.0, low.z + 0.35).move(corner))) {
					continue;
				}

				// (The edge is where there is ground again on the way back.)
				for (double back = far - 0.4; back > 0.0 && back > far - 1.6; back -= 0.2) {
					double floor = ways.ground(at.x + dx * back, at.y, at.z + dz * back, 0.6);

					if (!Double.isNaN(floor)) {
						Vec3 top = new Vec3(at.x + dx * (back - 0.3), floor, at.z + dz * (back - 0.3));
						actor.at(new Where(Where.PLANET, low, Where.look(low, top)));
						foe.body.up(top);
						s.sound("voyage.jaw_growl", low, 0.8F, 0.8F);
						s.effect("fogpuff", low.add(0.0, HIGH, 0.0), 1.2);
						return;
					}
				}
			}
		}
	}

	/** Whether somebody still stands where the next one is to begin. */
	private static boolean taken(VoyageSession s, Where where) {
		for (Actor other : s.actors()) {
			if (other.place.equals(where.place()) && !other.down() && other.pos().distanceToSqr(where.at()) < 0.8) {
				return true;
			}
		}

		return false;
	}

	/** Those of a wave who are to be seen in their places before it begins: they stand there and look on, until {@link #wave} is called for them. */
	public static void waiting(VoyageSession s, String group, String kind, int count, List<Where> places) {
		for (int i = 0; i < Math.min(count, places.size()); i++) {
			String key = group + ".w" + (i + 1);
			Actor actor = s.cast(key, look(key, kind), places.get(i));
			fit(actor, FoeKind.of(kind), Actor.Side.NEUTRAL);
			actor.talks = false;
			actor.safe = true;
		}
	}

	private static String look(String key, String kind) {
		return FoeKind.of(kind).look() + ":" + Math.floorMod(key.hashCode(), 997);
	}

	// --- What one asks of them --------------------------------------------------------------------------------------

	/** The nearest one that is after the player now, on its feet and in the same place, or null. */
	public static @Nullable Actor hunter(VoyageSession s) {
		Actor nearest = null;

		for (Actor actor : s.actors()) {
			if (actor.brain instanceof com.phiro.sabercraft.voyage.fight.Foe foe && !foe.friendly() && foe.awake() && !actor.down() && !actor.hidden && actor.place.equals(s.place())
					&& (nearest == null || actor.distance(s.pos()) < nearest.distance(s.pos()))) {
				nearest = actor;
			}
		}

		return nearest;
	}

	/** Whether everyone of the group is beaten (and there was someone, and nobody new of that name has come since). */
	public static boolean cleared(VoyageSession s, String group) {
		return s.has("tmp.cleared." + group) && alive(s, group) == 0;
	}

	public static int alive(VoyageSession s, String group) {
		Squad squad = FightData.of(s).squads.get(group);
		return squad == null ? 0 : squad.alive() + squad.expected();
	}

	/** How nearly the player is discovered (0..1; 1: they know). */
	public static float seen(VoyageSession s) {
		return Battle.seen(s);
	}

	/** Whether that group is after the player. */
	public static boolean alarm(VoyageSession s, String group) {
		Squad squad = FightData.of(s).squads.get(group);
		return squad != null && squad.alarm == Squad.Alarm.ALARM;
	}

	/** The group knows of the player from now on. */
	public static void raise(VoyageSession s, String group) {
		Squad squad = FightData.of(s).squads.get(group);

		if (squad != null) {
			squad.rouse(s, s.pos());
		}
	}

	/** Everyone within that distance is alarmed. */
	public static void alert(VoyageSession s, Vec3 at, double radius) {
		for (Squad squad : FightData.of(s).squads.values()) {
			for (Foe foe : squad.men) {
				if (!foe.actor.down() && foe.actor.side == Actor.Side.ENEMY && foe.actor.distance(at) < radius) {
					squad.rouse(s, s.pos());
					break;
				}
			}
		}
	}

	/** Something is heard that far: they go and look (a stone thrown, a crane, a crash). */
	public static void noise(VoyageSession s, Vec3 at, double radius) {
		FightData.of(s).noises.add(new FightData.Noise(at, radius, s.time()));
	}

	/** Good places to shoot from (marks): a yard's crates and corners. */
	public static void cover(VoyageSession s, String... marks) {
		List<Vec3> all = FightData.of(s).cover;

		for (String mark : marks) {
			all.add(Where.of(mark).at());
		}
	}

	public static List<Vec3> coverMarks(VoyageSession s, Vec3 at, double radius) {
		return Battle.cover(s, at, radius);
	}

	/** Nobody shoots or strikes for so long (a film just over, words between two waves). */
	public static void truce(VoyageSession s, int ticks) {
		FightData d = FightData.of(s);
		d.truceUntil = Math.max(d.truceUntil, s.time() + ticks);
	}

	/** Every enemy group forgets the player, and what they shot is gone. */
	public static void calmAll(VoyageSession s) {
		for (Squad squad : FightData.of(s).squads.values()) {
			for (Foe foe : squad.men) {
				calm(foe.actor);
			}
		}
	}

	/** Whoever has not discovered the player yet does not get further than wondering, for this tick. */
	public static void wonder(VoyageSession s) {
		for (Squad squad : FightData.of(s).squads.values()) {
			for (Foe foe : squad.men) {
				if (!foe.awake()) {
					foe.suspicion = Math.min(foe.suspicion, 0.5F);
				}
			}
		}
	}

	/** Whether two are enemies of each other. */
	public static boolean foes(Actor a, Actor b) {
		return a.side == Actor.Side.FRIEND && (b.side == Actor.Side.ENEMY || b.side == Actor.Side.WILD)
				|| b.side == Actor.Side.FRIEND && (a.side == Actor.Side.ENEMY || a.side == Actor.Side.WILD);
	}

	/** Whether someone fights at the player's side near by. */
	public static boolean crowded(VoyageSession s) {
		return FightData.of(s).friends;
	}

	// --- Hits ------------------------------------------------------------------------------------------------------------

	/**
	 * Something hits an actor: its brain says what is left of it (a guard, armour), the rest goes off
	 * its health; at none it falls. Returns what it took.
	 */
	public static float hit(VoyageSession s, Actor actor, Brain.Hit hit) {
		if (actor.safe || actor.down() || actor.hidden || s.actor(actor.key) != actor) {
			return 0.0F;
		}

		Brain brain = actor.brain;
		float damage = brain == null ? hit.damage() : brain.struck(s, actor, hit);

		if (damage <= 0.0F || s.actor(actor.key) != actor) {
			return 0.0F;
		}

		if (!(brain instanceof Boss) && (actor.side == Actor.Side.ENEMY || actor.side == Actor.Side.WILD)) {
			// (A great opponent has its own measure of it.)
			damage /= switch (s.difficulty()) {
				case EASY -> 0.8F;
				case NORMAL -> 1.0F;
				case HARD -> 1.15F;
			};
		}

		actor.health -= damage;

		if (actor.health <= 0.01F) {
			actor.health = 0.0F;

			if (brain == null) {
				s.fall(actor);
			} else {
				s.asQuest(actor.quest, () -> brain.fell(s, actor, hit));
			}
		} else if (brain == null) {
			actor.react(hit.heavy() ? 3 : 1, Where.look(actor.pos(), hit.from()), s.time());
		}

		return damage;
	}

	/** Shows the bar of a boss ({@code titleKey}: its name) until it is beaten or gone, with the music of its fight. */
	public static void boss(VoyageSession s, Actor actor, String titleKey) {
		FightData d = FightData.of(s);
		d.boss = actor.brain instanceof Boss boss ? boss : null;
		d.bossActor = actor;
		d.bossName = titleKey;
	}

	/** Only for {@code Jaw}: the rest of a pack has run; it counts as beaten. */
	public static void gone(VoyageSession s, Squad squad) {
		squad.clear(s);
	}

	public static Collection<Squad> squads(VoyageSession s) {
		return FightData.of(s).squads.values();
	}

	// --- Every tick --------------------------------------------------------------------------------------------------------

	@Override
	public void tick(VoyageSession s) {
		Battle.tick(s);
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		switch (action) {
			case "strike" -> Strikes.strike(s);
			case "focus" -> Focus.use(s);
			case "throw" -> Battle.throwBlade(s);
			case "heal" -> Healing.use(s);
			case "brace" -> Strikes.brace(s, text.equals("on"));
			case "slip" -> Strikes.slip(s);
			default -> {
				return false;
			}
		}

		return true;
	}
}
