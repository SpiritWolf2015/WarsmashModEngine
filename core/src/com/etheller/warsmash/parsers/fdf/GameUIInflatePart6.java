package com.etheller.warsmash.parsers.fdf;

import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.frames.ScrollBarFrame;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;

public class GameUIInflatePart6 {
	public FrameDefinition parentDefinitionIfAvailable;
	public boolean vertical;
	public UIFrame parent;
	public boolean inDecorateFileNames;
	public FrameDefinition frameDefinition;
	public Viewport viewport2;
	public UIFrame inflatedFrame;
	public final GameUI outer;
	public GameUIInflatePart6(final GameUI outer,
			final FrameDefinition parentDefinitionIfAvailable,
			final boolean vertical,
			final UIFrame parent,
			final boolean inDecorateFileNames,
			final FrameDefinition frameDefinition) {
		this.outer = outer;

		this.parentDefinitionIfAvailable = parentDefinitionIfAvailable;
		this.vertical = vertical;
		this.parent = parent;
		this.inDecorateFileNames = inDecorateFileNames;
		this.frameDefinition = frameDefinition;

	}

	public void run() {

									final boolean horizontal = frameDefinition.has("SliderLayoutHorizontal");

									final boolean decorateFileNames = frameDefinition.has("DecorateFileNames")
											|| ((parentDefinitionIfAvailable != null)
													&& parentDefinitionIfAvailable.has("DecorateFileNames"));
									final ScrollBarFrame scrollBarFrame = new ScrollBarFrame(frameDefinition.getName(), parent, vertical);

									final Float sliderMinValue = frameDefinition.getFloat("SliderMinValue");
									if (sliderMinValue != null) {
										scrollBarFrame.setMinValue(sliderMinValue.intValue());
									}
									final Float sliderMaxValue = frameDefinition.getFloat("SliderMaxValue");
									if (sliderMaxValue != null) {
										scrollBarFrame.setMaxValue(sliderMaxValue.intValue());
									}
									final Float sliderStepSize = frameDefinition.getFloat("SliderStepSize");
									if (sliderStepSize != null) {
										scrollBarFrame.setStepSize(sliderStepSize.intValue());
									}

									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String incButtonFrameKey = frameDefinition.getString("ScrollBarIncButtonFrame");
									final String decButtonFrameKey = frameDefinition.getString("ScrollBarDecButtonFrame");
									final String thumbButtonFrameKey = frameDefinition.getString("SliderThumbButtonFrame");
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											scrollBarFrame.setControlBackdrop(inflatedChild);
										} else if (childDefinition.getName().equals(incButtonFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.addSetPoint(new SetPoint(FramePoint.TOP, scrollBarFrame, FramePoint.TOP, 0, 0));
											scrollBarFrame.setIncButtonFrame(inflatedChild);
										} else if (childDefinition.getName().equals(decButtonFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild
													.addSetPoint(new SetPoint(FramePoint.BOTTOM, scrollBarFrame, FramePoint.BOTTOM, 0, 0));
											scrollBarFrame.setDecButtonFrame(inflatedChild);
										} else if (childDefinition.getName().equals(thumbButtonFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, scrollBarFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											scrollBarFrame.setThumbButtonFrame(inflatedChild);
											scrollBarFrame.setValue(this.outer, viewport2, 50);
										}
									}
									final Float sliderInitialValue = frameDefinition.getFloat("SliderInitialValue");
									if (sliderInitialValue != null) {
										scrollBarFrame.setValue(this.outer, viewport2, sliderInitialValue.intValue());
									}
									inflatedFrame = scrollBarFrame;
	}
}
