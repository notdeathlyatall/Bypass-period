package com.github.notdeathlyatall.bypassperiod.mixin;

import com.github.notdeathlyatall.bypassperiod.BypassDecliner;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.gui.screens.ConfirmScreen;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Lets the shared screen code press "no" on any confirmation screen.
 *
 * <p>The server resource pack prompt is a ConfirmScreen subclass, and its
 * callback is what sends the DECLINED status and returns to the previous
 * screen, so nothing here duplicates vanilla connection handling.
 */
@Mixin(ConfirmScreen.class)
public abstract class ConfirmScreenMixin implements BypassDecliner {
	@Shadow
	@Final
	protected BooleanConsumer callback;

	@Override
	public void bypassPeriod$decline() {
		this.callback.accept(false);
	}
}
