package com.phiro.sabercraft.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.phiro.sabercraft.SaberCraft;

/** Phase 34: what the player does in the second chapter: its name, what it is done to, and values with it. */
public record VoyageActionPayload(String action, String text, CompoundTag data) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<VoyageActionPayload> TYPE = new CustomPacketPayload.Type<>(SaberCraft.id("voyage_action"));
	public static final StreamCodec<FriendlyByteBuf, VoyageActionPayload> CODEC = CustomPacketPayload.codec(VoyageActionPayload::write, VoyageActionPayload::new);

	public VoyageActionPayload(String action, String text) {
		this(action, text, new CompoundTag());
	}

	private VoyageActionPayload(FriendlyByteBuf buf) {
		this(buf.readUtf(64), buf.readUtf(128), read(buf));
	}

	private static CompoundTag read(FriendlyByteBuf buf) {
		CompoundTag tag = buf.readNbt();
		return tag == null ? new CompoundTag() : tag;
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeUtf(this.action, 64);
		buf.writeUtf(this.text, 128);
		buf.writeNbt(this.data);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
