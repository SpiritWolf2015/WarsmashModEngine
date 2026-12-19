package com.etheller.warsmash.viewer5.handlers.w3x.simulation.state;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etheller.warsmash.viewer5.handlers.w3x.camera.CustomCameraSetup;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.IVec3;
import com.etheller.warsmash.viewer5.handlers.w3x.environment.Water;
import org.junit.jupiter.api.Test;

/** 职责：验证时间状态、单位状态枚举、整数向量、水面着色器与自定义相机设置的公开契约。 */
public class StateValueObjectsContractTest {

	@Test
	public void falseTimeOfDayTicksAndKeepsHourMinute() {
		final FalseTimeOfDay time = new FalseTimeOfDay(12, 30, 2);
		assertFalse(time.isInitialized());
		assertEquals(12.5f, time.getTimeOfDay(), 0.0001f);
		assertTrue(time.tick());
		assertTrue(time.isInitialized());
		assertFalse(time.tick());
		assertEquals(12.5f, time.getTimeOfDay(), 0.0001f);
		time.setTimeOfDay(6.75f);
		assertEquals(6.75f, time.getTimeOfDay(), 0.0001f);
	}

	@Test
	public void unitStateEnumKeepsDeclaredHandleIds() {
		assertEquals(4, CUnitState.VALUES.length);
		assertEquals(0, CUnitState.LIFE.getHandleId());
		assertEquals(3, CUnitState.MAX_MANA.getHandleId());
		assertEquals(CUnitState.MANA, CUnitState.valueOf("MANA"));
	}

	@Test
	public void integerVectorExposesGettersAndSetters() {
		final IVec3 vector = new IVec3(1, 2, 3);
		assertEquals(1, vector.getX());
		assertEquals(2, vector.getY());
		assertEquals(3, vector.getZ());
		vector.setX(9);
		vector.setY(8);
		vector.setZ(7);
		assertEquals(9, vector.x);
		assertEquals(8, vector.y);
		assertEquals(7, vector.z);
	}

	@Test
	public void waterShadersKeepVersionHeader() {
		assertTrue(Water.vert().startsWith("#version 330 core"));
		assertTrue(Water.frag.startsWith("#version 330 core"));
		assertTrue(Water.vert().contains("water_height_texture"));
	}

	@Test
	public void customCameraSetupKeepsDestinationPosition() {
		final CustomCameraSetup setup = new CustomCameraSetup(1f, 2f, 3f, 4f, 5f, 6f, 7f, 8f);
		assertEquals(0f, setup.getDestPositionX(), 0.0001f);
		assertEquals(0f, setup.getDestPositionY(), 0.0001f);
		setup.setDestPositionX(12.5f);
		setup.setDestPositionY(-3.25f);
		assertEquals(12.5f, setup.getDestPositionX(), 0.0001f);
		assertEquals(-3.25f, setup.getDestPositionY(), 0.0001f);
	}
}
