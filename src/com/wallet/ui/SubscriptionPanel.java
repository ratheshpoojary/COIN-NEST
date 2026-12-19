package com.wallet.ui;

import com.wallet.exception.BudgetExceededException;
import com.wallet.expense.RecurringSubscription;
import com.wallet.expense.SpendTag;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SubscriptionPanel extends JPanel {
    private final AppState state;
    private final JComboBox<SpendTag> tagBox = new JComboBox<>(SpendTag.values());
    private final JTextField amountField = new JTextField(7);
    private final JComboBox<String> modeBox = new JComboBox<>(new String[]{"UPI", "CARD", "CASH"});
    private final JSpinner monthsSpin = new JSpinner(new SpinnerNumberModel(3, 1, 60, 1));
    private final JTextField feeField = new JTextField("2", 4);
    private final JCheckBox chargeBox = new JCheckBox("Charge first month to this month's budget");
    private final JLabel totalLbl = Theme.label(" ", Theme.BOLD, Theme.BAD);
    private final DefaultTableModel model =
            new DefaultTableModel(new String[]{"Category", "Per month", "Months", "Fee", "Mode", "Total impact"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

    public SubscriptionPanel(AppState state) {
        this.state = state;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel form = Theme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = 0; g.gridx = 0; g.gridwidth = 6;
        form.add(Theme.label("Add recurring subscription", Theme.TITLE, Theme.TEXT), g);
        g.gridwidth = 1; g.gridy = 1;
        String[] heads = {"Category", "Amount / month", "Mode", "Months", "Platform fee (%)"};
        for (int i = 0; i < heads.length; i++) { g.gridx = i; form.add(Theme.label(heads[i], Theme.BASE, Theme.MUTED), g); }
        g.gridy = 2;
        g.gridx = 0; form.add(tagBox, g);
        g.gridx = 1; form.add(amountField, g);
        g.gridx = 2; form.add(modeBox, g);
        g.gridx = 3; form.add(monthsSpin, g);
        g.gridx = 4; form.add(feeField, g);
        JButton add = Theme.button("Add", Theme.PRIMARY);
        add.addActionListener(e -> add());
        g.gridx = 5; form.add(add, g);
        chargeBox.setOpaque(false);
        g.gridy = 3; g.gridx = 0; g.gridwidth = 6; form.add(chargeBox, g);
        GridBagConstraints fill = new GridBagConstraints();
        fill.gridx = 10; fill.gridy = 0; fill.weightx = 1;
        form.add(Box.createGlue(), fill);
        add(form, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(Theme.BASE);
        table.getTableHeader().setFont(Theme.BOLD);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(sp, BorderLayout.CENTER);
        add(totalLbl, BorderLayout.SOUTH);

        state.addListener(this::refresh);
        refresh();
    }

    private void add() {
        double amt, fee;
        try {
            amt = Double.parseDouble(amountField.getText().trim());
            fee = Double.parseDouble(feeField.getText().trim()) / 100.0;
            if (amt <= 0 || fee < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid amount and fee.", "Invalid input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        RecurringSubscription sub = new RecurringSubscription((SpendTag) tagBox.getSelectedItem(), amt,
                (String) modeBox.getSelectedItem(), (Integer) monthsSpin.getValue(), fee);
        if (chargeBox.isSelected()) {
            try {
                state.budget.recordExpense(0, 0, amt * (1 + fee));
            } catch (BudgetExceededException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Budget exceeded", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        state.subscriptions.add(sub);
        amountField.setText("");
        state.fireChanged();
    }

    private void refresh() {
        model.setRowCount(0);
        double total = 0;
        for (RecurringSubscription s : state.subscriptions) {
            model.addRow(new Object[]{"SUBSCRIPTION", Theme.rs(s.getAmount()), s.getBillingMonths(),
                    String.format("%.1f%%", s.getPlatformFeeRate() * 100), s.getPaymentMode(),
                    String.format("%.2f", s.impactOnBalance())});
            total += s.impactOnBalance();
        }
        totalLbl.setText(state.subscriptions.isEmpty() ? " " : "Total subscription impact: " + String.format("%.2f", total));
    }
}
