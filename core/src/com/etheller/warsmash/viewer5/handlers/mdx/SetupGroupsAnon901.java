package com.etheller.warsmash.viewer5.handlers.mdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import com.etheller.warsmash.viewer5.handlers.EmitterObject;
import com.etheller.warsmash.viewer5.handlers.mdx.MdxHandler.ShaderEnvironmentType;

public class SetupGroupsAnon901 implements Comparator {

	public SetupGroupsAnon901() {
	}

			@Override
			public int compare(final Object o1, final Object o2) {
				final int priorityDifference = SetupGroups.getPrio(o1) - SetupGroups.getPrio(o2);
				if (priorityDifference == 0) {
					final int backupPriorityDifference = SetupGroups.getBackupPrio(o1) - SetupGroups.getBackupPrio(o2);
					if (backupPriorityDifference == 0) {
						final int backup2 = Float.compare(SetupGroups.getBackup2Prio(o1), SetupGroups.getBackup2Prio(o2));
						return backup2;
					}
					return backupPriorityDifference;
				}
				return priorityDifference;
			}
		}
