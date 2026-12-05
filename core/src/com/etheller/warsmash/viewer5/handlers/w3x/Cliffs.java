package com.etheller.warsmash.viewer5.handlers.w3x;
import static com.etheller.warsmash.viewer5.handlers.w3x.W3xShadersWebGLDeprecated.*;


	public  final class Cliffs {
		Cliffs() {
		}

		public static final String vert = "\r\n" + //
				"uniform mat4 u_VP;\r\n" + //
				"uniform sampler2D u_heightMap;\r\n" + //
				"uniform vec2 u_pixel;\r\n" + //
				"uniform vec2 u_centerOffset;\r\n" + //
				"attribute vec3 a_position;\r\n" + //
				"attribute vec3 a_normal;\r\n" + //
				"attribute vec2 a_uv;\r\n" + //
				"attribute vec3 a_instancePosition;\r\n" + //
				"attribute float a_instanceTexture;\r\n" + //
				"varying vec3 v_normal;\r\n" + //
				"varying vec2 v_uv;\r\n" + //
				"varying float v_texture;\r\n" + //
				"varying vec3 v_position;\r\n" + //
				"void main() {\r\n" + //
				"  // Half of a pixel in the cliff height map.\r\n" + //
				"  vec2 halfPixel = u_pixel * 0.5;\r\n" + //
				"  // The bottom left corner of the map tile this vertex is on.\r\n" + //
				"  vec2 corner = floor((a_instancePosition.xy - vec2(1.0, 0.0) - u_centerOffset.xy) / 128.0);\r\n" + //
				"  // Get the 4 closest heights in the height map.\r\n" + //
				"  float bottomLeft = texture2D(u_heightMap, corner * u_pixel + halfPixel).a;\r\n" + //
				"  float bottomRight = texture2D(u_heightMap, (corner + vec2(1.0, 0.0)) * u_pixel + halfPixel).a;\r\n" + //
				"  float topLeft = texture2D(u_heightMap, (corner + vec2(0.0, 1.0)) * u_pixel + halfPixel).a;\r\n" + //
				"  float topRight = texture2D(u_heightMap, (corner + vec2(1.0, 1.0)) * u_pixel + halfPixel).a;\r\n" + //
				"  \r\n" + //
				"  // Do a bilinear interpolation between the heights to get the final value.\r\n" + //
				"  float bottom = mix(bottomRight, bottomLeft, -a_position.x / 128.0);\r\n" + //
				"  float top = mix(topRight, topLeft, -a_position.x / 128.0);\r\n" + //
				"  float height = mix(bottom, top, a_position.y / 128.0);\r\n" + //
				"  v_normal = a_normal;\r\n" + //
				"  v_uv = a_uv;\r\n" + //
				"  v_texture = a_instanceTexture;\r\n" + //
				"  v_position = a_position + vec3(a_instancePosition.xy, a_instancePosition.z + height * 128.0);\r\n" + //
				"  gl_Position = u_VP * vec4(v_position, 1.0);\r\n" + //
				"}\r\n" + //
				"";

		public static final String frag = "\r\n" + //
				"// #extension GL_OES_standard_derivatives : enable\r\n" + //
				"precision mediump float;\r\n" + //
				"uniform sampler2D u_texture1;\r\n" + //
				"uniform sampler2D u_texture2;\r\n" + //
				"varying vec3 v_normal;\r\n" + //
				"varying vec2 v_uv;\r\n" + //
				"varying float v_texture;\r\n" + //
				"varying vec3 v_position;\r\n" + //
				"// const vec3 lightDirection = normalize(vec3(-0.3, -0.3, 0.25));\r\n" + //
				"vec4 sample(int texture, vec2 uv) {\r\n" + //
				"  if (texture == 0) {\r\n" + //
				"    return texture2D(u_texture1, uv);\r\n" + //
				"  } else {\r\n" + //
				"    return texture2D(u_texture2, uv);\r\n" + //
				"  }\r\n" + //
				"}\r\n" + //
				"void main() {\r\n" + //
				"  vec4 color = sample(int(v_texture), v_uv);\r\n" + //
				"  // vec3 faceNormal = cross(dFdx(v_position), dFdy(v_position));\r\n" + //
				"  // vec3 normal = normalize((faceNormal + v_normal) * 0.5);\r\n" + //
				"  // color *= clamp(dot(normal, lightDirection) + 0.45, 0.1, 1.0);\r\n" + //
				"  gl_FragColor = color;\r\n" + //
				"}\r\n" + //
				"";
	}
