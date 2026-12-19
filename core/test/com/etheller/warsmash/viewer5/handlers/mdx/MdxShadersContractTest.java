package com.etheller.warsmash.viewer5.handlers.mdx;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 MDX 着色器源拼接方法与静态字段的声明片段。 */
public class MdxShadersContractTest {

	@Test
	public void shaderAssemblyMethodsEmitDeclaredSources() {
		assertTrue(MdxShaders.fsHd().startsWith("#version 120"));
		assertTrue(MdxShaders.fsHd().length() > 100);
		assertTrue(MdxShaders.vsComplex().contains("uniform"));
		assertTrue(MdxShaders.vsParticles().contains("uniform"));
		assertTrue(MdxShaders.vsHd.contains("#version 120"));
	}

	@Test
	public void staticShaderFieldsKeepDeclaredFragments() {
		assertTrue(MdxShaders.fsComplex.contains("uniform"));
		assertTrue(MdxShaders.fsComplexShadowMap.contains("uniform"));
		assertTrue(MdxShaders.fsParticles.contains("EMITTER_RIBBON"));
		assertTrue(MdxShaders.vsLightning.contains("uniform"));
		assertTrue(MdxShaders.fsLightning.contains("gl_FragColor"));
	}
}
