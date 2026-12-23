package farm.world;

/** A building that covers a rectangle of tiles. */
public class Building {
    private final BuildingType type;
    private final int row;
    private final int col;
    private final int height;
    private final int width;

    public Building(BuildingType type, int row, int col, int height, int width) {
        this.type = type;
        this.row = row;
        this.col = col;
        this.height = height;
        this.width = width;
    }

    public boolean covers(int tileRow, int tileCol) {
        return tileRow >= row && tileRow < row + height && tileCol >= col && tileCol < col + width;
    }

    public BuildingType getType() {
        return type;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }
}
