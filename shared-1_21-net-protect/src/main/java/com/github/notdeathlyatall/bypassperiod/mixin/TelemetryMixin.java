package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.session.telemetry.TelemetryManager;
import net.minecraft.client.session.telemetry.TelemetrySender;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * "Telemetry Blocking": every client telemetry event is handed to the sender
 * returned here, so answering with the no-op sender stops the whole pipeline
 * before anything reaches Mojang.
 */
@Mixin(TelemetryManager.class)
public class TelemetryMixin {
	@Inject(method = "getSender", at = @At("HEAD"), cancellable = true, require = 0)
	private void bypassPeriod$blockTelemetry(CallbackInfoReturnable<TelemetrySender> cir) {
		if (BypassConfig.INSTANCE.blockTelemetry()) {
			cir.setReturnValue(TelemetrySender.NOOP);
		}
	}
}
