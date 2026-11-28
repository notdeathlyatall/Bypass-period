package com.github.notdeathlyatall.bypassperiod;

/**
 * Implemented by the ConfirmScreen mixin of the 1.21.9+ modules so the shared
 * screen code can decline a resource pack prompt the same way the vanilla
 * "no" button does, without reaching into screen internals.
 */
public interface BypassDecliner {
	void bypassPeriod$decline();
}
