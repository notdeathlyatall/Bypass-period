package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.BrandPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.configuration.ServerboundSelectKnownPacks;
import net.minecraft.network.protocol.game.ServerboundChatSessionUpdatePacket;
import net.minecraft.resources.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;

/**
 * The 26.x counterpart of the 1.21 outgoing filter.
 *
 * <p>Covers "Spoof as Vanilla" (brand payload), "Channel Spoofing" (non-vanilla
 * custom payloads), "Known-Pack Filtering" (empty known-pack list) and
 * "Chat Signing Control" (dropped chat session update).
 */
@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class OutgoingPacketFilterMixin {
	@Shadow
	public abstract void send(Packet<?> packet);

	@Unique
	private boolean bypassPeriod$rewriting;

	@Inject(method = "send", at = @At("HEAD"), cancellable = true, require = 0)
	private void bypassPeriod$filter(Packet<?> packet, CallbackInfo ci) {
		if (this.bypassPeriod$rewriting) {
			return;
		}

		BypassConfig config = BypassConfig.INSTANCE;

		if (packet instanceof ServerboundCustomPayloadPacket) {
			CustomPacketPayload payload = ((ServerboundCustomPayloadPacket) packet).payload();

			if (payload == null) {
				return;
			}

			if (config.spoofVanilla() && payload instanceof BrandPayload) {
				this.bypassPeriod$send(new ServerboundCustomPayloadPacket(new BrandPayload(config.brandName())));
				ci.cancel();
				return;
			}

			Identifier id = payload.type().id();

			if (config.channelSpoofing()
					&& id != null
					&& !"minecraft".equals(id.getNamespace())
					&& !config.isWhitelisted(id.toString())) {
				ci.cancel();
			}

			return;
		}

		if (config.knownPackFiltering() && packet instanceof ServerboundSelectKnownPacks) {
			ServerboundSelectKnownPacks knownPacks = (ServerboundSelectKnownPacks) packet;

			if (!knownPacks.knownPacks().isEmpty()) {
				this.bypassPeriod$send(new ServerboundSelectKnownPacks(Collections.emptyList()));
				ci.cancel();
			}

			return;
		}

		if (config.suppressChatSigning() && packet instanceof ServerboundChatSessionUpdatePacket) {
			ci.cancel();
		}
	}

	@Unique
	private void bypassPeriod$send(Packet<?> packet) {
		this.bypassPeriod$rewriting = true;

		try {
			this.send(packet);
		} finally {
			this.bypassPeriod$rewriting = false;
		}
	}
}
