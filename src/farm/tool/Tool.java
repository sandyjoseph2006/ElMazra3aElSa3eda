package farm.tool;

import farm.item.ActionResult;
import farm.item.Item;
import farm.world.GameWorld;
import farm.world.Obstacle;
import farm.world.ObstacleType;
import farm.world.Tile;

/**
 * Base class of all tools. useOn() handles the shared energy rule and
 * each subclass only writes its own work() method.
 */
public abstract class Tool extends Item {
    public static final int ENERGY_COST = 2;

    private final String baseName;
    private ToolTier tier = ToolTier.BASIC;

    protected Tool(String id, String baseName) {
        super(id, baseName, 0);
        this.baseName = baseName;
    }

    /** Does the tool's job. A failure costs no energy. */
    protected abstract ActionResult work(GameWorld world, int row, int col);

    @Override
    public final ActionResult useOn(GameWorld world, int row, int col) {
        ActionResult result = work(world, row, col);
        if (result.isSuccess()) {
            world.getFarmer().spendEnergy(ENERGY_COST);
        }
        return result;
    }

    /** Hits an obstacle, and gives its resources to the farmer if it breaks. */
    protected ActionResult hitObstacle(GameWorld world, Tile tile) {
        Obstacle obstacle = tile.getObstacle();
        obstacle.hit(tier.getPower());
        if (!obstacle.isBroken()) {
            return ActionResult.success("");
        }
        tile.setObstacle(null);
        return ActionResult.success(world.collectObstacle(obstacle.getType()));
    }

    protected static boolean hasObstacle(Tile tile, ObstacleType type) {
        return tile.getObstacle() != null && tile.getObstacle().getType() == type;
    }

    public void upgrade() {
        tier = tier.next();
    }

    public void setTier(ToolTier tier) {
        this.tier = tier;
    }

    public ToolTier getTier() {
        return tier;
    }

    public String getBaseName() {
        return baseName;
    }

    @Override
    public String getName() {
        return tier == ToolTier.BASIC ? baseName : tier.getDisplayName() + " " + baseName;
    }

    @Override
    public boolean isStackable() {
        return false;
    }
}
