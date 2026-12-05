package com.etheller.warsmash.units.collapsed;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.util.List;
import java.util.Map;

import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.units.custom.Change;
import com.etheller.warsmash.units.custom.ObjectDataChangeEntry;
import com.etheller.warsmash.units.custom.War3ObjectDataChangeset;
import com.etheller.warsmash.units.manager.MutableObjectDataWorldEditorDataType;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WorldEditStrings;

public class CollapsedObjectData {
	private static final Logger LOGGER = LogManager.getLogger(CollapsedObjectData.class);


	public static void apply(final WorldEditStrings worldEditStrings, final MutableObjectDataWorldEditorDataType worldEditorDataType,
			final ObjectData sourceSLKData, final ObjectData sourceSLKMetaData,
			final War3ObjectDataChangeset editorData) {
		if (worldEditorDataType == MutableObjectDataWorldEditorDataType.ABILITIES) {
			for (final String originalKey : sourceSLKData.keySet()) {
				final GameObject originalObject = sourceSLKData.get(originalKey);
				final String code = originalObject.getFieldAsString("code", 0);
				if (code != null) {
					final GameObject codeObject = sourceSLKData.get(code);
					if (codeObject != null) {
						sourceSLKData.inheritFrom(originalKey, code);
					}
				}
			}
		}
		for (final Map.Entry<War3ID, ObjectDataChangeEntry> entry : editorData.getCustom()) {
			final War3ID unitId = entry.getKey();
			final ObjectDataChangeEntry unitChanges = entry.getValue();
			final War3ID oldId = unitChanges.getOldId();
			final War3ID newId = unitChanges.getNewId();
			final String unitIdString = newId.toString();
			sourceSLKData.cloneUnit(oldId.asStringValue(), newId.asStringValue());
			final GameObject gameObject = sourceSLKData.get(unitIdString);
			if (gameObject != null) {
				for (final Map.Entry<War3ID, List<Change>> changeEntry : unitChanges.getChanges()) {
					final War3ID metaKey = changeEntry.getKey();
					final List<Change> changes = changeEntry.getValue();
					final GameObject metaDataField = sourceSLKMetaData.get(metaKey.asStringValue());
					if (metaDataField == null) {
						LOGGER.error("UNKNOWN META DATA FIELD: " + metaKey + " on " + unitId);
						continue;
					}
					applyChange(gameObject, changes, metaDataField);
				}
			}
		}
		for (final Map.Entry<War3ID, ObjectDataChangeEntry> entry : editorData.getOriginal()) {
			final War3ID unitId = entry.getKey();
			final ObjectDataChangeEntry unitChanges = entry.getValue();
			final War3ID oldId = unitChanges.getOldId();
			final War3ID newId = unitChanges.getNewId();
			final String unitIdString = oldId.toString();
			final GameObject gameObject = sourceSLKData.get(unitIdString);
			if (gameObject != null) {
				for (final Map.Entry<War3ID, List<Change>> changeEntry : unitChanges.getChanges()) {
					final War3ID metaKey = changeEntry.getKey();
					final List<Change> changes = changeEntry.getValue();
					final GameObject metaDataField = sourceSLKMetaData.get(metaKey.asStringValue());
					if (metaDataField == null) {
						LOGGER.error("UNKNOWN META DATA FIELD: " + metaKey + " on " + unitId);
						continue;
					}
					applyChange(gameObject, changes, metaDataField);
				}
			}
		}
		resolveStringReferencesInNames(worldEditStrings, sourceSLKData);
	}

	private static void applyChange(final GameObject gameObject, final List<Change> changes,
			final GameObject metaDataField) {
		for (final Change change : changes) {
			int level = change.getLevel();
			final String slk = metaDataField.getField("slk");
			int index = metaDataField.getFieldValue("index");
			String metaDataName = metaDataField.getField("field");
			final int repeatCount = metaDataField.getFieldValue("repeat");
			final String appendIndexMode = metaDataField.getField("appendIndex");
			final int data = metaDataField.getFieldValue("data");
			if (data > 0) {
				metaDataName += (char) ('A' + (data - 1));
			}
			if (repeatCount > 0) {
								{
					final Object _sw21 = appendIndexMode;
						if (("0".equals(_sw21))) {
							 {
												index = level - 1;

											}

						}
						else if (("1".equals(_sw21))) {
							 {
												final int upgradeExtensionLevel = level - 1;
												if (upgradeExtensionLevel > 0) {
													metaDataName += Integer.toString(upgradeExtensionLevel);
												}

											}

						}
						else if (("".equals(_sw21))) {
							 {
												if ((index == -1) || (repeatCount >= 10)) {
													if (level == 0) {
														level = 1;
													}
													if (repeatCount >= 10) {
														metaDataName += String.format("%2d", level).replace(' ', '0');
													}
													else {
														metaDataName += Integer.toString(level);
													}
												}
												else {
													index = level - 1;
												}

											}

						}
						else {
							 {
												if ((index == -1) || (repeatCount >= 10)) {
													if (level == 0) {
														level = 1;
													}
													if (repeatCount >= 10) {
														metaDataName += String.format("%2d", level).replace(' ', '0');
													}
													else {
														metaDataName += Integer.toString(level);
													}
												}
												else {
													index = level - 1;
												}

											}

						}
				}
			}
			final String slkKey = metaDataName;
						{
				final Object _sw20 = change.getVartype();
				final boolean _swMatched20 = ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_BOOLEAN)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_INT)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_REAL)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_STRING)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_UNREAL));
				do {
					if (((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_BOOLEAN))) {
						 {
										gameObject.setField(slk, slkKey, Integer.toString(change.getLongval()), index);
										break;
									}

					}
					if (((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_BOOLEAN)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_INT))) {
						 {
										gameObject.setField(slk, slkKey, Integer.toString(change.getLongval()), index);
										break;
									}

					}
					if (((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_BOOLEAN)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_INT)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_REAL))) {
						 {
										gameObject.setField(slk, slkKey, Float.toString(change.getRealval()), index);
										break;
									}

					}
					if (((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_BOOLEAN)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_INT)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_REAL)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_STRING))) {
						 {
										final String fieldValue = change.getStrval();
										if (index == -1) {
											gameObject.clearFieldList(slk, slkKey);
											final int indexOfComma = fieldValue.indexOf(",");
											if (indexOfComma != -1) {
												final String[] splitLine = fieldValue.split(",");
												for (int splitChunkId = 0; splitChunkId < splitLine.length; splitChunkId++) {
													gameObject.setField(slk, slkKey, splitLine[splitChunkId], splitChunkId);
												}
											}
											else {
												gameObject.setField(slk, slkKey, fieldValue, index);
											}
										}
										else {
											gameObject.setField(slk, slkKey, fieldValue, index);
										}
										break;
									}

					}
					if (((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_BOOLEAN)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_INT)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_REAL)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_STRING)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_UNREAL))) {
						 {
										gameObject.setField(slk, slkKey, Float.toString(change.getRealval()), index);
										break;
									}

					}
					if (((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_BOOLEAN)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_INT)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_REAL)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_STRING)) || ((((Number) _sw20).intValue() == War3ObjectDataChangeset.VAR_TYPE_UNREAL)) || !_swMatched20) {

										throw new IllegalStateException("Unsupported type: " + change.getVartype());

					}
				} while (false);
			throw new IllegalStateException("unreachable");
			}
		}
	}

	private static void resolveStringReferencesInNames(final WorldEditStrings worldEditStrings,
			final ObjectData sourceSLKData) {
		for (final String key : sourceSLKData.keySet()) {
			final GameObject gameObject = sourceSLKData.get(key);
			String name = gameObject.getField("Name");
			final String suffix = gameObject.getField("EditorSuffix");
			if (name.startsWith("WESTRING")) {
				if (!name.contains(" ")) {
					name = worldEditStrings.getString(name);
				}
				else {
					final String[] names = name.split(" ");
					name = "";
					for (final String subName : names) {
						if (name.length() > 0) {
							name += " ";
						}
						if (subName.startsWith("WESTRING")) {
							name += worldEditStrings.getString(subName);
						}
						else {
							name += subName;
						}
					}
				}
				if (name.startsWith("\"") && name.endsWith("\"")) {
					name = name.substring(1, name.length() - 1);
				}
				gameObject.setField("Name", name);
			}
			if (suffix.startsWith("WESTRING")) {
				gameObject.setField("EditorSuffix", worldEditStrings.getString(suffix));
			}
		}
	}
}
