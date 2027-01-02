package com.phiro.sabercraft.voyage.quest.m8;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.phiro.sabercraft.planet.Noise;
import com.phiro.sabercraft.planet.Osmara;
import com.phiro.sabercraft.planet.OsmaraMap;

/**
 * Phase 34: how the bell tower comes down, tick by tick: its head settles in jolts on the side where the charge has torn the
 * wall open, leans over, slowly at first and then faster and faster, and breaks into pieces that fall for themselves. Server
 * and client both know it from here: the one makes the noise and the dust where something strikes, the other draws the pieces
 * (the blocks of the tower themselves). A map's place in, the same place on its way out.
 */
public final class TowerFall {
	/** The look of the one actor that stands for all of it; its progress goes from 0 to 1 while it falls. */
	public static final String LOOK = "towerfall";
	/** What is gone from its place while the pieces are in the air, and what lies there afterwards. */
	public static final String BREAKS = "town.tower.breaks";
	public static final String FALLEN = "town.tower.fallen";
	public static final String CRACKED = "town.tower.cracked";
	/** The place its progress is told from (the tower's foot). */
	public static final double X = 260.5;
	public static final double Y = 87.0;
	public static final double Z = 250.5;
	/** Ticks: from the first jolt until all lies. */
	public static final int TICKS = 170;
	/** When it begins to lean. */
	public static final int LEANS = 40;
	/** When its point strikes. */
	public static final int STRIKES = 134;
	/** When the picture changes from the street to the roofs. */
	public static final int CUT = 84;
	/** When what lies there afterwards takes the place of the pieces, in the thick of the dust. */
	public static final int LIES = 139;

	private static final double GRAVITY = 0.031;
	/** The edge it goes over: the wall that still stands, towards the landing (north). */
	private static final Vector3f EDGE = new Vector3f(260.5F, 99.0F, 246.2F);
	private static final int SECTORS = 7;
	/** The storeys of its head: from which height, and how many ticks after it begins to lean they let go. */
	private static final int[] FROM = {95, 100, 104, 109, 114, 119};
	private static final int[] GOES = {14, 34, 48, 54, 57, 60};
	/** The bow that stands on it as a spire, and the bell. */
	public static final int POINT = 5 * SECTORS;
	public static final int BELL = POINT + 1;
	public static final int COUNT = BELL + 1;
	/** Where the pieces come to lie: x, z, how far round. */
	private static final double[][] HEAPS = {{264.8, 241.6, 1.2}, {270.4, 236.4, 1.5}, {262.6, 255.6, 1.8}, {274.9, 242.9, 1.3}, {262.0, 240.4, 1.6}, {268.4, 238.6, 2.0}};

	/** A piece: what it turns round, when it lets go, where and when it comes down, and how it turns on its way. */
	private record Piece(Vector3f middle, int goes, Vector3f to, float lands, Vector3f axis, float turn) {
	}

	private static List<Piece> pieces;

	private TowerFall() {
	}

	/** Which piece a cell of the map belongs to. */
	public static int piece(int x, int y, int z) {
		if (y >= 111 && y <= 113 && Math.abs(x + 0.5 - X) < 1.6 && Math.abs(z + 0.5 - Z) < 1.6) {
			return BELL;
		}

		int storey = 0;

		while (storey + 1 < FROM.length && y + (int) (Noise.hash(x, 7, z, 533) * 2.0F) >= FROM[storey + 1]) {
			storey++;
		}

		if (storey == FROM.length - 1) {
			return POINT;
		}

		double round = Math.atan2(z + 0.5 - Z, x + 0.5 - X) / (Math.PI * 2.0) + 1.0 + storey * 0.37 / SECTORS + (Noise.hash(x / 2, y / 2, z / 2, 534) - 0.5) * 0.05;
		return storey * SECTORS + (int) Math.floor(round % 1.0 * SECTORS);
	}

	/** How far its head has settled and leans (degrees) at a tick. */
	private static float sinks(float t) {
		return 0.07F * step(t, 6) + 0.12F * step(t, 21) + 0.16F * step(t, 34);
	}

	private static float step(float t, float at) {
		float s = Math.clamp((t - at) / 2.5F, 0.0F, 1.0F);
		// (It goes too far and comes back a little.)
		return s + (t > at + 2.5F ? 0.22F * (float) (Math.sin((t - at - 2.5F) * 1.3F) * Math.exp(-(t - at - 2.5F) * 0.35F)) : 0.0F);
	}

	private static float leans(float t) {
		float s = Math.max(0.0F, t - LEANS);
		return 0.25F * step(t, 21) + 0.5F * step(t, 34) + 0.75F * (float) (Math.cosh(s * 0.0545F) - 1.0F) * 1.35F;
	}

	/** The head as a whole, as long as it holds together. */
	private static Matrix4f head(float t, Matrix4f into) {
		into.identity().translate(0.0F, -sinks(t), 0.0F).translate(EDGE.x, EDGE.y, EDGE.z);
		float a = leans(t);
		return into.rotateX((float) Math.toRadians(-a)).rotateZ((float) Math.toRadians(-a * 0.09F)).translate(-EDGE.x, -EDGE.y, -EDGE.z);
	}

	private static synchronized List<Piece> pieces() {
		if (pieces != null) {
			return pieces;
		}

		List<Piece> all = new ArrayList<>();
		Matrix4f m = new Matrix4f();

		for (int i = 0; i < COUNT; i++) {
			float h1 = Noise.hash(i, 1, 0, 531);
			float h2 = Noise.hash(i, 2, 0, 531);
			float h3 = Noise.hash(i, 3, 0, 531);

			if (i == POINT) {
				all.add(new Piece(new Vector3f(260.9F, 119.0F, 250.5F), LEANS + GOES[5], new Vector3f(260.4F, 100.6F, 247.5F), STRIKES, new Vector3f(1.0F, 0.0F, 0.0F), -109.7F));
				continue;
			}

			if (i == BELL) {
				all.add(new Piece(new Vector3f(260.5F, 112.6F, 250.5F), LEANS + 56, new Vector3f(280.2F, 88.6F, 237.6F), LEANS + 56 + 40, new Vector3f(-0.55F, 0.0F, -0.83F), 236.0F));
				continue;
			}

			int storey = i / SECTORS;
			double a = ((i % SECTORS + 0.5) / SECTORS - storey * 0.37 / SECTORS) * Math.PI * 2.0;
			float r = storey == 4 ? 4.6F : 4.9F;
			Vector3f middle = new Vector3f((float) (X + Math.cos(a) * r), (FROM[storey] + FROM[storey + 1]) * 0.5F, (float) (Z + Math.sin(a) * r));
			// What stands on the side it leans to is crushed first, the far side hangs on longest.
			int goes = LEANS + GOES[storey] + (int) (Math.sin(a) * (storey < 2 ? 11.0 : 4.0) + h1 * 5.0F);
			Vector3f at = head(goes, m).transformPosition(new Vector3f(middle));
			Vector3f to = new Vector3f();

			if (storey < 2) {
				// Down along the wall, on the side it was on.
				to.x = (float) (X + Math.cos(a) * (7.6 + h2 * 1.6));
				to.z = (float) (Z + Math.sin(a) * (7.6 + h2 * 1.6)) - 1.2F;
			} else {
				// Neighbours stay neighbours: what was on the right comes down on the right, what was high up lies farther out.
				double[] heap = HEAPS[0];
				double wx = 267.4 + Math.cos(a) * 6.5;
				double wz = 242.6 - (storey - 2) * 2.4 + (h2 - 0.5) * 2.0;

				for (double[] other : HEAPS) {
					if (Math.hypot(other[0] - wx, other[1] - wz) < Math.hypot(heap[0] - wx, heap[1] - wz)) {
						heap = other;
					}
				}

				to.x = (float) (heap[0] + (h2 - 0.5F) * 2.0F * heap[2]);
				to.z = (float) (heap[1] + (h3 - 0.5F) * 2.0F * heap[2]);
			}

			to.y = floor(to.x, to.z) + 0.7F;
			float falls = Math.max(2.0F, at.y - to.y);
			all.add(new Piece(middle, goes, to, goes + (float) Math.sqrt(2.0 * falls / GRAVITY), new Vector3f(h1 - 0.5F, (h2 - 0.5F) * 0.5F, h3 - 0.5F).normalize(), (storey < 2 ? 70.0F + 130.0F * h2 : 35.0F + 60.0F * h2) * (h3 < 0.5F ? -1.0F : 1.0F)));
		}

		pieces = all;
		return all;
	}

	/** The ground outside, where the tower's own walls do not count. */
	private static float floor(double x, double z) {
		OsmaraMap map = OsmaraMap.get();

		if (Osmara.land((int) x, (int) z)) {
			for (int y = 99; y > 70; y--) {
				if (map.at((int) Math.floor(x), y, (int) Math.floor(z)).isSolidRender()) {
					return y + 1.0F;
				}
			}
		}

		return 87.0F;
	}

	/** Where the piece is at that tick: from its place in the tower to where it is now. */
	public static Matrix4f place(int number, float t, Matrix4f into) {
		Piece p = pieces().get(number);

		if (t <= p.goes) {
			return head(t, into);
		}

		head(p.goes, into);
		Vector3f from = into.transformPosition(new Vector3f(p.middle));
		float all = p.lands - p.goes;
		float s = Math.min(1.0F, (t - p.goes) / all);
		// (The speed it has from the leaning goes on, then it falls.)
		Matrix4f before = head(p.goes - 1.0F, new Matrix4f());
		Vector3f speed = new Vector3f(from).sub(before.transformPosition(new Vector3f(p.middle))).mul(all);
		Vector3f at = new Vector3f();
		at.x = from.x + speed.x * s + (p.to.x - from.x - speed.x) * s * s;
		at.y = from.y + speed.y * s + (p.to.y - from.y - speed.y) * s * s;
		at.z = from.z + speed.z * s + (p.to.z - from.z - speed.z) * s * s;
		float after = t - p.lands;

		if (after > 0.0F && number != POINT) {
			// It jumps once more, not high.
			float hop = number == BELL ? 0.034F * after * Math.max(0.0F, 11.0F - after) : 0.016F * after * Math.max(0.0F, 7.0F - after);
			at.y += hop;
		}

		float spin;

		if (number == POINT) {
			// It goes on turning over the edge until its keel strikes, and rocks there.
			float rate = (leans(p.goes) - leans(p.goes - 1.0F)) * all;
			float left = -p.turn - leans(p.goes);
			spin = -(rate * s + (left - rate) * s * s);

			if (after > 0.0F) {
				spin += 3.2F * (float) (Math.sin(after * 0.55F) * Math.exp(-after * 0.16F));
			}
		} else {
			spin = p.turn * (0.35F * s + 0.65F * s * s) + (after > 0.0F ? p.turn * 0.10F * (1.0F - (float) Math.exp(-after * 0.25F)) : 0.0F);
		}

		Matrix4f turned = new Matrix4f(into);
		turned.setTranslation(0.0F, 0.0F, 0.0F);
		into.identity().translate(at.x, at.y, at.z).rotate((float) Math.toRadians(spin), p.axis.x, p.axis.y, p.axis.z);

		if (number == POINT) {
			// (What lies there afterwards is narrower: its sides are stove in when it strikes.)
			float thin = 1.0F - 0.38F * smooth((s - 0.35F) / 0.65F);
			into.mul(turned).scale(thin, 1.0F + 0.06F * s, thin);
		} else {
			into.mul(turned);
		}

		return into.translate(-p.middle.x, -p.middle.y, -p.middle.z);
	}

	private static float smooth(float s) {
		float t = Math.clamp(s, 0.0F, 1.0F);
		return t * t * (3.0F - 2.0F * t);
	}

	/** When a piece lets go, and when it strikes the ground. */
	public static int goes(int number) {
		return pieces().get(number).goes;
	}

	public static int lands(int number) {
		return Math.round(pieces().get(number).lands);
	}

	/** What it turns round, where it stood. */
	public static Vector3f middle(int number) {
		return new Vector3f(pieces().get(number).middle);
	}

	/** Where it strikes. */
	public static Vector3f strikes(int number) {
		return new Vector3f(pieces().get(number).to);
	}
}
