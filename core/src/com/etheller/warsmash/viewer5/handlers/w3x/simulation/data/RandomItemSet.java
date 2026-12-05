package com.etheller.warsmash.viewer5.handlers.w3x.simulation.data;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.data.CItemData.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import com.etheller.warsmash.units.GameObject;
import com.etheller.warsmash.units.ObjectData;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItem;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.item.CItemTypeJass;

	public  final class RandomItemSet {
		final List<War3ID> unclassifiedItems = new ArrayList<>();
		final Map<CItemTypeJass, List<War3ID>> classificationToItems = new HashMap<>();
	}
