package src;

import java.util.ArrayList;
import java.util.List;

/**
 * The player's restaurant. Contains a kitchen (dapur) and dining area (tempat makan).
 * Has upgrade levels for both capacity and menu variety.
 */
public class Restaurant {
    private String name;
    private int upgradeLevel;
    private Kitchen kitchen;
    private DiningArea diningArea;
    private List<Menu> masterMenu;   // all available menu types (grows with upgrades)

    // Upgrade costs
    private static final double CAPACITY_UPGRADE_COST = 50000;
    private static final double MENU_UPGRADE_COST = 75000;
    private static final int CAPACITY_UPGRADE_AMOUNT = 5;

    public Restaurant(String name) {
        this.name = name;
        this.upgradeLevel = 1;
        this.kitchen = new Kitchen();
        this.diningArea = new DiningArea(10); // start with 10 seats
        this.masterMenu = new ArrayList<>();
        initializeDefaultMenu();
    }

    /**
     * Initialize the default menu available from day 1.
     */
    private void initializeDefaultMenu() {
        // Foods
        Food nasiGoreng = new Food("Nasi Goreng", 15000, "goreng");
        nasiGoreng.addIngredient("beras", 250);
        nasiGoreng.addIngredient("telur", 1);
        nasiGoreng.addIngredient("kecap", 10);
        masterMenu.add(nasiGoreng);

        Food ayamBakar = new Food("Ayam Bakar", 25000, "bakar");
        ayamBakar.addIngredient("ayam", 200);
        ayamBakar.addIngredient("kecap", 20);
        ayamBakar.addIngredient("bumbu", 30);
        masterMenu.add(ayamBakar);

        Food miGoreng = new Food("Mie Goreng", 12000, "goreng");
        miGoreng.addIngredient("mie", 100);
        miGoreng.addIngredient("telur", 1);
        miGoreng.addIngredient("sayuran", 50);
        masterMenu.add(miGoreng);

        // Coffee drinks
        CoffeeBased esKopi = new CoffeeBased("Es Kopi", 12000, true, 2);
        esKopi.addIngredient("kopi", 20);
        esKopi.addIngredient("gula", 15);
        esKopi.addIngredient("susu", 50);
        masterMenu.add(esKopi);

        CoffeeBased kopiPanas = new CoffeeBased("Kopi Panas", 8000, false, 1);
        kopiPanas.addIngredient("kopi", 15);
        kopiPanas.addIngredient("gula", 10);
        masterMenu.add(kopiPanas);

        // Milk drinks
        MilkBased susuCoklat = new MilkBased("Susu Coklat", 10000, true, "chocolate");
        susuCoklat.addIngredient("susu", 200);
        susuCoklat.addIngredient("coklat", 30);
        masterMenu.add(susuCoklat);

        // Fruit drinks
        FruitBased jusJeruk = new FruitBased("Jus Jeruk", 10000, true, "jeruk");
        jusJeruk.addIngredient("jeruk", 3);
        jusJeruk.addIngredient("gula", 20);
        masterMenu.add(jusJeruk);

        // Snacks
        Snack kentangGoreng = new Snack("Kentang Goreng", 8000, "goreng", false);
        kentangGoreng.addIngredient("kentang", 150);
        kentangGoreng.addIngredient("garam", 5);
        masterMenu.add(kentangGoreng);

        Snack pisangGoreng = new Snack("Pisang Goreng", 7000, "goreng", true);
        pisangGoreng.addIngredient("pisang", 2);
        pisangGoreng.addIngredient("tepung", 50);
        masterMenu.add(pisangGoreng);

        Snack kelepon = new Snack("Kelepon", 6000, "rebus", true);
        kelepon.addIngredient("tepung ketan", 100);
        kelepon.addIngredient("gula merah", 30);
        kelepon.addIngredient("kelapa", 20);
        masterMenu.add(kelepon);
    }

    /**
     * Upgrade dining capacity.
     * @param player player spending money
     * @return true if upgrade successful
     */
    public boolean upgradeCapacity(Player player) {
        if (player.getMoney() >= CAPACITY_UPGRADE_COST) {
            player.spendMoney(CAPACITY_UPGRADE_COST);
            diningArea.upgrade(CAPACITY_UPGRADE_AMOUNT);
            upgradeLevel++;
            return true;
        }
        return false;
    }

    /**
     * Unlock a new menu item (upgrade).
     * @param player player spending money
     * @param menu new menu to add
     * @return true if successful
     */
    public boolean unlockMenu(Player player, Menu menu) {
        if (player.getMoney() >= MENU_UPGRADE_COST) {
            player.spendMoney(MENU_UPGRADE_COST);
            masterMenu.add(menu);
            return true;
        }
        return false;
    }

    public String getName() { return name; }
    public int getUpgradeLevel() { return upgradeLevel; }
    public Kitchen getKitchen() { return kitchen; }
    public DiningArea getDiningArea() { return diningArea; }
    public List<Menu> getMasterMenu() { return masterMenu; }

    public static double getCapacityUpgradeCost() { return CAPACITY_UPGRADE_COST; }
    public static double getMenuUpgradeCost() { return MENU_UPGRADE_COST; }
}
