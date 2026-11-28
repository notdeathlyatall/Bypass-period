package com.github.notdeathlyatall.bypassperiod;

import net.fabricmc.api.ClientModInitializer;

public final class BypassPeriodClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// The bypass itself lives in the per-version mixins; every version jar
		// just needs a client entrypoint so the mod is picked up by the loader.
	}
}
