package com.hiveworkshop.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 职责：验证 JSONObject 沿接口与父类层级解析 getter 注解、忽略规则与默认键名。 */
public class JsonAnnotationHierarchyContractTest {

	@Test
	public void beanAnnotationsAreResolvedThroughInterfaceAndSuperclass() {
		final JsonAnnotatedBean bean = new JsonAnnotatedBean();
		final JSONObject object = new JSONObject(bean);
		assertEquals("iface", object.getString("fromInterface"));
		assertEquals("base", object.getString("fromBase"));
		assertEquals("own", object.getString("ownValue"));
		assertEquals("single", object.getString("x"));
		assertEquals(true, object.getBoolean("ready"));
		assertFalse(object.has("ignored"));
		assertFalse(object.has("baseIgnored"));
		assertFalse(object.has("interfaceValue"));
		assertFalse(object.has("baseValue"));
		assertFalse(object.has("lowerCase"));
	}

	@Test
	public void namesAndExplicitNameConstructorsUseTheSameKeys() {
		final JsonAnnotatedBean bean = new JsonAnnotatedBean();
		final String[] names = JSONObject.getNames(bean);
		assertEquals(1, names.length);
		assertEquals("visible", names[0]);
		assertEquals(5, new JSONObject(bean, new String[] { "visible" }).getInt("visible"));
		final JSONObject explicit = new JSONObject(bean, new String[] { "ownValue" });
		assertTrue(explicit.isEmpty());
		assertTrue(new JSONObject(bean, new String[] { "missing" }).isEmpty());
	}

	@Test
	public void directAnnotationFixturesKeepTheirDeclaredValues() {
		final JsonBeanFixture fixture = new JsonBeanFixture("footman", true);
		assertEquals("alias", new JSONObject(fixture).getString("renamed"));
		assertFalse(new JSONObject(fixture).has("hidden"));
	}
}
