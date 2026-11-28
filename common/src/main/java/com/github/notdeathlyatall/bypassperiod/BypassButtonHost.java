package com.github.notdeathlyatall.bypassperiod;

/**
 * Implemented by the Screen mixin of every module.
 *
 * <p>Vanilla lays a screen out inside the call that opens it, so by the time the
 * packet handler knows the screen is a resource pack prompt it is too late for
 * an {@code init} hook. The packet handlers therefore attach the button through
 * this interface once the screen is fully laid out.
 */
public interface BypassButtonHost {
	void bypassPeriod$attachBypassButton();
}
