package com.etheller.warsmash.desktop.editor.w3m.util;

import java.awt.KeyboardFocusManager;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

import javax.swing.Action;
import javax.swing.JComponent;

/** 跟踪获得焦点组件的类。为把菜单的剪切、复制、粘贴命令委派给正确组件，此类是必需的。其实例会监听，当用户触发这些命令之一时，就在当前获得焦点的组件上调用相应动作。复制自 https://docs.oracle.com/javase/tutorial/uiswing/dnd/listpaste.html
 */
public class TransferActionListener implements ActionListener, PropertyChangeListener {
	private JComponent focusOwner = null;

	public TransferActionListener() {
		final KeyboardFocusManager manager = KeyboardFocusManager.getCurrentKeyboardFocusManager();
		manager.addPropertyChangeListener("permanentFocusOwner", this);
	}

	@Override
	public void propertyChange(final PropertyChangeEvent e) {
		final Object o = e.getNewValue();
		if (o instanceof JComponent) {
			focusOwner = (JComponent) o;
		}
		else {
			focusOwner = null;
		}
	}

	@Override
	public void actionPerformed(final ActionEvent e) {
		if (focusOwner == null) {
			return;
		}
		final String action = e.getActionCommand();
		final Action a = focusOwner.getActionMap().get(action);
		if (a != null) {
			a.actionPerformed(new ActionEvent(focusOwner, ActionEvent.ACTION_PERFORMED, null));
		}
	}
}