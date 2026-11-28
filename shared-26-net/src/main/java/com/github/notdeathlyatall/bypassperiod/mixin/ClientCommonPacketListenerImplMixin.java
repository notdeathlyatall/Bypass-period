package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;
import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks the screens vanilla opens for a resource pack request and for a server
 * dialog. Only screens that were actually switched to by this packet are
 * remembered, so unrelated screens never get a Bypass button.
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerImplMixin {
	@Shadow
	@Final
	protected Minecraft minecraft;

	@Shadow
	public abstract void send(Packet<?> packet);

	@Unique
	private Screen bypassPeriod$screenBefore;

	@Inject(method = "handleResourcePackPush", at = @At("HEAD"), cancellable = true)
	private void bypassPeriod$beforePack(ClientboundResourcePackPushPacket packet, CallbackInfo ci) {
		// "Block Local URLs": never fetch a pack from the player's own machine or
		// a private address, and answer with vanilla's decline so the server is
		// not left waiting.
		if (BypassConfig.INSTANCE.blockLocalUrls() && BypassPeriod.isLocalOrPrivateUrl(packet.url())) {
			this.send(new ServerboundResourcePackPacket(packet.id(), ServerboundResourcePackPacket.Action.DECLINED));
			ci.cancel();
			return;
		}

		this.bypassPeriod$screenBefore = this.minecraft.gui.screen();
	}

	@Inject(method = "handleResourcePackPush", at = @At("TAIL"))
	private void bypassPeriod$afterPack(ClientboundResourcePackPushPacket packet, CallbackInfo ci) {
		Screen screen = this.minecraft.gui.screen();

		if (screen != this.bypassPeriod$screenBefore && screen instanceof ConfirmScreen) {
			BypassPeriod.trackPackScreen(screen, packet.id(), this.bypassPeriod$screenBefore);
			BypassPeriod.attach(screen);
		}

		this.bypassPeriod$screenBefore = null;
	}

	@Inject(method = "handleShowDialog", at = @At("HEAD"))
	private void bypassPeriod$beforeDialog(ClientboundShowDialogPacket packet, CallbackInfo ci) {
		this.bypassPeriod$screenBefore = this.minecraft.gui.screen();
	}

	@Inject(method = "handleShowDialog", at = @At("TAIL"))
	private void bypassPeriod$afterDialog(ClientboundShowDialogPacket packet, CallbackInfo ci) {
		Screen screen = this.minecraft.gui.screen();

		if (screen != this.bypassPeriod$screenBefore) {
			BypassPeriod.trackDialogScreen(screen);
			BypassPeriod.attach(screen);
		}

		this.bypassPeriod$screenBefore = null;
	}
}
