package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.Role;
import com.companyz.ems.model.UserAccount;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.util.Arrays;

/** Login screen. Opens the HR Admin or Employee window depending on the user's role. */
public class LoginUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private final AppContext app;
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);

    public LoginUI(AppContext app) {
        super("Company Z – Employee Management System – Sign in");
        this.app = app;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.INK),
                BorderFactory.createEmptyBorder(30, 36, 32, 36)));

        JLabel kicker = new JLabel("CSc 3350 – SOFTWARE DEVELOPMENT");
        kicker.setFont(Theme.MONO_LABEL);
        kicker.setForeground(Theme.GREEN);

        JLabel title1 = new JLabel("Employee Management");
        JLabel title2 = new JLabel("System for Company ‘Z’");
        for (JLabel t : new JLabel[] {title1, title2}) {
            t.setFont(Theme.DISPLAY);
            t.setForeground(Theme.INK);
        }
        JLabel subtitle = new JLabel("Sign in to continue");
        subtitle.setFont(Theme.SUBTITLE);
        subtitle.setForeground(Theme.MUTED);

        JButton signIn = UiHelper.primary("Sign in");
        signIn.addActionListener(e -> login());
        password.addActionListener(e -> login());
        getRootPane().setDefaultButton(signIn);
        signIn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel pill = new JLabel("●  HR Admin & Employee access");
        pill.setFont(Theme.MONO_SMALL);
        pill.setForeground(Theme.INK);
        pill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.INK),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        addLeft(card, new LogoMark(12, Theme.INK));
        card.add(Box.createVerticalStrut(18));
        addLeft(card, kicker);
        card.add(Box.createVerticalStrut(8));
        addLeft(card, title1);
        addLeft(card, title2);
        card.add(Box.createVerticalStrut(6));
        addLeft(card, subtitle);
        card.add(Box.createVerticalStrut(22));
        addLeft(card, field("Username", username));
        card.add(Box.createVerticalStrut(12));
        addLeft(card, field("Password", password));
        card.add(Box.createVerticalStrut(22));
        addLeft(card, signIn);
        card.add(Box.createVerticalStrut(18));
        addLeft(card, pill);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.CANVAS);
        root.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        root.add(card);
        setContentPane(root);
        WindowChrome.apply(this, getTitle(), false);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static JComponent field(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.add(UiHelper.label(label), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, p.getPreferredSize().height));
        return p;
    }

    private static void addLeft(JPanel parent, JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        parent.add(c);
    }

    private void login() {
        char[] pw = password.getPassword();
        try {
            UserAccount user = app.auth().login(username.getText(), pw);
            dispose();
            Runnable backToLogin = () -> new LoginUI(app).setVisible(true);
            if (user.getRole() == Role.HR_ADMIN) {
                new HRAdminUI(app, backToLogin).setVisible(true);
            } else {
                new EmployeeUI(app, backToLogin).setVisible(true);
            }
        } catch (EmsException ex) {
            password.setText("");
            UiHelper.showError(this, ex);
        } finally {
            Arrays.fill(pw, '\0');
        }
    }
}
