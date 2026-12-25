package com.phiro.sabercraft.planet.area.upper;

import com.phiro.sabercraft.planet.Building;
import com.phiro.sabercraft.planet.Canvas;

/** Phase 34: a room's corner to count from, so that furniture is told by the room and not by the map. */
public record At(Canvas c, double x, double y, double z) {
	/** A prop. */
	public At p(String id, double dx, double dy, double dz, double yaw, int variant) {
		this.c.prop(id, this.x + dx, this.y + dy, this.z + dz, (float) yaw, variant);
		return this;
	}

	/** A shining prop with its light. */
	public At l(String id, double dx, double dy, double dz, double yaw, int variant) {
		Building.lamp(this.c, id, this.x + dx, this.y + dy, this.z + dz, (float) yaw, variant);
		return this;
	}

	public At mark(String name, double dx, double dy, double dz, double yaw) {
		this.c.mark(name, this.x + dx, this.y + dy, this.z + dz, (float) yaw);
		return this;
	}

	public At up(double dy) {
		return new At(this.c, this.x, this.y + dy, this.z);
	}
}
