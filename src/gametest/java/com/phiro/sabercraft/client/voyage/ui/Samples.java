package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

import com.phiro.sabercraft.voyage.Places;

/** Development tool, Phase 34: the chapter's screens filled with something to look at. */
final class Samples {
	private Samples() {
	}

	static Sheet sheet(String name, String how, SheetPreview host) {
		return switch (name) {
			case "icons" -> new IconSheet();
			// (card:m7 or card:m7+m6 = the one before was just finished; card:~m8.fell = words between two scenes)
			case "card" -> {
				CompoundTag tag = new CompoundTag();
				String[] parts = how.split("\\+");

				if (how.startsWith("~")) {
					tag.putString("words", how.substring(1));
				} else {
					tag.putString("quest", parts[0]);
					tag.putInt("number", Integer.parseInt(parts[0].substring(1)));
					tag.putString("done", parts.length > 1 ? parts[1] : "");
				}

				yield new StoryCard(tag, true, () -> {
				});
			}
			case "hud" -> new HudSheet(how);
			case "talk" -> new TalkSheet(how);
			case "chart", "journal", "finds", "abilities", "looks" -> {
				host.state(state(how));
				Book.told(chart(how));

				if (name.equals("chart")) {
					ChartLand.now();
				}

				yield Book.page(name);
			}
			case "shop" -> {
				host.state(state("some"));
				yield new ShopSheet(shop(how.isEmpty() ? "nilo" : how));
			}
			case "game" -> GameSheet.of(game(how));
			case "chapters" -> new ChaptersSheet(chapters(how), how.startsWith("in") ? "inside" : "choose");
			case "read" -> new ReadSheet("pad." + (how.isEmpty() ? "1" : how));
			default -> throw new IllegalArgumentException("no sheet " + name);
		};
	}

	/** {@code new}: nothing begun; {@code first}: in the middle of the first; {@code mid}: in the middle of the second; {@code in}: within it; {@code title}: on the title screen. */
	private static ChaptersSheet.Link chapters(String how) {
		String[] names = {"Im Schatten der Tenebris", "Turmfalke", "Kleider machen Sturmtruppen", "Herz aus Feuer", "Die Entdeckung", "Nachtschatten"};
		CompoundTag first = new CompoundTag();
		boolean fresh = how.equals("new");
		first.putBoolean("known", true);
		first.putBoolean("saved", !fresh);
		first.putInt("mission", how.endsWith("first") ? 2 : 5);
		first.putInt("missions", 6);
		first.putIntArray("completed", fresh ? new int[0] : how.endsWith("first") ? new int[] {0, 1} : new int[] {0, 1, 2, 3, 4, 5});
		first.putBoolean("finished", !fresh && !how.equals("first") && !how.equals("infirst"));
		first.putBoolean("active", how.equals("infirst"));
		first.putString("objective", how.equals("infirst") ? "Ziel: Finde einen Weg in den Zellentrakt, ohne dass dich jemand bemerkt." : "");
		CompoundTag second = new CompoundTag();
		boolean begun = !fresh && !how.endsWith("first") && !how.equals("done1");
		second.putBoolean("started", begun);
		second.putBoolean("in", how.startsWith("in") && !how.equals("infirst"));
		second.putInt("day", 3);
		second.putLong("ticks", 131_000L);
		second.putString("replay", how.equals("inagain") ? "m1" : "");
		ListTag main = new ListTag();

		for (int i = 1; i <= 10; i++) {
			CompoundTag one = new CompoundTag();
			one.putString("id", "m" + i);
			one.putInt("number", i);
			one.putBoolean("open", begun && i <= 4);
			one.putBoolean("done", begun && i < 4);
			main.add(one);
		}

		second.put("main", main);
		return new ChaptersSheet.Link() {
			@Override
			public CompoundTag first() {
				return first;
			}

			@Override
			public CompoundTag second() {
				return second;
			}

			@Override
			public void act(int chapter, String what, String text, List<String> before) {
				System.out.println("chapter " + chapter + ": " + what + " " + text + " " + before);

				if (what.equals("difficulty")) {
					(chapter == 1 ? first : second).putString("difficulty", text);
				}
			}

			@Override
			public String mission(int number) {
				return names[number];
			}

			@Override
			public void page(String which) {
				System.out.println("page " + which);
			}

			@Override
			public String world() {
				return how.startsWith("title") || how.equals("empty") ? "Neue Welt" : null;
			}

			@Override
			public boolean known() {
				return !how.equals("empty");
			}

			@Override
			public List<Rail.Entry> rail() {
				return this.world() != null ? List.of() : com.phiro.sabercraft.client.menu.MenuPages.entries(how.equals("infirst"), how.startsWith("in") && !how.equals("infirst"));
			}

			@Override
			public void area(String id) {
				System.out.println("area " + id);
			}

			@Override
			public List<String> journal() {
				return List.of("Kestrel glaubt, dass der Spion noch lebt. Seine letzte Nachricht kam aus dem Datentrakt der Tenebris.", "Dax hat uns an Bord gebracht.", "Auf dem Falken: Mira hat mir von Nachtschatten erzählt. Mehr als das Wort weiß sie auch nicht.");
			}
		};
	}

	/** {@code router1}: the game and its level; {@code wreck}: the board. */
	private static CompoundTag game(String how) {
		CompoundTag tag = new CompoundTag();
		char last = how.charAt(how.length() - 1);
		boolean level = Character.isDigit(last);
		String game = level ? how.substring(0, how.length() - 1) : how;
		boolean board = game.equals("board");
		tag.putString("game", game);
		tag.putString("id", board ? "wreck" : "sample." + game);
		tag.putInt("level", level ? last - '0' : 1);
		tag.put("known", list("belts", "cups", "log", "scorch", "boat", "ramp", "crust"));
		return tag;
	}

	private static ListTag list(String... words) {
		ListTag list = new ListTag();
		List.of(words).forEach(word -> list.add(StringTag.valueOf(word)));
		return list;
	}

	/** Somewhere in the middle of the story ({@code new}: at its beginning; {@code all}: everything found). */
	static CompoundTag state(String how) {
		CompoundTag state = new CompoundTag();
		boolean all = how.startsWith("all");
		boolean fresh = how.startsWith("new");
		state.putBoolean("in", true);
		state.putBoolean("started", true);
		state.putString("tracked", "m1");
		List<String> flags = new ArrayList<>(fresh ? List.of("falcon.landed") : List.of("falcon.landed", "has.lamp", "up.lamp", "has.speeder", "up.speeder.grip", "skill.echo", "skill.push", "skill.pull", "up.wide",
				"up.push2", "got.shell.1", "got.shell.2", "got.shell.5", "got.shell.7", "got.pad.1", "got.pad.6", "got.part.kenobi", "got.part.tano", "got.crystal.blue", "got.crystal.purple", "got.lamp.1",
				"got.lamp.3", "got.view.1", "own.outfit.scout", "paint.2", "paint.3"));

		if (all) {
			for (String kind : List.of("shell", "pad", "part", "crystal", "core", "lamp", "view")) {
				FindsSheet.all(kind).forEach(id -> flags.add("got." + id));
			}

			com.phiro.sabercraft.voyage.Skills.all().forEach(skill -> flags.add(skill.id()));
			com.phiro.sabercraft.voyage.Wardrobe.HILTS.forEach(id -> flags.add("got.part." + id));
			com.phiro.sabercraft.voyage.Wardrobe.OUTFITS.forEach(id -> flags.add("own.outfit." + id));

			for (int i = 0; i < 9; i++) {
				flags.add("paint." + i);
			}
		}

		state.put("flags", list(flags.toArray(String[]::new)));
		CompoundTag counts = new CompoundTag();
		counts.putInt("credits", fresh ? 0 : 236);
		counts.putInt("resonance", fresh ? 0 : 14);
		state.put("counts", counts);
		ListTag quests = new ListTag();
		quests.add(quest("m1", 1, "goal.m1.crew", "kestrel", "mira", "dax"));

		if (!fresh) {
			quests.add(quest("s1", 0, "goal.m1.crew"));
			CompoundTag done = quest("s2", 0, "");
			done.putString("stage", "done");
			quests.add(done);
		}

		state.put("quests", quests);

		// Somewhere in particular, with what was decided there: "at m6.lamp c2.lamp.lit".
		if (how.startsWith("at ")) {
			String[] words = how.substring(3).split(" ");
			com.phiro.sabercraft.voyage.StoryCheck.tell(com.phiro.sabercraft.voyage.StoryCheck.at(words[0], java.util.Arrays.copyOfRange(words, 1, words.length)), state);
		}

		state.put("journal", fresh ? list() : list("rumour.1", "rumour.5"));
		state.put("places", all ? list(Places.all().stream().map(Places.Place::id).toArray(String[]::new)) : fresh ? list("keelhaven") : list("keelhaven", "uppertown", "oldquay", "lighthouse", "saltflats", "farms", "mistwharf"));
		state.put("people", fresh ? list() : list("kestrel", "mira", "sefa", "juna", "bexa", "nilo", "wenna"));
		CompoundTag finds = new CompoundTag();
		finds.putIntArray("keelhaven", new int[] {3, 7});
		finds.putIntArray("uppertown", new int[] {2, 2});
		finds.putIntArray("oldquay", new int[] {1, 4});
		finds.putIntArray("lighthouse", new int[] {1, 3});
		finds.putIntArray("saltflats", new int[] {0, 4});
		finds.putIntArray("farms", new int[] {1, 4});
		finds.putIntArray("mistwharf", new int[] {0, 3});
		finds.putIntArray("wilds", new int[] {1, 6});
		state.put("finds", finds);
		return state;
	}

	private static CompoundTag quest(String id, int number, String goal, String... parts) {
		CompoundTag quest = new CompoundTag();
		quest.putString("id", id);
		quest.putInt("number", number);
		quest.putString("stage", "crew");

		if (!goal.isEmpty()) {
			quest.putString("goal", goal);
		}

		ListTag list = new ListTag();

		for (int i = 0; i < parts.length; i++) {
			CompoundTag part = new CompoundTag();
			part.putString("key", goal + "." + parts[i]);
			part.putBoolean("done", i == 0);
			list.add(part);
		}

		quest.put("parts", list);
		return quest;
	}

	private static CompoundTag shop(String trader) {
		CompoundTag shop = new CompoundTag();
		shop.putString("trader", trader);
		shop.putString("says", "shop." + trader + ".first");
		shop.putInt("credits", 96);
		ListTag wares = new ListTag();

		for (com.phiro.sabercraft.voyage.Shops.Ware ware : com.phiro.sabercraft.voyage.Shops.wares(trader)) {
			CompoundTag one = new CompoundTag();
			one.putString("id", ware.id());
			one.putInt("price", ware.price());
			one.putString("icon", ware.icon());
			one.putBoolean("had", wares.size() == 1);
			wares.add(one);
		}

		shop.put("wares", wares);
		return shop;
	}

	static CompoundTag chart(String how) {
		CompoundTag chart = new CompoundTag();
		boolean night = how.contains("night");
		chart.putDouble("hour", night ? 20.5 : 15.3);
		chart.putFloat("tide", night ? 1.0F : 0.0F);
		chart.putString("place", "planet");
		StringBuilder walked = new StringBuilder("0".repeat(Places.CELLS * Places.CELLS / 4));

		if (!how.startsWith("new")) {
			for (int i = 14; i < 34; i++) {
				walked.setCharAt((i + 24 * Places.CELLS) / 4, 'f');
				walked.setCharAt((20 + i * Places.CELLS) / 4, 'f');
			}
		}

		chart.putString("walked", walked.toString());

		if (how.contains("fight")) {
			chart.putString("refused", "map.travel.enemies");
		}

		ListTag ways = new ListTag();

		for (Places.Place place : Places.all()) {
			CompoundTag way = new CompoundTag();
			way.putString("id", place.id());
			way.putBoolean("low", List.of("saltflats", "wreck", "ribvalley", "trench", "choir", "gauge9", "mistwharf").contains(place.id()));
			ways.add(way);
		}

		chart.put("ways", ways);
		ListTag marks = new ListTag();
		marks.add(mark("ship", "", 318, 224));
		marks.add(mark("main", "m1", 470, 230));

		if (!how.startsWith("new")) {
			marks.add(mark("speeder", "", 330, 420));
			marks.add(mark("side", "s1", 556, 410));
			marks.add(mark("person", "who.sefa", 300, 250));
			marks.add(mark("person", "who.juna", 280, 240));
			marks.add(mark("person", "who.bexa", 262, 262));
			marks.add(mark("person", "who.nilo", 268, 258));
			marks.add(mark("person", "who.wenna", 474, 236));
			marks.add(mark("hint", "", 230, 300));
			marks.add(mark("hint", "", 190, 220));
		}

		chart.put("marks", marks);
		return chart;
	}

	private static CompoundTag mark(String kind, String id, double x, double z) {
		CompoundTag mark = new CompoundTag();
		mark.putString("kind", kind);
		mark.putString("id", id);
		mark.putDouble("x", x);
		mark.putDouble("y", 85.0);
		mark.putDouble("z", z);
		return mark;
	}

	/** All signs, large and small. */
	/** A conversation: {@code ask}, {@code say}, {@code radio}, {@code scene}. */
	private static final class TalkSheet extends Sheet {
		private final String how;

		TalkSheet(String how) {
			this.how = how;
		}

		@Override
		protected void draw() {
			String words = switch (this.how) {
				case "say" -> "Ich habe das Licht nicht ausgemacht. Ich habe nur niemandem gesagt, dass es aus war. Das ist ein Unterschied, auf den ich zweiundzwanzig Jahre lang bestanden habe.";
				case "radio" -> "Die Flut steigt in einer Stunde. Ich sage das nur, weil du dann nasse Füße hast und ich die Matten.";
				case "scene" -> "Draußen zieht jemand ein Boot über Kies, das es seit Jahren nicht mehr gibt.";
				default -> "Und was willst du hier? Der Hafen hat seit dem Frühjahr niemanden mehr gebraucht.";
			};
			List<HudArt.Offer> offers = this.how.equals("ask") ? List.of(new HudArt.Offer("Eine Werkstatt. Und jemanden, der keine Fragen stellt.", false),
					new HudArt.Offer("Ich suche ein Boot.", true), new HudArt.Offer("Das Lied. Woher kennst du das Lied, das du eben gesummt hast, als du dachtest, es hört keiner zu?", false),
					new HudArt.Offer("Nichts. Schon gut.", false)) : List.of();
			boolean radio = this.how.equals("radio");
			HudArt.talk(this.ink, new HudArt.Talk(radio ? "Kom: M31" : "Ilka Brenn", radio ? 0xE8C860 : 0xE8B868, radio, this.how.equals("scene"), words, radio ? 60 : 999, offers,
					new float[] {0.0F, 0.0F, 1.0F, 0.0F}, radio ? -1.0F : 40.0F, 1.0F), this.time);
		}
	}

	/** What stands over the world while one walks: {@code goals}, {@code title}, {@code voices}, {@code hold}. */
	private static final class HudSheet extends Sheet {
		private final String how;

		HudSheet(String how) {
			this.how = how;
		}

		@Override
		protected void draw() {
			HudArt.goals(this.ink, "Aschenflut", "Sprich mit den Leuten am Kai und finde heraus, wer das Boot zuletzt gesehen hat.",
					List.of("Die Hafenmeisterin", "Der Fischer am Ende der langen Mole", "Jemand im Lampenkeller"), new boolean[] {true, false, false},
					Math.clamp(1.0F - (this.time - 0.6F) * 0.5F, 0.0F, 1.0F), this.time);
			float in = Math.clamp(this.time, 0.0F, 1.0F);

			switch (this.how) {
				case "title" -> {
					HudArt.title(this.ink, "Der Leuchtturm", "Ein Licht, das niemand mehr anzündet.", in, this.time);
					HudArt.toast(this.ink, "chart", "Entdeckt", "Der alte Kai", 0.0F, 0.0F, in, this.time);
				}
				case "long" -> HudArt.title(this.ink, "Zwischen den Lampen der Nacht und dem Meer", "Mission 3. Zwei Leute am Ende der Mole, und keiner von beiden will zuerst reden.", in, this.time);
				case "voices" -> {
					float y = HudArt.radio(this.ink, "M31", "Ich will nicht drängen. Aber die Flut ist schneller als du, und sie hat bessere Laune.", 0xE8C860, 9.0F, in, this.time);
					HudArt.radio(this.ink, "Kom", "Verstanden.", 0x8CC0FF, y, in, this.time);
					HudArt.bark(this.ink, this.ink.width * 0.42F, this.ink.height * 0.4F, List.of("Heute Nacht kommt Nebel.", "Merk es dir."), 1.0F);
					HudArt.bark(this.ink, 20.0F, this.ink.height * 0.75F, List.of("Frischer als dein Mantel!"), 0.6F);
					HudArt.gain(this.ink, "credits", "+120 Credits", Sheet.LAMP, this.ink.height - 70.0F, in, this.time);
					HudArt.gain(this.ink, "resonance", "+1 Resonanz", Sheet.TEAL, this.ink.height - 85.0F, in, this.time);
				}
				default -> {
					HudArt.prompt(this.ink, "Rechte Maustaste", "Lampe entzünden", true, 0.63F);
					HudArt.marker(this.ink, this.ink.width * 0.3F, this.ink.height * 0.4F, true, "84 m", 0.85F, this.time, false);
					HudArt.marker(this.ink, this.ink.width - 16.0F, this.ink.height * 0.5F, false, "212 m", 0.7F, this.time, true);
					HudArt.low(this.ink, "Halte [H], um die Handlampe zu heben. Im Nebel hält sie manches fern.", in, 0.0F);
					HudArt.toast(this.ink, "done", "Aufgabe erledigt", "Vierzig Fässer, ein Loch und die Frage, wer es gebohrt hat", 0.0F, 0.0F, in, this.time);
				}
			}
		}
	}

	private static final class IconSheet extends Glass {
		@Override
		protected void draw() {
			this.dim(1.0F);
			this.panel(900.0F, 500.0F);
			List<String> names = new ArrayList<>(Icons.namesForTest());
			float w = (this.px1 - this.px0 - 30.0F) / 13.0F;

			for (int i = 0; i < names.size(); i++) {
				float x = this.px0 + 18.0F + i % 13 * w;
				float y = this.py0 + 14.0F + i / 13 * 46.0F;
				Icons.draw(this.ink, names.get(i), x, y, 24.0F, Ink.tone(SALT, 1.0F), this.time);
				Icons.draw(this.ink, names.get(i), x + 30.0F, y + 10.0F, 11.0F, Ink.tone(LAMP, 1.0F), this.time);
				this.ink.text(names.get(i).replace("skill.", "s.").replace("up.", "u."), x, y + 28.0F, Ink.tone(DIM, 1.0F), SMALL);
			}

			this.dial(this.px1 - 40.0F, this.py1 - 40.0F, 22.0F, 20.5F, 1.0F);
			this.dial(this.px1 - 90.0F, this.py1 - 30.0F, 9.0F, 9.0F, 0.0F);
			this.lamp(this.px1 - 120.0F, this.py1 - 30.0F, 2.5F, 1.0F);
			this.lamp(this.px1 - 130.0F, this.py1 - 30.0F, 2.5F, 0.0F);
			this.button("a", "Zurück zum Schiff", this.px0 + 20.0F, this.py1 - 36.0F, this.px0 + 130.0F, this.py1 - 19.0F, true, () -> {
			});
			this.button("b", "Reisen", this.px0 + 140.0F, this.py1 - 36.0F, this.px0 + 210.0F, this.py1 - 19.0F, false, () -> {
			});
			this.keys(this.px1 - 160.0F, this.py1 - 16.0F, "ESC", "Schließen", "TAB", "Seite");
		}
	}
}
