package com.wallet.goals;

import com.wallet.exception.GoalLockedException;

public class SavingsGoal {
    private String goalName;
    private double targetAmount;
    private double currentSaved;
    private boolean isLocked;

    public SavingsGoal(String goalName, double targetAmount, boolean isLocked) {
        this.goalName = goalName;
        this.targetAmount = targetAmount;
        this.currentSaved = 0.0;
        this.isLocked = isLocked;
    }

    public synchronized void sweepFunds(double amount) throws GoalLockedException {
        if (isLocked) {
            throw new GoalLockedException("Goal '" + goalName + "' is locked! Unlock it before sweeping funds.");
        }
        if (amount > 0) {
            currentSaved += amount;
            System.out.printf("[SavingsSweeper] Swept Rs.%.2f into '%s'. Total Saved: Rs.%.2f / Rs.%.2f\n",
                    amount, goalName, currentSaved, targetAmount);
        }
    }

    public void setLocked(boolean locked) {
        this.isLocked = locked;
    }

    /**
     * Recursive Method: Compound Savings Estimate
     * Calculates future value after 'months' given a monthly contribution and monthly interest rate.
     */
    public double estimateCompoundSavings(double currentBalance, double monthlyContribution, double monthlyRate, int months) {
        // Base case: no months remaining
        if (months <= 0) {
            return currentBalance;
        }
        // Recursive step: add monthly deposit, apply interest, decrement month
        double nextMonthBalance = (currentBalance + monthlyContribution) * (1 + monthlyRate);
        return estimateCompoundSavings(nextMonthBalance, monthlyContribution, monthlyRate, months - 1);
    }

    public String getGoalName() {
        return goalName;
    }

    public double getTargetAmount() {
        return targetAmount;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public double getCurrentSaved() {
        return currentSaved;
    }
}
