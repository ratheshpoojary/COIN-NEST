package com.wallet.expense;

public class Expense extends WalletEntry {
    protected SpendTag tag;

    public Expense(SpendTag tag, double amount, String paymentMode) {
        super(amount, paymentMode);
        this.tag = tag;
    }

    // Factory method to parse sample input like "CANTEEN:80:UPI"
    public static Expense parseInput(String rawInput) {
        String[] parts = rawInput.split(":");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Input must follow format TAG:AMOUNT:MODE");
        }
        SpendTag parsedTag = SpendTag.valueOf(parts[0].trim().toUpperCase());
        double parsedAmount = Double.parseDouble(parts[1].trim());
        String parsedMode = parts[2].trim().toUpperCase();
        return new Expense(parsedTag, parsedAmount, parsedMode);
    }

    public SpendTag getTag() {
        return tag;
    }

    @Override
    public double impactOnBalance() {
        // Standard expense reduces balance directly by its amount
        return -amount;
    }

    @Override
    public String toString() {
        return String.format("[%s] Rs.%.2f via %s (Balance Impact: %.2f)", tag, amount, paymentMode, impactOnBalance());
    }
}
