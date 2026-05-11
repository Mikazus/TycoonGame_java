package src;

import java.util.ArrayList;
import java.util.List;

/**
 * The charm shop where players buy jimat.
 * Charm effect percentages are randomized at purchase.
 */
public class CharmShop {
    private String name;
    private List<Charm> availableCharms;

    public CharmShop(String name) {
        this.name = name;
        restockCharms();
    }

    /**
     * Restock the shop with new charm instances (new random effects).
     */
    public void restockCharms() {
        availableCharms = new ArrayList<>();
        availableCharms.add(new CharmingCharm());
        availableCharms.add(new SecurityCharm());
        availableCharms.add(new CleanerCharm());
        // Add duplicates for variety
        availableCharms.add(new CharmingCharm());
        availableCharms.add(new SecurityCharm());
    }

    /**
     * Buy a charm from the shop.
     * @param index index of charm to buy (0-based)
     * @param player the player buying
     * @return the purchased charm, or null if insufficient funds
     */
    public Charm purchase(int index, Player player) {
        if (index < 0 || index >= availableCharms.size()) return null;
        Charm charm = availableCharms.get(index);
        if (player.spendMoney(charm.getPrice())) {
            availableCharms.remove(index);
            player.addCharm(charm);
            return charm;
        }
        return null;
    }

    public List<Charm> getAvailableCharms() { return availableCharms; }
    public String getName() { return name; }
}
