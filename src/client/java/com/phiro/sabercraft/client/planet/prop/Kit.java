package com.phiro.sabercraft.client.planet.prop;

import java.util.List;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import net.minecraft.util.Mth;

import com.phiro.sabercraft.client.interior.MeshBuilder;
import com.phiro.sabercraft.client.interior.MeshBuilder.Layer;
import com.phiro.sabercraft.client.interior.tiles.CommonTiles;
import com.phiro.sabercraft.client.planet.PropModels;
import com.phiro.sabercraft.planet.Noise;

/**
 * Phase 34: the workshop of the prop shapes: a {@link MeshBuilder} with a material in its hand and the
 * prop's number for its chances. On top of the plain shapes it knows boards whose grain follows them,
 * boxes with worn edges, turned things (pots, bottles, bells), ropes, cloth, stones, plants and
 * pictures laid onto a surface. Lengths are blocks; a texture covers {@link #scale} blocks.
 *
 * <pre>
 * Kit k = new Kit(b, variant);
 * k.mat(CommonTiles.BOARD_GREY).box(-0.5, 0, -0.2, 0.5, 0.06, 0.2);   // a board, the grain along it
 * k.mat(CommonTiles.PAINT, 0xFF3F7F78).bev(-0.4, 0, -0.4, 0.4, 0.8, 0.4, 0.04);
 * k.mat(CommonTiles.ROPE).rope(-1, 2, 0, 1, 2, 0, 0.4, 0.03);
 * </pre>
 */
final class Kit {
	static final int ALL = MeshBuilder.ALL;
	static final int EAST = MeshBuilder.EAST;
	static final int WEST = MeshBuilder.WEST;
	static final int UP = MeshBuilder.UP;
	static final int DOWN = MeshBuilder.DOWN;
	static final int SOUTH = MeshBuilder.SOUTH;
	static final int NORTH = MeshBuilder.NORTH;
	/** All but the lower side (which stands on something). */
	static final int STAND = ALL & ~DOWN;
	/** The four upright sides. */
	static final int SIDES = EAST | WEST | SOUTH | NORTH;

	final MeshBuilder b;
	/** The prop's variant: any number. */
	final int v;
	private int tile = CommonTiles.PAINT;
	private int colour = 0xFFFFFFFF;
	private float scale = 1.0F;
	/** Whether its lamps, screens and pictures of light are out. */
	boolean dark;
	/** Two-sided pieces lie over things: bent ones are split so that they stand out. */
	private boolean cloth;
	/** Counts the parts, so that each gets its own piece of the texture. */
	private int part;

	Kit(MeshBuilder b, int variant) {
		this.b = b;
		this.v = variant;
		b.layer(Layer.SOLID).worldLight().white().anim(0).twoSided(false).noLight();
	}

	/** Makes a model of a shape drawn with a kit. */
	static com.phiro.sabercraft.client.planet.PropModels.Model of(java.util.function.Consumer<Kit> shape) {
		return (b, variant) -> shape.accept(new Kit(b, variant));
	}

	// --- The harbour's colours -----------------------------------------------------------------------

	static final int TEAL = 0xFF5A9A92;
	static final int SEA = 0xFF6E9A7E;
	static final int RED = 0xFFB25440;
	static final int ORANGE = 0xFFCE7A42;
	static final int OCHRE = 0xFFD2A552;
	static final int SALT = 0xFFEDE7DA;
	static final int NAVY = 0xFF4C6076;
	static final int GREY = 0xFF9A9C98;
	static final int PLUM = 0xFF7E5A6C;
	static final int DARK = 0xFF55585A;
	/** The paints one meets most, for {@link #pick}. */
	static final int[] PAINTS = {TEAL, RED, OCHRE, SALT, NAVY, SEA, ORANGE, GREY};
	/** Cloth dyes, softer. */
	static final int[] CLOTHS = {0xFFD9CDB4, 0xFF7FA39B, 0xFFB9654A, 0xFFD8B061, 0xFF6F8296, 0xFF9C7088, 0xFF8FA06C, 0xFFE9E2D2};

	// --- Chance and colours --------------------------------------------------------------------------

	/** The i-th chance of this prop, 0..1, always the same one. */
	float r(int i) {
		return Noise.hash(this.v, i, 17, 611);
	}

	/** The i-th chance between two numbers. */
	float r(int i, double from, double to) {
		return (float) (from + (to - from) * this.r(i));
	}

	/** Which of n kinds this prop is. */
	int kind(int n) {
		return Math.floorMod(this.v, n);
	}

	int pick(int i, int... of) {
		return of[Math.min(of.length - 1, (int) (this.r(i) * of.length))];
	}

	/** One of the harbour's paints by the i-th chance. */
	static int pickOf(Kit k, int i) {
		return k.pick(i, PAINTS);
	}

	static int shade(int argb, double f) {
		return argb & 0xFF000000 | Math.clamp((int) ((argb >> 16 & 255) * f), 0, 255) << 16 | Math.clamp((int) ((argb >> 8 & 255) * f), 0, 255) << 8
				| Math.clamp((int) ((argb & 255) * f), 0, 255);
	}

	static int mix(int a, int b, double t) {
		int out = 0xFF000000;

		for (int s = 0; s <= 16; s += 8) {
			out |= (int) ((a >> s & 255) * (1.0 - t) + (b >> s & 255) * t) << s;
		}

		return out;
	}

	// --- The material ----------------------------------------------------------------------------------

	Kit mat(int tile) {
		return this.mat(tile, 0xFFFFFFFF);
	}

	/** The texture and the colour laid over it; it covers one block (see {@link #scale}). */
	Kit mat(int tile, int colour) {
		this.tile = tile;
		this.colour = colour | 0xFF000000;
		this.scale = 1.0F;
		this.b.fit(tile).colour(this.colour);
		return this;
	}

	/** How many blocks the texture covers from now on (until the next {@link #mat}). */
	Kit scale(double blocks) {
		this.scale = (float) blocks;
		return this;
	}

	/** Shines by itself from now on, until {@link #lit}. */
	Kit bright() {
		if (this.dark) {
			return this.mat(this.tile, shade(this.colour, 0.35));
		}

		this.b.layer(Layer.SOLID).fullBright();
		return this;
	}

	/** Lit by the world again, opaque. */
	Kit lit() {
		this.b.layer(Layer.SOLID).worldLight().twoSided(false);
		return this;
	}

	/** A see-through material, lit by the world ({@code alpha} 0..255), until {@link #lit}. */
	Kit glass(int tile, int rgb, int alpha) {
		this.mat(tile, rgb);
		this.b.layer(Layer.GLASS).worldLight().colourAlpha(rgb & 0xFFFFFF | alpha << 24);
		return this;
	}

	/** Light one sees through (holograms, a lamp's halo), until {@link #lit}. */
	Kit holo(int tile, int rgb, int alpha) {
		this.mat(tile, rgb);
		this.b.layer(Layer.GLOW).fullBright().colourAlpha(rgb & 0xFFFFFF | (this.dark ? 0 : alpha) << 24);
		return this;
	}

	Kit both(boolean twoSided) {
		this.b.twoSided(twoSided);
		this.cloth = twoSided;
		return this;
	}

	// --- Moving about --------------------------------------------------------------------------------

	Kit at(double x, double y, double z) {
		this.b.push().translate(x, y, z);
		return this;
	}

	/** Moved, then turned round the upright axis. */
	Kit at(double x, double y, double z, double yaw) {
		this.b.push().translate(x, y, z).rotateY((float) yaw);
		return this;
	}

	/** Moved, turned (yaw), tipped forward or back (pitch, about x) and to the side (roll, about z). */
	Kit at(double x, double y, double z, double yaw, double pitch, double roll) {
		this.b.push().translate(x, y, z).rotateY((float) yaw).rotateX((float) pitch).rotateZ((float) roll);
		return this;
	}

	Kit size(double s) {
		this.b.scale((float) s, (float) s, (float) s);
		return this;
	}

	Kit end() {
		this.b.pop();
		return this;
	}

	/** How far the ground lies over the prop's foot at a point beside it (0 where there is none within a step): what is strewn over uneven ground goes along with it. */
	double ground(double x, double z) {
		double up = PropModels.ground(x, z, 1.3);
		return Double.isNaN(up) ? 0.0 : up;
	}

	/** Whether there is ground within a step at a point beside the prop's foot (else what would lie there is better left out). */
	boolean grounded(double x, double z) {
		return !Double.isNaN(PropModels.ground(x, z, 1.3));
	}

	/** The ground where something r wide lies: as low as its lowest side, if that is not over an edge. */
	double low(double x, double z, double r) {
		double mid = this.ground(x, z);
		double low = mid;

		for (int i = 0; i < 4; i++) {
			double side = PropModels.ground(x + (i == 0 ? r : i == 1 ? -r : 0), z + (i == 2 ? r : i == 3 ? -r : 0), 1.3);

			if (side < low && side > mid - 0.4) {
				low = side;
			}
		}

		return low;
	}

	/**
	 * How far it is from a point of the prop to the next block in a direction (of length 1), at most {@code most}; 0: there is none so near (or the
	 * prop stands nowhere). What hangs is led up to what is over it that way, what is tied between two walls to the walls.
	 */
	double reach(double x, double y, double z, double dx, double dy, double dz, double most) {
		double far = PropModels.reach(x, y, z, dx, dy, dz, most);
		return Double.isNaN(far) ? 0.0 : far;
	}

	/** Whether there is a block in a direction, at most {@code most} from a point of the prop. */
	boolean reaches(double x, double y, double z, double dx, double dy, double dz, double most) {
		return !Double.isNaN(PropModels.reach(x, y, z, dx, dy, dz, most));
	}

	/** How far the ceiling is over the point (0, 1, 0) from which hung things hang, if it is higher than that. */
	double over(double x, double z) {
		double up = this.reach(x, 1.0, z, 0, 1, 0, 12.0);
		return up < 0.03 ? 0.0 : up;
	}

	static Vector3f p(double x, double y, double z) {
		return new Vector3f((float) x, (float) y, (float) z);
	}

	// --- Faces ----------------------------------------------------------------------------------------

	/** A rectangle of the material: its top left corner seen from the front, the edges right and down; {@code turned}: the grain runs down. */
	Kit face(Vector3f o, Vector3f du, Vector3f dv, boolean turned) {
		float size = this.scale <= 0.0F ? 1.0F : this.scale;
		float w = (turned ? dv : du).length() / size;
		float h = (turned ? du : dv).length() / size;

		if (w < 1.0E-4F || h < 1.0E-4F) {
			return this;
		}

		int nu = Math.max(1, Mth.ceil(w - 0.15F));
		int nv = Math.max(1, Mth.ceil(h - 0.15F));
		int salt = this.part++;
		float pu = Math.min(1.0F, w / nu);
		float pv = Math.min(1.0F, h / nv);
		float ou = nu > 1 ? 0.0F : Noise.hash(salt, this.v, 3, 77) * (1.0F - pu);
		float ov = nv > 1 ? 0.0F : Noise.hash(salt, this.v, 4, 77) * (1.0F - pv);

		for (int i = 0; i < nu; i++) {
			for (int j = 0; j < nv; j++) {
				float a0 = i / (float) nu;
				float a1 = (i + 1) / (float) nu;
				float b0 = j / (float) nv;
				float b1 = (j + 1) / (float) nv;

				if (turned) {
					// u runs down, v to the left.
					this.b.quad(on(o, du, dv, b0, a0), on(o, du, dv, b0, a1), on(o, du, dv, b1, a1), on(o, du, dv, b1, a0), ou, ov + pv, ou + pu, ov + pv,
							ou + pu, ov, ou, ov);
				} else {
					this.b.quad(on(o, du, dv, a0, b0), on(o, du, dv, a0, b1), on(o, du, dv, a1, b1), on(o, du, dv, a1, b0), ou, ov, ou, ov + pv, ou + pu,
							ov + pv, ou + pu, ov);
				}
			}
		}

		return this;
	}

	private static Vector3f on(Vector3f o, Vector3f du, Vector3f dv, float a, float b) {
		return new Vector3f(o.x + du.x * a + dv.x * b, o.y + du.y * a + dv.y * b, o.z + du.z * a + dv.z * b);
	}

	/** Any four corners (counter-clockwise from the front: top left, bottom left, bottom right, top right) with a part of the tile. */
	Kit quad(Vector3f a, Vector3f b, Vector3f c, Vector3f d, double u0, double v0, double u1, double v1) {
		this.b.quad(a, b, c, d, (float) u0, (float) v0, (float) u0, (float) v1, (float) u1, (float) v1, (float) u1, (float) v0);
		return this;
	}

	/** A box, the grain along its longest edge; each one takes another piece of the texture. */
	Kit box(double x0, double y0, double z0, double x1, double y1, double z1) {
		return this.box(x0, y0, z0, x1, y1, z1, ALL);
	}

	Kit box(double x0, double y0, double z0, double x1, double y1, double z1, int faces) {
		double w = x1 - x0;
		double h = y1 - y0;
		double d = z1 - z0;
		int grain = w >= h && w >= d ? 0 : h >= d ? 1 : 2;
		return this.box(x0, y0, z0, x1, y1, z1, faces, grain);
	}

	/** A box with the grain along x (0), y (1) or z (2). */
	Kit box(double x0, double y0, double z0, double x1, double y1, double z1, int faces, int grain) {
		float w = (float) (x1 - x0);
		float h = (float) (y1 - y0);
		float d = (float) (z1 - z0);

		if ((faces & UP) != 0) {
			this.face(p(x0, y1, z0), p(w, 0, 0), p(0, 0, d), grain == 2);
		}

		if ((faces & DOWN) != 0) {
			this.face(p(x0, y0, z1), p(w, 0, 0), p(0, 0, -d), grain == 2);
		}

		if ((faces & NORTH) != 0) {
			this.face(p(x1, y1, z0), p(-w, 0, 0), p(0, -h, 0), grain == 1);
		}

		if ((faces & SOUTH) != 0) {
			this.face(p(x0, y1, z1), p(w, 0, 0), p(0, -h, 0), grain == 1);
		}

		if ((faces & WEST) != 0) {
			this.face(p(x0, y1, z0), p(0, 0, d), p(0, -h, 0), grain == 1);
		}

		if ((faces & EAST) != 0) {
			this.face(p(x1, y1, z1), p(0, 0, -d), p(0, -h, 0), grain == 1);
		}

		return this;
	}

	/** One of many like boards: a box of a slightly other tone than its neighbours. */
	Kit board(double x0, double y0, double z0, double x1, double y1, double z1) {
		int was = this.colour;
		this.b.colour(shade(was, 0.86 + 0.26 * Noise.hash(this.part, this.v, 9, 31)));
		this.box(x0, y0, z0, x1, y1, z1);
		this.b.colour(was);
		return this;
	}

	/** A box with cut edges that shine where they are worn; {@code bevel} deep. */
	Kit bev(double x0, double y0, double z0, double x1, double y1, double z1, double bevel) {
		return this.bev(x0, y0, z0, x1, y1, z1, bevel, STAND);
	}

	Kit bev(double x0, double y0, double z0, double x1, double y1, double z1, double e, int faces) {
		int was = this.colour;
		boolean down = (faces & DOWN) != 0;
		boolean up = (faces & UP) != 0;
		double yb = down ? y0 + e : y0;
		double yt = up ? y1 - e : y1;

		if (up) {
			this.face(p(x0 + e, y1, z0 + e), p(x1 - x0 - 2 * e, 0, 0), p(0, 0, z1 - z0 - 2 * e), false);
		}

		if (down) {
			this.face(p(x0 + e, y0, z1 - e), p(x1 - x0 - 2 * e, 0, 0), p(0, 0, -(z1 - z0 - 2 * e)), false);
		}

		if ((faces & NORTH) != 0) {
			this.face(p(x1 - e, yt, z0), p(-(x1 - x0 - 2 * e), 0, 0), p(0, yb - yt, 0), false);
		}

		if ((faces & SOUTH) != 0) {
			this.face(p(x0 + e, yt, z1), p(x1 - x0 - 2 * e, 0, 0), p(0, yb - yt, 0), false);
		}

		if ((faces & WEST) != 0) {
			this.face(p(x0, yt, z0 + e), p(0, 0, z1 - z0 - 2 * e), p(0, yb - yt, 0), false);
		}

		if ((faces & EAST) != 0) {
			this.face(p(x1, yt, z1 - e), p(0, 0, -(z1 - z0 - 2 * e)), p(0, yb - yt, 0), false);
		}

		this.b.colour(shade(was, 1.22));
		double[][] c = {{x0, z0, 1, 1}, {x1, z0, -1, 1}, {x1, z1, -1, -1}, {x0, z1, 1, -1}};

		for (int i = 0; i < 4; i++) {
			double[] a = c[i];
			double[] n = c[(i + 1) % 4];
			// The upright edge of this corner.
			boolean two = i == 0 ? has(faces, WEST | NORTH) : i == 1 ? has(faces, NORTH | EAST) : i == 2 ? has(faces, EAST | SOUTH) : has(faces, SOUTH | WEST);
			Vector3f ax = p(a[0] + a[2] * e, 0, a[1]);
			Vector3f az = p(a[0], 0, a[1] + a[3] * e);
			Vector3f first = i % 2 == 0 ? ax : az;
			Vector3f second = i % 2 == 0 ? az : ax;

			if (two) {
				this.quad(p(first.x, yt, first.z), p(first.x, yb, first.z), p(second.x, yb, second.z), p(second.x, yt, second.z), 0.02, 0.0, 0.08,
						Math.min(1.0, (yt - yb) / this.scale));
			}

			// The edge from this corner to the next, above and below.
			int side = i == 0 ? NORTH : i == 1 ? EAST : i == 2 ? SOUTH : WEST;

			if ((faces & side) == 0) {
				continue;
			}

			Vector3f from = i % 2 == 0 ? p(a[0] + a[2] * e, 0, a[1]) : p(a[0], 0, a[1] + a[3] * e);
			Vector3f to = i % 2 == 0 ? p(n[0] + n[2] * e, 0, n[1]) : p(n[0], 0, n[1] + n[3] * e);
			double ix = i == 1 ? -e : i == 3 ? e : 0;
			double iz = i == 0 ? e : i == 2 ? -e : 0;
			double len = Math.min(1.0, from.distance(to) / this.scale);

			if (up) {
				this.quad(p(to.x + ix, y1, to.z + iz), p(to.x, yt, to.z), p(from.x, yt, from.z), p(from.x + ix, y1, from.z + iz), 0.0, 0.03, len, 0.09);
			}

			if (down) {
				this.quad(p(to.x, yb, to.z), p(to.x + ix, y0, to.z + iz), p(from.x + ix, y0, from.z + iz), p(from.x, yb, from.z), 0.0, 0.9, len, 0.96);
			}
		}

		for (int i = 0; i < 4; i++) {
			double[] a = c[i];
			boolean two = i == 0 ? has(faces, WEST | NORTH) : i == 1 ? has(faces, NORTH | EAST) : i == 2 ? has(faces, EAST | SOUTH) : has(faces, SOUTH | WEST);

			if (!two) {
				continue;
			}

			Vector3f ax = p(a[0] + a[2] * e, yt, a[1]);
			Vector3f az = p(a[0], yt, a[1] + a[3] * e);
			Vector3f top = p(a[0] + a[2] * e, y1, a[1] + a[3] * e);

			if (up) {
				if (i % 2 == 0) {
					this.quad(top, ax, az, az, 0.0, 0.0, 0.06, 0.06);
				} else {
					this.quad(top, az, ax, ax, 0.0, 0.0, 0.06, 0.06);
				}
			}

			if (down) {
				ax.y = az.y = (float) yb;
				top.y = (float) y0;

				if (i % 2 == 0) {
					this.quad(top, az, ax, ax, 0.0, 0.0, 0.06, 0.06);
				} else {
					this.quad(top, ax, az, az, 0.0, 0.0, 0.06, 0.06);
				}
			}
		}

		this.b.colour(was);
		return this;
	}

	private static boolean has(int faces, int both) {
		return (faces & both) == both;
	}

	/** A squared beam from one point to another, w wide (across, level) and h high, the grain along it. */
	Kit beam(double ax, double ay, double az, double bx, double by, double bz, double w, double h) {
		Vector3f dir = p(bx - ax, by - ay, bz - az);
		float length = dir.length();

		if (length < 1.0E-4F) {
			return this;
		}

		dir.div(length);
		Vector3f side = Math.abs(dir.y) > 0.999F ? p(0, 0, 1) : p(0, 1, 0).cross(dir).normalize();
		Vector3f up = new Vector3f(dir).cross(side).normalize();
		this.b.push().translate(ax, ay, az).basis(side, up, dir);
		this.box(-w / 2, -h / 2, 0, w / 2, h / 2, length, ALL, 2);
		this.b.pop();
		return this;
	}

	// --- Round things ----------------------------------------------------------------------------------

	/** A round post or bar from one point to another, tapering; with its ends. */
	Kit bar(double ax, double ay, double az, double bx, double by, double bz, double r0, double r1, int segments) {
		Vector3f dir = p(bx - ax, by - ay, bz - az);
		float length = dir.length();

		if (length < 1.0E-4F) {
			return this;
		}

		dir.div(length);
		Vector3f side = Math.abs(dir.y) > 0.99F ? p(1, 0, 0) : p(0, 1, 0).cross(dir).normalize();
		Vector3f back = new Vector3f(side).cross(dir).normalize();
		this.b.push().translate(ax, ay, az).basis(side, dir, back);

		if (r0 >= 0.055 && !(dir.y > 0.9F && ay < 0.02)) {
			// A thick one shows its near end too (not where it stands on the ground).
			this.turned(segments, 0.0, 0, 0, 0, r0, 0, r0, length, r1, length, 0, length);
		} else {
			this.turned(segments, 0.0, 0, r0, 0, r0, length, r1, length, 0, length);
		}

		this.b.pop();
		return this;
	}

	/** An upright post. */
	Kit post(double x, double z, double y0, double y1, double r0, double r1, int segments) {
		return this.bar(x, y0, z, x, y1, z, r0, r1, segments);
	}

	/**
	 * Something turned on a lathe about the upright axis: pairs of radius and height from the lowest
	 * (or innermost) point on, the outside on the outer side as one goes up. The texture's u runs round it, v down.
	 */
	Kit lathe(int segments, double... rh) {
		return this.turned(segments, 0.0, 1, rh);
	}

	/** The same about an axis through x, z; the heights count from y. */
	Kit latheAt(double x, double y, double z, int segments, double... rh) {
		return this.at(x, y, z).lathe(segments, rh).end();
	}

	/** The same, only a part of the way round: {@code from} and {@code to} in degrees (0: east, 90: south). */
	Kit latheArc(int segments, double from, double to, double... rh) {
		return this.spin(segments, Math.toRadians(from), Math.toRadians(to), 1, rh);
	}

	/** The same with the grain along the profile (barrel staves, wooden posts). */
	Kit staves(int segments, double... rh) {
		return this.turned(segments, 0.0, 0, rh);
	}

	private Kit turned(int segments, double start, int round, double... rh) {
		return this.spin(segments, start, start + Math.PI * 2.0, round, rh);
	}

	/** round 1: u goes round; 0: u goes along the profile. */
	private Kit spin(int segments, double from, double to, int round, double... rh) {
		int n = rh.length / 2;
		float most = 0.0F;
		float total = 0.0F;

		for (int i = 0; i < n; i++) {
			most = Math.max(most, (float) rh[i * 2]);
			total += i == 0 ? 0.0F : (float) Math.hypot(rh[i * 2] - rh[i * 2 - 2], rh[i * 2 + 1] - rh[i * 2 - 1]);
		}

		float girth = (float) Math.max(0.05, most * (to - from) / this.scale);
		// The tile goes a whole number of times round, or only a part of it does once.
		int repeats = Math.max(1, Math.round(girth));
		float share = Math.min(1.0F, girth / repeats);
		int per = Math.max(1, segments / repeats);
		float down = Math.max(1.0F, total / this.scale);
		float offset = Noise.hash(this.part++, this.v, 8, 91);
		float ou = offset * (1.0F - share);
		float sofar = 0.0F;

		for (int i = 0; i + 1 < n; i++) {
			float r0 = (float) rh[i * 2];
			float y0 = (float) rh[i * 2 + 1];
			float r1 = (float) rh[i * 2 + 2];
			float y1 = (float) rh[i * 2 + 3];
			float length = (float) Math.hypot(r1 - r0, y1 - y0);

			if (length < 1.0E-5F) {
				continue;
			}

			float v0 = 1.0F - sofar / this.scale / down;
			sofar += length;
			float v1 = 1.0F - sofar / this.scale / down;

			for (int s = 0; s < segments; s++) {
				double a0 = from + (to - from) * s / segments;
				double a1 = from + (to - from) * (s + 1) / segments;
				float c0 = (float) Math.cos(a0);
				float s0 = (float) Math.sin(a0);
				float c1 = (float) Math.cos(a1);
				float s1 = (float) Math.sin(a1);
				float u0 = ou + share * (s % per) / per;
				float u1 = u0 + share / per;
				Vector3f lt = p(c1 * r1, y1, s1 * r1);
				Vector3f lb = p(c1 * r0, y0, s1 * r0);
				Vector3f rb = p(c0 * r0, y0, s0 * r0);
				Vector3f rt = p(c0 * r1, y1, s0 * r1);

				if (round == 1) {
					this.b.quad(lt, lb, rb, rt, u0, v1, u0, v0, u1, v0, u1, v1);
				} else {
					this.b.quad(lt, lb, rb, rt, v1, u0, v0, u0, v0, u1, v1, u1);
				}
			}
		}

		return this;
	}

	/** A flat round plate facing up (or down), the tile laid over it once. */
	Kit disc(double x, double y, double z, double radius, int segments, boolean up) {
		Vector3f mid = p(x, y, z);

		for (int i = 0; i < segments; i += 2) {
			double a0 = Math.PI * 2 * i / segments;
			double a1 = Math.PI * 2 * (i + 1) / segments;
			double a2 = Math.PI * 2 * (i + 2) / segments;
			Vector3f p0 = p(x + Math.cos(a0) * radius, y, z + Math.sin(a0) * radius);
			Vector3f p1 = p(x + Math.cos(a1) * radius, y, z + Math.sin(a1) * radius);
			Vector3f p2 = p(x + Math.cos(a2) * radius, y, z + Math.sin(a2) * radius);
			float[] uv = {0.5F, 0.5F, uv(Math.cos(a0)), uv(Math.sin(a0)), uv(Math.cos(a1)), uv(Math.sin(a1)), uv(Math.cos(a2)), uv(Math.sin(a2))};

			if (up) {
				this.b.quad(mid, p2, p1, p0, uv[0], uv[1], uv[6], uv[7], uv[4], uv[5], uv[2], uv[3]);
			} else {
				this.b.quad(mid, p0, p1, p2, uv);
			}
		}

		return this;
	}

	private static float uv(double c) {
		return (float) (0.5 + 0.5 * c);
	}

	/** A round line through points (x, y, z, ...): rope, cable, pipe, hoop when closed. The texture runs along it. */
	Kit tube(double radius, int segments, boolean closed, double... xyz) {
		int n = xyz.length / 3;
		Vector3f[] at = new Vector3f[n];

		for (int i = 0; i < n; i++) {
			at[i] = p(xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]);
		}

		return this.tube(radius, segments, closed, at);
	}

	/** A soft line through points: ropes, hoses and cables that lie or hang loosely; two pieces between each pair of points. */
	Kit soft(double radius, int segments, double... xyz) {
		int n = xyz.length / 3;
		Vector3f[] at = new Vector3f[(n - 1) * 2 + 1];

		for (int i = 0; i < n; i++) {
			at[i * 2] = p(xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]);
		}

		for (int i = 0; i + 1 < n; i++) {
			Vector3f a = at[Math.max(0, i - 1) * 2];
			Vector3f b = at[i * 2];
			Vector3f c = at[i * 2 + 2];
			Vector3f d = at[Math.min(n - 1, i + 2) * 2];
			at[i * 2 + 1] = new Vector3f(b).add(c).mul(0.5625F).sub(new Vector3f(a).add(d).mul(0.0625F));
		}

		return this.tube(radius, segments, false, at);
	}

	Kit tube(double radius, int segments, boolean closed, Vector3f[] at) {
		int n = at.length;
		Vector3f[][] rings = new Vector3f[n][segments];
		Vector3f side = null;
		Vector3f across = null;

		for (int i = 0; i < n; i++) {
			Vector3f before = at[closed ? Math.floorMod(i - 1, n) : Math.max(0, i - 1)];
			Vector3f after = at[closed ? (i + 1) % n : Math.min(n - 1, i + 1)];
			Vector3f dir = new Vector3f(after).sub(before).normalize();

			if (side == null) {
				side = Math.abs(dir.y) > 0.9F ? p(1, 0, 0) : p(0, 1, 0);
			}

			// The ring's own up, carried along so that the tube does not twist.
			Vector3f flat = new Vector3f(side).sub(new Vector3f(dir).mul(side.dot(dir)));
			side = flat.lengthSquared() < 0.05F && across != null ? new Vector3f(across).cross(dir).normalize() : flat.normalize();
			Vector3f other = new Vector3f(dir).cross(side);
			across = other;
			// Wider in a bend, so that it does not thin out there.
			Vector3f in = new Vector3f(at[i]).sub(before);
			float wide = 1.0F;

			if (in.lengthSquared() > 1.0E-8F) {
				wide = 1.0F / Math.max(0.6F, in.normalize().dot(dir));
			}

			for (int s = 0; s < segments; s++) {
				double a = Math.PI * 2 * s / segments;
				rings[i][s] = new Vector3f(at[i]).add(new Vector3f(side).mul((float) (Math.cos(a) * radius * wide)))
						.add(new Vector3f(other).mul((float) (Math.sin(a) * radius * wide)));
			}
		}

		float run = Noise.hash(this.part++, this.v, 5, 13);
		float girth = Math.min(1.0F, (float) (Math.PI * 2 * radius / this.scale));

		for (int i = 0; i < (closed ? n : n - 1); i++) {
			int j = (i + 1) % n;
			float length = Math.min(1.0F, at[i].distance(at[j]) / this.scale);
			float u0 = run % 1.0F;

			if (u0 + length > 1.0F) {
				u0 = Math.max(0.0F, 1.0F - length);
			}

			run = u0 + length > 0.995F ? 0.0F : u0 + length;

			for (int s = 0; s < segments; s++) {
				int t = (s + 1) % segments;
				float v0 = girth * s / segments;
				float v1 = girth * (s + 1) / segments;
				this.b.quad(rings[j][s], rings[i][s], rings[i][t], rings[j][t], u0 + length, v0, u0, v0, u0, v1, u0 + length, v1);
			}
		}

		if (!closed) {
			this.cap(rings[0], true);
			this.cap(rings[n - 1], false);
		}

		return this;
	}

	private void cap(Vector3f[] ring, boolean start) {
		for (int s = 1; s + 1 < ring.length; s += 2) {
			int t = Math.min(s + 2, ring.length - 1);

			if (start) {
				this.b.quad(ring[0], ring[t], ring[s + 1], ring[s], 0, 0, 0, 0.1F, 0.1F, 0.1F, 0.1F, 0);
			} else {
				this.b.quad(ring[0], ring[s], ring[s + 1], ring[t], 0, 0, 0, 0.1F, 0.1F, 0.1F, 0.1F, 0);
			}
		}
	}

	/** A rope or cable between two points, sagging in the middle. */
	Kit rope(double ax, double ay, double az, double bx, double by, double bz, double sag, double radius) {
		int steps = Math.max(2, Math.min(10, (int) Math.ceil(Math.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay) + (bz - az) * (bz - az)) * 1.6 + sag * 3)));
		return this.rope(ax, ay, az, bx, by, bz, sag, radius, steps);
	}

	Kit rope(double ax, double ay, double az, double bx, double by, double bz, double sag, double radius, int steps) {
		Vector3f[] at = new Vector3f[steps + 1];

		for (int i = 0; i <= steps; i++) {
			double t = i / (double) steps;
			at[i] = p(ax + (bx - ax) * t, ay + (by - ay) * t - sag * 4 * t * (1 - t), az + (bz - az) * t);
		}

		return this.tube(radius, 4, false, at);
	}

	/** A ring of a round rod lying flat (axis 1), facing east (0) or south (2). */
	Kit hoop(double x, double y, double z, double ring, double rod, int steps, int segments, int axis) {
		Vector3f[] at = new Vector3f[steps];

		for (int i = 0; i < steps; i++) {
			double a = Math.PI * 2 * i / steps;
			double c = Math.cos(a) * ring;
			double s = Math.sin(a) * ring;
			at[i] = axis == 1 ? p(x + c, y, z + s) : axis == 0 ? p(x, y + s, z + c) : p(x + c, y + s, z);
		}

		return this.tube(rod, segments, true, at);
	}

	/** Bolt heads in a row from one point to another. */
	Kit bolts(double ax, double ay, double az, double bx, double by, double bz, int count, double size) {
		double e = size / 2;

		for (int i = 0; i < count; i++) {
			double t = count == 1 ? 0.5 : i / (double) (count - 1);
			double x = ax + (bx - ax) * t;
			double y = ay + (by - ay) * t;
			double z = az + (bz - az) * t;
			this.box(x - e, y - e, z - e, x + e, y + e, z + e);
		}

		return this;
	}

	/** A bow of a round rod in the plane through its two ends and {@code up}; for handles and brackets. */
	Kit bow(double ax, double ay, double az, double bx, double by, double bz, double hx, double hy, double hz, double rod, int steps, int segments) {
		Vector3f[] at = new Vector3f[steps + 1];

		for (int i = 0; i <= steps; i++) {
			double t = i / (double) steps;
			double c = 0.5 - 0.5 * Math.cos(Math.PI * t);
			double s = Math.sin(Math.PI * t);
			at[i] = p(ax + (bx - ax) * c + hx * s, ay + (by - ay) * c + hy * s, az + (bz - az) * c + hz * s);
		}

		return this.tube(rod, segments, false, at);
	}

	/** A ball, or a part of one between two latitudes. */
	Kit ball(double x, double y, double z, double rx, double ry, double rz, int segments, int rings, double fromLat, double toLat) {
		double[] rh = new double[(rings + 1) * 2];

		for (int i = 0; i <= rings; i++) {
			double lat = Math.toRadians(fromLat + (toLat - fromLat) * i / rings);
			rh[i * 2] = Math.max(0.0, Math.cos(lat));
			rh[i * 2 + 1] = Math.sin(lat);
		}

		this.b.push().translate(x, y, z).scale((float) rx, (float) ry, (float) rz);
		this.lathe(segments, rh);
		this.b.pop();
		return this;
	}

	Kit ball(double x, double y, double z, double r, int segments, int rings) {
		return this.ball(x, y, z, r, r, r, segments, rings, -90, 90);
	}

	// --- Soft and rough things -----------------------------------------------------------------------

	/** Where a point of a surface lies; a and b go from 0 to 1. */
	@FunctionalInterface
	interface Surface {
		Vector3f at(float a, float b);
	}

	/** A surface of na x nb pieces; a runs to the right and b down as seen from its front. The tile covers {@code scale} blocks, or all of it once with scale 0. */
	Kit surface(int na, int nb, Surface f) {
		return this.surface(na, nb, f, null);
	}

	/** Which pieces of a surface are missing. */
	@FunctionalInterface
	interface Hole {
		boolean at(int i, int j);
	}

	Kit surface(int na, int nb, Surface f, @Nullable Hole hole) {
		Vector3f[][] at = new Vector3f[na + 1][nb + 1];

		for (int i = 0; i <= na; i++) {
			for (int j = 0; j <= nb; j++) {
				at[i][j] = f.at(i / (float) na, j / (float) nb);
			}
		}

		float w = 0.0F;
		float h = 0.0F;

		for (int i = 0; i < na; i++) {
			w += at[i][nb / 2].distance(at[i + 1][nb / 2]);
		}

		for (int j = 0; j < nb; j++) {
			h += at[na / 2][j].distance(at[na / 2][j + 1]);
		}

		boolean once = this.scale <= 0.0F;
		int ru = once ? 1 : Math.max(1, Math.round(w / this.scale));
		int rv = once ? 1 : Math.max(1, Math.round(h / this.scale));
		float su = once ? 1.0F : Math.min(1.0F, w / this.scale / ru);
		float sv = once ? 1.0F : Math.min(1.0F, h / this.scale / rv);
		int pu = Math.max(1, na / ru);
		int pv = Math.max(1, nb / rv);

		for (int i = 0; i < na; i++) {
			for (int j = 0; j < nb; j++) {
				if (hole != null && hole.at(i, j)) {
					continue;
				}

				float u0 = su * (i % pu) / pu;
				float v0 = sv * (j % pv) / pv;
				float u1 = u0 + su / pu;
				float v1 = v0 + sv / pv;
				Vector3f p = at[i][j];
				Vector3f q = at[i][j + 1];
				Vector3f r = at[i + 1][j + 1];
				Vector3f t = at[i + 1][j];

				if (this.cloth && foldsIn(p, q, r, t)) {
					this.b.quad(q, r, t, p, u0, v1, u1, v1, u1, v0, u0, v0);
				} else {
					this.quad(p, q, r, t, u0, v0, u1, v1);
				}
			}
		}

		return this;
	}

	/** If a bent four-cornered piece, split from its first to its third corner, sinks in where the other split would stand out: a cloth would cut off the corner that it lies on. */
	private static boolean foldsIn(Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
		Vector3f n = new Vector3f(c).sub(a).cross(new Vector3f(d).sub(b));
		return new Vector3f(a).add(c).sub(b).sub(d).dot(n) < 0.0F;
	}

	/** A part of a tile (u0, v0 to u1, v1) laid once over a surface: pictures on curved things. */
	Kit surface(int na, int nb, Surface f, @Nullable Hole hole, double u0, double v0, double u1, double v1) {
		for (int i = 0; i < na; i++) {
			for (int j = 0; j < nb; j++) {
				if (hole != null && hole.at(i, j)) {
					continue;
				}

				float a = i / (float) na;
				float b = j / (float) nb;
				float c = (i + 1) / (float) na;
				float d = (j + 1) / (float) nb;
				this.quad(f.at(a, b), f.at(a, d), f.at(c, d), f.at(c, b), u0 + (u1 - u0) * a, v0 + (v1 - v0) * b, u0 + (u1 - u0) * c, v0 + (v1 - v0) * d);
			}
		}

		return this;
	}

	/** Where a cloth's thread at a (0..1) lies across something w wide: {@code edge} of the way hangs over on each side, so that the folds meet the edges exactly. */
	static double overEdge(double a, double edge, double w, double hang) {
		if (a < edge - 1.0E-4) {
			return -w / 2 - hang * (1 - a / edge);
		}

		if (a > 1 - edge + 1.0E-4) {
			return w / 2 + hang * (1 - (1 - a) / edge);
		}

		// Exactly at the edge, or the last bit of a number would count as hanging over.
		return a < edge + 1.0E-4 ? -w / 2 : a > 1 - edge - 1.0E-4 ? w / 2 : w * ((a - edge) / (1 - edge * 2) - 0.5);
	}

	/** A stone: a ball knocked out of shape; its foot flat on y = 0 when {@code flat}. */
	Kit rock(double x, double y, double z, double rx, double ry, double rz, int seed, boolean flat) {
		int na = rx + rz > 1.2 ? 9 : 7;
		int nb = ry > 0.7 ? 5 : 4;
		return this.surface(na, nb, (a, b) -> {
			int i = Math.round(a * na) % na;
			int j = Math.round(b * nb);
			double lon = -Math.PI * 2 * i / na + seed;
			double lat = Math.PI * (0.5 - b * (flat ? 0.62 : 1.0));
			double k = j == 0 || j == nb && !flat ? 0.92 : 0.78 + 0.22 * Noise.hash(i, 9, seed, 57) + 0.2 * Noise.hash(i, j, seed, 57);
			double up = Math.sin(lat) * ry * (j == 0 ? 0.9 : k);
			double out = Math.cos(lat) * k;
			return p(x + Math.cos(lon) * out * rx, flat ? y + Math.max(0.0, up + ry * 0.36) * (j == nb ? 0 : 1) : y + up, z + Math.sin(lon) * out * rz);
		});
	}

	/** A heap: a low hill with a rough skin, {@code h} high in the middle. */
	Kit heap(double x, double y, double z, double rx, double h, double rz, int seed, double wild) {
		return this.surface(10, 4, (a, b) -> {
			int i = Math.round(a * 10) % 10;
			int j = Math.round(b * 4);
			double lon = -Math.PI * 2 * i / 10;
			// (Mostly the same on a whole slope, so that no ring reaches over the next one.)
			double k = j == 0 ? 1.0 : 1.0 + ((Noise.hash(i, 9, seed, 58) - 0.5) * 0.8 + (Noise.hash(i, j, seed, 58) - 0.5) * 0.3) * wild;
			double up = Math.cos(b * Math.PI / 2);
			return p(x + Math.cos(lon) * rx * b * k, y + (j == 4 ? 0.0 : h * up * k), z + Math.sin(lon) * rz * b * k);
		});
	}

	/** Pictures of a plant crossed on a spot: {@code n} upright planes, w wide and h high, seen from both sides. */
	Kit cross(int tile, int colour, double x, double y, double z, double w, double h, int n, double yaw) {
		this.mat(tile, colour);
		this.b.twoSided(true);

		for (int i = 0; i < n; i++) {
			double a = Math.toRadians(yaw) + Math.PI * i / n;
			double cx = Math.cos(a) * w / 2;
			double cz = Math.sin(a) * w / 2;
			double lean = (Noise.hash(i, this.v, this.part, 71) - 0.5) * 0.3 * h;
			double lx = -Math.sin(a) * lean;
			double lz = Math.cos(a) * lean;
			this.quad(p(x - cx + lx, y + h, z - cz + lz), p(x - cx, y, z - cz), p(x + cx, y, z + cz), p(x + cx + lx, y + h, z + cz + lz), 0, 0, 1, 1);
		}

		this.part++;
		this.b.twoSided(false);
		return this;
	}

	// --- Laid on ---------------------------------------------------------------------------------------

	/** A part of a tile (0..1) laid once on an upright face looking south at z, from x0, y0 (low) to x1, y1. */
	Kit onSouth(double x0, double y0, double x1, double y1, double z, double u0, double v0, double u1, double v1) {
		return this.quad(p(x0, y1, z), p(x0, y0, z), p(x1, y0, z), p(x1, y1, z), u0, v0, u1, v1);
	}

	/** The same looking north. */
	Kit onNorth(double x0, double y0, double x1, double y1, double z, double u0, double v0, double u1, double v1) {
		return this.quad(p(x1, y1, z), p(x1, y0, z), p(x0, y0, z), p(x0, y1, z), u0, v0, u1, v1);
	}

	Kit onEast(double z0, double y0, double z1, double y1, double x, double u0, double v0, double u1, double v1) {
		return this.quad(p(x, y1, z1), p(x, y0, z1), p(x, y0, z0), p(x, y1, z0), u0, v0, u1, v1);
	}

	Kit onWest(double z0, double y0, double z1, double y1, double x, double u0, double v0, double u1, double v1) {
		return this.quad(p(x, y1, z0), p(x, y0, z0), p(x, y0, z1), p(x, y1, z1), u0, v0, u1, v1);
	}

	/** The same lying flat, looking up; the picture's upper edge to the north. */
	Kit onTop(double x0, double z0, double x1, double z1, double y, double u0, double v0, double u1, double v1) {
		return this.quad(p(x0, y, z0), p(x0, y, z1), p(x1, y, z1), p(x1, y, z0), u0, v0, u1, v1);
	}

	/** One picture of a tile that holds 2 x 2 (index 0..3), on a face looking south. */
	Kit quarter(int index, double x0, double y0, double x1, double y1, double z) {
		double u = (index & 1) * 0.5;
		double w = (index >> 1 & 1) * 0.5;
		return this.onSouth(x0, y0, x1, y1, z, u, w, u + 0.5, w + 0.5);
	}

	/** One of the sixteen painted signs (fish anchor mug gear, bread drop needle coin, bed lantern bell shell, knife boat hand lute). */
	Kit sign(int index, int colour, double x, double y, double z, double size) {
		int[] tiles = {CommonTiles.SIGNS_A, CommonTiles.SIGNS_B, CommonTiles.SIGNS_C, CommonTiles.SIGNS_D};
		this.mat(tiles[index >> 2 & 3], colour);
		return this.quarter(index & 3, x - size / 2, y - size / 2, x + size / 2, y + size / 2, z);
	}

	/** Dried salt, dirt or lichen laid on the ground or a top, turned by chance. */
	Kit spot(int tile, int colour, double x, double y, double z, double size) {
		this.mat(tile, colour);
		boolean flip = Noise.hash(this.part++, this.v, 2, 44) < 0.5;
		return this.onTop(x - size / 2, z - size / 2, x + size / 2, z + size / 2, y, flip ? 1 : 0, 0, flip ? 0 : 1, 1);
	}

	/** Chains, straight down from a point. */
	Kit chain(double x, double y1, double z, double length, double width) {
		this.mat(CommonTiles.CHAIN);
		this.b.twoSided(true);
		int n = Math.max(1, (int) Math.ceil(length / (width * 4)));

		for (int i = 0; i < n; i++) {
			double t = y1 - length * i / n;
			double s = y1 - length * (i + 1) / n;
			double w = width / 2;
			this.quad(p(x - w, t, z), p(x - w, s, z), p(x + w, s, z), p(x + w, t, z), 0.34, 0, 0.64, 1);
			this.quad(p(x, t, z + w), p(x, s, z + w), p(x, s, z - w), p(x, t, z - w), 0.34, 0.12, 0.64, 1);
		}

		this.b.twoSided(false);
		return this;
	}

	/** A shape drawn into this one with chances of its own. */
	Kit other(int variant) {
		return new Kit(this.b, variant);
	}

	/** All corners of a polygon, as a flat plate. */
	Kit poly(List<Vector3f> points, Vector3f direction) {
		this.b.tile(this.tile, this.scale).colour(this.colour).polyFacing(points, direction);
		this.b.fit(this.tile);
		return this;
	}
}
