package com.etheller.warsmash.parsers.fdf;

import java.util.EnumSet;

import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.datamodel.ControlStyle;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.frames.MenuFrame;
import com.etheller.warsmash.parsers.fdf.frames.PopupMenuFrame;
import com.etheller.warsmash.parsers.fdf.frames.SetPoint;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;

public class GameUIInflatePart3 {
	public boolean inDecorateFileNames;
	public FrameDefinition frameDefinition;
	public PopupMenuFrame glueButtonFrame;
	public UIFrame inflatedFrame;
	public Viewport viewport2;
	public final GameUI outer;
	public GameUIInflatePart3(final GameUI outer,
			final boolean inDecorateFileNames,
			final FrameDefinition frameDefinition,
			final PopupMenuFrame glueButtonFrame) {
		this.outer = outer;

		this.inDecorateFileNames = inDecorateFileNames;
		this.frameDefinition = frameDefinition;
		this.glueButtonFrame = glueButtonFrame;

	}

	public void run() {

									// 待办：本不该把自身重复放入 this.outer 映射两次，但目前确实如此
									// 因为通用分支之前已发生嵌套的 inflate 调用
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), glueButtonFrame);

									final Float popupButtonInset = frameDefinition.getFloat("PopupButtonInset");
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String controlPushedBackdropKey = frameDefinition.getString("ControlPushedBackdrop");
									final String controlDisabledBackdropKey = frameDefinition.getString("ControlDisabledBackdrop");
									final String controlMouseOverHighlightKey = frameDefinition.getString("ControlMouseOverHighlight");
									final String buttonTextKey = frameDefinition.getString("PopupTitleFrame");
									final String popupArrowFrameKey = frameDefinition.getString("PopupArrowFrame");
									final String popupMenuFrameKey = frameDefinition.getString("PopupMenuFrame");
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
										} else if (childDefinition.getName().equals(buttonTextKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.addSetPoint(new SetPoint(FramePoint.LEFT, glueButtonFrame, FramePoint.LEFT,
													this.outer.convertX(viewport2, popupButtonInset), 0));
											glueButtonFrame.setButtonText(inflatedChild);
										} else if (childDefinition.getName().equals(popupArrowFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.addSetPoint(new SetPoint(FramePoint.RIGHT, glueButtonFrame, FramePoint.RIGHT,
													this.outer.convertX(viewport2, -popupButtonInset), 0));
											glueButtonFrame.setPopupArrowFrame(inflatedChild);
										} else if (childDefinition.getName().equals(popupMenuFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, glueButtonFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											this.outer.add(inflatedChild);
											inflatedChild.addSetPoint(
													new SetPoint(FramePoint.TOPLEFT, glueButtonFrame, FramePoint.BOTTOMLEFT, 0, 0));
											inflatedChild.addSetPoint(
													new SetPoint(FramePoint.TOPRIGHT, glueButtonFrame, FramePoint.BOTTOMRIGHT, 0, 0));
											if (inflatedChild instanceof MenuFrame) {
												((MenuFrame) inflatedChild).setOnClick(new GameUIAnon201(this.outer, glueButtonFrame));
											}
											glueButtonFrame.setPopupMenuFrame(inflatedChild);
										}
									}
									final String controlStyleString = frameDefinition.getString("ControlStyle");
									if (controlStyleString != null) {
										final EnumSet<ControlStyle> controlStyle = ControlStyle.parseControlStyle(controlStyleString);
										if (controlStyle.contains(ControlStyle.AUTOTRACK)
												&& controlStyle.contains(ControlStyle.HIGHLIGHTONMOUSEOVER)) {
											glueButtonFrame.setHighlightOnMouseOver(true);
										}
									}
									inflatedFrame = glueButtonFrame;
	}
}
