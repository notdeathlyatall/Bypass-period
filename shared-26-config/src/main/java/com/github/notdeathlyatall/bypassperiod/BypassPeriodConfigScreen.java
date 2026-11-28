package com.github.notdeathlyatall.bypassperiod;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The Mod Menu config screen for 26.x.
 *
 * <p>Like the other families, every option is a button that flips on click and
 * saves immediately; the greyed-out buttons act as labels.
 */
public class BypassPeriodConfigScreen extends Screen {
	private static final int COLUMNS = 2;
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;
	private static final int GAP = 8;

	private final Screen parent;

	public BypassPeriodConfigScreen(Screen parent) {
		super(Component.literal("Bypass Period"));
		this.parent = parent;
	}

	private static List<String> optionKeys() {
		List<String> keys = new ArrayList<String>(BypassConfig.BOOLEAN_OPTIONS);
		keys.add(BypassConfig.CHAT_SIGNING);
		return keys;
	}

	private static Component label(String key) {
		return Component.literal(BypassConfig.label(key) + ": " + BypassConfig.INSTANCE.valueLabel(key));
	}

	@Override
	protected void init() {
		int width = this.width;
		int height = this.height;
		List<String> keys = optionKeys();
		int startX = width / 2 - (COLUMNS * BUTTON_WIDTH + GAP) / 2;
		int startY = 44;

		Button header = Button.builder(Component.literal("Bypass Period"), b -> {
		}).bounds(width / 2 - 100, 18, 200, BUTTON_HEIGHT).build();
		header.active = false;
		this.addRenderableWidget(header);

		for (int i = 0; i < keys.size(); i++) {
			final String key = keys.get(i);

			Button button = Button.builder(label(key), b -> {
				if (BypassConfig.CHAT_SIGNING.equals(key)) {
					BypassConfig.INSTANCE.cycleChatSigning();
				} else {
					BypassConfig.INSTANCE.toggleBoolean(key);
				}

				b.setMessage(label(key));
			}).bounds(
					startX + (i % COLUMNS) * (BUTTON_WIDTH + GAP),
					startY + (i / COLUMNS) * (BUTTON_HEIGHT + 6),
					BUTTON_WIDTH,
					BUTTON_HEIGHT).build();

			this.addRenderableWidget(button);
		}

		Button hint = Button.builder(
				Component.literal("Whitelist: mod-whitelist in " + BypassConfig.FILE_NAME), b -> {
				}).bounds(width / 2 - 150, height - 52, 300, BUTTON_HEIGHT).build();
		hint.active = false;
		this.addRenderableWidget(hint);

		this.addRenderableWidget(Button.builder(Component.literal("Done"), b -> this.onClose())
				.bounds(width / 2 - 60, height - 28, 120, BUTTON_HEIGHT).build());
	}

	@Override
	public void onClose() {
		this.minecraft.setScreenAndShow(this.parent);
	}
}
