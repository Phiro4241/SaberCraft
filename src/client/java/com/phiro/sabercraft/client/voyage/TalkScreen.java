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
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.voyage.ui.GameInk;
import com.phiro.sabercraft.client.voyage.ui.HudArt;

/**
 * Phase 34: a conversation of the second chapter: the world stays in sight, the view turns to who
 * speaks, the words stand low in the picture and the answers under them. The same keys as in the
 * first chapter: Space, Enter, Escape, right or a click go on; the digits or up, down and Enter answer.
 */
public final class TalkScreen extends Screen {
	private static final float[] RATE = {0.9F, 1.6F, 3.2F};

	/** An answer offered. */
	private record Answer(int number, String key, boolean said) {
	}

	private String key = "";
	private String speaker = "";
	private String name = "";
	private String voice = "HERE";
	private int line = -1;
	private int actor;
	private int about;
	private int partner;
	private List<Answer> answers = List.of();
	private String words = "";
	/** How long somebody is heard saying it (ticks; 0: it is only read). */
	private int spoken;
	private float shown;
	private int pause;
	private int blip;
	private int age;
	private int sent = -1;
	private int selected;
	/** Whether this line asks once more before something is decided for good. */
	private boolean sure;
	/** Whether a key is down (it says so again and again as long as it is: that is no new press). */
	private boolean holding;
	/** So long the answers stand there before one of them can be taken (ticks): a second click meant for the line before is none for them. */
	private static final int LOOK = 5;
	private static final int LOOK_SURE = 14;
	private long looked = net.minecraft.util.Util.getMillis();
	private final List<int[]> boxes = new ArrayList<>();
	/** When the line stood there whole (ticks of this screen), and how much each answer glows. */
	private int wholeAt;
	private float[] lit = new float[0];
	private long drawn;
	private static int open;
	private static int openBefore;
	/** At least so much light falls on people while one talks to them. */
	private static final int LIGHT = 10;
	/** How far the picture has moved up to somebody who is not quite near, and how far it should (0 to 1). */
	private static float closer;
	private static float closerBefore;
	private static float wanted;
	/** So far off a face should be: from somebody nearer the view draws back, as far as there is room behind (blocks). */
	private static final double FACE = 2.0;
	private static final double MOST_BACK = 1.4;
	private static float back;
	private static float backBefore;
	private static float backWanted;
	/** How much too near they still are then (0 to 1): the picture does not close in on them as well. */
	private static float tight;
	/** How threatening it is just now (0 to 1): the picture closes in on whoever speaks like that, from further below, and its edges go dark. */
	private static float tense;
	private static float tenseBefore;
	private static float tenseWanted;
	/** So much lower one's eyes are then (blocks). */
	private static final double UNDER = 0.34;
	private static int lines;
	/** The line that waits for the player (null: none), and for how long nothing has been seen of it. */
	private static @Nullable CompoundTag waits;
	private static int unseen;

	private TalkScreen() {
		super(Component.empty());
	}

	static void register() {
		VoyageClient.on("talk", TalkScreen::line);
		VoyageClient.on("talk.end", tag -> close());
	}

	private static void line(CompoundTag tag) {
		Minecraft client = Minecraft.getInstance();
		waits = tag;
		unseen = 0;
		TalkScreen screen = client.gui.screen() instanceof TalkScreen talk ? talk : new TalkScreen();
		screen.read(tag);
		lines++;

		if (client.gui.screen() != screen) {
			client.gui.setScreen(screen);
		}
	}

	static void close() {
		waits = null;
		Speech.ends();
		VoyageVoices.talked();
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
		this.about = tag.getIntOr("about", 0);
		this.partner = tag.getIntOr("partner", 0);
		List<Answer> list = new ArrayList<>();
		ListTag all = tag.getListOrEmpty("answers");

		for (int i = 0; i < all.size(); i++) {
			CompoundTag one = all.getCompoundOrEmpty(i);
			list.add(new Answer(one.getIntOr("number", 0), one.getStringOr("key", ""), one.getBooleanOr("said", false)));
		}

		this.answers = list;
		this.words = VoyageClient.text(this.key).getString();
		this.spoken = VoyageVoices.heard(this.key);
		Speech.begins(this.actor, this.words.length(), this.spoken);
		VoyageVoices.talk(this.key, this.actor);
		this.shown = 0.0F;
		this.pause = 0;
		this.blip = 0;
		this.sent = -1;
		this.sure = tag.getBooleanOr("sure", false);
		// (Of two answers the harmless one is lit up first.)
		this.selected = this.sure ? Math.max(0, list.size() - 1) : 0;
		this.wholeAt = this.age;
		this.boxes.clear();
	}

	private boolean typing() {
		return this.shown < this.words.length();
	}

	/** Whether an answer may be taken now: they have been there to be read. */
	private boolean asked() {
		return this.age - this.wholeAt >= (this.sure ? LOOK_SURE : LOOK);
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

		if (this.typing()) {
			this.wholeAt = this.age;
		}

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

		if (!this.scene() && this.spoken == 0 && (int) this.shown - this.blip >= 3) {
			this.blip = (int) this.shown;
			VoyageSounds.ui("story.blip", this.radio() ? 0.10F : 0.14F, VoyageHud.pitch(this.speaker) * (0.97F + (this.blip * 7 % 5) * 0.015F));
		}
	}

	/** Each frame while it is open: the view turns gently to who speaks, or to whom the line tells about. */
	private void view() {
		Minecraft client = Minecraft.getInstance();
		long now = net.minecraft.util.Util.getMillis();
		float passed = Math.min(4.0F, (now - this.looked) / 50.0F);
		this.looked = now;

		if (client.player == null || FilmPlayer.running()) {
			return;
		}

		ActorView to = ActorScene.actor(this.actor != 0 ? this.actor : this.about != 0 ? this.about : this.partner);

		if (to == null) {
			return;
		}

		Vec3 corner = Vec3.atLowerCornerOf(ActorScene.origin());
		String act = to.act();
		float threat = act.equals("talk.fury") ? 1.0F : act.equals("talk.hard") ? 0.8F : act.equals("loom") || act.equals("ease") ? 0.6F : 0.0F;
		List<AABB> others = new ArrayList<>();

		for (ActorView other : ActorScene.actors()) {
			if (other != to) {
				others.add(new AABB(other.x - 0.55, other.y, other.z - 0.55, other.x + 0.55, other.y + 2.1, other.z + 0.55).move(corner));
			}
		}

		face(client, corner.add(to.x, to.y + to.face(), to.z), threat, others, passed);
	}

	/**
	 * The view turns gently to a face ({@code at}) and closes in on it; {@code threat}: how threatening they are
	 * (0 to 1); {@code others}: who stands about (the view does not draw back into them); {@code passed}: ticks since the last time.
	 */
	public static void face(Minecraft client, Vec3 at, float threat, List<AABB> others, float passed) {
		com.phiro.sabercraft.client.voyage.vehicle.Seat.View seat = com.phiro.sabercraft.client.voyage.vehicle.Seat.view(1.0F);
		Vec3 way = at.subtract(seat != null && !seat.outside() ? seat.at() : com.phiro.sabercraft.client.voyage.vehicle.Seat.sits()
				? client.player.getEyePosition().subtract(0.0, com.phiro.sabercraft.client.voyage.vehicle.RiderPose.LOW, 0.0) : client.player.getEyePosition());
		boolean near = seat == null && !com.phiro.sabercraft.client.voyage.vehicle.Seat.sits() && way.length() > 1.2;
		tenseWanted = near ? threat : 0.0F;
		way = way.add(0.0, UNDER * tense, 0.0);
		wanted = close(way.length());
		backWanted = seat != null || com.phiro.sabercraft.client.voyage.vehicle.Seat.sits() ? 0.0F : (float) behind(client, others, way);
		tight += (Mth.clamp((float) (1.7 - way.length() - backWanted) / 0.6F, 0.0F, 1.0F) - tight) * Math.min(1.0F, 0.14F * passed);

		if (way.horizontalDistanceSqr() < 0.04) {
			return;
		}

		float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		float pitch = (float) -Math.toDegrees(Math.atan2(way.y, way.horizontalDistance())) + 4.0F;
		float share = 1.0F - (float) Math.pow(0.78, passed);
		client.player.setYRot(client.player.getYRot() + Mth.wrapDegrees(yaw - client.player.getYRot()) * share);
		client.player.setXRot(client.player.getXRot() + (pitch - client.player.getXRot()) * share);
	}

	/** There is nobody to look at just now: the picture opens again. */
	public static void faceless() {
		wanted = 0.0F;
		backWanted = 0.0F;
		tenseWanted = 0.0F;
	}

	/** How much closer the picture is for somebody that far away: across a table one still sees a face. */
	private static float close(double far) {
		return Mth.clamp((float) (far - 2.6) / 3.6F, 0.0F, 1.0F);
	}

	/** How far the view can draw back from somebody who stands right before one's eyes: not into a wall, nor into whoever stands behind. */
	private static double behind(Minecraft client, List<AABB> others, Vec3 way) {
		double far = way.length();
		double least = Math.min(MOST_BACK, FACE - far);

		if (least <= 0.0 || far < 0.05 || client.level == null) {
			return 0.0;
		}

		Vec3 eye = client.player.getEyePosition();
		Vec3 off = way.scale(-1.0 / far);
		Vec3 end = eye.add(off.scale(least + 0.3));
		HitResult hit = client.level.clip(new ClipContext(eye, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, client.player));

		if (hit.getType() != HitResult.Type.MISS) {
			least = Math.min(least, hit.getLocation().distanceTo(eye) - 0.3);
		}

		for (AABB box : others) {
			if (!box.contains(eye)) {
				double most = least;
				least = Math.min(least, box.clip(eye, end).map(at -> at.distanceTo(eye)).orElse(most));
			}
		}

		return Math.max(0.0, least);
	}

	static void tickAll(Minecraft client) {
		// (Another screen came in between, as when one is taken elsewhere: the conversation goes on all the same.)
		unseen = waits != null && client.gui.screen() == null && !FilmPlayer.running() ? unseen + 1 : 0;

		if (unseen > 8 && waits != null) {
			line(waits);
		}

		closerBefore = closer;
		closer += (wanted - closer) * 0.14F;
		backBefore = back;
		back += (backWanted - back) * 0.14F;
		tenseBefore = tense;
		// (Slowly in, so that one feels it before one sees it.)
		tense += Mth.clamp(tenseWanted - tense, -0.03F, 0.02F);

		if (open == 0) {
			back = 0.0F;
			backBefore = 0.0F;
			backWanted = 0.0F;
			tense = 0.0F;
			tenseBefore = 0.0F;
			tenseWanted = 0.0F;
			tight = 0.0F;
			wanted = 0.0F;
			closer = 0.0F;
			closerBefore = 0.0F;
		}

		openBefore = open;
		open = Mth.clamp(open + (client.gui.screen() instanceof TalkScreen || com.phiro.sabercraft.client.story.DialogScreen.faces(client) ? 1 : -1), 0, 10);
	}

	/** A little light on whoever one talks to, however dark it is. */
	public static int light(float partial) {
		return Math.round((LIGHT + 2.0F * tense(partial)) * Mth.lerp(partial, openBefore, open) / 10.0F);
	}

	/** The picture closes in a little while one talks. */
	public static float fov(float partial) {
		return 1.0F - (0.12F * (1.0F - tight) + 0.24F * Mth.lerp(partial, closerBefore, closer) + 0.12F * tense(partial)) * in(partial);
	}

	public static float tense(float partial) {
		float t = Mth.lerp(partial, tenseBefore, tense);
		return t * t * (3.0F - 2.0F * t);
	}

	/** How much lower the view is before somebody who threatens (blocks): one looks up at them. */
	public static double under(float partial) {
		return tense == 0.0F && tenseBefore == 0.0F ? 0.0 : UNDER * tense(partial) * in(partial);
	}

	/** How far the view has drawn back from somebody who stands right before one's eyes (blocks). */
	public static float back(float partial) {
		return back == 0.0F && backBefore == 0.0F ? 0.0F : Mth.lerp(partial, backBefore, back) * in(partial);
	}

	private static float in(float partial) {
		float in = Mth.lerp(partial, openBefore, open) / 10.0F;
		return in * in * (3.0F - 2.0F * in);
	}

	// --- Input ---------------------------------------------------------------------------------------------------

	@Override
	public boolean keyReleased(KeyEvent event) {
		this.holding = false;
		return super.keyReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		boolean held = this.holding;
		this.holding = true;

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
			if (!held && this.asked()) {
				this.go(digit - 1);
			}
		} else if (event.isUp()) {
			this.selected = (this.selected + this.answers.size() - 1) % this.answers.size();
		} else if (event.isDown() || event.isCycleFocus()) {
			this.selected = (this.selected + 1) % this.answers.size();
		} else if (event.isConfirmation()) {
			if (!held && this.asked()) {
				this.go(this.selected);
			}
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
			for (int i = 0; i < this.boxes.size() && !doubleClick && this.asked(); i++) {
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
			VoyageSounds.ui("story.blip", 0.25F, 1.35F);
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
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		String who = "";

		if (!this.scene()) {
			Component name = this.name.isEmpty() ? VoyageHud.name(this.speaker) : VoyageClient.text(this.name);
			who = this.radio() ? Component.translatable("sabercraft.story.dialog.comlink", name).getString() : name.getString();
		}

		boolean whole = !this.typing() && this.sent < 0;
		List<HudArt.Offer> offers = this.answers.stream().map(answer -> new HudArt.Offer(VoyageClient.text(answer.key).getString(), answer.said)).toList();
		long now = net.minecraft.util.Util.getMillis();
		float passed = Math.min(4.0F, (now - this.drawn) / 50.0F);
		this.drawn = now;

		if (this.lit.length != offers.size()) {
			this.lit = new float[offers.size()];
		}

		for (int i = 0; i < this.lit.length; i++) {
			this.lit[i] += ((i == this.selected ? 1.0F : 0.0F) - this.lit[i]) * Math.min(1.0F, passed * 0.45F);
		}

		int dark = Math.round(116.0F * tense(a)) << 24;

		if (dark != 0) {
			graphics.fillGradient(0, 0, this.width, this.height / 3, dark, 0);
			graphics.fillGradient(0, this.height / 2, this.width, this.height, 0, dark);
		}

		GameInk ink = new GameInk(graphics);
		List<float[]> at = HudArt.talk(ink, new HudArt.Talk(who, VoyageHud.colour(this.speaker, this.radio()), this.radio(), this.scene(), this.words, (int) this.shown, offers, this.lit,
				whole ? this.age - this.wholeAt + a : -1.0F, Mth.clamp((this.age + a) / 6.0F, 0.0F, 1.0F)), (this.age + a) / 20.0F);
		ink.layer();
		this.boxes.clear();
		at.forEach(box -> this.boxes.add(new int[] {Math.round(box[0]), Math.round(box[1]), Math.round(box[2]), Math.round(box[3])}));
	}

	// --- For the tests ----------------------------------------------------------------------------------------------

	public static boolean is(@Nullable Screen screen) {
		return screen instanceof TalkScreen;
	}

	public String keyForTest() {
		return this.key;
	}

	/** Who speaks, or else whom the line tells about, or who is spoken to (0: nobody who is here). */
	public int speakerForTest() {
		return this.actor != 0 ? this.actor : this.about != 0 ? this.about : this.partner;
	}

	public int answersForTest() {
		return this.answers.size();
	}

	/** Where that answer stands, in the window (null: nowhere). */
	public int @Nullable [] answerForTest(int answer, int scale) {
		if (answer < 0 || answer >= this.boxes.size()) {
			return null;
		}

		int[] box = this.boxes.get(answer);
		return new int[] {(box[0] + box[2]) / 2 * scale, (box[1] + box[3]) / 2 * scale};
	}

	/** The same in the window's own measure, whatever the size of the interface. */
	public double @Nullable [] answerOnScreen(int answer) {
		if (answer < 0 || answer >= this.boxes.size()) {
			return null;
		}

		int[] box = this.boxes.get(answer);
		double scale = (double) this.minecraft.getWindow().getScreenWidth() / this.minecraft.getWindow().getGuiScaledWidth();
		return new double[] {(box[0] + box[2]) / 2.0 * scale, (box[1] + box[3]) / 2.0 * scale};
	}

	/** Shows the line whole and goes on (or answers). */
	public void goForTest(int answer) {
		if (this.sent < 0) {
			this.shown = this.words.length();
			this.go(answer);
		}
	}

	/** Which line stands there, and whether it stands there whole. */
	public int stands() {
		return lines * 2 + (this.typing() ? 0 : 1);
	}

	public static int linesForTest() {
		return lines;
	}
}
