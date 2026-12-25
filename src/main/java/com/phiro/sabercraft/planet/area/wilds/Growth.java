package com.phiro.sabercraft.planet.area.wilds;

import java.util.ArrayList;
import java.util.List;

import com.phiro.sabercraft.planet.Noise;

/** Phase 34: what grows, grew once and lies about between the ways and the small places: in clusters that suit the ground, most of them where somebody comes by; a thin even strewing between them. */
final class Growth {
	private final Ground g;
	/** Points of the ways, every eight blocks. */
	private final List<double[]> ways = new ArrayList<>();
	/** How many props stand in each patch of 48 x 48 blocks, and how many may. */
	private final int[] patches = new int[16 * 16];
	private static final int MOST = 32;
	int count;

	Growth(Ground g) {
		this.g = g;
		g.c.props().forEach(prop -> this.patches[patch(prop.x(), prop.z())]++);
	}

	private static int patch(double x, double z) {
		return Math.clamp((int) (z / 48.0), 0, 15) * 16 + Math.clamp((int) (x / 48.0), 0, 15);
	}

	void way(double[][] points) {
		for (int i = 0; i + 1 < points.length; i++) {
			double l = Math.hypot(points[i + 1][0] - points[i][0], points[i + 1][1] - points[i][1]);

			for (double t = 0.0; t < l; t += 8.0) {
				this.ways.add(new double[] {points[i][0] + (points[i + 1][0] - points[i][0]) * t / l, points[i][1] + (points[i + 1][1] - points[i][1]) * t / l});
			}
		}
	}

	private double toWay(double x, double z) {
		double best = Double.MAX_VALUE;

		for (double[] p : this.ways) {
			best = Math.min(best, (p[0] - x) * (p[0] - x) + (p[1] - z) * (p[1] - z));
		}

		return Math.sqrt(best);
	}

	/** (Below cliffs where no way leads nothing is strewn: the land would have to be made for it.) */
	private boolean known(double x, double z) {
		return Ground.on((int) x, (int) z) && this.g.easy((int) x, (int) z);
	}

	private float r(int i, int k) {
		return Noise.hash(i, k, 23, 731);
	}

	/** The larger forms first: rock, coral, stumps, pools. */
	void forms() {
		int cell = 24;

		for (int cz = 0; cz < 768 / cell; cz++) {
			for (int cx = 0; cx < 768 / cell; cx++) {
				int id = cz * 64 + cx;
				double x = (cx + 0.15 + 0.7 * this.r(id, 1)) * cell;
				double z = (cz + 0.15 + 0.7 * this.r(id, 2)) * cell;

				if (Places.near(x, z, 7.0) || !this.known(x, z) || !this.g.free(x, z, 6.0, 0) || !this.g.free(x, z, 3.0, 0) || this.g.steep(x, z) > 3.0) {
					continue;
				}

				float chance = this.r(id, 3);
				float size = this.r(id, 4);

				switch (this.g.kind(x, z)) {
					case TURF, HEATH, MOSS, EARTH -> {
						if (chance < 0.34) {
							Shapes.crag(this.g, x, z, 2.2 + 2.6 * size, 1.6 + 3.0 * size, id);
						}
					}
					case REEF, SHELLS -> {
						if (chance < 0.62) {
							Shapes.coral(this.g, x, z, 1.8 + 2.4 * size, 2.0 + 3.6 * size, id);
						} else if (chance < 0.85) {
							Shapes.pool(this.g, x, z, 2.5 + 2.5 * size, 2.0 + 2.0 * this.r(id, 5), id);
						}
					}
					case ALGAE, MUD -> {
						if (chance < 0.36) {
							Shapes.pool(this.g, x, z, 2.5 + 3.5 * size, 2.2 + 2.6 * this.r(id, 5), id);
						} else if (chance < 0.56) {
							for (int i = 0; i < 3; i++) {
								Shapes.stump(this.g, x + 6.0 * (this.r(id, 10 + i) - 0.5), z + 6.0 * (this.r(id, 20 + i) - 0.5), 0.9 + 0.7 * this.r(id, 30 + i), 2.0 + 7.0 * this.r(id, 40 + i) * this.r(id, 50 + i), id + i);
							}
						}
					}
					case SEAFLOOR, SALT_DIRTY -> {
						if (chance < 0.2) {
							Shapes.crag(this.g, x, z, 1.8 + 2.2 * size, 1.4 + 2.2 * size, id);
						} else if (chance < 0.32) {
							Shapes.stump(this.g, x, z, 1.0 + 0.8 * size, 4.0 + 8.0 * size, id);
							Shapes.stump(this.g, x + 3.5, z - 2.0 + 4.0 * size, 0.9, 2.5, id + 1);
						} else if (chance < 0.4) {
							Shapes.coral(this.g, x, z, 1.6 + 1.6 * size, 1.8 + 2.0 * size, id);
						}
					}
					case SAND, ROCK, BONE -> {
						if (chance < 0.16) {
							Shapes.crag(this.g, x, z, 1.8 + 2.2 * size, 1.6 + 2.0 * size, id);
						}
					}
					default -> {
					}
				}
			}
		}
	}

	/** Clusters: what belongs together stands together. */
	void clusters() {
		int cell = 26;

		for (int cz = 0; cz <= 768 / cell; cz++) {
			for (int cx = 0; cx <= 768 / cell; cx++) {
				int id = 5000 + cz * 64 + cx;
				double x = (cx + 0.1 + 0.8 * this.r(id, 1)) * cell;
				double z = (cz + 0.1 + 0.8 * this.r(id, 2)) * cell;

				if (!Ground.on((int) x, (int) z) || Places.near(x, z, 1.0)) {
					continue;
				}

				double way = this.toWay(x, z);

				if (way > 26.0 && (this.r(id, 3) > 26.0 / way + 0.36 || !this.known(x, z))) {
					continue;
				}

				this.cluster(id, x, z);
			}
		}
	}

	/** The shelf's grass: wide patches that run into each other, shorter and taller, with bare ground between them. */
	void meadows() {
		// (First beside the ways, where they are seen best; what a patch has left goes to the open land.)
		this.meadows(0.0, 16.0);
		this.meadows(16.0, 45.0);
		this.meadows(45.0, 999.0);
	}

	private void meadows(double from, double to) {
		int cell = 5;
		Noise patch = new Noise(7741);

		for (int cz = 0; cz < 440 / cell; cz++) {
			for (int cx = 6; cx < 400 / cell; cx++) {
				int id = 40000 + cz * 128 + cx;
				double x = (cx + 0.1 + 0.8 * this.r(id, 1)) * cell;
				double z = (cz + 0.1 + 0.8 * this.r(id, 2)) * cell;
				double thick = patch.fbm(x, z, 34.0, 2);

				if (thick < 0.02 || Places.near(x, z, 1.0) || !this.known(x, z) || !this.g.kind(x, z).shelf() || this.g.feet(x, z) > 122.0) {
					continue;
				}

				double way = this.toWay(x, z);

				if (way < from || way >= to || way > 45.0 && this.r(id, 3) > 0.4) {
					continue;
				}

				Ground.Kind kind = this.g.kind(x, z);
				int form = kind == Ground.Kind.HEATH ? 2 : thick > 0.26 ? 1 : this.r(id, 4) < 0.14 ? 3 : 0;
				this.one(id, x, z, 1.6, "w_meadow", form);
			}
		}
	}

	/** Where still little stands: some clusters more. */
	void fill() {
		for (int i = 0; i < this.patches.length; i++) {
			for (int k = 0; k < 9 && this.patches[i] < 17; k++) {
				int id = 60000 + i * 16 + k;
				double x = (i % 16 + this.r(id, 1)) * 48.0;
				double z = (i / 16 + this.r(id, 2)) * 48.0;

				if (!Places.near(x, z, 2.0) && this.known(x, z) && this.g.taken(x, z) < 2 && this.g.steep(x, z) < 3.0) {
					this.cluster(id, x, z);
				}
			}
		}
	}

	private void cluster(int id, double x, double z) {
		Ground.Kind kind = this.g.kind(x, z);
		float what = this.r(id, 5);
		boolean high = this.g.feet(x, z) > 118.0;

		switch (kind) {
			case TURF -> {
				if (what < 0.62) {
					this.strew(id, x, z, 9.0, 11, 1.6, "w_meadow", new int[] {0, 1, 1, 0, 3});
				} else if (what < 0.84) {
					this.strew(id, x, z, 8.0, 3, 1.2, high ? "w_tree_dead" : "tree_wind", null);
					this.strew(id + 1, x, z, 8.0, 6, 1.4, "w_meadow", new int[] {0, 1});
				} else {
					this.strew(id, x, z, 8.0, 5, 1.2, "w_thorn", null);
					this.strew(id + 1, x, z, 8.0, 4, 1.0, "w_stones", new int[] {0});
				}
			}
			case HEATH -> {
				this.strew(id, x, z, 9.0, 10, 1.6, "w_meadow", new int[] {2, 2, 2, 1});
				this.strew(id + 1, x, z, 9.0, 3, 1.2, what < 0.5 ? "w_thorn" : "w_stones", what < 0.5 ? null : new int[] {0});
			}
			case MOSS -> {
				this.strew(id, x, z, 8.0, 9, 1.6, "w_meadow", new int[] {3, 3, 0});
				this.strew(id + 1, x, z, 8.0, 2, 1.2, "w_stones", new int[] {0});
			}
			case EARTH -> {
				this.strew(id, x, z, 7.0, 5, 1.2, "w_tuft", new int[] {0, 1});
				this.strew(id + 1, x, z, 7.0, 3, 1.2, "w_thorn", null);
			}
			case ROCK -> {
				if (this.g.steep(x, z) < 4.0) {
					this.strew(id, x, z, 8.0, 4, 1.5, what < 0.5 ? "w_boulder" : "w_stones", new int[] {this.g.feet(x, z) > 84.0 ? 0 : 1});

					if (high && what > 0.55) {
						this.strew(id + 1, x, z, 7.0, 2, 1.2, "w_tree_dead", null);
					}
				}
			}
			case SAND -> {
				this.strew(id, x, z, 9.0, 4, 1.0, "w_lying", new int[] {0, 0, 4, 2});

				if (what < 0.4) {
					this.strew(id + 1, x, z, 7.0, 2, 1.5, what < 0.2 ? "w_tree_fallen" : "driftwood_big", null);
				} else if (what < 0.55) {
					this.strew(id + 1, x, z, 6.0, 2, 1.0, what < 0.48 ? "bones" : "w_jars", null);
				}
			}
			case MUD -> {
				this.strew(id, x, z, 7.0, what < 0.6 ? 9 : 4, 1.0, "w_reeds", null);
				this.strew(id + 1, x, z, 9.0, 2, 1.0, "w_lying", new int[] {4, 0});
			}
			case SHELLS -> {
				this.strew(id, x, z, 8.0, 5, 1.0, "w_lying", new int[] {0});
				this.strew(id + 1, x, z, 8.0, 5, 1.0, "w_coral", null);
				this.strew(id + 2, x, z, 8.0, 3, 1.0, "w_fan", null);
			}
			case ALGAE -> {
				if (what < 0.5) {
					this.strew(id, x, z, 9.0, 12, 1.1, "w_kelp", new int[] {0, 1, 0, 1, 2});
				} else {
					this.strew(id, x, z, 7.0, 9, 1.0, "w_lily", null);
					this.strew(id + 1, x, z, 8.0, 3, 1.0, "w_fan", null);
				}
			}
			case SEAFLOOR -> {
				if (what < 0.34) {
					this.strew(id, x, z, 10.0, 12, 1.1, "w_kelp", new int[] {0, 0, 1, 2, 1});
				} else if (what < 0.6) {
					this.strew(id, x, z, 8.0, 5, 1.2, "w_stones", new int[] {1});
					this.strew(id + 1, x, z, 8.0, 4, 1.0, "w_coral", null);
				} else if (what < 0.78) {
					this.strew(id, x, z, 8.0, 3, 1.5, "w_boulder", new int[] {1});
					this.strew(id + 1, x, z, 8.0, 3, 1.0, "w_lying", new int[] {1, 0});
				} else {
					this.strew(id, x, z, 8.0, 6, 1.0, "w_fan", null);
					this.strew(id + 1, x, z, 8.0, 3, 1.0, "w_lily", null);
				}
			}
			case SALT -> this.strew(id, x, z, 9.0, what < 0.5 ? 5 : 2, 1.0, what < 0.15 ? "crystal" : "w_lying", what < 0.15 ? null : new int[] {3});
			case SALT_DIRTY -> {
				this.strew(id, x, z, 8.0, 3, 1.0, "w_stones", new int[] {1});
				this.strew(id + 1, x, z, 8.0, 3, 1.0, "w_lying", new int[] {6, 3});

				if (what < 0.3) {
					this.strew(id + 2, x, z, 8.0, 3, 1.0, "w_tree_dead", new int[] {2, 1});
				}
			}
			case REEF -> {
				this.strew(id, x, z, 9.0, 7, 1.2, "w_coral", null);
				this.strew(id + 1, x, z, 9.0, 2, 2.0, "w_coral_big", null);
				this.strew(id + 2, x, z, 9.0, 5, 1.0, "w_fan", null);
				this.strew(id + 3, x, z, 9.0, 3, 1.0, "w_lying", new int[] {5, 0});
				this.strew(id + 4, x, z, 9.0, 2, 1.0, "w_lily", null);
			}
			case BONE -> {
				this.strew(id, x, z, 9.0, 3, 1.5, "bones", null);
				this.strew(id + 1, x, z, 8.0, 6, 1.2, "w_violet", null);
			}
			case DEEP, SILT -> {
				if (what < 0.5) {
					this.strew(id, x, z, 8.0, 5, 1.2, "kelp_frond", null);
					this.strew(id + 1, x, z, 8.0, 2, 1.0, "polyps", null);
				} else {
					this.strew(id, x, z, 8.0, 4, 1.4, what < 0.75 ? "w_stones" : "w_boulder", new int[] {2});
					this.strew(id + 1, x, z, 8.0, 2, 1.0, "w_kelp", new int[] {2, 1});
				}
			}
			default -> {
			}
		}
	}

	private static int kinds(String id) {
		return switch (id) {
			case "w_meadow", "w_tuft" -> 4;
			case "w_lying" -> 8;
			default -> 3;
		};
	}

	/** Sets up to {@code n} of a thing round a place, denser in the middle, where there is room of {@code r} for each. {@code kinds}: which of its forms, one after the other. */
	void strew(int id, double x, double z, double reach, int n, double r, String what, int[] kinds) {
		for (int i = 0; i < n; i++) {
			double a = i * 2.4 + this.r(id, 60) * 6.28 + 0.7 * this.r(id, 100 + i);
			double d = reach * Math.pow((i + 0.5 * this.r(id, 140 + i)) / n, 0.72);
			this.one(id * 40 + i, x + Math.cos(a) * d, z + Math.sin(a) * d * 0.85, r, what, kinds == null ? -1 : kinds[i % kinds.length]);
		}
	}

	boolean one(int id, double x, double z, double r, String what, int kind) {
		boolean small = r <= 1.0;

		if (this.patches[patch(x, z)] >= MOST) {
			return false;
		}

		if (Places.near(x, z, 1.0) || !this.g.free(x, z, r, small ? 1 : 0) || this.g.steep(x, z) > (what.equals("w_meadow") ? 1.6 : what.equals("w_lying") ? 0.3 : 3.2)) {
			return false;
		}

		if (what.equals("w_lying") && !this.g.level(x, z, 1, 0.02)) {
			return false;
		}

		int variant = (int) (this.r(id, 7) * 240);

		if (kind >= 0) {
			variant = variant * kinds(what) + kind;
		}

		boolean wind = what.startsWith("w_tree") || what.equals("tree_wind") || what.equals("w_kelp") || what.equals("w_lily") || what.equals("w_fan");
		boolean flat = what.equals("w_drift");
		double yaw = wind ? 50.0 * (this.r(id, 8) - 0.5) : flat ? 0.0 : this.r(id, 8) * 360.0;
		this.g.put(what, x, z, yaw, variant);
		this.g.take(x, z, r, small ? 1 : 2);
		this.count++;
		this.patches[patch(x, z)]++;
		return true;
	}

	/** Single things all over the land, few. */
	void strewn() {
		int cell = 14;

		for (int cz = 0; cz < 768 / cell; cz++) {
			for (int cx = 0; cx < 768 / cell; cx++) {
				int id = 20000 + cz * 64 + cx;

				if (this.r(id, 3) > 0.42) {
					continue;
				}

				double x = (cx + this.r(id, 1)) * cell;
				double z = (cz + this.r(id, 2)) * cell;
				float what = this.r(id, 5);

				if (!this.known(x, z)) {
					continue;
				}

				switch (this.g.kind(x, z)) {
					case TURF, MOSS -> this.one(id, x, z, what < 0.7 ? 1.3 : 1.0, what < 0.7 ? "w_meadow" : what < 0.85 ? "w_tuft" : "w_stones", what < 0.7 ? (int) (what * 10) % 2 : what < 0.85 ? 3 : 0);
					case HEATH -> this.one(id, x, z, 1.3, what < 0.75 ? "w_meadow" : "w_thorn", 2);
					case EARTH -> this.one(id, x, z, 1.0, what < 0.6 ? "w_tuft" : "w_stones", what < 0.6 ? 1 : 0);
					case ROCK -> this.one(id, x, z, 1.4, what < 0.5 ? "w_boulder" : what < 0.8 ? "w_stones" : "w_thorn", this.g.feet(x, z) > 84.0 ? 0 : 1);
					case SAND -> this.one(id, x, z, 1.0, what < 0.6 ? "w_lying" : what < 0.8 ? "driftwood" : "w_stones", what < 0.3 ? 0 : what < 0.45 ? 4 : what < 0.6 ? 2 : 1);
					case MUD -> this.one(id, x, z, 1.0, what < 0.5 ? "w_reeds" : what < 0.75 ? "w_lying" : "w_stones", what < 0.5 ? -1 : what < 0.75 ? 4 : 1);
					case SHELLS, REEF -> this.one(id, x, z, 1.0, what < 0.4 ? "w_coral" : what < 0.7 ? "w_lying" : "w_fan", what < 0.4 ? -1 : what < 0.7 ? 5 : -1);
					case ALGAE -> this.one(id, x, z, 1.0, what < 0.4 ? "w_kelp" : what < 0.7 ? "w_lily" : "w_lying", what < 0.4 ? 2 : what < 0.7 ? -1 : 1);
					case SEAFLOOR -> this.one(id, x, z, 1.0, what < 0.3 ? "w_stones" : what < 0.55 ? "w_lying" : what < 0.7 ? "driftwood" : what < 0.85 ? "w_kelp" : "w_coral", what < 0.3 ? 1 : what < 0.55 ? 1 : -1);
					case SALT, SALT_DIRTY -> {
						if (what < 0.5) {
							this.one(id, x, z, 1.0, "w_lying", what < 0.35 ? 3 : 6);
						}
					}
					case DEEP, SILT -> this.one(id, x, z, 1.2, what < 0.4 ? "w_stones" : what < 0.7 ? "kelp_frond" : "w_boulder", 2);
					default -> {
					}
				}
			}
		}
	}
}
