package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.exception.ValidationException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

/** Small helpers shared by all screens, all drawn in the application {@link Theme}. */
public final class UiHelper {
    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(Locale.US);
    private static final String TITLE = "Employee Management System";

    private UiHelper() { }

    // ------------------------------------------------------------ formatting

    public static String money(BigDecimal value) {
        return value == null ? "" : MONEY.format(value);
    }

    public static String date(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    public static String text(String value) {
        return value == null ? "" : value;
    }

    // --------------------------------------------------------------- dialogs

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, TITLE, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Shows an application error; validation errors are listed one per line. */
    public static void showError(Component parent, Exception error) {
        String message;
        if (error instanceof ValidationException) {
            message = "Please fix the following:\n  • "
                    + String.join("\n  • ", ((ValidationException) error).getErrors());
        } else if (error instanceof EmsException) {
            message = error.getMessage();
        } else {
            message = "Unexpected error: " + error;
        }
        JOptionPane.showMessageDialog(parent, message, TITLE, JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // --------------------------------------------------------------- buttons

    public static JButton primary(String text) {
        return new FlatButton(text, FlatButton.Kind.PRIMARY);
    }

    public static JButton secondary(String text) {
        return new FlatButton(text, FlatButton.Kind.SECONDARY);
    }

    public static JButton danger(String text) {
        return new FlatButton(text, FlatButton.Kind.DANGER);
    }

    // ---------------------------------------------------------------- labels

    /** Page title with a thick black rule underneath, and an optional grey subtitle. */
    public static JComponent heading(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        JLabel t = new JLabel(title);
        t.setFont(Theme.TITLE);
        t.setForeground(Theme.INK);
        panel.add(t, BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(Theme.BODY);
            s.setForeground(Theme.MUTED);
            panel.add(s, BorderLayout.CENTER);
        }
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(0, 0, 14, 0),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.INK),
                        BorderFactory.createEmptyBorder(0, 0, 10, 0))));
        return panel;
    }

    public static JComponent heading(String title) {
        return heading(title, null);
    }

    /** Small uppercase monospace label, green like the field labels in the design documents. */
    public static JLabel label(String text) {
        String clean = text.endsWith(":") ? text.substring(0, text.length() - 1) : text;
        JLabel l = new JLabel(clean.toUpperCase());
        l.setFont(Theme.MONO_LABEL);
        l.setForeground(Theme.GREEN);
        return l;
    }

    /** Monospace grey line used for result counts and messages under a table. */
    public static JLabel status() {
        JLabel l = new JLabel(" ");
        l.setFont(Theme.MONO_SMALL);
        l.setForeground(Theme.MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(8, 2, 0, 0));
        return l;
    }

    /** A left-aligned row of controls (labels, fields, buttons). */
    public static JPanel toolbar(Component... parts) {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        for (Component c : parts) {
            bar.add(c);
        }
        return bar;
    }

    /** A right-aligned row of buttons. */
    public static JPanel buttonRow(Component... buttons) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        row.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        for (Component b : buttons) {
            row.add(b);
        }
        return row;
    }

    /** Runs the action the first time the component appears on screen (e.g. when its page is opened). */
    public static void onFirstShow(JComponent c, Runnable action) {
        c.addAncestorListener(new javax.swing.event.AncestorListener() {
            private boolean done;

            @Override
            public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                if (!done && c.isShowing()) {
                    done = true;
                    javax.swing.SwingUtilities.invokeLater(action);
                }
            }

            @Override
            public void ancestorRemoved(javax.swing.event.AncestorEvent e) { }

            @Override
            public void ancestorMoved(javax.swing.event.AncestorEvent e) { }
        });
    }

    // ---------------------------------------------------------------- tables

    /** A table model whose cells cannot be edited. */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Table with a black header row, striped rows and a light green selection. */
    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(Theme.LINE);
        table.setFont(Theme.BODY);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.setDefaultRenderer(Object.class, new CellRenderer());
        return table;
    }

    public static JScrollPane scroll(JComponent c) {
        JScrollPane pane = new JScrollPane(c);
        pane.setBorder(BorderFactory.createLineBorder(Theme.INK));
        pane.getViewport().setBackground(Theme.PAPER);
        return pane;
    }

    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus,
                                                       int row, int col) {
            super.getTableCellRendererComponent(t, value, false, false, row, col);
            setText(value == null ? "" : value.toString().toUpperCase());
            setFont(Theme.MONO_LABEL);
            setForeground(Color.WHITE);
            setBackground(Theme.INK);
            setOpaque(true);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 10));
            return this;
        }
    }

    /** Striped rows with padding; group rows (only first column filled) are shaded green. */
    static class CellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean focus,
                                                       int row, int col) {
            super.getTableCellRendererComponent(t, value, sel, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(Theme.BODY);
            setForeground(Theme.INK);
            if (sel) {
                setBackground(Theme.GREEN_TINT);
            } else if (isGroupRow(t, row)) {
                setBackground(Theme.GREEN_TINT);
                setFont(Theme.BODY_BOLD);
            } else {
                setBackground(row % 2 == 0 ? Theme.PAPER : Theme.ROW_ALT);
            }
            return this;
        }

        private static boolean isGroupRow(JTable t, int row) {
            if (t.getColumnCount() < 2) {
                return false;
            }
            Object first = t.getValueAt(row, 0);
            Object second = t.getValueAt(row, 1);
            return first != null && !first.toString().isEmpty() && "".equals(second);
        }
    }

    // ----------------------------------------------------------------- forms

    /** Builds a two-column "LABEL  field" form with GridBagLayout. */
    public static class Form {
        private final JPanel panel = new JPanel(new GridBagLayout());
        private int row;

        public Form add(String label, JComponent field) {
            GridBagConstraints l = new GridBagConstraints();
            l.gridx = 0;
            l.gridy = row;
            l.anchor = GridBagConstraints.LINE_START;
            l.insets = new Insets(5, 0, 5, 14);
            panel.add(UiHelper.label(label), l);

            GridBagConstraints f = new GridBagConstraints();
            f.gridx = 1;
            f.gridy = row;
            f.fill = GridBagConstraints.HORIZONTAL;
            f.weightx = 1;
            f.insets = new Insets(5, 0, 5, 0);
            panel.add(field, f);
            row++;
            return this;
        }

        /** A black bar with a white monospace title, like the table headers. */
        public Form section(String title) {
            JLabel bar = new JLabel(title.toUpperCase());
            bar.setOpaque(true);
            bar.setBackground(Theme.INK);
            bar.setForeground(Color.WHITE);
            bar.setFont(Theme.MONO_LABEL);
            bar.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row++;
            c.gridwidth = 2;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.insets = new Insets(row == 1 ? 0 : 16, 0, 6, 0);
            panel.add(bar, c);
            return this;
        }

        public JPanel build() {
            GridBagConstraints filler = new GridBagConstraints();
            filler.gridy = row;
            filler.weighty = 1;
            panel.add(new JLabel(), filler);
            return panel;
        }
    }
}
