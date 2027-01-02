package com.etheller.warsmash.parsers.fdf.frames;

import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;

/** 职责：展开弹出菜单时把菜单锚定到按钮下方，使菜单项可见可点。 */
public class PopupMenuFrameRunnable1 implements Runnable {

	private final PopupMenuFrame outer;

	public PopupMenuFrameRunnable1(final PopupMenuFrame outer) {
		this.outer = outer;
	}

	@Override
	public void run() {
		if (this.outer.popupMenuFrame != null) {
			final boolean show = !this.outer.popupMenuFrame.isVisible();
			if (show) {
				this.outer.popupMenuFrame.addSetPoint(
						new SetPoint(FramePoint.TOPLEFT, this.outer, FramePoint.BOTTOMLEFT, 0, 0));
				this.outer.popupMenuFrame.addSetPoint(
						new SetPoint(FramePoint.TOPRIGHT, this.outer, FramePoint.BOTTOMRIGHT, 0, 0));
			}
			this.outer.popupMenuFrame.setVisible(show);
		}
	}
}
