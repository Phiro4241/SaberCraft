package com.phiro.sabercraft.voyage.fight;

import java.util.List;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Force;
import com.phiro.sabercraft.voyage.VoyageSession;

/**
 * Phase 34: a giant fogjaw that hunts whoever hunts it. It keeps far off in the fog and goes round;
 * one hears where it is. Then it stands still, growls and leaps. Out of its way it lands beside one
 * and needs a moment: that is when to strike. The light of a lamp or of a blade held up makes it
 * think twice (longer before it leaps, and a leap into the shine breaks off). At half its strength
 * the old net tears off it: it is quicker then, and leaps twice.
 *
 * <pre>
 * new OldTooth(s, s.cast("oldtooth", "oldtooth", Where.of("ribs.den"))).arena(Where.of("ribs.den").at(), 16)
 *     .beaten(x -&gt; x.next()).begin(s, "who.oldtooth");
 * </pre>
 */
public class OldTooth extends Boss {
	public static final FoeKind KIND = new FoeKind("oldtooth", "oldtooth", "", 160.0F, 1.0F, 2.3F, 2.6, 7.2, 60.0, null, 0.0, 12.0, List.of(), 20, 30.0F);
	/** Bit of {@link Actor#state}: the net it has worn for years is gone. */
	public static final int FREE = 2;

	private static final Move POUNCE = new Move(new Blow("pounce", 26, 1.5, 180.0, 5.5F, 0.0F, 0.9, 0, Blow.BREAKS), 1.6, 5.5, 20.0, 90, 36, 7);
	private static final Move AGAIN = new Move(new Blow("pounce", 17, 1.5, 180.0, 5.0F, 0.0F, 0.9, 0, Blow.BREAKS), 0.0, 0.0, 24.0, 0, 38, 6);
	private static final Move SNAP = new Move(new Blow("snap", 14, 2.0, 50.0, 3.5F, 0.16F, 0.5, 0), 1.0, 0.0, 4.4, 20, 20);
	private static final Move SWEEP = new Move(new Blow("sweep", 17, 2.4, 110.0, 4.0F, 0.2F, 0.9, 0), 0.8, 0.0, 4.6, 60, 24);
	private static final Move ROAR = new Move(new Blow("roar", 18, 6.0, 180.0, 0.0F, 0.0F, 0.0, 0), 0.25, 7.0, 22.0, 500, 0);

	private static final List<Move> FIRST = List.of(POUNCE, SNAP, SWEEP, ROAR);

	private double ring = 11.0;
	private int side = 1;
	private int turnAt;
	private int growled;
	private int shied = -1000;
	private int sprung = -1000;
	private Vec3 from = Vec3.ZERO;
	private Vec3 to = Vec3.ZERO;
	private boolean met;
	/** When it last pulled at the net, and how long it still does. */
	private int tugged = -60;
	private int tugs;
	private @Nullable Vec3 fell;

	public OldTooth(VoyageSession s, Actor actor) {
		super(s, actor, KIND);
		this.ends = new float[] {0.5F};
		this.rest = 40;
		this.stands = 10.0;
		this.piece = "music.voyage_creatures";
	}

	/** It has had enough of it and is left in peace: nobody's foe any more, and no thought left of its own ({@code VoyageSession.walk} leads it). */
	public void leaves(VoyageSession s) {
		Actor a = this.actor;
		this.halt();
		this.body.held = false;
		this.squad.clear(s);
		a.side = Actor.Side.NEUTRAL;
		a.safe = true;
		a.act("");
		a.brain = null;
	}

	@Override
	protected List<Move> moves(int phase) {
		return FIRST;
	}

	@Override
	protected void enters(VoyageSession s, int phase) {
		this.tempo = phase == 1 ? 1.0F : 1.14F;
		this.rest = phase == 1 ? 46 : 32;

		if (phase == 2) {
			this.actor.state |= FREE;
		}
	}

	@Override
	protected List<Move> follows(VoyageSession s, Move move) {
		return move == POUNCE && this.phase == 2 && s.random.nextInt(10) < 6 ? List.of(AGAIN) : List.of();
	}

	/** Where the net came off it, or null. */
	public @Nullable Vec3 fell() {
		return this.fell;
	}

	private boolean lit(VoyageSession s) {
		return s.has("tmp.lamp") || Force.shines(s, this.actor.pos());
	}

	@Override
	protected void lives(VoyageSession s) {
		Actor a = this.actor;

		if (this.clock % 10 == 0) {
			double deep = VoyageSession.tideHeight(s.tide()) - a.y;
			a.state = deep > ((a.state & Jaw.SWIMS) != 0 ? 2.4 : 3.2) ? a.state | Jaw.SWIMS : a.state & ~Jaw.SWIMS;
		}
	}

	/** Round the player, far off, now this way, now that; its growl says where it is. */
	@Override
	protected boolean roams(VoyageSession s, double distance) {
		Actor a = this.actor;

		if (distance < 5.0 && this.pause > 8 && this.clock - this.sprung > 80 && this.springs(s)) {
			return true;
		}

		if (this.phase == 1 && this.pulls(s, distance)) {
			return true;
		}

		if (this.clock >= this.turnAt) {
			this.turnAt = this.clock + 70 + s.random.nextInt(90);
			this.side = s.random.nextBoolean() ? 1 : -1;
			this.ring = 8.0 + s.random.nextDouble() * 5.0;
		}

		if (this.body.blocked) {
			this.side = -this.side;
			this.ring = Math.max(5.0, this.ring - 1.0);
		}

		if (this.clock - this.growled > 90 && distance > 6.0) {
			this.growled = this.clock + s.random.nextInt(50);
			s.sound("voyage.jaw_growl", a.eye(), 1.1F, 0.6F);
		}

		Vec3 me = s.pos();
		// (Not further than its ground reaches: on the side of the middle.)
		Vec3 middle = this.middle();
		double angle = Math.atan2(a.z - me.z, a.x - me.x) + this.side * 0.5;
		double x = me.x + Math.cos(angle) * this.ring;
		double z = me.z + Math.sin(angle) * this.ring;
		double out = Math.hypot(x - middle.x, z - middle.z);
		double most = this.wide() - 1.0;

		if (out > most) {
			x = middle.x + (x - middle.x) / out * most;
			z = middle.z + (z - middle.z) / out * most;
		}

		double floor = s.ways(a.place).floor(x, me.y, z, 4.0);
		boolean near = distance < 5.0;
		this.go(s, new Vec3(x, Double.isNaN(floor) ? me.y : floor, z), (near ? this.kind.run() : this.pause < 10 ? 2.2 : 4.2) * (this.phase == 1 ? 0.88 : 1.16), 0.8);
		a.act(near || this.pause > 24 ? "" : "stalk");
		return true;
	}

	/** As long as the net is on it, it stops now and then, snatches at the meshes and tugs at the caught leg: somebody may use that. */
	private boolean pulls(VoyageSession s, double distance) {
		Actor a = this.actor;

		if (this.tugs > 0) {
			this.tugs--;
			a.stop();
			a.act(this.tugs > 2 ? "tug" : "");
			this.pause = Math.max(this.pause, 12);
			return true;
		}

		if (distance < 5.5 || this.pause < 16 || this.clock - this.tugged < 150) {
			return false;
		}

		this.tugged = this.clock + s.random.nextInt(70);
		this.tugs = 34;
		s.sound("voyage.rope_creak", a.eye(), 1.0F, 0.75F);
		s.sound("voyage.jaw_yelp", a.eye(), 0.7F, 0.45F);
		return true;
	}

	/** Whoever sticks to it is left behind: with one leap it is off into the fog again. */
	private boolean springs(VoyageSession s) {
		Actor a = this.actor;
		Vec3 me = s.pos();
		Vec3 middle = this.middle();
		double away = Math.atan2(a.z - me.z, a.x - me.x);

		for (int i = 0; i < 7; i++) {
			// Rather aslant than straight back, and never against the edge of its ground.
			double angle = away + this.side * (0.5 + i * 0.45);
			Vec3 to = a.pos().add(Math.cos(angle) * 8.0, 0.0, Math.sin(angle) * 8.0);
			double floor = s.ways(a.place).floor(to.x, a.y, to.z, 2.5);

			if (Double.isNaN(floor) || Math.hypot(to.x - middle.x, to.z - middle.z) > this.wide() - 0.5 || Math.hypot(to.x - me.x, to.z - me.z) < 6.0) {
				continue;
			}

			this.sprung = this.clock;
			a.yaw = Body.yaw(to.x - a.x, to.z - a.z);
			this.fly(new Vec3(to.x, floor, to.z), 13, 1.5);
			a.act("strike.pounce");
			s.sound("voyage.jaw_bark", a.eye(), 1.1F, 0.7F);
			return true;
		}

		return false;
	}

	@Override
	protected void touches(VoyageSession s) {
		super.touches(s);
		this.actor.act("stalk");
		this.pause = this.scaled(s, 10 + s.random.nextInt(16));
	}

	@Override
	protected boolean closes(Move move) {
		return move == SNAP || move == SWEEP;
	}

	@Override
	protected double fancy(VoyageSession s, Move move, double distance) {
		return move == ROAR && this.phase == 1 ? 0.6 : 1.0;
	}

	@Override
	protected void warns(VoyageSession s, Move move) {
		Vec3 at = this.actor.eye();
		this.met = false;

		switch (move.name()) {
			case "pounce" -> s.sound("voyage.jaw_growl", at, 1.6F, 0.75F);
			case "roar" -> s.sound("voyage.jaw_growl", at, 1.6F, 0.45F);
			default -> s.sound("voyage.jaw_bark", at, 1.0F, 0.65F);
		}

		if (move.name().equals("pounce") && this.lit(s)) {
			// The light: it thinks twice.
			this.blowLength += 8;
		}
	}

	@Override
	protected void winding(VoyageSession s, Move move, int age, int left) {
		if (move.name().equals("pounce") && left == move.lock()) {
			Actor a = this.actor;
			Vec3 me = s.pos();
			Vec3 way = me.add(FightData.of(s).aimWay.scale(4.0)).subtract(a.pos());
			double flat = Math.max(0.1, Math.hypot(way.x, way.z));
			double far = Math.min(flat + 1.4, 17.0);
			Vec3 goal = a.pos().add(way.x / flat * far, 0.0, way.z / flat * far);
			double floor = s.ways(a.place).floor(goal.x, me.y, goal.z, 3.0);
			Vec3 middle = this.middle();
			double out = Math.hypot(goal.x - middle.x, goal.z - middle.z);

			if (out > this.wide()) {
				goal = new Vec3(middle.x + (goal.x - middle.x) / out * this.wide(), goal.y, middle.z + (goal.z - middle.z) / out * this.wide());
				floor = s.ways(a.place).floor(goal.x, me.y, goal.z, 3.0);
			}

			this.to = new Vec3(goal.x, Double.isNaN(floor) ? me.y : floor, goal.z);
			a.yaw = Body.yaw(way.x, way.z);
			a.headYaw = a.yaw;
			Fx.draw(s, "zone", this.to.add(0.0, 0.03, 0.0), this.to, 2.2, left + flight(a.pos(), this.to) - 2, 0xC8D8C0);
		}
	}

	@Override
	protected boolean active(VoyageSession s, Move move, int age) {
		if (move.name().equals("roar")) {
			if (age == 1) {
				s.sound("voyage.jaw_growl", this.actor.eye(), 2.0F, 0.5F);
				s.shake(0.8, 24);
			}

			return age >= 24;
		}

		return move.name().equals("pounce") ? this.leaps(s, move, age) : super.active(s, move, age);
	}

	/** How long a leap is in the air: a far one longer, so that one sees it come. */
	private static int flight(Vec3 from, Vec3 to) {
		return Math.max(11, (int) Math.ceil(Math.hypot(to.x - from.x, to.z - from.z) / 1.15));
	}

	private boolean leaps(VoyageSession s, Move move, int age) {
		Actor a = this.actor;

		if (age == 1) {
			this.from = a.pos();
			this.body.held = true;
			s.sound("voyage.jaw_bark", a.eye(), 1.4F, 0.55F);
		}

		int flight = flight(this.from, this.to);

		if (age <= flight) {
			double t = age / (double) flight;
			a.x = Mth.lerp(t, this.from.x, this.to.x);
			a.z = Mth.lerp(t, this.from.z, this.to.z);
			a.y = Mth.lerp(t, this.from.y, this.to.y) + 4.0 * 1.5 * t * (1.0 - t);

			if (!this.met && Math.hypot(a.x - s.pos().x, a.z - s.pos().z) < 1.7 && Math.abs(a.y - s.pos().y) < 2.0 && age > 4) {
				this.met = true;

				if (Force.shines(s, a.pos()) && this.clock - this.shied > 200) {
					// Right into the light: it starts back.
					this.shied = this.clock;
					this.down(s, a);
					s.sound("voyage.jaw_yelp", a.eye(), 1.2F, 0.6F);
					FightData.of(s).count("shied");
					this.chain.clear();
					this.open(s, 40);
					return false;
				}

				Blow.Outcome outcome = this.land(s, move.blow());

				if (this.state != State.ACTIVE) {
					this.down(s, a);
					return false;
				}
			}
		}

		if (age == flight) {
			this.down(s, a);
			s.effect("dust", a.pos(), 1.4);
			s.shake(0.4, 6);
		}

		return age >= flight + 3;
	}

	/** Out of the leap, onto the ground: broken off high up it falls the rest of the way. */
	private void down(VoyageSession s, Actor a) {
		this.body.held = false;
		double floor = s.ways(a.place).floor(a.x, a.y, a.z, 3.0);
		double ground = Double.isNaN(floor) ? this.to.y : floor;
		this.body.rest();
		double left = a.y - ground;
		this.body.ground = left < 0.15;

		if (this.body.ground) {
			a.y = ground;
		} else {
			// (The end of the leap goes on down as fast as it came.)
			this.body.vy = left < 0.8 ? -0.5 : -0.3;
		}
	}

	@Override
	protected Blow.Outcome land(VoyageSession s, Blow blow) {
		s.sound("voyage.jaw_bite", this.actor.eye(), 1.2F, 0.6F);
		Blow.Outcome outcome = blow.land(s, this.actor, s.difficulty().bossDamage * this.power, s.difficulty().bossStrain);
		this.came(s, blow, outcome);
		return outcome;
	}

	/** An animal has no guard: what reaches it counts, though not in full while it is on the watch. */
	@Override
	protected float share(VoyageSession s, Hit hit, float from, boolean behind) {
		return behind ? 0.6F : 0.35F;
	}

	@Override
	protected void reachOut(VoyageSession s) {
		this.chain.clear();
		this.wind(s, POUNCE, 1.0);
	}

	@Override
	protected boolean reaches(VoyageSession s, double distance, boolean usual) {
		// (Far off in the fog is where it wants to be.)
		return usual || distance < this.wide() * 2.0 && Math.abs(s.pos().y - this.actor.y) < 1.9;
	}

	@Override
	protected boolean between(VoyageSession s, int age) {
		Actor a = this.actor;
		this.body.held = false;

		if (age == 8) {
			a.act("tug");
			s.sound("voyage.rope_creak", a.eye(), 1.3F, 0.7F);
			s.sound("voyage.jaw_growl", a.eye(), 1.8F, 0.6F);
		} else if (age == 22) {
			a.act("shake");
			s.sound("voyage.rope_creak", a.eye(), 1.4F, 0.9F);
		} else if (age == 30) {
			// It tears: what it has worn for years lies on the ground.
			a.state |= FREE;
			this.fell = a.pos();
			s.sound("voyage.string_snap", a.eye(), 1.6F, 0.6F);
			s.sound("voyage.rope_creak", a.eye(), 1.6F, 1.5F);
			s.effect("dust", a.pos(), 1.6);
			s.shake(0.5, 8);
		} else if (age == 50) {
			a.act("howl");
			s.sound("voyage.jaw_growl", a.eye(), 2.0F, 0.42F);
			s.shake(0.9, 20);
		}

		return age >= 76;
	}

	@Override
	protected void yields(VoyageSession s) {
		if (this.body.held) {
			this.down(s, this.actor);
		}

		this.actor.act("stagger");
		s.sound("voyage.jaw_yelp", this.actor.eye(), 1.4F, 0.5F);
	}
}
