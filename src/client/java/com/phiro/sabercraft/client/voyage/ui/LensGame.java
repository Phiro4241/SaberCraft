package com.phiro.sabercraft.client.voyage.ui;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import net.minecraft.nbt.CompoundTag;

/**
 * Phase 34: a beam of light and mirrors on pivots: each is turned until the light finds its way to
 * every glass. Some mirrors let half of it through.
 */
final class LensGame extends GameSheet {
	private static final int ACROSS = 11;
	private static final int DOWN = 7;
	private static final int[] DX = {1, 1, 0, -1, -1, -1, 0, 1};
	private static final int[] DY = {0, 1, 1, 1, 0, -1, -1, -1};

	private static final class Mirror {
		int x;
		int y;
		/** The way the glass stands (eighths of half a turn): light going d comes out going (at - d). */
		int at;
		int right;
		boolean half;
		float shown;
	}

	private record Ray(float x0, float y0, float x1, float y1, boolean whole) {
	}

	private final List<Mirror> mirrors = new ArrayList<>();
	private final List<int[]> glasses = new ArrayList<>();
	private final List<int[]> rocks = new ArrayList<>();
	private int row;
	private List<Ray> rays = List.of();
	private int lit;

	LensGame(CompoundTag tag) {
		super(tag);

		while (!this.make()) {
			this.mirrors.clear();
			this.glasses.clear();
			this.rocks.clear();
		}

		for (Mirror mirror : this.mirrors) {
			mirror.at = Math.floorMod(mirror.right + 1 + this.random.nextInt(this.level == 0 ? 2 : 7), 8);
			mirror.shown = mirror.at * 22.5F;
		}

		this.trace();

		if (this.lit == this.glasses.size()) {
			// (Not solved before it began.)
			this.mirrors.getFirst().at = Math.floorMod(this.mirrors.getFirst().right + 3, 8);
			this.trace();
		}
	}

	private boolean free(int x, int y) {
		return x >= 0 && y >= 0 && x < ACROSS && y < DOWN && this.mirrors.stream().noneMatch(m -> m.x == x && m.y == y) && this.glasses.stream().noneMatch(g -> g[0] == x && g[1] == y);
	}

	/** A way of light from mirror to mirror to the glass; false: it did not work out. */
	private boolean make() {
		int many = 2 + this.level;
		int split = this.level >= 2 ? this.random.nextInt(many - 1) : -1;
		boolean[] used = new boolean[ACROSS * DOWN];
		this.row = 1 + this.random.nextInt(DOWN - 2);
		int x = -1;
		int y = this.row;
		int way = 0;

		for (int k = 0; k <= many; k++) {
			int far = 2 + this.random.nextInt(k == 0 ? 5 : 3);

			for (int step = 1; step <= far; step++) {
				int nx = x + DX[way] * step;
				int ny = y + DY[way] * step;

				if (!this.free(nx, ny) || used[nx + ny * ACROSS]) {
					return false;
				}
			}

			for (int step = 1; step <= far; step++) {
				used[x + DX[way] * step + (y + DY[way] * step) * ACROSS] = true;
			}

			x += DX[way] * far;
			y += DY[way] * far;

			if (k == many) {
				this.glasses.add(new int[] {x, y});
				break;
			}

			Mirror mirror = new Mirror();
			mirror.x = x;
			mirror.y = y;
			int out = Math.floorMod(way + (this.random.nextBoolean() ? 1 : -1) * (1 + this.random.nextInt(3)), 8);
			mirror.right = Math.floorMod(out + way, 8);
			mirror.half = k == split;
			this.mirrors.add(mirror);

			if (mirror.half) {
				int more = 2 + this.random.nextInt(2);

				for (int step = 1; step <= more; step++) {
					int nx = x + DX[way] * step;
					int ny = y + DY[way] * step;

					if (!this.free(nx, ny) || used[nx + ny * ACROSS]) {
						return false;
					}

					used[nx + ny * ACROSS] = true;
				}

				this.glasses.add(new int[] {x + DX[way] * more, y + DY[way] * more});
			}

			way = out;
		}

		for (int k = 0, tries = 0; k < this.level * 2 && tries < 60; tries++) {
			int rx = 1 + this.random.nextInt(ACROSS - 1);
			int ry = this.random.nextInt(DOWN);

			if (!used[rx + ry * ACROSS]) {
				used[rx + ry * ACROSS] = true;
				this.rocks.add(new int[] {rx, ry});
				k++;
			}
		}

		return true;
	}

	/** Lets the light run. */
	private void trace() {
		List<Ray> out = new ArrayList<>();
		boolean[] hit = new boolean[this.glasses.size()];
		List<int[]> open = new ArrayList<>();
		open.add(new int[] {-1, this.row, 0, 1});

		for (int guard = 0; !open.isEmpty() && guard < 40; guard++) {
			int[] ray = open.removeFirst();
			int x = ray[0];
			int y = ray[1];
			int way = ray[2];

			while (true) {
				int nx = x + DX[way];
				int ny = y + DY[way];

				if (nx < 0 || ny < 0 || nx >= ACROSS || ny >= DOWN) {
					out.add(new Ray(ray[0], ray[1], x + DX[way] * 0.55F, y + DY[way] * 0.55F, ray[3] == 1));
					break;
				}

				x = nx;
				y = ny;
				int fx = x;
				int fy = y;
				int glass = -1;

				for (int g = 0; g < this.glasses.size(); g++) {
					glass = this.glasses.get(g)[0] == x && this.glasses.get(g)[1] == y ? g : glass;
				}

				Mirror mirror = this.mirrors.stream().filter(m -> m.x == fx && m.y == fy).findFirst().orElse(null);
				boolean rock = this.rocks.stream().anyMatch(r -> r[0] == fx && r[1] == fy);

				if (glass >= 0 || rock || mirror != null) {
					float back = rock ? 0.28F : 0.0F;
					out.add(new Ray(ray[0], ray[1], x - DX[way] * back, y - DY[way] * back, ray[3] == 1));

					if (glass >= 0) {
						hit[glass] = true;
					}

					if (mirror != null) {
						int turned = Math.floorMod(mirror.at - way, 8);

						if (turned != way && turned != Math.floorMod(way + 4, 8)) {
							open.add(new int[] {x, y, turned, mirror.half ? 0 : ray[3]});
						}

						if (mirror.half) {
							open.add(new int[] {x, y, way, 0});
						}
					}

					break;
				}
			}
		}

		this.rays = out;
		int now = 0;

		for (boolean one : hit) {
			now += one ? 1 : 0;
		}

		this.lit = now;
		this.hits = hit;
	}

	private boolean[] hits = new boolean[0];

	private void turn(Mirror mirror, int way) {
		if (this.over()) {
			return;
		}

		this.touched = true;
		mirror.at = Math.floorMod(mirror.at + way, 8);
		this.goal.merge(mirror, way * 22.5F, Float::sum);
		this.host.sound("voyage.ui_tick", 0.45F, 0.8F);
		int before = this.lit;
		this.trace();

		if (this.lit > before) {
			this.good(1.0F + this.lit * 0.1F);
		}

		if (this.lit == this.glasses.size()) {
			this.win();
		}
	}

	/** How far each still has to turn on the screen. */
	private final java.util.Map<Mirror, Float> goal = new java.util.HashMap<>();

	@Override
	protected String[] hints() {
		return new String[] {"Q E", Words.of("game.turn")};
	}

	@Override
	protected boolean key(int key) {
		if (key == GLFW.GLFW_KEY_Q || key == GLFW.GLFW_KEY_E) {
			if (this.at.startsWith("mirror.")) {
				this.turn(this.mirrors.get(Integer.parseInt(this.at.substring(7))), key == GLFW.GLFW_KEY_Q ? -1 : 1);
			} else {
				this.focus("mirror.0");
			}

			return true;
		}

		return false;
	}

	@Override
	protected void play(float x0, float y0, float x1, float y1) {
		Ink ink = this.ink;
		float cell = Math.min((x1 - x0 - 16.0F) / ACROSS, (y1 - y0 - 4.0F) / DOWN);
		float ox = (x0 + x1) / 2.0F - cell * (ACROSS - 1) / 2.0F;
		float oy = (y0 + y1) / 2.0F - cell * (DOWN - 1) / 2.0F;
		float l = ox - cell * 0.62F;
		float r = ox + cell * (ACROSS - 0.38F);
		float t = oy - cell * 0.56F;
		float b = oy + cell * (DOWN - 0.44F);
		ink.glass(l, t, r, b, 6.0F, Ink.tone(0x0A2A30, 0.8F), Ink.tone(0x030F13, 0.92F));
		ink.edge(l, t, r, b, 6.0F, Ink.tone(SALT, 0.32F));

		for (int y = 0; y < DOWN; y++) {
			for (int x = 0; x < ACROSS; x++) {
				ink.spot(ox + x * cell, oy + y * cell, 0.45F, Ink.tone(SALT, 0.20F));
			}
		}

		for (int[] rock : this.rocks) {
			float x = ox + rock[0] * cell;
			float y = oy + rock[1] * cell;
			float[] shape = new float[14];

			for (int k = 0; k < 7; k++) {
				float far = cell * (0.27F + 0.10F * part(rock[0] * 31 + rock[1] * 7 + k));
				shape[k * 2] = x + far * (float) Math.cos(k * Math.PI * 2.0 / 7.0);
				shape[k * 2 + 1] = y + far * (float) Math.sin(k * Math.PI * 2.0 / 7.0);
			}

			ink.area(shape, Ink.tone(0x12272B, 1.0F));
			ink.path(shape, true, 0.8F, Ink.tone(SALT, 0.34F));
		}

		// The light.
		float glory = this.glory();

		for (Ray ray : this.rays) {
			float ax = ox + ray.x0 * cell;
			float ay = oy + ray.y0 * cell;
			float bx = ox + ray.x1 * cell;
			float by = oy + ray.y1 * cell;
			float much = ray.whole ? 1.0F : 0.72F;
			ink.line(ax, ay, bx, by, cell * (0.42F + 0.2F * glory), Ink.tone(LAMP, 0.12F * much));
			ink.line(ax, ay, bx, by, cell * 0.17F, Ink.tone(LAMP, 0.42F * much));
			ink.line(ax, ay, bx, by, 1.1F, Ink.tone(0xFFF4D8, 0.98F * much));
			float far = (float) Math.hypot(bx - ax, by - ay);

			// Dust in it.
			for (int k = 0; k < far / 9.0F; k++) {
				float s = (part(k * 13 + Math.round(ax)) + this.time * 0.05F * (0.5F + part(k))) % 1.0F;
				float side = (part(k * 7 + Math.round(ay)) - 0.5F) * cell * 0.28F;
				ink.spot(ax + (bx - ax) * s - (by - ay) / far * side, ay + (by - ay) * s + (bx - ax) / far * side, 0.45F, Ink.tone(0xFFF4D8, 0.6F * much));
			}
		}

		float sy = oy + this.row * cell;
		this.lamp(l + 1.0F, sy, 3.6F, 1.0F);

		for (int g = 0; g < this.glasses.size(); g++) {
			float x = ox + this.glasses.get(g)[0] * cell;
			float y = oy + this.glasses.get(g)[1] * cell;
			float on = this.lit("glass." + g, this.hits[g]);
			ink.glow(x, y, cell * (1.0F + 0.5F * glory), Ink.tone(LAMP, 0.75F * on));
			ink.spot(x, y, cell * 0.30F, Ink.mix(Ink.tone(0x123438, 1.0F), Ink.tone(0xFFE7B4, 1.0F), on));
			ink.ring(x, y, cell * 0.36F, 1.2F, Ink.mix(Ink.tone(SALT, 0.75F), Ink.tone(LAMP, 1.0F), on));
			ink.arc(x, y, cell * 0.22F, 200.0F, 270.0F, 0.8F, Ink.tone(SALT, 0.8F));

			if (on < 0.5F) {
				float beat = this.time * 0.5F % 1.0F;
				ink.ring(x, y, cell * (0.36F + 0.22F * beat), 0.7F, Ink.tone(TEAL, 0.5F * (1.0F - beat)));
			}
		}

		for (int i = 0; i < this.mirrors.size(); i++) {
			this.mirror(i, ox, oy, cell);
		}
	}

	private void mirror(int i, float ox, float oy, float cell) {
		Ink ink = this.ink;
		Mirror mirror = this.mirrors.get(i);
		float x = ox + mirror.x * cell;
		float y = oy + mirror.y * cell;
		float s = cell * 0.46F;
		boolean at = this.box("mirror." + i, x - s, y - s, x + s, y + s, () -> this.turn(mirror, 1));
		float near = this.lit("near." + i, at && !this.over());
		float todo = this.goal.getOrDefault(mirror, 0.0F);
		float step = todo * (1.0F - (float) Math.exp(-this.passed * 16.0F));
		mirror.shown += step;
		this.goal.put(mirror, todo - step);
		ink.spot(x, y, s * 0.9F, Ink.tone(0x0C2B31, 0.55F + 0.3F * near));
		ink.ring(x, y, s * 0.9F, 0.8F + near * 0.7F, Ink.mix(Ink.tone(SALT, 0.35F), Ink.tone(LAMP, 1.0F), near));

		for (int k = 0; k < 8; k++) {
			double a = Math.toRadians(k * 45.0);
			ink.line(x + s * 0.9F * (float) Math.cos(a), y + s * 0.9F * (float) Math.sin(a), x + s * 0.76F * (float) Math.cos(a), y + s * 0.76F * (float) Math.sin(a), 0.6F, Ink.tone(SALT, 0.4F));
		}

		ink.push().move(x, y).turn(mirror.shown);
		float w = s * 0.82F;

		if (mirror.half) {
			ink.fill(-w, -1.6F, w, 1.6F, Ink.tone(0x7FE6D8, 0.42F));
			ink.line(-w, -1.6F, w, -1.6F, 0.8F, Ink.tone(0xD8FFF8, 0.95F));
			ink.line(-w, 1.6F, w, 1.6F, 0.8F, Ink.tone(0xD8FFF8, 0.95F));
		} else {
			ink.fill(-w, 0.0F, w, 1.9F, Ink.tone(0x2A4A4C, 1.0F));
			ink.fill(-w, -1.9F, w, 0.1F, Ink.tone(0xCFEDE6, 1.0F));
			ink.line(-w, -1.9F, w, -1.9F, 0.7F, Ink.tone(0xFFFFFF, 1.0F));
		}

		ink.spot(-w, 0.0F, 1.5F, Ink.tone(0xF0B45A, 1.0F));
		ink.spot(w, 0.0F, 1.5F, Ink.tone(0xF0B45A, 1.0F));
		ink.pop();
	}

	@Override
	public void solveForTest() {
		for (Mirror mirror : this.mirrors) {
			if (mirror.at != mirror.right) {
				this.turn(mirror, Math.floorMod(mirror.right - mirror.at, 8));
			}
		}
	}
}
