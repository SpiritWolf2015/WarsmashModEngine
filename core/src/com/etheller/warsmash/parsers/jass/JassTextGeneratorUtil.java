package com.etheller.warsmash.parsers.jass;
import static com.etheller.warsmash.parsers.jass.JassTextGenerator.*;
import java.util.List;

	public class JassTextGeneratorUtil {
public final JassTextGenerator outer;
	public JassTextGeneratorUtil(final JassTextGenerator outer) {
this.outer = outer;
}

		public static void indent(final int indent, final StringBuilder sb) {
			for (int i = 0, l = indent * 4; i < l; i++) {
				sb.append(' ');
			}
		}

		public static String getUserData(final String key) {
			return "GetSpellUserData(GetSpellAbility())." + key;
		}

		public static String setUserData(final String key, final String value) {
			return "set GetSpellUserData(GetSpellAbility())." + key + " = " + value;
		}
	}
