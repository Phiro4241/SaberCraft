package com.phiro.sabercraft.voyage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.voyage.fight.Healing;

/**
 * Phase 34: the traders of the coast: {@code Shops.open(s, "nilo")}, or {@code <<do shop.nilo>>} in a
 * conversation. What each sells is a table; it changes with what has happened. What one has is
 * shown as had, never sold twice. The words are {@code ware.<id>}, {@code ware.<id>.about} and
 * {@code shop.<trader>.*}.
 */
public final class Shops implements Feature {
	/** What comes of buying it. */
	private enum Kind {
		/** Had once and for all: the flag {@link Ware#gives}. */
		ONCE,
		/** Used up at once or taken along, again and again. */
		AGAIN,
		/** A rumour: the next one nobody has told yet. */
		RUMOUR
	}

	/**
	 * @param gives the flag it sets (ONCE)
	 * @param icon  its sign on the screen
	 * @param when  from when on it lies there, null: always
	 */
	public record Ware(String id, int price, Kind kind, String gives, String icon, @Nullable Cond when) {
		boolean had(VoyageSession s) {
			return this.kind == Kind.ONCE && s.has(this.gives);
		}
	}

	private static final Map<String, List<Ware>> TRADERS = new LinkedHashMap<>();
	/** What the landlord knows: the text {@code rumour.<n>}, and when it is no news any more. */
	private static final String[] RUMOURS = {"!at.gauge9", "!at.cove", "!got.lamp.3", "!look.town.roofs.3", "!look.farms.table2", "!got.crystal.mute", "!got.crystal.white", "!got.shell.9"};

	static {
		trader("nilo",
				again("oil", 8, "oil", null),
				hilt("rey", 95, null),
				hilt("crossguard", 150, "done:m4"),
				hilt("dark_lord", 160, "done:m7"),
				once("up.call", 120, "up.call", "comlink", "done:m2"),
				again("bacta", 18, "bacta", null));
		trader("bexa",
				outfit("wanderer", 55, null),
				outfit("scout", 70, null),
				outfit("sentinel", 85, "done:m2"),
				outfit("twilight", 110, "done:m4"),
				outfit("shadow", 120, "done:m6"),
				once("up.lamp", 85, "up.lamp", "lamp", null),
				once("up.lamp2", 130, "up.lamp2", "lamp", "done:m3"),
				again("bacta", 18, "bacta", null));
		trader("juna",
				once("up.speeder.engine", 150, "up.speeder.engine", "engine", "has.speeder"),
				once("up.speeder.grip", 110, "up.speeder.grip", "grip", "has.speeder"),
				once("up.speeder.shield", 130, "up.speeder.shield", "shield", "has.speeder"),
				paint(1, 30, null), paint(2, 30, null), paint(3, 30, null), paint(4, 35, "done:m3"), paint(5, 35, "done:m3"));
		trader("marl",
				again("drink.1", 4, "drink", null),
				again("drink.2", 5, "drink", null),
				again("drink.3", 3, "drink", null),
				new Ware("rumour", 12, Kind.RUMOUR, "", "rumour", null));
		trader("ansa",
				again("bacta", 12, "bacta", null),
				once("bacta.2", 90, "bacta.case.2", "bacta", null),
				once("bacta.3", 150, "bacta.case.3", "bacta", "bacta.case.2"));
		trader("hesk",
				once("map.town", 40, "map.town", "map", null),
				once("map.basin", 60, "map.basin", "map", "done:m2"),
				once("map.heights", 60, "map.heights", "map", "done:m2"));

		for (String trader : TRADERS.keySet()) {
			Hooks.on("shop." + trader, s -> open(s, trader));
		}
	}

	private static void trader(String id, Ware... wares) {
		TRADERS.put(id, List.of(wares));
	}

	private static Ware once(String id, int price, String gives, String icon, @Nullable String when) {
		return new Ware(id, price, Kind.ONCE, gives, icon, when == null ? null : Cond.of(when));
	}

	private static Ware again(String id, int price, String icon, @Nullable String when) {
		return new Ware(id, price, Kind.AGAIN, "", icon, when == null ? null : Cond.of(when));
	}

	private static Ware hilt(String id, int price, @Nullable String when) {
		return once("hilt." + id, price, "got.part." + id, "part", when);
	}

	private static Ware outfit(String id, int price, @Nullable String when) {
		return once("outfit." + id, price, "own.outfit." + id, "cloak", when);
	}

	private static Ware paint(int number, int price, @Nullable String when) {
		return once("paint." + number, price, "paint." + number, "paint", when);
	}

	/** Who trades (for the checks). */
	public static java.util.Set<String> traders() {
		return TRADERS.keySet();
	}

	/** What something is for: the heading it lies under ({@code shop.group.<group>}). */
	public static String group(String id) {
		String use = use(id);
		return switch (use) {
			case "oil", "glass" -> "lamp";
			case "vial", "bag" -> "heal";
			default -> use;
		};
	}

	/** How it is used ({@code shop.how.<use>}). */
	public static String use(String id) {
		return switch (id) {
			case "oil" -> "oil";
			case "up.lamp", "up.lamp2" -> "glass";
			case "up.call" -> "help";
			case "bacta" -> "vial";
			case "rumour" -> "news";
			default -> id.startsWith("bacta.") ? "bag" : id.startsWith("up.speeder.") ? "speeder" : id.substring(0, id.indexOf('.'));
		};
	}

	public static List<Ware> wares(String trader) {
		return TRADERS.getOrDefault(trader, List.of());
	}

	/** Opens a trader's wares. */
	public static void open(VoyageSession s, String trader) {
		if (!TRADERS.containsKey(trader)) {
			SaberCraft.LOGGER.warn("Voyage: no trader {}", trader);
			return;
		}

		s.data(At.class, At::new).trader = trader;
		s.open("shop", tag(s, trader, hello(s, trader)));
	}

	/** Who one stands before. */
	private static final class At {
		String trader = "";
	}

	/** What they say when one comes: the last of {@code shop.<trader>.after.<m1...m10>} that fits, the first time {@code shop.<trader>.first}. */
	private static String hello(VoyageSession s, String trader) {
		String key = "shop." + trader + ".";

		if (!s.has(key + "met")) {
			s.set(key + "met");
			return key + "first";
		}

		int visit = s.add(key + "visits", 1);

		for (int i = 10; i >= 1; i--) {
			if (s.has("done:m" + i) || VoyageProgress.DONE.equals(s.progress().quests.get("m" + i))) {
				if (Script.has(key + "after.m" + i) && visit % 2 == 1) {
					return key + "after.m" + i;
				}
			}
		}

		return key + "again." + (visit / 2 % 2 + 1);
	}

	private static CompoundTag tag(VoyageSession s, String trader, String says) {
		CompoundTag tag = new CompoundTag();
		tag.putString("trader", trader);
		tag.putString("says", says);
		tag.putInt("credits", s.count("credits"));
		ListTag list = new ListTag();

		for (Ware ware : wares(trader)) {
			if (ware.when != null && !ware.when.test(s) && !ware.had(s)) {
				continue;
			}

			CompoundTag one = new CompoundTag();
			one.putString("id", ware.id);
			one.putInt("price", ware.price);
			one.putString("icon", ware.icon);
			one.putBoolean("had", ware.had(s));
			String no = useless(s, ware);

			if (no != null) {
				one.putString("no", no);
			}

			list.add(one);
		}

		tag.put("wares", list);
		return tag;
	}

	/** Why it would be money thrown away (a text key), or null. */
	private static @Nullable String useless(VoyageSession s, Ware ware) {
		return switch (ware.id) {
			case "bacta" -> s.count("bacta") >= Healing.most(s) ? "shop.no.bacta" : null;
			case "oil" -> !s.has("has.lamp") ? "shop.no.lamp" : Lamps.ember(s) > 0.97F ? "shop.no.oil" : null;
			case "rumour" -> rumour(s) == 0 ? "shop.no.rumour" : null;
			default -> null;
		};
	}

	private static int rumour(VoyageSession s) {
		for (int i = 0; i < RUMOURS.length; i++) {
			boolean news = RUMOURS[i].startsWith("!at.") ? !s.progress().places.contains(RUMOURS[i].substring(4)) : Cond.of(RUMOURS[i]).test(s);

			if (news && !s.progress().journal.contains("rumour." + (i + 1))) {
				return i + 1;
			}
		}

		return 0;
	}

	/** Buys something of a trader. Returns the text key of what they say. */
	static String buy(VoyageSession s, String trader, String id) {
		Ware ware = wares(trader).stream().filter(one -> one.id.equals(id)).findFirst().orElse(null);
		String key = "shop." + trader + ".";

		if (ware == null || ware.had(s) || ware.when != null && !ware.when.test(s)) {
			return key + "again.1";
		}

		String no = useless(s, ware);

		if (no != null) {
			return no;
		}

		if (s.count("credits") < ware.price) {
			return key + "poor";
		}

		s.add("credits", -ware.price);
		s.sound("voyage.ui_coin", null, 0.7F, 1.0F);
		int sold = s.add(key + "sold", 1);

		switch (ware.kind) {
			case ONCE -> {
				s.set(ware.gives);

				if (ware.id.startsWith("bacta.")) {
					s.count("bacta.max", Integer.parseInt(ware.id.substring(6)));
					s.count("bacta", Healing.most(s));
				}
			}
			case RUMOUR -> {
				int n = rumour(s);
				s.note("rumour." + n);
				return "note.rumour." + n;
			}
			case AGAIN -> {
				switch (ware.id) {
					case "bacta" -> s.count("bacta", Math.min(Healing.most(s), s.count("bacta") + 1));
					case "oil" -> Lamps.fill(s, 1.0F);
					default -> {
						// (A drink: warm from inside.)
						s.player().setHealth(s.player().getMaxHealth());
						return "ware." + ware.id + ".then";
					}
				}
			}
		}

		return key + "sold." + ((sold - 1) % 3 + 1);
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		if (!action.equals("buy")) {
			return false;
		}

		String trader = s.data(At.class, At::new).trader;

		if (!trader.isEmpty() && !s.filming()) {
			String says = buy(s, trader, text);
			s.cue("shop", tag(s, trader, says));
		}

		return true;
	}

	/** Everything the traders sell once, and what it costs together (for the checks). */
	public static int worth() {
		List<Ware> all = new ArrayList<>();
		TRADERS.values().forEach(all::addAll);
		return all.stream().filter(ware -> ware.kind == Kind.ONCE).mapToInt(Ware::price).sum();
	}
}
