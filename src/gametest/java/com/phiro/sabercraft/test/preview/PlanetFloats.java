package com.phiro.sabercraft.test.preview;

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.prop.CommonProps;

/**
 * Development tool: does everything on the planet stand on, hang from or stick to something? ({@code PlanetPreview --floats out.txt [x0 z0 x1 z1]})
 *
 * <p>Every model is taken apart into pieces that touch each other. A piece is held if it touches a visible block, or another piece that is held.
 * Told are, with their place on the map and in the world:
 * <ul>
 * <li>FLOATS: a piece that nothing holds,</li>
 * <li>HOVERS: a thing that sticks to nothing but a wall (or other things) while the ground begins a little below its foot,</li>
 * <li>JUTS: a thing that stands with less than half of its foot on anything,</li>
 * <li>BLOCKS: a group of blocks that hangs together with nothing else.</li>
 * </ul>
 */
public final class PlanetFloats {
	/** So far apart two things still touch (what a player does not see as a gap). */
	private static final double TOUCH = 0.045;
	private static final double HOVER = 0.7;
	private static final int BELOW = 1;
	private static final int ABOVE = 2;
	private static final int SIDE = 4;
	private static final int INSIDE = 8;
	private static final int WATER = 16;
	/** What water holds. */
	private static final java.util.regex.Pattern SWIMS = java.util.regex.Pattern.compile("(toy_boat|boat_row|boat_launch|barrel_lying|driftwood.*|buoy.*|gauge_life|lifebuoy)(_broken)?");
	private static final AABB[] NOTHING = {};
	private static final Map<BlockState, AABB[]> SHAPES = new ConcurrentHashMap<>();
	private static final Map<String, List<Piece>> MODELS = new ConcurrentHashMap<>();

	/** What may hang in the air, and why: what it says of it, and where on the map (from x z to x z, null: anywhere). */
	private record Allowed(java.util.regex.Pattern what, double @org.jspecify.annotations.Nullable [] box, String why) {
		Allowed(String what, double @org.jspecify.annotations.Nullable [] box, String why) {
			this(java.util.regex.Pattern.compile(what), box, why);
		}

		boolean fits(String line, double x, double z) {
			return (this.box == null || x >= this.box[0] && z >= this.box[1] && x < this.box[2] && z < this.box[3]) && this.what.matcher(line).find();
		}
	}

	/** (Keep it short: what can be held is held.) */
	private static final List<Allowed> ALLOWED = List.of(
			new Allowed("^FLOATS mist_gutter_\\d .* 0\\.03x0\\.04x0\\.03 ", null, "drops that fall from a gutter"),
			new Allowed("^FLOATS quay_lamp_head_lit .*piece 2/2", null, "the fire in the lamp"),
			new Allowed("^ENDS +span_wire ", new double[] {558, 764, 561, 768}, "a fishing line ends in the water"),
			new Allowed("^BLOCKS alone ", new double[] {572, 597, 575, 600}, "bone inside the great skull, which is a thing"),
			new Allowed("^(FLOATS|ENDS|HOVERS|JUTS|BLOCKS|STANDS|EDGE)", new double[] {340, 530, 470, 610}, "the wreck: it lies aslant and its things hold on to one another; each one looked at in pictures"),
			new Allowed("^STANDS +anchor ", new double[] {243, 242, 245, 245}, "it stands on a socket of its own"),
			new Allowed("^STANDS +boat_row ", new double[] {565, 758, 568, 761}, "it hangs on its ropes"),
			new Allowed("^STANDS +container ", new double[] {304, 241, 307, 244}, "it hangs on the crane"),
			new Allowed("^STANDS +holo_sign ", new double[] {294, 272, 297, 275}, "it hangs on the wall"),
			new Allowed("^STANDS +hull_segment ", new double[] {321, 203, 324, 206}, "it hangs in chains"),
			new Allowed("^STANDS +salt_wagon ", new double[] {375, 435, 379, 438}, "it stands on its rails"),
			new Allowed("^STANDS +tamarisk ", new double[] {221, 267, 224, 270}, "it grows out of a planter"),
			new Allowed("^STANDS +scrap_big ", new double[] {73, 645, 76, 648}, "it leans on a slope"),
			new Allowed("^STANDS +(candles|lantern) ", new double[] {161, 103, 394, 143}, "it stands on something small"),
			new Allowed("^STANDS +(crate_stack|sacks) ", new double[] {288, 237, 301, 241}, "a barricade: one thing on the other"),
			new Allowed("^STANDS +oq_thing ", new double[] {299, 354, 306, 363}, "blankets and pillows on the beds"));

	/** (What sticks to a wall, hangs, or lies only on its ends or its feet by its nature: how far it is to the ground says nothing of it.) */
	private static final java.util.regex.Pattern FREE = java.util.regex.Pattern.compile(
			"(rope_ladder.*|mist_rope.*|w_sign|lichen|oq_drawer_desk|dusk_(ring|rail|lamp|letters).*|lattice.*|gantry_beam.*|whale_sail|names_(hull|keel|lamps)|gauge_(mast|lamp_top)|mist_(rail|net_dry).*|railing.*|track_\\d|tuft.*|turf_edge"
					+ "|tide_mark|fort_(soot|scratch)|flats_crystals|rock_small|nest.*|figurehead|singer|ribs_(skull|walk)|toy_boat|boat_launch|dock_letters|doll)");

	private PlanetFloats() {
	}

	/** A part of a model whose surfaces touch each other. */
	private static final class Piece {
		float[] quads;
		float[] points;
		double[] box;
	}

	/** One of them, where it is. */
	static final class Placed {
		OsmaraMap.Prop prop;
		int number;
		int of;
		float[] quads;
		float[] points;
		double[] box;
		int contact;
		boolean held;
		final List<Placed> touches = new ArrayList<>();
	}

	/** All props in their places, what they touch and what is held. */
	static final class Scene {
		final OsmaraMap map;
		final Map<OsmaraMap.Prop, List<Placed>> byProp = new java.util.IdentityHashMap<>();
		final List<Placed> all = new ArrayList<>();
		final Map<Long, List<Placed>> grid = new HashMap<>();
		final Map<Placed, List<Placed>> back = new java.util.IdentityHashMap<>();

		Scene(OsmaraMap map, List<OsmaraMap.Prop> props) {
			this.map = map;
			List<List<Placed>> parts = props.parallelStream().map(p -> place(map, p)).toList();

			for (int i = 0; i < props.size(); i++) {
				this.byProp.put(props.get(i), parts.get(i));
				this.all.addAll(parts.get(i));
			}

			for (Placed p : this.all) {
				for (int x = cell(p.box[0] - TOUCH); x <= cell(p.box[3] + TOUCH); x++) {
					for (int y = cell(p.box[1] - TOUCH); y <= cell(p.box[4] + TOUCH); y++) {
						for (int z = cell(p.box[2] - TOUCH); z <= cell(p.box[5] + TOUCH); z++) {
							this.grid.computeIfAbsent(BlockPos.asLong(x, y, z), k -> new ArrayList<>()).add(p);
						}
					}
				}
			}

			// (What holds itself does not need the others, but may hold them.)
			this.all.parallelStream().filter(p -> (p.contact & (INSIDE | BELOW)) == 0).forEach(p -> {
				java.util.Set<Placed> near = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

				for (int x = cell(p.box[0] - TOUCH); x <= cell(p.box[3] + TOUCH); x++) {
					for (int y = cell(p.box[1] - TOUCH); y <= cell(p.box[4] + TOUCH); y++) {
						for (int z = cell(p.box[2] - TOUCH); z <= cell(p.box[5] + TOUCH); z++) {
							near.addAll(this.grid.getOrDefault(BlockPos.asLong(x, y, z), List.of()));
						}
					}
				}

				for (Placed other : near) {
					if (other != p && together(p.prop, other.prop) && meet(p.box, other.box, TOUCH) && touch(p.quads, p.box, other.quads, other.box)) {
						p.touches.add(other);
					}
				}
			});

			for (Placed p : this.all) {
				for (Placed other : p.touches) {
					this.back.computeIfAbsent(other, k -> new ArrayList<>()).add(p);
				}
			}

			Deque<Placed> open = new ArrayDeque<>();

			for (Placed p : this.all) {
				if (p.contact != 0) {
					p.held = true;
					open.add(p);
				}
			}

			while (!open.isEmpty()) {
				for (Placed other : this.near(open.poll())) {
					if (!other.held) {
						other.held = true;
						open.add(other);
					}
				}
			}
		}

		List<Placed> near(Placed p) {
			List<Placed> near = new ArrayList<>(p.touches);
			near.addAll(this.back.getOrDefault(p, List.of()));
			return near;
		}

		/** How far the foot of a thing is over what is below, if it only touches something at its side (else 0). */
		double gap(OsmaraMap.Prop prop) {
			List<Placed> own = this.byProp.get(prop);
			double foot = own.stream().mapToDouble(p -> p.box[1]).min().orElse(0);
			double least = 99;

			for (Placed p : own) {
				if ((p.contact & (ABOVE | INSIDE | BELOW)) != 0) {
					return 0;
				}

				for (int i = 0; p.box[1] < foot + 0.02 && i < p.points.length; i += 3) {
					if (p.points[i + 1] < foot + 0.02) {
						least = Math.min(least, below(this.map, this.grid, prop, own, p.points[i], p.points[i + 1], p.points[i + 2]));
					}
				}
			}

			return least > 90 ? 0 : least;
		}

		/**
		 * Whether a thing really stands: its foot (not some corner of it) rests on something that can carry it, and its middle is over what it rests on.
		 * A railing, a fence, a rod or a chain carries nothing that is wider than a post; what only touches something beside it does not stand. Null: it stands.
		 */
		@org.jspecify.annotations.Nullable String stance(OsmaraMap.Prop prop) {
			List<Placed> own = this.byProp.get(prop);
			if (SWIMS.matcher(prop.type().id).matches() && own.stream().anyMatch(p -> wet(this.map, prop.overlay(), p.points))) {
				return null;
			}

			double foot = own.stream().mapToDouble(p -> p.box[1]).min().orElse(0);
			double cos = Math.cos(Math.toRadians(prop.yaw()));
			double sin = Math.sin(Math.toRadians(prop.yaw()));
			// (As it is turned: from, to of the foot, then of what carries it.)
			double[] all = {1e9, 1e9, -1e9, -1e9};
			double[] on = {1e9, 1e9, -1e9, -1e9};
			List<double[]> rests = new ArrayList<>();
			int count = 0;
			double least = 99;
			double mx = 0.0;
			double mz = 0.0;
			double weight = 0.0;
			boolean leans = false;
			List<double[]> feet = new ArrayList<>();

			for (Placed p : own) {
				leans |= p.contact != 0 && p.box[4] > foot + 0.35 && (p.contact & (SIDE | ABOVE | INSIDE)) != 0;

				for (int q = 0; q < p.quads.length; q += 12) {
					double w = length(p.quads, q / 3, q / 3 + 1) * length(p.quads, q / 3 + 1, q / 3 + 2) + 1.0E-6;
					mx += w * (p.quads[q] + p.quads[q + 3] + p.quads[q + 6] + p.quads[q + 9]) / 4.0;
					mz += w * (p.quads[q + 2] + p.quads[q + 5] + p.quads[q + 8] + p.quads[q + 11]) / 4.0;
					weight += w;
				}

				for (int i = 0; p.box[1] < foot + 0.03 && i < p.points.length; i += 3) {
					if (p.points[i + 1] < foot + 0.03) {
						double x = p.points[i];
						double z = p.points[i + 2];
						double u = (x - prop.x()) * cos + (z - prop.z()) * sin;
						double v = -(x - prop.x()) * sin + (z - prop.z()) * cos;
						all[0] = Math.min(all[0], u);
						all[1] = Math.min(all[1], v);
						all[2] = Math.max(all[2], u);
						all[3] = Math.max(all[3], v);
						feet.add(new double[] {x, p.points[i + 1], z, u, v});
					}
				}
			}

			boolean wide = Math.max(all[2] - all[0], all[3] - all[1]) > 0.42;

			for (double[] f : feet) {
				double under = below(this.map, this.grid, prop, own, f[0], f[1], f[2], wide);
				count++;
				least = Math.min(least, under);

				if (under < 0.07) {
					rests.add(new double[] {f[0], f[2]});
					on[0] = Math.min(on[0], f[3]);
					on[1] = Math.min(on[1], f[4]);
					on[2] = Math.max(on[2], f[3]);
					on[3] = Math.max(on[3], f[4]);
				}
			}

			if (count == 0) {
				return null;
			}

			if (rests.isEmpty()) {
				return String.format(Locale.ROOT, "foot at %.3f, %s", foot, least > 90 ? "nothing under it" : String.format(Locale.ROOT, "%.2f over what is below", least));
			}

			double[] middle = {mx / weight, mz / weight};
			double off = outside(rests, middle);
			double size = Math.max(all[2] - all[0], all[3] - all[1]);

			// (With all of its foot on the ground a thing may well lean over: a mast with a flag, flowers against a stone.)
			if (off > 0.05 + size * 0.05 && !leans && rests.size() < count * 0.75) {
				return String.format(Locale.ROOT, "foot at %.3f, its middle is %.2f beside what it rests on (%d %% of its foot)", foot, off, rests.size() * 100 / count);
			}

			for (int k = 0; k < 2; k++) {
				double has = all[k + 2] - all[k];

				if (has > 0.3 && on[k + 2] - on[k] < has * 0.4 && !leans) {
					return String.format(Locale.ROOT, "foot at %.3f, rests on a strip of %.2f only (its foot is %.2f there)", foot, on[k + 2] - on[k], has);
				}
			}

			return null;
		}

		/** What part of the foot of a thing would rest on something if it stood a little beside. */
		private double rests(OsmaraMap.Prop prop, List<Placed> own, double foot, double dx, double dz) {
			int count = 0;
			int on = 0;

			for (Placed p : own) {
				for (int i = 0; p.box[1] < foot + 0.02 && i < p.points.length; i += 3) {
					if (p.points[i + 1] < foot + 0.02) {
						count++;
						on += below(this.map, this.grid, prop, own, p.points[i] + dx, p.points[i + 1], p.points[i + 2] + dz) < 0.07 ? 1 : 0;
					}
				}
			}

			return count > 8 ? on / (double) count : 1.0;
		}

		/** Where a small thing goes that stands over the edge of a table (or a step): beside, as little as it takes, where nothing else is. Null: it stands well, or there is no room. */
		double @org.jspecify.annotations.Nullable [] ledge(OsmaraMap.Prop prop) {
			List<Placed> own = this.byProp.get(prop);
			double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};

			for (Placed p : own) {
				for (int k = 0; k < 3; k++) {
					box[k] = Math.min(box[k], p.box[k]);
					box[k + 3] = Math.max(box[k + 3], p.box[k + 3]);
				}

				if ((p.contact & (ABOVE | INSIDE)) != 0) {
					return null;
				}
			}

			if (own.isEmpty() || own.stream().noneMatch(p -> p.held) || box[3] - box[0] > 1.15 || box[5] - box[2] > 1.15 || box[4] - box[1] > 1.15 || !stands(prop) || FREE.matcher(prop.type().id).matches()
					|| SEATS.matcher(prop.type().id).matches()) {
				return null;
			}

			double now = this.rests(prop, own, box[1], 0.0, 0.0);

			if (now > 0.86 || now == 0.0) {
				return null;
			}

			for (double by = 0.04; by < 0.42; by += 0.04) {
				double[] best = null;
				double most = 0.96;

				for (int i = 0; i < 16; i++) {
					double dx = Math.cos(Math.PI * i / 8) * by;
					double dz = Math.sin(Math.PI * i / 8) * by;
					double rests = this.rests(prop, own, box[1], dx, dz);

					if (rests > most && this.room(prop, own, box[1] + 0.03, dx, dz)) {
						most = rests;
						best = new double[] {dx, 0.0, dz};
					}
				}

				if (best != null) {
					return best;
				}
			}

			return null;
		}

		/** Where a thing that does not stand goes: down to what is below, or beside, as little as it takes. An empty array: no such place is near. */
		double[] steady(OsmaraMap.Prop prop) {
			List<Placed> own = this.byProp.get(prop);
			double foot = own.stream().mapToDouble(p -> p.box[1]).min().orElse(0);
			double now = this.rests(prop, own, foot, 0.0, 0.0);

			if (now == 0.0) {
				double down = this.free(prop, own, 0, -1, 0, 2.3);

				if (down > 0.02 && down < 2.3) {
					return new double[] {0.0, -down, 0.0};
				}
			}

			for (double by = 0.06; by < 1.0; by += 0.06) {
				double[] best = null;
				double most = Math.max(now + 0.1, by < 0.5 ? 0.92 : 0.8);

				for (int i = 0; i < 16; i++) {
					double dx = Math.cos(Math.PI * i / 8) * by;
					double dz = Math.sin(Math.PI * i / 8) * by;
					double rests = this.rests(prop, own, foot, dx, dz);

					if (rests > most && this.room(prop, own, foot + 0.03, dx, dz)) {
						most = rests;
						best = new double[] {dx, 0.0, dz};
					}
				}

				if (best != null) {
					return best;
				}
			}

			return new double[0];
		}

		/** Whether a thing touches nothing beside it there (over {@code from}) that it does not touch now. */
		private boolean room(OsmaraMap.Prop prop, List<Placed> own, double from, double dx, double dz) {
			Map<Long, AABB[]> cells = new HashMap<>();

			for (Placed p : own) {
				for (int i = 0; i < p.points.length; i += 3) {
					if (p.points[i + 1] > from && solid(this.map, prop.overlay(), cells, p.points[i] + dx, p.points[i + 1], p.points[i + 2] + dz)
							&& !solid(this.map, prop.overlay(), cells, p.points[i], p.points[i + 1], p.points[i + 2])) {
						return false;
					}
				}

				double[] box = {p.box[0] + dx, p.box[1], p.box[2] + dz, p.box[3] + dx, p.box[4], p.box[5] + dz};
				float[] moved = p.quads.clone();

				for (int i = 0; i < moved.length; i += 3) {
					moved[i] += (float) dx;
					moved[i + 2] += (float) dz;
				}

				for (Placed other : this.around(box)) {
					if (!own.contains(other) && (prop.overlay() == null || other.prop.overlay() == null || prop.overlay().equals(other.prop.overlay())) && other.box[4] > from && meet(box, other.box, 0.0)
							&& !twins(prop, other.prop) && touch(moved, box, other.quads, other.box) && !touch(p.quads, p.box, other.quads, other.box)) {
						return false;
					}
				}
			}

			return true;
		}

		/** Where a group that hangs in the air goes: down, up or back to the wall, by what its greatest part is. Null: nothing is near enough. */
		double @org.jspecify.annotations.Nullable [] way(OsmaraMap.Prop lead, List<OsmaraMap.Prop> group) {
			List<Placed> own = new ArrayList<>();
			group.forEach(g -> own.addAll(this.byProp.get(g)));
			String id = lead.type().id;

			boolean hangs = HANGS.matcher(id).matches() && !sticks(lead);

			if (hangs) {
				double up = this.free(lead, own, 0, 1, 0, 1.6);

				if (up < 1.6) {
					return new double[] {0, up, 0};
				}
			}

			if (sticks(lead)) {
				// (Its back is to the wall: the front looks where it is turned.)
				double sin = Math.sin(Math.toRadians(lead.yaw()));
				double cos = Math.cos(Math.toRadians(lead.yaw()));
				double wall = this.free(lead, own, sin, 0, -cos, 1.3);

				if (wall < 1.3) {
					// (Flat on it, not in it.)
					wall -= 0.014;
					return new double[] {sin * wall, 0, -cos * wall};
				}

				wall = this.free(lead, own, -sin, 0, cos, 0.8) - 0.014;

				if (wall < 0.8) {
					return new double[] {-sin * wall, 0, cos * wall};
				}
			}

			double down = hangs ? 99 : this.free(lead, own, 0, -1, 0, 1.3);
			boolean flat = own.stream().allMatch(p -> p.box[4] - p.box[1] < 0.06);

			if (down < 1.3) {
				return new double[] {0, flat ? 0.012 - down : -down, 0};
			}

			// (Beside an edge, only not quite: a railing, a lantern on its arm.)
			double[] best = null;
			double least = 0.32;

			for (int i = 0; i < 4; i++) {
				double a = Math.toRadians(lead.yaw() + i * 90);
				double side = this.free(lead, own, Math.sin(a), 0, -Math.cos(a), least);

				if (side < least) {
					least = side;
					best = new double[] {Math.sin(a) * side, 0, -Math.cos(a) * side};
				}
			}

			return best;
		}

		/** How far they can go that way until something visible is there. */
		private double free(OsmaraMap.Prop prop, List<Placed> own, double dx, double dy, double dz, double most) {
			return this.free(prop, own, dx, dy, dz, most, 0.01);
		}

		private double free(OsmaraMap.Prop prop, List<Placed> own, double dx, double dy, double dz, double most, double step) {
			Map<Long, AABB[]> cells = new HashMap<>();

			for (double by = 0.0; by < most; by += step) {
				for (Placed p : own) {
					float[] q = p.points;

					for (int i = 0; i < q.length; i += 3) {
						if (solid(this.map, prop.overlay(), cells, q[i] + dx * by, q[i + 1] + dy * by, q[i + 2] + dz * by)) {
							return by;
						}
					}

					if (step > 0.02 || Math.round(by * 100) % 3 == 0) {
						double[] box = {p.box[0] + dx * by, p.box[1] + dy * by, p.box[2] + dz * by, p.box[3] + dx * by, p.box[4] + dy * by, p.box[5] + dz * by};
						float[] moved = null;

						for (Placed other : this.around(box)) {
							if (other.held && !own.contains(other) && together(prop, other.prop) && meet(box, other.box, 0.0)) {
								if (moved == null) {
									moved = new float[p.quads.length];

									for (int i = 0; i < moved.length; i += 3) {
										moved[i] = (float) (p.quads[i] + dx * by);
										moved[i + 1] = (float) (p.quads[i + 1] + dy * by);
										moved[i + 2] = (float) (p.quads[i + 2] + dz * by);
									}
								}

								if (touch(moved, box, other.quads, other.box)) {
									return by;
								}
							}
						}
					}
				}
			}

			return 99;
		}

		/** What is around a thing that hangs in the air: how far it is to something each way (as the thing is turned). */
		String around(OsmaraMap.Prop prop) {
			List<Placed> own = this.byProp.get(prop);
			double sin = Math.sin(Math.toRadians(prop.yaw()));
			double cos = Math.cos(Math.toRadians(prop.yaw()));
			double[][] ways = {{0, 1, 0}, {0, -1, 0}, {sin, 0, -cos}, {-sin, 0, cos}, {-cos, 0, -sin}, {cos, 0, sin}};
			String[] names = {"up", "down", "back", "front", "left", "right"};
			StringBuilder out = new StringBuilder();

			for (int i = 0; i < 6; i++) {
				double far = this.free(prop, own, ways[i][0], ways[i][1], ways[i][2], i < 2 ? 12.0 : 4.0, 0.03);
				out.append(far > 90 ? "" : String.format(Locale.ROOT, " %s %.2f", names[i], far));
			}

			return (out.isEmpty() ? "nothing anywhere near" : "all of it; something" + out) + this.look(prop);
		}

		/** From where one sees a thing well, as {@code PlanetPreview --cam} takes it. */
		String look(OsmaraMap.Prop prop) {
			double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};

			for (Placed p : this.byProp.get(prop)) {
				for (int k = 0; k < 3; k++) {
					box[k] = Math.min(box[k], p.box[k]);
					box[k + 3] = Math.max(box[k + 3], p.box[k + 3]);
				}
			}

			return PlanetFloats.look(this.map, prop.overlay(), box, prop.yaw());
		}

		/** What an end of a line is made fast to: the point of it, how far it is from the end, and what it is. */
		record Hold(double x, double y, double z, double far, String what) {
		}

		/** The next thing that could hold an end of a line (null: there is nothing so near); what lies under it only if nothing else is there. */
		@org.jspecify.annotations.Nullable Hold hold(OsmaraMap.Prop line, double[] end, double most) {
			Hold best = null;
			double least = 99;
			double x = end[0];
			double y = end[1];
			double z = end[2];

			for (int bx = (int) Math.floor(x - most); bx <= Math.floor(x + most); bx++) {
				for (int by = (int) Math.floor(y - most); by <= Math.floor(y + most); by++) {
					for (int bz = (int) Math.floor(z - most); bz <= Math.floor(z + most); bz++) {
						for (AABB box : shape(this.map, line.overlay(), bx, by, bz)) {
							double px = Math.clamp(x, bx + box.minX, bx + box.maxX);
							double py = Math.clamp(y, by + box.minY, by + box.maxY);
							double pz = Math.clamp(z, bz + box.minZ, bz + box.maxZ);
							double far = Math.sqrt(square(px - x, py - y, pz - z));
							double score = far + Math.max(0.0, y - py) * 2.0;

							if (far <= most && score < least) {
								least = score;
								best = new Hold(px, py, pz, far, "a block");
							}
						}
					}
				}
			}

			double[] box = {x - most, y - most, z - most, x + most, y + most, z + most};

			for (Placed other : this.around(box)) {
				boolean line2 = SPANS.matcher(other.prop.type().id).matches();

				if (other.prop == line || !other.held && !line2 || !together(line, other.prop) || SOFT.matcher(other.prop.type().id).matches() || !meet(box, other.box, 0.0)) {
					continue;
				}

				for (int q : PlanetFloats.near(other.quads, box)) {
					double far = Math.sqrt(toQuad(x, y, z, other.quads, q));

					// (A line is only made fast to another one where they were meant to meet.)
					if (far > (line2 ? 0.15 : most) || far >= least) {
						continue;
					}

					float[] points = points(Arrays.copyOfRange(other.quads, q, q + 12), 0.06, 30);

					for (int i = 0; i < points.length; i += 3) {
						double to = Math.sqrt(square(points[i] - x, points[i + 1] - y, points[i + 2] - z));
						double score = to + Math.max(0.0, y - points[i + 1]) * 2.0;

						if (score < least) {
							least = score;
							best = new Hold(points[i], points[i + 1], points[i + 2], line2 ? 0.0 : Math.min(to, far + 0.03), other.prop.type().id);
						}
					}
				}
			}

			return best;
		}

		java.util.Set<Placed> around(double[] box) {
			java.util.Set<Placed> near = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

			for (int x = cell(box[0]); x <= cell(box[3]); x++) {
				for (int y = cell(box[1]); y <= cell(box[4]); y++) {
					for (int z = cell(box[2]); z <= cell(box[5]); z++) {
						near.addAll(this.grid.getOrDefault(BlockPos.asLong(x, y, z), List.of()));
					}
				}
			}

			return near;
		}
	}

	/** (They carry nothing wide.) */
	private static final java.util.regex.Pattern RODS = java.util.regex.Pattern.compile("(railing.*|mist_rail.*|dusk_rail.*|span_.*|guide_rope.*|.*chain.*|rope.*|.*_rope|line_post|ladder.*|rungs.*|cable.*|tuft.*|fence.*)");

	/** (Built in: they hold in walls, beams and rock, or hang in ropes that are part of them.) */
	private static final java.util.regex.Pattern BUILT = java.util.regex.Pattern.compile(
			"(wreck_(panel|skin|frame|bay|seats|glow|cables|mark|bench|sheet|lamp|rail|hooks|core|bridge|engine)|ribs_(rib|vertebra)|whale_.*|dusk_.*|stalactite|cove_(hang|flow|rags.*|basket)|names_.*|w_(kelp|saltfall|target)|kelp_crown"
					+ "|mist_(davit|brace|net.*|bridge|gutter.*|lamp.*|bowsprit|yard|school|lift|stake|boat|kids_boat|fish_row)|ship_frame|truss_.*|door_cords|flag_pole|fort_(duct|tray|cot)|oq_boom.*|gauge_(horn|boat|life)|awning_.*|boat_on_ropes|well_(gear|pulley)|holo_anchor|flats_drip"
					+ "|dish|lamp_crook|slate_board|bottle_shelf|oq_gate)");

	/** (Strewn about by the thousand: where one of them finds no footing there is none.) */
	private static final java.util.regex.Pattern SCATTERED = java.util.regex.Pattern.compile("(w_(drift|meadow|violet)|shells|ribs_bone|bones|rock_.*|flats_slabs|skull|tuft.*|scrap_heap|crab_moult)");

	/** Whether nothing is asked of how a thing stands: it hangs, sticks to a wall, is built in or lies as it likes. */
	private static boolean carried(Scene scene, OsmaraMap.Prop prop) {
		return scene.byProp.get(prop).isEmpty() || !stands(prop) || FREE.matcher(prop.type().id).matches() || BUILT.matcher(prop.type().id).matches();
	}

	/** What does not stand where it should (see {@link Scene#stance}): kind and place. */
	private static void stances(Scene scene, List<OsmaraMap.Prop> props, Map<String, List<String>> told) {
		List<String> words = props.parallelStream().map(prop -> carried(scene, prop) ? "" : java.util.Objects.requireNonNullElse(scene.stance(prop), "")).toList();

		for (int i = 0; i < props.size(); i++) {
			if (!words.get(i).isEmpty()) {
				tell(told, "STANDS " + props.get(i).type().id, props.get(i), words.get(i) + scene.look(props.get(i)));
			}
		}
	}

	/** What hangs in the air on the whole planet (without what may): empty if all is well. For the tests. */
	public static List<String> faults() {
		List<String> faults = measure(new String[0], false).entrySet().stream().filter(e -> !e.getKey().startsWith("(") && !e.getKey().startsWith("BLOCKS by things"))
				.flatMap(e -> e.getValue().stream().map(line -> e.getKey() + ": " + line)).toList();
		// (The game goes on after it and needs the room.)
		MODELS.clear();
		SINGLE.clear();
		return faults;
	}

	static int run(String out, String[] area) throws java.io.IOException {
		Map<String, List<String>> told = measure(area, true);

		try (PrintStream file = new PrintStream(out, java.nio.charset.StandardCharsets.UTF_8)) {
			for (Map.Entry<String, List<String>> entry : told.entrySet()) {
				file.println("== " + entry.getKey() + " (" + entry.getValue().size() + ")");
				entry.getValue().stream().sorted().forEach(line -> file.println("   " + line));
			}
		}

		for (String kind : List.of("LOST", "STANDS", "FLOATS", "ENDS", "HOVERS", "JUTS", "EDGE", "BLOCKS alone", "BLOCKS by things", "(right)")) {
			System.out.println(kind + ": " + told.entrySet().stream().filter(e -> e.getKey().startsWith(kind)).mapToInt(e -> e.getValue().size()).sum() + " in "
					+ told.keySet().stream().filter(k -> k.startsWith(kind)).count() + " kinds");
		}

		return 0;
	}

	/** The changes that lie on one another. */
	private static final List<String> TOGETHER = List.of("mist.burnt+mist.mended");

	/**
	 * What hangs in the air once an overlay has changed the world: things whose floor, wall or table it took away, and blocks that hang
	 * together with nothing any more.
	 */
	static int after(String out, String only) throws java.io.IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<OsmaraMap.Prop> props = map.allProps().stream().flatMap(List::stream).toList();
		List<String> names = new ArrayList<>(new java.util.TreeSet<>(map.overlays()));
		// (What only ever comes on top of something else is looked at with that.)
		TOGETHER.forEach(both -> names.remove(both.substring(both.indexOf('+') + 1)));
		names.addAll(TOGETHER);
		int faults = 0;

		try (PrintStream file = new PrintStream(out, java.nio.charset.StandardCharsets.UTF_8)) {
			for (String name : names) {
				if (!name.startsWith(only)) {
					continue;
				}

				List<String> overlays = List.of(name.split("\\+"));
				Map<Long, BlockState> changed = new HashMap<>();

				for (String overlay : overlays) {
					for (long chunk : map.overlayChunks(overlay)) {
						map.overlay(overlay, (int) (chunk >> 32), (int) chunk, (x, y, z, state) -> changed.put(BlockPos.asLong(x, y, z), state));
					}
				}

				if (changed.isEmpty()) {
					continue;
				}

				int x0 = Math.max(0, changed.keySet().stream().mapToInt(BlockPos::getX).min().orElseThrow() - 6);
				int z0 = Math.max(0, changed.keySet().stream().mapToInt(BlockPos::getZ).min().orElseThrow() - 6);
				int x1 = Math.min(Osmara.SIZE, changed.keySet().stream().mapToInt(BlockPos::getX).max().orElseThrow() + 7);
				int z1 = Math.min(Osmara.SIZE, changed.keySet().stream().mapToInt(BlockPos::getZ).max().orElseThrow() + 7);
				List<OsmaraMap.Prop> there = props.stream().filter(p -> p.x() >= x0 && p.x() < x1 && p.z() >= z0 && p.z() < z1)
						.filter(p -> p.overlay() == null || overlays.contains(p.overlay())).toList();
				Scene before = new Scene(map, there.stream().filter(p -> p.overlay() == null).toList());
				List<OsmaraMap.Prop> kept = there.stream().filter(p -> !(changed.get(p.cell()) instanceof BlockState then) || OsmaraBlocks.anchor(then)).toList();
				List<OsmaraMap.Prop> now = kept.stream().map(p -> new OsmaraMap.Prop(p.type(), p.x(), p.y(), p.z(), p.yaw(), p.variant(), p.cell(), name)).toList();
				Scene scene = new Scene(map, now);
				Map<String, List<String>> told = new TreeMap<>();

				for (int i = 0; i < now.size(); i++) {
					List<Placed> was = before.byProp.get(kept.get(i));

					for (Placed p : scene.byProp.get(now.get(i))) {
						if (!p.held && (was == null || was.get(p.number).held)) {
							tell(told, "FLOATS " + p.prop.type().id, p.prop, String.format(Locale.ROOT, "piece %d/%d, hangs on %s", p.number + 1, p.of, BlockPos.of(p.prop.cell()).toShortString()));
						}
					}
				}

				// (Several things may hang on one cell: whoever takes away one of them must hang the others up again.)
				Map<Long, List<OsmaraMap.Prop>> gone = new TreeMap<>();
				there.stream().filter(p -> p.overlay() == null && !kept.contains(p)).forEach(p -> gone.computeIfAbsent(p.cell(), k -> new ArrayList<>()).add(p));

				for (List<OsmaraMap.Prop> together : gone.values()) {
					for (OsmaraMap.Prop p : together) {
						boolean again = now.stream().anyMatch(n -> n.type().id.startsWith(p.type().id) && Math.abs(n.x() - p.x()) + Math.abs(n.y() - p.y()) + Math.abs(n.z() - p.z()) < 0.3);

						if (together.size() > 1 && !again) {
							tell(told, "(gone together) " + p.type().id, p, "with " + together.stream().map(o -> o.type().id).toList());
						}
					}
				}

				Map<String, List<String>> old = new TreeMap<>();
				blocks(map, List.of(), x0, z0, x1, z1, before.grid, old);
				blocks(map, overlays, x0, z0, x1, z1, scene.grid, told);
				file.println("==== " + name + " (" + x0 + " " + z0 + " to " + x1 + " " + z1 + "), " + now.size() + " things");

				for (Map.Entry<String, List<String>> entry : told.entrySet()) {
					List<String> lines = entry.getValue().stream().filter(line -> !old.getOrDefault(entry.getKey(), List.of()).contains(line)).sorted().toList();

					if (!lines.isEmpty() && !entry.getKey().startsWith("(right)")) {
						file.println("== " + entry.getKey() + " (" + lines.size() + ")");
						lines.forEach(line -> file.println("   " + line));
						faults += entry.getKey().startsWith("BLOCKS by things") || entry.getKey().startsWith("(") ? 0 : lines.size();
					}
				}
			}
		}

		System.out.println("AFTER: " + faults + " things or blocks hang in the air after a change");
		return faults == 0 ? 0 : 1;
	}

	/** What is wrong, by what it is and the kind of thing. {@code all}: also what only stands badly. */
	private static Map<String, List<String>> measure(String[] area, boolean all) {
		long start = System.nanoTime();
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		time("the map", start);
		double x0 = area.length > 3 ? Double.parseDouble(area[0]) : 0;
		double z0 = area.length > 3 ? Double.parseDouble(area[1]) : 0;
		double x1 = area.length > 3 ? Double.parseDouble(area[2]) : Osmara.SIZE;
		double z1 = area.length > 3 ? Double.parseDouble(area[3]) : Osmara.SIZE;
		List<OsmaraMap.Prop> props = map.allProps().stream().flatMap(List::stream).filter(p -> p.x() >= x0 && p.x() < x1 && p.z() >= z0 && p.z() < z1).toList();
		start = System.nanoTime();
		Scene scene = new Scene(map, props);
		time("what touches what", start);
		Map<OsmaraMap.Prop, List<Placed>> byProp = scene.byProp;
		Map<Long, List<Placed>> grid = scene.grid;
		System.out.printf("%d props, %d pieces%n", props.size(), scene.all.size());
		Map<String, List<String>> told = new TreeMap<>();

		for (Placed p : scene.all) {
			if (!p.held) {
				double under = under(map, grid, p.prop, List.of(p), p.points, p.box);
				boolean whole = p.number == 0 && byProp.get(p.prop).stream().noneMatch(o -> o.held);
				tell(told, "FLOATS " + p.prop.type().id, p.prop, String.format(Locale.ROOT, "piece %d/%d, %.2fx%.2fx%.2f at %.2f %.2f %.2f, %s", p.number + 1, p.of, p.box[3] - p.box[0], p.box[4] - p.box[1],
						p.box[5] - p.box[2], (p.box[0] + p.box[3]) / 2, p.box[1], (p.box[2] + p.box[5]) / 2,
						whole ? scene.around(p.prop) : under > 8 ? "nothing below" : String.format(Locale.ROOT, "%.2f over what is below", under)));
			}
		}

		// (The game draws a thing from the cell it hangs on: a block put there afterwards makes it vanish.)
		for (OsmaraMap.Prop prop : props) {
			int cx = BlockPos.getX(prop.cell());
			int cy = BlockPos.getY(prop.cell());
			int cz = BlockPos.getZ(prop.cell());
			BlockState there = prop.overlay() == null ? null : map.overlaid(prop.overlay(), cx, cy, cz);
			there = there == null ? map.at(cx, cy, cz) : there;

			if (!OsmaraBlocks.anchor(there) && !there.is(Blocks.SNOW)) {
				tell(told, "LOST   " + prop.type().id, prop, "never drawn: " + there + " stands in the cell it hangs on, " + BlockPos.of(prop.cell()).toShortString());
			}
		}

		start = System.nanoTime();

		record Stand(OsmaraMap.Prop prop, String kind, String words) {
		}

		List<Stand> stands = (all ? props : List.<OsmaraMap.Prop>of()).parallelStream().map(prop -> {
			List<Placed> own = byProp.get(prop);
			String id = prop.type().id;

			if (own.isEmpty() || own.stream().noneMatch(p -> p.held) || !stands(prop) || FREE.matcher(id).matches()) {
				return null;
			}

			double foot = own.stream().mapToDouble(p -> p.box[1]).min().orElse(0);
			int count = 0;
			int on = 0;
			double least = 99;
			int contact = 0;

			for (Placed p : own) {
				contact |= p.contact;

				if (p.box[1] > foot + 0.02) {
					continue;
				}

				for (int i = 0; i < p.points.length; i += 3) {
					if (p.points[i + 1] < foot + 0.02) {
						double under = below(map, grid, prop, own, p.points[i], p.points[i + 1], p.points[i + 2]);
						count++;
						on += under < 0.07 ? 1 : 0;
						least = Math.min(least, under);
					}
				}
			}

			if (count == 0) {
				return null;
			}

			if (least > 0.035 && least < HOVER && (contact & (ABOVE | INSIDE)) == 0) {
				return new Stand(prop, "HOVERS ", String.format(Locale.ROOT, "foot at %.3f, %.3f over what is below%s", foot, least, (contact & SIDE) != 0 ? ", beside a wall" : "") + scene.look(prop));
			}

			if (on > 0 && on < count * 0.45 && count > 8 && (contact & (ABOVE | INSIDE)) == 0) {
				return new Stand(prop, "JUTS   ", String.format(Locale.ROOT, "foot at %.3f, %d %% of it on something", foot, on * 100 / count) + scene.look(prop));
			}

			if (on < count * 0.8 && count > 8 && (contact & (ABOVE | INSIDE)) == 0 && size(own) < 1.4) {
				return new Stand(prop, "EDGE   ", String.format(Locale.ROOT, "foot at %.3f, %d %% of it on something", foot, on * 100 / count) + scene.look(prop));
			}

			return null;
		}).filter(java.util.Objects::nonNull).toList();

		for (Stand stand : stands) {
			tell(told, stand.kind + stand.prop.type().id, stand.prop, stand.words);
		}

		for (OsmaraMap.Prop prop : props) {
			if (LINES.matcher(prop.type().id).matches()) {
				for (double[] end : ends(prop)) {
					Scene.Hold hold = scene.hold(prop, end, 3.0);

					if (hold == null || hold.far > TOUCH + 0.045) {
						tell(told, "ENDS   " + prop.type().id, prop, String.format(Locale.ROOT, "end at %.2f %.2f %.2f: %s", end[0], end[1], end[2],
								hold == null ? "nothing near" : String.format(Locale.ROOT, "%.2f from %s (%.2f %.2f %.2f)", hold.far, hold.what, hold.x, hold.y, hold.z))
								+ look(map, prop.overlay(), new double[] {end[0] - 0.8, end[1] - 0.8, end[2] - 0.8, end[0] + 0.8, end[1] + 0.8, end[2] + 0.8}, prop.yaw()));
					}
				}
			}
		}

		stances(scene, props, told);
		time("how things stand", start);
		start = System.nanoTime();
		blocks(map, List.of(), (int) x0, (int) z0, (int) x1, (int) z1, grid, told);
		time("blocks", start);
		return told;
	}

	private static void time(String what, long start) {
		System.out.printf(Locale.ROOT, "%s: %.1f s%n", what, (System.nanoTime() - start) / 1e9);
	}

	/** Which parts of the models are loose wherever they stand ({@code --loose}): by kind of prop, where in the model, and how far from the rest of it. */
	static int loose(String out) throws java.io.IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		Scene scene = new Scene(map, map.allProps().stream().flatMap(List::stream).toList());
		Map<String, Map<String, List<Placed>>> told = new TreeMap<>();

		for (Placed p : scene.all) {
			if (!p.held && scene.byProp.get(p.prop).stream().anyMatch(o -> o.held)) {
				double[] b = pieces(p.prop).get(p.number).box;
				String where = String.format(Locale.ROOT, "%5.2f..%5.2f  %5.2f..%5.2f  %5.2f..%5.2f", b[0], b[3], b[1], b[4], b[2], b[5]);
				told.computeIfAbsent(p.prop.type().id, k -> new TreeMap<>()).computeIfAbsent(where, k -> new ArrayList<>()).add(p);
			}
		}

		try (PrintStream file = new PrintStream(out, java.nio.charset.StandardCharsets.UTF_8)) {
			told.forEach((id, list) -> {
				file.printf("== %s: %d places%n", id, list.values().stream().flatMap(List::stream).map(p -> p.prop).distinct().count());
				list.forEach((where, places) -> {
					Placed p = places.getFirst();
					List<Piece> pieces = pieces(p.prop);
					Piece own = pieces.get(p.number);
					double least = 99;
					int next = -1;

					for (int i = 0; i < pieces.size(); i++) {
						if (i != p.number) {
							double far = far(own, pieces.get(i));

							if (far < least) {
								least = far;
								next = i;
							}
						}
					}

					double[] n = next < 0 ? new double[6] : pieces.get(next).box;
					file.printf(Locale.ROOT, "   %3dx  %s   %d quads, piece %d of %d, %.3f from piece %d (%.2f..%.2f %.2f..%.2f %.2f..%.2f)  e.g. v%d at %.2f %.2f %.2f%n", places.size(), where, own.quads.length / 12, p.number + 1,
							pieces.size(), least, next + 1, n[0], n[3], n[1], n[4], n[2], n[5], p.prop.variant(), p.prop.x(), p.prop.y(), p.prop.z());
				});
			});
		}

		System.out.println(told.size() + " models with loose parts");
		return 0;
	}

	private static double far(Piece a, Piece b) {
		double least = 99 * 99;

		for (int i = 0; i < a.points.length; i += 3) {
			for (int q = 0; q < b.quads.length; q += 12) {
				least = Math.min(least, toQuad(a.points[i], a.points[i + 1], a.points[i + 2], b.quads, q));
			}
		}

		for (int i = 0; i < b.points.length; i += 3) {
			for (int q = 0; q < a.quads.length; q += 12) {
				least = Math.min(least, toQuad(b.points[i], b.points[i + 1], b.points[i + 2], a.quads, q));
			}
		}

		return Math.sqrt(least);
	}

	/** The quads of a model that hang together with nothing that stands on the ground or is its greatest part (in the order they are drawn): for a picture. */
	static List<float[]> loose(String id, int variant) {
		List<Piece> pieces = split(quads(id, b -> PropModels.of(id).draw(b, variant)));
		List<float[]> out = new ArrayList<>();
		Piece greatest = pieces.stream().max(java.util.Comparator.comparingInt(p -> p.quads.length)).orElse(null);

		for (Piece p : pieces) {
			if (p != greatest && p.box[1] > TOUCH) {
				for (int q = 0; q < p.quads.length; q += 12) {
					out.add(Arrays.copyOfRange(p.quads, q, q + 12));
				}
			}
		}

		return out;
	}

	// --- Settling ----------------------------------------------------------------------------------------------------

	private static final java.util.regex.Pattern HANGS = java.util.regex.Pattern.compile(
			".*(hung|chain|chime|chandelier|curtain|ceiling|ribbons|vines|kelp_line|kelp_hang|names_float|bell_great$|crane_hook|fort_magnet|rope_ladder|mist_floats|mist_rope|mist_pulley).*");
	private static final java.util.regex.Pattern STICKS = java.util.regex.Pattern.compile(
			"(porthole|map_wall|clock_wall|poster|picture|photos|sign_scratch|sign_board|relief|lamp_cage|lamp_wall|shelf_.*|mooring_ring|pipe_valve|fan_wall|vent_wall|crest_banner|fort_alarm|notices|medicine_cabinet|junction_box|dusk_picto|"
					+ "fort_spot|sign_hanging|buoys_hung|pots_hung|exhaust|dusk_drawers|pipe_\\d|pipe_up_\\d|pipe_bend|cable_\\d|cable_up_\\d|cable_bend|gauge_lamp|gauge_battery|cove_chart_seven|names_board|lichen|gate_gear|gears_wall|tide_gauge|fort_tally|lifebuoy|kelp_branch|coat_rack|air_unit|kite|wall_arms|"
					+ "found_(chart|keypad|notch)|look_(bird|rota|sign))(_off|_on|_lit)?");
	/** (Somebody sits, lies or looks into them at a mark: they stay.) */
	private static final java.util.regex.Pattern SEATS = java.util.regex.Pattern.compile(
			"(chair.*|stool.*|bed.*|bench.*|cushion.*|settle|.*sofa.*|fort_(chair|cot)|desk.*|chest|w_.*|wreck_.*|.*console.*|cove_puddle|salt_plant|tuft.*|.*_fish_row|mist_(stake|lamp).*|line_post|lamp_(crook|street|double).*|landing_post.*|gauge_life|barrel_lying|dusk_(camera|halo).*)");

	/** Whether two things are the same one at different times (a lamp and its dead twin). */
	private static boolean twins(OsmaraMap.Prop one, OsmaraMap.Prop other) {
		return Math.abs(one.x() - other.x()) + Math.abs(one.y() - other.y()) + Math.abs(one.z() - other.z()) < 0.01;
	}

	/** (Flat, with their back where a wall would be, but made for other places.) */
	private static final java.util.regex.Pattern EDGES = java.util.regex.Pattern.compile("(mist_(rail|logs|nights).*|ladder.*|rungs.*|turf_edge|oars|guide_rope.*|names_lamps.*|booth_back|gauge_bulkhead|banner|fort_banner)");

	/** Whether a thing hangs on a wall: by its name, or because its model is flat and its back is where the wall would be. */
	private static boolean sticks(OsmaraMap.Prop prop) {
		String id = prop.type().id;

		if (STICKS.matcher(id).matches()) {
			return true;
		}

		double back = 9;
		double front = -9;

		for (Piece piece : pieces(prop)) {
			back = Math.min(back, piece.box[2]);
			front = Math.max(front, piece.box[5]);
		}

		return back > -0.54 && back < -0.43 && front < -0.09 && !EDGES.matcher(id).matches();
	}

	/** (Between two points: they belong to both ends.) */
	private static final java.util.regex.Pattern SPANS = java.util.regex.Pattern.compile("(span_.*|guide_rope.*|hammock)");

	/** (Lines that end at two points, which can be led somewhere else.) */
	private static final java.util.regex.Pattern LINES = java.util.regex.Pattern.compile("span_.*");
	/** (Nobody ties a rope to these.) */
	private static final java.util.regex.Pattern SOFT = java.util.regex.Pattern.compile(
			"(guide_rope.*|tuft.*|bush.*|flower.*|grass.*|kelp.*|vines.*|weed.*|lichen.*|.*curtain.*|.*cloth.*|.*papers.*|photos|notices|poster.*|ribbons|toy_.*|lantern.*|lamp_oil.*|lamp_table.*|sign_.*|gull.*|cove_birds|.*rags.*|sacks|salt.*|puddle.*|shell.*)");

	/** Where a line ends. */
	private static double[][] ends(OsmaraMap.Prop p) {
		double l = CommonProps.spanLength(p.variant()) / 2;
		double h = CommonProps.spanRise(p.variant()) / 2;
		double cos = Math.cos(Math.toRadians(p.yaw()));
		double sin = Math.sin(Math.toRadians(p.yaw()));
		return new double[][] {{p.x() - cos * l, p.y() - h, p.z() - sin * l}, {p.x() + cos * l, p.y() + h, p.z() + sin * l}};
	}

	/** A line with its ends led to what is near them (itself: they are fast, or there is nothing to make them fast to). */
	private static OsmaraMap.Prop fasten(Scene scene, OsmaraMap.Prop p, double most) {
		double[][] ends = ends(p);
		boolean moved = false;

		for (double[] end : ends) {
			Scene.Hold hold = scene.hold(p, end, most);

			if (hold != null && hold.far > TOUCH * 0.7) {
				// (A little into it.)
				double in = 0.02 / hold.far;
				double[] from = end.clone();
				end[0] = hold.x + (hold.x - from[0]) * in;
				end[1] = hold.y + (hold.y - from[1]) * in;
				end[2] = hold.z + (hold.z - from[2]) * in;
				moved = true;
			}
		}

		double dx = ends[1][0] - ends[0][0];
		double dy = ends[1][1] - ends[0][1];
		double dz = ends[1][2] - ends[0][2];
		double length = Math.hypot(dx, dz);

		if (!moved || length > 15.9 || Math.abs(dy) > 7.9) {
			return p;
		}

		// (To the hundredth and the thousandth, as it will be read.)
		float yaw = length < 0.03 ? p.yaw() : Math.round(Math.toDegrees(Math.atan2(dz, dx)) * 100) / 100.0F;
		return new OsmaraMap.Prop(p.type(), (ends[0][0] + ends[1][0]) / 2, (ends[0][1] + ends[1][1]) / 2, (ends[0][2] + ends[1][2]) / 2, yaw,
				CommonProps.span(length, dy, CommonProps.spanStyle(p.variant())), p.cell(), p.overlay());
	}

	/** Measures the moves of {@code settle.txt}. */
	static int settle(String out, String left) throws java.io.IOException {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		List<OsmaraMap.Prop> first = map.allProps().stream().flatMap(List::stream).toList();
		OsmaraMap.Prop[] now = first.toArray(OsmaraMap.Prop[]::new);
		Map<OsmaraMap.Prop, String> why = new java.util.IdentityHashMap<>();

		java.util.Set<Integer> gone = new java.util.HashSet<>();
		Map<OsmaraMap.Prop, String> left5 = new java.util.IdentityHashMap<>();

		for (int round = 0; round < 7; round++) {
			OsmaraMap.Prop[] then = now.clone();
			left5.clear();
			Scene scene = new Scene(map, List.of(then));
			Map<OsmaraMap.Prop, Integer> index = new java.util.IdentityHashMap<>();

			for (int i = 0; i < now.length; i++) {
				index.put(now[i], i);
			}

			why.clear();
			int moved = 0;
			// (When all have come down, what stands over an edge is moved in, one after the other.)
			Map<OsmaraMap.Prop, double[]> ledges = new java.util.IdentityHashMap<>();

			if (round > 1) {
				List<double[]> found = java.util.Arrays.stream(then).parallel().map(p -> carried(scene, p) ? null : scene.stance(p) == null ? null : scene.steady(p)).toList();

				for (int i = 0; i < then.length; i++) {
					if (found.get(i) != null && found.get(i).length == 3) {
						ledges.put(then[i], found.get(i));
					} else if (found.get(i) != null && round > 4) {
						if (SCATTERED.matcher(then[i].type().id).matches()) {
							gone.add(i);
						} else {
							left5.put(then[i], scene.stance(then[i]) + scene.look(then[i]));
						}
					}
				}
			}

			if (round == 2 || round == 3) {
				List<double[]> found = java.util.Arrays.stream(then).parallel().map(p -> LINES.matcher(p.type().id).matches() ? null : scene.ledge(p)).toList();

				for (int i = 0; i < then.length; i++) {
					if (found.get(i) != null && !ledges.containsKey(then[i])) {
						ledges.put(then[i], found.get(i));
					}
				}
			}
			java.util.Set<OsmaraMap.Prop> done = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());

			for (int i = 0; i < now.length; i++) {
				OsmaraMap.Prop prop = then[i];
				List<Placed> own = scene.byProp.get(prop);

				if (LINES.matcher(prop.type().id).matches()) {
					// (Not for ever: two lines that are made fast to each other would go on by a finger's breadth each time.)
					now[i] = round < 3 ? fasten(scene, prop, 1.3) : prop;
					moved += now[i] == prop ? 0 : 1;
					continue;
				}

				if (own.isEmpty() || SPANS.matcher(prop.type().id).matches() || !done.add(prop)) {
					continue;
				}

				boolean held = own.stream().anyMatch(p -> p.held);

				if (held) {
					double gap = stands(prop) ? scene.gap(prop) : 0.0;

					if (gap > 0.035 && gap < HOVER) {
						now[i] = by(prop, 0.0, -gap, 0.0);
						moved++;
					} else if (ledges.get(prop) instanceof double[] in) {
						now[i] = by(prop, in[0], in[1], in[2]);
						moved++;
						System.out.printf(Locale.ROOT, "  in %s %.2f %.2f %.2f by %.2f %.2f %.2f%n", prop.type().id, prop.x(), prop.y(), prop.z(), in[0], in[1], in[2]);
					}

					continue;
				}

				// Everything that hangs together with it goes along.
				List<OsmaraMap.Prop> group = new ArrayList<>(List.of(prop));

				for (int k = 0; k < group.size(); k++) {
					for (Placed p : scene.byProp.get(group.get(k))) {
						for (Placed other : scene.near(p)) {
							if (done.add(other.prop)) {
								group.add(other.prop);
							}
						}
					}
				}

				OsmaraMap.Prop lead = group.stream().max(java.util.Comparator.comparingDouble(g -> size(scene.byProp.get(g)))).orElseThrow();
				double[] by = scene.way(lead, group);

				if (by == null) {
					why.put(prop, "with " + group.size() + ", lead " + lead.type().id);
					continue;
				}

				for (OsmaraMap.Prop g : group) {
					if (SPANS.matcher(g.type().id).matches()) {
						continue;
					}

					int at = index.get(g);
					now[at] = by(now[at], by[0], by[1], by[2]);
				}

				moved++;
			}

			System.out.println("round " + round + ": " + moved + " moved, " + why.size() + " left");

			for (int i = 0; i < now.length && moved < 40; i++) {
				if (now[i] != then[i]) {
					System.out.printf(Locale.ROOT, "  again %s %.2f %.2f %.2f by %.3f %.3f %.3f%n", now[i].type().id, now[i].x(), now[i].y(), now[i].z(), now[i].x() - then[i].x(), now[i].y() - then[i].y(), now[i].z() - then[i].z());
				}
			}

			if (moved == 0 && round > 4) {
				break;
			}
		}

		why.putAll(left5);
		List<String> lines = new ArrayList<>();

		for (int i = 0; i < now.length; i++) {
			OsmaraMap.Prop a = first.get(i);
			OsmaraMap.Prop b = now[i];

			if (gone.contains(i)) {
				lines.add(String.format(Locale.ROOT, "%s %.2f %.2f %.2f gone", a.type().id, a.x(), a.y(), a.z()));
			} else if (a != b) {
				String turned = a.variant() == b.variant() && a.yaw() == b.yaw() ? "" : String.format(Locale.ROOT, " %.2f %d", b.yaw(), b.variant());
				lines.add(String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.3f %.3f %.3f%s", a.type().id, a.x(), a.y(), a.z(), b.x() - a.x(), b.y() - a.y(), b.z() - a.z(), turned));
			}
		}

		java.util.Collections.sort(lines);
		java.nio.file.Files.write(java.nio.file.Path.of(out), lines.stream().distinct().toList());
		Map<String, List<String>> told = new TreeMap<>();
		why.forEach((prop, words) -> tell(told, prop.type().id, prop, words));
		List<String> rest = new ArrayList<>();
		told.forEach((kind, list) -> {
			rest.add("== " + kind + " (" + list.size() + ")");
			list.stream().sorted().forEach(line -> rest.add("   " + line));
		});
		java.nio.file.Files.write(java.nio.file.Path.of(left), rest);
		return 0;
	}

	private static boolean stands(OsmaraMap.Prop prop) {
		String id = prop.type().id;
		return !HANGS.matcher(id).matches() && !SPANS.matcher(id).matches() && !EDGES.matcher(id).matches() && !sticks(prop);
	}

	/** How far a point is outside of what a rope round these points would enclose. */
	private static double outside(List<double[]> points, double[] at) {
		double worst = 0.0;

		// (From every side: how far the point sticks out over all of them.)
		for (int i = 0; i < 36; i++) {
			double dx = Math.cos(Math.PI * i / 18);
			double dz = Math.sin(Math.PI * i / 18);
			double most = -1e9;

			for (double[] p : points) {
				most = Math.max(most, p[0] * dx + p[1] * dz);
			}

			worst = Math.max(worst, at[0] * dx + at[1] * dz - most);
		}

		return worst;
	}

	private static double size(List<Placed> own) {
		return own.stream().mapToDouble(p -> (p.box[3] - p.box[0]) * (p.box[4] - p.box[1] + 0.1) * (p.box[5] - p.box[2])).sum();
	}

	private static OsmaraMap.Prop by(OsmaraMap.Prop p, double x, double y, double z) {
		return new OsmaraMap.Prop(p.type(), p.x() + x, p.y() + y, p.z() + z, p.yaw(), p.variant(), p.cell(), p.overlay());
	}

	private static void tell(Map<String, List<String>> told, String kind, OsmaraMap.Prop prop, String words) {
		tell(told, kind, prop.x(), prop.z(), String.format(Locale.ROOT, "%.2f %.2f %.2f yaw %.0f v%d%s (world %d %d %d): %s", prop.x(), prop.y(), prop.z(), prop.yaw(), prop.variant(),
				prop.overlay() == null ? "" : " [" + prop.overlay() + "]", (int) Math.floor(prop.x()) + 8192, (int) Math.floor(prop.y()), (int) Math.floor(prop.z()) + 8192, words));
	}

	private static void tell(Map<String, List<String>> told, String kind, double x, double z, String line) {
		for (Allowed allowed : ALLOWED) {
			if (allowed.fits(kind + " " + line, x, z)) {
				told.computeIfAbsent("(right) " + allowed.why, k -> new ArrayList<>()).add(kind + " " + line);
				return;
			}
		}

		told.computeIfAbsent(kind, k -> new ArrayList<>()).add(line);
	}

	/** (What is there only at times holds nothing that is always there.) */
	private static boolean together(OsmaraMap.Prop one, OsmaraMap.Prop other) {
		return other.overlay() == null || other.overlay().equals(one.overlay());
	}

	private static int cell(double v) {
		return (int) Math.floor(v / 2.0);
	}

	static boolean meet(double[] a, double[] b, double by) {
		return a[0] - by <= b[3] && b[0] - by <= a[3] && a[1] - by <= b[4] && b[1] - by <= a[4] && a[2] - by <= b[5] && b[2] - by <= a[5];
	}

	// --- Models ------------------------------------------------------------------------------------------------------

	/** The models that ask for the ground: each of them looks different. */
	private static final java.util.Set<String> GROUNDED = ConcurrentHashMap.newKeySet();
	private static final Map<OsmaraMap.Prop, List<Piece>> SINGLE = new ConcurrentHashMap<>();

	private static List<Piece> pieces(OsmaraMap.Prop prop) {
		if (!GROUNDED.contains(prop.type().id)) {
			String key = prop.type().id + ":" + prop.variant();
			List<Piece> known = MODELS.get(key);

			if (known != null) {
				return known;
			}

			PropModels.asked();
			List<Piece> pieces = split(quads(prop.type().id, b -> PropModels.draw(b, prop)));

			if (!PropModels.asked()) {
				MODELS.put(key, pieces);
				return pieces;
			}

			GROUNDED.add(prop.type().id);
		}

		return SINGLE.computeIfAbsent(prop, p -> split(quads(p.type().id, b -> PropModels.draw(b, p))));
	}

	/** What is seen of a prop, as its model has it: neither turned nor moved. */
	public static List<float[]> local(OsmaraMap.Prop prop) {
		return quads(prop.type().id, b -> PropModels.draw(b, prop));
	}

	/** What is seen of a model, without its light. */
	private static List<float[]> quads(String id, java.util.function.Consumer<MeshBuilder> model) {
		List<float[]> quads = new ArrayList<>();
		model.accept(new MeshBuilder((layer, p, nx, ny, nz, colours, lightMode, fixedLight, anim, samples) -> {
			if (layer == MeshBuilder.Layer.LIGHT || layer == MeshBuilder.Layer.HOLO || layer == MeshBuilder.Layer.GLOW) {
				// (Light and pictures of light may be in the air.)
				return;
			}

			float[] q = new float[12];

			for (int i = 0; i < 4; i++) {
				q[i * 3] = p[i * 5];
				q[i * 3 + 1] = p[i * 5 + 1];
				q[i * 3 + 2] = p[i * 5 + 2];
			}

			double[] box = box(q);

			if (box[3] - box[0] + box[4] - box[1] + box[5] - box[2] > 0.004) {
				// (What is drawn as a mere point is not there.)
				quads.add(q);
			}
		}));
		return quads;
	}

	private static List<Piece> split(List<float[]> quads) {
		int n = quads.size();
		int[] root = new int[n];
		float[][] points = new float[n][];
		double[][] boxes = new double[n][];

		for (int i = 0; i < n; i++) {
			root[i] = i;
			points[i] = points(quads.get(i), 0.12, 60);
			boxes[i] = box(quads.get(i));
		}

		Integer[] order = new Integer[n];
		Arrays.setAll(order, i -> i);
		Arrays.sort(order, java.util.Comparator.comparingDouble(i -> boxes[i][0]));

		for (int a = 0; a < n; a++) {
			int i = order[a];

			for (int b = a + 1; b < n && boxes[order[b]][0] <= boxes[i][3] + TOUCH; b++) {
				int j = order[b];

				if (find(root, i) != find(root, j) && meet(boxes[i], boxes[j], TOUCH) && quads(quads.get(i), 0, quads.get(j), 0)) {
					root[find(root, i)] = find(root, j);
				}
			}
		}

		Map<Integer, List<Integer>> groups = new TreeMap<>();

		for (int i = 0; i < n; i++) {
			groups.computeIfAbsent(find(root, i), k -> new ArrayList<>()).add(i);
		}

		List<Piece> pieces = new ArrayList<>();

		for (List<Integer> group : groups.values()) {
			Piece piece = new Piece();
			piece.quads = new float[group.size() * 12];
			int count = 0;

			for (int i : group) {
				count += points[i].length;
			}

			piece.points = new float[count];
			int at = 0;

			for (int k = 0; k < group.size(); k++) {
				int i = group.get(k);
				System.arraycopy(quads.get(i), 0, piece.quads, k * 12, 12);
				System.arraycopy(points[i], 0, piece.points, at, points[i].length);
				at += points[i].length;
			}

			piece.box = box(piece.quads);
			pieces.add(piece);
		}

		return pieces;
	}

	private static int find(int[] root, int i) {
		while (root[i] != i) {
			root[i] = root[root[i]];
			i = root[i];
		}

		return i;
	}

	/** Points on a quad, its edges and corners among them. */
	static float[] points(float[] q, double step, int most) {
		int u = Math.clamp((int) Math.ceil(Math.max(length(q, 0, 1), length(q, 3, 2)) / step), 1, most);
		int v = Math.clamp((int) Math.ceil(Math.max(length(q, 0, 3), length(q, 1, 2)) / step), 1, most);
		float[] out = new float[(u + 1) * (v + 1) * 3];
		int at = 0;

		for (int i = 0; i <= u; i++) {
			for (int j = 0; j <= v; j++) {
				float s = (float) i / u;
				float t = (float) j / v;

				for (int k = 0; k < 3; k++) {
					out[at++] = (q[k] * (1 - s) + q[3 + k] * s) * (1 - t) + (q[9 + k] * (1 - s) + q[6 + k] * s) * t;
				}
			}
		}

		return out;
	}

	private static double length(float[] q, int a, int b) {
		return Math.sqrt(Math.pow(q[a * 3] - q[b * 3], 2) + Math.pow(q[a * 3 + 1] - q[b * 3 + 1], 2) + Math.pow(q[a * 3 + 2] - q[b * 3 + 2], 2));
	}

	private static double[] box(float[] xyz) {
		double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};

		for (int i = 0; i < xyz.length; i++) {
			box[i % 3] = Math.min(box[i % 3], xyz[i]);
			box[3 + i % 3] = Math.max(box[3 + i % 3], xyz[i]);
		}

		return box;
	}

	/** Whether two sets of quads come closer to each other than {@link #TOUCH}: exactly, so that thin rods that cross each other count too. */
	private static boolean touch(float[] a, double[] boxA, float[] b, double[] boxB) {
		int[] near = near(b, boxA);

		for (int i : near(a, boxB)) {
			for (int j : near) {
				if (quads(a, i, b, j)) {
					return true;
				}
			}
		}

		return false;
	}

	/** The quads that come near a box. */
	private static int[] near(float[] quads, double[] box) {
		int[] out = new int[quads.length / 12];
		int count = 0;

		for (int q = 0; q < quads.length; q += 12) {
			boolean in = true;

			for (int k = 0; k < 3 && in; k++) {
				in = Math.min(Math.min(quads[q + k], quads[q + 3 + k]), Math.min(quads[q + 6 + k], quads[q + 9 + k])) <= box[3 + k] + TOUCH
						&& Math.max(Math.max(quads[q + k], quads[q + 3 + k]), Math.max(quads[q + 6 + k], quads[q + 9 + k])) >= box[k] - TOUCH;
			}

			if (in) {
				out[count++] = q;
			}
		}

		return Arrays.copyOf(out, count);
	}

	/** Whether two quads touch: their corners, their edges, or one goes through the other. */
	private static boolean quads(float[] a, int i, float[] b, int j) {
		for (int k = 0; k < 3; k++) {
			float a0 = Math.min(Math.min(a[i + k], a[i + 3 + k]), Math.min(a[i + 6 + k], a[i + 9 + k]));
			float a1 = Math.max(Math.max(a[i + k], a[i + 3 + k]), Math.max(a[i + 6 + k], a[i + 9 + k]));
			float b0 = Math.min(Math.min(b[j + k], b[j + 3 + k]), Math.min(b[j + 6 + k], b[j + 9 + k]));
			float b1 = Math.max(Math.max(b[j + k], b[j + 3 + k]), Math.max(b[j + 6 + k], b[j + 9 + k]));

			if (a0 > b1 + TOUCH || b0 > a1 + TOUCH) {
				return false;
			}
		}

		for (int c = 0; c < 12; c += 3) {
			if (toQuad(a[i + c], a[i + c + 1], a[i + c + 2], b, j) < TOUCH * TOUCH || toQuad(b[j + c], b[j + c + 1], b[j + c + 2], a, i) < TOUCH * TOUCH) {
				return true;
			}
		}

		for (int c = 0; c < 12; c += 3) {
			int d = (c + 3) % 12;

			for (int e = 0; e < 12; e += 3) {
				if (edges(a, i + c, i + d, b, j + e, j + (e + 3) % 12) < TOUCH * TOUCH) {
					return true;
				}
			}

			if (through(a, i + c, i + d, b, j, j + 3, j + 6) || through(a, i + c, i + d, b, j, j + 6, j + 9) || through(b, j + c, j + d, a, i, i + 3, i + 6) || through(b, j + c, j + d, a, i, i + 6, i + 9)) {
				return true;
			}
		}

		return false;
	}

	static double toQuad(double x, double y, double z, float[] q, int at) {
		return Math.min(triangle(x, y, z, q, at, at + 3, at + 6), triangle(x, y, z, q, at, at + 6, at + 9));
	}

	/** How far (squared) two edges are from each other. */
	private static double edges(float[] a, int p, int q, float[] b, int r, int s) {
		double ux = a[q] - a[p];
		double uy = a[q + 1] - a[p + 1];
		double uz = a[q + 2] - a[p + 2];
		double vx = b[s] - b[r];
		double vy = b[s + 1] - b[r + 1];
		double vz = b[s + 2] - b[r + 2];
		double wx = a[p] - b[r];
		double wy = a[p + 1] - b[r + 1];
		double wz = a[p + 2] - b[r + 2];
		double uu = square(ux, uy, uz);
		double vv = square(vx, vy, vz);
		double uv = ux * vx + uy * vy + uz * vz;
		double uw = ux * wx + uy * wy + uz * wz;
		double vw = vx * wx + vy * wy + vz * wz;
		double d = uu * vv - uv * uv;

		if (uu < 1e-12 || vv < 1e-12 || d < 1e-12) {
			// (Points, and edges side by side: their corners tell.)
			return 99;
		}

		double m = Math.clamp((uv * vw - vv * uw) / d, 0.0, 1.0);
		double n = Math.clamp((uv * m + vw) / vv, 0.0, 1.0);
		m = Math.clamp((uv * n - uw) / uu, 0.0, 1.0);
		return square(wx + ux * m - vx * n, wy + uy * m - vy * n, wz + uz * m - vz * n);
	}

	/** Whether an edge goes through a triangle. */
	private static boolean through(float[] e, int p, int q, float[] v, int a, int b, int c) {
		double dx = e[q] - e[p];
		double dy = e[q + 1] - e[p + 1];
		double dz = e[q + 2] - e[p + 2];
		double e1x = v[b] - v[a];
		double e1y = v[b + 1] - v[a + 1];
		double e1z = v[b + 2] - v[a + 2];
		double e2x = v[c] - v[a];
		double e2y = v[c + 1] - v[a + 1];
		double e2z = v[c + 2] - v[a + 2];
		double hx = dy * e2z - dz * e2y;
		double hy = dz * e2x - dx * e2z;
		double hz = dx * e2y - dy * e2x;
		double det = e1x * hx + e1y * hy + e1z * hz;

		if (Math.abs(det) < 1e-12) {
			return false;
		}

		double sx = e[p] - v[a];
		double sy = e[p + 1] - v[a + 1];
		double sz = e[p + 2] - v[a + 2];
		double m = (sx * hx + sy * hy + sz * hz) / det;
		double qx = sy * e1z - sz * e1y;
		double qy = sz * e1x - sx * e1z;
		double qz = sx * e1y - sy * e1x;
		double n = (dx * qx + dy * qy + dz * qz) / det;
		double t = (e2x * qx + e2y * qy + e2z * qz) / det;
		return m >= 0 && n >= 0 && m + n <= 1 && t >= 0 && t <= 1;
	}

	/** How far (squared) a point is from a triangle. */
	private static double triangle(double px, double py, double pz, float[] v, int a, int b, int c) {
		double abx = v[b] - v[a];
		double aby = v[b + 1] - v[a + 1];
		double abz = v[b + 2] - v[a + 2];
		double acx = v[c] - v[a];
		double acy = v[c + 1] - v[a + 1];
		double acz = v[c + 2] - v[a + 2];
		double apx = px - v[a];
		double apy = py - v[a + 1];
		double apz = pz - v[a + 2];

		if (square(aby * acz - abz * acy, abz * acx - abx * acz, abx * acy - aby * acx) < 1e-16) {
			return Math.min(apx * apx + apy * apy + apz * apz, square(px - v[b], py - v[b + 1], pz - v[b + 2]));
		}

		double d1 = abx * apx + aby * apy + abz * apz;
		double d2 = acx * apx + acy * apy + acz * apz;

		if (d1 <= 0 && d2 <= 0) {
			return apx * apx + apy * apy + apz * apz;
		}

		double bpx = px - v[b];
		double bpy = py - v[b + 1];
		double bpz = pz - v[b + 2];
		double d3 = abx * bpx + aby * bpy + abz * bpz;
		double d4 = acx * bpx + acy * bpy + acz * bpz;

		if (d3 >= 0 && d4 <= d3) {
			return bpx * bpx + bpy * bpy + bpz * bpz;
		}

		double vc = d1 * d4 - d3 * d2;

		if (vc <= 0 && d1 >= 0 && d3 <= 0) {
			double t = d1 / (d1 - d3);
			return square(apx - abx * t, apy - aby * t, apz - abz * t);
		}

		double cpx = px - v[c];
		double cpy = py - v[c + 1];
		double cpz = pz - v[c + 2];
		double d5 = abx * cpx + aby * cpy + abz * cpz;
		double d6 = acx * cpx + acy * cpy + acz * cpz;

		if (d6 >= 0 && d5 <= d6) {
			return cpx * cpx + cpy * cpy + cpz * cpz;
		}

		double vb = d5 * d2 - d1 * d6;

		if (vb <= 0 && d2 >= 0 && d6 <= 0) {
			double t = d2 / (d2 - d6);
			return square(apx - acx * t, apy - acy * t, apz - acz * t);
		}

		double va = d3 * d6 - d5 * d4;

		if (va <= 0 && d4 - d3 >= 0 && d5 - d6 >= 0) {
			double t = (d4 - d3) / (d4 - d3 + (d5 - d6));
			return square(bpx - (acx - abx) * t, bpy - (acy - aby) * t, bpz - (acz - abz) * t);
		}

		if (va + vb + vc < 1e-18) {
			// (No more than a line, as where a quad was drawn with two corners in one: its other half counts, and its edges.)
			return 99;
		}

		double sum = 1.0 / (va + vb + vc);
		double s = vb * sum;
		double t = vc * sum;
		return square(apx - abx * s - acx * t, apy - aby * s - acy * t, apz - abz * s - acz * t);
	}

	private static double square(double x, double y, double z) {
		return x * x + y * y + z * z;
	}

	// --- On the map --------------------------------------------------------------------------------------------------

	static List<Placed> place(OsmaraMap map, OsmaraMap.Prop prop) {
		List<Placed> out = new ArrayList<>();
		List<Piece> pieces = pieces(prop);
		double cos = Math.cos(Math.toRadians(prop.yaw()));
		double sin = Math.sin(Math.toRadians(prop.yaw()));
		Map<Long, AABB[]> cells = new HashMap<>();

		for (int i = 0; i < pieces.size(); i++) {
			Placed placed = new Placed();
			placed.prop = prop;
			placed.number = i;
			placed.of = pieces.size();
			placed.quads = turn(pieces.get(i).quads, prop, cos, sin);
			placed.points = turn(pieces.get(i).points, prop, cos, sin);
			placed.box = box(placed.quads);
			placed.contact = contact(map, prop.overlay(), placed.points, cells);

			if (placed.contact == 0 && SWIMS.matcher(prop.type().id).matches() && wet(map, prop.overlay(), placed.points)) {
				placed.contact = WATER;
			}

			out.add(placed);
		}

		return out;
	}

	private static float[] turn(float[] xyz, OsmaraMap.Prop prop, double cos, double sin) {
		float[] out = new float[xyz.length];

		for (int i = 0; i < xyz.length; i += 3) {
			out[i] = (float) (prop.x() + xyz[i] * cos - xyz[i + 2] * sin);
			out[i + 1] = (float) (prop.y() + xyz[i + 1]);
			out[i + 2] = (float) (prop.z() + xyz[i] * sin + xyz[i + 2] * cos);
		}

		return out;
	}

	private static int contact(OsmaraMap map, String overlay, float[] points, Map<Long, AABB[]> cells) {
		int contact = 0;

		for (int i = 0; i < points.length; i += 3) {
			double x = points[i];
			double y = points[i + 1];
			double z = points[i + 2];

			if (solid(map, overlay, cells, x, y, z)) {
				contact |= INSIDE;
			}

			if ((contact & BELOW) == 0 && solid(map, overlay, cells, x, y - TOUCH, z)) {
				contact |= BELOW;
			}

			if ((contact & ABOVE) == 0 && solid(map, overlay, cells, x, y + TOUCH, z)) {
				contact |= ABOVE;
			}

			if ((contact & SIDE) == 0 && (solid(map, overlay, cells, x + TOUCH, y, z) || solid(map, overlay, cells, x - TOUCH, y, z) || solid(map, overlay, cells, x, y, z + TOUCH) || solid(map, overlay, cells, x, y, z - TOUCH))) {
				contact |= SIDE;
			}
		}

		return contact;
	}

	private static boolean wet(OsmaraMap map, String overlay, float[] points) {
		for (int i = 0; i < points.length; i += 3) {
			int x = (int) Math.floor(points[i]);
			int y = (int) Math.floor(points[i + 1]);
			int z = (int) Math.floor(points[i + 2]);
			BlockState state = overlay == null ? null : map.overlaid(overlay, x, y, z);

			if (!(state == null ? map.at(x, y, z) : state).getFluidState().isEmpty()) {
				return true;
			}
		}

		return false;
	}

	private static boolean solid(OsmaraMap map, String overlay, Map<Long, AABB[]> cells, double x, double y, double z) {
		int bx = (int) Math.floor(x);
		int by = (int) Math.floor(y);
		int bz = (int) Math.floor(z);
		AABB[] boxes = cells.computeIfAbsent(BlockPos.asLong(bx, by, bz), k -> shape(map, overlay, bx, by, bz));

		for (AABB box : boxes) {
			if (x - bx >= box.minX - 1e-4 && x - bx <= box.maxX + 1e-4 && y - by >= box.minY - 1e-4 && y - by <= box.maxY + 1e-4 && z - bz >= box.minZ - 1e-4 && z - bz <= box.maxZ + 1e-4) {
				return true;
			}
		}

		return false;
	}

	/** What one sees of a block. */
	static AABB[] shape(OsmaraMap map, @org.jspecify.annotations.Nullable String overlay, int x, int y, int z) {
		if (y < 0 || y >= Osmara.HEIGHT) {
			return NOTHING;
		}

		BlockState state = null;

		// (Several one after the other: what comes later lies on top.)
		for (String one : overlay == null ? new String[0] : overlay.split("\\+")) {
			state = map.overlaid(one, x, y, z) instanceof BlockState then ? then : state;
		}

		state = state == null ? map.at(x, y, z) : state;
		return SHAPES.computeIfAbsent(state, s -> !visible(s) ? NOTHING : s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs().toArray(AABB[]::new));
	}

	/** Prints cells floor by floor: # a whole block, = a lower and - an upper half, / stairs, + a thin thing, o a barrier, * light, ~ water, . nothing. */
	static void cells(int[] at) {
		OsmaraMap map = OsmaraMap.get();
		map.buildAll();
		StringBuilder out = new StringBuilder();

		for (int y = at[4]; y >= at[1]; y--) {
			out.append(String.format("y %d, x %d to %d%n", y, at[0], at[3]));

			for (int z = at[2]; z <= at[5]; z++) {
				out.append(String.format("  z %3d  ", z));

				for (int x = at[0]; x <= at[3]; x++) {
					BlockState state = map.at(x, y, z);

					for (String overlay : PlanetPreview.shown == null ? List.<String>of() : PlanetPreview.shown) {
						if (map.overlaid(overlay, x, y, z) instanceof BlockState then) {
							state = then;
						}
					}

					if (!visible(state)) {
						out.append(state.is(Blocks.BARRIER) ? 'o' : state.is(Blocks.LIGHT) ? '*' : OsmaraBlocks.anchor(state) ? ',' : state.getFluidState().isEmpty() ? '.' : '~');
						continue;
					}

					List<AABB> boxes = state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs();
					AABB box = boxes.isEmpty() ? new AABB(0, 0, 0, 0, 0, 0) : boxes.getFirst();
					boolean wide = box.maxX - box.minX > 0.9 && box.maxZ - box.minZ > 0.9;
					out.append(boxes.size() > 1 ? '/' : !wide ? '+' : box.maxY - box.minY > 0.95 ? '#' : box.minY > 0.4 ? '-' : box.maxY < 0.3 ? '_' : '=');
				}

				out.append(String.format("%n"));
			}
		}

		System.out.print(out);

		// (Few cells: also what each of them is, and what one bumps into there.)
		if ((at[3] - at[0] + 1) * (at[4] - at[1] + 1) * (at[5] - at[2] + 1) <= 64) {
			for (BlockPos cell : BlockPos.betweenClosed(at[0], at[1], at[2], at[3], at[4], at[5])) {
				BlockState state = map.at(cell.getX(), cell.getY(), cell.getZ());
				VoxelShape shape = map.shape(cell.getX(), cell.getY(), cell.getZ());

				if (!state.isAir() || shape != null) {
					System.out.println(cell.toShortString() + ": " + state + (shape == null ? "" : " " + shape.toAabbs()));
				}

				for (String overlay : PlanetPreview.shown == null ? List.<String>of() : PlanetPreview.shown) {
					BlockState then = map.overlaid(overlay, cell.getX(), cell.getY(), cell.getZ());
					VoxelShape with = map.shape(cell.getX(), cell.getY(), cell.getZ(), java.util.Set.of(overlay));

					if (then != null || with != shape) {
						System.out.println("  " + overlay + ": " + (then == null ? "the same" : then) + (with == null ? "" : " " + with.toAabbs()));
					}
				}
			}
		}
	}

	private static boolean visible(BlockState state) {
		return !state.isAir() && !state.is(Blocks.BARRIER) && !state.is(Blocks.LIGHT) && !OsmaraBlocks.anchor(state) && state.getFluidState().isEmpty();
	}

	/** From where one sees a box well: in front of it, a little above, where nothing is between. */
	private static String look(OsmaraMap map, String overlay, double[] box, double yaw) {
		double x = (box[0] + box[3]) / 2;
		double y = (box[1] + box[4]) / 2;
		double z = (box[2] + box[5]) / 2;
		double size = Math.max(box[3] - box[0], Math.max(box[4] - box[1], box[5] - box[2]));
		Map<Long, AABB[]> cells = new HashMap<>();

		for (double far : new double[] {1.8 + size * 1.1, 1.2 + size * 0.8, 0.8 + size * 0.6}) {
			for (double pitch : new double[] {12, 30, -12, 50, -35}) {
				for (int turn : new int[] {25, -25, 50, -50, 0, 75, -75, 100, -100, 130, -130, 160, -160, 180}) {
					double a = Math.toRadians(yaw + turn);
					double dy = Math.sin(Math.toRadians(pitch));
					double flat = Math.cos(Math.toRadians(pitch));
					double dx = -Math.sin(a) * flat;
					double dz = Math.cos(a) * flat;
					boolean open = true;

					for (double t = Math.min(size * 0.3, far * 0.5); t < far + 0.3 && open; t += 0.1) {
						open = !solid(map, overlay, cells, x + dx * t, y + dy * t, z + dz * t);
					}

					if (open) {
						return String.format(Locale.ROOT, " @%.1f,%.1f,%.1f,%.0f,%.0f,70", x + dx * far, y + dy * far, z + dz * far, Math.toDegrees(Math.atan2(dx, -dz)), pitch);
					}
				}
			}
		}

		return "";
	}

	private static double under(OsmaraMap map, Map<Long, List<Placed>> grid, OsmaraMap.Prop prop, List<Placed> own, float[] points, double[] box) {
		double least = 99;

		for (int i = 0; i < points.length; i += 3) {
			if (points[i + 1] < box[1] + 0.05) {
				least = Math.min(least, below(map, grid, prop, own, points[i], points[i + 1], points[i + 2]));
			}
		}

		return least;
	}

	/** How far it is down from a point to the next thing one sees (0: it is in it; 99: nothing for a long way). */
	private static double below(OsmaraMap map, Map<Long, List<Placed>> grid, OsmaraMap.Prop prop, List<Placed> own, double x, double y, double z) {
		return below(map, grid, prop, own, x, y, z, false);
	}

	/** {@code wide}: only what can carry something wide (no railing, no rod, no rope). */
	private static double below(OsmaraMap map, Map<Long, List<Placed>> grid, OsmaraMap.Prop prop, List<Placed> own, double x, double y, double z, boolean wide) {
		double best = 99;
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);

		for (int by = (int) Math.floor(y + 0.01); by > y - 9 && best > 90; by--) {
			for (AABB box : shape(map, prop.overlay(), bx, by, bz)) {
				if (wide && Math.min(box.maxX - box.minX, box.maxZ - box.minZ) < 0.3) {
					continue;
				}

				if (x - bx >= box.minX - 0.01 && x - bx <= box.maxX + 0.01 && z - bz >= box.minZ - 0.01 && z - bz <= box.maxZ + 0.01 && by + box.minY <= y + 0.01) {
					best = Math.min(best, Math.max(0.0, y - by - box.maxY));
				}
			}
		}

		for (int cy = cell(y); cy >= cell(y - Math.min(best, 3.0)); cy--) {
			for (Placed other : grid.getOrDefault(BlockPos.asLong(cell(x), cy, cell(z)), List.of())) {
				if (own.contains(other) || wide && RODS.matcher(other.prop.type().id).matches() || !together(prop, other.prop) || x < other.box[0] - 0.02 || x > other.box[3] + 0.02 || z < other.box[2] - 0.02 || z > other.box[5] + 0.02) {
					continue;
				}

				for (int q = 0; q < other.quads.length; q += 12) {
					double at = Math.max(height(x, z, other.quads, q, q + 3, q + 6, y), height(x, z, other.quads, q, q + 6, q + 9, y));

					if (at > -1e8) {
						best = Math.min(best, Math.max(0.0, y - at));
					}
				}
			}
		}

		return best;
	}

	/** The height of a triangle over a point of the ground, or -1e9: not over it, or higher than {@code most}. */
	private static double height(double x, double z, float[] v, int a, int b, int c, double most) {
		double d = (v[b + 2] - v[c + 2]) * (v[a] - v[c]) + (v[c] - v[b]) * (v[a + 2] - v[c + 2]);

		if (Math.abs(d) < 1e-7) {
			return -1e9;
		}

		double s = ((v[b + 2] - v[c + 2]) * (x - v[c]) + (v[c] - v[b]) * (z - v[c + 2])) / d;
		double t = ((v[c + 2] - v[a + 2]) * (x - v[c]) + (v[a] - v[c]) * (z - v[c + 2])) / d;

		if (s < -0.01 || t < -0.01 || s + t > 1.01) {
			return -1e9;
		}

		double y = s * v[a + 1] + t * v[b + 1] + (1 - s - t) * v[c + 1];
		return y <= most + TOUCH ? y : -1e9;
	}

	// --- Blocks ------------------------------------------------------------------------------------------------------

	/** What needs a floor: thin layers, carpets, plants. */
	private static boolean lies(net.minecraft.world.level.block.Block block) {
		return block == Blocks.SNOW || block instanceof net.minecraft.world.level.block.CarpetBlock || block instanceof net.minecraft.world.level.block.VegetationBlock
				|| block instanceof net.minecraft.world.level.block.BasePressurePlateBlock || block instanceof net.minecraft.world.level.block.BaseRailBlock;
	}

	/** Thin salt or silt (or a carpet, or a plant) with nothing under it, in one column of a chunk. */
	private static void layers(OsmaraMap map, List<BlockState> states, short[] cells, int column, int x, int z, Map<String, List<String>> told) {
		// (What stands on something lower than its cell stands over a gap.)
		for (int y = 1; y < Osmara.HEIGHT; y++) {
			BlockState on = states.get(cells[column + y]);
			BlockState low = states.get(cells[column + y - 1]);

			if (!on.isAir() && !low.isAir() && on.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).min(net.minecraft.core.Direction.Axis.Y) < 0.01
					&& low.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).max(net.minecraft.core.Direction.Axis.Y) < 0.95) {
				tell(told, "OVER " + low.getBlock().getDescriptionId().replace("block.minecraft.", "") + ": " + on.getBlock().getDescriptionId().replace("block.minecraft.", ""), x, z,
						String.format(Locale.ROOT, "%d %d %d (world %d %d %d)", x, y, z, x + 8192, y, z + 8192));
			}
		}

		for (int y = 1; y < Osmara.HEIGHT; y++) {
			if (!lies(states.get(cells[column + y]).getBlock())) {
				continue;
			}

			BlockState under = states.get(cells[column + y - 1]);

			boolean thing = under.isAir() && map.at(x, y - 1, z).is(Blocks.BARRIER);
			VoxelShape shape = thing ? map.shape(x, y - 1, z) : under.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);

			if (shape != null && shape.max(net.minecraft.core.Direction.Axis.Y) < (thing ? 0.9 : 0.99)) {
				String name = states.get(cells[column + y]).getBlock().getDescriptionId().replace("block.minecraft.", "");
				tell(told, "LAYERS " + name + " on " + (thing ? "a thing" : under.isAir() ? "nothing" : under.getBlock().getDescriptionId()), x, z,
						String.format(Locale.ROOT, "%d %d %d (world %d %d %d)", x, y, z, x + 8192, y, z + 8192));
			}
		}
	}

	/**
	 * Groups of blocks that hang together with nothing that reaches the ground. What lies whole and without a gap on the bottom of the
	 * map is the ground; only what is above it is gone through.
	 */
	private static void blocks(OsmaraMap map, List<String> overlays, int x0, int z0, int x1, int z1, Map<Long, List<Placed>> grid, Map<String, List<String>> told) {
		int w = x1 - x0;
		int d = z1 - z0;
		int h = Osmara.HEIGHT;
		List<BlockState> states = new ArrayList<>(List.of(Blocks.AIR.defaultBlockState(), Blocks.STONE.defaultBlockState()));
		List<Boolean> whole = new ArrayList<>(List.of(false, true));
		Map<BlockState, Short> index = new HashMap<>();
		int[] ground = new int[w * d];
		short[][] over = new short[w * d][];
		short[] cells = new short[256 * h];

		for (int cx = x0 >> 4; cx < x1 + 15 >> 4; cx++) {
			for (int cz = z0 >> 4; cz < z1 + 15 >> 4; cz++) {
				Arrays.fill(cells, (short) 0);
				map.chunk(cx, cz, overlays, (x, y, z, state) -> cells[((x & 15) << 4 | z & 15) * h + y] = index.computeIfAbsent(state, s -> {
					if (!visible(s) || s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) {
						return (short) 0;
					}

					states.add(s);
					whole.add(net.minecraft.world.level.block.Block.isShapeFullBlock(s.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)));
					return (short) (states.size() - 1);
				}));

				for (int i = 0; i < 256; i++) {
					int x = (cx << 4 | i >> 4) - x0;
					int z = (cz << 4 | i & 15) - z0;

					if (x >= 0 && z >= 0 && x < w && z < d) {
						layers(map, states, cells, i * h, x + x0, z + z0, told);
						int from = 0;
						int to = h;

						while (from < h && (whole.get(cells[i * h + from]) || from < 3)) {
							from++;
						}

						while (to > from && cells[i * h + to - 1] == 0) {
							to--;
						}

						ground[x * d + z] = from;
						over[x * d + z] = Arrays.copyOfRange(cells, i * h + from, i * h + to);
					}
				}
			}
		}

		Map<Long, Boolean> joined = new HashMap<>();
		java.util.BitSet seen = new java.util.BitSet(w * d * h);
		int[] stack = new int[1 << 16];

		for (int column = 0; column < over.length; column++) {
			for (int up = 0; up < over[column].length; up++) {
				int start = column * h + ground[column] + up;

				if (over[column][up] == 0 || seen.get(start)) {
					continue;
				}

				int top = 0;
				stack[top++] = start;
				seen.set(start);
				int size = 0;
				boolean low = false;
				List<Integer> some = new ArrayList<>();

				while (top > 0) {
					int at = stack[--top];
					int y = at % h;
					int z = at / h % d;
					int x = at / h / d;
					short one = over[at / h][y - ground[at / h]];
					size++;
					low |= x == 0 || z == 0 || x == w - 1 || z == d - 1;

					if (some.size() < 4000) {
						some.add(at);
					}

					for (int k = 0; k < 27; k++) {
						int dx = k % 3 - 1;
						int dy = k / 3 % 3 - 1;
						int dz = k / 9 - 1;
						int nx = x + dx;
						int ny = y + dy;
						int nz = z + dz;

						// (Over a corner nothing holds.)
						if (k == 13 || Math.abs(dx) + Math.abs(dy) + Math.abs(dz) > 2 || nx < 0 || nz < 0 || nx >= w || ny >= h || nz >= d) {
							continue;
						}

						int next = (nx * d + nz) * h + ny;
						int above = ny - ground[nx * d + nz];
						boolean land = above < 0;

						if (land && low || !land && (above >= over[nx * d + nz].length || seen.get(next))) {
							continue;
						}

						short other = land ? 1 : over[nx * d + nz][above];

						if (other != 0 && (whole.get(one) && whole.get(other)
								|| joined.computeIfAbsent((long) one << 32 | (long) other << 8 | k, key -> joined(states.get(one), states.get(other), dx, dy, dz)))) {
							low |= land;

							if (!land) {
								seen.set(next);

								if (top == stack.length) {
									stack = Arrays.copyOf(stack, top * 2);
								}

								stack[top++] = next;
							}
						}
					}
				}

				if (!low) {
					int at = some.stream().min(java.util.Comparator.comparingInt(i -> i % h)).orElseThrow();
					int x = at / h / d + x0;
					int y = at % h;
					int z = at / h % d + z0;
					BlockState lowest = states.get(over[at / h][y - ground[at / h]]);
					boolean held = false;

					for (int i : some) {
						held |= holds(!overlays.isEmpty(), grid, i / h / d + x0, i % h, i / h % d + z0);
					}

					tell(told, "BLOCKS " + (held ? "by things " : "alone ") + lowest.getBlock().getDescriptionId(), x, z, String.format(Locale.ROOT, "%d %d %d (world %d %d %d): %d blocks, lowest %s", x, y, z, x + 8192, y, z + 8192,
							size, lowest) + look(map, null, new double[] {x - 0.5, y - 0.5, z - 0.5, x + 1.5, y + 1.5, z + 1.5}, 0));
				}
			}
		}
	}

	/** Whether what one sees of two blocks beside each other touches, at a side or along an edge. */
	private static boolean joined(BlockState one, BlockState other, int dx, int dy, int dz) {
		for (AABB a : one.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
			for (AABB b : other.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).toAabbs()) {
				double x = Math.min(a.maxX, b.maxX + dx) - Math.max(a.minX, b.minX + dx);
				double y = Math.min(a.maxY, b.maxY + dy) - Math.max(a.minY, b.minY + dy);
				double z = Math.min(a.maxZ, b.maxZ + dz) - Math.max(a.minZ, b.minZ + dz);

				if (x > -TOUCH && y > -TOUCH && z > -TOUCH && Math.max(x, Math.max(y, z)) > 0.1) {
					return true;
				}
			}
		}

		return false;
	}

	private static boolean holds(boolean after, Map<Long, List<Placed>> grid, int x, int y, int z) {
		for (int i = 0; i < 8; i++) {
			double px = x + (i & 1);
			double py = y + (i >> 1 & 1);
			double pz = z + (i >> 2);

			for (Placed p : grid.getOrDefault(BlockPos.asLong(cell(px), cell(py), cell(pz)), List.of())) {
				if (p.held && (after || p.prop.overlay() == null) && meet(new double[] {x, y, z, x + 1, y + 1, z + 1}, p.box, 0.02) && inside(p.points, x, y, z)) {
					return true;
				}
			}
		}

		return false;
	}

	private static boolean inside(float[] points, int x, int y, int z) {
		for (int i = 0; i < points.length; i += 3) {
			if (points[i] > x - 0.05 && points[i] < x + 1.05 && points[i + 1] > y - 0.05 && points[i + 1] < y + 1.05 && points[i + 2] > z - 0.05 && points[i + 2] < z + 1.05) {
				return true;
			}
		}

		return false;
	}
}
