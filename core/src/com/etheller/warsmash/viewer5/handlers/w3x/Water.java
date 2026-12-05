package com.etheller.warsmash.viewer5.handlers.w3x;
import static com.etheller.warsmash.viewer5.handlers.w3x.W3xShadersWebGLDeprecated.*;


	public  final class Water {
		Water() {
		}

		public static final String frag = "\r\n" + //
				"precision mediump float;\r\n" + //
				"uniform sampler2D u_waterTexture;\r\n" + //
				"varying vec2 v_uv;\r\n" + //
				"varying vec4 v_color;\r\n" + //
				"void main() {\r\n" + //
				"  gl_FragColor = texture2D(u_waterTexture, v_uv) * v_color;\r\n" + //
				"}\r\n" + //
				"";
		public static final String vert = "\r\n" + //
				"uniform mat4 u_VP;\r\n" + //
				"uniform sampler2D u_heightMap;\r\n" + //
				"uniform sampler2D u_waterHeightMap;\r\n" + //
				"uniform vec2 u_size;\r\n" + //
				"uniform vec2 u_offset;\r\n" + //
				"uniform float u_offsetHeight;\r\n" + //
				"uniform vec4 u_minDeepColor;\r\n" + //
				"uniform vec4 u_maxDeepColor;\r\n" + //
				"uniform vec4 u_minShallowColor;\r\n" + //
				"uniform vec4 u_maxShallowColor;\r\n" + //
				"attribute vec2 a_position;\r\n" + //
				"attribute float a_InstanceID;\r\n" + //
				"attribute float a_isWater;\r\n" + //
				"varying vec2 v_uv;\r\n" + //
				"varying vec4 v_color;\r\n" + //
				"const float minDepth = 10.0 / 128.0;\r\n" + //
				"const float deepLevel = 64.0 / 128.0;\r\n" + //
				"const float maxDepth = 72.0 / 128.0;\r\n" + //
				"void main() {\r\n" + //
				"  if (a_isWater > 0.5) {\r\n" + //
				"    v_uv = a_position;\r\n" + //
				"    vec2 corner = vec2(mod(a_InstanceID, u_size.x), floor(a_InstanceID / u_size.x));\r\n" + //
				"    vec2 base = corner + a_position;\r\n" + //
				"    float height = texture2D(u_heightMap, base / u_size).a;\r\n" + //
				"    float waterHeight = texture2D(u_waterHeightMap, base / u_size).a + u_offsetHeight;\r\n" + //
				"    float value = clamp(waterHeight - height, 0.0, 1.0);\r\n" + //
				"    if (value <= deepLevel) {\r\n" + //
				"      value = max(0.0, value - minDepth) / (deepLevel - minDepth);\r\n" + //
				"      v_color = mix(u_minShallowColor, u_maxShallowColor, value) / 255.0;\r\n" + //
				"    } else {\r\n" + //
				"      value = clamp(value - deepLevel, 0.0, maxDepth - deepLevel) / (maxDepth - deepLevel);\r\n" + //
				"      v_color = mix(u_minDeepColor, u_maxDeepColor, value) / 255.0;\r\n" + //
				"    }\r\n" + //
				"    gl_Position = u_VP * vec4(base * 128.0 + u_offset, waterHeight * 128.0, 1.0);\r\n" + //
				"  } else {\r\n" + //
				"    v_uv = vec2(0.0);\r\n" + //
				"    v_color = vec4(0.0);\r\n" + //
				"    gl_Position = vec4(0.0);\r\n" + //
				"  }\r\n" + //
				"}\r\n" + //
				"";
	}
