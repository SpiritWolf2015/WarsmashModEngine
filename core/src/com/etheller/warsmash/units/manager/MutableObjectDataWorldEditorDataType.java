package com.etheller.warsmash.units.manager;
import static com.etheller.warsmash.units.manager.MutableObjectData.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.etheller.interpreter.ast.util.CHandle;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.units.custom.Change;
import com.etheller.warsmash.units.custom.ChangeMap;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WorldEditStrings;

	public enum MutableObjectDataWorldEditorDataType implements CHandle {
		UNITS("w3u"),
		ITEM("w3t"),
		DESTRUCTIBLES("w3b"),
		DOODADS("w3d"),
		ABILITIES("w3a"),
		BUFFS_EFFECTS("w3h"),
		UPGRADES("w3q");

		private String extension;

		private MutableObjectDataWorldEditorDataType(final String extension) {
			this.extension = extension;
		}

		public String getExtension() {
			return this.extension;
		}

		public static final MutableObjectDataWorldEditorDataType[] VALUES = values();

		@Override
		public int getHandleId() {
			return ordinal();
		}
	}
