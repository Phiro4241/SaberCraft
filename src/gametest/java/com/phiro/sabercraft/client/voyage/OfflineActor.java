package com.phiro.sabercraft.client.voyage;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.network.VoyageActorsPayload;
import com.phiro.sabercraft.voyage.Actor;
import com.phiro.sabercraft.voyage.Folk;
import com.phiro.sabercraft.voyage.People;
import com.phiro.sabercraft.voyage.Where;

/**
 * Development tool, Phase 34: an actor without a game: told what it does, moved on in small steps as
 * the frames of the game would, drawn into any builder.
 */
public final class OfflineActor {
	public final ActorView view;
	private final float scale;
	public String act = "";
	public String held = "";
	public Actor.Pose pose = Actor.Pose.STAND;
	/** Blocks a second; degrees a second. */
	public float speed;
	public float spin;
	public float yaw;
	public float head;
	public float headPitch;
	public int react;
	public float reactYaw;
	public int state;
	public float progress;
	public int flags;
	/** Seconds since the act and the reaction began. */
	public float actAge;
	public float reactAge = 100.0F;
	private float time;

	public OfflineActor(String look, int id, float start) {
		Actor made = made(look);
		this.scale = made.scale;
		VoyageActorsPayload.Def def = new VoyageActorsPayload.Def(id, "offline" + id, look, "", made.scale, made.radius, made.height);
		this.view = new ActorView(def, this.snap(id), 0L);
		this.held = made.held;
		this.pose = made.pose;
		this.time = start;
	}

	private static Actor made(String look) {
		Folk.init();
		return People.make(look.startsWith("echo:") ? look.substring(5) : look, Where.space(0.0, 0.0, 0.0, 0.0F));
	}

	private VoyageActorsPayload.Snap snap(int id) {
		return new VoyageActorsPayload.Snap(id, 0.0F, 0.0F, 0.0F, this.yaw, this.head, this.headPitch, 0.0F, 0.0F, this.speed / 20.0F, (byte) this.pose.ordinal(), this.act,
				(int) (this.actAge * 20.0F), this.held, (byte) 0, this.flags, this.state, this.progress, (byte) this.react, (int) (this.reactAge * 20.0F), this.reactYaw, 1.0F);
	}

	/** Lets {@code seconds} pass in one frame. */
	public void frame(float seconds) {
		this.time += seconds;
		this.actAge += seconds;
		this.reactAge += seconds;
		this.yaw += this.spin * seconds;
		this.head += this.spin * seconds;
		ActorView a = this.view;
		a.receive(this.snap(a.id), 0L);
		a.last = a.now;
		a.share = 1.0F;
		a.yaw = this.yaw;
		a.head = this.head;
		a.headPitch = this.headPitch;
		a.speed += (this.speed / 20.0F - a.speed) * Math.min(1.0F, seconds * 20.0F * 0.35F);
		a.walked += a.speed * seconds * 20.0F;
		a.time = this.time;
		a.actAge = this.actAge * 20.0F;
		a.reactAge = this.reactAge * 20.0F;
		a.poseIn = Math.min(1.0F, a.poseIn + seconds * 20.0F / 9.0F);
	}

	public float height() {
		return this.view.def.height() * this.scale;
	}

	public void draw(MeshBuilder b, int detail, Vec3 eye) {
		ActorScene.eye(eye);
		ActorScene.draw(b, this.view, detail);
	}

	/** Shorthand for a strip: how far the ground has gone by below it. */
	public float ground() {
		return this.view.walked;
	}

	public static float wrap(float degrees) {
		return Mth.wrapDegrees(degrees);
	}
}
