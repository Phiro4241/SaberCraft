package com.phiro.sabercraft.test.preview;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Development tool for whoever builds an area, on the finished map: {@code land x0 z0 x1 z1 step} (heights of the bare land), {@code tops x0 z0 x1 z1 y} (feet on
 * the highest floor below y), {@code reach mark x0 z0 x1 z1 prefix[,prefix]} (which marks one reaches on foot from there: as the residents walk, with doors, and as
 * a player climbs), {@code around x y z} (cells and floors), {@code count x0 z0 x1 z1} (props by kind), {@code slice x0 z0 x1 z1 y} (a level cut at a feet height).
 */
public final class AreaWalk {
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
	private static OsmaraMap map;

	private AreaWalk() {
	}

	private record Node(int x, int z, int eighths) {
	}

	/** A level cut at feet height y: # solid, . a floor one can stand on, o a prop or something thin, ~ nothing below. */
	private static void slice(int x0, int z0, int x1, int z1, int y) {
		StringBuilder head = new StringBuilder("      ");

		for (int x = x0; x <= x1; x++) {
			head.append(x % 10 == 0 ? (char) ('0' + x / 10 % 10) : x % 5 == 0 ? '+' : ' ');
		}

		System.out.println("y " + y + "\n" + head);

		for (int z = z0; z <= z1; z++) {
			StringBuilder row = new StringBuilder(String.format(Locale.ROOT, "%5d ", z));

			for (int x = x0; x <= x1; x++) {
				BlockState at = map.at(x, y, z);
				row.append(at.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) ? '#' : !at.isAir() && !at.is(Blocks.LIGHT) ? 'o' : map.at(x, y - 1, z).blocksMotion() ? '.' : '~');
			}

			System.out.println(row);
		}
	}

	public static void main(String[] args) {
		System.setProperty("java.awt.headless", "true");
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Path.of(".");
		map = OsmaraMap.get();

		for (int i = 0; i < args.length; i++) {
			switch (args[i]) {
				case "land" -> {
					int[] n = numbers(args, i + 1, 5);
					i += 5;
					grid(n[0], n[1], n[2], n[3], n[4], (x, z) -> map.surface(x, z) + 1);
				}
				case "tops" -> {
					int[] n = numbers(args, i + 1, 5);
					i += 5;
					grid(n[0], n[1], n[2], n[3], 1, (x, z) -> {
						for (int y = n[4]; y > 0; y--) {
							if (map.at(x, y, z).blocksMotion()) {
								return y + 1;
							}
						}

						return 0;
					});
				}
				case "around" -> {
					int[] n = numbers(args, i + 1, 3);
					i += 3;
					around(n[0], n[1], n[2]);
				}
				case "slice" -> {
					int[] n = numbers(args, i + 1, 5);
					i += 5;
					slice(n[0], n[1], n[2], n[3], n[4]);
				}
				case "count" -> {
					int[] n = numbers(args, i + 1, 4);
					i += 4;
					count(n);
				}
				case "hover" -> {
					int[] n = numbers(args, i + 1, 4);
					i += 4;

					for (int x = n[0]; x <= n[2]; x++) {
						for (int z = n[1]; z <= n[3]; z++) {
							for (int y = 40; y < 140; y++) {
								if (map.at(x, y, z).is(Blocks.SNOW) && !map.at(x, y - 1, z).blocksMotion()) {
									System.out.println("thin ground over nothing " + x + " " + y + " " + z);
								}
							}
						}
					}
				}
				case "hung" -> {
					hung(numbers(args, i + 1, 4), java.util.Set.of(args[i + 5].split(",")));
					i += 5;
				}
				case "near" -> {
					near(args[i + 1], numbers(args, i + 2, 4), Double.parseDouble(args[i + 6]));
					i += 6;
				}
				case "reach" -> {
					String from = args[i + 1];
					int[] box = numbers(args, i + 2, 4);
					String[] prefixes = args[i + 6].split(",");
					i += 6;
					reach(from, box, prefixes);
				}
				default -> throw new IllegalArgumentException(args[i]);
			}
		}
	}

	private static int[] numbers(String[] args, int from, int count) {
		int[] n = new int[count];

		for (int i = 0; i < count; i++) {
			n[i] = Integer.parseInt(args[from + i]);
		}

		return n;
	}

	private static void grid(int x0, int z0, int x1, int z1, int step, java.util.function.IntBinaryOperator at) {
		StringBuilder out = new StringBuilder("      ");

		for (int x = x0; x <= x1; x += step) {
			out.append(String.format("%4d", x));
		}

		for (int z = z0; z <= z1; z += step) {
			out.append(String.format("%n%4d: ", z));

			for (int x = x0; x <= x1; x += step) {
				out.append(String.format("%4d", at.applyAsInt(x, z)));
			}
		}

		System.out.println(out);
	}

	private static void count(int[] box) {
		Map<String, Integer> kinds = new TreeMap<>();
		int[] all = {0};
		map.allProps().forEach(list -> list.forEach(p -> {
			if (p.x() >= box[0] && p.x() < box[2] && p.z() >= box[1] && p.z() < box[3]) {
				kinds.merge(p.type().id, 1, Integer::sum);
				all[0]++;
			}
		}));
		System.out.println(all[0] + " props " + kinds);
	}

	/** Things for walls that have no wall behind them (a window, or nothing). */
	private static void hung(int[] box, java.util.Set<String> kinds) {
		map.allProps().forEach(list -> list.forEach(p -> {
			if (kinds.contains(p.type().id) && p.x() >= box[0] && p.x() < box[2] && p.z() >= box[1] && p.z() < box[3]) {
				double a = Math.toRadians(p.yaw());
				BlockState behind = map.at((int) Math.floor(p.x() + Math.sin(a)), (int) Math.floor(p.y() + 0.2), (int) Math.floor(p.z() - Math.cos(a)));

				if (!behind.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
					System.out.printf("hung on nothing: %s %.1f %.1f %.1f yaw %.0f: %s%n", p.type().id, p.x(), p.y(), p.z(), p.yaw(), behind.getBlock().getDescriptionId());
				}
			}
		}));
	}

	/** Props of one kind (a prefix) in a box that stand closer together than so many blocks. */
	private static void near(String kind, int[] box, double least) {
		java.util.List<com.phiro.sabercraft.planet.OsmaraMap.Prop> found = new java.util.ArrayList<>();
		map.allProps().forEach(list -> list.forEach(p -> {
			if (p.type().id.startsWith(kind) && p.x() >= box[0] && p.x() < box[2] && p.z() >= box[1] && p.z() < box[3]) {
				for (var o : found) {
					double d = Math.sqrt((o.x() - p.x()) * (o.x() - p.x()) + (o.y() - p.y()) * (o.y() - p.y()) + (o.z() - p.z()) * (o.z() - p.z()));

					if (d < least) {
						System.out.printf("%.1f  %s %.1f %.1f %.1f  -  %s %.1f %.1f %.1f%n", d, o.type().id, o.x(), o.y(), o.z(), p.type().id, p.x(), p.y(), p.z());
					}
				}

				found.add(p);
			}
		}));
	}

	private static void around(int mx, int my, int mz) {
		for (int y = my + 2; y >= my - 1; y--) {
			System.out.println("y " + y);

			for (int z = mz - 3; z <= mz + 3; z++) {
				StringBuilder line = new StringBuilder("  z " + z + ":");

				for (int x = mx - 3; x <= mx + 3; x++) {
					line.append(String.format(" %-18.18s", map.at(x, y, z).getBlock().getDescriptionId().replace("block.minecraft.", "")));
				}

				System.out.println(line);
			}
		}

		for (int z = mz - 3; z <= mz + 3; z++) {
			StringBuilder line = new StringBuilder("  floors z " + z + ":");

			for (int x = mx - 3; x <= mx + 3; x++) {
				line.append(" [");

				for (double f : floors(x, z, 1)) {
					if (Math.abs(f - my) < 4) {
						line.append(String.format(Locale.ROOT, "%.2f ", f));
					}
				}

				line.append(']');
			}

			System.out.println(line);
		}
	}

	/** kind 0: a resident, doors are walls; 1: doors open; 2: a player, who climbs. */
	private static void reach(String from, int[] box, String[] prefixes) {
		OsmaraMap.Mark start = map.mark(from);
		List<Set<Node>> sets = List.of(flood(start, box, 0), flood(start, box, 1), flood(start, box, 2));
		List<List<String>> names = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

		for (OsmaraMap.Mark mark : map.marks()) {
			boolean mine = false;

			for (String prefix : prefixes) {
				mine |= mark.name().startsWith(prefix);
			}

			if (!mine) {
				continue;
			}

			int kind = 0;

			while (kind < 3 && !near(sets.get(kind), mark)) {
				kind++;
			}

			names.get(kind).add(mark.name());
		}

		System.out.println("from " + from + ": residents " + names.get(0).size() + "\n through doors " + names.get(1) + "\n climbing " + names.get(2) + "\n UNREACHED " + names.get(3));
	}

	private static boolean near(Set<Node> nodes, OsmaraMap.Mark mark) {
		int x = (int) Math.floor(mark.x());
		int z = (int) Math.floor(mark.z());
		int wide = mark.name().endsWith("bed") || mark.name().contains("seat") ? 2 : 0;

		for (int i = -wide; i <= wide; i++) {
			for (int j = -wide; j <= wide; j++) {
				for (int h = -8; h <= 8; h++) {
					if (nodes.contains(new Node(x + i, z + j, (int) Math.round(mark.y() * 8) + h))) {
						return true;
					}
				}
			}
		}

		return false;
	}

	private static boolean climb(BlockState state) {
		return state.getBlock() instanceof LadderBlock || state.is(Blocks.SCAFFOLDING) || OsmaraBlocks.familyOf(state.getBlock()) == OsmaraBlocks.CLIMB;
	}

	private static double[] floors(int x, int z, int kind) {
		List<Double> found = new ArrayList<>();
		double ceiling = 1.0E9;

		for (int y = 150; y >= 2; y--) {
			BlockState state = map.at(x, y, z);

			if (state.isAir()) {
				continue;
			}

			if (!state.getFluidState().isEmpty()) {
				ceiling = kind == 2 ? ceiling : y;
				continue;
			}

			if (kind == 2 && climb(state)) {
				found.add((double) y);
				continue;
			}

			VoxelShape shape = map.shape(x, y, z);

			if (shape == null) {
				shape = kind > 0 && state.getBlock() instanceof DoorBlock || OsmaraBlocks.anchor(state) ? Shapes.empty() : state.getCollisionShape(EmptyBlockGetter.INSTANCE, new BlockPos(x, y, z));
			}

			if (shape.isEmpty()) {
				continue;
			}

			double up = shape.max(Direction.Axis.Y, 0.5, 0.5);
			double high = up == Double.NEGATIVE_INFINITY ? Double.NaN : y + up;
			double low = y + shape.min(Direction.Axis.Y);

			if (!Double.isNaN(high) && ceiling - high >= 1.75) {
				found.add(high);
			}

			ceiling = Math.min(ceiling, Double.isNaN(high) && shape.max(Direction.Axis.Y) < 0.6 ? ceiling : low);
		}

		return found.stream().mapToDouble(Double::doubleValue).toArray();
	}

	private static Set<Node> flood(OsmaraMap.Mark from, int[] box, int kind) {
		Map<Long, double[]> known = new HashMap<>();
		Set<Node> done = new HashSet<>();
		Deque<Node> open = new ArrayDeque<>();
		Node start = new Node((int) Math.floor(from.x()), (int) Math.floor(from.z()), (int) Math.round(from.y() * 8));
		done.add(start);
		open.add(start);

		while (!open.isEmpty()) {
			Node node = open.poll();
			double y = node.eighths / 8.0;

			for (int side = kind == 2 ? -1 : 0; side < 4; side++) {
				int nx = node.x + (side < 0 ? 0 : SIDES[side][0]);
				int nz = node.z + (side < 0 ? 0 : SIDES[side][1]);

				if (nx < box[0] || nx >= box[2] || nz < box[1] || nz >= box[3]) {
					continue;
				}

				for (double floor : known.computeIfAbsent((long) nx << 32 | nz, unused -> floors(nx, nz, kind))) {
					double rise = floor - y;

					if (rise > (kind == 2 ? 1.25 : 1.12) || rise < (kind == 2 ? -3.2 : -1.3)) {
						continue;
					}

					Node next = new Node(nx, nz, (int) Math.round(floor * 8));

					if (done.add(next)) {
						open.add(next);
					}
				}
			}
		}

		return done;
	}
}
