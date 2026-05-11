package src;

import java.util.Random;

/**
 * Runaway Customer Event: A customer orders food but flees without paying.
 * Ingredients are consumed but no money is received.
 */
public class RunawayCustomerEvent extends GameEvent {
    private double ingredientLoss;
    private static final Random random = new Random();

    public RunawayCustomerEvent() {
        super("Pembeli Kabur", "Seorang pembeli kabur tidak mau bayar!");
        this.ingredientLoss = 0;
    }

    @Override
    public String trigger(Inventory inventory, Player player) {
        // Randomly pick a menu item's cost as the "loss" (ingredients were used)
        double loss = 10000 + random.nextDouble() * 25000;
        ingredientLoss = loss;

        // Deduct from player's daily revenue tracking (no extra deduction here,
        // the ingredients were already "used" in the order processing)
        return String.format("😡 PEMBELI KABUR! Kehilangan potensi pendapatan Rp %.0f - Bahan sudah dimasak tapi tidak dibayar!", loss);
    }

    @Override
    public boolean canBePrevented(Player player) {
        for (Charm charm : player.getCharms()) {
            if (charm.getType().equals("SECURITY")) {
                if (random.nextDouble() < charm.getEffectPercentage()) {
                    wasPrevented = true;
                    return true;
                }
            }
        }
        return false;
    }

    public double getIngredientLoss() { return ingredientLoss; }
}
