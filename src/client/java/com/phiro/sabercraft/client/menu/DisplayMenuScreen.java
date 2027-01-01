package com.phiro.sabercraft.client.menu;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.lang.SaberLanguage;

/**
 * Phase 34: the language of all of SaberCraft as the first thing on a page of its own, each choice a
 * button of its own (words, subtitles and voices change together, at once); below it what else
 * concerns the stories' words: how fast they appear, the marker of the goal, how bright dark
 * places are. Open everywhere, also in the middle of a chapter.
 */
public class DisplayMenuScreen extends SaberMenuScreen {
	public DisplayMenuScreen() {
		super(Component.translatable("sabercraft.menu.display.title"));
	}

	@Override
	protected Tab tab() {
		return Tab.DISPLAY;
	}

	@Override
	protected void initPanel() {
		int third = (this.wide - 20 - 8) / 3;
		List<String> codes = List.of(SaberLanguage.GERMAN, SaberLanguage.ENGLISH, SaberLanguage.AUTO);

		for (int i = 0; i < codes.size(); i++) {
			String code = codes.get(i);
			Button button = this.addRenderableWidget(Button.builder(Component.translatable("sabercraft.menu.story.language." + code), b -> {
				SaberLanguage.set(code);
				this.rebuildWidgets();
			}).bounds(this.left + 10 + i * (third + 4), this.row(0) + 14, third, 20).build());
			boolean on = code.equals(SaberLanguage.setting());
			this.look.choose(button, on);
			button.active = !on;
		}

		ImmersionConfig config = ImmersionConfig.get();
		this.cycle(0, 4, "sabercraft.option.story_text_speed", List.of(0, 1, 2), Mth.clamp(config.storyTextSpeed, 0, 2),
				v -> Component.translatable("sabercraft.menu.story.speed." + v), v -> {
					config.storyTextSpeed = v;
					ImmersionConfig.save();
				});
		this.toggle(1, 4, "sabercraft.option.story_marker", config.storyMarker, v -> {
			config.storyMarker = v;
			ImmersionConfig.save();
		});
		// Phase 27: brightens the story's darkening (emergency lights, alarm, failing lights).
		// Phase 31: and "Maximal", which also lifts the dark places of the story's ships.
		this.cycle(0, 5, "sabercraft.option.story_brightness", List.of(0, 1, 2, ImmersionConfig.STORY_BRIGHTNESS_MAX),
				Mth.clamp(config.storyBrightness, 0, ImmersionConfig.STORY_BRIGHTNESS_MAX),
				v -> Component.translatable("sabercraft.menu.story.brightness." + v), v -> {
					config.storyBrightness = v;
					ImmersionConfig.save();
				});

		if (!config.shipInteriorDetail) {
			this.button(1, 5, Component.translatable("sabercraft.menu.story.detail_on"), () -> {
				config.shipInteriorDetail = true;
				ImmersionConfig.save();
				this.rebuildWidgets();
				return true;
			});
		}

		this.closeButton();
	}

	@Override
	protected void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		this.look.over(Component.translatable("sabercraft.option.language"), this.left + 10, this.left + this.wide - 10, this.row(0) + 2);
		graphics.textWithWordWrap(this.font, Component.translatable("sabercraft.menu.display.language"), this.left + 10, this.row(0) + 40, this.wide - 20, QUIET);
		this.look.over(Component.translatable("sabercraft.menu.display.story"), this.left + 10, this.left + this.wide - 10, this.row(4) - 13);
	}
}
