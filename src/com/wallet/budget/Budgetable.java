package com.wallet.budget;

import com.wallet.exception.BudgetExceededException;

public interface Budgetable {
    void recordExpense(int week, int day, double amount) throws BudgetExceededException;
    double getRemainingBudget();
    boolean isWithinBudget();
}
