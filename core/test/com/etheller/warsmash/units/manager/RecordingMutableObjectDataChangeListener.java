package com.etheller.warsmash.units.manager;

import com.etheller.warsmash.util.War3ID;

/** 职责：记录可变单位数据变更通知的类型、次数与最近参数供断言型测试使用。 */
public class RecordingMutableObjectDataChangeListener implements MutableObjectDataChangeListener {

	public int textCount;
	public int iconsCount;
	public int categoriesCount;
	public int fieldsCount;
	public int modelCount;
	public int objectCreatedCount;
	public int objectsCreatedCount;
	public int objectRemovedCount;
	public int objectsRemovedCount;
	public War3ID lastChangedObject;
	public War3ID lastCreatedObject;
	public War3ID lastRemovedObject;

	@Override
	public void textChanged(final War3ID changedObject) {
		this.textCount++;
		this.lastChangedObject = changedObject;
	}

	@Override
	public void iconsChanged(final War3ID changedObject) {
		this.iconsCount++;
		this.lastChangedObject = changedObject;
	}

	@Override
	public void categoriesChanged(final War3ID changedObject) {
		this.categoriesCount++;
		this.lastChangedObject = changedObject;
	}

	@Override
	public void fieldsChanged(final War3ID changedObject) {
		this.fieldsCount++;
		this.lastChangedObject = changedObject;
	}

	@Override
	public void modelChanged(final War3ID changedObject) {
		this.modelCount++;
		this.lastChangedObject = changedObject;
	}

	@Override
	public void objectCreated(final War3ID newObject) {
		this.objectCreatedCount++;
		this.lastCreatedObject = newObject;
	}

	@Override
	public void objectsCreated(final War3ID[] newObject) {
		this.objectsCreatedCount++;
	}

	@Override
	public void objectRemoved(final War3ID removedObject) {
		this.objectRemovedCount++;
		this.lastRemovedObject = removedObject;
	}

	@Override
	public void objectsRemoved(final War3ID[] removedObject) {
		this.objectsRemovedCount++;
	}
}
