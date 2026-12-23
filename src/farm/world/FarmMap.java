package farm.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The farm as a matrix of tiles, plus the buildings on it. */
public class FarmMap {
    /**
     * G grass, P path, S sand, D dock, W water, F fence, B building, H hardwood stump blocking a gate.
     * The land below the fence is the farm expansion.
     */
    private static final String[] LAYOUT = {
            "PPPBBBPPPBBBPPBBBBPPSWWW",
            "PPPBBBPPPBBBPPBBBBPPSWWW",
            "PPPPPPPPPPPPPPBBBBPPSWWW",
            "GGGGGGGGGGGGPPPPPPPPSWWW",
            "GGGGGGGGGGGGGGGGGGBPSWWW",
            "GGGGGGGGGGGGGGGGGGGGSWWW",
            "GGGGGGGGGGGGGGGGGGGGSWWW",
            "GGGGGGGGGGGGGGGGGGGGDDWW",
            "GGGGGGGGGGGGGGGGGGGGSWWW",
            "GGGGGGGGGGGGGGGGGGGGSWWW",
            "FFFFFHFFFFFFFFHFFFFFFWWW",
            "GGGGGGGGGGGGGGGGGGGGSWWW",
            "GGGGGGGGGGGGGGGGGGGGSWWW",
            "GGGGGGGGGGGGGGGGGGGGSWWW",
    };
    public static final int ROWS = LAYOUT.length;
    public static final int COLS = LAYOUT[0].length();
    public static final int START_ROW = 3;
    public static final int START_COL = 15;
    private static final int FENCE_ROW = 10;

    private final Tile[][] tiles = new Tile[ROWS][COLS];
    private final List<Building> buildings = new ArrayList<>();

    public FarmMap() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                tiles[row][col] = createTile(LAYOUT[row].charAt(col));
            }
        }
        buildings.add(new Building(BuildingType.MARKET, 0, 3, 2, 3));
        buildings.add(new Building(BuildingType.BLACKSMITH, 0, 9, 2, 3));
        buildings.add(new Building(BuildingType.HOME, 0, 14, 3, 4));
        buildings.add(new Building(BuildingType.SHIPPING_BIN, 4, 18, 1, 1));
    }

    private static Tile createTile(char symbol) {
        switch (symbol) {
            case 'P':
                return new Tile(Terrain.PATH);
            case 'S':
                return new Tile(Terrain.SAND);
            case 'D':
                return new Tile(Terrain.DOCK);
            case 'W':
                return new Tile(Terrain.WATER);
            case 'F':
                return new Tile(Terrain.FENCE);
            case 'B':
                return new Tile(Terrain.BUILDING);
            case 'H':
                Tile gate = new Tile(Terrain.GRASS);
                gate.setObstacle(new Obstacle(ObstacleType.HARDWOOD_STUMP));
                return gate;
            default:
                return new Tile(Terrain.GRASS);
        }
    }

    /** Covers a new farm with debris, keeping a small clear patch near the house. */
    public void scatterStartingDebris(Random random) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                boolean isStartingPatch = row >= 3 && row <= 6 && col >= 11;
                if (!isStartingPatch && tiles[row][col].isFreeForPlacing() && random.nextInt(100) < 40) {
                    tiles[row][col].setObstacle(new Obstacle(randomDebris(random)));
                }
            }
        }
        for (int col : new int[]{3, 10, 17}) {
            tiles[FENCE_ROW + 2][col].setObstacle(new Obstacle(ObstacleType.HARDWOOD_STUMP));
        }
    }

    /** Adds one new piece of debris on a random free grass tile, if the chosen tile is free. */
    public void growDebris(Random random, int farmerRow, int farmerCol) {
        int row = random.nextInt(ROWS);
        int col = random.nextInt(COLS);
        boolean isFarmerHere = Math.abs(row - farmerRow) <= 1 && Math.abs(col - farmerCol) <= 1;
        Tile tile = tiles[row][col];
        if (!isFarmerHere && tile.isFreeForPlacing() && tile.getSoil() == SoilState.UNTILLED) {
            tile.setObstacle(new Obstacle(randomDebris(random)));
        }
    }

    private static ObstacleType randomDebris(Random random) {
        int roll = random.nextInt(10);
        if (roll < 4) {
            return ObstacleType.WEED;
        }
        return roll < 7 ? ObstacleType.LOG : ObstacleType.STONE;
    }

    public Building getBuildingAt(int row, int col) {
        for (Building building : buildings) {
            if (building.covers(row, col)) {
                return building;
            }
        }
        return null;
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public boolean isWalkable(int row, int col) {
        return isInside(row, col) && tiles[row][col].isWalkable();
    }

    public Tile getTile(int row, int col) {
        return tiles[row][col];
    }

    public List<Building> getBuildings() {
        return buildings;
    }
}
