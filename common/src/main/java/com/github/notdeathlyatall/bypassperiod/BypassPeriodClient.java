package com.github.notdeathlyatall.bypassperiod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class BypassPeriodClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// Load (and on first run create) config/bypass-period.properties so every
		// protection has its toggles before the first connection is opened.
		BypassConfig.INSTANCE.load(FabricLoader.getInstance().getConfigDir().toFile());
	}
}
