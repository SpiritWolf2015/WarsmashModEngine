package com.etheller.warsmash.units.custom;
import static com.etheller.warsmash.units.custom.WTSFile.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Hashtable;
import java.util.Map;

	public  enum ParseState {
		NEXT_TRIGSTR,
		START_OF_DATA,
		END_OF_DATA;
	}
