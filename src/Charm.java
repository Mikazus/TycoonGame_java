package src;

import java.util.Random;

/**
 * Abstract base class for all jimat (charms).
 * Each charm has a random effect percentage generated at purchase time.
 */
public abstract class Charm {
    protected String name;
    protected double effectPercentage; // e.g., 0.30 = 30%
    protected double price;
    protected String description;
    protected static final Random random = new Random();

    public Charm(String name, double price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
        // Random effect percentage between 10% and 50%
        this.effectPercentage = 0.10 + random.nextDouble() * 0.40;
    }

    public String getName() { return name; }
    public double getEffectPercentage() { return effectPercentage; }
    public double getPrice() { return price; }
    public String getDescription() { return description; }

    public void setEffectPercentage(double effectPercentage) { this.effectPercentage = effectPercentage; }
    public void setPrice(double price) { this.price = price; }

    /**
     * Apply the charm's effect and return a description of what happened.
     * Must be overridden by each charm type.
     */
    public abstract String applyEffect();

    /**
     * Get the charm type identifier.
     */
    public abstract String getType();

    @Override
    public String toString() {
        return String.format("✨ %s (Efek: %.0f%%) - Rp %.0f", name, effectPercentage * 100, price);
    }
}
