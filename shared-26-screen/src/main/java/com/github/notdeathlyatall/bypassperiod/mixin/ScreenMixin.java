package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassButtonHost;
import com.github.notdeathlyatall.bypassperiod.BypassConfig;
import com.github.notdeathlyatall.bypassperiod.BypassPeriod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket;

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
 * <p>Bypassing a pack prompt reports the pack as accepted and loaded without
 * downloading it, so a server that requires its pack does not disconnect the
 * player for declining. Dialogs are closed through the same path as Escape.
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
			this.bypassPeriod$acceptPack();
			this.bypassPeriod$leaveScreen();
			return;
		}

		if (BypassPeriod.isDialogScreen(this)) {
			// Same path as closing the dialog by hand: the previous screen is
			// restored and the dialog's own cancel action runs, if it has one.
			((Screen) (Object) this).onClose();
		}
	}

	/** Back to the screen the prompt covered, exactly like answering it. */
	@Unique
	private void bypassPeriod$leaveScreen() {
		Screen self = (Screen) (Object) this;
		Minecraft client = Minecraft.getInstance();
		Object parent = BypassPeriod.packParent();

		if (parent instanceof Screen && parent != self) {
			client.setScreenAndShow((Screen) parent);
			return;
		}

		self.onClose();
	}

	/**
	 * Tells the server the pack was accepted and applied. Nothing is downloaded
	 * and nothing is applied locally, which is the whole point: the connection
	 * continues and a required pack no longer ends in a disconnect.
	 */
	@Unique
	private void bypassPeriod$acceptPack() {
		UUID id = BypassPeriod.packId();
		ClientPacketListener connection = Minecraft.getInstance().getConnection();

		if (id == null || connection == null) {
			return;
		}

		connection.send(new ServerboundResourcePackPacket(id, ServerboundResourcePackPacket.Action.ACCEPTED));
		connection.send(new ServerboundResourcePackPacket(id, ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED));
	}
}
