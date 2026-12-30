package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.Employee;
import com.companyz.ems.service.InputParser;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.List;

/** New employee hires within a date range (all employees). No salary or SSN is shown. */
public class NewHiresPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final AppContext app;
    private final JTextField from = new JTextField(LocalDate.now().minusYears(1).toString(), 10);
    private final JTextField to = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel model = UiHelper.readOnlyModel(
            "Emp ID", "Name", "Job Title", "Division", "Hire Date");
    private final JLabel status = UiHelper.status();

    public NewHiresPanel(AppContext app) {
        super(new BorderLayout());
        this.app = app;

        JButton run = UiHelper.primary("Run Report");
        run.addActionListener(e -> run());

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.heading("New Hires", "Employees hired within a date range (YYYY-MM-DD)."), BorderLayout.NORTH);
        top.add(UiHelper.toolbar(UiHelper.label("From"), from, UiHelper.label("To"), to, run), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(UiHelper.scroll(UiHelper.table(model)), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        UiHelper.onFirstShow(this, this::run);
    }

    private void run() {
        try {
            List<Employee> hires = app.reports().newHires(
                    InputParser.parseDate(from.getText(), "Start date"),
                    InputParser.parseDate(to.getText(), "End date"));
            model.setRowCount(0);
            for (Employee e : hires) {
                model.addRow(new Object[] {e.getEmpId(), e.getFullName(),
                    e.getJobTitle() == null ? "" : e.getJobTitle().getTitle(),
                    e.getDivision() == null ? "" : e.getDivision().getName(),
                    UiHelper.date(e.getHireDate())});
            }
            status.setText(hires.size() + " employee(s) hired between " + from.getText().trim()
                    + " and " + to.getText().trim());
        } catch (EmsException ex) {
            UiHelper.showError(this, ex);
        }
    }
}
