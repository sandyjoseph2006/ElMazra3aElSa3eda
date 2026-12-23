package farm.world;

/** The ground type of a tile. Only grass can be farmed. */
public enum Terrain {
    GRASS(true), PATH(true), SAND(true), DOCK(true), WATER(false), FENCE(false), BUILDING(false);

    private final boolean walkable;

    Terrain(boolean walkable) {
        this.walkable = walkable;
    }

    public boolean isWalkable() {
        return walkable;
    }
}
