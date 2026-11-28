package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;
import java.util.UUID;

/**
 * "Isolate Pack Cache" for 26.x: the resource pack folder becomes
 * {@code resourcepacks/accounts/<profile id>}, so no pack can be traced from
 * one account to another on the same installation.
 */
@Mixin(Minecraft.class)
public class PackCacheMixin {
	@Inject(method = "getResourcePackDirectory", at = @At("RETURN"), cancellable = true, require = 0)
	private void bypassPeriod$isolatePackCache(CallbackInfoReturnable<Path> cir) {
		if (!BypassConfig.INSTANCE.isolatePackCache()) {
			return;
		}

		Path base = cir.getReturnValue();

		if (base == null) {
			return;
		}

		UUID account = Minecraft.getInstance().getUser().getProfileId();

		if (account != null) {
			cir.setReturnValue(base.resolve("accounts").resolve(account.toString()));
		}
	}
}
