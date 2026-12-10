package com.etheller.warsmash.viewer5.handlers.w3x.ui;
import java.util.EnumSet;

import com.etheller.warsmash.viewer5.handlers.w3x.SecondaryTag;
import com.etheller.warsmash.viewer5.handlers.w3x.rendersim.RenderUnitType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.CPlayerColor;

public class MeleeUISetCinematicScenePart1 {
	public RenderUnitType unitTypeData;
	public String text;
	public float voiceoverDuration;
	public float sceneDuration;
	public CPlayerColor color;
	public final MeleeUI outer;
	public MeleeUISetCinematicScenePart1(final MeleeUI outer, final RenderUnitType unitTypeData,
		final String text, final float voiceoverDuration, final float sceneDuration, final CPlayerColor color) {
		this.outer = outer;
		this.unitTypeData = unitTypeData;
		this.text = text;
		this.voiceoverDuration = voiceoverDuration;
		this.sceneDuration = sceneDuration;
		this.color = color;

	}

	public void run() {

			this.outer.rootFrame.setText(this.outer.cinematicDialogueText, text);
			this.outer.cinematicPortrait.setCinematicTalkingHead(
					unitTypeData == null ? null : unitTypeData.getPortraitModel(), color.getHandleId(),
					unitTypeData == null ? EnumSet.noneOf(SecondaryTag.class) : unitTypeData.getRequiredAnimationNames(),
						sceneDuration);
			this.outer.cinematicPortrait.talk(null, voiceoverDuration);
	}
}
