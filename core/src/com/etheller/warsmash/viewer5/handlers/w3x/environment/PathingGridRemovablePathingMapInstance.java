package com.etheller.warsmash.viewer5.handlers.w3x.environment;
import static com.etheller.warsmash.viewer5.handlers.w3x.environment.PathingGrid.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.badlogic.gdx.math.Rectangle;
import com.etheller.warsmash.parsers.w3x.wpm.War3MapWpm;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.CWorldCollision;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.pathing.CBuildingPathingType;
import com.etheller.warsmash.viewer5.handlers.w3x.simulation.players.vision.CPlayerFogOfWar;

	public final class PathingGridRemovablePathingMapInstance {
public final PathingGrid outer;

		private final float positionX;
		private final float positionY;
		private final int rotationInput;
		private final BufferedImage pathingTextureTga;
		private boolean blocksVision = false;

		public PathingGridRemovablePathingMapInstance(final PathingGrid outer, final float positionX, final float positionY, final int rotationInput,
				final BufferedImage pathingTextureTga) {
		this.outer = outer;
			this.positionX = positionX;
			this.positionY = positionY;
			this.rotationInput = rotationInput;
			this.pathingTextureTga = pathingTextureTga;
		}

		 void blit() {
			this.outer.blitPathingOverlayTexture(this.positionX, this.positionY, this.rotationInput, this.pathingTextureTga,
					this.blocksVision);
		}

		public void remove() {
			this.outer.dynamicPathingInstances.remove(this);
			Arrays.fill(this.outer.dynamicPathingOverlay, (short) 0);
			for (final PathingGridRemovablePathingMapInstance instance : this.outer.dynamicPathingInstances) {
				instance.blit();
			}
		}

		public void add() {
			this.outer.dynamicPathingInstances.add(this);
			blit();
		}

		public void setBlocksVision(boolean flag) {
			this.blocksVision = flag;
			blit();
		}
	}
