package com.phiro.sabercraft.client.story;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.voyage.TalkScreen;
import com.phiro.sabercraft.client.voyage.VoyageHud;
import com.phiro.sabercraft.client.voyage.ui.GameInk;
import com.phiro.sabercraft.client.voyage.ui.HudArt;
import com.phiro.sabercraft.client.voyage.ui.Ink;
import com.phiro.sabercraft.client.voyage.ui.Sheet;
import com.phiro.sabercraft.network.StoryActionPayload;
import com.phiro.sabercraft.network.StoryDialogPayload;

/**
 * Phase 19: a story dialog. Low in the picture stand the name of who speaks and their words, which
 * appear letter by letter (as fast as the menu says, or at once), with a soft sound. Below come the
 * answers, to click or to choose with 1 to 4 (or the arrow keys and Enter). A line without answers
 * goes on with Space, Enter, a click or Escape; a first press only shows the whole line. The game
 * goes on behind it (nobody watches the player while they talk, though).
 *
 * <p>Phase 34: drawn as the second chapter's conversations ({@link HudArt#talk}): no panel with a small
 * face any more, the view turns to whoever speaks instead and closes in on them.
 *
 * <p>Phase 31: the arrow keys left and right page through the lines of this box: left shows the
 * line before (to read it again, with the answer chosen there), right the next one; at the
 * current line right goes on as Space does. Reading again never answers and never moves the
 * story on; Space, Escape or a click go back to the current line.
 *
 * <p>The server leads: it sends each line and closes the dialog; this only shows the line and
 * sends the choice back.
 */
public final class DialogScreen extends Screen {
	/** Letters per tick at the settings normal (1) and slow (2); 0 shows a line at once. */
	private static final float[] RATE = {Float.MAX_VALUE, 2.25F, 1.25F};

	private StoryDialogPayload line;
	/** The words of the line (in the SaberCraft language), how far they are shown, a pause after a sentence. */
	private String words = "";
	/** The language the words were made in (made again when the SaberCraft language changes). */
	private net.minecraft.locale.@org.jspecify.annotations.Nullable Language madeIn;
	private float shown;
	private int pause;
	private int lastBlip;
	/** The answer the keys point at, and whether the choice was sent (waiting for the next line). */
	private int selected;
	private boolean sent;
	private int sentAge;
	private int age;
	private int begunAt;
	/** Phase 31: the line of this box read again (its place in {@link StoryClient#seen}), -1: the current one. */
	private int view = -1;
	/** Where the answers are on screen (for the mouse). */
	private final List<int[]> answerBoxes = new ArrayList<>();
	/** Phase 34: when the line stood there whole (ticks of this screen), how much each answer glows, when that and the view were seen to last. */
	private int wholeAt;
	private float[] lit = new float[0];
	private long drawn;
	private long looked = Util.getMillis();
	/** Who the player talks with (a figure's id): looked at while the player speaks, too. */
	private int with;
	/** So long the answers stand there before a click takes one (ticks): a second click meant for the line before is none for them. */
	private static final int LOOK = 5;
	/** Whether a key is down (it says so again and again as long as it is: that is no new press). */
	private boolean holding;
	private static int shownLines;

	private DialogScreen(StoryDialogPayload line) {
		super(Component.empty());
		this.line = line;
		this.start();
	}

	/** Shows a line: in the open dialog, or opens it. */
	static void open(Minecraft client, StoryDialogPayload payload) {
		shownLines++;

		if (client.gui.screen() instanceof DialogScreen screen) {
			screen.line = payload;
			screen.start();
			return;
		}

		client.gui.setScreen(new DialogScreen(payload));
	}

	private void start() {
		this.words = Component.translatable(this.line.text()).getString();
		this.madeIn = net.minecraft.locale.Language.getInstance();
		int speed = Mth.clamp(ImmersionConfig.get().storyTextSpeed, 0, 2);
		this.shown = speed == 0 ? this.words.length() : 0.0F;
		this.pause = 0;
		this.lastBlip = 0;
		this.selected = 0;
		this.sent = false;
		this.sentAge = 0;
		this.view = -1;
		this.begunAt = this.age;
		this.wholeAt = this.age;
	}

	/** Phase 31: where the current line is among the box's lines (their number when it is not among them). */
	private int live() {
		List<StoryClient.Seen> seen = StoryClient.seen();
		return !seen.isEmpty() && seen.getLast().line().line().equals(this.line.line()) ? seen.size() - 1 : seen.size();
	}

	/** Phase 31: the line read again now, or null at the current line. */
	private StoryClient.@org.jspecify.annotations.Nullable Seen viewed() {
		List<StoryClient.Seen> seen = StoryClient.seen();
		return this.view >= 0 && this.view < seen.size() && this.view < this.live() ? seen.get(this.view) : null;
	}

	/** Phase 27/31: gives up waiting for the server: the box and its lines are gone. */
	private void giveUp() {
		StoryClient.forgetSeen();
		this.onClose();
	}

	/** Phase 34: the line has begun only just now, or its words still come: whoever says it speaks. */
	boolean says() {
		return this.typing() || this.age - this.begunAt < 24 + this.words.length() * 0.45F;
	}

	/** Phase 34: which line stands there, and whether it stands there whole. */
	int stands() {
		return shownLines * 2 + (this.typing() ? 0 : 1);
	}

	private boolean typing() {
		return this.shown < this.words.length();
	}

	@Override
	public void tick() {
		this.age++;

		if (this.typing()) {
			this.wholeAt = this.age;
		}

		if (this.madeIn != net.minecraft.locale.Language.getInstance()) {
			// The language changed (the menu, or Minecraft's): the same line in the new words.
			boolean whole = !this.typing();
			this.words = Component.translatable(this.line.text()).getString();
			this.madeIn = net.minecraft.locale.Language.getInstance();
			this.shown = whole ? this.words.length() : Math.min(this.shown, this.words.length());
		}

		if (this.sent) {
			this.sentAge++;

			// Phase 27: the server always answers now; should a reply be lost, the screen closes by
			// itself after two seconds instead of holding the player (it used to wait for Escape).
			if (this.sentAge > 40) {
				this.giveUp();
				return;
			}
		}

		if (!this.typing() || this.view >= 0) {
			return;
		}

		if (this.pause > 0) {
			this.pause--;
			return;
		}

		int before = (int) this.shown;
		this.shown = Math.min(this.words.length(), this.shown + RATE[Mth.clamp(ImmersionConfig.get().storyTextSpeed, 0, 2)]);
		int now = (int) this.shown;

		// A short rest after a sentence, a shorter one after a comma.
		for (int i = before; i < now && i < this.words.length(); i++) {
			char c = this.words.charAt(i);

			if ((c == '.' || c == '!' || c == '?' || c == '…') && i + 1 < this.words.length() && this.words.charAt(i + 1) == ' ') {
				this.shown = i + 1;
				this.pause = 5;
				break;
			}

			if ((c == ',' || c == ';' || c == '–' || c == '—') && i + 1 < this.words.length()) {
				this.shown = i + 1;
				this.pause = 2;
				break;
			}
		}

		// A soft sound every few letters.
		if ((int) this.shown - this.lastBlip >= 3 && this.minecraft != null) {
			this.lastBlip = (int) this.shown;
			StoryClient.sound(this.minecraft, "story.blip", this.line.radio() ? 0.10F : 0.14F, this.pitch(), null);
		}
	}

	/** Each voice its own: droids high, the masked one low. */
	private float pitch() {
		float pitch = switch (this.line.speaker()) {
			case "m31" -> 1.8F;
			case "r2v7", "terminal" -> 1.5F;
			case "shadow" -> 0.6F;
			case "rorrak" -> 0.7F;
			case "trooper", "guard", "pilot_a", "pilot_b", "vorr" -> 0.85F;
			case "mira", "kestrel", "ilyra" -> 1.15F;
			default -> 1.0F;
		};
		return pitch * (0.97F + (this.lastBlip * 7 % 5) * 0.015F);
	}

	// --- Input ---------------------------------------------------------------------------------------

	@Override
	public boolean keyReleased(KeyEvent event) {
		this.holding = false;
		return super.keyReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		boolean held = this.holding;
		this.holding = true;

		if (this.sent) {
			// The server has not answered: Escape lets one out after a while.
			if (event.isEscape() && this.sentAge > 40) {
				this.giveUp();
			}

			return true;
		}

		// Phase 31: reading an earlier line again: left and right page, Space/Escape/Enter go back
		// to the current line; nothing is answered from here.
		if (this.viewed() != null) {
			if (event.isLeft()) {
				this.view = Math.max(0, this.view - 1);
			} else if (event.isRight()) {
				this.view = this.view + 1 >= this.live() ? -1 : this.view + 1;
			} else if (event.isSelection() || event.isEscape()) {
				this.view = -1;
			}

			return true;
		}

		this.view = -1;

		if (event.isLeft()) {
			// Phase 31: the line before (the current one shown whole first, so nothing is missed).
			int live = this.live();

			if (live > 0) {
				this.shown = this.words.length();
				this.view = live - 1;
			}

			return true;
		}

		List<String> answers = this.line.answers();

		if (this.typing() && (event.isSelection() || event.isEscape() || event.getDigit() >= 1 || event.isRight())) {
			this.shown = this.words.length();
			return true;
		}

		if (answers.isEmpty()) {
			// Phase 31: right goes on as Space does.
			if (event.isSelection() || event.isEscape() || event.isRight()) {
				this.choose(-1);
			}

			return true;
		}

		int digit = event.getDigit();

		if (digit >= 1 && digit <= answers.size()) {
			if (!held) {
				this.choose(digit - 1);
			}
		} else if (event.isUp()) {
			this.selected = (this.selected + answers.size() - 1) % answers.size();
		} else if (event.isDown() || event.isCycleFocus()) {
			this.selected = (this.selected + 1) % answers.size();
		} else if (event.isConfirmation() && !held) {
			this.choose(this.selected);
		}

		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.sent || event.button() != 0) {
			return true;
		}

		if (this.viewed() != null) {
			// Phase 31: a click while reading an earlier line goes back to the current one.
			this.view = -1;
			return true;
		}

		if (this.typing()) {
			this.shown = this.words.length();
			return true;
		}

		if (this.line.answers().isEmpty()) {
			this.choose(-1);
			return true;
		}

		for (int i = 0; i < this.answerBoxes.size() && !doubleClick && this.age - this.wholeAt >= LOOK; i++) {
			int[] box = this.answerBoxes.get(i);

			if (event.x() >= box[0] && event.x() < box[2] && event.y() >= box[1] && event.y() < box[3]) {
				this.choose(i);
				return true;
			}
		}

		return true;
	}

	@Override
	public void mouseMoved(double x, double y) {
		if (this.viewed() != null) {
			return;
		}

		for (int i = 0; i < this.answerBoxes.size(); i++) {
			int[] box = this.answerBoxes.get(i);

			if (x >= box[0] && x < box[2] && y >= box[1] && y < box[3]) {
				this.selected = i;
			}
		}
	}

	private void choose(int answer) {
		if (StoryClient.send(StoryActionPayload.ANSWER, "", answer)) {
			StoryClient.chose(answer);
			this.sent = true;
			this.sentAge = 0;

			if (this.minecraft != null && answer >= 0) {
				StoryClient.sound(this.minecraft, "story.blip", 0.25F, 1.35F, null);
			}
		} else {
			this.onClose();
		}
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

	// --- Drawing -------------------------------------------------------------------------------------

	/** Whether this screen put the HUD away (the bar, the hand, the crosshair). */
	private static boolean hid;

	@Override
	protected void init() {
		Minecraft client = Minecraft.getInstance();

		if (!client.gui.hud.isHidden()) {
			client.gui.hud.toggle();
			hid = true;
		}
	}

	@Override
	public void removed() {
		Minecraft client = Minecraft.getInstance();

		if (hid && client.gui.hud.isHidden()) {
			client.gui.hud.toggle();
		}

		hid = false;
	}

	/** Phase 34: whether a talk of the story is open with somebody one stands before (the picture closes in on them). */
	public static boolean faces(Minecraft client) {
		return client.gui.screen() instanceof DialogScreen screen && !screen.line.radio();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		// No blur: the ship stays in sight.
		this.view(a);
	}

	/** Phase 34: each frame the view turns gently to whoever speaks (or who listens, while the player does). */
	private void view(float partial) {
		Minecraft client = Minecraft.getInstance();
		long now = Util.getMillis();
		float passed = Math.min(4.0F, (now - this.looked) / 50.0F);
		this.looked = now;

		if (client.player == null || StoryCinema.active()) {
			return;
		}

		BlockPos origin = StoryClient.figuresOrigin();

		if (origin == null || this.line.radio()) {
			TalkScreen.faceless();
			return;
		}

		Vec3 corner = Vec3.atLowerCornerOf(origin);
		StoryClient.Pose to = null;
		double nearest = 7.0;
		boolean self = "funke".equals(this.line.speaker());
		List<AABB> others = new ArrayList<>();

		for (StoryClient.Pose pose : StoryClient.figures(origin, partial)) {
			double far = corner.add(pose.x(), pose.y(), pose.z()).distanceTo(client.player.position());
			others.add(new AABB(pose.x() - 0.55, pose.y(), pose.z() - 0.55, pose.x() + 0.55, pose.y() + 2.1, pose.z() + 0.55).move(corner));

			if (far < nearest && (self ? pose.fig().id() == this.with : pose.fig().speaker().equals(this.line.speaker()))) {
				nearest = far;
				to = pose;
			}
		}

		if (to == null) {
			TalkScreen.faceless();
			return;
		}

		this.with = to.fig().id();
		Vec3 feet = corner.add(to.x(), to.y(), to.z());
		others.removeIf(box -> box.contains(feet.add(0.0, 0.5, 0.0)));
		float high = switch (to.fig().kind()) {
			case "droid_mouse" -> 0.25F;
			case "droid_r2" -> 0.9F;
			default -> com.phiro.sabercraft.interior.Crew.SIT.equals(to.fig().pose()) ? 1.25F : 1.62F;
		};
		TalkScreen.face(client, feet.add(0.0, high, 0.0), "shadow".equals(this.line.speaker()) ? 0.8F : 0.0F, others, passed);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		// Phase 31: an earlier line read again is drawn whole, with the answer chosen there.
		StoryClient.Seen viewed = this.viewed();
		StoryDialogPayload line = viewed != null ? viewed.line() : this.line;
		String allWords = viewed != null ? Component.translatable(line.text()).getString() : this.words;
		int live = this.live();
		boolean whole = viewed != null || !this.typing() && !this.sent;
		Component name = StoryPortraits.name(line.speaker());

		if (line.radio()) {
			name = Component.translatable("sabercraft.story.dialog.comlink", name);
		}

		List<HudArt.Offer> offers = new ArrayList<>();

		for (int i = 0; i < line.answers().size(); i++) {
			offers.add(new HudArt.Offer(Component.translatable(line.answers().get(i)).getString(), viewed != null && i != viewed.chosen()));
		}

		long now = Util.getMillis();
		float passed = Math.min(4.0F, (now - this.drawn) / 50.0F);
		this.drawn = now;

		if (this.lit.length != offers.size()) {
			this.lit = new float[offers.size()];
		}

		for (int i = 0; i < this.lit.length; i++) {
			boolean on = viewed != null ? i == viewed.chosen() : i == this.selected;
			this.lit[i] += ((on ? 1.0F : 0.0F) - this.lit[i]) * Math.min(1.0F, passed * 0.45F);
		}

		// (Dark at the edges before somebody who threatens.)
		int dark = Math.round(116.0F * TalkScreen.tense(a)) << 24;

		if (dark != 0) {
			graphics.fillGradient(0, 0, this.width, this.height / 3, dark, 0);
			graphics.fillGradient(0, this.height / 2, this.width, this.height, 0, dark);
		}

		float since = viewed != null ? offers.isEmpty() ? -1.0F : 100.0F : whole ? this.age - this.wholeAt + a : -1.0F;
		float in = Mth.clamp((this.age + a) / 6.0F, 0.0F, 1.0F);
		GameInk ink = new GameInk(graphics);
		List<float[]> at = HudArt.talk(ink, new HudArt.Talk(name.getString(), nameColour(line.speaker(), line.radio()), line.radio(), false, allWords,
				viewed != null ? allWords.length() : (int) this.shown, offers, this.lit, since, in), (this.age + a) / 20.0F);
		this.answerBoxes.clear();

		if (viewed == null) {
			at.forEach(box -> this.answerBoxes.add(new int[] {Math.round(box[0]), Math.round(box[1]), Math.round(box[2]), Math.round(box[3])}));
		}

		// Phase 31: which earlier line this is and how to get back; or that there are earlier ones to read again.
		Component how = viewed != null ? Component.translatable("sabercraft.story.dialog.history", this.view + 1, live + 1)
				: whole && live > 0 ? Component.translatable("sabercraft.story.dialog.back") : null;

		if (how != null) {
			float wide = Math.min(ink.width - 44.0F, 400.0F);
			ink.text(how.getString(), Math.round((ink.width - wide) / 2.0F), ink.height - 14.0F, Ink.tone(viewed != null ? Sheet.LAMP : Sheet.DIM, 0.8F * in), Sheet.SMALL);
		}

		ink.layer();
	}

	/** The colour of a name: the one they have in the second chapter, and their own for those who are only in the first. */
	static int nameColour(String speaker, boolean radio) {
		return switch (speaker) {
			case "shadow" -> 0xFF6A5A;
			case "terminal" -> 0xE8C860;
			case "funke" -> 0x9CE0A0;
			case "trooper", "guard", "tech", "pilot_a", "pilot_b", "quartermaster", "vorr" -> radio ? 0x8CC0FF : 0xC8CCD4;
			default -> VoyageHud.colour(speaker, radio);
		};
	}

	// --- For tests -----------------------------------------------------------------------------------

	/** How many lines were shown since the game started. */
	public static int shownForTest() {
		return shownLines;
	}

	/** Phase 31: the line shown now (its id: dialog.node), the current or one read again. */
	public String viewedLineForTest() {
		StoryClient.Seen viewed = this.viewed();
		return viewed != null ? viewed.line().line() : this.line.line();
	}

	/** Phase 31: whether an earlier line is read again now. */
	public boolean reviewingForTest() {
		return this.viewed() != null;
	}

	/** Phase 31: how many lines this box has shown (the current one included). */
	public static int seenForTest() {
		return StoryClient.seen().size();
	}

	/** Shows the whole line at once (as a key would). */
	public void finishForTest() {
		this.shown = this.words.length();
	}

	/** The words of the line, as shown in the player's SaberCraft language. */
	public String wordsForTest() {
		return this.words;
	}
}
