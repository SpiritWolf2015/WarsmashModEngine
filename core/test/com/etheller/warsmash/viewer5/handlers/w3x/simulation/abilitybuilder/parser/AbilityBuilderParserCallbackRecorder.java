package com.etheller.warsmash.viewer5.handlers.w3x.simulation.abilitybuilder.parser;

import java.util.ArrayList;
import java.util.List;

/** 职责：以具名顶层类记录 ability builder 文件载入回调的次数与载荷。 */
public class AbilityBuilderParserCallbackRecorder implements AbilityBuilderFileListener {

	private final List<AbilityBuilderParser> behaviors = new ArrayList<>();

	@Override
	public void callback(final AbilityBuilderParser behavior) {
		this.behaviors.add(behavior);
	}

	public List<AbilityBuilderParser> getBehaviors() {
		return this.behaviors;
	}

	public int getCallbackCount() {
		return this.behaviors.size();
	}
}
