package com.companyz.ems.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.RootPaneContainer;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Dark window title bars.
 * <ul>
 *   <li>macOS: asks the system for a dark title bar (native look is kept).</li>
 *   <li>Windows: Java cannot recolor the native title bar, so the window is made
 *       undecorated and a dark title bar is drawn in Swing, with minimize, maximize and
 *       close buttons, drag-to-move, double-click to maximize and edge resizing.</li>
 * </ul>
 * Run with -Dems.customTitleBar=true to use the Swing title bar on any system.
 */
public final class WindowChrome {
    private static final int BAR_HEIGHT = 34;
    private static final int GRIP = 3;
    private static final Color BAR = new Color(0x0E0E0E);
    private static final Color BUTTON_HOVER = new Color(0x2A2A2A);
    private static final Color CLOSE_HOVER = new Color(0xC42B1C);

    private WindowChrome() { }

    public static boolean usesCustomTitleBar() {
        String os = System.getProperty("os.name", "").toLowerCase();
        return os.startsWith("windows") || Boolean.getBoolean("ems.customTitleBar");
    }

    /**
     * Applies the dark title bar. Call after the window's content is built and before pack()/setVisible().
     */
    public static <W extends Window & RootPaneContainer> void apply(W window, String title, boolean resizable) {
        window.getRootPane().putClientProperty("apple.awt.windowAppearance", "NSAppearanceNameDarkAqua");
        if (!usesCustomTitleBar()) {
            return;
        }
        if (window instanceof JFrame) {
            ((JFrame) window).setUndecorated(true);
        } else if (window instanceof JDialog) {
            ((JDialog) window).setUndecorated(true);
        }

        Container content = window.getContentPane();
        JPanel inner = new JPanel(new BorderLayout());
        inner.add(new TitleBar(window, title, resizable), BorderLayout.NORTH);
        inner.add(content, BorderLayout.CENTER);

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BAR);
        outer.setBorder(BorderFactory.createEmptyBorder(0, 1, 1, 1));
        outer.add(inner, BorderLayout.CENTER);
        if (resizable) {
            // a thin dark frame on the sides and bottom doubles as the resize grip
            outer.setBorder(BorderFactory.createEmptyBorder(0, GRIP, GRIP, GRIP));
            Resizer resizer = new Resizer(window, outer);
            outer.addMouseListener(resizer);
            outer.addMouseMotionListener(resizer);
        }
        window.setContentPane(outer);
    }

    private static boolean isMaximized(Window w) {
        return w instanceof Frame && (((Frame) w).getExtendedState() & Frame.MAXIMIZED_BOTH) == Frame.MAXIMIZED_BOTH;
    }

    // --------------------------------------------------------------- title bar

    private static final class TitleBar extends JPanel {
        private static final long serialVersionUID = 1L;

        private Point pressOnScreen;
        private Point windowAtPress;

        TitleBar(Window window, String title, boolean resizable) {
            super(new BorderLayout());
            setBackground(BAR);
            setPreferredSize(new Dimension(10, BAR_HEIGHT));

            // GridBagLayout centers the logo and title vertically in the bar
            JPanel left = new JPanel(new java.awt.GridBagLayout());
            left.setOpaque(false);
            java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
            c.insets = new java.awt.Insets(0, 12, 0, 0);
            left.add(new LogoMark(8, Color.WHITE), c);
            JLabel text = new JLabel(title);
            text.setForeground(new Color(0xE6E6E6));
            text.setFont(Theme.BODY.deriveFont(12f));
            c.insets = new java.awt.Insets(0, 10, 0, 0);
            left.add(text, c);
            add(left, BorderLayout.WEST);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            buttons.setOpaque(false);
            if (window instanceof Frame) {
                Frame frame = (Frame) window;
                buttons.add(new CaptionButton(CaptionButton.Kind.MINIMIZE, () -> frame.setState(Frame.ICONIFIED)));
                if (resizable) {
                    buttons.add(new CaptionButton(CaptionButton.Kind.MAXIMIZE, () -> toggleMaximize(frame)));
                }
            }
            buttons.add(new CaptionButton(CaptionButton.Kind.CLOSE, () -> window.dispatchEvent(
                    new java.awt.event.WindowEvent(window, java.awt.event.WindowEvent.WINDOW_CLOSING))));
            add(buttons, BorderLayout.EAST);

            MouseAdapter drag = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    pressOnScreen = e.getLocationOnScreen();
                    windowAtPress = window.getLocation();
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (pressOnScreen == null || isMaximized(window)) {
                        return;
                    }
                    Point now = e.getLocationOnScreen();
                    window.setLocation(windowAtPress.x + now.x - pressOnScreen.x,
                            windowAtPress.y + now.y - pressOnScreen.y);
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    if (resizable && e.getClickCount() == 2 && window instanceof Frame) {
                        toggleMaximize((Frame) window);
                    }
                }
            };
            for (JComponent part : new JComponent[] {this, left, text}) {
                part.addMouseListener(drag);
                part.addMouseMotionListener(drag);
            }
        }

        private static void toggleMaximize(Frame frame) {
            if (isMaximized(frame)) {
                frame.setExtendedState(Frame.NORMAL);
            } else {
                // keep the taskbar visible when an undecorated window is maximized
                Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                frame.setMaximizedBounds(usable);
                frame.setExtendedState(Frame.MAXIMIZED_BOTH);
            }
        }
    }

    /** Minimize / maximize / close button drawn with simple lines (like Windows 11). */
    private static final class CaptionButton extends JButton {
        private static final long serialVersionUID = 1L;

        enum Kind { MINIMIZE, MAXIMIZE, CLOSE }

        private final Kind kind;

        CaptionButton(Kind kind, Runnable action) {
            this.kind = kind;
            setPreferredSize(new Dimension(46, BAR_HEIGHT));
            setBorder(BorderFactory.createEmptyBorder());
            setContentAreaFilled(false);
            setFocusable(false);
            setRolloverEnabled(true);
            setToolTipText(kind == Kind.CLOSE ? "Close" : kind == Kind.MINIMIZE ? "Minimize" : "Maximize");
            addActionListener(e -> action.run());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            if (getModel().isRollover()) {
                g2.setColor(kind == Kind.CLOSE ? CLOSE_HOVER : BUTTON_HOVER);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1f));
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            switch (kind) {
                case MINIMIZE:
                    g2.drawLine(cx - 5, cy, cx + 5, cy);
                    break;
                case MAXIMIZE:
                    Window w = SwingUtilities.getWindowAncestor(this);
                    if (w != null && isMaximized(w)) {
                        g2.drawRect(cx - 5, cy - 3, 8, 8);
                        g2.drawLine(cx - 3, cy - 5, cx + 5, cy - 5);
                        g2.drawLine(cx + 5, cy - 5, cx + 5, cy + 3);
                    } else {
                        g2.drawRect(cx - 5, cy - 5, 10, 10);
                    }
                    break;
                default:
                    g2.drawLine(cx - 5, cy - 5, cx + 5, cy + 5);
                    g2.drawLine(cx + 5, cy - 5, cx - 5, cy + 5);
                    break;
            }
            g2.dispose();
        }
    }

    // ---------------------------------------------------------------- resizing

    /** Resizes the window when the thin border around the content is dragged. */
    private static final class Resizer extends MouseAdapter {
        private final Window window;
        private final JComponent edge;
        private int cursor = Cursor.DEFAULT_CURSOR;
        private Point pressOnScreen;
        private Rectangle boundsAtPress;

        Resizer(Window window, JComponent edge) {
            this.window = window;
            this.edge = edge;
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            cursor = isMaximized(window) ? Cursor.DEFAULT_CURSOR : cursorFor(e.getPoint());
            edge.setCursor(Cursor.getPredefinedCursor(cursor));
        }

        @Override
        public void mouseExited(MouseEvent e) {
            if (pressOnScreen == null) {
                edge.setCursor(Cursor.getDefaultCursor());
            }
        }

        @Override
        public void mousePressed(MouseEvent e) {
            pressOnScreen = e.getLocationOnScreen();
            boundsAtPress = window.getBounds();
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            pressOnScreen = null;
        }

        @Override
        public void mouseDragged(MouseEvent e) {
            if (pressOnScreen == null || cursor == Cursor.DEFAULT_CURSOR) {
                return;
            }
            int dx = e.getXOnScreen() - pressOnScreen.x;
            int dy = e.getYOnScreen() - pressOnScreen.y;
            Rectangle r = new Rectangle(boundsAtPress);
            Dimension min = window.getMinimumSize();
            boolean west = cursor == Cursor.W_RESIZE_CURSOR || cursor == Cursor.NW_RESIZE_CURSOR
                    || cursor == Cursor.SW_RESIZE_CURSOR;
            boolean east = cursor == Cursor.E_RESIZE_CURSOR || cursor == Cursor.NE_RESIZE_CURSOR
                    || cursor == Cursor.SE_RESIZE_CURSOR;
            boolean north = cursor == Cursor.N_RESIZE_CURSOR || cursor == Cursor.NW_RESIZE_CURSOR
                    || cursor == Cursor.NE_RESIZE_CURSOR;
            boolean south = cursor == Cursor.S_RESIZE_CURSOR || cursor == Cursor.SW_RESIZE_CURSOR
                    || cursor == Cursor.SE_RESIZE_CURSOR;
            if (east) {
                r.width = Math.max(min.width, boundsAtPress.width + dx);
            }
            if (south) {
                r.height = Math.max(min.height, boundsAtPress.height + dy);
            }
            if (west) {
                r.width = Math.max(min.width, boundsAtPress.width - dx);
                r.x = boundsAtPress.x + boundsAtPress.width - r.width;
            }
            if (north) {
                r.height = Math.max(min.height, boundsAtPress.height - dy);
                r.y = boundsAtPress.y + boundsAtPress.height - r.height;
            }
            window.setBounds(r);
            window.validate();
        }

        private int cursorFor(Point p) {
            int w = edge.getWidth();
            int h = edge.getHeight();
            int corner = GRIP * 3;
            boolean left = p.x < GRIP;
            boolean right = p.x >= w - GRIP;
            boolean top = false; // the title bar is used for moving, not resizing
            boolean bottom = p.y >= h - GRIP;
            boolean nearLeft = p.x < corner;
            boolean nearRight = p.x >= w - corner;
            boolean nearTop = false;
            boolean nearBottom = p.y >= h - corner;
            if ((top && nearLeft) || (left && nearTop)) {
                return Cursor.NW_RESIZE_CURSOR;
            }
            if ((top && nearRight) || (right && nearTop)) {
                return Cursor.NE_RESIZE_CURSOR;
            }
            if ((bottom && nearLeft) || (left && nearBottom)) {
                return Cursor.SW_RESIZE_CURSOR;
            }
            if ((bottom && nearRight) || (right && nearBottom)) {
                return Cursor.SE_RESIZE_CURSOR;
            }
            if (top) {
                return Cursor.N_RESIZE_CURSOR;
            }
            if (bottom) {
                return Cursor.S_RESIZE_CURSOR;
            }
            if (left) {
                return Cursor.W_RESIZE_CURSOR;
            }
            if (right) {
                return Cursor.E_RESIZE_CURSOR;
            }
            return Cursor.DEFAULT_CURSOR;
        }
    }
}
