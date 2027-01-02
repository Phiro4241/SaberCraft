package com.phiro.sabercraft.client.menu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.select.SaberCustomizeScreen;
import com.phiro.sabercraft.client.select.SaberSelection;
import com.phiro.sabercraft.client.voyage.ui.Chapters;
import com.phiro.sabercraft.client.voyage.ui.Rail;
import com.phiro.sabercraft.client.voyage.ui.SheetScreen;
import com.phiro.sabercraft.mixin.client.CycleButtonAccessor;
import com.phiro.sabercraft.voyage.Script;

/**
 * SaberCraft's menu in a world (key I). Since Phase 34 all of its pages lie on the same glass as the
 * choice of the chapter ({@link Chapters}, the menu's first page): all areas at the left
 * ({@link MenuPages}), the language at their foot, the page at the right. This is what the pages
 * made of Minecraft's widgets have in common; how it looks is {@link MenuLook}'s business. Every
 * change is saved right away; the saber is changed with "Apply".
 */
public abstract class SaberMenuScreen extends Screen {
	/** So wide the picture has to be at least; all is drawn smaller in a window that is smaller still. */
	private static final int LEAST = 418;
	// The colours of words on the pages (the same as on all glass: see Sheet).
	public static final int TITLE = 0xFFFFF0D6;
	public static final int TEXT = 0xFFD9E6E2;
	public static final int QUIET = 0xFF9DB5B3;
	public static final int WARM = 0xFFF0B45A;
	public static final int BAD = 0xFFEC8C74;
	public static final int FINE = 0xFF8FD6A0;

	/** The areas of the menu made of widgets, and the story (the choice of the chapter). */
	public enum Tab {
		// Phase 19: the story first.
		STORY, SABER, COMBAT, CHARACTER, BLASTER, DROIDS, SHIPS, DISPLAY, SPACE, MUSIC, SOUND, GRAPHICS;

		public String id() {
			return this.name().toLowerCase(java.util.Locale.ROOT);
		}

		public Component label() {
			return Component.translatable(Script.PREFIX + "menu." + this.id());
		}
	}

	/** How long a page takes to fade in, in milliseconds (Phase 11 G). */
	private static final float TRANSITION_MILLIS = 220.0F;

	/** How long the mouse rests on something until its meaning is shown. */
	private static final java.time.Duration HINT = java.time.Duration.ofMillis(550L);

	private record Area(Rail.Place place, Button button) {
	}

	/** Where the page begins (its widgets stand 10 further in), how wide and how high it is. */
	protected int left;
	protected int top;
	protected int wide;
	protected int high;
	/** The grid of the settings: how wide a column is, how high a row. */
	protected int columnWide;
	protected int rowHigh;
	protected final MenuLook look = new MenuLook();
	private Rail.@Nullable Frame frame;
	private final List<Area> areas = new ArrayList<>();
	private final Button[] tongues = new Button[2];
	/** How much smaller than usual it is drawn. */
	private float share = 1.0F;
	/** When this page was opened; a resize builds it again but does not fade it in again. */
	private final long opened = Util.getMillis();
	private boolean swept;
	/** What the sliders of the page say at their two ends. */
	private final Map<AbstractSliderButton, List<Component>> ends = new HashMap<>();

	protected SaberMenuScreen(Component title) {
		super(title);
	}

	protected abstract Tab tab();

	/** Adds the widgets of the area; {@link #left}, {@link #top}, {@link #wide} and {@link #high} are set. */
	protected abstract void initPanel();

	@Override
	protected final void init() {
		SheetScreen.hideHud(true);
		this.look.clear();
		this.areas.clear();
		this.ends.clear();
		int across = this.minecraft.getWindow().getGuiScaledWidth();
		this.share = across >= LEAST ? 1.0F : across / (float) LEAST;
		this.width = Math.round(across / this.share);
		this.height = Math.round(this.minecraft.getWindow().getGuiScaledHeight() / this.share);
		Rail.Frame f = Rail.Frame.of(this.width, this.height);
		this.frame = f;
		int air = f.tight() ? 0 : 6;
		this.left = Math.round(f.rail()) - 4;
		this.top = Math.round(f.y0()) + (f.tight() ? 0 : 9);
		this.wide = Math.round(f.x1()) - air - this.left;
		this.high = Math.round(f.y1()) - air - this.top;
		this.columnWide = (this.wide - 26) / 2;
		this.rowHigh = Mth.clamp((this.high - 68) / 7, 24, 27);

		for (Rail.Place place : Rail.places(MenuPages.entries(), f)) {
			String id = place.entry().id();
			Button button = new AreaButton(Math.round(place.x0()), Math.round(place.y0()), Math.round(place.x1() - place.x0()), Math.round(place.y1() - place.y0()) - 1,
					Component.translatable(Script.PREFIX + "menu." + id), b -> MenuPages.open(id));
			button.active = !id.equals(this.tab().id());
			this.areas.add(new Area(place, this.addRenderableWidget(button)));
		}

		float[][] slips = Rail.tongues(f);

		for (int i = 0; i < 2; i++) {
			boolean german = i == 0;
			Button button = new AreaButton(Math.round(slips[i][0]), Math.round(slips[i][1]), Math.round(slips[i][2] - slips[i][0]), Math.round(slips[i][3] - slips[i][1]),
					Component.literal(german ? "Deutsch" : "English"), b -> MenuPages.speak(german, this::rebuildWidgets));
			button.setTooltip(Tooltip.create(Component.translatable("sabercraft.option.language.description")));
			this.tongues[i] = this.addRenderableWidget(button);
		}

		this.initPanel();

		// (What something means comes up when the mouse stays on it, not in passing.)
		for (var child : this.children()) {
			if (child instanceof net.minecraft.client.gui.components.AbstractWidget widget) {
				widget.setTooltipDelay(HINT);
			}
		}

		if (!this.swept && ImmersionConfig.get().menuTransitions && this.minecraft != null) {
			this.swept = true;
			this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(SaberCraft.id("ui.menu_sweep")), 1.0F, 0.35F));
		}
	}

	@Override
	public void removed() {
		SheetScreen.hideHud(false);
		super.removed();
	}

	/** How far the page has faded in, 0 just opened, 1 done (always 1 with transitions off). */
	public float transition() {
		if (!ImmersionConfig.get().menuTransitions) {
			return 1.0F;
		}

		return Mth.clamp((Util.getMillis() - this.opened) / TRANSITION_MILLIS, 0.0F, 1.0F);
	}

	/** Opens an area of the menu. */
	public static void open(Minecraft client, Tab tab) {
		client.gui.setScreen(create(client, tab));
	}

	/**
	 * Phase 22: whether an area is locked because a story runs. In a story mission the menu is the
	 * story's: only the story itself and the settings that change nothing in the world (music,
	 * sound, graphics) are open; saber, blasters, droids, ships, combat, character and space are
	 * not (the server refuses them too).
	 */
	public static boolean lockedInStory(Tab tab) {
		return (com.phiro.sabercraft.client.story.StoryClient.active() || com.phiro.sabercraft.client.voyage.VoyageClient.active()) && tab != Tab.STORY && tab != Tab.DISPLAY && tab != Tab.MUSIC && tab != Tab.SOUND && tab != Tab.GRAPHICS;
	}

	/** A page of the menu; an area that is not to be had just now leads to the chapters. */
	public static Screen create(Minecraft client, Tab tab) {
		// Phase 22: in a story the menu opens on the story.
		if (tab == Tab.STORY || lockedInStory(tab)) {
			return Chapters.screen(null);
		}

		return switch (tab) {
			case SABER -> {
				InteractionHand hand = saberHand(client);
				InteractionHand sword = plainSwordHand(client);
				// Phase 12: a plain sword in the hand can be chosen as a saber first.
				yield hand != null ? new SaberCustomizeScreen(hand, client.player.getItemInHand(hand)) : sword != null ? new SaberConvertScreen(sword) : new SaberPickScreen();
			}
			case BLASTER -> new BlasterMenuScreen();
			case DROIDS -> new DroidMenuScreen();
			case SHIPS -> new ShipMenuScreen();
			case COMBAT -> new CombatMenuScreen();
			case CHARACTER -> new CharacterMenuScreen();
			case SPACE -> new SpaceMenuScreen();
			case MUSIC -> new MusicMenuScreen();
			case SOUND -> new SoundMenuScreen();
			case GRAPHICS -> new GraphicsMenuScreen();
			case DISPLAY, STORY -> new DisplayMenuScreen();
		};
	}

	/** What the menu's key opens: the saber or the blaster in the hand, without one the chapters. */
	public static Tab first(Minecraft client) {
		boolean bow = client.player.getMainHandItem().is(net.minecraft.world.item.Items.BOW) || client.player.getOffhandItem().is(net.minecraft.world.item.Items.BOW);
		return bow ? Tab.BLASTER : saberHand(client) != null || plainSwordHand(client) != null ? Tab.SABER : Tab.STORY;
	}

	private static @Nullable InteractionHand saberHand(Minecraft client) {
		return client == null || client.player == null ? null : SaberSelection.saberHand(client.player);
	}

	private static @Nullable InteractionHand plainSwordHand(Minecraft client) {
		return client == null || client.player == null ? null : SaberSelection.plainSwordHand(client.player);
	}

	// --- The picture -------------------------------------------------------------------------------------------------

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		this.extractBlurredBackground(graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		int mx = (int) (mouseX / this.share);
		int my = (int) (mouseY / this.share);
		this.look.begin(graphics, this.share, this.frame, this.title.getString(), mx, my);
		graphics.pose().pushMatrix();
		graphics.pose().scale(this.share, this.share);
		this.look.paints();

		try {
			super.extractRenderState(graphics, mx, my, a);
			this.extractPanel(graphics, mx, my, a);
			this.look.between(this.areas.stream().map(Area::place).toList());

			for (Area area : this.areas) {
				this.look.place(area.place, area.button, area.place.entry().id().equals(this.tab().id()));
			}

			for (int i = 0; i < 2; i++) {
				this.look.tongue(i == 0, this.tongues[i], MenuPages.german() == (i == 0));
			}

			float done = this.transition();

			if (done < 1.0F) {
				float top = this.top + (this.frame.tight() ? 19.0F : 20.0F);
				this.look.veil(this.left + 3.0F, top, this.left + this.wide - 3.0F, this.top + this.high - 4.0F, (1.0F - done) * (1.0F - done));
			}
		} finally {
			this.look.done();
			graphics.pose().popMatrix();
		}

		// (What had too little room is there as a whole under the mouse.)
		Component whole = this.look.whole(mx, my);

		if (whole != null) {
			graphics.setTooltipForNextFrame(this.font, this.font.split(whole, 200), mouseX, mouseY);
		}
	}

	/** Draws over the widgets of the area. */
	protected void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
	}

	/** A length of the page as the picture has it (for what does not know of a smaller page: turning models). */
	protected int real(double units) {
		return (int) Math.round(units * this.share);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInGameUi() {
		return true;
	}

	// --- The mouse, in the page's own units ------------------------------------------------------------------------------

	private MouseButtonEvent in(MouseButtonEvent event) {
		return this.share == 1.0F ? event : new MouseButtonEvent(event.x() / this.share, event.y() / this.share, event.buttonInfo());
	}

	@Override
	public final boolean mouseClicked(MouseButtonEvent event, boolean twice) {
		return this.pressed(this.in(event), twice);
	}

	@Override
	public final boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		return this.dragged(this.in(event), dx / this.share, dy / this.share);
	}

	@Override
	public final boolean mouseReleased(MouseButtonEvent event) {
		return this.released(this.in(event));
	}

	@Override
	public final boolean mouseScrolled(double x, double y, double sideways, double turns) {
		return super.mouseScrolled(x / this.share, y / this.share, sideways, turns);
	}

	protected boolean pressed(MouseButtonEvent event, boolean twice) {
		return super.mouseClicked(event, twice);
	}

	protected boolean dragged(MouseButtonEvent event, double dx, double dy) {
		return super.mouseDragged(event, dx, dy);
	}

	protected boolean released(MouseButtonEvent event) {
		return super.mouseReleased(event);
	}

	// Helpers for the settings areas: a grid of two columns below the title.

	protected int column(int column) {
		return this.left + 10 + column * (this.columnWide + 6);
	}

	/** For the tests: chooses the page's so-and-so-many-th thing, as a click on its card would; false: it has not as many. */
	public boolean chooseForTest(int number) {
		return false;
	}

	/**
	 * For the tests: every button that steps through values shows its so-and-so-many-th one (nothing is set by it), and
	 * every slider stands at its one end, then at its other; false: none of them has as many.
	 */
	@SuppressWarnings("unchecked")
	public boolean showForTest(int number) {
		boolean any = false;

		for (GuiEventListener child : this.children()) {
			if (child instanceof CycleButton<?> button) {
				List<?> values = ((CycleButtonAccessor) button).sabercraft$values().getDefaultList();

				if (number < values.size()) {
					((CycleButton<Object>) button).setValue(values.get(number));
					any = true;
				}
			} else if (child instanceof AbstractSliderButton slider && number < 2 && this.ends.containsKey(slider)) {
				slider.setMessage(this.ends.get(slider).get(number));
				any = true;
			}
		}

		return any;
	}

	protected int row(int row) {
		return this.top + 26 + row * this.rowHigh;
	}

	protected CycleButton<Boolean> toggle(int column, int row, String key, boolean value, Consumer<Boolean> change) {
		// On and off in SaberCraft's own language, like the rest of the menu.
		return this.addRenderableWidget(CycleButton.booleanBuilder(Component.translatable("sabercraft.menu.on"), Component.translatable("sabercraft.menu.off"), value)
				.withTooltip(v -> Tooltip.create(Component.translatable(key + ".description")))
				.create(this.column(column), this.row(row), this.columnWide, 20, Component.translatable(key), (button, v) -> change.accept(v)));
	}

	protected <T> CycleButton<T> cycle(int column, int row, String key, List<T> values, T value, Function<T, Component> names, Consumer<T> change) {
		return this.addRenderableWidget(CycleButton.builder(names, value)
				.withValues(values)
				.withTooltip(v -> Tooltip.create(Component.translatable(key + ".description")))
				.create(this.column(column), this.row(row), this.columnWide, 20, Component.translatable(key), (button, v) -> change.accept(v)));
	}

	/** A slider from {@code min} to {@code max}, shown with {@code format}. */
	protected AbstractSliderButton slider(int column, int row, String key, float min, float max, float value, DoubleFunction<String> format,
			Consumer<Float> change) {
		Component name = Component.translatable(key);
		AbstractSliderButton slider = new AbstractSliderButton(this.column(column), this.row(row), this.columnWide, 20, Component.empty(),
				(Mth.clamp(value, min, max) - min) / (max - min)) {
			{
				this.updateMessage();
			}

			@Override
			protected void updateMessage() {
				this.setMessage(Component.empty().append(name).append(": ").append(format.apply(min + this.value * (max - min))));
			}

			@Override
			protected void applyValue() {
				change.accept((float) (min + this.value * (max - min)));
			}
		};
		slider.setTooltip(Tooltip.create(Component.translatable(key + ".description")));
		this.ends.put(slider, Stream.of(min, max).map(end -> (Component) Component.empty().append(name).append(": ").append(format.apply(end))).toList());
		return this.addRenderableWidget(slider);
	}

	/** With one decimal, written as in the language of the mod's words. */
	protected static String seconds(double value) {
		String text = String.format(java.util.Locale.ROOT, "%.1f s", value);
		return SaberLanguage.GERMAN.equals(SaberLanguage.effective()) ? text.replace('.', ',') : text;
	}

	protected static String percent(double value) {
		return Math.round(value * 100.0) + " %";
	}

	protected Button button(int column, int row, Component label, Supplier<Boolean> action) {
		return this.addRenderableWidget(Button.builder(label, b -> action.get()).bounds(this.column(column), this.row(row), this.columnWide, 20).build());
	}

	/** A short text block (wrapped) at a row, in quiet words. */
	protected void note(GuiGraphicsExtractor graphics, Component text, int row) {
		graphics.textWithWordWrap(this.font, text, this.left + 10, this.row(row) + 4, this.wide - 20, QUIET);
	}

	protected void closeButton() {
		this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.done"), b -> this.onClose())
				.bounds(this.left + this.wide - 110, this.top + this.high - 28, 100, 20)
				.build());
	}

	/** One of the areas at the left, or a language: what it looks like is drawn for all of them together. */
	private static final class AreaButton extends Button {
		private AreaButton(int x, int y, int width, int height, Component message, OnPress onPress) {
			super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		}
	}
}
