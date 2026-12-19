package com.wallet.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Colours, fonts and small widget helpers so every panel looks consistent. */
public final class Theme {
    private Theme() {}

    public static final Color BG = new Color(0xF4F6FA);
    public static final Color CARD = Color.WHITE;
    public static final Color PRIMARY = new Color(0x4F46E5);
    public static final Color GOOD = new Color(0x16A34A);
    public static final Color WARN = new Color(0xF59E0B);
    public static final Color BAD = new Color(0xDC2626);
    public static final Color TEXT = new Color(0x111827);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xE5E7EB);

    public static final Font BASE = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font BOLD = BASE.deriveFont(Font.BOLD);
    public static final Font TITLE = BASE.deriveFont(Font.BOLD, 18f);
    public static final Font BIG = BASE.deriveFont(Font.BOLD, 24f);

    public static String rs(double v) {
        return String.format("Rs.%,.2f", v);
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    public static JLabel label(String text, Font f, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(f);
        l.setForeground(c);
        return l;
    }

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** A stat card: small caption on top, big number below. Returns the card; value label via getComponent(1). */
    public static JPanel statCard(String caption, JLabel value) {
        JPanel c = card();
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.add(label(caption, BASE, MUTED));
        c.add(Box.createVerticalStrut(4));
        value.setFont(BIG);
        c.add(value);
        return c;
    }

    /** Rounded progress bar with a custom colour. */
    public static class Bar extends JComponent {
        private double fraction;
        private Color color = PRIMARY;

        public Bar() {
            setPreferredSize(new Dimension(100, 16));
            setMinimumSize(new Dimension(50, 16));
        }

        public void set(double fraction, Color color) {
            this.fraction = Math.max(0, Math.min(1, fraction));
            this.color = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(new Color(0xE5E7EB));
            g2.fillRoundRect(0, 0, w, h, h, h);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, Math.max(h, (int) (w * fraction)), h, h, h);
            g2.dispose();
        }
    }
}
