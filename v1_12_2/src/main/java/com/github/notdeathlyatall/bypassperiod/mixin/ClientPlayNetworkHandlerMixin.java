package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ResourcePackSendS2CPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.12.2 opens its resource pack prompt as a plain ConfirmScreen on the next
 * client tick, so the screen itself cannot tell whether it is about a pack.
 * This only announces the prompt; vanilla still shows it and the Bypass button
 * is added by {@link ScreenMixin}.
 */
@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {
	@Inject(method = "onResourcePackSend", at = @At("HEAD"))
	private void bypassPeriod$announcePackPrompt(ResourcePackSendS2CPacket packet, CallbackInfo ci) {
		BypassPeriod.announcePackPrompt();
	}
}
