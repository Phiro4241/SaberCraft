package com.phiro.sabercraft.planet.area.flats;

import java.util.ArrayDeque;

import com.phiro.sabercraft.planet.area.flats.Ship.Part;

/**
 * Phase 34: the hull of the wreck (thick at its closed parts, single plates at its open middle), piece by piece (half a block along the ship, half a row high): which pieces are left. The client draws
 * them ({@code WreckModels}, {@code LiningModels}), the builder makes the very same ones solid ({@link WreckBody}): one sees what one bumps into.
 */
public final class Hull {
	public static final int ROWS = Ship.ROWS * 2;
	private static final byte GONE = 0;
	private static final byte PLATE = 1;
	private static final byte GLASS = 2;
	/** By part; of the open middle only the plates that still hang on its girders. */
	private static final Hull[] HULLS = {new Hull(Ship.BOW, -1), new Hull(Ship.NAVE, (int) Math.floor(Ship.NAVE.u0 * 2.0)), new Hull(Ship.STERN, (int) Math.floor(Ship.STERN.u0 * 2.0))};

	public final Part part;
	/** The first piece along the ship. */
	public final int from;
	public final int to;
	/** By side (0 port, 1 starboard), along, row. */
	private final byte[][][] kind;
	/** The corner a torn piece has lost: 0 none, else 1 + (aft ? 1 : 0) + (upper ? 2 : 0). */
	private final byte[][][] cut;

	private Hull(Part part, int from) {
		this.part = part;
		this.from = from;
		this.to = (int) Math.ceil(part.u1 * 2.0);
		this.kind = new byte[2][this.to - from][ROWS];
		this.cut = new byte[2][this.to - from][ROWS];

		for (int side = 0; side < 2; side++) {
			for (int i = from; i < this.to; i++) {
				for (int j = 0; j < ROWS; j++) {
					double u = (i + 0.5) / 2.0;
					double[] q = Ship.skin(u, (j + 0.5) / 2.0, side == 0 ? -1 : 1, 0.0);

					if (part == Ship.NAVE) {
						this.kind[side][i - from][j] = u > Ship.frame(0) && u < Ship.frame(Ship.FRAMES - 1) && Ship.plate(u, q[0], q[1]) > 0.0 ? PLATE : GONE;
						continue;
					}

					this.kind[side][i - from][j] = Ship.glass(part, i, j) ? GLASS : Ship.door(part, side == 0 ? -1 : 1, i, j) || Ship.gap(part, u, q[0], q[1]) > 0.0 ? GONE : PLATE;
				}
			}
		}

		if (part != Ship.NAVE) {
			this.whole();
		}

		for (int pass = 0; pass < 3; pass++) {
			this.trim();
		}

		this.corners();
	}

	/** The hull of a closed part. */
	public static Hull of(Part part) {
		return HULLS[part.index];
	}

	// --- What is left --------------------------------------------------------------------------------

	private byte kind(int side, int i, int j) {
		if (j < 0) {
			return PLATE;
		}

		if (j >= ROWS) {
			// Over the ridge, on the other side.
			return this.kind(1 - side, i, 2 * ROWS - 1 - j);
		}

		// (The nose and the stern's end are closed; the other ends are torn.)
		return i < this.from ? this.part == Ship.BOW ? PLATE : GONE : i >= this.to ? this.part == Ship.STERN ? PLATE : GONE : this.kind[side][i - this.from][j];
	}

	/** Whether a piece is there. */
	public boolean plate(int side, int i, int j) {
		return this.kind(side < 0 ? 0 : 1, i, j) == PLATE;
	}

	public boolean glass(int side, int i, int j) {
		return this.kind(side < 0 ? 0 : 1, i, j) == GLASS;
	}

	/** Whether an opening was built there: glass or a door. */
	public boolean neat(int side, int i, int j) {
		return this.glass(side, i, j) || Ship.door(this.part, side, i, j);
	}

	/** The corner a piece has lost where the hull is torn aslant: 0 none, 1 fore below, 2 aft below, 3 fore above, 4 aft above. */
	public int cut(int side, int i, int j) {
		return i < this.from || i >= this.to || j < 0 || j >= ROWS ? 0 : this.cut[side < 0 ? 0 : 1][i - this.from][j];
	}

	/** Whether there is hull at a place of it: along the ship, a row. */
	public boolean at(int side, double u, double row) {
		int i = (int) Math.floor(u * 2.0);
		int j = Math.clamp((int) Math.floor(row * 2.0), 0, ROWS - 1);

		if (!this.plate(side, i, j)) {
			return false;
		}

		double a = u * 2.0 - i;
		double b = row * 2.0 - j;

		return switch (this.cut(side, i, j)) {
			case 1 -> a + b >= 1.0;
			case 2 -> 1.0 - a + b >= 1.0;
			case 3 -> a + 1.0 - b >= 1.0;
			case 4 -> 2.0 - a - b >= 1.0;
			default -> true;
		};
	}

	// --- How it is torn ------------------------------------------------------------------------------

	/** Nothing hangs in the air: only the greatest piece stays. */
	private void whole() {
		int n = this.to - this.from;
		int[][][] group = new int[2][n][ROWS];
		int groups = 0;
		int best = 0;
		int most = 0;

		for (int side = 0; side < 2; side++) {
			for (int i = 0; i < n; i++) {
				for (int j = 0; j < ROWS; j++) {
					if (this.kind[side][i][j] == GONE || group[side][i][j] != 0) {
						continue;
					}

					int count = 0;
					groups++;
					ArrayDeque<int[]> open = new ArrayDeque<>();
					open.add(new int[] {side, i, j});
					group[side][i][j] = groups;

					while (!open.isEmpty()) {
						int[] at = open.poll();
						count++;

						for (int d = 0; d < 4; d++) {
							int s = at[0];
							int ii = at[1] + (d == 0 ? 1 : d == 1 ? -1 : 0);
							int jj = at[2] + (d == 2 ? 1 : d == 3 ? -1 : 0);

							if (jj < 0 || jj >= ROWS) {
								s = 1 - s;
								jj = at[2];
							}

							if (ii >= 0 && ii < n && this.kind[s][ii][jj] != GONE && group[s][ii][jj] == 0) {
								group[s][ii][jj] = groups;
								open.add(new int[] {s, ii, jj});
							}
						}
					}

					if (count > most) {
						most = count;
						best = groups;
					}
				}
			}
		}

		for (int side = 0; side < 2; side++) {
			for (int i = 0; i < n; i++) {
				for (int j = 0; j < ROWS; j++) {
					if (group[side][i][j] != best) {
						this.kind[side][i][j] = GONE;
					}
				}
			}
		}
	}

	private int round(int side, int i, int j) {
		int n = 0;

		for (int d = 0; d < 4; d++) {
			n += this.kind(side, i + (d == 0 ? 1 : d == 1 ? -1 : 0), j + (d == 2 ? 1 : d == 3 ? -1 : 0)) != GONE ? 1 : 0;
		}

		return n;
	}

	/** No thorns, no single holes. */
	private void trim() {
		for (int side = 0; side < 2; side++) {
			for (int i = this.from; i < this.to; i++) {
				for (int j = 0; j < ROWS; j++) {
					byte kind = this.kind[side][i - this.from][j];

					if (kind == PLATE && this.round(side, i, j) < 2) {
						this.kind[side][i - this.from][j] = GONE;
					} else if (kind == GONE && this.round(side, i, j) > 2) {
						this.kind[side][i - this.from][j] = PLATE;
					}
				}
			}
		}
	}

	/** Where a piece ends the hull at two of its sides, it is torn aslant. */
	private void corners() {
		for (int side = 0; side < 2; side++) {
			for (int i = this.from; i < this.to; i++) {
				for (int j = 0; j < ROWS; j++) {
					if (this.kind[side][i - this.from][j] != PLATE || Ship.neat(this.part, side == 0 ? -1 : 1, i, j)) {
						continue;
					}

					boolean fore = this.kind(side, i - 1, j) != GONE;
					boolean aft = this.kind(side, i + 1, j) != GONE;
					boolean below = this.kind(side, i, j - 1) != GONE;
					boolean above = this.kind(side, i, j + 1) != GONE;

					if (fore != aft && below != above) {
						this.cut[side][i - this.from][j] = (byte) (1 + (fore ? 1 : 0) + (below ? 2 : 0));
					}
				}
			}
		}
	}
}
