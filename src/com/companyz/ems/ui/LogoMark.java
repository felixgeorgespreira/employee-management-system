package com.companyz.ems.ui;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

/** The three-square mark from the team's documents: green, black and outlined. */
public class LogoMark extends JComponent {
    private static final long serialVersionUID = 1L;

    private final int size;
    private final Color outline;

    public LogoMark(int size, Color outline) {
        this.size = size;
        this.outline = outline;
        Dimension d = new Dimension(size * 3 + size / 2 * 2, size);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int gap = size / 2;
        g.setColor(Theme.GREEN);
        g.fillRect(0, 0, size, size);
        g.setColor(outline == Theme.INK ? Theme.INK : Color.WHITE);
        g.fillRect(size + gap, 0, size, size);
        g.setColor(outline);
        g.drawRect(2 * (size + gap), 0, size - 1, size - 1);
    }
}
