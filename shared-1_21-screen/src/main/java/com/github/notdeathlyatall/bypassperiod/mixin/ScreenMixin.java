package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassButtonHost;
import com.github.notdeathlyatall.bypassperiod.BypassConfig;
import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.c2s.common.ResourcePackStatusC2SPacket;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.UUID;

/**
 * Adds the Bypass button to a screen that has been marked as a resource pack
 * prompt or a server dialog.
 *
 * <p>Shared by the 1.21.1 to 1.21.10 modules, which all still use
 * {@code Screen#init(MinecraftClient, int, int)} and {@code addDrawableChild}.
 *
 * <p>Bypassing a pack prompt reports the pack as accepted and loaded without
 * downloading it, so a server that requires its pack does not disconnect the
 * player for declining. Dialogs (1.21.6+) are closed through the same path as
 * Escape.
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
		boolean pack = BypassPeriod.isPackScreen(this);

		if (!pack && !BypassPeriod.isDialogScreen(this)) {
			return;
		}

		// "Bypass Server Pack Requirement" off means pack prompts behave exactly
		// like vanilla: the button is simply not offered.
		if (pack && !BypassConfig.INSTANCE.bypassServerPacks()) {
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
			this.bypassPeriod$acceptPack();
			this.bypassPeriod$leaveScreen();
			return;
		}

		if (BypassPeriod.isDialogScreen(this)) {
			// Same path as closing the dialog by hand: the previous screen is
			// restored and the dialog's own cancel action runs, if it has one.
			((Screen) (Object) this).close();
		}
	}

	/** Back to the screen the prompt covered, exactly like answering it. */
	@Unique
	private void bypassPeriod$leaveScreen() {
		Screen self = (Screen) (Object) this;
		MinecraftClient client = MinecraftClient.getInstance();
		Object parent = BypassPeriod.packParent();

		if (parent instanceof Screen && parent != self) {
			client.setScreen((Screen) parent);
			return;
		}

		self.close();
	}

	/**
	 * Tells the server the pack was accepted and applied. Nothing is downloaded
	 * and nothing is applied locally, which is the whole point: the connection
	 * continues and a required pack no longer ends in a disconnect.
	 */
	@Unique
	private void bypassPeriod$acceptPack() {
		UUID id = BypassPeriod.packId();
		ClientPlayNetworkHandler handler = MinecraftClient.getInstance().getNetworkHandler();

		if (id == null || handler == null) {
			return;
		}

		handler.sendPacket(new ResourcePackStatusC2SPacket(id, ResourcePackStatusC2SPacket.Status.ACCEPTED));
		handler.sendPacket(new ResourcePackStatusC2SPacket(id, ResourcePackStatusC2SPacket.Status.SUCCESSFULLY_LOADED));
	}
}
