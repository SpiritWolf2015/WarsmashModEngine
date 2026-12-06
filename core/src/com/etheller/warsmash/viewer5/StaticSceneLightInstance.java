package com.etheller.warsmash.viewer5;

import java.nio.FloatBuffer;

import com.badlogic.gdx.math.Vector3;
import com.etheller.warsmash.viewer5.handlers.mdx.Type;

public class StaticSceneLightInstance implements SceneLightInstance {
	private final Type type;
	private final float[] attenuation;
	private final float[] color;
	private final float intensity;
	private final float[] ambientColor;
	private final float ambientIntensity;
	private final Vector3 worldLocation;

	public StaticSceneLightInstance(final Type type, final float[] attenuation, final float[] color,
			final float intensity, final float[] ambientColor, final float ambientIntensity,
			final Vector3 worldLocation) {
		this.type = type;
		this.attenuation = attenuation;
		this.color = color;
		this.intensity = intensity;
		this.ambientColor = ambientColor;
		this.ambientIntensity = ambientIntensity;
		this.worldLocation = worldLocation;
	}

	public static StaticSceneLightInstance createDefault(final Vector3 lightDirection) {
		final Vector3 usedDirection = new Vector3(lightDirection.y, -lightDirection.x, -lightDirection.z);
		return new StaticSceneLightInstance(Type.DIRECTIONAL, new float[] { 1, 2 }, new float[] { 1, 1, 1 }, 1,
				new float[] { 1, 1, 1 }, 0.3f, usedDirection);
	}

	@Override
	public void bind(final int offset, final FloatBuffer floatBuffer) {
		final float attenuationStart = this.attenuation[0];
		final float attenuationEnd = this.attenuation[1];
		final float intensity = this.intensity;
		final float colorRed = this.color[0];
		final float colorGreen = this.color[1];
		final float colorBlue = this.color[2];
		final float ambientIntensity = this.ambientIntensity;
		final float ambientColorRed = this.ambientColor[0];
		final float ambientColorGreen = this.ambientColor[1];
		final float ambientColorBlue = this.ambientColor[2];
		floatBuffer.put(offset, this.worldLocation.x);
		floatBuffer.put(offset + 1, this.worldLocation.y);
		floatBuffer.put(offset + 2, this.worldLocation.z);
		// 用一些填充使光照的内存结构成为 4x4 浮点矩阵
		// 等熟悉这块的人来了再处理网格
		// 把它改成更聪明的处理，也许在填充不再必要时
		// 会移除填充。我实现这里时参考了 Ghostwolf 的做法
		// BoneTexture
		floatBuffer.put(offset + 3, this.worldLocation.z);
		floatBuffer.put(offset + 4, this.type.ordinal());
		floatBuffer.put(offset + 5, attenuationStart);
		floatBuffer.put(offset + 6, attenuationEnd);
		floatBuffer.put(offset + 7, 0);
		floatBuffer.put(offset + 8, colorRed);
		floatBuffer.put(offset + 9, colorGreen);
		floatBuffer.put(offset + 10, colorBlue);
		floatBuffer.put(offset + 11, intensity);
		floatBuffer.put(offset + 12, ambientColorRed);
		floatBuffer.put(offset + 13, ambientColorGreen);
		floatBuffer.put(offset + 14, ambientColorBlue);
		floatBuffer.put(offset + 15, ambientIntensity);
	}
}
