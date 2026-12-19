package com.wallet.budget;

import com.wallet.exception.BudgetExceededException;

public class BudgetManager implements Budgetable {
    // 2D Array: 4 weeks, 7 days per week
    private double[][] spends = new double[4][7];
    private double monthlyLimit;
    private double currentTotalSpent = 0.0;

    public BudgetManager(double monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    @Override
    public synchronized void recordExpense(int week, int day, double amount) throws BudgetExceededException {
        if (week < 0 || week >= 4 || day < 0 || day >= 7) {
            throw new IllegalArgumentException("Invalid week (0-3) or day (0-6) index.");
        }
        if (currentTotalSpent + amount > monthlyLimit) {
            throw new BudgetExceededException(
                String.format("Budget Limit Exceeded! Attempted: Rs.%.2f | Remaining: Rs.%.2f", amount, getRemainingBudget())
            );
        }
        spends[week][day] += amount;
        currentTotalSpent += amount;
    }

    @Override
    public double getRemainingBudget() {
        return monthlyLimit - currentTotalSpent;
    }

    @Override
    public boolean isWithinBudget() {
        return currentTotalSpent <= monthlyLimit;
    }

    public double getMonthlyLimit() {
        return monthlyLimit;
    }

    public synchronized double getTotalSpent() {
        return currentTotalSpent;
    }

    /** Returns a copy of the 4 x 7 spend matrix (safe for the UI to read). */
    public synchronized double[][] getSpendMatrix() {
        double[][] copy = new double[spends.length][];
        for (int i = 0; i < spends.length; i++) copy[i] = spends[i].clone();
        return copy;
    }

    public void displayWeeklySummary() {
        System.out.println("\n--- Monthly Spend Matrix (Week x Day) ---");
        for (int w = 0; w < spends.length; w++) {
            double weekSum = 0;
            System.out.print("Week " + (w + 1) + ": ");
            for (int d = 0; d < spends[w].length; d++) {
                System.out.printf("Rs.%-6.1f ", spends[w][d]);
                weekSum += spends[w][d];
            }
            System.out.printf("| Weekly Total: Rs.%.2f\n", weekSum);
        }
    }
}
