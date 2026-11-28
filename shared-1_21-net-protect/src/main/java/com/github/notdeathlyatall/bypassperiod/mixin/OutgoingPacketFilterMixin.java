package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.network.ClientCommonNetworkHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.BrandCustomPayload;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.c2s.config.SelectKnownPacksC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerSessionC2SPacket;
import net.minecraft.util.Identifier;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;

/**
 * Every protection that has to touch an outgoing packet passes through here.
 *
 * <ul>
 *   <li><b>Spoof as Vanilla</b> - the brand payload is rebuilt with the
 *       configured name, so the brand vanilla sent is replaced rather than
 *       merely left unmodified.</li>
 *   <li><b>Channel Spoofing</b> - custom payloads outside the {@code minecraft}
 *       namespace are dropped unless the channel is whitelisted.</li>
 *   <li><b>Known-Pack Filtering</b> - the list of built-in packs the client
 *       claims to know is emptied, so the server cannot use it to fingerprint
 *       the install.</li>
 *   <li><b>Chat Signing Control</b> - suppressing the chat session update keeps
 *       the client from ever announcing a signing key.</li>
 * </ul>
 */
@Mixin(ClientCommonNetworkHandler.class)
public abstract class OutgoingPacketFilterMixin {
	@Shadow
	public abstract void sendPacket(Packet<?> packet);

	@Unique
	private boolean bypassPeriod$rewriting;

	@Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true, require = 0)
	private void bypassPeriod$filter(Packet<?> packet, CallbackInfo ci) {
		// Our own replacements travel through sendPacket too; the flag stops the
		// filter from eating them and from recursing.
		if (this.bypassPeriod$rewriting) {
			return;
		}

		BypassConfig config = BypassConfig.INSTANCE;

		if (packet instanceof CustomPayloadC2SPacket) {
			CustomPayload payload = ((CustomPayloadC2SPacket) packet).payload();
			Identifier id = payload.getId().id();

			if (id == null) {
				return;
			}

			if (config.spoofVanilla() && "minecraft".equals(id.getNamespace()) && "brand".equals(id.getPath())) {
				this.bypassPeriod$send(new CustomPayloadC2SPacket(new BrandCustomPayload(config.brandName())));
				ci.cancel();
				return;
			}

			if (config.channelSpoofing()
					&& !"minecraft".equals(id.getNamespace())
					&& !config.isWhitelisted(id.toString())) {
				ci.cancel();
			}

			return;
		}

		if (config.knownPackFiltering() && packet instanceof SelectKnownPacksC2SPacket) {
			SelectKnownPacksC2SPacket knownPacks = (SelectKnownPacksC2SPacket) packet;

			if (!knownPacks.knownPacks().isEmpty()) {
				this.bypassPeriod$send(new SelectKnownPacksC2SPacket(Collections.emptyList()));
				ci.cancel();
			}

			return;
		}

		if (config.suppressChatSigning() && packet instanceof PlayerSessionC2SPacket) {
			ci.cancel();
		}
	}

	@Unique
	private void bypassPeriod$send(Packet<?> packet) {
		this.bypassPeriod$rewriting = true;

		try {
			this.sendPacket(packet);
		} finally {
			this.bypassPeriod$rewriting = false;
		}
	}
}
