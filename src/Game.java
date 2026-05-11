package src;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Core game controller managing day flow, phases, events, and customer simulation.
 * Coordinates all game components and manages the two daily phases:
 * 1. Preparation Phase (buy ingredients, set prices)
 * 2. Selling Phase (serve customers, handle events)
 */
public class Game {
    // Game state
    private Player player;
    private Supplier supplier;
    private CharmShop charmShop;
    private SaveLoadManager saveLoadManager;

    private int currentDay;
    private Phase currentPhase;
    private boolean isRunning;

    // Daily stats
    private double dailyRevenue;
    private double dailyExpenses;
    private double dailyWaste;
    private List<String> dailyLog;
    private List<Transaction> dailyTransactions;

    private static final Random random = new Random();
    public static final double STARTING_MONEY = 150000;

    public enum Phase {
        MENU, PREPARATION, SELLING, SUMMARY
    }

    public Game() {
        this.saveLoadManager = new SaveLoadManager();
        this.supplier = new Supplier("Pak Budi's Supply");
        this.charmShop = new CharmShop("Toko Jimat Mbah Surip");
        this.dailyLog = java.util.Collections.synchronizedList(new ArrayList<>());
        this.dailyTransactions = java.util.Collections.synchronizedList(new ArrayList<>());
        this.currentPhase = Phase.MENU;
        this.isRunning = false;
    }

    /**
     * Start a new game with the given player name.
     */
    public void newGame(String playerName) {
        this.player = new Player(playerName, STARTING_MONEY);
        this.currentDay = 1;
        this.currentPhase = Phase.MENU;
        this.isRunning = true;
        Customer.resetCount();
        log("🎮 Game baru dimulai! Selamat datang, " + playerName + "!");
        log("💰 Modal awal: Rp " + String.format("%.0f", STARTING_MONEY));
    }

    /**
     * Load a saved game.
     * @return true if load was successful
     */
    public boolean loadGame() {
        var loaded = saveLoadManager.loadGame();
        if (loaded != null) {
            this.player = loaded;
            this.currentDay = loaded.getDaysSurvived() + 1;
            this.currentPhase = Phase.MENU;
            this.isRunning = true;
            log("✅ Game dimuat! Hari ke-" + currentDay);
            return true;
        }
        return false;
    }

    public boolean saveGame() { return saveLoadManager.saveGame(player); }

    public void startPreparationPhase() {
        currentPhase = Phase.PREPARATION;
        dailyRevenue = dailyExpenses = dailyWaste = 0;
        dailyLog.clear(); dailyTransactions.clear();
        charmShop.restockCharms();
        log("📅 HARI KE-" + currentDay + " - PERSIAPAN");
    }

    public String buyIngredient(String name, double qty) {
        var bought = supplier.purchase(name, qty, player);
        if (bought != null) {
            player.getRestaurant().getKitchen().addIngredient(bought);
            dailyExpenses += bought.getPricePerUnit() * qty;
            return log(String.format("🛒 Beli %s: %.1f %s - Rp %.0f", name, qty, bought.getUnit(), bought.getPricePerUnit() * qty));
        }
        return "❌ Gagal beli " + name;
    }

    public String buyCharm(int idx) {
        var bought = charmShop.purchase(idx, player);
        if (bought != null) return log("✨ Beli " + bought.getName());
        return "❌ Gagal beli jimat!";
    }

    public List<String> startSellingPhase() {
        currentPhase = Phase.SELLING;
        var events = new ArrayList<String>();
        log("🏪 HARI KE-" + currentDay + " - JUALAN");
        events.add("🏪 Warung dibuka!");

        var restaurant = player.getRestaurant();
        var kitchen = restaurant.getKitchen();
        var dining = restaurant.getDiningArea();
        dining.clearAll();

        int target = (int)(dining.getCapacity() * (0.5 + random.nextDouble()));
        int served = 0, rejected = 0;
        Customer.resetCount();

        while (served + rejected < target) {
            var customer = (random.nextDouble() < 0.2) ? new GroupCustomer(2 + random.nextInt(4)) : new Customer();
            if (!dining.seatCustomer(customer)) { rejected++; events.add("😔 Restoran penuh!"); continue; }

            customer.generateOrder(restaurant.getMasterMenu(), 3);
            if (customer.getDesiredOrder().isEmpty()) { dining.removeCustomer(customer); continue; }

            var order = new Order(customer);
            boolean any = false;
            for (var item : new ArrayList<>(customer.getDesiredOrder())) {
                try {
                    kitchen.cookItem(item);
                    order.addItem(item);
                    any = true;
                } catch (OutOfStockException e) {
                    var alts = getAvailableAlternatives(restaurant.getMasterMenu(), kitchen, item);
                    if (customer.handleOutOfStock(item, alts) && !alts.isEmpty()) {
                        var alt = alts.get(random.nextInt(alts.size()));
                        try { kitchen.cookItem(alt); order.addItem(alt); any = true; events.add("🔄 Ganti " + item.getName() + " → " + alt.getName()); }
                        catch (OutOfStockException e2) { events.add("⚠️ Habis!"); }
                    } else events.add("😞 " + customer.getName() + " pergi!");
                }
            }

            if (!any) { dining.removeCustomer(customer); rejected++; continue; }

            var tx = new Transaction(order);
            var revenue = tx.process(player.getCharmingEffect(), player.getSecurityEffect());
            dailyTransactions.add(tx); dailyRevenue += revenue; player.earnMoney(revenue);
            events.add(tx.toString()); log(tx.toString());
            dining.removeCustomer(customer); served++;
        }

        for (int i = 0; i < 1 + (random.nextDouble() < 0.3 ? 1 : 0); i++) {
            var event = random.nextBoolean() ? new RunawayCustomerEvent() : new RatAttackEvent();
            if (!event.canBePrevented(player)) events.add("⚡ " + event.trigger(kitchen.getInventory(), player));
            else events.add("🛡️ Bencana dicegah!");
        }

        dailyWaste = kitchen.discardLeftovers();
        if (dailyWaste > 0) events.add("🗑️ Sisa terbuang: Rp " + dailyWaste);
        events.add(String.format("📊 Dilayani: %d | Ditolak: %d", served, rejected));
        currentPhase = Phase.SUMMARY; player.incrementDay();
        return events;
    }

    private List<Menu> getAvailableAlternatives(List<Menu> all, Kitchen k, Menu ex) {
        return all.stream().filter(m -> m != ex && k.canCook(m)).toList();
    }

    public void nextDay() { currentDay++; currentPhase = Phase.PREPARATION; }

    public String upgradeCapacity() {
        if (player.getRestaurant().upgradeCapacity(player))
            return log("✅ Kapasitas ditingkatkan ke " + player.getRestaurant().getDiningArea().getCapacity());
        return "❌ Uang tidak cukup!";
    }

    private String log(String msg) { dailyLog.add(msg); return msg; }

    public Player getPlayer() { return player; }
    public Supplier getSupplier() { return supplier; }
    public CharmShop getCharmShop() { return charmShop; }
    public SaveLoadManager getSaveLoadManager() { return saveLoadManager; }
    public int getCurrentDay() { return currentDay; }
    public Phase getCurrentPhase() { return currentPhase; }
    public void setCurrentPhase(Phase phase) { this.currentPhase = phase; }
    public boolean isRunning() { return isRunning; }
    public double getDailyRevenue() { return dailyRevenue; }
    public double getDailyExpenses() { return dailyExpenses; }
    public double getDailyWaste() { return dailyWaste; }
    public List<String> getDailyLog() { return dailyLog; }
    public List<Transaction> getDailyTransactions() { return dailyTransactions; }
    public double getNetProfit() { return dailyRevenue - dailyExpenses - dailyWaste; }
}
