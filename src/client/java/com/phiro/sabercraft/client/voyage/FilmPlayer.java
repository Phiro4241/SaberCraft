package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.interior.ArrivalFilm;
import com.phiro.sabercraft.client.planet.OsmaraSky;
import com.phiro.sabercraft.client.story.FilmCamera;
import com.phiro.sabercraft.client.story.StoryKeys;
import com.phiro.sabercraft.client.voyage.ui.GameInk;
import com.phiro.sabercraft.client.voyage.ui.HudArt;
import com.phiro.sabercraft.voyage.Film;
import com.phiro.sabercraft.voyage.Films;
import com.phiro.sabercraft.voyage.Point;
import com.phiro.sabercraft.voyage.Script;

/**
 * Phase 34: a film of the second chapter on the client ({@link Film}): the way into black, the wait
 * for the world round the place, the camera along its shots, the words, and out again.
 */
public final class FilmPlayer {
	/** From when on it can be skipped (ticks), and how long the picture comes back after it. */
	private static final int SKIP_AFTER = 20;
	private static final int AFTERGLOW = 12;

	private static @Nullable Film film;
	/** Into black before it (counting down), whether the player stands in their place, whether it runs. */
	private static int dip;
	private static int dipLength = 9;
	/** Right after another film: the picture is black already and stays so. */
	private static boolean dark;
	private static boolean placed;
	private static boolean ready;
	private static boolean running;
	private static int age;
	private static int waited;
	/** A step within the picture: so many ticks still, to there. */
	private static int pace;
	private static double paceX;
	private static double paceZ;
	private static int afterglow;
	private static boolean hudHidden;
	private static boolean skipped;
	/** Whether one press is enough to skip it (the great moments ask once more, or a jump too many ends them). */
	private static boolean skips;
	/** When the first press came that is not enough, and whether the key was let go since. */
	private static int askedAt;
	private static boolean letGo;
	private static final int ASKS = 70;
	private static int lastShot = -1;
	/** The last picture whose people are in their places (the server says so), and how long the one before is held at most until the next one's are (ticks). */
	private static int cut;
	private static int told;
	private static final int HELD = 12;

	private FilmPlayer() {
	}

	static void init() {
		VoyageClient.on("film", tag -> begin(tag.getStringOr("id", ""), tag.getIntOr("dip", 9), tag.getBooleanOr("skips", true)));
		VoyageClient.on("film.placed", tag -> placed = true);
		VoyageClient.on("film.go", tag -> go());
		VoyageClient.on("film.cut", tag -> {
			if (film != null && film.id.equals(tag.getStringOr("id", ""))) {
				told = Math.max(told, tag.getIntOr("shot", 0));
			}
		});
		VoyageClient.on("film.pace", tag -> {
			paceX = tag.getDoubleOr("x", 0.0);
			paceZ = tag.getDoubleOr("z", 0.0);
			pace = tag.getIntOr("ticks", 0);
		});
		VoyageClient.on("film.end", tag -> end());
	}

	private static void begin(String id, int dipTicks, boolean may) {
		Minecraft client = Minecraft.getInstance();
		Film next = Films.get(id);

		if (next == null) {
			SaberCraft.LOGGER.warn("Voyage: no film {}", id);
			return;
		}

		TalkScreen.close();
		VoyageVoices.stop();

		if (film == null) {
			// (The menu has put the HUD away too, and gives it back as it closes: first that.)
			if (client.gui.screen() != null && !(client.gui.screen() instanceof FilmScreen)) {
				client.gui.setScreen(null);
			}

			hudHidden = client.gui.hud.isHidden();
		}

		dark = film != null || afterglow > AFTERGLOW / 2;
		film = next;
		musicNow = null;
		dipLength = dipTicks;
		dip = dipTicks;
		placed = false;
		ready = false;
		running = false;
		skipped = false;
		skips = may;
		askedAt = -ASKS;
		letGo = false;
		age = 0;
		waited = 0;
		lastShot = -1;
		cut = 0;
		told = 0;
		FilmCamera.reset();
		LAST.clear();

		if (!hudHidden && !client.gui.hud.isHidden()) {
			client.gui.hud.toggle();
		}

		client.gui.setScreen(new FilmScreen());
	}

	private static void go() {
		if (film != null) {
			running = true;
			age = 0;
		}
	}

	private static void end() {
		if (film == null) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		VoyageVoices.stop();
		film = null;
		musicNow = null;
		running = false;
		afterglow = AFTERGLOW;
		VoyageCredits.clear();
		OsmaraSky.grey(0.0F);
		FilmCamera.reset();
		LAST.clear();

		if (!hudHidden && client.gui.hud.isHidden()) {
			client.gui.hud.toggle();
		}

		if (client.gui.screen() instanceof FilmScreen) {
			client.gui.setScreen(null);
		}
	}

	static void clear() {
		end();
		afterglow = 0;
	}

	static void tick(Minecraft client) {
		if (afterglow > 0) {
			afterglow--;
		}

		if (film == null || client.isPaused()) {
			return;
		}

		if (client.gui.screen() == null) {
			client.gui.setScreen(new FilmScreen());
		}

		if (placed && film.stands() && client.player != null && !client.player.isPassenger()) {
			// (Held where the picture wants them, also in a boat that is only drawn: nobody sinks out of it.)
			client.player.setDeltaMovement(Vec3.ZERO);

			// A step or two within the picture: on their own feet, so that the legs go with it.
			if (pace > 0 && running) {
				client.player.setDeltaMovement((paceX - client.player.getX()) / pace, 0.0, (paceZ - client.player.getZ()) / pace);
				pace--;
			}
		} else {
			pace = 0;
		}

		if (dip > 0) {
			dip--;
		}

		if (!running) {
			waited++;

			// The world round the place has to be there (and drawn once) before the picture begins.
			if (placed && !ready && (dip <= 0 && there(client) || waited > 240)) {
				ready = true;
				VoyageClient.send("film.ready", film.id);
			}

			return;
		}

		age++;
		// (With the tick, not with the word itself: by then everything that came with it is here.)
		cut = told;

		for (Film.Line line : film.lines()) {
			if (line.from() == age - 1 && !skipped) {
				VoyageVoices.film(line);
			}
		}
	}

	private static boolean there(Minecraft client) {
		if (client.player == null || client.level == null || client.gui.screen() != null && !(client.gui.screen() instanceof FilmScreen)) {
			return false;
		}

		int cx = SectionPos.blockToSectionCoord(client.player.getX());
		int cz = SectionPos.blockToSectionCoord(client.player.getZ());
		int distance = Math.min(6, client.options.getEffectiveRenderDistance() - 1);

		for (int dx = -distance; dx <= distance; dx++) {
			for (int dz = -distance; dz <= distance; dz++) {
				if (client.level.getChunkSource().getChunk(cx + dx, cz + dz, net.minecraft.world.level.chunk.status.ChunkStatus.FULL, false) == null) {
					return false;
				}
			}
		}

		return waited > 14 && (client.levelRenderer.hasRenderedAllSections() || waited > 120);
	}

	/** Whether a film goes on (also the way into it). */
	public static boolean running() {
		return film != null;
	}

	public static @Nullable String name() {
		return film == null ? null : film.id;
	}

	private static float time(float partial) {
		if (!running) {
			return 0.0F;
		}

		float now = Math.min(film.length() - 0.01F, age + partial);

		// (One looked where nobody stood yet for a moment: what the server moves for a new picture comes a moment after the client's clock.)
		if (cut + 1 < film.shots().size()) {
			float next = film.shots().get(cut + 1).from;
			return now >= next && now < next + HELD ? next - 0.01F : now;
		}

		return now;
	}

	public static Film.@Nullable Shot shot(float partial) {
		return film == null || film.shots().isEmpty() ? null : film.shots().get(film.shotAt(time(partial)));
	}

	/** The music the film wants: null: none of its own. */
	public static @Nullable String music() {
		return film == null ? null : musicNow != null ? musicNow : film.music;
	}

	private static @Nullable String musicNow;

	/** The film that runs goes on with that piece ({@code none}: silence); the next one begins with its own again. */
	static void music(String piece) {
		if (film != null) {
			musicNow = piece;
		}
	}

	// --- The camera ----------------------------------------------------------------------------------------

	private static final class Stage implements Point.Stage {
		private final float partial;
		private final Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());

		Stage(float partial) {
			this.partial = partial;
		}

		@Override
		public Vec3 feet(String key) {
			ActorView actor = key.isEmpty() ? null : ActorScene.actor(key);

			if (actor != null) {
				LAST.put(key, new double[] {actor.x, actor.y, actor.z, actor.yaw});
				return new Vec3(actor.x, actor.y, actor.z);
			}

			double[] last = LAST.get(key);

			if (last != null) {
				return new Vec3(last[0], last[1], last[2]);
			}

			return Minecraft.getInstance().player.getPosition(this.partial).subtract(this.corner);
		}

		@Override
		public float yaw(String key) {
			ActorView actor = key.isEmpty() ? null : ActorScene.actor(key);
			double[] last = LAST.get(key);
			return actor != null ? actor.yaw : last != null ? (float) last[3] : Minecraft.getInstance().player.getViewYRot(this.partial);
		}
	}

	/** Where whom the camera follows was seen last in this film: once they are gone it stays there (it used to whip round to the player). */
	private static final Map<String, double[]> LAST = new HashMap<>();

	private static float ease(Film.Ease ease, float u) {
		return switch (ease) {
			case SMOOTH -> u * u * (3.0F - 2.0F * u);
			case EVEN -> u;
			case OUT -> 1.0F - (1.0F - u) * (1.0F - u);
			case IN -> u * u;
		};
	}

	/** The camera now, or null: the game's own. */
	public static ArrivalFilm.@Nullable Shot camera(float partial) {
		if (testFollow != null) {
			// (Beside the player, wherever they go.)
			Vec3 at = Minecraft.getInstance().player.getPosition(partial);
			Vec3 from = at.add(testFollow[0]);
			Vec3 way = at.add(testFollow[1]).subtract(from);
			return new ArrivalFilm.Shot(from, (float) Math.toDegrees(Math.atan2(-way.x, way.z)), (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())));
		}

		if (testCamera != null) {
			return testCamera;
		}

		Film.Shot shot = shot(partial);
		Minecraft client = Minecraft.getInstance();

		if (shot == null || client.player == null || shot.eyes || !running && dip > 0) {
			return null;
		}

		ActorScene.place(partial);
		Stage stage = new Stage(partial);
		Vec3 corner = stage.corner;
		float t = time(partial);
		FilmCamera.Plan plan = at -> {
			float u = ease(shot.ease, Mth.clamp((at - shot.from) / Math.max(1.0F, shot.to - shot.from), 0.0F, 1.0F));
			Vec3 camera = shot.camera.in(stage).lerp(shot.cameraEnd.in(stage), u).add(corner);
			Vec3 look = shot.look.in(stage).lerp(shot.lookEnd.in(stage), u).add(corner);
			return look(camera, look);
		};
		ArrivalFilm.Shot planned = plan.at(t);

		if (shot.fitted) {
			float u = ease(shot.ease, Mth.clamp((t - shot.from) / Math.max(1.0F, shot.to - shot.from), 0.0F, 1.0F));
			Vec3 at = shot.look.in(stage).lerp(shot.lookEnd.in(stage), u).add(corner);
			Vec3 back = planned.position().subtract(at);
			// (Of a view into the distance only the last few blocks before the camera have to be clear.)
			double reach = Math.min(1.0, back.length() * 0.4);
			Vec3 about = back.lengthSqr() < 1.0E-4 ? at : back.length() > 14.0 ? planned.position().subtract(back.normalize().scale(4.0)) : at.add(back.normalize().scale(reach));
			List<AABB> bodies = new ArrayList<>();

			if (!shot.without) {
				bodies.add(client.player.getBoundingBox().move(client.player.getPosition(partial).subtract(client.player.position())));
			}

			for (ActorView actor : ActorScene.actors()) {
				if (actor.def.scale() * actor.def.height() < 3.0F && actor.distance < 30.0) {
					bodies.add(VoyageInput.box(actor).move(corner));
				}
			}

			planned = FilmCamera.settle(film.id + ":" + film.shotAt(t), t, shot.from, shot.to, plan, about, bodies, shot.without ? null : client.player.getEyePosition(partial));
		}

		if (shot.shake > 0.0F) {
			double s = shot.shake;
			planned = new ArrivalFilm.Shot(planned.position().add(Math.sin(t * 1.9) * 0.05 * s, Math.sin(t * 2.7 + 1.0) * 0.05 * s, Math.sin(t * 2.3 + 2.0) * 0.05 * s),
					planned.yaw() + (float) (Math.sin(t * 2.1) * 0.5 * s), planned.pitch() + (float) (Math.sin(t * 2.9 + 0.5) * 0.4 * s));
		}

		return planned;
	}

	static ArrivalFilm.Shot look(Vec3 camera, Vec3 at) {
		Vec3 to = at.subtract(camera);
		return new ArrivalFilm.Shot(camera, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
	}

	/** How much closer or wider the picture is (1: as always). */
	public static float fov(float partial) {
		Film.Shot shot = running ? shot(partial) : null;

		if (shot == null) {
			return 1.0F;
		}

		float u = ease(shot.ease, Mth.clamp((time(partial) - shot.from) / Math.max(1.0F, shot.to - shot.from), 0.0F, 1.0F));
		return Mth.lerp(u, shot.fov, shot.fovEnd);
	}

	/** The lamp on those who are in the picture (0 to 15), none outside of a film. */
	static int light(float partial) {
		Film.Shot shot = running ? shot(partial) : null;
		return shot == null ? 0 : shot.light;
	}

	/** Whether the player is seen from outside now. */
	public static boolean outside(float partial) {
		Film.Shot shot = running ? shot(partial) : null;
		return testCamera != null || testFollow != null || shot != null && !shot.eyes && !shot.black;
	}

	/** Whether the player's own body is left out of the picture. */
	public static boolean withoutPlayer() {
		Film.Shot shot = running ? shot(0.0F) : null;
		return shot != null && shot.without;
	}

	/** Black over the game after a film (0..1), for the HUD. */
	static float afterglow(float partial) {
		return film != null ? 0.0F : Mth.clamp((afterglow - partial) / AFTERGLOW, 0.0F, 1.0F);
	}

	/** For the tests: which shot of a film is seen just now, -1: none. */
	public static int shotForTest() {
		return film == null || !running ? -1 : film.shotAt(time(0.0F));
	}

	/** For the tests: how black a film, or the way into it and out of it, makes the picture (0 to 1). */
	public static float blackForTest() {
		if (film == null) {
			return Mth.clamp(afterglow / (float) AFTERGLOW, 0.0F, 1.0F);
		}

		if (!running || skipped) {
			return skipped || dark ? 1.0F : Mth.clamp(1.0F - (float) dip / dipLength, 0.0F, 1.0F);
		}

		float t = time(0.0F);
		Film.Shot shot = film.shots().get(film.shotAt(t));
		float cover = shot.black ? 1.0F : Math.max(1.0F - t / 8.0F, 1.0F - (film.length() - t) / 8.0F);
		cover = shot.fadeIn > 0 ? Math.max(cover, 1.0F - (t - shot.from) / shot.fadeIn) : cover;
		return Mth.clamp(shot.fadeOut > 0 ? Math.max(cover, 1.0F - (shot.to - t) / shot.fadeOut) : cover, 0.0F, 1.0F);
	}

	public static boolean isScreen(@Nullable Screen screen) {
		return screen instanceof FilmScreen;
	}

	// --- The picture -----------------------------------------------------------------------------------------

	private static final class FilmScreen extends Screen {
		FilmScreen() {
			super(Component.empty());
		}

		@Override
		protected void init() {
			org.lwjgl.glfw.GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().handle(), org.lwjgl.glfw.GLFW.GLFW_CURSOR,
					org.lwjgl.glfw.GLFW.GLFW_CURSOR_HIDDEN);
		}

		@Override
		public void removed() {
			org.lwjgl.glfw.GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().handle(), org.lwjgl.glfw.GLFW.GLFW_CURSOR,
					org.lwjgl.glfw.GLFW.GLFW_CURSOR_NORMAL);
		}

		@Override
		public boolean keyPressed(KeyEvent event) {
			// Only Space and Escape skip; nothing else does anything here.
			if (film != null && running && age >= SKIP_AFTER && !skipped && StoryKeys.skipsFilm(event)) {
				if (skips || letGo && age - askedAt < ASKS) {
					skipped = true;
					VoyageVoices.stop();
					VoyageClient.send("film.skip", film.id);
				} else if (age - askedAt >= ASKS) {
					askedAt = age;
					letGo = false;
				}
			}

			return true;
		}

		@Override
		public boolean keyReleased(KeyEvent event) {
			letGo |= StoryKeys.skipsFilm(event);
			return true;
		}

		@Override
		public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
			return true;
		}

		@Override
		public boolean mouseReleased(MouseButtonEvent event) {
			return true;
		}

		@Override
		public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
			return true;
		}

		@Override
		public boolean shouldCloseOnEsc() {
			return false;
		}

		@Override
		public boolean isPauseScreen() {
			return false;
		}

		@Override
		public boolean isInGameUi() {
			return true;
		}

		@Override
		public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		}

		@Override
		public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
			if (film == null) {
				return;
			}

			int bar = Math.max(18, this.height / 9);

			if (!running || skipped) {
				float in = skipped || dark ? 1.0F : Mth.clamp(1.0F - (dip - a) / dipLength, 0.0F, 1.0F);
				int rise = Math.round(bar * in);
				graphics.fill(0, 0, this.width, this.height, Math.round(in * 255.0F) << 24);
				graphics.fill(0, 0, this.width, rise, 0xFF000000);
				graphics.fill(0, this.height - rise, this.width, this.height, 0xFF000000);
				return;
			}

			float t = time(a);
			Film.Shot shot = film.shots().get(film.shotAt(t));
			OsmaraSky.grey(shot.grey);
			float cover = shot.black ? 1.0F : 0.0F;

			if (shot.fadeIn > 0) {
				cover = Math.max(cover, 1.0F - (t - shot.from) / shot.fadeIn);
			}

			if (shot.fadeOut > 0) {
				cover = Math.max(cover, 1.0F - (shot.to - t) / shot.fadeOut);
			}

			// Every film comes out of black and goes back into it.
			float edge = Math.max(1.0F - t / 8.0F, 1.0F - (film.length() - t) / 8.0F);

			if (cover > 0.0F) {
				graphics.fill(0, 0, this.width, this.height, Math.round(Mth.clamp(cover, 0.0F, 1.0F) * 255.0F) << 24 | (shot.white && !shot.black ? 0xF6F8FA : 0));
			}

			if (edge > 0.0F) {
				graphics.fill(0, 0, this.width, this.height, Math.round(Mth.clamp(edge, 0.0F, 1.0F) * 255.0F) << 24);
			}

			graphics.fill(0, 0, this.width, bar, 0xFF000000);
			graphics.fill(0, this.height - bar, this.width, this.height, 0xFF000000);

			for (Film.Title title : film.titles()) {
				if (t >= title.from() && t < title.to()) {
					float in = Mth.clamp(Math.min(t - title.from(), title.to() - t) / 14.0F, 0.0F, 1.0F);
					VoyageHud.title(graphics, this.font, this.width, this.height, title.key(), title.under(), in);
				}
			}

			VoyageCredits.draw(graphics, this.font, this.width, this.height, a);

			for (Film.Line line : film.lines()) {
				float to = line.to();

				// (Gone when the next one begins: they stand in the same place.)
				for (Film.Line other : film.lines()) {
					to = other.from() > line.from() ? Math.min(to, other.from()) : to;
				}

				if (t >= line.from() && t < to) {
					float in = Mth.clamp(Math.min(t - line.from(), to - t) / 5.0F, 0.0F, 1.0F);
					this.words(graphics, bar, line, in);
				}
			}

			float from = skips ? SKIP_AFTER : askedAt;
			float until = skips ? 130.0F : askedAt + ASKS;

			if (!skipped && t >= from && t < until) {
				int alpha = Math.round(Mth.clamp(Math.min(t - from, until - t) / (skips ? 10.0F : 4.0F), 0.0F, 1.0F) * (skips ? 150.0F : 220.0F));
				Component skip = Component.translatable(skips ? "sabercraft.story.film.skip" : "sabercraft.story.film.skip.again");
				graphics.text(this.font, skip, this.width - this.font.width(skip) - 8, bar / 2 - 4, Math.max(4, alpha) << 24 | 0xB8C0CC);
			}
		}

		private void words(GuiGraphicsExtractor graphics, int bar, Film.Line line, float in) {
			boolean told = line.speaker().isEmpty();
			subtitle(graphics, this.font, this.width, this.height, bar, told ? null : VoyageHud.name(line.speaker()), told ? 0 : VoyageHud.colour(line.speaker(), line.voice() == Script.Voice.RADIO),
					VoyageClient.text(line.key()), line.voice() == Script.Voice.SCENE ? 0xB0B8C4 : 0xECEFF4, in);
		}
	}

	/** What is said in a film, in the lower bar (both chapters' films): who says it, up to three rows. */
	public static void subtitle(GuiGraphicsExtractor graphics, net.minecraft.client.gui.Font font, int width, int height, int bar, @Nullable Component name, int colour, Component words, int tint, float in) {
		int alpha = Math.max(4, Math.round(in * 255.0F));
		List<FormattedCharSequence> rows = font.split(words, Math.max(120, Math.min(420, width - 60)));
		int count = Math.min(3, rows.size());
		int high = (name == null ? 0 : 11) + 10 * count;
		int y = Math.min(height - bar + Math.max(2, (bar - high) / 2), height - 4 - high);

		if (name != null) {
			graphics.centeredText(font, name, width / 2, y, alpha << 24 | colour);
			y += 11;
		}

		for (int i = 0; i < count; i++) {
			graphics.centeredText(font, rows.get(i), width / 2, y + i * 10, alpha << 24 | tint);
		}
	}

	/** Large words over a film's picture, with smaller ones under them (both chapters' films). */
	public static void title(GuiGraphicsExtractor graphics, String title, String under, float in) {
		if (in > 0.02F) {
			GameInk ink = new GameInk(graphics);
			HudArt.title(ink, title, under, in, VoyageClient.age() / 20.0F);
			ink.layer();
		}
	}

	// --- For the tests ------------------------------------------------------------------------------------------

	private static ArrivalFilm.@Nullable Shot testCamera;

	/** A camera of its own for a picture (null: none). */
	public static void cameraForTest(ArrivalFilm.@Nullable Shot shot) {
		testCamera = shot;
		testFollow = null;
	}

	private static Vec3 @Nullable [] testFollow;

	/** For the tests: the camera stays beside the player: from there, looking at that (both relative to the feet). */
	public static void followForTest(Vec3 from, Vec3 to) {
		testFollow = new Vec3[] {from, to};
	}

	public static @Nullable Film filmForTest() {
		return running ? film : null;
	}

	public static boolean skipsForTest() {
		return skips;
	}

	public static int ageForTest() {
		return running ? age : -1;
	}
}
