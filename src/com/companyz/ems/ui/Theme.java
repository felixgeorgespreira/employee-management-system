package com.companyz.ems.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Colors, fonts and Swing defaults for the whole application: white pages, black headers,
 * forest-green accents and monospace labels (matching the team's design documents).
 * Uses only the standard Swing library.
 */
public final class Theme {
    public static final Color INK = new Color(0x161616);
    public static final Color PAPER = Color.WHITE;
    public static final Color CANVAS = new Color(0xF4F4F1);
    public static final Color ROW_ALT = new Color(0xF8F8F6);
    public static final Color LINE = new Color(0xD5D5D0);
    public static final Color MUTED = new Color(0x6A6A66);
    public static final Color GREEN = new Color(0x1E6B45);
    public static final Color GREEN_DARK = new Color(0x15543A);
    public static final Color GREEN_TINT = new Color(0xE5F1E9);
    public static final Color RED = new Color(0xB3261E);
    public static final Color RED_DARK = new Color(0x8E1D17);
    public static final Color SIDEBAR_TEXT = new Color(0xB8B8B3);
    public static final Color SIDEBAR_HOVER = new Color(0x242424);

    private static final String SANS = pick("Inter", "Helvetica Neue", "Segoe UI", "Arial", Font.SANS_SERIF);
    private static final String MONO = pick("JetBrains Mono", "Menlo", "Consolas", "Courier New", Font.MONOSPACED);

    public static final Font BODY = new Font(SANS, Font.PLAIN, 13);
    public static final Font BODY_BOLD = new Font(SANS, Font.BOLD, 13);
    public static final Font TITLE = new Font(SANS, Font.BOLD, 24);
    public static final Font DISPLAY = new Font(SANS, Font.BOLD, 28);
    public static final Font SUBTITLE = new Font(SANS, Font.PLAIN, 15);
    public static final Font MONO_SMALL = new Font(MONO, Font.PLAIN, 11);
    public static final Font MONO_LABEL = new Font(MONO, Font.BOLD, 11);
    public static final Font MONO_BODY = new Font(MONO, Font.PLAIN, 13);
    public static final Font MONO_BUTTON = new Font(MONO, Font.BOLD, 12);

    private Theme() { }

    private static String pick(String... families) {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : families) {
            if (installed.contains(f)) {
                return f;
            }
        }
        return families[families.length - 1];
    }

    /** Installs the cross-platform (Metal) look and feel and restyles it. Call before creating any window. */
    public static void apply() {
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ignored) {
            // fall back to whatever is installed
        }

        // same font everywhere
        FontUIResource body = new FontUIResource(BODY);
        for (Object key : UIManager.getLookAndFeelDefaults().keySet()) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, body);
            }
        }

        ColorUIResource paper = new ColorUIResource(PAPER);
        ColorUIResource ink = new ColorUIResource(INK);
        for (String k : new String[] {"Panel", "OptionPane", "Viewport", "ScrollPane", "RadioButton",
                "CheckBox", "Label", "Table", "List", "ComboBox", "TextField", "PasswordField",
                "TextArea", "FormattedTextField", "SplitPane", "Button"}) {
            UIManager.put(k + ".background", paper);
            UIManager.put(k + ".foreground", ink);
        }

        // flat (no gradients) Metal buttons, radio buttons and scroll bars
        List<Object> flat = Arrays.asList(0.3f, 0f, PAPER, PAPER, PAPER);
        UIManager.put("Button.gradient", flat);
        UIManager.put("RadioButton.gradient", flat);
        UIManager.put("CheckBox.gradient", flat);
        UIManager.put("ScrollBar.gradient", Arrays.asList(0.3f, 0f, CANVAS, CANVAS, CANVAS));
        UIManager.put("Button.select", new ColorUIResource(CANVAS));
        UIManager.put("Button.focus", new ColorUIResource(PAPER));
        UIManager.put("Button.border", new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK), BorderFactory.createEmptyBorder(6, 16, 6, 16))));
        UIManager.put("Button.font", new FontUIResource(MONO_BUTTON));
        UIManager.put("RadioButton.focus", new ColorUIResource(PAPER));

        // text inputs: thin grey box that turns green when focused
        Border input = new BorderUIResource(new FocusBorder());
        for (String k : new String[] {"TextField", "PasswordField", "FormattedTextField"}) {
            UIManager.put(k + ".border", input);
            UIManager.put(k + ".inactiveBackground", new ColorUIResource(ROW_ALT));
            UIManager.put(k + ".selectionBackground", new ColorUIResource(GREEN_TINT));
            UIManager.put(k + ".caretForeground", ink);
        }
        UIManager.put("TextArea.selectionBackground", new ColorUIResource(GREEN_TINT));

        UIManager.put("ComboBoxUI", FlatComboBoxUI.class.getName());
        UIManager.put("ScrollBarUI", FlatScrollBarUI.class.getName());
        UIManager.put("TextField.inactiveForeground", ink);
        UIManager.put("ComboBox.buttonBackground", paper);
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(GREEN_TINT));
        UIManager.put("ComboBox.selectionForeground", ink);
        UIManager.put("ComboBox.disabledForeground", ink);
        UIManager.put("ComboBox.disabledBackground", new ColorUIResource(ROW_ALT));
        UIManager.put("List.selectionBackground", new ColorUIResource(GREEN_TINT));
        UIManager.put("List.selectionForeground", ink);

        UIManager.put("Table.selectionBackground", new ColorUIResource(GREEN_TINT));
        UIManager.put("Table.selectionForeground", ink);
        UIManager.put("Table.gridColor", new ColorUIResource(LINE));
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createLineBorder(LINE)));

        UIManager.put("OptionPane.messageFont", new FontUIResource(BODY));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(MONO_BUTTON));

        // repaint inputs when focus moves so the green focus border appears/disappears
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener("permanentFocusOwner", e -> {
            if (e.getOldValue() instanceof JComponent) {
                ((JComponent) e.getOldValue()).repaint();
            }
            if (e.getNewValue() instanceof JComponent) {
                ((JComponent) e.getNewValue()).repaint();
            }
        });
    }

    /** 1px grey border with inner padding; green and 2px when the field has focus. */
    private static final class FocusBorder implements Border {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            boolean focused = c.hasFocus() && c.isEnabled();
            g.setColor(focused ? GREEN : LINE);
            g.drawRect(x, y, w - 1, h - 1);
            if (focused) {
                g.drawRect(x + 1, y + 1, w - 3, h - 3);
            }
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 9, 6, 9);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}
