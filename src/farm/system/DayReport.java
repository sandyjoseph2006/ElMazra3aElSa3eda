package farm.system;

import farm.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** What happened overnight: the itemized sales and any news. */
public class DayReport {
    private final List<ItemStack> soldItems;
    private final int totalEarnings;
    private final List<String> news = new ArrayList<>();

    public DayReport(List<ItemStack> soldItems, int totalEarnings) {
        this.soldItems = soldItems;
        this.totalEarnings = totalEarnings;
    }

    public void addNews(String line) {
        news.add(line);
    }

    public List<ItemStack> getSoldItems() {
        return soldItems;
    }

    public int getTotalEarnings() {
        return totalEarnings;
    }

    public List<String> getNews() {
        return news;
    }
}
