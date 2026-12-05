package net.warsmash.nio.util;

public interface ExceptionListener {
	void caught(Exception e);

	ExceptionListener THROW_RUNTIME = new ExceptionListenerAnon201();
}
