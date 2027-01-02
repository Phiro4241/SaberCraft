package com.phiro.sabercraft.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;

/** Phase 34: the name of a button that steps through values (shown apart from the value in SaberCraft's menu). */
@Mixin(CycleButton.class)
public interface CycleButtonAccessor {
	@Accessor("name")
	Component sabercraft$name();

	@Accessor("values")
	CycleButton.ValueListSupplier<?> sabercraft$values();
}
