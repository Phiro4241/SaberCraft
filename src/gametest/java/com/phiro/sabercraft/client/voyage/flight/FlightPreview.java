package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshPainter;
import com.phiro.sabercraft.client.interior.SeenCheck;

/** Phase 34: plays a fight in space without the game, for its pictures. Only for the preview tool. */
public final class FlightPreview {
	public record Quad(MeshBuilder.Layer layer, float[] xyz, float[] uv, int colour) {
	}

	public record Picture(Vec3 at, float yaw, float pitch, float roll, double fov, List<Quad> quads) {
	}

	final Battle battle;
	private final List<String> events = new ArrayList<>();
	float yaw;
	float pitch;
	private int number;

	private static final List<String> SORTIE = List.of("convoy 3", "gate 3", "wreck", "relay");

	/** How much the player's ship was hurt so far. */
	private float hurt;
	/** 0: a pilot who aims as well as a machine; 1: one who does this for the first time. */
	private float clumsy;
	private double wander;
	private double wander2;

	/** Flies the whole sortie by itself many times and tells how it went: for how hard it is. Arguments: flights, [codes]. */
	public static void main(String[] args) {
		int flights = args.length > 0 ? Integer.parseInt(args[0]) : 6;
		String script = args.length > 1 ? args[1] : "convoy";
		float clumsy = args.length > 2 ? Float.parseFloat(args[2]) : 0.0F;

		for (String hard : new String[] {"0.75", "1.0", "1.25"}) {
			for (int i = 0; i < flights; i++) {
				FlightPreview play = new FlightPreview(script + "@" + hard + "@" + (11 + i * 7));
				play.clumsy = clumsy;
				SortieBattle b = (SortieBattle) play.battle;
				StringBuilder line = new StringBuilder();
				int stage = b.stage;
				int since = 0;
				float before = 0.0F;

				while (b.outcome == Battle.Outcome.GOING && b.time < 20000) {
					play.on(1, false, false);

					if (b.stage != stage || b.outcome != Battle.Outcome.GOING) {
						line.append(String.format(java.util.Locale.ROOT, " | %d: %.0fs hurt %.0f", stage + 1, (b.time - since) / 20.0, play.hurt - before));
						stage = b.stage;
						since = b.time;
						before = play.hurt;
					}
				}

				System.out.println(hard + " " + b.outcome + " in " + b.time / 20 + "s at " + (b.stage + 1) + "." + b.phase + " boats " + b.boats + " kills " + b.kills + line);
			}
		}
	}

	public FlightPreview(String name) {
		// (gate@1.25: harder.)
		String[] words = name.split("@");
		String what = words[0];
		float hard = words.length > 1 ? Float.parseFloat(words[1]) : 1.0F;
		Battle.Out out = new Battle.Out() {
			@Override
			public void sound(String id, @Nullable Vec3 at, double volume, double pitch) {
			}

			@Override
			public void event(String name) {
				FlightPreview.this.events.add(FlightPreview.this.battle.time + ":" + name);
			}

			@Override
			public void shake(double strength, int ticks) {
			}

			@Override
			public void flash(double strength, int colour) {
			}
		};
		long seed = words.length > 2 ? Long.parseLong(words[2]) : 5L;
		this.battle = switch (what) {
			case "turret" -> new TurretBattle(out, 1.0F, 5L, List.of("tie:3 left", "tie:4 wait:6 ram:1 front", "tie:3 behind ram:2"), 0);
			case "turret2" -> new TurretBattle(out, 1.0F, 6L, List.of("tie:3 left", "tie:4 wait:3 ram:1 front", "tie:3 behind ram:2"), 1);
			// (Nobody shoots: it gets through.)
			case "ram" -> new TurretBattle(out, 1.0F, 5L, List.of("ram:1 front"), 0);
			case "cave" -> new SortieBattle(out, hard, seed, List.of("cave"), 0);
			case "convoy" -> new SortieBattle(out, hard, seed, SORTIE, 0);
			case "gate" -> new SortieBattle(out, hard, seed, SORTIE, 1);
			case "codes" -> new SortieBattle(out, hard, seed, List.of("convoy 3 codes", "gate 3 codes", "wreck", "relay"), 1);
			case "codes0" -> new SortieBattle(out, hard, seed, List.of("convoy 3 codes", "gate 3 codes", "wreck", "relay"), 0);
			case "wreck" -> new SortieBattle(out, hard, seed, SORTIE, 2);
			case "relay" -> new SortieBattle(out, hard, seed, SORTIE, 3);
			default -> throw new IllegalArgumentException(what);
		};
	}

	public int time() {
		return this.battle.time;
	}

	/** Does what is to be done next by itself. */
	public void skip() {
		if (this.battle instanceof SortieBattle sortie) {
			sortie.skip();
		}
	}

	public String describe() {
		String text = "ships " + this.battle.ships.size() + " bolts " + this.battle.bolts.size() + " hull " + this.battle.hull + " kills " + this.battle.kills + (this.battle instanceof SortieBattle s ? " shield " + Math.round(s.shield) + " stage " + s.stage + "." + s.phase + " " + s.task() + " at " + s.me.pos() + " along " + Math.round(s.along) + " in " + s.within() + " boats " + s.boats + " rockets " + s.rockets : "") + " " + this.battle.outcome + " " + this.events;
		this.events.clear();
		return text;
	}

	/** Goes on for so many ticks with a pilot that aims at the nearest one. */
	public void on(int ticks, boolean inside, boolean boost) {
		for (int i = 0; i < ticks; i++) {
			Eye2 aim = this.aim();

			if (this.clumsy > 0.0F) {
				// The hand wanders, turns more slowly and does not always shoot when it could.
				this.wander = this.wander * 0.94 + this.battle.random.nextGaussian() * 1.5 * this.clumsy;
				this.wander2 = this.wander2 * 0.94 + this.battle.random.nextGaussian() * 1.2 * this.clumsy;
				aim = new Eye2(aim.yaw + (float) this.wander, aim.pitch + (float) this.wander2, aim.fire && this.battle.time / 20 % 5 < 3);
			}

			float turn = 7.0F - 3.4F * this.clumsy;
			this.yaw = Mth.wrapDegrees(this.yaw + Mth.clamp(Mth.wrapDegrees(aim.yaw - this.yaw), -turn, turn));
			this.pitch += Mth.clamp(aim.pitch - this.pitch, -turn * 0.85F, turn * 0.85F);
			Battle.Input in = new Battle.Input(this.yaw, this.pitch, 1.0F, 0.0F, boost, false, aim.fire && this.number++ % 40 < 26, this.battle.time % 8 == 0 && this.battle.time > 420, inside);
			float whole = this.battle.hull + (this.battle instanceof SortieBattle s ? s.shield : 0.0F);
			this.battle.tick(this.battle.helped(in));
			this.hurt += Math.max(0.0F, whole - this.battle.hull - (this.battle instanceof SortieBattle s ? s.shield : 0.0F));
		}
	}

	private record Eye2(float yaw, float pitch, boolean fire) {
	}

	private Eye2 aim() {
		Vec3 eye = this.battle.eye(1.0F).at();

		if (this.battle instanceof SortieBattle sortie) {
			// (The camera is over the ship: aims from there.)
			Vec3 goal = sortie.pilot();
			boolean wide = sortie.within() && !sortie.hall();
			Vec3 to = goal.subtract(wide ? sortie.me.pos() : eye);
			boolean foe = false;

			for (Ship ship : this.battle.ships) {
				foe |= ship.foe && ship.dying == 0 && ship.distance(sortie.me) < 210.0;
			}

			return new Eye2((float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), foe);
		}

		Ship best = null;

		for (Ship ship : this.battle.ships) {
			if (ship.foe && ship.dying == 0 && (best == null || ship.distance(eye) < best.distance(eye))) {
				best = ship;
			}
		}

		if (best == null) {
			return new Eye2(this.yaw, Math.min(this.pitch, -4.0F), false);
		}

		Vec3 to = Battle.lead(eye, best.pos(), best.moved(), 15.0).subtract(eye);
		return new Eye2((float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), to.length() < 220.0 && best.kind != Ship.Kind.RAM);
	}

	/** From beside the first ship of a kind, instead of the pilot's place (null: from there). */
	public Picture picture(@Nullable String kind) {
		List<Quad> quads = new ArrayList<>();
		MeshBuilder.Sink sink = (layer, p, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
			float[] xyz = new float[12];
			float[] uv = new float[8];

			for (int i = 0; i < 4; i++) {
				System.arraycopy(p, i * 5, xyz, i * 3, 3);
				System.arraycopy(p, i * 5 + 3, uv, i * 2, 2);
			}

			quads.add(new Quad(layer, xyz, uv, colours[0]));
		};
		Battle.Eye eye = this.battle.eye(1.0F);

		if (kind != null) {
			String[] words = kind.split("_");

			// (LOOK_30_-8: from where one sits, turned by so much and so much up.)
			if (words[0].equals("LOOK")) {
				eye = new Battle.Eye(eye.at(), Float.parseFloat(words[1]), Float.parseFloat(words[2]), 0.0F);
			}

			// (AT_10_60_-300_180_-8: from any place, turned by so much and so much up.)
			if (words[0].equals("AT")) {
				eye = new Battle.Eye(new Vec3(Double.parseDouble(words[1]), Double.parseDouble(words[2]), Double.parseDouble(words[3])), Float.parseFloat(words[4]), Float.parseFloat(words[5]), 0.0F);
			}

			double far = words.length > 1 ? Double.parseDouble(words[1]) : 30.0;
			double turn = Math.toRadians(words.length > 2 ? Double.parseDouble(words[2]) : 40.0);

			for (Ship ship : this.battle.ships) {
				if (ship.kind.name().equals(words[0])) {
					Vec3 to = ship.pos();
					Vec3 at = to.add(Math.sin(turn) * far, far * 0.3, -Math.cos(turn) * far);
					Vec3 d = to.subtract(at);
					eye = new Battle.Eye(at, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())), 0.0F);
					break;
				}
			}
		}

		MeshBuilder b = new MeshBuilder(sink).space(SpaceSky.SUN, FlightScene.AMBIENT);
		this.battle.draw(b, eye, 1.0F);
		Battle.Eye from = eye;
		this.battle.kept((name, maker, pose) -> maker.accept(new MeshBuilder(sink).space(SpaceSky.SUN, FlightScene.AMBIENT).multiply(new Matrix4f(pose))), from, 1.0F);
		return new Picture(eye.at(), eye.yaw(), eye.pitch(), eye.roll(), this.battle.fov(1.0F), quads);
	}

	/** Whether anything one would see is left out of the large ships and wrecks of these fights (see {@link SeenCheck}): four pictures of each, 1920 by 1080. */
	public static int seen(String fights) {
		int width = 1920;
		int height = 1080;
		int faults = 0;

		for (String fight : fights.split(",")) {
			FlightPreview play = new FlightPreview(fight);
			Map<String, MeshPainter> kept = new HashMap<>();

			for (int i = 0; i < 4; i++) {
				play.on(i == 0 ? 60 : 110, false, false);
				Battle.Eye eye = play.battle.eye(1.0F);
				double fov = Math.toRadians(70.0 * play.battle.fov(1.0F));
				MeshPainter.Look look = new MeshPainter.Look(eye.ahead(), Math.atan(Math.tan(fov * 0.5) * Math.hypot(1.0, (double) width / height)) + 0.05, Math.tan(fov * 0.5) * 2.0 / height);
				Matrix4f view = new Matrix4f().lookAlong(eye.ahead(), new Vector3f(0.0F, 1.0F, 0.0F));
				SeenCheck all = new SeenCheck(width, height, fov);
				SeenCheck some = new SeenCheck(width, height, fov);
				play.battle.kept((name, maker, lie) -> {
					MeshPainter painter = kept.computeIfAbsent(name, n -> {
						MeshPainter made = new MeshPainter();
						maker.accept(made.pen().space(SpaceSky.SUN, FlightScene.AMBIENT));
						return made;
					});

					if (painter.isEmpty()) {
						return;
					}

					Matrix4f pose = new Matrix4f().translate((float) -eye.at().x, (float) -eye.at().y, (float) -eye.at().z).mul(lie);
					all.draw(painter, pose, view, look, false);

					if (FlightScene.seen(painter.box(), lie, eye.at(), look)) {
						some.draw(painter, pose, view, look, true);
					}
				}, eye, 1.0F);
				SeenCheck.Difference d = all.to(some);
				boolean fault = d.pixels() > 200 || d.patch() > 4;
				faults += fault ? 1 : 0;
				System.out.println((fault ? "FAULT " : "") + fight + " " + play.time() + ": " + d.left() + " of " + d.quads() + " quads, " + d.pixels() + " pixels differ, at most " + d.patch() + " side by side");
			}
		}

		return faults == 0 ? 0 : 1;
	}
}
