package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.PayStatement;
import com.companyz.ems.service.InputParser;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

/**
 * Pay statement history sorted by most recent pay date.
 * A general employee always sees their own; HR Admin can enter any empid.
 */
public class PayHistoryPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final AppContext app;
    private final Integer ownEmpId;
    private final JTextField empId = new JTextField(8);
    private final DefaultTableModel model = UiHelper.readOnlyModel("Pay Date", "Earnings", "Federal Tax",
            "Medicare", "Social Security", "State Tax", "401k", "Health Care", "Net Pay");
    private final JLabel status = UiHelper.status();

    /** @param ownEmpId the employee's own id, or null to let HR Admin type one in */
    public PayHistoryPanel(AppContext app, Integer ownEmpId) {
        super(new BorderLayout());
        this.app = app;
        this.ownEmpId = ownEmpId;

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiHelper.heading("Pay History", "Pay statements, most recent pay date first."), BorderLayout.NORTH);
        JButton show = ownEmpId == null ? UiHelper.primary("Show") : UiHelper.secondary("Refresh");
        show.addActionListener(e -> load());
        if (ownEmpId == null) {
            empId.addActionListener(e -> load());
            top.add(UiHelper.toolbar(UiHelper.label("Employee ID"), empId, show), BorderLayout.CENTER);
        } else {
            top.add(UiHelper.toolbar(show), BorderLayout.CENTER);
        }

        add(top, BorderLayout.NORTH);
        add(UiHelper.scroll(UiHelper.table(model)), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        if (ownEmpId != null) {
            load();
        }
    }

    private void load() {
        try {
            int id = ownEmpId != null ? ownEmpId : InputParser.parseEmpId(empId.getText());
            List<PayStatement> history = app.reports().payHistory(id);
            model.setRowCount(0);
            for (PayStatement p : history) {
                model.addRow(new Object[] {UiHelper.date(p.getPayDate()), UiHelper.money(p.getEarnings()),
                    UiHelper.money(p.getFedTax()), UiHelper.money(p.getFedMed()), UiHelper.money(p.getFedSS()),
                    UiHelper.money(p.getStateTax()), UiHelper.money(p.getRetire401k()),
                    UiHelper.money(p.getHealthCare()), UiHelper.money(p.getNetPay())});
            }
            status.setText(history.isEmpty() ? "No pay statements found for employee " + id
                    : history.size() + " pay statement(s) for employee " + id);
        } catch (EmsException ex) {
            UiHelper.showError(this, ex);
        }
    }
}
