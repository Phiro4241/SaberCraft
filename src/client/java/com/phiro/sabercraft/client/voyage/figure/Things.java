package com.phiro.sabercraft.client.voyage.figure;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.InteriorScene;
import com.phiro.sabercraft.client.interior.tiles.Folk2Tiles;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.interior.tiles.PeopleTiles;

/**
 * Phase 34: what people hold. A thing is made round the middle of the fist: y runs along the thumb
 * (a pole stands that way), z along the fingers (a barrel points there), +x is the palm's side of
 * the right hand. {@code a+b} is {@code a} in the right hand and {@code b} in the left.
 */
final class Things {
	/** How the arm holds a thing while nothing is done with it. */
	enum Hold {
		/** In the hanging hand. */
		DOWN,
		/** In the hand before the body, the forearm level (a mug, a flower). */
		FORE,
		/** Up before the shoulder (a torch, a lantern held high is {@code light}). */
		UP,
		/** Upright beside the body, its end on the floor. */
		POLE,
		/** Leaned on at every step. */
		CANE,
		/** Open before the chest (a book, a pad). */
		READ,
		/** In both arms before the belly. */
		LOAD,
		/** Across the body in both hands, the barrel down. */
		RIFLE,
		/** The blade up before the body. */
		SABER,
		/** The ring staff, low at the side. */
		RING,
		/** On the forearm before the body. */
		SHIELD,
		/** On the shoulder. */
		SHOULDER,
		/** On the open palm. */
		PALM,
		/** Slung before the body (a lute). */
		SLUNG,
		/** At rest in the hand by the belly, used at the mouth or the eyes. */
		FACE,
		/** Hugged to the chest. */
		HUG
	}

	/** One of them. */
	static final class Thing {
		final String name;
		final Hold hold;
		/** See {@link Rig#carryR}. */
		int carry;
		boolean both;
		float gripX;
		float gripY;
		float gripZ;
		float atX;
		float atY;
		float atZ;
		/** A blade's or a light's colour. */
		int colour;
		private final Consumer<Tailor> make;
		private final FigureModel[] models = new FigureModel[2];

		Thing(String name, Hold hold, Consumer<Tailor> make) {
			this.name = name;
			this.hold = hold;
			this.make = make;
		}

		/** Carried so (see {@link Rig#carryR}). */
		Thing carry(int carry) {
			this.carry = carry;
			return this;
		}

		/** The left hand holds on to it there. */
		Thing both(double x, double y, double z) {
			this.both = true;
			this.gripX = (float) x;
			this.gripY = (float) y;
			this.gripZ = (float) z;
			return this;
		}

		Thing at(double x, double y, double z) {
			this.atX = (float) x;
			this.atY = (float) y;
			this.atZ = (float) z;
			return this;
		}

		boolean is(String name) {
			return this.name.equals(name);
		}

		FigureModel model(int side) {
			int i = side < 0 ? 0 : 1;

			if (this.models[i] == null) {
				Tailor t = new Tailor(new Build()).on(side < 0 ? Rig.ITEM_R : Rig.ITEM_L);
				this.make.accept(t);
				this.models[i] = t.done();
			}

			return this.models[i];
		}
	}

	private static final Map<String, Thing> ALL = new HashMap<>();
	/** What an act is done with when nothing is held. */
	private static final Map<String, String> TOOLS = new HashMap<>();

	private Things() {
	}

	private static Thing add(String name, Hold hold, Consumer<Tailor> make) {
		Thing thing = new Thing(name, hold, make);
		ALL.put(name, thing);
		return thing;
	}

	/** A copper cage, glass, and light in it; {@code up}: so much higher than its middle in the hands. */
	private static void core(Tailor t, double up) {
		t.all().tint(0xB26A3C).tile(PeopleTiles.METAL).round(0.0, up - 0.17, 0.04, 0.075, up - 0.135, 0.125, 8, false, true).round(0.0, up - 0.135, 0.04, 0.125, up - 0.11, 0.115, 8, true, false);
		t.mid().round(0.0, up + 0.235, 0.04, 0.03, up + 0.27, 0.016, 6, true, true);

		for (int i = 0; i < 4; i++) {
			double x = Math.cos(Math.PI * (0.25 + i * 0.5));
			double z = Math.sin(Math.PI * (0.25 + i * 0.5));
			t.bar(x * 0.115, up - 0.12, 0.04 + z * 0.115, x * 0.145, up + 0.04, 0.04 + z * 0.145, 0.009).bar(x * 0.145, up + 0.04, 0.04 + z * 0.145, x * 0.105, up + 0.17, 0.04 + z * 0.105, 0.009)
					.bar(x * 0.105, up + 0.17, 0.04 + z * 0.105, x * 0.02, up + 0.24, 0.04 + z * 0.02, 0.009);
		}

		t.all().glow(InteriorScene.ANIM_PULSE).tint(0xE8FFFA).plain().round(0.0, up - 0.04, 0.04, 0.03, up + 0.02, 0.062, 8, false, true).round(0.0, up + 0.02, 0.04, 0.062, up + 0.08, 0.03, 8, true, false);
		t.holo(InteriorScene.ANIM_PULSE).tintAlpha(0x48A8F4EA).plain().round(0.0, up - 0.11, 0.04, 0.1, up + 0.04, 0.132, 8, false, false).round(0.0, up + 0.04, 0.04, 0.132, up + 0.17, 0.095, 8, false, false)
				.round(0.0, up + 0.17, 0.04, 0.095, up + 0.24, 0.02, 8, true, false);
	}

	/** Everything that can be held (for the contact sheets). */
	static Iterable<String> all() {
		return new java.util.TreeSet<>(ALL.keySet());
	}

	static @Nullable Thing of(String name) {
		if (name.isEmpty() || name.equals("none")) {
			return null;
		}

		Thing thing = ALL.get(name);

		if (thing == null && (name.startsWith("saber:") || name.startsWith("ringsaber:") || name.startsWith("lantern:"))) {
			int colon = name.indexOf(':');
			int colour;

			try {
				colour = (int) Long.parseLong(name.substring(colon + 1), 16) & 0xFFFFFF;
			} catch (NumberFormatException e) {
				colour = 0x6FB8FF;
			}

			String kind = name.substring(0, colon);
			thing = kind.equals("saber") ? saber(name, colour) : kind.equals("lantern") ? new Thing(name, Hold.DOWN, lantern(colour)).carry(1) : ring(name, true);
			thing.colour = colour;
			ALL.put(name, thing);
		}

		return thing;
	}

	/** What the right hand has: what is held, or what goes with the act. */
	static @Nullable Thing right(String held, String act) {
		int plus = held.indexOf('+');
		String name = plus < 0 ? held : held.substring(0, plus);
		Thing thing = of(name);

		if (thing != null && thing.hold == Hold.SHIELD) {
			thing = null;
		}

		if (thing == null && !name.equals("none")) {
			String tool = TOOLS.get(act);
			return tool == null ? null : of(tool);
		}

		return thing;
	}

	/** What the left hand has: a shield, or what stands after the +. */
	static @Nullable Thing left(String held, String act) {
		int plus = held.indexOf('+');
		Thing thing = of(plus < 0 ? held : held.substring(plus + 1));

		if (plus < 0 && thing != null && thing.hold != Hold.SHIELD) {
			thing = null;
		}

		if (thing == null && act.equals("pour")) {
			return of("mug");
		}

		if (thing == null && act.equals("write")) {
			return of("slate");
		}

		if (thing == null && act.equals("mend") && !held.equals("lute")) {
			return of("mesh");
		}

		// (A mug, a pot, a blade is dried with a cloth.)
		if (thing == null && act.equals("polish") && !held.isEmpty() && !held.equals("rag") && !held.equals("cloth")) {
			return of("rag");
		}

		return thing;
	}

	private static Thing saber(String name, int colour) {
		return new Thing(name, Hold.SABER, t -> {
			hilt(t);
			// (The blade itself is drawn each frame: it glows.)
		});
	}

	private static Thing ring(String name, boolean lit) {
		Thing ring = new Thing(name, Hold.RING, t -> {
		});
		ring.colour = 0xFF2A22;
		return ring;
	}

	private static void hilt(Tailor t) {
		t.mid().solid().tint(0xB9BDC2).tile(PeopleTiles.METAL).box(-0.021, -0.085, -0.021, 0.021, 0.1, 0.021);
		t.near().tint(0x2A2C30).tile(PeopleTiles.LEATHER).box(-0.025, -0.06, -0.025, 0.025, 0.045, 0.025, Tailor.SIDES);
		t.tint(0xD8C07A).tile(PeopleTiles.METAL).box(-0.027, 0.05, -0.027, 0.027, 0.064, 0.027);
		t.tint(0x8A8E94).box(-0.027, 0.09, -0.027, 0.027, 0.112, 0.027).box(-0.016, -0.1, -0.016, 0.016, -0.085, 0.016);
		t.tint(0xC03A2A).plain().box(-0.007, 0.02, 0.024, 0.007, 0.036, 0.032);
	}

	private static Consumer<Tailor> lantern(int flame) {
		return t -> {
			// Hangs from its handle in the fist.
			t.mid().tint(0x5A5A58).tile(PeopleTiles.METAL);
			t.bar(-0.05, -0.02, 0.0, -0.075, -0.13, 0.0, 0.007).bar(0.05, -0.02, 0.0, 0.075, -0.13, 0.0, 0.007).bar(-0.05, -0.02, 0.0, 0.05, -0.02, 0.0, 0.007);
			t.tint(0x8C5A34).round(0.0, -0.17, 0.0, 0.095, -0.12, 0.035, 6, true, true);
			t.round(0.0, -0.4, 0.0, 0.092, -0.365, 0.082, 6, true, true);
			t.tint(0x6A4630);

			for (int i = 0; i < 6; i++) {
				double a = Math.PI * 2.0 * (i + 0.5) / 6;
				double x = Math.sin(a) * 0.075;
				double z = Math.cos(a) * 0.075;
				t.near().bar(x, -0.37, z, x, -0.165, z, 0.006);
			}

			t.all().glow(InteriorScene.ANIM_FLICKER).tint(flame).plain().round(0.0, -0.36, 0.0, 0.06, -0.18, 0.05, 6, true, true);
			t.tint(0xFFFFFF).round(0.0, -0.33, 0.0, 0.028, -0.21, 0.014, 4, true, true);
		};
	}

	/** Shown as a glowing blade while a saber is held: its length. */
	static final float BLADE = 0.92F;

	static {
		String[][] tools = {{"drink", "mug"}, {"eat", "bread"}, {"read", "book"}, {"write", "pen"}, {"type", ""}, {"tinker", "tool"}, {"repair", "wrench"}, {"weld", "welder"},
				{"hammer", "hammer"}, {"sweep", "broom"}, {"scrub", "scrubber"}, {"cook", "ladle"}, {"pour", "jug"}, {"serve", "tray"}, {"carry", "crate"}, {"fish", "rod"},
				{"mend", "needle"}, {"play", "lute"}, {"light", "torch"}, {"lookout", ""}, {"smoke", "pipe"}, {"paint", "brush"}, {"haul", "hawser"}, {"fire", "rifle"}, {"aim", "rifle"},
				{"reload", "rifle"}, {"throw", "orb"}, {"weigh", "scales"}, {"trade", "coins"}, {"wipe", "rag"}, {"polish", "rag"}};

		for (String[] tool : tools) {
			if (!tool[1].isEmpty()) {
				TOOLS.put(tool[0], tool[1]);
			}
		}

		add("mug", Hold.FORE, t -> {
			t.mid().tint(0x9FB4AE).tile(PeopleTiles.GLAZE).round(0.018, -0.07, 0.02, 0.047, 0.075, 0.052, 6, false, true);
			t.near().tint(0x5A3520).plain().round(0.018, 0.05, 0.02, 0.045, 0.052, 0.045, 6, true, false);
			t.tint(0x8AA09A).bar(0.018, 0.05, 0.068, 0.018, 0.04, 0.1, 0.009).bar(0.018, 0.04, 0.1, 0.018, -0.03, 0.095, 0.009).bar(0.018, -0.03, 0.095, 0.018, -0.045, 0.066, 0.009);
		});
		add("cup", Hold.FORE, t -> t.mid().tint(0xD8CDB4).tile(PeopleTiles.GLAZE).round(0.015, -0.05, 0.02, 0.034, 0.06, 0.046, 6, false, true).near().tint(0x7A5A30).plain()
				.round(0.015, 0.035, 0.02, 0.04, 0.037, 0.04, 6, true, false));
		add("bread", Hold.FORE, t -> t.mid().tint(0xC58A4E).tile(PeopleTiles.FELT).block(-0.035, -0.02, -0.03, 0.045, 0.045, 0.14, 0.012, 0.02, 0.0, 0.01, Tailor.ALL).near().tint(0xF0DDB0)
				.box(-0.028, -0.01, 0.136, 0.038, 0.034, 0.143));
		add("tool", Hold.DOWN, t -> {
			t.mid().tint(0xB9502A).tile(PeopleTiles.METAL).box(-0.02, -0.02, -0.075, 0.02, 0.02, 0.06);
			t.tint(0xA8B0B4).bar(0.0, 0.0, 0.06, 0.0, 0.0, 0.2, 0.01, 0.007).near().tint(0x2C2F33).box(-0.023, -0.023, -0.03, 0.023, 0.023, -0.015);
			t.glow(InteriorScene.ANIM_PULSE).tint(0x7FE0FF).plain().box(-0.008, -0.008, 0.198, 0.008, 0.008, 0.212);
		});
		add("wrench", Hold.DOWN, t -> {
			t.mid().tint(0x9AA2A6).tile(PeopleTiles.METAL).box(-0.012, -0.12, -0.02, 0.012, 0.17, 0.02);
			t.box(-0.016, 0.16, -0.05, 0.016, 0.2, 0.05).box(-0.016, 0.2, 0.025, 0.016, 0.255, 0.052).box(-0.016, 0.2, -0.052, 0.016, 0.245, -0.022);
			t.near().tint(0xB9502A).tile(PeopleTiles.LEATHER).box(-0.016, -0.125, -0.024, 0.016, 0.05, 0.024);
		});
		add("welder", Hold.DOWN, t -> {
			t.mid().tint(0x46545A).tile(PeopleTiles.METAL).box(-0.028, -0.07, -0.035, 0.028, 0.05, 0.035).box(-0.022, 0.0, 0.02, 0.022, 0.04, 0.15);
			t.tint(0xC98A3A).bar(0.0, 0.02, 0.15, 0.0, -0.015, 0.235, 0.012, 0.007).near().tint(0xB9502A).round(0.0, -0.17, -0.02, 0.03, -0.07, 0.03, 6, true, true);
		});
		add("hammer", Hold.DOWN, t -> {
			t.mid().tint(0x9A6C40).tile(PeopleTiles.WOOD).box(-0.014, -0.13, -0.018, 0.014, 0.25, 0.018);
			t.tint(0x7E868C).tile(PeopleTiles.METAL).box(-0.035, 0.2, -0.07, 0.035, 0.27, 0.055).block(-0.03, 0.205, 0.05, 0.03, 0.265, 0.12, 0.0, 0.0, 0.0, 0.0, Tailor.ALL);
			t.near().tint(0xC2CACE).box(-0.037, 0.198, 0.112, 0.037, 0.272, 0.124);
		});
		add("lantern", Hold.DOWN, lantern(0xFFC46A)).carry(1).colour = 0xFFC46A;
		add("torch", Hold.FORE, t -> {
			// (A lamp for the hand: its beam is drawn by the act.)
			t.mid().tint(0x3C4246).tile(PeopleTiles.METAL).round(0.0, 0.0, 0.0, 0.01, 0.001, 0.01, 4, false, false);
			t.box(-0.024, -0.024, -0.08, 0.024, 0.024, 0.09).tint(0xC98A3A).block(-0.036, -0.036, 0.09, 0.036, 0.036, 0.15, 0.0, 0.0, 0.0, 0.0, Tailor.ALL);
			t.all().glow(0).tint(0xFFF0C8).plain().box(-0.029, -0.029, 0.15, 0.029, 0.029, 0.154, Tailor.FRONT);
		});
		add("datapad", Hold.READ, t -> {
			// Its face looks up and back (to who holds it).
			t.mid().tint(0x3A4248).tile(PeopleTiles.METAL).box(-0.03, -0.012, -0.02, 0.2, 0.012, 0.21);
			t.all().glow(InteriorScene.ANIM_SCREEN).tint(0xC8D8E0).tile(PeopleTiles.SCREEN).box(-0.012, 0.012, -0.004, 0.182, 0.0145, 0.194, Tailor.TOP);
			t.near().solid().tint(0xC98A3A).plain().box(-0.03, -0.014, 0.21, 0.2, 0.014, 0.218);
		});
		add("book", Hold.READ, t -> {
			// Open, between the hands: its pages up.
			for (int side = -1; side <= 1; side += 2) {
				int first = t.quads();
				double a = side < 0 ? -0.15 : 0.0;
				double b = side < 0 ? 0.0 : 0.15;
				t.mid().tint(0x7A3A2A).part(PeopleTiles.BOOK, 0.0F, 0.0F, 0.5F, 1.0F).box(a, -0.016, -0.1, b, -0.008, 0.1);
				t.tint(0xFFFFFF).part(PeopleTiles.BOOK, 0.52F, 0.02F, 0.98F, 0.98F).box(a + 0.008, -0.008, -0.092, b - 0.008, 0.012, 0.092);
				t.turn(first, 2, side * 14.0F, 0.0, 0.0, 0.0);
			}
		}).carry(2);
		add("letter", Hold.READ, t -> t.mid().tint(0xF0E6CC).tile(PeopleTiles.LINEN).box(-0.09, -0.002, -0.12, 0.09, 0.002, 0.12)).carry(2);
		add("drawing", Hold.READ, t -> t.mid().white().tile(PeopleTiles.DRAWING).box(-0.13, -0.002, -0.1, 0.13, 0.002, 0.1)).carry(2);
		add("pen", Hold.READ, t -> t.mid().tint(0xD8C07A).plain().bar(0.0, 0.05, -0.03, 0.0, -0.05, 0.06, 0.007, 0.003));
		add("broom", Hold.POLE, t -> {
			t.mid().tint(0xA97C4A).tile(PeopleTiles.WOOD).box(-0.013, -0.86, -0.013, 0.013, 0.42, 0.013);
			t.tint(0x8A3A2A).tile(PeopleTiles.ROPE).box(-0.06, -0.92, -0.024, 0.06, -0.86, 0.024);
			t.tint(0xD0AE62).tile(PeopleTiles.BEARD).block(-0.13, -1.12, -0.035, 0.13, -0.9, 0.035, 0.06, 0.01, 0.0, 0.0, Tailor.ALL);
		}).both(0.0, -0.42, 0.0);
		add("brush", Hold.DOWN, t -> {
			t.mid().tint(0xA97C4A).tile(PeopleTiles.WOOD).bar(0.0, 0.0, -0.09, 0.0, 0.0, 0.13, 0.011);
			t.tint(0x9AA2A6).tile(PeopleTiles.METAL).box(-0.012, -0.04, 0.12, 0.012, 0.04, 0.16).tint(0xE8D8A8).tile(PeopleTiles.BEARD).block(-0.012, -0.04, 0.16, 0.012, 0.04, 0.225, 0.0, 0.0,
					0.0, 0.0, Tailor.ALL);
			t.near().tint(0x2F8A86).plain().box(-0.013, -0.041, 0.2, 0.013, 0.041, 0.228);
		});
		add("scrubber", Hold.DOWN, t -> {
			t.mid().tint(0x9A6C40).tile(PeopleTiles.WOOD).box(-0.045, -0.015, -0.09, 0.045, 0.02, 0.1).tint(0xE0CC98).tile(PeopleTiles.BEARD).box(-0.04, -0.045, -0.085, 0.04, -0.015, 0.095);
		});
		rifles();
		add("pistol", Hold.DOWN, t -> {
			t.mid().tint(0x26282C).tile(PeopleTiles.METAL).box(-0.018, 0.012, -0.07, 0.018, 0.075, 0.11).box(-0.016, -0.075, -0.045, 0.016, 0.03, 0.005);
			t.tint(0x565C62).bar(0.0, 0.052, 0.11, 0.0, 0.052, 0.25, 0.013, 0.013).near().box(-0.014, 0.078, -0.02, 0.014, 0.108, 0.075).tint(0x8A3A22).box(-0.02, 0.026, -0.03, 0.02, 0.05, 0.03);
			t.tint(0x3A3E44).box(-0.019, 0.034, 0.23, 0.019, 0.07, 0.262);
		});
		shields();
		add("net", Hold.SHOULDER, t -> {
			t.mid().tint(0x7A8C7E).tile(PeopleTiles.NET);
			t.block(-0.13, -0.1, -0.24, 0.13, 0.1, 0.14, 0.05, 0.05, 0.03, 0.02, Tailor.ALL).tint(0x5E7468).block(-0.1, 0.06, -0.2, 0.1, 0.17, 0.1, 0.04, 0.06, 0.0, 0.0, Tailor.ALL);
			t.near().tint(0xD9793A).tile(PeopleTiles.FELT).box(-0.15, -0.08, -0.12, -0.1, -0.03, -0.06).box(0.09, -0.02, 0.05, 0.15, 0.04, 0.11).box(-0.02, 0.15, -0.05, 0.04, 0.2, 0.01);
			t.tint(0x7A8C7E).tile(PeopleTiles.NET).sheet(-0.12, -0.42, 0.12, -0.06, -0.2, true, true);
		});
		add("rod", Hold.SHOULDER, t -> {
			t.mid().tint(0xB48C52).tile(PeopleTiles.WOOD).bar(0.0, 0.0, -0.32, 0.0, 0.0, 0.6, 0.014, 0.011).bar(0.0, 0.0, 0.6, 0.0, 0.05, 1.62, 0.011, 0.004);
			t.near().tint(0x5A4A3A).tile(PeopleTiles.ROPE).box(-0.018, -0.018, -0.1, 0.018, 0.018, 0.08);
			t.tint(0x7A848A).tile(PeopleTiles.METAL).round(0.0, -0.05, 0.13, 0.03, -0.015, 0.03, 6, true, true).bar(0.03, -0.034, 0.13, 0.06, -0.034, 0.13, 0.006);
		}).both(0.0, 0.0, -0.24);
		add("crate", Hold.LOAD, t -> {
			t.mid().tint(0xC49A62).tile(PeopleTiles.CRATE).box(-0.21, -0.14, -0.14, 0.21, 0.16, 0.16);
			t.near().tint(0x7A5A38).tile(PeopleTiles.WOOD).box(-0.22, 0.1, -0.15, 0.22, 0.14, 0.17, Tailor.SIDES).box(-0.22, -0.13, -0.15, 0.22, -0.09, 0.17, Tailor.SIDES);
			t.far().tint(0xB08A56).tile(PeopleTiles.CRATE).box(-0.21, -0.14, -0.14, 0.21, 0.16, 0.16);
		}).carry(2);
		// The large grey ones a line of loading droids hands on (as they stand on the pile, a little smaller).
		add("crate_dock", Hold.LOAD, t -> {
			t.mid().tint(0xDCDCDC).tile(CommonTiles.WOOD_GREY).box(-0.36, -0.27, -0.1, 0.36, 0.37, 0.54);
			t.far().tint(0xDCDCDC).tile(CommonTiles.WOOD_GREY).box(-0.38, -0.3, -0.12, 0.38, 0.38, 0.56);
			t.near().white().tile(CommonTiles.BOARD_GREY);

			for (double x : new double[] {-0.34, 0.34}) {
				for (double z : new double[] {-0.08, 0.52}) {
					t.box(x - 0.045, -0.3, z - 0.045, x + 0.045, 0.4, z + 0.045);
				}
			}

			for (double y : new double[] {-0.26, 0.28}) {
				t.box(-0.3, y, -0.12, 0.3, y + 0.08, 0.56).box(-0.38, y, -0.04, 0.38, y + 0.08, 0.48);
			}

			t.bar(-0.28, -0.17, 0.55, 0.28, 0.28, 0.55, 0.036, 0.014);
		}).carry(2);
		// Half a bar counter, broken off at one end: for somebody who is strong enough.
		add("counter", Hold.LOAD, t -> {
			t.mid().tint(0x8A5A34).tile(PeopleTiles.WOOD).box(-0.4, -0.34, -0.02, 0.4, 0.15, 0.13);
			t.tint(0xB8844E).box(-0.46, 0.15, -0.09, 0.42, 0.2, 0.19);
			t.near().tint(0x6A4226).box(-0.36, -0.28, 0.13, -0.13, 0.1, 0.145).box(-0.09, -0.28, 0.13, 0.14, 0.1, 0.145).box(0.18, -0.28, 0.13, 0.37, 0.1, 0.145);
			// (The broken end: splinters.)
			t.tint(0xD8AC74).box(0.4, -0.1, 0.0, 0.47, -0.05, 0.1).box(0.4, 0.04, 0.02, 0.45, 0.1, 0.12).box(0.4, -0.27, 0.03, 0.49, -0.21, 0.09).box(0.42, 0.155, -0.02, 0.5, 0.19, 0.06);
		}).carry(2);
		// The helmet of the one in black, taken off: the same one, its slit nearly out, its face towards whoever is before him.
		add("helm", Hold.LOAD, t -> {
			Build b = Looks.shadow();
			int first = t.quads();
			Looks.mask(t, b, 0x8A2018);
			// (One sees into it from below: it is hollow.)
			t.all().tint(0x141216).plain().box(-b.headW * 0.92F, -0.016F, -b.headD * 0.92F, b.headW * 0.92F, -0.0145F, b.headD * 0.92F, Tailor.BOTTOM);
			t.white().move(first, 0.0, -b.headH * 0.5, 0.0);
		}).carry(2);
		// The half of it that comes off: brow, cheek and side of his left, its edge jagged, the slit in it dead. (Lying on its side.)
		add("helmpiece", Hold.LOAD, t -> {
			Build b = Looks.shadow();
			float w = b.headW + 0.014F;
			float h = b.headH;
			t.all().white().part(Folk2Tiles.SHADOW_MASK, 0.55F, 0.0F, 1.0F, 0.3F).box(-h * 0.5F, 0.0, -w * 0.5F, -h * 0.2F, 0.02, w * 0.5F);
			t.part(Folk2Tiles.SHADOW_MASK, 0.62F, 0.3F, 1.0F, 0.62F).box(-h * 0.2F, 0.0, -w * 0.38F, h * 0.12F, 0.02, w * 0.5F);
			t.part(Folk2Tiles.SHADOW_MASK, 0.5F, 0.62F, 1.0F, 1.0F).box(h * 0.12F, 0.0, -w * 0.55F, h * 0.42F, 0.02, w * 0.5F);
			t.tile(Folk2Tiles.SHADOW_PLATE).box(-h * 0.5F, 0.0, w * 0.5F, h * 0.42F, b.headD * 0.9F, w * 0.5F + 0.016F);
			t.near().tint(0x1C0A0A).plain().box(-h * 0.13F, 0.0205, -w * 0.3F, -h * 0.08F, 0.022, w * 0.34F).solid();
		}).carry(1);
		add("sack", Hold.SHOULDER, t -> t.all().tint(0xB8A47C).tile(PeopleTiles.CANVAS).block(-0.16, -0.12, -0.34, 0.16, 0.1, 0.1, 0.05, 0.05, 0.03, 0.05, Tailor.ALL).near().tint(0x8A7448)
				.tile(PeopleTiles.ROPE).box(-0.05, -0.03, 0.09, 0.05, 0.05, 0.16));
		add("basket", Hold.DOWN, t -> {
			t.mid().tint(0xC0935A).tile(PeopleTiles.WEAVE);
			t.round(0.0, -0.44, 0.0, 0.12, -0.24, 0.17, 8, false, true);
			t.tint(0x6A4A2C).plain().round(0.0, -0.27, 0.0, 0.155, -0.268, 0.155, 8, true, false);
			t.tint(0xA97C4A).tile(PeopleTiles.WOOD).bar(-0.16, -0.25, 0.0, -0.1, -0.06, 0.0, 0.011).bar(-0.1, -0.06, 0.0, 0.0, -0.01, 0.0, 0.011).bar(0.0, -0.01, 0.0, 0.1, -0.06, 0.0, 0.011)
					.bar(0.1, -0.06, 0.0, 0.16, -0.25, 0.0, 0.011);
			t.near().tint(0xC8512E).tile(PeopleTiles.FELT).box(-0.1, -0.28, -0.05, -0.02, -0.215, 0.03).tint(0xE0B23E).box(0.0, -0.28, -0.1, 0.08, -0.22, -0.02).tint(0x6F9A4A)
					.box(-0.03, -0.28, 0.02, 0.07, -0.2, 0.1).tint(0xC8512E).box(0.06, -0.28, 0.0, 0.12, -0.23, 0.06);
		}).carry(1);
		// A small leather suitcase by its handle, with brass at the corners (the prop {@code oq_suitcase}, in somebody's hand).
		add("suitcase", Hold.DOWN, t -> {
			t.mid().tint(0xA07048).tile(PeopleTiles.LEATHER).block(-0.075, -0.37, -0.21, 0.075, -0.075, 0.21, 0.012, 0.012, 0.012, 0.012, Tailor.ALL);
			t.near().tint(0x5A3C2C).tile(PeopleTiles.LEATHER).bar(0.0, -0.075, -0.07, 0.0, -0.015, -0.045, 0.012).bar(0.0, -0.015, -0.045, 0.0, -0.015, 0.045, 0.013).bar(0.0, -0.015, 0.045, 0.0, -0.075, 0.07, 0.012);
			t.tint(0x6A4630).box(-0.079, -0.372, -0.13, 0.079, -0.07, -0.105, Tailor.SIDES).box(-0.079, -0.372, 0.105, 0.079, -0.07, 0.13, Tailor.SIDES);
			t.tint(0xC9A24A).tile(PeopleTiles.METAL).box(-0.083, -0.15, -0.135, 0.083, -0.11, -0.1).box(-0.083, -0.15, 0.1, 0.083, -0.11, 0.135);
		}).carry(1);
		add("fish", Hold.DOWN, t -> {
			// Held by the tail, its head down.
			t.mid().tint(0xC8D6D8).tile(PeopleTiles.FISH).block(-0.024, -0.42, -0.06, 0.024, -0.06, 0.06, 0.01, 0.035, 0.012, 0.03, Tailor.ALL);
			t.tint(0x7E98A0).block(-0.008, -0.07, -0.07, 0.008, 0.05, 0.07, 0.0, 0.0, 0.0, 0.05, Tailor.ALL).near().block(-0.006, -0.3, 0.05, 0.006, -0.18, 0.1, 0.0, 0.03, 0.0, 0.0, Tailor.ALL);
			t.tint(0x101418).plain().box(-0.02, -0.385, 0.01, 0.02, -0.365, 0.03);
		}).carry(1);
		add("tray", Hold.PALM, t -> {
			t.mid().tint(0xA97C4A).tile(PeopleTiles.WOOD).box(-0.19, 0.055, -0.13, 0.19, 0.07, 0.13);
			t.near().box(-0.2, 0.055, -0.14, 0.2, 0.09, -0.125).box(-0.2, 0.055, 0.125, 0.2, 0.09, 0.14).box(-0.2, 0.055, -0.13, -0.185, 0.09, 0.13).box(0.185, 0.055, -0.13, 0.2, 0.09, 0.13);
			t.mid().tint(0x9FB4AE).tile(PeopleTiles.GLAZE).round(-0.09, 0.07, 0.03, 0.036, 0.17, 0.04, 6, false, false).round(0.04, 0.07, -0.05, 0.036, 0.17, 0.04, 6, false, false).tint(0xD8CDB4)
					.round(0.11, 0.07, 0.05, 0.04, 0.12, 0.055, 6, false, false);
			t.near().tint(0x5A3520).plain().round(-0.09, 0.15, 0.03, 0.036, 0.152, 0.036, 6, true, false).round(0.04, 0.15, -0.05, 0.036, 0.152, 0.036, 6, true, false).tint(0xD9793A)
					.round(0.11, 0.105, 0.05, 0.05, 0.107, 0.05, 6, true, false);
		});
		add("lute", Hold.SLUNG, t -> {
			// Lies across the belly: the neck up to the left (+x).
			int first = t.quads();
			t.mid().tint(0xC07A3C).tile(PeopleTiles.LUTE);
			t.block(-0.2, -0.13, -0.045, 0.12, 0.13, 0.035, 0.05, 0.0, 0.05, 0.0, Tailor.ALL).tint(0x8A4E26).tile(PeopleTiles.WOOD).block(-0.16, -0.1, -0.09, 0.08, 0.1, -0.045, 0.03, 0.0, 0.03,
					0.03, Tailor.ALL);
			t.tint(0x5E3A22).box(0.1, -0.024, 0.0, 0.5, 0.024, 0.034).box(0.5, -0.04, -0.035, 0.6, 0.04, 0.022);
			t.near().tint(0xE8DDBC).plain().box(-0.12, -0.014, 0.036, 0.5, -0.01, 0.039).box(-0.12, -0.002, 0.036, 0.5, 0.002, 0.039).box(-0.12, 0.01, 0.036, 0.5, 0.014, 0.039);
			t.tint(0xD8C07A).box(0.52, 0.04, -0.02, 0.535, 0.065, 0.0).box(0.56, 0.04, -0.02, 0.575, 0.065, 0.0).box(0.52, -0.065, -0.02, 0.535, -0.04, 0.0).box(0.56, -0.065, -0.02, 0.575, -0.04, 0.0);
			t.turn(first, 2, 24.0F, 0.0, 0.0, 0.0);
		}).carry(3).at(-0.05, 0.98, 0.2);
		add("flute", Hold.FACE, t -> {
			t.mid().tint(0xC9A36A).tile(PeopleTiles.WOOD).bar(0.0, 0.0, 0.1, 0.0, 0.0, -0.33, 0.012, 0.01);
			t.near().tint(0x7A5230).box(-0.014, -0.014, -0.3, 0.014, 0.014, -0.28).box(-0.014, -0.014, 0.06, 0.014, 0.014, 0.075);
		}).both(0.0, 0.0, -0.14);
		add("binoculars", Hold.FACE, t -> {
			t.mid().tint(0x3E4A4A).tile(PeopleTiles.LEATHER).box(-0.105, -0.045, -0.05, -0.018, 0.045, 0.075).box(0.018, -0.045, -0.05, 0.105, 0.045, 0.075);
			t.tint(0x6A5A3A).tile(PeopleTiles.METAL).box(-0.02, -0.025, -0.03, 0.02, 0.025, 0.05).tint(0x8A7A4A).box(-0.112, -0.052, 0.075, -0.012, 0.052, 0.098).box(0.012, -0.052, 0.075, 0.112, 0.052, 0.098);
			t.near().glow(0).tint(0x5A7A9A).tile(PeopleTiles.LENS).box(-0.1, -0.04, 0.098, -0.024, 0.04, 0.1, Tailor.FRONT).box(0.024, -0.04, 0.098, 0.1, 0.04, 0.1, Tailor.FRONT);
		}).carry(2);
		add("cane", Hold.CANE, t -> t.mid().tint(0x7A5230).tile(PeopleTiles.WOOD).bar(0.0, -0.78, 0.0, 0.0, 0.0, 0.0, 0.014, 0.017).bar(0.0, 0.0, -0.05, 0.0, 0.012, 0.065, 0.019, 0.016).near()
				.tint(0x9AA2A6).tile(PeopleTiles.METAL).box(-0.017, -0.79, -0.017, 0.017, -0.75, 0.017));
		add("ladle", Hold.DOWN, t -> t.mid().tint(0xA97C4A).tile(PeopleTiles.WOOD).bar(0.0, 0.13, 0.0, 0.0, -0.27, 0.0, 0.012, 0.01).tint(0x8A5A34).round(0.0, -0.32, 0.02, 0.03, -0.265, 0.046, 6,
				true, true));
		add("spoon", Hold.FORE, t -> t.mid().tint(0xC2CACE).tile(PeopleTiles.METAL).bar(0.0, 0.0, -0.04, 0.0, 0.01, 0.1, 0.006).box(-0.016, 0.0, 0.1, 0.016, 0.014, 0.14));
		add("knife", Hold.DOWN, t -> t.mid().tint(0x6A4A2C).tile(PeopleTiles.WOOD).box(-0.012, -0.018, -0.06, 0.012, 0.018, 0.06).tint(0xC8D0D4).tile(PeopleTiles.METAL).block(-0.004, -0.02, 0.06,
				0.004, 0.018, 0.2, 0.0, 0.0, 0.0, 0.02, Tailor.ALL));
		add("flower", Hold.FORE, t -> {
			t.mid().tint(0x5A8A4A).plain().bar(0.0, -0.1, 0.0, 0.0, 0.17, 0.01, 0.006).near().tint(0x6F9A4A).box(-0.045, 0.06, -0.004, 0.0, 0.085, 0.004).box(0.0, 0.1, -0.004, 0.04, 0.12, 0.004);
			int first = t.quads();
			t.mid().tint(0xF2EDE0).tile(PeopleTiles.PETALS).box(-0.062, 0.165, -0.062, 0.062, 0.172, 0.062, Tailor.TOP | Tailor.BOTTOM);
			t.turn(first, 0, 32.0F, 0.0, 0.17, 0.0);
			t.tint(0xE8B23E).plain().box(-0.02, 0.165, -0.012, 0.02, 0.195, 0.028);
		});
		add("shell", Hold.FORE, t -> {
			t.mid().tint(0xF0D8C4).tile(PeopleTiles.GLAZE).block(-0.02, -0.03, 0.02, 0.07, 0.05, 0.12, 0.02, 0.02, 0.008, 0.01, Tailor.ALL).tint(0xE0A890).block(0.0, 0.04, 0.04, 0.05, 0.085, 0.1,
					0.012, 0.015, 0.0, 0.0, Tailor.ALL).near().tint(0xC87A6A).block(0.012, 0.08, 0.055, 0.038, 0.11, 0.085, 0.009, 0.01, 0.0, 0.0, Tailor.ALL);
		});
		add("rope", Hold.DOWN, t -> {
			t.mid().tint(0xC2A468).tile(PeopleTiles.ROPE);

			for (int i = 0; i < 3; i++) {
				double x = -0.03 + i * 0.03;
				double w = 0.1 + (i == 1 ? 0.02 : 0.0);
				t.bar(x, 0.03, -0.03, x, -0.12, -w, 0.014).bar(x, -0.12, -w, x, -0.3, -w * 0.6, 0.014).bar(x, -0.3, -w * 0.6, x, -0.3, w * 0.6, 0.014).bar(x, -0.3, w * 0.6, x, -0.12, w, 0.014)
						.bar(x, -0.12, w, x, 0.03, 0.03, 0.014);
			}

			t.near().bar(0.04, -0.02, 0.05, 0.05, -0.44, 0.09, 0.012);
		}).carry(1);
		add("hawser", Hold.LOAD, t -> t.mid().tint(0xC2A468).tile(PeopleTiles.ROPE).bar(0.0, 0.0, -0.1, 0.0, 0.02, 0.5, 0.02).bar(0.0, 0.02, 0.5, 0.0, 0.0, 1.2, 0.02).bar(0.0, 0.0, 1.2, 0.0,
				-0.09, 1.9, 0.02, 0.016).bar(0.0, 0.0, -0.1, -0.12, -0.3, -0.22, 0.02).bar(-0.12, -0.3, -0.22, -0.2, -0.7, -0.24, 0.02, 0.018)).carry(2);
		// (A rope that others have hold of too: the story draws it, see quest.Lines.)
		add("line", Hold.DOWN, t -> {
		});
		add("bucket", Hold.DOWN, t -> {
			t.mid().tint(0x9AA6A8).tile(PeopleTiles.METAL).round(0.0, -0.44, 0.0, 0.1, -0.2, 0.135, 8, false, true);
			t.near().tint(0x6A7678).round(0.0, -0.215, 0.0, 0.138, -0.195, 0.138, 8, false, false).tint(0x4E7F8A).plain().round(0.0, -0.25, 0.0, 0.125, -0.248, 0.125, 8, true, false);
			t.mid().tint(0x5A6062).bar(-0.13, -0.21, 0.0, -0.05, -0.02, 0.0, 0.007).bar(-0.05, -0.02, 0.0, 0.05, -0.02, 0.0, 0.009).bar(0.05, -0.02, 0.0, 0.13, -0.21, 0.0, 0.007);
		}).carry(1);
		add("doll", Hold.HUG, t -> {
			t.mid().tint(0xD8B48C).tile(PeopleTiles.LINEN).box(-0.05, 0.05, -0.04, 0.05, 0.15, 0.04).tint(0x3E7A78).block(-0.045, -0.1, -0.03, 0.045, 0.055, 0.03, 0.012, 0.0, 0.0, 0.0, Tailor.ALL);
			t.near().tint(0xB9502A).tile(PeopleTiles.WOOL).box(-0.056, 0.1, -0.046, 0.056, 0.162, 0.03).box(-0.056, 0.03, -0.046, 0.056, 0.1, -0.02);
			t.tint(0xD8B48C).tile(PeopleTiles.LINEN).box(-0.04, -0.19, -0.018, -0.008, -0.1, 0.018).box(0.008, -0.19, -0.018, 0.04, -0.1, 0.018).box(-0.085, -0.03, -0.015, -0.042, 0.04, 0.015)
					.box(0.042, -0.03, -0.015, 0.085, 0.04, 0.015);
			t.tint(0x20242A).plain().box(-0.03, 0.095, 0.039, -0.014, 0.111, 0.043).box(0.014, 0.095, 0.039, 0.03, 0.111, 0.043);
		}).carry(3).at(0.01, 1.04, 0.245);
		add("jug", Hold.DOWN, t -> {
			t.mid().tint(0xB0683C).tile(PeopleTiles.GLAZE).round(0.0, -0.13, 0.11, 0.055, -0.03, 0.085, 6, false, true).round(0.0, -0.03, 0.11, 0.085, 0.09, 0.04, 6, false, false).round(0.0, 0.09,
					0.11, 0.04, 0.13, 0.052, 6, false, false);
			t.near().tint(0x9A5832).bar(0.0, 0.1, 0.065, 0.0, 0.07, 0.0, 0.012).bar(0.0, 0.07, 0.0, 0.0, -0.04, 0.0, 0.012).bar(0.0, -0.04, 0.0, 0.0, -0.05, 0.03, 0.012);
		});
		add("pipe", Hold.FORE, t -> {
			t.mid().tint(0x6A3E24).tile(PeopleTiles.WOOD).box(-0.02, -0.02, 0.03, 0.02, 0.05, 0.07).near().tint(0x2A2420).bar(0.0, -0.005, 0.03, 0.0, 0.035, -0.11, 0.007, 0.005);
			t.glow(InteriorScene.ANIM_FLICKER).tint(0xFF7A2A).plain().box(-0.013, 0.05, 0.037, 0.013, 0.051, 0.063, Tailor.TOP);
		});
		add("needle", Hold.DOWN, t -> t.mid().tint(0xD8B878).tile(PeopleTiles.WOOD).box(-0.006, -0.016, -0.05, 0.006, 0.016, 0.12).near().tint(0xE8DDBC).tile(PeopleTiles.ROPE).box(-0.012, -0.022,
				-0.01, 0.012, 0.022, 0.07));
		add("scales", Hold.UP, t -> {
			t.mid().tint(0xC9A34A).tile(PeopleTiles.METAL).bar(0.0, 0.02, 0.0, 0.0, -0.05, 0.0, 0.007).bar(-0.17, -0.05, 0.0, 0.17, -0.05, 0.0, 0.008);

			for (int side = -1; side <= 1; side += 2) {
				t.near().bar(side * 0.17, -0.05, 0.0, side * 0.17 - 0.05, -0.2, 0.0, 0.003).bar(side * 0.17, -0.05, 0.0, side * 0.17 + 0.05, -0.2, 0.0, 0.003);
				t.mid().round(side * 0.17, -0.215, 0.0, 0.035, -0.195, 0.065, 6, true, true);
			}

			t.near().tint(0xD98A3A).tile(PeopleTiles.FELT).box(0.14, -0.2, -0.03, 0.2, -0.165, 0.03);
		}).carry(1);
		add("coins", Hold.FORE, t -> t.mid().tint(0xC9A34A).tile(PeopleTiles.LEATHER).block(-0.03, -0.09, -0.01, 0.055, -0.01, 0.075, 0.02, 0.02, 0.006, 0.006, Tailor.ALL).near().tint(0x7A5A2A)
				.box(-0.01, -0.02, 0.01, 0.035, 0.015, 0.055));
		add("slate", Hold.READ, t -> t.mid().tint(0x8A6A48).tile(PeopleTiles.WOOD).box(-0.17, -0.016, -0.06, 0.05, -0.004, 0.22).tint(0xF0E6CC).tile(PeopleTiles.LINEN).box(-0.155, -0.004, -0.04, 0.035,
				0.0, 0.2, Tailor.TOP | Tailor.SIDES));
		add("mesh", Hold.FORE, t -> t.mid().tint(0x7A8C7E).tile(PeopleTiles.NET).sheet(-0.3, -0.55, 0.16, 0.03, 0.04, true, true).near().tint(0x5E7468).tile(PeopleTiles.ROPE).bar(-0.3, 0.03, 0.04, 0.16,
				0.03, 0.04, 0.009));
		add("orb", Hold.DOWN, t -> {
			t.mid().tint(0x4A5054).tile(PeopleTiles.METAL).round(0.02, -0.05, 0.03, 0.03, 0.0, 0.058, 6, false, true).round(0.02, 0.0, 0.03, 0.058, 0.05, 0.03, 6, true, false);
			t.all().glow(InteriorScene.ANIM_BLINK).tint(0xFF5A3A).plain().box(0.01, 0.05, 0.02, 0.03, 0.062, 0.04);
		});
		// What shone on the pedestal of the station (its prop: dusk_core), in both arms: a copper cage, glass, and light in it.
		add("core", Hold.LOAD, t -> core(t, 0.0)).carry(2).colour = 0xA8F4EA;
		// The same, held out by its uppermost ring in one hand: it hangs from the fingers.
		add("corehand", Hold.FORE, t -> core(t, -0.27)).carry(1).colour = 0xA8F4EA;
		add("staff", Hold.POLE, t -> t.mid().tint(0x8A6A48).tile(PeopleTiles.WOOD).bar(0.0, -1.0, 0.0, 0.0, 0.55, 0.0, 0.02, 0.017).tint(0x5A4636).tile(PeopleTiles.ROPE).box(-0.026, -0.1, -0.026,
				0.026, 0.12, 0.026)).both(0.0, -0.4, 0.0);
		add("harpoon", Hold.POLE, t -> t.mid().tint(0x9A7A52).tile(PeopleTiles.WOOD).bar(0.0, -1.0, 0.0, 0.0, 0.7, 0.0, 0.019, 0.016).tint(0x9AA2A6).tile(PeopleTiles.METAL).block(-0.012, 0.68, -0.035,
				0.012, 0.92, 0.035, 0.006, 0.034, 0.0, 0.0, Tailor.ALL)).both(0.0, -0.4, 0.0);
		add("electrostaff", Hold.POLE, t -> {
			t.mid().tint(0x3A3E46).tile(PeopleTiles.METAL).bar(0.0, -0.95, 0.0, 0.0, 0.65, 0.0, 0.02, 0.02).tint(0x9A9FA8).box(-0.03, 0.5, -0.03, 0.03, 0.56, 0.03).box(-0.03, -0.86, -0.03, 0.03, -0.8, 0.03);
			t.all().glow(InteriorScene.ANIM_FLICKER).tint(0xC48AFF).plain().box(-0.024, 0.56, -0.024, 0.024, 0.68, 0.024).box(-0.024, -0.98, -0.024, 0.024, -0.86, 0.024);
		}).both(0.0, -0.42, 0.0);
		// A heavy hammer whose head burns blue, for two hands or one strong one.
		add("archammer", Hold.DOWN, t -> {
			t.mid().tint(0x3E444C).tile(PeopleTiles.METAL).box(-0.022, -0.3, -0.022, 0.022, 0.62, 0.022).tint(0x23262B).tile(PeopleTiles.LEATHER).box(-0.027, -0.24, -0.027, 0.027, 0.1, 0.027);
			t.tint(0x8A929C).tile(PeopleTiles.PLATE).block(-0.1, 0.56, -0.2, 0.1, 0.78, 0.2, 0.02, 0.0, 0.02, 0.0, Tailor.ALL).tint(0x565E68).box(-0.075, 0.585, -0.24, 0.075, 0.755, 0.24);
			t.all().glow(InteriorScene.ANIM_FLICKER).tint(0x7FC8FF).plain().box(-0.06, 0.6, 0.24, 0.06, 0.74, 0.246).box(-0.06, 0.6, -0.246, 0.06, 0.74, -0.24).box(-0.104, 0.65, -0.12, 0.104, 0.69,
					0.12, Tailor.LEFT | Tailor.RIGHT);
		}).both(0.0, 0.0, 0.0).both = false;
		ALL.put("ringsaber", ring("ringsaber", true));
		ALL.put("ringstaff", ring("ringstaff", false));
		ALL.put("e11", ALL.get("rifle"));
		ALL.put("lamp", ALL.get("lantern"));
		ALL.put("blaster", ALL.get("pistol"));
		ALL.put("box", ALL.get("crate"));
		SmallThings.all((name, hold, carry, make) -> add(name, hold, make).carry(carry));

		for (String name : new String[] {"cat", "chicken"}) {
			ALL.get(name).at(0.01, 1.06, 0.26);
		}

		ALL.put("list", ALL.get("paper"));
		ALL.put("saber", of("saber:6fb8ff"));
	}

	private static void rifles() {
		// As chapter one's: a short body, the magazine to the left, a perforated barrel.
		add("rifle", Hold.RIFLE, t -> {
			t.mid().tint(0x1E2024).tile(PeopleTiles.METAL).box(-0.035, 0.015, -0.12, 0.035, 0.085, 0.36);
			t.box(-0.025, -0.085, -0.045, 0.025, 0.02, 0.02).box(-0.018, 0.085, -0.03, 0.018, 0.12, 0.17);
			t.tint(0x4A4E54).box(-0.02, 0.028, 0.36, 0.02, 0.068, 0.56).near().tint(0x2C2F34).box(0.035, 0.028, 0.14, 0.095, 0.072, 0.22).box(-0.03, 0.02, 0.0, 0.03, 0.03, 0.05);
			t.tint(0x3A3E44).box(-0.026, 0.0, 0.2, 0.026, 0.015, 0.34).tint(0x6A7078).box(-0.013, 0.12, -0.02, 0.013, 0.13, 0.15).tint(0x101114).plain().box(-0.012, 0.036, 0.56, 0.012, 0.06, 0.563);
			t.glow(InteriorScene.ANIM_SLOW).tint(0xFF6A3A).box(-0.036, 0.05, -0.06, -0.034, 0.06, -0.02, Tailor.RIGHT);
			t.solid().far().tint(0x24262A).box(-0.035, -0.02, -0.12, 0.035, 0.1, 0.55);
		}).both(0.0, 0.0, 0.27);
		// The same with a lamp under the barrel, lit: for those who search the dark.
		add("lamprifle", Hold.RIFLE, t -> {
			ALL.get("rifle").make.accept(t);
			t.near().solid().tint(0x1C1D20).tile(PeopleTiles.METAL).box(-0.032, -0.055, 0.2, 0.032, 0.008, 0.33).all().glow(0).tint(0xFFF2D0).plain().box(-0.024, -0.047, 0.33, 0.024, 0.0, 0.336, Tailor.FRONT).solid();
		}).both(0.0, 0.0, 0.27);
		// The pike of the guard of honour, longer than who holds it.
		add("pike", Hold.POLE, t -> {
			t.mid().tint(0x1E1C20).tile(PeopleTiles.METAL).bar(0.0, -1.0, 0.0, 0.0, 1.16, 0.0, 0.02, 0.02).tint(0xB0B4BC).box(-0.032, 1.1, -0.032, 0.032, 1.16, 0.032).box(-0.028, -1.0, -0.028, 0.028, -0.95, 0.028);
			t.block(-0.014, 1.16, -0.055, 0.014, 1.5, 0.055, 0.004, 0.045, 0.0, 0.0, Tailor.ALL).near().tint(0xC81E18).tile(PeopleTiles.FELT).box(-0.036, 1.04, -0.036, 0.036, 1.1, 0.036);
		});
		// A long one of the coast: a wooden stock, brass, a wide mouth.
		add("fogrifle", Hold.RIFLE, t -> {
			t.mid().tint(0x7A5230).tile(PeopleTiles.WOOD).block(-0.026, -0.06, -0.36, 0.026, 0.06, -0.02, 0.0, 0.0, 0.0, 0.0, Tailor.ALL).box(-0.026, -0.015, -0.02, 0.026, 0.045, 0.3);
			t.tint(0x8A929C).tile(PeopleTiles.METAL).box(-0.02, 0.045, -0.04, 0.02, 0.085, 0.68).tint(0xC9A34A).box(-0.028, -0.02, 0.28, 0.028, 0.09, 0.31).box(-0.03, 0.035, 0.66, 0.03, 0.095, 0.72);
			t.near().box(-0.015, -0.07, -0.05, 0.015, -0.055, 0.06).tint(0x5A6A6E).round(0.0, 0.085, 0.05, 0.02, 0.13, 0.02, 6, true, false);
		}).both(0.0, 0.0, 0.3);
		add("cannon", Hold.RIFLE, t -> {
			t.mid().tint(0x3A3E44).tile(PeopleTiles.PLATE).box(-0.07, -0.02, -0.2, 0.07, 0.12, 0.34).tint(0x26282C).tile(PeopleTiles.METAL).box(-0.03, -0.1, -0.04, 0.03, 0.0, 0.03);
			t.tint(0x5A6068);

			for (int i = 0; i < 3; i++) {
				double a = Math.PI * 2.0 * i / 3 + 0.5;
				t.bar(Math.sin(a) * 0.036, 0.05 + Math.cos(a) * 0.036, 0.34, Math.sin(a) * 0.036, 0.05 + Math.cos(a) * 0.036, 0.78, 0.016);
			}

			t.box(-0.065, -0.015, 0.5, 0.065, 0.115, 0.54).near().tint(0x8A3A22).box(-0.076, 0.03, -0.1, 0.076, 0.07, 0.14).tint(0x23262B).box(0.07, -0.05, 0.0, 0.17, 0.1, 0.18);
			t.glow(InteriorScene.ANIM_PULSE).tint(0xFFB04A).plain().box(-0.03, 0.12, -0.1, 0.03, 0.123, 0.2);
		}).both(0.0, 0.0, 0.34);
	}

	private static void shields() {
		// On the left forearm (its face looks to the back of the hand: -x for the right hand, +x for the left).
		add("shield", Hold.SHIELD, t -> {
			t.mid().tint(0x7E8890).tile(PeopleTiles.PLATE).block(0.055, -0.36, -0.44, 0.085, 0.36, 0.14, 0.0, 0.05, 0.0, 0.1, Tailor.ALL);
			t.tint(0xB9502A).box(0.083, -0.05, -0.4, 0.092, 0.05, 0.1).tint(0x4A5058).tile(PeopleTiles.METAL).box(0.085, -0.1, -0.24, 0.125, 0.1, -0.06);
			t.near().tint(0x3A2C22).tile(PeopleTiles.LEATHER).box(0.04, -0.07, -0.02, 0.056, 0.07, 0.03).box(-0.02, -0.075, -0.28, 0.056, 0.075, -0.24, Tailor.ALL);
			t.tint(0xC2CACE).tile(PeopleTiles.METAL).box(0.084, 0.3, -0.34, 0.094, 0.33, 0.04).box(0.084, -0.33, -0.32, 0.094, -0.3, 0.02);
		});
		// As tall as a man, with a slit to look through.
		add("wallshield", Hold.SHIELD, t -> {
			t.mid().tint(0x596069).tile(PeopleTiles.PLATE).block(0.06, -0.62, -0.5, 0.1, 0.56, 0.24, 0.0, 0.07, 0.0, 0.05, Tailor.ALL).tint(0x353A42).box(0.095, -0.56, -0.17, 0.125, 0.5, -0.09);
			t.near().tint(0xC9A34A).tile(PeopleTiles.METAL).box(0.098, 0.4, -0.42, 0.108, 0.43, 0.16).box(0.098, -0.52, -0.42, 0.108, -0.49, 0.16);
			t.all().glow(InteriorScene.ANIM_PULSE).tint(0x7FC8FF).plain().box(0.099, 0.24, -0.4, 0.104, 0.28, 0.14, Tailor.LEFT);
		});
	}

	static int white() {
		return InteriorAtlas.WHITE;
	}
}
