package com.etheller.warsmash.datasources;
import static com.etheller.warsmash.datasources.CompoundDataSource.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

	public interface CompoundDataSourceLoadedMPQ {
		void unload();

		boolean hasListfile();

		boolean has(String path);
	}
