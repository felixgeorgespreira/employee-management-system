package com.companyz.ems.dao;

import com.companyz.ems.model.UserAccount;

import java.time.LocalDateTime;
import java.util.Optional;

/** Data access for application logins (user_accounts table). */
public interface UserAccountDAO {
    Optional<UserAccount> findByUsername(String username);

    Optional<UserAccount> findByEmpId(int empId);

    void recordFailedLogin(int userId, int failedAttempts, LocalDateTime lockedUntil);

    void resetFailedLogins(int userId);

    void create(UserAccount account);
}
