package com.etheller.warsmash.viewer5.handlers.w3x.environment;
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

public class PathingGrid {
	private static final Logger LOGGER = LogManager.getLogger(PathingGrid.class);

	public static final BufferedImage BLANK_PATHING = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
	private static final Map<String, MovementType> movetpToMovementType = new HashMap<>();
	static {
		for (final MovementType movementType : MovementType.values()) {
			if (!movementType.typeKey.isEmpty()) {
				movetpToMovementType.put(movementType.typeKey, movementType);
			}
		}
	}

	private final short[] pathingGrid;
	 final short[] dynamicPathingOverlay; // for buildings and trees
	private final int[] pathingGridSizes;
	private final float[] centerOffset;
	 final List<PathingGridRemovablePathingMapInstance> dynamicPathingInstances;

	public PathingGrid(final War3MapWpm terrainPathing, final float[] centerOffset) {
		this.centerOffset = centerOffset;
		this.pathingGrid = terrainPathing.getPathing();
		this.pathingGridSizes = terrainPathing.getSize();
		this.dynamicPathingOverlay = new short[this.pathingGrid.length];
		this.dynamicPathingInstances = new ArrayList<>();
	}

	// this blit function is basically copied from HiveWE, maybe remember to mention
	// that in credits as well:
	// https://github.com/stijnherfst/HiveWE/blob/master/Base/PathingMap.cpp
	 void blitPathingOverlayTexture(final float positionX, final float positionY, final int rotationInput,
			final BufferedImage pathingTextureTga, boolean blocksVision) {
		final int rotation = (rotationInput + 450) % 360;
		final int divW = ((rotation % 180) != 0) ? pathingTextureTga.getHeight() : pathingTextureTga.getWidth();
		final int divH = ((rotation % 180) != 0) ? pathingTextureTga.getWidth() : pathingTextureTga.getHeight();
		for (int j = 0; j < pathingTextureTga.getHeight(); j++) {
			for (int i = 0; i < pathingTextureTga.getWidth(); i++) {
				int x = i;
				int y = j;

								{
					final Object _sw56 = rotation;
						if ((((Number) _sw56).intValue() == 90)) {

												x = pathingTextureTga.getHeight() - 1 - j;
												y = i;


						}
						else if ((((Number) _sw56).intValue() == 180)) {

												x = pathingTextureTga.getWidth() - 1 - i;
												y = pathingTextureTga.getHeight() - 1 - j;


						}
						else if ((((Number) _sw56).intValue() == 270)) {

												x = j;
												y = pathingTextureTga.getWidth() - 1 - i;


						}
				}
				// Width and height for centering change if rotation is not divisible by 180
				final int xx = (getCellX(positionX) + x) - (divW / 2);
				final int yy = (getCellY(positionY) + y) - (divH / 2);

				if ((xx < 0) || (xx > (this.pathingGridSizes[0] - 1)) || (yy < 0)
						|| (yy > (this.pathingGridSizes[1] - 1))) {
					continue;
				}

				final int rgb = pathingTextureTga.getRGB(i, pathingTextureTga.getHeight() - 1 - j);
				byte data = 0;
				if ((rgb & 0xFF) > 127) {
					data |= PathingFlags.UNBUILDABLE;
				}
				if (((rgb & 0xFF00) >>> 8) > 127) {
					data |= PathingFlags.UNFLYABLE;
				}
				if (((rgb & 0xFF0000) >>> 16) > 127) {
					data |= PathingFlags.UNWALKABLE | PathingFlags.UNSWIMABLE
							| (blocksVision ? PathingFlags.BLOCKVISION : 0);
				}
				this.dynamicPathingOverlay[(yy * this.pathingGridSizes[0]) + xx] |= data;
			}
		}
	}

	public boolean checkPathingTexture(final float positionX, final float positionY, final int rotationInput,
			BufferedImage pathingTextureTga, final EnumSet<CBuildingPathingType> preventPathingTypes,
			final EnumSet<CBuildingPathingType> requirePathingTypes, final CWorldCollision cWorldCollision,
			final CUnit unitToExcludeFromCollisionChecks) {
		if (pathingTextureTga == null) {
			pathingTextureTga = BLANK_PATHING;
		}
		final int rotation = (rotationInput + 450) % 360;
		final int divW = ((rotation % 180) != 0) ? pathingTextureTga.getHeight() : pathingTextureTga.getWidth();
		final int divH = ((rotation % 180) != 0) ? pathingTextureTga.getWidth() : pathingTextureTga.getHeight();
		short anyPathingTypesInRegion = 0;
		short pathingTypesFillingRegion = (short) 0xFFFF;
		for (int j = 0; j < pathingTextureTga.getHeight(); j++) {
			for (int i = 0; i < pathingTextureTga.getWidth(); i++) {
				int x = i;
				int y = j;

								{
					final Object _sw55 = rotation;
						if ((((Number) _sw55).intValue() == 90)) {

												x = pathingTextureTga.getHeight() - 1 - j;
												y = i;


						}
						else if ((((Number) _sw55).intValue() == 180)) {

												x = pathingTextureTga.getWidth() - 1 - i;
												y = pathingTextureTga.getHeight() - 1 - j;


						}
						else if ((((Number) _sw55).intValue() == 270)) {

												x = j;
												y = pathingTextureTga.getWidth() - 1 - i;


						}
				}
				// Width and height for centering change if rotation is not divisible by 180
				final int xx = (getCellX(positionX) + x) - (divW / 2);
				final int yy = (getCellY(positionY) + y) - (divH / 2);

				if ((xx < 0) || (xx > (this.pathingGridSizes[0] - 1)) || (yy < 0)
						|| (yy > (this.pathingGridSizes[1] - 1))) {
					continue;
				}

				final short cellPathing = getCellPathing(xx, yy);
				anyPathingTypesInRegion |= cellPathing;
				pathingTypesFillingRegion &= cellPathing;
			}
		}
		final float width = pathingTextureTga.getWidth() * 32f;
		final float height = pathingTextureTga.getHeight() * 32f;
		final float offsetX = ((pathingTextureTga.getWidth() % 2) == 1) ? 16f : 0f;
		final float offsetY = ((pathingTextureTga.getHeight() % 2) == 1) ? 16f : 0f;
		final Rectangle pathingMapRectangle = new Rectangle((positionX - (width / 2)) + offsetX,
				(positionY - (height / 2)) + offsetY, width, height);
		if (cWorldCollision.intersectsAnythingOtherThan(pathingMapRectangle, unitToExcludeFromCollisionChecks,
				MovementType.AMPHIBIOUS, true)) {
			LOGGER.info("intersects amph unit");
			anyPathingTypesInRegion |= PathingFlags.UNBUILDABLE | PathingFlags.UNWALKABLE | PathingFlags.UNSWIMABLE;
		}
		if (cWorldCollision.intersectsAnythingOtherThan(pathingMapRectangle, unitToExcludeFromCollisionChecks,
				MovementType.FLOAT, true)) {
			LOGGER.info("intersects float unit");
			anyPathingTypesInRegion |= PathingFlags.UNSWIMABLE;
		}
		if (cWorldCollision.intersectsAnythingOtherThan(pathingMapRectangle, unitToExcludeFromCollisionChecks,
				MovementType.FLY, true)) {
			LOGGER.info("intersects fly unit");
			anyPathingTypesInRegion |= PathingFlags.UNFLYABLE;
		}
		if (cWorldCollision.intersectsAnythingOtherThan(pathingMapRectangle, unitToExcludeFromCollisionChecks,
				MovementType.FOOT, true)) {
			LOGGER.info("intersects foot unit");
			anyPathingTypesInRegion |= PathingFlags.UNBUILDABLE | PathingFlags.UNWALKABLE;
		}
		for (final CBuildingPathingType pathingType : preventPathingTypes) {
			if (PathingFlags.isPathingFlag(anyPathingTypesInRegion, pathingType)) {
				return false;
			}
		}
		for (final CBuildingPathingType pathingType : requirePathingTypes) {
			if (!PathingFlags.isPathingFlag(pathingTypesFillingRegion, pathingType)) {
				return false;
			}
		}
		return true;
	}

	public PathingGridRemovablePathingMapInstance blitRemovablePathingOverlayTexture(final float positionX, final float positionY,
			final int rotationInput, final BufferedImage pathingTextureTga) {
		final PathingGridRemovablePathingMapInstance removablePathingMapInstance = new PathingGridRemovablePathingMapInstance(this, positionX,
				positionY, rotationInput, pathingTextureTga);
		removablePathingMapInstance.blit();
		this.dynamicPathingInstances.add(removablePathingMapInstance);
		return removablePathingMapInstance;
	}

	public PathingGridRemovablePathingMapInstance createRemovablePathingOverlayTexture(final float positionX,
			final float positionY, final int rotationInput, final BufferedImage pathingTextureTga) {
		return new PathingGridRemovablePathingMapInstance(this, positionX, positionY, rotationInput, pathingTextureTga);
	}

	public int getWidth() {
		return this.pathingGridSizes[0];
	}

	public int getHeight() {
		return this.pathingGridSizes[1];
	}

	public boolean contains(final float x, final float y) {
		final int cellX = getCellX(x);
		final int cellY = getCellY(y);
		return (cellX >= 0) && (cellY >= 0) && (cellX < this.pathingGridSizes[0]) && (cellY < this.pathingGridSizes[1]);
	}

	public short getPathing(final float x, final float y) {
		return getCellPathing(getCellX(x), getCellY(y));
	}

	public int getCellX(final float x) {
		final float userCellSpaceX = (x - this.centerOffset[0]) / 32.0f;
		final int cellX = (int) userCellSpaceX;
		return cellX;
	}

	public int getCellY(final float y) {
		final float userCellSpaceY = (y - this.centerOffset[1]) / 32.0f;
		final int cellY = (int) userCellSpaceY;
		return cellY;
	}

	public float getWorldX(final int cellX) {
		return (cellX * 32f) + this.centerOffset[0] + 16f;
	}

	public float getWorldY(final int cellY) {
		return (cellY * 32f) + this.centerOffset[1] + 16f;
	}

	public float getWorldXFromCorner(final int cornerX) {
		return (cornerX * 32f) + this.centerOffset[0];
	}

	public float getWorldYFromCorner(final int cornerY) {
		return (cornerY * 32f) + this.centerOffset[1];
	}

	public int getCornerX(final float x) {
		final float userCellSpaceX = ((x + 16f) - this.centerOffset[0]) / 32.0f;
		final int cellX = (int) userCellSpaceX;
		return cellX;
	}

	public int getCornerY(final float y) {
		final float userCellSpaceY = ((y + 16f) - this.centerOffset[1]) / 32.0f;
		final int cellY = (int) userCellSpaceY;
		return cellY;
	}

	public short getCellPathing(final int cellX, final int cellY) {
		final int index = (cellY * this.pathingGridSizes[0]) + cellX;
		if (index >= this.pathingGrid.length) {
			return 0;
		}
		return (short) (this.pathingGrid[index] | this.dynamicPathingOverlay[index]);
	}

	private short getCellPermanentPathing(final int cellX, final int cellY) {
		final int index = (cellY * this.pathingGridSizes[0]) + cellX;
		if (index >= this.pathingGrid.length) {
			return 0;
		}
		return (this.pathingGrid[index]);
	}

	public void setCellPathing(final int cellX, final int cellY, final short pathingValue) {
		final int index = (cellY * this.pathingGridSizes[0]) + cellX;
		if (index >= this.pathingGrid.length) {
			return;
		}
		this.pathingGrid[index] = pathingValue;
	}

	public void setCellBlighted(final int cellX, final int cellY, final boolean blighted) {
		if (blighted) {
			setCellPathing(cellX, cellY, (short) (getCellPermanentPathing(cellX, cellY) | PathingFlags.BLIGHTED));
		}
		else {
			setCellPathing(cellX, cellY,
					(short) (getCellPermanentPathing(cellX, cellY) & (short) ~PathingFlags.BLIGHTED));
		}
	}

	public void setBlighted(final float x, final float y, final boolean blighted) {
		setCellBlighted(getCellX(x), getCellY(y), blighted);
	}

	public boolean isPathable(final float x, final float y, final PathingType pathingType) {
		return !PathingFlags.isPathingFlag(getPathing(x, y), pathingType.preventionFlag);
	}

	public boolean isPathable(final float x, final float y, final MovementType pathingType) {
		return pathingType.isPathable(getPathing(x, y));
	}

	public boolean isPathable(final float unitX, final float unitY, final MovementType pathingType,
			final float collisionSize) {
		if (collisionSize == 0f) {
			if (!contains(unitX, unitY)) {
				return false;
			}
			return pathingType.isPathable(getPathing(unitX, unitY));
		}
		for (int i = -1; i <= 1; i++) {
			for (int j = -1; j <= 1; j++) {
				final float unitPathingX = unitX + (i * collisionSize);
				final float unitPathingY = unitY + (j * collisionSize);
				if (!contains(unitPathingX, unitPathingY)
						|| !pathingType.isPathable(getPathing(unitPathingX, unitPathingY))) {
					return false;
				}
			}
		}
//		final float maxX = unitX + collisionSize;
//		final float maxY = unitY + collisionSize;
//		for (float minX = unitX - collisionSize; minX < maxX; minX += 32f) {
//			for (float minY = unitY - collisionSize; minY < maxY; minY += 32f) {
//				if (!pathingType.isPathable(getPathing(minX, minY))) {
//					return false;
//				}
//			}
//		}
		return true;
	}

	public boolean isUnitCell(final float queryX, final float queryY, final float unitX, final float unitY,
			final MovementType movementType, final float collisionSize) {
		final float maxX = unitX + collisionSize;
		final float maxY = unitY + collisionSize;
		final int cellX = getCellX(queryX);
		final int cellY = getCellY(queryY);
		for (float minX = unitX - collisionSize; minX < maxX; minX += 32f) {
			for (float minY = unitY - collisionSize; minY < maxY; minY += 32f) {
				final int yy = getCellY(minY);
				final int xx = getCellX(minX);
				if ((yy == cellY) && (xx == cellX)) {
					return true;
				}
			}
		}
		return false;
	}

	public boolean isCellPathable(final int x, final int y, final MovementType pathingType, final float collisionSize) {
		return isPathable(getWorldX(x), getWorldY(y), pathingType, collisionSize);
	}

	public boolean isCellPathable(final int x, final int y, final MovementType pathingType) {
		return pathingType.isPathable(getCellPathing(x, y));
	}

	public static boolean isPathingFlag(final short pathingValue, final PathingType pathingType) {
		return !PathingFlags.isPathingFlag(pathingValue, pathingType.preventionFlag);
	}

	// movetp referring to the unit data field of the same name
	public static MovementType getMovementType(final String movetp) {
		return movetpToMovementType.get(movetp);
	}

	public int getFogOfWarIndexX(final float x) {
		final float userCellSpaceX = ((x + (16f * CPlayerFogOfWar.PATHING_RATIO)) - this.centerOffset[0])
				/ (32f * CPlayerFogOfWar.PATHING_RATIO);
		final int cellX = (int) userCellSpaceX;
		return cellX;
	}

	public int getFogOfWarIndexY(final float y) {
		final float userCellSpaceY = ((y + (16f * CPlayerFogOfWar.PATHING_RATIO)) - this.centerOffset[1])
				/ (32f * CPlayerFogOfWar.PATHING_RATIO);
		final int cellY = (int) userCellSpaceY;
		return cellY;
	}

	public static int getFogOfWarDistance(final float d) {
		return getFogOfWarDistance(d, false);
	}

	public static int getFogOfWarDistance(final float d, boolean roundUp) {
		final float userCellSpace = ((d + (16f * CPlayerFogOfWar.PATHING_RATIO)))
				/ (32f * CPlayerFogOfWar.PATHING_RATIO);
		if (roundUp) {
			return (int) (Math.ceil(userCellSpace) + 0.1);
		}
		else {
			return (int) userCellSpace;
		}
	}

	public boolean isCellBlockVision(final int cellX, final int cellY) {
		final int index = (cellY * this.pathingGridSizes[0]) + cellX;
		if ((index < 0) || (index >= this.pathingGrid.length)) {
			return false;
		}
		return PathingFlags.isPathingFlag(this.dynamicPathingOverlay[index], PathingFlags.BLOCKVISION);
	}

	public boolean isBlockVision(final float x, final float y) {
		return isCellBlockVision(getCellX(x), getCellY(y));
	}








}
