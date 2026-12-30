package com.companyz.ems.ui;

import com.companyz.ems.model.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Common window for a logged-in user: a header with the logo, who is logged in and a
 * Logout button, a black sidebar of pages, and the selected page. Subclasses add the pages.
 */
public abstract class BaseFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    protected final AppContext app;
    private final Runnable onLogout;

    protected BaseFrame(AppContext app, String title, Runnable onLogout) {
        super("Company Z – Employee Management System – " + title);
        this.app = app;
        this.onLogout = onLogout;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 760));
    }

    /** Adds this role's pages to the sidebar. */
    protected abstract void addPages(Navigation nav);

    /** Subclasses call this at the end of their constructor. */
    protected final void initFrame() {
        Navigation nav = new Navigation();
        addPages(nav);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(buildHeader(), BorderLayout.NORTH);
        getContentPane().add(nav.sidebar(), BorderLayout.WEST);
        getContentPane().add(nav.cards(), BorderLayout.CENTER);
        WindowChrome.apply(this, getTitle(), true);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        UserAccount user = app.auth().currentUser();

        JLabel title = new JLabel("Employee Management System");
        title.setFont(Theme.BODY_BOLD.deriveFont(17f));
        title.setForeground(Theme.INK);
        JLabel kicker = new JLabel("COMPANY 'Z'  ·  CSc 3350 SOFTWARE DEVELOPMENT");
        kicker.setFont(Theme.MONO_SMALL);
        kicker.setForeground(Theme.GREEN);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(kicker);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.add(new LogoMark(12, Theme.INK));
        left.add(titles);

        JLabel who = new JLabel(user.getUsername()
                + (user.getEmpId() == null ? "" : "  ·  Employee " + user.getEmpId()));
        who.setFont(Theme.BODY);
        who.setForeground(Theme.MUTED);
        JLabel role = new JLabel(user.getRole().name());
        role.setOpaque(true);
        role.setBackground(Theme.GREEN_TINT);
        role.setForeground(Theme.GREEN);
        role.setFont(Theme.MONO_LABEL);
        role.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        JButton logout = UiHelper.secondary("Log out");
        logout.addActionListener(e -> logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.add(who);
        right.add(role);
        right.add(logout);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.INK),
                BorderFactory.createEmptyBorder(14, 12, 14, 20)));
        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void logout() {
        app.auth().logout();
        dispose();
        onLogout.run();
    }
}
