package com.github.notdeathlyatall.bypassperiod;

import java.lang.ref.WeakReference;

/**
 * Version-independent decisions shared by all four version modules.
 *
 * <p>Screens are matched by class name instead of by type so this code can be
 * compiled into 1.8.9, 1.12.2 and 26.x jars without depending on any Minecraft
 * or mapping class.
 */
public final class BypassPeriod {
	public static final String MOD_ID = "bypass-period";

	/** Label of the injected button, as required by the feature spec. */
	public static final String BUTTON_TEXT = "Bypass";

	/**
	 * Server dialog screens (1.21.9+). Only these exact classes get a button, so
	 * unrelated confirmations - including the dialog warning screen - are left
	 * alone.
	 */
	private static final String[] DIALOG_SCREENS = {
			"DialogScreen",
			"SimpleDialogScreen",
			"MultiActionDialogScreen",
			"MultiButtonDialogScreen",
			"ButtonListDialogScreen",
			"ColumnsDialogScreen",
			"DialogListDialogScreen",
			"ServerLinksDialogScreen"
	};

	/**
	 * The screens vanilla opens for a server resource pack prompt in 1.21.9+.
	 * Both extend ConfirmScreen, so the decline handling is shared.
	 */
	private static final String[] PACK_PROMPT_SCREENS = {
			"ConfirmServerResourcePackScreen",
			"PackConfirmScreen"
	};

	/**
	 * How long an announced pack prompt is considered current. Vanilla opens the
	 * prompt on the next client tick, so anything older than this is a pack that
	 * was accepted without a screen.
	 */
	private static final long PENDING_TIMEOUT_MS = 5000L;

	private static boolean packPromptPending;
	private static long packPromptAnnouncedAt;
	private static WeakReference<Object> packPromptScreen = new WeakReference<Object>(null);

	private BypassPeriod() {
	}

	/**
	 * A resource pack packet arrived. 1.8.9 and 1.12.2 build their prompt screen
	 * on the next client tick from a plain ConfirmScreen, which carries no hint
	 * that it is about a pack, so the packet handler announces it first.
	 */
	public static void announcePackPrompt() {
		packPromptPending = true;
		packPromptAnnouncedAt = System.currentTimeMillis();
	}

	/** Records the screen just opened by {@code MinecraftClient.setScreen}. */
	public static void trackOpenedScreen(Object screen, String screenClassName) {
		if (!packPromptPending) {
			return;
		}

		if (System.currentTimeMillis() - packPromptAnnouncedAt > PENDING_TIMEOUT_MS) {
			packPromptPending = false;
			return;
		}

		if (!"ConfirmScreen".equals(simpleName(screenClassName))) {
			return;
		}

		packPromptPending = false;
		packPromptScreen = new WeakReference<Object>(screen);
	}

	/** True while the same screen instance is still the announced pack prompt. */
	public static boolean isTrackedPackPrompt(Object screen) {
		return screen != null && packPromptScreen.get() == screen;
	}

	/** Pack prompt screens of 1.21.9+, which are recognisable by class name alone. */
	public static boolean isPackPromptScreen(String screenClassName) {
		String simpleName = simpleName(screenClassName);

		for (String prompt : PACK_PROMPT_SCREENS) {
			if (prompt.equals(simpleName)) {
				return true;
			}
		}

		return false;
	}

	public static boolean isDialogScreen(String screenClassName) {
		String simpleName = simpleName(screenClassName);

		for (String dialog : DIALOG_SCREENS) {
			if (dialog.equals(simpleName)) {
				return true;
			}
		}

		return false;
	}

	/** Drops the package and the outer class of nested screens. */
	public static String simpleName(String className) {
		if (className == null) {
			return "";
		}

		int separator = className.lastIndexOf('.');
		String simpleName = separator < 0 ? className : className.substring(separator + 1);
		// Nested screens are reported as Outer$Inner.
		int nested = simpleName.lastIndexOf('$');
		return nested < 0 ? simpleName : simpleName.substring(nested + 1);
	}
}
