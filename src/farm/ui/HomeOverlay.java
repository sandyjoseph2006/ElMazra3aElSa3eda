package farm.ui;

import farm.system.FarmLevel;
import farm.system.RecipeBook;
import farm.world.GameWorld;

import java.util.ArrayList;
import java.util.List;

/** The farmer's home: sleep, move to a better home, make juice and save. */
public class HomeOverlay extends ListOverlay {

    public HomeOverlay(FarmScreen farm) {
        super(farm);
    }

    @Override
    protected String getTitle() {
        GameWorld world = farm.getWorld();
        return world.getFarmer().getName() + "'s " + world.getLevel().getHomeName()
                + " (level " + world.getLevel().getNumber() + ")";
    }

    @Override
    protected List<ListRow> createRows() {
        List<ListRow> rows = new ArrayList<>();
        rows.add(new ListRow(null, "Go to sleep", "Ends the day, sells the bin and restores energy")
                .withButton("Sleep", true, () -> farm.endDay(false)));
        rows.add(createUpgradeRow());
        rows.add(createKitchenRow());
        rows.add(new ListRow(null, "Workbench", "Make bars, scarecrows and sprinklers (C)")
                .withButton("Open", true, farm::openWorkbench));
        rows.add(new ListRow(null, "Save the farm", "The game also saves every morning")
                .withButton("Save", true, () -> {
                    farm.save(true);
                    close();
                }));
        return rows;
    }

    private ListRow createUpgradeRow() {
        GameWorld world = farm.getWorld();
        if (world.getLevel().isLast()) {
            return new ListRow(null, "You live in the best home", "Nothing left to upgrade");
        }
        FarmLevel next = world.getLevel().next();
        String detail = world.getProgress().isLevelComplete(world.getLevel())
                ? next.getUpgradeCost() + "g, includes a new " + next.getVehicleName().toLowerCase()
                : "Finish this level's goals first (G)";
        return new ListRow(null, "Move to a " + next.getHomeName(), detail)
                .withButton("Upgrade", world.canUpgradeHome(), () -> {
                    world.upgradeHome();
                    close();
                });
    }

    private ListRow createKitchenRow() {
        if (!farm.getWorld().getLevel().isLast()) {
            return new ListRow(null, "Juice kitchen", "Comes with the Villa at level 4");
        }
        return new ListRow(null, "Juice kitchen", "Turn 2 fruits into a valuable juice")
                .withButton("Open", true, () -> farm.openOverlay(
                        new RecipeOverlay(farm, "Juice Kitchen", RecipeBook.getKitchenRecipes())));
    }
}
