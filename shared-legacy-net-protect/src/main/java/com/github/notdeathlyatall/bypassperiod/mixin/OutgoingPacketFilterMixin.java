package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * "Channel Spoofing" for 1.8.9 and 1.12.2.
 *
 * <p>Channels on these versions are plain names, and every vanilla one starts
 * with {@code MC|}. Anything else is a mod channel and is dropped unless it is
 * whitelisted, which keeps the server from seeing what the client has installed.
 */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class OutgoingPacketFilterMixin {
	@Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true, require = 0)
	private void bypassPeriod$filter(Packet packet, CallbackInfo ci) {
		if (!BypassConfig.INSTANCE.channelSpoofing() || !(packet instanceof CustomPayloadC2SPacket)) {
			return;
		}

		String channel = ((CustomPayloadC2SPacket) packet).getChannel();

		if (channel == null || channel.startsWith("MC|")) {
			return;
		}

		if (!BypassConfig.INSTANCE.isWhitelisted(channel)) {
			ci.cancel();
		}
	}
}
