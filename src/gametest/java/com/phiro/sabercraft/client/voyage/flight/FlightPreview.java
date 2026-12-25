package com.phiro.sabercraft.client.voyage.flight;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;

/** Phase 34: plays a fight in space without the game, for its pictures. Only for the preview tool. */
public final class FlightPreview {
	public record Quad(MeshBuilder.Layer layer, float[] xyz, float[] uv, int colour) {
	}

	public record Picture(Vec3 at, float yaw, float pitch, float roll, double fov, List<Quad> quads) {
	}

	private final Battle battle;
	private final List<String> events = new ArrayList<>();
	private float yaw;
	private float pitch;
	private int number;

	private static final List<String> SORTIE = List.of("convoy 3", "gate 3", "wreck", "relay");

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
		this.battle = switch (what) {
			case "turret" -> new TurretBattle(out, 1.0F, 5L, List.of("tie:3 left", "tie:4 wait:6 ram:1 front", "tie:3 behind ram:2"), 0);
			case "turret2" -> new TurretBattle(out, 1.0F, 6L, List.of("tie:3 left", "tie:4 wait:3 ram:1 front", "tie:3 behind ram:2"), 1);
			case "cave" -> new SortieBattle(out, hard, 5L, List.of("cave"), 0);
			case "convoy" -> new SortieBattle(out, hard, 5L, SORTIE, 0);
			case "gate" -> new SortieBattle(out, hard, 5L, SORTIE, 1);
			case "codes" -> new SortieBattle(out, hard, 5L, List.of("convoy 3 codes", "gate 3 codes", "wreck", "relay"), 1);
			case "wreck" -> new SortieBattle(out, hard, 5L, SORTIE, 2);
			case "relay" -> new SortieBattle(out, hard, 5L, SORTIE, 3);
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
			this.yaw = Mth.wrapDegrees(this.yaw + Mth.clamp(Mth.wrapDegrees(aim.yaw - this.yaw), -7.0F, 7.0F));
			this.pitch += Mth.clamp(aim.pitch - this.pitch, -6.0F, 6.0F);
			Battle.Input in = new Battle.Input(this.yaw, this.pitch, 1.0F, 0.0F, boost, false, aim.fire && this.number++ % 40 < 26, this.battle.time % 8 == 0 && this.battle.time > 420, inside);
			this.battle.tick(this.battle.helped(in));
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
			return new Eye2(0.0F, -8.0F, false);
		}

		Vec3 to = Battle.lead(eye, best.pos(), best.moved(), 15.0).subtract(eye);
		return new Eye2((float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), to.length() < 220.0);
	}

	public Picture picture() {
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
		MeshBuilder b = new MeshBuilder(sink).space(SpaceSky.SUN, FlightScene.AMBIENT);
		this.battle.draw(b, eye, 1.0F);
		this.battle.kept((name, maker, pose) -> maker.accept(new MeshBuilder(sink).space(SpaceSky.SUN, FlightScene.AMBIENT).multiply(new Matrix4f(pose))), eye, 1.0F);
		return new Picture(eye.at(), eye.yaw(), eye.pitch(), eye.roll(), this.battle.fov(1.0F), quads);
	}
}
