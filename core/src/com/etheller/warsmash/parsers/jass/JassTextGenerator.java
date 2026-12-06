package com.etheller.warsmash.parsers.jass;

import java.util.List;

public interface JassTextGenerator {
	// void prependFunction(StringBuilder functionContents);

	public String getUserData(String key, JassTextGeneratorType type);

	public String getUserDataExpr(String keyExpr, JassTextGeneratorType type);

	public String getCastId();

	String getCaster();

	String getAbility();

	String getTriggerLocalStore();

	public String setUserData(String key, JassTextGeneratorType type, String value);

	public String setUserDataExpr(String keyExpr, JassTextGeneratorType type, String value);

	String declareLocal(String type, String name);

	/** 按给定动作创建 jass 函数。@param actions 为动作，@return 返回匿名生成函数的名称 */
	public String createAnonymousFunction(List<? extends JassTextGeneratorStmt> actions, String nameSuggestion);

	public String createAnonymousBooleanFunction(List<? extends JassTextGeneratorExpr> actions, String nameSuggestion);

	/**
	 * Probably only works on "takes nothing returns nothing" function, but is not a
	 * code func. Probably implemented by returning "arg()" for a given "arg".
	 *
	 * @param function name of anonymously generated function (see
	 *                 "createAnonymousFunction")
	 * @return a call expression that calls the given function
	 */
	// public String callAnonymousFunctionByName(String functionName);

	public String functionPointerByName(String functionName);

	void println(String line);


}
