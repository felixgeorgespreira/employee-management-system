package com.companyz.ems.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/** Flat drop-down: thin grey box (green when focused) and a small black chevron. */
public class FlatComboBoxUI extends BasicComboBoxUI {

    public static ComponentUI createUI(JComponent c) {
        return new FlatComboBoxUI();
    }

    @Override
    public void installUI(JComponent c) {
        super.installUI(c);
        comboBox.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        comboBox.setBackground(Theme.PAPER);
        comboBox.setForeground(Theme.INK);
        comboBox.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                comboBox.repaint();
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                comboBox.repaint();
            }
        });
    }

    @Override
    protected JButton createArrowButton() {
        JButton b = new JButton() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(comboBox.isEnabled() ? Theme.INK : Theme.LINE);
                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                g2.setStroke(new java.awt.BasicStroke(1.6f));
                g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                g2.dispose();
            }
        };
        b.setBorder(BorderFactory.createEmptyBorder());
        b.setContentAreaFilled(false);
        b.setFocusable(false);
        b.setPreferredSize(new java.awt.Dimension(30, 10));
        return b;
    }

    @Override
    public void paint(Graphics g, JComponent c) {
        int w = c.getWidth();
        int h = c.getHeight();
        g.setColor(comboBox.isEnabled() ? Theme.PAPER : Theme.ROW_ALT);
        g.fillRect(0, 0, w, h);
        super.paint(g, c);
        boolean focused = comboBox.isEnabled() && (comboBox.hasFocus()
                || (comboBox.getEditor() != null && comboBox.getEditor().getEditorComponent().hasFocus()));
        g.setColor(focused ? Theme.GREEN : Theme.LINE);
        g.drawRect(0, 0, w - 1, h - 1);
        if (focused) {
            g.drawRect(1, 1, w - 3, h - 3);
        }
    }

    @Override
    public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
        g.setColor(comboBox.isEnabled() ? Theme.PAPER : Theme.ROW_ALT);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
        Rectangle padded = new Rectangle(bounds.x + 6, bounds.y, bounds.width - 6, bounds.height);
        super.paintCurrentValue(g, padded, false);
    }

    @Override
    protected java.awt.Insets getInsets() {
        return new java.awt.Insets(5, 3, 5, 0);
    }
}
