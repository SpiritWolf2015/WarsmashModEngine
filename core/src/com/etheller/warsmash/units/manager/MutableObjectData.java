package com.etheller.warsmash.units.manager;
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

public final class MutableObjectData {
	 static final Logger LOGGER = LogManager.getLogger(MutableObjectData.class);

	 static final War3ID ROC_SUPPORT_URAC = War3ID.fromString("urac");
	 static final War3ID ROC_SUPPORT_UCAM = War3ID.fromString("ucam");
	 static final War3ID ROC_SUPPORT_USPE = War3ID.fromString("uspe");
	 static final War3ID ROC_SUPPORT_UBDG = War3ID.fromString("ubdg");

	 final MutableObjectDataWorldEditorDataType worldEditorDataType;
	private final ObjectData sourceSLKData;
	 final ObjectData sourceSLKMetaData;
	 final War3ObjectDataChangeset editorData;
	private Set<War3ID> cachedKeySet;
	 final Map<String, War3ID> metaNameToMetaId;
	private final Map<War3ID, MutableObjectDataMutableGameObject> cachedKeyToGameObject;
	 final MutableObjectDataChangeNotifier changeNotifier;
	 final WorldEditStrings worldEditStrings;

	public MutableObjectData(final WorldEditStrings worldEditStrings, final MutableObjectDataWorldEditorDataType worldEditorDataType,
			final ObjectData sourceSLKData, final ObjectData sourceSLKMetaData,
			final War3ObjectDataChangeset editorData) {
		this.worldEditStrings = worldEditStrings;
		this.worldEditorDataType = worldEditorDataType;
		resolveStringReferencesInNames(sourceSLKData);
		this.sourceSLKData = sourceSLKData;
		this.sourceSLKMetaData = sourceSLKMetaData;
		this.editorData = editorData;
		this.metaNameToMetaId = new HashMap<>();
		for (final String metaKeyString : sourceSLKMetaData.keySet()) {
			final War3ID metaKey = War3ID.fromString(metaKeyString);
			this.metaNameToMetaId.put(sourceSLKMetaData.get(metaKeyString).getField("field"), metaKey);
		}
		this.cachedKeyToGameObject = new HashMap<>();
		this.changeNotifier = new MutableObjectDataChangeNotifier();
	}

	// TODO remove this hack
	public War3ObjectDataChangeset getEditorData() {
		return this.editorData;
	}

	private void resolveStringReferencesInNames(final ObjectData sourceSLKData) {
		for (final String key : sourceSLKData.keySet()) {
			final GameObject gameObject = sourceSLKData.get(key);
			String name = gameObject.getField("Name");
			final String suffix = gameObject.getField("EditorSuffix");
			if (name.startsWith("WESTRING")) {
				if (!name.contains(" ")) {
					name = this.worldEditStrings.getString(name);
				}
				else {
					final String[] names = name.split(" ");
					name = "";
					for (final String subName : names) {
						if (name.length() > 0) {
							name += " ";
						}
						if (subName.startsWith("WESTRING")) {
							name += this.worldEditStrings.getString(subName);
						}
						else {
							name += subName;
						}
					}
				}
				if (name.startsWith("\"") && name.endsWith("\"")) {
					name = name.substring(1, name.length() - 1);
				}
				gameObject.setField("Profile", "Name", name);
			}
			if (suffix.startsWith("WESTRING")) {
				gameObject.setField("Profile", "EditorSuffix", this.worldEditStrings.getString(suffix));
			}
		}
	}

	public void mergeChangset(final War3ObjectDataChangeset changeset) {
		final List<War3ID> newObjects = new ArrayList<>();
		final Map<War3ID, War3ID> previousAliasToNewAlias = new HashMap<>();
		for (final Map.Entry<War3ID, ObjectDataChangeEntry> entry : changeset.getCustom()) {

//			final String newId = JOptionPane.showInputDialog("Choose UNIT ID");
			final War3ID nextDefaultEditorId = /* War3ID.fromString(newId); */getNextDefaultEditorId(
					War3ID.fromString(entry.getKey().charAt(0) + "000"));
			;
			LOGGER.info("Merging " + nextDefaultEditorId + " for  " + entry.getKey());
			// createNew API will notifier the changeNotifier
			final MutableObjectDataMutableGameObject newObject = createNew(nextDefaultEditorId, entry.getValue().getOldId(), false);
			for (final Map.Entry<War3ID, List<Change>> changeList : entry.getValue().getChanges()) {
				newObject.customUnitData.getChanges().add(changeList.getKey(), changeList.getValue());
			}
			newObjects.add(nextDefaultEditorId);
			previousAliasToNewAlias.put(entry.getKey(), nextDefaultEditorId);
		}
		final War3ID[] fieldsToCheck = this.worldEditorDataType == MutableObjectDataWorldEditorDataType.UNITS
				? new War3ID[] { War3ID.fromString("utra"), War3ID.fromString("uupt"), War3ID.fromString("ubui") }
				: new War3ID[] {};
		for (final War3ID unitId : newObjects) {
			final MutableObjectDataMutableGameObject unit = get(unitId);
			for (final War3ID field : fieldsToCheck) {
				final String techtreeString = unit.getFieldAsString(field, 0);
				final java.util.List<String> techList = Arrays.asList(techtreeString.split(","));
				final ArrayList<String> resultingTechList = new ArrayList<>();
				for (final String tech : techList) {
					if (tech.length() == 4) {
						final War3ID newTechId = previousAliasToNewAlias.get(War3ID.fromString(tech));
						if (newTechId != null) {
							resultingTechList.add(newTechId.toString());
						}
						else {
							resultingTechList.add(tech);
						}
					}
					else {
						resultingTechList.add(tech);
					}
				}
				final StringBuilder sb = new StringBuilder();
				for (final String tech : resultingTechList) {
					if (sb.length() > 0) {
						sb.append(",");
					}
					sb.append(tech);
				}
				unit.setField(field, 0, sb.toString());
			}
		}
		this.changeNotifier.objectsCreated(newObjects.toArray(new War3ID[newObjects.size()]));
	}

	public War3ObjectDataChangeset copySelectedObjects(final List<MutableObjectDataMutableGameObject> objectsToCopy) {
		final War3ObjectDataChangeset changeset = new War3ObjectDataChangeset(this.editorData.getExpectedKind());
		final War3ID[] fieldsToCheck = this.worldEditorDataType == MutableObjectDataWorldEditorDataType.UNITS
				? new War3ID[] { War3ID.fromString("utra"), War3ID.fromString("uupt"), War3ID.fromString("ubui") }
				: new War3ID[] {};
		final Map<War3ID, War3ID> previousAliasToNewAlias = new HashMap<>();
		for (final MutableObjectDataMutableGameObject gameObject : objectsToCopy) {
			final ObjectDataChangeEntry gameObjectUserDataToCopy;
			final ObjectDataChangeEntry gameObjectUserData;
			final War3ID alias = gameObject.getAlias();
			if (this.editorData.getOriginal().containsKey(alias)) {
				gameObjectUserDataToCopy = this.editorData.getOriginal().get(alias);
				final War3ID newAlias = getNextDefaultEditorId(
						War3ID.fromString(gameObject.getCode().charAt(0) + "000"), changeset, this.sourceSLKData);
				gameObjectUserData = new ObjectDataChangeEntry(gameObjectUserDataToCopy.getOldId(), newAlias);
			}
			else if (this.editorData.getCustom().containsKey(alias)) {
				gameObjectUserDataToCopy = this.editorData.getCustom().get(alias);
				gameObjectUserData = new ObjectDataChangeEntry(gameObjectUserDataToCopy.getOldId(),
						gameObjectUserDataToCopy.getNewId());
			}
			else {
				gameObjectUserDataToCopy = null;
				final War3ID newAlias = getNextDefaultEditorId(
						War3ID.fromString(gameObject.getCode().charAt(0) + "000"), changeset, this.sourceSLKData);
				gameObjectUserData = new ObjectDataChangeEntry(
						gameObject.isCustom() ? gameObject.getCode() : gameObject.getAlias(), newAlias);
			}
			if (gameObjectUserDataToCopy != null) {
				for (final Map.Entry<War3ID, List<Change>> changeEntry : gameObjectUserDataToCopy.getChanges()) {
					for (final Change change : changeEntry.getValue()) {
						final Change newChange = new Change();
						newChange.copyFrom(change);
						gameObjectUserData.getChanges().add(change.getId(), newChange);
					}
				}
			}
			previousAliasToNewAlias.put(gameObject.getAlias(), gameObjectUserData.getNewId());
			changeset.getCustom().put(gameObjectUserData.getNewId(), gameObjectUserData);
		}
		final MutableObjectData changeEditManager = new MutableObjectData(this.worldEditStrings,
				this.worldEditorDataType, this.sourceSLKData, this.sourceSLKMetaData, changeset);
		for (final War3ID unitId : changeEditManager.keySet()) {
			final MutableObjectDataMutableGameObject unit = changeEditManager.get(unitId);
			for (final War3ID field : fieldsToCheck) {
				final String techtreeString = unit.getFieldAsString(field, 0);
				final java.util.List<String> techList = Arrays.asList(techtreeString.split(","));
				final ArrayList<String> resultingTechList = new ArrayList<>();
				for (final String tech : techList) {
					if (tech.length() == 4) {
						final War3ID newTechId = previousAliasToNewAlias.get(War3ID.fromString(tech));
						if (newTechId != null) {
							resultingTechList.add(newTechId.toString());
						}
						else {
							resultingTechList.add(tech);
						}
					}
					else {
						resultingTechList.add(tech);
					}
				}
				final StringBuilder sb = new StringBuilder();
				for (final String tech : resultingTechList) {
					if (sb.length() > 0) {
						sb.append(",");
					}
					sb.append(tech);
				}
				unit.setField(field, 0, sb.toString());
			}
		}
		return changeset;

	}

	public MutableObjectDataWorldEditorDataType getWorldEditorDataType() {
		return this.worldEditorDataType;
	}

	public ObjectData getSourceSLKMetaData() {
		return this.sourceSLKMetaData;
	}

	public void addChangeListener(final MutableObjectDataChangeListener listener) {
		this.changeNotifier.subscribe(listener);
	}

	public void removeChangeListener(final MutableObjectDataChangeListener listener) {
		this.changeNotifier.unsubscribe(listener);
	}

	/**
	 * Returns the set of all Unit IDs in the map, at the cost of a lot of time to
	 * go find them all.
	 *
	 * @return
	 */

	public Set<War3ID> keySet() {
		if (this.cachedKeySet == null) {
			final Set<War3ID> customUnitKeys = this.editorData.getCustom().keySet();
			final Set<War3ID> customKeys = new HashSet<>(customUnitKeys);
			for (final String standardUnitKey : this.sourceSLKData.keySet()) {
				if (standardUnitKey.length() > 4) {
					LOGGER.error("Omitting object data key because it is too long: " + standardUnitKey);
					continue;
				}
				customKeys.add(War3ID.fromString(standardUnitKey));
			}
			this.cachedKeySet = customKeys;
		}
		return this.cachedKeySet;
	}

	public void dropCachesHack() {
		this.cachedKeySet = null;
		this.cachedKeyToGameObject.clear();
	}

	public MutableObjectDataMutableGameObject get(final War3ID id) {
		MutableObjectDataMutableGameObject mutableGameObject = this.cachedKeyToGameObject.get(id);
		if (mutableGameObject == null) {
			if (this.editorData.getCustom().containsKey(id)) {
				final ObjectDataChangeEntry customUnitData = this.editorData.getCustom().get(id);
				GameObject parentWC3Object = this.sourceSLKData.get(customUnitData.getOldId().asStringValue());
				if (parentWC3Object == null) {
					LOGGER.error("Error parsing unit data: custom unit inherits from unknown id '"
							+ customUnitData.getOldId().asStringValue() + "'");
					parentWC3Object = GameObject.EMPTY;
				}
				mutableGameObject = new MutableObjectDataMutableGameObject(this, parentWC3Object, customUnitData);
				this.cachedKeyToGameObject.put(id, mutableGameObject);
			}
			else if (this.editorData.getOriginal().containsKey(id)) {
				final ObjectDataChangeEntry customUnitData = this.editorData.getOriginal().get(id);
				GameObject parentWC3Object = this.sourceSLKData.get(customUnitData.getOldId().asStringValue());
				if (parentWC3Object == null) {
					LOGGER.error("Error parsing unit data: standard unit modifies unknown id '"
							+ customUnitData.getOldId().asStringValue() + "'");
					parentWC3Object = GameObject.EMPTY;
				}
				mutableGameObject = new MutableObjectDataMutableGameObject(this, parentWC3Object, this.editorData.getOriginal().get(id));
				this.cachedKeyToGameObject.put(id, mutableGameObject);
			}
			else if (this.sourceSLKData.get(id.asStringValue()) != null) {
				GameObject parentWC3Object = this.sourceSLKData.get(id.asStringValue());
				if (parentWC3Object == null) {
					LOGGER.error("Error parsing unit data: id does not exist: '" + id.asStringValue() + "'");
					parentWC3Object = GameObject.EMPTY;
				}
				mutableGameObject = new MutableObjectDataMutableGameObject(this, parentWC3Object, null);
				this.cachedKeyToGameObject.put(id, mutableGameObject);
			}
		}
		return mutableGameObject;
	}

	public MutableObjectDataMutableGameObject createNew(final War3ID id, final War3ID parent) {
		return createNew(id, parent, true);
	}

	private MutableObjectDataMutableGameObject createNew(final War3ID id, final War3ID parent, final boolean fireListeners) {
		this.editorData.getCustom().put(id, new ObjectDataChangeEntry(parent, id));
		if (this.cachedKeySet != null) {
			this.cachedKeySet.add(id);
		}
		if (fireListeners) {
			this.changeNotifier.objectCreated(id);
		}
		return get(id);
	}

	public void remove(final War3ID id) {
		remove(id, true);
	}

	public void remove(final List<MutableObjectDataMutableGameObject> objects) {
		final List<War3ID> removedIds = new ArrayList<>();
		for (final MutableObjectDataMutableGameObject object : objects) {
			if (object.isCustom()) {
				remove(object.getAlias(), false);
				removedIds.add(object.getAlias());
			}
		}
		this.changeNotifier.objectsRemoved(removedIds.toArray(new War3ID[removedIds.size()]));
	}

	private MutableObjectDataMutableGameObject remove(final War3ID id, final boolean fireListeners) {
		final ObjectDataChangeEntry removedObject = this.editorData.getCustom().remove(id);
		final MutableObjectDataMutableGameObject removedMutableObj = this.cachedKeyToGameObject.remove(id);
		if (this.cachedKeySet != null) {
			this.cachedKeySet.remove(id);
		}
		if (fireListeners) {
			this.changeNotifier.objectRemoved(id);
		}
		return removedMutableObj /* might be null based on cache, don't use */;
	}

	private static boolean goodForId(final char c) {
		return Character.isDigit(c) || ((c >= 'A') && (c <= 'Z'));
	}

	public War3ID getNextDefaultEditorId(final War3ID startingId) {
		War3ID newId = startingId;
		while (this.editorData.getCustom().containsKeyCaseInsensitive(newId)
				|| (this.sourceSLKData.get(newId.toString()) != null) || !goodForId(newId.charAt(1))
				|| !goodForId(newId.charAt(2)) || !goodForId(newId.charAt(3))) {
			// TODO good code general solution
			if (newId.charAt(3) == 'Z') {
				if (newId.charAt(2) == 'Z') {
					if (newId.charAt(1) == 'Z') {
						newId = new War3ID(((newId.getValue() / (256 * 256 * 256)) * 256 * 256 * 256)
								+ (256 * 256 * 256) + '0' + ('0' * 256) + ('0' * 256 * 256));
					}
					else {
						newId = new War3ID(
								((newId.getValue() / (256 * 256)) * 256 * 256) + (256 * 256) + '0' + ('0' * 256));
					}
				}
				else {
					newId = new War3ID(((newId.getValue() / 256) * 256) + 256 + '0');
				}
			}
			else {
				newId = new War3ID(newId.getValue() + 1);
			}
		}
		return newId;
	}

	public static War3ID getNextDefaultEditorId(final War3ID startingId, final War3ObjectDataChangeset editorData,
			final ObjectData sourceSLKData) {
		War3ID newId = startingId;
		while (editorData.getCustom().containsKeyCaseInsensitive(newId) || (sourceSLKData.get(newId.toString()) != null)
				|| !goodForId(newId.charAt(1)) || !goodForId(newId.charAt(2)) || !goodForId(newId.charAt(3))) {
			newId = new War3ID(newId.getValue() + 1);
		}
		return newId;
	}

	 static final War3ID BUFF_EDITOR_NAME = War3ID.fromString("fnam");
	 static final War3ID BUFF_BUFFTIP = War3ID.fromString("ftip");
	 static final War3ID UNIT_CAMPAIGN = War3ID.fromString("ucam");
	 static final War3ID UNIT_EDITOR_SUFFIX = War3ID.fromString("unsf");
	 static final War3ID ABIL_EDITOR_SUFFIX = War3ID.fromString("ansf");
	 static final War3ID DESTRUCTABLE_EDITOR_SUFFIX = War3ID.fromString("bsuf");
	 static final War3ID BUFF_EDITOR_SUFFIX = War3ID.fromString("fnsf");
	 static final War3ID UPGRADE_EDITOR_SUFFIX = War3ID.fromString("gnsf");
	 static final War3ID HERO_PROPER_NAMES = War3ID.fromString("upro");

	 static final Set<War3ID> CATEGORY_FIELDS = new HashSet<>();
	private static final Set<War3ID> TEXT_FIELDS = new HashSet<>();
	private static final Set<War3ID> ICON_FIELDS = new HashSet<>();
	 static final Set<War3ID> FIELD_SETTINGS_FIELDS = new HashSet<>();

	static {
		// categorizing - I thought these would be changeFlags value "c", but no luck
		CATEGORY_FIELDS.add(War3ID.fromString("ubdg")); // is a building
		CATEGORY_FIELDS.add(War3ID.fromString("uspe")); // categorize special
		CATEGORY_FIELDS.add(War3ID.fromString("ucam")); // categorize campaign
		CATEGORY_FIELDS.add(War3ID.fromString("urac")); // race
		CATEGORY_FIELDS.add(War3ID.fromString("uine")); // in editor
		CATEGORY_FIELDS.add(War3ID.fromString("ucls")); // sort string (not a real field, fanmade)

		CATEGORY_FIELDS.add(War3ID.fromString("icla")); // item class

		CATEGORY_FIELDS.add(War3ID.fromString("bcat")); // destructible category

		CATEGORY_FIELDS.add(War3ID.fromString("dcat")); // doodad category

		CATEGORY_FIELDS.add(War3ID.fromString("aher")); // hero ability
		CATEGORY_FIELDS.add(War3ID.fromString("aite")); // item ability
		CATEGORY_FIELDS.add(War3ID.fromString("arac")); // ability race

		CATEGORY_FIELDS.add(War3ID.fromString("frac")); // buff race
		CATEGORY_FIELDS.add(War3ID.fromString("feff")); // is effect

		CATEGORY_FIELDS.add(War3ID.fromString("grac")); // upgrade race
		// field structure fields - doesn't seem to be changeFlags 's' like you might
		// hope
		FIELD_SETTINGS_FIELDS.add(War3ID.fromString("ubdg")); // unit is a builder
		FIELD_SETTINGS_FIELDS.add(War3ID.fromString("dvar")); // doodad variations
		FIELD_SETTINGS_FIELDS.add(War3ID.fromString("alev")); // ability level
		FIELD_SETTINGS_FIELDS.add(War3ID.fromString("glvl")); // upgrade max level
	}



	 static int asInt(final String text) {
		if ("#VALUE!".equals(text)) {
			return 0;
		}
		return text == null ? 0
				: "".equals(text) ? 0 : "-".equals(text) ? 0 : "_".equals(text) ? 0 : Integer.parseInt(text);
	}

	 static float asFloat(final String text) {
		return text == null ? 0
				: "".equals(text) ? 0 : "-".equals(text) ? 0 : "_".equals(text) ? 0 : Float.parseFloat(text);
	}



	public static String getEditorMetaDataDisplayKey(int level, final GameObject metaData) {
		final int index = metaData.getFieldValue("index");
		String metaDataName = metaData.getField("field");
		final int repeatCount = metaData.getFieldValue("repeat");
		final String upgradeHack = metaData.getField("appendIndex");
		final boolean repeats = (repeatCount > 0) && !"0".equals(upgradeHack);
		final int data = metaData.getFieldValue("data");
		if (data > 0) {
			metaDataName += (char) ('A' + (data - 1));
		}
		if ("1".equals(upgradeHack)) {
			final int upgradeExtensionLevel = level - 1;
			if (upgradeExtensionLevel > 0) {
				metaDataName += Integer.toString(upgradeExtensionLevel);
			}
		}
		else if (repeats && ((index == -1) || (repeatCount >= 10))) {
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
		return metaDataName;
	}

	public static String getDisplayAsRawDataName(final MutableObjectDataMutableGameObject gameObject) {
		String aliasString = gameObject.getAlias().toString();
		if (!gameObject.getAlias().equals(gameObject.getCode())) {
			aliasString += ":" + gameObject.getCode().toString();
		}
		return aliasString + " (" + gameObject.getName() + ")";
	}
}
