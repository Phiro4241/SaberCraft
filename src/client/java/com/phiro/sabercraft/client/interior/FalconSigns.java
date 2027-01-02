package com.phiro.sabercraft.client.interior;

import static com.phiro.sabercraft.client.interior.FalconRooms.Y0;
import static com.phiro.sabercraft.interior.FalconInterior.*;

import java.util.Map;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.lang.SaberLanguage;

/**
 * Phase 34: how one finds the way through the Millennium Falcon: small lit signs over and beside the doorways, and
 * low lamps along the walls that run towards the boarding ramp while the ship stands on the ground.
 *
 * <p>The letters are drawn from little squares, in the language of the mod (German or English).
 */
public final class FalconSigns {
	private static final int ROWS = 5;
	private static final int AMBER = 0xFFFFC26A;
	private static final int EXIT = 0xFF9CF5C4;
	private static final float CXF = (float) CX;
	private static final float CZF = (float) CZ;
	/** How far apart the low lamps are along a wall. */
	private static final float STEP = 0.62F;

	/** The letters the signs need, a row a word; {@code <} {@code >} {@code ^} {@code v} are arrows. */
	private static final Map<Character, String> LETTERS = Map.ofEntries(
			Map.entry('A', "xxx x.x xxx x.x x.x"), Map.entry('B', "xx. x.x xx. x.x xx."), Map.entry('C', "xxx x.. x.. x.. xxx"), Map.entry('D', "xx. x.x x.x x.x xx."),
			Map.entry('E', "xxx x.. xx. x.. xxx"), Map.entry('G', "xxxx x... x.xx x..x xxxx"), Map.entry('H', "x.x x.x xxx x.x x.x"), Map.entry('I', "x x x x x"),
			Map.entry('K', "x..x x.x. xx.. x.x. x..x"), Map.entry('L', "x.. x.. x.. x.. xxx"), Map.entry('M', "x...x xx.xx x.x.x x...x x...x"), Map.entry('N', "x..x xx.x x.xx x..x x..x"),
			Map.entry('O', "xxx x.x x.x x.x xxx"), Map.entry('P', "xxx x.x xxx x.. x.."), Map.entry('Q', "xxxx x..x x..x x.xx xxxx"), Map.entry('R', "xxx. x.x. xxx. x.x. x..x"),
			Map.entry('S', "xxx x.. xxx ..x xxx"), Map.entry('T', "xxx .x. .x. .x. .x."), Map.entry('U', "x.x x.x x.x x.x xxx"), Map.entry('X', "x.x x.x .x. x.x x.x"),
			Map.entry('Y', "x.x x.x .x. .x. .x."), Map.entry('F', "xxx x.. xx. x.. x.."), Map.entry('J', "..x ..x ..x x.x xxx"), Map.entry('V', "x.x x.x x.x x.x .x."),
			Map.entry('W', "x...x x...x x.x.x xx.xx x...x"), Map.entry('Z', "xxx ..x .x. x.. xxx"), Map.entry('0', "xxx x.x x.x x.x xxx"), Map.entry('1', ".x xx .x .x .x"), Map.entry('2', "xxx ..x xxx x.. xxx"), Map.entry('3', "xxx ..x .xx ..x xxx"), Map.entry('4', "x.x x.x xxx ..x ..x"),
			Map.entry(' ', ".. .. .. .. .."), Map.entry('<', "..x.. .x... xxxxx .x... ..x.."), Map.entry('>', "..x.. ...x. xxxxx ...x. ..x.."),
			Map.entry('^', "..x.. .xxx. x.x.x ..x.. ..x.."), Map.entry('v', "..x.. ..x.. x.x.x .xxx. ..x.."));

	private FalconSigns() {
	}

	/** Every word of the signs, German and English. */
	private static final String[][] WORDS = {{"AUSGANG", "EXIT"}, {"MASCHINEN", "ENGINES"}, {"LADERAUM", "CARGO"}, {"QUARTIERE", "QUARTERS"}, {"BORDARZT", "MEDBAY"}, {"COCKPIT", "COCKPIT"}};

	/** What the signs could not write (for tests): none, one hopes. */
	public static java.util.List<String> unwritten() {
		java.util.List<String> bad = new java.util.ArrayList<>();

		for (String[] words : java.util.stream.Stream.of(WORDS, DestroyerFittings.WORDS).flatMap(java.util.Arrays::stream).toList()) {
			for (String word : words) {
				if (!word.chars().allMatch(c -> LETTERS.containsKey((char) c))) {
					bad.add(word);
				}
			}
		}

		return bad;
	}

	private static String word(int which) {
		return word(WORDS[which]);
	}

	/** One of the two: German or English. */
	static String word(String[] words) {
		return words[Minecraft.getInstance() != null && SaberLanguage.effective().startsWith("de") ? 0 : 1];
	}

	static void build(MeshBuilder b) {
		String exit = word(0);
		String cockpit = word(5);
		String engines = word(1);
		String cargo = word(2);
		String quarters = word(3);
		// In the hold, over its four doorways.
		round(b, 2.6F, (float) HOLD_WALL, Y0 + 3.52F, true, "^ " + exit, EXIT, 0.052F);
		round(b, 88.0F, (float) HOLD_WALL, Y0 + 3.52F, true, "^ " + engines, AMBER, 0.036F);
		round(b, 180.0F, (float) HOLD_WALL, Y0 + 3.52F, true, "^ " + quarters, AMBER, 0.036F);
		round(b, -88.0F, (float) HOLD_WALL, Y0 + 3.52F, true, "^ " + cargo, AMBER, 0.036F);

		// All round the ring corridor, on its outer wall: the nearer way to the ramp. (Between the ribs, clear of the doorways.)
		for (float a : new float[] {15.0F, 45.0F, 72.0F, 105.0F, 135.0F, 165.0F}) {
			round(b, a, (float) RING_OUT_WALL, Y0 + 2.15F, true, "< " + exit, EXIT, 0.04F);
		}

		for (float a : new float[] {-15.0F, -72.0F, -105.0F, -165.0F}) {
			round(b, a, (float) RING_OUT_WALL, Y0 + 2.15F, true, exit + " >", EXIT, 0.04F);
		}

		// Beside the doors: what is behind them.
		round(b, -39.5F, (float) RING_OUT_WALL, Y0 + 2.15F, true, cockpit + " >", AMBER, 0.034F);
		round(b, 97.0F, (float) RING_OUT_WALL, Y0 + 2.15F, true, engines, AMBER, 0.034F);
		round(b, 144.5F, (float) RING_OUT_WALL, Y0 + 2.15F, true, word(4) + " >", AMBER, 0.034F);
		round(b, -143.5F, (float) RING_OUT_WALL, Y0 + 2.15F, true, "< " + quarters, AMBER, 0.034F);
		round(b, -123.0F, (float) RING_OUT_WALL, Y0 + 2.15F, true, "< " + cargo, AMBER, 0.034F);
		// Out of the cockpit's tube one looks at the corridor's inner wall.
		round(b, -35.0F, (float) RING_IN_WALL, Y0 + 2.15F, false, "< " + exit, EXIT, 0.04F);
		// Into the ramp hall, and over the hatch at its foot.
		plate(b, new Vector3f(30.94F, Y0 + 2.8F, 31.0F), new Vector3f(0, 0, 1), new Vector3f(-1, 0, 0), exit, EXIT, 0.044F);
		plate(b, new Vector3f(35.5F, 6.62F, 41.94F), new Vector3f(-1, 0, 0), new Vector3f(0, 0, -1), "v " + exit + " v", EXIT, 0.075F);
		lamps(b);
	}

	/** A sign on one of the round walls; {@code inside}: read from within the circle. */
	private static void round(MeshBuilder b, float angle, float r, float y, boolean inside, String text, int colour, float size) {
		float c = Mth.cos(angle * Mth.DEG_TO_RAD);
		float s = Mth.sin(angle * Mth.DEG_TO_RAD);
		float side = inside ? 1.0F : -1.0F;
		// A flat plate before a curved wall: its ends stand against the wall (inside), or its middle does.
		float half = (columns(text) + 3) * size * 0.5F;
		float off = 0.03F + (inside ? 0.0F : 0.0F) + half * half / (2.0F * r);
		plate(b, new Vector3f(CXF + c * (r - side * off), y, CZF + s * (r - side * off)), new Vector3f(-s * side, 0, c * side), new Vector3f(-c * side, 0, -s * side), text, colour, size);
	}

	private static int columns(String text) {
		int columns = -1;

		for (int i = 0; i < text.length(); i++) {
			columns += LETTERS.get(text.charAt(i)).indexOf(' ') + 1;
		}

		return columns;
	}

	/** A dark plate round {@code middle} with lit letters: {@code right} and {@code out} as its reader sees them. */
	static void plate(MeshBuilder b, Vector3f middle, Vector3f right, Vector3f out, String text, int colour, float size) {
		float wide = (columns(text) + 3) * size;
		float tall = (ROWS + 2.4F) * size;
		float deep = 0.025F;
		Vector3f corner = new Vector3f(middle).add(new Vector3f(right).mul(-wide * 0.5F)).add(0.0F, tall * 0.5F, 0.0F).add(new Vector3f(out).mul(deep));
		Vector3f across = new Vector3f(right).mul(wide);
		Vector3f down = new Vector3f(0.0F, -tall, 0.0F);
		Vector3f back = new Vector3f(out).mul(-deep - 0.12F);
		b.layer(Layer.SOLID).worldLight().white().tile(InteriorAtlas.FAL_METAL_DARK, 1.0F);
		b.rect(corner, across, down);
		// Its narrow sides, back to the wall.
		b.rect(new Vector3f(corner).add(back), across, new Vector3f(back).negate());
		b.rect(new Vector3f(corner).add(down), across, back);
		b.rect(new Vector3f(corner).add(back), new Vector3f(back).negate(), down);
		b.rect(new Vector3f(corner).add(across), back, down);
		b.layer(Layer.GLOW).fullBright().colour(colour).fit(InteriorAtlas.WHITE);
		Vector3f pen = new Vector3f(corner).add(new Vector3f(right).mul(1.5F * size)).add(0.0F, -1.2F * size, 0.0F).add(new Vector3f(out).mul(0.004F));
		int at = 0;

		for (int i = 0; i < text.length(); i++) {
			String[] rows = LETTERS.get(text.charAt(i)).split(" ");

			for (int row = 0; row < ROWS; row++) {
				int from = -1;

				// (What is lit side by side is one piece.)
				for (int column = 0; column <= rows[row].length(); column++) {
					boolean lit = column < rows[row].length() && rows[row].charAt(column) == 'x';

					if (lit && from < 0) {
						from = column;
					} else if (!lit && from >= 0) {
						b.rect(new Vector3f(pen).add(new Vector3f(right).mul((at + from) * size)).add(0.0F, -row * size, 0.0F), new Vector3f(right).mul((column - from) * size), new Vector3f(0.0F, -size, 0.0F));
						from = -1;
					}
				}
			}

			at += rows[0].length() + 1;
		}

		b.layer(Layer.SOLID).worldLight().white();
	}

	// --- The low lamps ----------------------------------------------------------------------------

	/** Along the walls to the ramp and down it, each row of them in the order one walks. */
	private static void lamps(MeshBuilder b) {
		b.layer(Layer.GLOW).fullBright().colour(EXIT).anim(InteriorScene.ANIM_WAY).fit(InteriorAtlas.WHITE);
		float y = Y0 + 0.012F;
		float r = (float) RING_OUT_WALL - 0.22F;
		float turn = STEP / r * Mth.RAD_TO_DEG;

		for (int side = -1; side <= 1; side += 2) {
			for (float a = 178.0F; a > 9.0F; a -= turn) {
				float from = side * a * Mth.DEG_TO_RAD;
				float to = side * (a - turn * 0.42F) * Mth.DEG_TO_RAD;
				lamp(b, new Vector3f(CXF + Mth.cos(from) * r, y, CZF + Mth.sin(from) * r), new Vector3f(CXF + Mth.cos(to) * r, y, CZF + Mth.sin(to) * r));
			}
		}

		// Out of the hold, across the corridor and through the doorway into the ramp hall.
		for (float z : new float[] {30.12F, 31.88F}) {
			row(b, new Vector3f(26.2F, y, z), new Vector3f(33.2F, y, z));
		}

		// Out of the cockpit.
		row(b, new Vector3f(38.6F, y, 24.86F), new Vector3f(31.4F, y, 24.86F));

		// Down the ramp, along both walls.
		float foot = (float) rampHeight(RAMP_TOP_Z + 4) + 0.012F;

		for (float x : new float[] {33.35F, 37.65F}) {
			row(b, new Vector3f(x, y, 32.2F), new Vector3f(x, y, RAMP_TOP_Z));
			row(b, new Vector3f(x, y + 0.006F, RAMP_TOP_Z), new Vector3f(x, foot + 0.006F, RAMP_TOP_Z + 4));
		}

		b.anim(0);

		// Round the hatch.
		b.colour(EXIT).fit(InteriorAtlas.WHITE);

		for (float x : new float[] {33.86F, 37.08F}) {
			b.rect(new Vector3f(x + 0.06F, 5.95F, 41.96F), new Vector3f(-0.06F, 0.0F, 0.0F), new Vector3f(0.0F, -2.85F, 0.0F));
		}

		b.white().layer(Layer.SOLID).worldLight();
	}

	private static void row(MeshBuilder b, Vector3f from, Vector3f to) {
		Vector3f way = new Vector3f(to).sub(from);
		int n = Math.max(1, Math.round(way.length() / STEP));

		for (int i = 0; i < n; i++) {
			lamp(b, new Vector3f(from).add(new Vector3f(way).mul(i / (float) n)), new Vector3f(from).add(new Vector3f(way).mul((i + 0.42F) / n)));
		}
	}

	/** One of them, flat on the floor. */
	private static void lamp(MeshBuilder b, Vector3f from, Vector3f to) {
		Vector3f along = new Vector3f(to).sub(from);
		Vector3f side = new Vector3f(-along.z, 0.0F, along.x).normalize(0.025F);
		b.polyFacing(java.util.List.of(new Vector3f(from).add(side), new Vector3f(to).add(side), new Vector3f(to).sub(side), new Vector3f(from).sub(side)), new Vector3f(0, 1, 0));
	}
}
