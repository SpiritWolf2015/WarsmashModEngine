package com.etheller.warsmash.parsers.jass;

import com.etheller.interpreter.ast.function.JassFunction;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.WarsmashUI;

public class CommonEnvironmentInitPart3 {
	public WarsmashUI meleeUI;
	public HandleJassType eventType;
	public HandleJassType dialogType;
	public HandleJassType destructableType;
	public HandleJassType unitType;
	public HandleJassType playerType;
	public HandleJassType itemType;
	public War3MapViewer war3MapViewer;
	public JassProgram jassProgramVisitor;
	public HandleJassType soundType;
	public HandleJassType texttagType;
	public HandleJassType itemtypeType;
	public JassFunction createUnitFxn;
	public final CommonEnvironment outer;
	public CommonEnvironmentInitPart3(final CommonEnvironment outer, final WarsmashUI meleeUI,
			final HandleJassType eventType, final HandleJassType dialogType, final HandleJassType destructableType,
			final HandleJassType unitType, final HandleJassType playerType, final HandleJassType itemType,
			final War3MapViewer war3MapViewer, final JassProgram jassProgramVisitor, final HandleJassType soundType,
			final HandleJassType texttagType, final HandleJassType itemtypeType, final JassFunction createUnitFxn) {
		this.outer = outer;
		this.meleeUI = meleeUI;
		this.eventType = eventType;
		this.dialogType = dialogType;
		this.destructableType = destructableType;
		this.unitType = unitType;
		this.playerType = playerType;
		this.itemType = itemType;
		this.war3MapViewer = war3MapViewer;
		this.jassProgramVisitor = jassProgramVisitor;
		this.soundType = soundType;
		this.texttagType = texttagType;
		this.itemtypeType = itemtypeType;
		this.createUnitFxn = createUnitFxn;

	}

	public void run() {

			jassProgramVisitor.getJassNativeManager().createNative("GetClickedDialog",
					new JassNative849_GetClickedDialog(dialogType));
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentFinishSoonTimeRemaining",
					new JassNative848_GetTournamentFinishSoonTimeRemaining());
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentFinishNowRule",
					new JassNative847_GetTournamentFinishNowRule());
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentFinishNowPlayer",
					new JassNative846_GetTournamentFinishNowPlayer());
			jassProgramVisitor.getJassNativeManager().createNative("GetTournamentScore",
					new JassNative845_GetTournamentScore());
			jassProgramVisitor.getJassNativeManager().createNative("GetSaveBasicFilename",
					new JassNative844_GetSaveBasicFilename());
			jassProgramVisitor.getJassNativeManager().createNative("TriggerRegisterPlayerEvent",
					new JassNative843_TriggerRegisterPlayerEvent(eventType));
			// 待办：this.outer 之后部分在顺序上不一致
			jassProgramVisitor.getJassNativeManager().createNative("EnumDestructablesInRect",
					new JassNative842_EnumDestructablesInRect(this.outer));

			jassProgramVisitor.getJassNativeManager().createNative("GetCameraMargin",
					new JassNative841_GetCameraMargin(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMinX",
					new JassNative840_GetCameraBoundMinX(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMinY",
					new JassNative839_GetCameraBoundMinY(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMaxX",
					new JassNative838_GetCameraBoundMaxX(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetCameraBoundMaxY",
					new JassNative837_GetCameraBoundMaxY(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetCameraBounds",
					new JassNative836_SetCameraBounds(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetDayNightModels",
					new JassNative835_SetDayNightModels(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTerrainFogEx",
					new JassNative834_SetTerrainFogEx(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("ResetTerrainFog",
					new JassNative833_ResetTerrainFog(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("NewSoundEnvironment",
					new JassNative832_NewSoundEnvironment());
			jassProgramVisitor.getJassNativeManager().createNative("CreateMIDISound",
					new JassNative831_CreateMIDISound(soundType));
			jassProgramVisitor.getJassNativeManager().createNative("GetFloatGameState",
					new JassNative830_GetFloatGameState(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetIntegerGameState",
					new JassNative829_GetIntegerGameState());
			jassProgramVisitor.getJassNativeManager().createNative("SetFloatGameState",
					new JassNative828_SetFloatGameState(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("StartSound",
					new JassNative827_StartSound());
			jassProgramVisitor.getJassNativeManager().createNative("SetMapMusic",
					new JassNative826_SetMapMusic(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("PlayMusic",
					new JassNative825_PlayMusic(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("PlayMusicEx",
					new JassNative824_PlayMusicEx(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("StopMusic",
					new JassNative823_StopMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("ResumeMusic",
					new JassNative822_ResumeMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("PlayThematicMusic",
					new JassNative821_PlayThematicMusic(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("PlayThematicMusicEx",
					new JassNative820_PlayThematicMusicEx(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("EndThematicMusic",
					new JassNative819_EndThematicMusic(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetMusicVolume",
					new JassNative818_SetMusicVolume(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetMusicPlayPosition",
					new JassNative817_SetMusicPlayPosition(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("SetThematicMusicPlayPosition",
					new JassNative816_SetThematicMusicPlayPosition(meleeUI));
			jassProgramVisitor.getJassNativeManager().createNative("GetSoundDuration",
					new JassNative815_GetSoundDuration());

			// 文字标签
			jassProgramVisitor.getJassNativeManager().createNative("CreateTextTag",
					new JassNative814_CreateTextTag(texttagType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("DestroyTextTag",
					new JassNative813_DestroyTextTag(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagText",
					new JassNative812_SetTextTagText(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagPos",
					new JassNative811_SetTextTagPos(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagPosUnit",
					new JassNative810_SetTextTagPosUnit(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagColor",
					new JassNative809_SetTextTagColor());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagVelocity",
					new JassNative808_SetTextTagVelocity());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagVisibility",
					new JassNative807_SetTextTagVisibility());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagSuspended",
					new JassNative806_SetTextTagSuspended());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagPermanent",
					new JassNative805_SetTextTagPermanent());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagAge",
					new JassNative804_SetTextTagAge());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagLifespan",
					new JassNative803_SetTextTagLifespan());
			jassProgramVisitor.getJassNativeManager().createNative("SetTextTagFadepoint",
					new JassNative802_SetTextTagFadepoint());

			jassProgramVisitor.getJassNativeManager().createNative("CreateItem",
					new JassNative801_CreateItem(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("BlzCreateItemWithSkin",
					new JassNative800_BlzCreateItemWithSkin(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveItem",
					new JassNative799_RemoveItem(meleeUI, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemPlayer",
					new JassNative798_GetItemPlayer(playerType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemTypeId",
					new JassNative797_GetItemTypeId());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemX",
					new JassNative796_GetItemX());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemY",
					new JassNative795_GetItemY());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemPosition",
					new JassNative794_SetItemPosition(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("SetItemDropOnDeath",
					new JassNative793_SetItemDropOnDeath());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemDroppable",
					new JassNative792_SetItemDroppable());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemPawnable",
					new JassNative791_SetItemPawnable());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemInvulnerable",
					new JassNative790_SetItemInvulnerable());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemInvulnerable",
					new JassNative789_IsItemInvulnerable());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemVisible",
					new JassNative788_SetItemVisible());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemVisible",
					new JassNative787_IsItemVisible());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemPowerup",
					new JassNative786_IsItemPowerup());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemSellable",
					new JassNative785_IsItemSellable());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemPawnable",
					new JassNative784_IsItemPawnable());
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPowerup",
					new JassNative783_IsItemIdPowerup(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdSellable",
					new JassNative782_IsItemIdSellable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPawnable",
					new JassNative781_IsItemIdPawnable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("IsItemIdPerishable",
					new JassNative780_IsItemIdPerishable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("EnumItemsInRect",
					new JassNative779_EnumItemsInRect(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemLevel",
					new JassNative778_GetItemLevel());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemType",
					new JassNative777_GetItemType(itemtypeType));
			jassProgramVisitor.getJassNativeManager().createNative("SetItemDropID",
					new JassNative776_SetItemDropID());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemDropID",
					new JassNative775_GetItemDropID());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemName",
					new JassNative774_GetItemName(war3MapViewer));
			jassProgramVisitor.getJassNativeManager().createNative("GetItemCharges",
					new JassNative773_GetItemCharges());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemCharges",
					new JassNative772_SetItemCharges());
			jassProgramVisitor.getJassNativeManager().createNative("GetItemUserData",
					new JassNative771_GetItemUserData());
			jassProgramVisitor.getJassNativeManager().createNative("SetItemUserData",
					new JassNative770_SetItemUserData());
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddItemById",
					new JassNative769_UnitAddItemById(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("UnitAddItemToSlotById",
					new JassNative768_UnitAddItemToSlotById(itemType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ChooseRandomItem",
					new JassNative767_ChooseRandomItem(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("ChooseRandomItemEx",
					new JassNative766_ChooseRandomItemEx(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateDestructable",
					new JassNative765_CreateDestructable(destructableType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("BlzCreateDestructableWithSkin",
					new JassNative764_BlzCreateDestructableWithSkin(destructableType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("CreateDestructableZ",
					new JassNative763_CreateDestructableZ(destructableType, this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("KillDestructable",
					new JassNative762_KillDestructable(this.outer));
			jassProgramVisitor.getJassNativeManager().createNative("RemoveDestructable",
					new JassNative761_RemoveDestructable(this.outer));

			this.outer.createUnitFxn = new JassNative760_RemoveDestructable(unitType, this.outer);
	}
}
