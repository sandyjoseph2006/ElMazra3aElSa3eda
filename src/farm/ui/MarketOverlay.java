package farm.ui;

import farm.crop.CropType;
import farm.item.Item;
import farm.item.ItemCatalog;
import farm.system.Shop;
import farm.world.Farmer;

import java.util.ArrayList;
import java.util.List;

/** Sells the seeds of the current season. */
public class MarketOverlay extends ListOverlay {
    private final Shop shop = new Shop();

    public MarketOverlay(FarmScreen farm) {
        super(farm);
    }

    @Override
    protected String getTitle() {
        return farm.getWorld().getCalendar().getSeason().getDisplayName() + " Seed Market";
    }

    @Override
    protected List<ListRow> createRows() {
        Farmer farmer = farm.getWorld().getFarmer();
        List<ListRow> rows = new ArrayList<>();
        for (CropType type : farm.getWorld().getCalendar().getCropsInSeason()) {
            Item seed = ItemCatalog.seedOf(type);
            int price = type.getSeedPrice();
            int owned = farmer.getInventory().count(seed.getId());
            rows.add(new ListRow(seed, type.getDisplayName() + " - " + price + "g  (have " + owned + ")",
                    seed.getDescription())
                    .withButton("Buy 1", shop.canBuy(farmer, seed, price, 1), () -> shop.buy(farmer, seed, price, 1))
                    .withButton("Buy 5", shop.canBuy(farmer, seed, price, 5), () -> shop.buy(farmer, seed, price, 5)));
        }
        return rows;
    }
}
