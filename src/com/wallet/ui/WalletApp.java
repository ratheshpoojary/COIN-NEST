package com.wallet.ui;

import javax.swing.*;

/** Entry point for the GUI. Run this instead of MainApp. */
public class WalletApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }
            new MainFrame().setVisible(true);
        });
    }
}
