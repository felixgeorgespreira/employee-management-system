package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.Employee;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;

/** Search for an employee by empid; if found, confirm and delete; otherwise report no match. */
public class DeletePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final AppContext app;
    private final JTextField empId = new JTextField(10);
    private final JTextArea result = new JTextArea(8, 50);

    public DeletePanel(AppContext app) {
        super(new BorderLayout());
        this.app = app;

        JButton find = UiHelper.danger("Find and Delete…");
        find.addActionListener(e -> findAndDelete());
        empId.addActionListener(e -> findAndDelete());

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.heading("Delete Employee",
                "Look up an employee by ID. You will be asked to confirm before anything is deleted."),
                BorderLayout.NORTH);
        top.add(UiHelper.toolbar(UiHelper.label("Employee ID"), empId, find), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        result.setEditable(false);
        result.setLineWrap(true);
        result.setWrapStyleWord(true);
        result.setFont(Theme.MONO_BODY);
        result.setBackground(Theme.ROW_ALT);
        result.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(UiHelper.scroll(result), BorderLayout.NORTH);
        add(holder, BorderLayout.CENTER);
    }

    private void findAndDelete() {
        try {
            Employee e = app.employees().findForDeletion(empId.getText());
            result.setText(summary(e));
            if (confirmAndDelete(this, app, e)) {
                result.setText("Employee " + e.getEmpId() + " deleted.");
                empId.setText("");
            } else {
                result.setText(summary(e) + "\n\nDelete cancelled.");
            }
        } catch (EmsException ex) {
            result.setText(ex.getMessage());
            UiHelper.showError(this, ex);
        }
    }

    private static String summary(Employee e) {
        return "Employee ID: " + e.getEmpId()
                + "\nName: " + e.getFullName()
                + "\nJob title: " + (e.getJobTitle() == null ? "" : e.getJobTitle().getTitle())
                + "\nHire date: " + UiHelper.date(e.getHireDate())
                + "\nSSN: " + e.getMaskedSsn();
    }

    /** Asks for confirmation and deletes. Returns true only if the employee was deleted. */
    static boolean confirmAndDelete(Component parent, AppContext app, Employee e) {
        String question = summary(e) + "\n\nDelete employee " + e.getEmpId() + " " + e.getFullName()
                + "?\nThis also removes their payroll, address, demographics and login.\nThis cannot be undone.";
        if (!UiHelper.confirm(parent, question)) {
            UiHelper.showInfo(parent, "Delete cancelled");
            return false;
        }
        try {
            app.employees().deleteEmployee(e.getEmpId());
            UiHelper.showInfo(parent, "Employee " + e.getEmpId() + " deleted");
            return true;
        } catch (EmsException ex) {
            UiHelper.showError(parent, ex);
            return false;
        }
    }
}
