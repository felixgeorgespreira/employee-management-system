package com.companyz.ems.dao;

import com.companyz.ems.exception.DataAccessException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;

/** Shared JDBC helpers for every MySQL DAO. */
public abstract class BaseDAO {
    protected final ConnectionProvider connections;

    protected BaseDAO(ConnectionProvider connections) {
        this.connections = connections;
    }

    protected Connection open() {
        try {
            return connections.getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("Could not connect to the database: " + e.getMessage(), e);
        }
    }

    protected static DataAccessException failure(String action, SQLException e) {
        return new DataAccessException(action + " failed – no changes were saved. (" + e.getMessage() + ")", e);
    }

    protected static void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // the original error is the one worth reporting
        }
    }

    protected static void closeQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.setAutoCommit(true);
            conn.close();
        } catch (SQLException ignored) {
            // connection is being discarded anyway
        }
    }

    protected static void setDate(PreparedStatement ps, int index, LocalDate date) throws SQLException {
        if (date == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(date));
        }
    }

    protected static void setString(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    protected static LocalDate getDate(ResultSet rs, String column) throws SQLException {
        Date d = rs.getDate(column);
        return d == null ? null : d.toLocalDate();
    }

    protected static Integer getInteger(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    protected static BigDecimal getMoney(ResultSet rs, String column) throws SQLException {
        BigDecimal value = rs.getBigDecimal(column);
        return value == null ? BigDecimal.ZERO : value;
    }
}
