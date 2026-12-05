package com.etheller.warsmash.viewer5.handlers.w3x.camera;

import com.etheller.warsmash.viewer5.handlers.w3x.simulation.trigger.enumtypes.CCameraField;

public class CameraSetup {
	private float aoa;
	private float fov;
	private float rotation;
	private float roll;
	private float distance;
	private float farZ;
	private float nearZ;
	private float height;

	public CameraSetup(final float aoa, final float fov, final float rotation, final float roll, final float distance,
			final float farZ, final float nearZ, final float height) {
		this.aoa = aoa;
		this.fov = fov;
		this.rotation = rotation;
		this.roll = roll;
		this.distance = distance;
		this.farZ = farZ;
		this.nearZ = nearZ;
		this.height = height;
	}

	public float getHeight() {
		return this.height;
	}

	public float getAoa() {
		return this.aoa;
	}

	public float getFov() {
		return this.fov;
	}

	public float getRotation() {
		return this.rotation;
	}

	public float getRoll() {
		return this.roll;
	}

	public float getDistance() {
		return this.distance;
	}

	public float getFarZ() {
		return this.farZ;
	}

	public float getNearZ() {
		return this.nearZ;
	}

	public void setAoa(final float aoa) {
		this.aoa = aoa;
	}

	public void setFov(final float fov) {
		this.fov = fov;
	}

	public void setRotation(final float rotation) {
		this.rotation = rotation;
	}

	public void setRoll(final float roll) {
		this.roll = roll;
	}

	public void setDistance(final float distance) {
		this.distance = distance;
	}

	public void setFarZ(final float farZ) {
		this.farZ = farZ;
	}

	public void setNearZ(final float nearZ) {
		this.nearZ = nearZ;
	}

	public void setHeight(final float height) {
		this.height = height;
	}

	public void setField(final CCameraField field, final float value) {
				{
			final Object _sw53 = field;
				if ((((Enum<?>) _sw53).name().equals("ANGLE_OF_ATTACK"))) {

								this.aoa = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("FIELD_OF_VIEW"))) {

								this.fov = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("TARGET_DISTANCE"))) {

								this.distance = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("FARZ"))) {

								this.farZ = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("NEARZ"))) {

								this.nearZ = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("ROTATION"))) {

								this.rotation = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("ROLL"))) {

								this.roll = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("ZOFFSET"))) {

								this.height = value;


				}
				else if ((((Enum<?>) _sw53).name().equals("LOCAL_PITCH")) || (((Enum<?>) _sw53).name().equals("LOCAL_ROLL")) || (((Enum<?>) _sw53).name().equals("LOCAL_YAW"))) {



				}
				else {



				}
		}
	}

	public float getField(final CCameraField field) {
				{
			final Object _sw52 = field;
				if ((((Enum<?>) _sw52).name().equals("ANGLE_OF_ATTACK"))) {

								return this.aoa;

				}
				else if ((((Enum<?>) _sw52).name().equals("FIELD_OF_VIEW"))) {

								return this.fov;

				}
				else if ((((Enum<?>) _sw52).name().equals("TARGET_DISTANCE"))) {

								return this.distance;

				}
				else if ((((Enum<?>) _sw52).name().equals("FARZ"))) {

								return this.farZ;

				}
				else if ((((Enum<?>) _sw52).name().equals("NEARZ"))) {

								return this.nearZ;

				}
				else if ((((Enum<?>) _sw52).name().equals("ROTATION"))) {

								return this.rotation;

				}
				else if ((((Enum<?>) _sw52).name().equals("ROLL"))) {

								return this.roll;

				}
				else if ((((Enum<?>) _sw52).name().equals("ZOFFSET"))) {

								return this.height;

				}
				else if ((((Enum<?>) _sw52).name().equals("LOCAL_PITCH")) || (((Enum<?>) _sw52).name().equals("LOCAL_ROLL")) || (((Enum<?>) _sw52).name().equals("LOCAL_YAW"))) {

								return 0.0f; // TODO ?

				}
				else {

								return 0.0f; // TODO ?

				}
		}
	}

}