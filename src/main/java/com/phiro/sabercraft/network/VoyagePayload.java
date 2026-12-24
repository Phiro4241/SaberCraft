package com.phiro.sabercraft.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: something the second chapter tells the client: its {@code kind} (the state, a line of a
 * conversation, a hint, a film, a sound...) and what belongs to it by name. One payload for all, so
 * that a new part of the chapter needs none of its own.
 */
public record VoyagePayload(String kind, CompoundTag data) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<VoyagePayload> TYPE = new CustomPacketPayload.Type<>(SaberCraft.id("voyage"));
	public static final StreamCodec<FriendlyByteBuf, VoyagePayload> CODEC = CustomPacketPayload.codec(VoyagePayload::write, VoyagePayload::new);

	private VoyagePayload(FriendlyByteBuf buf) {
		this(buf.readUtf(64), read(buf));
	}

	private static CompoundTag read(FriendlyByteBuf buf) {
		CompoundTag tag = buf.readNbt();
		return tag == null ? new CompoundTag() : tag;
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeUtf(this.kind, 64);
		buf.writeNbt(this.data);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
