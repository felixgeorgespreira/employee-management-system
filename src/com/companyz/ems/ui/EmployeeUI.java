package com.companyz.ems.ui;

import com.companyz.ems.exception.EmsException;
import com.companyz.ems.model.UserAccount;

import javax.swing.JLabel;

/** Main window for a general employee: view-only access to their own pay and demographic data. */
public class EmployeeUI extends BaseFrame {
    private static final long serialVersionUID = 1L;

    public EmployeeUI(AppContext app, Runnable onLogout) {
        super(app, "Employee", onLogout);
        initFrame();
    }

    @Override
    protected void addPages(Navigation nav) {
        UserAccount user = app.auth().currentUser();
        nav.section("My Account");
        if (user.getEmpId() == null) {
            nav.page("My Information", new JLabel("This login is not linked to an employee record."));
        } else {
            EmployeeFormPanel myInfo = new EmployeeFormPanel(app, EmployeeFormPanel.Mode.VIEW);
            try {
                myInfo.setEmployee(app.employees().findById(user.getEmpId()));
            } catch (EmsException ex) {
                UiHelper.showError(null, ex);
            }
            nav.page("My Information", myInfo)
               .page("Pay History", new PayHistoryPanel(app, user.getEmpId()));
        }
        nav.section("Company")
           .page("Search", new SearchPanel(app, false))
           .page("New Hires", new NewHiresPanel(app));
    }
}
