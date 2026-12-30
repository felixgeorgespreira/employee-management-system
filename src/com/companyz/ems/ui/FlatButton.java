package com.companyz.ems.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Square, flat button: solid green (primary), outlined (secondary) or solid red (danger). */
public class FlatButton extends JButton {
    private static final long serialVersionUID = 1L;

    public enum Kind { PRIMARY, SECONDARY, DANGER }

    private final Kind kind;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.MONO_BUTTON);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setForeground(kind == Kind.SECONDARY ? Theme.INK : Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean hot = getModel().isRollover() || getModel().isPressed();
        Color fill;
        switch (kind) {
            case PRIMARY:
                fill = hot ? Theme.GREEN_DARK : Theme.GREEN;
                break;
            case DANGER:
                fill = hot ? Theme.RED_DARK : Theme.RED;
                break;
            default:
                fill = hot ? Theme.CANVAS : Theme.PAPER;
                break;
        }
        if (!isEnabled()) {
            fill = Theme.LINE;
        }
        g2.setColor(fill);
        g2.fillRect(0, 0, getWidth(), getHeight());
        if (kind == Kind.SECONDARY) {
            g2.setColor(Theme.INK);
            g2.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
