package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.8.9 and 1.12.2 build the resource pack prompt one tick after the packet, so
 * it cannot be marked from the packet handler. The first ConfirmScreen opened
 * after the announcement is the prompt.
 */
@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
	@Inject(method = "setScreen", at = @At("HEAD"))
	private void bypassPeriod$trackPackPrompt(Screen screen, CallbackInfo ci) {
		if (screen instanceof ConfirmScreen) {
			BypassPeriod.trackConfirmScreen(screen);
		}
	}
}
