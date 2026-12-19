package com.wallet.ui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        super("Pocket-Money Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        AppState state = new AppState();

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        header.add(Theme.label("Pocket-Money Tracker", Theme.TITLE, Color.WHITE), BorderLayout.WEST);
        header.add(Theme.label("Team 10", Theme.BASE, new Color(0xE0E7FF)), BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);
        tabs.addTab("Dashboard", new DashboardPanel(state));
        tabs.addTab("Weekly Matrix", new MatrixPanel(state));
        tabs.addTab("Savings Goal", new GoalPanel(state));
        tabs.addTab("Subscriptions", new SubscriptionPanel(state));

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(860, 640);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
    }
}
