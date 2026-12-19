package com.wallet.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Shows the backend's 4 x 7 spend matrix as a heat-map style table. */
public class MatrixPanel extends JPanel {
    private final AppState state;
    private final DefaultTableModel model;
    private double max = 1;

    public MatrixPanel(AppState state) {
        this.state = state;
        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.BG);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        String[] cols = new String[9];
        cols[0] = "";
        System.arraycopy(DashboardPanel.DAYS, 0, cols, 1, 7);
        cols[8] = "Weekly total";
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.setRowHeight(44);
        table.setFont(Theme.BASE);
        table.getTableHeader().setFont(Theme.BOLD);
        table.setShowGrid(true);
        table.setGridColor(Theme.BORDER);
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                setFont(col == 0 || col == 8 ? Theme.BOLD : Theme.BASE);
                setBackground(Color.WHITE);
                setForeground(Theme.TEXT);
                if (col >= 1 && col <= 7 && v instanceof Double) {
                    double d = (Double) v;
                    if (d > 0) {
                        float a = (float) Math.min(1, 0.15 + 0.85 * d / max);
                        setBackground(new Color(1f - a * (1f - 0x4F / 255f), 1f - a * (1f - 0x46 / 255f), 1f - a * (1f - 0xE5 / 255f)));
                        if (a > 0.55f) setForeground(Color.WHITE);
                    }
                    setText(d == 0 ? "–" : String.format("%.0f", d));
                } else if (col == 8 && v instanceof Double) {
                    setText(Theme.rs((Double) v));
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, r);

        add(Theme.label("Monthly Spend Matrix (Week × Day)", Theme.TITLE, Theme.TEXT), BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(sp, BorderLayout.CENTER);
        add(Theme.label("Darker cells = more spent that day. Add expenses from the Dashboard and choose the week and day.",
                Theme.BASE, Theme.MUTED), BorderLayout.SOUTH);

        state.addListener(this::refresh);
        refresh();
    }

    private void refresh() {
        double[][] m = state.budget.getSpendMatrix();
        max = 1;
        for (double[] row : m) for (double v : row) max = Math.max(max, v);
        model.setRowCount(0);
        for (int w = 0; w < m.length; w++) {
            Object[] row = new Object[9];
            row[0] = "Week " + (w + 1);
            double sum = 0;
            for (int d = 0; d < 7; d++) { row[d + 1] = m[w][d]; sum += m[w][d]; }
            row[8] = sum;
            model.addRow(row);
        }
    }
}
