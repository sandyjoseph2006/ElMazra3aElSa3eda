package farm.ui;

import farm.system.FarmLevel;
import farm.system.Objective;
import farm.system.Progress;

import java.util.ArrayList;
import java.util.List;

/** Shows the goals of the current level. */
public class GoalsOverlay extends ListOverlay {

    public GoalsOverlay(FarmScreen farm) {
        super(farm);
    }

    @Override
    protected String getTitle() {
        FarmLevel level = farm.getWorld().getLevel();
        return "Level " + level.getNumber() + " Goals: " + level.getHomeName();
    }

    @Override
    protected String getSubtitle() {
        return farm.getWorld().getLevel().isLast() ? "Finish this to win the game"
                : "Finish every goal, then upgrade at your home";
    }

    @Override
    protected List<ListRow> createRows() {
        Progress progress = farm.getWorld().getProgress();
        List<ListRow> rows = new ArrayList<>();
        for (Objective objective : progress.getObjectives(farm.getWorld().getLevel())) {
            int count = Math.min(objective.getTarget(), progress.getCount(objective.getStat()));
            String state = progress.isComplete(objective) ? "Done" : "Reward: " + objective.getReward() + "g";
            rows.add(new ListRow(null, objective.getDescription() + "  " + count + "/" + objective.getTarget(), state));
        }
        return rows;
    }
}
