package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassButtonHost;
import com.github.notdeathlyatall.bypassperiod.BypassDecliner;
import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Adds the Bypass button to a screen that has been marked as a resource pack
 * prompt or a server dialog.
 *
 * <p>Shared by the 1.21.1 to 1.21.10 modules, which all still use
 * {@code Screen#init(MinecraftClient, int, int)} and {@code addDrawableChild}.
 *
 * <p>Resource pack prompts are declined through the screen's own callback, so
 * the server receives a normal DECLINED status and the connection flow stays
 * vanilla. Dialogs (1.21.6+) are closed through the same path as Escape.
 */
@Mixin(Screen.class)
public abstract class ScreenMixin implements BypassButtonHost {
	private static final int BUTTON_WIDTH = 80;
	private static final int BUTTON_HEIGHT = 20;
	private static final int MARGIN = 6;

	@Shadow
	public int width;

	@Shadow
	public int height;

	@Shadow
	protected abstract Element addDrawableChild(Element drawable);

	@Shadow
	public abstract List<? extends Element> children();

	@Unique
	private ButtonWidget bypassPeriod$button;

	@Inject(method = "init(Lnet/minecraft/client/MinecraftClient;II)V", at = @At("TAIL"))
	private void bypassPeriod$onInit(MinecraftClient client, int width, int height, CallbackInfo ci) {
		this.bypassPeriod$attachBypassButton();
	}

	@Override
	public void bypassPeriod$attachBypassButton() {
		if (!BypassPeriod.isPackScreen(this) && !BypassPeriod.isDialogScreen(this)) {
			return;
		}

		int y = Math.max(MARGIN, this.height - BUTTON_HEIGHT - MARGIN);

		// Re-layouts of the same screen keep the widget; only its position changes.
		if (this.bypassPeriod$button != null && this.children().contains(this.bypassPeriod$button)) {
			this.bypassPeriod$button.setY(y);
			return;
		}

		ButtonWidget button = ButtonWidget.builder(
				Text.literal(BypassPeriod.BUTTON_TEXT),
				pressed -> this.bypassPeriod$onPress())
			.dimensions(MARGIN, y, BUTTON_WIDTH, BUTTON_HEIGHT)
			.build();

		this.addDrawableChild(button);
		this.bypassPeriod$button = button;
	}

	@Unique
	private void bypassPeriod$onPress() {
		if (BypassPeriod.isPackScreen(this)) {
			if (this instanceof BypassDecliner) {
				((BypassDecliner) this).bypassPeriod$decline();
			}

			return;
		}

		if (BypassPeriod.isDialogScreen(this)) {
			// Same path as closing the dialog by hand: the previous screen is
			// restored and the dialog's own cancel action runs, if it has one.
			((Screen) (Object) this).close();
		}
	}
}
