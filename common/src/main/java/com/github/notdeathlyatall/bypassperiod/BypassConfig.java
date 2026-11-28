package com.github.notdeathlyatall.bypassperiod;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.LinkedHashSet;

/**
 * The mod's configuration, stored as a plain properties file in the Fabric
 * config directory.
 *
 * <p>Kept deliberately free of Minecraft and Fabric API types so every version
 * module, from 1.8.9 to 26.3, can compile the same file. Each protection reads
 * its own toggle through this class at the moment it runs, so changing a value
 * takes effect immediately without a restart.
 */
public final class BypassConfig {
	public static final BypassConfig INSTANCE = new BypassConfig();

	public static final String FILE_NAME = "bypass-period.properties";

	public static final String SPOOF_VANILLA = "spoof-vanilla";
	public static final String BRAND_NAME = "brand-name";
	public static final String CHANNEL_SPOOFING = "channel-spoofing";
	public static final String KNOWN_PACK_FILTERING = "known-pack-filtering";
	public static final String BLOCK_LOCAL_URLS = "block-local-urls";
	public static final String ISOLATE_PACK_CACHE = "isolate-pack-cache";
	public static final String BYPASS_SERVER_PACKS = "bypass-server-packs";
	public static final String BLOCK_TELEMETRY = "block-telemetry";
	public static final String CHAT_SIGNING = "chat-signing";
	public static final String MOD_WHITELIST = "mod-whitelist";

	public static final String CHAT_VANILLA = "vanilla";
	public static final String CHAT_NEVER = "never";

	/** Boolean toggles, in the order the config screen lists them. */
	public static final List<String> BOOLEAN_OPTIONS = Collections.unmodifiableList(Arrays.asList(
			SPOOF_VANILLA,
			CHANNEL_SPOOFING,
			KNOWN_PACK_FILTERING,
			BLOCK_LOCAL_URLS,
			ISOLATE_PACK_CACHE,
			BYPASS_SERVER_PACKS,
			BLOCK_TELEMETRY));

	private static final Properties DEFAULTS = new Properties();

	static {
		// "spoof-vanilla" only renames the client brand. Channel filtering and
		// known-pack stripping are off by default because both can change how a
		// modded server negotiates with the client.
		DEFAULTS.setProperty(SPOOF_VANILLA, "true");
		DEFAULTS.setProperty(BRAND_NAME, "vanilla");
		DEFAULTS.setProperty(CHANNEL_SPOOFING, "false");
		DEFAULTS.setProperty(KNOWN_PACK_FILTERING, "false");
		DEFAULTS.setProperty(BLOCK_LOCAL_URLS, "true");
		// Off by default: this one moves where Minecraft reads resource packs from.
		DEFAULTS.setProperty(ISOLATE_PACK_CACHE, "false");
		DEFAULTS.setProperty(BYPASS_SERVER_PACKS, "true");
		DEFAULTS.setProperty(BLOCK_TELEMETRY, "true");
		DEFAULTS.setProperty(CHAT_SIGNING, CHAT_VANILLA);
		DEFAULTS.setProperty(MOD_WHITELIST, "");
	}

	private final Properties values = new Properties();
	private final Set<String> whitelist = new LinkedHashSet<String>();
	private File file;

	private BypassConfig() {
		this.values.putAll(DEFAULTS);
	}

	/* ---------------------------------------------------------------- storage */

	/**
	 * Reads the file from {@code configDir}, creating it with the defaults when
	 * it does not exist yet so the toggles are discoverable without the GUI.
	 */
	public synchronized void load(File configDir) {
		if (configDir != null) {
			if (!configDir.exists()) {
				configDir.mkdirs();
			}

			this.file = new File(configDir, FILE_NAME);
		}

		if (this.file != null && this.file.isFile()) {
			InputStream in = null;

			try {
				in = new FileInputStream(this.file);
				this.values.load(in);
			} catch (IOException ignored) {
				// A broken file falls back to the defaults rather than stopping
				// the client from starting.
			} finally {
				close(in);
			}
		}

		for (String key : DEFAULTS.stringPropertyNames()) {
			if (!this.values.containsKey(key)) {
				this.values.setProperty(key, DEFAULTS.getProperty(key));
			}
		}

		rebuildWhitelist();
		save();
	}

	public synchronized void save() {
		if (this.file == null) {
			return;
		}

		OutputStream out = null;

		try {
			out = new FileOutputStream(this.file);
			this.values.store(out, "Bypass Period - every protection below can be toggled in Mod Menu");
		} catch (IOException ignored) {
			// Losing a settings write must never take the game down.
		} finally {
			close(out);
		}
	}

	private static void close(java.io.Closeable closeable) {
		if (closeable != null) {
			try {
				closeable.close();
			} catch (IOException ignored) {
				// Nothing useful to do here.
			}
		}
	}

	/* ----------------------------------------------------------------- access */

	public synchronized boolean getBoolean(String key) {
		return Boolean.parseBoolean(this.values.getProperty(key, DEFAULTS.getProperty(key, "false")));
	}

	public synchronized void setBoolean(String key, boolean value) {
		this.values.setProperty(key, Boolean.toString(value));
		save();
	}

	public synchronized void toggleBoolean(String key) {
		setBoolean(key, !getBoolean(key));
	}

	public synchronized String getString(String key) {
		return this.values.getProperty(key, DEFAULTS.getProperty(key, ""));
	}

	public synchronized void setString(String key, String value) {
		this.values.setProperty(key, value == null ? "" : value);
		save();
	}

	/* ------------------------------------------------------------ the toggles */

	public boolean spoofVanilla() {
		return getBoolean(SPOOF_VANILLA);
	}

	public String brandName() {
		String name = getString(BRAND_NAME).trim();
		return name.isEmpty() ? "vanilla" : name;
	}

	public boolean channelSpoofing() {
		return getBoolean(CHANNEL_SPOOFING);
	}

	public boolean knownPackFiltering() {
		return getBoolean(KNOWN_PACK_FILTERING);
	}

	public boolean blockLocalUrls() {
		return getBoolean(BLOCK_LOCAL_URLS);
	}

	public boolean isolatePackCache() {
		return getBoolean(ISOLATE_PACK_CACHE);
	}

	public boolean bypassServerPacks() {
		return getBoolean(BYPASS_SERVER_PACKS);
	}

	public boolean blockTelemetry() {
		return getBoolean(BLOCK_TELEMETRY);
	}

	public boolean suppressChatSigning() {
		return CHAT_NEVER.equalsIgnoreCase(getString(CHAT_SIGNING).trim());
	}

	/** Cycles {@code vanilla -> never -> vanilla} for the chat signing button. */
	public synchronized String cycleChatSigning() {
		String next = suppressChatSigning() ? CHAT_VANILLA : CHAT_NEVER;
		this.values.setProperty(CHAT_SIGNING, next);
		save();
		return next;
	}

	/* --------------------------------------------------------------- whitelist */

	/** Channel or mod ids that are never filtered, comma separated. */
	public synchronized void setWhitelist(String csv) {
		this.values.setProperty(MOD_WHITELIST, csv == null ? "" : csv);
		rebuildWhitelist();
		save();
	}

	public synchronized String whitelistCsv() {
		return getString(MOD_WHITELIST);
	}

	public synchronized boolean isWhitelisted(String channel) {
		if (channel == null) {
			return false;
		}

		String id = channel.toLowerCase(Locale.ROOT);

		for (String entry : this.whitelist) {
			if (entry.endsWith("*")) {
				if (id.startsWith(entry.substring(0, entry.length() - 1))) {
					return true;
				}
			} else if (id.equals(entry) || id.startsWith(entry + ":")) {
				return true;
			}
		}

		return false;
	}

	private void rebuildWhitelist() {
		this.whitelist.clear();
		String csv = this.values.getProperty(MOD_WHITELIST, "");

		for (String part : csv.split(",")) {
			String entry = part.trim().toLowerCase(Locale.ROOT);

			if (!entry.isEmpty()) {
				this.whitelist.add(entry);
			}
		}
	}

	/* ------------------------------------------------------------------ labels */

	/** Human readable name of an option, used by the config screen. */
	public static String label(String key) {
		if (SPOOF_VANILLA.equals(key)) {
			return "Spoof as vanilla";
		}
		if (CHANNEL_SPOOFING.equals(key)) {
			return "Channel spoofing";
		}
		if (KNOWN_PACK_FILTERING.equals(key)) {
			return "Known-pack filtering";
		}
		if (BLOCK_LOCAL_URLS.equals(key)) {
			return "Block local pack URLs";
		}
		if (ISOLATE_PACK_CACHE.equals(key)) {
			return "Isolate pack cache";
		}
		if (BYPASS_SERVER_PACKS.equals(key)) {
			return "Bypass server packs";
		}
		if (BLOCK_TELEMETRY.equals(key)) {
			return "Block telemetry";
		}
		if (CHAT_SIGNING.equals(key)) {
			return "Chat signing";
		}

		return key;
	}

	/** Current value of an option as shown on its button. */
	public String valueLabel(String key) {
		if (CHAT_SIGNING.equals(key)) {
			return suppressChatSigning() ? "Never" : "Vanilla";
		}

		return getBoolean(key) ? "On" : "Off";
	}

	/** Snapshot of every option, handy for the README and for debugging. */
	public synchronized List<String> describe() {
		List<String> lines = new ArrayList<String>();

		for (String key : BOOLEAN_OPTIONS) {
			lines.add(key + " = " + getBoolean(key));
		}

		lines.add(CHAT_SIGNING + " = " + getString(CHAT_SIGNING));
		lines.add(BRAND_NAME + " = " + brandName());
		lines.add(MOD_WHITELIST + " = " + whitelistCsv());
		return lines;
	}
}
