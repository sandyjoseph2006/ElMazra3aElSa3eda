package farm.world;

import farm.crop.Crop;
import farm.item.Placeable;

/** One square of the farm. It protects its own rules, for example that only empty grass can be tilled. */
public class Tile {
    private final Terrain terrain;
    private SoilState soil = SoilState.UNTILLED;
    private Obstacle obstacle;
    private Crop crop;
    private Placeable placedObject;

    public Tile(Terrain terrain) {
        this.terrain = terrain;
    }

    /** Tills the tile if possible. Returns true if something changed. */
    public boolean till() {
        if (terrain != Terrain.GRASS || soil != SoilState.UNTILLED || obstacle != null || placedObject != null) {
            return false;
        }
        soil = SoilState.TILLED;
        return true;
    }

    /** Turns empty soil back into grass. */
    public boolean untill() {
        if (soil == SoilState.UNTILLED || crop != null) {
            return false;
        }
        soil = SoilState.UNTILLED;
        return true;
    }

    public boolean water() {
        if (soil != SoilState.TILLED) {
            return false;
        }
        soil = SoilState.WATERED;
        return true;
    }

    public void dryOut() {
        if (soil == SoilState.WATERED) {
            soil = SoilState.TILLED;
        }
    }

    public void plant(Crop newCrop) {
        crop = newCrop;
    }

    public void removeCrop() {
        crop = null;
    }

    public boolean isWalkable() {
        return terrain.isWalkable()
                && (obstacle == null || !obstacle.getType().blocksWalking())
                && (placedObject == null || !placedObject.blocksWalking());
    }

    public boolean isFreeForPlacing() {
        return terrain == Terrain.GRASS && obstacle == null && crop == null && placedObject == null;
    }

    public Terrain getTerrain() {
        return terrain;
    }

    public SoilState getSoil() {
        return soil;
    }

    public void setSoil(SoilState soil) {
        this.soil = soil;
    }

    public Obstacle getObstacle() {
        return obstacle;
    }

    public void setObstacle(Obstacle obstacle) {
        this.obstacle = obstacle;
    }

    public Crop getCrop() {
        return crop;
    }

    public Placeable getPlacedObject() {
        return placedObject;
    }

    public void setPlacedObject(Placeable placedObject) {
        this.placedObject = placedObject;
    }
}
