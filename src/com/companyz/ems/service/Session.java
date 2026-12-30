package com.companyz.ems.service;

import com.companyz.ems.model.Role;
import com.companyz.ems.model.UserAccount;

/** Who is logged in right now. */
public class Session {
    private UserAccount currentUser;

    public UserAccount getCurrentUser() { return currentUser; }

    void start(UserAccount user) { this.currentUser = user; }

    void end() { this.currentUser = null; }

    public boolean isLoggedIn() { return currentUser != null; }

    public boolean hasRole(Role role) {
        return currentUser != null && currentUser.getRole() == role;
    }
}
