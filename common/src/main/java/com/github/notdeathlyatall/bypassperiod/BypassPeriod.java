package com.github.notdeathlyatall.bypassperiod;

import java.lang.ref.WeakReference;
import java.net.InetAddress;
import java.net.URI;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Version-independent bookkeeping shared by every version module.
 *
 * <p>The mod has to know which screen it is looking at without comparing class
 * names: at runtime Minecraft classes are obfuscated or intermediary, so their
 * names carry no meaning. Instead the packet handlers mark the screen vanilla
 * opened for a resource pack request or a server dialog, and the screen mixins
 * only compare object identity.
 */
public final class BypassPeriod {
	public static final String MOD_ID = "bypass-period";

	/** Label of the injected button, as required by the feature spec. */
	public static final String BUTTON_TEXT = "Bypass";

	/** Dotted quad or a colon-separated literal, i.e. something that needs no DNS. */
	private static final Pattern IP_LITERAL = Pattern.compile("^[0-9.]+$|^[0-9a-fA-F:.]+$");

	/** Names that can only resolve inside the player's own network. */
	private static final String[] LOCAL_SUFFIXES = {
			".localhost", ".local", ".internal", ".lan", ".home", ".localdomain"
	};

	/**
	 * How long an announced pack prompt is considered current. 1.8.9 and 1.12.2
	 * build the prompt on the next client tick, so anything older than this is a
	 * pack that was handled without a prompt.
	 */
	private static final long PENDING_TIMEOUT_MS = 5000L;

	private static boolean packPromptPending;
	private static long packPromptAnnouncedAt;
	private static WeakReference<Object> packScreen = new WeakReference<Object>(null);
	private static UUID packId;
	private static WeakReference<Object> packParent = new WeakReference<Object>(null);
	private static WeakReference<Object> dialogScreen = new WeakReference<Object>(null);

	private BypassPeriod() {
	}

	/**
	 * A resource pack packet arrived. Only used by 1.8.9 and 1.12.2, which show
	 * the prompt one tick later instead of inside the packet handler.
	 */
	public static void announcePackPrompt() {
		packPromptPending = true;
		packPromptAnnouncedAt = System.currentTimeMillis();
	}

	/** 1.8.9 / 1.12.2: the screen vanilla opened right after the announcement. */
	public static void trackConfirmScreen(Object screen) {
		if (!packPromptPending) {
			return;
		}

		packPromptPending = false;

		if (System.currentTimeMillis() - packPromptAnnouncedAt <= PENDING_TIMEOUT_MS) {
			trackPackScreen(screen, null, null);
		}
	}

	/** The configuration every protection reads its toggle from. */
	public static BypassConfig config() {
		return BypassConfig.INSTANCE;
	}

	/**
	 * True when a resource pack URL points at the player's own machine or at a
	 * private network. Used by the "Block local pack URLs" toggle: a server that
	 * pushes a pack from {@code 192.168.x.x} or {@code localhost} is either
	 * broken or trying to make the client fetch something it should not.
	 *
	 * <p>Only literals and reserved names are resolved; a normal host name is
	 * never looked up here because that would block the network thread on DNS.
	 */
	public static boolean isLocalOrPrivateUrl(String url) {
		if (url == null || url.isEmpty()) {
			return false;
		}

		try {
			String host = new URI(url.trim()).getHost();

			if (host == null) {
				return false;
			}

			host = host.toLowerCase(Locale.ROOT);

			if (host.startsWith("[") && host.endsWith("]")) {
				host = host.substring(1, host.length() - 1);
			}

			if ("localhost".equals(host) || "0.0.0.0".equals(host) || "::1".equals(host) || "::".equals(host)) {
				return true;
			}

			for (String suffix : LOCAL_SUFFIXES) {
				if (host.endsWith(suffix)) {
					return true;
				}
			}

			if (!IP_LITERAL.matcher(host).matches()) {
				return false;
			}

			InetAddress address = InetAddress.getByName(host);
			return address.isAnyLocalAddress()
					|| address.isLoopbackAddress()
					|| address.isLinkLocalAddress()
					|| address.isSiteLocalAddress()
					|| address.isMulticastAddress();
		} catch (Exception ignored) {
			return false;
		}
	}

	/**
	 * Marks the prompt and remembers which pack it is about, so the button can
	 * answer the server without going through vanilla's decline path.
	 */
	public static void trackPackScreen(Object screen, UUID id, Object parent) {
		if (screen != null) {
			packScreen = new WeakReference<Object>(screen);
		}

		if (id != null) {
			packId = id;
		}

		packParent = new WeakReference<Object>(parent);
	}

	/**
	 * The screen that was open before the prompt replaced it. Bypassing puts it
	 * back, the same way the vanilla answer does.
	 */
	public static Object packParent() {
		return packParent.get();
	}

	/** The pack the marked prompt is asking about, or null if there is none. */
	public static UUID packId() {
		return packId;
	}

	public static void trackDialogScreen(Object screen) {
		if (screen != null) {
			dialogScreen = new WeakReference<Object>(screen);
		}
	}

	/** True while this exact screen instance is the marked resource pack prompt. */
	public static boolean isPackScreen(Object screen) {
		return screen != null && packScreen.get() == screen;
	}

	/** True while this exact screen instance is the marked server dialog. */
	public static boolean isDialogScreen(Object screen) {
		return screen != null && dialogScreen.get() == screen;
	}

	/**
	 * Attaches the button to a screen that was just marked. Vanilla lays the
	 * screen out inside the call that opens it, so the packet handlers have to
	 * add the button themselves once the screen is complete.
	 */
	public static void attach(Object screen) {
		if (screen instanceof BypassButtonHost) {
			((BypassButtonHost) screen).bypassPeriod$attachBypassButton();
		}
	}
}
