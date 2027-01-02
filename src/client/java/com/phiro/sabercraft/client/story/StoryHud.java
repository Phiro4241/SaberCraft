package com.phiro.sabercraft.client.story;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.lang.KeyNames;
import com.phiro.sabercraft.client.voyage.fight.FightHud;
import com.phiro.sabercraft.client.voyage.ui.GameInk;
import com.phiro.sabercraft.client.voyage.ui.HudArt;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.Sheet;
import com.phiro.sabercraft.client.voyage.ui.SheetHud;
import com.phiro.sabercraft.mixin.client.HudAccessor;
import com.phiro.sabercraft.network.StoryFiguresPayload;
import com.phiro.sabercraft.network.StoryStatePayload;

/**
 * Phase 19: what the story shows over the game, kept out of the way: the objectives at the top
 * right (the optional ones grey), a small marker towards the current objective, a thin arc round
 * the crosshair towards everyone who is noticing the player (it fills as they grow suspicious,
 * yellow, orange, red) with the stage below it, the alarm (a red, pulsing edge), the disguise,
 * what the crosshair is on ("Use: locker"), comlink lines at the top left with the speaker's face,
 * hints over the hotbar, a download's progress, the mission's title, a droid's scan (people seen
 * through walls), a fade to black (a capture), and the chapter's end.
 */
public final class StoryHud implements HudElement {

	/** Phase 24: the lights failing for a moment (dark dips), the reactor's red at the screen's edges. */
	private static void reactor(GuiGraphicsExtractor graphics, float partial, int width, int height) {
		float dark = StoryClient.flicker(partial);

		if (dark > 0.01F) {
			graphics.fill(0, 0, width, height, Math.round(dark * 255.0F) << 24 | 0x05070A);
		}

		float red = StoryClient.reactorPulse(partial);

		if (red > 0.005F) {
			int edge = Math.max(8, Math.min(width, height) / 7);
			int steps = 6;

			for (int i = 0; i < steps; i++) {
				float k = 1.0F - i / (float) steps;
				int alpha = Math.round(red * k * k * 255.0F);
				int c = alpha << 24 | 0xC81810;
				int inset = i * edge / steps;
				int band = Math.max(1, edge / steps);
				graphics.fill(inset, inset, width - inset, inset + band, c);
				graphics.fill(inset, height - inset - band, width - inset, height - inset, c);
				graphics.fill(inset, inset + band, inset + band, height - inset - band, c);
				graphics.fill(width - inset - band, inset + band, width - inset, height - inset - band, c);
			}
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();

		// Phase 20: a film shows only itself.
		if (client.player == null || client.level == null || StoryCinema.active()) {
			return;
		}

		float partial = delta.getGameTimeDeltaPartialTick(false);
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		StoryStatePayload state = StoryClient.state();
		boolean hidden = client.gui.hud.isHidden();

		if (state != null && state.active()) {
			// Phase 24: the failing reactor: the lights flicker, the alarm's red pulses at the edges.
			reactor(graphics, partial, width, height);
		}

		// Phase 34: drawn with the second chapter's pen (HudArt, FightHud), so that both are of one hand.
		float time = Util.getMillis() % 3_600_000L / 1000.0F;

		if (state != null && state.active() && !hidden) {
			alarm(graphics, state, width, height);
			duel(graphics, client, width, height);
			GameInk ink = new GameInk(graphics);
			HudArt.noGoals();
			scan(ink, client, width, height, time);
			noise(ink, client, width, height);
			objectives(ink, state, time);

			if (ImmersionConfig.get().storyMarker) {
				marker(ink, client, state, width, height, partial, time);
				ink.layer();
				suspicion(graphics, client, partial, width, height);
			}

			checkpoint(ink, client.font, width, time);
			droidTip(ink, client, state, partial, height, time);
			prompt(ink, client, partial);
			progress(ink, client.font, width, height);
			hint(ink, height);
			radio(ink, client, width, height, partial, time);
			ink.layer();
		}

		title(graphics, client.font, partial, width, height, time);
		fade(graphics, client.font, partial, width, height);
		end(graphics, client.font, width, height, time);
	}

	// --- The objectives ----------------------------------------------------------------------------

	/** What is to be done and how things stand, in words (the same for drawing it and for asking how much room it takes), or null: nothing. */
	private record Goals(String title, String goal, List<String> parts, boolean[] done, List<HudArt.State> states) {
	}

	private static @Nullable Goals goals(@Nullable StoryStatePayload state) {
		// (Nor do they shine through the chapter's last card.)
		if (state == null || !state.active() || state.objective().isEmpty() || StoryClient.ended()) {
			return null;
		}

		// Phase 22: after the chapter no mission is shown any more (the last one's goal stood there),
		// only that chapter 1 is complete, quietly, and how to play it again.
		if (StoryClient.has("chapter.done")) {
			return new Goals(say("sabercraft.story.hud.chapter_done"), Component.translatable("sabercraft.story.hud.chapter_done_hint",
					KeyNames.of(com.phiro.sabercraft.client.SaberCraftClient.CUSTOMIZE_KEY)).getString(), List.of(say("sabercraft.story.hud.chapter_done_state")), new boolean[] {true}, List.of());
		}

		List<String> parts = new ArrayList<>();
		boolean[] done = new boolean[state.optional().size()];

		for (StoryStatePayload.Objective opt : state.optional()) {
			done[parts.size()] = opt.done();
			parts.add(say(opt.key()));
		}

		List<HudArt.State> states = new ArrayList<>();

		if (state.disguise() > 0) {
			boolean burned = state.disguise() == 2;
			states.add(new HudArt.State(say(burned ? "sabercraft.story.hud.disguise_burned" : "sabercraft.story.hud.disguise"), burned ? 0xE87060 : 0xB8D8F0, false));
		}

		// Phase 20: after one (ALARM), searching, the ship on alert; calm again, the crew wary.
		if (state.alarm() > 0) {
			String key = state.alarm() >= 3 ? "sabercraft.story.hud.alarm" : state.alarm() == 2 ? "sabercraft.story.hud.search" : "sabercraft.story.hud.alert";
			states.add(new HudArt.State(say(key), state.alarm() >= 3 ? 0xFF5040 : state.alarm() == 2 ? 0xF0A040 : 0xC8A070, state.alarm() >= 2));
		} else if (StoryClient.wary()) {
			states.add(new HudArt.State(say("sabercraft.story.hud.wary"), 0xC8B890, false));
		}

		return new Goals(Component.translatable("sabercraft.story.hud.mission", state.mission() + 1, Component.translatable(state.title())).getString(), say(state.objective()), parts, done, states);
	}

	private static String say(String key) {
		return Component.translatable(key).getString();
	}

	/** What was to be done when it was last drawn (a light goes through it when it is new), and since when. */
	private static String goalShown = "";
	private static long goalSince;

	private static void objectives(Ink ink, StoryStatePayload state, float time) {
		Goals goals = Minecraft.getInstance().gui.screen() != null ? null : goals(state);

		if (goals == null) {
			return;
		}

		int ready = 0;

		for (boolean one : goals.done) {
			ready += one ? 1 : 0;
		}

		String now = state.objective() + "/" + ready;

		if (!now.equals(goalShown)) {
			goalShown = now;
			goalSince = Util.getMillis();
		}

		// (A mission's large words have the picture for themselves.)
		float strong = Math.max(0.0F, 1.0F - 2.0F * titled(0.0F));

		if (strong <= 0.0F) {
			goalSince = Util.getMillis();
			return;
		}

		float fresh = Mth.clamp(1.0F - (Util.getMillis() - goalSince) / 2000.0F, 0.0F, 1.0F);
		ink.push().pale(strong);
		HudArt.goals(ink, top(), goals.title, goals.goal, goals.parts, goals.done, goals.states, fresh, time);
		ink.pop();
	}

	/** Where the topmost things begin: under the boss's strength while that shows. */
	private static float top() {
		return 9.0F + FightHud.foot(bossIn);
	}

	/** How wide the goals at the top right are in a picture of that width, from its right edge (0 when none are shown), so nothing is drawn under them. */
	static int objectivesWidth(@Nullable StoryStatePayload state, int width) {
		float[] box = objectivesBox(state, width);
		return box == null ? 0 : (int) Math.ceil(width - box[0]);
	}

	private static float @Nullable [] objectivesBox(@Nullable StoryStatePayload state, int width) {
		Goals goals = goals(state);
		return goals == null ? null : HudArt.goalsBox(GameInk.measure(width, Minecraft.getInstance().getWindow().getGuiScaledHeight()), top(), goals.title, goals.goal, goals.parts, goals.done, goals.states);
	}

	/**
	 * Phase 28: where the goals end at the bottom (GUI y), 0 when none are shown: the
	 * same height as {@link #objectives} draws them.
	 */
	static int objectivesBottom(@Nullable StoryStatePayload state) {
		float[] box = objectivesBox(state, Minecraft.getInstance().getWindow().getGuiScaledWidth());
		return box == null ? 0 : (int) Math.ceil(box[1]);
	}

	// --- The marker towards the objective ------------------------------------------------------------

	private static void marker(GameInk ink, Minecraft client, StoryStatePayload state, int width, int height, float partial, float time) {
		if (state.target() && client.gui.screen() == null) {
			float titled = StoryClient.title() == null ? -1.0F : titled(partial);
			com.phiro.sabercraft.client.voyage.VoyageHud.lead(ink, client, width, height, partial, time, state.marker().add(0.0, 0.6, 0.0), false, titled);
		}
	}

	// --- Phase 20: what M-31 can do, with a guard near ----------------------------------------------

	/**
	 * While M-31 is along and someone who watches is near (and nobody is after the player), a small
	 * line above the hotbar says what the droid key does; it is no longer shown once the noise was
	 * made a few times.
	 */
	private static void droidTip(Ink ink, Minecraft client, StoryStatePayload state, float partial, int height, float time) {
		var origin = StoryClient.figuresOrigin();

		if (origin == null || client.gui.screen() != null || !state.droids().contains("m31") || state.alarm() >= 3 || StoryClient.noisesMade() >= 3) {
			return;
		}

		Vec3 me = client.player.position();
		boolean near = false;

		for (StoryClient.Pose pose : StoryClient.figures(origin, partial)) {
			StoryFiguresPayload.Fig fig = pose.fig();

			if ((fig.flags() & StoryFiguresPayload.OBSERVER) != 0 && (fig.flags() & StoryFiguresPayload.HOSTILE) == 0 && !"down".equals(fig.pose())
					&& Math.hypot(pose.x() + origin.getX() - me.x, pose.z() + origin.getZ() - me.z) < 12.0 && Math.abs(pose.y() + origin.getY() - me.y) < 3.0) {
				near = true;
				break;
			}
		}

		if (!near) {
			return;
		}

		Component text = Component.translatable("sabercraft.story.hud.droid_tip", KeyNames.of(com.phiro.sabercraft.client.droid.DroidControl.ABILITY_KEY));
		// Over the word beside the bar of one's own strength, which is there while one is hurt.
		HudArt.gain(ink, "look", text.getString(), 0xE8D8A8, height - 52.0F, 1.0F, time);
	}

	// --- Who is noticing ----------------------------------------------------------------------------

	private static void suspicion(GuiGraphicsExtractor graphics, Minecraft client, float partial, int width, int height) {
		var origin = StoryClient.figuresOrigin();

		if (origin == null || client.gui.screen() != null) {
			return;
		}

		int cx = width / 2;
		int cy = height / 2;
		int worst = 0;
		float most = 0.0F;
		float camera = client.gameRenderer.mainCamera().yRot();
		Vec3 me = client.player.position();

		for (StoryClient.Pose pose : StoryClient.figures(origin, partial)) {
			StoryFiguresPayload.Fig fig = pose.fig();

			if ((fig.flags() & StoryFiguresPayload.OBSERVER) == 0 || (fig.flags() & StoryFiguresPayload.HOSTILE) != 0 || fig.suspicion() <= 0
					|| "down".equals(fig.pose())) {
				continue;
			}

			worst = Math.max(worst, Math.max(fig.stage(), 1));
			double dx = pose.x() + origin.getX() - me.x;
			double dz = pose.z() + origin.getZ() - me.z;
			float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
			float rel = Mth.wrapDegrees(yaw - camera);
			FightHud.arc(graphics, cx, cy, 22.0F, rel, 34.0F, fig.suspicion() / 255.0F, FightHud.colour(MIND[Mth.clamp(Math.max(fig.stage(), 1), 1, 3)]), 0x38FFFFFF);
			most = Math.max(most, fig.suspicion() / 255.0F);
		}

		if (worst > 0) {
			Component stage = Component.translatable("sabercraft.story.hud.stage." + worst);
			int colour = FightHud.colour(MIND[worst]);
			int w = client.font.width(stage);
			// The eye that opens the more they have seen, and how it stands. Phase 20: above the crosshair
			// when a hint of several lines reaches up to it (with a large interface they overlapped), or
			// what the use key does now stands there.
			int ex = cx - (w + 18) / 2;
			int ey = cy + 32;

			if (ey + 8 > hintTop(height) || StoryInput.target(client, partial) != null) {
				ey = cy - 34;

				// Phase 21: and beside the crosshair when a long comlink line reaches down to that.
				if (ey < radioBottom(client.font, width) + 6) {
					ex = cx + 30;
					ey = cy;
				}
			}

			FightHud.eye(graphics, ex + 7, ey, Math.max(most, worst / 3.0F), colour);
			graphics.text(client.font, stage, ex + 18, ey - 4, colour);
		}
	}

	/** How far somebody's mind has got by what they have noticed (the stages 1 to 3), for its colour. */
	private static final int[] MIND = {0, 20, 60, 95};

	/**
	 * Phase 23: where a hurt came from: a red arc round the crosshair on that side (ahead, to a
	 * side, behind), fading in a second.
	 */
	private static void hurtFrom(GuiGraphicsExtractor graphics, Minecraft client, float partial, int width, int height) {
		double[] from = StoryClient.hurtFrom();

		if (from == null || client.player == null || from[0] * from[0] + from[1] * from[1] < 1.0E-4) {
			return;
		}

		float yaw = client.player.getViewYRot(partial) * Mth.DEG_TO_RAD;
		double forward = -Mth.sin(yaw) * from[0] + Mth.cos(yaw) * from[1];
		double right = -Mth.cos(yaw) * from[0] - Mth.sin(yaw) * from[1];
		float angle = (float) Math.toDegrees(Math.atan2(right, forward));
		float fade = 1.0F - (float) (from[2] + partial) / 24.0F;
		int alpha = Math.round(Mth.clamp(fade, 0.0F, 1.0F) * 220.0F);

		if (alpha <= 8) {
			return;
		}

		int colour = alpha << 24 | 0xE0281C;

		for (int r = 0; r < 3; r++) {
			FightHud.arc(graphics, width / 2, height / 2, 36.0F + r * 2.0F, angle, 40.0F - r * 6.0F, 1.0F, colour, 0);
		}
	}

	// --- The alarm ------------------------------------------------------------------------------------

	private static void alarm(GuiGraphicsExtractor graphics, StoryStatePayload state, int width, int height) {
		// Phase 20: the edges only while they search or chase (not for the ship on alert).
		if (state.alarm() <= 1) {
			return;
		}

		boolean full = state.alarm() >= 3;
		float pulse = 0.5F + 0.5F * Mth.sin(Util.getMillis() / (full ? 160.0F : 500.0F));
		int alpha = Math.round((full ? 70 : 30) * (0.5F + 0.5F * pulse));
		int edge = alpha << 24 | (full ? 0xD01010 : 0xD06010);
		int depth = height / 6;
		graphics.fillGradient(0, 0, width, depth, edge, 0x00000000);
		graphics.fillGradient(0, height - depth, width, height, 0x00000000, edge);
		// The words (ALARM, searching) are in the objectives' panel.
	}

	// --- Phase 21: the fight ----------------------------------------------------------------------

	/** Phase 23: the one mark on her bar: where the second phase begins (after the blade lock). */
	static final float[] PHASE_MARKS = {0.5F};

	/**
	 * The fight: his strength at the top (with the marks where he changes and where he breaks off),
	 * the Focus over the hotbar, a cold tint while it runs, red edges when hurt, the stun hits.
	 */
	private static void duel(GuiGraphicsExtractor graphics, Minecraft client, int width, int height) {
		float partial = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		// Phase 23: a clash flashes over the view for a moment.
		int flash = StoryClient.flash(partial);

		if (flash != 0) {
			graphics.fill(0, 0, width, height, flash);
		}

		hurtFrom(graphics, client, partial, width, height);
		int hurt = StoryClient.hurtAge();

		if (hurt < 12) {
			int alpha = Math.round((1.0F - hurt / 12.0F) * 120.0F);
			int edge = alpha << 24 | 0xC01008;
			int depth = height / 5;
			graphics.fillGradient(0, 0, width, depth, edge, 0x00000000);
			graphics.fillGradient(0, height - depth, width, height, 0x00000000, edge);
		}

		if (StoryClient.focusOn()) {
			// The Focus: the world goes still and cold at the edges.
			int age = StoryClient.focusAge();
			int alpha = Math.round(Math.min(1.0F, age / 6.0F) * 90.0F);
			int edge = alpha << 24 | 0x3A6CC8;
			int depth = height / 4;
			graphics.fillGradient(0, 0, width, depth, edge, 0x00000000);
			graphics.fillGradient(0, height - depth, width, height, 0x00000000, edge);
			graphics.fill(0, 0, width, height, Math.round(Math.min(1.0F, age / 6.0F) * 28.0F) << 24 | 0x203A70);
		}

		boss(graphics, client, width);

		if (StoryClient.meterShown()) {
			int meter = Mth.clamp(StoryClient.focusMeter(), 0, 100);
			FightHud.focus(graphics, client.font, width / 2 - 98, height - 13, 255, meter / 100.0F, 1, StoryClient.focusOn(), KeyNames.of(StoryClient.FOCUS_KEY));
		}

		if (StoryClient.stuns() > 0 && StoryClient.stunAge() < 200) {
			// The stun hits: small lamps under the crosshair (the last means caught). Phase 27:
			// as many as the difficulty allows (four on Easy, two on Hard).
			GameInk ink = new GameInk(graphics);
			float cx = width / 2.0F;
			float cy = height / 2.0F + (StoryInput.target(client, partial) != null ? -16.0F : 15.0F);
			int marks = StoryClient.stunMax();

			for (int i = 0; i < marks; i++) {
				float x = cx + (i - (marks - 1) / 2.0F) * 10.0F;

				if (i < StoryClient.stuns()) {
					ink.glow(x, cy, 7.0F, Ink.tone(0x5A9CFF, 0.5F));
					ink.diamond(x, cy, 3.2F, Ink.tone(0x9CC6FF, 1.0F));
				} else {
					ink.diamond(x, cy, 3.2F, Ink.tone(Sheet.SALT, 0.6F));
					ink.diamond(x, cy, 2.2F, Ink.tone(0x04141A, 1.0F));
				}
			}

			ink.layer();
		}
	}

	/** Her strength as shown (it runs after the real one), what it was just now, how far it has come in, and who it is. */
	private static float bossHealth = 1.0F;
	private static float bossGhost = 1.0F;
	private static float bossIn;
	private static String bossName = "";
	private static long bossAt;

	/** Phase 34: the strength of the one one fights, at the top in the middle, as the second chapter's bosses have it. */
	private static void boss(GuiGraphicsExtractor graphics, Minecraft client, int width) {
		StoryFiguresPayload.Fig shadow = StoryClient.duelist();
		long now = Util.getMillis();
		float passed = Math.min(4.0F, (now - bossAt) / 50.0F);
		bossAt = now;

		if (shadow != null) {
			float health = shadow.health() / 255.0F;

			if (bossIn <= 0.0F || health > bossGhost + 0.3F) {
				bossHealth = health;
				bossGhost = health;
			}

			bossName = shadow.speaker();
			bossHealth += (health - bossHealth) * Math.min(1.0F, 0.5F * passed);
			bossGhost = health > bossGhost ? health : bossGhost + (health - bossGhost) * Math.min(1.0F, 0.07F * passed);
		}

		bossIn = Mth.clamp(bossIn + (shadow != null ? 0.05F : -0.05F) * passed, 0.0F, 1.0F);

		// Phase 26: no words under her bar any more (her moves were named there): what she is
		// about to do is seen and heard (the wind-ups, the ring spinning up, its whirr).
		if (bossIn > 0.01F && !bossName.isEmpty()) {
			int[] marks = new int[PHASE_MARKS.length];

			for (int i = 0; i < marks.length; i++) {
				marks[i] = Math.round(PHASE_MARKS[i] * 1000.0F);
			}

			FightHud.boss(graphics, client.font, width, Component.translatable("sabercraft.story.name." + bossName), bossIn, bossHealth, bossGhost, marks, 0);
		}
	}

	// --- A droid's scan ----------------------------------------------------------------------------

	private static void scan(Ink ink, Minecraft client, int width, int height, float time) {
		float left = StoryClient.scanLeft();

		if (left <= 0.0F) {
			return;
		}

		float strong = Math.min(1.0F, left * 3.0F);
		float beat = 0.5F + 0.5F * Mth.sin(time * 8.0F);

		for (Vec3 at : StoryClient.scan()) {
			float[] p = project(client, at.add(0.0, 1.0, 0.0), width, height);

			if (p != null) {
				ink.glow(p[0], p[1], 9.0F + 2.0F * beat, Ink.tone(0x60E0FF, 0.35F * strong));
				ink.path(new float[] {p[0], p[1] - 5.0F, p[0] + 5.0F, p[1], p[0], p[1] + 5.0F, p[0] - 5.0F, p[1]}, true, 1.0F, Ink.tone(0x60E0FF, strong));
				ink.diamond(p[0], p[1], 1.6F + 0.8F * beat, Ink.tone(0xB8F2FF, strong));
				ink.line(p[0], p[1] - 14.0F, p[0], p[1] - 6.0F, 0.8F, Ink.tone(0x60E0FF, 0.5F * strong));
			}
		}
	}

	// --- Phase 20: where M-31's noise went, a checkpoint saved ----------------------------------

	/** Rings spreading from where the droid made its noise (amber, like a sound on a scope). */
	private static void noise(Ink ink, Minecraft client, int width, int height) {
		float age = StoryClient.noiseAge();

		if (StoryClient.noise().isEmpty()) {
			return;
		}

		float strong = 1.0F - age;

		for (Vec3 at : StoryClient.noise()) {
			float[] p = project(client, at.add(0.0, 0.3, 0.0), width, height);

			if (p == null) {
				continue;
			}

			for (int ring = 0; ring < 2; ring++) {
				float grow = (age * 2.0F + ring * 0.5F) % 1.0F;
				ink.ring(p[0], p[1], 4.0F + grow * 15.0F, 1.1F, Ink.tone(0xF0B040, strong * (1.0F - grow)));
			}

			ink.glow(p[0], p[1], 7.0F, Ink.tone(0xFFD070, 0.5F * strong));
			ink.diamond(p[0], p[1], 2.2F, Ink.tone(0xFFD070, strong));
		}
	}

	/** "Checkpoint saved" for a moment, small, at the top in the middle. */
	private static void checkpoint(Ink ink, Font font, int width, float time) {
		int age = StoryClient.checkpointAge();

		if (age < 0) {
			return;
		}

		float fade = Math.min(1.0F, Math.min(age / 5.0F, (StoryClient.CHECKPOINT_TICKS - age) / 12.0F));
		if (fade < 0.03F) {
			return;
		}

		Component text = Component.translatable("sabercraft.story.hud.checkpoint");
		int[] box = checkpointBox(font, text, width, radioBottom(font, width), radioRight(width), StoryClient.objectivesLeftEdge(width), StoryClient.topRightReserved());
		int mid = Ink.tone(0x04141A, 0.62F);
		int none = Ink.tone(0x04141A, 0.0F);
		ink.push().pale(fade);
		ink.sweep(box[0] - 18.0F, box[1], box[0], box[3], none, mid);
		ink.fill(box[0], box[1], box[2], box[3], mid);
		ink.sweep(box[2], box[1], box[2] + 18.0F, box[3], mid, none);
		ink.glow(box[0] + 6.0F, box[1] + 6.5F, 9.0F, Ink.tone(Sheet.GOOD, 0.35F + 0.1F * Mth.sin(time * 4.0F)));
		ink.diamond(box[0] + 6.0F, box[1] + 6.5F, 3.0F, Ink.tone(Sheet.GOOD, 1.0F));
		ink.text(text.getString(), box[0] + 14.0F, box[1] + 3.0F, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);
		ink.pop();
	}

	/**
	 * Phase 28: where the "Checkpoint saved" box goes (x0, y0, x1, y1): at the top in the middle, and
	 * below the comlink line's box (top left) and the mission panel (top right) where it would touch
	 * one of them (the comlink line drew over it on narrow screens).
	 */
	public static int[] checkpointBox(Font font, Component text, int width, int radioBottom, int radioRight, int panelLeft, int panelBottom) {
		int w = font.width(text);
		int x = width / 2 - w / 2;
		int y = 22;
		boolean underRadio = radioBottom > 0 && x - 14 < radioRight;
		boolean underPanel = x + w + 5 > panelLeft - 2;

		if (underRadio || underPanel) {
			y = Math.max(underRadio ? radioBottom : 0, underPanel ? panelBottom : 0) + 6;
		}

		return new int[] {x - 14, y - 3, x + w + 5, y + 10};
	}

	/** Phase 28: the right edge of the comlink line's box (when one is shown). */
	public static int radioRight(int width) {
		return 34 + Math.round(Math.min(220.0F, width * 0.40F));
	}

	// --- What the crosshair is on ------------------------------------------------------------------

	private static void prompt(Ink ink, Minecraft client, float partial) {
		// (Nor through the chapter's last card.)
		if (client.gui.screen() != null || StoryClient.ended()) {
			return;
		}

		StoryInput.Target target = StoryInput.target(client, partial);

		if (target == null) {
			return;
		}

		// Phase 31: a takedown while one stands: crouch first (that key is shown then).
		boolean crouch = target.takedown() && !crouching(client);
		Component key = KeyNames.of(crouch ? client.options.keyShift : target.hack() ? com.phiro.sabercraft.client.droid.DroidControl.ABILITY_KEY : client.options.keyUse);
		Component words = crouch ? Component.translatable("sabercraft.story.hud.crouch_first", words(target.label(), "sabercraft.story.point.generic"))
				: target.hack() ? Component.translatable("sabercraft.story.hud.hack", words(target.label(), "sabercraft.story.point.generic"))
				: target.figure() > 0 && !target.takedown() ? Component.translatable("sabercraft.story.hud.talk_to", StoryPortraits.name(target.speaker()))
				: words(target.label(), "sabercraft.story.point.generic");
		HudArt.prompt(ink, key.getString(), words.getString(), false, 0.0F);
	}

	/** Phase 31: whether the player crouches (a takedown needs it). */
	private static boolean crouching(Minecraft client) {
		return client.player != null && (client.player.isShiftKeyDown() || client.player.isCrouching());
	}

	/**
	 * The words under the crosshair: speak to someone, use a thing. Phase 31: overpower someone
	 * (while one stands, it says to crouch first).
	 */
	private static Component promptText(Minecraft client, StoryInput.Target target) {
		Component key = KeyNames.of(client.options.keyUse);

		if (target.takedown()) {
			Component label = words(target.label(), "sabercraft.story.point.generic");
			return crouching(client) ? Component.translatable("sabercraft.story.hud.use", key, label)
					: Component.translatable("sabercraft.story.hud.takedown_crouch", KeyNames.of(client.options.keyShift),
							Component.translatable("sabercraft.story.hud.use", key, label));
		}

		return target.figure() > 0 ? Component.translatable("sabercraft.story.hud.talk", key, StoryPortraits.name(target.speaker()))
				: Component.translatable(target.hack() ? "sabercraft.story.hud.use_hack" : "sabercraft.story.hud.use", key,
						words(target.label(), "sabercraft.story.point.generic"));
	}

	/** Phase 29: the keys already reported as having no words (each once). */
	private static final java.util.Set<String> WORDLESS = new java.util.HashSet<>();
	private static int wordless;

	/**
	 * Phase 29: the words of a key, never the key itself: a key the language has no words for (the
	 * cover and the toolbox of Phase 28 showed "sabercraft.story.point.vent_cover" under the
	 * crosshair) shows the words of {@code fallback} instead, and is logged once.
	 */
	public static Component words(String key, String fallback) {
		if (net.minecraft.locale.Language.getInstance().has(key)) {
			return Component.translatable(key);
		}

		wordless++;

		if (WORDLESS.add(key)) {
			com.phiro.sabercraft.SaberCraft.LOGGER.warn("Story: no words for '{}', shown as '{}'", key, fallback);
		}

		return Component.translatable(fallback);
	}

	/** Phase 29, for tests: how often words were missing (and the fallback shown). */
	public static int wordlessForTest() {
		return wordless;
	}

	/** Phase 29, for tests: the text under the crosshair now, or null. */
	public static @org.jspecify.annotations.Nullable String promptForTest(Minecraft client) {
		StoryInput.Target target = StoryInput.target(client, 1.0F);

		if (target == null || target.figure() > 0 && !target.takedown()) {
			return null;
		}

		return promptText(client, target).getString();
	}

	// --- Lines and hints -----------------------------------------------------------------------------

	/** Phase 21: the bottom edge of the comlink line's box at the top left, or 0 when none is shown. */
	static int radioBottom(Font font, int width) {
		StoryClient.Line line = StoryClient.radio();

		if (line == null || Minecraft.getInstance().gui.screen() instanceof CoverScreen) {
			return 0;
		}

		int age = StoryClient.radioAge();
		float fade = Math.min(1.0F, Math.min(age / 6.0F, (line.ticks() - age) / 10.0F));

		if (Math.round(Mth.clamp(fade, 0.0F, 1.0F) * 255) < 8) {
			return 0;
		}

		if (line.heard() && over(Minecraft.getInstance(), line, width, Minecraft.getInstance().getWindow().getGuiScaledHeight(), 1.0F) != null) {
			return 0;
		}

		Ink ink = GameInk.measure(width, Minecraft.getInstance().getWindow().getGuiScaledHeight());
		return Math.round(top() + 15.0F + ink.split(say(line.key()), Math.min(220.0F, ink.width * 0.40F), Ink.TEXT).size() * 10.0F);
	}

	/** Phase 34: where on the screen the head is of whoever says something in the room, or null: not in the picture, or nobody who stands there. */
	private static float @Nullable [] over(Minecraft client, StoryClient.Line line, int width, int height, float partial) {
		var origin = StoryClient.figuresOrigin();

		if (origin == null || client.player == null) {
			return null;
		}

		float[] best = null;
		double nearest = 18.0;

		for (StoryClient.Pose pose : StoryClient.figures(origin, partial)) {
			if (!pose.fig().speaker().equals(line.who())) {
				continue;
			}

			Vec3 at = new Vec3(pose.x() + origin.getX(), pose.y() + origin.getY() + ("down".equals(pose.fig().pose()) ? 0.9 : 2.2), pose.z() + origin.getZ());
			double far = at.distanceTo(client.player.getEyePosition());
			float[] on = far < nearest ? project(client, at, width, height) : null;

			if (on != null && on[0] > 20.0F && on[0] < width - 20.0F && on[1] > 24.0F && on[1] < height - 70.0F
					&& client.level.clip(new net.minecraft.world.level.ClipContext(client.player.getEyePosition(), at, net.minecraft.world.level.ClipContext.Block.VISUAL,
							net.minecraft.world.level.ClipContext.Fluid.NONE, client.player)).getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
				nearest = far;
				best = on;
			}
		}

		return best;
	}

	private static void radio(Ink ink, Minecraft client, int width, int height, float partial, float time) {
		StoryClient.Line line = StoryClient.radio();

		// Phase 28: not over the cover's screws (the line waits till that screen is closed).
		if (line == null || client.gui.screen() instanceof CoverScreen) {
			return;
		}

		int age = StoryClient.radioAge();
		float fade = Mth.clamp(Math.min(age / 6.0F, (line.ticks() - age) / 10.0F), 0.0F, 1.0F);

		if (fade < 0.03F) {
			return;
		}

		HudArt.hush();
		// Phase 34: said in the room: over the head of whoever says it, where one sees them.
		float[] over = line.heard() ? over(client, line, width, height, partial) : null;

		if (over != null) {
			HudArt.bark(ink, over[0], over[1], ink.split(say(line.key()), 160.0F, Ink.TEXT), fade);
		} else {
			HudArt.radio(ink, StoryPortraits.name(line.who()).getString(), say(line.key()), DialogScreen.nameColour(line.who(), !line.heard()), top(), fade, time, !line.heard());
		}
	}

	/** Phase 20: where the hint's first line is now (or far below the screen without one). */
	private static int hintTop(int height) {
		String key = StoryClient.hint();

		if (key == null) {
			return Integer.MAX_VALUE;
		}

		Ink ink = GameInk.measure(Minecraft.getInstance().getWindow().getGuiScaledWidth(), height);
		return (int) Math.floor(SheetHud.top(ink, say(key)));
	}

	private static void hint(Ink ink, int height) {
		String key = StoryClient.hint();

		if (key == null) {
			return;
		}

		int age = StoryClient.hintAge();
		float fade = Mth.clamp(Math.min(age / 4.0F, (StoryClient.HINT_TICKS - age) / 12.0F), 0.0F, 1.0F);

		if (fade > 0.03F) {
			HudArt.low(ink, com.phiro.sabercraft.client.voyage.fight.KeyWords.fill(Component.translatable(key)).getString(), fade, 0.0F);
		}
	}

	/**
	 * Phase 30: where a box centred on the screen, {@code boxHeight} tall, goes: the first of
	 * {@code tops} (its top edge, GUI y; at least one) at which it is on the screen and clear of the
	 * crosshair, of what the crosshair is on and the stun marks there (while either shows), of a
	 * hint over the hotbar and everything under it (while one shows), of the line over the hotbar
	 * (a room's name, a message; while it shows) and of a mission's title card (while one shows).
	 * When none is clear, the first that is clear of all but the line over the hotbar (it goes after
	 * 3 s), else of all but the title card (it fades after a few seconds; the hint and the prompt
	 * stay), else the first of {@code tops}. The progress bar (a download, a hack, the maintenance
	 * door's release) and the maintenance lift's panel go by it.
	 */
	public static int clearTop(Font font, int width, int height, int boxHeight, int... tops) {
		return clearTop(font, width, height, boxHeight, 0, 0, tops);
	}

	/** Phase 30: {@link #clearTop}, also clear of the box from {@code avoidTop} to {@code avoidBottom} (GUI y; none when both are 0). */
	private static int clearTop(Font font, int width, int height, int boxHeight, int avoidTop, int avoidBottom, int... tops) {
		Minecraft client = Minecraft.getInstance();
		boolean prompt = client.gui.screen() == null && StoryInput.target(client, 1.0F) != null || StoryClient.stuns() > 0 && StoryClient.stunAge() < 200;
		int hint = hintTop(height);
		boolean line = ((HudAccessor) client.gui.hud).sabercraft$overlayMessageTime() > 0;
		// (Its words from 72 over the screen's bottom; 2 more with the text background Minecraft draws behind them only when set so.)
		int lineTop = height - 72 - (client.options.getBackgroundColor(0.0F) != 0 ? 2 : 0);
		String title = StoryClient.title();
		int card = title != null ? titleTop(font, title, width, height) : 0;

		// (First clear of everything; then of all but the line over the hotbar; then of all but the title card.)
		for (int pass = 0; pass < 3; pass++) {
			boolean byLine = pass != 1;
			boolean byTitle = pass != 2;

			for (int top : tops) {
				int bottom = top + boxHeight;
				boolean clear = top >= 0 && bottom <= height
						// The crosshair.
						&& (bottom <= height / 2 - 8 || top >= height / 2 + 8)
						// What the crosshair is on (the key and its words) and the stun marks.
						&& (!prompt || bottom <= height / 2 + 12 || top >= height / 2 + 30)
						// A hint over the hotbar: its box (and a little room over it) and what is under it.
						&& bottom <= hint - 2
						// The line over the hotbar (Minecraft's: a room's name, a message).
						&& (!byLine || !line || bottom <= lineTop)
						// A mission's title card: its small line, its big words and the line under them.
						&& (!byTitle || title == null || bottom <= card || top >= card + TITLE_HIGH)
						// Another box (the maintenance lift's panel).
						&& (avoidTop == avoidBottom || bottom <= avoidTop || top >= avoidBottom);

				if (clear) {
					return top;
				}
			}
		}

		return tops[0];
	}

	/** Phase 30: the maintenance lift's panel as last drawn (GUI y), until the progress bar has kept clear of it once; both 0: none. */
	private static int liftTop;
	private static int liftBottom;
	private static int progressFrames;

	/** Phase 30: the maintenance lift's panel is drawn there this frame (GUI y): the progress bar keeps clear of it. */
	public static void liftPanel(int top, int bottom) {
		liftTop = top;
		liftBottom = bottom;
	}

	/** Phase 30, for the tests: how many frames the progress bar was drawn (all, and while a mission's title card showed). */
	public static int[] progressFramesForTest() {
		return new int[] {progressFrames, progressUnderTitle};
	}

	private static int progressUnderTitle;

	/** Phase 30: the top of the progress bar's box ({@link #PROGRESS_BOX} high, GUI y), clear of the maintenance lift's panel from {@code avoidTop} to {@code avoidBottom} (both 0: none). */
	public static int progressTop(Font font, int width, int height, int avoidTop, int avoidBottom) {
		// Phase 30: its box where it always was, under the crosshair, when nothing else is there;
		// else above the crosshair; else right over the hint, while nothing shows under the
		// crosshair (on a small screen with a title and a hint at once). See clearTop.
		int box = PROGRESS_BOX;
		// (Phase 30: clear of the maintenance lift's panel too, while it shows; else just under it.)
		int[] tops = avoidBottom > avoidTop ? new int[] {height / 2 + 27, height / 2 - 10 - box, hintTop(height) - 2 - box, avoidBottom + 2}
				: new int[] {height / 2 + 27, height / 2 - 10 - box, hintTop(height) - 2 - box};
		return clearTop(font, width, height, box, avoidTop, avoidBottom, tops);
	}

	/** Phase 30: how high the progress bar's box is (its words and bar, 3 over them and 4 under). */
	public static final int PROGRESS_BOX = 21;

	private static void progress(Ink ink, Font font, int width, int height) {
		String key = StoryClient.progressKey();
		int avoidTop = liftTop;
		int avoidBottom = liftBottom;
		liftTop = 0;
		liftBottom = 0;

		// Phase 30: shown under a mission's title card too (the maintenance door's release, clicked
		// within the 5.5 s of Mission 5's title, ran unseen under it). Phase 20 kept it away from the
		// title only for the download's finished copy that stood under Mission 5's title: a bar from
		// before is over now when a title comes (StoryClient).
		if (key == null) {
			return;
		}

		int value = Mth.clamp(StoryClient.progressValue(), 0, 100);
		Component text = Component.translatable(key, value);
		int w = Math.max(140, font.width(text));
		int x = width / 2 - w / 2;
		int y = progressTop(font, width, height, avoidTop, avoidBottom) + 3;
		progressFrames++;

		if (StoryClient.title() != null) {
			progressUnderTitle++;
		}

		int mid = Ink.tone(0x04141A, 0.66F);
		int none = Ink.tone(0x04141A, 0.0F);
		ink.sweep(x - 24.0F, y - 3.0F, x - 4.0F, y + 18.0F, none, mid);
		ink.fill(x - 4.0F, y - 3.0F, x + w + 4.0F, y + 18.0F, mid);
		ink.sweep(x + w + 4.0F, y - 3.0F, x + w + 24.0F, y + 18.0F, mid, none);
		ink.middle(text.getString(), width / 2.0F, y, Ink.tone(Sheet.WORDS, 1.0F), Ink.TEXT);
		float end = x + w * value / 100.0F;
		ink.fill(x, y + 12.0F, x + w, y + 13.5F, Ink.tone(Sheet.SALT, 0.28F));
		ink.fill(x, y + 12.0F, end, y + 13.5F, Ink.tone(Sheet.LAMP, 0.95F));
		ink.glow(end, y + 12.7F, 7.0F, Ink.tone(Sheet.LAMP, 0.6F));
		ink.diamond(end, y + 12.7F, 2.2F, Ink.tone(0xFFE6B8, 1.0F));
	}

	// --- Title, fade, end ----------------------------------------------------------------------------

	/** How much of a mission's large words shows (0: none). */
	private static float titled(float partial) {
		if (StoryClient.title() == null) {
			return 0.0F;
		}

		float age = StoryClient.titleAge() + partial;
		return Mth.clamp(Math.min(age / 12.0F, (StoryClient.TITLE_TICKS - age) / 20.0F), 0.0F, 1.0F);
	}

	private static void title(GuiGraphicsExtractor graphics, Font font, float partial, int width, int height, float time) {
		String key = StoryClient.title();
		float in = titled(partial);

		if (key == null || in < 0.03F) {
			return;
		}

		StoryStatePayload state = StoryClient.state();
		GameInk ink = new GameInk(graphics);
		// (Lower where a long comlink line reaches down to it.)
		ink.push().move(0.0F, titleTop(font, key, width, height) + 4.0F - Math.round(height * 0.24F));
		HudArt.title(ink, say(key), Component.translatable("sabercraft.story.hud.chapter_mission", state != null ? state.mission() + 1 : 1).getString(), in, time);
		ink.pop();
		ink.layer();
	}

	/** How high a mission's title card is: its big words, the line under them, the small one. */
	private static final int TITLE_HIGH = 48;

	/** Phase 30: where a mission's title card begins (GUI y); it reaches {@link #TITLE_HIGH} further down (see title). */
	private static int titleTop(Font font, String key, int width, int height) {
		// (The goals at the top right are not shown while it is; a comlink line may be.)
		return Math.max(Math.round(height * 0.24F) - 4, radioBottom(font, width) + 4);
	}

	private static void fade(GuiGraphicsExtractor graphics, Font font, float partial, int width, int height) {
		float dark = StoryClient.fade(partial);

		if (dark <= 0.0F) {
			return;
		}

		graphics.fill(0, 0, width, height, Math.round(dark * 255) << 24);
		String key = StoryClient.fadeText();

		if (!key.isEmpty() && dark > 0.6F) {
			GameInk ink = new GameInk(graphics);
			com.phiro.sabercraft.client.voyage.ui.StoryCard.line(ink, say(key), (dark - 0.6F) / 0.4F);
			ink.layer();
		}
	}

	private static void end(GuiGraphicsExtractor graphics, Font font, int width, int height, float time) {
		if (!StoryClient.ended()) {
			return;
		}

		int age = StoryClient.endAge();

		if (age > END_TICKS) {
			StoryClient.dismissEnd();
			return;
		}

		float fade = Mth.clamp(Math.min(age / 30.0F, (END_TICKS - age) / 40.0F), 0.0F, 1.0F);
		int alpha = Math.round(fade * 255);
		graphics.fill(0, 0, width, height, Math.round(fade * 200) << 24);
		GameInk ink = new GameInk(graphics);
		int y = Math.round(HudArt.title(ink, say("sabercraft.story.hud.end_title"), Component.translatable("sabercraft.story.end",
				KeyNames.of(com.phiro.sabercraft.client.SaberCraftClient.CUSTOMIZE_KEY)).getString(), fade, time)) + 6;
		ink.layer();

		// Phase 32: who made it, a small credit in the mission cards' style (their gold, a gold rule
		// over it), in wide capitals, coming in a little after the text and fading out with it.
		float credit = Mth.clamp(Math.min((age - CREDIT_FROM) / 30.0F, (END_TICKS - age) / 40.0F), 0.0F, 1.0F);

		if (age < CREDIT_FROM) {
			creditAge = -1;
		}

		if (credit > 0.0F) {
			String text = Component.translatable("sabercraft.story.hud.end_credit").getString().toUpperCase(java.util.Locale.ROOT);
			int track = 2;
			int wide = 0;

			for (int i = 0; i < text.length(); i++) {
				wide += font.width(String.valueOf(text.charAt(i))) + (i < text.length() - 1 ? track : 0);
			}

			int a = Math.round(credit * 255);
			int top = y + 14;
			int rule = Math.round((wide / 2.0F + 6) * credit);
			graphics.fill(width / 2 - rule, top - 5, width / 2 + rule, top - 4, a / 2 << 24 | CREDIT_COLOUR);
			graphics.pose().pushMatrix();
			graphics.pose().translate(width / 2.0F, top);
			int x = -wide / 2;

			for (int i = 0; i < text.length(); i++) {
				String letter = String.valueOf(text.charAt(i));
				graphics.text(font, letter, x, 0, a << 24 | CREDIT_COLOUR);
				x += font.width(letter) + track;
			}

			graphics.pose().popMatrix();
			creditShown = true;

			if (creditAge < 0) {
				creditAge = age;
			}
		}
	}

	/**
	 * Phase 32: how long the chapter's end shows (ticks; it was 360: a little shorter, still time
	 * to read it), from when the credit comes in, and its colour (the mission cards' gold).
	 */
	static final int END_TICKS = 300;
	static final int CREDIT_FROM = 60;
	static final int CREDIT_COLOUR = 0xE8C46A;
	private static boolean creditShown;
	private static int creditAge = -1;

	/** Phase 32, for the tests: at which age of the chapter's end its credit was first drawn (-1: not yet). */
	public static int creditAgeForTest() {
		return creditAge;
	}

	/** Phase 32, for the tests: how long the chapter's end shows (ticks), and whether its credit has been drawn. */
	public static int endTicksForTest() {
		return END_TICKS;
	}

	public static boolean creditShownForTest() {
		return creditShown;
	}

	// --- Helpers -------------------------------------------------------------------------------------

	/** Where a point in the world is on the screen (GUI pixels), or {@code null} behind the camera. */
	static float @Nullable [] project(Minecraft client, Vec3 world, int width, int height) {
		var camera = client.gameRenderer.mainCamera();
		Matrix4f matrix = camera.getViewRotationProjectionMatrix(new Matrix4f());
		Vec3 rel = world.subtract(camera.position());
		Vector4f clip = matrix.transform(new Vector4f((float) rel.x, (float) rel.y, (float) rel.z, 1.0F));

		if (clip.w <= 0.05F) {
			return null;
		}

		return new float[] {(clip.x / clip.w + 1.0F) / 2.0F * width, (1.0F - clip.y / clip.w) / 2.0F * height};
	}
}
