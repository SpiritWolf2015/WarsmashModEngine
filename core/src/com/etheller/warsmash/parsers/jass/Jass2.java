package com.etheller.warsmash.parsers.jass;
import java.io.InputStreamReader;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.badlogic.gdx.utils.viewport.Viewport;
import com.etheller.interpreter.ast.debug.JassException;
import com.etheller.interpreter.ast.execution.JassThread;
import com.etheller.interpreter.ast.scope.TriggerExecutionScope;
import com.etheller.interpreter.ast.util.JassLog;
import com.etheller.interpreter.ast.util.JassProgram;
import com.etheller.interpreter.ast.value.HandleJassType;
import com.etheller.interpreter.ast.value.JassValue;
import com.etheller.interpreter.ast.value.JassValueVisitor;
import com.etheller.warsmash.datasources.DataSource;
import com.etheller.warsmash.parsers.fdf.GameUI;
import com.etheller.warsmash.viewer5.Scene;
import com.etheller.warsmash.viewer5.handlers.w3x.War3MapViewer;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.HandleIdAllocator;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.CPlayerAPI;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.config.War3MapConfig;
import com.etheller.warsmash.viewer5.handlers.w3x.ui.WarsmashUI;
import net.warsmash.parsers.jass.SmashJassParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Jass2 {
	static final Logger LOGGER = LogManager.getLogger(Jass2.class);

	public static final boolean REPORT_SYNTAX_ERRORS = true;

	public static CommonEnvironment loadCommon(final DataSource dataSource, final Viewport uiViewport,
			final Scene uiScene, final War3MapViewer war3MapViewer, final WarsmashUI meleeUI, final String... files) {

		final JassProgram jassProgramVisitor = new JassProgram();
		final CommonEnvironment environment = new CommonEnvironment(jassProgramVisitor, dataSource, uiViewport, uiScene,
				war3MapViewer, meleeUI, files);
		for (final String file : files) {
			String jassFilePath = file;
			if (!dataSource.has(jassFilePath)) {
				jassFilePath = jassFilePath
						.substring(Math.max(jassFilePath.lastIndexOf('/'), jassFilePath.lastIndexOf('\\')) + 1);
			}
			if (!dataSource.has(jassFilePath)) {
				final String lowerCaseDirectoryPath = file.toLowerCase(Locale.US);
				final String lowerCaseDirectoryPathLinux = file.toLowerCase(Locale.US).replace("\\", "/");

				final Collection<String> listfile = dataSource.getListfile();
				final Map<String, String> fixedListfile = new HashMap<>();
				for (final String path : listfile) {
					fixedListfile.put(path.toLowerCase(Locale.US), path);
				}
				for (final Map.Entry<String, String> pathAndPath : fixedListfile.entrySet()) {
					final String lowerCasePath = pathAndPath.getKey();
					final String realPath = pathAndPath.getValue();
					if (lowerCasePath.startsWith(lowerCaseDirectoryPath)
							|| lowerCasePath.startsWith(lowerCaseDirectoryPathLinux)) {
						try {
							readJassFile(dataSource, jassProgramVisitor, realPath);
						}
						catch (final Exception e) {
							LOGGER.catching(e);
							JassLog.report(e);
						}
					}
				}
			} else {
				readJassFile(dataSource, jassProgramVisitor, jassFilePath);
			}
		}
		try {
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			JassLog.report(e);
			new RuntimeException(e);
		}
		jassProgramVisitor.getJassNativeManager().checkUnregisteredNatives();
		return environment;
	}

	/** 按完整路径与基名回退解析 melee AI 脚本，缺失时给英文诊断并返回 null。 */
	public static String resolveAIScriptPath(final DataSource dataSource, final String file) {
		if (dataSource.has(file)) {
			return file;
		}
		final String baseName = file.substring(Math.max(file.lastIndexOf('/'), file.lastIndexOf('\\')) + 1);
		if (dataSource.has(baseName)) {
			return baseName;
		}
		LOGGER.warn("Melee AI script not found: " + file);
		return null;
	}

	private static void readJassFile(final DataSource dataSource, final JassProgram jassProgramVisitor,
			final String jassFilePath) {
		final String jassFile = jassFilePath;
		try {
			try (InputStreamReader reader = new InputStreamReader(dataSource.getResourceAsStream(jassFile))) {
				final SmashJassParser smashJassParser = new SmashJassParser(reader);
				smashJassParser.scanAndParse(jassFile, jassProgramVisitor);
			}
		}
		catch (final Exception e) {
			LOGGER.catching(e);
			JassLog.report(e);
		}
	}

	public static ConfigEnvironment loadConfig(final DataSource dataSource, final Viewport uiViewport,
			final Scene uiScene, final GameUI gameUI, final War3MapConfig mapConfig, final String... files) {

		final JassProgram jassProgramVisitor = new JassProgram();
		final ConfigEnvironment environment = new ConfigEnvironment(jassProgramVisitor, dataSource, uiViewport, uiScene,
				gameUI, mapConfig);
		for (final String file : files) {
			String jassFilePath = file;
			if (!dataSource.has(jassFilePath)) {
				jassFilePath = jassFilePath
						.substring(Math.max(jassFilePath.lastIndexOf('/'), jassFilePath.lastIndexOf('\\')) + 1);
			}
			if (!dataSource.has(jassFilePath)) {
				final String lowerCaseDirectoryPath = file.toLowerCase(Locale.US);
				final String lowerCaseDirectoryPathLinux = file.toLowerCase(Locale.US).replace("\\", "/");

				final Collection<String> listfile = dataSource.getListfile();
				final Map<String, String> fixedListfile = new HashMap<>();
				for (final String path : listfile) {
					fixedListfile.put(path.toLowerCase(Locale.US), path);
				}
				for (final Map.Entry<String, String> pathAndPath : fixedListfile.entrySet()) {
					final String lowerCasePath = pathAndPath.getKey();
					final String realPath = pathAndPath.getValue();
					if (lowerCasePath.startsWith(lowerCaseDirectoryPath)
							|| lowerCasePath.startsWith(lowerCaseDirectoryPathLinux)) {
						try {
							readJassFile(dataSource, jassProgramVisitor, realPath);
						}
						catch (final Exception e) {
							LOGGER.catching(e);
							JassLog.report(e);
						}
					}
				}
			} else {
				readJassFile(dataSource, jassProgramVisitor, jassFilePath);
			}
		}
		try {
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			JassLog.report(e);
			new RuntimeException(e);
		}
		jassProgramVisitor.getJassNativeManager().checkUnregisteredNatives();
		return environment;
	}

	public static JUIEnvironment loadJUI(final DataSource dataSource, final Viewport uiViewport, final Scene uiScene,
			final War3MapViewer war3MapViewer, final RootFrameListener rootFrameListener, final String... files) {

		final JassProgram jassProgramVisitor = new JassProgram();
		final JUIEnvironment environment = new JUIEnvironment(jassProgramVisitor, dataSource, uiViewport, uiScene,
				war3MapViewer, rootFrameListener);
		for (final String jassFile : files) {
			try {
				try (InputStreamReader reader = new InputStreamReader(dataSource.getResourceAsStream(jassFile))) {
					final SmashJassParser smashJassParser = new SmashJassParser(reader);
					smashJassParser.scanAndParse(jassFile, jassProgramVisitor);
				}
			}
			catch (final Exception e) {
				LOGGER.catching(e);
			}
		}
		try {
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			JassLog.report(e);
			new RuntimeException(e);
		}
		jassProgramVisitor.getJassNativeManager().checkUnregisteredNatives();
		return environment;
	}

	/** 把 melee AI 脚本解析进既有 JASS 程序，使 AI 线程由同一 20 Hz 队列驱动。 */
	public static JassAIEnvironment loadAI(final CommonEnvironment commonEnvironment, final DataSource dataSource,
			final War3MapConfig mapConfig, final String... files) {
		final JassProgram jassProgramVisitor = commonEnvironment.jassProgramVisitor;
		final boolean mainDeclaredBefore = jassProgramVisitor.getGlobals()
				.getFunctionDefinitionByName("main") != null;
		final JassAIEnvironment environment = new JassAIEnvironment(jassProgramVisitor, mapConfig);
		for (final String file : files) {
			final String aiFilePath = resolveAIScriptPath(dataSource, file);
			if (aiFilePath == null) {
				continue;
			}
			readJassFile(dataSource, jassProgramVisitor, aiFilePath);
		}
		try {
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			LOGGER.catching(e);
			JassLog.report(e);
		}
		jassProgramVisitor.getJassNativeManager().checkUnregisteredNatives();
		environment.setAIMainThreadDeclared(!mainDeclaredBefore
				&& (jassProgramVisitor.getGlobals().getFunctionDefinitionByName("main") != null));
		commonEnvironment.setAIEnvironment(environment);
		return environment;
	}

		static void setupTriggerAPI(final JassProgram jassProgramVisitor, final HandleJassType triggerType,
			final HandleJassType triggeractionType, final HandleJassType triggerconditionType,
			final HandleJassType boolexprType, final HandleJassType conditionfuncType,
			final HandleJassType filterfuncType, final HandleJassType eventidType) {
		// ============================================================================
		// 原生触发器接口
		//
		jassProgramVisitor.getJassNativeManager().createNative("CreateTrigger",
				new JassNative155_CreateTrigger(triggerType));
		jassProgramVisitor.getJassNativeManager().createNative("DestroyTrigger",
				new JassNative154_DestroyTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("ResetTrigger",
				new JassNative153_ResetTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("EnableTrigger",
				new JassNative152_EnableTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("DisableTrigger",
				new JassNative151_DisableTrigger());
		jassProgramVisitor.getJassNativeManager().createNative("IsTriggerEnabled",
				new JassNative150_IsTriggerEnabled());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerWaitOnSleeps",
				new JassNative149_TriggerWaitOnSleeps());
		jassProgramVisitor.getJassNativeManager().createNative("IsTriggerWaitOnSleeps",
				new JassNative148_IsTriggerWaitOnSleeps());
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggeringTrigger",
				new JassNative147_GetTriggeringTrigger(triggerType));
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggerEventId",
				new JassNative146_GetTriggerEventId(eventidType));
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggerEvalCount",
				new JassNative145_GetTriggerEvalCount());
		jassProgramVisitor.getJassNativeManager().createNative("GetTriggerExecCount",
				new JassNative144_GetTriggerExecCount());
		jassProgramVisitor.getJassNativeManager().createNative("ExecuteFunc",
				new JassNative143_ExecuteFunc());

		// ============================================================================
		// Boolean Expr API ( for compositing trigger conditions and unit filter
		// funcs...)
		// ============================================================================
		jassProgramVisitor.getJassNativeManager().createNative("And", new JassNative142_And(boolexprType));
		jassProgramVisitor.getJassNativeManager().createNative("Or", new JassNative141_Or(boolexprType));
		jassProgramVisitor.getJassNativeManager().createNative("Not", new JassNative140_Not(boolexprType));
		jassProgramVisitor.getJassNativeManager().createNative("Condition", new JassNative139_Condition(conditionfuncType));
		jassProgramVisitor.getJassNativeManager().createNative("DestroyCondition",
				new JassNative138_DestroyCondition());
		jassProgramVisitor.getJassNativeManager().createNative("Filter", new JassNative137_Filter(filterfuncType));
		jassProgramVisitor.getJassNativeManager().createNative("DestroyFilter",
				new JassNative136_DestroyFilter());
		jassProgramVisitor.getJassNativeManager().createNative("DestroyBoolExpr",
				new JassNative135_DestroyBoolExpr());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerAddCondition",
				new JassNative134_TriggerAddCondition(triggerconditionType));
		jassProgramVisitor.getJassNativeManager().createNative("TriggerRemoveCondition",
				new JassNative133_TriggerRemoveCondition());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerClearConditions",
				new JassNative132_TriggerClearConditions());
		jassProgramVisitor.getJassNativeManager().createNative("TriggerAddAction",
				new JassNative131_TriggerAddAction(triggeractionType));
	}

	public static void registerRandomNatives(final JassProgram jassProgramVisitor, final CSimulation simulation) {
		jassProgramVisitor.getJassNativeManager().createNative("GetRandomReal",
				new JassNative130_GetRandomReal(simulation));
		jassProgramVisitor.getJassNativeManager().createNative("GetRandomInt",
				new JassNative129_GetRandomInt(simulation));
	}

	static <T> T nullable(final List<JassValue> arguments, final int index, final JassValueVisitor<T> visitor) {
		final JassValue arg = arguments.get(index);
		if (arg == null) {
			return null;
		}
		return arg.visit(visitor);
	}

	static void doPreloadScript(final DataSource dataSource, final Viewport uiViewport, final Scene uiScene,
			final War3MapViewer war3MapViewer, final String filename, final WarsmashUI meleeUI,
			final String[] originalFiles, final JassProgram jassProgramVisitor, final String mainFunction) {
		final Integer prevPtr = jassProgramVisitor.getGlobals().getUserFunctionInstructionPtr(mainFunction);
		try {
			try (InputStreamReader reader = new InputStreamReader(dataSource.getResourceAsStream(filename))) {
				final SmashJassParser smashJassParser = new SmashJassParser(reader);
				smashJassParser.scanAndParse(filename, jassProgramVisitor);
			}
			jassProgramVisitor.initialize();
		}
		catch (final Exception e) {
			LOGGER.catching(e);
			JassLog.report(e);
		}
		final Integer loadedPtr = jassProgramVisitor.getGlobals().getUserFunctionInstructionPtr(mainFunction);
		if (prevPtr != loadedPtr) {
			// 否则说明并未真正加载新函数
			try {
				final JassThread preloadThread = jassProgramVisitor.getGlobals().createThread(mainFunction,
						Collections.emptyList(), TriggerExecutionScope.EMPTY);
				jassProgramVisitor.getGlobals().queueThread(preloadThread);
			}
			catch (final Exception e) {
				throw new JassException(jassProgramVisitor.getGlobals(), "Unable to run: " + filename, e);
			}
		}
	}


	public static void registerConfigNatives(final JassProgram jassProgramVisitor, final War3MapConfig mapConfig,
			final HandleJassType startlocprioType, final HandleJassType gametypeType,
			final HandleJassType placementType, final HandleJassType gamespeedType,
			final HandleJassType gamedifficultyType, final HandleJassType mapdensityType,
			final HandleJassType locationType, final HandleJassType playerType, final HandleJassType playercolorType,
			final HandleJassType mapcontrolType, final HandleJassType playerslotstateType, final CPlayerAPI playerAPI,
			final HandleIdAllocator handleIdAllocator) {
		jassProgramVisitor.getJassNativeManager().createNative("SetMapName", new JassNative128_SetMapName(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetMapDescription",
				new JassNative127_SetMapDescription(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetTeams", new JassNative126_SetTeams(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayers", new JassNative125_SetPlayers(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("DefineStartLocation",
				new JassNative124_DefineStartLocation(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("DefineStartLocationLoc",
				new JassNative123_DefineStartLocationLoc(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetStartLocPrioCount",
				new JassNative122_SetStartLocPrioCount(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetStartLocPrio",
				new JassNative121_SetStartLocPrio(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocPrioSlot",
				new JassNative120_GetStartLocPrioSlot(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocPrio",
				new JassNative119_GetStartLocPrio(mapConfig, startlocprioType));
		jassProgramVisitor.getJassNativeManager().createNative("SetGameTypeSupported",
				new JassNative118_SetGameTypeSupported(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetMapFlag", new JassNative117_SetMapFlag(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetGamePlacement",
				new JassNative116_SetGamePlacement(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetGameSpeed",
				new JassNative115_SetGameSpeed(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetGameDifficulty",
				new JassNative114_SetGameDifficulty(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetResourceDensity",
				new JassNative113_SetResourceDensity(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("SetCreatureDensity",
				new JassNative112_SetCreatureDensity(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetTeams", new JassNative111_GetTeams(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayers", new JassNative110_GetPlayers(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("IsGameTypeSupported",
				new JassNative109_IsGameTypeSupported(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetGameTypeSelected",
				new JassNative108_GetGameTypeSelected(gametypeType, mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("IsMapFlagSet",
				new JassNative107_IsMapFlagSet(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetGamePlacement",
				new JassNative106_GetGamePlacement(mapConfig, placementType));
		jassProgramVisitor.getJassNativeManager().createNative("GetGameSpeed",
				new JassNative105_GetGameSpeed(gamespeedType, mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetGameDifficulty",
				new JassNative104_GetGameDifficulty(gamedifficultyType, mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetResourceDensity",
				new JassNative103_GetResourceDensity(mapConfig, mapdensityType));
		jassProgramVisitor.getJassNativeManager().createNative("GetCreatureDensity",
				new JassNative102_GetCreatureDensity(mapConfig, mapdensityType));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocationX",
				new JassNative101_GetStartLocationX(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocationY",
				new JassNative100_GetStartLocationY(mapConfig));
		jassProgramVisitor.getJassNativeManager().createNative("GetStartLocationLoc",
				new JassNative99_GetStartLocationLoc(handleIdAllocator, locationType, mapConfig));
		// PlayerAPI
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerTeam",
				new JassNative98_SetPlayerTeam());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerStartLocation",
				new JassNative97_SetPlayerStartLocation());
		jassProgramVisitor.getJassNativeManager().createNative("ForcePlayerStartLocation",
				new JassNative96_ForcePlayerStartLocation());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerColor",
				new JassNative95_SetPlayerColor(playerAPI));
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerAlliance",
				new JassNative94_SetPlayerAlliance());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerAlliance",
				new JassNative93_GetPlayerAlliance());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerTaxRate",
				new JassNative92_SetPlayerTaxRate());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerRacePreference",
				new JassNative91_SetPlayerRacePreference());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerRaceSelectable",
				new JassNative90_SetPlayerRaceSelectable());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerController",
				new JassNative89_SetPlayerController());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerName",
				new JassNative88_SetPlayerName());
		jassProgramVisitor.getJassNativeManager().createNative("SetPlayerOnScoreScreen",
				new JassNative87_SetPlayerOnScoreScreen());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTeam",
				new JassNative86_GetPlayerTeam());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerStartLocation",
				new JassNative85_GetPlayerStartLocation());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerColor",
				new JassNative84_GetPlayerColor(playercolorType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerSelectable",
				new JassNative83_GetPlayerSelectable());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerController",
				new JassNative82_GetPlayerController(mapcontrolType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerSlotState",
				new JassNative81_GetPlayerSlotState(playerslotstateType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerTaxRate",
				new JassNative80_GetPlayerTaxRate());
		jassProgramVisitor.getJassNativeManager().createNative("IsPlayerRacePrefSet",
				new JassNative79_IsPlayerRacePrefSet());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerName",
				new JassNative78_GetPlayerName());

		jassProgramVisitor.getJassNativeManager().createNative("Player", new JassNative77_Player(playerAPI, playerType));
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerId",
				new JassNative76_GetPlayerId());

		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerNeutralAggressive",
				new JassNative75_GetPlayerNeutralAggressive());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJPlayerNeutralVictim",
				new JassNative74_GetBJPlayerNeutralVictim());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJPlayerNeutralExtra",
				new JassNative73_GetBJPlayerNeutralExtra());
		jassProgramVisitor.getJassNativeManager().createNative("GetPlayerNeutralPassive",
				new JassNative72_GetPlayerNeutralPassive());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJMaxPlayers",
				new JassNative71_GetBJMaxPlayers());
		jassProgramVisitor.getJassNativeManager().createNative("GetBJMaxPlayerSlots",
				new JassNative70_GetBJMaxPlayerSlots());
	}

	public static void registerTypingNatives(final JassProgram jassProgramVisitor, final HandleJassType raceType,
			final HandleJassType alliancetypeType, final HandleJassType racepreferenceType,
			final HandleJassType igamestateType, final HandleJassType fgamestateType,
			final HandleJassType playerstateType, final HandleJassType playerscoreType,
			final HandleJassType playergameresultType, final HandleJassType unitstateType,
			final HandleJassType aidifficultyType, final HandleJassType gameeventType,
			final HandleJassType playereventType, final HandleJassType playeruniteventType,
			final HandleJassType uniteventType, final HandleJassType limitopType, final HandleJassType widgeteventType,
			final HandleJassType dialogeventType, final HandleJassType unittypeType, final HandleJassType gamespeedType,
			final HandleJassType gamedifficultyType, final HandleJassType gametypeType,
			final HandleJassType mapflagType, final HandleJassType mapvisibilityType,
			final HandleJassType mapsettingType, final HandleJassType mapdensityType,
			final HandleJassType mapcontrolType, final HandleJassType playerslotstateType,
			final HandleJassType volumegroupType, final HandleJassType camerafieldType,
			final HandleJassType playercolorType, final HandleJassType placementType,
			final HandleJassType startlocprioType, final HandleJassType raritycontrolType,
			final HandleJassType blendmodeType, final HandleJassType texmapflagsType,
			final HandleJassType effecttypeType, final HandleJassType fogstateType, final HandleJassType versionType,
			final HandleJassType itemtypeType, final HandleJassType attacktypeType, final HandleJassType damagetypeType,
			final HandleJassType weapontypeType, final HandleJassType soundtypeType,
			final HandleJassType pathingtypeType) {
		jassProgramVisitor.getJassNativeManager().createNative("ConvertRace",
				new JassNative69_ConvertRace(raceType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertAllianceType",
				new JassNative68_ConvertAllianceType(alliancetypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertRacePref",
				new JassNative67_ConvertRacePref(racepreferenceType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertIGameState",
				new JassNative66_ConvertIGameState(igamestateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertFGameState",
				new JassNative65_ConvertFGameState(fgamestateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerState",
				new JassNative64_ConvertPlayerState(playerstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerScore",
				new JassNative63_ConvertPlayerScore(playerscoreType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerGameResult",
				new JassNative62_ConvertPlayerGameResult(playergameresultType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertUnitState",
				new JassNative61_ConvertUnitState(unitstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertAIDifficulty",
				new JassNative60_ConvertAIDifficulty(aidifficultyType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameEvent",
				new JassNative59_ConvertGameEvent(gameeventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerEvent",
				new JassNative58_ConvertPlayerEvent(playereventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerUnitEvent",
				new JassNative57_ConvertPlayerUnitEvent(playeruniteventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertWidgetEvent",
				new JassNative56_ConvertWidgetEvent(widgeteventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertDialogEvent",
				new JassNative55_ConvertDialogEvent(dialogeventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertUnitEvent",
				new JassNative54_ConvertUnitEvent(uniteventType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertLimitOp",
				new JassNative53_ConvertLimitOp(limitopType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertUnitType",
				new JassNative52_ConvertUnitType(unittypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameSpeed",
				new JassNative51_ConvertGameSpeed(gamespeedType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlacement",
				new JassNative50_ConvertPlacement(placementType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertStartLocPrio",
				new JassNative49_ConvertStartLocPrio(startlocprioType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameDifficulty",
				new JassNative48_ConvertGameDifficulty(gamedifficultyType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertGameType",
				new JassNative47_ConvertGameType(gametypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapFlag",
				new JassNative46_ConvertMapFlag(mapflagType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapVisibility",
				new JassNative45_ConvertMapVisibility(mapvisibilityType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapSetting",
				new JassNative44_ConvertMapSetting(mapsettingType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapDensity",
				new JassNative43_ConvertMapDensity(mapdensityType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertMapControl",
				new JassNative42_ConvertMapControl(mapcontrolType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerColor",
				new JassNative41_ConvertPlayerColor(playercolorType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPlayerSlotState",
				new JassNative40_ConvertPlayerSlotState(playerslotstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertVolumeGroup",
				new JassNative39_ConvertVolumeGroup(volumegroupType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertCameraField",
				new JassNative38_ConvertCameraField(camerafieldType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertBlendMode",
				new JassNative37_ConvertBlendMode(blendmodeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertRarityControl",
				new JassNative36_ConvertRarityControl(raritycontrolType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertTexMapFlags",
				new JassNative35_ConvertTexMapFlags(texmapflagsType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertFogState",
				new JassNative34_ConvertFogState(fogstateType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertEffectType",
				new JassNative_ConvertEffectType(effecttypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertVersion",
				new JassNative33_ConvertVersion(versionType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertItemType",
				new JassNative32_ConvertItemType(itemtypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertAttackType",
				new JassNative31_ConvertAttackType(attacktypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertDamageType",
				new JassNative30_ConvertDamageType(damagetypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertWeaponType",
				new JassNative29_ConvertWeaponType(weapontypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertSoundType",
				new JassNative28_ConvertSoundType(soundtypeType));
		jassProgramVisitor.getJassNativeManager().createNative("ConvertPathingType",
				new JassNative27_ConvertPathingType(pathingtypeType));
		jassProgramVisitor.getJassNativeManager().createNative("OrderId", new JassNative26_OrderId());
		jassProgramVisitor.getJassNativeManager().createNative("OrderId2String",
				new JassNative25_OrderId2String());
	}

	public static void registerConversionAndStringNatives(final JassProgram jassProgramVisitor, final GameUI gameUI) {
		jassProgramVisitor.getJassNativeManager().createNative("Deg2Rad", new JassNative24_Deg2Rad());
		jassProgramVisitor.getJassNativeManager().createNative("Rad2Deg", new JassNative23_Rad2Deg());
		jassProgramVisitor.getJassNativeManager().createNative("Sin", new JassNative22_Sin());
		jassProgramVisitor.getJassNativeManager().createNative("Cos", new JassNative21_Cos());
		jassProgramVisitor.getJassNativeManager().createNative("Tan", new JassNative20_Tan());
		jassProgramVisitor.getJassNativeManager().createNative("Asin", new JassNative19_Asin());
		jassProgramVisitor.getJassNativeManager().createNative("Acos", new JassNative18_Acos());
		jassProgramVisitor.getJassNativeManager().createNative("Atan", new JassNative17_Atan());
		jassProgramVisitor.getJassNativeManager().createNative("Atan2", new JassNative16_Atan2());
		jassProgramVisitor.getJassNativeManager().createNative("SquareRoot", new JassNative15_SquareRoot());
		jassProgramVisitor.getJassNativeManager().createNative("Pow", new JassNative14_Pow());
		jassProgramVisitor.getJassNativeManager().createNative("I2R", new JassNative13_I2R());
		jassProgramVisitor.getJassNativeManager().createNative("R2I", new JassNative12_R2I());
		jassProgramVisitor.getJassNativeManager().createNative("I2S", new JassNative11_I2S());
		jassProgramVisitor.getJassNativeManager().createNative("R2S", new JassNative10_R2S());
		jassProgramVisitor.getJassNativeManager().createNative("R2SW", new JassNative9_R2SW());
		jassProgramVisitor.getJassNativeManager().createNative("S2I", new JassNative8_S2I());
		jassProgramVisitor.getJassNativeManager().createNative("S2R", new JassNative7_S2R());
		jassProgramVisitor.getJassNativeManager().createNative("SubString", new JassNative6_SubString());
		jassProgramVisitor.getJassNativeManager().createNative("StringLength",
				new JassNative5_StringLength());
		jassProgramVisitor.getJassNativeManager().createNative("StringCase", new JassNative4_StringCase());
		jassProgramVisitor.getJassNativeManager().createNative("StringHash", new JassNative3_StringHash());
		jassProgramVisitor.getJassNativeManager().createNative("GetLocalizedString",
				new JassNative2_GetLocalizedString(gameUI));
		jassProgramVisitor.getJassNativeManager().createNative("GetLocalizedHotkey",
				new JassNative1_GetLocalizedHotkey(gameUI));
	}
}
