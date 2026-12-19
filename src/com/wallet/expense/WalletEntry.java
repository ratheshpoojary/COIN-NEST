package com.wallet.expense;

public abstract class WalletEntry {
    protected double amount;
    protected String paymentMode;

    public WalletEntry(double amount, String paymentMode) {
        this.amount = amount;
        this.paymentMode = paymentMode;
    }

    // Polymorphic method to be overridden
    public abstract double impactOnBalance();

    public double getAmount() {
        return amount;
    }

    public String getPaymentMode() {
        return paymentMode;
    }
}
