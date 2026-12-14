package com.etheller.warsmash.parsers.fdf;

import com.badlogic.gdx.graphics.Color;
import com.etheller.warsmash.parsers.fdf.datamodel.FrameDefinition;
import com.etheller.warsmash.parsers.fdf.datamodel.Vector4Definition;
import com.etheller.warsmash.parsers.fdf.frames.EditBoxFrame;
import com.etheller.warsmash.parsers.fdf.frames.StringFrame;
import com.etheller.warsmash.parsers.fdf.frames.UIFrame;

public class GameUIInflatePart15 {
	public UIFrame parent;
	public float editBorderSize;
	public FrameDefinition frameDefinition;
	public boolean inDecorateFileNames;
	public UIFrame inflatedFrame;
	public final GameUI outer;
	public GameUIInflatePart15(final GameUI outer,
			final UIFrame parent,
			final float editBorderSize,
			final FrameDefinition frameDefinition,
			final boolean inDecorateFileNames) {
		this.outer = outer;

		this.parent = parent;
		this.editBorderSize = editBorderSize;
		this.frameDefinition = frameDefinition;
		this.inDecorateFileNames = inDecorateFileNames;

	}

	public void run() {

									final Vector4Definition editCursorColorDefinition = frameDefinition.getVector4("EditCursorColor");
									Color editCursorColor;
									if (editCursorColorDefinition == null) {
										editCursorColor = Color.WHITE;
									} else {
										editCursorColor = new Color(editCursorColorDefinition.getX(), editCursorColorDefinition.getY(),
												editCursorColorDefinition.getZ(), editCursorColorDefinition.getW());
									}
									final EditBoxFrame editBoxFrame = new EditBoxFrame(frameDefinition.getName(), parent, editBorderSize,
											editCursorColor);
									// 待办：本不该把自身重复放入 this.outer 映射两次，但目前确实如此
									// 因为通用分支之前已发生嵌套的 inflate 调用
									// mapping
									this.outer.nameToFrame.put(frameDefinition.getName(), editBoxFrame);
									final String controlBackdropKey = frameDefinition.getString("ControlBackdrop");
									final String editTextFrameKey = frameDefinition.getString("EditTextFrame");
									for (final FrameDefinition childDefinition : frameDefinition.getInnerFrames()) {
										if (childDefinition.getName().equals(controlBackdropKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, editBoxFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											inflatedChild.setSetAllPoints(true);
											editBoxFrame.setControlBackdrop(inflatedChild);
										} else if (childDefinition.getName().equals(editTextFrameKey)) {
											final UIFrame inflatedChild = this.outer.inflate(childDefinition, editBoxFrame, frameDefinition,
													inDecorateFileNames || childDefinition.has("DecorateFileNames"));
											final StringFrame editTextFrame = (StringFrame) inflatedChild;
											inflatedChild.setSetAllPoints(true, editBorderSize);
											editBoxFrame.setEditTextFrame(editTextFrame);
											this.outer.setText(editTextFrame, "");
										}
									}
									inflatedFrame = editBoxFrame;
	}
}
