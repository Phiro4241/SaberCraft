package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.craft.Capital;
import com.phiro.sabercraft.client.voyage.craft.Fighters;

/**
 * Phase 34: a sortie with a fighter through the blockade. One long way along +z: open space with the
 * convoy, the wreck of a cruiser one flies through, the relay with its core. The mouse says where one wants
 * to go; the ship follows as fast as it can turn, leans into the turn and shoots where one looks.
 *
 * <p>A stage is a string: {@code "fight tie:4 wait:6 ram:1 / tie:5"} (waves between the strokes),
 * {@code "escort 3 tie:3 left / tie:4"} (so many freighters), {@code "canyon tie:3"} (so many hunters),
 * {@code "core 4 tie:2"} (so many couplings).
 */
final class SortieBattle extends Battle {
	enum Kind {
		FIGHT, ESCORT, CANYON, CORE
	}

	private record Group(int at, Ship.Kind kind, int count, String side) {
	}

	private record Stage(Kind kind, int number, List<List<Group>> waves) {
	}

	/** Something the HUD points at. */
	record Mark(Vec3 at, String key, int colour) {
	}

	// --- How it flies (blocks and degrees a tick) ------------------------------------------------------
	private static final double SLOW = 0.75;
	private static final double CRUISE = 1.55;
	private static final double FAST = 2.25;
	private static final double BOOST = 3.7;
	private static final float TURN = 4.7F;
	private static final float NOD = 4.0F;
	private static final int ROLL = 15;
	private static final double GUN = 9.0;
	private static final double SIZE = 2.3;
	static final int TORPEDOES = 4;

	// --- Where things are ------------------------------------------------------------------------------
	private static final Vec3 WRECK = new Vec3(0.0, 10.0, 1250.0);
	private static final Vec3 STATION = new Vec3(-60.0, 40.0, 3200.0);
	private static final double HALL = 3175.0;
	private static final Vec3 CORE = new Vec3(STATION.x, STATION.y, HALL);

	private final List<Stage> stages = new ArrayList<>();
	int stage;
	int wave;
	private int since;
	private int rest;
	private int left;
	/** Within a stage: canyon 0 to the mouth, 1 in it; core 0 to the mouth, 1 shaft and hall, 2 open, 3 out. */
	int phase;
	private int phaseTime;

	final Ship me = new Ship(Ship.Kind.XWING, false, Vec3.ZERO, 0.0F, 0.0F);
	private Vec3 speed = new Vec3(0.0, 0.0, CRUISE);
	float shield = 100.0F;
	/** What is left to boost with, 0..100. */
	float energy = 100.0F;
	private boolean tired;
	private boolean boosting;
	private float boost;
	private float boost0;
	private int rolling;
	private int rollWay = 1;
	private float turnYaw;
	private float turnPitch;
	private float aimYaw;
	private float aimYaw0;
	private float aimPitch;
	private float aimPitch0;
	private float sway;
	private float sway0;
	private float lift;
	private float lift0;
	boolean inside;
	private int shots;
	int torpedoes = TORPEDOES;
	private boolean held;
	/** What a torpedo is being laid on, and how far that is (0..1). */
	@Nullable Ship lock;
	float locked;
	private int failed;
	private int won;
	private int spared;
	private int scrape;
	private boolean shieldTold;
	private boolean lost;
	int freighters;

	private final Route wreck = new Route(Route.Style.WRECK, 3, new double[][] {{0, 10, 836, 32, 1.0}, {0, 10, 868, 24, 0.8}, {24, 8, 930, 16, 0.4}, {26, 13, 985, 14, 0.2}, {8, 20, 1050, 13.5, 0.15}, {-16, 10, 1120, 13, 0.3},
			{14, -2, 1190, 14, 0.55}, {18, 20, 1260, 15, 0.7}, {-14, 30, 1330, 13.5, 0.5}, {-20, 10, 1400, 13, 0.2}, {8, 0, 1465, 13.5, 0.1}, {0, 8, 1530, 15, 0.1}, {44, 30, 1600, 17, 0.25}, {20, 20, 1670, 15, 0.3}, {0, 16, 1730, 16, 0.5},
			{0, 16, 1764, 20, 0.8}, {0, 16, 1792, 26, 1.0}});
	private final Route shaft;
	/** The tunnel one is in or before. */
	private @Nullable Route route;
	private boolean within;
	double along;
	private double fire = -1.0;
	private final List<Hulk> hulks = new ArrayList<>();
	private @Nullable Ship core;

	SortieBattle(Out out, float hard, long seed, List<String> stages, int from) {
		super(out, hard, seed);

		for (String text : stages) {
			this.stages.add(parse(text));
		}

		double[][] way = {{0, 0, 2660, 52, 0}, {0, 0, 2696, 42, 0}, {0, 0, 2750, 19, 0}, {0, 0, 2810, 14, 0}, {34, 12, 2870, 13.5, 0}, {40, -22, 2930, 13.5, 0}, {-14, -30, 2990, 13.5, 0}, {-30, 6, 3045, 14, 0}, {0, 0, 3090, 17, 0},
				{0, 0, 3122, 50, 0}, {0, 0, 3150, 62, 0}, {0, 0, 3200, 62, 0}, {0, 0, 3228, 50, 0}, {0, 0, 3262, 18, 0}, {26, 8, 3320, 13.5, 0}, {10, -34, 3385, 13.5, 0}, {-36, -14, 3450, 13.5, 0}, {-8, 22, 3515, 14, 0}, {0, 0, 3570, 17, 0},
				{0, 0, 3604, 30, 0}};

		for (double[] p : way) {
			p[0] += STATION.x;
			p[1] += STATION.y;
		}

		this.shaft = new Route(Route.Style.STATION, 8, way);
		this.furnish();
		this.hulks.add(new Hulk(new Vec3(-330.0, -40.0, 460.0), 24.0, 2.0, Hulk.CRUISER));
		this.hulks.add(new Hulk(new Vec3(400.0, 110.0, 820.0), -158.0, 2.0, Hulk.CRUISER));
		this.hulks.add(new Hulk(new Vec3(-420.0, 170.0, 2300.0), 70.0, 2.0, Hulk.CRUISER));
		this.hulks.add(new Hulk(WRECK, 180.0, 6.0, Hulk.WRECK));
		this.hulks.add(new Hulk(STATION, 180.0, 4.0, Hulk.STATION));

		// (Round and coarse, for those who only want to keep away.)
		for (Hulk hulk : this.hulks) {
			if (hulk.scale == 2.0) {
				this.large.add(new double[] {hulk.at.x, hulk.at.y, hulk.at.z, 95.0});
			}
		}

		for (int i = 0; i < 7; i++) {
			this.large.add(new double[] {WRECK.x, WRECK.y, 880.0 + i * 135.0, 110.0});
			this.large.add(new double[] {STATION.x, STATION.y, 2720.0 + i * 130.0, i == 0 ? 90.0 : 250.0});
		}

		this.stage = Mth.clamp(from, 0, Math.max(0, this.stages.size() - 1));
		this.start(true);
	}

	private static Stage parse(String text) {
		String[] words = text.trim().split("\\s+");
		Kind kind = Kind.valueOf(words[0].toUpperCase(java.util.Locale.ROOT));
		int number = kind == Kind.ESCORT ? 3 : kind == Kind.CORE ? 4 : 0;
		int first = 1;

		if (words.length > 1 && words[1].matches("\\d+")) {
			number = Integer.parseInt(words[1]);
			first = 2;
		}

		List<List<Group>> waves = new ArrayList<>();
		List<Group> list = new ArrayList<>();
		int at = 0;

		for (int i = first; i < words.length; i++) {
			String word = words[i];
			int colon = word.indexOf(':');
			String name = colon < 0 ? word : word.substring(0, colon);
			double value = colon < 0 ? 1.0 : Double.parseDouble(word.substring(colon + 1));

			switch (name) {
				case "/" -> {
					waves.add(list);
					list = new ArrayList<>();
					at = 0;
				}
				case "wait" -> at += (int) (value * 20.0);
				case "tie", "ram" -> list.add(new Group(at, name.equals("ram") ? Ship.Kind.RAM : Ship.Kind.TIE, (int) value, ""));
				default -> {
					if (!list.isEmpty()) {
						Group g = list.removeLast();
						list.add(new Group(g.at, g.kind, g.count, name));
					}
				}
			}
		}

		if (!list.isEmpty() || waves.isEmpty()) {
			waves.add(list);
		}

		return new Stage(kind, number, waves);
	}

	/** Beams and doors in the tunnels: always the same ones, so that one can learn them. */
	private void furnish() {
		java.util.Random r = new java.util.Random(61L);

		for (double a = 150.0; a < this.wreck.length() - 90.0; a += 46.0 + r.nextInt(18)) {
			float angle = (float) (r.nextInt(8) * Math.PI / 8.0);
			float off = (r.nextBoolean() ? 1 : -1) * (2.2F + r.nextFloat() * 3.4F);
			this.wreck.bars.add(new Route.Bar(a, angle, off, 0.9F + r.nextFloat() * 0.6F));

			if (r.nextInt(3) == 0) {
				this.wreck.bars.add(new Route.Bar(a + 3.0, angle + 1.2F, off * 1.5F, 0.6F));
			}
		}

		this.wreck.gates.add(new Route.Gate(420.0, 0.5F, 6.2F, 6.2F, 100.0F, 0.0F));
		this.wreck.gates.add(new Route.Gate(735.0, 1.4F, 5.6F, 5.6F, 100.0F, 0.0F));
		double[] doors = {150.0, 232.0, 318.0, 396.0};

		for (int i = 0; i < doors.length; i++) {
			this.shaft.gates.add(new Route.Gate(doors[i], (float) (i * 0.9 + 0.2), 3.9F, 12.0F, 130.0F - i * 8.0F, i * 0.31F));
		}

		for (double a = 190.0; a < 440.0; a += 82.0) {
			this.shaft.bars.add(new Route.Bar(a, (float) (a * 0.37), a % 3 < 1 ? 4.6F : -4.4F, 1.0F));
		}

		// The way out opens when the core is gone.
		this.shaft.gates.add(new Route.Gate(this.near(this.shaft, 3258.0), 0.6F, 0.0F, 16.0F, -1.0F, 0.0F));

		for (double a = 700.0; a < this.shaft.length() - 60.0; a += 70.0) {
			this.shaft.bars.add(new Route.Bar(a, (float) (a * 0.21), a % 4 < 2 ? 4.8F : -4.8F, 1.0F));
		}
	}

	/** How far along a tunnel is at that z. */
	private double near(Route r, double z) {
		int best = 0;

		for (int i = 0; i < r.rings; i++) {
			if (Math.abs(r.at[i].z - z) < Math.abs(r.at[best].z - z)) {
				best = i;
			}
		}

		return best * Route.STEP;
	}

	// --- Stages --------------------------------------------------------------------------------------

	Kind kind() {
		return this.stages.get(this.stage).kind;
	}

	int stages() {
		return this.stages.size();
	}

	int waves() {
		return this.stages.get(this.stage).waves.size();
	}

	/** first: the fight begins (again) here, the ship is put at its place; else it flies on from the stage before. */
	private void start(boolean first) {
		Stage s = this.stages.get(this.stage);
		this.wave = 0;
		this.since = 0;
		this.rest = first ? 60 : 50;
		this.phase = 0;
		this.phaseTime = 0;
		this.torpedoes = TORPEDOES;
		this.shield = 100.0F;
		this.hull = first ? 100.0F : Math.min(100.0F, this.hull + 45.0F);
		this.route = s.kind == Kind.CANYON ? this.wreck : s.kind == Kind.CORE ? this.shaft : null;
		this.within = false;
		this.along = 20.0;
		this.count(s);

		if (first) {
			Vec3 at = switch (s.kind) {
				case CANYON -> new Vec3(-60.0, 40.0, 560.0);
				case CORE -> new Vec3(-60.0, 60.0, 2330.0);
				default -> new Vec3(0.0, 0.0, -40.0);
			};
			this.me.x = this.me.x0 = at.x;
			this.me.y = this.me.y0 = at.y;
			this.me.z = this.me.z0 = at.z;
			this.me.speed = CRUISE;
		}

		if (this.count(ship -> ship.kind == Ship.Kind.XWING) == 0) {
			this.mates();
		}

		if (s.kind == Kind.ESCORT) {
			this.freighters = s.number;

			for (int i = 0; i < s.number; i++) {
				Ship f = new Ship(Ship.Kind.FREIGHTER, false, new Vec3((i % 2 == 0 ? -1 : 1) * (16.0 + i * 4.0), -10.0 + i % 3 * 7.0, Math.max(90.0, this.me.z + 130.0) + i * 46.0), 0.0F, 0.0F);
				f.number = i % 3;
				f.speed = f.pace = 0.42;
				f.mode = Ship.Mode.LANE;
				this.ships.add(f);
			}
		} else if (s.kind == Kind.CORE) {
			this.core(s.number);
		}
	}

	private void count(Stage s) {
		this.left = 0;

		if (this.wave < s.waves.size()) {
			for (Group g : s.waves.get(this.wave)) {
				this.left += g.count;
			}
		}
	}

	private void mates() {
		for (int i = 1; i <= 2; i++) {
			Vec3 at = this.me.pos().add(i == 1 ? -16.0 : 16.0, 3.0, -12.0);
			Ship mate = new Ship(Ship.Kind.XWING, false, at, this.me.yaw, 0.0F);
			mate.number = i;
			mate.skill = 0.6F;
			mate.speed = CRUISE;
			this.ships.add(mate);
		}
	}

	private void core(int couplings) {
		double middle = this.near(this.shaft, HALL);

		for (int i = 0; i < couplings; i++) {
			double a = Math.PI * 2.0 * (i + 0.5) / couplings;
			double z = middle + (i % 2 == 0 ? -16.0 : 16.0);
			double r = this.shaft.wide(z) - 7.0;
			Ship c = new Ship(Ship.Kind.COUPLING, true, this.shaft.at(z, Math.cos(a) * r, Math.sin(a) * r), 0.0F, 0.0F);
			c.goal = CORE.subtract(c.pos()).normalize();
			c.mode = Ship.Mode.STILL;
			c.number = i;
			this.ships.add(c);
		}

		for (int i = 0; i < 4; i++) {
			// Guns in the hall ...
			double a = Math.PI * 0.5 * i;
			double z = middle + (i < 2 ? 26.0 : -4.0);
			double r = this.shaft.wide(z) - 3.4;
			this.gun(this.shaft.at(z, Math.cos(a) * r, Math.sin(a) * r), CORE);
			// ... and round the mouth.
			double b = Math.PI * 0.5 * i + 0.8;
			this.gun(new Vec3(STATION.x + Math.cos(b) * 74.0, STATION.y + Math.sin(b) * 74.0, 2684.0), new Vec3(STATION.x + Math.cos(b) * 90.0, STATION.y + Math.sin(b) * 90.0, 2600.0));
		}

		this.core = new Ship(Ship.Kind.CORE, true, CORE, 0.0F, 0.0F);
		this.core.mode = Ship.Mode.STILL;
		this.ships.add(this.core);
	}

	private void gun(Vec3 at, Vec3 to) {
		Ship g = new Ship(Ship.Kind.GUN, true, at, 0.0F, 0.0F);
		g.goal = to.subtract(at).normalize();
		g.mode = Ship.Mode.STILL;
		g.cool = 30 + this.random.nextInt(40);
		this.ships.add(g);
	}

	/** Where to go or look for now: what the arrow of the HUD points at. */
	@Nullable Mark mark() {
		Kind kind = this.kind();

		if (kind == Kind.CANYON && !this.within) {
			return new Mark(this.wreck.at(this.me.z < 780.0 ? 0.0 : 25.0), "wreck", 0xFFC46A);
		}

		if (kind == Kind.CORE) {
			if (!this.within && this.phase < 2) {
				return new Mark(this.shaft.at(this.me.z < 2600.0 ? 0.0 : 25.0), "relay", 0xFFC46A);
			}

			if (this.phase == 2 && this.core != null) {
				return new Mark(CORE, "core", 0xFF7A50);
			}

			if (this.phase == 3) {
				return new Mark(this.shaft.at(this.shaft.length()), "out", 0x8CE0FF);
			}
		}

		return null;
	}

	/** The key of what there is to do. */
	String task() {
		return switch (this.kind()) {
			case FIGHT -> "fight";
			case ESCORT -> "escort";
			case CANYON -> this.within ? "canyon" : "canyon.go";
			case CORE -> this.phase == 3 ? "core.out" : this.phase == 2 ? "core.open" : !this.within ? "core.go" : this.hall() ? "core.couplings" : "core.in";
		};
	}

	boolean hall() {
		return this.route == this.shaft && this.within && this.me.z > 3095.0 && this.me.z < 3262.0;
	}

	boolean within() {
		return this.within;
	}

	/** 0..1: how far through the tunnel. */
	float through() {
		return this.route == null || !this.within ? 0.0F : (float) Mth.clamp(this.along / this.route.length(), 0.0, 1.0);
	}

	private void next() {
		this.out.event("stage." + (this.stage + 1) + ".done");

		if (this.stage + 1 >= this.stages.size()) {
			this.won = 1;
			return;
		}

		this.stage++;
		this.start(false);
		this.out.event("stage." + (this.stage + 1));
	}

	// --- A tick --------------------------------------------------------------------------------------

	@Override
	void step(Input in) {
		if (this.time == 1) {
			this.out.event("stage." + (this.stage + 1));
		}

		this.inside = in.inside();
		this.phaseTime++;
		this.me.keep();
		this.aimYaw0 = this.aimYaw;
		this.aimPitch0 = this.aimPitch;
		this.aimYaw = Mth.wrapDegrees(in.yaw());
		this.aimPitch = Mth.clamp(in.pitch(), -72.0F, 72.0F);

		if (this.failed > 0) {
			this.boost0 = this.boost;
			this.others();

			if (++this.failed > 56) {
				this.outcome = Outcome.LOST;
			}

			return;
		}

		this.fly(this.won > 0 ? new Input(this.me.yaw, this.me.pitch * 0.9F, 1.0F, 0.0F, this.won < 40, false, false, false, false) : in);
		this.walls();
		this.guns(in);
		this.others();
		this.bumps();

		if (this.won > 0) {
			this.ending();
			return;
		}

		this.stageTick();
		this.mend();
	}

	/** The player's own ship. */
	private void fly(Input in) {
		Ship m = this.me;
		float dy = Mth.wrapDegrees(this.aimYaw - m.yaw);
		float dp = this.aimPitch - m.pitch;

		if (this.won > 0) {
			dy = 0.0F;
			dp = -m.pitch * 0.2F;
		}

		// Slow ships turn tighter.
		float tight = (float) Mth.clamp(1.5 - m.speed * 0.20, 0.76, 1.36);
		this.turnYaw += (Mth.clamp(dy * 0.17F, -TURN * tight, TURN * tight) - this.turnYaw) * 0.42F;
		this.turnPitch += (Mth.clamp(dp * 0.18F, -NOD * tight, NOD * tight) - this.turnPitch) * 0.45F;
		m.yaw = Mth.wrapDegrees(m.yaw + this.turnYaw);
		m.pitch = Mth.clamp(m.pitch + this.turnPitch, -76.0F, 76.0F);

		if (in.roll() && this.rolling == 0) {
			this.rolling = ROLL;
			this.rollWay = in.side() < -0.1F || in.side() < 0.1F && this.turnYaw < 0.0F ? -1 : 1;
			this.out.sound("voyage.flight_roll", null, 0.7, 1.0);
		}

		float bank = Mth.clamp(this.turnYaw * 11.5F + in.side() * 20.0F, -62.0F, 62.0F);

		if (this.rolling > 0) {
			this.rolling--;
			// (All round once, quickest in the middle.)
			float t0 = ease((ROLL - this.rolling - 1) / (float) ROLL);
			float t1 = ease((ROLL - this.rolling) / (float) ROLL);
			m.roll += this.rollWay * 360.0F * (t1 - t0);
		} else {
			float d = Mth.wrapDegrees(bank - m.roll);
			m.roll += d * 0.16F;
		}

		// Speed: thrust, and the boost while there is something left for it.
		boolean wants = in.boost() && this.energy > 0.0F && !this.tired;

		if (wants && !this.boosting) {
			this.out.sound("voyage.flight_boost", null, 0.8, 1.0);
		}

		this.boosting = wants;
		this.energy = Mth.clamp(this.energy + (wants ? -1.25F : 0.55F), 0.0F, 100.0F);
		this.tired = this.energy <= 0.0F || this.tired && this.energy < 25.0F;
		this.boost0 = this.boost;
		this.boost += ((wants ? 1.0F : 0.0F) - this.boost) * 0.14F;
		double tame = this.within ? 0.84 : 1.0;
		double want = (wants ? BOOST * (this.within ? 0.78 : 1.0) : in.throttle() > 0.1F ? FAST : in.throttle() < -0.1F ? SLOW : CRUISE) * tame;
		m.speed += (want - m.speed) * (wants ? 0.09 : 0.055);
		Vec3 ahead = m.ahead();
		double a = Math.toRadians(m.yaw);
		Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
		double slide = in.side() * (this.rolling > 0 ? 1.25 : 0.62) + (this.rolling > 0 && Math.abs(in.side()) < 0.1F ? this.rollWay * 0.75 : 0.0);
		Vec3 to = ahead.scale(m.speed).add(right.scale(slide));
		// It slides a little out of its turns.
		this.speed = this.speed.lerp(to, 0.24);
		m.x += this.speed.x;
		m.y += this.speed.y;
		m.z += this.speed.z;
		this.sway0 = this.sway;
		this.lift0 = this.lift;
		this.sway += (this.turnYaw * 0.45F + in.side() * 0.5F - this.sway) * 0.14F;
		this.lift += (this.turnPitch * 0.36F - this.lift) * 0.14F;

		if (this.hull < 45.0F && this.time % 3 == 0) {
			this.sparks.trail(m.pos().subtract(ahead.scale(3.0)), this.speed.scale(0.3), 0.9);
		}
	}

	private static float ease(float t) {
		return t * t * (3.0F - 2.0F * t);
	}

	/** Tunnels and hulls. */
	private void walls() {
		Ship m = this.me;

		if (this.spared > 0) {
			this.spared--;
		}

		if (this.scrape > 0) {
			this.scrape--;
		}

		if (this.route != null) {
			Route r = this.route;
			Route.Place before = r.place(new Vec3(m.x0, m.y0, m.z0), this.along);
			Route.Place p = r.place(m.pos(), this.along);

			if (!this.within) {
				if (p.along() > 4.0 && p.along() < 60.0 && p.out() < r.wide(p.along())) {
					this.within = true;
					this.along = p.along();
					this.phase = Math.max(1, this.phase);
					this.phaseTime = 0;
					this.leaveMates();
					this.out.event(r == this.wreck ? "canyon.in" : "core.in");
				}
			} else {
				this.along = p.along();

				if (p.along() < 3.0) {
					this.within = false;
				} else if (p.along() > r.length() - 6.0) {
					this.within = false;
					this.through(r);
					return;
				} else {
					this.inTunnel(r, before, p);
					return;
				}
			}
		}

		for (Hulk hulk : this.hulks) {
			Vec3 out = hulk.touch(m.pos(), SIZE);

			if (out != null) {
				Vec3 n = out.normalize();
				m.x += out.x;
				m.y += out.y;
				m.z += out.z;
				this.bounce(n, 14.0F);
			}
		}
	}

	private void inTunnel(Route r, Route.Place before, Route.Place p) {
		Ship m = this.me;
		double[] hit = r.touch(before, p, SIZE, this.time);

		if (hit == null) {
			return;
		}

		if (hit[2] < 0.5) {
			// Along the wall: back to where there is room, sparks fly.
			double room = r.wide(p.along()) - SIZE - 0.6;
			double k = room / p.out();
			Vec3 at = r.at(p.along(), p.left() * k, p.up() * k);
			Vec3 n = at.subtract(m.pos()).normalize();
			m.x = at.x;
			m.y = at.y;
			m.z = at.z;
			this.bounce(n, 5.0F);
		} else if (this.spared == 0) {
			// A beam or a door: that hurts, and throws it aside.
			this.spared = 26;
			Vec3 n = r.at(p.along(), p.left() + hit[0], p.up() + hit[1]).subtract(r.at(p.along(), p.left(), p.up())).normalize();
			this.speed = this.speed.scale(0.45).add(n.scale(0.9));
			m.speed *= 0.5;
			this.sparks.hit(m.pos().add(m.ahead().scale(3.0)), Vec3.ZERO, 0xFFC880, false);
			this.sparks.shower(m.pos().add(m.ahead().scale(2.0)), this.speed.scale(0.7), 22);
			this.out.sound("voyage.flight_crash", null, 1.0, 1.0);
			this.wound(30.0F * this.hard, null);
			this.out.shake(0.9, 16);
		}
	}

	/** It touches something large: turned away from it, a little hurt. */
	private void bounce(Vec3 n, float much) {
		double into = this.speed.dot(n);

		if (into < 0.0) {
			this.speed = this.speed.subtract(n.scale(into * 1.25));
		}

		Vec3 at = this.me.pos().subtract(n.scale(SIZE));
		this.sparks.shower(at, this.speed.scale(0.75).add(n.scale(0.1)), 5);

		if (this.scrape == 0) {
			this.scrape = 9;
			this.out.sound("voyage.flight_scrape", null, 0.8, 0.9 + this.random.nextDouble() * 0.2);
			this.out.shake(0.22, 8);
			this.wound(much, null);
		}
	}

	private void through(Route r) {
		if (r == this.wreck) {
			this.out.event("canyon.out");
			this.next();
			this.mates();
		} else if (this.phase == 3) {
			this.next();
		}
	}

	/** The mates do not come into the tunnels: they turn away before them. */
	private void leaveMates() {
		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.XWING) {
				ship.mode = Ship.Mode.SCRIPT;
				ship.timer = 0;
			} else if (ship.kind == Ship.Kind.TIE && ship.mode != Ship.Mode.LANE) {
				ship.mode = Ship.Mode.SCRIPT;
				ship.timer = 0;
			}
		}
	}

	private void guns(Input in) {
		if (this.won > 0) {
			return;
		}

		boolean shot = in.fire() && !this.hot && this.time % 3 == 0;
		this.warm(shot, 5.2F, in.fire() && !this.hot ? 0.0F : 2.1F);
		Vec3 eye = this.eye(1.0F).at();
		Vec3 way = Vec3.directionFromRotation(this.aimPitch, this.aimYaw);
		// Not much further round than the nose points.
		Vec3 nose = this.me.ahead();
		double off = Math.toDegrees(Math.acos(Mth.clamp(way.dot(nose), -1.0, 1.0)));

		if (off > 16.0) {
			way = nose.lerp(way, 16.0 / off).normalize();
		}

		if (shot) {
			Vec3 to = this.assist(eye, way);
			int pair = this.shots++ & 1;
			double roll = Math.toRadians(this.me.roll);
			double a = Math.toRadians(this.me.yaw);
			Vec3 flat = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
			Vec3 high = flat.cross(nose);
			Vec3 right = flat.scale(Math.cos(roll)).subtract(high.scale(Math.sin(roll)));
			Vec3 up = high.scale(Math.cos(roll)).add(flat.scale(Math.sin(roll)));

			for (int side = -1; side <= 1; side += 2) {
				Vec3 at = this.me.pos().add(nose.scale(3.4)).add(right.scale(side * 6.0)).add(up.scale((pair == 0 ? 1 : -1) * side * 1.35));
				Bolt bolt = this.shoot(null, at, to.subtract(at), GUN, 8.0F, false, RED_BOLT);
				bolt.life = 34;
				bolt.longer = 5.0F;
				bolt.along = this.along;
			}

			this.out.sound("voyage.flight_xwing_gun", null, 0.5, 0.95 + this.random.nextDouble() * 0.1);
		}

		// Torpedoes: hold the eye on something until it is caught.
		Ship best = null;
		double least = 10.0;

		for (Ship ship : this.ships) {
			if (!ship.foe || ship.dead || ship.dying > 0 || ship.kind == Ship.Kind.CORE && this.phase != 2) {
				continue;
			}

			Vec3 d = ship.pos().subtract(eye);
			double far = d.length();
			double o = Math.toDegrees(Math.acos(Mth.clamp(d.dot(way) / Math.max(1.0E-3, far), -1.0, 1.0))) - (ship == this.lock ? 3.0 : 0.0);

			if (far < 280.0 && o < least) {
				least = o;
				best = ship;
			}
		}

		if (best != this.lock) {
			this.lock = best;
			this.locked = 0.0F;
		} else if (best != null && this.torpedoes > 0 && this.locked < 1.0F) {
			this.locked = Math.min(1.0F, this.locked + 1.0F / 22.0F);

			if (this.locked >= 1.0F) {
				this.out.sound("voyage.flight_lock", null, 0.6, 1.0);
			}
		}

		if (in.torpedo() && !this.held && this.torpedoes > 0 && this.lock != null && this.locked >= 1.0F) {
			this.torpedoes--;
			Bolt bolt = this.shoot(null, this.me.pos().add(nose.scale(2.0)).add(0.0, -0.4, 0.0), nose, 2.6 + this.me.speed, 90.0F, false, 0xFFC890);
			bolt.torpedo = true;
			bolt.target = this.lock;
			bolt.life = 120;
			bolt.along = this.along;
			this.locked = 0.0F;
			this.out.sound("voyage.flight_torpedo", null, 0.9, 1.0);
			this.out.shake(0.12, 6);
		}

		this.held = in.torpedo();
	}

	private Vec3 assist(Vec3 eye, Vec3 way) {
		Ship best = null;
		double least = 4.6 - (this.hard - 1.0) * 2.4;

		for (Ship ship : this.ships) {
			if (!ship.foe || ship.dying > 0) {
				continue;
			}

			Vec3 lead = lead(this.me.pos(), ship.pos(), ship.moved(), GUN).subtract(eye);
			double off = Math.toDegrees(Math.acos(Mth.clamp(lead.normalize().dot(way), -1.0, 1.0)));
			// (Whoever aims at it directly means it too.)
			Vec3 here = ship.pos().subtract(eye);
			off = Math.min(off, Math.toDegrees(Math.acos(Mth.clamp(here.normalize().dot(way), -1.0, 1.0))) * 1.25);

			if (off < least && lead.length() < 300.0) {
				least = off;
				best = ship;
			}
		}

		return best == null ? eye.add(way.scale(190.0)) : lead(this.me.pos(), best.pos(), best.moved(), GUN);
	}

	private void mend() {
		if (this.hurt > 100 && this.shield < 100.0F) {
			this.shield = Math.min(100.0F, this.shield + 0.55F);

			if (this.shield >= 30.0F) {
				this.shieldTold = false;
			}
		}
	}

	private void wound(float much, @Nullable Vec3 from) {
		if (this.failed > 0 || this.outcome != Outcome.GOING || this.won > 0) {
			return;
		}

		this.hurt = 0;
		this.hurtFrom = from;
		float through = Math.max(0.0F, much - this.shield);
		this.shield = Math.max(0.0F, this.shield - much);
		this.hull -= through;
		this.out.sound(through > 0.0F ? "voyage.flight_hull" : "voyage.flight_shield", null, Math.min(1.0, 0.5 + much * 0.03), 0.9 + this.random.nextDouble() * 0.2);
		this.out.shake(Math.min(0.5, 0.06 + much * 0.018), 7);

		if (this.shield <= 0.0F && !this.shieldTold) {
			this.shieldTold = true;
			this.out.event("shield.gone");
			this.out.sound("voyage.flight_alarm", null, 0.6, 1.1);
		}

		if (this.hull <= 0.0F) {
			this.fall();
		}
	}

	@Override
	void lose() {
		if (this.failed == 0) {
			this.fall();
		}
	}

	private void fall() {
		this.hull = 0.0F;
		this.failed = 1;
		this.out.event("lost");
		this.sparks.blast(this.me.pos(), this.speed.scale(0.4), 6.0);
		this.sparks.blast(this.me.pos().add(this.me.ahead().scale(3.0)), this.speed.scale(0.6), 3.5);
		this.out.shake(1.1, 36);
		this.out.sound("voyage.flight_blast", null, 1.0, 0.7);
	}

	@Override
	boolean hitsPlayer(Bolt bolt, Vec3 a, Vec3 b) {
		if (this.failed > 0 || near(a, b, this.me.pos()) > 3.0) {
			return false;
		}

		if (this.rolling > 2 && this.random.nextInt(5) < 4) {
			// Turned aside: it flies on somewhere else.
			bolt.move = bolt.move.scale(-0.4).add(new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(2.5));
			bolt.foe = false;
			bolt.damage = 4.0F;
			this.sparks.hit(this.me.pos(), this.speed, bolt.colour, true);
			return false;
		}

		Vec3 at = this.me.pos().subtract(bolt.move.normalize().scale(1.6));
		this.sparks.hit(at, this.speed, this.shield > 0.0F ? 0x9CE8FF : bolt.colour, this.shield > 0.0F);
		this.wound(bolt.damage, bolt.from == null ? at : bolt.from.pos());
		return true;
	}

	@Override
	boolean blocked(Bolt bolt, Vec3 a, Vec3 b) {
		if (bolt.torpedo && bolt.age < 4) {
			return false;
		}

		if (this.within && this.route != null) {
			Route.Place from = this.route.place(a, bolt.along);
			Route.Place p = this.route.place(b, from.along());
			bolt.along = p.along();

			if (p.along() > 1.0 && p.along() < this.route.length() - 1.0) {
				double[] hit = this.route.touch(from, p, 0.2, this.time);

				if (hit != null) {
					Vec3 at = hit[2] > 0.5 ? a : this.route.at(p.along(), p.left() / p.out() * (this.route.wide(p.along()) - 0.8), p.up() / p.out() * (this.route.wide(p.along()) - 0.8));
					this.sparks.hit(at, Vec3.ZERO, bolt.colour, false);
					return true;
				}
			}

			return false;
		}

		for (Hulk hulk : this.hulks) {
			if (hulk.touch(b, 0.0) != null) {
				this.sparks.hit(b, Vec3.ZERO, bolt.colour, false);
				return true;
			}
		}

		return false;
	}

	@Override
	void strike(Ship ship, float damage, Vec3 at, boolean mine, boolean torpedo) {
		if (ship.kind == Ship.Kind.CORE && this.phase != 2) {
			// Nothing gets through to it yet.
			this.sparks.hit(at, Vec3.ZERO, 0x8CE0FF, true);
			ship.hit = 0;
			return;
		}

		if (ship.kind == Ship.Kind.XWING) {
			// (The mates come home.)
			ship.health = Math.max(ship.health - damage, 14.0F);
			this.sparks.hit(at, ship.moved(), GREEN_BOLT, true);
			return;
		}

		if (ship.kind == Ship.Kind.FREIGHTER && ship.health > ship.most * 0.5F && ship.health - damage <= ship.most * 0.5F) {
			this.out.event("freighter.hit");
		}

		super.strike(ship, damage, at, mine, torpedo);
	}

	@Override
	void burst(Ship ship) {
		super.burst(ship);

		if (ship.kind == Ship.Kind.FREIGHTER) {
			this.freighters--;
			this.out.event("freighter.lost");
		} else if (ship.kind == Ship.Kind.COUPLING) {
			this.out.shake(0.35, 12);
			this.sparks.flash(ship.pos(), 12.0, 0x9CE8FF, 12);
			int more = this.count(s -> s.kind == Ship.Kind.COUPLING);
			this.out.event("coupling." + more);

			if (more == 0 && this.phase < 2) {
				this.phase = 2;
				this.phaseTime = 0;
				this.torpedoes = Math.max(this.torpedoes, 2);
				this.out.event("core.open");
				this.out.sound("voyage.flight_alarm", null, 0.9, 0.7);
			}
		} else if (ship.kind == Ship.Kind.CORE) {
			this.phase = 3;
			this.phaseTime = 0;
			this.fire = this.near(this.shaft, HALL) - 40.0;
			this.out.event("core.hit");
			this.out.shake(1.4, 60);
			this.out.flash(0.8, 0xFFD8A0);
			this.sparks.flash(CORE, 70.0, 0xFFE8C0, 26);
			this.sparks.ring(CORE, 12.0, 3.2, 0x9CE8FF, 34);
			this.sparks.ring(CORE, 8.0, 2.2, 0xFFC070, 40);

			for (int i = 0; i < 6; i++) {
				this.sparks.blast(CORE.add((this.random.nextDouble() - 0.5) * 40.0, (this.random.nextDouble() - 0.5) * 40.0, (this.random.nextDouble() - 0.5) * 40.0), Vec3.ZERO, 8.0 + this.random.nextDouble() * 7.0);
			}

			for (Ship other : this.ships) {
				if (other.kind == Ship.Kind.GUN) {
					other.dying = 6 + this.random.nextInt(30);
				}
			}
		}
	}

	// --- What a stage wants --------------------------------------------------------------------------

	private void stageTick() {
		Stage s = this.stages.get(this.stage);

		switch (s.kind) {
			case FIGHT, ESCORT -> {
				if (s.kind == Kind.ESCORT && this.freighters <= 0 && !this.lost) {
					this.lost = true;
					this.out.event("convoy.lost");
					this.failed = 1;
					return;
				}

				if (this.rest > 0) {
					this.rest--;
					return;
				}

				if (this.wave >= s.waves.size()) {
					this.next();
					return;
				}

				if (this.since == 0) {
					this.out.event("stage." + (this.stage + 1) + ".wave." + (this.wave + 1));
				}

				for (Group g : s.waves.get(this.wave)) {
					if (g.at == this.since) {
						this.come(g);
					}
				}

				this.since++;

				if (this.left <= 0 && this.count(x -> x.foe && x.dying == 0) == 0) {
					this.wave++;
					this.since = 0;
					this.rest = this.wave >= s.waves.size() ? 70 : 60;
					this.count(s);

					if (this.wave >= s.waves.size() && s.kind == Kind.ESCORT) {
						this.jump();
					}
				}
			}
			case CANYON -> {
				if (this.within) {
					this.hunters(s);
				}
			}
			case CORE -> {
				if (this.phase == 1 && this.hall()) {
					this.phaseTime = 0;
					this.phase = 1;

					if (this.core != null && this.core.number == 0) {
						this.core.number = 1;
						this.out.event("core.hall");
					}
				}

				if (this.within && this.phase < 3 && !this.hall()) {
					this.hunters(s);
				}

				if (this.phase == 3) {
					this.escape();
				}
			}
		}
	}

	/** The freighters are through: they are gone in a flash of light. */
	private void jump() {
		this.out.event("convoy.safe");
		int i = 0;

		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.FREIGHTER) {
				ship.mode = Ship.Mode.SCRIPT;
				ship.timer = -i++ * 12;
			}
		}
	}

	private void come(Group g) {
		float base = this.me.yaw + switch (g.side) {
			case "left" -> -75.0F;
			case "right" -> 75.0F;
			case "behind" -> 180.0F;
			case "above", "front" -> 0.0F;
			default -> this.random.nextFloat() * 140.0F - 70.0F;
		};
		float high = g.side.equals("above") ? -58.0F : -10.0F + this.random.nextFloat() * 24.0F;
		Vec3 middle = this.me.pos();

		for (int i = 0; i < g.count; i++) {
			Vec3 at = middle.add(Vec3.directionFromRotation(high + i % 2 * 5.0F, base + (i - (g.count - 1) * 0.5F) * 7.0F).scale(310.0 + i * 16.0));

			for (double[] l : this.large) {
				Vec3 c = new Vec3(l[0], l[1], l[2]);
				Vec3 d = at.subtract(c);

				if (d.length() < l[3] + 20.0) {
					at = c.add(d.normalize().scale(l[3] + 40.0));
				}
			}

			Vec3 to = middle.subtract(at);
			Ship ship = new Ship(g.kind, true, at, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), 0.0F);
			ship.number = i;
			ship.speed = ship.pace = 3.2;
			ship.skill = 0.30F + 0.4F * this.random.nextFloat() + (this.hard - 1.0F) * 0.4F;
			ship.mode = Ship.Mode.CHASE;
			ship.target = this.prey(ship);
			ship.cool = 30;
			this.ships.add(ship);
			this.left--;

			if (g.kind == Ship.Kind.RAM && i == 0) {
				this.out.event("ram");
			}
		}

		this.out.sound("voyage.tie_pass", middle.add(Vec3.directionFromRotation(high, base).scale(50.0)), 1.1, 0.9);
	}

	private @Nullable Ship prey(Ship foe) {
		if (this.kind() == Kind.ESCORT && (foe.kind == Ship.Kind.RAM || foe.number % 3 != 0)) {
			Ship best = null;

			for (Ship ship : this.ships) {
				if (ship.kind == Ship.Kind.FREIGHTER && ship.dying == 0 && !ship.dead && (best == null || ship.distance(foe) + ship.id % 2 * 60.0 < best.distance(foe) + best.id % 2 * 60.0)) {
					best = ship;
				}
			}

			return best;
		}

		return null;
	}

	/** Those who follow into the tunnel: some behind, some that come from ahead of one and flee. */
	private void hunters(Stage s) {
		if (this.wave >= s.waves.size()) {
			return;
		}

		this.since++;
		int out = this.count(x -> x.mode == Ship.Mode.LANE && x.foe);

		if (this.left <= 0 || out > 1 || this.since < 70 || this.along > this.route.length() - 260.0) {
			return;
		}

		this.since = -60;
		this.left--;
		boolean behind = this.left % 2 == 0 && this.along > 60.0;
		double at = this.along + (behind ? -52.0 : 150.0);
		Ship ship = new Ship(Ship.Kind.TIE, true, this.route.at(at), this.me.yaw, 0.0F);
		ship.mode = Ship.Mode.LANE;
		ship.along = at;
		ship.number = behind ? 1 : 0;
		ship.speed = behind ? 2.4 : 1.2;
		ship.cool = 50;
		ship.skill = 0.4F;
		this.ships.add(ship);

		if (behind) {
			this.out.event("hunter");
		}

		this.out.sound("voyage.tie_pass", ship.pos(), 1.2, 1.0);
	}

	/** Out, with the fire behind. */
	private void escape() {
		this.shaft.exit = Math.min(1.0F, this.shaft.exit + 0.035F);

		if (this.phaseTime == 26) {
			this.out.event("escape");
		}

		double pace = this.phaseTime < 50 ? 0.6 : 1.55 + 0.2 * this.hard;
		// (It never lets one get quite away, nor is it a wall.)
		this.fire = Math.max(this.fire + pace, this.along - 150.0);

		if (this.phaseTime % 5 == 0) {
			double a = this.fire + this.random.nextDouble() * 20.0;

			if (a < this.shaft.length() - 10.0) {
				double turn = this.random.nextDouble() * Math.PI * 2.0;
				double r = this.shaft.wide(a) * 0.7;
				this.sparks.blast(this.shaft.at(a, Math.cos(turn) * r, Math.sin(turn) * r), this.shaft.way(a).scale(1.1), 3.0 + this.random.nextDouble() * 1.6);
			}
		}

		if (this.phaseTime % 22 == 0) {
			this.out.shake(0.25, 14);
			this.out.sound("voyage.flight_blast", this.shaft.at(this.fire), 1.2, 0.6);
			// Something bursts ahead too.
			double a = Math.min(this.shaft.length() - 8.0, this.along + 50.0 + this.random.nextDouble() * 40.0);
			double turn = this.random.nextDouble() * Math.PI * 2.0;
			this.sparks.blast(this.shaft.at(a, Math.cos(turn) * 11.0, Math.sin(turn) * 11.0), Vec3.ZERO, 3.0);
		}

		if (this.fire > this.along - 4.0 && this.time % 6 == 0) {
			this.wound(13.0F * this.hard, this.shaft.at(this.fire - 10.0));
		}
	}

	/** Out of it, and everything behind one goes up. */
	private void ending() {
		if (this.won == 1 && this.kind() == Kind.CORE) {
			this.out.event("out");
		}

		if (this.kind() == Kind.CORE) {
			if (this.won == 26) {
				this.out.flash(1.0, 0xFFE4C0);
				this.out.sound("voyage.flight_blast", null, 1.0, 0.45);
				this.out.shake(1.0, 50);
				this.sparks.flash(STATION, 620.0, 0xFFE8C8, 60);
				this.sparks.ring(STATION, 60.0, 14.0, 0x9CD8FF, 70);
				this.sparks.ring(STATION, 40.0, 9.0, 0xFFC070, 80);
			}

			if (this.won >= 20 && this.won < 90 && this.won % 3 == 0) {
				this.sparks.blast(STATION.add((this.random.nextDouble() - 0.5) * 300.0, (this.random.nextDouble() - 0.5) * 300.0, 380.0 - this.random.nextDouble() * 500.0), Vec3.ZERO, 34.0 + this.random.nextDouble() * 40.0);
			}
		}

		if (++this.won > (this.kind() == Kind.CORE ? 130 : 60)) {
			this.outcome = Outcome.WON;
		}
	}

	// --- The others ----------------------------------------------------------------------------------

	private void others() {
		int busy = 0;

		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.dead) {
				continue;
			}

			if (ship.dying > 0 && ship.mode != Ship.Mode.STILL) {
				ship.go();
				continue;
			}

			switch (ship.mode) {
				case LANE -> {
					if (ship.kind == Ship.Kind.FREIGHTER) {
						ship.go();
						ship.roll = 2.0F * Mth.sin(ship.age * 0.03F + ship.id);
						ship.y += Math.sin(ship.age * 0.021 + ship.id) * 0.012;
					} else {
						this.lane(ship);
					}
				}
				case STILL -> this.still(ship);
				case SCRIPT -> this.script(ship);
				default -> {
					if (ship.foe) {
						busy = this.fighter(ship, busy);
					} else {
						this.mate(ship);
					}
				}
			}
		}
	}

	private void script(Ship ship) {
		ship.timer++;

		if (ship.kind == Ship.Kind.FREIGHTER) {
			if (ship.timer > 0) {
				ship.pace = 0.6 + Math.pow(ship.timer * 0.045, 4.0);
				ship.speed = ship.pace;
			}

			ship.go();

			if (ship.timer == 58) {
				this.sparks.flash(ship.pos(), 16.0, 0xCFE8FF, 10);
				this.sparks.ring(ship.pos(), 4.0, 2.0, 0x9CD8FF, 12);
				this.out.sound("voyage.flight_jump", ship.pos(), 1.0, 1.0);
				ship.dead = true;
			}

			return;
		}

		// A fighter that turns away from the mouth.
		ship.pace = 3.0;
		ship.steer(new Vec3(ship.id % 2 == 0 ? 0.7 : -0.7, 0.8, 0.2), 2.6F);
		ship.go();

		if (ship.timer > 90) {
			ship.dead = true;
			this.ships.remove(ship);
		}
	}

	/** Two of the player's own side: beside them, and at the enemy when there is one. */
	private void mate(Ship ship) {
		Ship foe = null;

		for (Ship other : this.ships) {
			if (other.foe && other.dying == 0 && (other.kind == Ship.Kind.TIE || other.kind == Ship.Kind.RAM) && other != this.lock && other.distance(this.me) < 330.0
					&& (foe == null || other.distance(ship) < foe.distance(ship))) {
				foe = other;
			}
		}

		double side = ship.number == 1 ? -1.0 : 1.0;

		if (foe == null || ship.distance(this.me) > 260.0) {
			double a = Math.toRadians(this.me.yaw);
			Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
			Vec3 at = this.me.pos().add(right.scale(side * 17.0)).add(this.me.ahead().scale(13.0)).add(0.0, 3.5 + Math.sin(ship.age * 0.03 + ship.id), 0.0);
			Vec3 to = at.subtract(ship.pos());
			double far = to.length();
			double before = to.dot(this.me.ahead());
			ship.steer(to.add(this.me.ahead().scale(70.0)), 4.0F);
			ship.pace = Mth.clamp(this.me.speed + before * 0.05, 0.5, 5.5);
			ship.speed += (ship.pace - ship.speed) * 0.10;
			ship.go();

			if (far < 30.0) {
				// (Gently to its place, whatever the angles say.)
				ship.x += to.x * 0.03;
				ship.y += to.y * 0.03;
				ship.z += to.z * 0.03;
			}
		} else {
			double far = ship.distance(foe);
			Vec3 to = lead(ship.pos(), foe.pos(), foe.moved(), 8.0).subtract(ship.pos());

			if (ship.timer > 0) {
				ship.timer--;
				ship.steer(ship.goal == null ? to : ship.goal.subtract(ship.pos()), 3.0F);
			} else {
				ship.steer(to, 3.3F);

				if (far < 26.0) {
					ship.timer = 45;
					ship.goal = ship.pos().add(ship.ahead().scale(140.0)).add(side * 60.0, 40.0, 0.0);
				}
			}

			ship.pace = far > 90.0 ? 3.0 : 2.0;
			this.keepOff(ship);
			ship.go();

			if (--ship.cool < 0 && far < 150.0 && ship.off(foe.pos()) < 9.0) {
				Vec3 miss = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(3.4);
				Vec3 at = ship.pos().add(ship.ahead().scale(3.0));
				Bolt bolt = this.shoot(ship, at, lead(at, foe.pos(), foe.moved(), 8.0).add(miss).subtract(at), 8.0, 4.0F, false, RED_BOLT);
				bolt.life = 26;
				ship.cool = ship.burst++ % 5 == 4 ? 34 : 4;
			}
		}

		ship.health = Math.min(ship.most, ship.health + 0.1F);
	}

	/** Steers past the large things. */
	private void keepOff(Ship ship) {
		for (double[] l : this.large) {
			Vec3 d = ship.pos().subtract(l[0], l[1], l[2]);
			double room = d.length() - l[3];

			if (room < 40.0) {
				Vec3 away = d.normalize();
				Vec3 on = ship.ahead();
				double into = on.dot(away);

				if (into < 0.4) {
					ship.steer(on.subtract(away.scale(into)).add(away.scale(0.5 + (40.0 - room) * 0.03)), 4.4F);
				}

				if (room < 2.0) {
					ship.x += away.x * (2.0 - room) * 0.2;
					ship.y += away.y * (2.0 - room) * 0.2;
					ship.z += away.z * (2.0 - room) * 0.2;
				}
			}
		}
	}

	/** One of the enemy's in the open. busy: how many are at the player already. */
	private int fighter(Ship ship, int busy) {
		Ship prey = ship.target;

		if (prey != null && (prey.dead || prey.dying > 0 || prey.mode == Ship.Mode.SCRIPT)) {
			prey = ship.target = this.prey(ship);
		}

		Vec3 at = prey == null ? this.me.pos() : prey.pos();
		Vec3 moved = prey == null ? this.speed : prey.moved();
		double far = ship.distance(at);
		double toMe = ship.distance(this.me);

		if (ship.kind == Ship.Kind.RAM) {
			double sway = Math.min(16.0, far * 0.12);
			Vec3 aim = lead(ship.pos(), at, moved, Math.max(1.5, ship.speed)).add(Math.sin(ship.age * 0.09 + ship.id) * sway, Math.cos(ship.age * 0.07 + ship.id) * sway, 0.0);
			ship.pace = prey == null ? 2.6 + 0.3 * this.hard : 1.9 + 0.2 * this.hard;
			ship.steer(aim.subtract(ship.pos()), prey == null ? 2.1F : 3.6F);
			ship.go();

			if (far < (prey == null ? 5.5 : 13.0)) {
				this.burst(ship);

				if (prey == null) {
					this.wound(58.0F * this.hard, ship.pos());
					this.out.shake(1.0, 24);
				} else {
					this.strike(prey, 95.0F * this.hard, prey.pos().lerp(ship.pos(), 0.6), false, true);
				}
			} else if (this.time % 14 == 0 && prey == null && far < 200.0) {
				this.out.sound("voyage.flight_alarm", null, 0.5, 1.0 + 0.4 * (1.0 - far / 200.0));
			}

			return busy;
		}

		// Someone is on its tail: it dodges.
		if (ship.mode == Ship.Mode.CHASE && ship.hit < 4 && this.random.nextInt(3) > 0) {
			ship.mode = Ship.Mode.EVADE;
			ship.timer = 34 + this.random.nextInt(30);
			ship.goal = null;
		}

		switch (ship.mode) {
			case CHASE -> {
				boolean mine = prey == null;
				boolean turn = !mine || busy < 1 + Math.round(this.hard);

				if (mine) {
					busy++;
				}

				if (turn) {
					Vec3 aim = lead(ship.pos(), at, moved, 6.0);
					ship.pace = far > 170.0 ? 3.5 : far > 70.0 ? 2.5 : mine ? Mth.clamp(this.me.speed * 0.92, 1.1, 2.6) : 1.7;
					ship.steer(aim.subtract(ship.pos()), 2.3F + ship.skill * 0.9F);
					this.fire(ship, at, moved, far, mine);
				} else {
					// Not its turn: it crosses before the player, where they can get at it.
					Vec3 cross = this.me.pos().add(this.me.ahead().scale(120.0)).add(Math.sin(this.time * 0.03 + ship.id * 2.0) * 70.0, Math.cos(this.time * 0.023 + ship.id) * 34.0, 0.0);
					ship.pace = Mth.clamp(this.me.speed + (120.0 - ship.pos().subtract(this.me.pos()).dot(this.me.ahead())) * 0.02, 1.2, 3.8);
					ship.steer(cross.subtract(ship.pos()), 3.0F);
				}

				if (far < 24.0 && turn || ++ship.timer > (mine ? 190 : 300)) {
					ship.mode = Ship.Mode.AWAY;
					ship.timer = 34 + this.random.nextInt(40);
					Vec3 on = ship.ahead();
					ship.goal = ship.pos().add(on.scale(130.0)).add((this.random.nextDouble() - 0.5) * 150.0, (this.random.nextDouble() - 0.4) * 90.0, (this.random.nextDouble() - 0.5) * 60.0);

					if (toMe < 40.0) {
						this.out.sound("voyage.tie_pass", ship.pos(), 1.3, 0.92 + this.random.nextDouble() * 0.2);
					}
				}
			}
			case EVADE -> {
				if (ship.goal == null || ship.timer % 15 == 0) {
					Vec3 on = ship.ahead();
					ship.goal = ship.pos().add(on.scale(70.0)).add((this.random.nextDouble() - 0.5) * 130.0, (this.random.nextDouble() - 0.5) * 110.0, (this.random.nextDouble() - 0.5) * 130.0);
				}

				ship.pace = 2.7;
				ship.steer(ship.goal.subtract(ship.pos()), 3.6F);

				if (--ship.timer <= 0) {
					ship.mode = Ship.Mode.CHASE;
					ship.timer = 0;
				}
			}
			default -> {
				ship.pace = 2.7;
				ship.steer(ship.goal == null ? ship.ahead() : ship.goal.subtract(ship.pos()), 2.6F);

				if (--ship.timer <= 0) {
					ship.mode = Ship.Mode.CHASE;
					ship.timer = 0;
					ship.target = this.prey(ship);
				}
			}
		}

		if (toMe > 420.0) {
			ship.pace = 4.6;
			ship.steer(this.me.pos().subtract(ship.pos()), 3.4F);
		}

		this.keepOff(ship);
		ship.go();
		return busy;
	}

	private void fire(Ship ship, Vec3 at, Vec3 moved, double far, boolean mine) {
		if (--ship.cool > 0 || far > 165.0 || far < 12.0 || ship.off(at) > 11.0 || this.won > 0) {
			return;
		}

		if (ship.burst <= 0) {
			ship.burst = 3 + this.random.nextInt(3);
		}

		Vec3 from = ship.pos().add(ship.ahead().scale(1.8));
		double miss = (1.15 - ship.skill) * (1.6 + far * 0.035);
		Vec3 to = lead(from, at, moved, 6.0).add(new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(miss));
		Bolt bolt = this.shoot(ship, from, to.subtract(from), 6.0, mine ? 8.0F * this.hard : 7.0F * this.hard, true, GREEN_BOLT);
		bolt.life = 34;
		bolt.size = 0.14F;
		bolt.along = ship.along;
		this.out.sound("voyage.flight_tie_gun", from, 0.9, 0.9 + this.random.nextDouble() * 0.2);

		if (--ship.burst > 0) {
			ship.cool = 4;
		} else {
			ship.cool = (int) ((28 + this.random.nextInt(34)) / this.hard);
		}
	}

	/** One of the enemy's in the tunnel. number 1: behind the player; 0: before them. */
	private void lane(Ship ship) {
		if (this.route == null) {
			ship.dead = true;
			return;
		}

		double gap = ship.along - this.along;

		if (ship.number == 1) {
			ship.pace = Mth.clamp(this.me.speed + (-34.0 - gap) * 0.05, 0.8, 3.4);
			this.fire(ship, this.me.pos(), this.speed, Math.abs(gap), true);

			if (++ship.timer > 200) {
				// Past the player, and before them from now on.
				ship.number = 0;
				ship.timer = 0;
			}
		} else {
			ship.pace = gap < 14.0 ? this.me.speed + 1.4 : Mth.clamp(this.me.speed + (46.0 - gap) * 0.035, 0.75, 3.4);
		}

		ship.speed += (ship.pace - ship.speed) * 0.10;
		double before = ship.along;
		ship.along += ship.speed;

		if (ship.along > this.route.length() - 4.0 || ship.along < 6.0) {
			ship.dead = true;
			this.ships.remove(ship);
			return;
		}

		double[] lane = this.route.lane(ship.along + 6.0);
		double wide = ship.number == 0 && Math.abs(gap) < 12.0 ? 5.0 : 2.2;
		double wl = lane[0] + Math.sin(ship.age * 0.08 + ship.id) * wide;
		double wu = lane[1] + Math.cos(ship.age * 0.06 + ship.id * 2.0) * wide;
		ship.left += (wl - ship.left) * 0.16;
		ship.up += (wu - ship.up) * 0.16;
		Vec3 at = this.route.at(ship.along, ship.left, ship.up);
		Vec3 way = at.subtract(ship.pos());
		ship.x = at.x;
		ship.y = at.y;
		ship.z = at.z;

		if (way.lengthSqr() > 0.01) {
			float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
			float turn = Mth.wrapDegrees(yaw - ship.yaw);
			ship.yaw = Mth.wrapDegrees(ship.yaw + turn * 0.4F);
			ship.pitch += ((float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())) - ship.pitch) * 0.4F;
			ship.roll += (Mth.clamp(turn * 9.0F, -60.0F, 60.0F) - ship.roll) * 0.15F;
		}

		// Not all of them know the way.
		for (Route.Bar bar : this.route.bars) {
			if (bar.along() > before && bar.along() <= ship.along && this.random.nextInt(ship.number == 1 ? 9 : 24) == 0) {
				this.burst(ship);
				this.out.event("hunter.crash");
				return;
			}
		}
	}

	private void still(Ship ship) {
		if (ship.dying > 0) {
			return;
		}

		if (ship.kind == Ship.Kind.GUN) {
			Vec3 to = lead(ship.pos(), this.me.pos(), this.speed, 4.6).subtract(ship.pos());
			ship.yaw += Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - ship.yaw) * 0.12F;
			ship.pitch += ((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())) - ship.pitch) * 0.12F;
			double far = to.length();
			boolean sees = ship.z < 2800.0 ? !this.within && this.me.z < ship.z - 4.0 : this.hall();

			if (--ship.cool <= 0 && sees && far < 230.0 && this.won == 0) {
				double miss = 2.0 + far * 0.03;
				Vec3 from = ship.pos().add(ship.ahead().scale(3.2));
				Bolt bolt = this.shoot(ship, from, to.add(new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(miss)), 4.6, 7.0F * this.hard, true, GREEN_BOLT);
				bolt.size = 0.2F;
				bolt.life = 60;
				bolt.along = this.near(this.shaft, ship.z);
				ship.burst = (ship.burst + 1) % 3;
				ship.cool = ship.burst == 0 ? (int) ((58 + this.random.nextInt(30)) / this.hard) : 6;
				this.out.sound("voyage.flight_tie_gun", from, 1.0, 0.7);
			}
		} else if (ship.kind == Ship.Kind.CORE && this.phase == 2 && this.time % 4 == 0) {
			this.sparks.shower(ship.pos().add((this.random.nextDouble() - 0.5) * 14.0, (this.random.nextDouble() - 0.5) * 14.0, (this.random.nextDouble() - 0.5) * 14.0), Vec3.ZERO, 3);
		}
	}

	/** Into another ship. */
	private void bumps() {
		if (this.won > 0) {
			return;
		}

		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.dead || ship.dying > 0 || ship.kind == Ship.Kind.XWING || ship.kind == Ship.Kind.RAM) {
				continue;
			}

			double room = (ship.kind == Ship.Kind.CORE ? 13.0 : ship.kind == Ship.Kind.FREIGHTER ? 7.0 : 2.6) + SIZE;
			Vec3 d = this.me.pos().subtract(ship.pos());

			if (ship.kind == Ship.Kind.FREIGHTER) {
				// (Long: nearest point of its axis.)
				double k = Mth.clamp(d.z, -11.0, 11.0);
				d = d.subtract(0.0, 0.0, k);
			}

			if (d.length() < room) {
				Vec3 n = d.length() < 1.0E-3 ? new Vec3(0.0, 1.0, 0.0) : d.normalize();
				this.me.x += n.x * (room - d.length());
				this.me.y += n.y * (room - d.length());
				this.me.z += n.z * (room - d.length());

				if (ship.kind == Ship.Kind.TIE) {
					this.strike(ship, 99.0F, ship.pos(), true, false);
					this.wound(26.0F, ship.pos());
					this.out.shake(0.7, 14);
				} else {
					this.bounce(n, 12.0F);
				}
			}
		}
	}

	// --- The picture ---------------------------------------------------------------------------------

	@Override
	Eye eye(float partial) {
		Vec3 at = this.me.pos(partial);
		float yaw = this.liveYaw(Mth.rotLerp(partial, this.aimYaw0, this.aimYaw));
		float pitch = Mth.clamp(this.livePitch(Mth.lerp(partial, this.aimPitch0, this.aimPitch)), -72.0F, 72.0F);
		float bank = Mth.wrapDegrees(this.me.roll0 + (this.me.roll - this.me.roll0) * partial);

		if (this.won > 0) {
			// From ahead of the ship, back at what it leaves behind.
			float t = this.won - 1 + partial;
			Vec3 on = this.me.ahead();
			Vec3 eye = at.add(on.scale(Mth.clamp(4.0 + t * 0.9, 0.0, 26.0))).add(7.0 - t * 0.03, 3.4 + t * 0.03, 0.0);
			Vec3 to = at.add(0.0, 1.2, 0.0).subtract(on.scale(26.0)).subtract(eye);
			return TurretBattle.look(eye, to.normalize(), new Vec3(0.06, 1.0, 0.0).normalize());
		}

		if (this.inside && this.failed == 0) {
			Matrix4f m = this.lie(partial);
			Vector3f head = m.transformPosition(new Vector3f(0.0F, 1.0F, -0.36F));
			return new Eye(at.add(new Vec3(head)), yaw, pitch, Math.abs(this.rolling) > 0 ? bank : bank * 0.55F);
		}

		Eye flat = new Eye(at, yaw, pitch, Mth.clamp(bank, -80.0F, 80.0F) * 0.14F);
		Vec3 ahead = new Vec3(flat.ahead());
		Vector3f[] s = flat.sides();
		float fast = Mth.lerp(partial, this.boost0, this.boost);
		double back = 13.5 + fast * 2.6;
		double side = Mth.lerp(partial, this.sway0, this.sway);
		double up = 4.3 - Mth.lerp(partial, this.lift0, this.lift);
		Vec3 off = ahead.scale(-back).add(new Vec3(s[0]).scale(-side)).add(new Vec3(s[1]).scale(up));
		Vec3 eye = at.add(off);

		if (this.within && this.route != null) {
			// Never behind the wall.
			Route.Place p = this.route.place(eye, this.along);
			double room = this.route.wide(p.along()) - 1.6;

			if (p.out() > room) {
				eye = this.route.at(p.along(), p.left() * room / p.out(), p.up() * room / p.out());
			}
		}

		return new Eye(eye, yaw, pitch, flat.roll());
	}

	@Override
	float fov(float partial) {
		return 1.0F + 0.17F * Mth.lerp(partial, this.boost0, this.boost) + (float) Mth.clamp((this.me.speed - CRUISE) * 0.03, -0.03, 0.03);
	}

	/** How the own ship lies (without its place). */
	private Matrix4f lie(float partial) {
		return new Matrix4f().rotateY((float) Math.toRadians(-Mth.rotLerp(partial, this.me.yaw0, this.me.yaw))).rotateX((float) Math.toRadians(Mth.lerp(partial, this.me.pitch0, this.me.pitch)))
				.rotateZ((float) Math.toRadians(this.me.roll0 + (this.me.roll - this.me.roll0) * partial));
	}

	/** The way the ship itself points, for the HUD. */
	Vec3 nose(float partial) {
		return Vec3.directionFromRotation(Mth.lerp(partial, this.me.pitch0, this.me.pitch), Mth.rotLerp(partial, this.me.yaw0, this.me.yaw));
	}

	double pace() {
		return this.speed.length();
	}

	boolean gone() {
		return this.failed > 0;
	}

	@Override
	void draw(MeshBuilder b, Eye eye, float partial) {
		if (!this.within) {
			this.field(b, eye, 80, 380.0, Vec3.ZERO, 11.0, partial);
		}

		this.dust(b, eye, this.speed, partial);

		if (this.failed == 0) {
			Vec3 at = this.me.pos(partial);
			b.push().translate(at.x, at.y, at.z).multiply(this.lie(partial)).translate(0.0, -Fighters.XWING_HIGH, 0.0);
			float power = 0.62F + (float) Mth.clamp(this.me.speed * 0.12, 0.0, 0.3) + 0.5F * this.boost;
			boolean in = this.inside && this.won == 0;
			Fighters.xwing(b, 0xB8402E, 1.0F, 0.0F, power, in ? 3 : 2, (this.time + partial) / 20.0F, !in);

			if (in) {
				this.board(b);
			} else {
				this.wake(b, partial);
			}

			b.pop();
		}

		this.drawShips(b, eye, partial);
		this.drawBolts(b, eye, partial);
		Vector3f[] s = eye.sides();
		this.sparks.draw(b, partial, s[0], s[1]);

		if (!this.within) {
			this.exchange(b, eye, new Vec3(-300.0, -20.0, 520.0), new Vec3(370.0, 110.0, 800.0), 1, 1.0F, partial);
		} else if (this.route != null) {
			this.route.moving(b, this.time + partial, eye.at(), 330.0);
		}

		if (this.phase == 3 && this.fire > 0.0) {
			this.flames(b, eye, partial);
		}
	}

	/** Light behind the engines at speed. (In the ship's own measure.) */
	private void wake(MeshBuilder b, float partial) {
		float k = Mth.lerp(partial, this.boost0, this.boost);

		if (k < 0.03F) {
			return;
		}

		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.STREAK).colour(Sparks.shade(0xFF9A70, 0.75F * k));
		float l = 5.0F + 9.0F * k;

		for (int side = -1; side <= 1; side += 2) {
			for (int up = -1; up <= 1; up += 2) {
				float x = side * 1.45F;
				float y = 2.05F + up * 0.66F;
				float w = 0.34F;
				b.quad(new Vector3f(x - w, y, -4.4F), new Vector3f(x + w, y, -4.4F), new Vector3f(x + w * 0.4F, y, -4.4F - l), new Vector3f(x - w * 0.4F, y, -4.4F - l), 0, 0, 1, 1, new Vector3f(0.0F, 1.0F, 0.0F));
				b.quad(new Vector3f(x, y - w, -4.4F), new Vector3f(x, y + w, -4.4F), new Vector3f(x, y + w * 0.4F, -4.4F - l), new Vector3f(x, y - w * 0.4F, -4.4F - l), 0, 0, 1, 1, new Vector3f(1.0F, 0.0F, 0.0F));
			}
		}

		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	/** What the pilot has before them. (In the ship's own measure, its ground 2 under its middle.) */
	private void board(MeshBuilder b) {
		b.push().translate(0.0, Fighters.XWING_HIGH, 0.0);
		b.space(SpaceSky.SUN, 0.42F).layer(Layer.SOLID).worldLight().fit(ShipsTiles.FIGHTER_DARK).colour(0xA8A8AC);
		b.box(-0.36, 0.50, 0.06, 0.36, 0.735, 0.30).box(-0.44, 0.40, -0.75, -0.30, 0.70, 0.10).box(0.30, 0.40, -0.75, 0.44, 0.70, 0.10);
		b.colour(0x6A6A70).box(-0.34, 0.73, 0.23, 0.34, 0.815, 0.27);
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.LAMP);
		// Three small screens: shields, hull, heat.
		float[] value = {this.shield / 100.0F, this.hull / 100.0F, this.heat / 100.0F};
		int[] colour = {0x5CB8E8, this.hull < 35.0F ? 0xFF4A38 : 0x7CE08A, this.hot ? 0xFF4A38 : 0xF0A850};

		for (int i = 0; i < 3; i++) {
			// (x to the left.)
			float x = 0.22F - i * 0.22F;
			b.colour(0x101820).box(x - 0.09, 0.735, 0.215, x + 0.09, 0.80, 0.235);
			b.colour(colour[i]).box(x + 0.08 - 0.16 * Math.max(0.02F, value[i]), 0.752, 0.208, x + 0.08, 0.782, 0.217);
		}

		boolean red = this.hurt < 14 && this.time / 3 % 2 == 0;

		for (int i = 0; i < 5; i++) {
			b.colour(red ? 0xFF4030 : i == this.time / 20 % 5 ? 0xFFE0A0 : 0x9A6A38).box(-0.30 + i * 0.045, 0.742, 0.12, -0.28 + i * 0.045, 0.752, 0.14);
		}

		b.space(SpaceSky.SUN, FlightScene.AMBIENT).layer(Layer.SOLID).worldLight().white();
		b.pop();
	}

	/** The fire that comes after one. */
	private void flames(MeshBuilder b, Eye eye, float partial) {
		Vector3f[] s = eye.sides();
		Vector3f to = eye.ahead().negate();
		double from = Math.min(this.shaft.length() - 4.0, this.fire + partial * 2.0);
		int[] puffs = {EffectsTiles.PUFF_A, EffectsTiles.PUFF_B, EffectsTiles.PUFF_C};

		for (int i = 0; i < 26; i++) {
			double a = from - i * 3.2;

			if (a < 0.0) {
				break;
			}

			double turn = i * 2.4 + this.time * 0.02;
			double r = this.shaft.wide(a) * (0.25 + 0.6 * ((i * 37 % 10) / 10.0));
			Vec3 p = this.shaft.at(a, Math.cos(turn) * r, Math.sin(turn) * r);
			float size = 9.0F + i * 37 % 5;
			b.layer(Layer.HOLO).fullBright().fit(puffs[i % 3]).colourAlpha(0xD0000000 | Sparks.mix(0xFFC060, 0xC03A18, (i * 53 % 10) / 10.0F));
			Sparks.board(b, (float) p.x, (float) p.y, (float) p.z, size, (this.time + partial) * (i % 2 == 0 ? 5.0F : -4.0F) + i * 50.0F, s[0], s[1], to);

			if (i % 5 == 0) {
				b.layer(Layer.LIGHT).fit(EffectsTiles.DOT).colour(0x8A4A20);
				Sparks.board(b, (float) p.x, (float) p.y, (float) p.z, size * 1.6F, 0.0F, s[0], s[1], to);
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	@Override
	void drawShip(MeshBuilder b, Ship ship, int detail, float seconds) {
		switch (ship.kind) {
			case GUN -> this.drawGun(b, ship);
			case COUPLING -> this.drawCoupling(b, ship, seconds);
			case CORE -> this.drawCore(b, ship, seconds);
			default -> super.drawShip(b, ship, detail, seconds);
		}
	}

	private void drawGun(MeshBuilder b, Ship ship) {
		Vector3f n = ship.goal == null ? new Vector3f(0.0F, 0.0F, -1.0F) : ship.goal.toVector3f();
		// (The barrels turn, the foot does not.)
		b.push().multiply(new Matrix4f().rotateZ((float) Math.toRadians(-ship.roll)).rotateX((float) Math.toRadians(-ship.pitch)).rotateY((float) Math.toRadians(ship.yaw)));
		b.layer(Layer.SOLID).fullBright().fit(ShipsTiles.CAPITAL_TRENCH).colour(0x8A9098);
		b.can(new Vector3f(n).mul(-3.6F), new Vector3f(n).mul(2.6F), 2.7F, 1.9F, 10, 2.0F, false, true);
		b.pop();
		b.fit(ShipsTiles.CAPITAL).colour(ship.hit < 3 ? 0xFFE0C0 : 0xAEB4BC).box(-1.5, -1.0, -1.5, 1.5, 1.0, 1.5);
		b.fit(ShipsTiles.PLATE).colour(0x9A9EA4).pipe(0.28F, 6, -0.8F, 0.1F, 1.2F, -0.8F, 0.1F, 4.6F).pipe(0.28F, 6, 0.8F, 0.1F, 1.2F, 0.8F, 0.1F, 4.6F);
		b.layer(Layer.GLOW).fit(ShipsTiles.LAMP).colour(0xFF5038).box(-0.3, 1.0, 0.8, 0.3, 1.25, 1.3);
		b.layer(Layer.SOLID).worldLight().white();
	}

	private void drawCoupling(MeshBuilder b, Ship ship, float seconds) {
		Vector3f n = ship.goal == null ? new Vector3f(0.0F, 1.0F, 0.0F) : ship.goal.toVector3f();
		boolean struck = ship.hit < 3;
		b.layer(Layer.SOLID).fullBright().fit(ShipsTiles.CAPITAL_TRENCH).colour(0x9298A0).can(new Vector3f(n).mul(-7.0F), new Vector3f(n).mul(5.2F), 3.4F, 2.4F, 10, 2.0F, false, true);
		b.fit(ShipsTiles.COPPER).colour(struck ? 0xFFFFFF : 0xE0C8B0);

		for (int i = 0; i < 3; i++) {
			b.can(new Vector3f(n).mul(-1.6F + i * 1.5F), new Vector3f(n).mul(0.7F), 2.5F - i * 0.2F, 2.5F - i * 0.2F, 12, 1.0F, true, true);
		}

		float beat = 0.75F + 0.25F * Mth.sin(seconds * 9.0F + ship.number);
		b.layer(Layer.GLOW).fit(ShipsTiles.LAMP).colour(Sparks.shade(0x9CE8FF, beat)).can(new Vector3f(n).mul(-2.0F), new Vector3f(n).mul(5.4F), 1.7F, 1.4F, 10, 1.0F, true, true);
		// The stream to the core.
		Vector3f to = CORE.subtract(ship.pos()).toVector3f();
		b.layer(Layer.LIGHT).twoSided(true).fit(EffectsTiles.STREAK).colour(Sparks.shade(0x4CA8E0, 0.75F * beat));
		Vector3f side = new Vector3f(to).cross(0.0F, 0.0F, 1.0F).normalize();
		Vector3f from = new Vector3f(n).mul(3.0F);

		for (int i = 0; i < 2; i++) {
			Vector3f w = i == 0 ? new Vector3f(side) : new Vector3f(to).cross(side).normalize();
			w.mul(0.9F + 0.25F * Mth.sin(seconds * 23.0F + i));
			b.quad(new Vector3f(from).add(w), new Vector3f(to).add(w), new Vector3f(to).sub(w), new Vector3f(from).sub(w), 0.45F, 0, 0.55F, 1, new Vector3f(to).cross(w).normalize());
		}

		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	private void drawCore(MeshBuilder b, Ship ship, float seconds) {
		boolean open = this.phase >= 2;
		float beat = 0.82F + 0.18F * Mth.sin(seconds * (open ? 17.0F : 5.0F));
		b.layer(Layer.GLOW).fullBright().fit(ShipsTiles.JET_GLOW).colour(Sparks.shade(open ? 0xFFC890 : 0xA8E4FF, beat)).sphere(new Vector3f(), 6.4F, 16, 10);
		b.layer(Layer.LIGHT).twoSided(true).fit(EffectsTiles.DOT).colour(open ? 0xC86A30 : 0x3E88B8);
		Vec3 see = this.me.pos().subtract(ship.pos()).normalize();
		Vec3 right = new Vec3(0.0, 1.0, 0.0).cross(see).normalize();
		Vec3 up = see.cross(right);
		Sparks.board(b, 0.0F, 0.0F, 0.0F, 19.0F * beat, 0.0F, right.toVector3f(), up.toVector3f(), see.toVector3f());
		b.twoSided(false).layer(Layer.SOLID);

		// Its cage: three rings that turn; open, they stand wide.
		for (int k = 0; k < 3; k++) {
			b.push().rotateY(seconds * (14.0F + k * 9.0F) + k * 60.0F).rotateX(40.0F * k + seconds * 7.0F);
			float r = (open ? 11.4F : 9.0F) + k * 0.9F;
			int parts = 26;
			b.fit(ShipsTiles.CAPITAL).colour(0xC8CED6);

			for (int i = 0; i < parts; i++) {
				if (i % 13 > 10) {
					continue;
				}

				double a = Math.PI * 2.0 * i / parts;
				double c = Math.PI * 2.0 * (i + 1) / parts;
				b.pipe(0.55F, 5, (float) Math.cos(a) * r, 0.0F, (float) Math.sin(a) * r, (float) Math.cos(c) * r, 0.0F, (float) Math.sin(c) * r);
			}

			b.pop();
		}

		if (!open) {
			b.layer(Layer.HOLO).fullBright().tile(ShipsTiles.SHIELD, 4.0F).colourAlpha((ship.hit < 5 ? 0xB0 : 0x4C) << 24 | 0x7CD0FF).sphere(new Vector3f(), 12.2F, 16, 10);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	@Override
	void kept(Kept kept, Eye eye, float partial) {
		if (!this.within || this.route == this.wreck) {
			kept.draw("cruiser.c", b -> Capital.cruiser(b, 0.0F, false), pose(this.hulks.get(0).at).rotateY((float) Math.toRadians(24.0)).scale(2.0F));
			kept.draw("cruiser.c", b -> Capital.cruiser(b, 0.0F, false), pose(this.hulks.get(1).at).rotateY((float) Math.toRadians(-158.0)).scale(2.0F));
			kept.draw("cruiser.c", b -> Capital.cruiser(b, 0.0F, false), pose(this.hulks.get(2).at).rotateY((float) Math.toRadians(70.0)).scale(2.0F));
			kept.draw("wedge", Capital::wedge, pose(new Vec3(1250.0, 420.0, 2900.0)).rotateY((float) Math.toRadians(-140.0)).scale(2.6F));
			kept.draw("wedge", Capital::wedge, pose(new Vec3(-1500.0, 330.0, 1700.0)).rotateY((float) Math.toRadians(115.0)).scale(2.6F));
			kept.draw("wreck", b -> Capital.cruiser(b, 0.0F, true), pose(WRECK).rotateY((float) Math.PI).scale(6.0F));

			if (!(this.won > 45 && this.kind() == Kind.CORE)) {
				kept.draw("station", Capital::station, pose(STATION).rotateY((float) Math.PI).scale(4.0F));
			}
		}

		this.pieces(kept, "wreck.", this.wreck, eye);

		if (this.won < 45 || this.kind() != Kind.CORE) {
			this.pieces(kept, "shaft.", this.shaft, eye);
		}
	}

	/** The pieces of a tunnel near the eye. */
	private void pieces(Kept kept, String name, Route r, Eye eye) {
		boolean here = this.within && this.route == r;

		for (int from = 0; from < r.rings - 1; from += 10) {
			int first = from;
			double far = r.at[Math.min(r.rings - 1, from + 5)].distanceTo(eye.at());

			if (here ? far < 330.0 : (from < 50 || from > r.rings - 45) && far < 900.0) {
				kept.draw(name + from, b -> r.draw(b, first, first + 10), new Matrix4f());
			}
		}
	}

	@Override
	int at() {
		return this.stage;
	}

	@Override
	void skip() {
		if (this.failed > 0 || this.won > 0) {
			return;
		}

		if (this.route == null) {
			this.left = 0;
			this.wave = this.stages.get(this.stage).waves.size() - 1;
			this.since = Math.max(1, this.since);
			this.rest = 0;

			for (Ship ship : this.ships) {
				if (ship.foe) {
					ship.dying = 1;
				}
			}
		} else if (!this.within) {
			this.put(this.route.at(40.0));
		} else if (this.route == this.shaft && this.phase < 3) {
			if (!this.hall()) {
				this.put(this.route.at(this.near(this.shaft, HALL) - 40.0));
				this.along = this.near(this.shaft, HALL) - 40.0;
			} else {
				for (Ship ship : this.ships) {
					if (ship.kind == (this.phase == 2 ? Ship.Kind.CORE : Ship.Kind.COUPLING)) {
						ship.dying = 1;
					}
				}
			}
		} else {
			this.along = this.route.length() - 70.0;
			this.fire = Math.max(this.fire, this.along - 60.0);
			this.put(this.route.at(this.along));
		}
	}

	private void put(Vec3 at) {
		this.me.x = this.me.x0 = at.x;
		this.me.y = this.me.y0 = at.y;
		this.me.z = this.me.z0 = at.z;
	}

	/** How whole the core still is (0..1). */
	float whole() {
		return this.core == null || this.core.dead ? 0.0F : Math.max(0.0F, this.core.health / this.core.most);
	}

	private @Nullable Vec3 pilotTurn;

	@Override
	Vec3 pilot() {
		Mark mark = this.mark();

		if (this.within && this.route != null) {
			if (this.hall() && this.phase < 3) {
				Ship best = null;

				for (Ship ship : this.ships) {
					boolean wanted = this.phase == 2 ? ship.kind == Ship.Kind.CORE : ship.kind == Ship.Kind.COUPLING;

					if (wanted && (best == null || ship.id < best.id)) {
						best = ship;
					}
				}

				if (best != null) {
					Vec3 at = this.me.pos();
					double far = best.distance(this.me);

					if (this.pilotTurn == null && far < (best.kind == Ship.Kind.CORE ? 25.0 : 30.0)) {
						// Too near: across to the other side of the hall and round.
						Vec3 d = CORE.subtract(best.pos());
						this.pilotTurn = best.kind == Ship.Kind.CORE ? CORE.add(at.subtract(CORE).multiply(1.0, 1.0, 0.0).normalize().scale(52.0)) : CORE.add(d.scale(0.72)).add(0.0, 0.0, d.z > 0.0 ? 12.0 : -12.0);
					} else if (this.pilotTurn != null && (at.distanceTo(this.pilotTurn) < 22.0 || this.scrape > 0)) {
						this.pilotTurn = null;
					}

					Vec3 to = this.pilotTurn == null ? best.pos() : this.pilotTurn;
					Vec3 off = at.subtract(CORE);
					Vec3 way = to.subtract(at).normalize();

					if (off.length() < 34.0 && way.dot(off) < 0.0 && best.kind != Ship.Kind.CORE) {
						// Round the core, not at it.
						Vec3 out = off.normalize();
						Vec3 round = way.subtract(out.scale(way.dot(out)));
						way = (round.length() < 0.1 ? out.cross(new Vec3(0.3, 0.2, 1.0)) : round).normalize().add(out.scale((30.0 - off.length()) / 16.0)).normalize();
						return at.add(way.scale(30.0));
					}

					return to;
				}
			}

			double on = this.along + 16.0 + this.me.speed * 5.0;
			double[] lane = this.route.lane(on);

			if (this.phase == 3 && this.along < this.near(this.shaft, HALL) - 4.0) {
				lane = new double[] {24.0, 10.0};
			}

			return this.route.at(on, lane[0], lane[1]);
		}

		Ship best = null;

		for (Ship ship : this.ships) {
			if (ship.foe && ship.dying == 0 && (ship.kind == Ship.Kind.TIE || ship.kind == Ship.Kind.RAM) && (best == null || ship.distance(this.me) < best.distance(this.me))) {
				best = ship;
			}
		}

		return best != null ? lead(this.me.pos(), best.pos(), best.moved(), GUN) : mark != null ? mark.at() : this.me.pos().add(0.0, 0.0, 100.0);
	}
}
