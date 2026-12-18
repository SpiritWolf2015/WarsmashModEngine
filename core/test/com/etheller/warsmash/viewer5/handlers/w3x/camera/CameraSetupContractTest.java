package com.etheller.warsmash.viewer5.handlers.w3x.camera;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CCameraField;

import org.junit.jupiter.api.Test;

/** 职责：用固定浮点字段验证相机设置、相机预设的字段分派与旋转分支。 */
public class CameraSetupContractTest {

	private static CameraSetup setup() {
		return new CameraSetup(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f);
	}

	@Test
	public void constructorAndSettersRoundTrip() {
		final CameraSetup setup = setup();
		assertEquals(1f, setup.getAoa(), 0.0001f);
		assertEquals(2f, setup.getFov(), 0.0001f);
		assertEquals(3f, setup.getRotation(), 0.0001f);
		assertEquals(4f, setup.getRoll(), 0.0001f);
		assertEquals(5f, setup.getDistance(), 0.0001f);
		assertEquals(6f, setup.getFarZ(), 0.0001f);
		assertEquals(7f, setup.getNearZ(), 0.0001f);
		assertEquals(8f, setup.getHeight(), 0.0001f);
		setup.setAoa(11f);
		setup.setFov(12f);
		setup.setRotation(13f);
		setup.setRoll(14f);
		setup.setDistance(15f);
		setup.setFarZ(16f);
		setup.setNearZ(17f);
		setup.setHeight(18f);
		assertEquals(11f, setup.getAoa(), 0.0001f);
		assertEquals(12f, setup.getFov(), 0.0001f);
		assertEquals(13f, setup.getRotation(), 0.0001f);
		assertEquals(14f, setup.getRoll(), 0.0001f);
		assertEquals(15f, setup.getDistance(), 0.0001f);
		assertEquals(16f, setup.getFarZ(), 0.0001f);
		assertEquals(17f, setup.getNearZ(), 0.0001f);
		assertEquals(18f, setup.getHeight(), 0.0001f);
	}

	@Test
	public void fieldDispatchMapsEveryCameraField() {
		final CameraSetup setup = setup();
		assertEquals(1f, setup.getField(CCameraField.ANGLE_OF_ATTACK), 0.0001f);
		assertEquals(2f, setup.getField(CCameraField.FIELD_OF_VIEW), 0.0001f);
		assertEquals(5f, setup.getField(CCameraField.TARGET_DISTANCE), 0.0001f);
		assertEquals(6f, setup.getField(CCameraField.FARZ), 0.0001f);
		assertEquals(7f, setup.getField(CCameraField.NEARZ), 0.0001f);
		assertEquals(3f, setup.getField(CCameraField.ROTATION), 0.0001f);
		assertEquals(4f, setup.getField(CCameraField.ROLL), 0.0001f);
		assertEquals(8f, setup.getField(CCameraField.ZOFFSET), 0.0001f);
		assertEquals(0f, setup.getField(CCameraField.LOCAL_PITCH), 0.0001f);
		assertEquals(0f, setup.getField(CCameraField.LOCAL_YAW), 0.0001f);
		assertEquals(0f, setup.getField(CCameraField.LOCAL_ROLL), 0.0001f);
		setup.setField(CCameraField.ANGLE_OF_ATTACK, 21f);
		setup.setField(CCameraField.FIELD_OF_VIEW, 22f);
		setup.setField(CCameraField.TARGET_DISTANCE, 25f);
		setup.setField(CCameraField.FARZ, 26f);
		setup.setField(CCameraField.NEARZ, 27f);
		setup.setField(CCameraField.ROTATION, 23f);
		setup.setField(CCameraField.ROLL, 24f);
		setup.setField(CCameraField.ZOFFSET, 28f);
		assertEquals(21f, setup.getField(CCameraField.ANGLE_OF_ATTACK), 0.0001f);
		assertEquals(22f, setup.getField(CCameraField.FIELD_OF_VIEW), 0.0001f);
		assertEquals(25f, setup.getField(CCameraField.TARGET_DISTANCE), 0.0001f);
		assertEquals(26f, setup.getField(CCameraField.FARZ), 0.0001f);
		assertEquals(27f, setup.getField(CCameraField.NEARZ), 0.0001f);
		assertEquals(23f, setup.getField(CCameraField.ROTATION), 0.0001f);
		assertEquals(24f, setup.getField(CCameraField.ROLL), 0.0001f);
		assertEquals(28f, setup.getField(CCameraField.ZOFFSET), 0.0001f);
		setup.setField(CCameraField.LOCAL_PITCH, 99f);
		assertEquals(0f, setup.getField(CCameraField.LOCAL_PITCH), 0.0001f);
	}

	@Test
	public void presetRotationDependsOnInsertAndDeleteKeys() {
		final CameraPreset preset = new CameraPreset(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f, 9f, 10f, 11f);
		assertEquals(3f, preset.getRotation(), 0.0001f);
		assertEquals(4f, preset.getRotation(true, false), 0.0001f);
		assertEquals(5f, preset.getRotation(false, true), 0.0001f);
		assertEquals(3f, preset.getRotation(true, true), 0.0001f);
		assertEquals(3f, preset.getRotation(false, false), 0.0001f);
		assertEquals(9f, preset.getHeight(), 0.0001f);
		assertEquals(1f, preset.getAoa(), 0.0001f);
		assertEquals(2f, preset.getFov(), 0.0001f);
		assertEquals(4f, preset.getRotationInsert(), 0.0001f);
		assertEquals(5f, preset.getRotationDelete(), 0.0001f);
		assertEquals(6f, preset.getDistance(), 0.0001f);
		assertEquals(7f, preset.getFarZ(), 0.0001f);
		assertEquals(8f, preset.getNearZ(), 0.0001f);
		assertEquals(10f, preset.getListenerDistance(), 0.0001f);
		assertEquals(11f, preset.getListenerAOA(), 0.0001f);
	}
}
