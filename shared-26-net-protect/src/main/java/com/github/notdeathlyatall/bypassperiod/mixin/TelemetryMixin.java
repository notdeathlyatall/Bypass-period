package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.telemetry.ClientTelemetryManager;
import net.minecraft.client.telemetry.TelemetryEventSender;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * "Telemetry Blocking": both the outside-session and the world-session senders
 * are created here, so returning the disabled sender stops every telemetry
 * event before it is serialised.
 */
@Mixin(ClientTelemetryManager.class)
public class TelemetryMixin {
	@Inject(method = "createEventSender", at = @At("HEAD"), cancellable = true, require = 0)
	private void bypassPeriod$blockEventSender(CallbackInfoReturnable<TelemetryEventSender> cir) {
		if (BypassConfig.INSTANCE.blockTelemetry()) {
			cir.setReturnValue(TelemetryEventSender.DISABLED);
		}
	}

	@Inject(method = "getOutsideSessionSender", at = @At("HEAD"), cancellable = true, require = 0)
	private void bypassPeriod$blockOutsideSession(CallbackInfoReturnable<TelemetryEventSender> cir) {
		if (BypassConfig.INSTANCE.blockTelemetry()) {
			cir.setReturnValue(TelemetryEventSender.DISABLED);
		}
	}
}
