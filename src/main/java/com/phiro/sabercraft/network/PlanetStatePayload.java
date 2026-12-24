package com.phiro.sabercraft.network;

import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import com.phiro.sabercraft.SaberCraft;

/**
 * Phase 34: the planet as it is now: the hour (0 to 24) and how fast it runs (hours a tick), how high
 * the fog stands (world height, 0: none), how bad the weather is (0..1), which overlays are shown;
 * {@code jump}: at once, not gradually.
 */
public record PlanetStatePayload(double hour, double speed, float tide, float weather, boolean jump, Set<String> overlays) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<PlanetStatePayload> TYPE = new CustomPacketPayload.Type<>(SaberCraft.id("planet_state"));
	public static final StreamCodec<FriendlyByteBuf, PlanetStatePayload> CODEC = CustomPacketPayload.codec(PlanetStatePayload::write, PlanetStatePayload::new);
	public static final PlanetStatePayload CALM = new PlanetStatePayload(10.0, 0.0, 0.0F, 0.0F, true, Set.of());

	private PlanetStatePayload(FriendlyByteBuf buf) {
		this(buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readBoolean(), buf.readCollection(LinkedHashSet::new, b -> b.readUtf(64)));
	}

	private void write(FriendlyByteBuf buf) {
		buf.writeDouble(this.hour);
		buf.writeDouble(this.speed);
		buf.writeFloat(this.tide);
		buf.writeFloat(this.weather);
		buf.writeBoolean(this.jump);
		buf.writeCollection(this.overlays, (b, name) -> b.writeUtf(name, 64));
	}

	/** One tick later. */
	public PlanetStatePayload later() {
		return this.speed == 0.0 ? this : new PlanetStatePayload(this.hour + this.speed, this.speed, this.tide, this.weather, false, this.overlays);
	}

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
