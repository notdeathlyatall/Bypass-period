package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.ClientBrandRetriever;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * "Spoof as Vanilla": every version builds the {@code minecraft:brand} payload
 * from this one method, so answering "vanilla" here hides the Fabric brand and
 * the mod list that goes with it.
 *
 * <p>Priority is above the default so this runs before Fabric's own brand
 * patch, which would otherwise report "fabric".
 */
@Mixin(value = ClientBrandRetriever.class, priority = 2000)
public class ClientBrandRetrieverMixin {
	@Inject(method = "getClientModName", at = @At("HEAD"), cancellable = true, require = 0)
	private static void bypassPeriod$spoofBrand(CallbackInfoReturnable<String> cir) {
		if (BypassConfig.INSTANCE.spoofVanilla()) {
			cir.setReturnValue(BypassConfig.INSTANCE.brandName());
		}
	}
}
