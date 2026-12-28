package com.phiro.sabercraft.client.voyage.vehicle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.voyage.vehicle.Course;
import com.phiro.sabercraft.voyage.vehicle.RideBody;

/**
 * Phase 34: the camera of who rides. From behind it hangs on a soft line: it swings out in turns, falls
 * back when it goes fast, closes in before a wall, and lifts out the bumps of the ground. The mouse
 * looks around; left alone it comes back behind the vehicle. From the eyes it leans along.
 */
final class RideCamera {
	/** So many ticks it flies along a course nobody has shown the player yet. */
	static final int TOUR = 170;
	private static double clock = -1.0;
	private static boolean first = true;
	private static float lag;
	private static float look;
	private static float lookUp;
	private static float still;
	private static float setYaw;
	private static float setPitch;
	private static double height;
	private static double far = 4.5;
	private static float fov = 1.0F;
	private static float kick;

	private RideCamera() {
	}

	/** The next frame starts anew (got on, put somewhere). */
	static void snap() {
		first = true;
	}

	static void kick() {
		kick = 1.0F;
	}

	static float fov() {
		return fov;
	}

	/** A look at the course: from behind the start over the line and round its first bends, as far as the land is there. */
	private static Seat.View tour(Minecraft client, Course line, float partial) {
		double seen = Math.min(client.options.getEffectiveRenderDistance() * 16.0 - 60.0, 128.0) / 2.0;
		float t = Mth.clamp((RideGame.introAge + partial) / TOUR, 0.0F, 1.0F);
		double at = Mth.lerp(t * t * (3.0F - 2.0F * t) * 0.6F + t * 0.4F, -9.0, Math.max(20.0, seen));
		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		Vec3 foot = foot(line, at).add(corner);
		Vec3 pivot = foot.add(0.0, 1.6, 0.0);
		double up = Seat.room(pivot, new Vec3(0.0, 1.0, 0.0), 6.4);
		Vec3 eye = pivot.add(0.0, up, 0.0);
		Vec3 to = foot(line, at + 10.0).add(corner).add(0.0, 0.8, 0.0).subtract(eye);
		float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
		return new Seat.View(eye, yaw, pitch, 0.0F, true);
	}

	/** A point of the line, its corners cut a little; before its beginning: where a round comes from, or straight on backwards. */
	private static Vec3 foot(Course line, double at) {
		Vec3 sum = Vec3.ZERO;

		for (int i = -2; i <= 2; i++) {
			double p = at + i * 2.0;
			sum = sum.add(p >= 0.0 ? line.at(p) : line.round ? line.at(line.length() + p) : line.at(0.0).add(line.at(0.0).subtract(line.at(2.0)).scale(-p / 2.0)));
		}

		return sum.scale(0.2);
	}

	static Seat.View view(RideBody b, float partial) {
		Minecraft client = Minecraft.getInstance();

		if (RideGame.touring() && RideGame.line != null) {
			first = true;
			fov = 1.0F;
			return tour(client, RideGame.line, partial);
		}

		LocalPlayer player = client.player;
		boolean eyes = client.options.getCameraType().isFirstPerson();
		boolean front = client.options.getCameraType().isMirrored();
		double now = RideClient.ticks + partial;
		float dt = first ? 0.0F : (float) Mth.clamp(now - clock, 0.0, 4.0);
		clock = now;
		Vec3 at = b.pos(partial);
		float yaw = b.yaw(partial);
		float speed = (float) b.speed();

		if (first) {
			lag = yaw;
			look = 0.0F;
			lookUp = 0.0F;
			height = at.y;
			still = 100.0F;
			fov = 1.0F;
			far = 5.4;
		} else {
			float dx = Mth.wrapDegrees(player.getYRot() - setYaw);
			float dy = player.getXRot() - setPitch;
			look = Mth.wrapDegrees(look + dx);
			lookUp += dy;
			still = Math.abs(dx) + Math.abs(dy) > 0.01F ? 0.0F : still + dt;
		}

		if (still > 26.0F && speed > 0.14F) {
			float back = 1.0F - (float) Math.exp(-dt * 0.085);
			look -= look * back;
			lookUp -= lookUp * back;
		}

		float soft = eyes ? 0.62F : b.boat ? 0.16F : 0.25F;
		lag += Mth.wrapDegrees(yaw - lag) * (1.0F - (float) Math.exp(-dt * soft));
		height += (at.y - height) * (1.0 - Math.exp(-dt * (b.flying ? 0.75 : 0.42)));
		height = Mth.clamp(height, at.y - 1.6, at.y + 1.6);
		float share = Mth.clamp(speed / (float) RideBody.SPEEDER.boost(), 0.0F, 1.2F);
		kick *= (float) Math.exp(-dt * 0.12);
		float open = 1.0F + 0.17F * share * share + (b.boosting ? 0.05F : 0.0F) + 0.05F * kick;
		fov += (open - fov) * (1.0F - (float) Math.exp(-dt * 0.20));

		float base = eyes ? 10.0F : b.boat ? 15.0F : 15.0F;
		float follow = b.pitch(partial) * (eyes ? 0.55F : 0.32F);
		lookUp = Mth.clamp(lookUp, -base - (eyes ? 65.0F : 50.0F), 72.0F - base);
		float viewYaw = lag + look;
		float viewPitch = Mth.clamp(base + lookUp + follow, -80.0F, 80.0F);
		float effect = client.options.screenEffectScale().get().floatValue();
		// Fast, it trembles a little.
		float tremble = Mth.clamp((speed - 0.9F) / 0.8F, 0.0F, 1.0F) * effect * (b.flying ? 0.3F : 1.0F);
		viewYaw += (float) Math.sin(now * 2.9) * 0.10F * tremble;
		viewPitch += (float) Math.sin(now * 3.7 + 1.3) * 0.13F * tremble;
		first = false;

		// (So that what the player points at is what the camera sees.)
		setYaw = viewYaw;
		setPitch = Mth.clamp(viewPitch, -90.0F, 90.0F);
		player.setYRot(setYaw);
		player.setXRot(setPitch);
		player.yRotO = setYaw;
		player.xRotO = setPitch;
		player.yHeadRot = setYaw;
		player.yHeadRotO = setYaw;

		if (eyes) {
			Vec3 seat = b.boat ? new Vec3(0.0, 0.34 + 1.62, -1.35) : new Vec3(0.0, 1.56, -0.20);
			Vec3 eye = at.add(RideClient.turned(seat, yaw, b.pitch(partial) * 0.8F, b.roll(partial) * 0.8F));
			return new Seat.View(eye, viewYaw, viewPitch, b.roll(partial) * 0.42F * effect, false);
		}

		float camYaw = front ? viewYaw + 180.0F : viewYaw;
		Vec3 pivot = new Vec3(at.x, height + (b.boat ? 2.7 : 1.62), at.z);
		Vec3 back = Seat.way(camYaw, viewPitch).scale(-1.0);
		double want = (b.boat ? 7.2 : 4.4) + speed * 1.2;
		far += (want - far) * (1.0 - Math.exp(-dt * 0.16));
		double room = Seat.room(pivot, back, far);

		if (room < far) {
			far = Math.max(room, far - Math.max(0.35 * dt, (far - room) * Math.min(1.0, dt * 0.9)));
		}

		Vec3 eye = pivot.add(back.scale(Math.min(room, far)));
		return new Seat.View(eye, camYaw, front ? viewPitch : viewPitch, b.roll(partial) * (front ? -0.10F : 0.10F) * effect, true);
	}
}
