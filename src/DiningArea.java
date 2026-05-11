package src;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the dining area (tempat makan) of the restaurant.
 * Manages customer capacity and queue.
 */
public class DiningArea {
    private int capacity;         // max customers at once
    private int currentOccupancy; // current seats taken
    private List<Customer> activeCustomers;

    public DiningArea(int capacity) {
        this.capacity = capacity;
        this.currentOccupancy = 0;
        this.activeCustomers = new ArrayList<>();
    }

    /**
     * Try to seat a customer. Returns false if no capacity.
     */
    public boolean seatCustomer(Customer customer) {
        int needed = customer.getCapacityUsed();
        if (currentOccupancy + needed > capacity) {
            return false; // Full!
        }
        currentOccupancy += needed;
        activeCustomers.add(customer);
        return true;
    }

    /**
     * Remove a customer when they leave.
     */
    public void removeCustomer(Customer customer) {
        if (activeCustomers.remove(customer)) {
            currentOccupancy -= customer.getCapacityUsed();
            currentOccupancy = Math.max(0, currentOccupancy);
        }
    }

    /**
     * Clear all customers (end of day).
     */
    public void clearAll() {
        activeCustomers.clear();
        currentOccupancy = 0;
    }

    public int getCapacity() { return capacity; }
    public int getCurrentOccupancy() { return currentOccupancy; }
    public int getAvailableSeats() { return capacity - currentOccupancy; }
    public List<Customer> getActiveCustomers() { return activeCustomers; }

    /**
     * Upgrade capacity.
     */
    public void upgrade(int additionalSeats) {
        this.capacity += additionalSeats;
    }
}
