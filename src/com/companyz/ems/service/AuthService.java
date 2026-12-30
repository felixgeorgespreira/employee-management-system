package com.companyz.ems.service;

import com.companyz.ems.dao.UserAccountDAO;
import com.companyz.ems.exception.AccessDeniedException;
import com.companyz.ems.exception.AuthenticationException;
import com.companyz.ems.exception.InvalidInputException;
import com.companyz.ems.model.Role;
import com.companyz.ems.model.UserAccount;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Logon, logout and role checks used by every other service. */
public class AuthService {
    public static final int MAX_FAILED_ATTEMPTS = 5;
    public static final int LOCK_MINUTES = 15;
    private static final String BAD_LOGIN = "Invalid username or password";

    private final UserAccountDAO accounts;
    private final Session session = new Session();

    public AuthService(UserAccountDAO accounts) {
        this.accounts = accounts;
    }

    public UserAccount login(String username, char[] password) {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            throw new AuthenticationException("Enter a username and password");
        }
        Optional<UserAccount> found = accounts.findByUsername(username.trim());
        if (found.isEmpty()) {
            throw new AuthenticationException(BAD_LOGIN);
        }
        UserAccount account = found.get();
        LocalDateTime now = LocalDateTime.now();
        if (account.isLocked(now)) {
            throw new AuthenticationException("Account is locked until "
                    + account.getLockedUntil().format(DateTimeFormatter.ofPattern("h:mm a"))
                    + " after too many failed attempts");
        }
        if (!PasswordHasher.matches(new String(password), account.getSalt(), account.getPasswordHash())) {
            int attempts = account.getFailedAttempts() + 1;
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                accounts.recordFailedLogin(account.getUserId(), 0, now.plusMinutes(LOCK_MINUTES));
                throw new AuthenticationException("Too many failed attempts. Account locked for "
                        + LOCK_MINUTES + " minutes");
            }
            accounts.recordFailedLogin(account.getUserId(), attempts, null);
            throw new AuthenticationException(BAD_LOGIN);
        }
        accounts.resetFailedLogins(account.getUserId());
        session.start(account);
        return account;
    }

    public void logout() {
        session.end();
    }

    public Session getSession() {
        return session;
    }

    public UserAccount currentUser() {
        if (!session.isLoggedIn()) {
            throw new AccessDeniedException("Please log in first");
        }
        return session.getCurrentUser();
    }

    /** Throws unless the logged-in user has the given role. */
    public void requireRole(Role role) {
        if (currentUser().getRole() != role) {
            throw new AccessDeniedException("This function is for " + role + " users only");
        }
    }

    /** HR Admin may access any employee; a general employee only their own record. */
    public void requireSelfOrAdmin(int empId) {
        UserAccount user = currentUser();
        if (user.getRole() == Role.HR_ADMIN) {
            return;
        }
        if (user.getEmpId() == null || user.getEmpId() != empId) {
            throw new AccessDeniedException("You can only view your own information");
        }
    }

    /** HR Admin creates a login for an employee (or another HR Admin). */
    public void createAccount(String username, char[] password, Role role, Integer empId) {
        requireRole(Role.HR_ADMIN);
        if (username == null || !username.trim().matches("[A-Za-z0-9._]{3,50}")) {
            throw new InvalidInputException("Username must be 3-50 letters, digits, '.' or '_'");
        }
        if (password == null || password.length < 8) {
            throw new InvalidInputException("Password must be at least 8 characters");
        }
        if (accounts.findByUsername(username.trim()).isPresent()) {
            throw new InvalidInputException("Username '" + username.trim() + "' is already taken");
        }
        if (empId != null && accounts.findByEmpId(empId).isPresent()) {
            throw new InvalidInputException("Employee " + empId + " already has a login");
        }
        UserAccount account = new UserAccount();
        account.setUsername(username.trim());
        account.setSalt(PasswordHasher.newSalt());
        account.setPasswordHash(PasswordHasher.hash(new String(password), account.getSalt()));
        account.setRole(role);
        account.setEmpId(empId);
        accounts.create(account);
    }
}
