package com.wallet;

import com.wallet.budget.BudgetManager;
import com.wallet.exception.BudgetExceededException;
import com.wallet.exception.GoalLockedException;
import com.wallet.expense.*;
import com.wallet.goals.SavingsGoal;

public class MainApp {

    // Thread 1: Simulates incoming UPI auto-spends
    static class UpiAutoSpendThread extends Thread {
        private BudgetManager budgetManager;
        private String[] rawTransactions;

        public UpiAutoSpendThread(BudgetManager budgetManager, String[] rawTransactions) {
            this.budgetManager = budgetManager;
            this.rawTransactions = rawTransactions;
        }

        @Override
        public void run() {
            for (int i = 0; i < rawTransactions.length; i++) {
                try {
                    Expense exp = Expense.parseInput(rawTransactions[i]);
                    // Record into Week 0, Day i
                    budgetManager.recordExpense(0, i % 7, exp.getAmount());
                    System.out.println("[UpiAutoSpendThread] Processed: " + exp);
                    Thread.sleep(300); // Simulate transaction delay
                } catch (BudgetExceededException e) {
                    System.err.println("[UpiAutoSpendThread] ALERT: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("[UpiAutoSpendThread] Error: " + e.getMessage());
                }
            }
        }
    }

    // Thread 2: Sweeps leftover budget into the savings goal
    static class SavingsSweeperThread extends Thread {
        private BudgetManager budgetManager;
        private SavingsGoal goal;

        public SavingsSweeperThread(BudgetManager budgetManager, SavingsGoal goal) {
            this.budgetManager = budgetManager;
            this.goal = goal;
        }

        @Override
        public void run() {
            try {
                Thread.sleep(1000); // Wait for daily spends to settle
                double leftover = budgetManager.getRemainingBudget();
                System.out.printf("\n[SavingsSweeperThread] Attempting to sweep Rs.%.2f...\n", leftover);
                goal.sweepFunds(leftover);
            } catch (GoalLockedException e) {
                System.err.println("[SavingsSweeperThread] BLOCKED: " + e.getMessage());
                System.out.println("[SavingsSweeperThread] Unlocking goal and retrying sweep...");
                goal.setLocked(false);
                try {
                    goal.sweepFunds(budgetManager.getRemainingBudget());
                } catch (GoalLockedException ex) {
                    ex.printStackTrace();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== POCKET-MONEY TRACKER INITIALIZED ===\n");

        // 1. Initialize Budget (Rs.1000 monthly limit) and Savings Goal (Initially locked)
        BudgetManager manager = new BudgetManager(1000.0);
        SavingsGoal laptopGoal = new SavingsGoal("New Headphones", 5000.0, true);

        // 2. Sample Input Parsing & Multilevel Inheritance Polymorphism
        Expense singleSnack = Expense.parseInput("CANTEEN:80:UPI");
        RecurringSubscription gamingPass = new RecurringSubscription(SpendTag.GAMING, 150.0, "UPI", 3, 0.02);

        System.out.println("Single Expense: " + singleSnack);
        System.out.println("Subscription:   " + gamingPass + "\n");

        // 3. Multithreading Execution
        String[] upiFeed = {
            "CANTEEN:80:UPI",
            "TRAVEL:120:UPI",
            "BOOKS:350:UPI",
            "RECHARGE:299:UPI",
            "GAMING:500:UPI" // This will trigger BudgetExceededException!
        };

        UpiAutoSpendThread spendThread = new UpiAutoSpendThread(manager, upiFeed);
        SavingsSweeperThread sweepThread = new SavingsSweeperThread(manager, laptopGoal);

        spendThread.start();
        sweepThread.start();

        spendThread.join();
        sweepThread.join();

        // 4. Display 2D Array Matrix
        manager.displayWeeklySummary();

        // 5. Recursive Compound Savings Projection
        double projectedSavings = laptopGoal.estimateCompoundSavings(
            laptopGoal.getCurrentSaved(), 500.0, 0.01, 6
        );
        System.out.printf("\n[Recursion] Estimated Savings in 6 months (at Rs.500/mo + 1%% interest): Rs.%.2f\n", projectedSavings);
    }
}
