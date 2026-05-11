package src;

import java.util.Random;

/**
 * Rat Attack Event: Rats eat some of the ingredient stock.
 * Can be prevented by CleanerCharm.
 */
public class RatAttackEvent extends GameEvent {
    private double percentageEaten;
    private double totalLost;
    private static final Random random = new Random();

    public RatAttackEvent() {
        super("Serangan Tikus", "Tikus lapar memakan bahan makanan!");
        // Rats eat 10-30% of each ingredient
        this.percentageEaten = 0.10 + random.nextDouble() * 0.20;
        this.totalLost = 0;
    }

    @Override
    public String trigger(Inventory inventory, Player player) {
        totalLost = inventory.ratAttack(percentageEaten);
        return String.format("🐀 SERANGAN TIKUS! Tikus memakan %.0f%% bahan makanan! Kerugian: Rp %.0f",
            percentageEaten * 100, totalLost);
    }

    @Override
    public boolean canBePrevented(Player player) {
        for (Charm charm : player.getCharms()) {
            if (charm.getType().equals("CLEANER")) {
                if (random.nextDouble() < charm.getEffectPercentage()) {
                    wasPrevented = true;
                    return true;
                }
            }
        }
        return false;
    }

    public double getTotalLost() { return totalLost; }
    public double getPercentageEaten() { return percentageEaten; }
}
