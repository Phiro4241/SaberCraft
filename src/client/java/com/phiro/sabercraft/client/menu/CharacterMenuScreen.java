package com.phiro.sabercraft.client.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;

import com.phiro.sabercraft.character.Outfit;
import com.phiro.sabercraft.client.blade.BladeStyles;
import com.phiro.sabercraft.client.character.CharacterConfig;
import com.phiro.sabercraft.client.character.CustomProfiles;
import com.phiro.sabercraft.client.character.OutfitClient;
import com.phiro.sabercraft.client.saber.SaberHilts;
import com.phiro.sabercraft.client.select.SaberSelection;
import com.phiro.sabercraft.saber.SaberVariant;

/**
 * The character: your own skin, a film character, an original outfit over your skin, or an outfit
 * file of your own, with a preview of your character. Built-in outfits and characters are shown to
 * other players with the mod; your own files only to you. Each outfit suggests a saber, which can
 * be taken over for the sword in hand; picking a film character does that right away, and hilt,
 * color and style can still be changed afterwards in the saber menu.
 *
 * <p>Since Phase 9 the characters are a grid of cards: each card shows the name, the blade color
 * and the fighting style, and the column on the right shows the profile of the chosen one (side
 * of the Force, hilt, color, style) under the preview.
 */
public class CharacterMenuScreen extends SaberMenuScreen {
	private static final int CARD_GAP = 2;
	/** How many rows of cards there are at most. */
	private static final int CARD_ROWS = 6;
	/** How large the cards are, and how much higher than the smallest the page is: as there is room. */
	private int cardWide;
	private int cardHigh;
	private int gridWide;
	private int more;
	/** Phase 26: the width of the random button beside the two lists. */
	private static final int RANDOM_WIDTH = 42;
	private static final int DONE_WIDTH = 92;
	/** Which list is shown: the film characters (Phase 8) or the original outfits. Kept while the game runs. */
	private static boolean showCharacters = true;
	private final List<Choice> choices = new ArrayList<>();
	private Component status = Component.empty();
	private Button suggestButton;
	private @Nullable AbstractWidget sizeButton;

	private record Choice(String value, AbstractWidget button) {
	}

	public CharacterMenuScreen() {
		super(Component.translatable("sabercraft.menu.character.title"));
	}

	@Override
	protected Tab tab() {
		return Tab.CHARACTER;
	}

	@Override
	protected void initPanel() {
		this.choices.clear();
		OutfitClient.reloadCharacterSkins();
		CustomProfiles.reload();
		this.cardWide = Math.clamp(Math.round(this.wide * 0.29F), 95, 150);
		this.more = Math.max(0, this.high - 236);
		this.cardHigh = Math.clamp(22 + this.more / CARD_ROWS, 22, 30);
		this.gridWide = 2 * this.cardWide + CARD_GAP;
		// Phase 26: the two lists and, beside them, a random pick from the list shown.
		int half = (this.gridWide - RANDOM_WIDTH - 4) / 2;
		Button charactersTab = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.character.characters"), b -> this.showList(true))
				.bounds(this.left + 10, this.top + 20, half, 20)
				.tooltip(Tooltip.create(Component.translatable("sabercraft.menu.character.characters.description")))
				.build());
		Button outfitsTab = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.character.outfits"), b -> this.showList(false))
				.bounds(this.left + 12 + half, this.top + 20, half, 20)
				.tooltip(Tooltip.create(Component.translatable("sabercraft.menu.character.outfits.description")))
				.build());
		this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.random"), b -> this.randomPick(RandomSource.create()))
				.bounds(this.left + 10 + this.gridWide - RANDOM_WIDTH, this.top + 20, RANDOM_WIDTH, 20)
				.tooltip(Tooltip.create(Component.translatable(showCharacters ? "sabercraft.menu.character.random.description"
						: "sabercraft.menu.character.random_outfit.description")))
				.build());
		charactersTab.active = !showCharacters;
		outfitsTab.active = showCharacters;
		this.look.choose(showCharacters ? charactersTab : outfitsTab, true);

		int slot = 0;
		this.addCard(null, "", Component.translatable("sabercraft.outfit.none"), Component.translatable("sabercraft.outfit.none.description"), slot++);

		for (Outfit outfit : showCharacters ? Outfit.CHARACTERS : Outfit.OUTFITS) {
			this.addCard(outfit, outfit.id().toString(), Component.translatable(outfit.translationKey()),
					Component.translatable(outfit.translationKey() + ".description"), slot++);
		}

		if (!showCharacters) {
			this.addFileChoice(this.cardX(slot), this.cardY(slot));
			slot++;
			this.addProfileChoice(this.cardX(slot), this.cardY(slot));
		}

		int right = this.rightX();
		int rightWidth = this.rightWidth();
		this.suggestButton = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.character.take_saber"), b -> this.takeSaber())
				.bounds(right, this.top + 184 + this.more, rightWidth, 20)
				.tooltip(Tooltip.create(Component.translatable("sabercraft.menu.character.take_saber.description")))
				.build());
		// Only for small characters (Yoda): drawn at their size or at the normal size.
		this.sizeButton = this.addRenderableWidget(CycleButton.booleanBuilder(Component.translatable("sabercraft.menu.on"), Component.translatable("sabercraft.menu.off"), CharacterConfig.get().characterSize)
				.withTooltip(v -> Tooltip.create(Component.translatable("sabercraft.option.character_size.description")))
				.create(right, this.top + 162 + this.more, rightWidth, 20, Component.translatable("sabercraft.option.character_size"), (button, v) -> {
					CharacterConfig.get().characterSize = v;
					CharacterConfig.save();
				}));

		int bottom = this.top + this.high - 26;
		this.addRenderableWidget(CycleButton.booleanBuilder(Component.translatable("sabercraft.menu.on"), Component.translatable("sabercraft.menu.off"), CharacterConfig.get().showOtherOutfits)
				.withTooltip(v -> Tooltip.create(Component.translatable("sabercraft.option.show_other_outfits.description")))
				.create(this.left + 10, bottom, this.wide - 20 - 80 - DONE_WIDTH - 4, 20, Component.translatable("sabercraft.option.show_other_outfits"), (button, v) -> {
					CharacterConfig.get().showOtherOutfits = v;
					CharacterConfig.save();
				}));
		// The folder for your own files: character skins or outfit files, matching the list.
		this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.character.folder"),
						b -> Util.getPlatform().openPath(showCharacters ? OutfitClient.characterFolder() : OutfitClient.folder()))
				.bounds(this.left + this.wide - 10 - DONE_WIDTH - 4 - 76, bottom, 76, 20)
				.tooltip(Tooltip.create(Component.translatable(showCharacters ? "sabercraft.menu.character.folder.characters" : "sabercraft.outfit.file.description")))
				.build());
		this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.done"), b -> this.onClose())
				.bounds(this.left + this.wide - 10 - DONE_WIDTH, bottom, DONE_WIDTH, 20)
				.build());
	}

	private int cardX(int slot) {
		return this.left + 10 + slot % 2 * (this.cardWide + CARD_GAP);
	}

	private int cardY(int slot) {
		return this.top + 44 + slot / 2 * (this.cardHigh + CARD_GAP);
	}

	private int rightX() {
		return this.left + 10 + this.gridWide + 8;
	}

	private int rightWidth() {
		return this.left + this.wide - 10 - this.rightX();
	}

	private void showList(boolean characters) {
		showCharacters = characters;
		this.status = Component.empty();
		this.rebuildWidgets();
	}

	/** Files of your own: one button that steps through them. */
	private void addFileChoice(int x, int y) {
		List<String> files = OutfitClient.ownFiles();

		if (files.isEmpty()) {
			Button none = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.outfit.file.none"), b -> {})
					.bounds(x, y, this.cardWide, this.cardHigh)
					.tooltip(Tooltip.create(Component.translatable("sabercraft.outfit.file.description")))
					.build());
			none.active = false;
		} else {
			String current = CharacterConfig.get().outfit;
			String start = current.startsWith(OutfitClient.FILE_PREFIX) ? current.substring(OutfitClient.FILE_PREFIX.length()) : files.getFirst();
			CycleButton<String> fileButton = this.addRenderableWidget(CycleButton.builder((String name) -> Component.literal(name), files.contains(start) ? start : files.getFirst())
					.withValues(files)
					.withTooltip(v -> Tooltip.create(Component.translatable("sabercraft.outfit.file.description")))
					.displayOnlyValue()
					.create(x, y, this.cardWide, this.cardHigh, Component.translatable("sabercraft.outfit.file"),
							(button, name) -> OutfitClient.choose(OutfitClient.FILE_PREFIX + name)));
			this.choices.add(new Choice(OutfitClient.FILE_PREFIX, fileButton));
		}
	}

	/**
	 * Character profiles of your own (Phase 10, {@code config/sabercraft/profiles/*.json}): one
	 * button that steps through them. Choosing one also brings its saber along, like a character.
	 */
	private void addProfileChoice(int x, int y) {
		List<CustomProfiles.Profile> profiles = CustomProfiles.all();

		if (profiles.isEmpty()) {
			Button none = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.profile.none"), b -> {})
					.bounds(x, y, this.cardWide, this.cardHigh)
					.tooltip(Tooltip.create(Component.translatable("sabercraft.profile.description")))
					.build());
			none.active = false;
			return;
		}

		String current = CharacterConfig.get().outfit;
		CustomProfiles.Profile start = OutfitClient.profile(current).orElse(profiles.getFirst());
		CycleButton<CustomProfiles.Profile> button = this.addRenderableWidget(
				CycleButton.builder((CustomProfiles.Profile profile) -> Component.literal(profile.name()), start)
						.withValues(profiles)
						.withTooltip(v -> Tooltip.create(Component.translatable("sabercraft.profile.description")))
						.displayOnlyValue()
						.create(x, y, this.cardWide, this.cardHigh, Component.translatable("sabercraft.profile"), (b, profile) -> this.chooseProfile(profile)));
		this.choices.add(new Choice(OutfitClient.PROFILE_PREFIX, button));
	}

	/** Chooses a profile of your own, for the button and for tests. */
	public void chooseProfile(CustomProfiles.Profile profile) {
		OutfitClient.choose(OutfitClient.PROFILE_PREFIX + profile.key());
		this.status = Component.empty();

		if (profile.saber() != null && this.minecraft.player != null && SaberSelection.saberHand(this.minecraft.player) != null) {
			this.takeSaber();
		}
	}

	private void addCard(@Nullable Outfit outfit, String value, Component name, Component description, int slot) {
		Button button = this.addRenderableWidget(new Card(this.cardX(slot), this.cardY(slot), this.cardWide, this.cardHigh, name, outfit, b -> {
			OutfitClient.choose(value);
			this.status = Component.empty();

			// A film character brings its saber along, when one is in hand.
			if (this.chosen().filter(Outfit::character).isPresent() && this.minecraft.player != null
					&& SaberSelection.saberHand(this.minecraft.player) != null) {
				this.takeSaber();
			}
		}));
		button.setTooltip(Tooltip.create(description));
		this.choices.add(new Choice(value, button));
	}

	/**
	 * Phase 26: a random character from the list shown (the film characters, or the original
	 * outfits), never the one worn now; it is put on as if its card were clicked (a film character
	 * brings its saber along when one is in hand). Not in a story (the menu is the story's then, and
	 * the server keeps the story's look anyway). Returns the outfit chosen, or null.
	 */
	public @Nullable Outfit randomPick(RandomSource random) {
		if (lockedInStory(Tab.CHARACTER)) {
			this.status = Component.translatable("sabercraft.menu.story.locked_tab");
			return null;
		}

		List<Outfit> list = showCharacters ? Outfit.CHARACTERS : Outfit.OUTFITS;
		String current = CharacterConfig.get().outfit;
		List<Outfit> others = list.stream().filter(o -> !o.id().toString().equals(current)).toList();
		Outfit pick = (others.isEmpty() ? list : others).get(random.nextInt((others.isEmpty() ? list : others).size()));
		OutfitClient.choose(pick.id().toString());
		this.status = Component.translatable("sabercraft.menu.character.random_chosen", Component.translatable(pick.translationKey()));

		if (pick.character() && this.minecraft != null && this.minecraft.player != null && SaberSelection.saberHand(this.minecraft.player) != null) {
			this.takeSaber();
		}

		return pick;
	}

	private Optional<Outfit> chosen() {
		return OutfitClient.builtIn(CharacterConfig.get().outfit);
	}

	/** The saber of the chosen character, outfit or profile of your own. */
	private Optional<SaberVariant> chosenSaber() {
		String current = CharacterConfig.get().outfit;
		return this.chosen().map(Outfit::suggested).or(() -> OutfitClient.profile(current).map(CustomProfiles.Profile::saber));
	}

	private void takeSaber() {
		Optional<SaberVariant> saber = this.chosenSaber();
		InteractionHand hand = this.minecraft.player == null ? null : SaberSelection.saberHand(this.minecraft.player);

		if (saber.isEmpty() || hand == null) {
			this.status = Component.translatable("sabercraft.customize.no_saber");
			return;
		}

		this.status = switch (SaberSelection.apply(this.minecraft, hand, saber.get())) {
			case SENT, CREATIVE -> Component.translatable("sabercraft.menu.character.saber_taken");
			case UNSUPPORTED -> Component.translatable("sabercraft.customize.unsupported");
			case NO_SABER -> Component.translatable("sabercraft.customize.no_saber");
		};
	}

	@Override
	public void tick() {
		Optional<Outfit> outfit = this.chosen();
		this.suggestButton.active = this.chosenSaber().isPresent() && this.minecraft.player != null && SaberSelection.saberHand(this.minecraft.player) != null;

		if (this.sizeButton != null) {
			this.sizeButton.visible = outfit.isPresent() && outfit.get().scale() != 1.0F;
		}
	}

	@Override
	protected void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		String current = CharacterConfig.get().outfit;

		for (Choice choice : this.choices) {
			boolean selected = choice.value().equals(OutfitClient.FILE_PREFIX) || choice.value().equals(OutfitClient.PROFILE_PREFIX)
					? current.startsWith(choice.value()) : choice.value().equals(current);

			if (selected) {
				AbstractWidget button = choice.button();
				this.look.round(button);
			}
		}

		// Your character, turning towards the mouse like in the inventory.
		int right = this.rightX();
		int rightWidth = this.rightWidth();
		int previewTop = this.top + 20;
		int previewBottom = this.top + 104 + this.more;
		this.look.well(right, previewTop, right + rightWidth, previewBottom);

		if (this.minecraft.player != null) {
			InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, this.real(right), this.real(previewTop), this.real(right + rightWidth), this.real(previewBottom),
					this.real(Math.min(36.0 + this.more * 0.42, rightWidth * 0.5)), 0.0625F, this.real(mouseX), this.real(mouseY), this.minecraft.player);
		}

		// The profile of the chosen character or outfit.
		Optional<Outfit> outfit = this.chosen();
		Optional<CustomProfiles.Profile> profile = OutfitClient.profile(current);
		Component name = outfit.<Component>map(o -> Component.translatable(o.translationKey()))
				.or(() -> profile.map(p -> Component.literal(p.name())))
				.orElse(current.startsWith(OutfitClient.FILE_PREFIX) ? Component.literal(current.substring(OutfitClient.FILE_PREFIX.length()))
						: Component.translatable("sabercraft.outfit.none"));
		graphics.centeredText(this.font, name, right + rightWidth / 2, previewBottom + 4, TITLE);
		int y = previewBottom + 16;

		if (outfit.isPresent()) {
			Outfit chosen = outfit.get();
			SaberVariant saber = chosen.suggested();

			if (chosen.side() != Outfit.Side.NONE) {
				this.look.words(Component.translatable(chosen.side().translationKey()), right, y, rightWidth, sideColor(chosen.side()));
				y += 11;
			}

			this.look.words(Component.translatable("sabercraft.menu.character.hilt", SaberHilts.get(saber.hilt()).displayName()), right, y, rightWidth, QUIET);
			y += 11;
			graphics.fill(right, y + 1, right + 7, y + 8, 0xFF000000 | BladeStyles.get(saber.color()).glowColor());
			this.look.words(Component.translatable("sabercraft.color." + saber.color().getPath()), right + 10, y, rightWidth - 10, QUIET);
			y += 11;

			if (chosen.scale() == 1.0F) {
				this.look.words(Component.translatable("sabercraft.menu.character.style", Component.translatable("sabercraft.style." + saber.style().getPath())), right, y, rightWidth, QUIET);
			}

			if (chosen.character() && OutfitClient.hasOwnSkin(chosen)) {
				this.look.block(Component.translatable("sabercraft.menu.character.own_skin", chosen.id().getPath() + ".png"), this.left + 10, this.underCards(), this.rightX() - this.left - 16,
						this.top + this.high - 30 - this.underCards(), FINE);
			}
		} else if (profile.isPresent()) {
			// A profile of your own (Phase 10): its side and saber, like a character.
			CustomProfiles.Profile chosen = profile.get();

			if (chosen.side() != Outfit.Side.NONE) {
				this.look.words(Component.translatable(chosen.side().translationKey()), right, y, rightWidth, sideColor(chosen.side()));
				y += 11;
			}

			if (chosen.saber() != null) {
				SaberVariant saber = chosen.saber();
				this.look.words(Component.translatable("sabercraft.menu.character.hilt", SaberHilts.get(saber.hilt()).displayName()), right, y, rightWidth, QUIET);
				y += 11;
				graphics.fill(right, y + 1, right + 7, y + 8, 0xFF000000 | BladeStyles.get(saber.color()).glowColor());
				this.look.words(Component.translatable("sabercraft.color." + saber.color().getPath()), right + 10, y, rightWidth - 10, QUIET);
				y += 11;
				this.look.words(Component.translatable("sabercraft.menu.character.style", Component.translatable("sabercraft.style." + saber.style().getPath())), right, y, rightWidth, QUIET);
			} else {
				this.look.block(Component.translatable("sabercraft.profile.no_saber"), right, y, rightWidth, this.top + 181 + this.more - y, QUIET);
			}
		} else {
			this.look.block(Component.translatable(current.startsWith(OutfitClient.FILE_PREFIX) ? "sabercraft.outfit.file.description" : "sabercraft.outfit.none.description"), right, y, rightWidth,
					this.top + 181 + this.more - y, QUIET);
		}

		if (!this.status.getString().isEmpty()) {
			// Under the cards only, so it never runs into the buttons of the right column.
			this.look.block(this.status, this.left + 10, this.underCards(), this.rightX() - this.left - 16, this.top + this.high - 30 - this.underCards(), WARM);
		}
	}

	@Override
	public boolean chooseForTest(int number) {
		if (number >= this.choices.size()) {
			return false;
		}

		CharacterConfig.get().outfit = this.choices.get(number).value();
		return true;
	}

	/** Where the cards end. */
	private int underCards() {
		return this.top + 45 + CARD_ROWS * (this.cardHigh + CARD_GAP);
	}

	private static int sideColor(Outfit.Side side) {
		return switch (side) {
			case LIGHT -> 0xFF80B8FF;
			case DARK -> 0xFFFF6A5A;
			case GREY -> 0xFFD8D8D8;
			case NONE -> QUIET;
		};
	}

	/**
	 * One card of the grid: the name, and below it the blade color as a small swatch with the
	 * fighting style. The name stays the button's message (narration, tests).
	 */
	private static final class Card extends Button {
		private final @Nullable Outfit outfit;

		private Card(int x, int y, int wide, int high, Component name, @Nullable Outfit outfit, OnPress onPress) {
			super(x, y, wide, high, name, onPress, DEFAULT_NARRATION);
			this.outfit = outfit;
		}

		@Override
		protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
			this.extractDefaultSprite(graphics);
			MenuLook look = MenuLook.now();
			int x = this.getX() + 4;

			if (look == null) {
				return;
			}

			if (this.outfit == null) {
				look.words(this.getMessage(), x, this.getY() + (this.getHeight() - 8) / 2, this.getWidth() - 7, TITLE);
				return;
			}

			int y = this.getY() + (this.getHeight() - 20) / 2;
			look.words(this.getMessage(), x, y + 1, this.getWidth() - 7, TITLE);
			SaberVariant saber = this.outfit.suggested();
			int swatch = 0xFF000000 | BladeStyles.get(saber.color()).glowColor();
			graphics.fill(x, y + 12, x + 6, y + 18, swatch);
			look.words(Component.translatable("sabercraft.style." + saber.style().getPath()), x + 9, y + 11, this.getWidth() - 16, QUIET);
		}
	}
}
