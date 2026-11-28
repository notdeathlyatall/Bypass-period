package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;

import net.minecraft.client.MinecraftClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;
import java.util.UUID;

/**
 * "Isolate Pack Cache": gives every account its own {@code resourcepacks}
 * folder, so packs one account downloaded or installed cannot be observed from
 * another account on the same installation.
 *
 * <p>Injected at RETURN instead of replacing the method, so the vanilla folder
 * is still the base path and a disabled toggle costs nothing.
 */
@Mixin(MinecraftClient.class)
public class PackCacheMixin {
	@Inject(method = "getResourcePackDir", at = @At("RETURN"), cancellable = true, require = 0)
	private void bypassPeriod$isolatePackCache(CallbackInfoReturnable<Path> cir) {
		if (!BypassConfig.INSTANCE.isolatePackCache()) {
			return;
		}

		Path base = cir.getReturnValue();

		if (base == null) {
			return;
		}

		UUID account = MinecraftClient.getInstance().getSession().getUuidOrNull();

		if (account != null) {
			cir.setReturnValue(base.resolve("accounts").resolve(account.toString()));
		}
	}
}
