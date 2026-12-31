package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.ability.SaberAbilities;
import com.phiro.sabercraft.story.StoryDifficulty;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: the base of every great opponent: someone one must learn to read. A kind of its own
 * lists its {@link Move moves} for each phase and says what they do beyond a plain blow
 * ({@link #active}); everything that makes a fight fair is here:
 *
 * <ul>
 * <li>every move is seen coming (its act {@code windup.<name>}, its sound, a small light; the ground
 * a heavy one hits is drawn) and leaves an <b>opening</b> afterwards, longer when it was parried at
 * the right moment or missed;</li>
 * <li>strokes at its raised guard only wear the guard down ({@link #poise}); hammering is answered;
 * into a wind-up they glance, a full one at the last moment is a clash;</li>
 * <li>it cannot be held down for ever, nor hit through a wall, nor played from a ledge or a corner:
 * whoever cannot be reached is leapt at;</li>
 * <li>its health stops at the end of each phase; then it breaks off (or a film runs) and the next
 * phase begins; at none it kneels, and what was to happen then happens.</li>
 * </ul>
 *
 * All times are its own ticks (half of them under the Focus) and scale with the difficulty. A new
 * fight is always a new object, so nothing is left over from the last.
 */
public abstract class Boss extends Foe {
	/** What it is doing. */
	public enum State {
		/** Not begun: it stands there, nothing hurts it. */
		WAIT,
		GUARD, WINDUP, ACTIVE,
		/** After a move of its own, or its guard broken, or stunned: strokes count in full. */
		OPEN,
		RECOIL, CLASH,
		/** Between two phases. */
		TURN,
		BEATEN
	}

	/**
	 * One of its moves.
	 *
	 * @param weight  how gladly it is chosen (1: as often as others)
	 * @param from    from how near, {@code to}: to how far (blocks to the player)
	 * @param pause   not again for so long (ticks)
	 * @param opening how long it stands open afterwards (ticks; 0: not at all)
	 * @param lock    so many ticks before it falls it does not turn any more
	 */
	public record Move(Blow blow, double weight, double from, double to, int pause, int opening, int lock) {
		public Move(Blow blow, double weight, double from, double to, int pause, int opening) {
			this(blow, weight, from, to, pause, opening, 4);
		}

		public String name() {
			return this.blow.name();
		}
	}

	private static final int HITS_PER_OPENING = 3;
	private static final int OPENING_LEAST = 12;
	private static final int WINDUP_LEAST = 9;
	/** So long after its end its bar and its piece stay (then what follows has begun). */
	private static final int AFTER = 40;
	private static final double WINDUP_TEMPO = 0.6;
	/** What comes back to the player between two phases (not on the hard way). */
	private static final float BREATH = 4.0F;

	/** As in the first chapter's duel, a little kinder: these fights are longer and their blows come in rows. */
	private static final SaberAbilities.StrictGuard[] STRICT = {
			new SaberAbilities.StrictGuard(0.2F, 30, 0.15F, 1.5F, 14, 18, 0.9F, 0.7F, 0.35F, 1.2F, 20),
			new SaberAbilities.StrictGuard(0.35F, 34, 0.2F, 1.7F, 18, 26, 0.8F, 0.6F, 0.4F, 1.35F, 26),
			new SaberAbilities.StrictGuard(0.4F, 36, 0.25F, 1.8F, 16, 26, 0.85F, 0.6F, 0.45F, 1.4F, 28)};

	// --- What a kind sets --------------------------------------------------------------------------------

	/** Where a phase ends (shares of the health, falling); one more phase than there are ends. */
	protected float[] ends = {};
	/** How long it waits between two moves (ticks). */
	protected int rest = 22;
	/** How far it likes to stand. */
	protected double stands = 3.4;
	/** How fast it is and how hard it hits in this phase (1: as its moves say). */
	protected float tempo = 1.0F;
	/** What a stroke takes in this phase (more where one has only bare hands). */
	protected float soft = 1.0F;
	/** Its music in this phase (empty: whatever the stage has). */
	protected String piece = "";
	/** So many strokes count in one opening. */
	protected int counts = HITS_PER_OPENING;

	private final Map<Integer, String> films = new HashMap<>();
	private final Map<Integer, Consumer<VoyageSession>> turns = new HashMap<>();
	private @Nullable Consumer<VoyageSession> beaten;

	// --- What goes on --------------------------------------------------------------------------------------

	protected State state = State.WAIT;
	/** Ticks in this state, and how many it lasts. */
	protected int t;
	protected int left;
	/** Its own ticks. */
	protected int clock;
	protected int phase = 1;
	protected @Nullable Move move;
	private boolean landed;
	private boolean over;
	/** The moves that follow at once. */
	protected final Deque<Move> chain = new ArrayDeque<>();
	private final Map<String, Integer> ready = new HashMap<>();
	private final Deque<String> last = new ArrayDeque<>();
	protected int pause = 20;
	/** How much its guard still stands (0..1). */
	protected float poise = 1.0F;
	private int parries;
	private int parriedAt = -1000;
	private int hits;
	private int firmUntil = -1000;
	private int stunnedAt = -1000;
	private int awareUntil = -1000;
	private int clashes;
	private int answerAt = -1;
	private float headLate;
	private float headBefore;
	private boolean due;
	private int waited;
	private int cannot;
	private int sideways = 1;
	protected double strayed;

	// A leap.
	private @Nullable Vec3 flyFrom;
	private @Nullable Vec3 flyTo;
	private int flyAge;
	private int flyLong;
	private double flyHigh;
	/** How fast the last one was, and when it ended. */
	private double flew;
	private int flewAt = -1000;

	private record Hazard(Vec3 at, double radius, Predicate<VoyageSession> live, int ticks) {
	}

	private final List<Hazard> hazards = new ArrayList<>();
	private int zappedAt = -1000;
	private @Nullable Vec3 middle;
	private double radius;
	private int trouble;

	protected Boss(VoyageSession s, Actor actor, FoeKind kind) {
		super(actor, kind);
		actor.brain = this;
		actor.side = Actor.Side.ENEMY;
		actor.attentive = false;
		actor.health(kind.health() * halfway(s.difficulty().bossHealth));
		actor.hold(kind.held()).body(kind.radius(), kind.height());
		this.squad = FightData.of(s).squad(actor.key);
		this.squad.men.add(this);
		this.squad.size++;
		actor.safe = true;
		this.headLate = actor.yaw;
		this.headBefore = actor.yaw;
	}

	// --- For the missions ----------------------------------------------------------------------------------

	/** Where the fight is: it never leaves the circle, and the player is held in it too. */
	public Boss arena(Vec3 middle, double radius) {
		this.middle = middle;
		this.radius = radius;
		this.body.middle = middle;
		this.body.bound = radius;
		return this;
	}

	/** The film before a phase (2, 3...); without one it only breaks off for a moment. */
	public Boss film(int phase, String film) {
		this.films.put(phase, film);
		return this;
	}

	/** What happens as a phase begins (after its film). */
	public Boss turn(int phase, Consumer<VoyageSession> then) {
		this.turns.put(phase, then);
		return this;
	}

	/** What happens when it is beaten: it kneels there, nothing hurts it any more. */
	public Boss beaten(Consumer<VoyageSession> then) {
		this.beaten = then;
		return this;
	}

	/**
	 * Something of the arena that stuns it when it gets there while {@code live} (a power coupling, a
	 * charged grid, a magnet): so long.
	 */
	public Boss hazard(Vec3 at, double radius, int ticks, Predicate<VoyageSession> live) {
		this.hazards.add(new Hazard(at, radius, live, ticks));
		return this;
	}

	/** The fight begins: the player rested, the guard fresh, the Focus full. */
	public void begin(VoyageSession s, String title) {
		this.actor.safe = false;
		this.state = State.GUARD;
		this.t = 0;
		this.pause = 26;
		this.actor.act("ready");
		this.squad.rouse(s, s.pos());
		FightData d = FightData.of(s);
		d.focus = Focus.most(s);
		d.truceUntil = s.time() + 20;
		SaberAbilities.freshForStory(s.player());
		Fights.boss(s, this.actor, title);
		this.enters(s, this.phase);

		if (this.phase > 1) {
			this.turns(s, this.phase);
		}
	}

	private void turns(VoyageSession s, int phase) {
		Consumer<VoyageSession> then = this.turns.get(phase);

		if (then != null) {
			s.asQuest(this.actor.quest, () -> then.accept(s));
		}
	}

	/** Begins with that phase (a stage in the middle of the fight): its health is what is left then, and what its {@link #turn} says happens too. */
	public Boss from(int phase) {
		this.phase = Math.clamp(phase, 1, this.ends.length + 1);

		if (this.phase > 1) {
			this.actor.health = this.actor.maxHealth * this.ends[this.phase - 2];
		}

		return this;
	}

	/** In one leap to there, for all to see: a step back before the first blow, instead of standing somewhere else suddenly. */
	public void leap(VoyageSession s, Vec3 to) {
		if (this.actor.distance(to) > 1.0) {
			s.sound("saber.dark.swing", this.actor.eye(), 0.7F, 0.6F);
			this.fly(to, 14, 1.5);
		}
	}

	public State state() {
		return this.state;
	}

	public int phase() {
		return this.phase;
	}

	/** Stands open for so long, whatever it did (something of the place hit it, a pillar sang): not again at once. */
	public boolean opens(VoyageSession s, int ticks) {
		if (this.state == State.WAIT || this.state == State.TURN || this.state == State.BEATEN || this.clock - this.stunnedAt < 60) {
			return false;
		}

		this.stunnedAt = this.clock + ticks;
		this.flyTo = null;
		this.open(s, ticks);
		this.actor.react(7, this.actor.yaw, s.time());
		FightData.of(s).count("stunned");
		return true;
	}

	/** Goes back to the beginning of the fight without anything left over ({@code VoyageSession.putBack} does so by itself). */
	public void halt() {
		this.state = State.WAIT;
		// (In the middle of a leap it comes down there, and does not go on with it later.)
		this.flyTo = null;
		this.actor.safe = true;
	}

	// --- For a kind -------------------------------------------------------------------------------------------

	/** Its moves in this phase. */
	protected abstract List<Move> moves(int phase);

	/** A phase begins: its music, its tempo, what it holds. */
	protected void enters(VoyageSession s, int phase) {
	}

	/** The combination a move opens, one of them by chance (they follow with their own wind-ups). */
	protected List<Move> follows(VoyageSession s, Move move) {
		return List.of();
	}

	/** How gladly it does that just now, besides its weight (1: as always). */
	protected double fancy(VoyageSession s, Move move, double distance) {
		return 1.0;
	}

	/** Every tick of a wind-up ({@code left}: until it falls). */
	protected void winding(VoyageSession s, Move move, int age, int left) {
	}

	/** Every tick of the move itself, from 1; returns whether it is over. By default one plain blow. */
	protected boolean active(VoyageSession s, Move move, int age) {
		if (age == 1) {
			this.land(s, move.blow());
		}

		return age >= 5;
	}

	/** The sound of its wind-up. */
	protected void warns(VoyageSession s, Move move) {
		s.sound("saber.dark.swing", this.actor.eye(), 0.8F, move.blow().is(Blow.BREAKS) ? 0.5F : 0.7F);
	}

	/** It stands open: a breath is heard. */
	protected void breath(VoyageSession s) {
	}

	/** It cannot get to the player: by default it leaps there. */
	protected void reachOut(VoyageSession s) {
		Vec3 to = this.near(s, s.pos(), 1.6);

		if (to != null) {
			this.fly(to, 16, 2.6);
			s.sound("saber.dark.swing", this.actor.eye(), 0.9F, 0.55F);
		}
	}

	@Override
	protected double weight() {
		return 2.0;
	}

	/** (Its arena is small; where no way leads it leaps.) */
	@Override
	protected int effort() {
		return 700;
	}

	@Override
	protected void think(VoyageSession s) {
	}

	@Override
	public boolean unaware() {
		return false;
	}

	@Override
	public boolean awake() {
		return this.state != State.WAIT && this.state != State.BEATEN;
	}

	/** Its piece, from the first look to what follows its end: nothing else begins in between. */
	public String music() {
		return this.awake() || this.state == State.BEATEN && this.t < AFTER ? this.piece : "";
	}

	// --- For beasts and machines (a fencer has no need of these) -----------------------------------------------

	/** Every tick of the fight, before anything else. */
	protected void lives(VoyageSession s) {
	}

	/** Whether it comes nearer while it winds up. */
	protected boolean closes(Move move) {
		return true;
	}

	/** Whether it can get to the player from where it is ({@code usual}: as one who walks). */
	protected boolean reaches(VoyageSession s, double distance, boolean usual) {
		return usual;
	}

	/** Between two moves; returns whether it has seen to itself where it goes. */
	protected boolean roams(VoyageSession s, double distance) {
		return false;
	}

	/** What counts of a stroke when it does not stand open (0: none, it glances off). */
	protected float share(VoyageSession s, Hit hit, float from, boolean behind) {
		return switch (this.state) {
			case WINDUP, ACTIVE -> behind ? 0.6F : hit.heavy() ? 0.25F : 0.0F;
			default -> behind ? 0.7F : 0.0F;
		};
	}

	/** A moment of its breaking off between two phases ({@code age} from 1); returns whether the next one may begin. */
	protected boolean between(VoyageSession s, int age) {
		if (age == 14) {
			double off = this.actor.distance(s.pos());

			if (off < 7.0) {
				Blow.shove(s, this.actor.pos(), 1.0 - off * 0.08, 0.32);
			}

			Fx.draw(s, "ring", this.actor.pos().add(0.0, 0.1, 0.0), this.actor.pos(), 6.0, 12, 0xF0DCC0);
			s.sound("saber.push", this.actor.eye(), 1.2F, 0.7F);
			s.shake(0.9, 14);
			this.actor.act("cast");
		} else if (age == 24 && this.middle != null && this.actor.distance(this.middle) > 4.0) {
			this.fly(this.middle, 16, 2.4);
		}

		return age >= 46;
	}

	/** How it is when it is beaten. */
	protected void yields(VoyageSession s) {
		this.actor.act("beaten");
		this.actor.pose = Actor.Pose.KNEEL;
	}

	/** The middle of the arena (else where it began). */
	protected Vec3 middle() {
		return this.middle != null ? this.middle : this.home;
	}

	protected double wide() {
		return this.radius > 0.0 ? this.radius : 14.0;
	}

	// --- Every tick ----------------------------------------------------------------------------------------------

	@Override
	public final void tick(VoyageSession s, Actor a) {
		long from = System.nanoTime();
		this.now = s.time();
		this.age++;
		this.wantX = 0.0;
		this.wantZ = 0.0;
		this.faced = false;
		FightData d = FightData.of(s);

		if (this.state == State.WAIT || this.state == State.BEATEN) {
			this.quiet(s);
			return;
		}

		if (d.focusTicks > 0 && this.now % 2 == 0 && this.state != State.TURN) {
			a.driven = a.moved * 0.5F;
			return;
		}

		this.clock++;
		this.t++;
		s.threat(80);
		this.squad.rouse(s, s.pos());

		if (!s.has("tmp.fists")) {
			SaberAbilities.strictGuard(s.player(), STRICT[Math.min(STRICT.length - 1, s.difficulty().ordinal())]);
		}

		// Where it looked two ticks ago: what the player saw when they struck.
		this.headLate = this.headBefore;
		this.headBefore = a.headYaw;
		this.hold(s);
		this.lives(s);

		if (this.due && this.state != State.TURN) {
			this.breaksOff(s);
		}

		if (this.flyTo != null) {
			this.flies(s);
			d.nanos += System.nanoTime() - from;
			return;
		}

		if (this.state != State.OPEN) {
			this.zapped(s);
		}

		switch (this.state) {
			case GUARD -> this.guards(s);
			case WINDUP -> this.winds(s);
			case ACTIVE -> this.acts(s);
			case OPEN -> {
				if (this.t >= this.left) {
					this.recoil(s, false);
				}
			}
			case RECOIL -> {
				this.face(s.eye(), 10.0F);

				if (this.t >= 11) {
					this.toGuard(s, this.rest / 2);
				}
			}
			case CLASH -> {
				if (this.t >= 13) {
					this.toGuard(s, 6);

					if (this.clashes >= 2) {
						this.clashes = 0;
						this.answerAt = this.clock + 2;
					}
				}
			}
			case TURN -> this.turning(s);
			default -> {
			}
		}

		this.keepApart(s);

		if (this.body.tick(s, a, this.wantX, this.wantZ) || a.y < this.lowest()) {
			// It never falls out of its own fight.
			Vec3 back = this.middle != null ? this.middle : this.home;
			this.body.rest();
			this.body.ground = true;
			this.fly(back, 18, 3.0);
		}

		d.nanos += System.nanoTime() - from;
	}

	private double lowest() {
		return (this.middle != null ? this.middle.y : this.home.y) - 9.0;
	}

	/** Before and after the fight. */
	private void quiet(VoyageSession s) {
		if (this.state == State.BEATEN) {
			this.t++;

			if (this.t == 34 && this.beaten != null) {
				Consumer<VoyageSession> then = this.beaten;
				this.beaten = null;
				s.asQuest(this.actor.quest, () -> then.accept(s));
			}
		}

		this.body.tick(s, this.actor, 0.0, 0.0);
	}

	/** The player stays in the arena; whoever got out comes back in. */
	private void hold(VoyageSession s) {
		Vec3 middle = this.middle;

		if (middle == null || this.radius <= 0.0 || this.state == State.TURN) {
			return;
		}

		Vec3 me = s.pos();
		double off = Math.hypot(me.x - middle.x, me.z - middle.z);
		this.strayed = off - this.radius;

		if (off > this.radius + 1.2 && this.clock % 3 == 0) {
			ServerPlayer player = s.player();
			double strength = Math.min(0.6, 0.18 + (off - this.radius) * 0.06);
			player.push((middle.x - me.x) / off * strength, 0.03, (middle.z - me.z) / off * strength);
			player.hurtMarked = true;
		}
	}

	private void zapped(VoyageSession s) {
		if (this.clock - this.zappedAt < 140) {
			return;
		}

		for (Hazard hazard : this.hazards) {
			if (this.actor.pos().distanceTo(hazard.at) < hazard.radius && hazard.live.test(s)) {
				this.zappedAt = this.clock + hazard.ticks;
				this.stunnedAt = -1000;

				if (this.opens(s, hazard.ticks)) {
					s.effect("electric", this.actor.eye(), 1.6);
					s.sound("story.reactor_arc", this.actor.eye(), 1.0F, 1.0F);
					FightData.of(s).count("zapped");
				}

				return;
			}
		}
	}

	// --- On guard -----------------------------------------------------------------------------------------------------

	protected void toGuard(VoyageSession s, int pause) {
		this.cancelMove();
		this.state = State.GUARD;
		this.t = 0;
		this.pause = this.scaled(s, pause);
		this.actor.act("ready");
	}

	/** Its times on this difficulty and in this phase. */
	protected int scaled(VoyageSession s, int ticks) {
		return Math.max(1, Math.round(ticks / (s.difficulty().bossTempo * this.tempo)));
	}

	private void guards(VoyageSession s) {
		Actor a = this.actor;
		Vec3 me = s.pos();
		double distance = Math.hypot(me.x - a.x, me.z - a.z);
		this.poise = Math.min(1.0F, this.poise + 0.0028F);
		this.face(s.eye(), this.clock < this.awareUntil ? 26.0F : 13.0F);
		boolean level = Math.abs(me.y - a.y) < 1.9;

		if (a.act.equals("block") && this.clock - this.parriedAt > 9) {
			a.act("ready");
		}

		if ((this.clock & 3) == 0) {
			this.sees = Senses.sees(s, a.eye());
			boolean canGo = this.reaches(s, distance, level && (distance < 3.5 || this.body.ground && s.ways(a.place).straight(a.pos(), me)) && this.sees);
			this.cannot = canGo ? Math.max(0, this.cannot - 12) : this.cannot + 4;
		}

		if (this.answerAt >= 0 && this.clock >= this.answerAt) {
			this.answerAt = -1;
			Move answer = this.quickest(distance);

			if (answer != null) {
				this.chain.clear();
				this.wind(s, answer, 0.8);
				return;
			}
		}

		if (this.cannot > 56) {
			this.cannot = 0;

			if (++this.trouble > 5) {
				// Really out of reach for long: it takes a rest and gets its breath back.
				a.health = Math.min(this.roof(), a.health + a.maxHealth * 0.01F);
			}

			this.reachOut(s);
			return;
		}

		if (this.sees && level) {
			this.trouble = 0;
		}

		if (this.pause > 0) {
			this.pause--;

			if (!this.roams(s, distance)) {
				this.paces(s, distance);
			}

			return;
		}

		Move chosen = this.sees && this.now >= FightData.of(s).truceUntil ? this.choose(s, distance) : null;

		if (chosen != null) {
			this.chain.clear();
			this.wind(s, chosen, 1.0);
			this.chain.addAll(this.follows(s, chosen));
		} else if (!this.roams(s, distance)) {
			this.go(s, me, this.kind.run() * this.tempo, 1.3);
		}
	}

	/** The most health it may have in this phase. */
	private float roof() {
		return this.actor.maxHealth * (this.phase >= 2 ? this.ends[this.phase - 2] : 1.0F);
	}

	/** Round the player, not quite still, now nearer, now further. */
	private void paces(VoyageSession s, double distance) {
		Actor a = this.actor;

		if (this.body.blocked || this.clock % 74 == 0 && s.random.nextInt(2) == 0) {
			this.sideways = -this.sideways;
		}

		Vec3 me = s.pos();
		double dx = (a.x - me.x) / Math.max(0.2, distance);
		double dz = (a.z - me.z) / Math.max(0.2, distance);
		double wanted = this.stands + (this.pause < 8 ? -0.8 : Math.sin(this.clock * 0.07) * 0.5);
		double out = Mth.clamp((wanted - distance) * 0.9, -1.4, 1.2);

		if (distance > this.stands + 3.0) {
			this.go(s, me, this.kind.run() * 0.85 * this.tempo, wanted);
		} else {
			this.step(s, a.pos().add(dx * out * 2.0 - dz * this.sideways, 0.0, dz * out * 2.0 + dx * this.sideways), this.kind.walk() * (Math.abs(out) > 0.8 ? 1.9 : 1.25));
		}
	}

	/** One of its moves that fits, by weight, not the same again and again; one long due first. */
	protected @Nullable Move choose(VoyageSession s, double distance) {
		List<Move> fits = new ArrayList<>();
		List<Double> weights = new ArrayList<>();
		double sum = 0.0;

		for (Move move : this.moves(this.phase)) {
			if (distance < move.from || distance > move.to || this.ready.getOrDefault(move.name(), 0) > this.clock) {
				continue;
			}

			double weight = move.weight * this.fancy(s, move, distance);
			int ago = 0;

			for (String name : this.last) {
				if (name.equals(move.name())) {
					weight *= ago == 0 ? 0.25 : ago == 1 ? 0.55 : 0.85;
					break;
				}

				ago++;
			}

			if (this.clock - this.ready.getOrDefault(move.name(), 0) > 420 && this.clock > 420) {
				weight *= 2.5;
			}

			if (weight > 0.0) {
				fits.add(move);
				weights.add(weight);
				sum += weight;
			}
		}

		double roll = s.random.nextDouble() * sum;

		for (int i = 0; i < fits.size(); i++) {
			roll -= weights.get(i);

			if (roll <= 0.0) {
				return fits.get(i);
			}
		}

		return fits.isEmpty() ? null : fits.getLast();
	}

	private @Nullable Move quickest(double distance) {
		Move best = null;

		for (Move move : this.moves(this.phase)) {
			if (move.blow.reach() >= distance - 0.3 && !move.blow.is(Blow.BREAKS) && move.from <= distance && (best == null || move.blow.windup() < best.blow.windup())) {
				best = move;
			}
		}

		return best;
	}

	// --- A move ----------------------------------------------------------------------------------------------------------

	/** Begins a move; {@code share}: of its usual wind-up (never less than one can answer). */
	protected void wind(VoyageSession s, Move move, double share) {
		Actor a = this.actor;
		this.move = move;
		this.state = State.WINDUP;
		this.t = 0;
		this.landed = false;
		this.over = false;
		// (What is seen coming grows shorter more slowly than the pauses do.)
		double faster = 1.0 + (s.difficulty().bossTempo * this.tempo - 1.0) * WINDUP_TEMPO;
		this.blowLength = Math.max(WINDUP_LEAST, (int) Math.round(move.blow.windup() * share / faster));
		this.ready.put(move.name(), this.clock + move.pause);
		this.last.addFirst(move.name());

		while (this.last.size() > 3) {
			this.last.removeLast();
		}

		a.act("windup." + move.name());
		a.actSince = -1;
		a.progress = 0.0F;
		a.state = a.state & ~(WARNED | BREAKS) | WARNED | (move.blow.is(Blow.BREAKS) ? BREAKS : 0);
		this.warns(s, move);
		FightData.of(s).count("move." + move.name());
	}

	private void winds(VoyageSession s) {
		Move move = this.move;

		if (move == null) {
			this.toGuard(s, 4);
			return;
		}

		Actor a = this.actor;
		int left = this.blowLength - this.t;
		a.progress = Math.min(1.0F, (float) this.t / this.blowLength);

		if (left > move.lock) {
			this.face(s.eye(), left > this.blowLength / 2 ? 14.0F : 6.0F);
			double off = Math.hypot(s.pos().x - a.x, s.pos().z - a.z);

			if (off > move.blow.reach() * 0.72 && off < move.blow.reach() + 3.0 && !move.blow.is(Blow.LOW) && this.closes(move)) {
				this.step(s, s.pos(), this.kind.run() * 0.62 * this.tempo);
			}
		}

		this.winding(s, move, this.t, left);

		if (this.state == State.WINDUP && left <= 0) {
			this.state = State.ACTIVE;
			this.t = 0;
			a.act("strike." + move.name());
			a.progress = 1.0F;
			a.state &= ~(WARNED | BREAKS);
		}
	}

	private void acts(VoyageSession s) {
		Move move = this.move;

		if (move == null || this.active(s, move, this.t)) {
			if (this.state != State.ACTIVE) {
				return;
			}

			Move next = this.chain.poll();

			if (next != null) {
				this.wind(s, next, 1.0);
			} else if (move != null && move.opening > 0) {
				this.open(s, move.opening + (this.over ? 8 : 0));
			} else {
				this.toGuard(s, this.rest);
			}
		}
	}

	/** Its blow falls now. */
	protected Blow.Outcome land(VoyageSession s, Blow blow) {
		s.sound(this.swish(), this.actor.eye(), 1.0F, 0.82F + s.random.nextFloat() * 0.12F);
		Blow.Outcome outcome = blow.land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);
		this.came(s, blow, outcome);
		return outcome;
	}

	/** How a blow of its sounds in the air. */
	protected String swish() {
		return "saber.swing";
	}

	/** What became of a blow of its. */
	protected void came(VoyageSession s, Blow blow, Blow.Outcome outcome) {
		switch (outcome) {
			case PERFECT -> {
				this.chain.clear();
				this.poise = Math.max(0.0F, this.poise - 0.34F);
				this.actor.react(6, this.actor.yaw + 180.0F, this.now);
				this.open(s, 30);
			}
			case BLOCKED, STRAINED -> this.actor.react(6, this.actor.yaw + 180.0F, this.now);
			case HURT, BROKEN -> {
				// Enough: it steps back and lets the player breathe.
				this.landed = true;
				this.chain.clear();
				this.recoil(s, true);
			}
			case DODGED, MISSED, BESIDE -> this.over = this.chain.isEmpty();
			default -> {
			}
		}
	}

	private void cancelMove() {
		this.move = null;
		this.chain.clear();
		this.actor.progress = 0.0F;
		this.actor.state &= ~(WARNED | BREAKS);
	}

	/** These fights have more phases than the first chapter's: the difficulty counts a little more than half for how long they are. */
	private static float halfway(float share) {
		return 1.0F + (share - 1.0F) * 0.6F;
	}

	/** Stands open. */
	protected void open(VoyageSession s, int ticks) {
		this.cancelMove();
		this.state = State.OPEN;
		this.t = 0;
		this.hits = 0;
		this.left = Math.max(OPENING_LEAST, Math.round(ticks * halfway(s.difficulty().bossOpening)));
		this.actor.act("stagger");
	}

	/** Steps back out of reach. */
	protected void recoil(VoyageSession s, boolean mercy) {
		this.cancelMove();
		this.state = State.RECOIL;
		this.t = mercy ? -4 : 0;
		this.poise = Math.max(this.poise, 0.5F);
		this.firmUntil = this.clock + 45;
		this.actor.act("ready");
		this.body.push(this.actor, s.pos(), 0.34, 0.0);
	}

	@Override
	public @Nullable Blow blow() {
		return this.state == State.WINDUP && this.move != null ? this.move.blow : null;
	}

	@Override
	public boolean falling(int ticks) {
		return this.state == State.WINDUP && this.blowLength - this.t <= ticks;
	}

	@Override
	public boolean isStunned() {
		return this.state == State.OPEN;
	}

	@Override
	void clash(VoyageSession s) {
		this.cancelMove();
		this.state = State.CLASH;
		this.t = 0;
		this.clashes++;
		this.poise = Math.max(0.0F, this.poise - 0.2F);
		this.actor.act("stagger");
		this.actor.react(2, Body.yaw(s.pos().x - this.actor.x, s.pos().z - this.actor.z), s.time());
		this.body.push(this.actor, s.pos(), 0.3, 0.0);

		if (this.poise <= 0.0F) {
			this.guardBreaks(s);
		}
	}

	// --- Being struck ------------------------------------------------------------------------------------------------------

	private float floor() {
		return this.phase <= this.ends.length ? this.actor.maxHealth * this.ends[this.phase - 1] : 0.0F;
	}

	@Override
	public float struck(VoyageSession s, Actor a, Hit hit) {
		if (this.state == State.WAIT || this.state == State.TURN || this.state == State.BEATEN || this.due || a.hidden || hit.kind() == Kind.FALL) {
			return 0.0F;
		}

		float from = Body.yaw(hit.from().x - a.x, hit.from().z - a.z);
		boolean behind = Math.abs(Mth.wrapDegrees(from - this.headLate)) > 100.0F && this.clock >= this.awareUntil;
		float share = switch (this.state) {
			case OPEN -> {
				if (++this.hits >= this.counts) {
					this.left = Math.min(this.left, this.t + 6);
				}

				yield 1.0F;
			}
			default -> this.share(s, hit, from, behind);
		};

		if (behind && this.state != State.OPEN) {
			// Once; then it whirls round.
			this.awareUntil = this.clock + 60;

			if (this.state == State.GUARD) {
				this.answerAt = this.clock + 4;
			}
		}

		if (share <= 0.0F) {
			this.turned(s, hit, from);
			return 0.0F;
		}

		float damage = hit.damage() * share * this.soft;
		a.react(hit.heavy() ? 3 : 1, from, s.time());

		if (this.state == State.OPEN) {
			this.body.push(a, hit.from(), hit.heavy() ? 0.12 : 0.05, 0.0);
		}

		float floor = this.floor();

		if (a.health - damage <= floor + 0.05F) {
			this.due = true;
			damage = Math.max(0.0F, a.health - floor - 0.05F);

			if (damage <= 0.0F) {
				Fx.send(s, "hit_heavy", a.eye(), a.id);
			}
		}

		return damage;
	}

	/** Its guard turned a stroke aside (or it glanced off a wind-up). */
	protected void turned(VoyageSession s, Hit hit, float from) {
		Actor a = this.actor;
		Vec3 at = a.pos().add(0.0, 1.2 * a.scale, 0.0).add(Body.look(from).scale(a.radius * a.scale + 0.25));
		Fx.send(s, "parried", at, a.id);

		if (this.state != State.GUARD && this.state != State.RECOIL) {
			return;
		}

		a.react(6, from, s.time());
		a.act("block");
		this.poise = Math.max(0.0F, this.poise - (hit.kind() == Kind.THROWN ? 0.16F : hit.heavy() ? 0.2F : 0.06F));
		this.parries = this.clock - this.parriedAt < 34 ? this.parries + (hit.heavy() ? 2 : 1) : 1;
		this.parriedAt = this.clock;

		if (this.poise <= 0.0F) {
			this.guardBreaks(s);
		} else if (this.parries >= 4 && (hit.kind() == Kind.SABER || hit.kind() == Kind.FIST)) {
			this.parries = 0;
			this.answerAt = this.clock + 3;
		}
	}

	protected void guardBreaks(VoyageSession s) {
		this.poise = 1.0F;
		this.open(s, 26);
		this.actor.react(3, Body.yaw(s.pos().x - this.actor.x, s.pos().z - this.actor.z), s.time());
		Fx.send(s, "shield_break", this.actor.eye(), 0);
		FightData.of(s).count("guard");
	}

	@Override
	public void stun(VoyageSession s, int ticks) {
		if (this.clock >= this.firmUntil) {
			this.opens(s, Math.min(30, ticks));
		}
	}

	@Override
	public boolean force(VoyageSession s, Actor a, boolean push, float strength) {
		if (this.state == State.WAIT || this.state == State.TURN || this.state == State.BEATEN || a.hidden) {
			return false;
		}

		// It stands against it; into a wind-up it costs a step, on guard some of the guard.
		a.react(2, Body.yaw(s.pos().x - a.x, s.pos().z - a.z), s.time());

		if (push && this.state != State.ACTIVE) {
			this.body.push(a, s.pos(), 0.3 + 0.2 * strength, 0.0);
		}

		if (this.clock - this.stunnedAt > 50 && (this.state == State.GUARD || this.state == State.RECOIL)) {
			this.stunnedAt = this.clock;
			this.poise = Math.max(0.0F, this.poise - 0.22F - 0.12F * strength);

			if (this.poise <= 0.0F) {
				this.guardBreaks(s);
			}
		}

		return true;
	}

	@Override
	public void dazzle(VoyageSession s, int ticks) {
		this.opens(s, 22);
	}

	@Override
	public void fell(VoyageSession s, Actor a, Hit hit) {
		// (Its health never goes to none by itself; whoever takes it away means that it is over.)
		a.health = 1.0F;
		this.due = true;
	}

	// --- From one phase to the next --------------------------------------------------------------------------------------------

	private void breaksOff(VoyageSession s) {
		this.flyTo = null;
		this.actor.hidden = false;
		this.cancelMove();
		this.answerAt = -1;
		this.t = 0;
		this.waited = 0;

		if (this.phase > this.ends.length) {
			this.due = false;
			this.state = State.BEATEN;
			this.actor.safe = true;
			this.actor.health = Math.min(this.actor.health, 0.5F);
			this.yields(s);
			this.actor.react(3, Body.yaw(s.pos().x - this.actor.x, s.pos().z - this.actor.z), s.time());
			s.set("tmp.beaten." + this.actor.key);
			SaberAbilities.strictGuard(s.player(), null);
			SaberAbilities.interrupt(s.player());
			s.sound("story.clash_big", this.actor.eye(), 1.0F, 0.6F);
			FightData d = FightData.of(s);
			d.count("beaten");
			d.truceUntil = s.time() + 100;
			this.squad.clear(s);
			// (It is over: nobody is hunted any more, and no piece for a hunt begins.)
			s.threatOff();
			return;
		}

		this.state = State.TURN;
		this.actor.act("stagger");
		this.actor.react(3, Body.yaw(s.pos().x - this.actor.x, s.pos().z - this.actor.z), s.time());
	}

	/** Between two phases: with a film once the player stands, else he throws them back and goes to the middle. */
	private void turning(VoyageSession s) {
		String film = this.films.get(this.phase + 1);
		ServerPlayer player = s.player();

		if (film != null) {
			this.waited++;

			if (this.t >= 12 && (player.onGround() && !SaberAbilities.evading(player) || this.waited > 50)) {
				SaberAbilities.interrupt(player);
				this.due = false;
				this.phase++;
				this.state = State.WAIT;
				this.actor.safe = true;
				int phase = this.phase;
				s.film(film, session -> {
					this.actor.safe = false;
					this.actor.hidden = false;
					this.actor.pose = Actor.Pose.STAND;
					this.next(session, phase);
				});
			}

			return;
		}

		if (this.between(s, this.t)) {
			this.due = false;
			this.phase++;
			this.next(s, this.phase);
		}
	}

	private void next(VoyageSession s, int phase) {
		this.poise = 1.0F;
		this.cannot = 0;
		this.ready.clear();
		this.last.clear();
		this.clashes = 0;
		this.parries = 0;
		this.awareUntil = -1000;
		this.stunnedAt = -1000;
		this.toGuard(s, 22);
		FightData.of(s).truceUntil = s.time() + 16;
		FightData.of(s).count("phase." + phase);

		if (s.difficulty() != StoryDifficulty.HARD) {
			// A breath between two phases.
			s.player().heal(BREATH);
		}

		this.enters(s, phase);
		this.turns(s, phase);
	}

	/** Further than this (blocks) no move of its takes it in one tick: what the tests hold it to. */
	public double fastest() {
		if (this.flyTo != null && this.flyFrom != null) {
			return Math.max(1.3, 0.4 + (this.flyFrom.distanceTo(this.flyTo) + 4.0 * this.flyHigh) / this.flyLong);
		}

		// (A leap that has just come down.)
		return this.clock - this.flewAt < 3 ? Math.max(1.3, this.flew) : 1.3;
	}

	// --- Leaps -------------------------------------------------------------------------------------------------------------------

	/** Leaps there in so many ticks, so high; then {@link #lands}. */
	protected void fly(Vec3 to, int ticks, double height) {
		Vec3 goal = to;

		if (this.middle != null && this.radius > 0.0) {
			double off = Math.hypot(to.x - this.middle.x, to.z - this.middle.z);

			if (off > this.radius) {
				goal = new Vec3(this.middle.x + (to.x - this.middle.x) / off * this.radius, to.y, this.middle.z + (to.z - this.middle.z) / off * this.radius);
			}
		}

		this.flyFrom = this.actor.pos();
		this.flyTo = goal;
		this.flyAge = 0;
		this.flyLong = Math.max(1, ticks);
		this.flyHigh = height;
		this.body.rest();
		this.actor.act("leap");
	}

	protected boolean flying() {
		return this.flyTo != null;
	}

	private void flies(VoyageSession s) {
		Actor a = this.actor;
		Vec3 from = this.flyFrom;
		Vec3 to = this.flyTo;

		if (from == null || to == null) {
			return;
		}

		double t = ++this.flyAge / (double) this.flyLong;
		a.x = Mth.lerp(t, from.x, to.x);
		a.z = Mth.lerp(t, from.z, to.z);
		a.y = Mth.lerp(t, from.y, to.y) + 4.0 * this.flyHigh * t * (1.0 - t);
		this.face(s.eye(), 8.0F);

		if (this.flyAge >= this.flyLong) {
			this.flew = this.fastest();
			this.flewAt = this.clock;
			this.flyTo = null;
			a.x = to.x;
			a.y = to.y;
			a.z = to.z;
			this.body.rest();
			this.body.ground = true;
			a.act("land");
			this.touches(s);
		}
	}

	/** It comes down after a leap. */
	protected void touches(VoyageSession s) {
		s.effect("dust", this.actor.pos(), 1.0);
		s.shake(0.4, 6);

		if (this.state == State.GUARD) {
			this.pause = this.scaled(s, 10);
		}
	}

	/** A place to stand beside a point, on its side of it; null: none. */
	protected @Nullable Vec3 near(VoyageSession s, Vec3 at, double distance) {
		var ways = s.ways(this.actor.place);
		double base = Math.atan2(this.actor.z - at.z, this.actor.x - at.x);

		for (int i = 0; i < 8; i++) {
			double angle = base + (i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * 0.8;
			double x = at.x + Math.cos(angle) * distance;
			double z = at.z + Math.sin(angle) * distance;
			double floor = ways.floor(x, at.y, z, 1.6);

			if (!Double.isNaN(floor)) {
				return new Vec3(x, floor, z);
			}
		}

		double floor = ways.floor(at.x, at.y, at.z, 2.5);
		return Double.isNaN(floor) ? null : new Vec3(at.x, floor, at.z);
	}

	// --- The screen ----------------------------------------------------------------------------------------------------------------

	void shown(CompoundTag tag) {
		ListTag marks = new ListTag();

		for (float end : this.ends) {
			marks.add(IntTag.valueOf(Math.round(end * 1000.0F)));
		}

		tag.put("marks", marks);
		tag.putInt("poise", this.state == State.OPEN ? 0 : Math.round(this.poise * 25.0F) * 4);

		if (this.state == State.BEATEN) {
			tag.putInt("health", 0);
		}
	}

	/** Whether the bar is to be shown (from the beginning until a moment after the end). */
	boolean barred() {
		return this.state != State.BEATEN || this.t < AFTER;
	}

	/** Whether the player stands behind the guard for long (moves against that are worth more). */
	protected boolean turtles(VoyageSession s) {
		return Blow.guardTicks(s) > 24;
	}

	protected static StoryDifficulty level(VoyageSession s) {
		return s.difficulty();
	}

	/** For the tests: what it does just now. */
	public String describe() {
		return this.state + " " + (this.move == null ? "" : this.move.name() + " ") + "phase " + this.phase + " poise " + Math.round(this.poise * 100.0F) + " t " + this.t;
	}
}
