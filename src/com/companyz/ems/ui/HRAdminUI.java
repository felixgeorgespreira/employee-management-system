package com.companyz.ems.ui;

/** Main window for the HR Admin: full CRUD on employees, salary increases and all reports. */
public class HRAdminUI extends BaseFrame {
    private static final long serialVersionUID = 1L;

    public HRAdminUI(AppContext app, Runnable onLogout) {
        super(app, "HR Admin", onLogout);
        initFrame();
    }

    @Override
    protected void addPages(Navigation nav) {
        nav.section("Employees")
           .page("Search / Edit", new SearchPanel(app, true))
           .page("Add Employee", new EmployeeFormPanel(app, EmployeeFormPanel.Mode.ADD))
           .page("Delete Employee", new DeletePanel(app))
           .page("Salary Increase", new SalaryPanel(app))
           .section("Reports")
           .page("Pay by Job Title", new PayTotalsPanel(app, PayTotalsPanel.GroupBy.JOB_TITLE))
           .page("Pay by Division", new PayTotalsPanel(app, PayTotalsPanel.GroupBy.DIVISION))
           .page("New Hires", new NewHiresPanel(app))
           .page("Employees by Job Title", new EmployeesByJobTitlePanel(app))
           .page("Pay History", new PayHistoryPanel(app, null));
    }
}
