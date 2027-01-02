package com.etheller.warsmash.parsers.fdf.frames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Map;

import com.etheller.warsmash.parsers.fdf.datamodel.FramePoint;
import com.etheller.warsmash.parsers.fdf.datamodel.FramePointAssignment;

import org.junit.jupiter.api.Test;

/** 职责：验证弹出菜单展开时锚定到按钮下方、可见性切换与锚点不累积。 */
public class PopupMenuFrameRunnable1ContractTest {

	@Test
	public void expansionAnchorsMenuBelowTheButtonWithoutAccumulating() throws Exception {
		final PopupMenuFrame popup = new PopupMenuFrame("NameMenu", null);
		final MenuFrame menu = new MenuFrame("NamePopupMenuMenu", popup);
		popup.setPopupMenuFrame(menu);
		final Runnable toggle = new PopupMenuFrameRunnable1(popup);
		final Field assignmentsField = AbstractRenderableFrame.class.getDeclaredField("framePointToAssignment");
		assignmentsField.setAccessible(true);
		final Map<?, ?> assignments = (Map<?, ?>) assignmentsField.get(menu);
		assertFalse(menu.isVisible(), "the menu starts hidden");
		assertEquals(0, assignments.size(), "no anchors before the first expansion");

		toggle.run();
		assertTrue(menu.isVisible(), "the first toggle expands the menu");
		assertEquals(2, assignments.size(), "the menu is anchored at both bottom corners");
		assertTrue(assignments.containsKey(FramePoint.TOPLEFT), "the top-left corner is anchored");
		assertTrue(assignments.containsKey(FramePoint.TOPRIGHT), "the top-right corner is anchored");
		assertEquals(FramePoint.BOTTOMLEFT,
				((FramePointAssignment) assignments.get(FramePoint.TOPLEFT)).getOtherPoint());
		assertEquals(FramePoint.BOTTOMRIGHT,
				((FramePointAssignment) assignments.get(FramePoint.TOPRIGHT)).getOtherPoint());

		toggle.run();
		assertFalse(menu.isVisible(), "the second toggle hides the menu");
		assertEquals(2, assignments.size(), "hiding does not remove anchors");

		toggle.run();
		assertTrue(menu.isVisible(), "re-expansion shows the menu again");
		assertEquals(2, assignments.size(), "re-expansion does not accumulate anchors");
	}
}
