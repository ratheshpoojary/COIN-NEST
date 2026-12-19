package com.wallet.ui;

import com.wallet.exception.BudgetExceededException;
import com.wallet.expense.Expense;
import com.wallet.expense.SpendTag;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends JPanel {
    static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};

    private final AppState state;
    private final JLabel limitVal = new JLabel(), spentVal = new JLabel(), remainVal = new JLabel();
    private final Theme.Bar bar = new Theme.Bar();
    private final JLabel statusLbl = Theme.label(" ", Theme.BASE, Theme.MUTED);

    private final JComboBox<SpendTag> tagBox = new JComboBox<>(SpendTag.values());
    private final JTextField amountField = new JTextField(7);
    private final JComboBox<String> modeBox = new JComboBox<>(new String[]{"UPI", "CASH", "CARD"});
    private final JComboBox<String> weekBox = new JComboBox<>(new String[]{"Week 1", "Week 2", "Week 3", "Week 4"});
    private final JComboBox<String> dayBox = new JComboBox<>(DAYS);
    private final JTextField quickField = new JTextField("CANTEEN:80:UPI", 14);
    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[]{"#", "Type", "Category", "Amount", "Mode", "Balance Impact"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
    private final JButton simBtn = Theme.button("Simulate UPI feed", Theme.PRIMARY);

    public DashboardPanel(AppState state) {
        this.state = state;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(buildTop(), BorderLayout.NORTH);
        add(buildForm(), BorderLayout.CENTER);
        state.addListener(this::refresh);
        refresh();
    }

    private JComponent buildTop() {
        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setOpaque(false);
        stats.add(Theme.statCard("Monthly limit", limitVal));
        stats.add(Theme.statCard("Spent so far", spentVal));
        stats.add(Theme.statCard("Remaining", remainVal));
        wrap.add(stats, BorderLayout.NORTH);

        JPanel barCard = Theme.card();
        barCard.setLayout(new BorderLayout(0, 6));
        barCard.add(bar, BorderLayout.CENTER);
        barCard.add(statusLbl, BorderLayout.SOUTH);
        wrap.add(barCard, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent buildForm() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setOpaque(false);

        JPanel form = Theme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridy = 0;
        g.gridx = 0; form.add(Theme.label("Add expense", Theme.TITLE, Theme.TEXT), g);

        g.gridy = 1;
        g.gridx = 0; form.add(Theme.label("Category", Theme.BASE, Theme.MUTED), g);
        g.gridx = 1; form.add(Theme.label("Amount (Rs.)", Theme.BASE, Theme.MUTED), g);
        g.gridx = 2; form.add(Theme.label("Mode", Theme.BASE, Theme.MUTED), g);
        g.gridx = 3; form.add(Theme.label("Week", Theme.BASE, Theme.MUTED), g);
        g.gridx = 4; form.add(Theme.label("Day", Theme.BASE, Theme.MUTED), g);

        g.gridy = 2;
        g.gridx = 0; form.add(tagBox, g);
        g.gridx = 1; form.add(amountField, g);
        g.gridx = 2; form.add(modeBox, g);
        g.gridx = 3; form.add(weekBox, g);
        g.gridx = 4; form.add(dayBox, g);
        JButton add = Theme.button("Add", Theme.PRIMARY);
        add.addActionListener(e -> addFromForm());
        amountField.addActionListener(e -> addFromForm());
        g.gridx = 5; form.add(add, g);

        g.gridy = 3; g.gridx = 0; g.gridwidth = 2;
        form.add(Theme.label("…or quick input (TAG:AMOUNT:MODE)", Theme.BASE, Theme.MUTED), g);
        g.gridy = 4; g.gridwidth = 2; g.gridx = 0; form.add(quickField, g);
        JButton quick = Theme.button("Add quick", Theme.GOOD);
        quick.addActionListener(e -> addQuick());
        quickField.addActionListener(e -> addQuick());
        g.gridwidth = 1; g.gridx = 2; form.add(quick, g);
        simBtn.addActionListener(e -> simulateFeed());
        g.gridx = 4; g.gridwidth = 2; form.add(simBtn, g);

        GridBagConstraints fill = new GridBagConstraints();
        fill.gridx = 10; fill.gridy = 0; fill.weightx = 1;
        form.add(Box.createGlue(), fill);
        root.add(form, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(Theme.BASE);
        table.getTableHeader().setFont(Theme.BOLD);
        table.setShowVerticalLines(false);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        root.add(sp, BorderLayout.CENTER);
        return root;
    }

    private void addFromForm() {
        double amt;
        try {
            amt = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            error("Please enter a valid amount.");
            return;
        }
        if (amt <= 0) { error("Amount must be greater than zero."); return; }
        Expense exp = new Expense((SpendTag) tagBox.getSelectedItem(), amt, (String) modeBox.getSelectedItem());
        record(exp, weekBox.getSelectedIndex(), dayBox.getSelectedIndex());
        amountField.setText("");
    }

    private void addQuick() {
        try {
            Expense exp = Expense.parseInput(quickField.getText());
            record(exp, weekBox.getSelectedIndex(), dayBox.getSelectedIndex());
        } catch (IllegalArgumentException ex) {
            error("Couldn't parse that. Use TAG:AMOUNT:MODE, e.g. CANTEEN:80:UPI\n(Tags: CANTEEN, TRAVEL, RECHARGE, GAMING, BOOKS)");
        }
    }

    /** Records into the budget; shows an alert if the limit would be exceeded. */
    private boolean record(Expense exp, int week, int day) {
        try {
            state.budget.recordExpense(week, day, exp.getAmount());
            state.transactions.add(exp);
            state.fireChanged();
            return true;
        } catch (BudgetExceededException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Budget exceeded", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    /** Mirrors the backend's UpiAutoSpendThread, but updates the UI safely from the Swing thread. */
    private void simulateFeed() {
        simBtn.setEnabled(false);
        String[] feed = {"CANTEEN:80:UPI", "TRAVEL:120:UPI", "BOOKS:350:UPI", "RECHARGE:299:UPI", "GAMING:500:UPI"};
        Thread t = new Thread(() -> {
            for (int i = 0; i < feed.length; i++) {
                final int idx = i;
                try {
                    Expense exp = Expense.parseInput(feed[i]);
                    state.budget.recordExpense(0, i % 7, exp.getAmount());
                    SwingUtilities.invokeLater(() -> { state.transactions.add(exp); state.fireChanged(); });
                    Thread.sleep(300);
                } catch (BudgetExceededException ex) {
                    SwingUtilities.invokeLater(() -> {
                        statusLbl.setText("ALERT (feed item " + (idx + 1) + "): " + ex.getMessage());
                        statusLbl.setForeground(Theme.BAD);
                    });
                } catch (Exception ex) {
                    // ignore malformed feed items
                }
            }
            SwingUtilities.invokeLater(() -> simBtn.setEnabled(true));
        }, "UpiAutoSpendThread");
        t.start();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Invalid input", JOptionPane.ERROR_MESSAGE);
    }

    private void refresh() {
        double limit = state.budget.getMonthlyLimit();
        double spent = state.budget.getTotalSpent();
        double left = state.budget.getRemainingBudget();
        double frac = limit == 0 ? 0 : spent / limit;

        limitVal.setText(Theme.rs(limit));
        spentVal.setText(Theme.rs(spent));
        remainVal.setText(Theme.rs(left));
        Color c = frac >= 0.9 ? Theme.BAD : frac >= 0.7 ? Theme.WARN : Theme.GOOD;
        remainVal.setForeground(c);
        bar.set(frac, c);
        statusLbl.setText(String.format("%.0f%% of monthly budget used", frac * 100));
        statusLbl.setForeground(Theme.MUTED);

        tableModel.setRowCount(0);
        int n = 1;
        for (Expense e : state.transactions) {
            tableModel.addRow(new Object[]{n++, "Expense", e.getTag(),
                    Theme.rs(e.getAmount()), e.getPaymentMode(), String.format("%.2f", e.impactOnBalance())});
        }
    }
}
