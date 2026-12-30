package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.Employee;
import com.companyz.ems.model.SalaryChange;
import com.companyz.ems.service.InputParser;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.List;

/**
 * Increase salary by a percentage for every employee whose salary is in a range
 * (min and max inclusive) or below a given amount.
 */
public class SalaryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final AppContext app;
    private final JRadioButton rangeMode = new JRadioButton("Salary between (inclusive)", true);
    private final JRadioButton belowMode = new JRadioButton("Salary less than");
    private final JTextField minSalary = new JTextField(10);
    private final JTextField maxSalary = new JTextField(10);
    private final JTextField below = new JTextField(10);
    private final JTextField percent = new JTextField(6);
    private final DefaultTableModel model = UiHelper.readOnlyModel("Emp ID", "Name", "Old Salary", "New Salary");
    private final JLabel status = UiHelper.status();

    public SalaryPanel(AppContext app) {
        super(new BorderLayout());
        this.app = app;

        ButtonGroup group = new ButtonGroup();
        group.add(rangeMode);
        group.add(belowMode);
        rangeMode.addActionListener(e -> updateFields());
        belowMode.addActionListener(e -> updateFields());

        rangeMode.setFont(Theme.BODY_BOLD);
        belowMode.setFont(Theme.BODY_BOLD);
        JButton apply = UiHelper.primary("Apply Increase…");
        apply.addActionListener(e -> apply());

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.LINE),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
        c.anchor = java.awt.GridBagConstraints.LINE_START;
        c.insets = new java.awt.Insets(4, 0, 4, 12);
        c.gridy = 0;
        form.add(rangeMode, c);
        form.add(UiHelper.label("Min $"), c);
        form.add(minSalary, c);
        form.add(UiHelper.label("Max $"), c);
        form.add(maxSalary, c);
        c.gridy = 1;
        form.add(belowMode, c);
        form.add(UiHelper.label("Amount $"), c);
        form.add(below, c);
        c.gridy = 2;
        c.insets = new java.awt.Insets(14, 0, 4, 12);
        form.add(UiHelper.label("Increase by %"), c);
        form.add(percent, c);
        JLabel hint = new JLabel("e.g. 3.2 means 3.2%");
        hint.setForeground(Theme.MUTED);
        form.add(hint, c);
        c.gridwidth = 2;
        form.add(apply, c);

        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        formHolder.add(form, BorderLayout.WEST);

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.heading("Salary Increase",
                "Raise every salary in a range (inclusive) or below an amount by a percentage."), BorderLayout.NORTH);
        top.add(formHolder, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(UiHelper.scroll(UiHelper.table(model)), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        updateFields();
    }

    private void updateFields() {
        minSalary.setEnabled(rangeMode.isSelected());
        maxSalary.setEnabled(rangeMode.isSelected());
        below.setEnabled(belowMode.isSelected());
    }

    private void apply() {
        try {
            BigDecimal min;
            BigDecimal max;
            String description;
            if (rangeMode.isSelected()) {
                min = InputParser.parseMoney(minSalary.getText(), "Minimum salary");
                max = InputParser.parseMoney(maxSalary.getText(), "Maximum salary");
                description = "between " + UiHelper.money(min) + " and " + UiHelper.money(max);
            } else {
                BigDecimal threshold = InputParser.parseMoney(below.getText(), "Salary amount");
                BigDecimal[] range = app.salaries().rangeBelow(threshold);
                min = range[0];
                max = range[1];
                description = "less than " + UiHelper.money(threshold);
            }
            BigDecimal pct = InputParser.parseMoney(percent.getText(), "Percentage");

            List<Employee> affected = app.salaries().preview(min, max, pct);
            if (affected.isEmpty()) {
                model.setRowCount(0);
                status.setText("No employees have a salary " + description + "; no changes made.");
                return;
            }
            String question = "Increase salary by " + pct.toPlainString() + "% for " + affected.size()
                    + " employee(s) earning " + description + "?";
            if (!UiHelper.confirm(this, question)) {
                status.setText("Salary update cancelled.");
                return;
            }
            List<SalaryChange> changes = app.salaries().applyRaise(min, max, pct);
            model.setRowCount(0);
            for (SalaryChange c : changes) {
                model.addRow(new Object[] {c.getEmpId(), c.getName(),
                    UiHelper.money(c.getOldSalary()), UiHelper.money(c.getNewSalary())});
            }
            status.setText(changes.size() + " employee salaries updated by " + pct.toPlainString() + "%");
        } catch (EmsException ex) {
            UiHelper.showError(this, ex);
        }
    }
}
