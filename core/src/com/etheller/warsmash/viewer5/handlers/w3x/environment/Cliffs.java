package com.etheller.warsmash.viewer5.handlers.w3x.environment;
import static com.etheller.warsmash.viewer5.handlers.w3x.environment.TerrainShaders.*;

import com.etheller.warsmash.viewer5.Shaders;

	public  final class Cliffs {
		Cliffs() {
		}

		public static final String vert() {
			return "#version 330 core\r\n" + //
					"\r\n" + //
					"in vec3 vPosition;\r\n" + //
					"in vec2 vUV;\r\n" + //
					"in vec3 vNormal;\r\n" + //
					"in vec4 vOffset;\r\n" + //
					"\r\n" + //
					"uniform mat4 MVP;\r\n" + //
					"\r\n" + //
					"uniform sampler2D height_texture;\r\n" + //
					"uniform sampler2D shadowMap;\r\n" + //
					"uniform float centerOffsetX;\r\n" + //
					"uniform float centerOffsetY;\r\n" + //
					"uniform sampler2D lightTexture;\r\n" + //
					"uniform float lightCount;\r\n" + //
					"uniform float lightTextureHeight;\r\n" + //
					"\r\n" + //
					"out vec3 UV;\r\n" + //
					"out vec3 Normal;\r\n" + //
					"out vec2 pathing_map_uv;\r\n" + //
					"out vec3 position;\r\n" + //
					"out vec2 v_suv;\r\n" + //
					"out vec3 shadeColor;\r\n" + //
					"\r\n" + //
					"void main() {\r\n" + //
					"	pathing_map_uv = (vec2(vPosition.y, -vPosition.x) / 128 + vOffset.xy) * 4;\r\n" + //
					" \r\n" + //
					"	ivec2 size = textureSize(height_texture, 0);\r\n" + //
					"   ivec2 shadowSize = textureSize(shadowMap, 0);\r\n" + //
					"	v_suv = pathing_map_uv / shadowSize;\r\n" + //
					"	float value = texture(height_texture, (vOffset.xy + vec2(vPosition.y + 64, -vPosition.x + 64) / 128.0) / vec2(size)).r;\r\n"
					+ //
					"\r\n" + //
					"   position = (vec3(vPosition.y, -vPosition.x, vPosition.z) + vec3(vOffset.xy, vOffset.z + value) * 128 );\r\n"
					+ //
					"   vec4 myposition = vec4(position, 1);\r\n" + //
					"   myposition.x += centerOffsetX;\r\n" + //
					"   myposition.y += centerOffsetY;\r\n" + //
					"   position.x /= (size.x * 128.0);\r\n" + //
					"   position.y /= (size.y * 128.0);\r\n" + //
					"	gl_Position = MVP * myposition;\r\n" + //
					"	UV = vec3(vUV, vOffset.a);\r\n" + //
					"\r\n" + //
					"	ivec2 height_pos = ivec2(vOffset.xy + vec2(vPosition.y, -vPosition.x) / 128);\r\n" + //
					"	ivec3 off = ivec3(1, 1, 0);\r\n" + //
					"	float hL = texelFetch(height_texture, height_pos - off.xz, 0).r;\r\n" + //
					"	float hR = texelFetch(height_texture, height_pos + off.xz, 0).r;\r\n" + //
					"	float hD = texelFetch(height_texture, height_pos - off.zy, 0).r;\r\n" + //
					"	float hU = texelFetch(height_texture, height_pos + off.zy, 0).r;\r\n" + //
					"	bool edgeX = (vPosition.y) == float((int(vPosition.y))/128*128);\r\n" + //
					"	bool edgeY = (vPosition.x) == float((int(vPosition.x))/128*128);\r\n" + //
					"	bool edgeZ = (vPosition.z) == float((int(vPosition.z))/128*128);\r\n" + //
					"	vec3 terrain_normal = vec3(vNormal.y, -vNormal.x, vNormal.z);\r\n" + //
					"	if(edgeX) {\r\n" + //
					"	  terrain_normal.x = hL - hR;\r\n" + //
					"	}\r\n" + //
					"	if(edgeY) {\r\n" + //
					"	  terrain_normal.y = hD - hU;\r\n" + //
					"	}\r\n" + //
					"	if(edgeZ) {\r\n" + //
					"	  terrain_normal.z = 2.0;\r\n" + //
					"	}\r\n" + //
					"	terrain_normal = normalize(terrain_normal);\r\n" + //
					"\r\n" + //
					"	Normal = terrain_normal;\r\n" + //
					Shaders.lightSystem("terrain_normal", "myposition.xyz", "lightTexture", "lightTextureHeight",
							"lightCount", true)
					+ "\r\n" + //
					"        shadeColor = clamp(lightFactor, 0.0, 1.0);\r\n" + //
					"}";
		}

		public static final String frag = "#version 330 core\r\n" + //
				"\r\n" + //
				"uniform sampler2DArray cliff_textures;\r\n" + //
				"uniform sampler2D shadowMap;\r\n" + //
				"uniform sampler2D fogOfWarMap;\r\n" + //
				"\r\n" + //
				"uniform bool show_lighting;\r\n" + //
				"    uniform vec4 u_fogColor;\r\n" + //
				"    uniform vec4 u_fogParams;\r\n" + //
				"\r\n" + //
				"in vec3 UV;\r\n" + //
				"in vec3 Normal;\r\n" + //
				"in vec2 pathing_map_uv;\r\n" + //
				"in vec3 position;\r\n" + //
				"in vec2 v_suv;\r\n" + //
				"in vec3 shadeColor;\r\n" + //
				"\r\n" + //
				"out vec4 color;\r\n" + //
				"\r\n" + //
				"void main() {\r\n" + //
				"	color = texture(cliff_textures, UV);\r\n" + //
				"\r\n" + //
				"   float shadow = texture2D(shadowMap, v_suv).r;\r\n" + //
				"   float fogOfWarData = texture2D(fogOfWarMap, v_suv).r;\r\n" + //
				"   shadow = clamp(shadow + fogOfWarData, 0.0, 1.0);\r\n" + //
				"   color.rgb *= (1.0 - shadow);\r\n" + //
				"	if (show_lighting) {\r\n" + //
				"		color.rgb *=  shadeColor;\r\n" + //
				"	}\r\n" + //
				Shaders.fogSystem(false, null) + //
				"\r\n" + //
				"}";
	}
