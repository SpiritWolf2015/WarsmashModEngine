package com.etheller.warsmash.viewer5.handlers.mdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

/** 职责：验证分组优先级分派的非法参数原因与通用分组匹配/创建分支。 */
public class SetupGroupsContractTest {

	private static void assertObjectRejected(final String operation) {
		try {
			if ("prio".equals(operation)) {
				SetupGroups.getPrio(new Object());
			} else if ("backup".equals(operation)) {
				SetupGroups.getBackupPrio(new Object());
			} else {
				SetupGroups.getBackup2Prio(new Object());
			}
			fail("unsupported object must be rejected by " + operation);
		}
		catch (final IllegalArgumentException e) {
			assertEquals("java.lang.Object", e.getMessage());
		}
	}

	@Test
	public void genericObjectOverloadsRejectUnsupportedTypes() {
		assertObjectRejected("prio");
		assertObjectRejected("backup");
		assertObjectRejected("backup2");
	}

	@Test
	public void matchingGroupOnlyAcceptsGenericObjectsInTheElseBranch() {
		assertFalse(SetupGroups.matchingGroup(new Object(), new Object()));
		assertFalse(SetupGroups.matchingGroup(new BatchGroup(null, SkinningType.Skin, false), new Object()));
		assertTrue(SetupGroups.createMatchingGroup(null, new Object()) instanceof EmitterGroup);
	}
}
