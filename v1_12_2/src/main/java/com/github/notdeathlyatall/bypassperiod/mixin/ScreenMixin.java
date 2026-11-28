package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassConfig;
import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Adds the Bypass button to the resource pack prompt.
 *
 * <p>The button is created with id 1, which is the id vanilla's ConfirmScreen
 * treats as "no": clicking Bypass therefore runs the exact same code as
 * clicking Decline, so the connection flow is the vanilla one.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin {
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;

	@Shadow
	protected List<ButtonWidget> buttons;

	@Inject(method = "init(Lnet/minecraft/client/MinecraftClient;II)V", at = @At("TAIL"))
	private void bypassPeriod$addBypassButton(MinecraftClient client, int width, int height, CallbackInfo ci) {
		// "Bypass Server Pack Requirement" off means pack prompts behave exactly
		// like vanilla: the button is simply not offered.
		if (!BypassPeriod.isPackScreen(this) || !BypassConfig.INSTANCE.bypassServerPacks()) {
			return;
		}

		for (ButtonWidget button : this.buttons) {
			if (button != null && BypassPeriod.BUTTON_TEXT.equals(button.message)) {
				return;
			}
		}

		int x = width / 2 - BUTTON_WIDTH / 2;
		int y = Math.min(height / 6 + 96 + 24, height - 24);

		if (x < 0 || y < 0) {
			return;
		}

		this.buttons.add(new ButtonWidget(1, x, y, BUTTON_WIDTH, BUTTON_HEIGHT, BypassPeriod.BUTTON_TEXT));
	}
}
