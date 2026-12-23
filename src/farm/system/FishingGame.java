package farm.system;

import java.util.Random;

/**
 * The fishing minigame. Positions go from 0 (bottom) to 1 (top).
 * Holding the key pushes the green bar up and gravity pulls it down.
 */
public class FishingGame {
    public static final double BAR_SIZE = 0.28;
    private static final double LIFT = 2.4;
    private static final double GRAVITY = 1.9;
    private static final double BOUNCE = 0.35;
    private static final double FILL_PER_SECOND = 0.24;
    private static final double DRAIN_PER_SECOND = 0.16;

    private final Random random;
    private double barPosition;
    private double barSpeed;
    private double fishPosition = 0.4;
    private double fishTarget = 0.5;
    private double secondsUntilTurn = 1;
    private double catchProgress = 0.35;

    public FishingGame(Random random) {
        this.random = random;
    }

    public void update(double seconds, boolean holding) {
        if (isFinished()) {
            return;
        }
        moveBar(seconds, holding);
        moveFish(seconds);
        double change = isFishInBar() ? FILL_PER_SECOND : -DRAIN_PER_SECOND;
        catchProgress = Math.max(0, Math.min(1, catchProgress + change * seconds));
    }

    private void moveBar(double seconds, boolean holding) {
        barSpeed += (holding ? LIFT : -GRAVITY) * seconds;
        barPosition += barSpeed * seconds;
        double highest = 1 - BAR_SIZE;
        if (barPosition < 0) {
            barPosition = 0;
            barSpeed = -barSpeed * BOUNCE;
        } else if (barPosition > highest) {
            barPosition = highest;
            barSpeed = -barSpeed * BOUNCE;
        }
    }

    private void moveFish(double seconds) {
        secondsUntilTurn -= seconds;
        if (secondsUntilTurn <= 0) {
            fishTarget = 0.05 + random.nextDouble() * 0.9;
            secondsUntilTurn = 0.8 + random.nextDouble() * 1.4;
        }
        fishPosition += (fishTarget - fishPosition) * Math.min(1, 1.6 * seconds);
    }

    public boolean isFishInBar() {
        return fishPosition >= barPosition && fishPosition <= barPosition + BAR_SIZE;
    }

    public boolean isCaught() {
        return catchProgress >= 1;
    }

    public boolean isFinished() {
        return isCaught() || catchProgress <= 0;
    }

    public double getBarPosition() {
        return barPosition;
    }

    public double getFishPosition() {
        return fishPosition;
    }

    public double getCatchProgress() {
        return catchProgress;
    }
}
