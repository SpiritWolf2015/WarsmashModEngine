package com.etheller.warsmash.viewer5.handlers.w3x.simulation.util;
import static com.etheller.warsmash.viewer5.handlers.w3x.simulation.util.MultiStockDelayProcessor.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.etheller.warsmash.util.War3ID;
import com.etheller.warsmash.util.WarsmashConstants;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CItemType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;

	public  final class StockInfo {
		int stock;
		int delayEndTime;
		int delayStartTime;

		public int getStock() {
			return this.stock;
		}

		public void setStock(int stock) {
			this.stock = stock;
		}

		public int getDelayEndTime() {
			return this.delayEndTime;
		}

		public int getDelayStartTime() {
			return this.delayStartTime;
		}

		public void setDelay(int delayStartTime, int delayEndTime) {
			this.delayEndTime = delayEndTime;
			this.delayStartTime = delayStartTime;
		}
	}
