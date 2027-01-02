package com.phiro.sabercraft.test.preview;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Development tool for the harbour town, run with {@code pv.sh --sample town com.phiro.sabercraft.test.preview.TownWalk#method}: heights of the land, which named
 * places one reaches on foot ({@code reach}), an overlay laid over the town for pictures ({@code overlay}, its name in the environment: TOWN_OVERLAY).
 */
public final class TownWalk {
	private static final int[][] SIDES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

	private TownWalk() {
	}

	/** Prints the bare land's heights (feet) every fourth block. */
	public static void land(Canvas c) {
		StringBuilder out = new StringBuilder("      ");

		for (int x = 228; x <= 352; x += 4) {
			out.append(String.format("%4d", x));
		}

		for (int z = 188; z <= 330; z += 4) {
			out.append(String.format("%n%4d: ", z));

			for (int x = 228; x <= 352; x += 4) {
				out.append(String.format("%4d", c.land(x, z) + 1));
			}
		}

		System.out.println(out);
	}

	/** Lays an overlay's cells and props over the town, for pictures. */
	public static void overlay(Canvas c) throws ReflectiveOperationException {
		String name = System.getenv("TOWN_OVERLAY");

		for (String one : name.split(",")) {
			lay(c, one);
		}

		if (System.getenv("TOWN_REACH") != null) {
			reach(c);
		}
	}

	@SuppressWarnings("unchecked")
	private static void lay(Canvas c, String name) throws ReflectiveOperationException {
		Field base = Canvas.class.getDeclaredField("base");
		base.setAccessible(true);
		Object built = base.get(c);
		Field overlays = built.getClass().getDeclaredField("overlays");
		overlays.setAccessible(true);
		Object over = ((Map<String, Object>) overlays.get(built)).get(name);
		Field props = built.getClass().getDeclaredField("props");
		props.setAccessible(true);
		Field boxes = built.getClass().getDeclaredField("boxes");
		boxes.setAccessible(true);
		List<OsmaraMap.Prop> own = (List<OsmaraMap.Prop>) props.get(built);
		Method cells = built.getClass().getDeclaredMethod("cells", int.class, int.class, OsmaraMap.Sink.class);
		cells.setAccessible(true);
		int[] count = {0, 0};
		Set<Long> gone = new HashSet<>();

		for (int cx = 14; cx <= 22; cx++) {
			for (int cz = 12; cz <= 20; cz++) {
				cells.invoke(over, cx, cz, (OsmaraMap.Sink) (x, y, z, state) -> {
					c.set(x, y, z, state);
					count[0]++;

					if (!OsmaraBlocks.anchor(state)) {
						gone.add(BlockPos.asLong(x, y, z));
					}
				});
			}
		}

		own.removeIf(prop -> gone.contains(prop.cell()));

		for (OsmaraMap.Prop p : (List<OsmaraMap.Prop>) props.get(over)) {
			own.add(new OsmaraMap.Prop(p.type(), p.x(), p.y(), p.z(), p.yaw(), p.variant(), p.cell(), null));
			count[1]++;
		}

		((Map<Object, Object>) boxes.get(built)).putAll((Map<Object, Object>) boxes.get(over));
		System.out.println("overlay " + name + ": " + count[0] + " cells, " + count[1] + " props");
	}

	/** Prints the upper surfaces (feet) of a box, from TOWN_BOX=x0,z0,x1,z1,y. */
	public static void tops(Canvas c) {
		int[] b = java.util.Arrays.stream(System.getenv("TOWN_BOX").split(",")).mapToInt(Integer::parseInt).toArray();
		StringBuilder out = new StringBuilder("tops\n      ");

		for (int x = b[0]; x <= b[2]; x++) {
			out.append(String.format("%4d", x));
		}

		for (int z = b[1]; z <= b[3]; z++) {
			out.append(String.format("%n%4d: ", z));

			for (int x = b[0]; x <= b[2]; x++) {
				out.append(String.format("%4d", c.top(x, z, b[4]) + 1));
			}
		}

		System.out.println(out);
	}

	/** Prints every named place with its spot, sorted. */
	@SuppressWarnings("unchecked")
	public static void marks(Canvas c) throws ReflectiveOperationException {
		Field base = Canvas.class.getDeclaredField("base");
		base.setAccessible(true);
		Object built = base.get(c);

		for (String field : new String[] {"marks", "overlays"}) {
			Field named = built.getClass().getDeclaredField(field);
			named.setAccessible(true);

			for (Map.Entry<String, Object> one : new java.util.TreeMap<>((Map<String, Object>) named.get(built)).entrySet()) {
				System.out.println(field + " " + one.getKey() + (one.getValue() instanceof OsmaraMap.Mark m ? String.format(java.util.Locale.ROOT, " %.1f %.1f %.1f %.0f", m.x(), m.y(), m.z(), m.yaw()) : ""));
			}
		}
	}

	/** Prints how many props of each kind stand in the town, and every one of them (kind, place). */
	public static void count(Canvas c) {
		Map<String, Integer> kinds = new java.util.TreeMap<>();

		for (OsmaraMap.Prop p : c.props()) {
			kinds.merge(p.type().id, 1, Integer::sum);
			System.out.println(String.format(java.util.Locale.ROOT, "prop %s %.1f %.1f %.1f", p.type().id, p.x(), p.y(), p.z()));
		}

		System.out.println("kinds " + kinds);
	}

	private record Node(int x, int z, int eighths) {
	}

	/** Floods the town from its square, as its residents walk (doors are walls to them) and as a player can; tells which marks stay unreached. */
	public static void reach(Canvas c) throws ReflectiveOperationException {
		Field base = Canvas.class.getDeclaredField("base");
		base.setAccessible(true);
		Object built = base.get(c);
		Field boxes = built.getClass().getDeclaredField("boxes");
		boxes.setAccessible(true);
		@SuppressWarnings("unchecked")
		Map<Object, List<net.minecraft.world.phys.AABB>> shapes = (Map<Object, List<net.minecraft.world.phys.AABB>>) boxes.get(built);
		Field marks = built.getClass().getDeclaredField("marks");
		marks.setAccessible(true);
		@SuppressWarnings("unchecked")
		Map<String, OsmaraMap.Mark> named = (Map<String, OsmaraMap.Mark>) marks.get(built);
		Set<Node> walkers = flood(c, shapes, named.get("town.square"), false);
		Set<Node> players = flood(c, shapes, named.get("town.square"), true);
		List<String> doors = new ArrayList<>();
		List<String> none = new ArrayList<>();
		int ok = 0;

		for (OsmaraMap.Mark mark : named.values()) {
			if (near(walkers, mark)) {
				ok++;
			} else if (near(players, mark)) {
				doors.add(mark.name());
			} else {
				none.add(mark.name());
			}
		}

		System.out.println("reach: " + ok + " by everybody, " + doors.size() + " only by the player " + doors);
		System.out.println("unreached: " + none);
		String look = System.getenv("TOWN_LOOK");

		if (look != null) {
			// What lies round a mark: the cells at the feet and the head, and the floors.
			for (String one : look.split(",")) {
				String[] at = one.split(":");
				OsmaraMap.Mark m = at.length == 3 ? new OsmaraMap.Mark(one, Double.parseDouble(at[0]), Double.parseDouble(at[1]), Double.parseDouble(at[2]), 0) : named.get(one);
				System.out.println(m);

				for (int z = (int) m.z() - 3; z <= m.z() + 3; z++) {
					StringBuilder line = new StringBuilder("z " + z + ":");

					for (int x = (int) m.x() - 3; x <= m.x() + 3; x++) {
						line.append(" [").append(x).append(' ');

						for (double f : floors(c, shapes, x, z, true)) {
							if (Math.abs(f - m.y()) < 3) {
								line.append(String.format("%.1f%s ", f, players.contains(new Node(x, z, (int) Math.round(f * 8))) ? "+" : ""));
							}
						}

						line.append(c.get(x, (int) m.y(), z).getBlock().getDescriptionId().replace("block.minecraft.", "")).append(']');
					}

					System.out.println(line);
				}
			}
		}
	}

	private static boolean near(Set<Node> nodes, OsmaraMap.Mark mark) {
		int x = (int) Math.floor(mark.x());
		int z = (int) Math.floor(mark.z());
		boolean lies = mark.name().endsWith("bed") || mark.name().contains("seat");

		for (int i = -2; i <= 2; i++) {
			for (int j = -2; j <= 2; j++) {
				if ((i != 0 || j != 0) && !lies) {
					continue;
				}

				for (int h = -8; h <= 8; h++) {
					if (nodes.contains(new Node(x + i, z + j, (int) Math.round(mark.y() * 8) + h))) {
						return true;
					}
				}
			}
		}

		return false;
	}

	private static VoxelShape shape(Canvas c, Map<Object, List<net.minecraft.world.phys.AABB>> shapes, int x, int y, int z, boolean player) {
		BlockState state = c.get(x, y, z);

		if (state.is(Blocks.BARRIER) || OsmaraBlocks.anchor(state)) {
			List<net.minecraft.world.phys.AABB> boxes = shapes.get(BlockPos.asLong(x, y, z));

			if (boxes == null) {
				return state.is(Blocks.BARRIER) ? Shapes.block() : Shapes.empty();
			}

			VoxelShape shape = Shapes.empty();

			for (net.minecraft.world.phys.AABB box : boxes) {
				shape = Shapes.or(shape, Shapes.create(box));
			}

			return shape;
		}

		if (player && (state.getBlock() instanceof DoorBlock || state.getBlock() instanceof LadderBlock)) {
			return Shapes.empty();
		}

		return state.getCollisionShape(EmptyBlockGetter.INSTANCE, new BlockPos(x, y, z));
	}

	private static double[] floors(Canvas c, Map<Object, List<net.minecraft.world.phys.AABB>> shapes, int x, int z, boolean player) {
		List<Double> found = new ArrayList<>();
		double ceiling = 1.0E9;

		for (int y = 150; y >= 64; y--) {
			BlockState state = c.get(x, y, z);

			if (state.isAir()) {
				continue;
			}

			VoxelShape shape = shape(c, shapes, x, y, z, player);

			if (player && state.getBlock() instanceof LadderBlock) {
				// One stands in a ladder at any height.
				found.add((double) y);
				continue;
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

	private static Set<Node> flood(Canvas c, Map<Object, List<net.minecraft.world.phys.AABB>> shapes, OsmaraMap.Mark from, boolean player) {
		Map<Long, double[]> known = new HashMap<>();
		Set<Node> done = new HashSet<>();
		Deque<Node> open = new ArrayDeque<>();
		Node start = new Node((int) Math.floor(from.x()), (int) Math.floor(from.z()), (int) Math.round(from.y() * 8));
		done.add(start);
		open.add(start);

		while (!open.isEmpty()) {
			Node node = open.poll();
			double y = node.eighths / 8.0;

			for (int side = -1; side < 4; side++) {
				int nx = node.x + (side < 0 ? 0 : SIDES[side][0]);
				int nz = node.z + (side < 0 ? 0 : SIDES[side][1]);

				if (nx < 236 || nx > 306 || nz < 196 || nz > 321 || side < 0 && !player) {
					continue;
				}

				double[] floors = known.computeIfAbsent((long) nx << 32 | nz, unused -> floors(c, shapes, nx, nz, player));

				for (double floor : floors) {
					double rise = floor - y;

					if (rise > (player ? 1.25 : 1.12) || rise < (player ? -3.0 : -1.3)) {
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
