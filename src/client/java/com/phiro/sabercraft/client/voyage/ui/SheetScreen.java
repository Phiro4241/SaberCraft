package com.phiro.sabercraft.client.voyage.ui;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.VoyageSounds;
import com.phiro.sabercraft.client.voyage.VoyageVoices;

/**
 * Phase 34: puts a {@link Sheet} on the screen of the game. The world goes on behind it; the bar,
 * the hand and the crosshair are away meanwhile, and no key used here does anything in the world
 * after it is closed (see {@code StoryKeys}).
 */
public final class SheetScreen extends Screen implements Sheet.Host {
	private static boolean hid;
	private final @Nullable Screen before;
	private Sheet sheet;
	private long last = Util.getMillis();
	private int hurt;

	private SheetScreen(Sheet sheet, @Nullable Screen before) {
		super(Component.empty());
		this.sheet = sheet;
		this.before = before;
		sheet.begin(this);
	}

	/** Shows it; the way back leads into the world, or to the screen it was opened from. */
	public static void open(Sheet sheet, @Nullable Screen before) {
		Minecraft client = Minecraft.getInstance();
		client.gui.setScreen(new SheetScreen(sheet, before));
	}

	public static void open(Sheet sheet) {
		VoyageSounds.ui("voyage.ui_open", 0.5F, 1.0F);
		open(sheet, null);
	}

	public static Screen of(Sheet sheet) {
		return of(sheet, null);
	}

	/** {@code before}: where the way back leads to, null: into the world. */
	public static Screen of(Sheet sheet, @Nullable Screen before) {
		return new SheetScreen(sheet, before);
	}

	/** The sheet shown now, or null. */
	public static @Nullable Sheet shown() {
		return Minecraft.getInstance().gui.screen() instanceof SheetScreen screen ? screen.sheet : null;
	}

	public static boolean is(@Nullable Screen screen) {
		return screen instanceof SheetScreen;
	}

	@Override
	protected void init() {
		hideHud(true);
	}

	@Override
	public void removed() {
		this.sheet.ended();
		hideHud(false);
	}

	/** The crosshair and all around it are away while a screen of ours is open (also the menu's pages). */
	public static void hideHud(boolean away) {
		Minecraft client = Minecraft.getInstance();

		if (away) {
			if (client.level != null && !client.gui.hud.isHidden()) {
				client.gui.hud.toggle();
				hid = true;
			}

			return;
		}

		if (hid && client.gui.hud.isHidden()) {
			client.gui.hud.toggle();
		}

		hid = false;
	}

	@Override
	public void tick() {
		this.sheet.ticked();
		Minecraft client = Minecraft.getInstance();

		if (client.player != null) {
			// Someone hurts the player: back into the world at once.
			if (client.player.hurtTime > this.hurt && this.sheet.careful()) {
				this.onClose();
				return;
			}

			this.hurt = client.player.hurtTime;
		}
	}

	@Override
	public void onClose() {
		Minecraft.getInstance().gui.setScreen(this.before);
	}

	@Override
	public boolean isPauseScreen() {
		return this.sheet.pauses();
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	// --- What the player does -----------------------------------------------------------------------------------

	@Override
	public boolean keyPressed(KeyEvent event) {
		this.sheet.keyDown(event.key(), event.hasShiftDown());
		return true;
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		this.sheet.keyReleased(event.key());
		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		this.sheet.mouseDown(this.in(event.x()), this.in(event.y()), event.button());
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.sheet.mouseUp(this.in(event.x()), this.in(event.y()));
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		this.sheet.mouseDrag(this.in(event.x()), this.in(event.y()), this.in(dx), this.in(dy));
		return true;
	}

	@Override
	public boolean mouseScrolled(double x, double y, double sideways, double turns) {
		return this.sheet.mouseWheel(this.in(x), this.in(y), (float) turns);
	}

	// --- The picture ------------------------------------------------------------------------------------------------

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		if (this.minecraft.level == null) {
			this.extractPanorama(graphics, a);
		}

		if (this.sheet.blurs() || this.minecraft.level == null) {
			this.extractBlurredBackground(graphics);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		long now = Util.getMillis();
		float passed = (now - this.last) / 1000.0F;
		this.last = now;
		Minecraft client = Minecraft.getInstance();
		float mx = (float) client.mouseHandler.getScaledXPos(client.getWindow());
		float my = (float) client.mouseHandler.getScaledYPos(client.getWindow());
		this.sheet.render(new GameInk(graphics, this.share()), this.in(mx), this.in(my), passed);
	}

	/** How much smaller than usual it is drawn, because the window is too small for it. */
	private float share() {
		return this.sheet.least() <= this.width ? 1.0F : this.width / this.sheet.least();
	}

	private float in(double units) {
		return (float) units / this.share();
	}

	// --- For the sheet ----------------------------------------------------------------------------------------------------

	@Override
	public void sound(String id, float volume, float pitch) {
		VoyageSounds.ui(id, volume, pitch);
	}

	@Override
	public void note(String kind, float pitch, float volume) {
		if (kind.equals("tone")) {
			VoyageSounds.ui("voyage.tone_near", volume, pitch);
			return;
		}

		var event = kind.equals("box") ? net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME.value() : net.minecraft.sounds.SoundEvents.NOTE_BLOCK_HAT.value();
		Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(event, Math.clamp(pitch, 0.5F, 2.0F), volume));
	}

	@Override
	public void voice(String key) {
		VoyageVoices.again(key);
	}

	@Override
	public float spoken(String key) {
		return VoyageVoices.heard(key) / 20.0F;
	}

	@Override
	public void send(String action, String text, CompoundTag data) {
		VoyageClient.send(action, text, data);
	}

	@Override
	public void close() {
		this.onClose();
	}

	@Override
	public void show(Sheet next) {
		this.sheet.ended();
		this.sheet = next;
		next.begin(this);
	}

	@Override
	public CompoundTag state() {
		return VoyageClient.state();
	}

	@Override
	public float @Nullable [] self() {
		Minecraft client = Minecraft.getInstance();

		if (client.player == null || !com.phiro.sabercraft.planet.Osmara.is(client.level)) {
			return null;
		}

		var at = com.phiro.sabercraft.planet.Osmara.toMap(client.player.position());
		return new float[] {(float) at.x, (float) at.z, client.player.getYRot()};
	}

	@Override
	public boolean saber(Ink ink, String hilt, String colour, float yaw, float x0, float y0, float x1, float y1) {
		ink.layer();
		return ink instanceof GameInk game && SheetFigures.saber(game.graphics(), hilt, colour, yaw, ink.outX(x0, y0), ink.outY(x0, y0), ink.outX(x1, y1), ink.outY(x1, y1));
	}

	@Override
	public boolean figure(Ink ink, String outfit, float x0, float y0, float x1, float y1, float mouseX, float mouseY) {
		ink.layer();
		return ink instanceof GameInk game && SheetFigures.player(game.graphics(), outfit, ink.outX(x0, y0), ink.outY(x0, y0), ink.outX(x1, y1), ink.outY(x1, y1), ink.outX(mouseX, mouseY), ink.outY(mouseX, mouseY));
	}

	@Override
	public String key(String name) {
		return com.phiro.sabercraft.client.voyage.fight.KeyWords.name(name);
	}

	@Override
	public boolean bound(String name) {
		var mapping = com.phiro.sabercraft.client.voyage.fight.KeyWords.mapping(name);
		return mapping != null && !mapping.isUnbound();
	}

	@Override
	public boolean opens(int key) {
		return Sheets.CHART.matches(new KeyEvent(key, 0, 0));
	}

	@Override
	public void keybinds() {
		Minecraft client = Minecraft.getInstance();
		client.gui.setScreen(new net.minecraft.client.gui.screens.options.controls.KeyBindsScreen(this, client.options));
	}
}
