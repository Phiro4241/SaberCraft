package com.phiro.sabercraft.voyage;

import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

import com.phiro.sabercraft.SaberCraft;
import com.phiro.sabercraft.character.Outfit;
import com.phiro.sabercraft.character.OutfitSync;
import com.phiro.sabercraft.saber.SaberVariant;

/**
 * Phase 34: how the player looks: hilt and blade of the saber from what was found
 * ({@code got.part.*}, {@code got.crystal.*}), clothes that were bought ({@code own.outfit.*}), the
 * paint of the speeder ({@code paint.*}). Only looks, and all of it can be taken back; what is worn is
 * a flag {@code wear.<what>.<which>}, the player's own looks come back with the chapter's end.
 */
public final class Wardrobe implements Feature {
	/** The hilts there are, the first one is the player's own. */
	public static final List<String> HILTS = List.of("sentinel", "standard", "guardian", "kenobi", "skywalker", "anakin", "dooku", "tano", "ezra", "rey", "crossguard", "dark_lord");
	/** Which of them are found (the others are sold). */
	public static final int FOUND = 9;
	public static final List<String> BLADES = List.of("green", "blue", "purple", "yellow", "red", "white");
	/** Clothes: the player's own first. */
	public static final List<String> OUTFITS = List.of("", "wanderer", "scout", "sentinel", "twilight", "shadow");
	public static final int PAINTS = 9;

	/** Whether the player has it. {@code what}: hilt, blade, outfit, paint. */
	public static boolean owns(VoyageSession s, String what, String which) {
		return owns(s::has, what, which);
	}

	/** The same for the client, which knows the flags. */
	public static boolean owns(java.util.function.Predicate<String> has, String what, String which) {
		return switch (what) {
			case "hilt" -> which.equals("sentinel") || HILTS.contains(which) && has.test("got.part." + which);
			case "blade" -> which.equals("green") || BLADES.contains(which) && has.test("got.crystal." + which);
			case "outfit" -> which.isEmpty() || OUTFITS.contains(which) && has.test("own.outfit." + which);
			case "paint" -> which.equals("0") || has.test("paint." + which);
			default -> false;
		};
	}

	/** What is worn now. */
	public static String worn(VoyageSession s, String what) {
		if ("paint".equals(what)) {
			return String.valueOf(s.count("speeder.paint"));
		}

		String prefix = "wear." + what + ".";

		for (String flag : s.progress().flags) {
			if (flag.startsWith(prefix) && owns(s, what, flag.substring(prefix.length()))) {
				return flag.substring(prefix.length());
			}
		}

		return switch (what) {
			case "hilt" -> "sentinel";
			case "blade" -> "green";
			default -> "";
		};
	}

	/** Puts it on. Returns whether the player had it. */
	public static boolean wear(VoyageSession s, String what, String which) {
		if (!owns(s, what, which)) {
			return false;
		}

		if ("paint".equals(what)) {
			s.count("speeder.paint", Integer.parseInt(which));
			Actor speeder = s.actor(Vehicles.SPEEDER);

			if (speeder != null) {
				speeder.look = "speeder:" + which;
			}

			return true;
		}

		String prefix = "wear." + what + ".";

		for (String flag : List.copyOf(s.progress().flags)) {
			if (flag.startsWith(prefix)) {
				s.unset(flag);
			}
		}

		if (!which.isEmpty()) {
			s.set(prefix + which);
		}

		if ("outfit".equals(what)) {
			dress(s);
		} else if (Kit.drawn(s)) {
			s.player().getInventory().setItem(s.player().getInventory().getSelectedSlot(), Kit.saber(s));
			s.player().inventoryMenu.broadcastChanges();
		} else {
			Kit.fit(s);
		}

		return true;
	}

	/** The saber in the looks chosen for it. */
	static SaberVariant saber(VoyageSession s) {
		return new SaberVariant(SaberCraft.id(worn(s, "hilt")), SaberCraft.id(worn(s, "blade")), SaberVariant.SORESU);
	}

	/** The clothes chosen; without any the player's own skin, as in the first chapter. */
	private static void dress(VoyageSession s) {
		String outfit = worn(s, "outfit");
		Identifier id = outfit.isEmpty() ? Outfit.PLAIN : Outfit.clothes(outfit);
		OutfitSync.override(s.player(), id);
	}

	@Override
	public void begin(VoyageSession s) {
		dress(s);
	}

	@Override
	public void end(VoyageSession s) {
		OutfitSync.override(s.player(), null);
	}

	@Override
	public boolean action(VoyageSession s, String action, String text, CompoundTag data) {
		if (action.equals("wear")) {
			String[] what = text.split(":", 2);

			if (what.length == 2 && !s.filming()) {
				wear(s, what[0], what[1]);
			}

			return true;
		}

		if (action.equals("learn")) {
			CompoundTag tag = new CompoundTag();
			String no = Skills.learn(s, text);
			tag.putString("id", text);

			if (no != null) {
				tag.putString("refused", no);
			}

			s.cue("learnt", tag);
			return true;
		}

		return false;
	}

	@Override
	public void state(VoyageSession s, CompoundTag state) {
		CompoundTag worn = new CompoundTag();

		for (String what : List.of("hilt", "blade", "outfit", "paint")) {
			worn.putString(what, worn(s, what));
		}

		state.put("worn", worn);
	}
}
