package com.phiro.sabercraft.client.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import com.phiro.sabercraft.character.Outfit;
import com.phiro.sabercraft.client.ImmersionConfig;
import com.phiro.sabercraft.client.music.SaberMusic;
import com.phiro.sabercraft.client.music.StarWarsMusic;
import com.phiro.sabercraft.client.music.StoryMusic;
import com.phiro.sabercraft.client.music.UserMusic;

/**
 * The music, only on this client. Since Phase 8 there are two modes with separate settings: the
 * SaberCraft music (on or off, its own volume, crossfade length, your own files, all as before),
 * and the Star Wars mode, which plays music files you provide, with its own volume, crossfade,
 * switches for fights and exploration, and a list of the tracks found and the files missing.
 * Since Phase 9 it also shows where the track playing now comes from (a planet, the character
 * you play, or the plain folder) and which planets and characters have files of their own.
 */
public class MusicMenuScreen extends SaberMenuScreen {
	public MusicMenuScreen() {
		super(Component.translatable("sabercraft.menu.music.title"));
	}

	@Override
	protected Tab tab() {
		return Tab.MUSIC;
	}

	@Override
	protected void initPanel() {
		ImmersionConfig config = ImmersionConfig.get();
		this.cycle(0, 0, "sabercraft.option.music_mode", List.of(ImmersionConfig.MODE_SABERCRAFT, ImmersionConfig.MODE_STARWARS), config.musicMode,
				v -> Component.translatable("sabercraft.music.mode." + v), v -> {
					config.musicMode = v;
					ImmersionConfig.save();
					this.rebuildWidgets();
				});
		this.toggle(1, 0, "sabercraft.option.music", config.music, v -> {
			config.music = v;
			ImmersionConfig.save();
		});

		if (config.starWarsMode()) {
			this.initStarWars(config);
		} else {
			this.initSaberCraft(config);
		}

		// Phase 34: the voices of the second chapter, in both music modes.
		this.slider(config.starWarsMode() ? 1 : 0, 4, "sabercraft.option.voice_volume", 0.0F, 1.0F, config.voiceVolume, SaberMenuScreen::percent, v -> {
			config.voiceVolume = v;
			ImmersionConfig.save();
		});

		this.closeButton();
	}

	private void initSaberCraft(ImmersionConfig config) {
		this.slider(0, 1, "sabercraft.option.music_volume", 0.0F, 1.0F, config.musicVolume, SaberMenuScreen::percent, v -> {
			config.musicVolume = v;
			ImmersionConfig.save();
		});
		this.slider(1, 1, "sabercraft.option.music_crossfade", 0.5F, 10.0F, config.musicCrossfadeSeconds,
				v -> String.format(java.util.Locale.ROOT, "%.1f s", v), v -> {
					config.musicCrossfadeSeconds = v;
					ImmersionConfig.save();
				});
		this.toggle(0, 2, "sabercraft.option.music_user_files", config.musicUserFiles, v -> {
			config.musicUserFiles = v;
			ImmersionConfig.save();
		});
		this.button(1, 2, Component.translatable("sabercraft.menu.music.folder"), () -> {
			UserMusic.scan();
			Util.getPlatform().openPath(UserMusic.folder());
			return true;
		});
		// Phase 10: a short piece after a won fight and when you fall.
		this.toggle(0, 3, "sabercraft.option.music_stingers", config.musicStingers, v -> {
			config.musicStingers = v;
			ImmersionConfig.save();
		});
		// Phase 14: music while flying a starship.
		this.toggle(1, 3, "sabercraft.option.music_flight", config.musicFlight, v -> {
			config.musicFlight = v;
			ImmersionConfig.save();
		});
	}

	private void initStarWars(ImmersionConfig config) {
		this.slider(0, 1, "sabercraft.option.starwars_volume", 0.0F, 1.0F, config.starWarsVolume, SaberMenuScreen::percent, v -> {
			config.starWarsVolume = v;
			ImmersionConfig.save();
		});
		this.toggle(1, 1, "sabercraft.option.starwars_crossfade", config.starWarsCrossfade, v -> {
			config.starWarsCrossfade = v;
			ImmersionConfig.save();
		});
		this.toggle(0, 2, "sabercraft.option.starwars_combat", config.starWarsCombat, v -> {
			config.starWarsCombat = v;
			ImmersionConfig.save();
		});
		this.toggle(1, 2, "sabercraft.option.starwars_exploration", config.starWarsExploration, v -> {
			config.starWarsExploration = v;
			ImmersionConfig.save();
		});
		this.toggle(0, 3, "sabercraft.option.starwars_character_themes", config.starWarsCharacterThemes, v -> {
			config.starWarsCharacterThemes = v;
			ImmersionConfig.save();
		});
		// Phase 14: your files in flight/ and space_battle/ while flying.
		this.toggle(0, 4, "sabercraft.option.music_flight", config.musicFlight, v -> {
			config.musicFlight = v;
			ImmersionConfig.save();
		});
		int half = (this.columnWide - 4) / 2;
		var folder = this.button(1, 3, Component.translatable("sabercraft.menu.music.starwars.folder"), () -> {
			StarWarsMusic.scan();
			Util.getPlatform().openPath(StarWarsMusic.folder());
			return true;
		});
		folder.setWidth(half);
		folder.setTooltip(Tooltip.create(Component.translatable("sabercraft.menu.music.starwars.note")));
		this.addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.translatable("sabercraft.menu.music.starwars.reload"), b -> {
					StarWarsMusic.scan();
					this.rebuildWidgets();
				})
				.bounds(this.column(1) + half + 4, this.row(3), half, 20)
				.tooltip(Tooltip.create(Component.translatable("sabercraft.menu.music.starwars.reload.description")))
				.build());
	}

	@Override
	protected void extractPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		if (ImmersionConfig.get().starWarsMode()) {
			this.extractStarWars();
			return;
		}

		Identifier piece = SaberMusic.currentPiece();
		SaberMusic.Mood mood = SaberMusic.mood();
		Component now = StoryMusic.has() ? Component.translatable("sabercraft.menu.music.chapter") : piece == null || mood == null
				? Component.translatable("sabercraft.menu.music.silent")
				: Component.translatable("sabercraft.menu.music.now", Component.translatable("sabercraft.music.mood." + mood.folder()),
						piece.getPath().startsWith("user_music/") ? Component.translatable("sabercraft.music.own")
								: Component.translatable("sabercraft.music.piece." + piece.getPath().substring("music.".length())));
		this.look.words(now, this.column(1) + 4, this.row(4) + 6, this.columnWide - 4, WARM);
		this.note(graphics, Component.translatable("sabercraft.menu.music.note"), 5);
	}

	/**
	 * What plays now and where it comes from, how many tracks each situation has (or that they
	 * are missing), which planets and characters have their own files, and problems.
	 */
	private void extractStarWars() {
		int x0 = this.left + 10;
		int across = this.wide - 20;
		float y = this.row(5);
		List<String> problems = StarWarsMusic.problems();
		Component trouble = Component.translatable("sabercraft.menu.music.starwars.problems", String.join(", ", problems));

		if (StarWarsMusic.total() == 0) {
			// (Nothing there yet: how to begin, instead of a list of everything that is missing.)
			y = this.look.block(Component.translatable("sabercraft.menu.music.starwars.empty"), x0, y, across, 36.0F, BAD) + 3.0F;

			if (!problems.isEmpty()) {
				this.look.words(trouble, x0, y, across, BAD);
			}

			return;
		}

		Optional<StarWarsMusic.Track> track = StarWarsMusic.currentTrack();
		StarWarsMusic.Situation situation = StarWarsMusic.situation();
		Component now = Component.translatable(StoryMusic.has() ? "sabercraft.menu.music.chapter" : "sabercraft.menu.music.silent");

		if (!StoryMusic.has() && track.isPresent() && situation != null) {
			now = Component.empty().append(Component.translatable("sabercraft.menu.music.now", Component.translatable("sabercraft.music.situation." + situation.folder()),
					Component.literal(track.get().name()))).append(" ").append(source(StarWarsMusic.currentSource()));
		}

		this.look.words(now, x0, y, across, WARM);
		y += 11;
		int index = 0;

		// The plain folders, three to a line.
		for (StarWarsMusic.Situation each : StarWarsMusic.Situation.values()) {
			List<StarWarsMusic.Track> tracks = StarWarsMusic.tracks(each);
			Component name = Component.translatable("sabercraft.music.situation." + each.folder());
			Component line = tracks.isEmpty() ? Component.translatable("sabercraft.menu.music.starwars.missing", name)
					: Component.translatable("sabercraft.menu.music.starwars.count", name, tracks.size());
			this.look.words(line, x0 + index % 3 * (across / 3), y + index / 3 * 9, across / 3 - 4, tracks.isEmpty() ? 0xFFB98A7C : FINE);
			index++;
		}

		y += (index + 2) / 3 * 9 + 1;

		// Planets and characters with files of their own.
		List<String> own = new ArrayList<>();

		for (String planet : StarWarsMusic.PLANETS) {
			int count = StarWarsMusic.contextCount("planet/" + planet);

			if (count > 0) {
				own.add(Component.translatable("sabercraft.planet." + planet).getString() + " " + count);
			}
		}

		for (Outfit character : Outfit.CHARACTERS) {
			int count = StarWarsMusic.contextCount("character/" + character.id().getPath());

			if (count > 0) {
				own.add(Component.translatable(character.translationKey()).getString() + " " + count);
			}
		}

		this.look.words(own.isEmpty() ? Component.translatable("sabercraft.menu.music.starwars.context.none")
				: Component.translatable("sabercraft.menu.music.starwars.context", String.join(", ", own)), x0, y, across, own.isEmpty() ? QUIET : TEXT);

		if (!problems.isEmpty()) {
			this.look.words(trouble, x0, y + 11, across, BAD);
		}
	}

	/** "(Hoth)", "(Vader)", "(theme of Vader)", or "(general)". */
	private static Component source(StarWarsMusic.Source source) {
		Component name = switch (source.kind()) {
			case "planet" -> Component.translatable("sabercraft.planet." + source.id());
			case "character", "theme" -> Outfit.CHARACTERS.stream()
					.filter(o -> o.id().getPath().equals(source.id())).findFirst()
					.<Component>map(o -> Component.translatable(o.translationKey())).orElse(Component.literal(source.id()));
			default -> Component.empty();
		};
		return Component.translatable("sabercraft.menu.music.starwars.source." + (source.kind().isEmpty() ? "general" : source.kind()), name);
	}
}
