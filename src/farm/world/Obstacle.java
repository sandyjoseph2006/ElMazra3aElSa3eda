package farm.world;

/** One piece of debris with its remaining health. */
public class Obstacle {
    private final ObstacleType type;
    private int health;

    public Obstacle(ObstacleType type) {
        this(type, type.getHealth());
    }

    public Obstacle(ObstacleType type, int health) {
        this.type = type;
        this.health = health;
    }

    public void hit(int power) {
        health -= power;
    }

    public boolean isBroken() {
        return health <= 0;
    }

    public ObstacleType getType() {
        return type;
    }

    public int getHealth() {
        return health;
    }
}
