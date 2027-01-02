package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.EffectsTiles;
import com.phiro.sabercraft.client.interior.tiles.ShipsTiles;
import com.phiro.sabercraft.client.voyage.craft.Blockade;
import com.phiro.sabercraft.client.voyage.craft.Destroyer;
import com.phiro.sabercraft.client.voyage.craft.Haulers;
import com.phiro.sabercraft.client.voyage.craft.Stormcraft;
import com.phiro.sabercraft.client.voyage.craft.Ties;

/**
 * Phase 34: the sortie through the blockade, one long way along +z. A stage is a string, its first word says
 * what it is:
 *
 * <ul>
 * <li>{@code "cave"}: out through a tunnel in the rock, nothing else;
 * <li>{@code "convoy 3 codes"}: so many boats on their way to the fence, and what comes at them;
 * <li>{@code "gate 3 codes"}: the gate in the fence. With the codes it opens by itself, else its locks are to be shot;
 * <li>{@code "wreck"}: behind the one who knows the way through three pieces of a hull, and then after him;
 * <li>{@code "relay"}: into the relay, its reeds, and out of it.
 * </ul>
 */
final class SortieBattle extends PilotBattle {
	enum Part {
		CAVE, CONVOY, GATE, WRECK, RELAY
	}

	private record Stage(Part part, int number, Set<String> has) {
	}

	/** Something the HUD points at. */
	record Mark(Vec3 at, String key, int colour) {
	}

	/** A school: they follow one place that flies ahead of them, each at its own spot round it. */
	private static final class School {
		final List<Ship> all = new ArrayList<>();
		final Ship head;
		/** 0: at them, 1: through them, 2: away, 3: home. */
		int mode;
		int timer;
		int scare;
		int age;
		@Nullable Ship target;

		School(Ship head) {
			this.head = head;
		}
	}

	/** Two that carry a net. */
	private static final class Pair {
		final Ship[] of = new Ship[2];
		Vec3 at;
		@Nullable Ship boat;
		boolean caught;
		int age;

		Pair(Vec3 at) {
			this.at = at;
		}
	}

	private static final int RED_LIGHT = 0xFF4030;
	/** Where the fence stands, and how far its posts are from each other. */
	private static final double FENCE = 1060.0;
	private static final double GATE = 82.0;
	private static final double SPACING = 270.0;
	private static final double BOATS = 0.47;
	private static final Vec3 EAR = new Vec3(-130.0, 40.0, 4760.0);

	private final List<Stage> stages = new ArrayList<>();
	int stage;
	/** Within a stage: what it is at (each has its own), and for how long. */
	int phase;
	private int phaseTime;
	private int stageTime;
	private final Set<String> told = new java.util.HashSet<>();

	private final List<School> schools = new ArrayList<>();
	private final List<Pair> pairs = new ArrayList<>();
	int boats;
	/** 0..1: how far the chains of the gate have gone out. */
	private float gate;
	private float gate0;
	private @Nullable Ship hooked;
	private @Nullable Ship winch;
	private float hook;
	private @Nullable Ship mate;
	/** The line to the one who is towed: 0 none .. 1 fast. */
	float line;
	double fire = -1.0;
	private int flak;
	private int clung;
	/** The black one. */
	private @Nullable Ship blade;
	private float song;
	private int gone;

	private final Route wreck;
	private final Wreckage wreckage;
	private final Hunters hunters;
	private final Route ear;
	private final Route cave;
	/** Where one comes from on the way to the wreck, and to the relay. */
	private static final Vec3 OFF_WRECK = new Vec3(0.0, 40.0, 1130.0);
	private static final Vec3 OFF_RELAY = new Vec3(40.0, 60.0, 4080.0);
	/** So long a boat takes to turn out of the way before it jumps. */
	private static final int TURNS = 38;
	private static final int GREEN = 0x8CF0A8;
	private static final int AMBER = 0xFFC46A;
	final Leash leash = new Leash(this);
	/** The star destroyers and their guns. */
	final Watch watch = new Watch(this);
	/** Turned to here by somebody else than the player: yaw and pitch, once. */
	private float @Nullable [] turned;
	private double hall0;
	private double hall1;
	private double hall;
	private double exit;

	SortieBattle(Out out, float hard, long seed, List<String> stages, int from) {
		super(out, hard, seed);

		for (String text : stages) {
			String[] words = text.trim().split("\\s+");
			int number = 3;
			Set<String> has = new java.util.HashSet<>();

			for (int i = 1; i < words.length; i++) {
				if (words[i].matches("\\d+")) {
					number = Integer.parseInt(words[i]);
				} else {
					has.add(words[i]);
				}
			}

			this.stages.add(new Stage(Part.valueOf(words[0].toUpperCase(Locale.ROOT)), number, has));
		}

		this.wreck = wreck();
		this.ear = this.ear();
		this.cave = cave();

		for (double[] f : Watch.SHIPS) {
			this.hulks.add(new Hulk(new Vec3(f[0], f[1], f[2]), f[3], f[4], Hulk.DESTROYER));
		}

		this.wreckage = new Wreckage(this.wreck);
		this.hunters = new Hunters(this, this.wreck);
		this.hulks.add(this.wreckage);

		for (int side = -1; side <= 1; side += 2) {
			for (int k = -2; k <= 2; k++) {
				this.large.add(new double[] {side * GATE, k * 50.0, FENCE, 17.0});
			}
		}

		this.large.add(new double[] {EAR.x, EAR.y + 40.0, EAR.z, 245.0});
		this.stage = Mth.clamp(from, 0, Math.max(0, this.stages.size() - 1));
		this.start(true);
	}

	// --- The ways ------------------------------------------------------------------------------------------

	/** Three pieces of one hull: a dark bow, a trench under the open sky, a hall and what is behind it. */
	private static Route wreck() {
		Route w = new Route(Route.Style.WRECK, 3, new double[][] {{0, 20, 1490, 36, 0.86, 0}, {0, 20, 1524, 27, 0.6, 0}, {22, 14, 1600, 18, 0.30, 0}, {34, 30, 1690, 15.5, 0.14, 0}, {6, 44, 1780, 14.5, 0.10, 0}, {-28, 28, 1870, 14.5, 0.22, 0},
				{-18, 8, 1945, 18, 0.55, 0}, {-6, 8, 1985, 28, 0.85, 0}, {4, 12, 2012, 52, 1.0, 0}, {14, 18, 2090, 52, 1.0, 0}, {20, 20, 2116, 28, 0.85, 0.55}, {40, 10, 2200, 18, 0.12, 0.62}, {26, -8, 2300, 16.5, 0.06, 0.62},
				{-26, -8, 2400, 16.5, 0.10, 0.62}, {-46, 14, 2500, 17, 0.06, 0.62}, {-14, 28, 2600, 16.5, 0.10, 0.58}, {20, 16, 2700, 18, 0.30, 0.45}, {18, 10, 2756, 28, 0.85, 0.2}, {12, 8, 2784, 54, 1.0, 0}, {-2, 2, 2866, 54, 1.0, 0},
				{-8, 0, 2894, 32, 0.85, 0}, {-12, -4, 2950, 30, 0.18, 0}, {-14, -4, 3010, 44, 0.06, 0}, {-10, 0, 3110, 44, 0.06, 0}, {0, 8, 3170, 21, 0.06, 0}, {26, 20, 3240, 15, 0.05, 0}, {12, 38, 3320, 14.5, 0.10, 0}, {-22, 30, 3400, 14.5, 0.10, 0},
				{-8, 14, 3480, 16, 0.35, 0}, {0, 10, 3530, 26, 0.8, 0}, {0, 10, 3570, 38, 0.92, 0}});
		Random r = new Random(61L);

		for (double a = 130.0; a < w.length() - 80.0; a += 44.0 + r.nextInt(20)) {
			if (w.gap(a - 30.0) || w.gap(a + 30.0) || w.wide(a) > 24.0F) {
				continue;
			}

			float angle = (float) (r.nextInt(8) * Math.PI / 8.0);
			float off = (r.nextBoolean() ? 1 : -1) * (2.4F + r.nextFloat() * 3.2F);
			boolean trench = w.sky(a);

			if (trench) {
				// (Beams lie across a trench, or hang into it.)
				angle = (r.nextInt(5) - 2) * 0.16F;
			}

			switch (r.nextInt(7)) {
				case 0, 1 -> w.bars.add(new Route.Bar(a, angle, (off < 0 ? -1 : 1) * 7.2F, 1.0F, Route.Move.SWING, 4.2F, 58.0F + r.nextInt(30), r.nextFloat()));
				case 2 -> w.bars.add(new Route.Bar(a, angle, off * 0.6F, 0.55F, Route.Move.WIRE, 0.0F, 64.0F + r.nextInt(26), r.nextFloat()));
				case 3 -> w.bars.add(new Route.Bar(a, trench ? angle : 0.1F, off + (off < 0 ? -1.5F : 1.5F), 1.5F, Route.Move.DROP, (off < 0 ? -1 : 1) * 17.0F, 40.0F, 0.0F));
				default -> {
					w.bars.add(new Route.Bar(a, angle, off, 0.9F + r.nextFloat() * 0.6F));

					if (r.nextInt(3) == 0) {
						w.bars.add(new Route.Bar(a + 3.0, angle + (trench ? 0.4F : 1.2F), off * 1.5F, 0.6F));
					}
				}
			}
		}

		// Where one looks into the ships: z from and to, side (0: a little above the left, on over the top), how many, how deep.
		double[][] open = {{1620, 1656, 11, 2, 15}, {1722, 1750, 4, 3, 16}, {1828, 1866, 1, 2, 14}, {1912, 1938, 8, 2, 13}, {2228, 2264, 5, 1, 15}, {2330, 2362, 8, 2, 14}, {2442, 2480, 10, 2, 15}, {2560, 2592, 5, 1, 16}, {2648, 2690, 8, 2, 14},
				{3188, 3212, 5, 2, 14}, {3268, 3302, 10, 3, 16}, {3352, 3378, 2, 2, 14}, {3428, 3460, 4, 3, 15}};

		for (double[] o : open) {
			w.gash(o[0], o[1], (int) o[2], (int) o[3], (float) o[4], false);
		}

		// (The hall was a hangar.)
		w.gash(2978, 3130, 10, 3, 30.0F, true);
		w.gash(2978, 3130, 4, 3, 30.0F, true);
		w.gates.add(new Route.Gate(w.find(new Vec3(6.0, 44.0, 1782.0)).along(), 0.5F, 6.4F, 6.4F, 100.0F, 0.0F));
		w.gates.add(new Route.Gate(w.find(new Vec3(4.0, 10.0, 3182.0)).along(), 1.4F, 6.0F, 9.0F, 90.0F, 0.0F));
		w.gates.add(new Route.Gate(w.find(new Vec3(-20.0, 30.0, 3398.0)).along(), 0.3F, 5.8F, 5.8F, 100.0F, 0.0F));
		return w;
	}

	/** A tube that winds up like a snail's shell, narrower and narrower, to the hall at its top; and a straight way out. */
	private Route ear() {
		List<double[]> way = new ArrayList<>();
		double most = Math.PI * 2.0 * 1.15;
		int turns = 15;
		way.add(new double[] {EAR.x + 196.0, EAR.y - 2.0, EAR.z - 84.0, 44.0, 0.0});
		way.add(new double[] {EAR.x + 194.0, EAR.y - 1.0, EAR.z - 44.0, 32.0, 0.0});

		for (int i = 0; i <= turns; i++) {
			double t = i / (double) turns;
			double a = most * t;
			double r = 190.0 - 118.0 * t;
			way.add(new double[] {EAR.x + Math.cos(a) * r, EAR.y + 104.0 * t * t, EAR.z + Math.sin(a) * r, 25.0 - 9.5 * Math.min(1.0, t * 1.4), 0.0});
		}

		double[] end = way.getLast();
		double dx = -Math.sin(most);
		double dz = Math.cos(most);
		double[][] on = {{46, 2, 17}, {70, 3, 52}, {92, 4, 62}, {160, 4, 62}, {184, 5, 50}, {208, 10, 19}, {250, 34, 16}, {320, 84, 17}, {390, 134, 20}, {430, 163, 30}};

		for (double[] p : on) {
			way.add(new double[] {end[0] + dx * p[0], end[1] + p[1], end[2] + dz * p[0], p[2], 0.0});
		}

		Route r = new Route(Route.Style.STATION, 8, way.toArray(new double[0][]));
		this.hall0 = r.find(new Vec3(end[0] + dx * 60.0, end[1] + 3.0, end[2] + dz * 60.0)).along();
		this.hall1 = r.find(new Vec3(end[0] + dx * 196.0, end[1] + 6.0, end[2] + dz * 196.0)).along();
		this.hall = (this.hall0 + this.hall1) * 0.5;
		this.exit = this.hall1 + 12.0;

		// It breathes: doors that narrow and widen, slowly, one after the other.
		for (int i = 0; i < 5; i++) {
			r.gates.add(new Route.Gate(230.0 + i * 118.0, (float) (i * 0.8 + 0.3), 3.9F, 12.5F, 136.0F, i * 0.19F));
		}

		r.gates.add(new Route.Gate(this.exit, 0.6F, 0.0F, 20.0F, -1.0F, 0.0F));
		return r;
	}

	/** The smugglers' way out: rock, timber, lamps. */
	private static Route cave() {
		Route c = new Route(Route.Style.CAVE, 5, new double[][] {{0, 0, -60, 24, 0}, {0, 0, 0, 22, 0}, {4, 1, 80, 18, 0}, {26, 6, 170, 16, 0}, {34, -4, 260, 15, 0}, {4, -12, 350, 15, 0}, {-30, -4, 440, 15.5, 0}, {-26, 10, 530, 16, 0}, {4, 12, 620, 17, 0}, {10, 6, 700, 19, 0},
				{10, 6, 760, 24, 0}, {10, 6, 800, 30, 0}});
		c.bars.add(new Route.Bar(215.0, 0.05F, 6.4F, 0.7F));
		c.bars.add(new Route.Bar(330.0, 1.5F, -6.0F, 0.7F));
		c.bars.add(new Route.Bar(438.0, -0.1F, 6.2F, 0.7F));
		c.bars.add(new Route.Bar(545.0, 1.62F, 6.0F, 0.7F));
		c.bars.add(new Route.Bar(640.0, 0.0F, -6.2F, 0.7F));
		return c;
	}

	// --- Stages --------------------------------------------------------------------------------------------

	Part part() {
		return this.stages.get(this.stage).part;
	}

	int stages() {
		return this.stages.size();
	}

	private boolean once(String event) {
		if (this.told.add(event)) {
			this.out.event(event);
			return true;
		}

		return false;
	}

	/** For those who fly in it: something worth a word has happened. */
	void told(String event) {
		this.once(event);
	}

	/** Whether the wreck is coming down behind the player. */
	boolean falling() {
		return this.fire > 0.0;
	}

	private void phase(int phase) {
		this.phase = phase;
		this.phaseTime = 0;
	}

	/** first: the fight begins (again) here, she is put at her place; else she flies on from the stage before. */
	private void start(boolean first) {
		Stage s = this.stages.get(this.stage);
		this.phase(0);
		this.stageTime = 0;
		this.rockets = ROCKETS;
		this.shield = 100.0F;
		this.hull = first ? 100.0F : Math.min(100.0F, this.hull + 45.0F);
		this.route = s.part == Part.WRECK ? this.wreck : s.part == Part.RELAY ? this.ear : s.part == Part.CAVE ? this.cave : null;
		this.within = false;
		this.along = 0.0;
		this.pace = 1.0;
		this.free = 1.0;

		if (first) {
			switch (s.part) {
				case CAVE -> this.place(new Vec3(0.0, 0.0, -20.0), 0.0F);
				case GATE -> this.place(new Vec3(0.0, 24.0, 800.0), 0.0F);
				case WRECK -> this.place(new Vec3(0.0, 40.0, 1130.0), 0.0F);
				case RELAY -> this.place(new Vec3(40.0, 60.0, 4080.0), 0.0F);
				default -> this.place(new Vec3(0.0, 14.0, -40.0), 0.0F);
			}
		}

		if (s.part != Part.RELAY && s.part != Part.CAVE && this.mate == null) {
			this.mate = new Ship(Ship.Kind.MATE, false, this.me.pos().add(-15.0, 3.0, 4.0), this.me.yaw, 0.0F);
			this.mate.number = 1;
			this.mate.skill = 0.6F;
			this.mate.speed = CRUISE;
			this.ships.add(this.mate);
		}

		if (first && (s.part == Part.CONVOY || s.part == Part.GATE)) {
			this.boats = s.number;

			for (int i = 0; i < s.number; i++) {
				double z = s.part == Part.GATE ? FENCE - 78.0 - i * 34.0 : 70.0 - i * 46.0;
				Ship f = new Ship(Ship.Kind.BOAT, false, new Vec3((i % 2 == 0 ? -1 : 1) * (15.0 + i * 3.0), -8.0 + i % 3 * 6.0, z), 0.0F, 0.0F);
				f.number = i;
				f.speed = f.pace = s.part == Part.GATE ? 0.05 : BOATS;
				f.mode = Ship.Mode.LANE;
				f.left = f.x;
				f.up = f.y;
				this.ships.add(f);
			}
		}

		if (first && s.part == Part.CONVOY) {
			// It lies there from the beginning, and blinks.
			Ship a = new Ship(Ship.Kind.ANGLER, true, new Vec3(120.0, 26.0, 672.0), 90.0F, 0.0F);
			a.mode = Ship.Mode.HOLD;
			a.number = this.hard < 0.9F ? 4 : 6;
			this.ships.add(a);
			this.lockGate(s.has.contains("codes"));
		}

		switch (s.part) {
			case GATE -> this.lockGate(s.has.contains("codes"));
			case WRECK -> {
				this.gate = this.gate0 = 1.0F;
				this.pace = 1.0;
			}
			case RELAY -> {
				this.gate = this.gate0 = 1.0F;
				this.furnish();
			}
			default -> {
			}
		}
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

	/** Where to go or look for now: what the arrow of the HUD points at. */
	@Nullable Mark mark() {
		switch (this.part()) {
			case CAVE -> {
				return this.within ? null : new Mark(this.cave.at(30.0), "cave", AMBER);
			}
			case WRECK -> {
				if (this.phase == 2 && this.mate != null) {
					return new Mark(this.mate.pos(), "mate", GREEN);
				}

				if (this.phase == 3) {
					Ship boat = this.boat(5);
					return boat == null ? null : new Mark(boat.pos().add(0.0, -6.0, 0.0), "lee", GREEN);
				}

				return this.within && this.phase > 0 || this.phase > 1 ? null : new Mark(this.wreck.at(this.me.z < 1420.0 || this.within ? 0.0 : 30.0), "wreck", AMBER);
			}
			case RELAY -> {
				if (this.phase <= 1 && !this.within) {
					return new Mark(this.ear.at(this.me.z < EAR.z - 130.0 ? 0.0 : 30.0), "relay", AMBER);
				}

				return this.phase == 5 || !this.within ? new Mark(this.ear.at(this.ear.length()), "out", 0x8CE0FF) : null;
			}
			default -> {
				Vec3 boats = this.fleet();
				double far = boats == null ? 0.0 : this.me.distance(boats);
				Ship first = null;

				if (this.leash.strayed()) {
					return boats == null ? new Mark(new Vec3(0.0, 10.0, FENCE), "gate", GREEN) : new Mark(boats.add(0.0, 6.0, 0.0), "boats", GREEN);
				}

				// What is to be shot now, if one is not right in front of it.
				for (Ship ship : this.ships) {
					boolean wanted = ship.kind == Ship.Kind.LOCK && this.part() == Part.GATE || ship.kind == Ship.Kind.WINCH && ship == this.winch && this.hooked != null;

					if (wanted && ship.dying == 0 && (first == null || ship.distance(this.me) < first.distance(this.me))) {
						first = ship;
					}
				}

				if (first != null) {
					return new Mark(first.pos(), first.kind == Ship.Kind.LOCK ? "lock" : "winch", 0xFFD060);
				}

				for (Ship ship : this.ships) {
					if (ship.kind == Ship.Kind.ANGLER && ship.mode == Ship.Mode.HOLD && this.told.contains("bait") && far < 240.0) {
						return new Mark(ship.pos().add(0.0, 3.0, 0.0), "signal", GREEN);
					}
				}

				return far > 150.0 ? new Mark(boats.add(0.0, 6.0, 0.0), "boats", GREEN) : null;
			}
		}
	}

	/** Where the player belongs just now: with the boats, on the way to what comes next. Null: there is no way to lose it here. */
	@Nullable Vec3 home() {
		if (this.within || this.won > 0) {
			return null;
		}

		return switch (this.part()) {
			case CAVE -> this.cave.at(0.0);
			case CONVOY, GATE -> {
				Vec3 boats = this.fleet();
				yield boats == null ? new Vec3(0.0, 10.0, FENCE) : boats;
			}
			case WRECK -> switch (this.phase) {
				case 0, 1 -> Leash.on(OFF_WRECK, this.wreck.at(0.0), this.me.pos(), 1.0);
				case 2 -> this.mate == null ? null : this.mate.pos();
				case 3 -> {
					Ship boat = this.boat(5);
					yield boat == null ? null : boat.pos();
				}
				default -> null;
			};
			case RELAY -> this.phase <= 1 ? Leash.on(OFF_RELAY, this.ear.at(0.0), this.me.pos(), 1.0) : this.ear.at(this.ear.length());
		};
	}

	/** The autopilot has brought her back: near the others, turned to where it goes on, as fast as one flies there. */
	void fetch() {
		Vec3 to = null;

		switch (this.part()) {
			case CAVE -> this.place(new Vec3(0.0, 0.0, -20.0), 0.0F);
			case CONVOY, GATE -> {
				double last = FENCE - 60.0;

				for (Ship ship : this.ships) {
					if (ship.kind == Ship.Kind.BOAT && ship.number < 5 && (ship.mode == Ship.Mode.LANE || ship == this.hooked)) {
						last = Math.min(last, ship.z);
					}
				}

				// (One that hangs behind in a net does not hold up the rest.)
				Vec3 boats = this.fleet();
				this.place(new Vec3(0.0, 26.0, Math.max(-60.0, Math.max(last - 76.0, boats == null ? -60.0 : boats.z - 130.0))), 0.0F);
			}
			case WRECK -> {
				Ship boat = this.boat(5);

				if (this.phase == 2 && this.mate != null) {
					// Before him, on the side where there is nothing.
					Vec3 side = boat == null || boat.goal == null ? new Vec3(0.3, 0.1, 1.0) : boat.goal.subtract(this.mate.pos());
					this.place(this.mate.pos().add(side.normalize().scale(120.0)), 0.0F);
					to = this.mate.pos();
				} else if (this.phase == 3 && boat != null) {
					Vec3 was = this.me.pos();
					this.place(boat.pos().add(was.subtract(boat.pos()).normalize().scale(220.0)), 0.0F);
					to = boat.pos();

					if (this.mate != null) {
						this.mate.shift(this.me.pos().subtract(was));
					}
				} else {
					this.place(Leash.on(OFF_WRECK, this.wreck.at(0.0), this.me.pos(), 0.7), 0.0F);
					to = this.wreck.at(10.0);
				}
			}
			case RELAY -> {
				if (this.phase <= 1) {
					this.place(Leash.on(OFF_RELAY, this.ear.at(0.0), this.me.pos(), 0.7), 0.0F);
					to = this.ear.at(10.0);
				} else {
					this.along = this.phase == 5 ? this.exit + 8.0 : this.hall0 + 10.0;
					this.place(this.ear.at(this.along), 0.0F);
					to = this.ear.at(this.along + 20.0);
					this.within = true;
				}
			}
		}

		Vec3 way = to == null ? new Vec3(0.0, 0.0, 1.0) : to.subtract(this.me.pos());
		float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
		this.head(yaw, pitch);
		this.turned = new float[] {yaw, pitch};
		this.bolts.removeIf(bolt -> bolt.foe);

		if (this.mate != null && this.mate.number == 1 && this.part() != Part.RELAY) {
			this.mate.shift(this.me.pos().add(-15.0, 3.0, 4.0).subtract(this.mate.pos()));
			this.mate.yaw = this.mate.yaw0 = yaw;
		}
	}

	/** Which way somebody else has turned the player's look since the last time this was asked. */
	float @Nullable [] turned() {
		float[] t = this.turned;
		this.turned = null;
		return t;
	}

	/** The key of what there is to do. */
	String task() {
		return switch (this.part()) {
			case CAVE -> "cave";
			case CONVOY -> this.phase == 1 && this.close() > 2 ? "clear" : "convoy";
			case GATE -> this.hooked != null ? "hook" : this.gate < 0.5F ? this.stages.get(this.stage).has.contains("codes") ? "wait" : "locks" : "gate";
			case WRECK -> switch (this.phase) {
				case 0 -> "wreck.go";
				case 1 -> "wreck";
				case 2 -> "mate";
				default -> "tow";
			};
			case RELAY -> switch (this.phase) {
				case 0 -> "relay.go";
				case 1 -> this.hall() ? "reeds" : "relay";
				case 2 -> "nothing";
				case 3, 4 -> "trapped";
				default -> "out";
			};
		};
	}

	/** Whether the names of things and the numbers are off: no power. */
	boolean blind() {
		return this.dead;
	}

	boolean hall() {
		return this.route == this.ear && this.within && this.along > this.hall0 && this.along < this.hall1;
	}

	boolean within() {
		return this.within;
	}

	int clung() {
		return this.clung;
	}

	/** 0..1: how far through; below 0: no matter. */
	float through() {
		return switch (this.part()) {
			case CONVOY -> (float) Mth.clamp((this.front() - 70.0) / (FENCE - 148.0), 0.0, 1.0);
			case WRECK -> this.within ? (float) Mth.clamp(this.along / this.wreck.length(), 0.0, 1.0) : this.phase >= 2 ? this.line : -1.0F;
			case RELAY -> this.phase == 1 && !this.hall() ? (float) Mth.clamp(this.along / this.hall0, 0.0, 1.0) : -1.0F;
			case CAVE -> this.within ? (float) Mth.clamp(this.along / this.cave.length(), 0.0, 1.0) : -1.0F;
			default -> this.hooked != null ? 1.0F - this.hook : -1.0F;
		};
	}

	private double front() {
		double z = -1.0E9;

		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.BOAT && ship.mode == Ship.Mode.LANE) {
				z = Math.max(z, ship.z);
			}
		}

		return z;
	}

	private @Nullable Ship boat(int number) {
		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.BOAT && ship.number == number && !ship.dead) {
				return ship;
			}
		}

		return null;
	}

	// --- What a stage wants ----------------------------------------------------------------------------------

	@Override
	void play() {
		if (this.time == 1) {
			this.out.event("stage." + (this.stage + 1));
		}

		this.phaseTime++;
		this.stageTime++;
		this.gate0 = this.gate;
		this.leash.tick();
		this.watch.tick(this.wanted());
		this.cleaners();

		switch (this.part()) {
			case CAVE -> {
				this.pace = 0.95;

				if (this.within && this.along > this.cave.length() - 170.0) {
					this.once("daylight");
				}
			}
			case CONVOY -> this.convoy();
			case GATE -> this.gate();
			case WRECK -> this.hulls();
			case RELAY -> this.relay();
		}

		this.bumps();
	}

	private void convoy() {
		double z = this.front();

		if (this.boats <= 0) {
			this.out.event("convoy.lost");
			this.failed = 1;
			return;
		}

		if (z > 100.0 && this.once("sprats")) {
			this.school(9, new Vec3(150.0, 40.0, z + 330.0), this.boat());
		}

		if (z > 330.0 && this.once("nets")) {
			this.pair(new Vec3(-130.0, 30.0, z + 290.0));
		}

		if (z > 455.0) {
			this.once("bait");
		}

		if (z > 660.0 && this.once("second")) {
			this.school(this.hard < 0.9F ? 7 : 10, new Vec3(-60.0, 60.0, z - 330.0), null);

			if (this.hard > 0.7F) {
				this.pair(new Vec3(150.0, -20.0, z + 270.0));
			}
		}

		if (z > FENCE - 150.0) {
			this.once("near.gate");
		}

		if (this.moored()) {
			this.phase = 1;

			// (Those that are still about are shot down first; but nobody waits for ever.)
			if (this.close() <= 2 || this.phaseTime > 900) {
				this.next();
			}
		} else {
			this.phase = 0;
			this.phaseTime = 0;
		}
	}

	/** How many are after the boats or the player just now. */
	int close() {
		Vec3 boats = this.fleet();
		return this.count(x -> x.foe && x.dying == 0 && x.mode != Ship.Mode.AWAY && (x.kind == Ship.Kind.SPRAT || x.kind == Ship.Kind.NETTER || x.kind == Ship.Kind.ANGLER && x.mode != Ship.Mode.HOLD)
				&& (x.distance(this.me) < 460.0 || boats != null && x.distance(boats) < 460.0));
	}

	/** The middle of the boats that are still on their way. */
	private @Nullable Vec3 fleet() {
		Vec3 sum = Vec3.ZERO;
		int n = 0;

		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.BOAT && ship.number < 5 && (ship.mode == Ship.Mode.LANE || ship == this.hooked)) {
				sum = sum.add(ship.pos());
				n++;
			}
		}

		return n == 0 ? null : sum.scale(1.0 / n);
	}

	private @Nullable Ship boat() {
		Ship best = null;

		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.BOAT && ship.mode == Ship.Mode.LANE && (best == null || this.random.nextInt(3) == 0)) {
				best = ship;
			}
		}

		return best;
	}

	/** What is on its posts from the beginning: the locks, and the winch that nobody has thought of yet. */
	private void lockGate(boolean codes) {
		if (this.count(x -> x.kind == Ship.Kind.WINCH) > 0) {
			return;
		}

		Ship w = new Ship(Ship.Kind.WINCH, true, new Vec3(-GATE + 14.0, 34.0, FENCE - 10.0), 0.0F, 0.0F);
		w.mode = Ship.Mode.STILL;
		w.goal = new Vec3(1.0, 0.0, 0.0);
		this.ships.add(w);

		if (!codes) {
			for (int side = -1; side <= 1; side += 2) {
				Ship l = new Ship(Ship.Kind.LOCK, true, new Vec3(side * (GATE - 17.0), side * 18.0 + 6.0, FENCE - 4.0), 0.0F, 0.0F);
				l.mode = Ship.Mode.STILL;
				l.number = side;
				l.goal = new Vec3(-side, 0.0, 0.0);
				this.ships.add(l);
			}
		}
	}

	/** The gate in the fence. phase 0: shut, 1: it goes open and they pass, 2: they are through. */
	private void gate() {
		Stage s = this.stages.get(this.stage);
		boolean codes = s.has.contains("codes");

		if (this.phase == 0) {
			if (codes && this.phaseTime == 50) {
				this.out.event("gate.codes");
			}

			int locks = this.count(x -> x.kind == Ship.Kind.LOCK);

			if (!codes && this.phaseTime > 60 && this.phaseTime % 260 == 100 && this.schools.size() < 2) {
				this.school(this.hard < 0.9F ? 4 : 5, this.me.pos().add(this.random.nextBoolean() ? 190.0 : -190.0, 60.0, -180.0), this.random.nextBoolean() ? this.boat() : null);
			}

			if (codes ? this.phaseTime > 170 : locks == 0) {
				this.phase(1);
				this.out.event("gate.open");
				this.out.sound("voyage.flight_jump", new Vec3(0.0, 0.0, FENCE), 1.0, 0.5);
			}

			return;
		}

		this.gate = Math.min(1.0F, this.gate + 0.018F);

		if (this.phase == 1) {
			int before = 0;
			Ship last = null;

			for (Ship ship : this.ships) {
				if (ship.kind == Ship.Kind.BOAT && ship.mode == Ship.Mode.LANE) {
					before++;

					if (last == null || ship.z < last.z) {
						last = ship;
					}
				}
			}

			// The last of them has the harpoon in its side before it is through.
			if (last != null && before <= 1 && last.z > FENCE - 96.0 && this.once("harpoon")) {
				for (Ship ship : this.ships) {
					if (ship.kind == Ship.Kind.WINCH) {
						this.winch = ship;
					}
				}

				this.hooked = last;
				this.hook = 1.0F;
				last.mode = Ship.Mode.STILL;
				last.goal = last.pos();
				this.out.sound("voyage.flight_hull", null, 1.0, 0.6);
				this.out.shake(0.4, 12);
			}

			if (this.hooked != null) {
				this.haul();
			}

			if (before == 0 && this.hooked == null && this.phaseTime > 60) {
				this.phase(2);
				this.out.event("boats." + this.boats);
			}
		} else if (this.phaseTime > 70) {
			this.next();
		}
	}

	/** The one on the harpoon is wound in. */
	private void haul() {
		Ship boat = this.hooked;
		Ship w = this.winch;

		if (boat == null) {
			return;
		}

		if (w == null || w.dead || w.dying > 0) {
			this.hooked = null;
			this.winch = null;
			boat.mode = Ship.Mode.LANE;
			this.out.event("harpoon.cut");
			this.sparks.shower(boat.pos().add(0.0, 5.0, 0.0), new Vec3(-0.3, 0.2, 0.0), 26);
			return;
		}

		this.hook -= (float) (1.0 / (330.0 / this.hard));
		Vec3 to = w.pos().add(16.0, 0.0, -6.0);
		Vec3 from = boat.goal == null ? boat.pos() : boat.goal;
		Vec3 at = from.lerp(to, 1.0 - this.hook);
		boat.x = at.x + Math.sin(boat.age * 0.31) * 0.35;
		boat.y = at.y + Math.sin(boat.age * 0.23) * 0.3;
		boat.z = at.z;
		boat.roll = 16.0F * Mth.sin(boat.age * 0.13F) - 14.0F;
		boat.yaw += (Mth.wrapDegrees(-70.0F - boat.yaw)) * 0.015F;

		if (this.hook <= 0.0F) {
			boat.mode = Ship.Mode.HOLD;
			this.hooked = null;
			this.boats--;
			this.out.event("boat.taken");

			if (this.boats <= 0) {
				this.out.event("convoy.lost");
				this.failed = 1;
			}
		}
	}

	/** phase 0: on the way to it, 1: in it, 2: after the one who tumbles, 3: with him on the line, 4: he is safe. */
	private void hulls() {
		Ship m = this.mate;

		switch (this.phase) {
			case 0 -> {
				if (this.phaseTime == 40) {
					this.out.event("wreck.go");
				}

				if (this.within && this.along < this.wreck.length() * 0.45) {
					// (Whoever came in at the far end has turned round.)
					this.entered(this.wreck);
				}
			}
			case 1 -> {
				Vec3 at = this.wreck.at(this.along);

				if (at.z > 2010.0) {
					this.once("gap");
				}

				if (at.z > 2170.0 && this.once("trench")) {
					this.hunters.dive(this.hangar(at.add(-900.0, 0.0, -900.0)));
				}

				if (at.z > 2960.0 && this.once("turbines")) {
					this.fire = this.along - 120.0;
				}

				if (this.fire > 0.0) {
					this.collapse();
				}

				this.hunters.mark(this.me.pos(), this.along);

				if (this.along > 130.0 && this.along < this.wreck.length() - 600.0 && this.phaseTime % 140 == 80) {
					this.hunters.come();
				}

				if (at.z > 3330.0 && m != null && this.once("mate.hit")) {
					// He is quick, and looks round for one: a wing goes.
					this.sparks.blast(m.pos(), m.moved(), 4.0);
					this.sparks.shower(m.pos(), m.moved().scale(0.7), 40);
					this.out.sound("voyage.flight_crash", m.pos(), 1.6, 0.9);
					m.number = 2;
				}
			}
			case 2 -> {
				if (m == null) {
					this.phase(4);
					return;
				}

				double far = m.distance(this.me);

				if (far < 60.0) {
					this.once("mate.near");
				}

				if (far < 17.0) {
					this.line = Math.min(1.0F, this.line + 1.0F / 34.0F);
				} else {
					this.line = Math.max(0.0F, this.line - 1.0F / 60.0F);
				}

				if (this.phaseTime % 90 == 30 && this.schools.isEmpty() && this.phaseTime > 100 && this.once("mate.sprats")) {
					this.school(5, this.me.pos().add(-150.0, 90.0, 220.0), null);
				}

				Ship help = this.boat(5);

				if (help == null) {
					// It has seen what happened, and is on its way already: a light far off at first.
					Vec3 end = this.wreck.at(this.wreck.length());
					Vec3 at = end.add(520.0, 150.0, 1050.0);
					Vec3 to = end.add(170.0, 46.0, 470.0);
					Vec3 way = to.subtract(at);
					help = new Ship(Ship.Kind.BOAT, false, at, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), 0.0F);
					help.number = 5;
					help.goal = to;
					help.mode = Ship.Mode.STILL;
					this.ships.add(help);
				}

				if (this.line >= 1.0F) {
					this.phase(3);
					this.out.event("mate.line");
					this.out.sound("voyage.flight_lock", null, 0.9, 0.7);
					// (Towards her, so that there is still a way to go.)
					Vec3 to = help.pos().subtract(this.me.pos());
					help.goal = this.me.pos().add(to.normalize().scale(Math.min(to.length(), 330.0)));
				}
			}
			case 3 -> {
				Ship boat = this.boat(5);
				this.free = 0.62;

				if (boat == null || m == null || this.me.distance(boat) < 34.0) {
					this.free = 1.0;
					this.line = 0.0F;
					this.out.event("mate.safe");
					this.out.sound("voyage.flight_lock", null, 0.8, 1.2);

					if (m != null) {
						m.mode = Ship.Mode.STILL;
						m.target = boat;
						m.timer = 0;
					}

					this.phase(4);
				}
			}
			default -> {
				if (this.phaseTime == 60) {
					Ship boat = this.boat(5);

					if (boat != null) {
						boat.mode = Ship.Mode.SCRIPT;
						boat.timer = 0;
					}
				}

				if (this.phaseTime > 100) {
					this.mate = null;
					this.next();
				}
			}
		}
	}

	/**
	 * Whom the large ones fire at: the boats on their way to the gate (close, but over their heads: they are to turn
	 * round), whoever flies to the wreck in the open (and in earnest, the longer one stays there), and the two who come
	 * out of it. Nobody else, and nobody they cannot see.
	 */
	private Watch.@Nullable Aim wanted() {
		if (this.won > 0 || this.failed > 0 || this.dead || this.within || this.leash.strayed()) {
			return null;
		}

		return switch (this.part()) {
			case CONVOY, GATE -> {
				Ship first = null;

				for (Ship ship : this.ships) {
					if (ship.kind == Ship.Kind.BOAT && ship.number < 5 && ship.mode == Ship.Mode.LANE && (first == null || ship.z > first.z)) {
						first = ship;
					}
				}

				yield first == null || first.z < 260.0 ? null : new Watch.Aim(first.pos(), first.moved(), 46.0, false);
			}
			case WRECK -> switch (this.phase) {
				case 0 -> new Watch.Aim(this.me.pos(), this.speed, 0.0, this.phaseTime > 420);
				case 2, 3 -> this.phaseTime < 60 ? null : new Watch.Aim(this.me.pos(), this.speed, 52.0, false);
				default -> null;
			};
			default -> null;
		};
	}

	void burstAt(Vec3 at, double size) {
		this.sparks.flash(at, size * 4.0, 0xFFB070, 6);
		this.sparks.trail(at, Vec3.ZERO, size * 1.6);
		this.sparks.shower(at, Vec3.ZERO, 9);
		double far = at.distanceTo(this.me.pos());
		this.out.sound("voyage.flight_blast", at, 0.8, 1.3 + this.random.nextDouble() * 0.3);

		if (far < 8.0) {
			this.wound(9.0F * this.hard, at);
		} else if (far < 16.0) {
			this.out.shake(0.14, 6);
		}
	}

	@Override
	void astray() {
		// Out of the trench, over the edge: there they see one.
		this.once("flak");

		if (this.flak-- <= 0) {
			this.flak = 9;
			this.burstAt(this.me.pos().add(this.speed.scale(3.0)).add(this.random.nextGaussian() * 6.0, 6.0 + this.random.nextGaussian() * 6.0, this.random.nextGaussian() * 6.0), 2.4);
		}
	}

	/** It comes down behind one. */
	private void collapse() {
		double pace = this.phaseTime < 50 ? 0.8 : 1.75 + 0.2 * this.hard;
		// (It never lets one get quite away, nor is it a wall.)
		this.fire = Math.max(this.fire + pace, this.along - 140.0);

		if (this.time % 5 == 0) {
			double a = this.fire + this.random.nextDouble() * 20.0;

			if (a < this.wreck.length() - 10.0) {
				double turn = this.random.nextDouble() * Math.PI * 2.0;
				double r = this.wreck.wide(a) * 0.7;
				this.sparks.blast(this.wreck.at(a, Math.cos(turn) * r, Math.sin(turn) * r), this.wreck.way(a).scale(1.1), 3.0 + this.random.nextDouble() * 1.6);
			}
		}

		if (this.time % 22 == 0) {
			this.once("collapse");
			this.out.shake(0.25, 14);
			this.out.sound("voyage.flight_blast", this.wreck.at(this.fire), 1.2, 0.6);
			// Something bursts ahead too.
			double a = Math.min(this.wreck.length() - 8.0, this.along + 50.0 + this.random.nextDouble() * 40.0);
			double turn = this.random.nextDouble() * Math.PI * 2.0;
			double r = this.wreck.wide(a) * 0.85;
			this.sparks.blast(this.wreck.at(a, Math.cos(turn) * r, Math.sin(turn) * r), Vec3.ZERO, 3.0);
		}

		if (this.fire > this.along - 4.0 && this.time % 6 == 0) {
			this.wound(9.0F * this.hard, this.wreck.at(this.fire - 10.0));
		}
	}

	// --- In the relay ----------------------------------------------------------------------------------------

	private void furnish() {
		for (int i = 0; i < 4; i++) {
			double a = Math.PI * 0.5 * i + Math.PI * 0.25;
			double z = this.hall + (i % 2 == 0 ? -20.0 : 20.0);
			double r = this.ear.wide(z) - 3.0;
			Vec3 at = this.ear.at(z, Math.cos(a) * r, Math.sin(a) * r);
			Ship c = new Ship(Ship.Kind.REED, true, at, 0.0F, 0.0F);
			c.goal = this.ear.at(z).subtract(at).normalize();
			// (Its place is its middle, not its foot.)
			c.x = c.x0 = at.x + c.goal.x * 6.0;
			c.y = c.y0 = at.y + c.goal.y * 6.0;
			c.z = c.z0 = at.z + c.goal.z * 6.0;
			c.mode = Ship.Mode.STILL;
			c.number = i;
			this.ships.add(c);
		}

		for (int i = 0; i < 9; i++) {
			double z = 190.0 + i / 3 * 170.0 + i % 3 * 11.0;
			this.cleaner(z, i * 2.2);
		}
	}

	private void cleaner(double along, double turn) {
		double r = this.ear.wide(along) - 1.2;
		Vec3 at = this.ear.at(along, Math.cos(turn) * r, Math.sin(turn) * r);
		Vec3 in = this.ear.at(along).subtract(at);
		Ship c = new Ship(Ship.Kind.CLEANER, true, at, (float) Math.toDegrees(Math.atan2(-in.x, in.z)), (float) -Math.toDegrees(Math.atan2(in.y, in.horizontalDistance())));
		c.mode = Ship.Mode.STILL;
		c.along = along;
		c.left = Math.cos(turn) * 2.4;
		c.up = Math.sin(turn) * 1.7;
		this.ships.add(c);
	}

	/** phase 0: to its mouth, 1: up to the hall and in it, 2: silence, 3: shut in, 4: the black one, 5: out. */
	private void relay() {
		this.ear.exit = this.phase >= 5 ? Math.min(1.0F, this.ear.exit + 0.05F) : this.ear.exit;

		if (this.within && this.phase >= 1) {
			this.pace = this.phase == 5 ? 1.05 : this.hall() ? 0.72 : 0.76;
		}

		switch (this.phase) {
			case 0 -> {
				if (this.phaseTime == 30) {
					this.out.event("relay.go");
				}

				if (this.me.z > EAR.z - 420.0) {
					this.once("quiet");
				}
			}
			case 1 -> {
				if (this.along > 150.0) {
					this.once("shutters");
				}

				if (this.hall() && this.once("hall")) {
					this.rockets = Math.max(this.rockets, 2);
				}

				if (this.hall() && this.stageTime % 200 == 0 && this.clung + this.count(x -> x.kind == Ship.Kind.CLEANER) < (this.hard < 0.9F ? 2 : 4)) {
					this.cleaner(this.hall + (this.random.nextBoolean() ? 44.0 : -44.0), this.random.nextDouble() * 6.0);
				}

				if (this.count(x -> x.kind == Ship.Kind.REED && x.number < 9) == 0) {
					this.phase(2);
					this.out.event("silence");
					this.out.shake(0.5, 40);
					this.ear.dark = true;
					this.dead = true;
					this.bolts.clear();

					for (Ship ship : List.copyOf(this.ships)) {
						if (ship.kind == Ship.Kind.CLEANER || ship.kind == Ship.Kind.SPRAT) {
							ship.dead = true;
						}
					}

					this.ships.removeIf(x -> x.dead);
				}
			}
			case 2 -> {
				if (this.phaseTime == 55) {
					this.out.event("song");
				}

				this.song = Mth.clamp((this.phaseTime - 60) / 60.0F, 0.0F, 1.0F);

				if (this.phaseTime > 330) {
					this.phase(3);
					this.dead = false;
					this.ear.dark = false;
					this.shield = 100.0F;
					this.out.event("trapped");
					this.out.sound("voyage.flight_alarm", null, 0.9, 0.7);
					this.out.flash(0.35, 0xFF6040);

					for (int i = 0; i < (this.hard < 0.9F ? 5 : 7); i++) {
						this.chaser(this.hall0 - 46.0 - i * 11.0);
					}
				}
			}
			case 3 -> {
				this.song = Math.max(0.0F, this.song - 0.03F);

				if (this.phaseTime > 210 || this.hull < 40.0F && this.phaseTime > 90) {
					this.phase(4);
					this.out.event("blade");
					Vec3 door = this.ear.at(this.exit);
					this.sparks.blast(door, Vec3.ZERO, 14.0);
					this.sparks.flash(door, 60.0, 0xFFE8D0, 16);
					this.out.sound("voyage.flight_blast", null, 1.0, 0.55);
					this.out.shake(0.9, 30);
					this.ear.exit = 0.75F;
					this.blade = new Ship(Ship.Kind.BLADE, false, this.ear.at(this.exit + 90.0), 0.0F, 0.0F);
					this.blade.mode = Ship.Mode.SCRIPT;
					this.blade.along = this.exit + 90.0;
					Vec3 look = this.me.pos().subtract(this.blade.pos());
					this.blade.yaw = this.blade.yaw0 = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
					this.blade.pitch = this.blade.pitch0 = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));
					this.ships.add(this.blade);
				}
			}
			case 4 -> {
				if (this.phaseTime > 40 && this.phaseTime % 9 == 0) {
					this.reap();
				}

				if (this.phaseTime > 120 && this.count(x -> x.foe && x.kind == Ship.Kind.SPRAT) == 0 && this.once("blade.done")) {
					this.phaseTime = 121;
				}

				if (this.told.contains("blade.done") && this.phaseTime > 175) {
					this.phase(5);
					this.out.event("way.out");
				}
			}
			default -> {
			}
		}
	}

	/** One of those that come in after the player once it is shut. */
	private void chaser(double along) {
		Ship ship = new Ship(Ship.Kind.SPRAT, true, this.ear.at(along), this.me.yaw, 0.0F);
		ship.mode = Ship.Mode.CHASE;
		ship.speed = ship.pace = 1.6;
		ship.skill = 0.35F;
		ship.number = 50 + this.random.nextInt(9);
		ship.cool = 40 + this.random.nextInt(40);
		this.ships.add(ship);
	}

	/** The black one takes the next of them; it needs one shot each. */
	private void reap() {
		Ship from = this.blade;
		Ship best = null;

		for (Ship ship : this.ships) {
			if (ship.foe && ship.dying == 0 && (ship.kind == Ship.Kind.SPRAT || ship.kind == Ship.Kind.CLEANER) && (best == null || ship.distance(this.me) < best.distance(this.me))) {
				best = ship;
			}
		}

		if (from == null || best == null) {
			return;
		}

		Bolt bolt = this.shoot(from, from.pos().add(from.ahead().scale(7.0)), best.pos().subtract(from.pos()), 26.0, 0.0F, false, 0xFF3020);
		bolt.show = true;
		bolt.life = Math.max(1, (int) (best.distance(from) / 26.0));
		bolt.longer = 20.0F;
		bolt.size = 0.2F;
		best.health = 0.0F;
		best.dying = 2;
		this.out.sound("voyage.flight_turret", from.pos(), 1.4, 0.55);
	}

	/** What clings to the hull. */
	private void cleaners() {
		int n = 0;

		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.kind == Ship.Kind.CLEANER && ship.mode == Ship.Mode.HOLD && ship.dying == 0) {
				n++;
			}
		}

		if (n > this.clung) {
			this.once("cleaners");
		}

		this.clung = n;

		if (this.part() == Part.RELAY) {
			this.free = Math.max(0.55, 1.0 - n * 0.12);
		}

		if (n > 0 && this.time % 24 == 0) {
			this.wound((1.6F + n * 1.4F) * this.hard, null);
			this.out.sound("voyage.flight_scrape", null, 0.5, 1.4);
		}
	}

	@Override
	boolean mends() {
		return this.hurt > 90 && this.clung == 0;
	}

	@Override
	void rolled() {
		if (this.clung == 0) {
			return;
		}

		this.out.event("cleaners.off");

		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.CLEANER && ship.mode == Ship.Mode.HOLD) {
				ship.mode = Ship.Mode.AWAY;
				ship.timer = 8 + this.random.nextInt(9);
				ship.goal = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).normalize().scale(1.5).add(this.speed.scale(0.4));
			}
		}
	}

	@Override
	@Nullable Vec3 calls() {
		return this.blade != null && this.phase == 4 && this.phaseTime < 46 ? this.blade.pos() : null;
	}

	// --- The tunnels -------------------------------------------------------------------------------------------

	@Override
	void entered(Route r) {
		if (r == this.wreck && this.phase == 0) {
			if (this.along > this.wreck.length() * 0.45) {
				// The far end is no way in: it does not count, and the arrow still shows the other one.
				this.told("wreck.behind");
				return;
			}

			this.phase(1);
			this.pace = 1.08;
			this.out.event("wreck.in");
		} else if (r == this.ear && this.phase == 0) {
			this.phase(1);
			this.out.event("relay.in");
		}
	}

	@Override
	void left(Route r) {
		if (r == this.cave) {
			this.next();
		} else if (r == this.wreck) {
			if (this.phase == 0) {
				return;
			}

			this.phase(2);
			this.pace = 1.0;
			this.fire = -1.0;
			this.route = null;
			this.line = 0.0F;
			this.out.event("wreck.out");
			this.out.shake(0.8, 30);
			Vec3 mouth = this.wreck.at(this.wreck.length());

			for (int i = 0; i < 6; i++) {
				this.sparks.blast(mouth.add(this.random.nextGaussian() * 18.0, this.random.nextGaussian() * 14.0, -14.0 + this.random.nextGaussian() * 9.0), new Vec3(0.0, 0.0, 0.5), 8.0 + this.random.nextDouble() * 6.0);
			}
		} else {
			this.next();
		}
	}

	// --- The end -------------------------------------------------------------------------------------------------

	@Override
	void ending() {
		Part part = this.part();

		if (this.won == 1 && part == Part.RELAY) {
			this.out.event("out");
		}

		if (part == Part.CAVE && this.won == 1) {
			this.out.flash(1.0, 0xFFFFFF);
		}

		if (part == Part.RELAY && this.won > 30) {
			// It goes out, and the fence with it.
			if (this.won % 9 == 0 && this.gone < 10) {
				this.gone++;
				this.out.sound("voyage.flight_hot", null, 0.5, 0.6);
			}
		}

		if (++this.won > (part == Part.RELAY ? 175 : part == Part.CAVE ? 10 : 60)) {
			this.outcome = Outcome.WON;
		}
	}

	@Override
	Eye last(Vec3 at, float t) {
		Vec3 on = this.me.ahead();

		if (this.part() == Part.RELAY) {
			// From ahead of her, back at what she leaves behind.
			Vec3 side = on.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
			Vec3 eye = at.add(on.scale(Mth.clamp(5.0 + t * 0.6, 0.0, 26.0))).add(side.scale(9.0 - t * 0.03)).add(0.0, 2.6 + t * 0.03, 0.0);
			Vec3 to = at.add(0.0, 0.6, 0.0).subtract(on.scale(30.0)).subtract(eye);
			return TurretBattle.look(eye, to.normalize(), new Vec3(0.06, 1.0, 0.0).normalize());
		}

		return new Eye(at.subtract(on.scale(12.0)).add(0.0, 4.0, 0.0), this.me.yaw, this.me.pitch, 0.0F);
	}

	// --- The others ------------------------------------------------------------------------------------------------

	@Override
	void others() {
		for (School school : List.copyOf(this.schools)) {
			this.swim(school);
		}

		for (Pair pair : List.copyOf(this.pairs)) {
			this.carry(pair);
		}

		if (this.won == 0 && this.failed == 0 && this.part() == Part.GATE && this.phase < 2) {
			this.posts();
		}

		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.dead) {
				continue;
			}

			if (ship.dying > 0 && ship.mode != Ship.Mode.STILL) {
				ship.go();
				this.hunters.wall(ship);
				continue;
			}

			if (ship.foe && ship.mode == Ship.Mode.AWAY && ship.kind != Ship.Kind.CLEANER) {
				this.depart(ship);
				continue;
			}

			switch (ship.kind) {
				case BOAT -> this.sail(ship);
				case MATE -> this.wing(ship);
				case ANGLER -> this.angle(ship);
				case MINE -> this.drift(ship);
				case REED -> this.reed(ship);
				case CLEANER -> this.clean(ship);
				case BLADE -> this.shadow(ship);
				case SPRAT -> {
					if (ship.mode == Ship.Mode.LANE) {
						this.hunters.fly(ship);
					} else if (ship.mode == Ship.Mode.EVADE) {
						this.hunters.swoop(ship);
					} else if (ship.mode == Ship.Mode.CHASE) {
						this.chase(ship);
					}
				}
				default -> {
				}
			}
		}
	}

	// Where they come from and where they go ...

	/** Whether one could see something there just now. */
	boolean seen(Vec3 at) {
		Eye eye = this.eye(1.0F);
		Vec3 to = at.subtract(eye.at());
		double far = to.length();
		return far < 20.0 || to.scale(1.0 / far).dot(new Vec3(eye.ahead())) > 0.40;
	}

	/** Below the hangar of the star destroyer that is nearest to a place (but not next to the player). */
	private Vec3 hangar(Vec3 near) {
		Vec3 best = null;

		for (int i = 0; i < Watch.SHIPS.length; i++) {
			Vec3 at = Watch.hangar(i);

			if (at.distanceTo(this.me.pos()) > 420.0 && (best == null || at.distanceTo(near) < best.distanceTo(near))) {
				best = at;
			}
		}

		return best == null ? near.add(0.0, 500.0, 900.0) : best;
	}

	/** Where some of them can come from: that place, if nobody looks there; else from their ship, and that takes them a moment. */
	private Vec3 from(Vec3 place) {
		return this.seen(place) ? this.hangar(place) : place;
	}

	/** They are quick as long as it is far. */
	static double hurry(double far) {
		return Math.max(0.0, Math.min(13.0, (far - 210.0) * 0.022));
	}

	/** Not through the fence: over it, or below. */
	private Vec3 over(Vec3 from, Vec3 to) {
		if ((from.z - FENCE) * (to.z - FENCE) >= 0.0 || this.part() == Part.WRECK || this.part() == Part.RELAY) {
			return to;
		}

		double y = Mth.lerp((FENCE - from.z) / (to.z - from.z), from.y, to.y);

		if (Math.abs(y) > 118.0) {
			return to;
		}

		return new Vec3(Mth.lerp(0.7, from.x, to.x), from.y >= 0.0 ? 150.0 : -150.0, FENCE);
	}

	/** Home, faster and faster; gone when it is out of sight, or a dot before its own ship. */
	private void depart(Ship ship) {
		if (ship.goal != null && ship.distance(ship.goal) < 60.0) {
			ship.goal = null;
		}

		Vec3 home = this.hangar(ship.pos());
		Vec3 to = this.over(ship.pos(), ship.goal == null ? home : ship.goal);
		ship.steer(to.subtract(ship.pos()), ship.kind == Ship.Kind.ANGLER ? 2.2F : 3.2F);
		ship.pace = Math.min(8.0, 2.6 + ++ship.timer * 0.035);
		this.keepOff(ship);
		ship.go();
		double far = ship.distance(this.me);

		if (far > 1300.0 || ship.distance(home) < 110.0 && far > 400.0 || far > 130.0 && (!this.seen(ship.pos()) || this.within && this.route != null && !this.route.sky(this.along))) {
			ship.dead = true;
			this.ships.remove(ship);
		}
	}

	/** It has had enough. */
	private void away(Ship ship, @Nullable Vec3 over) {
		ship.mode = Ship.Mode.AWAY;
		ship.timer = 0;
		ship.goal = over;
	}

	// Schools ...

	private void school(int count, Vec3 place, @Nullable Ship target) {
		Vec3 at = this.from(place);
		Vec3 to = (target == null ? this.me.pos() : target.pos()).subtract(at);
		Ship head = new Ship(Ship.Kind.SPRAT, true, at, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
		head.speed = head.pace = 3.0 + hurry(to.length());
		School s = new School(head);
		s.target = target;

		for (int i = 0; i < count; i++) {
			Ship ship = new Ship(Ship.Kind.SPRAT, true, at.add(this.random.nextGaussian() * 12.0, this.random.nextGaussian() * 6.0, this.random.nextGaussian() * 12.0), head.yaw, head.pitch);
			ship.speed = ship.pace = head.speed;
			ship.number = i;
			ship.skill = 0.32F + (this.hard - 1.0F) * 0.4F;
			ship.cool = 20 + this.random.nextInt(50);
			ship.mode = Ship.Mode.RUN;
			s.all.add(ship);
			this.ships.add(ship);
		}

		this.schools.add(s);
		this.out.sound("voyage.tie_pass", this.me.pos().add(at.subtract(this.me.pos()).normalize().scale(60.0)), 1.1, 1.3);
	}

	private void swim(School s) {
		int before = s.all.size();
		s.all.removeIf(ship -> ship.dead || ship.dying > 0);

		if (s.all.size() < before) {
			// One is gone: they burst apart, and find each other again.
			s.scare = 34;
		}

		if (s.all.isEmpty()) {
			this.schools.remove(s);
			return;
		}

		s.age++;
		s.scare = Math.max(0, s.scare - 1);
		Ship h = s.head;
		h.keep();

		if (s.target != null && (s.target.dead || s.target.mode == Ship.Mode.SCRIPT || s.target.mode == Ship.Mode.HOLD)) {
			s.target = null;
		}

		// (A handful of them is nothing by itself, and after a while they have had enough.)
		boolean home = s.mode == 3 || s.all.size() <= 2 && s.age > 160 || s.age > 1100 || this.within;
		Vec3 at = s.target == null ? this.me.pos() : s.target.pos();
		Vec3 moved = s.target == null ? this.speed : s.target.moved();

		if (home) {
			// Each to its side, and home.
			for (Ship ship : s.all) {
				double side = ship.number % 2 == 0 ? 1.0 : -1.0;
				this.away(ship, ship.pos().add(ship.ahead().scale(150.0)).add(side * (50.0 + ship.number * 9.0), 60.0, 0.0));
			}

			this.schools.remove(s);
			return;
		} else {
			switch (s.mode) {
				case 0 -> {
					h.pace = 2.7 + hurry(h.distance(at));
					h.steer(this.over(h.pos(), lead(h.pos(), at, moved, 3.0)).subtract(h.pos()), 3.4F);

					if (h.distance(at) < 34.0) {
						s.mode = 1;
						s.timer = 24;
						this.out.sound("voyage.tie_pass", h.pos(), 1.3, 1.25);
					}
				}
				case 1 -> {
					if (--s.timer <= 0) {
						s.mode = 2;
						s.timer = 110;
						double turn = this.random.nextDouble() * Math.PI * 2.0;
						h.goal = this.me.pos().add(this.me.ahead().scale(120.0)).add(Math.cos(turn) * 130.0, Math.sin(turn) * 90.0, 40.0);
					}
				}
				default -> {
					h.pace = 3.0;
					h.steer(this.over(h.pos(), h.goal == null ? at : h.goal).subtract(h.pos()), 3.6F);

					if (--s.timer <= 0 || h.goal != null && h.distance(h.goal) < 40.0) {
						s.mode = 0;
						s.target = this.random.nextInt(5) < 3 ? this.boat() : null;
						s.timer = 0;
					}
				}
			}
		}

		this.keepOff(h);
		h.go();
		double a = Math.toRadians(h.yaw);
		Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
		Vec3 ahead = h.ahead();
		Vec3 up = right.cross(ahead);
		// The leader, and behind him one to each side, in pairs: close while they come, wide before they fire. Once through
		// they part to both sides, and so they do when one of them is hit.
		double far = h.distance(at);
		double wide = (s.mode == 0 ? Mth.clamp(15.0 - (far - 90.0) * 0.05, 7.5, 15.0) : 15.0 + Math.min(34.0, (s.mode == 1 ? 24 - s.timer : 134 - s.timer) * 0.55)) * (1.0 + s.scare * 0.035);

		for (int i = 0; i < s.all.size(); i++) {
			Ship ship = s.all.get(i);
			int row = (i + 1) / 2;
			double side = i == 0 ? 0.0 : i % 2 == 0 ? -1.0 : 1.0;
			double sway = Math.sin(ship.age * 0.045 + ship.id * 1.7) * 1.6;
			Vec3 spot = h.pos().add(right.scale(side * (row * wide * 0.8 + 2.0) + sway)).add(up.scale((row % 2 == 0 ? 3.5 : -3.0) * (i == 0 ? 0.0 : 1.0) + Math.cos(ship.age * 0.038 + ship.id) * 1.4 + side * s.scare * 0.35)).subtract(ahead.scale(row * 6.5 - 4.0)).add(ahead.scale(14.0));
			Vec3 to = spot.subtract(ship.pos());
			this.pass(ship, to);
			ship.pace = Mth.clamp(h.speed + (to.length() - 14.0) * 0.06, 1.4, Math.max(4.6, h.speed + 2.4));
			this.keepOff(ship);
			ship.go();

			if (s.mode == 0) {
				double toMe = ship.distance(this.me);
				boolean mine = s.target == null || toMe < 90.0 && ship.off(this.me.pos()) < 9.0;
				Vec3 prey = mine ? this.me.pos() : at;
				this.fire(ship, prey, mine ? this.speed : moved, ship.distance(prey), mine);
			}
		}
	}

	/** Turns to where it wants to go, but not into the player's ship. */
	private void pass(Ship ship, Vec3 to) {
		Vec3 d = this.me.pos().subtract(ship.pos());
		double far = d.length();
		Vec3 on = ship.moved().subtract(this.speed);
		double t = Mth.clamp(d.dot(on) / Math.max(0.01, on.lengthSqr()), 0.0, 16.0);
		Vec3 miss = on.scale(t).subtract(d);

		if (far < 60.0 && far > 0.1 && t > 0.0 && miss.length() < 9.0) {
			// (Which way it goes by is the way it is going by already.)
			Vec3 by = miss.length() < 0.5 ? new Vec3(0.0, 1.0, 0.0) : miss.normalize();
			ship.steer(ship.ahead().scale(20.0).add(by.scale(16.0)), (float) (6.0 / Math.max(1.0, ship.speed / 3.4)));
		} else {
			ship.steer(to, (float) (7.5 / Math.max(1.0, ship.speed / 3.4)));
		}
	}

	void fire(Ship ship, Vec3 at, Vec3 moved, double far, boolean mine) {
		if (--ship.cool > 0 || far > 150.0 || far < 10.0 || ship.off(at) > 13.0 || this.won > 0 || this.dead) {
			return;
		}

		if (ship.burst <= 0) {
			ship.burst = 2 + this.random.nextInt(2);
		}

		Vec3 from = ship.pos().add(ship.ahead().scale(1.8));
		double miss = (1.15 - ship.skill) * (1.7 + far * 0.036);
		Vec3 to = lead(from, at, moved, 5.6).add(new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(miss));
		Bolt bolt = this.shoot(ship, from, to.subtract(from), 5.6, mine ? 6.0F * this.hard : 6.5F * this.hard, true, RED_BOLT);
		bolt.life = 32;
		bolt.size = 0.13F;
		bolt.along = ship.mode == Ship.Mode.LANE ? ship.along : this.along;
		this.out.sound("voyage.flight_tie_gun", from, 0.7, 1.25 + this.random.nextDouble() * 0.2);

		if (--ship.burst > 0) {
			ship.cool = 5;
		} else {
			ship.cool = (int) ((44 + this.random.nextInt(50)) / this.hard);
		}
	}

	// ... nets ...

	private void pair(Vec3 place) {
		Vec3 at = this.from(place);
		Pair p = new Pair(at);

		for (int i = 0; i < 2; i++) {
			Ship ship = new Ship(Ship.Kind.NETTER, true, at.add(i == 0 ? -9.0 : 9.0, 0.0, 0.0), 180.0F, 0.0F);
			ship.number = i == 0 ? -1 : 1;
			ship.mode = Ship.Mode.RUN;
			p.of[i] = ship;
			this.ships.add(ship);
		}

		this.pairs.add(p);
		this.out.sound("voyage.tie_pass", this.me.pos().add(at.subtract(this.me.pos()).normalize().scale(60.0)), 1.1, 0.8);
	}

	private void carry(Pair p) {
		p.age++;
		Ship a = p.of[0];
		Ship b = p.of[1];
		boolean one = a.dead || a.dying > 0;
		boolean two = b.dead || b.dying > 0;

		if (one || two || p.age > 1500 || p.boat != null && p.boat.mode != Ship.Mode.LANE) {
			// Torn: the other one makes off.
			if (p.caught) {
				this.out.event("net.cut");
				this.out.sound("voyage.flight_kill", null, 0.7, 0.7);
			}

			if (p.boat != null) {
				p.boat.pace = BOATS;
			}

			p.caught = false;
			p.boat = null;

			for (Ship ship : p.of) {
				if (!ship.dead && ship.dying == 0) {
					ship.speed = Math.max(ship.speed, 1.2);
					this.away(ship, ship.pos().add(ship.ahead().scale(140.0)).add(ship == a ? -70.0 : 70.0, 90.0, 0.0));
				}
			}

			this.pairs.remove(p);
			return;
		}

		if (p.boat == null || p.boat.dead) {
			p.boat = this.boat();

			if (p.boat == null) {
				p.age = 9999;
				return;
			}
		}

		Ship boat = p.boat;
		Vec3 to = boat.pos().add(0.0, 0.0, p.caught ? 0.0 : 10.0).subtract(p.at);
		double far = to.length();
		double wide = p.caught ? 10.5 : 14.0;

		if (!p.caught) {
			p.at = p.at.add(this.over(p.at, p.at.add(to)).subtract(p.at).normalize().scale(Math.min(far, far > 140.0 ? 1.9 + hurry(far) : 1.05 + 0.2 * this.hard)));

			if (far < 9.0) {
				p.caught = true;
				this.out.event("net.caught");
				this.out.sound("voyage.flight_alarm", null, 0.6, 0.9);
				this.sparks.ring(boat.pos(), 5.0, 1.2, 0xFF9070, 16);
			}
		} else {
			// It drags the boat out of the lane, down to where nobody helps.
			boat.pace = 0.05;
			boat.left += 0.05 * Math.signum(boat.left == 0.0 ? 1.0 : boat.left);
			boat.up -= 0.06;
			p.at = boat.pos();
			this.bite(boat, 0.34F * this.hard);

			if (p.age % 11 == 0) {
				this.sparks.hit(boat.pos().add(this.random.nextGaussian() * 5.0, this.random.nextGaussian() * 4.0, this.random.nextGaussian() * 8.0), boat.moved(), 0xFF8060, true);
			}
		}

		Vec3 way = p.caught ? new Vec3(0.0, 0.0, 1.0) : to.normalize();
		Vec3 right = way.cross(new Vec3(0.0, 1.0, 0.0)).normalize();

		for (int i = 0; i < 2; i++) {
			Ship ship = p.of[i];
			double side = i == 0 ? -1.0 : 1.0;
			Vec3 spot = p.at.add(right.scale(side * (wide + Math.sin(p.age * 0.05) * 1.5))).add(0.0, Math.sin(p.age * 0.07 + i) * 2.0 + (p.caught ? 3.0 : 0.0), 0.0);
			Vec3 on = spot.subtract(ship.pos());
			double l = Math.min(on.length(), 2.6 + hurry(far));

			if (on.length() > 0.01) {
				// (They are heavy enough not to change their way from one moment to the next.)
				Vec3 step = (p.age < 2 ? on.normalize().scale(l) : ship.goal == null ? ship.moved() : ship.goal).scale(0.86).add(on.normalize().scale(l * 0.14));
				ship.goal = step;
				ship.x += step.x;
				ship.y += step.y;
				ship.z += step.z;
			}

			float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
			ship.yaw = Mth.wrapDegrees(ship.yaw + Mth.wrapDegrees(yaw - ship.yaw) * 0.12F);
			ship.pitch += ((float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())) - ship.pitch) * 0.12F;
			// (Its sickles look to the other one.)
			ship.number = right.dot(new Vec3(Math.cos(Math.toRadians(ship.yaw)), 0.0, Math.sin(Math.toRadians(ship.yaw)))) * side > 0.0 ? -1 : 1;
			ship.roll = 8.0F * Mth.sin(p.age * 0.05F + i * 2.0F);
		}

		// Whoever flies into it is in it too.
		if (near(a.pos(), b.pos(), this.me.pos()) < 4.5 && this.rolling == 0 && this.once("net.me." + p.age / 200)) {
			this.energy = 0.0F;
			this.speed = this.speed.scale(0.3);
			this.me.speed *= 0.3;
			this.wound(18.0F * this.hard, p.at);
			this.sparks.ring(this.me.pos(), 3.0, 1.0, 0xFF9070, 12);
			this.out.shake(0.6, 16);
		}
	}

	/** A boat is hurt by something other than a shot. */
	private void bite(Ship boat, float much) {
		if (boat.mode == Ship.Mode.SCRIPT || boat.mode == Ship.Mode.HOLD) {
			return;
		}

		boat.health -= much;
		boat.hit = Math.min(boat.hit, 3);

		if (boat.health < boat.most * 0.5F) {
			this.once("boat.hit");
		}

		if (boat.health <= 0.0F) {
			this.turnBack(boat);
		}
	}

	/** It has had enough: smoke, and home. Nobody dies in it. */
	private void turnBack(Ship boat) {
		if (boat.mode == Ship.Mode.HOLD) {
			return;
		}

		if (boat == this.hooked) {
			boat.health = 1.0F;
			return;
		}

		boat.mode = Ship.Mode.HOLD;
		boat.timer = 0;
		boat.health = 1.0F;
		this.boats--;
		this.out.event("boat.lost");
		this.sparks.blast(boat.pos().add(3.0, 3.0, -5.0), boat.moved(), 5.0);
		this.out.sound("voyage.flight_blast", boat.pos(), 1.4, 0.8);
	}

	// ... boats ...

	private void sail(Ship ship) {
		ship.roll = 2.0F * Mth.sin(ship.age * 0.03F + ship.id);

		switch (ship.mode) {
			case LANE -> {
				Part part = this.part();
				double stop = part == Part.GATE && this.phase >= 1 ? 1.0E9 : this.berth(ship);

				if (part == Part.GATE && this.phase >= 1) {
					// One after the other through the middle.
					boolean turn = true;

					for (Ship other : this.ships) {
						turn &= other == ship || other.kind != Ship.Kind.BOAT || other.mode != Ship.Mode.LANE || other.number > ship.number || other.z > ship.z + 42.0;
					}

					ship.pace = turn && this.gate > 0.8F ? 1.05 : 0.05;
					ship.left += (0.0 - ship.left) * (turn ? 0.02 : 0.0);
					ship.up += (0.0 - ship.up) * 0.01;
				} else if (ship.z > stop) {
					ship.pace = 0.0;
				} else if (ship.pace > 0.1 || this.netted(ship) == null) {
					ship.pace = Math.min(BOATS, (stop - ship.z) * 0.03 + 0.02);
				}

				ship.speed += (ship.pace - ship.speed) * 0.06;
				ship.z += ship.speed;
				ship.x += (ship.left - ship.x) * 0.05;
				ship.y += (ship.up + Math.sin(ship.age * 0.021 + ship.id) * 0.8 - ship.y) * 0.05;
				ship.health = Math.min(ship.most, ship.health + 0.03F);

				if (ship.health < ship.most * 0.4F && this.time % 4 == 0) {
					this.sparks.trail(ship.pos().add(2.0, 3.0, -8.0), ship.moved(), 1.6);
				}

				if (ship.z > FENCE + 46.0) {
					ship.mode = Ship.Mode.SCRIPT;
					ship.timer = 0;
				}
			}
			case SCRIPT -> {
				ship.timer++;

				// First it turns up and to the side: straight ahead lies the wreck, and there it has to be past everything before it jumps.
				if (ship.timer <= TURNS) {
					ship.pace = 1.05;
					ship.speed += (ship.pace - ship.speed) * 0.08;
					ship.steer(ship.number == 5 ? new Vec3(0.30, 0.80, 0.55) : new Vec3(ship.number % 2 == 0 ? 0.34 : -0.34, 0.70, 0.62), 1.5F);
				} else {
					ship.pace = 1.05 + Math.pow((ship.timer - TURNS) * 0.045, 4.0);
					ship.speed = ship.pace;
				}

				ship.go();

				if (ship.timer == TURNS + 58) {
					this.sparks.flash(ship.pos(), 16.0, 0xCFE8FF, 10);
					this.sparks.ring(ship.pos(), 4.0, 2.0, 0x9CD8FF, 12);
					this.out.sound("voyage.flight_jump", ship.pos(), 1.0, 1.0);

					if (ship.number < 5) {
						this.out.event("boat.through");
					}

					ship.dead = true;
				}
			}
			case HOLD -> {
				// Round, and home.
				ship.timer++;

				if (this.part() == Part.GATE && ship.goal != null) {
					return;
				}

				ship.steer(new Vec3(ship.left < 0.0 ? -0.6 : 0.6, -0.35, -0.8), 1.4F);
				ship.go();

				if (this.time % 4 == 0) {
					this.sparks.trail(ship.pos().add(0.0, 3.0, 0.0), ship.moved(), 1.8);
				}

				ship.pace = Math.min(3.0, 1.0 + ship.timer * 0.004);

				if (ship.timer > 200 && ship.distance(this.me) > 160.0 && !this.seen(ship.pos()) || ship.distance(this.me) > 1300.0) {
					ship.dead = true;
					this.ships.remove(ship);
				}
			}
			default -> {
				if (ship.number == 5 && ship.goal != null) {
					// Whoever turned round once more: it comes, and waits.
					Vec3 to = ship.goal.subtract(ship.pos());
					double far = to.length();
					ship.speed += (Math.min(3.2, far * 0.03) - ship.speed) * 0.05;

					if (far > 0.5) {
						Vec3 on = to.normalize().scale(Math.min(far, ship.speed));
						ship.x += on.x;
						ship.y += on.y;
						ship.z += on.z;
					}

					if (far > 24.0) {
						ship.yaw = Mth.wrapDegrees(ship.yaw + Mth.clamp(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-to.x, to.z)) - ship.yaw) * 0.04F, -1.2F, 1.2F));
					}
				}
			}
		}
	}

	/** Where that boat waits before the gate: the first of those that are left at the front, the others behind it. */
	private double berth(Ship boat) {
		int before = 0;

		for (Ship other : this.ships) {
			if (other.kind == Ship.Kind.BOAT && other.mode == Ship.Mode.LANE && other.number < boat.number) {
				before++;
			}
		}

		return FENCE - 78.0 - before * 34.0;
	}

	/** Whether all boats that are left lie before the gate. */
	private boolean moored() {
		for (Ship ship : this.ships) {
			if (ship.kind == Ship.Kind.BOAT && ship.mode == Ship.Mode.LANE && ship.z < this.berth(ship) - 6.0) {
				return false;
			}
		}

		return true;
	}

	private @Nullable Pair netted(Ship boat) {
		for (Pair p : this.pairs) {
			if (p.caught && p.boat == boat) {
				return p;
			}
		}

		return null;
	}

	// ... the one who flies along ...

	private void wing(Ship ship) {
		ship.health = Math.min(ship.most, ship.health + 0.1F);

		if (ship != this.mate && ship.target != null) {
			this.aboard(ship, ship.target);
			return;
		}

		if (this.part() == Part.WRECK) {
			this.lead(ship);
			return;
		}

		Ship foe = null;

		for (Ship other : this.ships) {
			if (other.foe && other.dying == 0 && (other.kind == Ship.Kind.SPRAT || other.kind == Ship.Kind.NETTER) && other != this.lock && other.distance(this.me) < 330.0 && (foe == null || other.distance(ship) < foe.distance(ship))) {
				foe = other;
			}
		}

		if (foe == null || ship.distance(this.me) > 260.0) {
			this.beside(ship, -1.0);
			return;
		}

		double far = ship.distance(foe);
		Vec3 to = lead(ship.pos(), foe.pos(), foe.moved(), 8.0).subtract(ship.pos());

		if (ship.timer > 0) {
			ship.timer--;
			ship.steer(ship.goal == null ? to : ship.goal.subtract(ship.pos()), 3.6F);
		} else {
			ship.steer(to, 3.8F);

			if (far < 24.0) {
				ship.timer = 34;
				ship.goal = ship.pos().add(ship.ahead().scale(120.0)).add(-50.0, 44.0, 0.0);
			}
		}

		ship.pace = far > 90.0 ? 3.3 : 2.4;
		this.keepOff(ship);
		ship.go();

		if (--ship.cool < 0 && far < 150.0 && ship.off(foe.pos()) < 9.0) {
			Vec3 miss = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian()).scale(3.0);
			Vec3 at = ship.pos().add(ship.ahead().scale(3.0));
			Bolt bolt = this.shoot(ship, at, meet(at, foe.pos(), foe.moved(), 8.0).add(miss).subtract(at), 8.0, 4.5F, false, 0x9CD8FF);
			bolt.life = 26;
			ship.cool = ship.burst++ % 5 == 4 ? 36 : 4;
		}
	}

	/** Alongside the boat, and gone with it. */
	private void aboard(Ship ship, @Nullable Ship boat) {
		if (boat == null || boat.dead) {
			ship.dead = true;
			return;
		}

		Vec3 to = boat.pos().add(0.0, 7.5, 0.0).subtract(ship.pos());
		double k = Math.min(1.0, 0.03 + ship.timer++ * 0.0035);
		ship.x += to.x * k;
		ship.y += to.y * k;
		ship.z += to.z * k;
		ship.roll *= 0.9F;
		ship.pitch *= 0.9F;
	}

	private void beside(Ship ship, double side) {
		double a = Math.toRadians(this.me.yaw);
		Vec3 right = new Vec3(-Math.cos(a), 0.0, -Math.sin(a));
		Vec3 at = this.me.pos().add(right.scale(side * 15.0)).add(this.me.ahead().scale(12.0)).add(0.0, 3.0 + Math.sin(ship.age * 0.03 + ship.id), 0.0);
		Vec3 to = at.subtract(ship.pos());
		double far = to.length();
		ship.steer(to.add(this.me.ahead().scale(70.0)), 4.0F);
		ship.pace = Mth.clamp(this.me.speed + to.dot(this.me.ahead()) * 0.05, 0.5, 6.0);
		ship.speed += (ship.pace - ship.speed) * 0.10;
		this.keepOff(ship);
		ship.go();

		if (far < 30.0) {
			// (Gently to his place, whatever the angles say.)
			ship.x += to.x * 0.03;
			ship.y += to.y * 0.03;
			ship.z += to.z * 0.03;
		}
	}

	/** Ahead through the wreck, on the way that is clear; after that he needs help. */
	private void lead(Ship ship) {
		if (this.phase >= 2) {
			if (this.phase == 4) {
				this.aboard(ship, ship.target);
				return;
			}

			if (this.phase == 2 && ship.mode == Ship.Mode.LANE) {
				// (She was quicker than he: he comes out after her.)
				this.ahead(ship);
				return;
			}

			if (this.phase == 3) {
				// On the line: he swings behind her.
				Vec3 at = this.me.pos().subtract(this.me.ahead().scale(24.0)).add(0.0, -2.0, 0.0);
				Vec3 to = at.subtract(ship.pos());
				ship.goal = (ship.goal == null ? Vec3.ZERO : ship.goal).scale(0.86).add(to.scale(0.03));
				ship.x += ship.goal.x;
				ship.y += ship.goal.y;
				ship.z += ship.goal.z;
				ship.yaw = Mth.wrapDegrees(ship.yaw + Mth.wrapDegrees(this.me.yaw - ship.yaw) * 0.08F);
				ship.pitch += (this.me.pitch - ship.pitch) * 0.08F;
				ship.roll *= 0.93F;
			} else {
				this.adrift(ship);
			}

			if (this.time % 3 == 0) {
				this.sparks.trail(ship.pos(), Vec3.ZERO, 1.1);
			}

			return;
		}

		if (this.phase == 0) {
			// To the mouth, a little before the player.
			Vec3 mouth = this.wreck.at(0.0);
			double left = this.me.pos().distanceTo(mouth);
			Vec3 at = (left > 58.0 ? this.me.pos().lerp(mouth, 58.0 / left) : this.wreck.at(58.0 - left)).add(-5.0, 3.0, 0.0);
			Vec3 to = at.subtract(ship.pos());
			ship.steer(to.add(mouth.subtract(this.me.pos()).normalize().scale(60.0)), 4.0F);
			ship.pace = Mth.clamp(this.me.speed + to.dot(ship.ahead()) * 0.05, 0.5, 6.0);
			this.keepOut(ship);
			ship.go();
			return;
		}

		if (ship.mode == Ship.Mode.STILL) {
			this.adrift(ship);
			return;
		}

		this.ahead(ship);
	}

	/** Without a drive: on the way it had, slower and slower, turning over and over. */
	private void adrift(Ship ship) {
		Vec3 slow = new Vec3(0.09, -0.06, 0.36);
		ship.goal = slow.add((ship.goal == null ? slow : ship.goal).subtract(slow).scale(0.984));
		ship.x += ship.goal.x;
		ship.y += ship.goal.y;
		ship.z += ship.goal.z;
		ship.roll += 7.0F * (1.0F - this.line);
		ship.pitch += 1.7F * (1.0F - this.line);
		ship.yaw += 2.6F * (1.0F - this.line);
		ship.pitch = Mth.wrapDegrees(ship.pitch);

		if (ship.pitch < ship.pitch0 - 180.0F) {
			ship.pitch0 -= 360.0F;
		}
	}

	/** Through the wreck a little ahead of the player, and out of it. */
	private void ahead(Ship ship) {
		if (ship.mode != Ship.Mode.LANE) {
			Route.Place p = this.wreck.find(ship.pos());
			ship.mode = Ship.Mode.LANE;
			ship.along = p.along();
			ship.left = p.left();
			ship.up = p.up();
			ship.timer = 0;
		}

		double gap = ship.along - this.along;
		ship.pace = Mth.clamp(this.me.speed + (54.0 - gap) * 0.045, this.phase == 2 ? 2.2 : 0.9, 4.6);
		ship.speed += (ship.pace - ship.speed) * 0.12;
		ship.along += ship.speed;

		if (ship.along > this.wreck.length() - 6.0) {
			ship.mode = Ship.Mode.STILL;
			ship.goal = this.wreck.way(ship.along).scale(Math.min(2.8, ship.speed));
			this.adrift(ship);
			return;
		}

		double[] lane = this.wreck.lane(ship.along + 8.0);
		this.glide(ship, this.wreck, lane[0], lane[1], Math.min(0.2, 0.01 + ship.timer++ * 0.004));

		if (ship.number == 2) {
			ship.roll += 14.0F;
			this.sparks.trail(ship.pos(), ship.moved().scale(0.3), 1.2);
		}
	}

	/** Along a tunnel by its own measure, turned the way it goes. */
	private void glide(Ship ship, Route r, double left, double up, double soft) {
		ship.left += (left - ship.left) * soft;
		ship.up += (up - ship.up) * soft;
		Vec3 at = r.at(ship.along, ship.left, ship.up);
		Vec3 way = at.subtract(ship.pos());
		ship.x = at.x;
		ship.y = at.y;
		ship.z = at.z;

		if (way.lengthSqr() > 0.01) {
			float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
			float turn = Mth.wrapDegrees(yaw - ship.yaw);
			ship.yaw = Mth.wrapDegrees(ship.yaw + turn * 0.4F);
			ship.pitch += ((float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())) - ship.pitch) * 0.4F;
			ship.roll += (Mth.clamp(turn * 10.0F, -70.0F, 70.0F) - ship.roll) * 0.15F;
		}
	}

	// ... the one with the lamp, and what it drops ...

	private void angle(Ship ship) {
		double far = ship.distance(this.me);

		if (ship.mode == Ship.Mode.HOLD) {
			ship.y += Math.sin(ship.age * 0.04) * 0.02;

			if (far < 135.0 || ship.hit < 5) {
				this.once("bait");
			}

			ship.timer += this.told.contains("bait") ? 1 : 0;

			if (ship.timer > 330 || ship.timer > 45 && (far < 135.0 || ship.hit < 45)) {
				ship.mode = Ship.Mode.RUN;
				ship.timer = 0;
				ship.goal = new Vec3(-90.0, 2.0, ship.z + 6.0);
				this.out.event("bait.awake");
				this.out.sound("voyage.flight_alarm", null, 0.7, 0.8);
			}

			return;
		}

		ship.open = Math.min(1.0F, ship.open + 0.05F);

		if (++ship.timer == 70) {
			this.out.event("angler");
		}

		Vec3 goal = ship.goal == null ? ship.pos() : ship.goal;
		ship.steer(goal.subtract(ship.pos()), 2.0F);
		ship.pace = 1.25;
		this.keepOff(ship);
		ship.go();

		if (ship.number > 0 && ship.timer % 19 == 12 && Math.abs(ship.x) < 58.0) {
			ship.number--;
			Ship m = new Ship(Ship.Kind.MINE, true, ship.pos().subtract(ship.ahead().scale(4.0)).add(0.0, -3.0, 0.0), 0.0F, 0.0F);
			m.goal = ship.moved().scale(0.4).add((this.random.nextDouble() - 0.5) * 0.1, (this.random.nextDouble() - 0.6) * 0.2, -0.1);
			m.mode = Ship.Mode.STILL;
			m.spin = this.random.nextFloat() * 2.0F - 1.0F;
			this.ships.add(m);
			this.once("mines");
			this.out.sound("voyage.flight_torpedo", ship.pos(), 0.7, 0.6);
		}

		if (ship.distance(goal) < 22.0) {
			double side = ship.x < 0.0 ? 1.0 : -1.0;
			ship.goal = new Vec3(side * 100.0, 4.0 + this.random.nextGaussian() * 10.0, Math.min(FENCE - 120.0, this.front() + 130.0));
		}

		// It bites too: slow and heavy.
		if (--ship.cool <= 0 && far < 200.0 && far > 14.0 && this.won == 0) {
			Vec3 from = ship.pos().add(ship.ahead().scale(3.0)).add(0.0, 0.6, 0.0);
			Bolt bolt = this.shoot(ship, from, lead(from, this.me.pos(), this.speed, 3.4).add(this.random.nextGaussian() * 3.0, this.random.nextGaussian() * 3.0, this.random.nextGaussian() * 3.0).subtract(from), 3.4, 13.0F * this.hard, true, 0xFFB090);
			bolt.size = 0.34F;
			bolt.life = 70;
			ship.cool = (int) (52 / this.hard);
			this.out.sound("voyage.flight_turret", from, 0.9, 0.7);
		}
	}

	private void drift(Ship m) {
		Vec3 on = m.goal == null ? Vec3.ZERO : m.goal;
		m.goal = on.scale(0.965);
		m.x += on.x;
		m.y += on.y;
		m.z += on.z;
		m.yaw += m.spin * 2.0F;
		m.roll += m.spin;
		double toMe = m.distance(this.me);
		m.open = (float) Mth.clamp(1.3 - toMe / 34.0, 0.0, 1.0);

		if (toMe < 8.5 && m.age > 20) {
			m.dying = 1;
			return;
		}

		for (Ship boat : this.ships) {
			if (boat.kind == Ship.Kind.BOAT && Math.abs(boat.z - m.z) < 15.0 && Math.hypot(boat.x - m.x, boat.y - m.y) < 9.0) {
				m.dying = 1;
				return;
			}
		}

		if (m.age > 1500 && toMe > 120.0 && !this.seen(m.pos())) {
			m.dead = true;
			this.ships.remove(m);
		}
	}

	/** The guns on the heads of the two posts. */
	private void posts() {
		if (this.stageTime % 5 != 0 || this.stageTime % 90 < 72 || this.stageTime < 90) {
			return;
		}

		int side = this.stageTime / 90 % 2 == 0 ? -1 : 1;
		Vec3 from = new Vec3(side * GATE, 104.0, FENCE - 24.0);
		double far = from.distanceTo(this.me.pos());

		if (far > 340.0) {
			return;
		}

		double miss = 3.0 + far * 0.02;
		Bolt bolt = this.shoot(null, from, lead(from, this.me.pos(), this.speed, 4.2).add(this.random.nextGaussian() * miss, this.random.nextGaussian() * miss, this.random.nextGaussian() * miss).subtract(from), 4.2, 8.0F * this.hard, true, 0xFF7050);
		bolt.size = 0.24F;
		bolt.life = 80;
		this.out.sound("voyage.flight_turret", from, 1.2, 0.75);
	}

	// ... and what is in the relay.

	private void reed(Ship ship) {
		if (ship.dying > 0) {
			return;
		}

		if (ship.number >= 9) {
			ship.hit = 999;

			// (It smoulders, and now and then something shorts out.)
			if (this.hall() && ship.goal != null) {
				Vec3 at = ship.pos().add(ship.goal.scale(3.0));

				if (this.time % 9 == 0) {
					this.sparks.trail(at, ship.goal.scale(0.12), 3.2);
				}

				if (this.random.nextInt(50) == 0) {
					this.sparks.shower(at, ship.goal.scale(0.2), 9);
				}
			}

			return;
		}

		// They breathe one after the other; the last one, alone, is short of breath and hardly shuts any more.
		double t = ((this.stageTime + ship.number * 41.0) % 164.0) / 164.0;
		double shut = this.count(x -> x.kind == Ship.Kind.REED && x.number < 9) == 1 ? 0.86 : 0.60;
		float open = (float) Mth.clamp(Math.min((t - 0.08) / 0.09, (shut - t) / 0.09), 0.0, 1.0);

		if (ship.open < 0.05F && open >= 0.05F && this.hall()) {
			this.out.sound("voyage.stone_" + (ship.number + 1), ship.pos(), 1.8, 0.75);
		}

		ship.open = open;
	}

	private void clean(Ship ship) {
		switch (ship.mode) {
			case STILL -> {
				if (this.within && this.route == this.ear && Math.abs(ship.along - this.along - 14.0) < 34.0 && this.phase == 1) {
					ship.mode = Ship.Mode.CHASE;
					this.out.sound("voyage.flight_scrape", ship.pos(), 1.0, 1.6);
				}
			}
			case CHASE -> {
				ship.open = Math.min(1.0F, ship.open + 0.12F);
				Vec3 to = this.me.pos().add(this.speed.scale(3.0)).subtract(ship.pos());
				double far = to.length();
				ship.steer(to, 9.0F);
				double fast = Math.min(far, 1.15 + this.me.speed * 0.72 + Math.min(1.0, ship.age * 0.01));
				Vec3 on = to.normalize().scale(fast);
				ship.x += on.x;
				ship.y += on.y;
				ship.z += on.z;

				if (ship.distance(this.me) < 4.6) {
					if (this.rolling > 2) {
						ship.mode = Ship.Mode.AWAY;
						ship.timer = 10;
						ship.goal = on.scale(-0.6);
					} else {
						ship.mode = Ship.Mode.HOLD;
						this.out.sound("voyage.flight_hull", null, 0.7, 1.5);
						this.out.shake(0.2, 8);
					}
				}

				if ((!this.within || Math.abs(this.along - ship.along) > 260.0) && (far > 90.0 || !this.seen(ship.pos()))) {
					ship.dead = true;
					this.ships.remove(ship);
				}
			}
			case HOLD -> {
				ship.open = 0.45F;
				Matrix4f lie = this.lie(1.0F);
				Vector3f at = lie.transformPosition(new Vector3f((float) ship.left * 1.1F, 0.9F + (float) Math.abs(ship.up) * 0.5F, (float) (ship.up * 1.6)));
				ship.x = this.me.x + at.x;
				ship.y = this.me.y + at.y;
				ship.z = this.me.z + at.z;
				ship.yaw = this.me.yaw + (float) ship.left * 30.0F;
				ship.pitch = 62.0F;
				ship.roll = this.me.roll;
				ship.yaw0 = ship.yaw;
				ship.x0 = ship.x - this.me.moved().x;
				ship.y0 = ship.y - this.me.moved().y;
				ship.z0 = ship.z - this.me.moved().z;
			}
			default -> {
				Vec3 on = ship.goal == null ? Vec3.ZERO : ship.goal;
				ship.x += on.x;
				ship.y += on.y;
				ship.z += on.z;
				ship.roll += 30.0F;

				if (--ship.timer <= 0) {
					ship.health = 0.0F;
					ship.dying = 1;
				}
			}
		}
	}

	/** Those shut in with the player: round the hall, at them from every side. */
	private void chase(Ship ship) {
		Vec3 at = this.me.pos();
		double far = ship.distance(at);
		boolean mine = ship.timer <= 0;

		if (ship.timer > 0) {
			ship.timer--;
		} else if (far < 16.0) {
			ship.timer = 26 + this.random.nextInt(20);
			double turn = this.random.nextDouble() * Math.PI * 2.0;
			ship.goal = this.ear.at(this.hall + this.random.nextGaussian() * 22.0, Math.cos(turn) * 40.0, Math.sin(turn) * 40.0);
		}

		Route.Place in0 = this.ear.find(ship.pos());
		boolean tube = in0.along() < this.hall0 && this.along > this.hall0;
		// (Up the last bend first, after that straight at them.)
		ship.steer((tube ? this.ear.at(in0.along() + 22.0) : mine || ship.goal == null ? lead(ship.pos(), at, this.speed, 5.6) : ship.goal).subtract(ship.pos()), tube ? 8.0F : 5.0F);
		ship.pace = this.hall() ? 1.7 : 2.6;
		ship.go();
		Route.Place p = this.ear.find(ship.pos());
		double room = this.ear.wide(p.along()) - 3.5;

		if (p.out() > room) {
			Vec3 in = this.ear.at(p.along(), p.left() * room / p.out(), p.up() * room / p.out());
			ship.x = in.x;
			ship.y = in.y;
			ship.z = in.z;
		}

		if (mine && this.phase < 5) {
			ship.along = p.along();
			this.fire(ship, at, this.speed, far, true);
		}
	}

	/** It stands in the light of the way out, and turns, and is gone. */
	private void shadow(Ship ship) {
		ship.timer++;
		double goal = this.phase == 4 ? this.hall1 + 5.0 : this.ear.length() + 60.0;
		double step = this.phase == 4 ? Math.min(2.4, (ship.along - goal) * 0.06) : -Math.min(5.0, this.phaseTime * 0.07);
		ship.along -= step;
		double on = Math.min(ship.along, this.ear.length());
		Vec3 at = this.ear.at(on, 0.0, 1.5 + Math.sin(ship.timer * 0.05) * 0.5).add(this.ear.way(on).scale(Math.max(0.0, ship.along - on)));
		ship.x = at.x;
		ship.y = at.y;
		ship.z = at.z;
		Vec3 look = this.phase == 4 && this.phaseTime < 150 ? this.me.pos().subtract(at) : this.ear.way(on);
		float yaw = (float) Math.toDegrees(Math.atan2(-look.x, look.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));

		if (ship.timer == 1) {
			ship.yaw = ship.yaw0 = yaw;
			ship.pitch = ship.pitch0 = pitch;
		}

		ship.yaw = Mth.wrapDegrees(ship.yaw + Mth.clamp(Mth.wrapDegrees(yaw - ship.yaw), -9.0F, 9.0F));
		ship.pitch += Mth.clamp(pitch - ship.pitch, -4.0F, 4.0F);
		ship.roll += ((this.phase == 5 ? 90.0F : 0.0F) - ship.roll) * 0.05F;
		ship.health = ship.most;

		if (ship.along > this.ear.length() + 900.0) {
			ship.dead = true;
			this.ships.remove(ship);
		}
	}

	/** Steers past the large things. */
	void keepOff(Ship ship) {
		for (Hulk hulk : this.hulks) {
			Vec3 out = hulk.touch(ship.pos(), 34.0);

			if (out != null) {
				double room = 34.0 - out.length();
				Vec3 away = out.normalize();
				Vec3 on = ship.ahead();
				double into = on.dot(away);

				if (into < 0.4) {
					ship.steer(on.subtract(away.scale(into)).add(away.scale(0.5 + (34.0 - room) * 0.03)), 4.4F);
				}

				if (room < -0.5 && ship.kind == Ship.Kind.SPRAT && !ship.dead && ++ship.stuck > 1) {
					// (Too fast for the turn: it goes to pieces on the plates, it does not come out on the other side.)
					this.burst(ship);
					return;
				}

				if (room < 2.0) {
					// (Out of it for good: nothing flies through a hull.)
					double push = Math.min(0.7 + ship.speed * 0.8, (2.0 - room) * 0.35);
					ship.x += away.x * push;
					ship.y += away.y * push;
					ship.z += away.z * push;
				}
			}
		}

		for (double[] l : this.large) {
			Vec3 d = ship.pos().subtract(l[0], l[1], l[2]);
			double room = d.length() - l[3];

			if (room < 34.0) {
				Vec3 away = d.normalize();
				Vec3 on = ship.ahead();
				double into = on.dot(away);

				if (into < 0.4) {
					ship.steer(on.subtract(away.scale(into)).add(away.scale(0.5 + (34.0 - room) * 0.03)), 4.4F);
				}

				if (room < 2.0) {
					ship.x += away.x * (2.0 - room) * 0.2;
					ship.y += away.y * (2.0 - room) * 0.2;
					ship.z += away.z * (2.0 - room) * 0.2;
				}
			}
		}
	}

	private void keepOut(Ship ship) {
		for (Hulk hulk : this.hulks) {
			Vec3 out = hulk.touch(ship.pos(), 60.0);

			if (out != null) {
				ship.steer(ship.ahead().add(out.normalize()), 4.0F);
			}
		}
	}

	// --- Hits ---------------------------------------------------------------------------------------------------------

	@Override
	boolean open(Ship ship) {
		return switch (ship.kind) {
			case REED -> ship.number < 9 && ship.open > 0.5F && this.hall();
			case LOCK -> this.part() == Part.GATE;
			case WINCH -> ship == this.winch;
			case ANGLER -> ship.mode != Ship.Mode.HOLD;
			default -> true;
		};
	}

	@Override
	void strike(Ship ship, float damage, Vec3 at, boolean mine, boolean torpedo) {
		if (ship.kind == Ship.Kind.REED) {
			if (ship.number >= 9 || ship.open < 0.45F) {
				// (Its shutters are shut.)
				this.sparks.hit(at, Vec3.ZERO, 0xE8E0C8, false);

				if (mine && this.time % 6 == 0) {
					this.out.sound("voyage.flight_scrape", at, 0.7, 1.9);
				}

				return;
			}
		} else if ((ship.kind == Ship.Kind.LOCK || ship.kind == Ship.Kind.WINCH) && !this.open(ship)) {
			// (Not yet: too much armour is before it while the gate is on guard.)
			this.sparks.hit(at, Vec3.ZERO, 0xE8E0C8, false);
			return;
		} else if (ship.kind == Ship.Kind.MATE || ship.kind == Ship.Kind.BLADE) {
			// (They come home.)
			this.sparks.hit(at, ship.moved(), RED_BOLT, true);
			return;
		} else if (ship.kind == Ship.Kind.BOAT) {
			this.sparks.hit(at, ship.moved(), RED_BOLT, true);
			this.bite(ship, damage);
			return;
		}

		super.strike(ship, damage, at, mine, torpedo);
	}

	@Override
	void burst(Ship ship) {
		if (ship.kind == Ship.Kind.REED) {
			// It stays where it is, and is still.
			ship.dying = 0;
			ship.health = ship.most;
			ship.number = 9;
			ship.open = 0.0F;
			this.sparks.blast(ship.pos().add(ship.goal == null ? Vec3.ZERO : ship.goal.scale(5.0)), Vec3.ZERO, 6.5);
			this.out.sound("voyage.flight_blast", ship.pos(), 1.2, 0.8);
			this.out.shake(0.4, 14);
			this.out.event("reed." + this.count(s -> s.kind == Ship.Kind.REED && s.number < 9));
			return;
		}

		super.burst(ship);

		if (ship.kind == Ship.Kind.MINE) {
			this.sparks.ring(ship.pos(), 3.0, 1.9, 0xFFC090, 14);
			double toMe = ship.distance(this.me);

			if (toMe < 26.0 && this.failed == 0) {
				this.wound((float) (34.0 * (1.0 - toMe / 30.0)) * this.hard, ship.pos());
				this.speed = this.speed.add(this.me.pos().subtract(ship.pos()).normalize().scale(1.2 * (1.0 - toMe / 30.0)));
				this.out.shake(0.7, 18);
			}

			for (Ship other : List.copyOf(this.ships)) {
				double far = other.distance(ship);

				if (other == ship || other.dead || other.dying > 0 || far > 27.0) {
					continue;
				}

				if (other.kind == Ship.Kind.MINE) {
					// One after the other.
					other.dying = 5 + this.random.nextInt(6);
				} else if (other.kind == Ship.Kind.BOAT) {
					if (far < 21.0) {
						this.bite(other, 62.0F);
					}
				} else if (other.foe) {
					this.strike(other, 58.0F, other.pos(), false, false);
				}
			}
		} else if (ship.kind == Ship.Kind.LOCK) {
			this.out.shake(0.35, 12);
			this.sparks.flash(ship.pos(), 14.0, 0xFFC090, 12);
			this.out.event("lock." + this.count(s -> s.kind == Ship.Kind.LOCK));
		}
	}

	/** Into another ship. */
	private void bumps() {
		if (this.won > 0) {
			return;
		}

		Vec3 me = this.me.pos();

		for (Ship ship : List.copyOf(this.ships)) {
			if (ship.dead || ship.dying > 0 || ship.kind == Ship.Kind.MATE || ship.kind == Ship.Kind.MINE || ship.kind == Ship.Kind.CLEANER || ship.kind == Ship.Kind.BLADE) {
				continue;
			}

			double room = switch (ship.kind) {
				case BOAT -> 6.0;
				case ANGLER -> 4.0;
				case LOCK, WINCH -> 5.0;
				case REED -> 6.0;
				default -> 2.4;
			} + SIZE;
			Vec3 d = me.subtract(ship.pos());

			if (ship.kind == Ship.Kind.BOAT) {
				// (Long: nearest point of its axis.)
				d = d.subtract(ship.ahead().scale(Mth.clamp(d.dot(ship.ahead()), -11.0, 11.0)));
			} else if (ship.kind == Ship.Kind.REED && ship.goal != null) {
				d = d.subtract(ship.goal.scale(Mth.clamp(d.dot(ship.goal), -8.0, 18.0)));
			}

			double far = d.length();

			if (far < room) {
				Vec3 n = far < 1.0E-3 ? new Vec3(0.0, 1.0, 0.0) : d.normalize();
				this.me.x += n.x * (room - far);
				this.me.y += n.y * (room - far);
				this.me.z += n.z * (room - far);

				if (ship.kind == Ship.Kind.SPRAT) {
					this.strike(ship, 99.0F, ship.pos(), true, false);
					this.wound(18.0F * this.hard, ship.pos());
					this.out.shake(0.7, 14);
				} else {
					this.bounce(n, 9.0F);
				}
			} else if (far < room + 3.6 && this.speed.subtract(ship.moved()).length() > 1.4) {
				this.brush(0.8);
			}
		}

		// The fence: a wall of light, but for its gate.
		if ((this.part() == Part.CONVOY || this.part() == Part.GATE) && Math.abs(me.z - FENCE) < 5.0 && Math.abs(me.y) < 92.0 && (this.gate < 0.6F || Math.abs(me.x) > GATE)) {
			double side = me.z < FENCE ? -1.0 : 1.0;
			this.me.z = FENCE + side * 6.0;
			this.sparks.hit(me, Vec3.ZERO, RED_LIGHT, true);
			this.sparks.ring(me, 2.0, 0.8, RED_LIGHT, 10);
			this.bounce(new Vec3(0.0, 0.0, side), 10.0F);
			// (It throws one back, so that nobody leans on it.)
			this.speed = new Vec3(this.speed.x * 0.4, this.speed.y * 0.4, side * 3.4);
			this.me.speed = 0.4;
			this.once("fence");
		}

		// The posts of the gate.
		if (me.z > FENCE - 40.0 && me.z < FENCE + 40.0 && Math.abs(me.y) < 114.0) {
			for (int side = -1; side <= 1; side += 2) {
				double dx = me.x - side * GATE;
				double dz = me.z - FENCE;
				double far = Math.hypot(dx, dz);
				double room = 13.0 + SIZE;

				if (far < room && far > 1.0E-3) {
					Vec3 n = new Vec3(dx / far, 0.0, dz / far);
					this.me.x += n.x * (room - far);
					this.me.z += n.z * (room - far);
					this.bounce(n, 12.0F);
				}
			}
		}
	}

	// --- The picture -----------------------------------------------------------------------------------------------------

	@Override
	void draw(MeshBuilder b, Eye eye, float partial) {
		Part part = this.part();
		boolean closed = this.within && this.route != null && !this.route.sky(this.along) || part == Part.CAVE;

		if (!closed) {
			this.field(b, eye, part == Part.WRECK ? 130 : 70, 380.0, Vec3.ZERO, 11.0, partial);
		}

		if (!this.dead) {
			this.dust(b, eye, this.speed, partial);
		}

		this.drawMe(b, eye, partial);
		this.shade(b, 1.0F);
		this.drawShips(b, eye, partial);
		sun(b);
		this.drawBolts(b, eye, partial);

		for (Pair p : this.pairs) {
			this.drawNet(b, p, eye, partial);
		}

		if (this.hooked != null && this.winch != null) {
			this.rope(b, this.winch.pos(partial).add(9.0, 0.0, 0.0), this.hooked.pos(partial).add(-3.0, 1.0, 0.0), 0.35F, 0.0, 0xB0A898, 0xFF9050, eye);
		}

		if (this.line > 0.02F && this.mate != null) {
			Vec3 from = this.me.pos(partial).add(new Vec3(this.lie(partial).transformPosition(new Vector3f(0.0F, 0.7F, -2.8F))));
			Vec3 to = this.mate.pos(partial);
			this.rope(b, from, from.lerp(to, Math.min(1.0, this.line * 1.6)), 0.10F, this.phase == 3 ? 0.4 : 2.4, 0xE8D8B0, 0x000000, eye);
		}

		if (part == Part.GATE || part == Part.WRECK) {
			this.wreckage.drift(b, eye.at(), (this.time + partial) / 20.0F);
		}

		if (!this.within && part != Part.CAVE && part != Part.RELAY) {
			this.fence(b, eye, partial);
		}

		this.watch.draw(b, eye, partial);

		if (this.within && this.route != null) {
			this.route.moving(b, this.time + partial, eye.at(), 330.0);
		}

		if (this.route == this.wreck && this.mate != null && this.phase <= 1) {
			this.lead(b, eye, partial);
		}

		if (part == Part.CAVE) {
			this.daylight(b, eye);
		}

		if (this.blade != null && this.phase >= 4) {
			this.dawn(b, eye);
		}

		if (this.song > 0.0F && this.within) {
			this.rings(b, partial);
		}

		if (part == Part.RELAY && !this.within && this.won == 0) {
			this.mouth(b, eye);
		}

		if (this.fire > 0.0) {
			this.flames(b, eye, partial);
		}

		Vector3f[] s = eye.sides();
		this.sparks.draw(b, partial, s[0], s[1], eye.at());
	}

	/** The chains of the fence: light from post to post, sagging a little. */
	private void fence(MeshBuilder b, Eye eye, float partial) {
		b.layer(Layer.LIGHT).fullBright();
		float open = Mth.lerp(partial, this.gate0, this.gate);

		for (int i = -7; i <= 7; i++) {
			double x0 = i == 0 ? -GATE : i > 0 ? GATE + (i - 1) * SPACING : -GATE + i * SPACING;
			double x1 = i == 0 ? GATE : i > 0 ? GATE + i * SPACING : -GATE + (i + 1) * SPACING;
			float k = i == 0 ? 1.0F - open : 1.0F;

			for (int c = 0; c < Blockade.CHAINS.length; c++) {
				float here = k;

				if (i == 0 && open > 0.0F && open < 1.0F) {
					// They go out one after the other.
					here = Mth.clamp((1.0F - open) * 4.0F - c, 0.0F, 1.0F) * (this.time % 3 == 0 ? 0.4F : 1.0F);
				}

				if (here < 0.02F) {
					continue;
				}

				double y = Blockade.CHAINS[c];
				int parts = i == 0 ? 6 : 4;
				Vec3 a = new Vec3(x0 + 18.0, y, FENCE);
				double middle = (x0 + x1) * 0.5;

				if (Math.abs(middle - eye.at().x) > 1500.0) {
					continue;
				}

				for (int p = 0; p < parts; p++) {
					double t = (p + 1) / (double) parts;
					Vec3 d = new Vec3(Mth.lerp(t, x0 + 18.0, x1 - 18.0), y - Math.sin(t * Math.PI) * (x1 - x0) * 0.055, FENCE);
					float beat = 0.72F + 0.28F * Mth.sin((this.time + partial) * 0.09F + i * 1.7F + c * 0.9F - (float) t * 3.0F);
					float far = (float) Math.max(1.0, d.distanceTo(eye.at()) / 220.0);
					streak(b, d, d.subtract(a), (float) d.distanceTo(a) * 1.06F, 2.1F * far, Sparks.shade(0xC83024, 0.75F * here * beat), eye);
					streak(b, d, d.subtract(a), (float) d.distanceTo(a) * 1.06F, 0.5F * far, Sparks.shade(0xFFC8B0, here), eye);
					a = d;
				}
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The net between two: threads of light from sickle to sickle; round a boat it lies on it. */
	private void drawNet(MeshBuilder b, Pair p, Eye eye, float partial) {
		Ship s0 = p.of[0];
		Ship s1 = p.of[1];

		if (s0.dead || s1.dead || s0.dying > 0 || s1.dying > 0 || p.age > 1500) {
			return;
		}

		Vec3[] top = new Vec3[2];
		Vec3[] low = new Vec3[2];

		for (int i = 0; i < 2; i++) {
			Ship ship = p.of[i];
			Matrix4f lie = new Matrix4f().rotateY((float) Math.toRadians(-ship.yaw)).rotateX((float) Math.toRadians(ship.pitch)).rotateZ((float) Math.toRadians(ship.roll));
			top[i] = ship.pos(partial).add(new Vec3(lie.transformPosition(Ties.claw(ship.number, 1))));
			low[i] = ship.pos(partial).add(new Vec3(lie.transformPosition(Ties.claw(ship.number, -1))));
		}

		b.layer(Layer.LIGHT).fullBright();
		int across = 9;
		int down = 5;
		Vec3[][] grid = new Vec3[across + 1][down + 1];
		Vec3 boat = p.caught && p.boat != null ? p.boat.pos(partial) : null;

		for (int i = 0; i <= across; i++) {
			for (int k = 0; k <= down; k++) {
				double u = i / (double) across;
				double v = k / (double) down;
				Vec3 at = top[0].lerp(top[1], u).lerp(low[0].lerp(low[1], u), v);
				double belly = Math.sin(u * Math.PI) * (0.4 + 0.6 * Math.sin(v * Math.PI));

				if (boat != null) {
					Vec3 round = boat.add((u - 0.5) * 13.0, 6.5 - v * 11.0, (v - 0.5) * 15.0 + Math.sin(u * 6.0 + p.age * 0.2) * 0.4);
					at = at.lerp(round, belly * 0.95);
				} else {
					at = at.add(0.0, Math.sin(p.age * 0.13 + u * 5.0) * 0.5, belly * 4.5);
				}

				grid[i][k] = at;
			}
		}

		float beat = 0.55F + 0.25F * Mth.sin((p.age + partial) * 0.4F);

		for (int i = 0; i <= across; i++) {
			for (int k = 0; k <= down; k++) {
				if (i < across) {
					Vec3 way = grid[i + 1][k].subtract(grid[i][k]);
					streak(b, grid[i + 1][k], way, (float) way.length() * 1.1F, 0.16F, Sparks.shade(0xFF7A58, beat), eye);
				}

				if (k < down) {
					Vec3 way = grid[i][k + 1].subtract(grid[i][k]);
					streak(b, grid[i][k + 1], way, (float) way.length() * 1.1F, 0.16F, Sparks.shade(0xFF7A58, beat), eye);
				}
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	private void rope(MeshBuilder b, Vec3 from, Vec3 to, float thick, double sag, int colour, int glow, Eye eye) {
		int parts = 8;
		Vec3 a = from;
		b.space(SpaceSky.SUN, 0.6F).layer(Layer.SOLID).worldLight().fit(ShipsTiles.ROPE).colour(colour);

		for (int i = 1; i <= parts; i++) {
			double t = i / (double) parts;
			Vec3 d = from.lerp(to, t).subtract(0.0, Math.sin(t * Math.PI) * sag, 0.0);
			b.pipe(thick, 5, (float) a.x, (float) a.y, (float) a.z, (float) d.x, (float) d.y, (float) d.z);
			a = d;
		}

		if (glow != 0) {
			b.layer(Layer.LIGHT).fullBright();
			streak(b, to, to.subtract(from), (float) to.distanceTo(from), thick * 3.4F, Sparks.shade(glow, 0.5F + 0.3F * Mth.sin(this.time * 0.7F)), eye);
		}

		b.space(SpaceSky.SUN, FlightScene.AMBIENT).layer(Layer.SOLID).worldLight().white();
	}

	/** The thread of light he leaves on the way that is clear. */
	private void lead(MeshBuilder b, Eye eye, float partial) {
		Ship m = this.mate;

		if (m == null || this.phase == 1 && m.number == 2) {
			return;
		}

		b.layer(Layer.LIGHT).fullBright();

		if (this.phase == 1) {
			double from = Math.max(this.along + 9.0, m.along - 66.0);

			for (double a = from; a < m.along - 3.0; a += 3.5) {
				double[] l0 = this.wreck.lane(a + 8.0);
				double[] l1 = this.wreck.lane(a + 11.5);
				Vec3 p = this.wreck.at(a, l0[0], l0[1]);
				Vec3 q = this.wreck.at(a + 3.5, l1[0], l1[1]);
				float k = (float) Mth.clamp((a - from) / 30.0, 0.12, 1.0) * 0.8F;
				streak(b, q, q.subtract(p), 3.7F, 0.16F, Sparks.shade(0x9CE0FF, 0.75F * k), eye);
			}
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The day at the end of the cave. */
	private void daylight(MeshBuilder b, Eye eye) {
		Vec3 end = this.cave.at(this.cave.length());
		double left = this.within ? this.cave.length() - this.along : this.cave.length();
		Vector3f[] s = eye.sides();
		Vector3f to = eye.ahead().negate();
		b.layer(Layer.GLOW).fullBright().twoSided(true).fit(EffectsTiles.DOT).colour(0xFFF4DE);
		Vector3f u = new Vector3f(1.0F, 0.0F, 0.0F);
		Vector3f v = new Vector3f(0.0F, 1.0F, 0.0F);
		Sparks.board(b, (float) end.x, (float) end.y, (float) end.z, 90.0F, 0.0F, u, v, new Vector3f(0.0F, 0.0F, -1.0F));
		b.layer(Layer.LIGHT).fit(EffectsTiles.DOT);

		for (int i = 0; i < 4; i++) {
			Vec3 at = end.subtract(this.cave.way(this.cave.length()).scale(8.0 + i * 16.0));
			b.colour(Sparks.shade(0xE8D8B4, 0.34F + (float) Mth.clamp(0.5 - left / 600.0, 0.0, 0.5)));
			Sparks.board(b, (float) at.x, (float) at.y, (float) at.z, 34.0F + i * 5.0F, 0.0F, s[0], s[1], to);
		}

		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	/** It sings back: light runs along the walls, ring by ring. */
	private void rings(MeshBuilder b, float partial) {
		this.ear.sing(b, this.hall0 + 2.0, this.hall1 - 2.0, (this.phaseTime + partial) / 20.0F, this.song);
	}

	/** Behind the black one it is bright: the way out. */
	private void dawn(MeshBuilder b, Eye eye) {
		Vector3f[] s = eye.sides();
		Vector3f to = eye.ahead().negate();
		float k = Math.min(1.0F, (this.phase == 4 ? this.phaseTime : 200) / 24.0F) * (this.within ? 1.0F : 0.0F);
		b.layer(Layer.LIGHT).fullBright().twoSided(true).fit(EffectsTiles.DOT);

		for (int i = 0; i < 4; i++) {
			Vec3 at = this.ear.at(Math.min(this.ear.length(), this.exit + 34.0 + i * 14.0));
			b.colour(Sparks.shade(i % 2 == 0 ? 0xFFE2B8 : 0xBFD8FF, (0.62F - i * 0.10F) * k));
			Sparks.board(b, (float) at.x, (float) at.y, (float) at.z, 44.0F + i * 16.0F, 0.0F, s[0], s[1], to);
		}

		b.twoSided(false).layer(Layer.SOLID).worldLight().white();
	}

	/** A lamp-lit rim, so that one sees where it goes in. */
	private void mouth(MeshBuilder b, Eye eye) {
		Vector3f[] s = eye.sides();
		Vector3f to = eye.ahead().negate();
		b.layer(Layer.LIGHT).fullBright().fit(EffectsTiles.DOT);

		for (int i = 0; i < 18; i++) {
			double a = Math.PI * 2.0 * i / 18.0;
			Vec3 at = this.ear.at(2.0, Math.cos(a) * 45.0, Math.sin(a) * 45.0);
			float beat = 0.4F + 0.6F * (float) Math.pow(0.5 + 0.5 * Math.sin(this.time * 0.07 - i * 0.7), 3.0);
			b.colour(Sparks.shade(0xFFC880, beat));
			Sparks.board(b, (float) at.x, (float) at.y, (float) at.z, 5.0F, 0.0F, s[0], s[1], to);
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	/** The fire that comes after one. */
	private void flames(MeshBuilder b, Eye eye, float partial) {
		Vector3f[] s = eye.sides();
		Vector3f to = eye.ahead().negate();
		double from = Math.min(this.wreck.length() - 4.0, this.fire + partial * 2.0);
		int[] puffs = {EffectsTiles.PUFF_A, EffectsTiles.PUFF_B, EffectsTiles.PUFF_C};

		for (int i = 0; i < 26; i++) {
			double a = from - i * 3.2;

			if (a < 0.0) {
				break;
			}

			double turn = i * 2.4 + this.time * 0.02;
			double r = this.wreck.wide(a) * (0.25 + 0.6 * ((i * 37 % 10) / 10.0));
			Vec3 p = this.wreck.at(a, Math.cos(turn) * r, Math.sin(turn) * r);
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
		float more = seconds + ship.id * 1.7F;

		switch (ship.kind) {
			case BOAT -> {
				b.translate(0.0, -4.0, 0.0);
				Haulers.draw(b, ship.number == 5 ? 0 : ship.number % 3, 1.0F, 0.9F, true, detail, more);
			}
			case MATE -> {
				b.scale(SCALE, SCALE, SCALE);
				boolean whole = this.part() != Part.WRECK || this.phase < 2 && ship.number != 2;
				Stormcraft.petrel(b, 1, 0.0F, whole ? 0.9F : 0.0F, detail, more, Mth.clamp(ship.roll / 60.0F, -1.0F, 1.0F), whole || this.time / 4 % 3 == 0);
			}
			case SPRAT -> Ties.fighter(b, 0, 0.9F, detail, more);
			case ANGLER -> {
				b.scale(1.35F, 1.35F, 1.35F);
				Ties.bomber(b, ship.mode == Ship.Mode.HOLD ? 0.0F : 1.0F, Math.min(4, ship.number), ship.mode == Ship.Mode.HOLD && more % 1.2F < 0.5F ? 1.0F : 0.0F, detail, more);
			}
			case NETTER -> Ties.netter(b, ship.number, 1.0F, detail, more);
			case MINE -> Stormcraft.mine(b, detail, ship.open);
			case CLEANER -> Stormcraft.cleaner(b, ship.open, detail, more);
			case LOCK -> {
				if (ship.number > 0) {
					b.rotateY(180.0F);
				}

				Blockade.lock(b, ship.hit < 3, seconds);
			}
			case WINCH -> Blockade.winch(b, this.hooked == null ? 0.0F : seconds * 240.0F, ship.hit < 3, seconds);
			case REED -> {
				Vec3 n = ship.goal == null ? new Vec3(0.0, 1.0, 0.0) : ship.goal;
				b.multiply(new Matrix4f().rotate(new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), n.toVector3f()))).scale(1.9F, 1.9F, 1.9F);
				Blockade.reed(b, ship.open, this.dead ? 0.0F : Mth.sin(seconds * 47.0F + ship.number) * (0.35F + 0.65F * ship.open), Mth.clamp(1.0F - ship.hit / 7.0F, 0.0F, 1.0F), seconds, ship.health / ship.most, ship.number >= 9);
			}
			case BLADE -> {
				b.scale(2.1F, 2.1F, 2.1F);
				Stormcraft.blade(b, 1.0F, 2, seconds);
			}
			default -> super.drawShip(b, ship, detail, seconds);
		}
	}

	@Override
	void kept(Kept kept, Eye eye, float partial) {
		Part part = this.part();

		if (part == Part.CAVE) {
			this.pieces(kept, "cave.", this.cave, eye);
			return;
		}

		boolean sees = !this.within || this.route != null && this.route.sky(this.along) || this.won > 0;

		if (sees) {
			for (int i = 0; i < Watch.SHIPS.length; i++) {
				double[] f = Watch.SHIPS[i];
				kept.draw("fleet." + i, b -> Destroyer.whole(b.rotateY((float) f[3]).scale((float) f[4], (float) f[4], (float) f[4])), pose(new Vec3(f[0], f[1], f[2])));
			}

			for (int i = 1; i <= 8; i++) {
				for (int side = -1; side <= 1; side += 2) {
					double x = side * (GATE + (i - 1) * SPACING);

					if (Math.abs(x - eye.at().x) < 1700.0 && Math.abs(FENCE - eye.at().z) < 1700.0) {
						kept.draw("post", b -> Blockade.post(b, true), pose(new Vec3(x, 0.0, FENCE)));
					}
				}
			}

			for (int i = 0; i < 3; i++) {
				int number = i;
				kept.draw("wreckage." + i, b -> this.wreckage.draw(b, number), new Matrix4f());
			}

			if (eye.at().z > 1200.0) {
				boolean lit = this.won < 34;

				for (int from = 0; from < this.ear.rings - 1; from += 40) {
					int first = from;
					kept.draw("ear.hull." + from, b -> this.ear.hull(b, first, first + 40), new Matrix4f());
				}

				for (int i = 0; i < 4; i++) {
					double a = 0.6 + i * 1.45;
					Vec3 foot = new Vec3(EAR.x + Math.cos(a) * (96.0 - i * 14.0), EAR.y + 40.0 + i * 14.0, EAR.z + Math.sin(a) * (96.0 - i * 14.0));
					int number = i;
					kept.draw((lit ? "fork." : "fork.dark.") + i, b -> Blockade.fork(b, 190.0F + number * 34.0F, lit), pose(foot).rotateY((float) a));
				}
			}
		}

		if (this.route == this.wreck || this.wreck.at(this.wreck.length()).distanceTo(eye.at()) < 500.0) {
			this.pieces(kept, "wreck.", this.wreck, eye);
		}

		if (part == Part.RELAY) {
			this.pieces(kept, this.ear.dark ? "ear.dark." : "ear.", this.ear, eye);
		}
	}

	/** The pieces of a tunnel near the eye. */
	private void pieces(Kept kept, String name, Route r, Eye eye) {
		boolean here = this.within && this.route == r;
		Vec3 ahead = new Vec3(eye.ahead());

		for (int from = 0; from < r.rings - 1; from += 10) {
			int first = from;
			double far = r.at[Math.min(r.rings - 1, from + 5)].distanceTo(eye.at());

			// (In a winding tube one does not see round the corner.)
			if (far > (here ? r == this.ear ? 260.0 : 460.0 : 620.0) || far > 70.0 && r.at[Math.min(r.rings - 1, from + 5)].subtract(eye.at()).dot(ahead) < 0.0 && this.won == 0) {
				continue;
			}

			kept.draw(name + from, b -> r.draw(b, first, first + 10), new Matrix4f());
		}
	}

	// --- For tests --------------------------------------------------------------------------------------------------------

	@Override
	int at() {
		return this.stage;
	}

	@Override
	void skip() {
		Part part = this.part();

		switch (part) {
			case CONVOY -> {
				this.clear();

				for (Ship ship : this.ships) {
					if (ship.kind == Ship.Kind.BOAT) {
						ship.z = ship.z0 = FENCE - 90.0 - ship.number * 34.0;
					}
				}

				this.told.addAll(List.of("sprats", "nets", "bait", "second"));
				this.place(new Vec3(0.0, 24.0, 800.0), 0.0F);
			}
			case GATE -> {
				for (Ship ship : this.ships) {
					if (ship.kind == Ship.Kind.LOCK || ship == this.winch) {
						ship.dying = 1;
					}
				}
			}
			case WRECK -> {
				if (this.phase == 0) {
					this.place(this.wreck.at(20.0), 0.0F);
				} else if (this.phase == 1) {
					double to = this.along < 560.0 ? 600.0 : this.along < 1380.0 ? 1430.0 : this.wreck.length() - 60.0;
					this.along = to;
					Vec3 way = this.wreck.way(to);
					double[] lane = this.wreck.lane(to);
					this.place(this.wreck.at(to, lane[0], lane[1]), (float) Math.toDegrees(Math.atan2(-way.x, way.z)));

					if (this.mate != null) {
						this.mate.along = to + 50.0;
					}
				} else if (this.phase == 2 && this.mate != null) {
					this.place(this.mate.pos().subtract(0.0, 0.0, 14.0), 0.0F);
				}
			}
			case RELAY -> {
				if (this.phase == 0) {
					this.place(this.ear.at(10.0), 0.0F);
				} else if (this.phase == 1 && !this.hall()) {
					this.along = this.hall0 + 4.0;
					Vec3 way = this.ear.way(this.along);
					this.place(this.ear.at(this.along), (float) Math.toDegrees(Math.atan2(-way.x, way.z)));
				} else if (this.phase == 1) {
					for (Ship ship : this.ships) {
						if (ship.kind == Ship.Kind.REED && ship.number < 9) {
							ship.dying = 1;
						}
					}
				}
			}
			default -> {
				this.along = this.cave.length() - 60.0;
				this.place(this.cave.at(this.along), 0.0F);
			}
		}
	}

	private void clear() {
		for (Ship ship : this.ships) {
			if (ship.foe) {
				ship.dead = true;
			}
		}

		this.ships.removeIf(x -> x.dead);
		this.schools.clear();
		this.pairs.clear();
		this.watch.clear();
	}

	private @Nullable Vec3 pilotTurn;

	@Override
	Vec3 pilot() {
		Vec3 me = this.me.pos();
		Part part = this.part();

		if (this.within && this.route != null) {
			if (this.hall() && this.phase < 5) {
				Ship best = null;

				for (Ship ship : this.ships) {
					boolean wanted = this.phase == 1 ? ship.kind == Ship.Kind.REED && ship.number < 9 : ship.foe && ship.kind == Ship.Kind.SPRAT;

					if (wanted && (best == null || this.worth(ship) < this.worth(best))) {
						best = ship;
					}
				}

				if (best != null) {
					double far = best.distance(this.me);

					if (this.pilotTurn == null && far < 30.0) {
						// Too near: across to the other side of the hall and round.
						Vec3 middle = this.ear.at(this.hall);
						this.pilotTurn = middle.add(middle.subtract(best.pos()).scale(0.62));
					} else if (this.pilotTurn != null && (me.distanceTo(this.pilotTurn) < 20.0 || this.scrape > 0)) {
						this.pilotTurn = null;
					}

					return this.pilotTurn == null ? best.kind == Ship.Kind.REED && best.goal != null ? best.pos().add(best.goal.scale(5.0)) : meet(me, best.pos(), best.moved(), GUN) : this.pilotTurn;
				}

				double turn = this.time * 0.02;
				return this.ear.at(this.hall + Math.cos(turn) * 30.0, Math.sin(turn) * 34.0, Math.cos(turn * 0.7) * 20.0);
			}

			double on = this.along + 14.0 + this.me.speed * 5.0;
			double[] lane = this.route.lane(on);
			return this.route.at(on, lane[0], lane[1]);
		}

		if (part == Part.WRECK && this.phase == 2 && this.mate != null) {
			return lead(me, this.mate.pos(), this.mate.moved(), 2.5).add(0.0, 3.0, 0.0);
		}

		Mark mark = this.mark();

		if (part == Part.WRECK && this.phase <= 1) {
			if (me.z > 1470.0) {
				// Not through the hull: out to the side first, and round.
				this.pilotTurn = new Vec3(me.x < 0.0 ? -230.0 : 230.0, 60.0, Math.abs(me.x) < 170.0 ? me.z : 1240.0);
			} else if (this.pilotTurn != null) {
				this.pilotTurn = me.z < 1290.0 ? null : new Vec3(0.0, 30.0, 1210.0);
			}

			if (this.pilotTurn != null) {
				return this.pilotTurn;
			}
		}

		if (mark != null && !mark.key.equals("signal") && !(mark.key.equals("boats") && !this.leash.strayed())) {
			return mark.at();
		}

		Ship best = null;

		for (Ship ship : this.ships) {
			if (ship.foe && ship.dying == 0 && ship.kind != Ship.Kind.MINE && this.open(ship) && (best == null || this.worth(ship) < this.worth(best))) {
				best = ship;
			}
		}

		if (best == null) {
			Ship boat = this.boat();
			return boat == null ? me.add(0.0, 0.0, 100.0) : boat.pos().add(Math.sin(this.time * 0.01) * 60.0, 34.0, 50.0);
		}

		if (this.pilotTurn == null && best.distance(this.me) < 26.0 && best.kind != Ship.Kind.SPRAT) {
			this.pilotTurn = me.add(this.me.ahead().scale(60.0)).add(me.x < best.x ? -90.0 : 90.0, 50.0, -120.0);
		} else if (this.pilotTurn != null && (me.distanceTo(this.pilotTurn) < 30.0 || this.scrape > 0)) {
			this.pilotTurn = null;
		}

		return this.pilotTurn != null ? this.pilotTurn : meet(me, best.pos(), best.moved(), GUN);
	}

	/** Less: more urgent. */
	private double worth(Ship ship) {
		double far = ship.distance(this.me);

		return switch (ship.kind) {
			case WINCH -> far - 900.0;
			case NETTER -> ship.mode == Ship.Mode.AWAY ? far + 500.0 : far - 160.0;
			case REED -> (ship.open > 0.3F ? 0.0 : 200.0) + far;
			case LOCK -> far - 40.0;
			default -> far;
		};
	}

	@Override
	Input helped(Input in) {
		boolean tunnel = this.within && this.route == this.wreck;
		boolean chased = this.fire > 0.0 && this.fire > this.along - 60.0;
		boolean roll = this.clung > 0 && this.time % 30 == 0;
		boolean far = this.part() == Part.WRECK && this.phase == 0 || this.part() == Part.RELAY && this.phase == 0 || this.part() == Part.WRECK && this.phase == 2 && this.mate != null && this.mate.distance(this.me) > 120.0;
		boolean slow = this.part() == Part.WRECK && this.phase == 2 && this.mate != null && this.mate.distance(this.me) < 45.0;
		return new Input(in.yaw(), in.pitch(), slow ? -1.0F : this.hall() ? 0.0F : 1.0F, 0.0F, (tunnel && chased || far) && this.energy > 30.0F, roll, in.fire(), in.torpedo(), in.inside());
	}
}
