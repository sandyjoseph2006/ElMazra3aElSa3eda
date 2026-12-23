package farm.system;

import farm.world.Farmer;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Counts what the player has done and pays each goal's reward once. */
public class Progress {
    private final Map<Stat, Integer> counts = new EnumMap<>(Stat.class);
    private final Set<Objective> claimed = EnumSet.noneOf(Objective.class);

    public void add(Stat stat, int amount) {
        counts.put(stat, getCount(stat) + amount);
    }

    public int getCount(Stat stat) {
        return counts.getOrDefault(stat, 0);
    }

    public boolean isComplete(Objective objective) {
        return getCount(objective.getStat()) >= objective.getTarget();
    }

    public List<Objective> getObjectives(FarmLevel level) {
        List<Objective> objectives = new ArrayList<>();
        for (Objective objective : Objective.values()) {
            if (objective.getLevel() == level) {
                objectives.add(objective);
            }
        }
        return objectives;
    }

    public boolean isLevelComplete(FarmLevel level) {
        for (Objective objective : getObjectives(level)) {
            if (!isComplete(objective)) {
                return false;
            }
        }
        return true;
    }

    /** Pays finished goals of the current level and returns a message for each. */
    public List<String> claimRewards(FarmLevel level, Farmer farmer) {
        List<String> messages = new ArrayList<>();
        for (Objective objective : getObjectives(level)) {
            if (isComplete(objective) && claimed.add(objective)) {
                farmer.earnGold(objective.getReward());
                messages.add("Goal done: " + objective.getDescription() + "! +" + objective.getReward() + "g");
            }
        }
        return messages;
    }

    public boolean isClaimed(Objective objective) {
        return claimed.contains(objective);
    }

    public void markClaimed(Objective objective) {
        claimed.add(objective);
    }
}
