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

	public final class MutableObjectDataMutableGameObject {
public final MutableObjectData outer;

		private final GameObject parentWC3Object;
		 ObjectDataChangeEntry customUnitData;

		private void fireChangedEvent(final War3ID field, final int level) {
			final String changeFlags = this.outer.sourceSLKMetaData.get(field.toString())
					.getField("changeFlags");
			if (this.outer.CATEGORY_FIELDS.contains(field)) {
				this.outer.changeNotifier.categoriesChanged(getAlias());
			}
			else if (changeFlags.contains("t")) {
				this.outer.changeNotifier.textChanged(getAlias());
			}
			else if (changeFlags.contains("m")) {
				this.outer.changeNotifier.modelChanged(getAlias());
			}
			else if (changeFlags.contains("i")) {
				this.outer.changeNotifier.iconsChanged(getAlias());
			}
			else if (this.outer.FIELD_SETTINGS_FIELDS.contains(field)) {
				this.outer.changeNotifier.fieldsChanged(getAlias());
			}
		}

		public MutableObjectDataMutableGameObject(final MutableObjectData outer, final GameObject parentWC3Object, final ObjectDataChangeEntry customUnitData) {
		this.outer = outer;
			this.parentWC3Object = parentWC3Object;
			if (parentWC3Object == null) {
				this.outer.LOGGER.error(
						"Parent object is null for " + customUnitData.getNewId() + ":" + customUnitData.getOldId());
				throw new AssertionError("parentWC3Object cannot be null");
//				this.parentWC3Object = new Element("", new DataTable());
			}
			this.customUnitData = customUnitData;
		}

		public boolean hasCustomField(final War3ID field, final int level) {
			return getMatchingChange(field, level) != null;
		}

		public boolean hasEditorData() {
			return (this.customUnitData != null) && (this.customUnitData.getChanges().size() > 0);
		}

		public boolean isCustom() {
			return this.outer.editorData.getCustom().containsKey(getAlias());
		}

		public void setField(final War3ID field, final int level, final String value) {
			if (value.equals(getFieldStringFromSLKs(field, level))) {
				if (!value.equals(getFieldAsString(field, level))) {
					fireChangedEvent(field, level);
				}
				else {
				}
				resetFieldToDefaults(field, level);
				return;
			}
			final Change matchingChange = getOrCreateMatchingChange(field, level);
			matchingChange.setStrval(value);
			matchingChange.setVartype(War3ObjectDataChangeset.VAR_TYPE_STRING);
			fireChangedEvent(field, level);
		}

		public void setField(final War3ID field, final int level, final boolean value) {
			if (value == (this.outer.asInt(getFieldStringFromSLKs(field, level).trim()) == 1)) {
				if (value != getFieldAsBoolean(field, level)) {
					fireChangedEvent(field, level);
				}
				resetFieldToDefaults(field, level);
				return;
			}
			final Change matchingChange = getOrCreateMatchingChange(field, level);
			matchingChange.setBoolval(value);
			matchingChange.setVartype(War3ObjectDataChangeset.VAR_TYPE_BOOLEAN);
			fireChangedEvent(field, level);
		}

		public void setField(final War3ID field, final int level, final int value) {
			if (value == this.outer.asInt(getFieldStringFromSLKs(field, level).trim())) {
				if (value != getFieldAsInteger(field, level)) {
					fireChangedEvent(field, level);
				}
				resetFieldToDefaults(field, level);
				return;
			}
			final Change matchingChange = getOrCreateMatchingChange(field, level);
			matchingChange.setLongval(value);
			matchingChange.setVartype(War3ObjectDataChangeset.VAR_TYPE_INT);
			fireChangedEvent(field, level);
		}

		public void resetFieldToDefaults(final War3ID field, final int level) {
			final Change existingChange = getMatchingChange(field, level);
			if ((existingChange != null) && (this.customUnitData != null)) {
				this.customUnitData.getChanges().delete(field, existingChange);
				fireChangedEvent(field, level);
			}
			return;
		}

		public void setField(final War3ID field, final int level, final float value) {
			if (Math.abs(value - this.outer.asFloat(getFieldStringFromSLKs(field, level).trim())) < 0.00001f) {
				if (Math.abs(value - getFieldAsFloat(field, level)) > 0.00001f) {
					fireChangedEvent(field, level);
				}
				resetFieldToDefaults(field, level);
				return;
			}
			final Change matchingChange = getOrCreateMatchingChange(field, level);
			matchingChange.setRealval(value);
			final boolean unsigned = this.outer.sourceSLKMetaData.get(field.asStringValue())
					.getField("type").equals("unreal");
			matchingChange.setVartype(
					unsigned ? War3ObjectDataChangeset.VAR_TYPE_UNREAL : War3ObjectDataChangeset.VAR_TYPE_REAL);
			fireChangedEvent(field, level);
		}

		private Change getOrCreateMatchingChange(final War3ID field, final int level) {
			if (this.customUnitData == null) {
				final War3ID war3Id = War3ID.fromString(this.parentWC3Object.getId());
				final ObjectDataChangeEntry newCustomUnitData = new ObjectDataChangeEntry(war3Id, War3ID.NONE);
				this.outer.editorData.getOriginal().put(war3Id, newCustomUnitData);
				this.customUnitData = newCustomUnitData;
			}
			Change matchingChange = getMatchingChange(field, level);
			if (matchingChange == null) {
				final ChangeMap changeMap = this.customUnitData.getChanges();
				final List<Change> changeList = changeMap.get(field);
				matchingChange = new Change();
				matchingChange.setId(field);
				matchingChange.setLevel(level);
				if (this.outer.editorData.extended()) {
					// dunno why, but Blizzard sure likes those dataptrs in the ability data
					// my code should grab 0 when the metadata lacks this field
					matchingChange.setDataptr(
							this.outer.sourceSLKMetaData.get(field.asStringValue()).getFieldValue("data"));
				}
				if (changeList == null) {
					changeMap.add(field, matchingChange);
				}
				else {
					boolean insertedChange = false;
					for (int i = 0; i < changeList.size(); i++) {
						if (changeList.get(i).getLevel() > level) {
							insertedChange = true;
							changeList.add(i, matchingChange);
							break;
						}
					}
					if (!insertedChange) {
						changeList.add(changeList.size(), matchingChange);
					}
				}
			}
			return matchingChange;
		}

		public String getFieldAsString(final War3ID field, final int level) {
			final Change matchingChange = getMatchingChange(field, level);
			if (matchingChange != null) {
				if (matchingChange.getVartype() == War3ObjectDataChangeset.VAR_TYPE_INT) {
					return Integer.toString(matchingChange.getLongval());
				}
				if (matchingChange.getVartype() != War3ObjectDataChangeset.VAR_TYPE_STRING) {
					throw new IllegalStateException(
							"Requested string value of '" + field + "' from '" + this.parentWC3Object.getId()
									+ "', but this field was not a string! vartype=" + matchingChange.getVartype());
				}
				return matchingChange.getStrval();
			}
			// no luck with custom data, look at the standard data
			return getFieldStringFromSLKs(field, level);
		}

		private Change getMatchingChange(final War3ID field, final int level) {
			Change matchingChange = null;
			if (this.customUnitData == null) {
				return null;
			}
			final List<Change> changeList = this.customUnitData.getChanges().get(field);
			if (changeList != null) {
				for (final Change change : changeList) {
					if (change.getLevel() == level) {
						matchingChange = change;
						break;
					}
				}
			}
			return matchingChange;
		}

		public String readSLKTag(final String key) {
			if (this.outer.metaNameToMetaId.containsKey(key)) {
				return getFieldAsString(this.outer.metaNameToMetaId.get(key), 0);
			}
			if ((this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.ABILITIES)
					&& key.startsWith("Data")) {
				for (final String metaKeyString : this.outer.sourceSLKMetaData.keySet()) {
					final GameObject metaField = this.outer.sourceSLKMetaData.get(metaKeyString);
					if ("data".equals(metaField.getField("field").toLowerCase())) {
						final String useSpecific = metaField.getField("useSpecific");
						final String[] specificUses = useSpecific.split(",");
						for (final String use : specificUses) {
							if (getAlias().asStringValue().equalsIgnoreCase(use)) {
								final int index = metaField.getFieldValue("index");
								if ((key.length() >= 5) && (key.charAt(4) == (('A' + index) - 1))) {
									final int level = Integer.parseInt(key.substring(5));
									return getFieldAsString(War3ID.fromString(metaField.getId()), level);
								}
							}
						}
					}
				}
			}
			return this.parentWC3Object.getField(key);
		}

		public boolean readSLKTagBoolean(final String key) {
			if (this.outer.metaNameToMetaId.containsKey(key)) {
				return getFieldAsBoolean(this.outer.metaNameToMetaId.get(key), 0);
			}
			if ((this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.ABILITIES)
					&& key.startsWith("Data")) {
				for (final String metaKeyString : this.outer.sourceSLKMetaData.keySet()) {
					final GameObject metaField = this.outer.sourceSLKMetaData.get(metaKeyString);
					if ("data".equals(metaField.getField("field").toLowerCase())) {
						final String useSpecific = metaField.getField("useSpecific");
						final String[] specificUses = useSpecific.split(",");
						for (final String use : specificUses) {
							if (getAlias().asStringValue().equalsIgnoreCase(use)) {
								final int index = metaField.getFieldValue("index");
								if ((key.length() >= 5) && (key.charAt(4) == (('A' + index) - 1))) {
									final int level = Integer.parseInt(key.substring(5));
									return getFieldAsBoolean(War3ID.fromString(metaField.getId()), level);
								}
							}
						}
					}
				}
			}
			return this.parentWC3Object.getFieldValue(key) == 1;
		}

		public int readSLKTagInt(final String key) {
			if (this.outer.metaNameToMetaId.containsKey(key)) {
				return getFieldAsInteger(this.outer.metaNameToMetaId.get(key), 0);
			}
			if ((this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.ABILITIES)
					&& key.startsWith("Data")) {
				for (final String metaKeyString : this.outer.sourceSLKMetaData.keySet()) {
					final GameObject metaField = this.outer.sourceSLKMetaData.get(metaKeyString);
					if ("data".equals(metaField.getField("field").toLowerCase())) {
						final String useSpecific = metaField.getField("useSpecific");
						final String[] specificUses = useSpecific.split(",");
						for (final String use : specificUses) {
							if (getAlias().asStringValue().equalsIgnoreCase(use)) {
								final int index = metaField.getFieldValue("index");
								if ((key.length() >= 5) && (key.charAt(4) == (('A' + index) - 1))) {
									final int level = Integer.parseInt(key.substring(5));
									return getFieldAsInteger(War3ID.fromString(metaField.getId()), level);
								}
							}
						}
					}
				}
			}
			return this.parentWC3Object.getFieldValue(key);
		}

		public float readSLKTagFloat(final String key) {
			if (this.outer.metaNameToMetaId.containsKey(key)) {
				return getFieldAsFloat(this.outer.metaNameToMetaId.get(key), 0);
			}
			if ((this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.ABILITIES)
					&& key.startsWith("Data")) {
				for (final String metaKeyString : this.outer.sourceSLKMetaData.keySet()) {
					final GameObject metaField = this.outer.sourceSLKMetaData.get(metaKeyString);
					if ("data".equals(metaField.getField("field").toLowerCase())) {
						final String useSpecific = metaField.getField("useSpecific");
						final String[] specificUses = useSpecific.split(",");
						for (final String use : specificUses) {
							if (getAlias().asStringValue().equalsIgnoreCase(use)) {
								final int index = metaField.getFieldValue("index");
								if ((key.length() >= 5) && (key.charAt(4) == (('A' + index) - 1))) {
									final int level = Integer.parseInt(key.substring(5));
									return getFieldAsFloat(War3ID.fromString(metaField.getId()), level);
								}
							}
						}
					}
				}
			}
			try {
				return Float.parseFloat(this.parentWC3Object.getField(key));
			}
			catch (final NumberFormatException exc) {
				return Float.NaN;
			}
		}

		public String getName() {
			String name = getFieldAsString(this.outer.editorData.getNameField(),
					this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.UPGRADES ? 1 : 0);
			boolean nameKnown = name.length() >= 1;
			if (!nameKnown && !readSLKTag("code").equals(getAlias().toString()) && (readSLKTag("code").length() >= 4)
					&& !isCustom()) {
				final MutableObjectDataMutableGameObject codeObject = this.outer.get(War3ID.fromString(readSLKTag("code").substring(0, 4)));
				if (codeObject != null) {
					name = codeObject.getName();
					nameKnown = true;
				}
			}
			String suf = "";
						{
				final Object _sw30 = this.outer.worldEditorDataType;
					if ((((Enum<?>) _sw30).name().equals("ABILITIES"))) {

										suf = getFieldAsString(this.outer.ABIL_EDITOR_SUFFIX, 0);


					}
					else if ((((Enum<?>) _sw30).name().equals("BUFFS_EFFECTS"))) {

										final String editorName = getFieldAsString(this.outer.BUFF_EDITOR_NAME, 0);
										if (!nameKnown && (editorName.length() > 1)) {
											name = editorName;
											nameKnown = true;
										}
										final String buffTip = getFieldAsString(this.outer.BUFF_BUFFTIP, 0);
										if (!nameKnown && (buffTip.length() > 1)) {
											name = buffTip;
											nameKnown = true;
										}
										suf = getFieldAsString(this.outer.BUFF_EDITOR_SUFFIX, 0);


					}
					else if ((((Enum<?>) _sw30).name().equals("DESTRUCTIBLES"))) {

										suf = getFieldAsString(this.outer.DESTRUCTABLE_EDITOR_SUFFIX, 0);


					}
					else if ((((Enum<?>) _sw30).name().equals("DOODADS"))) {



					}
					else if ((((Enum<?>) _sw30).name().equals("ITEM"))) {



					}
					else if ((((Enum<?>) _sw30).name().equals("UNITS"))) {

										if (getFieldAsBoolean(this.outer.UNIT_CAMPAIGN, 0) && Character.isUpperCase(getAlias().charAt(0))) {
											name = getFieldAsString(this.outer.HERO_PROPER_NAMES, 0);
											if (name.contains(",")) {
												name = name.split(",")[0];
											}
										}
										suf = getFieldAsString(this.outer.UNIT_EDITOR_SUFFIX, 0);


					}
					else if ((((Enum<?>) _sw30).name().equals("UPGRADES"))) {

										suf = getFieldAsString(this.outer.UPGRADE_EDITOR_SUFFIX, 1);


					}
			}
			if (nameKnown/* && name.startsWith("WESTRING") */) {
				if (!name.contains(" ")) {
					// name = WEString.getString(name);
				}
				else {
					final String[] names = name.split(" ");
					name = "";
					for (final String subName : names) {
						if (name.length() > 0) {
							name += " ";
						}
						// if (subName.startsWith("WESTRING")) {
						// name += WEString.getString(subName);
						// } else {
						name += subName;
						// }
					}
				}
				if (name.startsWith("\"") && name.endsWith("\"")) {
					name = name.substring(1, name.length() - 1);
				}
			}
			if (!nameKnown) {
				name = this.outer.worldEditStrings.getString("WESTRING_UNKNOWN") + " '"
						+ getAlias().toString() + "'";
			}
			if ((suf.length() > 0) && !suf.equals("_")) {
				// if (suf.startsWith("WESTRING")) {
				// suf = WEString.getString(suf);
				// }
				if (!suf.startsWith(" ")) {
					name += " ";
				}
				name += suf;
			}
			return name;
		}

		public String getLegacyName() {
			if (!isCustom()) {
				final String legacyNameIfAvailable = this.parentWC3Object.getLegacyName();
				if (legacyNameIfAvailable != null) {
					return legacyNameIfAvailable;
				}
			}
			return "custom_" + getAlias().toString();
		}

		private String getFieldStringFromSLKs(final War3ID field, final int level) {
			final GameObject metaData = this.outer.sourceSLKMetaData.get(field.asStringValue());
			if (metaData == null) {
				if (this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.UNITS) {
					if (this.outer.ROC_SUPPORT_URAC.equals(field)) {
						return this.parentWC3Object.getField("race");
					}
					else if (this.outer.ROC_SUPPORT_UCAM.equals(field)) {
						return "0";
					}
					else if (this.outer.ROC_SUPPORT_USPE.equals(field)) {
						return this.parentWC3Object.getField("special");
					}
					else if (this.outer.ROC_SUPPORT_UBDG.equals(field)) {
						return this.parentWC3Object.getField("isbldg");
					}
				}
				throw new IllegalStateException("Program requested " + field.toString() + " from "
						+ this.outer.worldEditorDataType);
			}
			if (this.parentWC3Object == null) {
				throw new IllegalStateException("corrupted unit, no parent unit id");
			}
			int index = metaData.getFieldValue("index");
			if (index != -1) {
				if (level > 0) {
					index = level - 1;
				}
				final String fieldStringValue = this.parentWC3Object
						.getField(getEditorMetaDataDisplayKey(level, metaData), index);
				return fieldStringValue;
			}
			final String fieldStringValue = this.parentWC3Object.getField(getEditorMetaDataDisplayKey(level, metaData));
			return fieldStringValue;
		}

		public int getFieldAsInteger(final War3ID field, final int level) {
			final Change matchingChange = getMatchingChange(field, level);
			if (matchingChange != null) {
				if (matchingChange.getVartype() != War3ObjectDataChangeset.VAR_TYPE_INT) {
					if (matchingChange.getVartype() == War3ObjectDataChangeset.VAR_TYPE_UNREAL) {
						return (int) matchingChange.getRealval();
					}
					throw new IllegalStateException(
							"Requested integer value of '" + field + "' from '" + this.parentWC3Object.getId()
									+ "', but this field was not an int! vartype=" + matchingChange.getVartype());
				}
				return matchingChange.getLongval();
			}
			// no luck with custom data, look at the standard data
			try {
				return Integer.parseInt(getFieldStringFromSLKs(field, level));
			}
			catch (final NumberFormatException e) {
				return 0;
			}
		}

		public boolean getFieldAsBoolean(final War3ID field, final int level) {
			final Change matchingChange = getMatchingChange(field, level);
			if (matchingChange != null) {
				if (matchingChange.getVartype() != War3ObjectDataChangeset.VAR_TYPE_BOOLEAN) {
					if (matchingChange.getVartype() == War3ObjectDataChangeset.VAR_TYPE_INT) {
						return matchingChange.getLongval() == 1;
					}
					else {
						throw new IllegalStateException(
								"Requested boolean value of '" + field + "' from '" + this.parentWC3Object.getId()
										+ "', but this field was not a bool! vartype=" + matchingChange.getVartype());
					}
				}
				return matchingChange.isBoolval();
			}
			// no luck with custom data, look at the standard data
			try {
				return Integer.parseInt(getFieldStringFromSLKs(field, level)) == 1;
			}
			catch (final NumberFormatException e) {
				return false;
			}
		}

		public float getFieldAsFloat(final War3ID field, final int level) {
			final Change matchingChange = getMatchingChange(field, level);
			if (matchingChange != null) {
				if ((matchingChange.getVartype() != War3ObjectDataChangeset.VAR_TYPE_REAL)
						&& (matchingChange.getVartype() != War3ObjectDataChangeset.VAR_TYPE_UNREAL)) {
					throw new IllegalStateException(
							"Requested float value of '" + field + "' from '" + this.parentWC3Object.getId()
									+ "', but this field was not a float! vartype=" + matchingChange.getVartype());
				}
				return matchingChange.getRealval();
			}
			// no luck with custom data, look at the standard data
			try {
				return Float.parseFloat(getFieldStringFromSLKs(field, level));
			}
			catch (final NumberFormatException e) {
				return 0;
			}
		}

		public War3ID getAlias() {
			if (this.customUnitData == null) {
				return War3ID.fromString(this.parentWC3Object.getId());
			}
			if (War3ID.NONE.equals(this.customUnitData.getNewId())) {
				return this.customUnitData.getOldId();
			}
			return this.customUnitData.getNewId();
		}

		public War3ID getCode() {
			if (this.customUnitData == null) {
				if ((this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.ABILITIES)
						|| (this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.BUFFS_EFFECTS)) {
					return War3ID.fromString(this.parentWC3Object.getField("code"));
				}
				else {
					return War3ID.fromString(this.parentWC3Object.getId());
				}
			}
			if (War3ID.NONE.equals(this.customUnitData.getNewId())) {
				if ((this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.ABILITIES)
						|| (this.outer.worldEditorDataType == MutableObjectDataWorldEditorDataType.BUFFS_EFFECTS)) {
					return War3ID.fromString(this.parentWC3Object.getField("code"));
				}
				else {
					return this.customUnitData.getOldId();
				}
			}
			return this.customUnitData.getOldId();
		}

	}
