package net.warsmash.nio.util;


public class ExceptionListenerAnon201 implements ExceptionListener {
	public ExceptionListenerAnon201() {
	}

	@Override
	public void caught(final Exception e) {
			throw new RuntimeException(e);
			}
}
