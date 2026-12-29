package com.phiro.sabercraft.planet.area.tech;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.OsmaraBlocks;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.PropType;
import com.phiro.sabercraft.planet.prop.CommonProps;
import com.phiro.sabercraft.planet.prop.TechProps;

/**
 * Phase 34: the last hand that goes over a finished place and hangs the planet's technology on it ({@link TechProps}). It knows what already hangs and stands
 * there, how much room every thing takes ({@code assets/sabercraft/planet/sizes.txt}, measured from the models by {@code PlanetPreview --sizes}), where people
 * stand and what the story changes later, and puts nothing where there is no room for it.
 */
public final class TechKit {
	private static final Logger LOGGER = LoggerFactory.getLogger("sabercraft");
	private static final Map<String, double[]> SIZES = sizes();
	/** Things this wide and deep are open frames, arches and sails: their bounds say nothing, only what they collide with does. */
	private static final double GREAT = 5.0;

	/** How far from the wanted place something may stand. */
	private static final double REACH = 1.6;
	/** The overlays of the projectors' other pictures begin like this. */
	private static final String TURNED = "tech.holo.";

	final Canvas c;
	/** Added to every number: nothing, or {@link TechProps#DARK}. */
	int off;
	/** What was in the way last. */
	private String why = "";
	private final int seed;
	/** What takes room already, by columns of four blocks. */
	private final Map<Long, List<double[]>> taken = new HashMap<>();
	private final List<OsmaraMap.Mark> marks;
	/** What it has put there. */
	private final List<OsmaraMap.Prop> own = new ArrayList<>();
	/** Where it has put light. */
	private final List<BlockPos> glows = new ArrayList<>();
	private final Map<Long, Integer> tops = new HashMap<>();

	public TechKit(Canvas c, int seed) {
		this.c = c;
		this.seed = seed;
		this.marks = List.copyOf(c.marks());
		c.props().forEach(this::take);
		c.changedProps().forEach(this::take);
	}

	/** The room a thing takes where it stands (x, y, z from, to), as far as it has been measured. */
	public static double @Nullable [] room(OsmaraMap.Prop prop) {
		double[] size = SIZES.get(prop.type().id);
		return size == null ? null : bounds(size, prop.x(), prop.y(), prop.z(), prop.yaw());
	}

	private static Map<String, double[]> sizes() {
		Map<String, double[]> sizes = new HashMap<>();

		try (InputStream in = TechKit.class.getResourceAsStream("/assets/sabercraft/planet/sizes.txt")) {
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

			for (String line = reader.readLine(); line != null; line = reader.readLine()) {
				String[] words = line.split(" ");

				if (words.length == 7 && !line.contains("Infinity")) {
					double[] box = new double[6];

					for (int i = 0; i < 6; i++) {
						box[i] = Double.parseDouble(words[i + 1]);
					}

					sizes.put(words[0], box);
				}
			}
		} catch (IOException error) {
			throw new UncheckedIOException(error);
		}

		return sizes;
	}

	// --- Room ------------------------------------------------------------------------------------------------------

	/** The bounds of a thing where it stands. */
	private static double[] bounds(double[] box, double x, double y, double z, float yaw) {
		double cos = Math.cos(Math.toRadians(yaw));
		double sin = Math.sin(Math.toRadians(yaw));
		double[] out = {1e9, y + box[1], 1e9, -1e9, y + box[4], -1e9};

		for (int i = 0; i < 4; i++) {
			double px = (i & 1) == 0 ? box[0] : box[3];
			double pz = (i & 2) == 0 ? box[2] : box[5];
			double rx = x + px * cos - pz * sin;
			double rz = z + px * sin + pz * cos;
			out[0] = Math.min(out[0], rx);
			out[3] = Math.max(out[3], rx);
			out[2] = Math.min(out[2], rz);
			out[5] = Math.max(out[5], rz);
		}

		return out;
	}

	private static long column(int x, int z) {
		return (long) x << 32 | z & 0xFFFFFFFFL;
	}

	private void take(OsmaraMap.Prop prop) {
		if (prop.type().id.startsWith("span_")) {
			// (What hangs from point to point: only where it is made fast.)
			double half = CommonProps.spanLength(prop.variant()) / 2.0;
			double rise = CommonProps.spanRise(prop.variant()) / 2.0;
			double cos = Math.cos(Math.toRadians(prop.yaw()));
			double sin = Math.sin(Math.toRadians(prop.yaw()));

			for (int s = -1; s <= 1; s += 2) {
				double x = prop.x() + cos * half * s;
				double y = prop.y() + rise * s;
				double z = prop.z() + sin * half * s;
				this.take(new double[] {x - 0.35, y - 0.5, z - 0.35, x + 0.35, y + 0.25, z + 0.35});
			}

			return;
		}

		double[] size = SIZES.get(prop.type().id);

		if (size == null || size[3] - size[0] > GREAT && size[5] - size[2] > GREAT) {
			return;
		}

		this.take(bounds(size, prop.x(), prop.y(), prop.z(), prop.yaw()));
	}

	private void take(double[] box) {
		for (int x = (int) Math.floor(box[0]) >> 2; x <= (int) Math.floor(box[3]) >> 2; x++) {
			for (int z = (int) Math.floor(box[2]) >> 2; z <= (int) Math.floor(box[5]) >> 2; z++) {
				this.taken.computeIfAbsent(column(x, z), unused -> new ArrayList<>()).add(box);
			}
		}
	}

	/** Whether nothing takes any of this room yet. */
	boolean free(double[] box) {
		for (int x = (int) Math.floor(box[0]) >> 2; x <= (int) Math.floor(box[3]) >> 2; x++) {
			for (int z = (int) Math.floor(box[2]) >> 2; z <= (int) Math.floor(box[5]) >> 2; z++) {
				for (double[] other : this.taken.getOrDefault(column(x, z), List.of())) {
					if (box[0] < other[3] - 0.02 && box[3] > other[0] + 0.02 && box[1] < other[4] - 0.02 && box[4] > other[1] + 0.02 && box[2] < other[5] - 0.02 && box[5] > other[2] + 0.02) {
						this.why = java.util.Arrays.toString(other);
						return false;
					}
				}
			}
		}

		return true;
	}

	/** The highest solid cell of a column. */
	int top(int x, int z) {
		return this.tops.computeIfAbsent(column(x, z), unused -> this.c.top(x, z));
	}

	/** Whether the sky is over a cell. */
	boolean sky(int x, int y, int z) {
		return this.top(x, z) < y;
	}

	/** Whether the outside lies on that side of a wall: how many of the four cells before it see the sky. */
	int outside(int x, int y, int z, Direction out) {
		int open = 0;

		for (int i = 1; i <= 4; i++) {
			int px = x + out.getStepX() * i;
			int pz = z + out.getStepZ() * i;

			if (!this.c.open(px, y, pz) && !this.c.isAir(px, y, pz)) {
				break;
			}

			open += this.sky(px, y + 1, pz) ? 1 : 0;
		}

		return open;
	}

	/** Whether a cell lies in a room that has a name. */
	boolean room(int x, int y, int z) {
		return this.c.indoors(x + 0.5, y + 0.5, z + 0.5);
	}

	/** A cell before a wall in which something can hang: empty now and in all the story does with the place. */
	boolean empty(int x, int y, int z) {
		BlockState state = this.c.get(x, y, z);
		return (state.isAir() || OsmaraBlocks.anchor(state)) && this.c.inside(x, y, z) && !this.c.changes(x, y, z);
	}

	/** A cell into which something may reach a hand's breadth: it may hold a light or the edge of something else. */
	boolean edge(int x, int y, int z) {
		BlockState state = this.c.get(x, y, z);
		return (state.isAir() || OsmaraBlocks.anchor(state) || state.is(Blocks.LIGHT) || state.is(Blocks.BARRIER)) && this.c.inside(x, y, z) && !this.c.changes(x, y, z);
	}

	/** A wall one can screw something to: whole blocks of a building that stay. */
	boolean wall(int x, int y, int z) {
		BlockState state = this.c.get(x, y, z);
		return state.isSolidRender() && !(state.getBlock() instanceof DoorBlock) && !this.c.changes(x, y, z);
	}

	/** Whether somebody stands near a point, or is meant to one day. */
	boolean someone(double x, double y, double z, double near) {
		for (OsmaraMap.Mark mark : this.marks) {
			if (Math.abs(mark.y() - y) < 2.5 && Math.hypot(mark.x() - x, mark.z() - z) < near) {
				return true;
			}
		}

		return false;
	}

	/** How high one stands in a column under a cell: the top of what is there, steps and thin layers too; NaN when nothing is within six blocks. */
	double floor(double x, int from, double z) {
		int px = (int) Math.floor(x);
		int pz = (int) Math.floor(z);

		for (int y = from; y >= Math.max(1, from - 6); y--) {
			BlockState state = this.c.get(px, y, pz);

			if (state.isAir() || OsmaraBlocks.anchor(state) || state.is(Blocks.LIGHT) || state.is(Blocks.BARRIER)) {
				continue;
			}

			if (state.is(Blocks.SNOW)) {
				return y + (state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LAYERS) - 1) / 8.0;
			}

			VoxelShape shape = state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);

			if (!shape.isEmpty()) {
				double up = shape.max(Direction.Axis.Y, x - px, z - pz);
				return up == Double.NEGATIVE_INFINITY ? Double.NaN : y + up;
			}
		}

		return Double.NaN;
	}

	// --- Putting things ---------------------------------------------------------------------------------------------

	/** The enamel (0 to 5) most things of one house have. */
	int enamel(double x, double z) {
		return (int) (Noise.hash((int) Math.floor(x / 11.0), 3, (int) Math.floor(z / 11.0), this.seed + 7) * 6);
	}

	float chance(int x, int y, int z, int salt) {
		return Noise.hash(x, y, z, this.seed + salt);
	}

	private static double[] size(String id, int variant) {
		double[] box = SIZES.getOrDefault(id, new double[6]).clone();

		switch (id) {
			// (The pictures of light are not measured with the models, but nobody should stand in one.)
			case "holo_picture", "holo_pad" -> {
				double half = (variant & 7) == TechProps.ROUTES ? 1.25 : 0.95;
				return new double[] {-half, 0.0, -0.55, half, 2.45, 0.55};
			}
			case "holo_stand" -> {
				double half = (variant & 7) == TechProps.ROUTES ? 0.6 : 0.45;
				return new double[] {-half, 0.0, -0.3, half, 2.0, 0.3};
			}
			case "holo_sign" -> {
				double s = (variant >> 3 & 1) == 0 ? 0.5 : 0.75;
				return new double[] {-0.14, 0.0, -0.5, 0.14, 0.35 + s * 2.0, 0.15 + s * 1.8};
			}
			case "door_frame" -> {
				double half = (variant & 1) == 0 ? 0.74 : 1.24;
				double high = (variant >> 9 & 15) * 0.5 + ((variant >> 8 & 1) == 0 ? 0.3 : 0.0);
				// (A mat may lie before it.)
				return new double[] {-half, 0.12, -0.5, half, high, -0.26};
			}
			case "wall_plate" -> {
				int size = variant / 24 % 4;
				box[3] = (size & 1) == 0 ? 0.48 : 1.48;
				box[4] = (size & 2) == 0 ? 0.98 : 1.98;
			}
			case "wall_strip" -> {
				double l = (variant >> 3 & 1) == 0 ? 0.8 : 1.7;
				return (variant >> 2 & 1) == 0 ? new double[] {-0.06, 0.1, -0.5, 0.06, 0.1 + l, -0.43} : new double[] {0.4 - l, 0.44, -0.5, 0.4, 0.56, -0.43};
			}
			case "wall_sign" -> {
				double w = TechProps.WORDS.get(Math.min(TechProps.WORDS.size() - 1, variant >> 3)).length() * 0.26 * 0.75 / 2 + 0.17;
				box[0] = -w;
				box[3] = w;
			}
			case "ground_stripes", "ground_line", "ground_duct" -> {
				double half = (variant % 8 + 1) / 2.0;
				box[0] = -half;
				box[3] = half;
			}
			case "wall_number" -> {
				String n = Integer.toString(variant % 1000);
				double size = 0.9 + 0.5 * (variant / 10000 % 100);
				int signs = n.equals("910") || n.equals("911") ? 1 : n.length();
				// (It is only paint, but over other things it does not go.)
				return new double[] {-signs * size * 0.4, 0.0, -0.5, signs * size * 0.4, size, -0.44};
			}
			default -> {
			}
		}

		return box;
	}

	/** The variant of {@code wall_plate}. {@code kind}: 0 ribbed, 1 plain, 2 with a lid, 3 a patch; {@code wide}, {@code high}: 1 or 2 cells. */
	static int plate(int kind, int enamel, int wide, int high) {
		return kind + enamel * 4 + (wide - 1 | high - 1 << 1) * 24;
	}

	/** Puts a thing there if nothing is in its way; says whether it did. */
	boolean put(String id, double x, double y, double z, float yaw, int variant) {
		double[] box = bounds(size(id, variant), x, y, z, yaw);

		if (!this.free(box) || !this.c.prop(id, x, y, z, yaw, TechProps.ours(id) ? variant | this.off : variant)) {
			return false;
		}

		this.take(box);
		this.own.add(this.c.props().getLast());
		return true;
	}

	/**
	 * Hangs something on a wall: {@code x, y, z} the free cell before it, {@code out} the way it looks. All cells it lies on must be wall, all cells it reaches
	 * into empty.
	 */
	boolean hang(String id, int x, double y, int z, Direction out, double along, int variant) {
		double[] size = size(id, variant);
		Direction right = out.getCounterClockWise();
		double px = x + 0.5 + right.getStepX() * along;
		double pz = z + 0.5 + right.getStepZ() * along;

		for (int side = (int) Math.floor(along + 0.5 + size[0] + 0.03); side <= (int) Math.floor(along + 0.5 + size[3] - 0.03); side++) {
			for (int h = (int) Math.floor(y + Math.min(size[1], 0.0) + 0.03); h <= (int) Math.floor(y + size[4] - 0.03); h++) {
				int wx = x + right.getStepX() * side;
				int wz = z + right.getStepZ() * side;

				if (!this.empty(wx, h, wz) || !this.wall(wx - out.getStepX(), h, wz - out.getStepZ())) {
					this.why = "at " + wx + " " + h + " " + wz + " " + this.c.get(wx, h, wz) + " before " + this.c.get(wx - out.getStepX(), h, wz - out.getStepZ());
					return false;
				}
			}
		}

		return this.put(id, px, y, pz, Building.yaw(out), variant);
	}

	boolean hang(String id, int x, double y, int z, Direction out, int variant) {
		return this.hang(id, x, y, z, out, 0.0, variant);
	}

	/** The same for what somebody chose the place of: when there is no room it is a mistake, and it is said. */
	void wallThing(String id, int x, double y, int z, Direction out, double along, int variant) {
		if (!this.hang(id, x, y, z, out, along, variant)) {
			LOGGER.warn("No room for {} on the wall at {} {} {} ({}): {}", id, x, y, z, out, this.why);
		}
	}

	void wallThing(String id, int x, double y, int z, Direction out, int variant) {
		this.wallThing(id, x, y, z, out, 0.0, variant);
	}

	/** Whether a thing could stand there: level ground under all of it, empty cells, nobody's place. */
	private boolean stands(String id, double x, int from, double z, float yaw, int variant) {
		double y = this.floor(x, from, z);

		if (Double.isNaN(y) || y > from + 0.6) {
			this.why = "ground at " + y;
			return false;
		}

		double[] box = bounds(size(id, variant), x, y, z, yaw);

		if (!this.free(box)) {
			return false;
		}

		boolean flat = box[4] - box[1] < 0.1;

		for (int px = (int) Math.floor(box[0] + 0.05); px <= (int) Math.floor(box[3] - 0.05); px++) {
			for (int pz = (int) Math.floor(box[2] + 0.05); pz <= (int) Math.floor(box[5] - 0.05); pz++) {
				double low = this.floor(Math.clamp(x, px + 0.05, px + 0.95), (int) Math.floor(y), Math.clamp(z, pz + 0.05, pz + 0.95));

				if (!(Math.abs(low - y) < 0.01)) {
					this.why = "not level: " + y + ", at " + px + " " + pz + " " + low;
					return false;
				}

				for (int py = (int) Math.floor(y + 0.05); py <= (int) Math.floor(box[4] - 0.05); py++) {
					BlockState state = this.c.get(px, py, pz);

					if (!state.isAir() && !OsmaraBlocks.anchor(state) && !(flat && state.is(Blocks.BARRIER)) || this.c.changes(px, py, pz)) {
						this.why = "at " + px + " " + py + " " + pz + " " + state + (this.c.changes(px, py, pz) ? " (changes)" : "");
						return false;
					}
				}
			}
		}

		if (flat) {
			return true;
		}

		if (this.sliver(id, x, y, z, yaw, variant)) {
			this.why = "reaches a little into the next cell";
			return false;
		}

		for (OsmaraMap.Mark mark : this.marks) {
			if (Math.abs(mark.y() - y) < 1.5 && mark.x() > box[0] - 0.45 && mark.x() < box[3] + 0.45 && mark.z() > box[2] - 0.45 && mark.z() < box[5] + 0.45) {
				this.why = mark.name() + " stands there";
				return false;
			}
		}

		return true;
	}

	/** Whether what one bumps into reaches so little into a cell that whoever looks for a way takes it for free, and then sticks there. */
	private boolean sliver(String id, double x, double y, double z, float yaw, int variant) {
		PropType type = PropType.of(id);
		List<AABB> solid = type.solid(new OsmaraMap.Prop(type, x, y, z, yaw, variant, 0L, null));

		if (solid.isEmpty()) {
			return false;
		}

		AABB all = solid.stream().reduce(AABB::minmax).get();
		return little(1.0 - Mth.frac(all.minX)) || little(1.0 - Mth.frac(all.minZ)) || little(Mth.frac(all.maxX)) || little(Mth.frac(all.maxZ));
	}

	private static boolean little(double in) {
		return in > 0.001 && in < 0.17;
	}

	/**
	 * Something that stands on the ground near a point (at most {@code REACH} from it: where there is room), looking from {@code from} down for the ground. Says when
	 * there is no room.
	 */
	boolean stand(String id, double x, int from, double z, float yaw, int variant) {
		for (double far = 0.0; far <= REACH; far += 0.2) {
			int around = far == 0.0 ? 1 : 16;

			for (int i = 0; i < around; i++) {
				double px = x + Math.cos(Math.PI * i / 8) * far;
				double pz = z + Math.sin(Math.PI * i / 8) * far;

				if (this.stands(id, px, from, pz, yaw, variant)) {
					return this.put(id, px, this.floor(px, from, pz), pz, yaw, variant);
				}
			}
		}

		LOGGER.warn("No room for {} at {} {} {}: {}", id, x, from, z, this.why);
		return false;
	}

	/** Where the last thing stands. */
	Vec3 last() {
		OsmaraMap.Prop prop = this.own.getLast();
		return new Vec3(prop.x(), prop.y(), prop.z());
	}

	/** Something that belongs to a thing that stands there already (a picture over its projector). */
	void over(String id, double x, double y, double z, float yaw, int variant) {
		this.c.prop(id, x, y, z, yaw, variant);
		this.own.add(this.c.props().getLast());
	}

	/** Something that stands with its back to a wall: the free cell before the wall, the way it looks; it is moved along the wall to where there is room. */
	void against(String id, int x, int from, int z, Direction out, int variant) {
		double in = 0.5 + size(id, variant)[2] - 0.015;
		Direction right = out.getCounterClockWise();
		List<String> whys = new ArrayList<>();

		for (int i = 0; i <= 16; i++) {
			double along = (i % 2 == 0 ? 1 : -1) * ((i + 1) / 2) * 0.25;
			double px = x + 0.5 - out.getStepX() * in + right.getStepX() * along;
			double pz = z + 0.5 - out.getStepZ() * in + right.getStepZ() * along;

			if (this.stands(id, px, from, pz, Building.yaw(out), variant)) {
				this.put(id, px, this.floor(px, from, pz), pz, Building.yaw(out), variant);
				return;
			}

			whys.add(this.why);
		}

		LOGGER.warn("No room for {} against the wall at {} {} {} ({}): {}", id, x, from, z, out, whys.stream().distinct().toList());
	}

	/** A projector on the ground with its picture over it and the light it gives; the other pictures it can be {@link #turns turned} to. */
	void projector(double x, int from, double z, float yaw, int picture, int... others) {
		if (this.stand("holo_pad", x, from, z, yaw, picture)) {
			Vec3 at = this.last();
			this.glow(at.x, at.y + 1.2, at.z, 9);
			this.over("holo_picture", at.x, at.y, at.z, yaw, picture);
			this.turns(others);
		}
	}

	/** The overlay in which the n-th other picture (from 1) stands over the projector at that place of the map. */
	public static String turned(double x, double z, int n) {
		return TURNED + (int) Math.floor(x) + "." + (int) Math.floor(z) + "." + n;
	}

	/** Where on the map (without its height) the projector of such an overlay stands; null: it is another kind of overlay. */
	public static @Nullable BlockPos turnedAt(String overlay) {
		if (!overlay.startsWith(TURNED)) {
			return null;
		}

		String[] words = overlay.substring(TURNED.length()).split("\\.");
		return new BlockPos(Integer.parseInt(words[0]), 0, Integer.parseInt(words[1]));
	}

	/** Other pictures the projector put there last (or the stand with a picture) can be turned to, one after the other (see {@code voyage.Devices}). */
	void turns(int... others) {
		OsmaraMap.Prop base = this.own.getLast();

		for (int i = 0; i < others.length; i++) {
			int picture = others[i];
			this.c.overlay(turned(base.x(), base.z(), i + 1), () -> this.again(this.hangers(base.cell()), prop -> prop == base ? prop.variant() & ~7 | picture : prop.variant()));
		}
	}

	/** Everything that hangs on a cell (a projector and its picture share one). */
	private List<OsmaraMap.Prop> hangers(long cell) {
		return this.c.props().stream().filter(prop -> prop.cell() == cell).toList();
	}

	/** In an overlay: the things of one cell once more, with other numbers. */
	private void again(List<OsmaraMap.Prop> props, java.util.function.ToIntFunction<OsmaraMap.Prop> variant) {
		BlockPos cell = BlockPos.of(props.getFirst().cell());
		this.c.set(cell.getX(), cell.getY(), cell.getZ(), NOTHING);

		for (OsmaraMap.Prop prop : props) {
			this.c.prop(prop.type(), prop.x(), prop.y(), prop.z(), prop.yaw(), variant.applyAsInt(prop));
		}
	}

	/** A soft light round a picture of light or a sign, seen at night. */
	void glow(double x, double y, double z, int level) {
		BlockPos at = BlockPos.containing(x, y, z);

		if (this.c.isAir(at.getX(), at.getY(), at.getZ()) && this.empty(at.getX(), at.getY(), at.getZ())) {
			Building.light(this.c, x, y, z, level);
			this.glows.add(at);
		}
	}

	/**
	 * Tubes of light lying along a wall, one about every {@code every} blocks from (x0, z0) to (x1, z1) (the free cells before the wall), where the wall has room for
	 * one, each with the light it gives.
	 */
	void lights(int x0, int z0, int x1, int z1, double y, Direction out, int every, int colour) {
		int dx = Integer.signum(x1 - x0);
		int dz = Integer.signum(z1 - z0);
		int length = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0));

		for (int i = 0; i <= length; i++) {
			if (this.hang("wall_strip", x0 + dx * i, y, z0 + dz * i, out, colour | 4 | 8)) {
				// (Under what counts as a lamp against the fog.)
				this.glow(x0 + dx * i + 0.5 + out.getStepX(), y + 0.5, z0 + dz * i + 0.5 + out.getStepZ(), 10);
				i += every - 1;
			}
		}
	}

	/** What it has put there so far. */
	List<OsmaraMap.Prop> own() {
		return List.copyOf(this.own);
	}

	/**
	 * In one of the area's overlays the power is gone: everything of this kit in the open, whose lamps are seen, and the lit boards of the place stand there dark.
	 * Call it last.
	 */
	void dark(String overlay) {
		Map<Long, List<OsmaraMap.Prop>> cells = new java.util.LinkedHashMap<>();
		this.c.props().forEach(prop -> cells.computeIfAbsent(prop.cell(), unused -> new ArrayList<>()).add(prop));
		this.c.overlay(overlay, () -> {
			cells.values().stream().filter(this::shines).forEach(props -> this.again(props, prop -> prop.variant() | (SHINES.contains(prop.type().id) || BOARDS.contains(prop.type().id) ? TechProps.DARK : 0)));

			for (BlockPos at : this.glows) {
				if (this.c.get(at.getX(), at.getY(), at.getZ()).is(Blocks.LIGHT)) {
					this.c.set(at.getX(), at.getY(), at.getZ(), NOTHING);
				}
			}
		});
	}

	/** Whether a lamp of this kit is on that cell, in the open, and nothing of anybody else's. */
	private boolean shines(List<OsmaraMap.Prop> props) {
		OsmaraMap.Prop first = props.getFirst();

		if (props.size() == 1 && BOARDS.contains(first.type().id)) {
			BlockPos cell = BlockPos.of(first.cell());
			return !this.c.changes(cell.getX(), cell.getY(), cell.getZ()) && !this.c.indoors(first.x(), first.y() + 0.5, first.z());
		}

		return props.stream().allMatch(prop -> TechProps.ours(prop.type().id)) && props.stream().anyMatch(prop -> SHINES.contains(prop.type().id) && !this.c.indoors(prop.x(), prop.y() + 0.5, prop.z()));
	}

	/** What stood there before this kit came and shines by the same power. */
	private static final java.util.Set<String> BOARDS = java.util.Set.of("harbour_board", "holo_billboard", "fuel_pump");
	/** An empty cell no prop hangs on. */
	private static final BlockState NOTHING = Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL, 0);
	private static final java.util.Set<String> SHINES = java.util.Set.of("door_frame", "wall_screen", "wall_strip", "wall_sign", "holo_sign", "terminal", "condenser", "vending", "cooker", "scan_gate", "post_light", "guide_post", "holo_pad",
			"holo_stand", "holo_picture", "charger", "cell_rack");
}
