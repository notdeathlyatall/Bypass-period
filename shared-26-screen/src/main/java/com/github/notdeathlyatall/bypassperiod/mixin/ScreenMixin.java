package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassButtonHost;
import com.github.notdeathlyatall.bypassperiod.BypassDecliner;
import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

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
 * <p>Resource pack prompts are declined through the screen's own callback, so
 * the server receives a normal DECLINED status and the connection flow stays
 * vanilla. Dialogs are closed through the same path as Escape.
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
	protected abstract GuiEventListener addRenderableWidget(GuiEventListener widget);

	@Shadow
	public abstract List<? extends GuiEventListener> children();

	@Unique
	private Button bypassPeriod$button;

	@Inject(method = "init(II)V", at = @At("TAIL"))
	private void bypassPeriod$onInit(int width, int height, CallbackInfo ci) {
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

		Button button = Button.builder(
				Component.literal(BypassPeriod.BUTTON_TEXT),
				pressed -> this.bypassPeriod$onPress())
			.bounds(MARGIN, y, BUTTON_WIDTH, BUTTON_HEIGHT)
			.build();

		this.addRenderableWidget(button);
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
			((Screen) (Object) this).onClose();
		}
	}
}
