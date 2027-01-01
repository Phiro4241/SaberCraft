package com.phiro.sabercraft.client.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;

import com.phiro.sabercraft.client.lang.SaberLanguage;
import com.phiro.sabercraft.client.story.StoryClient;
import com.phiro.sabercraft.client.voyage.VoyageClient;
import com.phiro.sabercraft.client.voyage.ui.Chapters;
import com.phiro.sabercraft.client.voyage.ui.Rail;
import com.phiro.sabercraft.client.voyage.ui.Sheets;

/**
 * Phase 34: the areas of SaberCraft's menu, as they stand at its left side: what there is depends on
 * where one is (in a world of one's own, in the first chapter, in the second one). Nothing but
 * what can be opened now is offered.
 */
public final class MenuPages {
	private MenuPages() {
	}

	public static List<Rail.Entry> entries() {
		return entries(StoryClient.active(), VoyageClient.active());
	}

	/** What there is within the first chapter, within the second, or in neither. */
	public static List<Rail.Entry> entries(boolean first, boolean second) {
		List<Rail.Entry> list = new ArrayList<>();
		add(list, false, "story", "story");

		if (second) {
			add(list, false, "chart", "chart");
			add(list, false, "journal", "journal");
			add(list, false, "abilities", "abilities");
			add(list, false, "looks", "looks");
			add(list, false, "finds", "finds");
		} else if (first) {
			add(list, false, "journal", "journal");
		} else {
			add(list, false, "saber", "saber");
			add(list, false, "combat", "abilities");
			add(list, false, "character", "looks");
			add(list, false, "blaster", "blaster");
			add(list, false, "droids", "droids");
			add(list, false, "ships", "ships");
		}

		add(list, true, "display", "display");

		if (!first && !second) {
			add(list, true, "space", "space");
		}

		add(list, true, "music", "music");
		add(list, true, "sound", "sound");
		add(list, true, "graphics", "graphics");
		return list;
	}

	private static void add(List<Rail.Entry> list, boolean settings, String id, String icon) {
		list.add(new Rail.Entry(id, icon, settings, true));
	}

	public static void open(String id) {
		Minecraft client = Minecraft.getInstance();

		switch (id) {
			case "story" -> client.gui.setScreen(Chapters.screen(null));
			case "chart", "abilities", "looks", "finds" -> Sheets.book(id);
			case "journal" -> {
				if (VoyageClient.active()) {
					Sheets.book(id);
				} else {
					client.gui.setScreen(Chapters.page("journal"));
				}
			}
			default -> SaberMenuScreen.open(client, SaberMenuScreen.Tab.valueOf(id.toUpperCase(Locale.ROOT)));
		}
	}

	/** Whether SaberCraft's words (and voices) are German now. */
	public static boolean german() {
		return SaberLanguage.effective().startsWith("de");
	}

	/** The language of all of SaberCraft from now on: words, subtitles and voices; {@code then}: what shows words is built again. */
	public static void speak(boolean german, Runnable then) {
		if (german() != german || SaberLanguage.setting().equals(SaberLanguage.AUTO)) {
			SaberLanguage.set(german ? SaberLanguage.GERMAN : SaberLanguage.ENGLISH);
		}

		then.run();
	}
}
