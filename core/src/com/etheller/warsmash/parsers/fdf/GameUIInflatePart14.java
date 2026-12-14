package com.etheller.warsmash.parsers.fdf;

import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.frames.GlueButtonFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;

public class GameUIInflatePart14 {
	public GlueButtonFrame glueButtonFrame;
	public FrameDefinition frameDefinition;
	public boolean inDecorateFileNames;
	public UIFrame inflatedFrame;
	public final GameUI outer;
	public GameUIInflatePart14(final GameUI outer,
			final GlueButtonFrame glueButtonFrame,
			final FrameDefinition frameDefinition,
			final boolean inDecorateFileNames) {
		this.outer = outer;

		this.glueButtonFrame = glueButtonFrame;
		this.frameDefinition = frameDefinition;
		this.inDecorateFileNames = inDecorateFileNames;

	}

	public void run() {

									// 待办：本不该把自身重复放入 this.outer 映射两次，但目前确实如此
									// 因为通用分支之前已发生嵌套的 inflate 调用
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), glueButtonFrame);
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String controlPushedBackdropKey = frameDefinition.getString("ControlPushedBackdrop");
									final String controlDisabledBackdropKey = frameDefinition.getString("ControlDisabledBackdrop");
									final String controlMouseOverHighlightKey = frameDefinition.getString("ControlMouseOverHighlight");
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlBackdrop(inflatedChild);
										} else if (childDefinition.getName().equals(controlPushedBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlPushedBackdrop(inflatedChild);
										} else if (childDefinition.getName().equals(controlDisabledBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlDisabledBackdrop(inflatedChild);
										} else if (childDefinition.getName().equals(controlMouseOverHighlightKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											glueButtonFrame.setControlMouseOverHighlight(inflatedChild);
										}
									}
									inflatedFrame = glueButtonFrame;
	}
}
