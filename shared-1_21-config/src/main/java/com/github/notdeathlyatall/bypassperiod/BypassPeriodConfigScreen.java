package com.github.notdeathlyatall.bypassperiod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * The Mod Menu config screen for 1.21.1 to 1.21.10.
 *
 * <p>Every option is a button that flips on click and saves straight away, so
 * there is no apply step to forget. The two greyed-out buttons are labels: that
 * keeps the screen free of version-specific text drawing.
 */
public class BypassPeriodConfigScreen extends Screen {
	private static final int COLUMNS = 2;
	private static final int BUTTON_WIDTH = 150;
	private static final int BUTTON_HEIGHT = 20;
	private static final int GAP = 8;

	private final Screen parent;

	public BypassPeriodConfigScreen(Screen parent) {
		super(Text.literal("Bypass Period"));
		this.parent = parent;
	}

	private static List<String> optionKeys() {
		List<String> keys = new ArrayList<String>(BypassConfig.BOOLEAN_OPTIONS);
		keys.add(BypassConfig.CHAT_SIGNING);
		return keys;
	}

	private static Text label(String key) {
		return Text.literal(BypassConfig.label(key) + ": " + BypassConfig.INSTANCE.valueLabel(key));
	}

	@Override
	protected void init() {
		List<String> keys = optionKeys();
		int startX = this.width / 2 - (COLUMNS * BUTTON_WIDTH + GAP) / 2;
		int startY = 44;

		ButtonWidget header = ButtonWidget.builder(Text.literal("Bypass Period"), b -> {
		}).dimensions(this.width / 2 - 100, 18, 200, BUTTON_HEIGHT).build();
		header.active = false;
		this.addDrawableChild(header);

		for (int i = 0; i < keys.size(); i++) {
			final String key = keys.get(i);

			ButtonWidget button = ButtonWidget.builder(label(key), b -> {
				if (BypassConfig.CHAT_SIGNING.equals(key)) {
					BypassConfig.INSTANCE.cycleChatSigning();
				} else {
					BypassConfig.INSTANCE.toggleBoolean(key);
				}

				b.setMessage(label(key));
			}).dimensions(
					startX + (i % COLUMNS) * (BUTTON_WIDTH + GAP),
					startY + (i / COLUMNS) * (BUTTON_HEIGHT + 6),
					BUTTON_WIDTH,
					BUTTON_HEIGHT).build();

			this.addDrawableChild(button);
		}

		ButtonWidget hint = ButtonWidget.builder(
				Text.literal("Whitelist: mod-whitelist in " + BypassConfig.FILE_NAME), b -> {
				}).dimensions(this.width / 2 - 150, this.height - 52, 300, BUTTON_HEIGHT).build();
		hint.active = false;
		this.addDrawableChild(hint);

		this.addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close())
				.dimensions(this.width / 2 - 60, this.height - 28, 120, BUTTON_HEIGHT).build());
	}

	@Override
	public void close() {
		this.client.setScreen(this.parent);
	}
}
