package farm.system;

/** The in-game time. One real second is one in-game minute. */
public class GameClock {
    public static final int DAY_START = 6 * 60;
    public static final int DAY_END = 26 * 60;

    private double minutes = DAY_START;

    /** Moves time forward. Speed is 1 normally and higher while fast-forwarding. */
    public void update(double realSeconds, double speed) {
        minutes = Math.min(DAY_END, minutes + realSeconds * speed);
    }

    public boolean isPastBedtime() {
        return minutes >= DAY_END;
    }

    public void startNewDay() {
        minutes = DAY_START;
    }

    public double getMinutes() {
        return minutes;
    }

    public void setMinutes(double minutes) {
        this.minutes = minutes;
    }

    /** Time in 12-hour form, shown in steps of 10 minutes. */
    public String getDisplayTime() {
        int rounded = (int) minutes / 10 * 10;
        int hour = rounded / 60 % 24;
        int displayHour = hour % 12 == 0 ? 12 : hour % 12;
        return String.format("%d:%02d %s", displayHour, rounded % 60, hour < 12 ? "AM" : "PM");
    }
}
