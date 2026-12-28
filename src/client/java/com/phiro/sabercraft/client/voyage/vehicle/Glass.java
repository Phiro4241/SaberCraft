package com.phiro.sabercraft.client.voyage.vehicle;

import java.util.HashSet;
import java.util.Set;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.ActorScene;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.voyage.quest.m4.Scout;

/**
 * Phase 34: a field glass at the eyes, as long as the flag {@code tmp.glass} is set: the player stands
 * still and looks, near and slowly, with the mouse or with the keys one walks with. What there is to
 * find and when it is found the server says ({@link com.phiro.sabercraft.voyage.quest.m4.Watch}); here
 * the same is reckoned along ({@link Scout}), so that the ring in the middle answers at once
 * ({@link GlassHud} draws it).
 */
public final class Glass implements Seat.Holder, HudElement {
	private static final Glass SELF = new Glass();
	/** How near it brings things. */
	private static final float NEAR = 0.32F;
	/** On something it goes a little nearer still. */
	private static final float NEARER = 0.80F;
	/** How fast the keys turn the view at most (degrees a tick), and how much slower near something. */
	private static final float TURN = 1.7F;
	private static final float CARE = 0.55F;
	private static boolean on;
	private static float up;
	private static float up0;
	private static CameraType before = CameraType.FIRST_PERSON;
	/** Ticks it has been up. */
	private static int age;
	/** What of the unknown is nearest to the view, how warm that is (0 to 1), how long it has rested there, each now and a tick ago. */
	private static Scout.@Nullable Thing thing;
	private static float warm;
	private static float warm0;
	private static float rest;
	private static float rest0;
	/** What known thing the view is on. */
	private static Scout.@Nullable Thing known;
	/** What was recognised last, and how many ticks ago. */
	private static Scout.@Nullable Thing fresh;
	private static int freshAge;
	private static final Set<String> KNOWN = new HashSet<>();
	/** How far it has gone nearer to what it is on, now and a tick ago. */
	private static float close;
	private static float close0;
	/** How fast the keys turn the view now. */
	private static float turnX;
	private static float turnY;

	private Glass() {
	}

	public static void init() {
		HudElementRegistry.addFirst(SaberCraft.id("voyage_glass"), SELF);
		ClientTickEvents.END_CLIENT_TICK.register(Glass::tick);
	}

	/** Whether it is at the player's eyes (then the view turns slowly). */
	public static boolean on() {
		return on;
	}

	private static void tick(Minecraft client) {
		boolean want = client.player != null && client.level != null && VoyageClient.active() && VoyageClient.has("tmp.glass") && !FilmPlayer.running()
				&& (on || !Seat.taken());

		if (want != on) {
			on = want;

			if (want) {
				before = client.options.getCameraType();
				Seat.take(SELF);
			} else {
				Seat.leave(SELF);
				client.options.setCameraType(before);
			}
		}

		if (on) {
			client.options.setCameraType(CameraType.FIRST_PERSON);
		}

		up0 = up;
		up = Mth.approach(up, on ? 1.0F : 0.0F, 0.2F);
		age = on ? age + 1 : 0;

		if (on) {
			look(client);
		} else {
			warm = warm0 = rest = rest0 = close = close0 = turnX = turnY = 0.0F;
			fresh = null;
			KNOWN.clear();
		}
	}

	/** The same as the server does: what the view is on, for how long. */
	private static void look(Minecraft client) {
		Vec3 eye = client.player.getEyePosition().subtract(Vec3.atLowerCornerOf(ActorScene.origin()));
		Vec3 view = client.player.getViewVector(1.0F);

		for (Scout.Thing one : Scout.THINGS) {
			if (VoyageClient.has(one.flag()) && KNOWN.add(one.id()) && age > 2) {
				fresh = one;
				freshAge = 0;
				rest = rest0 = 0.0F;
			}
		}

		freshAge++;
		Scout.Look next = Scout.look(eye, view, one -> !KNOWN.contains(one.id()));
		Scout.Look old = Scout.look(eye, view, one -> KNOWN.contains(one.id()));
		boolean same = next.thing() == thing;
		thing = next.thing();
		known = old.on() ? old.thing() : null;
		warm0 = warm;
		rest0 = rest;
		float to = thing == null ? 0.0F : 1.0F - Mth.clamp((float) ((next.off() - Scout.ON) / (Scout.NEAR - Scout.ON)), 0.0F, 1.0F);
		warm += (to - warm) * 0.35F;
		// (The last bit of the ring closes when the server says so.)
		close0 = close;
		close = Mth.approach(close, next.on() || old.on() ? 1.0F : 0.0F, next.on() || old.on() ? 0.05F : 0.04F);
		rest = next.on() && same ? Math.min(rest + 1.0F, Scout.REST * 0.97F) : Math.max(0.0F, rest - 2.0F);
	}

	/** What the keys one walks with do now: they turn the view, more slowly near something. */
	private static void keys() {
		var options = Minecraft.getInstance().options;
		float x = (options.keyRight.isDown() ? 1.0F : 0.0F) - (options.keyLeft.isDown() ? 1.0F : 0.0F);
		float y = (options.keyDown.isDown() ? 1.0F : 0.0F) - (options.keyUp.isDown() ? 1.0F : 0.0F);
		float fast = TURN * (1.0F - CARE * warm);
		turnX = Mth.approach(turnX, x * fast, x == 0.0F ? 0.5F : 0.16F);
		turnY = Mth.approach(turnY, y * fast * 0.7F, y == 0.0F ? 0.5F : 0.12F);
	}

	/** Every picture a bit of it, as the mouse does ({@code passed}: ticks since the last one). */
	private static void turn(LocalPlayer player, float passed) {
		if (turnX != 0.0F || turnY != 0.0F) {
			float x = turnX * passed;
			float y = Mth.clamp(player.getXRot() + turnY * passed, -60.0F, 89.0F) - player.getXRot();
			player.setYRot(player.getYRot() + x);
			player.yRotO += x;
			player.setXRot(player.getXRot() + y);
			player.xRotO += y;
		}
	}

	/** What the view is on: the middle of a thing that is known, or about to be; null: nothing. */
	static @Nullable Vec3 sight() {
		Scout.Thing on = rest > 0.0F ? thing : known;
		return on == null ? null : on.mark().add(Vec3.atLowerCornerOf(ActorScene.origin()));
	}

	/** How far the glass is at the eyes, 0 to 1. */
	public static float raised(float partial) {
		return Mth.lerp(partial, up0, up);
	}

	static int age() {
		return age;
	}

	/** How near the view is to something not known yet: 0 to 1 (then it is on it). */
	static float warm(float partial) {
		return Mth.lerp(partial, warm0, warm);
	}

	/** How much of the time that takes to recognise it is over, 0 to 1. */
	static float rest(float partial) {
		return Mth.lerp(partial, rest0, rest) / Scout.REST;
	}

	static Scout.@Nullable Thing known() {
		return known;
	}

	static Scout.@Nullable Thing fresh() {
		return fresh;
	}

	static int freshAge() {
		return freshAge;
	}

	/** For the tests: how near, how long, on what. */
	public static String forTest() {
		return on ? (thing == null ? "nothing" : thing.id()) + " warm " + Math.round(warm * 100.0F) + " rest " + Math.round(rest / Scout.REST * 100.0F) : "down";
	}

	@Override
	public void move(LocalPlayer player) {
		player.setDeltaMovement(Vec3.ZERO);
		keys();
	}

	@Override
	public Seat.@Nullable View view(float partial) {
		return null;
	}

	@Override
	public float fov(float partial) {
		float t = Mth.lerp(partial, up0, up);
		float nearer = Mth.lerp(partial, close0, close);
		return Mth.lerp(t * t * (3.0F - 2.0F * t), 1.0F, NEAR * Mth.lerp(nearer * nearer * (3.0F - 2.0F * nearer), 1.0F, NEARER));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		float t = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), up0, up);

		if (t <= 0.02F || client.player == null || FilmPlayer.running()) {
			return;
		}

		if (on && client.gui.screen() == null && !client.isPaused()) {
			turn(client.player, Math.min(3.0F, delta.getRealtimeDeltaTicks()));
		}

		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		double r = height * (0.49 + (1.0 - t) * 0.7);
		double off = height * 0.30;
		double cx = width * 0.5;
		double cy = height * 0.5;

		// Two round holes in the dark, with a soft edge.
		for (int y = 0; y < height; y++) {
			double dy = y + 0.5 - cy;
			edge(graphics, y, dy, r, off, cx, width, 0xFF050608);
			soft(graphics, y, dy, r, off, cx, width);
		}

	}

	/** Where the holes begin and end in a row, from the middle: null if there are none. */
	private static double half(double dy, double r, double off) {
		return Math.abs(dy) >= r ? -1.0 : off + Math.sqrt(r * r - dy * dy);
	}

	private static void edge(GuiGraphicsExtractor graphics, int y, double dy, double r, double off, double cx, int width, int dark) {
		double half = half(dy, r, off);

		if (half < 0.0) {
			graphics.fill(0, y, width, y + 1, dark);
			return;
		}

		graphics.fill(0, y, Math.max(0, (int) Math.round(cx - half)), y + 1, dark);
		graphics.fill(Math.min(width, (int) Math.round(cx + half)), y, width, y + 1, dark);
		// Between the two, over and under the middle.
		double inner = Math.sqrt(r * r - dy * dy) - off;

		if (inner < 0.0) {
			graphics.fill((int) Math.round(cx + inner), y, (int) Math.round(cx - inner), y + 1, dark);
		}
	}

	private static void soft(GuiGraphicsExtractor graphics, int y, double dy, double r, double off, double cx, int width) {
		double half = half(dy, r, off);

		if (half < 0.0) {
			return;
		}

		for (int i = 1; i <= 4; i++) {
			double in = half(dy, r - i * 3.0, off);
			int left = Math.max(0, (int) Math.round(cx - half));
			int right = Math.min(width, (int) Math.round(cx + half));
			int from = in < 0.0 ? (int) cx : Math.max(left, (int) Math.round(cx - in));
			int to = in < 0.0 ? (int) cx : Math.min(right, (int) Math.round(cx + in));
			graphics.fill(left, y, from, y + 1, 0x38050608);
			graphics.fill(to, y, right, y + 1, 0x38050608);
		}
	}
}
