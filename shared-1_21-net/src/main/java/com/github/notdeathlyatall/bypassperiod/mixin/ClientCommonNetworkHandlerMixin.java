package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;
import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.network.packet.s2c.common.ResourcePackSendS2CPacket;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.21.1 - 1.21.11 open the resource pack prompt (a ConfirmScreen subclass)
 * from {@code onResourcePackSend}. Marking the screen here is precise: only a
 * screen that vanilla actually switched to for this packet is remembered, so
 * unrelated confirmations never get a Bypass button.
 */
@Mixin(ClientCommonNetworkHandler.class)
public abstract class ClientCommonNetworkHandlerMixin {
	@Shadow
	@Final
	protected MinecraftClient client;

	@Shadow
	public abstract void sendPacket(Packet<?> packet);

	@Unique
	private Screen bypassPeriod$screenBeforePack;

	@Inject(method = "onResourcePackSend", at = @At("HEAD"), cancellable = true)
	private void bypassPeriod$beforePack(ResourcePackSendS2CPacket packet, CallbackInfo ci) {
		// "Block Local URLs": a pack hosted on the player's own machine or on a
		// private address is never downloaded. Vanilla's decline answer is sent
		// so the server is not left waiting for a response.
		if (BypassConfig.INSTANCE.blockLocalUrls() && BypassPeriod.isLocalOrPrivateUrl(packet.url())) {
			this.sendPacket(new ResourcePackStatusC2SPacket(packet.id(), ResourcePackStatusC2SPacket.Status.DECLINED));
			ci.cancel();
			return;
		}

		this.bypassPeriod$screenBeforePack = this.client.currentScreen;
	}

	@Inject(method = "onResourcePackSend", at = @At("TAIL"))
	private void bypassPeriod$afterPack(ResourcePackSendS2CPacket packet, CallbackInfo ci) {
		Screen screen = this.client.currentScreen;

		if (screen != this.bypassPeriod$screenBeforePack && screen instanceof ConfirmScreen) {
			BypassPeriod.trackPackScreen(screen, packet.id(), this.bypassPeriod$screenBeforePack);
			BypassPeriod.attach(screen);
		}

		this.bypassPeriod$screenBeforePack = null;
	}
}
