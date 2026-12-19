package com.wallet.ui;

import com.wallet.exception.GoalLockedException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GoalPanel extends JPanel {
    private final AppState state;
    private final JLabel nameLbl = Theme.label("", Theme.TITLE, Theme.TEXT);
    private final JLabel savedLbl = Theme.label("", Theme.BIG, Theme.PRIMARY);
    private final JLabel targetLbl = Theme.label("", Theme.BASE, Theme.MUTED);
    private final Theme.Bar bar = new Theme.Bar();
    private final JLabel lockLbl = Theme.label("", Theme.BOLD, Theme.MUTED);
    private final JTextField manualField = new JTextField(8);

    private final JTextField contribField = new JTextField("500", 7);
    private final JTextField rateField = new JTextField("1", 5);
    private final JSpinner monthsSpin = new JSpinner(new SpinnerNumberModel(6, 1, 600, 1));
    private final JLabel projLbl = Theme.label(" ", Theme.BIG, Theme.GOOD);

    public GoalPanel(AppState state) {
        this.state = state;
        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.add(buildGoalCard());
        col.add(Box.createVerticalStrut(14));
        col.add(buildProjectionCard());
        add(col, BorderLayout.NORTH);

        state.addListener(this::refresh);
        refresh();
    }

    private JPanel buildGoalCard() {
        JPanel c = Theme.card();
        c.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.gridx = 0; g.gridwidth = 4;

        g.gridy = 0; c.add(nameLbl, g);
        g.gridy = 1; c.add(savedLbl, g);
        g.gridy = 2; c.add(bar, g);
        g.gridy = 3; c.add(targetLbl, g);
        g.gridy = 4; c.add(lockLbl, g);

        g.gridwidth = 1; g.weightx = 0; g.gridy = 5;
        JButton toggle = Theme.button("Lock / Unlock", Theme.MUTED);
        toggle.addActionListener(e -> {
            state.goal.setLocked(!state.goal.isLocked());
            state.fireChanged();
        });
        g.gridx = 0; c.add(toggle, g);

        JButton sweep = Theme.button("Sweep leftover budget", Theme.PRIMARY);
        sweep.addActionListener(e -> sweep(state.budget.getRemainingBudget()));
        g.gridx = 1; c.add(sweep, g);

        g.gridx = 2; c.add(manualField, g);
        JButton manual = Theme.button("Add amount", Theme.GOOD);
        manual.addActionListener(e -> {
            try {
                double v = Double.parseDouble(manualField.getText().trim());
                if (v <= 0) throw new NumberFormatException();
                sweep(v);
                manualField.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid amount.", "Invalid input", JOptionPane.ERROR_MESSAGE);
            }
        });
        g.gridx = 3; c.add(manual, g);
        return c;
    }

    private void sweep(double amount) {
        if (amount <= 0) {
            JOptionPane.showMessageDialog(this, "Nothing to sweep right now.");
            return;
        }
        try {
            state.goal.sweepFunds(amount);
        } catch (GoalLockedException ex) {
            int ans = JOptionPane.showConfirmDialog(this, ex.getMessage() + "\n\nUnlock it and sweep now?",
                    "Goal locked", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ans == JOptionPane.YES_OPTION) {
                state.goal.setLocked(false);
                try { state.goal.sweepFunds(amount); } catch (GoalLockedException ignored) { }
            }
        }
        state.fireChanged();
    }

    private JPanel buildProjectionCard() {
        JPanel c = Theme.card();
        c.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;

        g.gridy = 0; g.gridx = 0; g.gridwidth = 5;
        c.add(Theme.label("Compound savings projection", Theme.TITLE, Theme.TEXT), g);
        g.gridwidth = 1; g.gridy = 1;
        g.gridx = 0; c.add(Theme.label("Monthly deposit (Rs.)", Theme.BASE, Theme.MUTED), g);
        g.gridx = 1; c.add(Theme.label("Monthly interest (%)", Theme.BASE, Theme.MUTED), g);
        g.gridx = 2; c.add(Theme.label("Months", Theme.BASE, Theme.MUTED), g);
        g.gridy = 2;
        g.gridx = 0; c.add(contribField, g);
        g.gridx = 1; c.add(rateField, g);
        g.gridx = 2; c.add(monthsSpin, g);
        JButton go = Theme.button("Estimate", Theme.PRIMARY);
        go.addActionListener(e -> project());
        g.gridx = 3; c.add(go, g);
        g.gridy = 3; g.gridx = 0; g.gridwidth = 5;
        c.add(projLbl, g);
        GridBagConstraints fill = new GridBagConstraints();
        fill.gridx = 10; fill.gridy = 0; fill.weightx = 1;
        c.add(Box.createGlue(), fill);
        return c;
    }

    private void project() {
        try {
            double contrib = Double.parseDouble(contribField.getText().trim());
            double rate = Double.parseDouble(rateField.getText().trim()) / 100.0;
            int months = (Integer) monthsSpin.getValue();
            double result = state.goal.estimateCompoundSavings(state.goal.getCurrentSaved(), contrib, rate, months);
            projLbl.setText(String.format("%s in %d months", Theme.rs(result), months));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numbers for deposit and interest.",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refresh() {
        double saved = state.goal.getCurrentSaved(), target = state.goal.getTargetAmount();
        nameLbl.setText("Goal: " + state.goal.getGoalName());
        savedLbl.setText(Theme.rs(saved));
        targetLbl.setText(String.format("of %s  (%.0f%%)", Theme.rs(target), target == 0 ? 0 : saved / target * 100));
        bar.set(target == 0 ? 0 : saved / target, saved >= target ? Theme.GOOD : Theme.PRIMARY);
        boolean locked = state.goal.isLocked();
        lockLbl.setText(locked ? "LOCKED – unlock before sweeping funds" : "UNLOCKED");
        lockLbl.setForeground(locked ? Theme.BAD : Theme.GOOD);
    }
}
