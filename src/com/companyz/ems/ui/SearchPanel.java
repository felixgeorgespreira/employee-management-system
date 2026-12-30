package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.Employee;
import com.companyz.ems.model.SearchCriteria;
import com.companyz.ems.model.SearchType;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Search by name, DOB, SSN or empid. HR Admin can open a result for EDITING (or delete it);
 * a general employee can only open their own record for VIEWING.
 */
public class SearchPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final AppContext app;
    private final boolean editMode;
    private final JComboBox<SearchType> type = new JComboBox<>(SearchType.values());
    private final JTextField value = new JTextField(20);
    private final DefaultTableModel model = UiHelper.readOnlyModel(
            "Emp ID", "Name", "Date of Birth", "SSN", "Job Title", "Division", "Hire Date");
    private final JTable table = UiHelper.table(model);
    private final JLabel status = UiHelper.status();
    private List<Employee> results = new ArrayList<>();
    private SearchCriteria lastSearch;

    public SearchPanel(AppContext app, boolean editMode) {
        super(new BorderLayout());
        this.app = app;
        this.editMode = editMode;

        JButton search = UiHelper.primary("Search");
        search.addActionListener(e -> search());
        value.addActionListener(e -> search());

        JPanel top = new JPanel(new BorderLayout());
        top.add(editMode
                ? UiHelper.heading("Search Employees", "Find by name, date of birth, SSN or employee ID, then edit or delete. Leave blank to list everyone.")
                : UiHelper.heading("Search", "Search by name, date of birth, SSN or employee ID (view only — your own record)."),
                BorderLayout.NORTH);
        top.add(UiHelper.toolbar(UiHelper.label("Search by"), type, value, search), BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);
        add(UiHelper.scroll(table), BorderLayout.CENTER);

        JButton open = editMode ? UiHelper.primary("Edit Selected") : UiHelper.secondary("View Selected");
        open.addActionListener(e -> openSelected());
        JPanel actions;
        if (editMode) {
            JButton delete = UiHelper.danger("Delete Selected");
            delete.addActionListener(e -> deleteSelected());
            actions = UiHelper.buttonRow(delete, open);
        } else {
            actions = UiHelper.buttonRow(open);
        }
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(status, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        value.setToolTipText("Leave blank with 'Name' selected to list everyone");
        UiHelper.onFirstShow(this, this::search);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelected();
                }
            }
        });
    }

    private void search() {
        lastSearch = new SearchCriteria((SearchType) type.getSelectedItem(), value.getText());
        runSearch();
    }

    private void runSearch() {
        if (lastSearch == null) {
            return;
        }
        try {
            results = app.employees().search(lastSearch);
            model.setRowCount(0);
            for (Employee e : results) {
                model.addRow(new Object[] {
                    e.getEmpId(), e.getFullName(),
                    e.getDemographics() == null ? "" : UiHelper.date(e.getDemographics().getDob()),
                    e.getMaskedSsn(),
                    e.getJobTitle() == null ? "" : e.getJobTitle().getTitle(),
                    e.getDivision() == null ? "" : e.getDivision().getName(),
                    UiHelper.date(e.getHireDate())
                });
            }
            boolean all = lastSearch.getValue().isEmpty();
            status.setText(results.isEmpty() ? "No employees match your search."
                    : results.size() + " employee(s) " + (all ? "– showing everyone (type to narrow the search)" : "found"));
        } catch (EmsException ex) {
            UiHelper.showError(this, ex);
        }
    }

    private Employee selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiHelper.showInfo(this, "Select an employee in the results first");
            return null;
        }
        return results.get(table.convertRowIndexToModel(row));
    }

    private void openSelected() {
        Employee chosen = selected();
        if (chosen == null) {
            return;
        }
        try {
            Employee fresh = app.employees().findById(chosen.getEmpId());
            Window owner = SwingUtilities.getWindowAncestor(this);
            JDialog dialog = new JDialog(owner, (editMode ? "Edit" : "View") + " Employee " + fresh.getEmpId(),
                    JDialog.ModalityType.APPLICATION_MODAL);
            EmployeeFormPanel form = new EmployeeFormPanel(app,
                    editMode ? EmployeeFormPanel.Mode.EDIT : EmployeeFormPanel.Mode.VIEW);
            form.setEmployee(fresh);
            form.setOnSaved(saved -> {
                dialog.dispose();
                runSearch();
            });
            form.setOnCancel(dialog::dispose);
            dialog.setContentPane(form);
            WindowChrome.apply(dialog, dialog.getTitle(), true);
            dialog.setSize(new Dimension(1000, 640));
            dialog.setLocationRelativeTo(owner);
            dialog.setVisible(true);
        } catch (EmsException ex) {
            UiHelper.showError(this, ex);
            runSearch();
        }
    }

    private void deleteSelected() {
        Employee chosen = selected();
        if (chosen != null && DeletePanel.confirmAndDelete(this, app, chosen)) {
            runSearch();
        }
    }
}
