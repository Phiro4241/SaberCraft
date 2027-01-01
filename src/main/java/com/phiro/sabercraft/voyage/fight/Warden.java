package com.phiro.sabercraft.voyage.fight;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Brain;
import com.phiro.sabercraft.voyage.Fights;
import com.phiro.sabercraft.voyage.VoyageSession;
import com.phiro.sabercraft.voyage.Where;

/**
 * Phase 34: the machine that keeps a round hall. It runs on a ring of rails under the ceiling
 * ({@link #rail}), out of reach, and comes down for what it does:
 *
 * <ul>
 * <li>two beams that sweep round it: a low one to jump over, a high one to duck under (or hold on
 * the guard). Then it hangs low and hot for a while: strokes count;</li>
 * <li>probes it throws: pushed or struck they fly back and stun it;</li>
 * <li>a leap down from the rail onto whoever stands under it, with a wave along the floor;</li>
 * <li>a beam out of its eye: it gathers light, its thin line follows the player, then it stands still for
 * a moment and burns along it. Its eye is hot afterwards and lies open;</li>
 * <li>from the second third a field that draws one to it, and a blow at its end.</li>
 * </ul>
 *
 * The rail hangs on {@link #anchor anchors} (two lie open at first, all from the second third):
 * cut one, and that quarter of the ring is lost to it and it falls low, dazed. In the last third (or
 * when the last anchor goes) it crashes to the floor, its cage comes down round both of them
 * ({@link #cage}), and it fights on its arms: near, fast, with everything it has.
 *
 * <pre>
 * Warden warden = new Warden(s, s.cast("warden", "warden", Where.of("dusk.warden.middle"))).rail(12, 8.5).cage(8);
 * for (int i = 1; i &lt;= 4; i++) warden.anchor(Where.of("dusk.anchor." + i), null);
 * warden.arena(Where.of("dusk.warden.middle").at(), 15).turn(3, x -&gt; x.showNow("dusk.warden.cage", true))
 *     .beaten(x -&gt; x.next()).begin(s, "who.warden");
 * </pre>
 */
public class Warden extends Boss {
	public static final FoeKind KIND = new FoeKind("warden", "warden", "", 330.0F, 1.2F, 2.6F, 2.0, 4.6, 60.0, null, 0.0, 7.0, List.of(), 20, 60.0F);
	/** Bits of {@link Actor#state}, as its figure knows them. */
	public static final int FLOOR = 1;
	public static final int MOOD = 2;
	public static final int BARE = 8;
	public static final int DAMAGE = 16;
	public static final int CAGED = 64;
	public static final int PULLS = 128;
	public static final int ARM = 1 << 8;
	/** Its beams turn to the left (else to the right). */
	public static final int LEFT = 1 << 14;
	/** On an anchor: it lies open, one can strike it. */
	public static final int EXPOSED = 1;

	/** How long its beams are, and how high they run. */
	private static final double BEAM = 15.0;
	/** How much larger it is drawn than it was built (see the client's). */
	private static final float SIZE = 1.2F;
	private static final double HIGH_UP = 5.6;
	private static final int BLUE = 0x9CD8FF;
	private static final int RED = 0xFF5A3C;

	private static final Move LOW = new Move(new Blow("low", 38, BEAM, 180.0, 5.5F, 0.0F, 0.5, 0, Blow.BREAKS), 1.2, 0.0, 26.0, 90, 48, 6);
	private static final Move HIGH = new Move(new Blow("high", 38, BEAM, 180.0, 6.0F, 0.28F, 0.6, 0), 1.0, 0.0, 26.0, 90, 48, 6);
	private static final Move THROW = new Move(new Blow("throw", 26, 1.0, 180.0, 5.0F, 0.22F, 0.8, 0), 1.2, 4.0, 40.0, 110, 0, 4);
	private static final Move DROP = new Move(new Blow("slam", 30, 3.0, 180.0, 9.0F, 0.0F, 1.0, 0, Blow.BREAKS), 1.1, 0.0, 12.0, 110, 40, 10);
	private static final Move PULL = new Move(new Blow("pull", 28, 3.0, 180.0, 8.5F, 0.0F, 1.2, 0, Blow.BREAKS), 1.2, 3.0, 20.0, 240, 46, 6);

	private static final Move STAB = new Move(new Blow("stab", 16, 2.7, 32.0, 5.0F, 0.2F, 0.5, 0), 1.3, 0.0, 4.6, 10, 26, 4);
	private static final Move JAB = new Move(new Blow("stab", 12, 2.7, 32.0, 4.0F, 0.18F, 0.4, 0), 0.0, 0.0, 6.0, 0, 28, 4);
	private static final Move SPIN = new Move(new Blow("spin", 24, 2.4, 180.0, 4.0F, 0.17F, 0.9, 0), 0.8, 0.0, 6.0, 170, 46, 0);
	private static final Move LEAP = new Move(new Blow("slam", 24, 2.8, 180.0, 8.5F, 0.0F, 1.0, 0, Blow.BREAKS), 1.2, 3.0, 16.0, 110, 42, 8);
	private static final Move SCYTHE = new Move(new Blow("low", 28, BEAM, 180.0, 5.5F, 0.0F, 0.5, 0, Blow.BREAKS), 0.9, 0.0, 16.0, 170, 40, 5);

	/** Out of its eye: so far it reaches, so near its line one is burnt, so long it burns. */
	private static final double GAZE_FAR = 24.0;
	private static final double GAZE_WIDE = 0.72;
	private static final int GAZE_BURNS = 15;
	private static final Move GAZE = new Move(new Blow("gaze", 48, GAZE_FAR, 180.0, 9.5F, 0.0F, 1.1, 0, Blow.BREAKS), 1.2, 2.0, 40.0, 190, 56, 13);

	private static final List<Move> FIRST = List.of(LOW, HIGH, THROW, DROP, GAZE);
	private static final List<Move> SECOND = List.of(LOW, HIGH, THROW, DROP, PULL, GAZE);
	private static final List<Move> LAST = List.of(STAB, SPIN, LEAP, SCYTHE, GAZE);

	private static final class Anchor {
		final Actor actor;
		final double angle;
		boolean cut;

		Anchor(Actor actor, double angle) {
			this.actor = actor;
			this.angle = angle;
		}
	}

	private record Holds(Where where, @Nullable Consumer<VoyageSession> then) {
	}

	private final List<Holds> holds = new ArrayList<>();
	private final List<Anchor> anchors = new ArrayList<>();
	private double rail = 12.0;
	private double ring = 8.5;
	private double cage = 8.0;
	private boolean fallen;
	/** Where on its ring it is (radians), where it goes, how high over the floor. */
	private double angle;
	private double goal;
	private double height = HIGH_UP;
	private double drop;
	private int moved;
	private int probes;
	// A sweep of its beams.
	private int turns = 1;
	private double swept;
	private double[] sides = {0.0, 0.0};
	private int hitAt = -1000;

	public Warden(VoyageSession s, Actor actor) {
		super(s, actor, KIND);
		this.ends = new float[] {0.66F, 0.33F};
		this.rest = 28;
		this.stands = 4.2;
		this.piece = "music.voyage_boss_warden";
		this.body.hops = false;
	}

	/** Its ring of rails: how high over the floor of the hall, how far from the middle. */
	public Warden rail(double height, double radius) {
		this.rail = height;
		this.ring = radius;
		return this;
	}

	/** How wide the cage is that comes down round them in the last third (the player is held in it). */
	public Warden cage(double radius) {
		this.cage = radius;
		return this;
	}

	/** One of the anchors the rail hangs on: it stands there and can be struck to pieces; {@code then} when it is. */
	public Warden anchor(Where where, @Nullable Consumer<VoyageSession> then) {
		this.holds.add(new Holds(where, then));
		return this;
	}

	/** How many anchors still hold. */
	public int anchors() {
		return (int) this.anchors.stream().filter(a -> !a.cut).count();
	}

	@Override
	public void begin(VoyageSession s, String title) {
		Actor a = this.actor;
		Vec3 middle = this.middle();
		this.fallen = this.phase >= 3;
		this.angle = Math.atan2(a.z - middle.z, a.x - middle.x);
		this.goal = this.angle;

		for (int i = 0; i < this.holds.size() && !this.fallen; i++) {
			Holds hold = this.holds.get(i);
			int index = i;
			Actor thing = Fights.thing(s, a.key + ".anchor." + (i + 1), "anchor", hold.where, 30.0F, x -> this.cut(x, index));
			thing.quest = a.quest;
			thing.safe = true;
			Vec3 at = hold.where.at();
			thing.yaw = Body.yaw(middle.x - at.x, middle.z - at.z);
			thing.headYaw = thing.yaw;
			double in = Math.max(0.0, Math.hypot(at.x - middle.x, at.z - middle.z) - this.ring);
			thing.hold(String.format(Locale.ROOT, "rail:%.2f:%.2f", middle.y + this.rail, in));
			this.anchors.add(new Anchor(thing, Math.atan2(at.z - middle.z, at.x - middle.x)));
		}

		if (!this.fallen) {
			this.body.held = true;
			a.hold(String.format(Locale.ROOT, "rail:%.2f", middle.y + this.rail));
			this.place(this.height);
		}

		super.begin(s, title);
	}

	@Override
	protected List<Move> moves(int phase) {
		return phase == 1 ? FIRST : phase == 2 ? SECOND : LAST;
	}

	@Override
	protected void enters(VoyageSession s, int phase) {
		Actor a = this.actor;
		this.tempo = phase == 1 ? 1.0F : phase == 2 ? 1.08F : 1.12F;
		this.rest = phase == 1 ? 28 : phase == 2 ? 22 : 15;
		a.state = a.state & ~(MOOD * 3 | DAMAGE * 3) | MOOD * phase | DAMAGE * (phase - 1);

		for (int i = 0; i < this.anchors.size(); i++) {
			Anchor anchor = this.anchors.get(i);

			if (!anchor.cut && (phase == 2 || i % 2 == 0)) {
				anchor.actor.safe = false;
				anchor.actor.state |= EXPOSED;
			}
		}

		if (phase == 3) {
			this.falls(s);
			a.state |= CAGED | ARM << 4;
			this.arena(this.middle(), this.cage);
			s.sound("voyage.warden_break", a.eye(), 1.3F, 0.7F);
		} else {
			s.sound("voyage.probe_alert", a.eye(), 1.4F, 0.5F);
		}
	}

	/** Off the rail for good. */
	private void falls(VoyageSession s) {
		Actor a = this.actor;
		this.fallen = true;
		this.body.held = false;
		a.hold("");
		a.state |= FLOOR;
		double floor = s.ways(a.place).floor(a.x, this.middle().y, a.z, 2.5);
		this.fly(new Vec3(a.x, Double.isNaN(floor) ? this.middle().y : floor, a.z), 7, 0.0);

		for (Anchor anchor : this.anchors) {
			if (!anchor.cut) {
				anchor.cut = true;
				anchor.actor.safe = true;
				s.fall(anchor.actor);
			}
		}
	}

	// --- On its ring --------------------------------------------------------------------------------------------------------

	/** Whether the ring still holds there. */
	private boolean holds(double angle) {
		Anchor nearest = null;
		double best = 9.0;

		for (Anchor anchor : this.anchors) {
			double off = Math.abs(wrap(anchor.angle - angle));

			if (off < best) {
				best = off;
				nearest = anchor;
			}
		}

		return nearest == null || !nearest.cut;
	}

	private static double wrap(double angle) {
		double a = angle % (Math.PI * 2.0);
		return a > Math.PI ? a - Math.PI * 2.0 : a < -Math.PI ? a + Math.PI * 2.0 : a;
	}

	private void place(double height) {
		Vec3 middle = this.middle();
		this.actor.x = middle.x + Math.cos(this.angle) * this.ring;
		this.actor.z = middle.z + Math.sin(this.angle) * this.ring;
		this.actor.y = middle.y + height;
	}

	/** The way round that is still there: +1, -1, or 0 (none). */
	private int way(double to) {
		double off = wrap(to - this.angle);
		int side = off >= 0.0 ? 1 : -1;
		return this.open(side, Math.abs(off)) ? side : this.open(-side, Math.PI * 2.0 - Math.abs(off)) ? -side : 0;
	}

	private boolean open(int side, double far) {
		boolean out = !this.holds(this.angle);

		for (double a = 0.1; a < far; a += 0.2) {
			boolean holds = this.holds(this.angle + side * a);

			if (!holds && !out) {
				return false;
			}

			out &= !holds;
		}

		return true;
	}

	/** The nearest place of the ring that holds. */
	private double sound(double angle) {
		for (double off = 0.0; off < Math.PI; off += 0.15) {
			if (this.holds(angle + off)) {
				return angle + off;
			}

			if (this.holds(angle - off)) {
				return angle - off;
			}
		}

		return this.angle;
	}

	@Override
	protected void lives(VoyageSession s) {
		Actor a = this.actor;
		boolean bare = this.state == State.OPEN || this.state == State.ACTIVE && this.move == PULL;
		a.state = bare ? a.state | BARE : a.state & ~BARE;

		if (this.move != PULL || this.state != State.ACTIVE) {
			a.state &= ~PULLS;
		}

		if (this.fallen) {
			if (a.moved > 0.04F && this.clock % 7 == 0) {
				s.sound("voyage.warden_step", a.pos(), 0.8F, 0.9F + s.random.nextFloat() * 0.2F);
			}

			return;
		}

		double want = switch (this.state) {
			case OPEN -> 0.15;
			case WINDUP, ACTIVE -> this.move == null ? HIGH_UP : switch (this.move.name()) {
				case "low", "high" -> 0.0;
				case "slam" -> this.state == State.WINDUP ? 6.6 : 0.0;
				case "pull" -> 1.1;
				case "gaze" -> 1.5;
				default -> 4.2;
			};
			case TURN -> 6.4;
			default -> HIGH_UP;
		};

		if (this.state != State.ACTIVE || this.move != DROP) {
			double speed = this.state == State.OPEN ? 0.4 : this.move == DROP ? 0.12 : 0.24;
			this.drop += Mth.clamp(want - this.height, -speed, speed) * 0.35 - this.drop * 0.35;
			this.height = Math.max(0.0, this.height + this.drop);
		}

		boolean travels = this.state == State.GUARD || this.state == State.RECOIL || this.state == State.WINDUP && this.move == DROP && this.blowLength - this.t > this.move.lock();

		if (travels) {
			double off = wrap(this.goal - this.angle);
			int side = this.way(this.goal);
			double pace = Math.min(Math.abs(off), (this.state == State.WINDUP ? 0.055 : 0.034) * this.tempo);

			if (side != 0 && pace > 0.002) {
				this.angle += side * pace;

				if (this.moved++ % 9 == 0) {
					s.hum("voyage.warden_rail", a.eye().add(0.0, 3.0, 0.0), 0.7F, 0.9F + s.random.nextFloat() * 0.2F, 34);
				}
			}
		}

		this.place(this.height);
	}

	@Override
	protected boolean reaches(VoyageSession s, double distance, boolean usual) {
		return !this.fallen || usual;
	}

	@Override
	protected void reachOut(VoyageSession s) {
		if (this.fallen) {
			this.chain.clear();
			this.wind(s, LEAP, 1.0);
		}
	}

	/** Above: beside the player, not over them, somewhere else after every move. */
	@Override
	protected boolean roams(VoyageSession s, double distance) {
		if (this.fallen) {
			return false;
		}

		if (this.clock % 40 == 1 || this.t == 1) {
			Vec3 middle = this.middle();
			double me = Math.atan2(s.pos().z - middle.z, s.pos().x - middle.x);
			double side = s.random.nextBoolean() ? 1.0 : -1.0;
			this.goal = this.sound(me + side * (0.8 + s.random.nextDouble() * 1.1));
		}

		return true;
	}

	@Override
	protected boolean closes(Move move) {
		return move == STAB || move == JAB;
	}

	@Override
	protected double fancy(VoyageSession s, Move move, double distance) {
		boolean cuts = false;

		for (Anchor anchor : this.anchors) {
			cuts |= !anchor.cut && anchor.actor.distance(s.pos()) < 4.0;
		}

		// (Whoever works on an anchor is not left in peace, but what comes can be seen from there.)
		return cuts ? move == THROW ? 2.2 : move == PULL ? 1.6 : move == DROP ? 0.5 : 1.0 : 1.0;
	}

	@Override
	protected List<Move> follows(VoyageSession s, Move move) {
		int roll = s.random.nextInt(10);

		if (this.phase == 2) {
			return move == LOW && roll < 5 ? List.of(HIGH) : move == HIGH && roll < 4 ? List.of(LOW) : List.of();
		}

		if (move == STAB) {
			return roll < 3 ? List.of() : roll < 7 ? List.of(JAB) : List.of(JAB, JAB);
		}

		return move == LEAP && roll < 4 ? List.of(SPIN) : List.of();
	}

	// --- Its moves ----------------------------------------------------------------------------------------------------------------

	@Override
	protected void warns(VoyageSession s, Move move) {
		Vec3 at = this.actor.eye();

		switch (move.name()) {
			case "low", "high" -> {
				s.hum("voyage.warden_rail", at, 1.2F, move.name().equals("low") ? 0.7F : 1.1F, move.blow().windup() + 10);
				s.sound("voyage.arc_charge", at, 0.8F, move.name().equals("low") ? 0.7F : 1.2F);
				this.turns = s.random.nextBoolean() ? 1 : -1;
				this.actor.state = this.turns > 0 ? this.actor.state | LEFT : this.actor.state & ~LEFT;
				this.swept = 0.0;
			}
			case "throw" -> s.sound("voyage.probe_alert", at, 1.1F, 0.9F);
			case "gaze" -> {
				s.sound("voyage.warden_charge", at, 1.5F, 1.0F);
				this.gazed = false;
			}
			case "pull" -> s.hum("voyage.warden_field", at, 1.2F, 0.8F, move.blow().windup() + 14);
			case "slam" -> {
				s.hum("voyage.warden_rail", at, 1.4F, 0.6F, move.blow().windup() + 6);
				Vec3 middle = this.middle();
				this.goal = this.sound(Math.atan2(s.pos().z - middle.z, s.pos().x - middle.x));
			}
			default -> s.sound("voyage.warden_step", at, 1.1F, 1.3F);
		}
	}

	@Override
	protected void winding(VoyageSession s, Move move, int age, int left) {
		Actor a = this.actor;

		switch (move.name()) {
			case "low", "high" -> {
				// One of the beams stands a good way beside the player: from there it comes.
				Vec3 me = s.pos();
				float to = Body.yaw(me.x - a.x, me.z - a.z) - this.turns * 72.0F - 90.0F;

				if (left > move.lock()) {
					// (Either beam will do: the nearer turn.)
					if (Math.abs(Mth.wrapDegrees(to - a.yaw)) > 90.0F) {
						to += 180.0F;
					}

					a.yaw = Mth.approachDegrees(a.yaw, to, 24.0F);
				}

				a.headYaw = a.yaw;
				a.headPitch = 10.0F;

				if (left == 1) {
					this.sides[0] = this.beside(s, 90.0F);
					this.sides[1] = this.beside(s, -90.0F);
				}
			}
			case "gaze" -> {
				// Its line follows the player, and stands still for the last moment.
				if (left > move.lock()) {
					Vec3 from = this.lens();
					Vec3 to = s.pos().add(0.0, 0.85, 0.0).subtract(from);
					float yaw = Body.yaw(to.x, to.z);
					float pitch = (float) -Math.toDegrees(Math.atan2(to.y, Math.max(0.6, to.horizontalDistance())));
					float quick = age < 8 ? 30.0F : 7.5F;
					a.yaw = Mth.approachDegrees(a.yaw, yaw, quick);
					a.headPitch = Mth.approach(a.headPitch, Mth.clamp(pitch, -30.0F, 60.0F), quick);
				} else if (left == move.lock()) {
					s.sound("voyage.warden_lock", this.lens(), 1.4F, 1.0F);
				}

				a.headYaw = a.yaw;
			}
			case "slam" -> {
				if (left == move.lock()) {
					if (this.fallen) {
						Vec3 to = this.near(s, s.pos().add(FightData.of(s).aimWay.scale(6.0)), 0.4);
						this.leap = to == null ? a.pos() : to;
						Fx.draw(s, "zone", this.leap.add(0.0, 0.04, 0.0), this.leap, move.blow().reach() + 0.85, left + 10, RED);
					} else {
						Vec3 under = new Vec3(a.x, this.middle().y + 0.03, a.z);
						Fx.draw(s, "zone", under, under, move.blow().reach() + 0.85, left + 4, RED);
					}
				}
			}
			default -> {
			}
		}
	}

	private Vec3 leap = Vec3.ZERO;

	/** How far (degrees) the player is beside one of its beams. */
	private double beside(VoyageSession s, float side) {
		Vec3 me = s.pos();
		return Mth.wrapDegrees(Body.yaw(me.x - this.actor.x, me.z - this.actor.z) - (this.actor.yaw + side));
	}

	@Override
	protected boolean active(VoyageSession s, Move move, int age) {
		return switch (move.name()) {
			case "low", "high" -> this.sweeps(s, move, age);
			case "throw" -> this.hurls(s, age);
			case "pull" -> this.pulls(s, move, age);
			case "gaze" -> this.burns(s, move, age);
			case "slam" -> this.fallen ? this.leaps(s, move, age) : this.drops(s, move, age);
			case "spin" -> this.whirls(s, move, age);
			default -> super.active(s, move, age);
		};
	}

	@Override
	protected Blow.Outcome land(VoyageSession s, Blow blow) {
		s.sound("voyage.warden_step", this.actor.eye(), 1.2F, 0.8F);
		Blow.Outcome outcome = blow.land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);
		this.came(s, blow, outcome);
		return outcome;
	}

	/** Where its eye is. */
	private Vec3 lens() {
		return this.actor.pos().add(0.0, (this.fallen ? 1.19 : 0.39) * SIZE, 0.0);
	}

	private boolean gazed;
	private double gazeEnds;

	/** Along the line it has shown. */
	private boolean burns(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		Vec3 from = this.lens();
		Vec3 way = Vec3.directionFromRotation(a.headPitch, a.yaw);

		if (age == 1) {
			Vec3 far = from.add(way.scale(GAZE_FAR));
			var hit = s.level().clip(new net.minecraft.world.level.ClipContext(s.world(from), s.world(far), net.minecraft.world.level.ClipContext.Block.COLLIDER,
					net.minecraft.world.level.ClipContext.Fluid.NONE, s.player()));
			this.gazeEnds = hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? GAZE_FAR : hit.getLocation().distanceTo(s.world(from));
			Vec3 end = from.add(way.scale(Math.max(0.0, this.gazeEnds - 0.15)));
			s.sound("voyage.warden_gaze", from, 1.7F, 1.0F);
			s.sound("ship.small_blast", end, 1.4F, 0.8F);
			s.effect("blast", end, 0.9);
			s.effect("sparks", end, 2.0);
			s.shake(1.1, 16);
			a.react(7, a.yaw, s.time());
		} else if (age % 4 == 0 && age < GAZE_BURNS) {
			Vec3 end = from.add(way.scale(Math.max(0.0, this.gazeEnds - 0.15)));
			s.effect("sparks", end, 1.2);

			if (age % 8 == 0) {
				s.effect("embers", end, 0.7);
			}
		}

		if (!this.gazed && age <= GAZE_BURNS) {
			Vec3 low = s.pos().add(0.0, 0.2, 0.0);
			Vec3 high = s.pos().add(0.0, s.player().getBbHeight() - 0.15, 0.0);
			double along = Mth.clamp(low.lerp(high, 0.5).subtract(from).dot(way), 0.0, this.gazeEnds + 0.4);
			Vec3 on = from.add(way.scale(along));
			Vec3 near = new Vec3(low.x, Mth.clamp(on.y, low.y, high.y), low.z);

			if (on.distanceTo(near) < GAZE_WIDE) {
				this.gazed = true;
				Blow.Outcome outcome = move.blow().fall(s, from, near, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);

				if (outcome == Blow.Outcome.HURT || outcome == Blow.Outcome.BROKEN) {
					s.effect("electric", near, 1.4);
					s.effect("sparks", near, 1.4);
				} else if (outcome == Blow.Outcome.PERFECT) {
					// Straight back into its eye.
					s.effect("blast", from, 0.8);
					this.came(s, move.blow(), outcome);
					return false;
				}
			}
		}

		return age >= GAZE_BURNS + 3;
	}

	/** Round once (from the second third on almost twice). */
	private boolean sweeps(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		boolean low = move.name().equals("low");
		double step = (this.fallen ? 5.4 : 3.5 + this.phase * 0.3) * Mth.lerp(0.5, 1.0, s.difficulty().speed);
		double all = this.fallen ? 200.0 : this.phase == 1 ? 165.0 : 270.0;

		if (age == 1) {
			this.hitAt = -1000;
			s.hum("voyage.warden_beam", a.eye(), 1.4F, low ? 0.8F : 1.15F, 30);
		} else if (age % 16 == 0) {
			s.hum("voyage.warden_beam", a.eye(), 1.1F, low ? 0.8F : 1.15F, 30);
		}

		a.yaw = Mth.wrapDegrees(a.yaw + (float) (this.turns * step));
		a.headYaw = a.yaw;
		this.swept += step;
		Vec3 me = s.pos();
		double distance = Math.hypot(me.x - a.x, me.z - a.z);

		for (int i = 0; i < 2; i++) {
			double before = this.sides[i];
			double now = this.beside(s, i == 0 ? 90.0F : -90.0F);
			this.sides[i] = now;

			if (Math.abs(now) > 40.0 || Math.abs(before) > 40.0 || before * now > 0.0 || distance > BEAM || distance < 0.6 || age - this.hitAt < 14) {
				continue;
			}

			// It passes the player now.
			double floor = s.ways(a.place).floor(me.x, me.y - 0.5, me.z, 1.6);
			double over = Double.isNaN(floor) ? 1.0 : me.y - floor;
			FightData d = FightData.of(s);

			if (low ? !s.player().onGround() && over > 0.28 : s.player().isCrouching() || over > 1.6) {
				d.count(low ? "beam.over" : "beam.under");
				continue;
			}

			if (!Senses.clear(s, new Vec3(a.x, me.y + 0.5, a.z), me.add(0.0, 0.6, 0.0))) {
				continue;
			}

			this.hitAt = age;
			Blow.Outcome outcome = move.blow().fall(s, a.pos(), me.add(0.0, low ? 0.45 : 1.45, 0.0), s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);

			if (outcome == Blow.Outcome.PERFECT) {
				// Thrown back into its own eye.
				this.came(s, move.blow(), outcome);
				return false;
			}
		}

		return this.swept >= all;
	}

	/** Up to three probes, one after the other. */
	private boolean hurls(VoyageSession s, int age) {
		int most = this.phase == 1 ? 1 : 2;

		if (age % 14 == 1 && age / 14 < most) {
			Actor a = this.actor;
			Vec3 at = a.pos().add(Body.look(a.yaw).scale(2.4)).add(0.0, 0.7, 0.0);
			Actor probe = s.cast(a.key + ".probe." + ++this.probes, "probe", new Where(a.place, at, a.yaw));
			probe.quest = a.quest;
			probe.side = Actor.Side.ENEMY;
			probe.attentive = false;
			probe.health(1000.0F).body(0.45F, 0.9F);
			probe.brain = new Hurled(this, at, s.pos().add(0.0, 1.0, 0.0).subtract(at).normalize());
			probe.act("aim");
			s.hum("voyage.probe_hum", at, 1.2F, 1.3F, 24);
		}

		return age >= most * 14 + 6;
	}

	/** A probe on its way: at the player, or pushed back at the machine. */
	private static final class Hurled implements Brain {
		private static final Blow BLOW = THROW.blow();
		private final Warden warden;
		private Vec3 at;
		private Vec3 way;
		private boolean back;
		private int age;

		Hurled(Warden warden, Vec3 at, Vec3 way) {
			this.warden = warden;
			this.at = at;
			this.way = way;
		}

		@Override
		public void tick(VoyageSession s, Actor a) {
			this.age++;
			Actor machine = this.warden.actor;
			Vec3 goal = this.back ? machine.pos().add(0.0, 1.0, 0.0) : s.pos().add(0.0, 0.9, 0.0);
			Vec3 to = goal.subtract(this.at);
			double off = to.length();
			// It turns after the player, but not quickly.
			double turn = this.back ? 0.5 : off < 3.0 ? 0.02 : 0.09;
			this.way = this.way.scale(1.0 - turn).add(to.scale(turn / Math.max(0.1, off))).normalize();
			double pace = this.back ? 0.95 : Math.min(0.46, 0.2 + this.age * 0.02) * Mth.lerp(0.5, 1.0, s.difficulty().speed);
			this.at = this.at.add(this.way.scale(pace));
			a.x = this.at.x;
			a.y = this.at.y - 0.45;
			a.z = this.at.z;
			a.yaw = Body.yaw(this.way.x, this.way.z);
			a.headYaw = a.yaw;
			a.driven = (float) pace;
			a.progress = Math.min(1.0F, this.age / 30.0F);

			if (this.age % 6 == 0) {
				if (this.back) {
					s.hum("voyage.probe_hum", this.at, 0.7F, 1.8F, 24);
				} else {
					s.sound("voyage.probe_alert", this.at, 0.7F, 1.3F + this.age * 0.006F);
				}
			}

			if (this.back && off < 1.6) {
				this.bursts(s, a);
				this.warden.struckBack(s, this.at);
			} else if (!this.back && off < 1.05) {
				Blow.Outcome outcome = BLOW.fall(s, this.at.subtract(this.way.scale(2.0)), this.at, s.difficulty().bossDamage * this.warden.power, s.difficulty().bossStrain);

				if (outcome == Blow.Outcome.PERFECT) {
					this.turns(s);
				} else if (outcome != Blow.Outcome.DODGED) {
					this.bursts(s, a);
				}
			} else if (this.age > 170 || !this.warden.awake() || !this.back && this.age > 6 && !Senses.clear(s, this.at, this.at.add(this.way.scale(0.5)))) {
				this.bursts(s, a);
			}
		}

		private void bursts(VoyageSession s, Actor a) {
			a.brain = null;
			s.remove(a);
			s.effect("sparks", this.at, 1.6);
			s.effect("electric", this.at, 1.0);
			s.sound("ship.small_blast", this.at, 0.9F, 1.3F);
		}

		private void turns(VoyageSession s) {
			if (!this.back) {
				this.back = true;
				this.age = 0;
				this.way = this.warden.actor.eye().subtract(this.at).normalize();
				Fx.send(s, "parried", this.at, 0);
				FightData.of(s).count("probe.back");
			}
		}

		@Override
		public float struck(VoyageSession s, Actor actor, Hit hit) {
			this.turns(s);
			return 0.0F;
		}

		@Override
		public boolean force(VoyageSession s, Actor actor, boolean push, float strength) {
			if (push) {
				this.turns(s);
			}

			return push;
		}

		@Override
		public void fell(VoyageSession s, Actor actor, Hit hit) {
			this.bursts(s, actor);
		}
	}

	/** Its own probe has come back to it. */
	private void struckBack(VoyageSession s, Vec3 at) {
		if (!this.awake() || this.state == State.TURN) {
			return;
		}

		s.shake(0.7, 10);
		s.sound("voyage.warden_break", at, 1.0F, 1.2F);

		if (this.state != State.OPEN) {
			this.chain.clear();
			this.open(s, 64);
		}

		Fights.hit(s, this.actor, new Hit(Kind.BLAST, 12.0F, at, true));
	}

	/** An anchor is gone, and with it that quarter of the ring. */
	private void cut(VoyageSession s, int index) {
		Anchor anchor = this.anchors.get(index);

		if (anchor.cut || this.fallen) {
			return;
		}

		anchor.cut = true;
		s.sound("voyage.warden_break", anchor.actor.eye(), 1.4F, 0.8F);
		s.sound("voyage.coupling_burst", anchor.actor.eye(), 1.0F, 0.7F);
		s.shake(1.4, 20);
		FightData.of(s).count("anchor");
		Vec3 middle = this.middle();
		Vec3 down = new Vec3(middle.x + Math.cos(anchor.angle) * this.ring, middle.y, middle.z + Math.sin(anchor.angle) * this.ring);
		s.after(8, () -> s.effect("dust", down, 2.6));
		Consumer<VoyageSession> then = this.holds.get(index).then;

		if (then != null) {
			s.asQuest(this.actor.quest, () -> then.accept(s));
		}

		if (!this.awake() || this.state == State.TURN) {
			return;
		}

		this.chain.clear();
		this.open(s, 84);
		this.counts = 5;
		this.actor.react(3, this.actor.yaw, s.time());
		Fights.hit(s, this.actor, new Hit(Kind.BLAST, 14.0F, anchor.actor.pos(), true));

		if (this.anchors() == 0) {
			// Nothing holds it any more.
			this.last = true;
			Fights.hit(s, this.actor, new Hit(Kind.BLAST, 10000.0F, anchor.actor.pos(), true));
		}
	}

	private boolean last;

	/** The field: it draws; whoever is there at its end gets the claw. */
	private boolean pulls(VoyageSession s, Move move, int age) {
		Actor a = this.actor;
		Vec3 me = s.pos();
		double dx = a.x - me.x;
		double dz = a.z - me.z;
		double off = Math.max(0.1, Math.hypot(dx, dz));

		if (age == 1) {
			s.sound("voyage.warden_field", a.eye(), 1.5F, 1.0F);
		}

		if (age < 54) {
			a.state |= PULLS;

			if (age % 9 == 1) {
				Fx.draw(s, "ring", a.pos().add(0.0, 0.1 - this.height, 0.0), a.pos(), 2.0 + age % 27 * 0.3, 10, BLUE);
			}

			if (off > 1.6 && off < 15.0 && !Blow.evading(s)) {
				double pull = (s.player().onGround() ? 0.062 : 0.03) * Math.min(1.0, age / 14.0) * (1.15 - off / 26.0) * Mth.lerp(0.5, 1.0, s.difficulty().speed);
				s.player().push(dx / off * pull, 0.0, dz / off * pull);
				s.player().hurtMarked = true;
			}

			return false;
		}

		if (age == 54) {
			a.state &= ~PULLS;
			a.act("strike.slam");
			Vec3 under = new Vec3(a.x, this.middle().y + 0.03, a.z);
			Fx.draw(s, "zone", under, under, move.blow().reach() + 0.85, 9, RED);
			s.sound("voyage.warden_step", a.eye(), 1.3F, 0.6F);
		}

		if (age == 62) {
			this.height = 0.0;
			this.place(0.0);
			this.land(s, move.blow());
			s.effect("dust", a.pos(), 1.6);
			s.shake(0.8, 10);
		}

		return age >= 68;
	}

	@Override
	public double fastest() {
		return this.move == DROP && !this.fallen ? Math.max(2.8, super.fastest()) : super.fastest();
	}

	/** Down from the rail like a stone. */
	private boolean drops(VoyageSession s, Move move, int age) {
		Actor a = this.actor;

		if (age <= 4) {
			this.height = Math.max(0.0, this.height * (1.0 - age / 4.0));
			this.drop = 0.0;
			this.place(this.height);
		}

		if (age == 4) {
			s.sound("voyage.warden_break", a.pos(), 1.2F, 0.8F);
			s.effect("dust", a.pos(), 2.2);
			s.shake(1.3, 16);
			this.land(s, move.blow());
			Waves.start(s, a.pos().add(0.0, 0.05, 0.0), 0.44, 10.0, 4.0F, BLUE);
		}

		return this.state == State.ACTIVE && age >= 10;
	}

	/** On its arms: a leap at the player, a blow, a wave. */
	private boolean leaps(VoyageSession s, Move move, int age) {
		Actor a = this.actor;

		if (age == 1) {
			this.fly(this.leap, 9, 1.8);
			a.act("strike.slam");
			return false;
		}

		if (age == 2) {
			s.sound("voyage.warden_break", a.pos(), 1.2F, 0.9F);
			s.effect("dust", a.pos(), 2.0);
			s.shake(1.2, 14);
			a.act("strike.slam");
			this.land(s, move.blow());
			Waves.start(s, a.pos().add(0.0, 0.05, 0.0), 0.46, 9.0, 4.0F, BLUE);
		}

		return this.state == State.ACTIVE && age >= 8;
	}

	@Override
	protected void touches(VoyageSession s) {
		// (What its leap does is in the move.)
	}

	private boolean whirls(VoyageSession s, Move move, int age) {
		if (age == 1) {
			this.hitAt = -1000;
		}

		double distance = this.actor.distance(s.pos());

		if (distance > 2.2) {
			// (Slower than one runs: its cage is small.)
			this.go(s, s.pos(), 2.2, 1.6);
		}

		if (age % 8 == 1) {
			s.hum("voyage.warden_rail", this.actor.eye(), 1.0F, 1.5F, 34);
		}

		if (distance <= move.blow().reach() + 0.85 && age - this.hitAt >= 17) {
			this.hitAt = age;

			if (move.blow().land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain) == Blow.Outcome.PERFECT) {
				this.came(s, move.blow(), Blow.Outcome.PERFECT);
				return false;
			}
		}

		return age >= 34;
	}

	// --- What reaches it ---------------------------------------------------------------------------------------------------------------

	@Override
	protected void open(VoyageSession s, int ticks) {
		this.counts = 4;
		super.open(s, ticks);
		s.effect("electric", this.actor.eye(), 1.2);
	}

	@Override
	protected float share(VoyageSession s, Hit hit, float from, boolean behind) {
		if (hit.kind() == Kind.BLAST || this.last) {
			return 1.0F;
		}

		if (this.state == State.ACTIVE && this.move == PULL) {
			// Its eye lies open while it draws: whoever dares.
			return 0.5F;
		}

		return behind ? 0.5F : hit.heavy() ? 0.2F : 0.0F;
	}

	@Override
	protected void turned(VoyageSession s, Hit hit, float from) {
		Actor a = this.actor;
		Fx.send(s, "armour", s.eye().lerp(a.eye(), 0.5), a.id);

		if (this.state == State.GUARD) {
			a.react(6, from, s.time());
			this.poise = Math.max(0.0F, this.poise - (hit.kind() == Kind.THROWN || hit.kind() == Kind.BOLT ? 0.14F : hit.heavy() ? 0.14F : 0.05F));

			if (this.poise <= 0.0F) {
				this.guardBreaks(s);
			}
		}
	}

	@Override
	public boolean force(VoyageSession s, Actor a, boolean push, float strength) {
		if (!this.awake() || this.state == State.TURN) {
			return false;
		}

		a.react(2, Body.yaw(s.pos().x - a.x, s.pos().z - a.z), s.time());

		if (this.fallen) {
			return super.force(s, a, push, strength * 0.7F);
		}

		return true;
	}

	// --- Between the thirds ----------------------------------------------------------------------------------------------------------------

	@Override
	protected boolean between(VoyageSession s, int age) {
		Actor a = this.actor;

		if (this.phase == 1) {
			if (age == 14) {
				s.sound("voyage.probe_alert", a.eye(), 1.6F, 0.6F);
				s.effect("electric", a.eye(), 2.0);
				Blow.shove(s, a.pos(), Math.max(0.0, 1.0 - a.distance(s.pos()) * 0.08), 0.3);
				a.act("scan");
			}

			return age >= 50;
		}

		// It has nothing to hold on to any more.
		if (age < 30) {
			a.act("shake");

			if (age % 8 == 1) {
				s.hum("voyage.warden_rail", a.eye(), 1.3F, 0.5F, 44);
				s.effect("sparks", a.eye().add(0.0, 2.0, 0.0), 1.6);
				s.shake(0.4, 8);
			}
		} else if (!this.fallen) {
			this.speed += 0.09;
			this.height = Math.max(0.0, this.height - this.speed);
			this.place(this.height);

			if (this.height <= 0.0) {
				this.falls(s);
				a.act("fall");
				s.sound("voyage.warden_break", a.pos(), 1.6F, 0.6F);
				s.sound("story.clash_big", a.pos(), 1.2F, 0.45F);
				s.effect("dust", a.pos(), 4.0);
				s.shake(2.0, 26);
				Blow.shove(s, a.pos(), Math.max(0.0, 1.1 - a.distance(s.pos()) * 0.09), 0.34);
				this.fellAt = age;
			}
		}

		return this.fallen && age >= this.fellAt + 34;
	}

	private double speed;
	private int fellAt;

	@Override
	protected void yields(VoyageSession s) {
		Actor a = this.actor;
		a.act("dead");
		a.state |= DAMAGE * 3;
		s.sound("voyage.warden_break", a.eye(), 1.5F, 0.5F);
		s.effect("electric", a.eye(), 2.6);
		s.shake(1.0, 20);
	}
}
