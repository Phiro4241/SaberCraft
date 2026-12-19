package com.phiro.sabercraft.gametest.video.mixin;

import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;

@Mixin(SoundEngine.class)
public interface SoundEngineAccessor {
	@Accessor("tickingSounds")
	List<TickableSoundInstance> sabercraftVideo$tickingSounds();

	@Accessor("instanceToChannel")
	Map<SoundInstance, ChannelAccess.ChannelHandle> sabercraftVideo$instanceToChannel();
}
