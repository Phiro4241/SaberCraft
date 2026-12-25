package com.phiro.sabercraft.client.voyage.vehicle;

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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.voyage.FilmPlayer;
import com.phiro.sabercraft.client.voyage.VoyageClient;

/**
 * Phase 34: a field glass at the eyes, as long as the flag {@code tmp.glass} is set: the player stands
 * still and looks, near and slowly. What is seen through it is reckoned by the server
 * ({@link com.phiro.sabercraft.voyage.Sight}).
 */
public final class Glass implements Seat.Holder, HudElement {
	private static final Glass SELF = new Glass();
	/** How near it brings things. */
	private static final float NEAR = 0.27F;
	private static boolean on;
	private static float up;
	private static float up0;
	private static CameraType before = CameraType.FIRST_PERSON;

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
	}

	@Override
	public void move(LocalPlayer player) {
		player.setDeltaMovement(Vec3.ZERO);
	}

	@Override
	public Seat.@Nullable View view(float partial) {
		return null;
	}

	@Override
	public float fov(float partial) {
		float t = Mth.lerp(partial, up0, up);
		return Mth.lerp(t * t * (3.0F - 2.0F * t), 1.0F, NEAR);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		float t = Mth.lerp(delta.getGameTimeDeltaPartialTick(false), up0, up);

		if (t <= 0.02F || client.player == null || FilmPlayer.running()) {
			return;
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

		if (t < 0.95F || client.level == null) {
			return;
		}

		// Fine lines, and how far away it is.
		int ink = 0x90D8E8E0;
		int x = width / 2;
		int y = height / 2;

		for (int i = -5; i <= 5; i++) {
			if (i != 0) {
				int long2 = i % 5 == 0 ? 4 : 2;
				graphics.fill(x + i * 12, y - long2, x + i * 12 + 1, y + long2 + 1, ink);
			}
		}

		graphics.fill(x, y - 5, x + 1, y - 2, ink);
		graphics.fill(x, y + 3, x + 1, y + 6, ink);
		LocalPlayer player = client.player;
		Vec3 eye = player.getEyePosition(1.0F);
		HitResult hit = client.level.clip(new ClipContext(eye, eye.add(player.getViewVector(1.0F).scale(400.0)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
		String far = hit.getType() == HitResult.Type.MISS ? "---" : Integer.toString((int) Math.round(hit.getLocation().distanceTo(eye)));
		graphics.text(client.font, far + " m", x + 66, y - 4, 0xC0D8E8E0, false);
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
