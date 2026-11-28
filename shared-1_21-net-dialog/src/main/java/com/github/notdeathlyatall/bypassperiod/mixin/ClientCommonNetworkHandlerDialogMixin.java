package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.s2c.common.ShowDialogS2CPacket;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Server dialogs exist from 1.21.6 on. Marking the screen opened by
 * {@code onShowDialog} keeps the client from having to recognise dialog screen
 * classes by name, which does not survive obfuscation.
 */
@Mixin(ClientCommonNetworkHandler.class)
public abstract class ClientCommonNetworkHandlerDialogMixin {
	@Shadow
	@Final
	protected MinecraftClient client;

	@Unique
	private Screen bypassPeriod$screenBeforeDialog;

	@Inject(method = "onShowDialog", at = @At("HEAD"))
	private void bypassPeriod$beforeDialog(ShowDialogS2CPacket packet, CallbackInfo ci) {
		this.bypassPeriod$screenBeforeDialog = this.client.currentScreen;
	}

	@Inject(method = "onShowDialog", at = @At("TAIL"))
	private void bypassPeriod$afterDialog(ShowDialogS2CPacket packet, CallbackInfo ci) {
		Screen screen = this.client.currentScreen;

		if (screen != this.bypassPeriod$screenBeforeDialog) {
			BypassPeriod.trackDialogScreen(screen);
			BypassPeriod.attach(screen);
		}

		this.bypassPeriod$screenBeforeDialog = null;
	}
}
