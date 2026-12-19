package com.etheller.warsmash.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

/** 职责：用会抛 IO 异常的具名数据源验证标准对象数据各装配入口的失败原因。 */
public class StandardObjectDataIOExceptionContractTest {

	@Test
	public void everyLoaderWrapsIoFailuresInRuntimeException() throws Exception {
		final StandardObjectData data = new StandardObjectData(new FailingDataSource());
		assertTrue(data.getWorldEditStrings() != null);
		int loaders = 0;
		int failures = 0;
		final Method[] methods = data.getClass().getDeclaredMethods();
		for (int i = 0; i < methods.length; i++) {
			final Method method = methods[i];
			if ((method.getParameterCount() != 0) || !method.getName().startsWith("get")
					|| method.getName().equals("getWorldEditStrings")) {
				continue;
			}
			loaders++;
			try {
				method.invoke(data);
				fail("Expected an IO failure to be wrapped for " + method.getName());
			}
			catch (final InvocationTargetException exception) {
				assertTrue(exception.getCause() instanceof RuntimeException, method.getName());
				assertTrue(exception.getCause().getCause() instanceof IOException, method.getName());
				failures++;
			}
		}
		assertEquals(16, loaders);
		assertEquals(loaders, failures);
	}
}
