package com.phiro.sabercraft.network;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: everyone of the second chapter near the player, as they are now. Coordinates are
 * relative to {@code origin} (the corner of the place). What does not change from moment to moment
 * ({@link Def}) is sent once, before the first {@link Snap} of that actor.
 */
public record VoyageActorsPayload(BlockPos origin, long time, List<Def> defs, List<Snap> snaps) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<VoyageActorsPayload> TYPE = new CustomPacketPayload.Type<>(SaberCraft.id("voyage_actors"));
	public static final StreamCodec<FriendlyByteBuf, VoyageActorsPayload> CODEC = CustomPacketPayload.codec(VoyageActorsPayload::write, VoyageActorsPayload::new);

	/** Bits of {@link Snap#flags}. */
	public static final int TALKS = 1;
	public static final int ENEMY = 2;
	public static final int FRIEND = 4;
	public static final int WILD = 8;
	public static final int HURT = 16;
	/** It does not turn its head by itself (it is told where to look). */
	public static final int LED = 32;
	/** One bumps into it and can stand on it. */
	public static final int SOLID = 64;
	/** The player talks with it: whatever its hands are busy with, it looks up. */
	public static final int ADDRESSED = 128;
	/** So long a look may be (a rope that goes through many hands names them all). */
	private static final int MOST = 512;

	/** Who an actor is: its key, its model, the key of its name, its size and body. */
	public record Def(int id, String key, String look, String name, float scale, float radius, float height) {
		private Def(FriendlyByteBuf buf) {
			this(buf.readVarInt(), buf.readUtf(64), buf.readUtf(MOST), buf.readUtf(64), buf.readFloat(), buf.readFloat(), buf.readFloat());
		}

		private void write(FriendlyByteBuf buf) {
			buf.writeVarInt(this.id);
			buf.writeUtf(this.key, 64);
			buf.writeUtf(this.look, MOST);
			buf.writeUtf(this.name, 64);
			buf.writeFloat(this.scale);
			buf.writeFloat(this.radius);
			buf.writeFloat(this.height);
		}

		/** The same actor under another name. */
		public Def named(String other) {
			return new Def(this.id, this.key, this.look, other, this.scale, this.radius, this.height);
		}
	}

	/**
	 * How it is now: where, the way it faces and looks, its tilt, how fast it goes (blocks a tick),
	 * how it holds itself (the number of its pose), what it does and since how many ticks, what it
	 * holds, its mark, the free bits and value for its model, its reaction and since when, its health
	 * (0..1).
	 */
	public record Snap(int id, float x, float y, float z, float yaw, float head, float headPitch, float pitch, float roll, float speed, byte pose, String act,
			int actAge, String held, byte mark, int flags, int state, float progress, byte react, int reactAge, float reactYaw, float health) {
		private Snap(FriendlyByteBuf buf) {
			this(buf.readVarInt(), buf.readFloat(), buf.readFloat(), buf.readFloat(), angle(buf), angle(buf), angle(buf), angle(buf), angle(buf), buf.readFloat(),
					buf.readByte(), buf.readUtf(32), buf.readVarInt(), buf.readUtf(48), buf.readByte(), buf.readVarInt(), buf.readVarInt(), buf.readFloat(),
					buf.readByte(), buf.readVarInt(), angle(buf), buf.readUnsignedByte() / 255.0F);
		}

		private void write(FriendlyByteBuf buf) {
			buf.writeVarInt(this.id);
			buf.writeFloat(this.x);
			buf.writeFloat(this.y);
			buf.writeFloat(this.z);
			angle(buf, this.yaw);
			angle(buf, this.head);
			angle(buf, this.headPitch);
			angle(buf, this.pitch);
			angle(buf, this.roll);
			buf.writeFloat(this.speed);
			buf.writeByte(this.pose);
			buf.writeUtf(this.act, 32);
			buf.writeVarInt(this.actAge);
			buf.writeUtf(this.held, 48);
			buf.writeByte(this.mark);
			buf.writeVarInt(this.flags);
			buf.writeVarInt(this.state);
			buf.writeFloat(this.progress);
			buf.writeByte(this.react);
			buf.writeVarInt(this.reactAge);
			angle(buf, this.reactYaw);
			buf.writeByte(Math.round(Math.max(0.0F, Math.min(1.0F, this.health)) * 255.0F));
		}

		private static float angle(FriendlyByteBuf buf) {
			return buf.readShort() * (360.0F / 65536.0F);
		}

		private static void angle(FriendlyByteBuf buf, float degrees) {
			buf.writeShort((short) Math.round(degrees * (65536.0F / 360.0F)));
		}
	}

	private VoyageActorsPayload(FriendlyByteBuf buf) {
		this(buf.readBlockPos(), buf.readVarLong(), buf.readList(Def::new), buf.readList(Snap::new));
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeBlockPos(this.origin);
		buf.writeVarLong(this.time);
		buf.writeCollection(this.defs, (b, def) -> def.write(b));
		buf.writeCollection(this.snaps, (b, snap) -> snap.write(b));
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
