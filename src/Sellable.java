package src;

/**
 * Interface that must be implemented by every menu item.
 * Enforces the contract that all items in the restaurant can be sold.
 */
public interface Sellable {
    /**
     * Perform the sell action for this item.
     * @return revenue generated from the sale
     */
    double sell();

    /**
     * Get the current selling price set by the player.
     * @return the price in Rupiah
     */
    double getPrice();

    /**
     * Get the total cost of all ingredients used.
     * @return total ingredient cost in Rupiah
     */
    double getCost();

    /**
     * Get the profit margin percentage.
     * @return profit percentage (can be negative)
     */
    default double getProfitMargin() {
        if (getCost() == 0) return 100;
        return ((getPrice() - getCost()) / getCost()) * 100;
    }
}
