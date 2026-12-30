package com.companyz.ems.dao;

import com.companyz.ems.model.Role;
import com.companyz.ems.model.UserAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.Optional;

/** JDBC implementation of {@link UserAccountDAO} for MySQL. */
public class MySQLUserAccountDAO extends BaseDAO implements UserAccountDAO {

    private static final String SELECT_ACCOUNT =
            "SELECT user_id, username, password_hash, salt, role, empid, failed_attempts, locked_until "
          + "FROM user_accounts ";

    public MySQLUserAccountDAO(ConnectionProvider connections) {
        super(connections);
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        return findOne(SELECT_ACCOUNT + "WHERE username = ?", username);
    }

    @Override
    public Optional<UserAccount> findByEmpId(int empId) {
        return findOne(SELECT_ACCOUNT + "WHERE empid = ?", empId);
    }

    private Optional<UserAccount> findOne(String sql, Object param) {
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                UserAccount a = new UserAccount();
                a.setUserId(rs.getInt("user_id"));
                a.setUsername(rs.getString("username"));
                a.setPasswordHash(rs.getString("password_hash"));
                a.setSalt(rs.getString("salt"));
                a.setRole(Role.valueOf(rs.getString("role")));
                a.setEmpId(getInteger(rs, "empid"));
                a.setFailedAttempts(rs.getInt("failed_attempts"));
                Timestamp locked = rs.getTimestamp("locked_until");
                a.setLockedUntil(locked == null ? null : locked.toLocalDateTime());
                return Optional.of(a);
            }
        } catch (SQLException e) {
            throw failure("Loading user account", e);
        }
    }

    @Override
    public void recordFailedLogin(int userId, int failedAttempts, LocalDateTime lockedUntil) {
        String sql = "UPDATE user_accounts SET failed_attempts = ?, locked_until = ? WHERE user_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, failedAttempts);
            if (lockedUntil == null) {
                ps.setNull(2, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(2, Timestamp.valueOf(lockedUntil));
            }
            ps.setInt(3, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw failure("Recording failed login", e);
        }
    }

    @Override
    public void resetFailedLogins(int userId) {
        recordFailedLogin(userId, 0, null);
    }

    @Override
    public void create(UserAccount account) {
        String sql = "INSERT INTO user_accounts (username, password_hash, salt, role, empid) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, account.getUsername());
            ps.setString(2, account.getPasswordHash());
            ps.setString(3, account.getSalt());
            ps.setString(4, account.getRole().name());
            if (account.getEmpId() == null) {
                ps.setNull(5, Types.INTEGER);
            } else {
                ps.setInt(5, account.getEmpId());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw failure("Creating login", e);
        }
    }
}
