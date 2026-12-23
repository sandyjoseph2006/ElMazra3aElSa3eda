package farm.system;

import farm.crop.CropType;
import farm.crop.Season;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The date, the season and today's weather. */
public class Calendar {
    public static final int DAYS_PER_SEASON = 14;

    private int day = 1;
    private int year = 1;
    private Season season = Season.SPRING;
    private boolean raining;

    /** Goes to the next day and returns true if a new season started. */
    public boolean nextDay() {
        day++;
        if (day <= DAYS_PER_SEASON) {
            return false;
        }
        day = 1;
        season = season.next();
        if (season == Season.SPRING) {
            year++;
        }
        return true;
    }

    public void rollWeather(Random random) {
        raining = random.nextInt(100) < season.getRainChancePercent();
    }

    public List<CropType> getCropsInSeason() {
        List<CropType> crops = new ArrayList<>();
        for (CropType type : CropType.values()) {
            if (type.getSeason() == season) {
                crops.add(type);
            }
        }
        return crops;
    }

    public CropType getRandomCrop(Random random) {
        List<CropType> crops = getCropsInSeason();
        return crops.get(random.nextInt(crops.size()));
    }

    /** Puts back values read from a save file. */
    public void restore(int savedDay, int savedYear, Season savedSeason, boolean savedRaining) {
        day = savedDay;
        year = savedYear;
        season = savedSeason;
        raining = savedRaining;
    }

    public int getDay() {
        return day;
    }

    public int getYear() {
        return year;
    }

    public Season getSeason() {
        return season;
    }

    public boolean isRaining() {
        return raining;
    }

    public void setRaining(boolean raining) {
        this.raining = raining;
    }
}
