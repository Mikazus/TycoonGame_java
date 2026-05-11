package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single customer's order containing one or more menu items.
 */
public class Order {
    private Customer customer;
    private List<Menu> items;
    private boolean isFulfilled;

    public Order(Customer customer) {
        this.customer = customer;
        this.items = new ArrayList<>(customer.getDesiredOrder());
        this.isFulfilled = false;
    }

    public void addItem(Menu item) {
        items.add(item);
    }

    public void removeItem(Menu item) {
        items.remove(item);
    }

    /**
     * Calculate the total revenue for this order.
     */
    public double getTotalRevenue() {
        double total = 0;
        for (Menu item : items) {
            total += item.sell();
        }
        return total;
    }

    /**
     * Calculate how many items are in this order.
     */
    public int getItemCount() {
        return items.size();
    }

    public Customer getCustomer() { return customer; }
    public List<Menu> getItems() { return items; }
    public boolean isFulfilled() { return isFulfilled; }
    public void setFulfilled(boolean fulfilled) { this.isFulfilled = fulfilled; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(customer.getName()).append(" memesan:\n");
        for (Menu item : items) {
            sb.append("  - ").append(item.getName()).append(" (Rp ").append(String.format("%.0f", item.getPrice())).append(")\n");
        }
        sb.append("  Total: Rp ").append(String.format("%.0f", getTotalRevenue()));
        return sb.toString();
    }
}
