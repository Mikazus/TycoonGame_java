package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the player (restaurant owner).
 * Manages money, restaurant, and jimat (charm) collection.
 */
public class Player {
    private String name;
    private double money;
    private Restaurant restaurant;
    private List<Charm> charms;
    private int daysSurvived;
    private double totalEarned;
    private double totalSpent;

    public Player(String name, double startingMoney) {
        this.name = name;
        this.money = startingMoney;
        this.restaurant = new Restaurant("Warung MBG");
        this.charms = new ArrayList<>();
        this.daysSurvived = 0;
        this.totalEarned = 0;
        this.totalSpent = 0;
    }

    /**
     * Add money from successful sales.
     */
    public void earnMoney(double amount) {
        this.money += amount;
        this.totalEarned += amount;
    }

    /**
     * Deduct money for purchases or upgrades.
     * @return true if sufficient funds
     */
    public boolean spendMoney(double amount) {
        if (amount > money) return false;
        this.money -= amount;
        this.totalSpent += amount;
        return true;
    }

    public void addCharm(Charm charm) {
        charms.add(charm);
    }

    /**
     * Get combined charming effect % from all CharmingCharms.
     */
    public double getCharmingEffect() {
        double total = 0;
        for (Charm c : charms) {
            if (c.getType().equals("CHARMING")) total += c.getEffectPercentage();
        }
        return Math.min(total, 0.80); // cap at 80%
    }

    /**
     * Get combined security effect % from all SecurityCharms.
     */
    public double getSecurityEffect() {
        double total = 0;
        for (Charm c : charms) {
            if (c.getType().equals("SECURITY")) total += c.getEffectPercentage();
        }
        return Math.min(total, 0.90);
    }

    /**
     * Get combined cleaner effect % from all CleanerCharms.
     */
    public double getCleanerEffect() {
        double total = 0;
        for (Charm c : charms) {
            if (c.getType().equals("CLEANER")) total += c.getEffectPercentage();
        }
        return Math.min(total, 0.90);
    }

    public void incrementDay() { daysSurvived++; }

    public String getName() { return name; }
    public double getMoney() { return money; }
    public void setMoney(double money) { this.money = money; }
    public Restaurant getRestaurant() { return restaurant; }
    public List<Charm> getCharms() { return charms; }
    public int getDaysSurvived() { return daysSurvived; }
    public double getTotalEarned() { return totalEarned; }
    public double getTotalSpent() { return totalSpent; }
    public void setTotalEarned(double v) { this.totalEarned = v; }
    public void setTotalSpent(double v) { this.totalSpent = v; }
    public void setDaysSurvived(int d) { this.daysSurvived = d; }

    @Override
    public String toString() {
        return String.format("👤 %s | Uang: Rp %.0f | Hari: %d | Kapasitas: %d",
            name, money, daysSurvived, restaurant.getDiningArea().getCapacity());
    }
}
