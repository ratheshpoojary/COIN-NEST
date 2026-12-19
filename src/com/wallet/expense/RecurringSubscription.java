package com.wallet.expense;

public class RecurringSubscription extends Expense {
    private int billingMonths;
    private double platformFeeRate; // e.g., 0.02 for 2% auto-debit fee

    public RecurringSubscription(SpendTag tag, double amount, String paymentMode, int billingMonths, double platformFeeRate) {
        super(tag, amount, paymentMode);
        this.billingMonths = billingMonths;
        this.platformFeeRate = platformFeeRate;
    }

    public int getBillingMonths() {
        return billingMonths;
    }

    public double getPlatformFeeRate() {
        return platformFeeRate;
    }

    @Override
    public double impactOnBalance() {
        // Overridden behavior: Total impact includes recurring months + platform fee
        double totalCost = (amount * billingMonths) * (1 + platformFeeRate);
        return -totalCost;
    }

    @Override
    public String toString() {
        return String.format("[%s - SUBSCRIPTION (%d mos)] Rs.%.2f/mo via %s (Total Impact: %.2f)",
                tag, billingMonths, amount, paymentMode, impactOnBalance());
    }
}
