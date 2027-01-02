package com.phiro.sabercraft.client.menu;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import com.phiro.sabercraft.client.ship.ShipClient;
import com.phiro.sabercraft.client.ship.ShipPreview;
import com.phiro.sabercraft.network.ShipStatusPayload;
import com.phiro.sabercraft.ship.ShipType;

/**
 * The hangar of the SaberCraft menu (Phase 11). On the left every starship as a card; ships not
 * yet flyable would be shown as planned (since Phase 13 every ship can be flown). On the right the chosen ship large and turning
 * (drag it with the mouse), what it is and how it flies. The buttons call the ship to you, climb
 * straight in, or send it back to the hangar. All of them are requests the server checks, as
 * {@code /sabercraft ship}.
 */
public class ShipMenuScreen extends SaberMenuScreen {
	private static final int CARD_HEIGHT = 30;
	/** How large the cards and the turning ship are: as the page has room. */
	private int cardWide;
	private int previewLeft;
	private int previewWide;
	private int previewHigh;

	private static ShipType lastChosen = ShipType.XWING;

	private ShipType chosen = lastChosen;
	private final List<Card> cards = new ArrayList<>();
	private @Nullable Button call;
	private @Nullable Button fly;
	private @Nullable Button dismiss;
	/** Phase 14: walk aboard (ships with an interior). */
	private @Nullable Button aboard;
	private float yaw = 210.0F;
	private float pitch = 18.0F;
	private long lastFrame = Util.getMillis();
	private final long opened = Util.getMillis();
	private boolean dragging;

	public ShipMenuScreen() {
		super(Component.translatable("sabercraft.ship.menu.title"));
	}

	@Override
	protected Tab tab() {
		return Tab.SHIPS;
	}

	@Override
	protected void initPanel() {
		this.cards.clear();
		this.cardWide = Math.clamp(Math.round(this.wide * 0.44F), 150, 220);
		this.previewLeft = 10 + this.cardWide + 10;
		this.previewWide = this.wide - 10 - this.previewLeft;
		this.previewHigh = 92 + Math.max(0, this.high - 236) * 3 / 4;
		int buttonWide = (this.previewWide - 2) / 3;
		int y = this.top + 22;

		for (ShipType type : ShipType.ALL) {
			Button card = new CardButton(this.left + 10, y, this.cardWide, Component.translatable(type.translationKey()), b -> this.choose(type));
			card.setTooltip(Tooltip.create(description(type)));
			this.cards.add(new Card(type, this.addRenderableWidget(card)));
			y += CARD_HEIGHT + 3;
		}

		int x = this.left + this.previewLeft;
		int buttons = this.top + this.high - 28;
		this.call = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.ship.menu.call"), b -> this.send("call"))
				.bounds(x, buttons, buttonWide, 20).build());
		this.fly = this.look.warm(this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.ship.menu.fly"), b -> this.send("board"))
				.bounds(x + buttonWide + 1, buttons, buttonWide, 20).build()));
		this.dismiss = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.ship.menu.dismiss"), b -> this.send("dismiss"))
				.bounds(x + 2 * (buttonWide + 1), buttons, buttonWide, 20).build());
		this.aboard = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.ship.menu.aboard"), b -> this.send("interior"))
				.bounds(this.left + 10, this.top + this.high - 24, this.cardWide, 20).build());
		this.updateButtons();
	}

	private void choose(ShipType type) {
		this.chosen = type;
		lastChosen = type;
		this.updateButtons();
	}

	private void send(String action) {
		ShipClient.command(action, this.chosen);

		// Climbing in from the menu: straight to the cockpit (or aboard).
		if (action.equals("board") || action.equals("interior")) {
			this.onClose();
		}
	}

	private void updateButtons() {
		ShipStatusPayload status = ShipClient.status();
		boolean usable = ShipClient.serverSupports() && status != null && status.enabled() && this.chosen.available();
		boolean out = status != null && status.ship().equals(this.chosen.id());

		if (this.call != null) {
			this.call.active = usable;
			this.call.setTooltip(Tooltip.create(Component.translatable("sabercraft.ship.menu.call.tooltip")));
		}

		if (this.fly != null) {
			this.fly.active = usable;
			this.fly.setTooltip(Tooltip.create(Component.translatable("sabercraft.ship.menu.fly.tooltip")));
		}

		if (this.dismiss != null) {
			this.dismiss.active = ShipClient.serverSupports() && out;
		}

		if (this.aboard != null) {
			boolean interior = com.phiro.sabercraft.ship.ShipFeatures.of(this.chosen).interior() != null;
			this.aboard.visible = interior;
			// Bug fix 2026-11-14: no need to call the ship first; the server calls it if needed.
			this.aboard.active = usable && this.minecraft != null && this.minecraft.level != null
					&& !com.phiro.sabercraft.interior.ShipInteriors.isInterior(this.minecraft.level);
			this.aboard.setTooltip(Tooltip.create(Component.translatable("sabercraft.ship.menu.aboard.tooltip")));
		}
	}

	@Override
	public void tick() {
		this.updateButtons();
	}

	@Override
	protected boolean pressed(MouseButtonEvent event, boolean twice) {
		if (this.inPreview(event.x(), event.y())) {
			this.dragging = true;
			return true;
		}

		return super.pressed(event, twice);
	}

	@Override
	protected boolean dragged(MouseButtonEvent event, double dx, double dy) {
		if (this.dragging) {
			this.yaw += (float) dx * 2.0F;
			this.pitch = Math.clamp(this.pitch + (float) dy, -40.0F, 60.0F);
			return true;
		}

		return super.dragged(event, dx, dy);
	}

	@Override
	protected boolean released(MouseButtonEvent event) {
		this.dragging = false;
		return super.released(event);
	}

	private boolean inPreview(double x, double y) {
		int x0 = this.left + this.previewLeft;
		int y0 = this.top + 22;
		return x >= x0 && x < x0 + this.previewWide && y >= y0 && y < y0 + this.previewHigh;
	}

	@Override
	protected void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		long now = Util.getMillis();
		float seconds = Math.min(0.1F, (now - this.lastFrame) / 1000.0F);
		this.lastFrame = now;

		if (!this.dragging) {
			this.yaw += seconds * 15.0F;
		}

		ShipStatusPayload status = ShipClient.status();

		for (Card card : this.cards) {
			Button button = card.button();
			graphics.blitSprite(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, com.phiro.sabercraft.SaberCraft.id("ship/" + card.type().id()), button.getX() + 3, button.getY() + 3, 24, 24);

			int color = card.type().available() ? TEXT : QUIET;
			this.look.words(Component.translatable(card.type().translationKey()), button.getX() + 31, button.getY() + 6, this.cardWide - 34, color);
			Component note = !card.type().available() ? Component.translatable("sabercraft.ship.menu.planned")
					: status != null && status.ship().equals(card.type().id()) ? Component.translatable("sabercraft.ship.menu.out")
					: Component.translatable("sabercraft.ship.menu.ready");
			this.look.words(note, button.getX() + 31, button.getY() + 17, this.cardWide - 34, card.type().available() ? FINE : WARM);

			if (card.type() == this.chosen) {
				this.look.round(button);
			}
		}

		// The big ship, its S-foils opening and closing.
		int x0 = this.left + this.previewLeft;
		int y0 = this.top + 22;
		this.look.well(x0, y0, x0 + this.previewWide, y0 + this.previewHigh);

		if (this.chosen.available()) {
			float cycle = ((now - this.opened) / 1000.0F) % 8.0F;
			float foils = Mth.clamp(cycle < 4.0F ? cycle - 1.0F : 7.0F - cycle, 0.0F, 1.0F);
			ShipPreview.draw(graphics, this.chosen, foils, this.yaw, this.pitch, this.real(x0 + 2), this.real(y0 + 2), this.real(x0 + this.previewWide - 2),
					this.real(y0 + this.previewHigh - 2));
		} else {
			graphics.centeredText(this.font, Component.translatable("sabercraft.ship.menu.planned"), x0 + this.previewWide / 2, y0 + this.previewHigh / 2 - 4,
					WARM);
		}

		int y = y0 + this.previewHigh + 4;
		this.look.words(Component.translatable(this.chosen.translationKey()), x0, y, this.previewWide, TITLE);
		this.look.block(description(this.chosen), x0, y + 11, this.previewWide, this.top + this.high - 31 - (y + 11), TEXT);
		int stateY = this.top + 22 + ShipType.ALL.size() * (CARD_HEIGHT + 3) + 4;
		this.look.block(this.state(status), this.left + 10, stateY, this.previewLeft - 20, this.top + this.high - (this.aboard != null && this.aboard.visible ? 26 : 7) - stateY, WARM);
	}

	private Component state(@Nullable ShipStatusPayload status) {
		if (!ShipClient.serverSupports() || status == null) {
			return Component.translatable("sabercraft.ship.menu.unsupported");
		}

		if (!status.enabled()) {
			return Component.translatable("sabercraft.ship.disabled");
		}

		return Component.translatable("sabercraft.ship.menu.hint");
	}

	static Component description(ShipType type) {
		return Component.translatable("ship.sabercraft." + type.id() + ".description");
	}

	/** Whether the call button can be pressed, for tests. */
	public boolean callActive() {
		return this.call != null && this.call.active;
	}

	/** Chooses a ship as a click on its card would, for tests. */
	public void chooseForTest(ShipType type) {
		this.choose(type);
	}

	@Override
	public boolean chooseForTest(int number) {
		if (number >= ShipType.ALL.size()) {
			return false;
		}

		this.choose(ShipType.ALL.get(number));
		return true;
	}

	/** A card of the hangar: only its frame is drawn by the button, icon and text come on top. */
	private static final class CardButton extends Button {
		private CardButton(int x, int y, int wide, Component message, OnPress onPress) {
			super(x, y, wide, CARD_HEIGHT, message, onPress, DEFAULT_NARRATION);
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
			this.extractDefaultSprite(graphics);
		}
	}

	private record Card(ShipType type, Button button) {
	}
}
