package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.PayTotal;
import com.companyz.ems.service.InputParser;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/** Total pay for a month, grouped by job title or by division (HR Admin only). */
public class PayTotalsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    public enum GroupBy { JOB_TITLE, DIVISION }

    private final AppContext app;
    private final GroupBy groupBy;
    private final JTextField month = new JTextField(YearMonth.now().minusMonths(1).toString(), 8);
    private final DefaultTableModel model;
    private final JLabel status = UiHelper.status();

    public PayTotalsPanel(AppContext app, GroupBy groupBy) {
        super(new BorderLayout());
        this.app = app;
        this.groupBy = groupBy;
        String groupLabel = groupBy == GroupBy.JOB_TITLE ? "Job Title" : "Division";
        this.model = UiHelper.readOnlyModel(groupLabel, "Employees Paid", "Total Pay");

        JButton run = UiHelper.primary("Run Report");
        run.addActionListener(e -> run());
        month.addActionListener(e -> run());

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.heading("Total Pay by " + groupLabel,
                "Total earnings paid in one month, grouped by " + groupLabel.toLowerCase() + "."), BorderLayout.NORTH);
        top.add(UiHelper.toolbar(UiHelper.label("Month (YYYY-MM)"), month, run), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(UiHelper.scroll(UiHelper.table(model)), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        UiHelper.onFirstShow(this, this::run);
    }

    private void run() {
        try {
            YearMonth m = InputParser.parseMonth(month.getText());
            List<PayTotal> totals = groupBy == GroupBy.JOB_TITLE
                    ? app.reports().totalPayByJobTitle(m)
                    : app.reports().totalPayByDivision(m);
            model.setRowCount(0);
            BigDecimal grand = BigDecimal.ZERO;
            for (PayTotal t : totals) {
                model.addRow(new Object[] {t.getGroupName(), t.getEmployeeCount(), UiHelper.money(t.getTotalPay())});
                grand = grand.add(t.getTotalPay());
            }
            status.setText(totals.isEmpty() ? "No payroll found for " + m
                    : "Grand total for " + m + ": " + UiHelper.money(grand));
        } catch (EmsException ex) {
            UiHelper.showError(this, ex);
        }
    }
}
