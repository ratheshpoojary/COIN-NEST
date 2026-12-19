# Pocket-Money Tracker (Team 10) - VS Code Setup

## How to Open and Run in VS Code

1. Extract this `PocketMoneyTracker` folder.
2. Open **VS Code**.
3. Go to **File > Open Folder...** and select the extracted `PocketMoneyTracker` folder.
4. Make sure you have the **Extension Pack for Java** by Microsoft installed in VS Code.
5. Open `src/com/wallet/MainApp.java` and click the **Run** button above `public static void main(String[] args)`.

## Running the GUI (Front End)

Open `src/com/wallet/ui/WalletApp.java` and click **Run** above `main`.
(`MainApp.java` is still the original console demo.)

Screens:
- **Dashboard** - limit / spent / remaining, budget bar, add expense (form or `TAG:AMOUNT:MODE`), UPI feed simulation (runs a background thread)
- **Weekly Matrix** - the 4x7 `BudgetManager` array as a heat-map
- **Savings Goal** - lock/unlock, sweep leftover budget, recursive compound-savings estimate
- **Subscriptions** - `RecurringSubscription` with overridden `impactOnBalance()`

Backend changes: only read-only getters were added (BudgetManager, SavingsGoal, Expense, RecurringSubscription). No logic was changed.
