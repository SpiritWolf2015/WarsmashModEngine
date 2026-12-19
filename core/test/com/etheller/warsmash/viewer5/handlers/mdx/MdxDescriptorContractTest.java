package com.etheller.warsmash.viewer5.handlers.mdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/** 职责：验证 MDX 数组描述符、节点描述符、批次、材质与静态替换表的可观察结果。 */
public class MdxDescriptorContractTest {

	@Test
	public void arrayDescriptorsCreateEmptyArraysOfRequestedSize() {
		final float[][] floats = SdArrayDescriptor.FLOAT_ARRAY.create(3);
		final long[][] longs = SdArrayDescriptor.LONG_ARRAY.create(2);
		final Object[] objects = SdArrayDescriptor.GENERIC.create(4);
		assertEquals(3, floats.length);
		assertNull(floats[0]);
		assertEquals(2, longs.length);
		assertNull(longs[1]);
		assertEquals(4, objects.length);
		assertEquals(0, SdArrayDescriptor.FLOAT_ARRAY.create(0).length);
		assertTrue(new SdArrayDescriptorAnon201().create(1) instanceof long[][]);
		assertTrue(new SdArrayDescriptorAnon202().create(1) instanceof float[][]);
		assertTrue(new SdArrayDescriptorAnon203().create(1) instanceof Object[]);
	}

	@Test
	public void nodeDescriptorCreatesAnIndependentMdxNode() {
		final MdxNode first = MdxNodeDescriptor.INSTANCE.create();
		final MdxNode second = MdxNodeDescriptor.INSTANCE.create();
		assertNotNull(first);
		assertNotNull(second);
		assertFalse(first == second);
		assertNull(first.name);
		first.name = "Bone";
		assertEquals("Bone", first.name);
		assertNull(second.name);
	}

	@Test
	public void batchConstructorsExposeIndexLayerAndHdFlag() {
		final Batch standard = new Batch(7, null, (Layer) null, SkinningType.Skin);
		assertEquals(7, standard.getIndex());
		assertNull(standard.geoset);
		assertNull(standard.layer);
		assertNull(standard.material);
		assertSame(SkinningType.Skin, standard.skinningType);
		assertFalse(standard.hd);
		final List<Layer> layers = new ArrayList<>();
		layers.add(null);
		final Material material = new Material(null, "shader", layers);
		final Batch hd = new Batch(9, null, material, SkinningType.ExtendedVertexGroups);
		assertEquals(9, hd.getIndex());
		assertSame(material, hd.material);
		assertNull(hd.layer);
		assertSame(SkinningType.ExtendedVertexGroups, hd.skinningType);
		assertTrue(hd.hd);
		assertEquals("shader", material.shader);
		assertSame(layers, material.layers);
		assertNull(material.model);
	}

	@Test
	public void genericObjectVariantsAllocateOneFlagPerSequence() {
		final GenericObjectVariants variants = new GenericObjectVariants(3);
		assertEquals(3, variants.translation.length);
		assertEquals(3, variants.rotation.length);
		assertEquals(3, variants.scale.length);
		assertEquals(3, variants.generic.length);
		assertFalse(variants.translation[0]);
		assertFalse(variants.rotation[2]);
		variants.scale[1] = true;
		assertTrue(variants.scale[1]);
		assertEquals(0, new GenericObjectVariants(0).generic.length);
	}

	@Test
	public void replaceableIdTablesKeepDeclaredMappings() {
		assertEquals("00", ReplaceableIds.getIdString(0));
		assertEquals("07", ReplaceableIds.getIdString(7));
		assertEquals("15", ReplaceableIds.getIdString(15));
		assertEquals("16", ReplaceableIds.getIdString(16));
		assertEquals("27", ReplaceableIds.getIdString(27));
		assertNull(ReplaceableIds.getIdString(28));
		assertEquals("TeamColor\\TeamColor", ReplaceableIds.getPathString(1));
		assertEquals("TeamGlow\\TeamGlow", ReplaceableIds.getPathString(2));
		assertEquals("Cliff\\Cliff0", ReplaceableIds.getPathString(11));
		assertEquals("", ReplaceableIds.getPathString(21));
		assertEquals("LordaeronTree\\LordaeronSummerTree", ReplaceableIds.getPathString(31));
		assertEquals("OutlandMushroomTree\\MushroomTree", ReplaceableIds.getPathString(37));
		assertNull(ReplaceableIds.getPathString(38));
		ReplaceableIds.main(new String[0]);
	}

	@Test
	public void mdxEnumsAndShaderConstantsExposeDeclaredValues() {
		assertEquals(5, SequenceLoopMode.values().length);
		assertSame(SequenceLoopMode.NEVER_LOOP, SequenceLoopMode.valueOf("NEVER_LOOP"));
		assertEquals(3, SkinningType.values().length);
		assertSame(SkinningType.VertexGroups, SkinningType.valueOf("VertexGroups"));
		assertEquals(3, Type.values().length);
		assertSame(Type.AMBIENT, Type.valueOf("AMBIENT"));
		assertNotNull(MdxShaders.vsHd);
		assertTrue(MdxShaders.vsHd.startsWith("#version 120"));
	}
}
