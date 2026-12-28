package com.phiro.sabercraft.client.planet.prop;

import com.phiro.sabercraft.client.interior.InteriorAtlas;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.planet.PropModels;

/** Phase 34: the shapes of {@link com.phiro.sabercraft.planet.prop.CommonProps}: crates, barrels, sacks, tools; the other half is in its helpers. */
final class CommonModels {
	private CommonModels() {
	}

	static void init() {
		PropModels.add("crate_wood", Kit.of(CommonModels::crateWood));
		PropModels.add("crate_small", Kit.of(CommonModels::crateSmall));
		PropModels.add("crate_open", Kit.of(CommonModels::crateOpen));
		PropModels.add("crate_stack", Kit.of(CommonModels::crateStack));
		PropModels.add("crate_metal", Kit.of(CommonModels::crateMetal));
		PropModels.add("crate_long", Kit.of(CommonModels::crateLong));
		PropModels.add("crate_imperial", Kit.of(CommonModels::crateImperial));
		PropModels.add("barrel", Kit.of(CommonModels::barrel));
		PropModels.add("barrel_open", Kit.of(CommonModels::barrelOpen));
		PropModels.add("barrel_lying", Kit.of(CommonModels::barrelLying));
		PropModels.add("drum", Kit.of(CommonModels::drum));
		PropModels.add("sacks", Kit.of(CommonModels::sacks));
		PropModels.add("sack_open", Kit.of(CommonModels::sackOpen));
		PropModels.add("canisters", Kit.of(CommonModels::canisters));
		PropModels.add("gas_bottles", Kit.of(CommonModels::gasBottles));
		PropModels.add("tarp_heap", Kit.of(CommonModels::tarpHeap));
		PropModels.add("rope_coil", Kit.of(CommonModels::ropeCoil));
		PropModels.add("chain_pile", Kit.of(CommonModels::chainPile));
		PropModels.add("chain_hung", Kit.of(CommonModels::chainHung));
		PropModels.add("bucket", Kit.of(CommonModels::bucket));
		PropModels.add("broom", Kit.of(CommonModels::broom));
		PropModels.add("tool_rack", Kit.of(CommonModels::toolRack));
		PropModels.add("workbench", Kit.of(CommonModels::workbench));
		PropModels.add("handcart", Kit.of(CommonModels::handcart));
		PropModels.add("ladder_leaning", Kit.of(CommonModels::ladderLeaning));
		PropModels.add("rungs_2", Kit.of(CommonModels::rungs));
		CommonSeats.init();
		CommonLamps.init();
		CommonMachines.init();
		CommonWild.init();
	}

	// --- Crates --------------------------------------------------------------------------------------

	/** A wooden crate on its foot's middle: planked sides, corner boards, battens, a brace; {@code lid}: closed by boards. */
	static void crate(Kit k, double w, double h, double d, int tile, int colour, boolean lid) {
		double x = w / 2;
		double z = d / 2;
		double t = 0.035;
		int post = Kit.shade(colour, 1.08);
		// The planked box, a little inside of its frame.
		k.mat(tile, Kit.shade(colour, 0.9)).box(-x + t, 0.03, -z + t, x - t, h + 0.002, z - t, Kit.SIDES, 0);
		k.mat(CommonTiles.BOARD_GREY, post);

		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				double cx = sx * (x - 0.05);
				double cz = sz * (z - 0.05);
				k.board(cx - 0.05, 0, cz - 0.05, cx + 0.05, h, cz + 0.05);
			}
		}

		for (int s = -1; s <= 1; s += 2) {
			for (double y : new double[] {0.04, h - 0.13}) {
				double z0 = s < 0 ? -z : z - 0.05;
				double x0 = s < 0 ? -x : x - 0.05;
				k.box(-x + 0.1, y, z0 + 0.005, x - 0.1, y + 0.1, z0 + 0.045, s < 0 ? Kit.UP | Kit.DOWN | Kit.NORTH : Kit.UP | Kit.DOWN | Kit.SOUTH, 0);
				k.box(x0 + 0.005, y, -z + 0.1, x0 + 0.045, y + 0.1, z - 0.1, s < 0 ? Kit.UP | Kit.DOWN | Kit.WEST : Kit.UP | Kit.DOWN | Kit.EAST, 2);
			}
		}

		// Braces across the front and the back.
		if (h > 0.5) {
			double zz = z - 0.022;
			k.beam(-x + 0.12, 0.16, zz, x - 0.12, h - 0.16, zz, 0.09, 0.03);
			k.beam(x - 0.12, 0.16, -zz, -x + 0.12, h - 0.16, -zz, 0.09, 0.03);
		}

		if (lid) {
			int n = Math.max(3, (int) Math.round(d / 0.2));

			for (int i = 0; i < n; i++) {
				double z0 = -z - 0.01 + (d + 0.02) * i / n;
				double slip = (k.r(20 + i) - 0.5) * 0.03;
				k.board(-x - 0.012 + slip, h, z0 + 0.006, x + 0.012 + slip, h + 0.03 + k.r(30 + i) * 0.01, z0 + (d + 0.02) / n - 0.006);
			}
		} else {
			// Its inside, and the floor of it.
			k.mat(tile, Kit.shade(colour, 0.55));
			k.face(Kit.p(x - t, h + 0.002, z - 0.08), Kit.p(-(w - 2 * t), 0, 0), Kit.p(0, -h + 0.04, 0), false);
			k.face(Kit.p(-x + t, h + 0.002, -z + 0.08), Kit.p(w - 2 * t, 0, 0), Kit.p(0, -h + 0.04, 0), false);
			k.face(Kit.p(-x + 0.08, h + 0.002, z - t), Kit.p(0, 0, -(d - 2 * t)), Kit.p(0, -h + 0.04, 0), false);
			k.face(Kit.p(x - 0.08, h + 0.002, -z + t), Kit.p(0, 0, d - 2 * t), Kit.p(0, -h + 0.04, 0), false);
			k.mat(tile, Kit.shade(colour, 0.45)).box(-x + t, 0, -z + t, x - t, 0.05, z - t, Kit.UP);
			// The upper edge of the boards.
			k.mat(tile, Kit.shade(colour, 0.95)).box(-x + t, h - 0.02, -z + t, x - t, h + 0.002, -z + 0.08, Kit.UP).box(-x + t, h - 0.02, z - 0.08, x - t, h + 0.002, z - t, Kit.UP);
			k.box(-x + t, h - 0.02, -z + 0.08, -x + 0.08, h + 0.002, z - 0.08, Kit.UP).box(x - 0.08, h - 0.02, -z + 0.08, x - t, h + 0.002, z - 0.08, Kit.UP);
		}
	}

	/**
	 * A box of pressed sheet as the harbour's makers build them, {@code w} x {@code h} x {@code d}: dark corner posts and rails, a groove round its lid, latches, a lamp
	 * that says whether it is locked. (Only tiles of the great sheet: people carry these about.)
	 */
	static void pressed(Kit k, double w, double h, double d, int paint, boolean lid) {
		double x = w / 2;
		double z = d / 2;
		double seam = h - Math.min(0.16, h * 0.28);
		k.mat(CommonTiles.PAINT_PANEL, paint).box(-x + 0.03, 0.05, -z + 0.03, x - 0.03, lid ? seam : h, z - 0.03, Kit.SIDES);
		k.mat(CommonTiles.IRON);

		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				k.box(sx * (x - 0.045) - 0.045, 0, sz * (z - 0.045) - 0.045, sx * (x - 0.045) + 0.045, seam, sz * (z - 0.045) + 0.045, Kit.SIDES, 1);
			}

			k.box(-x + 0.09, 0.03, sx * (z - 0.02) - 0.02, x - 0.09, 0.1, sx * (z - 0.02) + 0.02, sx < 0 ? Kit.UP | Kit.NORTH : Kit.UP | Kit.SOUTH, 0);
			k.box(sx * (x - 0.02) - 0.02, 0.03, -z + 0.09, sx * (x - 0.02) + 0.02, 0.1, z - 0.09, sx < 0 ? Kit.UP | Kit.WEST : Kit.UP | Kit.EAST, 2);
		}

		if (lid) {
			k.mat(CommonTiles.IRON).box(-x + 0.05, seam, -z + 0.05, x - 0.05, seam + 0.02, z - 0.05, Kit.SIDES);
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 1.06)).bev(-x, seam + 0.02, -z, x, h, z, 0.035, Kit.ALL);
			k.mat(CommonTiles.LOUVRE, paint).onTop(-x * 0.5, -z * 0.5, x * 0.5, z * 0.5, h + 0.003, 0.1, 0.1, 0.9, 0.9);
			k.mat(CommonTiles.STEEL).box(-x * 0.62 - 0.035, seam - 0.05, z - 0.03, -x * 0.62 + 0.035, seam + 0.07, z + 0.018).box(x * 0.62 - 0.035, seam - 0.05, z - 0.03, x * 0.62 + 0.035, seam + 0.07, z + 0.018);
		} else {
			// Its inside, the floor of it, the rim.
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.5));
			k.face(Kit.p(x - 0.03, h, z - 0.06), Kit.p(-(w - 0.06), 0, 0), Kit.p(0, -h + 0.06, 0), false).face(Kit.p(-x + 0.03, h, -z + 0.06), Kit.p(w - 0.06, 0, 0), Kit.p(0, -h + 0.06, 0), false);
			k.face(Kit.p(-x + 0.06, h, z - 0.03), Kit.p(0, 0, -(d - 0.06)), Kit.p(0, -h + 0.06, 0), false).face(Kit.p(x - 0.06, h, -z + 0.03), Kit.p(0, 0, d - 0.06), Kit.p(0, -h + 0.06, 0), false);
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.42)).box(-x + 0.03, 0, -z + 0.03, x - 0.03, 0.06, z - 0.03, Kit.UP);
			k.mat(CommonTiles.IRON);

			for (int s = -1; s <= 1; s += 2) {
				k.box(-x, h - 0.05, s * (z - 0.035) - 0.035, x, h + 0.005, s * (z - 0.035) + 0.035, Kit.ALL, 0);
				k.box(s * (x - 0.035) - 0.035, h - 0.05, -z + 0.07, s * (x - 0.035) + 0.035, h + 0.005, z - 0.07, Kit.UP | Kit.DOWN | Kit.EAST | Kit.WEST, 2);
			}
		}
	}

	/** Rope handles at both ends. */
	static void handles(Kit k, double x, double y) {
		k.mat(CommonTiles.ROPE);
		k.bow(x, y, -0.13, x, y, 0.13, 0.05, -0.1, 0, 0.018, 4, 4);
		k.bow(-x, y, -0.13, -x, y, 0.13, -0.05, -0.1, 0, 0.018, 4, 4);
	}

	private static void mark(Kit k, int kind, double h, double z) {
		double s = Math.min(0.42, h * 0.55);

		if (kind < 16) {
			k.sign(kind, 0xFF4A4038, 0, h / 2, z, s);
		} else {
			k.mat(CommonTiles.STENCIL, k.pick(3, 0xFF3E3A36, 0xFF8A3A2A, 0xFFE8E0D0)).quarter(kind & 3, -s / 2, h / 2 - s / 2, s / 2, h / 2 + s / 2, z);
		}
	}

	private static void crateWood(Kit k) {
		int kind = k.kind(4);
		int colour = k.pick(1, 0xFFFFFFFF, 0xFFE8DCC8, 0xFFD8D8D0);

		switch (kind) {
			case 0 -> {
				crate(k, 0.94, 0.86, 0.94, CommonTiles.WOOD_GREY, colour, true);
				k.mat(CommonTiles.STENCIL, 0xFF3E3A36).quarter((int) (k.r(5) * 4), -0.42, 0.42, -0.14, 0.7, 0.445);
			}
			case 1 -> {
				pressed(k, 0.98, 0.72, 0.74, k.pick(6, 0xFFC09468, 0xFFB9B6A6, 0xFF8FA8A0), true);
				k.mat(CommonTiles.SCRIPT, 0xFFF0E8D4).onSouth(-0.3, 0.2, 0.2, 0.42, 0.344, 0, 0.3, 1, 0.72);
			}
			case 2 -> {
				pressed(k, 0.84, 1.0, 0.84, 0xFF6E8088, true);
				k.mat(CommonTiles.STENCIL, 0xFFDCD6C6).quarter((int) (k.r(5) * 4), 0.02, 0.18, 0.28, 0.44, 0.394);
				k.mat(CommonTiles.SWITCHES).onSouth(-0.26, 0.46, -0.06, 0.6, 0.394, 0, 0.55, 1, 1);
			}
			default -> {
				// One latch is gone, and now two straps hold it together.
				pressed(k, 0.92, 0.82, 0.88, k.pick(6, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.SALT), true);
				k.mat(CommonTiles.IRON);

				for (double x : new double[] {-0.24, 0.24}) {
					k.box(x - 0.03, 0.0, -0.452, x + 0.03, 0.83, 0.454, Kit.SOUTH | Kit.NORTH | Kit.UP);
				}
			}
		}

		if (k.r(9) < 0.35) {
			k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.1, kind == 2 ? 1.006 : kind == 1 ? 0.726 : kind == 0 ? 0.902 : 0.836, 0.05, 0.5);
		}
	}

	private static void crateSmall(Kit k) {
		int kind = k.kind(3);
		k.at(0, 0, 0, k.r(1, -9, 9));

		if (kind == 0) {
			crate(k, 0.62, 0.42, 0.46, CommonTiles.WOOD_GREY, 0xFFFFFFFF, true);
			mark(k, (int) (k.r(3) * 16), 0.42, 0.236);
		} else {
			pressed(k, 0.62, 0.45, 0.46, kind == 1 ? 0xFFC9BFA4 : k.pick(2, Kit.PAINTS), true);
			mark(k, (int) (k.r(3) * 16), 0.36, 0.206);
		}

		handles(k, 0.31, 0.3);
		k.end();
	}

	/** Open, with something in it: bottles, shells, tools, kelp, cloth, straw with parts. */
	private static void crateOpen(Kit k) {
		int kind = k.kind(6);
		double h = 0.62;

		if (k.r(2) < 0.35) {
			crate(k, 0.92, h, 0.72, CommonTiles.WOOD_GREY, 0xFFF0E8DC, false);
		} else {
			pressed(k, 0.92, h, 0.72, k.pick(12, 0xFFC9BFA4, 0xFF86A69E, 0xFFB47C5C, 0xFF8C98A4), false);
		}

		handles(k, 0.46, 0.46);

		switch (kind) {
			case 0 -> {
				for (int i = 0; i < 12; i++) {
					double x = -0.3 + i % 4 * 0.2 + (k.r(40 + i) - 0.5) * 0.04;
					double z = -0.2 + i / 4 * 0.2;

					if (k.r(60 + i) > 0.2) {
						int c = k.pick(100 + i, 0xFF5F9A7A, 0xFF9A6A3C, 0xFF6694B4, 0xFFB4D0BE);
						double y = k.r(80 + i, 0.3, 0.42);
						k.mat(CommonTiles.PAINT, c).at(x, y, z).lathe(6, 0.075, 0, 0.078, 0.12, 0.028, 0.22, 0.026, 0.32, 0, 0.32);
						k.mat(CommonTiles.CANVAS, i % 3 == 0 ? Kit.RED : 0xFFE0C898).lathe(5, 0.03, 0.29, 0.03, 0.34, 0, 0.345).end();
					}
				}

				k.mat(CommonTiles.TUFT, 0xFFE8D8A0).mat(CommonTiles.BURLAP, 0xFFD8C08A).box(-0.4, 0.1, -0.3, 0.4, 0.38, 0.3, Kit.UP);
			}
			case 1 -> {
				k.mat(CommonTiles.SHELL, 0xFFE8C8B0).box(-0.4, 0.1, -0.3, 0.4, 0.44, 0.3, Kit.UP);

				for (int i = 0; i < 14; i++) {
					CommonWild.shell(k.other(k.v * 7 + i), k.r(20 + i, -0.3, 0.3), 0.45 + k.r(30 + i, 0, 0.12), k.r(40 + i, -0.2, 0.2), k.r(50 + i, 0.1, 0.18));
				}
			}
			case 2 -> {
				k.mat(CommonTiles.SCRAP).box(-0.4, 0.1, -0.3, 0.4, 0.4, 0.3, Kit.UP);
				wrench(k.at(-0.12, 0.5, 0.05, 30, -62, 0), 0.5);
				k.end();
				hammer(k.at(0.2, 0.42, -0.05, -40, 24, 10), 0.46);
				k.end();
				gear(k.at(0.05, 0.5, 0.18, 20, -35, 0), 0.13, 0.04, CommonTiles.STEEL);
				k.end();
			}
			case 3 -> {
				k.mat(CommonTiles.BURLAP, 0xFF7C8A5A).box(-0.4, 0.1, -0.3, 0.4, 0.46, 0.3, Kit.UP);

				for (int i = 0; i < 6; i++) {
					k.cross(CommonTiles.KELP, 0xFFFFFFFF, k.r(20 + i, -0.3, 0.3), 0.36, k.r(30 + i, -0.2, 0.2), 0.42, 0.42, 2, i * 50);
				}
			}
			case 4 -> {
				for (int i = 0; i < 5; i++) {
					int c = Kit.CLOTHS[(int) (k.r(20 + i) * 8)];
					k.mat(CommonTiles.CANVAS, c).at(-0.29 + i * 0.145, 0.5 + k.r(30 + i) * 0.12, 0, k.r(50 + i, -6, 6), 90, 0).bar(0, -0.3, 0, 0, 0.3, 0, 0.08, 0.08, 8).end();
				}
			}
			default -> {
				k.mat(CommonTiles.BURLAP, 0xFFE0C880).box(-0.4, 0.1, -0.3, 0.4, 0.45, 0.3, Kit.UP);
				k.cross(CommonTiles.TUFT, 0xFFFFE8B0, -0.2, 0.42, 0.1, 0.5, 0.2, 2, 20);
				k.cross(CommonTiles.TUFT, 0xFFFFE8B0, 0.2, 0.42, -0.1, 0.5, 0.22, 2, 60);
				k.mat(CommonTiles.PAINT, Kit.pickOf(k, 21)).at(-0.12, 0.46, -0.02, 30, 0, 12).bev(-0.16, 0, -0.1, 0.16, 0.18, 0.1, 0.02).end();
				k.mat(CommonTiles.GAUGES).at(0.2, 0.5, 0.05, -30, -50, 0).bar(0, 0, -0.05, 0, 0, 0.0, 0.1, 0.1, 10);
				k.quarter(1, -0.09, -0.09, 0.09, 0.09, 0.004).end();
			}
		}
	}

	private static void crateStack(Kit k) {
		int kind = k.kind(3);
		k.at(-0.5, 0, 0.02, k.r(1, -6, 6));
		crateWood(k.other(k.v * 4));
		k.end();
		k.at(0.52, 0, -0.05, k.r(2, -8, 8));
		crateWood(k.other(k.v * 4 + (kind == 0 ? 3 : 1)));
		k.end();
		k.at(-0.42, 0.9, 0, k.r(3, -22, 22));
		crateWood(k.other(k.v * 4 + 1));
		k.end();
		// A strap holds the two below together.
		k.mat(CommonTiles.IRON).box(-0.4, 0.4, -0.03, 0.4, 0.45, 0.03);

		if (kind == 1) {
			k.at(0.5, 0.74, -0.02, k.r(4, -20, 40));
			barrelTop(k.other(k.v + 5), 0.24, 0.5);
			k.end();
		} else if (kind == 2) {
			k.at(0.5, 0.74, 0, k.r(4, -30, 30));
			crateSmall(k.other(k.v));
			k.end();
			k.mat(CommonTiles.CANVAS_WORN, k.pick(8, Kit.CLOTHS));
			k.at(-0.42, 0.9, 0, k.r(3, -22, 22));
			drape(k, 0, 0.752, 0, 1.02, 0.78, 0.4);
			k.end();
		}
	}

	/** A cloth thrown over a box: its top and the four hanging sides, a little wrinkled; the hem hangs unevenly. */
	static void drape(Kit k, double x, double y, double z, double w, double d, double hang) {
		k.both(true);
		k.surface(10, 10, (a, b) -> {
			double px = Kit.overEdge(a, 0.2, w, hang);
			double pz = Kit.overEdge(b, 0.2, d, hang);
			double ox = Math.max(0, Math.abs(px) - w / 2);
			double oz = Math.max(0, Math.abs(pz) - d / 2);
			double wave = 0.02 * Math.sin(px * 13 + 1) + 0.02 * Math.sin(pz * 17);
			double down = Math.max(ox, oz) * (1 + 0.25 * Math.sin(px * 5 + pz * 7)) + 0.3 * Math.min(ox, oz);
			double lift = ox + oz == 0 ? 0.008 + 0.012 * Math.abs(Math.sin(a * 23 + b * 9)) : 0;
			double sx = ox > 0 ? 0.025 + 0.08 * ox + wave : 0;
			double sz = oz > 0 ? 0.025 + 0.08 * oz + wave : 0;
			return Kit.p(x + Math.clamp(px, -w / 2 - sx, w / 2 + sx), y - down + lift, z + Math.clamp(pz, -d / 2 - sz, d / 2 + sz));
		});
		k.both(false);
	}

	/** A metal box with ribs, corner caps, latches. */
	static void metalBox(Kit k, double w, double h, double d, int paint, boolean lid) {
		double x = w / 2;
		double z = d / 2;
		k.mat(CommonTiles.IRON).box(-x + 0.06, 0, -z + 0.06, -x + 0.2, 0.07, z - 0.06).box(x - 0.2, 0, -z + 0.06, x - 0.06, 0.07, z - 0.06);
		k.mat(CommonTiles.PAINT, paint).bev(-x + 0.03, 0.06, -z + 0.03, x - 0.03, h * 0.74, z - 0.03, 0.03, Kit.ALL);

		if (lid) {
			k.mat(CommonTiles.PAINT, Kit.shade(paint, 1.06)).bev(-x, h * 0.74, -z, x, h, z, 0.05, Kit.ALL);
		}

		// Ribs on the long sides, corner caps, latches.
		k.mat(CommonTiles.PAINT, Kit.shade(paint, 0.85));

		for (int i = 0; i < 3; i++) {
			double rx = -x * 0.62 + i * x * 0.62;
			k.box(rx - 0.035, 0.1, z - 0.032, rx + 0.035, h * 0.7, z, Kit.SOUTH | Kit.EAST | Kit.WEST | Kit.UP);
			k.box(rx - 0.035, 0.1, -z, rx + 0.035, h * 0.7, -z + 0.032, Kit.NORTH | Kit.EAST | Kit.WEST | Kit.UP);
		}

		k.mat(CommonTiles.STEEL);

		for (int sx = -1; sx <= 1; sx += 2) {
			for (int sz = -1; sz <= 1; sz += 2) {
				k.box(sx * (x - 0.05) - 0.06, h * 0.74 - 0.05, sz * (z - 0.05) - 0.06, sx * (x - 0.05) + 0.06, h * 0.74 + 0.05, sz * (z - 0.05) + 0.06);
			}

			k.box(sx * x * 0.31 - 0.04, h * 0.74 - 0.08, z - 0.03, sx * x * 0.31 + 0.04, h * 0.74 + 0.05, z + 0.02);
			k.bow(sx * (x - 0.03), h * 0.45, -0.12, sx * (x - 0.03), h * 0.45, 0.12, sx * 0.07, 0, 0, 0.016, 4, 4);
		}
	}

	private static void crateMetal(Kit k) {
		int kind = k.kind(4);
		int paint = k.pick(1, Kit.PAINTS);

		if (kind == 3) {
			// Two flat ones on each other.
			metalBox(k, 1.0, 0.42, 0.7, paint, true);
			k.at(0.03, 0.42, -0.02, k.r(2, -14, 14));
			metalBox(k, 0.9, 0.4, 0.62, k.pick(3, Kit.PAINTS), true);
			k.end();
			return;
		}

		double h = kind == 1 ? 0.95 : 0.72;
		metalBox(k, kind == 2 ? 0.8 : 1.0, h, 0.74, paint, true);
		k.mat(CommonTiles.STENCIL, paint == Kit.SALT || paint == Kit.OCHRE ? 0xFF3A3632 : 0xFFEAE4D6).quarter((int) (k.r(5) * 4), -0.12, h * 0.18, 0.12, h * 0.6, 0.342);

		if (kind == 1) {
			k.mat(CommonTiles.HAZARD).onSouth(-0.44, h * 0.8, 0.44, h * 0.94, 0.373, 0, 0, 1, 0.2);
		}

		if (k.r(7) < 0.4) {
			k.spot(CommonTiles.DIRT, 0xFFFFFFFF, k.r(8, -0.2, 0.2), h + 0.004, 0, 0.6);
		}
	}

	/** A long case (tools, instruments, weapons), handles at the ends. */
	private static void crateLong(Kit k) {
		int kind = k.kind(2);

		if (kind == 0) {
			metalBox(k, 1.8, 0.46, 0.56, k.pick(1, Kit.SEA, Kit.NAVY, Kit.GREY, Kit.OCHRE), true);
			k.mat(CommonTiles.SCRIPT, 0xFFE6E0D0).onSouth(-0.3, 0.12, 0.3, 0.32, 0.283, 0, 0.3, 1, 0.7);
		} else {
			pressed(k, 1.86, 0.46, 0.56, 0xFFC9BFA4, true);
			handles(k, 0.93, 0.3);
			k.mat(CommonTiles.SCRIPT, 0xFF4A4038).onSouth(-0.35, 0.12, 0.35, 0.29, 0.254, 0, 0, 1, 0.55);
			k.mat(CommonTiles.ROPE).soft(0.02, 4, 0.5, 0, 0.3, 0.5, 0.49, 0.3, 0.5, 0.49, -0.3, 0.5, 0, -0.3);
			k.soft(0.02, 4, -0.5, 0, 0.3, -0.5, 0.49, 0.3, -0.5, 0.49, -0.3, -0.5, 0, -0.3);
		}
	}

	/** The Empire's containers: cut corners, dark seam, one red light. */
	private static void crateImperial(Kit k) {
		int kind = k.kind(3);
		double w = kind == 1 ? 1.5 : 1.0;
		double h = kind == 2 ? 1.3 : 0.86;
		double x = w / 2;
		int grey = 0xFFB8BCC2;
		float[] low = {(float) (-x + 0.14), -0.5F, (float) (x - 0.14), -0.5F, (float) x, -0.36F, (float) x, 0.36F, (float) (x - 0.14), 0.5F, (float) (-x + 0.14), 0.5F,
				(float) -x, 0.36F, (float) -x, -0.36F};
		k.b.tile(InteriorAtlas.IMP_HULL_DARK, 1.0F).colour(0xFFFFFFFF).prism(inset(low, 0.06F), 0.0F, (float) h - 0.05F, false, false);
		k.b.tile(InteriorAtlas.IMP_HULL_A, 1.0F).colour(grey);
		k.b.prism(low, 0.06F, (float) h * 0.46F, true, false);
		k.b.prism(low, (float) h * 0.52F, (float) h - 0.08F, false, true);
		k.b.colour(Kit.shade(grey, 1.12)).prism(inset(low, 0.03F), (float) h - 0.08F, (float) h - 0.04F, true, false);
		k.b.tile(InteriorAtlas.IMP_WALL_VENT, 0.8F).colour(0xFFFFFFFF).prism(inset(low, 0.16F), (float) h - 0.04F, (float) h, true, false);

		for (int s = -1; s <= 1; s += 2) {
			k.mat(InteriorAtlas.IMP_METAL).box(s * (x - 0.26) - 0.06, h * 0.52, 0.47, s * (x - 0.26) + 0.06, h * 0.52 + 0.2, 0.53);
			k.bow(s * x, h * 0.3, -0.14, s * x, h * 0.3, 0.14, s * 0.06, 0, 0, 0.018, 3, 4);
		}

		k.mat(InteriorAtlas.IMP_BLACK).onSouth(-0.16, h * 0.62, 0.16, h * 0.62 + 0.12, 0.504, 0, 0, 1, 1);
		k.mat(InteriorAtlas.WHITE, 0xFFFF3A28).bright().onSouth(0.08, h * 0.62 + 0.04, 0.12, h * 0.62 + 0.08, 0.507, 0, 0, 1, 1).lit();
		k.mat(CommonTiles.STENCIL, 0xFF2C3036).quarter(3, -x + 0.18, h * 0.1, -x + 0.42, h * 0.1 + 0.22, 0.503);
		k.mat(CommonTiles.POSTERS_B, 0xFFFFFFFF).quad(Kit.p(x - 0.44, h * 0.42, 0.503), Kit.p(x - 0.44, h * 0.16, 0.503), Kit.p(x - 0.18, h * 0.16, 0.503),
				Kit.p(x - 0.18, h * 0.42, 0.503), 0.03, 0.0, 0.47, 0.4);
		k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, k.r(4, -0.2, 0.2), h + 0.004, 0, 0.7);
	}

	private static float[] inset(float[] xz, float by) {
		float[] out = xz.clone();

		for (int i = 0; i < out.length; i++) {
			out[i] -= Math.signum(out[i]) * by;
		}

		return out;
	}

	// --- Barrels and sacks -----------------------------------------------------------------------------

	/** A drum standing on the origin, moulded in the harbour's salt works: two belts pressed out of it, a dark rim at foot and head; {@code open}: without its lid. */
	static void barrelBody(Kit k, double r, double h, int colour, boolean open) {
		double m = r * 1.1;
		double e = m - r;
		k.mat(CommonTiles.PAINT, Kit.mix(colour, 0xFFD6CDB4, 0.4)).scale(1.05).lathe(12, r, h * 0.06, r, h * 0.27, m, h * 0.27 + e, m, h * 0.36, r, h * 0.36 + e, r, h * 0.6, m, h * 0.6 + e, m, h * 0.69, r,
				h * 0.69 + e, r, h * 0.94);
		k.mat(CommonTiles.IRON, 0xFFE8E4DC).lathe(12, r * 0.98, 0, r * 1.05, 0.0, r * 1.05, h * 0.06, r, h * 0.065).lathe(12, r, h * 0.935, r * 1.05, h * 0.94, r * 1.05, h, r - 0.035, h);
		// The rim's inside and the head.
		double floor = open ? h * 0.16 : h - 0.05;
		k.mat(CommonTiles.PAINT, Kit.shade(Kit.mix(colour, 0xFFD6CDB4, 0.4), open ? 0.5 : 0.82));
		k.lathe(12, r - 0.035, h, r - 0.035, floor).disc(0, floor, 0, r - 0.01, 12, true);
	}

	/** A small keg or a barrel's upper end for stacks. */
	static void barrelTop(Kit k, double r, double h) {
		barrelBody(k, r, h, k.pick(1, 0xFFE8DCC0, 0xFFC88A5C, 0xFF7FA79C), false);
		k.mat(CommonTiles.STEEL).at(0, h - 0.04, r * 0.5).lathe(6, 0.045, 0, 0.045, 0.03, 0, 0.03).end();
	}

	private static void barrel(Kit k) {
		int kind = k.kind(3);
		double h = kind == 1 ? 0.8 : 0.98;
		double r = kind == 2 ? 0.36 : 0.33;
		int[] tones = {0xFFE8DCC0, 0xFFC88A5C, 0xFF7FA79C};
		barrelBody(k, r, h, tones[kind], false);
		k.mat(CommonTiles.STEEL).at(0.05, h - 0.04, 0.14).lathe(6, 0.05, 0, 0.05, 0.035, 0.02, 0.045).end();

		if (k.r(4) < 0.6) {
			// What is in it, sprayed on its belly, and a tap on some.
			k.sign((int) (k.r(5) * 16), 0xFF3E3A38, 0, h * 0.49, r + 0.004, h * 0.2);
		} else {
			k.mat(CommonTiles.PAINT, Kit.OCHRE).bar(0, h * 0.2, r, 0, h * 0.2, r + 0.17, 0.022, 0.022, 6).bar(0, h * 0.2, r + 0.14, 0, h * 0.2 - 0.07, r + 0.14, 0.018, 0.022, 6);
			k.box(-0.012, h * 0.2 + 0.015, r + 0.08, 0.012, h * 0.2 + 0.1, r + 0.1).box(-0.05, h * 0.2 + 0.09, r + 0.075, 0.05, h * 0.2 + 0.115, r + 0.105);
		}
	}

	/** Open: rain water, salt, fish, kelp, or poles and rods standing in it. */
	private static void barrelOpen(Kit k) {
		int kind = k.kind(5);
		double h = 0.94;
		barrelBody(k, 0.34, h, k.pick(1, 0xFFFFFFFF, 0xFFC8A888, 0xFF9CB0A8), true);

		switch (kind) {
			case 0 -> {
				k.mat(CommonTiles.WATER_DARK).disc(0, h - 0.12, 0, 0.36, 14, true);
				k.mat(CommonTiles.BOARD_GREY).at(0.05, h - 0.115, 0.02, 40).box(-0.12, 0, -0.03, 0.12, 0.012, 0.03).end();
			}
			case 1 -> k.mat(CommonTiles.GRAIN).heap(0, h - 0.13, 0, 0.29, 0.18, 0.29, k.v, 0.08);
			case 2 -> {
				k.mat(CommonTiles.WATER_DARK, 0xFFB0C0C0).disc(0, h - 0.2, 0, 0.36, 14, true);

				for (int i = 0; i < 5; i++) {
					HarbourGoods.fish(k.other(k.v * 5 + i).at(k.r(20 + i, -0.14, 0.14), h - 0.12, k.r(30 + i, -0.14, 0.14), i * 72, k.r(40 + i, -70, -20), 0), 0.42);
					k.end();
				}
			}
			case 3 -> {
				for (int i = 0; i < 5; i++) {
					double a = i * 1.26 + k.r(20 + i);
					double l = k.r(30 + i, 1.2, 2.0);
					k.mat(i % 2 == 0 ? CommonTiles.BOARD_GREY : CommonTiles.BOARD_BROWN).bar(Math.cos(a) * 0.1, 0.2, Math.sin(a) * 0.1, Math.cos(a) * (0.2 + l * 0.12), l,
							Math.sin(a) * (0.2 + l * 0.12), 0.02, 0.016, 5);
				}

				// (A gaff: the hook sits on the tip of the first of them.)
				double tip = k.r(20);
				double tall = k.r(30, 1.2, 2.0);
				k.mat(CommonTiles.IRON).at(Math.cos(tip) * (0.2 + tall * 0.12), tall - 0.02, Math.sin(tip) * (0.2 + tall * 0.12), 20).bow(0, 0, 0, 0.08, 0.02, 0, 0, 0.1, 0, 0.012, 5, 4).end();
				k.mat(CommonTiles.CANVAS, k.pick(9, Kit.CLOTHS)).at(-0.12, 0.35, 0.05, 0, 0, 6).lathe(7, 0.03, 0, 0.055, 0.5, 0.05, 1.0, 0.0, 1.2).end();
			}
			default -> {
				k.mat(CommonTiles.BURLAP, 0xFF6E7C50).heap(0, h - 0.2, 0, 0.35, 0.16, 0.35, 4, 0.7);

				for (int i = 0; i < 4; i++) {
					k.cross(CommonTiles.KELP, 0xFFFFFFFF, k.r(20 + i, -0.16, 0.16), h - 0.16, k.r(30 + i, -0.16, 0.16), 0.4, 0.44, 2, i * 40);
				}
			}
		}
	}

	private static void barrelLying(Kit k) {
		int tone = k.pick(1, 0xFFFFFFFF, 0xFFC8A888, 0xFF9CB0A8);
		k.at(-0.48, 0.365, 0, 0, 0, -90);
		barrelBody(k, 0.33, 0.96, tone, k.kind(2) == 1);
		k.disc(0, 0.012, 0, 0.325, 12, false);
		k.end();
		k.mat(CommonTiles.BOARD_BROWN).at(0.2, 0, 0.26, 0, 0, 0).box(-0.06, 0, -0.1, 0.06, 0.12, 0.1).end();
		k.at(-0.2, 0, -0.3).box(-0.06, 0, -0.1, 0.06, 0.13, 0.1).end();
		k.at(-0.2, 0, 0.29).box(-0.05, 0, -0.08, 0.05, 0.1, 0.08).end();

		if (k.kind(2) == 1) {
			k.spot(CommonTiles.SALT_CRUST, 0xFFFFFFFF, 0.75, 0.012, 0.05, 0.8);
			k.mat(CommonTiles.GRAIN).heap(0.55, 0.0, 0.02, 0.26, 0.16, 0.24, k.v, 0.4);
		}
	}

	/** A painted metal drum, dented, with a fill cap; some leak. */
	private static void drum(Kit k) {
		int paint = k.pick(1, Kit.PAINTS);
		double r = 0.31;
		boolean pair = k.kind(3) == 2;

		for (int i = 0; i < (pair ? 2 : 1); i++) {
			k.at(pair ? i * 0.68 - 0.34 : 0, 0, pair ? i * 0.1 - 0.05 : 0, k.r(4 + i, 0, 360));
			int c = i == 0 ? paint : k.pick(8, Kit.PAINTS);
			k.mat(CommonTiles.PIPE, c).scale(0.95).lathe(14, r - 0.01, 0, r, 0.02, r - 0.012, 0.05, r - 0.012, 0.3, r + 0.012, 0.32, r - 0.012, 0.345, r - 0.012, 0.6, r + 0.012,
					0.62, r - 0.012, 0.645, r - 0.012, 0.9, r + 0.008, 0.93, r - 0.02, 0.95, r - 0.03, 0.92);
			k.mat(CommonTiles.PAINT, Kit.shade(c, 0.92)).disc(0, 0.92, 0, r - 0.025, 14, true);
			k.mat(CommonTiles.STEEL).at(0.14, 0.92, 0.08).lathe(6, 0.045, 0, 0.045, 0.03, 0, 0.03).end();
			k.at(-0.16, 0.92, -0.06).lathe(6, 0.025, 0, 0.025, 0.02, 0, 0.02).end();

			if (k.r(12 + i) < 0.5) {
				k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0, 0.925, 0, 0.5);
			}

			k.end();
		}

		k.spot(CommonTiles.DIRT, 0xFFFFFFFF, 0.1, 0.01, 0.2, 1.1);
	}

	/** One full sack, lying or leaning; about 0.6 long. */
	static void sack(Kit k, double x, double y, double z, double yaw, double roll, int colour, int seed) {
		k.mat(CommonTiles.BURLAP, colour).at(x, y, z, yaw, 0, roll);
		// From the tied end (+x) to the flat seam (-x), its belly on the ground.
		double[] xs = {0.35, 0.3, 0.2, 0.03, -0.15, -0.29, -0.37};
		double[] ws = {0.05, 0.155, 0.225, 0.25, 0.25, 0.225, 0.19};
		double[] hs = {0.05, 0.13, 0.18, 0.2, 0.185, 0.13, 0.012};
		// The section: round above, standing on a flat foot.
		double[] ps = {0, 0.6, 0.95, 1.0, 0.86, 0, -0.86, -1.0, -0.95, -0.6, 0};
		double[] qs = {1.0, 0.82, 0.3, -0.4, -1.0, -1.0, -1.0, -0.4, 0.3, 0.82, 1.0};
		k.surface(10, 6, (a, b) -> {
			int i = Math.round(a * 10);
			int j = Math.round(b * 6);
			double bump = 1.0 + 0.05 * Math.sin(i % 10 * 1.9 + seed + b * 4) + 0.05 * Math.sin(b * 13 + seed * 1.7);
			double mid = j == 0 ? 0.15 : j == 6 ? 0.1 : 0.17;
			double low = j == 0 ? 0.05 : j == 6 ? 0.012 : j == 1 ? 0.13 : mid;
			return Kit.p(xs[j], mid + qs[i] * (qs[i] > 0 ? hs[j] * bump : low), ps[i] * ws[j] * bump);
		});
		// The tied ear.
		k.mat(CommonTiles.ROPE).at(0.34, 0.15, 0, 0, 0, -90).lathe(6, 0.05, 0, 0.045, 0.05).end();
		k.mat(CommonTiles.BURLAP, Kit.shade(colour, 1.1)).at(0.38, 0.15, 0, 0, 0, -90).lathe(6, 0.04, 0, 0.1, 0.09, 0, 0.06).end();
		k.end();
	}

	private static void sacks(Kit k) {
		int kind = k.kind(3);
		int c = k.pick(1, 0xFFFFFFFF, 0xFFE8D8B8, 0xFFC8C8B8);
		sack(k, -0.36, 0, 0.05, k.r(1, -20, 20), 0, c, 1);
		sack(k, 0.38, 0, -0.04, k.r(2, 160, 200), 0, Kit.shade(c, 0.92), 2);
		sack(k, 0.02, 0.27, 0.02, k.r(3, -15, 15), 0, Kit.shade(c, 1.05), 3);

		if (kind >= 1) {
			sack(k, 0.0, 0, 0.5, k.r(4, -30, 30), 0, Kit.shade(c, 0.96), 4);
		}

		if (kind == 2) {
			sack(k, -0.62, 0.1, -0.3, 90, 62, c, 5);
			k.mat(CommonTiles.GRAIN).heap(0.62, 0, 0.4, 0.2, 0.08, 0.16, 3, 0.4);
		}
	}

	/** An open sack with goods, its rim rolled down: grain, salt, red spice, blue shells, tubers. */
	private static void sackOpen(Kit k) {
		sackOf(k, k.kind(5));
	}

	static void sackOf(Kit k, int kind) {
		int[] goods = {0xFFE0B860, 0xFFFAF8F2, 0xFFC05030, 0xFF88A860, 0xFFB08058};
		k.mat(CommonTiles.BURLAP, k.pick(1, 0xFFFFFFFF, 0xFFE8D8B8, 0xFFC8C8B8));
		k.surface(12, 7, (a, b) -> {
			double lon = -Math.PI * 2 * a;
			double[] rs = {0.2, 0.215, 0.27, 0.25, 0.27, 0.3, 0.29, 0.25};
			double[] ys = {0.42, 0.5, 0.47, 0.42, 0.3, 0.16, 0.05, 0.0};
			int j = Math.round(b * 7);
			double bump = 1.0 + 0.06 * Math.sin(lon * 4 + k.v) + 0.04 * Math.sin(lon * 7);
			return Kit.p(Math.cos(lon) * rs[j] * bump, ys[j] + (j == 1 || j == 2 ? 0.012 * Math.sin(lon * 3) : 0), Math.sin(lon) * rs[j] * bump * 0.94);
		});
		k.mat(kind == 4 ? CommonTiles.RUBBLE : CommonTiles.GRAIN, goods[kind]).heap(0, 0.44, 0, 0.215, 0.11, 0.205, k.v, 0.12);

		if (kind == 4) {
			for (int i = 0; i < 6; i++) {
				k.mat(CommonTiles.LEATHER, 0xFFC89868).ball(k.r(i, -0.13, 0.13), 0.5, k.r(i + 9, -0.12, 0.12), 0.07, 0.055, 0.06, 6, 3, -90, 90);
			}
		} else {
			// A wooden scoop in it.
			k.mat(CommonTiles.BOARD_BROWN).at(0.05, 0.5, 0.02, k.r(6, 0, 360), 28, 0).box(-0.012, 0.0, -0.28, 0.012, 0.024, 0.0).lathe(7, 0.01, -0.02, 0.055, 0.0, 0.06, 0.05).end();
		}
	}

	/** Cans for water and fuel. */
	private static void canisters(Kit k) {
		int n = 2 + k.kind(3);

		for (int i = 0; i < n; i++) {
			int c = k.pick(10 + i, Kit.PAINTS);
			k.at((i - (n - 1) / 2.0) * 0.36, 0, k.r(20 + i, -0.1, 0.1), k.r(30 + i, -18, 18));

			if (i == 2) {
				k.at(0, 0.07, 0.05, 90, 90, 0).end();
			}

			k.mat(CommonTiles.PAINT, c).bev(-0.15, 0, -0.09, 0.15, 0.42, 0.09, 0.035);
			k.mat(CommonTiles.PAINT, Kit.shade(c, 0.8));
			k.beam(-0.1, 0.08, 0.092, 0.1, 0.34, 0.092, 0.025, 0.012).beam(0.1, 0.08, 0.092, -0.1, 0.34, 0.092, 0.025, 0.012);
			k.beam(-0.1, 0.08, -0.092, 0.1, 0.34, -0.092, 0.025, 0.012);
			k.box(-0.11, 0.42, -0.02, -0.09, 0.48, 0.02).box(0.03, 0.42, -0.02, 0.05, 0.48, 0.02).box(-0.11, 0.48, -0.025, 0.05, 0.505, 0.025);
			k.mat(CommonTiles.IRON).at(0.11, 0.41, 0, 0, 0, -28).lathe(7, 0.035, 0, 0.032, 0.06, 0.042, 0.065, 0.042, 0.1, 0, 0.1).end();
			k.end();
		}
	}

	/** Tall bottles of gas in a rack, with valves, chained. */
	private static void gasBottles(Kit k) {
		int[] cs = {Kit.OCHRE, Kit.TEAL, Kit.RED, Kit.SALT};
		int n = k.kind(2) == 0 ? 3 : 2;

		for (int i = 0; i < n; i++) {
			double x = (i - (n - 1) / 2.0) * 0.32;
			double h = k.r(i, 1.05, 1.3);
			k.at(x, 0.04, 0);
			k.mat(CommonTiles.PIPE, cs[(i + (int) (k.r(9) * 4)) % 4]).lathe(10, 0.12, 0, 0.135, 0.03, 0.135, h * 0.84, 0.11, h * 0.92, 0.05, h * 0.97, 0.045, h);
			k.mat(CommonTiles.STEEL).lathe(6, 0.03, h, 0.03, h + 0.08, 0, h + 0.08).bar(-0.07, h + 0.05, 0, 0.07, h + 0.05, 0, 0.014, 0.014, 5);
			k.hoop(0, h + 0.1, 0, 0.05, 0.009, 7, 4, 1);
			k.end();
		}

		double w = n * 0.16 + 0.05;
		k.mat(CommonTiles.IRON).box(-w, 0, -0.2, w, 0.045, 0.2).box(-w, 0, -0.2, -w + 0.04, 1.0, -0.15).box(w - 0.04, 0, -0.2, w, 1.0, -0.15).box(-w, 0.74, -0.2, w, 0.8, -0.16);
		k.mat(CommonTiles.CABLES, 0xFFC8C0B8).rope(-w, 0.7, -0.16, 0, 0.66, 0.15, 0.03, 0.014, 4).rope(0, 0.66, 0.15, w, 0.7, -0.16, 0.03, 0.014, 4);
	}

	/** Goods under a tarp, tied down. */
	private static void tarpHeap(Kit k) {
		int c = k.pick(1, 0xFF7E9088, 0xFFA8926A, 0xFF6A7C8C, 0xFFB08060);
		boolean big = k.kind(2) == 1;
		double sx = big ? 1.3 : 0.85;
		double sz = big ? 0.8 : 0.7;
		double sy = big ? 1.15 : 0.8;
		k.mat(CommonTiles.CANVAS, c).surface(14, 5, (a, b) -> {
			double lon = -Math.PI * 2 * a;
			int j = Math.round(b * 5);
			double cx = Math.cos(lon);
			double cz = Math.sin(lon);
			// Square goods under a cloth: flat above, steep at the sides, the hem spread out.
			double sq = Math.min(1.22, 1.0 / Math.max(Math.abs(cx), Math.abs(cz)));
			double[] ys = {1.06, 1.03, 0.93, 0.52, 0.1, 0.0};
			double[] qs = {0.0, 0.5, 0.8, 0.9, 0.98, 1.14};
			double wave = 1.0 + 0.035 * Math.sin(lon * 7 + k.v) * (j > 2 ? 1.6 : 0.2);
			double up = ys[j] + (j == 1 || j == 2 ? 0.05 * Math.sin(lon * 2 + k.v) : 0);
			double out = qs[j] * (j == 5 ? 0.6 + 0.4 * sq : sq * 0.9) * wave;
			return Kit.p(cx * out * sx, up * sy + (j == 5 ? 0.01 : 0), cz * out * sz);
		});
		k.mat(CommonTiles.ROPE);
		k.soft(0.02, 4, -0.35 * sx, 0.02, sz * 1.16, -0.35 * sx, 0.53 * sy, sz * 0.88, -0.33 * sx, 0.96 * sy, sz * 0.72, -0.3 * sx, sy * 1.09, 0, -0.33 * sx, 0.96 * sy, -sz * 0.72, -0.35 * sx, 0.53 * sy, -sz * 0.88, -0.35 * sx, 0.02, -sz * 1.16);
		k.soft(0.02, 4, 0.35 * sx, 0.02, sz * 1.16, 0.35 * sx, 0.53 * sy, sz * 0.88, 0.33 * sx, 0.98 * sy, sz * 0.72, 0.3 * sx, sy * 1.09, 0, 0.33 * sx, 0.98 * sy, -sz * 0.72, 0.35 * sx, 0.53 * sy, -sz * 0.88, 0.35 * sx, 0.02, -sz * 1.16);
		// A corner of what lies under it, and two stones on the hem.
		k.at(sx * 0.62, 0, sz * 0.62, 22);
		k.mat(CommonTiles.WOOD_GREY).box(-0.3, 0.02, -0.25, 0.3, 0.3, 0.32).end();
		k.mat(CommonTiles.ROCK).rock(-sx * 0.95, 0, sz * 0.8, 0.14, 0.12, 0.12, 3, true).rock(sx * 1.05, 0, -sz * 0.6, 0.12, 0.11, 0.14, 4, true);
	}

	// --- Ropes, chains, tools ----------------------------------------------------------------------------

	/** A coil of rope on the ground, by its size: small, wide and high. */
	private static void ropeCoil(Kit k) {
		int kind = k.kind(3);
		double r = kind == 0 ? 0.26 : kind == 1 ? 0.42 : 0.33;
		int rows = kind == 2 ? 5 : 3;
		double rod = 0.035;
		k.mat(CommonTiles.ROPE, k.pick(1, 0xFFFFFFFF, 0xFFE0D8C8, 0xFFB8C0B0));

		for (int i = 0; i < rows; i++) {
			double q = r + (k.r(i) - 0.5) * 0.05;
			k.hoop((k.r(i + 9) - 0.5) * 0.04, rod + i * rod * 1.75, (k.r(i + 19) - 0.5) * 0.04, q, rod, 12, 5, 1);
		}

		k.hoop(0, rod, 0, r - 0.075, rod, 10, 4, 1).hoop(0, rod * 2.7, 0.01, r - 0.08, rod, 10, 4, 1);
		double top = rows * rod * 1.75 + rod * 0.6;
		// The loose end over the rim.
		k.tube(rod * 0.95, 5, false, -r * 0.6, top - 0.02, r * 0.5, -r * 0.1, top + 0.02, r * 0.9, r * 0.5, top, r * 0.95, r * 0.95, top - 0.05, r * 0.95, r * 1.25, 0.04, r * 0.7, r * 1.6, 0.035,
				r * 0.9, r * 1.9, 0.035, r * 0.6);
	}

	private static void chainPile(Kit k) {
		k.mat(CommonTiles.IRON, 0xFFD0C0B0);

		for (int i = 0; i < 16; i++) {
			double a = i * 0.9;
			double r = 0.12 + (i % 8) * 0.036;
			k.at(Math.cos(a) * r, 0.05 + (i > 9 ? 0.04 : 0.0) + k.r(i) * 0.018, Math.sin(a) * r, k.r(i + 20, 0, 180), k.r(i + 40, 50, 130), 0);
			k.b.scale(1.0F, 1.6F, 1.0F);
			k.hoop(0, 0, 0, 0.06, 0.021, 6, 4, 2).end();
		}

		k.at(0.45, 0.05, 0.25, 40);

		for (int i = 0; i < 3; i++) {
			k.at(i * 0.13, 0, 0, 0, i % 2 == 0 ? 90 : 25, 0);
			k.at(0, 0, 0, 0, 0, 90).b.scale(1.0F, 1.6F, 1.0F);
			k.hoop(0, 0, 0, 0.06, 0.021, 6, 4, 2).end().end();
		}

		k.end();
		k.spot(CommonTiles.DIRT, 0xFFB07040, 0, 0.012, 0, 1.2);
	}

	/** Chains from the ceiling (origin: the cell under it), one with a hook. */
	private static void chainHung(Kit k) {
		k.mat(CommonTiles.IRON).box(-0.3, 0.94, -0.06, 0.3, 1.0, 0.06);
		double up = k.over(0, 0);

		if (up > 0.0) {
			// (The bar hangs on two chains of its own from a high ceiling.)
			k.chain(-0.26, 1.0 + up, 0, up + 0.04, 0.09).chain(0.26, 1.0 + up, 0, up + 0.04, 0.09);
		}
		k.chain(-0.2, 0.95, 0, k.r(1, 1.2, 1.9), 0.09);
		k.chain(0.02, 0.95, 0.01, k.r(2, 0.6, 1.4), 0.09);
		double l = k.r(3, 1.4, 1.9);
		k.chain(0.22, 0.95, 0, l, 0.09);
		k.mat(CommonTiles.STEEL).tube(0.02, 5, false, 0.22, 0.97 - l, 0, 0.22, 0.9 - l, 0, 0.27, 0.84 - l, 0, 0.27, 0.78 - l, 0, 0.21, 0.74 - l, 0, 0.15, 0.78 - l, 0, 0.15, 0.83 - l, 0);
	}

	/** A pail: wooden or of zinc, with water, sand, rags or upside down. */
	private static void bucket(Kit k) {
		int kind = k.kind(4);

		if (kind == 3) {
			k.at(0, 0.34, 0, 0, 180, 0);
		}

		boolean wood = kind % 2 == 0;
		k.mat(wood ? CommonTiles.STAVES : CommonTiles.STEEL).staves(11, 0.125, 0, 0.17, 0.32);
		k.mat(wood ? CommonTiles.WOOD_GREY : CommonTiles.STEEL, 0xFF8C8C88).lathe(11, 0.17, 0.32, 0.155, 0.32, 0.115, 0.03);
		k.mat(CommonTiles.IRON).lathe(11, 0.138, 0.06, 0.143, 0.1).lathe(11, 0.164, 0.24, 0.169, 0.28);
		k.mat(wood ? CommonTiles.WOOD_GREY : CommonTiles.STEEL, 0xFF807870).disc(0, kind == 3 ? 0.001 : 0.03, 0, 0.12, 10, kind != 3);

		switch (kind) {
			case 0 -> k.mat(CommonTiles.WATER_DARK, 0xFFE0F0F0).disc(0, 0.24, 0, 0.155, 11, true);
			case 1 -> {
				k.mat(CommonTiles.CANVAS, 0xFFC8B8A0).heap(0, 0.24, 0, 0.15, 0.11, 0.15, k.v, 0.8);
				k.mat(CommonTiles.CANVAS_WORN, 0xFFB08070).both(true).surface(2, 3, (a, b) -> Kit.p(0.02 + a * 0.18, 0.34 - b * b * 0.2, 0.08 + b * 0.12)).both(false);
			}
			case 2 -> k.mat(CommonTiles.RUBBLE).heap(0, 0.25, 0, 0.16, 0.12, 0.16, k.v, 0.3);
			default -> {
			}
		}

		if (kind == 3) {
			k.end();
			k.mat(CommonTiles.IRON).bow(-0.17, 0.03, 0, 0.17, 0.03, 0, 0, -0.01, 0.2, 0.009, 7, 4);
		} else {
			k.mat(CommonTiles.IRON).bow(-0.17, 0.3, 0, 0.17, 0.3, 0, 0, -0.03, 0.19, 0.009, 7, 4);
		}
	}

	/** Leaning on a wall behind it: a broom, a mop, a rake, a shovel. */
	private static void broom(Kit k) {
		int kind = k.kind(4);
		k.at(0, 0, -0.18, 0, -11, k.r(2, -5, 5));
		k.mat(kind == 3 ? CommonTiles.BOARD_BROWN : CommonTiles.BOARD_GREY).bar(0, kind == 0 ? 0.26 : 0.1, 0, 0, 1.55, 0, 0.018, 0.016, 6);

		switch (kind) {
			case 0 -> {
				k.mat(CommonTiles.TUFT, 0xFFE8C878).both(true);

				for (int i = 0; i < 3; i++) {
					double z = (i - 1) * 0.025;
					k.quad(Kit.p(-0.07, 0.36, z), Kit.p(-0.16, 0.0, z * 2.5), Kit.p(0.16, 0.0, z * 2.5), Kit.p(0.07, 0.36, z), 0.32, 0.98, 0.68, 0.5);
				}

				k.both(false).mat(CommonTiles.ROPE).lathe(7, 0.07, 0.24, 0.05, 0.3, 0.02, 0.37);
				k.b.scale(1.0F, 1.0F, 0.5F);
			}
			case 1 -> {
				k.mat(CommonTiles.BOARD_GREY).box(-0.13, 0.12, -0.03, 0.13, 0.17, 0.03);

				for (int i = 0; i < 8; i++) {
					k.mat(CommonTiles.ROPE, 0xFFE0E0D8).tube(0.02, 4, false, -0.11 + i * 0.031, 0.14, 0.01, -0.13 + i * 0.037, 0.05, 0.05, -0.14 + i * 0.04, 0.01, 0.05 + k.r(i) * 0.1);
				}
			}
			case 2 -> {
				k.mat(CommonTiles.IRON).box(-0.2, 0.08, -0.014, 0.2, 0.11, 0.014);

				for (int i = 0; i < 8; i++) {
					k.beam(-0.18 + i * 0.051, 0.09, 0, -0.18 + i * 0.051, 0.0, 0.04, 0.012, 0.012);
				}
			}
			default -> {
				k.mat(CommonTiles.STEEL).both(true).surface(4, 3, (a, b) -> {
					double w = 0.115 * (b > 0.9 ? 0.35 : 1.0);
					return Kit.p((a - 0.5) * 2 * w, 0.32 - b * 0.32, 0.03 * Math.sin(Math.PI * a) - 0.01);
				}).both(false);
				k.mat(CommonTiles.IRON).bar(0, 0.22, 0.0, 0, 0.42, 0, 0.02, 0.02, 6);
				k.mat(CommonTiles.BOARD_BROWN).box(-0.06, 1.54, -0.014, 0.06, 1.57, 0.014);
			}
		}

		k.end();
	}

	static void bottle(Kit k, double x, double y, double z, double r, double h, int colour) {
		k.mat(InteriorAtlas.IMP_METAL_LIGHT, colour).at(x, y, z).lathe(8, r * 0.9, 0, r, 0.02, r, h * 0.55, r * 0.35, h * 0.76, r * 0.32, h * 0.95, r * 0.4, h * 0.96, r * 0.4, h, 0, h);
		k.mat(CommonTiles.CANVAS, 0xFFE8DCC0).lathe(8, r * 1.02, h * 0.16, r * 1.02, h * 0.42);
		k.end();
	}

	/** Lying along y, its head up. */
	static void wrench(Kit k, double l) {
		k.mat(CommonTiles.STEEL).box(-0.022, 0, -0.01, 0.022, l * 0.8, 0.01);
		k.box(-0.055, l * 0.78, -0.014, 0.055, l * 0.88, 0.014).box(-0.055, l * 0.88, -0.014, -0.02, l, 0.014).box(0.02, l * 0.88, -0.014, 0.055, l * 0.98, 0.014);
		k.hoop(0, -0.02, 0, 0.032, 0.014, 6, 4, 2);
	}

	static void hammer(Kit k, double l) {
		k.mat(CommonTiles.BOARD_BROWN).box(-0.016, 0, -0.012, 0.016, l, 0.012);
		k.mat(CommonTiles.IRON).box(-0.09, l - 0.07, -0.028, 0.05, l - 0.005, 0.028).beam(0.05, l - 0.035, 0, 0.12, l - 0.05, 0, 0.03, 0.02);
	}

	static void saw(Kit k, double l) {
		k.mat(CommonTiles.STEEL).both(true).quad(Kit.p(-0.02, l, 0), Kit.p(-0.07, 0.12, 0), Kit.p(0.07, 0.12, 0), Kit.p(0.025, l, 0), 0.1, 0, 0.4, 1).both(false);
		k.mat(CommonTiles.BOARD_BROWN).hoop(0, 0.06, 0, 0.055, 0.02, 7, 4, 2);
	}

	static void pliers(Kit k, double l) {
		k.mat(CommonTiles.PAINT, Kit.RED).beam(-0.035, 0, 0, 0.008, l * 0.62, 0, 0.022, 0.02).beam(0.035, 0, 0, -0.008, l * 0.62, 0, 0.022, 0.02);
		k.mat(CommonTiles.STEEL).box(-0.03, l * 0.6, -0.012, 0.03, l * 0.74, 0.012).beam(-0.018, l * 0.72, 0, -0.004, l, 0, 0.02, 0.02).beam(0.018, l * 0.72, 0, 0.004, l, 0, 0.02, 0.02);
	}

	/** A toothed wheel lying flat, its middle at the origin. */
	static void gear(Kit k, double r, double thick, int tile) {
		k.mat(tile);
		k.lathe(12, r * 0.3, -thick / 2, r * 0.86, -thick / 2, r * 0.86, thick / 2, r * 0.3, thick / 2, r * 0.3, -thick / 2);

		for (int i = 0; i < 8; i++) {
			k.at(0, 0, 0, i * 45).box(r * 0.8, -thick / 2, -r * 0.13, r, thick / 2, r * 0.13, Kit.ALL & ~Kit.WEST).end();
		}
	}

	/** A board on the wall with tools on nails (y: the hands' height). */
	private static void toolRack(Kit k) {
		k.mat(CommonTiles.WOOD_BROWN, k.pick(1, 0xFFE8D8C8, 0xFFB8C8C0, 0xFFD0B090)).box(-0.75, 0.05, -0.5, 0.75, 0.95, -0.46);
		k.mat(CommonTiles.BOARD_BROWN).box(-0.8, 0.93, -0.5, 0.8, 0.98, -0.43).box(-0.8, 0.02, -0.5, 0.8, 0.07, -0.43);
		// (Where no wall is behind it, it stands on two posts.)
		if (!k.reaches(-0.6, 0.5, -0.44, 0, 0, -1, 0.35) && !k.reaches(0.6, 0.5, -0.44, 0, 0, -1, 0.35)) {
			for (int s = -1; s <= 1; s += 2) {
				double down = Math.max(0.1, k.reach(s * 0.7, 0.1, -0.52, 0, -1, 0, 1.9) - 0.08);
				k.beam(s * 0.7, -down, -0.53, s * 0.7, 1.02, -0.53, 0.06, 0.06).beam(s * 0.7, 0.03 - down, -0.82, s * 0.7, 0.03 - down, -0.24, 0.06, 0.06).beam(s * 0.7, 0.05 - down, -0.78, s * 0.7, 0.55 - down, -0.53, 0.04, 0.04);
			}
		}

		double z = -0.44;
		k.at(-0.6, 0.86, z, 0, 0, 180);
		wrench(k, 0.42);
		k.end().at(-0.42, 0.9, z, 0, 0, 184);
		hammer(k, 0.5);
		k.end().at(-0.18, 0.9, z, 0, 0, 178);
		saw(k, 0.62);
		k.end().at(0.06, 0.86, z, 0, 0, 180);
		pliers(k, 0.3);
		k.end().at(0.22, 0.86, z, 0, 0, 183);
		wrench(k, 0.32);
		k.end();
		k.mat(CommonTiles.ROPE).hoop(0.48, 0.62, z + 0.02, 0.15, 0.022, 10, 4, 2).hoop(0.48, 0.6, z + 0.04, 0.13, 0.022, 10, 4, 2);
		k.at(0.12, 0.3, z, 0, 90, 0);
		gear(k, 0.1, 0.03, CommonTiles.RUST);
		k.end();
		// Nails, and an empty one with the painted outline of what is missing.
		k.mat(CommonTiles.IRON);

		for (double x : new double[] {-0.6, -0.42, -0.18, 0.06, 0.22, 0.48}) {
			k.box(x - 0.01, 0.86, -0.46, x + 0.01, 0.88, -0.41);
		}

		k.mat(CommonTiles.SIGNS_D, 0xFFE8E0D0).quarter(0, -0.02, 0.4, 0.26, 0.68, -0.457);
		k.mat(CommonTiles.BOARD_BROWN).box(-0.72, 0.16, -0.46, -0.3, 0.19, -0.34);
		k.mat(CommonTiles.PAINT, k.pick(4, Kit.PAINTS)).at(-0.6, 0.19, -0.4).lathe(8, 0.05, 0, 0.05, 0.12, 0, 0.12).end();
		k.mat(CommonTiles.PAINT, k.pick(5, Kit.PAINTS)).at(-0.46, 0.19, -0.4).lathe(8, 0.045, 0, 0.045, 0.09, 0, 0.09).end();
	}

	/** A heavy bench: vice, drawer, shelf below, work in progress by variant. */
	private static void workbench(Kit k) {
		int kind = k.kind(3);
		k.mat(CommonTiles.BOARD_BROWN);

		for (int i = 0; i < 4; i++) {
			double z = -0.4 + i * 0.2;
			k.board(-1.0, 0.84, z + 0.004, 1.0, 0.92, z + 0.196);
		}

		k.mat(CommonTiles.BOARD_BROWN, 0xFFC8B8A8);

		for (int s = -1; s <= 1; s += 2) {
			k.box(s * 0.86 - 0.06, 0, -0.34, s * 0.86 + 0.06, 0.84, -0.22).box(s * 0.86 - 0.06, 0, 0.22, s * 0.86 + 0.06, 0.84, 0.34);
			k.box(s * 0.86 - 0.04, 0.66, -0.22, s * 0.86 + 0.04, 0.78, 0.22);
		}

		k.box(-0.8, 0.68, 0.26, 0.8, 0.82, 0.31).mat(CommonTiles.WOOD_BROWN, 0xFFB8A898).box(-0.84, 0.18, -0.34, 0.84, 0.22, 0.34);
		k.mat(CommonTiles.BOARD_BROWN).bev(-0.3, 0.67, 0.3, 0.3, 0.83, 0.34, 0.012, Kit.ALL);
		k.mat(CommonTiles.IRON).bow(-0.07, 0.75, 0.34, 0.07, 0.75, 0.34, 0, 0, 0.04, 0.01, 4, 4);
		// The vice.
		k.at(0.72, 0.92, 0.26);
		k.mat(CommonTiles.PAINT, Kit.TEAL).bev(-0.09, 0, -0.12, 0.09, 0.08, 0.06, 0.015).bev(-0.08, 0.08, -0.1, 0.08, 0.19, -0.03, 0.012).bev(-0.08, 0.06, 0.08, 0.08, 0.19, 0.15, 0.012, Kit.ALL);
		k.mat(CommonTiles.STEEL).bar(0, 0.09, -0.03, 0, 0.09, 0.24, 0.022, 0.022, 6).bar(-0.09, 0.09, 0.22, 0.09, 0.09, 0.22, 0.01, 0.01, 5).end();
		// Below: a box, tins.
		k.at(-0.45, 0.22, 0, 8);
		metalBox(k, 0.6, 0.3, 0.4, k.pick(3, Kit.PAINTS), true);
		k.end();
		k.mat(CommonTiles.PIPE, k.pick(4, Kit.PAINTS)).at(0.3, 0.22, 0.05).lathe(9, 0.1, 0, 0.1, 0.2, 0, 0.2).end();
		k.mat(CommonTiles.PIPE, k.pick(5, Kit.PAINTS)).at(0.55, 0.22, -0.08).lathe(9, 0.08, 0, 0.08, 0.26, 0, 0.26).end();

		switch (kind) {
			case 0 -> {
				k.mat(CommonTiles.MACHINE).bev(-0.45, 0.92, -0.25, -0.05, 1.14, 0.05, 0.03);
				k.mat(CommonTiles.PIPE, 0xFFC08058).tube(0.025, 5, false, -0.05, 1.05, -0.1, 0.1, 1.05, -0.1, 0.16, 0.98, -0.1, 0.16, 0.94, 0.05);
				k.at(-0.7, 0.94, 0.05, 40, 90, 0);
				wrench(k, 0.36);
				k.end();
				gear(k.at(0.3, 0.94, 0.12), 0.09, 0.03, CommonTiles.STEEL);
				k.end();
			}
			case 1 -> {
				k.mat(CommonTiles.POSTERS_B).onTop(-0.6, -0.25, 0.0, 0.2, 0.925, 0.5, 0.5, 1.0, 1.0);
				k.at(-0.75, 0.93, -0.1, -20, 90, 0);
				hammer(k, 0.4);
				k.end();
				k.mat(CommonTiles.PAINT, Kit.SALT).at(0.25, 0.92, -0.2).lathe(9, 0.045, 0, 0.05, 0.11, 0.04, 0.11, 0.035, 0.03).end();
				k.mat(CommonTiles.IRON).at(0.4, 0.92, 0.0).lathe(8, 0.09, 0, 0.09, 0.02, 0.02, 0.03, 0.015, 0.3).beam(0, 0.3, 0, -0.18, 0.44, 0.06, 0.02, 0.02).end();
				k.mat(CommonTiles.PAINT, Kit.SEA).at(0.22, 1.36, 0.06, 0, 0, 40).lathe(8, 0.1, -0.05, 0.05, 0.025, 0.02, 0.035, 0, 0.035).end();
			}
			default -> {
				k.at(-0.25, 1.06, -0.05, 12, 90, 0);
				gear(k, 0.2, 0.06, CommonTiles.RUST);
				k.end();
				k.mat(CommonTiles.CANVAS_WORN, 0xFFB07860).both(true).surface(3, 3, (a, b) -> Kit.p(-0.85 + a * 0.4, 0.93 + 0.02 * Math.sin(a * 9 + b * 5), -0.05 + b * 0.3)).both(false);
				k.at(-0.6, 0.95, 0.1, 100, 90, 0);
				pliers(k, 0.26);
				k.end();
				k.mat(CommonTiles.PAINT, Kit.OCHRE).bev(0.1, 0.92, -0.3, 0.42, 1.05, -0.12, 0.02);
				k.mat(CommonTiles.SWITCHES).onTop(0.13, -0.28, 0.39, -0.14, 1.053, 0, 0, 1, 0.55);
			}
		}

		k.spot(CommonTiles.DIRT, 0xFFD0B090, 0.35, 0.923, 0.05, 0.45);
	}

	private static void handcart(Kit k) {
		int kind = k.kind(3);
		k.at(0, 0, 0.0, 0, 4, 0);
		int paint = k.pick(1, Kit.TEAL, Kit.RED, Kit.OCHRE, Kit.SEA);
		k.mat(CommonTiles.STEEL, 0xFFC8C8C4).box(-0.44, 0.5, -0.78, 0.44, 0.56, 0.6, Kit.ALL, 2);
		k.mat(CommonTiles.PAINT, paint).bev(-0.49, 0.48, -0.82, -0.44, 0.78, 0.62, 0.012, Kit.ALL).bev(0.44, 0.48, -0.82, 0.49, 0.78, 0.62, 0.012, Kit.ALL).box(-0.44, 0.5, -0.82, 0.44, 0.78, -0.78);
		k.mat(CommonTiles.HAZARD).onNorth(-0.4, 0.56, 0.4, 0.72, -0.823, 0, 0, 1, 0.2);
		k.mat(CommonTiles.IRON).beam(-0.4, 0.45, -0.75, -0.3, 0.55, 1.42, 0.05, 0.05).beam(0.4, 0.45, -0.75, 0.3, 0.55, 1.42, 0.05, 0.05);
		k.bar(-0.36, 0.55, 1.38, 0.36, 0.55, 1.38, 0.022, 0.022, 6);
		k.box(-0.3, 0.0, 0.72, -0.24, 0.5, 0.78).box(0.24, 0.0, 0.72, 0.3, 0.5, 0.78);
		k.bar(-0.62, 0.36, -0.15, 0.62, 0.36, -0.15, 0.025, 0.025, 6).box(-0.4, 0.36, -0.2, -0.34, 0.5, -0.1).box(0.34, 0.36, -0.2, 0.4, 0.5, -0.1);
		// The motor that helps uphill, its cell.
		k.mat(CommonTiles.MACHINE).box(-0.2, 0.28, -0.28, 0.2, 0.46, 0.0);
		wheel(k.at(-0.56, 0.36, -0.15), 0.36);
		k.end();
		wheel(k.at(0.56, 0.36, -0.15), 0.36);
		k.end();

		if (kind == 0) {
			sack(k, -0.05, 0.56, 0.1, 80, 0, 0xFFE8D8B8, 3);
			sack(k, 0.12, 0.56, -0.45, 20, 0, 0xFFFFFFFF, 4);
		} else if (kind == 1) {
			k.at(-0.02, 0.56, -0.35, 6);
			crateSmall(k.other(k.v));
			k.end().at(0.03, 0.56, 0.2, -12);
			crateSmall(k.other(k.v + 1));
			k.end();
		} else {
			k.mat(CommonTiles.ROPE).hoop(0, 0.6, -0.3, 0.25, 0.035, 10, 4, 1).hoop(0.02, 0.66, -0.3, 0.24, 0.035, 10, 4, 1);
			k.mat(CommonTiles.PIPE, Kit.ORANGE).at(0.1, 0.56, 0.25).lathe(9, 0.13, 0, 0.13, 0.28, 0, 0.28).end();
		}

		k.end();
	}

	/** An upright wheel turning about x, its middle at the origin: a fat soft tyre on a pressed disc. */
	static void wheel(Kit k, double r) {
		k.at(0, 0, 0, 0, 0, 90);
		k.mat(CommonTiles.LEATHER, 0xFF4C4A4C).lathe(14, r * 0.72, -0.055, r * 0.94, -0.06, r, -0.035, r, 0.035, r * 0.94, 0.06, r * 0.72, 0.055);
		k.mat(CommonTiles.PAINT, 0xFFC4BCA6).lathe(14, 0.05, -0.04, r * 0.3, -0.045, r * 0.6, -0.02, r * 0.74, -0.05).lathe(14, r * 0.74, 0.05, r * 0.6, 0.02, r * 0.3, 0.045, 0.05, 0.04);
		k.mat(CommonTiles.IRON).lathe(8, 0.0, -0.07, 0.06, -0.065, 0.06, 0.065, 0, 0.07);

		// Holes that make it lighter.
		for (int i = 0; i < 5; i++) {
			double a = Math.PI * 2 * i / 5;
			k.mat(CommonTiles.IRON, 0xFF585858).at(Math.cos(a) * r * 0.45, 0, Math.sin(a) * r * 0.45).box(-0.03, -0.04, -0.03, 0.03, 0.04, 0.03, Kit.UP | Kit.DOWN).end();
		}

		k.end();
	}

	/** A ladder leaning back against something 0.5 behind it, 3 blocks high. */
	private static void ladderLeaning(Kit k) {
		k.at(0, 0, 0.35, 0, -15, 0);
		k.mat(CommonTiles.BOARD_GREY).box(-0.27, 0, -0.03, -0.21, 3.0, 0.03).box(0.21, 0, -0.03, 0.27, 3.0, 0.03);

		for (int i = 0; i < 9; i++) {
			if (i == 6 && k.kind(3) == 1) {
				// A broken rung, mended with rope.
				k.mat(CommonTiles.ROPE).rope(-0.22, 0.25 + i * 0.31, 0, 0.22, 0.25 + i * 0.31, 0, 0.03, 0.02, 4);
				continue;
			}

			k.mat(CommonTiles.BOARD_GREY).board(-0.22, 0.23 + i * 0.31, -0.016, 0.22, 0.27 + i * 0.31, 0.016);
		}

		k.end();
	}

	/** Iron rungs in a wall, two blocks high (put a ladder's hold there with blocks). */
	private static void rungs(Kit k) {
		k.mat(CommonTiles.RUST);

		for (int i = 0; i < 5; i++) {
			double y = 0.2 + i * 0.4;
			k.tube(0.022, 5, false, -0.22, y, -0.5, -0.22, y, -0.36, 0.22, y - (i == 3 && k.kind(2) == 1 ? 0.06 : 0), -0.36, 0.22, y, -0.5);
			k.mat(CommonTiles.IRON).box(-0.26, y - 0.04, -0.5, -0.18, y + 0.04, -0.485).box(0.18, y - 0.04, -0.5, 0.26, y + 0.04, -0.485).mat(CommonTiles.RUST);
		}
	}
}
