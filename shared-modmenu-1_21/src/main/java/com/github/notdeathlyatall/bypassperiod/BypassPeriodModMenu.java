package com.github.notdeathlyatall.bypassperiod;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import net.minecraft.client.gui.screen.Screen;

/**
 * Mod Menu entrypoint. Mod Menu's API has kept the same shape from 11.x
 * (1.21.1) through 21.x (26.3), so this one class serves every 1.21 target.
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
