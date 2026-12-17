package com.hiveworkshop.json;

import java.io.IOException;

/** 职责：按调用次数抛出 IOException 的 Appendable，用于验证写出器把 IO 失败转成 JSONException。 */
public class FailingAppendable implements Appendable {
	private final StringBuilder accepted = new StringBuilder();
	private final int failureCall;
	private int calls;

	public FailingAppendable(final int failureCall) {
		this.failureCall = failureCall;
	}

	public int getCalls() {
		return this.calls;
	}

	public String getAccepted() {
		return this.accepted.toString();
	}

	@Override
	public Appendable append(final CharSequence csq) throws IOException {
		return this.append(csq, 0, csq.length());
	}

	@Override
	public Appendable append(final CharSequence csq, final int start, final int end) throws IOException {
		this.calls += 1;
		if (this.calls == this.failureCall) {
			throw new IOException("append failed");
		}
		this.accepted.append(csq, start, end);
		return this;
	}

	@Override
	public Appendable append(final char c) throws IOException {
		this.calls += 1;
		if (this.calls == this.failureCall) {
			throw new IOException("append failed");
		}
		this.accepted.append(c);
		return this;
	}
}
