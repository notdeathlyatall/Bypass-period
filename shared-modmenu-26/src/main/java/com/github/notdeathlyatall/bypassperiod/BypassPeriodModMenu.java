package com.github.notdeathlyatall.bypassperiod;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import net.minecraft.client.gui.screens.Screen;

/**
 * Mod Menu entrypoint for 26.x. The only difference from the 1.21 variant is
 * the package of {@code Screen}, which Mojang renamed in 26.
 *
 * <p>Mod Menu is only suggested, never required: without it the mod still loads
 * and the same settings live in {@code config/bypass-period.properties}.
 */
public class BypassPeriodModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		ConfigScreenFactory<Screen> factory = BypassPeriodConfigScreen::new;
		return factory;
	}
}
