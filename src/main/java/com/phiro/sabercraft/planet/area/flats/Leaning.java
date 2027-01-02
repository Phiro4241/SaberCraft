package com.phiro.sabercraft.planet.area.flats;

import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import com.phiro.sabercraft.planet.Canvas;
import com.phiro.sabercraft.planet.Cast;
import com.phiro.sabercraft.planet.OsmaraMap;
import com.phiro.sabercraft.planet.PropType;

/**
 * Phase 34: things that do not stand upright: any prop of the {@link #THINGS list}, as crooked as a part of the wreck, or tipped by hand (boats half sunk in
 * salt). One prop {@code wreck_thing}; its variant says which thing, how it leans, which way it looks and its own variant. Tilts 0 to 2: the parts of the
 * {@link Ship}; from 3 on: {@code 3 + pitch * 7 + roll}, both 0 to 6 for -30 to 30 degrees in steps of 10.
 */
public final class Leaning {
	/** What can lean (only ever add at the end). */
	public static final List<String> THINGS = List.of("bed_iron", "table_side", "books_stack", "lantern_off", "photos", "chest", "crate_open", "crate_small", "barrel", "basket",
			"doll", "kettle", "soup_pot", "plates", "bread", "chair_wood", "stool", "desk_papers", "coat_rack", "mirror", "cushions", "toy_blocks", "drawings", "medicine_cabinet",
			"sacks", "machine_block", "machine_tall", "gas_bottles", "junction_box", "lamp_cage_off", "crate_stack", "tool_rack", "boat_row", "boat_row_broken", "boat_fishing",
			"boat_fishing_broken", "boat_launch", "boat_launch_broken", "buoy_big", "tide_gauge", "sign_post", "anchor_big", "barrel_lying", "rope_coil", "lifebuoy", "harbour_board",
			"mast", "drum", "poster", "bedroll", "wash_tub", "lute", "tide_bell_small", "boat_row_upturned", "scrap_heap", "lamp_oil_hung_off", "bucket", "crate_metal", "container",
			"engine_nacelle", "bench_wood", "power_pole", "hull_bow", "pots_hung");

	private Leaning() {
	}

	public static int code(int tilt, double yaw, String id, int variant) {
		int thing = THINGS.indexOf(id);

		if (thing < 0) {
			throw new IllegalArgumentException("Cannot lean: " + id);
		}

		return thing | tilt << 7 | Math.floorMod((int) Math.round(yaw / 11.25), 32) << 13 | (variant & 255) << 18;
	}

	public static String thing(int code) {
		return THINGS.get((code & 127) % THINGS.size());
	}

	public static int tilt(int code) {
		return code >> 7 & 63;
	}

	public static double yaw(int code) {
		return (code >> 13 & 31) * 11.25;
	}

	public static int variant(int code) {
		return code >> 18 & 255;
	}

	public static int tilt(double pitch, double roll) {
		return 3 + (int) Math.round((Math.clamp(pitch, -30, 30) + 30) / 10.0) * 7 + (int) Math.round((Math.clamp(roll, -30, 30) + 30) / 10.0);
	}

	/** Puts a thing aboard: along, to the side, over a floor; {@code look}: 0 to the nose, 90 to starboard, 180 to the stern, -90 to port. */
	public static boolean aboard(Canvas c, Ship.Part part, String id, double u, double s, double v, double look, int variant) {
		Vec3 at = part.at(u, s, v);

		if (!c.prop("wreck_thing", at.x, at.y, at.z, 0, code(part.index, look, id, variant))) {
			return false;
		}

		OsmaraMap.Prop prop = c.props().getLast();
		firm(c, prop, new Matrix4f().translate((float) prop.x(), (float) prop.y(), (float) prop.z())
				.mul(new Matrix4f(new Vector4f(part.side.toVector3f(), 0.0F), new Vector4f(part.up.toVector3f(), 0.0F), new Vector4f(part.along.scale(-1.0).toVector3f(), 0.0F),
						new Vector4f(0.0F, 0.0F, 0.0F, 1.0F)))
				.rotateY((float) Math.toRadians(-yaw(prop.variant()))));
		return true;
	}

	/** How deep a thing is sunk into the ground (its foot stands on it, so that it gets the light up there): blocks in eighths, 0 to 3.8. */
	public static double sunk(int code) {
		return (code >>> 26 & 31) / 8.0;
	}

	/** Puts a thing on the ground, tipped forward and to its side, turned like a prop, sunk {@code deep} blocks into it (0 to 3.8). */
	public static boolean ground(Canvas c, String id, double x, double y, double z, float yaw, double pitch, double roll, double deep, int variant) {
		return c.prop("wreck_thing", x, y, z, yaw, code(tilt(pitch, roll), 0, id, variant) | Math.clamp((int) Math.round(deep * 8.0), 0, 31) << 26);
	}

	/** The same, and one bumps into it just as into the upright one: the boxes of what leans, leaning. */
	public static boolean firm(Canvas c, String id, double x, double y, double z, float yaw, double pitch, double roll, double deep, int variant) {
		if (!ground(c, id, x, y, z, yaw, pitch, roll, deep, variant)) {
			return false;
		}

		OsmaraMap.Prop prop = c.props().getLast();
		int tilt = tilt(prop.variant()) - 3;
		Matrix4f there = new Matrix4f().translate((float) prop.x(), (float) prop.y(), (float) prop.z()).rotateY((float) Math.toRadians(-prop.yaw()))
				.rotateX((float) Math.toRadians((tilt / 7 - 3) * 10)).rotateZ((float) Math.toRadians((tilt % 7 - 3) * 10)).translate(0.0F, (float) -sunk(prop.variant()), 0.0F);
		firm(c, prop, there);
		return true;
	}

	/** Makes the boxes of the upright thing solid where it leans. */
	private static void firm(Canvas c, OsmaraMap.Prop prop, Matrix4f there) {
		Matrix4f back = there.invert(new Matrix4f());
		PropType type = PropType.of(thing(prop.variant()));
		Cast cast = new Cast();

		for (AABB box : type.solid(new OsmaraMap.Prop(type, 0.0, 0.0, 0.0, 0.0F, variant(prop.variant()), 0L, null))) {
			Vector3f low = new Vector3f();
			Vector3f high = new Vector3f();
			there.transformAab((float) box.minX, (float) box.minY, (float) box.minZ, (float) box.maxX, (float) box.maxY, (float) box.maxZ, low, high);
			cast.fill(low.x, low.y, low.z, high.x, high.y, high.z, (px, py, pz) -> {
				Vector3f at = back.transformPosition(new Vector3f((float) px, (float) py, (float) pz));
				return at.x >= box.minX && at.x <= box.maxX && at.y >= box.minY && at.y <= box.maxY && at.z >= box.minZ && at.z <= box.maxZ;
			});
		}

		cast.into(c);
	}
}
