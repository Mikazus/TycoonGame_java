package src;

import java.util.Random;

/**
 * Handles the payment transaction for a customer's order.
 * Applies tips (from CharmingCharm) and handles runaway customer cases.
 */
public class Transaction {
    private Order order;
    private double amountPaid;
    private double tipAmount;
    private boolean isSuccessful;
    private String failureReason;
    private static final Random random = new Random();

    public Transaction(Order order) {
        this.order = order;
        this.amountPaid = 0;
        this.tipAmount = 0;
        this.isSuccessful = false;
        this.failureReason = "";
    }

    /**
     * Process payment. If customer is runaway, no money collected.
     * @param charmingEffectPercent % chance of getting tips (from CharmingCharm, 0 if no charm)
     * @param securityEffectPercent % reduction in runaway chance (from SecurityCharm)
     * @return net revenue (0 if runaway)
     */
    public double process(double charmingEffectPercent, double securityEffectPercent) {
        double baseRevenue = order.getTotalRevenue();

        // Check if runaway customer (adjusted by security charm)
        boolean effectiveRunaway = order.getCustomer().isRunaway();
        if (effectiveRunaway && securityEffectPercent > 0) {
            // Security charm can negate the runaway
            effectiveRunaway = random.nextDouble() > securityEffectPercent;
        }

        if (effectiveRunaway) {
            isSuccessful = false;
            amountPaid = 0;
            failureReason = order.getCustomer().getName() + " kabur tidak bayar! 😡";
            return 0;
        }

        // Check for tips from charming charm
        if (charmingEffectPercent > 0 && random.nextDouble() < charmingEffectPercent) {
            tipAmount = baseRevenue * (0.05 + random.nextDouble() * 0.15); // 5-20% tip
        }

        amountPaid = baseRevenue + tipAmount;
        isSuccessful = true;
        order.setFulfilled(true);
        return amountPaid;
    }

    public Order getOrder() { return order; }
    public double getAmountPaid() { return amountPaid; }
    public double getTipAmount() { return tipAmount; }
    public boolean isSuccessful() { return isSuccessful; }
    public String getFailureReason() { return failureReason; }

    @Override
    public String toString() {
        if (!isSuccessful) {
            return "❌ Transaksi GAGAL: " + failureReason;
        }
        if (tipAmount > 0) {
            return String.format("✅ Transaksi SUKSES: Rp %.0f (+ tip Rp %.0f = Rp %.0f)",
                order.getTotalRevenue(), tipAmount, amountPaid);
        }
        return String.format("✅ Transaksi SUKSES: Rp %.0f", amountPaid);
    }
}
