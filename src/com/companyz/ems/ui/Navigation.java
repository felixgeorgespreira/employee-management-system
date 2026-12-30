package com.companyz.ems.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Black sidebar of pages on the left; the selected page is shown on the right. */
public class Navigation {
    private final JPanel sidebar = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final List<Item> items = new ArrayList<>();

    public Navigation() {
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Theme.INK);
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 0, 16, 0));
        sidebar.setPreferredSize(new Dimension(220, 10));
        cards.setBackground(Theme.PAPER);
    }

    public Navigation section(String title) {
        JLabel label = new JLabel(title.toUpperCase());
        label.setFont(Theme.MONO_LABEL);
        label.setForeground(new Color(0x5FAF85));
        label.setBorder(BorderFactory.createEmptyBorder(items.isEmpty() ? 4 : 18, 20, 6, 20));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(label);
        return this;
    }

    public Navigation page(String title, JComponent page) {
        String key = "page" + items.size();
        JPanel padded = new JPanel(new BorderLayout());
        padded.setBorder(BorderFactory.createEmptyBorder(24, 28, 20, 28));
        padded.add(page, BorderLayout.CENTER);
        cards.add(padded, key);
        Item item = new Item(title, key);
        items.add(item);
        sidebar.add(item);
        if (items.size() == 1) {
            select(item);
        }
        return this;
    }

    public JComponent sidebar() {
        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    public JComponent cards() {
        return cards;
    }

    private void select(Item chosen) {
        for (Item i : items) {
            i.setActive(i == chosen);
        }
        cardLayout.show(cards, chosen.key);
    }

    private final class Item extends JLabel {
        private static final long serialVersionUID = 1L;
        private final String key;
        private boolean active;
        private boolean hover;

        Item(String title, String key) {
            super(title);
            this.key = key;
            setFont(Theme.BODY);
            setForeground(Theme.SIDEBAR_TEXT);
            setBorder(BorderFactory.createEmptyBorder(9, 24, 9, 16));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    select(Item.this);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : Theme.SIDEBAR_TEXT);
            setFont(active ? Theme.BODY_BOLD : Theme.BODY);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hover) {
                g.setColor(Theme.SIDEBAR_HOVER);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            if (active) {
                g.setColor(Theme.GREEN);
                g.fillRect(0, 0, 4, getHeight());
            }
            super.paintComponent(g);
        }
    }
}
