package com.etheller.warsmash.parsers.fdf.frames;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.parsers.fdf.frames.MenuFrameMenuClickListener;

public class PopupMenuFrame extends GlueTextButtonFrame {
	private UIFrame popupArrowFrame;
	UIFrame popupMenuFrame;
	private MenuFrameMenuClickListener menuClickListener;

	public PopupMenuFrame(final String name, final UIFrame parent) {
		super(name, parent);
		setOnClick(new PopupMenuFrameRunnable1(this));
	}

	public UIFrame getPopupTitleFrame() {
		return getButtonText();
	}

	public void setPopupArrowFrame(final UIFrame popupArrowFrame) {
		this.popupArrowFrame = popupArrowFrame;
	}

	public void setPopupMenuFrame(final UIFrame popupMenuFrame) {
		this.popupMenuFrame = popupMenuFrame;
		popupMenuFrame.setVisible(false);
	}

	public UIFrame getPopupMenuFrame() {
		return this.popupMenuFrame;
	}

	@Override
	protected void innerPositionBounds(final GameUI gameUI, final Viewport viewport) {
		super.innerPositionBounds(gameUI, viewport);
		if (this.popupArrowFrame != null) {
			this.popupArrowFrame.positionBounds(gameUI, viewport);
		}
		if (this.popupMenuFrame != null) {
			this.popupMenuFrame.positionBounds(gameUI, viewport);
		}
	}

	// 待办：我们不处理弹出菜单帧的渲染等逻辑，因为
	// 它是作为 GameUI 的子帧生成的。对它调用位置边界计算
	// 是一种权宜写法，因为我还没有锚点依赖系统，
	// 也就是说，否则父帧会对它调用 "positionBounds"
	// (the GameUI) without first calling on the stuff it depends on (i.e.
	// 是"这个" PopupMenuFrame 实例，而不是其中被命名的子帧
	// this.popupMenuFrame of type MenuFrame)

	@Override
	protected void internalRender(final SpriteBatch batch, final BitmapFont baseFont, final GlyphLayout glyphLayout) {
		super.internalRender(batch, baseFont, glyphLayout);
		if (this.popupArrowFrame != null) {
			this.popupArrowFrame.render(batch, baseFont, glyphLayout);
		}
	}

	public void onClickItem(final int button, final int menuItemIndex) {
		onClick(button);
		if (this.menuClickListener != null) {
			this.menuClickListener.onClick(button, menuItemIndex);
		}
	}

	public void setMenuClickListener(final MenuFrameMenuClickListener menuClickListener) {
		this.menuClickListener = menuClickListener;
	}

}
