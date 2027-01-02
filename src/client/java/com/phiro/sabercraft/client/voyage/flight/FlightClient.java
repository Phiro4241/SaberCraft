package com.phiro.sabercraft.client.voyage.flight;

import java.util.List;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.planet.OsmaraClient;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageEffects;
import com.phiro.sabercraft.client.voyage.VoyageInput;
import com.phiro.sabercraft.client.voyage.VoyageSounds;
import com.phiro.sabercraft.client.voyage.vehicle.RideSound;
import com.phiro.sabercraft.client.voyage.vehicle.Seat;

/**
 * Phase 34: the player at the guns or in the fighter. The whole fight is reckoned here ({@link Battle}),
 * in the player's tick, from the keys and the mouse; the server holds the player where they are, hears
 * what happens ({@code flight}, with the name of it) and says when it begins and is over.
 */
public final class FlightClient implements Seat.Holder {
	private static final FlightClient SELF = new FlightClient();
	/** From the last picture before a new try into black, and out of it. */
	private static final int DARK = 18;

	static @Nullable Battle battle;
	static boolean turret;
	/** Where the camera hangs in the world. */
	static Vec3 base = Vec3.ZERO;
	/** The pilot's eye in the arena, of this frame, and the part of the tick it was reckoned for. */
	static Battle.@Nullable Eye eye;
	static float partial;
	/** Ticks since it began (for the keys on the screen), and since the last new try. */
	static int age;
	static int since;
	private static int dark;
	private static List<String> script = List.of();
	private static float hard = 1.0F;
	private static int tries;
	private static boolean told;
	private static CameraType before = CameraType.FIRST_PERSON;
	/** For the tests: flown by itself. */
	private static boolean auto;

	private FlightClient() {
	}

	public static void init() {
		VoyageClient.on("flight", FlightClient::word);
		SpaceSky.init();
		FlightScene.init();
		SpaceWindows.init();
		FlightHud.init();
		ClientTickEvents.END_CLIENT_TICK.register(FlightClient::tick);
	}

	public static boolean flying() {
		return battle != null;
	}

	private static void word(CompoundTag tag) {
		switch (tag.getStringOr("what", "")) {
			case "start" -> start(tag);
			case "stop" -> stop();
			default -> {
			}
		}
	}

	private static void start(CompoundTag tag) {
		Minecraft client = Minecraft.getInstance();
		Vec3 at = VoyageClient.at(tag);

		if (client.player == null || at == null) {
			return;
		}

		boolean fresh = battle == null;
		turret = tag.getStringOr("kind", "turret").equals("turret");
		script = List.of(tag.getStringOr("script", "").split("\n"));
		hard = tag.getFloatOr("hard", 1.0F);
		base = at.add(0.0, client.player.getEyeHeight(), 0.0);
		age = 0;
		tries = 0;
		told = false;
		dark = 0;
		make(tag.getIntOr("from", 0));
		Seat.take(SELF);

		if (fresh) {
			before = client.options.getCameraType();
		}

		client.options.setCameraType(turret ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK);
		voices(client);
	}

	private static void make(int from) {
		LocalPlayer player = Minecraft.getInstance().player;
		float now = Math.max(0.6F, hard - tries * 0.07F);
		long seed = System.nanoTime();
		battle = turret ? new TurretBattle(OUT, now, seed, script, from) : new SortieBattle(OUT, now, seed, script, from);
		since = 0;
		eye = null;

		if (player != null) {
			player.setYRot(0.0F);
			player.setXRot(turret ? -10.0F : 0.0F);
			player.yRotO = player.getYRot();
			player.xRotO = player.getXRot();
		}
	}

	private static void stop() {
		if (battle == null) {
			return;
		}

		battle = null;
		eye = null;
		auto = false;
		Seat.leave(SELF);
		FlightScene.clear();
		Minecraft client = Minecraft.getInstance();
		client.options.setCameraType(before);

		if (client.player != null) {
			client.player.setDeltaMovement(Vec3.ZERO);
			client.player.setXRot(Mth.clamp(client.player.getXRot(), -20.0F, 20.0F));
		}
	}

	private static void tick(Minecraft client) {
		SpaceSky.tick();

		if (!VoyageClient.active() || client.player == null) {
			stop();
		}

		if (battle == null && OsmaraClient.space()) {
			SpaceSky.base(Vec3.atLowerCornerOf(ActorScene.origin()).add(0.0, 120.0, 0.0));
		}
	}

	// --- The seat ------------------------------------------------------------------------------------

	@Override
	public void move(LocalPlayer player) {
		Battle b = battle;
		Minecraft client = Minecraft.getInstance();

		if (b == null) {
			return;
		}

		player.setPos(base.subtract(0.0, player.getEyeHeight(), 0.0));
		player.setDeltaMovement(Vec3.ZERO);
		player.setSprinting(false);
		player.fallDistance = 0.0;
		player.walkAnimation.stop();

		// The mouse has no dead way beyond what the seat can turn.
		float up = turret ? TurretBattle.UP : -72.0F;
		float down = turret ? TurretBattle.DOWN : 72.0F;

		if (player.getXRot() < up || player.getXRot() > down) {
			player.setXRot(Mth.clamp(player.getXRot(), up, down));
		}

		boolean free = VoyageInput.free(client) && !player.isDeadOrDying();

		if (auto) {
			fly(player, b);
		} else if (free && b.calls() != null) {
			draw(player, b.calls().subtract(eye == null ? b.pilot() : eye.at()));
		}

		age++;
		since++;
		Battle.Input in = free ? input(client, player) : new Battle.Input(player.getYRot(), player.getXRot(), 0.0F, 0.0F, false, false, false, false, inside(client));
		b.tick(auto ? b.helped(in) : in);
		float[] turned = b instanceof SortieBattle sortie ? sortie.turned() : null;

		if (turned != null) {
			player.setYRot(turned[0]);
			player.setXRot(turned[1]);
			player.yRotO = player.getYRot();
			player.xRotO = player.getXRot();
		}

		if (b.outcome == Battle.Outcome.LOST) {
			if (++dark >= DARK) {
				tries++;
				VoyageClient.send("flight", "again");
				make(b.at());
			}
		} else if (dark > 0) {
			dark--;
		}

		if (b.outcome == Battle.Outcome.WON && !told) {
			told = true;
			VoyageClient.send("flight", "won");
		}
	}

	private static boolean inside(Minecraft client) {
		return client.options.getCameraType().isFirstPerson();
	}

	private static Battle.Input input(Minecraft client, LocalPlayer player) {
		Input keys = player.input.keyPresses;
		boolean fire = client.options.keyAttack.isDown() || auto;
		boolean torpedo = client.options.keyUse.isDown() || auto && battle != null && battle.time % 40 < 2;
		return new Battle.Input(player.getYRot(), player.getXRot(), (keys.forward() ? 1.0F : 0.0F) - (keys.backward() ? 1.0F : 0.0F), (keys.right() ? 1.0F : 0.0F) - (keys.left() ? 1.0F : 0.0F),
				keys.sprint() || client.options.keySprint.isDown(), keys.jump(), fire, torpedo, inside(client));
	}

	/** Something calls the eye: the look goes a part of the way by itself. */
	private static void draw(LocalPlayer player, Vec3 to) {
		float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
		player.setYRot(player.getYRot() + Mth.clamp(Mth.wrapDegrees(yaw - player.getYRot()) * 0.14F, -9.0F, 9.0F));
		player.setXRot(player.getXRot() + Mth.clamp((pitch - player.getXRot()) * 0.14F, -6.0F, 6.0F));
	}

	/** Turns the player's look to where someone who knows the way would look. */
	private static void fly(LocalPlayer player, Battle b) {
		Vec3 from = b instanceof SortieBattle sortie ? sortie.within() && !sortie.hall() || eye == null ? sortie.me.pos() : eye.at() : Vec3.ZERO;
		Vec3 to = b.pilot().subtract(from);
		float yaw = (float) Math.toDegrees(Math.atan2(-to.x, to.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
		player.yRotO = player.getYRot();
		player.xRotO = player.getXRot();
		player.setYRot(player.getYRot() + Mth.clamp(Mth.wrapDegrees(yaw - player.getYRot()), -8.0F, 8.0F));
		player.setXRot(player.getXRot() + Mth.clamp(pitch - player.getXRot(), -7.0F, 7.0F));
	}

	@Override
	public Seat.@Nullable View view(float part) {
		Battle b = battle;
		LocalPlayer player = Minecraft.getInstance().player;

		if (b == null || player == null) {
			return null;
		}

		b.look(player.getViewYRot(part), player.getViewXRot(part));
		partial = part;
		eye = b.eye(part);
		SpaceSky.base(base.subtract(eye.at()));
		return new Seat.View(base, eye.yaw(), eye.pitch(), eye.roll(), false);
	}

	@Override
	public float fov(float part) {
		return battle == null ? 1.0F : battle.fov(part);
	}

	/** 0..1: how black the screen is between two tries. */
	static float dark(float part) {
		Battle b = battle;
		return b == null ? 0.0F : b instanceof SortieBattle sortie && sortie.leash.dark(part) > 0.0F ? sortie.leash.dark(part) : Mth.clamp((dark + (b.outcome == Battle.Outcome.LOST ? part : -part)) / (DARK - 2.0F), 0.0F, 1.0F);
	}

	// --- What is heard and felt ------------------------------------------------------------------------

	private static final Battle.Out OUT = new Battle.Out() {
		@Override
		public void sound(String id, @Nullable Vec3 at, double volume, double pitch) {
			Battle.Eye e = eye;
			VoyageSounds.play(id, (float) volume, (float) pitch, at == null || e == null ? null : near(at.subtract(e.at())));
		}

		@Override
		public void event(String name) {
			LAST.add(name);

			if (LAST.size() > 12) {
				LAST.removeFirst();
			}

			VoyageClient.send("flight", name);
		}

		@Override
		public void shake(double strength, int ticks) {
			VoyageEffects.shake((float) strength * 1.3F, ticks);
		}

		@Override
		public void flash(double strength, int colour) {
			SpaceSky.flash((float) strength, colour);
		}
	};

	/** Things are far apart up here: brought nearer, so that they are heard as far as they matter. */
	private static Vec3 near(Vec3 to) {
		double far = to.length();
		return base.add(far < 0.1 ? Vec3.ZERO : to.scale(Math.min(far, 4.0 + far * 0.12) / far));
	}

	private static void voices(Minecraft client) {
		boolean gun = turret;
		client.getSoundManager().play(new RideSound(gun ? "voyage.flight_falcon_loop" : "voyage.flight_xwing_loop", true, () -> battle != null && turret == gun, s -> {
			if (battle instanceof SortieBattle sortie) {
				double fast = sortie.pace() / 3.9;
				s.set(sortie.gone() || sortie.dead ? 0.0 : 0.26 + 0.34 * fast, 0.62 + 0.62 * fast);
			} else {
				s.set(0.40, 1.0);
			}
		}));
	}

	// --- For the tests -------------------------------------------------------------------------------

	/** What happened last. */
	private static final java.util.ArrayDeque<String> LAST = new java.util.ArrayDeque<>();

	public static void auto(boolean on) {
		auto = on;
	}

	public static void skip() {
		if (battle != null) {
			battle.skip();
		}
	}

	/** Loses it, as if hit once too often. */
	public static void lose() {
		if (battle != null) {
			battle.hull = 1.0F;
			battle.lose();
		}
	}

	public static String where() {
		Battle b = battle;
		return b == null ? "no flight" : (turret ? "turret" : "sortie") + " time " + b.time + " at " + b.at() + " " + b.outcome + " hull " + Math.round(b.hull) + " kills " + b.kills + " ships " + b.ships.size() + " bolts "
				+ b.bolts.size() + " quads " + FlightScene.quads + " tries " + tries + " " + LAST
				+ (b instanceof SortieBattle s ? " shield " + Math.round(s.shield) + " task " + s.task() + " pos " + s.me.pos() + " in " + s.within() : "") + (FilmPlayer.running() ? " film" : "");
	}
}
