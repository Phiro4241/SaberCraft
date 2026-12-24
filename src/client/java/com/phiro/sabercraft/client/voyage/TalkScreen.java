package com.phiro.sabercraft.client.voyage;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.ImmersionConfig;

/**
 * Phase 34: a conversation of the second chapter: the world stays in sight, the view turns to who
 * speaks, the words stand low in the picture and the answers under them. The same keys as in the
 * first chapter: Space, Enter, Escape, right or a click go on; the digits or up, down and Enter answer.
 */
public final class TalkScreen extends Screen {
	private static final float[] RATE = {0.9F, 1.6F, 3.2F};
	private static final int WIDE = 400;

	/** An answer offered. */
	private record Answer(int number, String key, boolean said) {
	}

	private String key = "";
	private String speaker = "";
	private String name = "";
	private String voice = "HERE";
	private int line = -1;
	private int actor;
	private int partner;
	private List<Answer> answers = List.of();
	private String words = "";
	private float shown;
	private int pause;
	private int blip;
	private int age;
	private int sent = -1;
	private int selected;
	private long looked = net.minecraft.util.Util.getMillis();
	private final List<int[]> boxes = new ArrayList<>();
	private static int open;
	private static int openBefore;
	private static int lines;

	private TalkScreen() {
		super(Component.empty());
	}

	static void register() {
		VoyageClient.on("talk", TalkScreen::line);
		VoyageClient.on("talk.end", tag -> close());
	}

	private static void line(CompoundTag tag) {
		Minecraft client = Minecraft.getInstance();
		TalkScreen screen = client.gui.screen() instanceof TalkScreen talk ? talk : new TalkScreen();
		screen.read(tag);
		lines++;

		if (client.gui.screen() != screen) {
			client.gui.setScreen(screen);
		}
	}

	static void close() {
		Minecraft client = Minecraft.getInstance();

		if (client.gui.screen() instanceof TalkScreen) {
			client.gui.setScreen(null);
		}
	}

	private void read(CompoundTag tag) {
		this.key = tag.getStringOr("key", "");
		this.speaker = tag.getStringOr("speaker", "");
		this.name = tag.getStringOr("name", "");
		this.voice = tag.getStringOr("voice", "HERE");
		this.line = tag.getIntOr("line", 0);
		this.actor = tag.getIntOr("actor", 0);
		this.partner = tag.getIntOr("partner", 0);
		List<Answer> list = new ArrayList<>();
		ListTag all = tag.getListOrEmpty("answers");

		for (int i = 0; i < all.size(); i++) {
			CompoundTag one = all.getCompoundOrEmpty(i);
			list.add(new Answer(one.getIntOr("number", 0), one.getStringOr("key", ""), one.getBooleanOr("said", false)));
		}

		this.answers = list;
		this.words = VoyageClient.text(this.key).getString();
		this.shown = 0.0F;
		this.pause = 0;
		this.blip = 0;
		this.sent = -1;
		this.selected = 0;
		this.boxes.clear();
	}

	private boolean typing() {
		return this.shown < this.words.length();
	}

	private boolean scene() {
		return "SCENE".equals(this.voice);
	}

	private boolean radio() {
		return "RADIO".equals(this.voice);
	}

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

	// --- Every tick ------------------------------------------------------------------------------------------

	@Override
	public void tick() {
		this.age++;

		if (this.sent >= 0) {
			this.sent++;
			return;
		}

		if (!this.typing()) {
			return;
		}

		if (this.pause > 0) {
			this.pause--;
			return;
		}

		int before = (int) this.shown;
		this.shown = Math.min(this.words.length(), this.shown + RATE[Mth.clamp(ImmersionConfig.get().storyTextSpeed, 0, 2)]);
		int now = (int) this.shown;

		for (int i = before; i < now && i + 1 < this.words.length(); i++) {
			char c = this.words.charAt(i);

			if ((c == '.' || c == '!' || c == '?' || c == '…') && this.words.charAt(i + 1) == ' ') {
				this.shown = i + 1;
				this.pause = 5;
				break;
			}

			if (c == ',' || c == ';' || c == ':') {
				this.shown = i + 1;
				this.pause = 2;
				break;
			}
		}

		if (!this.scene() && (int) this.shown - this.blip >= 3) {
			this.blip = (int) this.shown;
			VoyageSounds.play("story.blip", this.radio() ? 0.10F : 0.14F, VoyageHud.pitch(this.speaker) * (0.97F + (this.blip * 7 % 5) * 0.015F), null);
		}
	}

	/** Each frame while it is open: the view turns gently to who speaks. */
	private void view() {
		Minecraft client = Minecraft.getInstance();
		long now = net.minecraft.util.Util.getMillis();
		float passed = Math.min(4.0F, (now - this.looked) / 50.0F);
		this.looked = now;

		if (client.player == null || FilmPlayer.running()) {
			return;
		}

		ActorView to = ActorScene.actor(this.actor != 0 ? this.actor : this.partner);

		if (to == null) {
			return;
		}

		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		Vec3 at = corner.add(to.x, to.y + to.def.height() * to.def.scale() * (to.pose == com.phiro.sabercraft.voyage.Actor.Pose.SIT ? 0.66 : 0.86), to.z);
		Vec3 way = at.subtract(client.player.getEyePosition());

		if (way.horizontalDistanceSqr() < 0.04) {
			return;
		}

		float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())) + 4.0F;
		float share = 1.0F - (float) Math.pow(0.78, passed);
		client.player.setYRot(client.player.getYRot() + Mth.wrapDegrees(yaw - client.player.getYRot()) * share);
		client.player.setXRot(client.player.getXRot() + (pitch - client.player.getXRot()) * share);
	}

	static void tickAll(Minecraft client) {
		openBefore = open;
		open = Mth.clamp(open + (client.gui.screen() instanceof TalkScreen ? 1 : -1), 0, 10);
	}

	/** The picture closes in a little while one talks. */
	public static float fov(float partial) {
		float in = Mth.lerp(partial, openBefore, open) / 10.0F;
		return 1.0F - 0.12F * in * in * (3.0F - 2.0F * in);
	}

	// --- Input ---------------------------------------------------------------------------------------------------

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.sent >= 0) {
			if (event.isEscape() && this.sent > 40) {
				close();
			}

			return true;
		}

		boolean on = event.isSelection() || event.isEscape() || event.isRight();

		if (this.typing() && (on || event.getDigit() >= 1)) {
			this.shown = this.words.length();
			return true;
		}

		if (this.answers.isEmpty()) {
			if (on) {
				this.go(-1);
			}

			return true;
		}

		int digit = event.getDigit();

		if (digit >= 1 && digit <= this.answers.size()) {
			this.go(digit - 1);
		} else if (event.isUp()) {
			this.selected = (this.selected + this.answers.size() - 1) % this.answers.size();
		} else if (event.isDown() || event.isCycleFocus()) {
			this.selected = (this.selected + 1) % this.answers.size();
		} else if (event.isConfirmation()) {
			this.go(this.selected);
		}

		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (this.sent >= 0 || event.button() != 0) {
			return true;
		}

		if (this.typing()) {
			this.shown = this.words.length();
		} else if (this.answers.isEmpty()) {
			this.go(-1);
		} else {
			for (int i = 0; i < this.boxes.size(); i++) {
				int[] box = this.boxes.get(i);

				if (event.x() >= box[0] && event.x() < box[2] && event.y() >= box[1] && event.y() < box[3]) {
					this.go(i);
					break;
				}
			}
		}

		return true;
	}

	@Override
	public void mouseMoved(double x, double y) {
		for (int i = 0; i < this.boxes.size(); i++) {
			int[] box = this.boxes.get(i);

			if (x >= box[0] && x < box[2] && y >= box[1] && y < box[3]) {
				this.selected = i;
			}
		}
	}

	private void go(int answer) {
		CompoundTag tag = new CompoundTag();
		tag.putInt("line", this.line);

		if (answer >= 0) {
			tag.putInt("answer", this.answers.get(answer).number);
			VoyageSounds.play("story.blip", 0.25F, 1.35F, null);
		}

		this.sent = 0;
		VoyageClient.send(answer >= 0 ? "answer" : "next", "", tag);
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

	// --- The picture -----------------------------------------------------------------------------------------------

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		this.view();
		float in = Mth.clamp((this.age + a) / 8.0F, 0.0F, 1.0F);
		int bar = Math.round(in * Math.min(22, this.height / 14));
		graphics.fill(0, 0, this.width, bar, 0xF0000000);
		graphics.fillGradient(0, this.height * 2 / 5, this.width, this.height, 0x00000000, Math.round(in * 0xC8) << 24 | 0x03060A);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		int wide = Math.min(this.width - 40, WIDE);
		int left = (this.width - wide) / 2;
		List<FormattedText> rows = this.font.splitIgnoringLanguage(Component.literal(this.words), wide);
		List<List<FormattedCharSequence>> offered = new ArrayList<>();
		int answersHigh = 0;

		for (Answer answer : this.answers) {
			List<FormattedCharSequence> parts = this.font.split(VoyageClient.text(answer.key), wide - 26);
			offered.add(parts);
			answersHigh += parts.size() * 10 + 4;
		}

		int bottom = this.height - 26;
		int top = bottom - answersHigh - (answersHigh > 0 ? 8 : 0) - rows.size() * 11 - 16;
		int alpha = Math.round(Mth.clamp((this.age + a) / 6.0F, 0.0F, 1.0F) * 255.0F);

		if (!this.scene()) {
			Component who = this.name.isEmpty() ? VoyageHud.name(this.speaker) : VoyageClient.text(this.name);

			if (this.radio()) {
				who = Component.translatable("sabercraft.story.dialog.comlink", who);
			}

			int tint = VoyageHud.colour(this.speaker, this.radio());
			graphics.text(this.font, who, left, top, alpha << 24 | tint);
			graphics.fill(left, top + 11, left + Math.min(wide, this.font.width(who) + 18), top + 12, alpha / 2 << 24 | tint);
		}

		int y = top + 17;
		int still = (int) this.shown;

		for (FormattedText row : rows) {
			String text = row.getString();

			if (still <= 0) {
				break;
			}

			graphics.text(this.font, text.length() <= still ? text : text.substring(0, still), left, y, alpha << 24 | (this.scene() ? 0xAEB8C6 : this.radio() ? 0xD6E6FA : 0xF2F0EA));
			still -= text.length() + 1;
			y += 11;
		}

		this.boxes.clear();
		y = top + 16 + rows.size() * 11 + 8;

		if (!this.typing() && this.sent < 0) {
			for (int i = 0; i < offered.size(); i++) {
				List<FormattedCharSequence> parts = offered.get(i);
				int high = parts.size() * 10 + 4;
				boolean on = i == this.selected;
				this.boxes.add(new int[] {left - 6, y - 2, left + wide, y + high - 2});

				if (on) {
					graphics.fillGradient(left - 6, y - 2, left + wide, y + high - 2, 0x40E8B060, 0x18E8B060);
					graphics.fill(left - 6, y - 2, left - 4, y + high - 2, 0xFFE8B868);
				}

				graphics.text(this.font, Integer.toString(i + 1), left, y, on ? 0xFFE8B868 : 0xFF6C7686);

				for (int r = 0; r < parts.size(); r++) {
					graphics.text(this.font, parts.get(r), left + 14, y + r * 10, on ? 0xFFFFFFFF : this.answers.get(i).said ? 0xFF7C8696 : 0xFFB8C2D0);
				}

				y += high;
			}

			if (this.answers.isEmpty() && this.age / 8 % 2 == 0) {
				int mx = left + wide - 8;
				int my = this.height - 20;
				graphics.fill(mx, my, mx + 7, my + 1, 0xFFE8B868);
				graphics.fill(mx + 1, my + 1, mx + 6, my + 2, 0xFFE8B868);
				graphics.fill(mx + 2, my + 2, mx + 5, my + 3, 0xFFE8B868);
				graphics.fill(mx + 3, my + 3, mx + 4, my + 4, 0xFFE8B868);
			}
		}
	}

	// --- For the tests ----------------------------------------------------------------------------------------------

	public static boolean is(@Nullable Screen screen) {
		return screen instanceof TalkScreen;
	}

	public String keyForTest() {
		return this.key;
	}

	public int answersForTest() {
		return this.answers.size();
	}

	/** Shows the line whole and goes on (or answers). */
	public void goForTest(int answer) {
		if (this.sent < 0) {
			this.shown = this.words.length();
			this.go(answer);
		}
	}

	public static int linesForTest() {
		return lines;
	}
}
