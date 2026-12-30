package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.Employee;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;

/** All employees grouped by job title, for management (HR Admin only). */
public class EmployeesByJobTitlePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final AppContext app;
    private final DefaultTableModel model = UiHelper.readOnlyModel(
            "Job Title", "Emp ID", "Name", "Division", "Hire Date", "Salary");
    private final JLabel status = UiHelper.status();

    public EmployeesByJobTitlePanel(AppContext app) {
        super(new BorderLayout());
        this.app = app;

        JButton run = UiHelper.primary("Run Report");
        run.addActionListener(e -> run());

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.heading("Employees by Job Title", "Every employee, grouped by job title, for management."),
                BorderLayout.NORTH);
        top.add(UiHelper.toolbar(run), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(UiHelper.scroll(UiHelper.table(model)), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        UiHelper.onFirstShow(this, this::run);
    }

    private void run() {
        try {
            Map<String, List<Employee>> groups = app.reports().employeesByJobTitle();
            model.setRowCount(0);
            int total = 0;
            for (Map.Entry<String, List<Employee>> group : groups.entrySet()) {
                model.addRow(new Object[] {group.getKey() + " (" + group.getValue().size() + ")", "", "", "", "", ""});
                for (Employee e : group.getValue()) {
                    model.addRow(new Object[] {"", e.getEmpId(), e.getFullName(),
                        e.getDivision() == null ? "" : e.getDivision().getName(),
                        UiHelper.date(e.getHireDate()), UiHelper.money(e.getSalary())});
                    total++;
                }
            }
            status.setText(total + " employee(s) in " + groups.size() + " job title(s)");
        } catch (EmsException ex) {
            UiHelper.showError(this, ex);
        }
    }
}
