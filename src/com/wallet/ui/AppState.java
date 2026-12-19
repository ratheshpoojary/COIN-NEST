package com.wallet.ui;

import com.wallet.budget.BudgetManager;
import com.wallet.expense.Expense;
import com.wallet.expense.RecurringSubscription;
import com.wallet.goals.SavingsGoal;

import java.util.ArrayList;
import java.util.List;

/** Shared model for all UI panels. Wraps the backend objects and notifies panels on change. */
public class AppState {
    public final BudgetManager budget = new BudgetManager(1000.0);
    public final SavingsGoal goal = new SavingsGoal("New Headphones", 5000.0, true);
    public final List<Expense> transactions = new ArrayList<>();
    public final List<RecurringSubscription> subscriptions = new ArrayList<>();

    private final List<Runnable> listeners = new ArrayList<>();

    public void addListener(Runnable r) {
        listeners.add(r);
    }

    public void fireChanged() {
        for (Runnable r : listeners) r.run();
    }
}
