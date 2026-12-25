package com.phiro.sabercraft.client.voyage.ui;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.Bootstrap;

import com.phiro.sabercraft.voyage.OfflineScript;
import com.phiro.sabercraft.voyage.Script;

/**
 * Development tool, Phase 34: the chapter's screens as pictures, without the game (seconds instead
 * of minutes). {@code <sheet>[:how] <W>x<H>@<gui scale> de|en out.png [step ...]}, more of the same
 * after {@code ---}. Steps: {@code press:<id>}, {@code at:<id>}, {@code key:<n>}, {@code wait:<seconds>},
 * {@code mouse:<x>,<y>}, {@code ids} (says what can be pressed), {@code solve}.
 */
public final class SheetPreview implements Sheet.Host {
	private static int[] behind;
	private static int behindWide;
	private static int behindHigh;
	private static final java.util.Set<String> MISSING = new java.util.HashSet<>();
	private CompoundTag state = new CompoundTag();
	private Sheet sheet;
	private boolean open = true;

	private SheetPreview() {
	}

	public static void main(String[] args) throws Exception {
		System.setProperty("java.awt.headless", "true");
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Path root = Path.of(System.getProperty("preview.root", "."));
		PaperInk.letters(Path.of(System.getProperty("preview.client")));
		OfflineScript.read(root);
		Path back = Path.of(System.getProperty("preview.back", "/tmp/ui/back.png"));

		if (Files.exists(back)) {
			BufferedImage image = ImageIO.read(back.toFile());
			behindWide = image.getWidth();
			behindHigh = image.getHeight();
			behind = image.getRGB(0, 0, behindWide, behindHigh, null, 0, behindWide);
		}

		int from = 0;

		for (int i = 0; i <= args.length; i++) {
			if (i == args.length || args[i].equals("---")) {
				if (i > from) {
					long start = System.nanoTime();
					String[] one = Arrays.copyOfRange(args, from, i);

					try {
						new SheetPreview().run(one);
						System.out.printf("%s (%d ms)%n", one[3], (System.nanoTime() - start) / 1000000L);
					} catch (RuntimeException error) {
						System.out.println("FAILED " + String.join(" ", one));
						error.printStackTrace(System.out);
					}
				}

				from = i + 1;
			}
		}

		System.exit(0);
	}

	private void run(String[] args) throws Exception {
		String[] size = args[1].split("[x@]");
		int wide = Integer.parseInt(size[0]);
		int high = Integer.parseInt(size[1]);
		int grain = Integer.parseInt(size[2]);
		boolean german = args[2].equals("de");
		var texts = Script.texts(german);
		Words.sourceForTest(key -> {
			String text = texts.get(key);

			if (text == null) {
				if (MISSING.add(key)) {
					System.out.println("no text " + key);
				}

				return key.endsWith(".quest.s1") ? "Ein Beispiel" : key.endsWith(".quest.s2") ? "Noch ein Beispiel" : key;
			}

			return text.replace("{player}", "Phiro");
		});
		String[] what = args[0].split(":", 2);
		String how = what.length > 1 ? what[1] : "";
		this.sheet = Samples.sheet(what[0], how, this);
		this.sheet.begin(this);
		int[] back = back(wide, high);
		float mx = -50.0F;
		float my = -50.0F;
		PaperInk ink = this.frames(wide, high, grain, back, mx, my, 1.2F);

		for (String step : List.of(args).subList(4, args.length)) {
			String[] s = step.split(":", 2);

			switch (s[0]) {
				case "press" -> {
					if (!this.sheet.pressForTest(s[1])) {
						System.out.println("nothing to press: " + s[1] + " of " + this.sheet.boxesForTest());
					}
				}
				case "at" -> this.sheet.pointForTest(s[1]);
				case "key" -> this.sheet.keyDown(Integer.parseInt(s[1]), false);
				case "ids" -> System.out.println(this.sheet.boxesForTest());
				case "solve" -> this.sheet.solveForTest();
				case "mouse" -> {
					mx = Float.parseFloat(s[1].split(",")[0]);
					my = Float.parseFloat(s[1].split(",")[1]);
				}
				case "wait" -> ink = this.frames(wide, high, grain, back, mx, my, Float.parseFloat(s[1]));
				default -> throw new IllegalArgumentException(step);
			}

			if (!s[0].equals("wait") && !s[0].equals("ids")) {
				ink = this.frames(wide, high, grain, back, mx, my, 0.45F);
			}
		}

		if (!this.open) {
			System.out.println("(closed)");
		}

		ink.save(args[3]);
		System.out.println("  " + ink.shapes + " shapes, " + ink.layers + " layers");
	}

	private PaperInk frames(int wide, int high, int grain, int[] back, float mx, float my, float seconds) {
		PaperInk ink = null;
		int n = Math.max(2, Math.round(seconds * 20.0F));

		for (int i = 0; i < n; i++) {
			// (Only the last is wanted; the others may be drawn small.)
			ink = i == n - 1 ? new PaperInk(wide, high, grain, back) : new PaperInk(wide, high, grain, back) {
				@Override
				public void layer() {
					this.waiting = 0;
					this.skip();
				}
			};
			this.sheet.ticked();
			this.sheet.render(ink, mx, my, 0.05F);
		}

		return ink;
	}

	private static int[] back(int wide, int high) {
		int[] out = new int[wide * high];

		for (int y = 0; y < high; y++) {
			for (int x = 0; x < wide; x++) {
				if (behind == null) {
					out[x + y * wide] = 0xFF000000 | Ink.mix(0x5A7480, 0x8A7A5C, y / (float) high);
				} else {
					// Blurred, as the game does behind its screens.
					int r = 0;
					int g = 0;
					int b = 0;

					for (int k = 0; k < 9; k++) {
						int sx = Math.clamp(x * behindWide / wide + (k % 3 - 1) * 6, 0, behindWide - 1);
						int sy = Math.clamp(y * behindHigh / high + (k / 3 - 1) * 6, 0, behindHigh - 1);
						int c = behind[sx + sy * behindWide];
						r += c >> 16 & 255;
						g += c >> 8 & 255;
						b += c & 255;
					}

					out[x + y * wide] = 0xFF000000 | r / 9 << 16 | g / 9 << 8 | b / 9;
				}
			}
		}

		return out;
	}

	// --- What the sheet asks of the game --------------------------------------------------------------------------

	void state(CompoundTag state) {
		this.state = state;
	}

	@Override
	public void sound(String id, float volume, float pitch) {
	}

	@Override
	public void send(String action, String text, CompoundTag data) {
		System.out.println("  -> " + action + " " + text + " " + data);
	}

	@Override
	public float[] self() {
		return new float[] {352.0F, 300.0F, 220.0F};
	}

	@Override
	public void close() {
		this.open = false;
	}

	@Override
	public void show(Sheet next) {
		this.sheet = next;
		next.begin(this);
	}

	@Override
	public CompoundTag state() {
		return this.state;
	}

	@Override
	public boolean saber(Ink ink, String hilt, String colour, float yaw, float x0, float y0, float x1, float y1) {
		return false;
	}

	@Override
	public boolean figure(Ink ink, String outfit, float x0, float y0, float x1, float y1, float mouseX, float mouseY) {
		return false;
	}

	@Override
	public String key(String name) {
		return switch (name) {
			case "use" -> "RMT";
			case "chart" -> "M";
			case "handlamp" -> "C";
			default -> name.substring(0, 1).toUpperCase(java.util.Locale.ROOT);
		};
	}
}
